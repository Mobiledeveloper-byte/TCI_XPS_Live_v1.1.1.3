package com.tciexp.ba.room.pickup.entry


class PickupRepository private constructor(private val pickupDao: PickupDao) {

    // -----------------  RETRIEVE -------------------
    fun getPickUpDocket(docket: String) = pickupDao.getPickUpDocket(docket)

    suspend fun getPickUpDocketProposed(id: String) = pickupDao.getPickUpDocketProposed(id)

    fun getPickupDocket() = pickupDao.getPickupDocket()

    fun getPickUpBasis() = pickupDao.getPickUpBasis()

    fun getCustwiseDockets(custCode: String) = pickupDao.getCustwiseDockets(custCode)

    fun getIntlCountryNames() = pickupDao.getIntlCountryNames()

    fun getIntlGateways() = pickupDao.getIntlGateways()

    fun getPickupDivision() = pickupDao.getPickupDivision()

    fun getPickupDivision(dwbNo: String) = pickupDao.getPickupDivision(dwbNo)


    // -----------------  INSERT -------------------
    //suspend fun insertPickUpSubmit(pickup: Pickup) = pickupDao.insertPickUpSubmit(pickup)

    //suspend fun insertPickUpSubmitProposed(pickup: Pickup): Long = pickupDao.insertPickUpSubmitProposed(pickup)

    //suspend fun insertPickupBasis(basis: Basis): Long = pickupDao.insertPickupBasis(basis)

    // fun insertPickupDivision(division: Division): Long = pickupDao.insertPickupDivision(division)


    // -----------------  UPDATE -------------------
    //suspend fun updatePickUpSubmit(pickup: Pickup) = pickupDao.updatePickUpSubmit(pickup)

    suspend fun updatePickMessage(pickup: Pickup) = pickupDao.updatePickMessage(pickup)

    suspend fun updatePickMessageById(pickup: Pickup) = pickupDao.updatePickMessageById(pickup)


    // -----------------  DELETE -------------------
    suspend fun deletePickUpSubmit(docket: String) = pickupDao.deletePickUpSubmit(docket)

    suspend fun deletePickUpSubmitById(id: String) = pickupDao.deletePickUpSubmitById(id)

    suspend fun deletePickUpBasis() = pickupDao.deletePickUpBasis()

    suspend fun deletePickUpDivision(dwbNo: String) = pickupDao.deletePickUpDivision(dwbNo)

    suspend fun deleteAllPickUpDivision() = pickupDao.deleteAllPickUpDivision()


    companion object {
        // For Singleton initialization
        @Volatile
        private var instance: PickupRepository? = null

        fun getInstance(pickupDao: PickupDao) =
                instance
                        ?: synchronized(this) {
                            instance
                                    ?: PickupRepository(pickupDao).also { instance = it }
                        }
    }
}