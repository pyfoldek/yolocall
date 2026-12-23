package com.chooloo.www.chooloolib.domain.repository

import com.chooloo.www.chooloolib.domain.model.PhoneLookup

interface PhoneRepository {
    suspend fun lookup(number: String): PhoneLookup?

    /** Null when contacts can't be read, which is not the same as an unknown number. */
    suspend fun isKnown(number: String): Boolean?
}
