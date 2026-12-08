package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

data class DolarApiOficialResponse(
    val fuente: String? = null,
    val nombre: String? = null,
    val compra: Double? = null,
    val venta: Double? = null,
    val promedio: Double? = null,
    val valor: Double? = null,
    val fechaActualizacion: String? = null
)

interface DolarApiService {
    @GET("v1/dolares/oficial")
    suspend fun getOfficialBcvRate(): DolarApiOficialResponse
}

sealed interface BcvSyncResult {
    data class Success(
        val rate: Double,
        val sourceDateIso: String?
    ) : BcvSyncResult

    data class Error(val message: String) : BcvSyncResult
}

object BcvRateClient {

    private const val BASE_URL = "https://ve.dolarapi.com/"

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private val api: DolarApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(DolarApiService::class.java)
    }

    fun extractValidRate(response: DolarApiOficialResponse): Double? {
        return listOf(response.promedio, response.valor, response.venta, response.compra)
            .firstOrNull { it != null && it > 0.0 && !it.isNaN() && !it.isInfinite() }
    }

    suspend fun fetchOfficialRate(): BcvSyncResult = withContext(Dispatchers.IO) {
        try {
            val response = api.getOfficialBcvRate()
            val validRate = extractValidRate(response)
            if (validRate != null) {
                BcvSyncResult.Success(
                    rate = validRate,
                    sourceDateIso = response.fechaActualizacion
                )
            } else {
                BcvSyncResult.Error("El servicio BCV no devolvió una tasa válida.")
            }
        } catch (_: Exception) {
            BcvSyncResult.Error("Sin conexión al servicio BCV. Se mantiene tu última tasa.")
        }
    }
}
