package com.example.madeinburundi.data

import com.example.madeinburundi.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

object AuthRepo {
	suspend fun registerUser(fullName: String, phoneNumber: String, password: String): Boolean {
		return try {
			val resp = ApiClient.client.post("https://mib.vovota.bi/api/register/") {
				contentType(ContentType.Application.Json)
				setBody(UserRegister(fullName, phoneNumber, password))
			}
			resp.status == HttpStatusCode.Created || resp.status == HttpStatusCode.OK
		}catch (e: Exception){
			false
		}
	}
	
	suspend fun loginUser(phoneNumber: String, password: String): Token  {
		return try {
			val resp = ApiClient.client.post("https://mib.vovota.bi/api/token/") {
				contentType(ContentType.Application.Json)
				setBody(UserLogin(phoneNumber, password))
			}
			resp.body()
		}catch (e: Exception){
			Token("","")
		}
	}
}