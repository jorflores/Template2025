package com.example.android_login_auth.service


import com.example.template2025.constants.AuthConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class LoginRequest(val firebaseToken: String)
data class UserDto(val id: String, val email: String, val isAdmin: Boolean)
data class LoginResponse(val token: String, val user: UserDto)

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("me")
    suspend fun me(@Header("Authorization") authorization: String): UserDto

    companion object {

        private val client by lazy {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            OkHttpClient.Builder()
                .addInterceptor(logging)
                .build()
        }

        val instance: AuthApi by lazy {
            Retrofit.Builder()
                .baseUrl(AuthConfig.API_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build()
                .create<AuthApi>()
        }
    }


}

