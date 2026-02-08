package com.vaultic.data.datasource.ocr

import android.graphics.Bitmap
import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import com.vaultic.BuildConfig
import com.vaultic.data.model.ReceiptData
import com.vaultic.data.model.ReceiptItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ReceiptOcrProcessor"

@Singleton
class ReceiptOcrProcessor @Inject constructor() {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun processReceipt(bitmap: Bitmap): Result<ReceiptData> = withContext(Dispatchers.IO) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                return@withContext Result.failure(Exception("API key not configured. Please add GEMINI_API_KEY to local.properties"))
            }

            Log.d(TAG, "Processing receipt with Gemini vision...")

            val generativeModel = GenerativeModel(
                modelName = "gemini-3-flash-preview",
                apiKey = apiKey,
                generationConfig = generationConfig {
                    temperature = 0.1f
                    topK = 1
                    topP = 1f
                    maxOutputTokens = 2048
                }
            )

            val prompt = buildPrompt()

            val inputContent = content {
                image(bitmap)
                text(prompt)
            }

            Log.d(TAG, "Sending request to Gemini...")
            val response = generativeModel.generateContent(inputContent)
            val responseText = response.text
                ?: return@withContext Result.failure(Exception("Empty response from Gemini"))

            Log.d(TAG, "Received response: $responseText")

            val receiptData = parseResponse(responseText)
            Log.d(TAG, "Parsed receipt: merchant=${receiptData.merchantName}, items=${receiptData.items.size}")

            Result.success(receiptData)
        } catch (e: Exception) {
            Log.e(TAG, "Error processing receipt: ${e.message}", e)
            Result.failure(e)
        }
    }

    private fun buildPrompt(): String {
        return """
You are an expert receipt analyzer. Look at this receipt image and extract structured data.

Extract the following information:
1. merchantName: Store/restaurant name (preserve original language/script)
2. date: Receipt date in ISO 8601 format (YYYY-MM-DD). If unclear, use today's date.
3. items: List of purchased items with:
   - name: Item description/name
   - price: Unit price as a number (extract numeric value only)
   - quantity: Number of items (default 1 if unclear)
4. totalAmount: The final total amount paid (as a number)

The receipt may be in ANY language (English, Indonesian, Spanish, Arabic, Chinese, Japanese, Korean, etc.).
You can read and understand all languages natively.

IMPORTANT - Number Format Flexibility:
Receipts use various number formatting styles. Be flexible and extract numeric values correctly:

Common formats you may encounter:
- US/UK: $1,234.56 (comma thousands, dot decimal)
- European: €1.234,56 (dot thousands, comma decimal)
- Indonesian: Rp 1.000.000 or Rp 1,000,000 (dot OR comma thousands)
- French: 1 234,56 (space thousands, comma decimal)

Examples of the SAME amount in different formats:
- One thousand: 1,000 / 1.000 / 1 000
- One thousand with cents: 1,000.50 / 1.000,50 / 1 000,50
- One million rupiah: 1.000.000 / 1,000,000

How to parse:
1. Look at all numbers on the receipt
2. Identify the pattern: which separator appears more frequently? (that's likely thousands)
3. The last separator before cents/decimals is the decimal separator
4. Remove all thousands separators, keep the decimal separator as a dot
5. Convert to numeric value

Return ONLY a valid JSON object in this exact format:
{
  "merchantName": "string",
  "date": "YYYY-MM-DD",
  "items": [
    {"name": "string", "price": number, "quantity": number}
  ],
  "totalAmount": number
}

Important:
- Return ONLY the JSON, no markdown, no explanations
- If you cannot determine a value, make your best estimate
- Never return null for required fields
- Use today's date (${getCurrentDate()}) if no date is visible
- Price should be a positive number
- Quantity should be at least 1
- Return prices and total as plain numbers (e.g., 1234.56), not formatted strings
        """.trimIndent()
    }

    private fun parseResponse(responseText: String): ReceiptData {
        // Extract JSON from response (in case there's any markdown or extra text)
        val jsonPattern = """\{[\s\S]*\}""".toRegex()
        val jsonMatch = jsonPattern.find(responseText)
        val jsonString = jsonMatch?.value ?: responseText

        val geminiResponse = json.decodeFromString<GeminiReceiptResponse>(jsonString)

        return ReceiptData(
            merchantName = geminiResponse.merchantName,
            date = parseDate(geminiResponse.date),
            items = geminiResponse.items.map { item ->
                ReceiptItem(
                    name = item.name,
                    price = item.price,
                    quantity = item.quantity.coerceAtLeast(1)
                )
            },
            totalAmount = geminiResponse.totalAmount,
            confidenceScore = 0.9f, // Gemini is generally confident
            rawText = responseText
        )
    }

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    private fun parseDate(dateString: String): Long {
        val formats = listOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.US),
            SimpleDateFormat("yyyy/MM/dd", Locale.US),
            SimpleDateFormat("dd/MM/yyyy", Locale.US),
            SimpleDateFormat("MM/dd/yyyy", Locale.US)
        )

        for (format in formats) {
            try {
                val date = format.parse(dateString)
                if (date != null) return date.time
            } catch (e: Exception) {
                continue
            }
        }

        return System.currentTimeMillis()
    }
}

@Serializable
private data class GeminiReceiptResponse(
    val merchantName: String,
    val date: String,
    val items: List<GeminiReceiptItem>,
    val totalAmount: Double
)

@Serializable
private data class GeminiReceiptItem(
    val name: String,
    val price: Double,
    val quantity: Int = 1
)
