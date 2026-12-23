package com.lovelycatv.aster.autofill

enum class AutofillFieldType {
    USERNAME,
    PASSWORD,
    EMAIL,
    PHONE,
    CARD_NUMBER,
    CARD_HOLDER,
    CARD_EXPIRY,
    CARD_CVV,
    FULL_NAME,
    ADDRESS;

    companion object {
        fun fromKey(key: String): AutofillFieldType? = when (key) {
            "username" -> USERNAME
            "password" -> PASSWORD
            "email" -> EMAIL
            "phone" -> PHONE
            "cardNumber" -> CARD_NUMBER
            "cardHolder" -> CARD_HOLDER
            "cardExpiry" -> CARD_EXPIRY
            "cardCvv" -> CARD_CVV
            "fullName" -> FULL_NAME
            "address" -> ADDRESS
            else -> null
        }
    }
}
