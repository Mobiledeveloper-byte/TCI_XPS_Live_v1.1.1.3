package com.tciexp.ba.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tciexp.ba.room.pickup.bkg_slip.BkgSlip
import com.tciexp.ba.room.pickup.bkg_slip.BkgSlipDao
import com.tciexp.ba.room.pickup.entry.*
import com.tciexp.ba.room.pickup.esticker.Esticker
import com.tciexp.ba.room.pickup.esticker.EstickerDao
import kotlinx.coroutines.CoroutineScope

const val BA_ROOM_DB = "baRoomDb"

@Database(entities = arrayOf(Pickup::class, Basis::class, IntlCountries::class, IntlGateways::class,
        Division::class, BkgSlip::class, Esticker::class),
        version = 18, exportSchema = false)
@TypeConverters(DateConverter::class)
public abstract class BaRoomDatabase : RoomDatabase() {
    abstract fun pickupDao(): PickupDao
    abstract fun bkgSlipDao(): BkgSlipDao
    abstract fun eStickerDao(): EstickerDao

    companion object {
        // Singleton prevents multiple instances of database opening at the
        // same time.
        @Volatile
        private var INSTANCE: BaRoomDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): BaRoomDatabase {
            val tempInstance = INSTANCE

            if (tempInstance != null) {
                return tempInstance
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(context.applicationContext,
                        BaRoomDatabase::class.java,
                        BA_ROOM_DB)
                        .fallbackToDestructiveMigration()
                        .build()
                INSTANCE = instance
                return instance
            }
        }
    }
}