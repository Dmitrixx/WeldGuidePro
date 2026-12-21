package com.weldguide.pro.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProcedureSearchTest {

    private val procedure = Procedure(
        id = "welding-signals",
        title = "Сварочные сигналы KUKA",
        subtitle = "Проверка карты сигналов WAGO 750-334",
        icon = "⚡",
        category = "wiring",
        steps = listOf(
            Step(
                title = "Команда сварки",
                text = "Проверьте OUT 25 и состояние источника Q8p.",
                caption = "Карта выходов KRC2",
                msgText = "Пример сообщения TPA20 — сверяйте полный текст.",
                checks = listOf("Проверить контакт INTERBUS."),
                legend = listOf(
                    LegendItem("25", "Welding On", "Выход OUT 25 из локальной карты поста.")
                )
            )
        )
    )

    @Test
    fun findsSignalWhenUserOmitsSeparator() {
        assertTrue(procedure.matchesSearchQuery("OUT25"))
    }

    @Test
    fun findsDeviceNumberWhenUserUsesDifferentSeparator() {
        assertTrue(procedure.matchesSearchQuery("750 334"))
    }

    @Test
    fun findsDiagnosticCodeWithInsertedSpace() {
        assertTrue(procedure.matchesSearchQuery("TPA 20"))
    }

    @Test
    fun searchRemainsCaseInsensitive() {
        assertTrue(procedure.matchesSearchQuery("kuka"))
    }

    @Test
    fun unrelatedQueryDoesNotMatch() {
        assertFalse(procedure.matchesSearchQuery("servo motor overload"))
    }

    @Test
    fun punctuationOnlyQueryDoesNotHideAllResults() {
        assertTrue(procedure.matchesSearchQuery("---"))
    }
}
