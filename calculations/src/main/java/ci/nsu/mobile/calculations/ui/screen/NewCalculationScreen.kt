package ci.nsu.mobile.calculations.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ci.nsu.mobile.domain.models.DepositCalculation
import java.text.SimpleDateFormat
import java.util.*

/**
 * Экран создания нового расчёта вклада.
 * Содержит двухэтапную форму:
 * 1. Ввод начальной суммы и срока
 * 2. Ввод ежемесячного пополнения и отображение результата
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewCalculationScreen(
    viewModel: NewCalculationViewModel,
    onCalculationSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // Эффект для очистки сообщения об успешном сохранении
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onCalculationSaved()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        when (uiState.step) {
            1 -> Step1Content(
                initialAmount = uiState.initialAmount,
                periodMonths = uiState.periodMonths,
                errorMessage = uiState.errorMessage,
                onInitialAmountChange = { viewModel.updateInitialAmount(it) },
                onPeriodMonthsChange = { viewModel.updatePeriodMonths(it) },
                onNextStep = { viewModel.goToStep2() }
            )

            2 -> Step2Content(
                initialAmount = uiState.initialAmountValue,
                periodMonths = uiState.periodMonthsValue,
                interestRate = uiState.interestRate,
                monthlyTopUp = uiState.monthlyTopUp,
                errorMessage = uiState.errorMessage,
                onMonthlyTopUpChange = { viewModel.updateMonthlyTopUp(it) },
                onCalculate = { viewModel.calculate() },
                onBack = { viewModel.goToStep1() },
                onClearError = { viewModel.clearError() }
            )

            3 -> Step3Content(
                calculation = uiState.calculationResult,
                isSaved = uiState.isSaved,
                errorMessage = uiState.errorMessage,
                onSave = { viewModel.saveCalculation(onCalculationSaved) },
                onNewCalculation = { viewModel.reset() },
                onClearError = { viewModel.clearError() }
            )
        }
    }
}

/**
 * Шаг 1: Ввод основных параметров
 */
@Composable
private fun Step1Content(
    initialAmount: String,
    periodMonths: String,
    errorMessage: String?,
    onInitialAmountChange: (String) -> Unit,
    onPeriodMonthsChange: (String) -> Unit,
    onNextStep: () -> Unit
) {
    Text(
        text = "Шаг 1: Основные параметры",
        style = MaterialTheme.typography.headlineSmall
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Введите сумму и срок вклада",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(24.dp))

    OutlinedTextField(
        value = initialAmount,
        onValueChange = onInitialAmountChange,
        label = { Text("Начальная сумма (₽)") },
        placeholder = { Text("Например: 10000") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        supportingText = {
            if (initialAmount.isNotBlank()) {
                Text("Сумма должна быть больше 0")
            }
        }
    )

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
        value = periodMonths,
        onValueChange = onPeriodMonthsChange,
        label = { Text("Срок (месяцев)") },
        placeholder = { Text("Например: 12") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        supportingText = {
            if (periodMonths.isNotBlank()) {
                Text("Срок должен быть больше 0")
            }
        }
    )

    if (errorMessage != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Text(
                text = errorMessage,
                modifier = Modifier.padding(12.dp),
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = onNextStep,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Далее")
    }
}

/**
 * Шаг 2: Ввод дополнительных параметров и расчёт
 */
@Composable
private fun Step2Content(
    initialAmount: Double,
    periodMonths: Int,
    interestRate: Double,
    monthlyTopUp: String,
    errorMessage: String?,
    onMonthlyTopUpChange: (String) -> Unit,
    onCalculate: () -> Unit,
    onBack: () -> Unit,
    onClearError: () -> Unit
) {
    Text(
        text = "Шаг 2: Дополнительные параметры",
        style = MaterialTheme.typography.headlineSmall
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Проверьте введённые данные и укажите пополнение",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Карточка с итогами первого шага
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Параметры вклада",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("💰 Начальная сумма: ${DepositCalculator.formatAmount(initialAmount)} ₽")
            Text("📅 Срок: $periodMonths месяцев")
            Text(
                text = "📈 Процентная ставка: $interestRate% годовых",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "ℹ️ Ставка определена автоматически на основе срока",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    OutlinedTextField(
        value = monthlyTopUp,
        onValueChange = onMonthlyTopUpChange,
        label = { Text("Ежемесячное пополнение (₽)") },
        placeholder = { Text("Необязательно, например: 5000") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        supportingText = {
            Text("Пополнение будет добавляться каждый месяц")
        }
    )

    if (errorMessage != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Text(
                text = errorMessage,
                modifier = Modifier.padding(12.dp),
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = {
            onClearError()
            onCalculate()
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Рассчитать")
    }

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedButton(
        onClick = onBack,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Назад")
    }
}

/**
 * Шаг 3: Отображение результата расчёта
 */
@Composable
private fun Step3Content(
    calculation: DepositCalculation?,
    isSaved: Boolean,
    errorMessage: String?,
    onSave: () -> Unit,
    onNewCalculation: () -> Unit,
    onClearError: () -> Unit
) {
    Text(
        text = "Результат расчёта",
        style = MaterialTheme.typography.headlineSmall
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Ознакомьтесь с результатами и сохраните расчёт",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(24.dp))

    if (calculation != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Исходные данные
                Text(
                    text = "📊 Исходные данные",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Начальная сумма: ${DepositCalculator.formatAmount(calculation.initialAmount)} ₽")
                Text("Срок: ${calculation.periodMonths} месяцев (${calculation.periodMonths / 12} лет ${calculation.periodMonths % 12} мес)")
                Text("Процентная ставка: ${calculation.interestRate}% годовых")
                calculation.monthlyTopUp?.let {
                    Text("Ежемесячное пополнение: ${DepositCalculator.formatAmount(it)} ₽")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                // Результаты
                Text(
                    text = "💰 Результаты",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Итоговая сумма: ${DepositCalculator.formatAmount(calculation.finalAmount)} ₽",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Заработанные проценты: ${DepositCalculator.formatAmount(calculation.interestEarned)} ₽",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )

                val dateFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("ru"))
                Text(
                    text = "Дата расчёта: ${dateFormat.format(Date(calculation.calculationDate))}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isSaved) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✅ Расчёт успешно сохранён!")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (errorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = errorMessage,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                onClearError()
                onSave()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaved
        ) {
            Text(if (isSaved) "Сохранено" else "Сохранить расчёт")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                onClearError()
                onNewCalculation()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Новый расчёт")
        }
    } else {
        // Отображаем индикатор загрузки, если расчёт ещё не выполнен
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}