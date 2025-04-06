package org.yae.drugtaking

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.yae.drugtaking.db.DrugDb
import java.io.File

suspend fun backupDrugDb(context: Context) {
    // get db file
    val dbFile = DrugDb.getDatabaseFileForBackup(context)
    withContext(Dispatchers.IO) {
        dbFile.inputStream().use { iStream ->
            // outfile
            File(context.getExternalFilesDir(null), "drug_db_backup")
                .outputStream().use { oStream ->
                    iStream.copyTo(oStream)
                }
        }
    }
}

suspend fun restoreDrugDb(context: Context) {
    // get db file
    val dbFile = DrugDb.getDatabaseFileForBackup(context)
    withContext(Dispatchers.IO) {
        dbFile.outputStream().use { oStream ->
            // outfile
            File(context.getExternalFilesDir(null), "drug_db_backup")
                .inputStream().use { iStream->
                    iStream.copyTo(oStream)
                }
        }
    }
}
