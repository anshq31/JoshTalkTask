package com.ansh.joshtask.data

import com.ansh.joshtask.data.dto.ProductDto
import com.ansh.joshtask.data.dto.ProductResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
class ApiClient() {

    private val  client = HttpClient{
        install(ContentNegotiation){
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }

    suspend fun getTextForReadingTask(): String{
        return try {
            val response = client.get("https://dummyjson.com/products?limit=1")
                .body<ProductResponse>()

            response.products.firstOrNull()?.description
                ?: "Failed to load text. Please try again"
        }catch (e: Exception){
            "Failed to load text: ${e.message}"
        }
    }
}