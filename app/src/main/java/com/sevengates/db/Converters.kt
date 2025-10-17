package com.sevengates.db

import androidx.room.TypeConverter
import com.sevengates.domain.logger.SetAdvice
import com.sevengates.domain.logger.UnilateralSide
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

    @TypeConverter
    fun fromSetAdvice(name: String?): SetAdvice? = name?.let { SetAdvice.valueOf(it) }

    @TypeConverter
    fun setAdviceToString(advice: SetAdvice?): String? = advice?.name

    @TypeConverter
    fun fromUnilateralSide(name: String?): UnilateralSide? = name?.let { UnilateralSide.valueOf(it) }

    @TypeConverter
    fun unilateralSideToString(side: UnilateralSide?): String? = side?.name
}
