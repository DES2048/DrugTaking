package org.yae.drugtaking.db


import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import org.yae.drugtaking.db.dao.DrugDao
import org.yae.drugtaking.db.dao.DrugTakingDao
import org.yae.drugtaking.db.model.Drug
import org.yae.drugtaking.db.model.DrugTakingEntity
import java.io.File

const val DRUG_DB_NAME = "drug_db"

@Database(
    entities = [Drug::class, DrugTakingEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DrugDb : RoomDatabase() {
    //abstract fun peopleDao(): PeopleDao?
    abstract fun drugDao(): DrugDao
    abstract fun drugTakingDao(): DrugTakingDao

    companion object {
        fun getDatabaseFileForBackup(context:Context):File {
            val dbFile = context.getDatabasePath(DRUG_DB_NAME)

            // flush wal
            SQLiteDatabase.openDatabase(dbFile.absolutePath, null,
                SQLiteDatabase.OPEN_READWRITE).close()

            return dbFile
        }
    }
}