package com.schedule.app

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.mybatis.spring.annotation.MapperScan

@SpringBootApplication
@MapperScan("com.schedule.app.repository")
class ScheduleApplication

fun main(args: Array<String>) {
    runApplication<ScheduleApplication>(*args)
}
