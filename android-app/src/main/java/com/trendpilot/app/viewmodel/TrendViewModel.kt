package com.trendpilot.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.trendpilot.app.model.ChatMessage
import com.trendpilot.app.model.CreateListingRequest
import com.trendpilot.app.model.CreateMaterialBatchRequest
import com.trendpilot.app.model.DesignItem
import com.trendpilot.app.model.FurniturePlan
import com.trendpilot.app.model.FurniturePromptRequest
import com.trendpilot.app.model.MarketplaceListing
import com.trendpilot.app.model.MaterialBatch
import com.trendpilot.app.model.GoogleDailyTrend
import com.trendpilot.app.model.PriceSuggestionRequest
import com.trendpilot.app.model.PriceSuggestionResponse
import com.trendpilot.app.model.SaveAssistantDesignRequest
import com.trendpilot.app.model.SavedFurnitureDesign
import com.trendpilot.app.network.ApiClient
import com.trendpilot.app.repository.TrendRepository
import com.trendpilot.app.repository.GeminiRepository
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class HastaTab {
    Trends,
    ImageStudio,
    Materials,
    Marketplace,
    Assistant,
    MyFolder
}

data class ImageChatSession(
    val id: Long,
    val title: String,
    val prompt: String,
    val linkedDesignTitle: String? = null,
    val linkedDesignId: Long? = null,
    val linkedSavedDesignId: Long? = null,
    val imageBase64: String? = null,
    val createdAt: String = Instant.now().toString()
)

data class AssistantChatSession(
    val id: Long,
    val title: String,
    val messages: List<ChatMessage>,
    val createdAt: String = Instant.now().toString()
)

data class FurniturePromptFormState(
    val prompt: String = "",
    val localMaterialBudget: String = "1500",
    val hourlyRate: String = "120",
    val profitMarginPercent: String = "30"
) {
    fun isValid(): Boolean =
        prompt.isNotBlank() &&
            localMaterialBudget.toDoubleOrNull() != null &&
            hourlyRate.toDoubleOrNull() != null &&
            profitMarginPercent.toDoubleOrNull() != null
}

data class MaterialFormState(
    val productName: String = "",
    val bambooPoles: String = "0",
    val caneBundles: String = "0",
    val materialCost: String = "",
    val hoursWorked: String = ""
) {
    fun isValid(): Boolean =
        productName.isNotBlank() &&
            bambooPoles.toIntOrNull() != null &&
            caneBundles.toIntOrNull() != null &&
            materialCost.toDoubleOrNull() != null &&
            hoursWorked.toDoubleOrNull() != null
}

data class ListingFormState(
    val title: String = "",
    val description: String = "",
    val price: String = ""
) {
    fun isValid(): Boolean =
        title.isNotBlank() &&
            description.isNotBlank() &&
            price.toDoubleOrNull() != null
}

data class PriceFormState(
    val materialCost: String = "",
    val hoursWorked: String = "",
    val hourlyRate: String = "120",
    val marginPercent: String = "25"
) {
    fun isValid(): Boolean =
        materialCost.toDoubleOrNull() != null &&
            hoursWorked.toDoubleOrNull() != null &&
            hourlyRate.toDoubleOrNull() != null &&
            marginPercent.toDoubleOrNull() != null
}

