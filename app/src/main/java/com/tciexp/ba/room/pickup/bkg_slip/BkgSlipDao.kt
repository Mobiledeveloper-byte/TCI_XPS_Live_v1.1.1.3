package com.tciexp.ba.room.pickup.bkg_slip

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface BkgSlipDao {

    // -----------------  INSERT ---------------------
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPickUpBkgSlipPrint(bkgSlip: BkgSlip): Long


    // -----------------  UPDATE ---------------------
    @Update
    suspend fun updatePickUpSubmitBkgSlipPrint(bkgSlip: BkgSlip)


    // -----------------  DELETE ---------------------
    @Query("DELETE FROM pickupBkgSlip WHERE date <= date('now','-1 day')")
    suspend fun deleteAllBkgSlipsTwoDaysOld()


    // -----------------  RETRIEVE ---------------------
    @Query("SELECT * FROM pickupBkgSlip")
    fun getAllBkgSlipDocketsDetails(): LiveData<List<BkgSlip>>
}