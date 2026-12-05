package com.tciexp.ba.room.pickup.esticker

import android.os.Parcelable
import androidx.annotation.NonNull
import androidx.room.*
import com.tciexp.ba.room.DateConverter
import com.tciexp.ba.room.pickup.entry.PickupConstants
import kotlinx.android.parcel.Parcelize

@Parcelize
@Entity(tableName = PickupConstants.TABLE_PICKUP_STICKER, indices = [Index(value = ["stickerNo"], unique = true)])
data class Esticker(val stickerNo: String,
                    val dwbNo: String,
                    val custCode: String,
                    val cnor: String,
                    val invoice: String,
                    val pickupBrn: String,
                    val pincode: String,
                    val cneeMob: String,
                    val dlyBrn: String,
                    val basis: String,
                    val totPkts: String,
                    val actWt: String,
                    val cgdWt: String,
                    val frt: String,
                    val totFrt: String,
                    val codeYn: String,
                    val codAmnt: String,
                    val permit: String,
                    val attachment: String,
                    val fromSeries: String,
                    val audUser: String,
                    val baCode: String,
                    val divCode: String,
                    val goodsCode: String,
                    val isEsticker: String,
                    val imeiNo: String,
                    val mobileBa: String,
                    val tbbFlag: String,
                    val custName: String,
                    @TypeConverters(DateConverter::class) val audDate: String
) : Parcelable {
    @NonNull @ColumnInfo(name = "printFlag", defaultValue = "N")
    var printFlag: String = "N"
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0
    @TypeConverters(DateConverter::class)
    var printDate: String = ""
}