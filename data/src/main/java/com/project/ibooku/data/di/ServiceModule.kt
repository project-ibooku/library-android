package com.project.ibooku.data.di

import android.util.Log
import com.google.gson.GsonBuilder
import com.project.ibooku.data.BuildConfig
import com.project.ibooku.data.remote.Domain
import com.project.ibooku.data.remote.response.Geometry
import com.project.ibooku.data.remote.response.GeometryDeserializer
import com.project.ibooku.data.remote.service.external.CentralService
import com.project.ibooku.data.remote.service.external.NaruService
import com.project.ibooku.data.remote.service.general.BookService
import com.project.ibooku.data.remote.service.general.ReviewService
import com.project.ibooku.data.remote.service.general.TMapService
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
    // 주소에는 이메일, 위치, 인증키가, 본문에는 비밀번호가 들어가므로 디버그 빌드에서 처리 결과만 남긴다.
    private val loggingInterceptor = Interceptor { chain ->
        val request = chain.request()
        val response = chain.proceed(request)
        if (BuildConfig.DEBUG) {
            Log.d("server-response", "${request.method} ${request.url.encodedPath} ${response.code}")
        }
        response
    }

    /** 요청에 인증키를 붙이는 방식이 서로 다른 API 종류 */
    private enum class ApiType { GENERAL, NARU, CENTRAL, T_MAP }

    private fun getMatchedHttpClient(apiType: ApiType = ApiType.GENERAL): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                    .addHeader("Content-Type", "application/json")

                if (apiType == ApiType.T_MAP) {
                    requestBuilder.addHeader("appKey", BuildConfig.TMAP_CLIENT_API_KEY)
                }

                val httpUrl = chain.request()
                    .url
                    .newBuilder().apply {
                        when (apiType) {
                            ApiType.NARU -> {
                                addQueryParameter("authKey", BuildConfig.NARU_API_KEY)
                                addQueryParameter("format", "json")
                            }
                            ApiType.CENTRAL -> {
                                addQueryParameter("key", BuildConfig.CENTRAL_API_KEY)
                                addQueryParameter("apiType", "json")
                            }
                            else -> Unit
                        }
                    }.build()

                val request = requestBuilder
                    .url(httpUrl)
                    .build()

                chain.proceed(request)
            }
            .readTimeout(60, TimeUnit.SECONDS)
            .connectTimeout(60, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideNaruService(): NaruService {
        val naruRetrofit = Retrofit.Builder()
            .baseUrl(Domain.INFORMATION_NARU)
            .client(getMatchedHttpClient(ApiType.NARU))
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return naruRetrofit.create(NaruService::class.java)
    }

    @Provides
    @Singleton
    fun provideCentralService(): CentralService {
        val centralRetrofit = Retrofit.Builder()
            .baseUrl(Domain.CENTRAL)
            .client(getMatchedHttpClient(ApiType.CENTRAL))
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return centralRetrofit.create(CentralService::class.java)
    }

    @Provides
    @Singleton
    fun provideUserService(): UserService {
        val generalRetrofit = Retrofit.Builder()
            .baseUrl(Domain.GENERAL)
            .client(getMatchedHttpClient())
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return generalRetrofit.create(UserService::class.java)
    }

    @Provides
    @Singleton
    fun provideReviewService(): ReviewService {
        val generalRetrofit = Retrofit.Builder()
            .baseUrl(Domain.GENERAL)
            .client(getMatchedHttpClient())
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
            .client(getMatchedHttpClient())
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return generalRetrofit.create(BookService::class.java)
    }

    @Provides
    @Singleton
    fun provideTMapService(): TMapService {
        val generalRetrofit = Retrofit.Builder()
            .baseUrl(Domain.T_MAP)
            .client(getMatchedHttpClient(ApiType.T_MAP))
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(
                GsonBuilder()
                    .registerTypeAdapter(Geometry::class.java, GeometryDeserializer())
                    .create()
            ))
            .build()
        return generalRetrofit.create(TMapService::class.java)
    }
}