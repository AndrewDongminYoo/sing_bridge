package io.github.andrewdongminyoo.singbridge.theme

import kotlin.concurrent.Volatile
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal class BundledFontByteCache {
    private val mutex = Mutex()
    private val inFlight = mutableMapOf<String, CompletableDeferred<ByteArray>>()

    @Volatile
    private var loadedSnapshot: Map<String, ByteArray> = emptyMap()

    fun getIfLoaded(key: String): ByteArray? = loadedSnapshot[key]

    suspend fun getOrLoad(key: String, load: suspend () -> ByteArray): ByteArray {
        loadedSnapshot[key]?.let { return it }

        var isOwner = false
        val deferred = mutex.withLock {
            loadedSnapshot[key]?.let { return it }
            inFlight[key] ?: CompletableDeferred<ByteArray>().also {
                inFlight[key] = it
                isOwner = true
            }
        }

        if (!isOwner) return deferred.await()

        return try {
            val bytes = load()
            withContext(NonCancellable) {
                mutex.withLock {
                    loadedSnapshot = loadedSnapshot + (key to bytes)
                    inFlight.remove(key)
                }
            }
            deferred.complete(bytes)
            bytes
        } catch (error: Throwable) {
            withContext(NonCancellable) {
                mutex.withLock {
                    if (inFlight[key] === deferred) inFlight.remove(key)
                }
            }
            deferred.completeExceptionally(error)
            throw error
        }
    }
}
