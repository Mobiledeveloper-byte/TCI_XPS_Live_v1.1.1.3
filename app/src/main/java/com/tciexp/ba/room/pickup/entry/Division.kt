package com.tciexp.ba.room.pickup.entry

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize

@Parcelize
@Entity(tableName = PickupConstants.TABLE_PICKUP_DIVISION)
data class Division(val divCode: String,
                    val dwbCode: String,
                    val custCode: String
) : Parcelable {
    @PrimaryKey(autoGenerate = true) var id: Int = 0
}