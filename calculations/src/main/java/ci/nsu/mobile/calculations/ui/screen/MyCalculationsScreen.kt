package ci.nsu.mobile.calculations.ui.screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ci.nsu.mobile.domain.models.DepositCalculation
import java.text.SimpleDateFormat
import java.util.*

/**
 * Экран со списком расчётов текущего пользователя.
 * Поддерживает удаление, просмотр деталей и сортировку.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MyCalculationsScreen(
    viewModel: MyCalculationsViewModel,
    onCalculationClick: (DepositCalculation) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSortMenu by remember { mutableStateOf(false) }
    var calculationToDelete by remember { mutableStateOf<DepositCalculation?>(null) }

    // Обработка ошибок
    if (uiState.errorMessage != null) {
        LaunchedEffect(uiState.errorMessage) {
            // Можно показать Snackbar
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои расчёты") },
                actions = {
                    // Кнопка сортировки
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Default.Sort, contentDescription = "Сортировать")
                    }
                    // Кнопка обновления
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.isEmpty -> {
                    EmptyCalculationsContent()
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = uiState.calculations,
                            key = { it.id }
                        ) { calculation ->
                            CalculationCard(
                                calculation = calculation,
                                onClick = { onCalculationClick(calculation) },
                                onDelete = { calculationToDelete = calculation }
                            )
                        }
                    }
                }
            }
        }
    }

    // Диалог подтверждения удаления
    if (calculationToDelete != null) {
        AlertDialog(
            onDismissRequest = { calculationToDelete = null },
            title = { Text("Удалить расчёт?") },
            text = {
                Text("Вы уверены, что хотите удалить расчёт от ${formatDate(calculationToDelete!!.calculationDate)}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCalculation(calculationToDelete!!.id) {
                            calculationToDelete = null
                        }
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { calculationToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Меню сортировки
    if (showSortMenu) {
        DropdownMenu(
            expanded = showSortMenu,
            onDismissRequest = { showSortMenu = false }
        ) {
            SortCriteria.entries.forEach { criteria ->
                DropdownMenuItem(
                    text = { Text(criteria.displayName) },
                    onClick = {
                        viewModel.sortCalculations(criteria)
                        showSortMenu = false
                    },
                    trailingIcon = {
                        if (uiState.currentSort == criteria) {
                            Icon(Icons.Default.Check, contentDescription = null)
                        }
                    }
                )
            }
        }
    }
}

/**
 * Карточка с информацией о расчёте
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalculationCard(
    calculation: DepositCalculation,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onDelete
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Заголовок с датой
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDate(calculation.calculationDate),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Иконка удаления
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Основная информация
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${DepositCalculator.formatAmount(calculation.initialAmount)} ₽",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "на ${calculation.periodMonths} мес.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${DepositCalculator.formatAmount(calculation.finalAmount)} ₽",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "+${DepositCalculator.formatAmount(calculation.interestEarned)} ₽",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Процентная ставка
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ставка: ${calculation.interestRate}% годовых",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Ежемесячное пополнение (если есть)
            calculation.monthlyTopUp?.let { topUp ->
                Text(
                    text = "Пополнение: +${DepositCalculator.formatAmount(topUp)} ₽/мес",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Подсказка о долгом нажатии
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "💡 Долгое нажатие для удаления",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

/**
 * Компонент для отображения пустого списка
 */
@Composable
private fun EmptyCalculationsContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Calculate,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Нет сохранённых расчётов",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Создайте новый расчёт на вкладке \"Новый расчёт\"",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Форматирует дату для отображения
 */
private fun formatDate(timestamp: Long): String {
    val date = Date(timestamp)
    val now = Date()
    val calendar = Calendar.getInstance()
    calendar.time = date
    val nowCalendar = Calendar.getInstance()
    nowCalendar.time = now

    return when {
        calendar.get(Calendar.YEAR) == nowCalendar.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == nowCalendar.get(Calendar.DAY_OF_YEAR) -> {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
        }
        calendar.get(Calendar.YEAR) == nowCalendar.get(Calendar.YEAR) -> {
            SimpleDateFormat("dd MMM", Locale("ru")).format(date)
        }
        else -> {
            SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(date)
        }
    }
}