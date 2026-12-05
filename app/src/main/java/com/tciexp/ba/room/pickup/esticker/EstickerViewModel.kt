package com.tciexp.ba.room.pickup.esticker

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.tciexp.ba.room.BaRoomDatabase
import kotlinx.coroutines.launch

const val TAG = "EstickerViewModel"

class EstickerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: EstickerRepository

    init {
        val eStickerDao = BaRoomDatabase.getDatabase(application, viewModelScope).eStickerDao()
        repository = EstickerRepository.getInstance(eStickerDao)
    }

    fun insertEsticker(esticker: Esticker) = viewModelScope.launch {
        val id = repository.insertEsticker(esticker)
        Log.d(TAG, "ID -----> " + id)
    }

//    fun updateEsticker(esticker: Esticker) = repository.updateEsticker(esticker)

    fun deleteAlleSickersTwoDaysOld() = viewModelScope.launch { repository.deleteAlleSickersTwoDaysOld() }

    fun getAllStickersOfDwb(dwbNo: String): LiveData<List<Esticker>> = repository.getAllStickersOfDwb(dwbNo)

    fun getEstickerDwbDetails(): LiveData<List<Esticker>> = repository.getEstickerDwbDetails()
}