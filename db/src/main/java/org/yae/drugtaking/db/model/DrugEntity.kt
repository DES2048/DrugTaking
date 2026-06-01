package org.yae.drugtaking.db.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "drugs")
// move all fields to ctor to use them in copy function
data class Drug(
    var name: String,
    @PrimaryKey(autoGenerate = true) var id: Long = 0,
    @ColumnInfo(name = "last_taking_date") var lastTakingDate: Date? = null
    ) {


}