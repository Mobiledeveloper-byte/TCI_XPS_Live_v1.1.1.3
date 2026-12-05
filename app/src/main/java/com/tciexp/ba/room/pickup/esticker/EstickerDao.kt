package com.tciexp.ba.room.pickup.esticker

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface EstickerDao {
    // -----------------  INSERT ---------------------
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEsticker(esticker: Esticker): Long


    // -----------------  UPDATE ---------------------
    @Update
    suspend fun updateEsticker(esticker: Esticker)


    // -----------------  DELETE ---------------------
    @Query("DELETE FROM pickupSticker WHERE audDate <= date('now','-1 day')")
    suspend fun deleteAlleSickersTwoDaysOld()


    // -----------------  RETRIEVE ---------------------
    @Query("SELECT * FROM pickupSticker WHERE dwbNo = :docketNo")
    fun getAllStickersOfDwb(docketNo: String): LiveData<List<Esticker>>

    @Query("SELECT distinct dwbNo,* FROM pickupSticker ORDER BY audDate DESC")
    fun getEstickerDwbDetails(): LiveData<List<Esticker>>
}