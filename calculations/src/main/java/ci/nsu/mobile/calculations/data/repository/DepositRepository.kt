package ci.nsu.mobile.calculations.data.repository

import ci.nsu.mobile.calculations.data.local.dao.DepositDao
import ci.nsu.mobile.domain.models.DepositCalculation
import ci.nsu.mobile.domain.interfaces.CalculationsProvider
import kotlinx.coroutines.flow.Flow

class DepositRepository(
    private val dao: DepositDao
) : CalculationsProvider {

    override fun getCalculationsForUser(userId: Long): Flow<List<DepositCalculation>> {
        return dao.getByUserId(userId)
    }

    override suspend fun saveCalculation(calculation: DepositCalculation) {
        dao.insert(calculation)
    }

    override suspend fun deleteCalculation(calculationId: Long) {
        dao.deleteById(calculationId)
    }
}