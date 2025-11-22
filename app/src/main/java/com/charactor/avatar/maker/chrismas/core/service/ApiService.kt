package com.charactor.avatar.maker.chrismas.core.service
import com.charactor.avatar.maker.chrismas.data.model.PartAPI
import retrofit2.Response
import retrofit2.http.GET
interface ApiService {
    @GET("/api/ST162_ArcaneCharacterCreator")
    suspend fun getAllData(): Response<Map<String, List<PartAPI>>>
}