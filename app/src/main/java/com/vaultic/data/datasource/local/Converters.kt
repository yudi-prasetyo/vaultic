package com.vaultic.data.datasource.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vaultic.data.model.ReceiptItem

class Converters {

    private val gson = Gson()
    
    @TypeConverter
    fun fromReceiptItemList(items: List<ReceiptItem>): String {
        return gson.toJson(items)
    }
    
    @TypeConverter
    fun toReceiptItemList(json: String): List<ReceiptItem> {
        val type = object : TypeToken<List<ReceiptItem>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
}
