package com.lovelycatv.aster.autofill

data class AutofillCandidate(
    val itemId: String,
    val title: String,
    val typeId: String,
    val values: Map<AutofillFieldType, String>,
)
