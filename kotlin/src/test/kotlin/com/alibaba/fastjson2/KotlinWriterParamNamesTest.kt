package com.alibaba.fastjson2

import com.alibaba.fastjson2.util.KotlinUtils
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Guards writer-path Kotlin constructor-parameter-name resolution.
 * KotlinUtils must resolve names through the public kotlin.reflect API,
 * not internal kotlin.reflect.jvm.internal classes (issues #7620, #3579).
 */
class KotlinWriterParamNamesTest {
    data class WriterProbe(val alpha: Long, val beta: String)

    data class GenericProbe<T>(val data: T, val ts: Long)

    @Test
    fun paramNamesResolvedViaPublicApi() {
        assertArrayEquals(
            arrayOf("alpha", "beta"),
            KotlinUtils.getKoltinConstructorParameters(WriterProbe::class.java)
        )
    }

    @Test
    fun dataClassSerializes() {
        assertEquals(
            """{"alpha":7,"beta":"x"}""",
            JSON.toJSONString(WriterProbe(7, "x"))
        )
    }

    @Test
    fun genericDataClassSerializes() {
        assertEquals(
            """{"data":{"alpha":1,"beta":"y"},"ts":2}""",
            JSON.toJSONString(GenericProbe(WriterProbe(1, "y"), 2))
        )
    }
}
