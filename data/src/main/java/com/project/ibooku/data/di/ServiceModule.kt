package com.project.ibooku.data.di

import android.util.Log
import com.google.gson.GsonBuilder
import com.project.ibooku.core.util.AuthSession
import com.project.ibooku.data.BuildConfig
import com.project.ibooku.data.remote.Domain
import com.project.ibooku.data.remote.response.Geometry
import com.project.ibooku.data.remote.response.GeometryDeserializer
import com.project.ibooku.data.remote.service.general.BookService
import com.project.ibooku.data.remote.service.general.ReviewService
import com.project.ibooku.data.remote.service.general.ExternalService
import com.project.ibooku.data.remote.service.general.UserService
import com.skydoves.sandwich.retrofit.adapters.ApiResponseCallAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object ServiceModule {
    // 주소에는 이메일과 위치가, 본문에는 비밀번호가 들어가므로 디버그 빌드에서 처리 결과만 남긴다.
    private val loggingInterceptor = Interceptor { chain ->
        val request = chain.request()
        val response = chain.proceed(request)
        if (BuildConfig.DEBUG) {
            Log.d("server-response", "${request.method} ${request.url.encodedPath} ${response.code}")
        }
        response
    }

    /** 로그인한 사용자를 구분하는 백엔드 요청에만 토큰을 붙인다. */
    private val authInterceptor = Interceptor { chain ->
        val token = AuthSession.accessToken()
        val request = if (token == null) {
            chain.request()
        } else {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        }
        val response = chain.proceed(request)
        if (response.code == 401) {
            AuthSession.clear()
        }
        response
    }

    private fun getHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("Content-Type", "application/json")
                    .build()

                chain.proceed(request)
            }
            .readTimeout(60, TimeUnit.SECONDS)
            .connectTimeout(60, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideUserService(): UserService = createUserService(Domain.GENERAL)

    internal fun createUserService(baseUrl: String): UserService {
        val generalRetrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(getHttpClient())
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return generalRetrofit.create(UserService::class.java)
    }

    @Provides
    @Singleton
    fun provideReviewService(): ReviewService = createReviewService(Domain.GENERAL)

    internal fun createReviewService(baseUrl: String): ReviewService {
        val generalRetrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(getHttpClient().newBuilder().addInterceptor(authInterceptor).build())
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return generalRetrofit.create(ReviewService::class.java)
    }

    @Provides
    @Singleton
    fun provideBookService(): BookService {
        val generalRetrofit = Retrofit.Builder()
            .baseUrl(Domain.GENERAL)
            .client(getHttpClient())
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return generalRetrofit.create(BookService::class.java)
    }

    @Provides
    @Singleton
    fun provideExternalService(): ExternalService = createExternalService(Domain.GENERAL)

    internal fun createExternalService(baseUrl: String): ExternalService {
        val externalRetrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(getHttpClient())
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(
                GsonBuilder()
                    .registerTypeAdapter(Geometry::class.java, GeometryDeserializer())
                    .create()
            ))
            .build()
        return externalRetrofit.create(ExternalService::class.java)
    }
}
