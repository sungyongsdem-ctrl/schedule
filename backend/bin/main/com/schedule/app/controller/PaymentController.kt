package com.schedule.app.controller

import com.schedule.app.domain.PaymentInfo
import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.PaymentDto
import com.schedule.app.dto.PaymentRequest
import com.schedule.app.repository.PaymentInfoRepository
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/payment")
class PaymentController(private val paymentInfoRepository: PaymentInfoRepository) {

    @GetMapping
    fun get(@AuthenticationPrincipal user: JtsUser): ResponseEntity<PaymentDto?> {
        val payment = paymentInfoRepository.findByUserId(user.userSeq).orElse(null)
        return ResponseEntity.ok(payment?.let { PaymentDto.from(it) })
    }

    @PostMapping
    fun save(@AuthenticationPrincipal user: JtsUser, @RequestBody req: PaymentRequest): ResponseEntity<PaymentDto> {
        val payment = PaymentInfo(user = user, cardCompany = req.cardCompany, cardNumber = req.cardNumber, cardHolder = req.cardHolder)
        paymentInfoRepository.insert(payment)
        return ResponseEntity.ok(PaymentDto.from(payment))
    }

    @PutMapping
    fun update(@AuthenticationPrincipal user: JtsUser, @RequestBody req: PaymentRequest): ResponseEntity<PaymentDto> {
        val payment = paymentInfoRepository.findByUserId(user.userSeq).orElseThrow { IllegalArgumentException("결재 정보가 없습니다") }
        payment.cardCompany = req.cardCompany
        payment.cardNumber = req.cardNumber
        payment.cardHolder = req.cardHolder
        paymentInfoRepository.update(payment)
        return ResponseEntity.ok(PaymentDto.from(payment))
    }
}
