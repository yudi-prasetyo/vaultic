package com.vaultic.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vaultic.data.model.Currency
import com.vaultic.data.model.formatAmount
import com.vaultic.ui.components.StatCard
import com.vaultic.ui.components.TransactionCard
import com.vaultic.ui.components.TransactionDetailBottomSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val currency by viewModel.currency.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Income", "Expenses")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingContent(modifier = Modifier.padding(padding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                StatsSection(uiState = uiState, currency = currency)
                
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                
                ChartSection(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    incomeData = uiState.dailyIncomeData,
                    expenseData = uiState.dailyExpenseData,
                    currency = currency
                )
                
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                
                TransactionsSection(
                    transactions = uiState.recentTransactions,
                    currency = currency,
                    onDeleteExpense = { expense ->
                        viewModel.deleteExpense(expense)
                    },
                    onDeleteIncome = { income ->
                        viewModel.deleteIncome(income)
                    }
                )
            }
        }
        
        LaunchedEffect(uiState.error) {
            uiState.error?.let {
                scope.launch {
                    snackbarHostState.showSnackbar(it)
                }
            }
        }
    }
}

@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun StatsSection(uiState: DashboardUiState, currency: Currency) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Total Income",
                amount = uiState.totalIncome,
                color = com.vaultic.ui.theme.IncomeGreen,
                currency = currency,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Total Expenses",
                amount = uiState.totalExpenses,
                color = com.vaultic.ui.theme.ExpenseRed,
                currency = currency,
                modifier = Modifier.weight(1f)
            )
        }
        
        StatCard(
            title = "Balance",
            amount = uiState.balance,
            color = if (uiState.balance >= 0) {
                com.vaultic.ui.theme.BalanceBlue
            } else {
                com.vaultic.ui.theme.ExpenseRed
            },
            currency = currency,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ChartSection(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    incomeData: List<com.vaultic.data.model.MonthlyEntry>,
    expenseData: List<com.vaultic.data.model.MonthlyEntry>,
    currency: Currency
) {
    val tabs = listOf("Income", "Expenses")
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { onTabSelected(index) },
                    text = { Text(title) }
                )
            }
        }
        
        when (selectedTab) {
            0 -> SimpleBarChart(
                data = incomeData,
                color = com.vaultic.ui.theme.IncomeGreen,
                currency = currency
            )
            1 -> SimpleBarChart(
                data = expenseData,
                color = com.vaultic.ui.theme.ExpenseRed,
                currency = currency
            )
        }
    }
}

@Composable
fun SimpleBarChart(
    data: List<com.vaultic.data.model.MonthlyEntry>,
    color: androidx.compose.ui.graphics.Color,
    currency: Currency
) {
    if (data.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No data available",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        val maxAmount = data.maxOfOrNull { it.amount } ?: 1.0
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                data.take(6).forEach { entry ->
                    val barHeightPercent = if (maxAmount > 0) {
                        (entry.amount / maxAmount).toFloat()
                    } else 0f
                    
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = formatAmount(entry.amount, currency),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(barHeightPercent.coerceAtLeast(0.05f))
                                .background(
                                    color = color,
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                                )
                        )
                        Text(
                            text = entry.month,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionsSection(
    transactions: List<com.vaultic.data.model.Transaction>,
    currency: Currency,
    onDeleteExpense: (com.vaultic.data.model.Expense) -> Unit,
    onDeleteIncome: (com.vaultic.data.model.Income) -> Unit
) {
    var selectedTransaction by remember { mutableStateOf<com.vaultic.data.model.Transaction?>(null) }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Recent Transactions",
            style = MaterialTheme.typography.titleLarge
        )
        
        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "No transactions yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Start by scanning a receipt or adding income!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                transactions.forEach { transaction ->
                    TransactionCard(
                        transaction = transaction,
                        currency = currency,
                        onClick = { selectedTransaction = transaction }
                    )
                }
            }
        }
    }
    
    // Show bottom sheet when transaction is selected
    selectedTransaction?.let { transaction ->
        TransactionDetailBottomSheet(
            transaction = transaction,
            currency = currency,
            onDelete = {
                if (transaction.type == com.vaultic.data.model.TransactionType.EXPENSE) {
                    onDeleteExpense(com.vaultic.data.model.Expense(
                        id = transaction.id,
                        merchantName = transaction.title,
                        date = transaction.date,
                        items = transaction.details ?: "",
                        totalAmount = transaction.amount
                    ))
                } else {
                    onDeleteIncome(com.vaultic.data.model.Income(
                        id = transaction.id,
                        amount = transaction.amount,
                        source = transaction.title,
                        date = transaction.date,
                        notes = transaction.details
                    ))
                }
                selectedTransaction = null
            },
            onDismiss = { selectedTransaction = null }
        )
    }
}
