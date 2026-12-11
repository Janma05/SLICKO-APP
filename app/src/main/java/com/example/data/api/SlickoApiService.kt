package com.example.data.api

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AuthLoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class AuthTokenResponse(
    val access: String,
    val refresh: String,
    val fullName: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteProductDto(
    val slug: String,
    val title: String,
    val brand: String,
    val priceInr: Int,
    val mrpInr: Int,
    val rating: Double
)

@JsonClass(generateAdapter = true)
data class CreateOrderRequest(
    val addressId: String,
    val paymentMethod: String,
    val deliverySpeed: String,
    val couponCode: String?,
    val totalInr: Int
)

@JsonClass(generateAdapter = true)
data class CreateOrderResponse(
    val orderNumber: String,
    val status: String
)

@JsonClass(generateAdapter = true)
data class OrderTrackingDto(
    val orderNumber: String,
    val status: String,
    val updatedAt: String
)

@JsonClass(generateAdapter = true)
data class SellerOfferDto(
    val listingId: String,
    val sellerName: String,
    val gstin: String,
    val ratingAvg: Double,
    val sellingPriceInr: Int,
    val mrpInr: Int,
    val isSlickoAssured: Boolean,
    val returnWindowDays: Int,
    val stockQty: Int
)

@JsonClass(generateAdapter = true)
data class ProductQaDto(
    val id: String,
    val questionText: String,
    val answerText: String,
    val answeredByRole: String,
    val upvotes: Int
)

@JsonClass(generateAdapter = true)
data class ReturnReplacementRequestDto(
    val mode: String, // "REPLACEMENT" or "REFUND"
    val reason: String,
    val replacementVariant: String? = null,
    val refundDestination: String? = null,
    val pickupSlot: String
)

@JsonClass(generateAdapter = true)
data class SharedLookDto(
    val token: String,
    val title: String,
    val itemSlugs: List<String>
)

@JsonClass(generateAdapter = true)
data class PriceHistoryPointDto(
    val recordedDate: String,
    val priceInr: Int
)

@JsonClass(generateAdapter = true)
data class AlertSubscriptionRequestDto(
    val productSlug: String,
    val variantLabel: String,
    val alertType: String // "PRICE_DROP" or "BACK_IN_STOCK"
)

@JsonClass(generateAdapter = true)
data class FitPreferencesDto(
    val heightCm: Int,
    val weightKg: Int,
    val preferredFit: String
)

interface SlickoDjangoApi {
    @POST("auth/token/")
    suspend fun login(@Body request: AuthLoginRequest): AuthTokenResponse

    @GET("catalog/products/")
    suspend fun listProducts(
        @Query("search") query: String? = null,
        @Query("assured") assured: Boolean? = null,
        @Query("occasion") occasion: String? = null
    ): List<RemoteProductDto>

    @GET("catalog/products/{slug}/sellers/")
    suspend fun listProductSellers(@Path("slug") slug: String): List<SellerOfferDto>

    @GET("catalog/products/{slug}/price-history/")
    suspend fun listPriceHistory(@Path("slug") slug: String): List<PriceHistoryPointDto>

    @GET("reviews/products/{slug}/qa/")
    suspend fun listProductQa(@Path("slug") slug: String): List<ProductQaDto>

    @POST("social/shared-looks/")
    suspend fun createSharedLook(@Body request: SharedLookDto): SharedLookDto

    @GET("social/shared-looks/{token}/")
    suspend fun getSharedLook(@Path("token") token: String): SharedLookDto

    @POST("alerts/subscriptions/")
    suspend fun subscribeAlert(@Body request: AlertSubscriptionRequestDto): AlertSubscriptionRequestDto

    @PATCH("account/fit-preferences/")
    suspend fun updateFitPreferences(@Body request: FitPreferencesDto): FitPreferencesDto

    @POST("orders/")
    suspend fun createOrder(@Body request: CreateOrderRequest): CreateOrderResponse

    @GET("orders/{orderNumber}/track/")
    suspend fun trackOrder(@Path("orderNumber") orderNumber: String): OrderTrackingDto

    @POST("orders/{orderNumber}/return-or-replace/")
    suspend fun submitReturnOrReplacement(
        @Path("orderNumber") orderNumber: String,
        @Body request: ReturnReplacementRequestDto
    ): OrderTrackingDto
}

class SlickoApiClient(
    private val tokenProvider: () -> String?,
    private val baseUrl: String = DEFAULT_ANDROID_DJANGO_URL
) {
    companion object {
        // Android emulator loopback to host local/Docker Django + DRF monolith
        const val DEFAULT_ANDROID_DJANGO_URL = "http://10.0.2.2:8000/api/v1/"
    }

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val authInterceptor = Interceptor { chain ->
        val token = tokenProvider()
        val requestBuilder = chain.request().newBuilder()
            .header("Accept", "application/json")
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }
        chain.proceed(requestBuilder.build())
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .writeTimeout(4, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    val service: SlickoDjangoApi = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(SlickoDjangoApi::class.java)

    suspend fun attemptOrderSubmission(
        useOfflineFallback: Boolean,
        request: CreateOrderRequest
    ): Result<CreateOrderResponse> {
        if (useOfflineFallback) {
            return Result.failure(IllegalStateException("Offline fallback adapter enabled"))
        }
        return runCatching { service.createOrder(request) }
    }

    suspend fun attemptOrderTrackSync(
        useOfflineFallback: Boolean,
        orderNumber: String
    ): Result<OrderTrackingDto> {
        if (useOfflineFallback) {
            return Result.failure(IllegalStateException("Offline fallback adapter enabled"))
        }
        return runCatching { service.trackOrder(orderNumber) }
    }
}
