package com.bytedance.douyin_friend.data.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * 网络管理器
 * 配置和管理 OkHttp 客户端
 */
object NetworkManager {

    /**
     * OkHttp 客户端实例
     */
    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val newRequest = originalRequest.newBuilder()
                    .addHeader("User-Agent", "DouyinFriend/1.0")
                    .addHeader("Accept", "application/json")
                    .build()
                chain.proceed(newRequest)
            }
//            .addInterceptor { chain ->
//                val request = chain.request()
//                val startTime = System.currentTimeMillis()
//
//                val response = chain.proceed(request)
//
//                val duration = System.currentTimeMillis() - startTime
//                println("Network Request: ${request.url} | Duration: ${duration}ms | Code: ${response.code}")
//
//                response
//            }
            .build()
    }

    /**
     * Mock API 服务实例
     */
    val mockApiService: MockApiService by lazy {
        MockApiService()
    }

    /**
     * 检查网络连接状态
     */
    fun isNetworkAvailable(): Boolean {
        return true
    }
}
