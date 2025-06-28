package com.example.madeinburundi.data

import com.example.madeinburundi.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.request.get

object ProductRepo {
    suspend fun getProducts(): List<Product> {
        return try {
            ApiClient.client.get("https://mib.vovota.bi/api/product").body()
        } catch (e: Exception) {
            emptyList()
        }
    }
}