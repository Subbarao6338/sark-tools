package com.toolbox.devtools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EpicAdvancedEngineTest {

    @Test
    fun csvToMarkdownTable_alignsAndFormats() {
        val md = EpicAdvancedEngine.csvToMarkdownTable("Name,Role\nSark,Tools", "center")
        assertTrue(md.contains("| Name | Role |"))
        assertTrue(md.contains("| :---: | :---: |"))
        assertTrue(md.contains("| Sark | Tools |"))
    }

    @Test
    fun csvToJson_handlesQuotedCommas() {
        val json = EpicAdvancedEngine.csvToJson("name,note\n\"Alpha\",\"a, b\"")
        assertTrue(json.contains("\"name\": \"Alpha\""))
        assertTrue(json.contains("\"note\": \"a, b\""))
    }

    @Test
    fun formatKql_breaksOnPipesOutsideQuotes() {
        val formatted = EpicAdvancedEngine.formatKql("T | where msg != 'a|b' | take 5")
        val lines = formatted.lines()
        assertEquals(3, lines.size)
        assertEquals("T", lines[0])
        assertEquals("| where msg != 'a|b'", lines[1])
        assertEquals("| take 5", lines[2])
    }

    @Test
    fun cronValidator_acceptsValidAndRejectsBad() {
        assertTrue(EpicAdvancedEngine.validateAndExplainCron("0 */6 * * 1-5").valid)
        assertFalse(EpicAdvancedEngine.validateAndExplainCron("99 * * * *").valid)
        assertFalse(EpicAdvancedEngine.validateAndExplainCron("0 * *").valid)
    }

    @Test
    fun minifyCode_stripsCommentsAndWhitespace() {
        val out = EpicAdvancedEngine.minifyCode("/* c */\nbody {\n  color: red;\n}", "css")
        assertEquals("body{color:red;}", out)
    }

    @Test
    fun decodeJwtSafe_parsesHeaderAndPayload() {
        val jwt = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IlNhcmsifQ.sig"
        val res = EpicAdvancedEngine.decodeJwtSafe(jwt)
        assertTrue(res.valid)
        assertTrue(res.headerJson.contains("HS256"))
        assertTrue(res.payloadJson.contains("Sark"))
    }

    @Test
    fun validateXmlTagBalance_detectsErrors() {
        assertTrue(EpicAdvancedEngine.validateXmlTagBalance("<root><a/><b id=\"1\">hi</b></root>").first)
        assertFalse(EpicAdvancedEngine.validateXmlTagBalance("<root><a></b></root>").first)
        assertFalse(EpicAdvancedEngine.validateXmlTagBalance("<root><a>").first)
    }
}
