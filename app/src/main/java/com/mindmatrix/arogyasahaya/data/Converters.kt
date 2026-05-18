package com.mindmatrix.arogyasahaya.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun vitalTypeToString(type: VitalType): String = type.name

    @TypeConverter
    fun stringToVitalType(value: String): VitalType = VitalType.valueOf(value)
}
