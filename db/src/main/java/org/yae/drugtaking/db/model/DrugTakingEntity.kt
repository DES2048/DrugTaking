package org.yae.drugtaking.db.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "drug_takings",
    foreignKeys = [ForeignKey(
        entity = Drug::class,
        parentColumns = arrayOf("id"),
        childColumns = arrayOf("drug_id"),
        onDelete = ForeignKey.CASCADE
    )]
)
class DrugTakingEntity(
    @field:ColumnInfo(name = "drug_id", index = true) var drugId: Long,
    takingDate: Date
) {
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0

    @ColumnInfo(name = "taking_date")
    private var takingDate: Date

    init {
        this.takingDate = takingDate
    }

    fun getTakingDate(): Date {
        return takingDate
    }

    fun setTakingDate(takingDate: Date) {
        this.takingDate = takingDate
    }
}