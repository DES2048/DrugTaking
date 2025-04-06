package org.yae.drugtaking.data


import kotlinx.coroutines.flow.Flow
import org.yae.drugtaking.db.dao.DrugDao
import org.yae.drugtaking.db.dao.DrugTakingDao
import org.yae.drugtaking.db.model.Drug
import org.yae.drugtaking.db.model.DrugTakingEntity
import javax.inject.Inject

class DrugsRepository @Inject constructor(
    private val drugDao: DrugDao,
    private val drugTakingDao: DrugTakingDao
) {

    val drugs: Flow<List<Drug>> = drugDao.getDrugs()

    suspend fun addDrug(drug: Drug):Long {
        return drugDao.addDrug(drug)
    }

    suspend fun addDrugTaking(drugTaking: DrugTakingEntity):DrugTakingEntity {
        return drugTakingDao.addDrugTaking(drugTaking)
    }

    suspend fun updateDrug(drug: Drug) {
        drugDao.updateDrug(drug)
    }

    suspend fun deleteDrug(drug: Drug) {
        drugDao.deleteDrug(drug)
    }

    suspend fun deleteLastDrugTaking(drugId: Long) {
        drugTakingDao.deleteLastDrugTaking(drugId)
    }
}