package com.sevengates.db

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let { LocalDate.ofEpochDay(it) }

    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun fromSessionType(name: String?): SessionType? = name?.let { SessionType.valueOf(it) }

    @TypeConverter
    fun sessionTypeToString(type: SessionType?): String? = type?.name
}
