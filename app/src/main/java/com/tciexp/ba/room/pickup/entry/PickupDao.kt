package com.tciexp.ba.room.pickup.entry

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface PickupDao {
    /**
     * LiveData works out of the box, there's no reason to use Coroutines when returning LiveData.
     * When using LiveData it already handles it on a background thread. When NOT using LiveData
     * then in that case you can use Coroutines (and maybe eventually Coroutines Channels) or RxJava2.
     */
    // -----------------  INSERT ---------------------
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPickUpSubmit(pickup: Pickup)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPickUpSubmitProposed(pickup: Pickup): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPickupBasis(basis: Basis): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPickupDivision(division: Division): Long


    // -----------------  UPDATE ---------------------
//    @Update(onConflict = OnConflictStrategy.REPLACE)
    @Update
    suspend fun updatePickUpSubmit(pickup: Pickup)

    @Update
//    suspend fun updatePickMessage(docketNo: String, msg: String)
    suspend fun updatePickMessage(pickup: Pickup)

    @Update
//    suspend fun updatePickMessageById(id: String, msg: String)
    suspend fun updatePickMessageById(pickup: Pickup)


    // -----------------  RETRIEVE -------------------
    @Query("SELECT * FROM pickup")
    fun getPickupDocket(): LiveData<List<Pickup>>

    @Query("SELECT * FROM pickup WHERE id = :id")
    suspend fun getPickUpDocketProposed(id: String): List<Pickup>

    @Query("SELECT * FROM pickup WHERE id = :docket")
    fun getPickUpDocket(docket: String): List<Pickup>

    @Query("SELECT * FROM pickupBasis")
    fun getPickUpBasis(): LiveData<List<Basis>>

    @Query("SELECT * FROM pickup WHERE custCode = :custCode")
    fun getCustwiseDockets(custCode: String): LiveData<List<Pickup>>

    @Query("SELECT * FROM pickupIntlCountry")
    fun getIntlCountryNames(): List<IntlCountries>

    @Query("SELECT * FROM pickupIntlGateway")
    fun getIntlGateways(): List<IntlGateways>

    @Query("SELECT * FROM pickupDivision")
    fun getPickupDivision(): LiveData<List<Division>>

    @Query("SELECT * FROM pickupDivision WHERE dwbCode = :dwbNo")
    fun getPickupDivision(dwbNo: String): List<Division>


    // -----------------  DELETE ---------------------
    @Query("DELETE FROM pickup WHERE dwbNo = :docket")
    suspend fun deletePickUpSubmit(docket: String)

    @Query("DELETE FROM pickup WHERE id = :id")
    suspend fun deletePickUpSubmitById(id: String)

    @Query("DELETE FROM pickupBasis")
    suspend fun deletePickUpBasis()

    @Query("DELETE FROM pickupDivision WHERE dwbCode = :dwbNo")
    suspend fun deletePickUpDivision(dwbNo: String)

    @Query("DELETE FROM pickupDivision")
    suspend fun deleteAllPickUpDivision()
}