package ci.nsu.mobile.calculations.ui.screen

import ci.nsu.mobile.domain.models.DepositCalculation

object DepositCalculator {

    fun calculate(
        userId: Long,
        initialAmount: Double,
        periodMonths: Int,
        interestRate: Double,
        monthlyTopUp: Double?
    ): DepositCalculation {
        // Начинаем с начальной суммы
        var total = initialAmount
        val topUpAmount = monthlyTopUp ?: 0.0

        // Расчет по месяцам с капитализацией
        for (i in 1..periodMonths) {
            // Начисление процентов за месяц
            val monthlyInterest = total * interestRate / 100 / 12
            total += monthlyInterest

            // Добавление ежемесячного пополнения (если есть)
            if (monthlyTopUp != null) {
                total += monthlyTopUp
            }
        }

        // Расчет заработанных процентов:
        // Итоговая сумма - начальная сумма - общая сумма пополнений
        val totalTopUp = topUpAmount * periodMonths
        val interestEarned = total - initialAmount - totalTopUp

        return DepositCalculation(
            userId = userId,
            initialAmount = initialAmount,
            periodMonths = periodMonths,
            interestRate = interestRate,
            monthlyTopUp = monthlyTopUp,
            finalAmount = total,
            interestEarned = interestEarned,
            calculationDate = System.currentTimeMillis()
        )
    }

    fun getInterestRate(periodMonths: Int): Double = when {
        periodMonths < 6 -> 15.0
        periodMonths < 12 -> 10.0
        else -> 5.0
    }

    fun validateInputs(initialAmount: Double?, periodMonths: Int?): String? {
        return when {
            initialAmount == null || initialAmount <= 0 -> "Введите корректную сумму (больше 0)"
            periodMonths == null || periodMonths <= 0 -> "Введите корректный срок (больше 0 месяцев)"
            periodMonths > 600 -> "Срок не может превышать 50 лет (600 месяцев)"
            initialAmount > 100_000_000 -> "Сумма не может превышать 100 миллионов рублей"
            else -> null
        }
    }

    fun formatAmount(amount: Double): String {
        return String.format("%,.2f", amount).replace(',', ' ')
    }
}