package com.trendpilot.app.repository

import com.trendpilot.app.model.AssistantRequest
import com.trendpilot.app.model.CreateListingRequest
import com.trendpilot.app.model.CreateMaterialBatchRequest
import com.trendpilot.app.model.FurniturePromptRequest
import com.trendpilot.app.model.PriceSuggestionRequest
import com.trendpilot.app.model.SaveAssistantDesignRequest
import com.trendpilot.app.network.TrendPilotApi

class TrendRepository(private val api: TrendPilotApi) {
    suspend fun googleDailyTrends(geo: String = "IN") = api.getGoogleDailyTrends(geo)

    suspend fun dashboard() = api.getDashboard()

    suspend fun furniturePlans() = api.getFurniturePlans()

    suspend fun generateFurniturePlan(request: FurniturePromptRequest) =
        api.generateFurniturePlan(request)

    suspend fun deleteFurniturePlan(id: Long) = api.deleteFurniturePlan(id)

    suspend fun savedDesigns() = api.getSavedDesigns()

    suspend fun saveDesign(planId: Long) = api.saveDesign(planId)

    suspend fun saveFromAssistant(request: SaveAssistantDesignRequest) = api.saveFromAssistant(request)

    suspend fun deleteSavedDesign(id: Long) = api.deleteSavedDesign(id)

    suspend fun createMaterialBatch(request: CreateMaterialBatchRequest) =
        api.createMaterialBatch(request)

    suspend fun createListing(request: CreateListingRequest) =
        api.createListing(request)

    suspend fun deleteListing(id: Long) = api.deleteListing(id)

    suspend fun suggestPrice(request: PriceSuggestionRequest) =
        api.suggestPrice(request)

    suspend fun ask(message: String, interests: List<String>) =
        api.askAssistant(AssistantRequest(message = message, interests = interests))
}
