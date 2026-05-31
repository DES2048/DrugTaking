package org.yae.drugtaking.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.yae.drugtaking.db.DrugDbBackupService
import java.io.File
import java.nio.charset.StandardCharsets
import kotlin.contracts.contract

const val DB_BACKUP_JSON_FILE = "drugs_db_backup.json"

@OptIn(ExperimentalMaterial3Api::class, DelicateCoroutinesApi::class)
@Composable
fun AppBar(backupService: DrugDbBackupService, modifier:Modifier = Modifier) {
    val context = LocalContext.current

    val backupFileLauncher = rememberLauncherForActivityResult(
        contract = CreateDocument("application/json")
    ) { result ->
        result?.let { uri ->
            val contentResolver = context.contentResolver


                GlobalScope.launch {
                    contentResolver.openOutputStream(uri, "w")?.use { os ->
                        backupService.backup(os)
                    }

                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Backup completed", Toast.LENGTH_LONG)
                            .show()
                    }

                }
        }
    }

    val restoreFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { result ->
        result?.let { uri ->
            val contentResolver = context.contentResolver

            GlobalScope.launch {
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    val text = inputStream.reader(StandardCharsets.UTF_8).readText()
                    backupService.restore(text)

                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "restore completed", Toast.LENGTH_LONG)
                        .show()
                }
            }
        }
    }
    TopAppBar(
        title = {
            Text(text = "Лекарства")
        },
        actions = {
            var expanded by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Backup") },
                        onClick = {
                            backupFileLauncher.launch(DB_BACKUP_JSON_FILE)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Restore") },
                        onClick = {
                            restoreFileLauncher.launch(arrayOf("application/json"))
                        }
                    )
                }
            }
        }
    )
}