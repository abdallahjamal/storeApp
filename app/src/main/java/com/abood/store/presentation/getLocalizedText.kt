package com.abood.store.presentation

import java.util.Locale

fun getLocalizedText(ar: String?, en: String?): String {
    return if (Locale.getDefault().language == "ar") ar ?: en.orEmpty()
    else en ?: ar.orEmpty()
}
