package com.chooloo.www.chooloolib.testing

import com.chooloo.www.chooloolib.domain.model.PhoneLookup
import com.chooloo.www.chooloolib.domain.repository.PhoneRepository

class FakePhoneRepository(private val lookups: Map<String, PhoneLookup> = emptyMap()) :
    PhoneRepository {
    var canRead = true

    override suspend fun lookup(number: String): PhoneLookup? = lookups[number]

    override suspend fun isKnown(number: String): Boolean? =
        if (canRead) number in lookups else null
}
