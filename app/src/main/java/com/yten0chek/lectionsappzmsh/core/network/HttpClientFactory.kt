package com.yten0chek.lectionsappzmsh.core.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout

object HttpClientFactory {
    fun create(): HttpClient = HttpClient {
        followRedirects = false
        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 15_000
        }
    }
}