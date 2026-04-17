package com.chanchal.sajeev_vatika

import retrofit2.Response
import retrofit2.http.*
import okhttp3.MultipartBody
import okhttp3.RequestBody

data class PaginatedPlantResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<Plant>
)

interface SajeevVatikaApi {

    @GET("plants/")
    suspend fun getPlants(
        @Query("page") page: Int,
        @Query("search") searchQuery: String?,
        @Query("category") category: String?,
        @Query("plant_type") plantType: String?,
        @Query("sunlight") sunlight: String?,
        @Query("water_needs") waterNeeds: String?,
        @Query("flowering_month") floweringMonth: String?,
        @Query("air_purifier") airPurifier: Boolean?,
        @Query("pollinator") pollinatorSupport: Boolean?,
        @Query("max_height") maxHeight: Float?,
        @Query("max_canopy_width") maxCanopyWidth: Float?,
        @Query("climate_suitability") climateSuitability: String?,
        @Query("soil_type") soilType: String?,
        @Query("region_state_in_india") regionState: String?
    ): Response<PaginatedPlantResponse>

    // --- COMMUNITY SPOTTER CRUD ---
    @GET("community-posts/")
    suspend fun getAllPosts(): Response<CommunityPaginatedResponse>

    @Multipart
    @POST("community-posts/")
    suspend fun createPost(
        @Part("plant_name") name: RequestBody,
        @Part("description") desc: RequestBody,
        @Part("author") author: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<CommunityPost>

    @DELETE("community-posts/{id}/")
    suspend fun deletePost(@Path("id") id: Int): Response<Unit>

    @FormUrlEncoded
    @PATCH("community-posts/{id}/")
    suspend fun editPost(
        @Path("id") id: Int,
        @Field("description") description: String
    ): Response<CommunityPost>

    // --- AUTH & RECOMMENDATION ---
    @POST("register/")
    suspend fun signup(@Body userData: SignUpRequest): Response<AuthResponse>

    @POST("login/")
    suspend fun login(@Body credentials: LoginRequest): Response<AuthResponse>

    @POST("recommend/")
    suspend fun getRecommendations(@Body request: PlantRequest): Response<RecommendationResponse>

    @POST("recommend-ai/")
    suspend fun getAiRecommendation(@Body body: Map<String, String>): Response<AiRecommendationResponse>

    // --- SMART GARDEN (MY GARDEN) ---
    @GET("my-garden/")
    suspend fun getMyGarden(): Response<List<MyGardenPlant>>

    @POST("my-garden/")
    suspend fun addToGarden(@Body body: Map<String, Int>): Response<MyGardenPlant>

    @Multipart
    @POST("my-garden/") // Changed from add-custom to standard POST for consistency
    suspend fun addCustomWithImage(
        @Part("custom_name") name: RequestBody,
        @Part("location") location: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<MyGardenPlant>

    // --- ACTION TRACKING (FIXED URLS - No "api/" prefix) ---
    @POST("my-garden/{id}/water/")
    suspend fun waterPlant(@Path("id") id: Int): Response<MyGardenPlant>

    @POST("my-garden/{id}/prune/")
    suspend fun prunePlant(@Path("id") id: Int): Response<Unit>

    @POST("my-garden/{id}/fertilize/")
    suspend fun fertilizePlant(@Path("id") id: Int): Response<Unit>

    // --- EDIT & DELETE (FIXED URLS - No "api/" prefix) ---
    @DELETE("my-garden/{id}/")
    suspend fun deletePlant(@Path("id") id: Int): Response<Unit>

    @Multipart
    @PUT("my-garden/{id}/")
    suspend fun updatePlant(
        @Path("id") id: Int,
        @Part("custom_name") name: RequestBody,
        @Part("location") location: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<MyGardenPlant>

    @GET("plants/{id}/")
    suspend fun getPlantById(@Path("id") id: Int): Response<Plant>
}