data class HastaUiState(
    val selectedTab: HastaTab = HastaTab.Trends,
    val designs: List<DesignItem> = emptyList(),
    val googleDailyTrends: List<GoogleDailyTrend> = emptyList(),
    val allGoogleDailyTrends: List<GoogleDailyTrend> = emptyList(),
    val currentTrendIndex: Int = 0,
    val furniturePlans: List<FurniturePlan> = emptyList(),
    val selectedPlan: FurniturePlan? = null,
    val savedDesigns: List<SavedFurnitureDesign> = emptyList(),
    val materialBatches: List<MaterialBatch> = emptyList(),
    val listings: List<MarketplaceListing> = emptyList(),
    val selectedDesign: DesignItem? = null,
    val priceSuggestion: PriceSuggestionResponse? = null,
    val assistantChats: List<AssistantChatSession> = listOf(defaultAssistantChat()),
    val selectedAssistantChatId: Long = DEFAULT_ASSISTANT_CHAT_ID,
    val prefillMaterialFrom: SavedFurnitureDesign? = null,
    val imageChats: List<ImageChatSession> = emptyList(),
    val selectedImageChatId: Long? = null,
    val imagePrompt: String = "",
    val isGeneratingDesignImage: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

private const val DEFAULT_ASSISTANT_CHAT_ID = -1L

private fun defaultAssistantChat(): AssistantChatSession =
    AssistantChatSession(
        id = DEFAULT_ASSISTANT_CHAT_ID,
        title = "Namaste",
        messages = listOf(ChatMessage("Namaste. Ask me for modern bamboo/cane product ideas, measurements, or pricing help.", false))
    )

class TrendViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TrendRepository = TrendRepository(ApiClient.api)
    private val geminiRepository: GeminiRepository = GeminiRepository(ApiClient.geminiApi)
    private val prefs = application.getSharedPreferences("hasta_shilpa_local_store", Application.MODE_PRIVATE)
    private val _uiState = MutableStateFlow(HastaUiState())
    val uiState: StateFlow<HastaUiState> = _uiState

    init {
        _uiState.update { it.copy(savedDesigns = loadSavedDesignsLocal()) }
        refresh()
    }

    fun selectTab(tab: HastaTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectDesign(design: DesignItem) {
        _uiState.update { it.copy(selectedDesign = design) }
    }

    fun loadDesignIntoMaterials(design: SavedFurnitureDesign) {
        _uiState.update {
            it.copy(
                selectedTab = HastaTab.Materials,
                prefillMaterialFrom = design
            )
        }
    }

    fun clearPrefillMaterial() {
        _uiState.update { it.copy(prefillMaterialFrom = null) }
    }

    fun openSavedDesignInImageStudio(design: SavedFurnitureDesign) {
        val prompt = buildSavedDesignImagePrompt(design)
        _uiState.update { state ->
            val existing = state.imageChats.firstOrNull { it.title == design.title }
            if (existing != null) {
                state.copy(
                    selectedTab = HastaTab.ImageStudio,
                    selectedImageChatId = existing.id,
                    imagePrompt = existing.prompt
                )
            } else {
                val session = ImageChatSession(
                    id = -System.currentTimeMillis(),
                    title = design.title,
                    prompt = prompt,
                    linkedDesignTitle = design.title,
                    linkedSavedDesignId = design.id
                )
                state.copy(
                    selectedTab = HastaTab.ImageStudio,
                    imageChats = listOf(session) + state.imageChats,
                    selectedImageChatId = session.id,
                    imagePrompt = prompt
                )
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            // Generate dynamic trends from Gemini
            val dynamicTrends = runCatching { geminiRepository.generateDailyTrends() }.getOrDefault(emptyList())
            val allActiveTrends = if (dynamicTrends.isNotEmpty()) dynamicTrends else listOf(
                GoogleDailyTrend("Bamboo home office desk setup", null, null, false),
                GoogleDailyTrend("Cane chairs cafe decor", null, null, false),
                GoogleDailyTrend("Woven wall art for small rooms", null, null, false),
                GoogleDailyTrend("Sustainable wooden shelves", null, null, false),
                GoogleDailyTrend("DIY bamboo organizers and baskets", null, null, false),
                GoogleDailyTrend("Rattan outdoor seating", null, null, false),
                GoogleDailyTrend("Handmade wooden coffee tables", null, null, false),
                GoogleDailyTrend("Eco-friendly cork stools", null, null, false),
                GoogleDailyTrend("Upcycled pallet beds", null, null, false),
                GoogleDailyTrend("Minimalist teak dining sets", null, null, false)
            )
            val initialIndex = 0
            val activeTrends = allActiveTrends.drop(initialIndex).take(5)

            runCatching { Triple(repository.furniturePlans(), repository.savedDesigns(), repository.dashboard()) }
                .onSuccess { (plans, savedDesigns, dashboard) ->
                    // Generate more "trending furniture" items from trend topics (offline demo still works).
                    // This keeps the Trends tab feeling like a feed/blog of multiple products.
                    val combinedTopics = (activeTrends.map { it.title })
                        .distinct()
                        .take(6)

                    val generated = if (combinedTopics.isNotEmpty() && plans.size <= 3) {
                        combinedTopics.mapNotNull { topic ->
                            val req = FurniturePromptRequest(
                                prompt = "Handmade bamboo/cane furniture inspired by trending topic: $topic",
                                localMaterialBudget = 1800.0,
                                hourlyRate = 120.0,
                                profitMarginPercent = 30.0
                            )
                            // Call Gemini for trend analysis
                            val aiReason = runCatching { geminiRepository.generateTrendText(topic) }
                                .getOrDefault("Trending design idea.")
                            
                            val plan = offlineGeneratedPlan(req).copy(trendReason = aiReason)
                            plan
                        }
                    } else {
                        emptyList()
                    }

                    val mergedPlans = (generated + plans).distinctBy { it.title }

                    _uiState.update {
                        val mergedSavedDesigns = (savedDesigns + it.savedDesigns)
                            .distinctBy { saved -> "${saved.sourcePlanId}:${saved.title}" }
                        persistSavedDesigns(mergedSavedDesigns)
                        it.copy(
                            designs = dashboard.designs,
                            allGoogleDailyTrends = allActiveTrends,
                            currentTrendIndex = initialIndex,
                            googleDailyTrends = activeTrends,
                            furniturePlans = mergedPlans,
                            savedDesigns = mergedSavedDesigns,
                            selectedPlan = it.selectedPlan ?: mergedPlans.firstOrNull(),
                            materialBatches = dashboard.materialBatches,
                            listings = dashboard.listings,
                            selectedDesign = it.selectedDesign ?: dashboard.designs.firstOrNull(),
                            isLoading = false
                        )
                    }
                }
                .onFailure { throwable ->
                    val designs = offlineDesigns()
                    val plans = offlineFurniturePlans()
                    _uiState.update {
                        it.copy(
                            designs = designs,
                            allGoogleDailyTrends = allActiveTrends,
                            currentTrendIndex = initialIndex,
                            googleDailyTrends = activeTrends,
                            furniturePlans = plans,
                            selectedPlan = it.selectedPlan ?: plans.firstOrNull(),
                            selectedDesign = it.selectedDesign ?: designs.firstOrNull(),
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    fun nextTrendsBatch() {
        val state = uiState.value
        val allTrends = state.allGoogleDailyTrends
        if (allTrends.isEmpty()) return
        
        val nextIndex = (state.currentTrendIndex + 5) % allTrends.size
        val newVisibleTrends = allTrends.drop(nextIndex).take(5).let { 
            if (it.size < 5) it + allTrends.take(5 - it.size) else it 
        }
        
        _uiState.update {
            it.copy(
                currentTrendIndex = nextIndex,
                googleDailyTrends = newVisibleTrends
            )
        }
    }

    private fun offlineYoutubeLikeTopics(): List<String> = listOf(
        "bamboo home office desk setup",
        "cane chairs cafe decor",
        "woven wall art for small rooms",
        "sustainable wooden shelves",
        "DIY bamboo organizers and baskets",
        "bamboo furniture for apartments"
    )

    fun selectFurniturePlan(plan: FurniturePlan) {
        _uiState.update { it.copy(selectedPlan = plan) }
    }

    fun openPlanInImageStudio(plan: FurniturePlan) {
        val prompt = buildDesignImagePrompt(plan)
        _uiState.update { state ->
            val existing = state.imageChats.firstOrNull { it.title == plan.title }
            if (existing != null) {
                state.copy(
                    selectedTab = HastaTab.ImageStudio,
                    selectedPlan = plan,
                    selectedImageChatId = existing.id,
                    imagePrompt = existing.prompt
                )
            } else {
                val session = ImageChatSession(
                    id = -System.currentTimeMillis(),
                    title = plan.title,
                    prompt = prompt,
                    linkedDesignTitle = plan.title,
                    linkedDesignId = plan.id
                )
                state.copy(
                    selectedTab = HastaTab.ImageStudio,
                    selectedPlan = plan,
                    imageChats = listOf(session) + state.imageChats,
                    selectedImageChatId = session.id,
                    imagePrompt = prompt
                )
            }
        }
    }

    fun removeVisibleTrend(title: String) {
        _uiState.update { state ->
            state.copy(
                googleDailyTrends = state.googleDailyTrends.filterNot { it.title == title },
                allGoogleDailyTrends = state.allGoogleDailyTrends.filterNot { it.title == title }
            )
        }
    }

    fun removeFurniturePlan(plan: FurniturePlan) {
        viewModelScope.launch {
            val removeLocal: (HastaUiState) -> HastaUiState = { state ->
                val plans = state.furniturePlans.filterNot { it.id == plan.id }
                state.copy(
                    furniturePlans = plans,
                    selectedPlan = if (state.selectedPlan?.id == plan.id) plans.firstOrNull() else state.selectedPlan,
                    imageChats = state.imageChats.filterNot { it.title == plan.title },
                    selectedImageChatId = state.selectedImageChatId
                        ?.takeUnless { id -> state.imageChats.any { it.id == id && it.title == plan.title } },
                    imagePrompt = if (state.selectedPlan?.id == plan.id) "" else state.imagePrompt
                )
            }
            if (plan.id > 0) {
                runCatching { repository.deleteFurniturePlan(plan.id) }
                    .onFailure { throwable ->
                        _uiState.update { it.copy(error = backendHint(throwable.message)) }
                    }
            }
            _uiState.update(removeLocal)
        }
    }

    fun analyzeAndSaveSelectedPlan() {
        val plan = uiState.value.selectedPlan ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            runCatching {
                // Call Gemini to analyze cost
                val analysisText = geminiRepository.analyzeCostAndProfit(plan.blueprint)
                
                // We'll append the analysis to the trendReason or blueprint and save
                val updatedPlan = plan.copy(
                    trendReason = plan.trendReason + "\n\nCost Analysis:\n" + analysisText
                )
                
                // Now save the updated plan
                repository.saveDesign(updatedPlan.id)
                updatedPlan
            }
                .onSuccess { updatedPlan ->
                    val saved = savedFromPlan(updatedPlan)
                    _uiState.update {
                        val savedDesigns = (listOf(saved) + it.savedDesigns).distinctBy(SavedFurnitureDesign::sourcePlanId)
                        persistSavedDesigns(savedDesigns)
                        it.copy(
                            savedDesigns = savedDesigns,
                            isLoading = false
                        )
                    }
                }
                .onFailure { throwable ->
                    // Fallback to offline save
                    val saved = savedFromPlan(plan)
                    _uiState.update {
                        val savedDesigns = (listOf(saved) + it.savedDesigns).distinctBy(SavedFurnitureDesign::sourcePlanId)
                        persistSavedDesigns(savedDesigns)
                        it.copy(
                            savedDesigns = savedDesigns,
                            isLoading = false,
                            error = backendHint(throwable.message)
                        )
                    }
                }
        }
    }

    fun deleteSavedDesign(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.deleteSavedDesign(id) }
                .onSuccess {
                    _uiState.update { state ->
                        val savedDesigns = state.savedDesigns.filterNot { it.id == id }
                        persistSavedDesigns(savedDesigns)
                        state.copy(savedDesigns = savedDesigns, isLoading = false)
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { state ->
                        val savedDesigns = state.savedDesigns.filterNot { it.id == id }
                        persistSavedDesigns(savedDesigns)
                        state.copy(
                            savedDesigns = savedDesigns,
                            isLoading = false,
                            error = backendHint(throwable.message)
                        )
                    }
                }
        }
    }

    fun generateFurniturePlan(form: FurniturePromptFormState, onSaved: () -> Unit = {}) {
        if (!form.isValid()) {
            _uiState.update { it.copy(error = "Enter furniture prompt, material budget, hourly rate, and profit margin") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val request = FurniturePromptRequest(
                prompt = form.prompt.trim(),
                localMaterialBudget = form.localMaterialBudget.toDouble(),
                hourlyRate = form.hourlyRate.toDouble(),
                profitMarginPercent = form.profitMarginPercent.toDouble()
            )
            
            // Use Gemini API directly
            val basePlan = offlineGeneratedPlan(request)
            
            runCatching {
                val planText = geminiRepository.generateBlueprintPlanText(request.prompt)

                basePlan.copy(
                    blueprint = planText,
                    aiGenerated = true,
                    trendReason = "Generated via Gemini text model. Open Image Studio to create a product image."
                )
            }.onSuccess { plan ->
                _uiState.update {
                    it.copy(
                        furniturePlans = listOf(plan) + it.furniturePlans,
                        selectedPlan = plan,
                        isLoading = false
                    )
                }
                onSaved()
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        furniturePlans = listOf(basePlan) + it.furniturePlans,
                        selectedPlan = basePlan,
                        isLoading = false,
                        error = "Gemini AI fallback: " + throwable.message
                    )
                }
                onSaved()
            }
        }
    }

    fun selectImageChat(chatId: Long) {
        val chat = uiState.value.imageChats.firstOrNull { it.id == chatId } ?: return
        _uiState.update {
            it.copy(selectedImageChatId = chat.id, imagePrompt = chat.prompt)
        }
    }

    fun newImageChat() {
        val session = ImageChatSession(
            id = -System.currentTimeMillis(),
            title = "New image",
            prompt = ""
        )
        _uiState.update {
            it.copy(
                selectedTab = HastaTab.ImageStudio,
                imageChats = listOf(session) + it.imageChats,
                selectedImageChatId = session.id,
                imagePrompt = ""
            )
        }
    }

    fun updateImagePrompt(prompt: String) {
        val chatId = uiState.value.selectedImageChatId
        _uiState.update { state ->
            state.copy(
                imagePrompt = prompt,
                imageChats = if (chatId == null) {
                    state.imageChats
                } else {
                    state.imageChats.map { chat ->
                        if (chat.id == chatId) chat.copy(prompt = prompt, title = prompt.lineSequence().firstOrNull()?.take(28)?.ifBlank { chat.title } ?: chat.title) else chat
                    }
                }
            )
        }
    }

    fun deleteImageChat(chatId: Long) {
        _uiState.update { state ->
            val remaining = state.imageChats.filterNot { it.id == chatId }
            val next = if (state.selectedImageChatId == chatId) remaining.firstOrNull() else remaining.firstOrNull { it.id == state.selectedImageChatId }
            state.copy(
                imageChats = remaining,
                selectedImageChatId = next?.id,
                imagePrompt = next?.prompt ?: ""
            )
        }
    }

    fun clearImageHistory() {
        _uiState.update {
            it.copy(
                imageChats = emptyList(),
                selectedImageChatId = null,
                imagePrompt = "",
                isGeneratingDesignImage = false
            )
        }
    }

    fun selectAssistantChat(chatId: Long) {
        if (uiState.value.assistantChats.none { it.id == chatId }) return
        _uiState.update { it.copy(selectedAssistantChatId = chatId) }
    }

    fun newAssistantChat() {
        val chat = AssistantChatSession(
            id = -System.currentTimeMillis(),
            title = "New chat",
            messages = listOf(ChatMessage("Namaste. What shall we design today?", false))
        )
        _uiState.update {
            it.copy(
                assistantChats = listOf(chat) + it.assistantChats,
                selectedAssistantChatId = chat.id
            )
        }
    }

    fun deleteAssistantChat(chatId: Long) {
        _uiState.update { state ->
            val remaining = state.assistantChats.filterNot { it.id == chatId }
                .ifEmpty { listOf(defaultAssistantChat()) }
            val nextId = if (state.selectedAssistantChatId == chatId) {
                remaining.first().id
            } else {
                state.selectedAssistantChatId
            }
            state.copy(
                assistantChats = remaining,
                selectedAssistantChatId = nextId
            )
        }
    }

    fun generateImageFromPrompt() {
        val prompt = uiState.value.imagePrompt.trim()
        if (prompt.isBlank()) {
            _uiState.update { it.copy(error = "Enter a prompt or select a design blog first.") }
            return
        }

        viewModelScope.launch {
            var chatId = uiState.value.selectedImageChatId
            _uiState.update { state ->
                if (chatId != null) {
                    state.copy(isGeneratingDesignImage = true, error = null)
                } else {
                    val session = ImageChatSession(
                        id = -System.currentTimeMillis(),
                        title = prompt.take(28),
                        prompt = prompt
                    )
                    chatId = session.id
                    state.copy(
                        imageChats = listOf(session) + state.imageChats,
                        selectedImageChatId = session.id,
                        isGeneratingDesignImage = true,
                        error = null
                    )
                }
            }

            runCatching { geminiRepository.generateBlueprintImage(prompt) }
                .onSuccess { imageBase64 ->
                    _uiState.update { state ->
                        val updatedChats = state.imageChats.map { chat ->
                            if (chat.id == chatId) {
                                chat.copy(
                                    prompt = prompt,
                                    imageBase64 = imageBase64,
                                    title = imageChatTitle(chat, prompt)
                                )
                            } else {
                                chat
                            }
                        }
                        state.copy(
                            imageChats = updatedChats,
                            isGeneratingDesignImage = false,
                            error = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isGeneratingDesignImage = false,
                            error = null
                        )
                    }
                }
        }
    }

    private fun imageChatTitle(chat: ImageChatSession, prompt: String): String =
        chat.linkedDesignTitle
            ?: prompt.lineSequence().firstOrNull()?.take(28)?.ifBlank { chat.title }
            ?: chat.title

    private fun buildDesignImagePrompt(plan: FurniturePlan): String =
        """
        Create a high quality product design image for this selected Hasta-Shilpa blog design.
        Title: ${plan.title}
        Description: ${plan.trendReason}
        Materials: ${plan.materialRequirement}
        Making steps and blueprint: ${plan.blueprint}
        Style: realistic handmade bamboo, cane, or light wood furniture; clean studio lighting; visible joinery and weave detail; useful for an artisan product catalog.
        Do not include text, labels, measurements, watermarks, or extra people.
        """.trimIndent()

    private fun buildSavedDesignImagePrompt(design: SavedFurnitureDesign): String =
        """
        Create a high quality product design image for this saved Hasta-Shilpa design.
        Title: ${design.title}
        Description: ${design.trendReason}
        Materials: ${design.materialRequirement}
        Making steps and blueprint: ${design.blueprint}
        Style: realistic handmade bamboo, cane, or light wood furniture; clean studio lighting; visible joinery and weave detail; useful for an artisan product catalog.
        Do not include text, labels, measurements, watermarks, or extra people.
        """.trimIndent()

    fun saveMaterialBatch(form: MaterialFormState, onSaved: () -> Unit = {}) {
        if (!form.isValid()) {
            _uiState.update { it.copy(error = "Fill product, material, cost, and hours") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val request = CreateMaterialBatchRequest(
                productName = form.productName.trim(),
                bambooPoles = form.bambooPoles.toInt(),
                caneBundles = form.caneBundles.toInt(),
                materialCost = form.materialCost.toDouble(),
                hoursWorked = form.hoursWorked.toDouble()
            )
            runCatching { repository.createMaterialBatch(request) }
                .onSuccess { batch ->
                    _uiState.update {
                        it.copy(materialBatches = listOf(batch) + it.materialBatches, isLoading = false)
                    }
                    onSaved()
                }
                .onFailure { throwable ->
                    val localBatch = MaterialBatch(
                        id = -System.currentTimeMillis(),
                        productName = request.productName,
                        bambooPoles = request.bambooPoles,
                        caneBundles = request.caneBundles,
                        materialCost = request.materialCost,
                        hoursWorked = request.hoursWorked,
                        createdAt = Instant.now().toString()
                    )
                    _uiState.update {
                        it.copy(
                            materialBatches = listOf(localBatch) + it.materialBatches,
                            isLoading = false,
                            error = backendHint(throwable.message)
                        )
                    }
                    onSaved()
                }
        }
    }

    fun suggestPrice(form: PriceFormState) {
        if (!form.isValid()) {
            _uiState.update { it.copy(error = "Enter material cost, hours, rate, and margin") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val request = PriceSuggestionRequest(
                materialCost = form.materialCost.toDouble(),
                hoursWorked = form.hoursWorked.toDouble(),
                hourlyRate = form.hourlyRate.toDouble(),
                marginPercent = form.marginPercent.toDouble()
            )
            runCatching { repository.suggestPrice(request) }
                .onSuccess { suggestion ->
                    _uiState.update { it.copy(priceSuggestion = suggestion, isLoading = false) }
                }
                .onFailure { throwable ->
                    val laborCost = request.hoursWorked * request.hourlyRate
                    val baseCost = request.materialCost + laborCost
                    val marginAmount = baseCost * (request.marginPercent / 100.0)
                    _uiState.update {
                        it.copy(
                            priceSuggestion = PriceSuggestionResponse(
                                laborCost = money(laborCost),
                                baseCost = money(baseCost),
                                marginAmount = money(marginAmount),
                                suggestedPrice = money(baseCost + marginAmount)
                            ),
                            isLoading = false,
                            error = backendHint(throwable.message)
                        )
                    }
                }
        }
    }

    fun createListing(form: ListingFormState, onSaved: () -> Unit = {}) {
        if (!form.isValid()) {
            _uiState.update { it.copy(error = "Fill listing title, description, and price") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val request = CreateListingRequest(
                title = form.title.trim(),
                description = form.description.trim(),
                price = form.price.toDouble()
            )
            runCatching { repository.createListing(request) }
                .onSuccess { listing ->
                    _uiState.update { it.copy(listings = listOf(listing) + it.listings, isLoading = false) }
                    onSaved()
                }
                .onFailure { throwable ->
                    val localListing = MarketplaceListing(
                        id = -System.currentTimeMillis(),
                        title = request.title,
                        description = request.description,
                        price = request.price,
                        status = "LOCAL DRAFT",
                        createdAt = Instant.now().toString()
                    )
                    _uiState.update {
                        it.copy(
                            listings = listOf(localListing) + it.listings,
                            isLoading = false,
                            error = backendHint(throwable.message)
                        )
                    }
                    onSaved()
                }
        }
    }

    fun deleteListing(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.deleteListing(id) }
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(listings = state.listings.filterNot { listing -> listing.id == id }, isLoading = false)
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { state ->
                        state.copy(
                            listings = state.listings.filterNot { listing -> listing.id == id },
                            isLoading = false,
                            error = backendHint(throwable.message)
                        )
                    }
                }
        }
    }

    fun ask(message: String) {
        val trimmed = message.trim()
        if (trimmed.isBlank()) return

        val chatId = uiState.value.selectedAssistantChatId
        _uiState.update { state ->
            state.copy(
                assistantChats = state.assistantChats.map { chat ->
                    if (chat.id == chatId) {
                        chat.copy(
                            title = if (chat.title == "New chat" || chat.title == "Namaste") trimmed.take(28) else chat.title,
                            messages = chat.messages + ChatMessage(trimmed, true)
                        )
                    } else {
                        chat
                    }
                },
                isLoading = true,
                error = null
            )
        }

        viewModelScope.launch {
            runCatching { geminiRepository.askAssistant(trimmed) }
                .onSuccess { response ->
                    _uiState.update { state ->
                        state.copy(
                            assistantChats = state.assistantChats.map { chat ->
                                if (chat.id == chatId) chat.copy(messages = chat.messages + ChatMessage(response, false)) else chat
                            },
                            isLoading = false
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { state ->
                        state.copy(
                            assistantChats = state.assistantChats.map { chat ->
                                if (chat.id == chatId) {
                                    chat.copy(messages = chat.messages + ChatMessage(offlineAssistantAnswer(trimmed), false))
                                } else {
                                    chat
                                }
                            },
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun saveLastAssistantToFolder(titleOverride: String?) {
        val state = uiState.value
        val msgs = state.assistantChats.firstOrNull { it.id == state.selectedAssistantChatId }?.messages.orEmpty()
        val lastUser = msgs.lastOrNull { it.isUser }?.text
        val assistantReplies = msgs.filterIndexed { index, m -> !m.isUser && index > 0 }
        val lastAssistant = assistantReplies.lastOrNull()?.text
        if (lastUser == null || lastAssistant == null) {
            _uiState.update { it.copy(error = "Ask the assistant a question first, then save.") }
            return
        }
        val title = titleOverride?.trim()?.ifBlank { null } ?: lastUser
        val materialEstimate =
            extractSection(lastAssistant, "Materials", "Making cost")
                ?: extractSection(lastAssistant, "Materials", null)
        val blueprintNotes =
            extractSection(lastAssistant, "Blueprint notes", null)
                ?: extractSection(lastAssistant, "Blueprint", null)

        val materialCost = parseMoneyAfterKeywords(lastAssistant, listOf("Material cost", "Material"))
        val laborCost = parseMoneyAfterKeywords(lastAssistant, listOf("Labor cost", "Labor"))
        val makingCost = parseMoneyAfterKeywords(lastAssistant, listOf("Making cost", "Making"))
        val suggestedSellingPrice = parseMoneyAfterKeywords(
            lastAssistant,
            listOf("Suggested selling price", "Selling price", "Suggested price", "Suggested")
        )
        val expectedProfit = parseMoneyAfterKeywords(lastAssistant, listOf("Expected profit", "Profit"))

        val req = SaveAssistantDesignRequest(
            title = title.take(200),
            assistantAnalysis = lastAssistant,
            materialEstimate = materialEstimate,
            blueprintNotes = blueprintNotes,
            materialCost = materialCost,
            laborCost = laborCost,
            makingCost = makingCost,
            suggestedSellingPrice = suggestedSellingPrice,
            expectedProfit = expectedProfit,
            aestheticNotes = null
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.saveFromAssistant(req) }
                .onSuccess { saved ->
                    _uiState.update {
                        val savedDesigns = (listOf(saved) + it.savedDesigns).distinctBy { s -> s.id }
                        persistSavedDesigns(savedDesigns)
                        it.copy(
                            savedDesigns = savedDesigns,
                            isLoading = false
                        )
                    }
                }
                .onFailure { throwable ->
                    val local = savedFromAssistant(req)
                    _uiState.update {
                        val savedDesigns = (listOf(local) + it.savedDesigns).distinctBy { s -> s.id }
                        persistSavedDesigns(savedDesigns)
                        it.copy(
                            savedDesigns = savedDesigns,
                            isLoading = false,
                            error = backendHint(throwable.message)
                        )
                    }
                }
        }
    }

    private fun extractSection(text: String, startHeading: String, endHeading: String?): String? {
        val startMarkers = listOf("$startHeading:", "$startHeading —", "$startHeading -", startHeading)
        var startIdx = -1
        for (m in startMarkers) {
            val i = text.indexOf(m, ignoreCase = true)
            if (i >= 0) {
                startIdx = i + m.length
                break
            }
        }
        if (startIdx < 0) return null
        val rest = text.substring(startIdx)
        if (endHeading == null) return rest.trim().take(1500)
        val endIdx = rest.indexOf(endHeading, ignoreCase = true)
        return if (endIdx > 0) rest.substring(0, endIdx).trim().take(1500) else rest.trim().take(1500)
    }

    private fun parseMoneyAfterKeywords(text: String, keywords: List<String>): Double? {
        for (kw in keywords) {
            val escaped = Regex.escape(kw)
            // Examples we try to catch:
            // "Material cost: Rs 950"
            // "Expected profit ≈ Rs 630"
            val r = Regex("(?is)${escaped}[^0-9₹$]{0,40}(?:Rs|₹)\\s*([0-9]+(?:\\.[0-9]+)?)")
            val m = r.find(text) ?: continue
            return m.groupValues.getOrNull(1)?.toDoubleOrNull()
        }
        return null
    }

    private fun savedFromAssistant(req: SaveAssistantDesignRequest): SavedFurnitureDesign {
        val material = req.materialCost ?: 0.0
        val labor = req.laborCost ?: 0.0
        val making = req.makingCost ?: money(material + labor)
        val sell = req.suggestedSellingPrice ?: 0.0
        val profit = req.expectedProfit ?: money(sell - making)
        return SavedFurnitureDesign(
            id = -System.currentTimeMillis(),
            sourcePlanId = 0L,
            title = req.title,
            trendReason = req.assistantAnalysis.take(800),
            materialRequirement = (req.materialEstimate ?: "").ifBlank { "See analysis text." },
            blueprint = (req.blueprintNotes ?: "").ifBlank { "See analysis text." },
            blueprintDownloadUrl = "",
            materialCost = money(material),
            makingCost = money(making),
            suggestedSellingPrice = money(sell),
            expectedProfit = money(profit),
            traditionalAestheticNotes = (req.aestheticNotes ?: "").ifBlank { "Saved from assistant chat." },
            savedAt = Instant.now().toString()
        )
    }

    private fun offlineDesigns(): List<DesignItem> = listOf(
        DesignItem(
            id = "bamboo-laptop-stand",
            title = "Foldable Bamboo Laptop Stand",
            category = "Work Desk",
            description = "A light urban desk accessory using split bamboo ribs and a simple hinge support.",
            dimensions = "30cm x 24cm top, 15cm rear lift",
            difficulty = "Medium",
            trendScore = 96,
            blueprintNotes = "Cut two 30cm side rails, four 24cm cross strips, and keep a 15 degree rear support angle.",
            imageUrl = "https://images.unsplash.com/photo-1516321318423-f06f85e504b3",
            blueprintUrl = "https://example.com/blueprints/bamboo-laptop-stand.pdf"
        ),
        DesignItem(
            id = "woven-lamp-shade",
            title = "Modern Cane Lamp Shade",
            category = "Home Decor",
            description = "A cylindrical woven shade for apartments, cafes, and boutique homestays.",
            dimensions = "22cm diameter x 28cm height",
            difficulty = "Hard",
            trendScore = 91,
            blueprintNotes = "Use two circular cane rings, 22cm diameter, with 28cm vertical ribs at 3cm spacing.",
            imageUrl = "https://images.unsplash.com/photo-1507473885765-e6ed057f782c",
            blueprintUrl = "https://example.com/blueprints/modern-cane-lamp-shade.pdf"
        ),
        DesignItem(
            id = "wall-planter-set",
            title = "Bamboo Wall Planter Set",
            category = "Urban Garden",
            description = "A set of three half-cut bamboo planters for balcony and indoor herb gardens.",
            dimensions = "40cm, 32cm, 24cm staggered tubes",
            difficulty = "Easy",
            trendScore = 87,
            blueprintNotes = "Sand the inner channel, drill two 6mm drain holes, and place rope knots 5cm from each end.",
            imageUrl = "https://images.unsplash.com/photo-1466692476868-aef1dfb1e735",
            blueprintUrl = "https://example.com/blueprints/bamboo-wall-planter-set.pdf"
        )
    )

    private fun offlineFurniturePlans(): List<FurniturePlan> = listOf(
        FurniturePlan(
            id = -1,
            title = "Bamboo Laptop Table",
            trendReason = "Work-from-home furniture is still strong in cities, and bamboo gives a lighter, sustainable alternative to plywood laptop tables.",
            materialRequirement = "Bamboo poles Rs 500\nCane strips Rs 220\nNatural polish Rs 120\nScrews/rope Rs 80\nSandpaper Rs 30",
            blueprint = "Top: 60cm x 35cm\nHeight: 25cm\nUse two foldable side supports, three cross braces, and woven top strips spaced 1.5cm apart.",
            blueprintDownloadUrl = "https://example.com/blueprints/bamboo-laptop-table.pdf",
            materialCost = 950.0,
            laborCost = 720.0,
            makingCost = 1670.0,
            suggestedSellingPrice = 2300.0,
            expectedProfit = 630.0,
            traditionalAestheticNotes = "Add a handwoven edge border so it feels traditional, not factory-made.",
            aiGenerated = false,
            createdAt = Instant.now().toString()
        ),
        FurniturePlan(
            id = -2,
            title = "Cane Accent Chair",
            trendReason = "Natural accent chairs are popular for cafes, homestays, and apartments that want warm handmade interiors.",
            materialRequirement = "Cane bundles Rs 900\nSimple wood/bamboo frame Rs 1100\nNatural polish Rs 180\nBinding rope Rs 120",
            blueprint = "Seat: 45cm x 45cm\nBack height: 80cm\nUse curved arm supports, square seat frame, and cane weave on seat and back.",
            blueprintDownloadUrl = "https://example.com/blueprints/cane-accent-chair.pdf",
            materialCost = 2300.0,
            laborCost = 1800.0,
            makingCost = 4100.0,
            suggestedSellingPrice = 5600.0,
            expectedProfit = 1500.0,
            traditionalAestheticNotes = "Use traditional cane weaving on the backrest with a modern slim frame.",
            aiGenerated = false,
            createdAt = Instant.now().toString()
        )
    )

    private fun offlineGeneratedPlan(request: FurniturePromptRequest): FurniturePlan {
        val laborCost = 10 * request.hourlyRate
        val makingCost = request.localMaterialBudget + laborCost
        val sellingPrice = makingCost + makingCost * request.profitMarginPercent / 100.0
        return FurniturePlan(
            id = -System.currentTimeMillis(),
            title = request.prompt.take(36),
            trendReason = "Offline AI-style suggestion based on modern wood furniture trends, adapted for bamboo, cane, and simple local wood.",
            materialRequirement = "Main bamboo/cane/wood material Rs ${money(request.localMaterialBudget * 0.55)}\nWeaving/surface material Rs ${money(request.localMaterialBudget * 0.25)}\nPolish, rope, nails, adhesive Rs ${money(request.localMaterialBudget * 0.20)}",
            blueprint = "1. Draw the furniture frame to scale.\n2. Keep the main surface between 60cm and 90cm if it is a table or shelf.\n3. Use two side frames and three cross supports.\n4. Add cane weave or bamboo strips on the visible surface.\n5. Sand and finish with natural polish.",
            blueprintDownloadUrl = "https://example.com/blueprints/offline-generated-plan.pdf",
            materialCost = money(request.localMaterialBudget),
            laborCost = money(laborCost),
            makingCost = money(makingCost),
            suggestedSellingPrice = money(sellingPrice),
            expectedProfit = money(sellingPrice - makingCost),
            traditionalAestheticNotes = "Keep Western Ghats identity through natural finish, visible weave, rounded edges, and minimal metal hardware.",
            aiGenerated = true,
            createdAt = Instant.now().toString()
        )
    }

    private fun savedFromPlan(plan: FurniturePlan): SavedFurnitureDesign =
        SavedFurnitureDesign(
            id = -System.currentTimeMillis(),
            sourcePlanId = plan.id,
            title = plan.title,
            trendReason = plan.trendReason,
            materialRequirement = plan.materialRequirement,
            blueprint = plan.blueprint,
            blueprintDownloadUrl = plan.blueprintDownloadUrl,
            materialCost = plan.materialCost,
            makingCost = plan.makingCost,
            suggestedSellingPrice = plan.suggestedSellingPrice,
            expectedProfit = plan.expectedProfit,
            traditionalAestheticNotes = plan.traditionalAestheticNotes,
            savedAt = Instant.now().toString()
        )

    private fun persistSavedDesigns(savedDesigns: List<SavedFurnitureDesign>) {
        val arr = JSONArray()
        savedDesigns.forEach { arr.put(it.toJson()) }
        prefs.edit().putString("saved_designs", arr.toString()).apply()
    }

    private fun loadSavedDesignsLocal(): List<SavedFurnitureDesign> {
        val raw = prefs.getString("saved_designs", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { index -> arr.getJSONObject(index).toSavedDesign() }
        }.getOrDefault(emptyList())
    }

    private fun SavedFurnitureDesign.toJson(): JSONObject =
        JSONObject()
            .put("id", id)
            .put("sourcePlanId", sourcePlanId)
            .put("title", title)
            .put("trendReason", trendReason)
            .put("materialRequirement", materialRequirement)
            .put("blueprint", blueprint)
            .put("blueprintDownloadUrl", blueprintDownloadUrl)
            .put("materialCost", materialCost)
            .put("makingCost", makingCost)
            .put("suggestedSellingPrice", suggestedSellingPrice)
            .put("expectedProfit", expectedProfit)
            .put("traditionalAestheticNotes", traditionalAestheticNotes)
            .put("savedAt", savedAt)

    private fun JSONObject.toSavedDesign(): SavedFurnitureDesign =
        SavedFurnitureDesign(
            id = optLong("id"),
            sourcePlanId = optLong("sourcePlanId"),
            title = optString("title"),
            trendReason = optString("trendReason"),
            materialRequirement = optString("materialRequirement"),
            blueprint = optString("blueprint"),
            blueprintDownloadUrl = optString("blueprintDownloadUrl"),
            materialCost = optDouble("materialCost"),
            makingCost = optDouble("makingCost"),
            suggestedSellingPrice = optDouble("suggestedSellingPrice"),
            expectedProfit = optDouble("expectedProfit"),
            traditionalAestheticNotes = optString("traditionalAestheticNotes"),
            savedAt = optString("savedAt")
        )

    private fun backendHint(message: String?): String? = null

    private fun offlineAssistantAnswer(prompt: String): String =
        """
        Here is a design analysis for "$prompt":
        1) Product idea — A handcrafted modern bamboo design with minimal joints.
        2) Materials — Bamboo poles, cane bindings, natural polish, and hidden screws.
        3) Making cost — Materials Rs 1200 + Labor Rs 800 (approx 6 hours) = Rs 2000.
        4) Selling price and profit — Suggested selling price Rs 2800 (Margin: 40%). Expected profit Rs 800.
        5) Blueprint notes — Start with a sturdy box frame. Use cross bracing for stability. Apply natural oil polish.
        """.trimIndent()

    private fun money(value: Double): Double =
        kotlin.math.round(value * 100.0) / 100.0
}
