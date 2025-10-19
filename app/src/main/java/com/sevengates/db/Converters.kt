package com.sevengates.db

import androidx.room.TypeConverter
import com.sevengates.domain.logger.SetAdvice
import com.sevengates.domain.logger.UnilateralSide
import org.json.JSONArray
import java.time.LocalDate

class DateConverters {
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let { LocalDate.ofEpochDay(it) }

    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()
}

class EnumConverters {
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

class ListConverters {
    @TypeConverter
    fun fromStringList(json: String?): List<String> = json.toJsonList { index -> optString(index) }

    @TypeConverter
    fun stringListToJson(values: List<String>?): String? = values?.toJsonArray { put(it) }

    @TypeConverter
    fun fromFloatList(json: String?): List<Float> = json.toJsonList { optDouble(it).toFloat() }

    @TypeConverter
    fun floatListToJson(values: List<Float>?): String? = values?.toJsonArray { put(it) }
}

private inline fun <T> String?.toJsonList(extract: JSONArray.(Int) -> T): List<T> {
    if (this.isNullOrBlank()) return emptyList()
    val array = JSONArray(this)
    return buildList {
        for (index in 0 until array.length()) {
            add(array.extract(index))
        }
    }
}

private inline fun <T> List<T>.toJsonArray(putter: JSONArray.(T) -> Unit): String {
    val array = JSONArray()
    for (value in this) {
        array.putter(value)
    }
    return array.toString()
}
