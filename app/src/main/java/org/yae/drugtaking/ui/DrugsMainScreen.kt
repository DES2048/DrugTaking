package org.yae.drugtaking.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import org.yae.drugtaking.db.model.Drug
import org.yae.drugtaking.db.model.DrugTakingEntity
import org.yae.drugtaking.utils.formatDate
import org.yae.drugtaking.utils.toPretty
import java.util.Date

@Composable
fun MainScreen(modifier: Modifier = Modifier, viewModel: MainScreenViewModel = viewModel()) {
    val drugItems by viewModel.drugs.collectAsState(emptyList())

    if (viewModel.openAddDrugDialog) {
        AddEditDrugDialog(
            onConfirm = if (viewModel.editedDrug != null) viewModel::updateDrug else viewModel::finishAddDrug,
            onDismiss = {
                viewModel.openAddDrugDialog = false
                viewModel.editedDrug = null
            }, viewModel.editedDrug)

    }

    var confirmDialogState by remember { mutableStateOf<ConfirmDialogState?>(null) }

    confirmDialogState?.let { ConfirmDialog(it) }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.padding(5.dp)) {
            items(drugItems, key = { it.id }) { drug ->
                DrugListItem(drug, onAddDrugTaking = {
                    viewModel.addDrugTaking(DrugTakingEntity(it.id, Date()))
                }, onDeleteLastDrugTaking = {
                    confirmDialogState = ConfirmDialogState(
                        title = { Text("Удаление") },
                        body = {
                            Text("Вы действительно хотите удалить последний прием?")
                        },
                        onConfirm = {
                            viewModel.deleteLastDrugTaking(drug.id)
                            confirmDialogState = null
                                    },
                        onDismiss = { confirmDialogState = null})
                    }, onDeleteDrug = {
                    confirmDialogState = ConfirmDialogState(
                        title = { Text("Удаление") },
                        body = {
                            Text("Вы действительно хотите удалить лекарство и всю историю приема?")
                        },
                        onConfirm = {
                            viewModel.deleteDrug(drug)
                            confirmDialogState = null
                                    },
                        onDismiss = { confirmDialogState = null})
                }, onEditDrug = { viewModel.startEditDrug(drug)})
            }
        }
    }
}

@Composable
fun DrugListItem(drug: Drug, onAddDrugTaking: (Drug) -> Unit, onDeleteLastDrugTaking:(Drug)->Unit, onDeleteDrug:(Drug)->Unit, onEditDrug:(Drug)->Unit,
                 modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(5.dp).border(width = 1.dp, color = Color.Gray)
    ) {
        Text(
            text = drug.name,
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            var showFullDate by rememberSaveable {
                mutableStateOf(false)
            }

            fun formatOutputDate():String {
                return if (showFullDate) drug.lastTakingDate.formatDate()
                    else drug.lastTakingDate.toPretty()
            }
            var lastTakingDate by rememberSaveable(drug) {
                mutableStateOf(formatOutputDate())
            }

            val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()

            LaunchedEffect(lifecycleState) {
                if(lifecycleState == Lifecycle.State.RESUMED) {
                    lastTakingDate = formatOutputDate()
                }
            }
            Text(text = "Принято:")
            Text(text = lastTakingDate, modifier = Modifier.clickable {
                showFullDate = !showFullDate
                lastTakingDate = formatOutputDate()
            })
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = { onAddDrugTaking(drug) }) { Text(text = "Принять") }
            Box(modifier = Modifier.padding(5.dp)) {
                var expanded by remember { mutableStateOf(false) }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Редактировать") },
                        onClick = {
                            onEditDrug(drug)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Удалить посл. прием") },
                        onClick = {
                            onDeleteLastDrugTaking(drug)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Удалить") },
                        onClick = {
                            onDeleteDrug(drug)
                        }
                    )
                }
            }
        }
    }
}

data class ConfirmDialogState(val title: @Composable () -> Unit, val body: @Composable ()->Unit,
    val onConfirm: () -> Unit, val onDismiss: () -> Unit, val confirmText: String = "Да", val dismissText: String = "Нет")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmDialog(state: ConfirmDialogState) {
    BasicAlertDialog(state.onDismiss, modifier = Modifier.fillMaxWidth()) {
        Card(modifier = Modifier.fillMaxWidth().padding(5.dp)) {
            Column {
                state.title()
                HorizontalDivider()
                state.body()
                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth().padding(5.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = state.onConfirm) {
                        Text(text = state.confirmText)
                    }
                    Button(onClick = state.onDismiss) {
                        Text(text = state.dismissText)
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditDrugDialog(onConfirm: (Drug) -> Unit, onDismiss: () -> Unit, drug: Drug? = null) {
    Dialog(onDismiss) {
        var drugName by rememberSaveable {
            mutableStateOf(drug?.name ?: "")
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp)
        ) {
            val verb  = if (drug != null) "Редактировать" else "Добавить"
            Text(
                "$verb лекарство",
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            HorizontalDivider()
            TextField(
                value = drugName,
                onValueChange = { drugName = it },
                label = { Text("Название") })
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Button(onClick = {
                    val drugForSave = drug?.copy(name = drugName.trim()) ?: Drug(name = drugName.trim())
                    onConfirm( drugForSave)
                }) {
                    Text("Сохранить")
                }
                Button(onClick = onDismiss) {
                    Text("Отмена")
                }
            }
        }
    }
}