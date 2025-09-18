package io.coollabs.networking

import io.coollabs.screens.instances.CoolifyInstance
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.headers
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object CoolifyHttpClient {
    
    private const val DEFAULT_REQUEST_TIMEOUT = 30_000L
    private const val DEFAULT_CONNECT_TIMEOUT = 15_000L
    
    fun createClient(
        instance: CoolifyInstance,
        requestTimeoutMillis: Long = DEFAULT_REQUEST_TIMEOUT,
        connectTimeoutMillis: Long = DEFAULT_CONNECT_TIMEOUT
    ): HttpClient {
        return HttpClient{
            install(DefaultRequest) {
                url(instance.url)
                headers {
                    append("Accept", "application/json")
                    append("Content-Type", "application/json")
                }
            }
            
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                    isLenient = true
                })
            }
            
            install(HttpTimeout) {
                this.requestTimeoutMillis = requestTimeoutMillis
                this.connectTimeoutMillis = connectTimeoutMillis
                this.socketTimeoutMillis = requestTimeoutMillis
            }
            
            install(Logging) {
                level = LogLevel.INFO
            }
            
            install(HttpRequestRetry) {
                retryOnServerErrors(maxRetries = 2)
                exponentialDelay()
            }
        }
    }
}