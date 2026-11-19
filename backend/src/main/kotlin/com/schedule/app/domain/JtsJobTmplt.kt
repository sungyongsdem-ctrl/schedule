package com.schedule.app.domain

import java.time.LocalDateTime


data class JtsJobTmplt(
    var jobSeq :  String? = null,
    var userSeq :  String? = null,
    var upJobSeq :  String? = null,
    var coworkSeq :  String? = null,
    var jobNm :  String? = null,
    var jobStDt :  String? = null,
    var jobEndDt:  String? = null,
    var jobStDttm :  String? = null,
    var jobEndDttm :  String? = null,
    var publicYn :  String? = null,
    var weekSeCd :  String? = null,
    var daySeAplyDt :  String? = null,
    var satInYn :  String? = null,
    var sunInYn :  String? = null,
    var prgrsRto :  String? = null,
    var mainJobYn :  String? = null,
    var sysRegUser :  String? = null,
    var sysRegIp :  String? = null,
    var sysRegDt :  String? = null,
    var sysUpdUser :  String? = null,
    var sysUpdIp :  String? = null,
    var sysUpdDt :  String? = null,
    var progress: Int? = null,
    var sender: JtsUser = JtsUser(),
    var messageType: MessageType = MessageType.TEXT,
    var createdAt: LocalDateTime = LocalDateTime.now()
)
