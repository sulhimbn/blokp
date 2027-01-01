package com.example.iurankomplek.network

import okhttp3.CertificatePinner
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import com.example.iurankomplek.utils.Constants

object SecurityConfig {
    
    fun getSecureOkHttpClient(): OkHttpClient {
        val certificatePinnerBuilder = CertificatePinner.Builder()
        certificatePinnerBuilder.add("api.apispreadsheets.com", Constants.Security.CERTIFICATE_PINNER)
        
        val clientBuilder = OkHttpClient.Builder()
            .certificatePinner(certificatePinnerBuilder.build())
            .connectTimeout(Constants.Network.CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(Constants.Network.READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(Constants.Network.WRITE_TIMEOUT, TimeUnit.SECONDS)
            .addInterceptor(getSecurityInterceptor())
        
        // No request/response body logging: payment amounts and customer data
        // must not be persisted in logs or Chucker-style local databases.
        return clientBuilder.build()
    }
    
    private fun getSecurityInterceptor(): Interceptor {
        return Interceptor { chain ->
            val originalRequest = chain.request()
            // Add security headers
            val requestWithHeaders = originalRequest.newBuilder()
                .addHeader("X-Content-Type-Options", "nosniff")
                .addHeader("X-Frame-Options", "DENY")
                .addHeader("X-XSS-Protection", "1; mode=block")
                .build()
            
            chain.proceed(requestWithHeaders)
        }
    }
}