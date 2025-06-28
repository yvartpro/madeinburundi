package com.example.madeinburundi.api

import com.example.madeinburundi.data.Company
import retrofit2.http.GET

interface ApiService {
    @GET("company")
    suspend fun getCompanies(): List<Company>
}