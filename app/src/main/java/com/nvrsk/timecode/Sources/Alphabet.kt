package com.nvrsk.timecode.Sources

import java.time.LocalDate
data class Item(val zodiac: String, val dateBefore: LocalDate, val dateAfter: LocalDate)

val alphabet = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя"

fun getZodiacs(date: LocalDate): List<Item> {
    return listOf(
        Item("козерог", LocalDate.of(date.year - 1, 12, 23), LocalDate.of(date.year, 1, 20)),
        Item("водолей", LocalDate.of(date.year, 1, 21), LocalDate.of(date.year, 2, 19)),
        Item("рыбы", LocalDate.of(date.year, 2, 20), LocalDate.of(date.year, 3, 20)),
        Item("овен", LocalDate.of(date.year, 3, 21), LocalDate.of(date.year, 4, 20)),
        Item("еелец", LocalDate.of(date.year, 4, 21), LocalDate.of(date.year, 5, 21)),
        Item("близнецы", LocalDate.of(date.year, 5, 22), LocalDate.of(date.year, 6, 21)),
        Item("рак", LocalDate.of(date.year, 6, 22), LocalDate.of(date.year, 7, 22)),
        Item("лев", LocalDate.of(date.year, 7, 23), LocalDate.of(date.year, 8, 21)),
        Item("дева", LocalDate.of(date.year, 8, 22), LocalDate.of(date.year, 9, 23)),
        Item("весы", LocalDate.of(date.year, 9, 24), LocalDate.of(date.year, 10, 23)),
        Item("скорпион", LocalDate.of(date.year, 10, 24), LocalDate.of(date.year, 11, 22)),
        Item("стрелец", LocalDate.of(date.year, 11, 23), LocalDate.of(date.year, 12, 22))
    )
}