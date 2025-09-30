package co.zw.floki.observe.util

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun LocalDateTime.toLocalTime(): String {
    return this.format(DateTimeFormatter.ofPattern("HH:mm"))
}