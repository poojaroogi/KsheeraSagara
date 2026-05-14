package com.ksheerasagara.app.utils

import java.text.NumberFormat
import java.util.Locale

object AppFormatters {
    fun money(value: Double): String = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(value)
}
