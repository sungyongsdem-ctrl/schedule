package com.schedule.app.domain

import java.time.LocalDateTime


data class JtsTodoTmplt(
    var todoJobSeq :  String? = null,
    var upTodoJobSeq :  String? = null,
    var todoJobSeCd :  String? = null,
    var todoStDttm :  String? = null,
    var todoEndDttm :  String? = null,
    var todoJobTitle :  String? = null,
    var publicYn :  String? = null,
    var todoRatio :  String? = null,
    var todoOrd :  String? = null,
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
