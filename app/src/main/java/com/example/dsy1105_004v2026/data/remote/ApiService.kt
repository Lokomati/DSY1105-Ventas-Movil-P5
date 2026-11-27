package com.example.dsy1105_004v2026.data.remote

import com.example.dsy1105_004v2026.data.model.PostDto
import retrofit2.http.GET

// Interfaz que define los endpoints HTTP del servicio externo de convenios
interface ApiService {

    @GET("posts")
    suspend fun getConveniosPosts(): List<PostDto>
}
