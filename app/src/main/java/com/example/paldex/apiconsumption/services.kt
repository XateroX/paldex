package com.example.paldex.api_consumption

import com.example.paldex.apiconsumption.CsrfToken
import com.example.paldex.apiconsumption.DexData
import com.example.paldex.apiconsumption.DexEntriesAndId
import com.example.paldex.apiconsumption.DexGetResponse
import com.example.paldex.apiconsumption.SimpleData
import com.example.paldex.apiconsumption.UploadResponse
import com.example.paldex.data.PokeDexClass
import com.google.gson.GsonBuilder
import okhttp3.Credentials
import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.Request
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit


private const val BASE_URL =
    "https://bossbattle-crun-image-b44od7ek5a-uc.a.run.app"

val gson = GsonBuilder()
    .setLenient()
    .create()

var okHttpClient = okhttp3.OkHttpClient.Builder()
    .connectTimeout(30,TimeUnit.MINUTES)
    .readTimeout(30, TimeUnit.MINUTES)
    .build()

/*
var headerAuthorizationInterceptor = Interceptor { chain ->
    var request = chain.request()
    val headers: Headers = request.headers().newBuilder().add("X-CSRFToken", csrfToken).build()
    request = request.newBuilder().headers(headers).build()
    chain.proceed(request)
}
*/

/**
 * Use the Retrofit builder to build a retrofit object using a kotlinx.serialization converter
 */
private val retrofit = Retrofit.Builder()
    .addConverterFactory(GsonConverterFactory.create(gson))
    .baseUrl(BASE_URL)
    .client(okHttpClient)
    .build()

/**
 * Retrofit service object for creating api calls
 */
interface TestApiService {
    @POST("/post_pokedex")
    suspend fun upload_pokedex(@Header("X-CSRFToken") token:String, @Body postData: DexData): UploadResponse//Call<SimpleData>

    @GET("/get-csrf-token/")
    suspend fun get_csrf_token(): CsrfToken

    @POST("/get_pokedex")
    suspend fun get_dex(@Header("X-CSRFToken") token:String, @Body dexId: Int): DexEntriesAndId

}

/**
 * A public Api object that exposes the lazy-initialized Retrofit service
 */
object DEXApi {
    val retrofitService: TestApiService by lazy {
        retrofit.create(TestApiService::class.java)
    }
}
