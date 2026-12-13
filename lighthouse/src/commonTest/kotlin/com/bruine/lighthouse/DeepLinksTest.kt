package com.bruine.lighthouse

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DeepLinksTest {
    @Test
    fun aSchemeKeepsItsDoubleSlash() {
        assertEquals("firstbites://app/food-log", deepLinkUri("firstbites://app", "food-log"))
        assertEquals("firstbites://app/food-log", deepLinkUri("firstbites://app/", "/food-log"))
        assertEquals("https://example.com/a/b", deepLinkUri("https://example.com", "a/b"))
        assertEquals("/screena", deepLinkUri("", "screena"))
    }

    @Test
    fun theAutomaticPathIsTheRouteNameInKebabCase() {
        assertEquals("food-log", deepLinkPathOf("FoodLogRoute"))
        assertEquals("dashboard", deepLinkPathOf("DashboardRoute"))
        assertEquals("schema-detail2", deepLinkPathOf("SchemaDetail2Route"))
    }

    @Test
    fun aNewerLinkReplacesOneThatWaits() {
        DeepLinks.open("demo://app/a")
        DeepLinks.open("demo://app/b")
        assertEquals("demo://app/b", DeepLinks.requests.value)
        assertEquals("demo://app/b", DeepLinks.take())
        assertNull(DeepLinks.requests.value)
    }
}
