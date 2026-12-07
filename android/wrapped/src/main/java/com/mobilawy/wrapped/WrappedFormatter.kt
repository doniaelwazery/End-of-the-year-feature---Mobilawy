package com.mobilawy.wrapped

import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import java.text.DateFormatSymbols
import java.text.NumberFormat
import java.util.Locale

/** Number, money, month and copy formatting in the user's locale. */
internal class WrappedFormatter(
    private val resources: Resources,
    val currency: String,
    val locale: Locale = resources.configuration.locales[0] ?: Locale.getDefault(),
) {
    private val numbers = NumberFormat.getIntegerInstance(locale)
    private val months = DateFormatSymbols.getInstance(locale)

    fun number(value: Int): String = numbers.format(value)

    fun money(value: Int): String = string(R.string.wrapped_money, currency, number(value))

    /** The year is never grouped ("2026", not "2,026"). */
    fun year(value: Int): String = value.toString()

    fun month(month: Int): String = months.months.getOrNull(month - 1).orEmpty()

    fun shortMonth(month: Int): String = months.shortMonths.getOrNull(month - 1).orEmpty()

    fun string(@StringRes id: Int, vararg args: Any): String =
        if (args.isEmpty()) resources.getString(id) else resources.getString(id, *args)

    fun plural(@PluralsRes id: Int, count: Int, vararg args: Any): String =
        resources.getQuantityString(id, count, *args)
}
