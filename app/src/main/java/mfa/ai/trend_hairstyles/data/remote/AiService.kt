package mfa.ai.trend_hairstyles.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url

interface AiService {
    @POST
    suspend fun generateImage(
        @Url url : String,
        @Header("x-goog-api-key") token: String,
        @Body request: RequestModel
    ) : Response<ResponseModel>
}