package com.tciexp.ba.room.pickup.entry

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize

@Parcelize
@Entity(tableName = PickupConstants.TABLE_PICKUP_INTL_COUNTRIES)
data class IntlCountries(val countryCode: String,
                         val countryName: String
): Parcelable {
    @PrimaryKey(autoGenerate = true) var id: Int = 0
}