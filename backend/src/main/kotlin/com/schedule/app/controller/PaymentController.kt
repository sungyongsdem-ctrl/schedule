package com.schedule.app.controller

import com.schedule.app.domain.PaymentInfo
import com.schedule.app.domain.User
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
    fun get(@AuthenticationPrincipal user: User): ResponseEntity<PaymentDto?> {
        val payment = paymentInfoRepository.findByUserId(user.id).orElse(null)
        return ResponseEntity.ok(payment?.let { PaymentDto.from(it) })
    }

    @PostMapping
    fun save(@AuthenticationPrincipal user: User, @RequestBody req: PaymentRequest): ResponseEntity<PaymentDto> {
        val payment = paymentInfoRepository.save(PaymentInfo(user = user, cardCompany = req.cardCompany, cardNumber = req.cardNumber, cardHolder = req.cardHolder))
        return ResponseEntity.ok(PaymentDto.from(payment))
    }

    @PutMapping
    fun update(@AuthenticationPrincipal user: User, @RequestBody req: PaymentRequest): ResponseEntity<PaymentDto> {
        val payment = paymentInfoRepository.findByUserId(user.id).orElseThrow { IllegalArgumentException("결재 정보가 없습니다") }
        payment.cardCompany = req.cardCompany
        payment.cardNumber = req.cardNumber
        payment.cardHolder = req.cardHolder
        return ResponseEntity.ok(PaymentDto.from(paymentInfoRepository.save(payment)))
    }
}
