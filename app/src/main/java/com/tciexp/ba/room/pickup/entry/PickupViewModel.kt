package com.tciexp.ba.room.pickup.entry

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tciexp.ba.room.BaRoomDatabase
import kotlinx.coroutines.launch

const val TAG: String = "PickupViewModel"

class PickupViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PickupRepository

    init {
        // Get reference to Pickup DAO
        val pickupDao = BaRoomDatabase.getDatabase(application, viewModelScope).pickupDao()
        repository = PickupRepository.getInstance(pickupDao)
    }

    /**
     * Room ensures that you're not doing any long running operations on
     * the main thread, blocking the UI, so we don't need to handle changing Dispatchers.
     * ViewModels have a coroutine scope based on their lifecycle called
     * @viewModelScope which we can use here.
     */
    // -----------------  INSERT -------------------
    fun insertPickUpSubmit(pickup: Pickup) = viewModelScope.launch {
        //repository.insertPickUpSubmit(pickup)
    }

    fun insertPickUpSubmitProposed(pickup: Pickup) = viewModelScope.launch {
       // val pickupId = repository.insertPickUpSubmitProposed(pickup)
       /// Log.d(TAG, "Pickup ID ----> " + pickupId)
    }

    fun insertPickupBasis(basis: Basis) = viewModelScope.launch {
        //val basisId = repository.insertPickupBasis(basis)
        //Log.d(TAG, "BASIS ID ----> " + basisId)
    }

    fun insertPickupDivision(division: Division) = viewModelScope.launch {
        //val basisId = repository.insertPickupDivision(division)
       // Log.d(TAG, "Division ID ----> " + basisId)
    }

//    fun insertPickUpSubmitProposed(pickup: Pickup): Int = viewModelScope.launch {
//        repository.insertPickUpSubmitProposed(pickup)
//    }

    // -----------------  UPDATE -------------------
    fun updatePickUpSubmit(pickup: Pickup) = viewModelScope.launch {
      //  repository.updatePickUpSubmit(pickup)
    }

    fun updatePickMessage(pickup: Pickup) = viewModelScope.launch {
        repository.updatePickMessage(pickup)
    }

    fun updatePickMessageById(pickup: Pickup) = viewModelScope.launch {
        repository.updatePickMessageById(pickup)
    }


//    fun updatePickUpSubmit(dwbNo: String, msg: String) = viewModelScope.launch {
//        repository.updatePickUpSubmit(dwbNo, msg)
//    }
//
//    fun updatePickMessageById(id: String, msg: String) = viewModelScope.launch {
//        repository.updatePickMessageById(id, msg)
//    }

    // -----------------  RETRIEVE -------------------
    fun getPickUpDocket(docket: String) = repository.getPickUpDocket(docket)

    fun getPickUpDocketProposed(id: String) = viewModelScope.launch {
        repository.getPickUpDocketProposed(id)
    }

    fun getPickupDocket() = repository.getPickupDocket()

    fun getPickUpBasis() = repository.getPickUpBasis()

    fun getCustwiseDockets(custCode: String) = repository.getCustwiseDockets(custCode)

    fun getIntlCountryNames() = repository.getIntlCountryNames()

    fun getIntlGateways() = repository.getIntlGateways()

    fun getPickupDivision() = repository.getPickupDivision()

//    fun getPickupDivisionwi(divFlag: String): String {
//        var cnt = 0
//        for (division in ) {
//
//        }
//    }

/*    fun getPickupDivisionwise(divFlag: String): String {
        var cnt = 0
        for (division in repository.getPickupDivision()) {
            var div: String = ""
            when(divFlag) {
                "SUR" -> div = "21"
                "AIR" -> div = "22"
                "GTA" -> div = "25"
                "INTL" -> div = "26"
            }
            if (division.divCode.equals(div)) cnt++
        }
        return "" + cnt
    }*/

    fun getPickupDivision(dwbNo: String): String =
            repository.getPickupDivision(dwbNo).get(0).divCode

    // -----------------  DELETE -------------------
    fun deletePickUpSubmit(docket: String) = viewModelScope.launch {
        repository.deletePickUpSubmit(docket)
    }

    fun deletePickUpSubmitById(id: String) = viewModelScope.launch {
        repository.deletePickUpSubmitById(id)
    }

    fun deletePickUpBasis() = viewModelScope.launch {
        repository.deletePickUpBasis()
    }

    fun deletePickUpDivision(dwbNo: String) = viewModelScope.launch {
        repository.deletePickUpDivision(dwbNo)
    }

    fun deleteAllPickUpDivision() = viewModelScope.launch {
        repository.deleteAllPickUpDivision()
    }
}