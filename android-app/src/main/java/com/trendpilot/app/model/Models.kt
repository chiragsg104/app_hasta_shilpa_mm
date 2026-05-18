package com.trendpilot.app.model

data class DesignItem(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val dimensions: String,
    val difficulty: String,
    val trendScore: Int,
    val blueprintNotes: String,
    val imageUrl: String,
    val blueprintUrl: String
)

data class MaterialBatch(
    val id: Long,
    val productName: String,
    val bambooPoles: Int,
    val caneBundles: Int,
    val materialCost: Double,
    val hoursWorked: Double,
    val createdAt: String
)

data class CreateMaterialBatchRequest(
    val productName: String,
    val bambooPoles: Int,
    val caneBundles: Int,
    val materialCost: Double,
    val hoursWorked: Double
)

data class MarketplaceListing(
    val id: Long,
    val title: String,
    val description: String,
    val price: Double,
    val status: String,
    val createdAt: String
)

data class CreateListingRequest(
    val title: String,
    val description: String,
    val price: Double
)

data class PriceSuggestionRequest(
    val materialCost: Double,
    val hoursWorked: Double,
    val hourlyRate: Double,
    val marginPercent: Double
)

data class PriceSuggestionResponse(
    val laborCost: Double,
    val baseCost: Double,
    val marginAmount: Double,
    val suggestedPrice: Double
)

data class CraftDashboardResponse(
    val designs: List<DesignItem>,
    val materialBatches: List<MaterialBatch>,
    val listings: List<MarketplaceListing>
)

data class FurniturePlan(
    val id: Long,
    val title: String,
    val trendReason: String,
    val materialRequirement: String,
    val blueprint: String,
    val blueprintDownloadUrl: String,
    val materialCost: Double,
    val laborCost: Double,
    val makingCost: Double,
    val suggestedSellingPrice: Double,
    val expectedProfit: Double,
    val traditionalAestheticNotes: String,
    val aiGenerated: Boolean,
    val createdAt: String
)

data class FurniturePromptRequest(
    val prompt: String,
    val localMaterialBudget: Double,
    val hourlyRate: Double,
    val profitMarginPercent: Double
)

data class SavedFurnitureDesign(
    val id: Long,
    val sourcePlanId: Long,
    val title: String,
    val trendReason: String,
    val materialRequirement: String,
    val blueprint: String,
    val blueprintDownloadUrl: String,
    val materialCost: Double,
    val makingCost: Double,
    val suggestedSellingPrice: Double,
    val expectedProfit: Double,
    val traditionalAestheticNotes: String,
    val savedAt: String
)

data class Trend(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val momentum: Int,
    val timeframe: String,
    val opportunity: String
)

data class TrendsResponse(
    val trends: List<Trend>,
    val generatedAt: String
)

data class AssistantRequest(
    val message: String,
    val interests: List<String>
)

data class AssistantResponse(
    val answer: String,
    val relatedTrends: List<Trend>,
    val source: String,
    val generatedAt: String
)

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

data class GoogleDailyTrend(
    val title: String,
    val publishedAt: String?,
    val articleUrl: String?,
    val liveFeed: Boolean
)

data class SaveAssistantDesignRequest(
    val title: String,
    val assistantAnalysis: String,
    val materialEstimate: String? = null,
    val blueprintNotes: String? = null,
    val materialCost: Double? = null,
    val laborCost: Double? = null,
    val makingCost: Double? = null,
    val suggestedSellingPrice: Double? = null,
    val expectedProfit: Double? = null,
    val aestheticNotes: String? = null
)
