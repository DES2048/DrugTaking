package org.yae.drugtaking.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import org.yae.drugtaking.db.model.Drug

@Dao
abstract class DrugDao {
    @Insert
    abstract suspend fun addDrug(drug: Drug): Long

    @Query("SELECT * FROM drugs;")
    abstract fun getDrugs(): Flow<List<Drug>>

    @Query("SELECT * FROM drugs WHERE id=:drugId;")
    abstract suspend fun getDrug(drugId: Long): Drug

    @Update()
    abstract suspend fun updateDrug(drug: Drug)

    @Delete
    abstract suspend fun deleteDrug(drug: Drug)

    @Query("DELETE FROM drugs")
    abstract suspend fun deleteAll()
}