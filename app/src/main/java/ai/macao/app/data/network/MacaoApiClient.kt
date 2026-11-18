package ai.macao.app.data.network

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object MacaoApiClient {

    // Primary backend (Account 1). Falls back to BACKUP_URL when unreachable.
    private const val BASE_URL = "https://macaoai-backend.onrender.com/api/v1/"
    private const val BACKUP_URL = "https://macaoai-backend-ft23.onrender.com/api/v1/"
    // private const val BASE_URL = "http://10.0.2.2:10000/api/v1/"

    /**
     * Failover interceptor: retries against BACKUP_URL when the primary server
     * is unreachable (IOException) OR returns a suspension/error HTTP status
     * (503 Service Suspended, 502 Bad Gateway, 429 Rate-Limited).
     */
    private val failoverInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()

        fun retryOnBackup(): Response {
            val backupBase = BACKUP_URL.toHttpUrl()
            val backupUrl = originalRequest.url.newBuilder()
                .scheme(backupBase.scheme)
                .host(backupBase.host)
                .port(backupBase.port)
                .build()
            val backupRequest = originalRequest.newBuilder().url(backupUrl).build()
            return chain.proceed(backupRequest)
        }

        val response = try {
            chain.proceed(originalRequest)
        } catch (e: IOException) {
            // Network-level failure (DNS, connection refused, timeout, etc.)
            return@Interceptor retryOnBackup()
        }

        // HTTP-level failure from Render: suspended (503), bad gateway (502), rate-limited (429)
        if (response.code in listOf(503, 502, 429)) {
            response.close() // must close before retrying on the same chain
            return@Interceptor retryOnBackup()
        }

        response
    }

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser == null) {
            return@Interceptor chain.proceed(originalRequest)
        }

        val requestBuilder = originalRequest.newBuilder()
        try {
            // Retrieve Firebase ID Token synchronously on the OkHttp background thread.
            // forceRefresh = false preserves cache. Firebase SDK auto-refreshes if expired.
            val tokenResult = Tasks.await(currentUser.getIdToken(false))
            val token = tokenResult.token
            if (!token.isNullOrEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        chain.proceed(requestBuilder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(failoverInterceptor)
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: MacaoApiService = retrofit.create(MacaoApiService::class.java)
}
