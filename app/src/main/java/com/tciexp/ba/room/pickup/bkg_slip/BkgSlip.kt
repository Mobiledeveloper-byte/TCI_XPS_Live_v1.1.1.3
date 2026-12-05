package com.tciexp.ba.room.pickup.bkg_slip

import android.os.Parcelable
import androidx.annotation.NonNull
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.tciexp.ba.room.DateConverter
import com.tciexp.ba.room.pickup.entry.PickupConstants
import kotlinx.android.parcel.Parcelize
import java.util.*

//@Entity(indices = {@Index(value = {"label"}, unique = true)})
@Parcelize
@Entity(tableName = PickupConstants.TABLE_PICKUP_BKG_SLIP, indices = [Index(value = ["label"], unique = true)])
data class BkgSlip(val custCode: String,
                   val dwbNo: String,
                   val pinNo: String,
                   val dlyStatus: String,
                   val basis: String,
                   val totPkt: String,
                   val actWt: String,
                   val cgtWt: String,
                   val frt: String,
                   val totFrt: String,
                   val goodsCode: String,
                   val attachment: String,
                   val cod: String,
                   val codAmt: String,
                   val permit: String,
                   @NonNull val label: String,
                   val flag: String,
                   val branch: String,
                   val divCode: String,
                   val cneeMob: String,
                   val msg: String,
                   val cnorMob: String,
                   val invoiceVal: String,
                   val lat: String,
                   val lon: String,
                   val address: String,
                   val imei: String,
                   val custTbbFlag: String,
                   val isEsticker: String,
                   val cneeName: String,
                   @TypeConverters(DateConverter::class) val invoiceDate: String,
                   val custName: String,
                   val payCashCheque: String,
                   val codDdCheque: String,
                   @TypeConverters(DateConverter::class) val date: Date
): Parcelable {
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0
}