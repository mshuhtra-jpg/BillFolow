package com.mo.billfollow

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MoneyItem(
    val name: String,
    val amount: Double,
    val dueText: String = "",
    val type: String
)

@Composable
fun HomeScreen() {
    var selectedTab by remember { mutableStateOf("home") }

    val incomeItems = remember { mutableStateListOf<MoneyItem>() }
    val expenseItems = remember { mutableStateListOf<MoneyItem>() }
    val subscriptionItems = remember { mutableStateListOf<MoneyItem>() }

    var showDialog by remember { mutableStateOf(false) }
    var dialogType by remember { mutableStateOf("income") }
    var editIndex by remember { mutableStateOf<Int?>(null) }

    var darkMode by remember { mutableStateOf(false) }
    var selectedCurrency by remember { mutableStateOf("USD") }

    val totalIncome = incomeItems.sumOf { it.amount }
    val totalExpenses = expenseItems.sumOf { it.amount } + subscriptionItems.sumOf { it.amount }
    val balance = totalIncome - totalExpenses

    Scaffold(
        containerColor = if (darkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC),
        bottomBar = {
            BottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { padding ->

        when (selectedTab) {
            "home" -> HomeContent(
                padding = padding,
                incomeItems = incomeItems,
                expenseItems = expenseItems,
                subscriptionItems = subscriptionItems,
                totalIncome = totalIncome,
                totalExpenses = totalExpenses,
                balance = balance,
                currency = selectedCurrency,
                darkMode = darkMode,
                onAddIncome = {
                    dialogType = "income"
                    editIndex = null
                    showDialog = true
                },
                onAddExpense = {
                    dialogType = "expense"
                    editIndex = null
                    showDialog = true
                },
                onAddSubscription = {
                    dialogType = "subscription"
                    editIndex = null
                    showDialog = true
                },
                onEditIncome = {
                    dialogType = "income"
                    editIndex = it
                    showDialog = true
                },
                onEditExpense = {
                    dialogType = "expense"
                    editIndex = it
                    showDialog = true
                },
                onEditSubscription = {
                    dialogType = "subscription"
                    editIndex = it
                    showDialog = true
                }
            )

            "transactions" -> TransactionsScreen(
                padding = padding,
                incomeItems = incomeItems,
                expenseItems = expenseItems,
                subscriptionItems = subscriptionItems,
                currency = selectedCurrency,
                darkMode = darkMode
            )

            "reports" -> ReportsScreen(
                padding = padding,
                expenseItems = expenseItems,
                subscriptionItems = subscriptionItems,
                totalIncome = totalIncome,
                totalExpenses = totalExpenses,
                balance = balance,
                currency = selectedCurrency,
                darkMode = darkMode
            )

            "more" -> MoreScreen(
                padding = padding,
                darkMode = darkMode,
                onDarkModeChange = { darkMode = it },
                selectedCurrency = selectedCurrency,
                onCurrencyChange = { selectedCurrency = it }
            )
        }
    }

    if (showDialog) {
        val currentItem = when (dialogType) {
            "income" -> editIndex?.let { incomeItems.getOrNull(it) }
            "expense" -> editIndex?.let { expenseItems.getOrNull(it) }
            "subscription" -> editIndex?.let { subscriptionItems.getOrNull(it) }
            else -> null
        }

        AddEditDialog(
            type = dialogType,
            currentItem = currentItem,
            onCancel = {
                showDialog = false
                editIndex = null
            },
            onSave = { item ->
                when (dialogType) {
                    "income" -> {
                        if (editIndex == null) incomeItems.add(item)
                        else incomeItems[editIndex!!] = item
                    }

                    "expense" -> {
                        if (editIndex == null) expenseItems.add(item)
                        else expenseItems[editIndex!!] = item
                    }

                    "subscription" -> {
                        if (editIndex == null) subscriptionItems.add(item)
                        else subscriptionItems[editIndex!!] = item
                    }
                }

                showDialog = false
                editIndex = null
            }
        )
    }
}

fun moneyText(currency: String, amount: Double): String {
    return when (currency) {
        "SAR" -> "${amount.toInt()} SAR"
        "YER" -> "${amount.toInt()} YER"
        else -> "$${amount.toInt()}"
    }
}

@Composable
fun HomeContent(
    padding: PaddingValues,
    incomeItems: SnapshotStateList<MoneyItem>,
    expenseItems: SnapshotStateList<MoneyItem>,
    subscriptionItems: SnapshotStateList<MoneyItem>,
    totalIncome: Double,
    totalExpenses: Double,
    balance: Double,
    currency: String,
    darkMode: Boolean,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onAddSubscription: () -> Unit,
    onEditIncome: (Int) -> Unit,
    onEditExpense: (Int) -> Unit,
    onEditSubscription: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item { TopHeader(darkMode) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    title = "Monthly Income",
                    amount = moneyText(currency, totalIncome),
                    icon = Icons.Default.AccountBalanceWallet,
                    startColor = Color(0xFF2F80ED),
                    endColor = Color(0xFF73C2FB),
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Total Expenses",
                    amount = moneyText(currency, totalExpenses),
                    icon = Icons.Default.ArrowDownward,
                    startColor = Color(0xFF7C3AED),
                    endColor = Color(0xFFC4B5FD),
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Remaining Balance",
                    amount = moneyText(currency, balance),
                    icon = Icons.Default.AccountBalanceWallet,
                    startColor = Color(0xFF10B981),
                    endColor = Color(0xFF5EEAD4),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            TotalExpensesCard(
                totalExpenses = totalExpenses,
                currency = currency
            )
        }

        item {
            ItemSection(
                title = "Subscriptions",
                total = subscriptionItems.sumOf { it.amount },
                items = subscriptionItems,
                color = Color(0xFF7C3AED),
                icon = Icons.Default.CalendarMonth,
                emptyText = "No subscriptions added",
                currency = currency,
                onEdit = onEditSubscription,
                onDelete = { subscriptionItems.removeAt(it) }
            )
        }

        item {
            ItemSection(
                title = "Bills & Expenses",
                total = expenseItems.sumOf { it.amount },
                items = expenseItems,
                color = Color(0xFFFF5722),
                icon = Icons.Default.Receipt,
                emptyText = "No expenses added",
                currency = currency,
                onEdit = onEditExpense,
                onDelete = { expenseItems.removeAt(it) }
            )
        }

        item {
            ItemSection(
                title = "Income Items",
                total = incomeItems.sumOf { it.amount },
                items = incomeItems,
                color = Color(0xFF10B981),
                icon = Icons.Default.AttachMoney,
                emptyText = "No income added",
                currency = currency,
                onEdit = onEditIncome,
                onDelete = { incomeItems.removeAt(it) }
            )
        }

        item {
            Text(
                text = "Quick Actions",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = if (darkMode) Color.White else Color(0xFF0F172A)
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionButton(
                    title = "Add Income",
                    icon = Icons.Default.Add,
                    color = Color(0xFF2563EB),
                    background = Color(0xFFEAF2FF),
                    modifier = Modifier.weight(1f),
                    onClick = onAddIncome
                )

                ActionButton(
                    title = "Add Expense",
                    icon = Icons.Default.Add,
                    color = Color(0xFF059669),
                    background = Color(0xFFEAFBF3),
                    modifier = Modifier.weight(1f),
                    onClick = onAddExpense
                )
            }
        }

        item {
            ActionButton(
                title = "Add Subscription",
                icon = Icons.Default.CalendarMonth,
                color = Color(0xFF7C3AED),
                background = Color(0xFFF5ECFF),
                modifier = Modifier.fillMaxWidth(),
                onClick = onAddSubscription
            )
        }

        item {
            ActionButton(
                title = "Scan Receipt",
                icon = Icons.Default.CameraAlt,
                color = Color(0xFFDB2777),
                background = Color(0xFFFFEDF6),
                modifier = Modifier.fillMaxWidth(),
                onClick = {}
            )
        }
    }
}

@Composable
fun TopHeader(darkMode: Boolean) {
    val textColor = if (darkMode) Color.White else Color(0xFF0F172A)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(30.dp)
        )

        Spacer(Modifier.width(20.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Expense Manager",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            Text(
                text = "Take control of your finances ✨",
                fontSize = 14.sp,
                color = Color(0xFF64748B)
            )
        }

        Icon(
            imageVector = Icons.Default.NotificationsNone,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(28.dp)
        )

        Spacer(Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(45.dp)
                .background(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF60A5FA), Color(0xFF7C3AED))
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White
            )
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    amount: String,
    icon: ImageVector,
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(145.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(startColor, endColor)))
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = startColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = amount,
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Text(
                    text = "This month",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TotalExpensesCard(
    totalExpenses: Double,
    currency: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(245.dp)
            .shadow(7.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Total Expenses",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            Spacer(Modifier.height(22.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                DonutChart(
                    total = totalExpenses,
                    modifier = Modifier.size(140.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total", color = Color(0xFF64748B))
                        Text(
                            text = moneyText(currency, totalExpenses),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }
                }

                Spacer(Modifier.width(28.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = Color(0xFF7C3AED),
                        modifier = Modifier.size(42.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = if (totalExpenses == 0.0) "No expense data yet" else "Expense data updated",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = if (totalExpenses == 0.0)
                            "Start adding your expenses\nto see insights here."
                        else
                            "Your expenses are now\nbeing calculated.",
                        fontSize = 14.sp,
                        color = Color(0xFF64748B),
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DonutChart(
    total: Double,
    modifier: Modifier = Modifier,
    centerContent: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = Color(0xFFE5E7EB),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 26f)
            )

            if (total > 0) {
                drawArc(
                    color = Color(0xFF7C3AED),
                    startAngle = -90f,
                    sweepAngle = 280f,
                    useCenter = false,
                    style = Stroke(width = 26f)
                )
            }
        }

        centerContent()
    }
}

@Composable
fun ItemSection(
    title: String,
    total: Double,
    items: SnapshotStateList<MoneyItem>,
    color: Color,
    icon: ImageVector,
    emptyText: String,
    currency: String,
    onEdit: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(5.dp, RoundedCornerShape(26.dp)),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1D70C9))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Text(
                    text = "${moneyText(currency, total)}/mo",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }

            if (items.isEmpty()) {
                Text(
                    text = emptyText,
                    modifier = Modifier.padding(20.dp),
                    color = Color(0xFF64748B),
                    fontSize = 15.sp
                )
            } else {
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(color.copy(alpha = 0.13f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = color
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF0F172A),
                                maxLines = 1
                            )

                            Text(
                                text = if (item.dueText.isBlank()) "No due date" else item.dueText,
                                color = Color(0xFF64748B),
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }

                        Text(
                            text = "${moneyText(currency, item.amount)}/mo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF0F172A)
                        )

                        TextButton(onClick = { onEdit(index) }) {
                            Text("Edit", color = Color(0xFF7C3AED), fontSize = 13.sp)
                        }

                        TextButton(onClick = { onDelete(index) }) {
                            Text("Delete", color = Color.Red, fontSize = 13.sp)
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE5E7EB))
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    background: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(82.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = background),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Spacer(Modifier.width(10.dp))

            Text(
                text = title,
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun AddEditDialog(
    type: String,
    currentItem: MoneyItem?,
    onCancel: () -> Unit,
    onSave: (MoneyItem) -> Unit
) {
    var name by remember(currentItem) { mutableStateOf(currentItem?.name ?: "") }
    var amount by remember(currentItem) {
        mutableStateOf(currentItem?.amount?.toInt()?.toString() ?: "")
    }
    var dueText by remember(currentItem) { mutableStateOf(currentItem?.dueText ?: "") }

    val title = when (type) {
        "income" -> if (currentItem == null) "Add Income" else "Edit Income"
        "expense" -> if (currentItem == null) "Add Expense" else "Edit Expense"
        else -> if (currentItem == null) "Add Subscription" else "Edit Subscription"
    }

    val nameLabel = when (type) {
        "income" -> "Income name"
        "expense" -> "Expense name"
        else -> "Subscription name"
    }

    AlertDialog(
        onDismissRequest = onCancel,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(nameLabel) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (type != "income") {
                    OutlinedTextField(
                        value = dueText,
                        onValueChange = { dueText = it },
                        label = { Text("Due text") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val money = amount.toDoubleOrNull() ?: 0.0

                    if (name.isNotBlank() && money > 0) {
                        onSave(
                            MoneyItem(
                                name = name.trim(),
                                amount = money,
                                dueText = dueText.trim(),
                                type = type
                            )
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun TransactionsScreen(
    padding: PaddingValues,
    incomeItems: List<MoneyItem>,
    expenseItems: List<MoneyItem>,
    subscriptionItems: List<MoneyItem>,
    currency: String,
    darkMode: Boolean
) {
    val transactions = incomeItems + expenseItems + subscriptionItems

    LazyColumn(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Transactions",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = if (darkMode) Color.White else Color(0xFF0F172A)
            )
        }

        if (transactions.isEmpty()) {
            item {
                EmptyCard("No transactions yet")
            }
        } else {
            transactions.forEach { item ->
                item {
                    TransactionRow(item, currency)
                }
            }
        }
    }
}

@Composable
fun TransactionRow(
    item: MoneyItem,
    currency: String
) {
    val color = when (item.type) {
        "income" -> Color(0xFF10B981)
        "expense" -> Color(0xFFFF5722)
        else -> Color(0xFF7C3AED)
    }

    val icon = when (item.type) {
        "income" -> Icons.Default.AttachMoney
        "expense" -> Icons.Default.Receipt
        else -> Icons.Default.CalendarMonth
    }

    val sign = if (item.type == "income") "+" else "-"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Text(
                    text = item.type.replaceFirstChar { it.uppercase() },
                    color = Color(0xFF64748B)
                )
            }

            Text(
                text = "$sign${moneyText(currency, item.amount)}",
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }
    }
}

@Composable
fun ReportsScreen(
    padding: PaddingValues,
    expenseItems: List<MoneyItem>,
    subscriptionItems: List<MoneyItem>,
    totalIncome: Double,
    totalExpenses: Double,
    balance: Double,
    currency: String,
    darkMode: Boolean
) {
    val spendingItems = expenseItems + subscriptionItems
    val topItem = spendingItems.maxByOrNull { it.amount }

    LazyColumn(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Reports",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = if (darkMode) Color.White else Color(0xFF0F172A)
            )
        }

        item {
            ReportSummaryCard(
                totalIncome = totalIncome,
                totalExpenses = totalExpenses,
                balance = balance,
                currency = currency
            )
        }

        item {
            TopSpendingCard(
                topItem = topItem,
                currency = currency
            )
        }

        item {
            SpendingChartCard(
                spendingItems = spendingItems,
                currency = currency
            )
        }

        item {
            val message = if (balance < 0) {
                "Warning: You are spending more than your income."
            } else {
                "Good job: Your balance is positive."
            }

            EmptyCard(message)
        }
    }
}

@Composable
fun ReportSummaryCard(
    totalIncome: Double,
    totalExpenses: Double,
    balance: Double,
    currency: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(5.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Monthly Summary",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            ReportLine("Income", moneyText(currency, totalIncome), Color(0xFF10B981))
            ReportLine("Expenses", moneyText(currency, totalExpenses), Color(0xFFFF5722))
            ReportLine("Saved / Balance", moneyText(currency, balance), Color(0xFF2563EB))
        }
    }
}

@Composable
fun ReportLine(
    title: String,
    value: String,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun TopSpendingCard(
    topItem: MoneyItem?,
    currency: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(5.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color(0xFFFFEEE7), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = Color(0xFFFF5722)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Top Spending",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = topItem?.name ?: "No spending yet",
                    color = Color(0xFF64748B)
                )
            }

            Text(
                text = topItem?.let { moneyText(currency, it.amount) } ?: moneyText(currency, 0.0),
                color = Color(0xFFFF5722),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SpendingChartCard(
    spendingItems: List<MoneyItem>,
    currency: String
) {
    val maxAmount = spendingItems.maxOfOrNull { it.amount } ?: 0.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(5.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Spending Breakdown",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            if (spendingItems.isEmpty()) {
                Text(
                    text = "Add expenses to see your chart.",
                    color = Color(0xFF64748B)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    spendingItems.take(5).forEach { item ->
                        val percent = if (maxAmount == 0.0) 0f else (item.amount / maxAmount).toFloat()

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = moneyText(currency, item.amount),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(5.dp))

                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height((120 * percent).dp.coerceAtLeast(12.dp))
                                    .background(
                                        brush = Brush.verticalGradient(
                                            listOf(Color(0xFF7C3AED), Color(0xFFC4B5FD))
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = item.name.take(6),
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoreScreen(
    padding: PaddingValues,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    selectedCurrency: String,
    onCurrencyChange: (String) -> Unit
) {
    var showProfile by remember { mutableStateOf(false) }
    var showSecurity by remember { mutableStateOf(false) }
    var showCurrency by remember { mutableStateOf(false) }
    var showBackup by remember { mutableStateOf(false) }
    var showExport by remember { mutableStateOf(false) }

    var profileName by remember { mutableStateOf("") }
    var profileEmail by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "More",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = if (darkMode) Color.White else Color(0xFF0F172A)
            )
        }

        item {
            MoreRow(
                title = if (profileName.isBlank()) "Profile" else "Profile: $profileName",
                icon = Icons.Default.Person,
                onClick = { showProfile = true }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DarkMode,
                        contentDescription = null,
                        tint = Color(0xFF2563EB)
                    )

                    Spacer(Modifier.width(14.dp))

                    Text(
                        text = "Dark Mode",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = darkMode,
                        onCheckedChange = onDarkModeChange
                    )
                }
            }
        }

        item {
            MoreRow(
                title = "Security",
                icon = Icons.Default.Lock,
                onClick = { showSecurity = true }
            )
        }

        item {
            MoreRow(
                title = "Currency: $selectedCurrency",
                icon = Icons.Default.AttachMoney,
                onClick = { showCurrency = true }
            )
        }

        item {
            MoreRow(
                title = "Backup",
                icon = Icons.Default.CloudUpload,
                onClick = { showBackup = true }
            )
        }

        item {
            MoreRow(
                title = "Export PDF / Excel",
                icon = Icons.Default.FileDownload,
                onClick = { showExport = true }
            )
        }
    }

    if (showProfile) {
        ProfileDialog(
            currentName = profileName,
            currentEmail = profileEmail,
            onClose = { showProfile = false },
            onSave = { name, email ->
                profileName = name
                profileEmail = email
                showProfile = false
            }
        )
    }

    if (showSecurity) {
        SecurityDialog(
            onClose = { showSecurity = false }
        )
    }

    if (showBackup) {
        InfoDialog(
            title = "Backup",
            message = "Backup is ready as a project idea. Later, it can save data to local storage or cloud storage.",
            onClose = { showBackup = false }
        )
    }

    if (showExport) {
        InfoDialog(
            title = "Export",
            message = "Export is ready as a project idea. Later, it can generate PDF or Excel reports.",
            onClose = { showExport = false }
        )
    }

    if (showCurrency) {
        AlertDialog(
            onDismissRequest = { showCurrency = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Choose Currency") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            onCurrencyChange("USD")
                            showCurrency = false
                        }
                    ) {
                        Text("USD - Dollar")
                    }

                    TextButton(
                        onClick = {
                            onCurrencyChange("SAR")
                            showCurrency = false
                        }
                    ) {
                        Text("SAR - Saudi Riyal")
                    }

                    TextButton(
                        onClick = {
                            onCurrencyChange("YER")
                            showCurrency = false
                        }
                    ) {
                        Text("YER - Yemeni Riyal")
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
fun MoreRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF2563EB)
            )

            Spacer(Modifier.width(14.dp))

            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Composable
fun ProfileDialog(
    currentName: String,
    currentEmail: String,
    onClose: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var userName by remember { mutableStateOf(currentName) }
    var userEmail by remember { mutableStateOf(currentEmail) }

    AlertDialog(
        onDismissRequest = onClose,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Profile",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = userEmail,
                    onValueChange = { userEmail = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "This information is saved while the app is running.",
                    color = Color(0xFF64748B),
                    fontSize = 14.sp
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(userName, userEmail)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SecurityDialog(
    onClose: () -> Unit
) {
    var pinEnabled by remember { mutableStateOf(false) }
    var fingerprintEnabled by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onClose,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Security",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PIN Lock",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold
                    )

                    Switch(
                        checked = pinEnabled,
                        onCheckedChange = { pinEnabled = it }
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Fingerprint Lock",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold
                    )

                    Switch(
                        checked = fingerprintEnabled,
                        onCheckedChange = { fingerprintEnabled = it }
                    )
                }

                Text(
                    text = "These settings are saved while the app is running.",
                    color = Color(0xFF64748B),
                    fontSize = 14.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun InfoDialog(
    title: String,
    message: String,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        shape = RoundedCornerShape(28.dp),
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("OK")
            }
        }
    )
}

@Composable
fun EmptyCard(
    text: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(22.dp),
            fontSize = 16.sp,
            color = Color(0xFF64748B)
        )
    }
}

@Composable
fun BottomBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = selectedTab == "home",
            onClick = { onTabSelected("home") },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = selectedTab == "transactions",
            onClick = { onTabSelected("transactions") },
            icon = { Icon(Icons.Default.FormatListBulleted, contentDescription = null) },
            label = { Text("Transactions") }
        )

        NavigationBarItem(
            selected = selectedTab == "reports",
            onClick = { onTabSelected("reports") },
            icon = { Icon(Icons.Default.PieChart, contentDescription = null) },
            label = { Text("Reports") }
        )

        NavigationBarItem(
            selected = selectedTab == "more",
            onClick = { onTabSelected("more") },
            icon = { Icon(Icons.Default.MoreHoriz, contentDescription = null) },
            label = { Text("More") }
        )
    }
}