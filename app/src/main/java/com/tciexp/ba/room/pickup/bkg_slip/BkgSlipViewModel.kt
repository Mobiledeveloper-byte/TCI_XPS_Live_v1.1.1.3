package com.tciexp.ba.room.pickup.bkg_slip

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.tciexp.ba.room.BaRoomDatabase
import kotlinx.coroutines.launch

const val TAG: String = "BkgSlipViewModel"

class BkgSlipViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BkgSlipRepository
    private var _bkgSlips = MutableLiveData<List<BkgSlip>>()
    val bkgSlips: LiveData<List<BkgSlip>>
        get() = _bkgSlips

    init {
        val bkgSlipDao = BaRoomDatabase.getDatabase(application, viewModelScope).bkgSlipDao()
        repository = BkgSlipRepository.getInstance(bkgSlipDao)
    }

    fun insertPickUpBkgSlipPrint(bkgSlip: BkgSlip) = viewModelScope.launch {
        val insertId = repository.insertPickUpBkgSlipPrint(bkgSlip)
        Log.d(TAG, "SLIP ~~~~~~~~~" + insertId)
    }

//    fun updatePickUpSubmitBkgSlipPrint(bkgSlip: BkgSlip) = viewModelScope.launch {
//        repository.updatePickUpSubmitBkgSlipPrint(bkgSlip)
//    }

    fun deleteAllBkgSlipsTwoDaysOld() = viewModelScope.launch {
        repository.deleteAllBkgSlipsTwoDaysOld()
    }

    fun getAllBkgSlipDocketsDetails() = repository.getAllBkgSlipDocketsDetails()

//    private fun getAllBkgSlipDocketsDetails() {
//        _bkgSlips.value = repository.getAllBkgSlipDocketsDetails().value
//        Log.d(TAG, "retrieve: ~~~~~~~~~~~~ " + _bkgSlips.value?.toString())
//    }

/*    fun getAllBkgSlipDocketsDetail(): ArrayList<BkgSlip> {
        var x: Array<BkgSlip> = emptyArray()
        viewModelScope.launch {
            x = repository.getAllBkgSlipDocketsDetails()
        }
        return x
    }*/
}