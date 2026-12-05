package com.tciexp.ba.room.pickup.esticker

import androidx.lifecycle.LiveData

class EstickerRepository private constructor(private val eStickerDao: EstickerDao) {

    suspend fun insertEsticker(esticker: Esticker) = eStickerDao.insertEsticker(esticker)

    suspend fun updateEsticker(esticker: Esticker) = eStickerDao.updateEsticker(esticker)

    suspend fun deleteAlleSickersTwoDaysOld() = eStickerDao.deleteAlleSickersTwoDaysOld()

    fun getAllStickersOfDwb(dwbNo: String): LiveData<List<Esticker>> = eStickerDao.getAllStickersOfDwb(dwbNo)

    fun getEstickerDwbDetails(): LiveData<List<Esticker>> = eStickerDao.getEstickerDwbDetails()

    companion object {
        @Volatile
        private var instance: EstickerRepository? = null

        fun getInstance(eStickerDao: EstickerDao) =
                instance ?: synchronized(this) {
                    instance ?: EstickerRepository(eStickerDao).also { instance = it }
                }
    }
}