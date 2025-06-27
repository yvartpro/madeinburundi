package com.example.madeinburundi.data

import com.example.madeinburundi.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.request.get

object CompanyRepo {
    suspend fun getCompanies(): List<Company> {
        return try {
            ApiClient.client.get("https://mib.vovota.bi/api/company").body()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
