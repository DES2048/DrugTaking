package org.yae.drugtaking.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import org.yae.drugtaking.db.DrugDb
import org.yae.drugtaking.db.model.DrugTakingEntity
import java.util.Date

@Dao
abstract class DrugTakingDao(db: DrugDb) {
    private val drugDao: DrugDao = db.drugDao()

    @Insert
    protected abstract suspend fun insertDrugTaking(drugTaking: DrugTakingEntity): Long

    @Query("SELECT * FROM drug_takings WHERE id =:id")
    abstract suspend fun getDrugTaking(id: Long): DrugTakingEntity

    @Transaction
    open suspend fun addDrugTaking(drugTaking: DrugTakingEntity): DrugTakingEntity {
        val drugTakingId = insertDrugTaking(drugTaking)

        val drug = drugDao.getDrug(drugTaking.drugId)
        val lastTakingDate = drug.lastTakingDate
        if (lastTakingDate == null ||
            lastTakingDate.compareTo(drugTaking.getTakingDate()) < 0
        ) {
            drug.lastTakingDate = drugTaking.getTakingDate()
            drugDao.updateDrug(drug)
        }
        return getDrugTaking(drugTakingId)
    }

    @Query("SELECT * FROM drug_takings ORDER BY taking_date DESC")
    abstract suspend fun listDrugTakings(): List<DrugTakingEntity>

    @Query("SELECT * FROM drug_takings WHERE drug_id = :drugId ORDER BY taking_date DESC")
    abstract suspend fun listDrugTakingsByDrug(drugId: Long): List<DrugTakingEntity>

    @Delete
    protected abstract suspend fun innerDeleteDrugTaking(drugTaking: DrugTakingEntity)

    @Query("SELECT * FROM drug_takings WHERE drug_id = :drugId AND taking_date = :takingDate")
    abstract suspend fun getDrugTakingByDate(drugId: Long, takingDate: Date): DrugTakingEntity

    @Query(
        "SELECT * FROM drug_takings WHERE drug_id =:drugId AND taking_date<:takingDate " +
                "ORDER BY taking_date DESC LIMIT 1"
    )
    abstract suspend fun getDrugTakingBelow(drugId: Long, takingDate: Date?): DrugTakingEntity

    suspend fun getPrevDrugTaking(from: DrugTakingEntity): DrugTakingEntity {
        return getDrugTakingBelow(from.drugId, from.getTakingDate())
    }

    @Transaction
    open suspend fun deleteDrugTaking(drugTaking: DrugTakingEntity) {
        val takingDate = drugTaking.getTakingDate()
        // delete drug taking
        innerDeleteDrugTaking(drugTaking)
        // get associated drug by drug id
        val drug = drugDao.getDrug(drugTaking.drugId)
        // if this drug have same taking date as deleted drug taking
        if (takingDate == drug.lastTakingDate) {
            // get previous drug taking by closest date
            val prevDt = getDrugTakingBelow(drugTaking.drugId, drugTaking.getTakingDate())
            // when no prev drug taking set last taking date to nullS
            val newLastTaking = if (prevDt != null) prevDt.getTakingDate() else null
            drug.lastTakingDate = newLastTaking
            drugDao.updateDrug(drug)
        }
    }

    @Transaction
    open suspend fun deleteLastDrugTaking(drugId: Long) {
        val drug = drugDao.getDrug(drugId)
        val lastTakingDate = drug.lastTakingDate ?: return
        val dt = getDrugTakingByDate(drug.id, lastTakingDate)
        deleteDrugTaking(dt)
    }
}