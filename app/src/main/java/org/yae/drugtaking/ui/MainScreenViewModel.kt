package org.yae.drugtaking.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.yae.drugtaking.data.DrugsRepository
import org.yae.drugtaking.db.model.Drug
import org.yae.drugtaking.db.model.DrugTakingEntity
import javax.inject.Inject

@HiltViewModel
class MainScreenViewModel
    @Inject constructor(private val drugRepo: DrugsRepository) : ViewModel() {
    val drugs = drugRepo.drugs
    var openAddDrugDialog by mutableStateOf(false)

    var editedDrug:Drug? = null
    private suspend fun addDrug(drug: Drug) {
        drugRepo.addDrug(drug)
    }

    fun startAddDrug() {
        openAddDrugDialog = true
    }

    fun finishAddDrug(drug: Drug) {
        viewModelScope.launch {
            addDrug(drug)
            openAddDrugDialog = false
        }
    }

    fun startEditDrug(drug: Drug) {
        editedDrug = drug
        openAddDrugDialog = true
    }
    fun updateDrug(drug: Drug) {
        viewModelScope.launch {
            drugRepo.updateDrug(drug)
            editedDrug = null
            openAddDrugDialog = false
        }
    }

    fun deleteDrug(drug: Drug) {
        viewModelScope.launch {
            drugRepo.deleteDrug(drug)
        }
    }

    fun deleteLastDrugTaking(drugId: Long) {
        viewModelScope.launch {
            drugRepo.deleteLastDrugTaking(drugId)
        }
    }

    fun addDrugTaking(drugTaking: DrugTakingEntity) {
        viewModelScope.launch {
            drugRepo.addDrugTaking(drugTaking)
        }
    }

}

class MainScreenViewModelFactory(private val drugRepo: DrugsRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainScreenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainScreenViewModel(drugRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
