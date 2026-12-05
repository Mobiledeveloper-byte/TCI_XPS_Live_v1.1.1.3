package com.tciexp.ba.room

import androidx.room.TypeConverter
import java.util.*

class DateConverter {

    @TypeConverter
    fun fromTimestamp(dateLong: Long?): Date? {
//        return if (dateLong == null) null else Date(dateLong)
        return dateLong?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time!!.toLong()
    }
}