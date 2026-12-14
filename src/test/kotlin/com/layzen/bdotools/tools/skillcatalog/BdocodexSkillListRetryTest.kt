package com.layzen.bdotools.tools.skillcatalog

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BdocodexSkillListRetryTest {
    @Test
    fun retriesJsonStringThenAcceptsValidEnvelopeWithBom() {
        val bodies = listOf("\"\"", "\uFEFF{\"data\":\"<div>skill tree</div>\"}").iterator()
        val messages = mutableListOf<String>()

        val data = loadBdocodexSkillList("bdocodex", messages::add, attempts = 2, pauseMs = 0) {
            bodies.next()
        }

        assertEquals("<div>skill tree</div>", data)
        assertEquals(1, messages.size)
        assertEquals(false, bodies.hasNext())
    }

    @Test
    fun retriesBlankDataAndFailsAfterLastAttempt() {
        var requests = 0
        val error = assertFailsWith<IOException> {
            loadBdocodexSkillList("bdocodex", {}, attempts = 3, pauseMs = 0) {
                requests++
                "{\"data\":\"  \"}"
            }
        }

        assertEquals(3, requests)
        assertEquals("пустое поле data", error.message)
    }

    @Test
    fun retriesPersistentMalformedResponseAndPropagatesFailure() {
        var requests = 0
        val error = assertFailsWith<IOException> {
            loadBdocodexSkillList("bdocodex", {}, attempts = 3, pauseMs = 0) {
                requests++
                "\"\""
            }
        }

        assertEquals(3, requests)
        assertEquals("некорректный JSON ответа", error.message)
    }
}
