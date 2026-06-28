package com.schedule.app.domain

import jakarta.persistence.*

@Entity
@Table(name = "payment_infos")
data class PaymentInfo(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    val user: User,

    var cardCompany: String,
    var cardNumber: String,
    var cardHolder: String
)
