package com.alif.app.ml.model

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpTimeoutConfig

private const val SOCKET_TIMEOUT_MS = 30_000L

/**
 * Settings for the big model download: follow Hugging Face's redirect to its CDN, never time out the whole
 * transfer (299 MB on a slow line), but give up on a connection that stays silent for 30 s.
 */
fun HttpClientConfig<*>.modelDownloadDefaults() {
    followRedirects = true
    expectSuccess = false
    install(HttpTimeout) {
        requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS
        connectTimeoutMillis = SOCKET_TIMEOUT_MS
        socketTimeoutMillis = SOCKET_TIMEOUT_MS
    }
}
