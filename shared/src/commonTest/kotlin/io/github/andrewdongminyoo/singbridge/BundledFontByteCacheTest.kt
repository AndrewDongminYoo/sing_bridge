package io.github.andrewdongminyoo.singbridge

import io.github.andrewdongminyoo.singbridge.theme.BundledFontByteCache
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking

class BundledFontByteCacheTest {
    @Test
    fun concurrentLoadsReadFileOnceAndShareSameByteArrayReference() = runBlocking {
        val cache = BundledFontByteCache()
        val gate = CompletableDeferred<Unit>()
        var readCount = 0
        val payload = byteArrayOf(1, 2, 3, 4)

        val first = async {
            cache.getOrLoad("noto_sans_kr") {
                readCount++
                gate.await()
                payload
            }
        }
        val second = async {
            cache.getOrLoad("noto_sans_kr") {
                readCount++
                byteArrayOf(9, 9, 9)
            }
        }

        gate.complete(Unit)
        val (a, b) = awaitAll(first, second)

        assertEquals(1, readCount)
        assertSame(payload, a)
        assertSame(payload, b)
        assertSame(payload, cache.getIfLoaded("noto_sans_kr"))
    }

    @Test
    fun subsequentReadsReuseCachedBytesAndIsolateDistinctKeys() = runBlocking {
        val cache = BundledFontByteCache()
        var krReads = 0
        var jpReads = 0
        val krBytes = byteArrayOf(10, 20)
        val jpBytes = byteArrayOf(30, 40)

        assertNull(cache.getIfLoaded("noto_sans_kr"))

        val firstKr = cache.getOrLoad("noto_sans_kr") {
            krReads++
            krBytes
        }
        val secondKr = cache.getOrLoad("noto_sans_kr") {
            krReads++
            byteArrayOf(99)
        }
        val firstJp = cache.getOrLoad("noto_sans_jp") {
            jpReads++
            jpBytes
        }

        assertEquals(1, krReads)
        assertEquals(1, jpReads)
        assertSame(krBytes, firstKr)
        assertSame(krBytes, secondKr)
        assertSame(jpBytes, firstJp)
    }

    @Test
    fun failedLoadDoesNotPoisonCacheAndAllowsRetry() = runBlocking {
        val cache = BundledFontByteCache()
        var attempts = 0
        val recovered = byteArrayOf(7, 8)

        assertFailsWith<IllegalStateException> {
            cache.getOrLoad("noto_sans_kr") {
                attempts++
                error("Temporary read failure")
            }
        }
        assertNull(cache.getIfLoaded("noto_sans_kr"))

        val bytes = cache.getOrLoad("noto_sans_kr") {
            attempts++
            recovered
        }

        assertEquals(2, attempts)
        assertSame(recovered, bytes)
        assertSame(recovered, cache.getIfLoaded("noto_sans_kr"))
    }
}
