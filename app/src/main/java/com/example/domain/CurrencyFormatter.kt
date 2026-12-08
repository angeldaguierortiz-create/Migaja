package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyFormatter {

    private val usdSymbols = DecimalFormatSymbols(Locale.US).apply {
        decimalSeparator = '.'
        groupingSeparator = ','
    }

    private val bsSymbols = DecimalFormatSymbols(Locale("es", "VE")).apply {
        decimalSeparator = ','
        groupingSeparator = '.'
    }

    private val usdFormat = DecimalFormat("'$'#,##0.00", usdSymbols)
    private val bsFormat = DecimalFormat("'Bs.' #,##0.00", bsSymbols)
    private val rateFormat = DecimalFormat("#,##0.00", bsSymbols)
    private val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale("es", "ES"))
    private val shortDateFormat = SimpleDateFormat("dd/MM/yy", Locale("es", "ES"))

    fun formatUsd(amountUsd: Double): String {
        val safe = if (amountUsd.isNaN() || amountUsd.isInfinite()) 0.0 else amountUsd
        return if (safe < 0) "-${usdFormat.format(-safe)}" else usdFormat.format(safe)
    }

    fun formatBs(amountUsd: Double, bcvRate: Double): String {
        val bs = amountUsd * bcvRate
        val safe = if (bs.isNaN() || bs.isInfinite()) 0.0 else bs
        return if (safe < 0) "-${bsFormat.format(-safe)}" else bsFormat.format(safe)
    }

    fun formatBcvRate(rate: Double): String = "BCV: Bs. ${rateFormat.format(rate)}"

    fun formatDateTime(timestamp: Long): String = dateFormat.format(Date(timestamp))

    fun formatShortDate(timestamp: Long): String = shortDateFormat.format(Date(timestamp))
}
