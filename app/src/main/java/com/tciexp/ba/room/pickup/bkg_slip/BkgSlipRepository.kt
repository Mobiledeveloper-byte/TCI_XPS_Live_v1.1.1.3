package com.tciexp.ba.room.pickup.bkg_slip

import androidx.lifecycle.LiveData

class BkgSlipRepository private constructor(private val bkgSlipDao: BkgSlipDao) {

    // -----------------  INSERT -------------------
    suspend fun insertPickUpBkgSlipPrint(bkgSlip: BkgSlip): Long =
            bkgSlipDao.insertPickUpBkgSlipPrint(bkgSlip)

    // -----------------  UPDATE -------------------
    suspend fun updatePickUpSubmitBkgSlipPrint(bkgSlip: BkgSlip) =
            bkgSlipDao.updatePickUpSubmitBkgSlipPrint(bkgSlip)

    // -----------------  DELETE -------------------
    suspend fun deleteAllBkgSlipsTwoDaysOld() =
            bkgSlipDao.deleteAllBkgSlipsTwoDaysOld()

    // -----------------  RETRIEVE -------------------
    fun getAllBkgSlipDocketsDetails(): LiveData<List<BkgSlip>> =
            bkgSlipDao.getAllBkgSlipDocketsDetails()

    companion object {
        @Volatile
        private var instance: BkgSlipRepository? = null

        fun getInstance(bkgSlipDao: BkgSlipDao) =
                instance ?: synchronized(this) {
                    instance ?: BkgSlipRepository(bkgSlipDao).also { instance = it }
                }
    }
}