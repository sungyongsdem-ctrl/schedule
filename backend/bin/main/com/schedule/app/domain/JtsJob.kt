package com.schedule.app.domain

import java.time.LocalDateTime

data class JtsJob(
    var jobSeq: String? = null,
    var userSeq: String? = null,
    var upJobSeq: String? = null,
    var tmpltJobSeq: String? = null,
    var jobNm: String? = null,
    var jobDtl: String? = null,
    var jobStDttm: String? = null,
    var jobEndDttm: String? = null,
    var jobStSdTstp: LocalDateTime? = null,
    var jobEndSdTstp: LocalDateTime? = null,
    var publicYn: String? = null,
    var repSeCd: String? = null,
    var repSpecialApplyDt1: String? = null,
    var repSpecialApplyDt2: String? = null,
    var repSpecialApplyDt3: String? = null,
    var monInYn: String? = null,
    var tueInYn: String? = null,
    var wedInYn: String? = null,
    var thuInYn: String? = null,
    var friInYn: String? = null,
    var satInYn: String? = null,
    var sunInYn: String? = null,
    var prgrsRto: String? = null,
    var natnCd: String? = null,
    var sysRegUser: String? = null,
    var sysRegIp: String? = null,
    var sysRegDt: String? = null,
    var sysUpdUser: String? = null,
    var sysUpdIp: String? = null,
    var sysUpdDt: String? = null
)
