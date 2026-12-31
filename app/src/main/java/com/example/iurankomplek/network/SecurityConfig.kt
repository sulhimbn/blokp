package com.example.iurankomplek.network

import okhttp3.CertificatePinner
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import okhttp3.logging.HttpLoggingInterceptor
import com.example.iurankomplek.BuildConfig
import com.example.iurankomplek.utils.Constants

object SecurityConfig {
    
    fun getSecureOkHttpClient(): OkHttpClient {
        val certificatePinnerBuilder = CertificatePinner.Builder()
            .add("api.apispreadsheets.com", Constants.Security.CERTIFICATE_PINNER)
        
        // Add backup certificate pin only when it is present and distinct from the primary.
        val backupPin = Constants.Security.BACKUP_CERTIFICATE_PINNER
        if (backupPin.isNotBlank() && backupPin != Constants.Security.CERTIFICATE_PINNER) {
            certificatePinnerBuilder.add("api.apispreadsheets.com", backupPin)
        }
        
        val clientBuilder = OkHttpClient.Builder()
            .certificatePinner(certificatePinnerBuilder.build())
            .connectTimeout(Constants.Network.CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(Constants.Network.READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(Constants.Network.WRITE_TIMEOUT, TimeUnit.SECONDS)
            .addInterceptor(getSecurityInterceptor())
        
        // Add logging interceptor only for debug builds
        if (BuildConfig.DEBUG) {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            clientBuilder.addInterceptor(loggingInterceptor)
        }
        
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