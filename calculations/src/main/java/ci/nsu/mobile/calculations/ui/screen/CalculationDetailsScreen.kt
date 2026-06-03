package ci.nsu.mobile.calculations.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ci.nsu.mobile.domain.models.DepositCalculation
import java.text.SimpleDateFormat
import java.util.*

/**
 * Экран с детальной информацией о расчёте вклада.
 * Показывает полную информацию о выбранном расчёте.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationDetailsScreen(
    calculation: DepositCalculation,
    onDelete: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали расчёта") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    // Кнопка удаления
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить")
                    }
                    // Кнопка поделиться (опционально)
                    IconButton(onClick = {
                        shareCalculation(context, calculation)
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Поделиться")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Заголовок с датой
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Информация о расчёте",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatFullDate(calculation.calculationDate),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Исходные данные
            InfoSection(
                title = "📊 Исходные данные",
                items = listOf(
                    "Начальная сумма" to "${DepositCalculator.formatAmount(calculation.initialAmount)} ₽",
                    "Срок" to "${calculation.periodMonths} месяцев (${calculation.periodMonths / 12} лет ${calculation.periodMonths % 12} мес)",
                    "Процентная ставка" to "${calculation.interestRate}% годовых"
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Пополнение (если есть)
            calculation.monthlyTopUp?.let { topUp ->
                InfoSection(
                    title = "➕ Ежемесячное пополнение",
                    items = listOf(
                        "Сумма пополнения" to "${DepositCalculator.formatAmount(topUp)} ₽/мес",
                        "Общая сумма пополнений" to "${DepositCalculator.formatAmount(topUp * calculation.periodMonths)} ₽"
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Результаты
            InfoSection(
                title = "💰 Результаты",
                items = listOf(
                    "Итоговая сумма" to "${DepositCalculator.formatAmount(calculation.finalAmount)} ₽",
                    "Заработанные проценты" to "${DepositCalculator.formatAmount(calculation.interestEarned)} ₽",
                    "Эффективная доходность" to "${calculateEffectiveYield(calculation)}%"
                ),
                highlightIndex = 0
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Кнопка удаления
            OutlinedButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Удалить расчёт")
            }
        }
    }

    // Диалог подтверждения удаления
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить расчёт?") },
            text = {
                Text("Это действие нельзя отменить. Расчёт будет удалён навсегда.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

/**
 * Секция с группированной информацией
 */
@Composable
private fun InfoSection(
    title: String,
    items: List<Pair<String, String>>,
    highlightIndex: Int = -1,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            items.forEachIndexed { index, (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = value,
                        style = if (index == highlightIndex) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = if (index == highlightIndex) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
                if (index < items.size - 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

/**
 * Рассчитывает эффективную доходность в процентах годовых
 */
private fun calculateEffectiveYield(calculation: DepositCalculation): String {
    val years = calculation.periodMonths / 12.0
    if (years <= 0) return "0.00"

    val totalTopUp = (calculation.monthlyTopUp ?: 0.0) * calculation.periodMonths
    val netProfit = calculation.interestEarned
    val averageCapital = calculation.initialAmount + totalTopUp / 2

    if (averageCapital <= 0) return "0.00"

    val effectiveYield = (netProfit / averageCapital / years) * 100
    return String.format("%.2f", effectiveYield)
}

/**
 * Форматирует полную дату и время
 */
private fun formatFullDate(timestamp: Long): String {
    val format = SimpleDateFormat("dd MMMM yyyy, HH:mm:ss", Locale("ru"))
    return format.format(Date(timestamp))
}

/**
 * Шеринг результата расчёта
 */
private fun shareCalculation(context: android.content.Context, calculation: DepositCalculation) {
    val shareText = buildString {
        appendLine("📊 Расчёт вклада")
        appendLine()
        appendLine("Начальная сумма: ${DepositCalculator.formatAmount(calculation.initialAmount)} ₽")
        appendLine("Срок: ${calculation.periodMonths} месяцев")
        appendLine("Процентная ставка: ${calculation.interestRate}%")
        calculation.monthlyTopUp?.let {
            appendLine("Ежемесячное пополнение: ${DepositCalculator.formatAmount(it)} ₽")
        }
        appendLine()
        appendLine("💰 ИТОГОВАЯ СУММА: ${DepositCalculator.formatAmount(calculation.finalAmount)} ₽")
        appendLine("📈 Заработанные проценты: ${DepositCalculator.formatAmount(calculation.interestEarned)} ₽")
        appendLine()
        appendLine("Дата расчёта: ${formatFullDate(calculation.calculationDate)}")
    }

    val intent = android.content.Intent().apply {
        action = android.content.Intent.ACTION_SEND
        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
        type = "text/plain"
    }

    context.startActivity(android.content.Intent.createChooser(intent, "Поделиться расчётом"))
}