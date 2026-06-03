package ci.nsu.mobile.domain.interfaces

interface CalculationsNavigator {
    fun navigateToNewCalculation()
    fun navigateToMyCalculations()
    fun navigateToCalculationDetails(calculationId: Long)
}