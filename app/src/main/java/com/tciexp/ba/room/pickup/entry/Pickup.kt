package com.tciexp.ba.room.pickup.entry

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize

@Parcelize
@Entity(tableName = PickupConstants.TABLE_PICKUP)
data class Pickup(val custCode: String,
                  val dwbNo: String,
                  val pincode: String,
                  val dlyStatus: String,
                  val basis: String,
                  val totPacket: String,
                  val actWeight: String,
                  val chgWeight: String,
                  val frt: String,
                  val totFrt: String,
                  val goodCode: String,
                  val attachment: String,
                  val codFlag: String,
                  val codAmnt: String,
                  val permit: String,
                  val labelOrSticker: String,
                  val pickupFlag: String,
                  val branch: String,
                  val divCode: String,
                  val cneeMobile: String,
                  val message: String,
                  val edit: String,
                  val custTbb: String,
                  val isESticker: String,
                  val ewayBillNo: String,
                  val ewayBillDate: String,
                  val cneeName: String,
                  val invoiceDate: String,
                  val invoiceNoFlag: String,
                  val invoiceNo: String,
                  val custName: String,
                  val custType: String,
                  val codDdCheque: String,
                  val payCashCheque: String,
                  val cnorMob: String,
                  val invoiceVal: String,
                  val imei: String,
                  val lat: String,
                  val lon: String,
                  val address: String,
                  val date: String,
        // Charges
                  val fuelSurcharge: String,
                  val dwbBasic: String,
                  val fov: String,
                  val handling: String,
                  val fodServicable: String,
                  val codServicable: String,
                  val oda: String,
                  val misc: String,
                  val tds: String,
                  val subTotal: String,
                  val gst: String,
                  val grandTotal: String
) : Parcelable {
    @PrimaryKey(autoGenerate = true) var id: Int = 0
}