package org.yae.drugtaking.db

import androidx.room.TypeConverter
import java.util.Date

object Converters {
    @TypeConverter
    fun fromTimestamp(`val`: Long?): Date? {
        return if (`val` == null) null else Date(`val`)
    }

    @TypeConverter
    fun toTimeStamp(date: Date?): Long? {
        return date?.time
    }
}