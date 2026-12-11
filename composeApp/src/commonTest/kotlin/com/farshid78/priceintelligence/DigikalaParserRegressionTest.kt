package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DigikalaParserRegressionTest {

    private val fixture = """
        {"status":200,"data":{"product":{"id":12345,"title_fa":"گوشی تست","title_en":"","url":{"uri":"/product/dkp-12345/test"},"status":"marketable","brand":{"title_fa":"برند تست"},"images":{"main":{"url":["https://img.example.com/1.jpg"]}},"default_variant":{"price":{"selling_price":1000000,"rrp_price":1200000},"seller":{"title":"فروشنده تست"}},"warranty":{"title_fa":"گارانتی تست"}}}}
    """.trimIndent()

    @Test
    fun parseValidResponse() {
        val c = DigikalaConnector()
        val d = c.parseResponse(fixture)
        assertNotNull(d)
        assertEquals("گوشی تست", d.title)
        assertEquals("https://www.digikala.com/product/dkp-12345/test", d.url)
        assertEquals("برند تست", d.brand)
        assertEquals("1000000", d.specs["selling_price"])
        assertEquals("1200000", d.specs["rrp_price"])
        assertEquals("فروشنده تست", d.specs["seller"])
        assertEquals("گارانتی تست", d.specs["warranty"])
        assertTrue(d.images.isNotEmpty())
    }

    @Test
    fun parseInvalidReturnsNull() {
        val c = DigikalaConnector()
        assertEquals(null, c.parseResponse("not json"))
        assertEquals(null, c.parseResponse("{}"))
    }

    @Test
    fun validateResultWorks() {
        val c = DigikalaConnector()
        val d = c.parseResponse(fixture)!!
        assertTrue(c.validateResult(d))
    }
}