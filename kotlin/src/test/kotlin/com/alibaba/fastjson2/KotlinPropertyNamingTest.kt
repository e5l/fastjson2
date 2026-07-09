package com.alibaba.fastjson2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Kotlin properties whose getters start with two capitals (cId -> getCId) must serialize
 * under the real property name, not the JavaBeans decapitalization ("CId").
 * The previous JavaBeans-derived name is kept as an alternate reader name for compatibility.
 */
class KotlinPropertyNamingTest {
    data class Ids(val cId: Long, val xURL: String)

    class MutableIds {
        var mId: Int = 0
    }

    @Test
    fun writerUsesPropertyNames() {
        assertEquals(
            """{"cId":2,"xURL":"u"}""",
            JSON.toJSONString(Ids(2, "u"))
        )
        val m = MutableIds()
        m.mId = 5
        assertEquals("""{"mId":5}""", JSON.toJSONString(m))
    }

    @Test
    fun roundTripValProperties() {
        val json = JSON.toJSONString(Ids(2, "u"))
        assertEquals(Ids(2, "u"), JSON.parseObject(json, Ids::class.java))
    }

    @Test
    fun roundTripVarProperties() {
        val m = MutableIds()
        m.mId = 5
        val back = JSON.parseObject(JSON.toJSONString(m), MutableIds::class.java)
        assertEquals(5, back.mId)
    }

    @Test
    fun readerAcceptsLegacyJavaBeansName() {
        // JSON produced by earlier fastjson2 versions used the JavaBeans-derived name
        val back = JSON.parseObject("""{"MId":5}""", MutableIds::class.java)
        assertEquals(5, back.mId)
    }
}
