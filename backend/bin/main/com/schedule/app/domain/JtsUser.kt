package com.schedule.app.domain

import java.time.LocalDateTime

data class JtsUser(
//    var id: Long = 0,
//    var name: String = "",
//    var phone: String = "",
//    var mobileNumber: String? = null,
//    var password: String = "",
//    var email: String? = null,
//    var birthDate: String? = null,
//    var address: String? = null,
//    var addressDetail: String? = null,
//    var zip: String? = null,
//    var userId: String? = null,
//    var userSeCd: String? = null,
//    var profileImage: String? = null,
//    var createdAt: LocalDateTime = LocalDateTime.now(),
//    var updatedAt: LocalDateTime = LocalDateTime.now()

    var userSeq: Long = 0,
    var userId: String = "",
    var userSeCd: String = "",
    var userPwd: String = "",
    var userNm: String = "",
    var brdt: String = "",
    var mblTnenc: String = "",
    var homeTelno: String = "",
    var officeTelno: String = "",
    var faxNo: String = "",
    var homeAddr: String = "",
    var homeAddrDtl: String = "",
    var zip: String = "",
    var cval: String = "",
    var dval: String = "",
    var regDt: String = "",
    var emenc: String = "",
    var lockAt: String = "",
    var lockCnt: Long = 0,
    var lockLastPnttm: String = "",
    var startTelno: String = "",
    var middleTelno: String = "",
    var endTelno: String = "",
    var useYn: String = "",
    var sysRegUser: String = "",
    var sysRegIp: String = "",
    var sysRegDt: LocalDateTime = LocalDateTime.now(),
    var sysUpdUser: String = "",
    var sysUpdIp: String = "",
    var sysUpdDt: LocalDateTime = LocalDateTime.now()
)

data class JtsUserCredentials(
    var userSeq: String = "",
    var password: String = ""
)
