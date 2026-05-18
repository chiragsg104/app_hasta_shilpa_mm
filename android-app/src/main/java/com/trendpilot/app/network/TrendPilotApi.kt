package com.trendpilot.app.network

import com.trendpilot.app.model.AssistantRequest
import com.trendpilot.app.model.AssistantResponse
import com.trendpilot.app.model.CraftDashboardResponse
import com.trendpilot.app.model.CreateListingRequest
import com.trendpilot.app.model.CreateMaterialBatchRequest
import com.trendpilot.app.model.FurniturePlan
import com.trendpilot.app.model.FurniturePromptRequest
import com.trendpilot.app.model.MarketplaceListing
import com.trendpilot.app.model.MaterialBatch
import com.trendpilot.app.model.PriceSuggestionRequest
import com.trendpilot.app.model.PriceSuggestionResponse
import com.trendpilot.app.model.SaveAssistantDesignRequest
import com.trendpilot.app.model.SavedFurnitureDesign
import com.trendpilot.app.model.GoogleDailyTrend
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TrendPilotApi {
    @GET("trends/google-daily")
    suspend fun getGoogleDailyTrends(@Query("geo") geo: String = "IN"): List<GoogleDailyTrend>

    @GET("craft/dashboard")
    suspend fun getDashboard(): CraftDashboardResponse

    @GET("craft/furniture-plans")
    suspend fun getFurniturePlans(): List<FurniturePlan>

    @POST("craft/furniture-plans")
    suspend fun generateFurniturePlan(@Body request: FurniturePromptRequest): FurniturePlan

    @DELETE("craft/furniture-plans/{id}")
    suspend fun deleteFurniturePlan(@Path("id") id: Long)

    @GET("craft/saved-designs")
    suspend fun getSavedDesigns(): List<SavedFurnitureDesign>

    @POST("craft/saved-designs/{planId}")
    suspend fun saveDesign(@Path("planId") planId: Long): SavedFurnitureDesign

    @POST("craft/saved-designs/from-assistant")
    suspend fun saveFromAssistant(@Body request: SaveAssistantDesignRequest): SavedFurnitureDesign

    @DELETE("craft/saved-designs/{id}")
    suspend fun deleteSavedDesign(@Path("id") id: Long)

    @POST("craft/materials")
    suspend fun createMaterialBatch(@Body request: CreateMaterialBatchRequest): MaterialBatch

    @POST("craft/marketplace")
    suspend fun createListing(@Body request: CreateListingRequest): MarketplaceListing

    @DELETE("craft/marketplace/{id}")
    suspend fun deleteListing(@Path("id") id: Long)

    @POST("craft/price-suggestion")
    suspend fun suggestPrice(@Body request: PriceSuggestionRequest): PriceSuggestionResponse

    @POST("assistant")
    suspend fun askAssistant(@Body request: AssistantRequest): AssistantResponse
}
