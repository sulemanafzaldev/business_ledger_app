package com.bkuc.businessledger.utils

import java.text.NumberFormat
import java.util.Locale

fun formatRs(amount: Double): String =
    "Rs " + NumberFormat.getIntegerInstance(Locale.US).format(amount.toLong())