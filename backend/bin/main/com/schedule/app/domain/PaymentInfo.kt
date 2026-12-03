package com.schedule.app.domain

data class PaymentInfo(
    var id: Long = 0,
    var user: JtsUser = JtsUser(),
    var cardCompany: String = "",
    var cardNumber: String = "",
    var cardHolder: String = ""
)
