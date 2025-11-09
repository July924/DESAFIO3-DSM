package recursos.data.repository

import recursos.data.api.RetrofitClient
import recursos.data.model.Resource
import retrofit2.Response

class RecursosRepository {
    private val api = RetrofitClient.api

    suspend fun getAll(): Response<List<Resource>> = api.getResources()
    suspend fun get(id: String): Response<recursos.data.model.Resource> = api.getResource(id)
    suspend fun create(resource: Resource): Response<Resource> = api.addResource(resource)
    suspend fun update(id: String, resource: Resource): Response<Resource> = api.updateResource(id, resource)
    suspend fun delete(id: String): Response<Unit> = api.deleteResource(id)
}
