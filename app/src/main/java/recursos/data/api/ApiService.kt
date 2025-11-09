package recursos.data.api

import recursos.data.model.Resource
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("resources")
    suspend fun getResources(): Response<List<Resource>>

    @GET("resources/{id}")
    suspend fun getResource(@Path("id") id: String): Response<Resource>

    @POST("resources")
    suspend fun addResource(@Body resource: Resource): Response<Resource>

    @PUT("resources/{id}")
    suspend fun updateResource(@Path("id") id: String, @Body resource: Resource): Response<Resource>

    @DELETE("resources/{id}")
    suspend fun deleteResource(@Path("id") id: String): Response<Unit>
}
