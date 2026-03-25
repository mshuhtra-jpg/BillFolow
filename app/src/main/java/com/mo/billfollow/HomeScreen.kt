package com.mo.billfollow

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.min

private enum class DialogMode {
    ADD, EDIT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val incomes = remember { mutableStateListOf<IncomeItem>() }
    val expenses = remember { mutableStateListOf<ExpenseItem>() }
    val subscriptions = remember { mutableStateListOf<SubscriptionItem>() }

    var loaded by remember { mutableStateOf(false) }

    var showIncomeDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    var incomeDialogMode by remember { mutableStateOf(DialogMode.ADD) }
    var expenseDialogMode by remember { mutableStateOf(DialogMode.ADD) }
    var subscriptionDialogMode by remember { mutableStateOf(DialogMode.ADD) }

    var editingIncomeIndex by remember { mutableStateOf(-1) }
    var editingExpenseIndex by remember { mutableStateOf(-1) }
    var editingSubscriptionIndex by remember { mutableStateOf(-1) }

    var incomeName by remember { mutableStateOf("") }
    var incomeAmount by remember { mutableStateOf("") }

    var expenseName by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }
    var expenseDueText by remember { mutableStateOf("") }

    var subscriptionName by remember { mutableStateOf("") }
    var subscriptionAmount by remember { mutableStateOf("") }
    var subscriptionDueText by remember { mutableStateOf("") }

    var scannedReceiptUri by remember { mutableStateOf<Uri?>(null) }
    var showReceiptReviewDialog by remember { mutableStateOf(false) }
    var scannedStoreName by remember { mutableStateOf("") }
    var scannedTotalAmount by remember { mutableStateOf("") }
    var scannedFullText by remember { mutableStateOf("") }
    var scannedDueText by remember { mutableStateOf("Scanned receipt") }

    val receiptImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scannedReceiptUri = uri
            scope.launch {
                try {
                    val result = ReceiptScanner.scanReceiptFromUri(context, uri)
                    scannedStoreName = result.storeName
                    scannedTotalAmount = result.totalAmount?.toString() ?: ""
                    scannedFullText = result.fullText
                    scannedDueText = "Scanned receipt"
                    showReceiptReviewDialog = true
                } catch (e: Exception) {
                    scannedStoreName = "Scan failed"
                    scannedTotalAmount = ""
                    scannedFullText = e.message ?: "Could not read receipt"
                    scannedDueText = "Scanned receipt"
                    showReceiptReviewDialog = true
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        incomes.clear()
        incomes.addAll(StorageManager.loadIncomes(context))

        expenses.clear()
        expenses.addAll(StorageManager.loadExpenses(context))

        subscriptions.clear()
        subscriptions.addAll(StorageManager.loadSubscriptions(context))

        loaded = true
    }

    val totalIncome = incomes.sumOf { it.amount }
    val totalExpenses = expenses.sumOf { it.amount } + subscriptions.sumOf { it.amount }
    val balance = totalIncome - totalExpenses

    val chartEntries = buildList {
        expenses.forEach { add(it.name to it.amount) }
        subscriptions.forEach { add(it.name to it.amount) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expense Manager") }
            )
        },
        containerColor = Color(0xFFF3F8FF)
    ) { innerPadding ->
        if (!loaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryCard(
                        title = "Monthly Income",
                        value = "$${formatMoney(totalIncome)}",
                        color = Color(0xFF1E88E5),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Expenses",
                        value = "$${formatMoney(totalExpenses)}",
                        color = Color(0xFFE53935),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Remaining Balance",
                        value = "$${formatMoney(balance)}",
                        color = if (balance >= 0) Color(0xFF43A047) else Color(0xFFB71C1C),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Total Expenses",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DonutChart(
                                values = chartEntries.map { it.second },
                                centerText = "$${formatMoney(totalExpenses)}",
                                modifier = Modifier.size(150.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                if (chartEntries.isEmpty()) {
                                    Text(
                                        text = "No expense data yet",
                                        color = Color.Gray
                                    )
                                } else {
                                    chartEntries.take(5).forEachIndexed { index, entry ->
                                        LegendRow(
                                            color = chartColors[index % chartColors.size],
                                            label = entry.first,
                                            value = "$${formatMoney(entry.second)}"
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SectionCard(
                    title = "Subscriptions",
                    total = subscriptions.sumOf { it.amount }
                ) {
                    if (subscriptions.isEmpty()) {
                        EmptyState("No subscriptions added")
                    } else {
                        subscriptions.forEachIndexed { index, item ->
                            EditableRowCard(
                                title = item.name,
                                subtitle = item.dueText.ifBlank { "No due date" },
                                amount = item.amount,
                                iconText = "📦",
                                onEdit = {
                                    subscriptionDialogMode = DialogMode.EDIT
                                    editingSubscriptionIndex = index
                                    subscriptionName = item.name
                                    subscriptionAmount = item.amount.toString()
                                    subscriptionDueText = item.dueText
                                    showSubscriptionDialog = true
                                },
                                onDelete = {
                                    subscriptions.removeAt(index)
                                    StorageManager.saveSubscriptions(context, subscriptions)
                                }
                            )
                            if (index != subscriptions.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SectionCard(
                    title = "Bills & Expenses",
                    total = expenses.sumOf { it.amount }
                ) {
                    if (expenses.isEmpty()) {
                        EmptyState("No expenses added")
                    } else {
                        expenses.forEachIndexed { index, item ->
                            EditableRowCard(
                                title = item.name,
                                subtitle = item.dueText.ifBlank { "No due date" },
                                amount = item.amount,
                                iconText = "💡",
                                onEdit = {
                                    expenseDialogMode = DialogMode.EDIT
                                    editingExpenseIndex = index
                                    expenseName = item.name
                                    expenseAmount = item.amount.toString()
                                    expenseDueText = item.dueText
                                    showExpenseDialog = true
                                },
                                onDelete = {
                                    expenses.removeAt(index)
                                    StorageManager.saveExpenses(context, expenses)
                                }
                            )
                            if (index != expenses.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SectionCard(
                    title = "Income Items",
                    total = totalIncome
                ) {
                    if (incomes.isEmpty()) {
                        EmptyState("No income added")
                    } else {
                        incomes.forEachIndexed { index, item ->
                            EditableRowCard(
                                title = item.name,
                                subtitle = "Income",
                                amount = item.amount,
                                iconText = "💵",
                                onEdit = {
                                    incomeDialogMode = DialogMode.EDIT
                                    editingIncomeIndex = index
                                    incomeName = item.name
                                    incomeAmount = item.amount.toString()
                                    showIncomeDialog = true
                                },
                                onDelete = {
                                    incomes.removeAt(index)
                                    StorageManager.saveIncomes(context, incomes)
                                }
                            )
                            if (index != incomes.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            incomeDialogMode = DialogMode.ADD
                            editingIncomeIndex = -1
                            incomeName = ""
                            incomeAmount = ""
                            showIncomeDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
                    ) {
                        Text("Add Income")
                    }

                    Button(
                        onClick = {
                            expenseDialogMode = DialogMode.ADD
                            editingExpenseIndex = -1
                            expenseName = ""
                            expenseAmount = ""
                            expenseDueText = ""
                            showExpenseDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
                    ) {
                        Text("Add Expense")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        subscriptionDialogMode = DialogMode.ADD
                        editingSubscriptionIndex = -1
                        subscriptionName = ""
                        subscriptionAmount = ""
                        subscriptionDueText = ""
                        showSubscriptionDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                ) {
                    Text("Add Subscription")
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        receiptImagePicker.launch("image/*")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
                ) {
                    Text("Scan Receipt")
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showIncomeDialog) {
        EditIncomeDialog(
            title = if (incomeDialogMode == DialogMode.ADD) "Add Income" else "Edit Income",
            name = incomeName,
            amount = incomeAmount,
            onNameChange = { incomeName = it },
            onAmountChange = { incomeAmount = it },
            onDismiss = { showIncomeDialog = false },
            onSave = {
                val value = incomeAmount.toDoubleOrNull()
                if (incomeName.isNotBlank() && value != null) {
                    if (incomeDialogMode == DialogMode.ADD) {
                        incomes.add(IncomeItem(incomeName, value))
                    } else if (editingIncomeIndex in incomes.indices) {
                        incomes[editingIncomeIndex] = IncomeItem(incomeName, value)
                    }
                    StorageManager.saveIncomes(context, incomes)
                    showIncomeDialog = false
                }
            }
        )
    }

    if (showExpenseDialog) {
        EditExpenseDialog(
            title = if (expenseDialogMode == DialogMode.ADD) "Add Expense" else "Edit Expense",
            name = expenseName,
            amount = expenseAmount,
            dueText = expenseDueText,
            onNameChange = { expenseName = it },
            onAmountChange = { expenseAmount = it },
            onDueTextChange = { expenseDueText = it },
            onDismiss = { showExpenseDialog = false },
            onSave = {
                val value = expenseAmount.toDoubleOrNull()
                if (expenseName.isNotBlank() && value != null) {
                    val item = ExpenseItem(expenseName, value, expenseDueText)
                    if (expenseDialogMode == DialogMode.ADD) {
                        expenses.add(item)
                    } else if (editingExpenseIndex in expenses.indices) {
                        expenses[editingExpenseIndex] = item
                    }
                    StorageManager.saveExpenses(context, expenses)
                    showExpenseDialog = false
                }
            }
        )
    }

    if (showSubscriptionDialog) {
        EditSubscriptionDialog(
            title = if (subscriptionDialogMode == DialogMode.ADD) "Add Subscription" else "Edit Subscription",
            name = subscriptionName,
            amount = subscriptionAmount,
            dueText = subscriptionDueText,
            onNameChange = { subscriptionName = it },
            onAmountChange = { subscriptionAmount = it },
            onDueTextChange = { subscriptionDueText = it },
            onDismiss = { showSubscriptionDialog = false },
            onSave = {
                val value = subscriptionAmount.toDoubleOrNull()
                if (subscriptionName.isNotBlank() && value != null) {
                    val item = SubscriptionItem(subscriptionName, value, subscriptionDueText)
                    if (subscriptionDialogMode == DialogMode.ADD) {
                        subscriptions.add(item)
                    } else if (editingSubscriptionIndex in subscriptions.indices) {
                        subscriptions[editingSubscriptionIndex] = item
                    }
                    StorageManager.saveSubscriptions(context, subscriptions)
                    showSubscriptionDialog = false
                }
            }
        )
    }

    if (showReceiptReviewDialog) {
        ReceiptReviewDialog(
            storeName = scannedStoreName,
            amount = scannedTotalAmount,
            dueText = scannedDueText,
            fullText = scannedFullText,
            onStoreNameChange = { scannedStoreName = it },
            onAmountChange = { scannedTotalAmount = it },
            onDueTextChange = { scannedDueText = it },
            onDismiss = { showReceiptReviewDialog = false },
            onSave = {
                val value = scannedTotalAmount.toDoubleOrNull()
                if (scannedStoreName.isNotBlank() && value != null) {
                    expenses.add(
                        ExpenseItem(
                            name = scannedStoreName,
                            amount = value,
                            dueText = scannedDueText
                        )
                    )
                    StorageManager.saveExpenses(context, expenses)
                    showReceiptReviewDialog = false
                }
            }
        )
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = title, color = Color.White)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    total: Double,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1565C0))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$${formatMoney(total)}/mo",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(modifier = Modifier.padding(12.dp)) {
                content()
            }
        }
    }
}

@Composable
fun EditableRowCard(
    title: String,
    subtitle: String,
    amount: Double,
    iconText: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Color(0xFFDCEBFF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(iconText)
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = Color.Gray)
        }

        Text(
            text = "$${formatMoney(amount)}/mo",
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.width(8.dp))

        TextButton(onClick = onEdit) {
            Text("Edit")
        }

        TextButton(onClick = onDelete) {
            Text("Delete", color = Color.Red)
        }
    }
}

@Composable
fun EmptyState(text: String) {
    Text(
        text = text,
        color = Color.Gray,
        modifier = Modifier.padding(6.dp)
    )
}

@Composable
fun EditIncomeDialog(
    title: String,
    name: String,
    amount: String,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Income name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EditExpenseDialog(
    title: String,
    name: String,
    amount: String,
    dueText: String,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDueTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Expense name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = dueText,
                    onValueChange = onDueTextChange,
                    label = { Text("Due text") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EditSubscriptionDialog(
    title: String,
    name: String,
    amount: String,
    dueText: String,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDueTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Subscription name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = { Text("Monthly amount") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = dueText,
                    onValueChange = onDueTextChange,
                    label = { Text("Due text") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ReceiptReviewDialog(
    storeName: String,
    amount: String,
    dueText: String,
    fullText: String,
    onStoreNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDueTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scanned Receipt") },
        text = {
            Column {
                OutlinedTextField(
                    value = storeName,
                    onValueChange = onStoreNameChange,
                    label = { Text("Store name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = { Text("Total amount") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = dueText,
                    onValueChange = onDueTextChange,
                    label = { Text("Note / due text") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Detected text:",
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = fullText.take(500),
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DonutChart(
    values: List<Double>,
    centerText: String,
    modifier: Modifier = Modifier
) {
    val total = values.sum()
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = size.minDimension * 0.18f
            val diameter = min(size.width, size.height)
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )
            val arcSize = Size(diameter, diameter)

            if (total <= 0.0) {
                drawArc(
                    color = Color.LightGray,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            } else {
                var startAngle = -90f
                values.forEachIndexed { index, value ->
                    val sweep = ((value / total) * 360f).toFloat()
                    drawArc(
                        color = chartColors[index % chartColors.size],
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Total")
            Text(centerText, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LegendRow(
    color: Color,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, fontWeight = FontWeight.SemiBold)
            Text(text = value, color = Color.Gray)
        }
    }
}

private val chartColors = listOf(
    Color(0xFFE53935),
    Color(0xFFFFB300),
    Color(0xFF1E88E5),
    Color(0xFF43A047),
    Color(0xFF8E24AA),
    Color(0xFFFB8C00)
)

fun formatMoney(value: Double): String {
    val text = String.format("%.2f", value)
    return if (text.endsWith(".00")) text.dropLast(3) else text
}