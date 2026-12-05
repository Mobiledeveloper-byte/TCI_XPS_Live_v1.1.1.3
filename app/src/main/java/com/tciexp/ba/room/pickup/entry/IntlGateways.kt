package com.tciexp.ba.room.pickup.entry

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize

@Parcelize
@Entity(tableName = PickupConstants.TABLE_PICKUP_INTL_GATEWAYS)
data class IntlGateways(val gatewayCode: String,
                   val gatewayName: String
) : Parcelable {
    @PrimaryKey(autoGenerate = true) var id: Int = 0
}