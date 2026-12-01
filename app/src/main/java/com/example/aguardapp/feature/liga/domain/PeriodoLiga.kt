package com.example.aguardapp.feature.liga.domain

import kotlinx.datetime.LocalDate

private val NOMBRES_DE_MES = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
)

fun mesDeLaLiga(hoy: LocalDate): LocalDate = lunesDe(hoy).let { LocalDate(it.year, it.monthNumber, 1) }

fun nombreDelMes(mes: LocalDate): String = NOMBRES_DE_MES[mes.monthNumber - 1]
