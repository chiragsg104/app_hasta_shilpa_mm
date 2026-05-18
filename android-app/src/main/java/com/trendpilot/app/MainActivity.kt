package com.trendpilot.app

import android.os.Bundle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Brush
import kotlin.math.absoluteValue
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import android.content.ContentValues
import android.widget.Toast
import java.io.OutputStream
import kotlinx.coroutines.delay

import com.trendpilot.app.model.ChatMessage
import com.trendpilot.app.model.DesignItem
import com.trendpilot.app.model.FurniturePlan
import com.trendpilot.app.viewmodel.AssistantChatSession
import com.trendpilot.app.viewmodel.ImageChatSession
import com.trendpilot.app.model.MarketplaceListing
import com.trendpilot.app.model.MaterialBatch
import com.trendpilot.app.model.SavedFurnitureDesign
import com.trendpilot.app.viewmodel.HastaTab
import com.trendpilot.app.viewmodel.HastaUiState
import com.trendpilot.app.viewmodel.FurniturePromptFormState
import com.trendpilot.app.viewmodel.ListingFormState
import com.trendpilot.app.viewmodel.MaterialFormState
import com.trendpilot.app.viewmodel.PriceFormState
import com.trendpilot.app.viewmodel.TrendViewModel
import com.trendpilot.app.model.GoogleDailyTrend
import com.trendpilot.app.util.ApiUrlResolver
import com.trendpilot.app.util.LocalWoodTap
import com.trendpilot.app.util.rememberWoodTap

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HastaTheme {
                val woodTap = rememberWoodTap()
                CompositionLocalProvider(LocalWoodTap provides woodTap) {
                    var showLaunch by remember { mutableStateOf(true) }
                    LaunchedEffect(Unit) {
                        delay(1800)
                        showLaunch = false
                    }
                    if (showLaunch) {
                        AppLaunchScreen()
                    } else {
                        HastaApp()
                    }
                }
            }
        }
    }
}

@Composable
fun AppLaunchScreen() {
    val transition = rememberInfiniteTransition(label = "launch")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF8EC), Color(0xFFE6F2DE), Color(0xFFFFE5C6))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(150.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 9f, cap = StrokeCap.Round)
                    drawArc(Color(0x332F7D4F), 0f, 360f, false, style = stroke)
                    drawArc(Color(0xFF2F7D4F), sweep, 92f, false, style = stroke)
                    drawArc(Color(0xFFC06C2D), sweep + 170f, 58f, false, style = stroke)
                }
                LogoMark(modifier = Modifier.size((92 * pulse).dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Hasta-Shilpa", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Preparing artisan design studio", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5A4A36))
            }
        }
    }
}

@Composable
fun LogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawCircle(Color(0xFF2F7D4F))
        drawCircle(Color(0xFFFFF6E8), radius = size.minDimension * 0.39f)
        drawCircle(Color(0xFF8A5A22), radius = size.minDimension * 0.17f)
        val stroke = Stroke(width = size.minDimension * 0.07f, cap = StrokeCap.Round)
        drawLine(
            color = Color(0xFF2F7D4F),
            start = Offset(size.width * 0.31f, size.height * 0.68f),
            end = Offset(size.width * 0.69f, size.height * 0.32f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        drawOval(
            color = Color(0xFFC06C2D),
            topLeft = Offset(size.width * 0.53f, size.height * 0.18f),
            size = Size(size.width * 0.28f, size.height * 0.18f)
        )
        drawOval(
            color = Color(0xFFC06C2D),
            topLeft = Offset(size.width * 0.19f, size.height * 0.64f),
            size = Size(size.width * 0.28f, size.height * 0.18f)
        )
    }
}

@Composable
fun HastaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF2F7D4F),
            secondary = Color(0xFFC06C2D),
            tertiary = Color(0xFF8B4A9C),
            background = Color(0xFFFFF6E8),
            surface = Color(0xFFFFFFFF)
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HastaApp(viewModel: TrendViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        LogoMark(modifier = Modifier.size(38.dp))
                        Column {
                            Text("Hasta-Shilpa", fontWeight = FontWeight.Bold)
                            Text("Design bridge for bamboo and cane artisans", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            AsyncImage(
                model = R.drawable.wood_art_background,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCCFFF8EC))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TabRow(state.selectedTab, viewModel::selectTab)

                if (state.isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                when (state.selectedTab) {
                    HastaTab.Trends -> FurnitureTrendScreen(
                        state = state,
                        onSelectPlan = viewModel::selectFurniturePlan,
                        onOpenImageStudio = viewModel::openPlanInImageStudio,
                        onGeneratePlan = viewModel::generateFurniturePlan,
                        onSaveSelected = viewModel::analyzeAndSaveSelectedPlan,
                        onRemoveTrend = viewModel::removeVisibleTrend,
                        onRemoveDesign = viewModel::removeFurniturePlan,
                        onRefreshTrends = viewModel::nextTrendsBatch
                    )
                    HastaTab.ImageStudio -> ImageStudioScreen(
                        state = state,
                        onPromptChange = viewModel::updateImagePrompt,
                        onGenerate = viewModel::generateImageFromPrompt,
                        onNewChat = viewModel::newImageChat,
                        onSelectChat = viewModel::selectImageChat,
                        onDeleteChat = viewModel::deleteImageChat,
                        onClearHistory = viewModel::clearImageHistory
                    )
                    HastaTab.Materials -> MaterialScreen(
                        state = state,
                        onSaveBatch = viewModel::saveMaterialBatch,
                        onSuggestPrice = viewModel::suggestPrice,
                        onClearPrefill = viewModel::clearPrefillMaterial
                    )
                    HastaTab.Marketplace -> MarketplaceScreen(state, viewModel::createListing, viewModel::deleteListing)
                    HastaTab.Assistant -> AssistantScreen(
                        state = state,
                        onAsk = viewModel::ask,
                        onSaveLast = viewModel::saveLastAssistantToFolder,
                        onNewChat = viewModel::newAssistantChat,
                        onSelectChat = viewModel::selectAssistantChat,
                        onDeleteChat = viewModel::deleteAssistantChat
                    )
                    HastaTab.MyFolder -> MyFolderScreen(
                        state = state,
                        onDeleteSaved = viewModel::deleteSavedDesign,
                        onLoadDesign = viewModel::loadDesignIntoMaterials,
                        onOpenImageStudio = viewModel::openSavedDesignInImageStudio
                    )
                }
            }
        }
    }
}

@Composable
fun MyFolderScreen(
    state: HastaUiState,
    onDeleteSaved: (Long) -> Unit,
    onLoadDesign: (SavedFurnitureDesign) -> Unit,
    onOpenImageStudio: (SavedFurnitureDesign) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item {
            SavedDesignFolder(state.savedDesigns, onDeleteSaved, onLoadDesign, onOpenImageStudio)
        }
    }
}

@Composable
fun TabRow(selectedTab: HastaTab, onSelect: (HastaTab) -> Unit) {
    val tap = LocalWoodTap.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 8.dp)
    ) {
        HastaTab.entries.forEach { tab ->
            val icon = when(tab) {
                HastaTab.Trends -> Icons.Default.Star
                HastaTab.ImageStudio -> Icons.Default.Face
                HastaTab.Materials -> Icons.Default.Build
                HastaTab.Marketplace -> Icons.Default.ShoppingCart
                HastaTab.Assistant -> Icons.Default.Face
                HastaTab.MyFolder -> Icons.Default.List
            }
            val isSelected = selectedTab == tab
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { 
                        tap()
                        onSelect(tab) 
                    }
                    .padding(horizontal = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFE0E0E0), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.name,
                        tint = if (isSelected) Color.White else Color.DarkGray
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tab.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.DarkGray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FurnitureTrendScreen(
    state: HastaUiState,
    onSelectPlan: (FurniturePlan) -> Unit,
    onOpenImageStudio: (FurniturePlan) -> Unit,
    onGeneratePlan: (FurniturePromptFormState, () -> Unit) -> Unit,
    onSaveSelected: () -> Unit,
    onRemoveTrend: (String) -> Unit,
    onRemoveDesign: (FurniturePlan) -> Unit,
    onRefreshTrends: () -> Unit
) {
    var form by remember { mutableStateOf(FurniturePromptFormState()) }
    val uriHandler = LocalUriHandler.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(state.googleDailyTrends) {
        isRefreshing = false
    }

    androidx.compose.material3.pulltorefresh.PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            onRefreshTrends()
        },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item {
            GoogleTrendsCard(
                trends = state.googleDailyTrends,
                onRemoveTrend = onRemoveTrend
            ) { picked ->
                form = form.copy(prompt = "Handmade bamboo/cane product idea inspired by this trend: $picked")
            }
        }
        item {
            FurniturePromptForm(form, state.isLoading, { form = it }) {
                onGeneratePlan(form) { form = FurniturePromptFormState() }
            }
        }
        items(state.furniturePlans, key = { it.id }) { plan ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FurniturePlanCard(plan, state.selectedPlan?.id == plan.id, onSelectPlan, onOpenImageStudio, onRemoveDesign)
                if (state.selectedPlan?.id == plan.id) {
                    FurnitureBlogContent(
                        plan = plan,
                        onAnalyzeAndSave = onSaveSelected
                    )
                }
            }
        }
    }
    }
}

@Composable
fun ImageStudioScreen(
    state: HastaUiState,
    onPromptChange: (String) -> Unit,
    onGenerate: () -> Unit,
    onNewChat: () -> Unit,
    onSelectChat: (Long) -> Unit,
    onDeleteChat: (Long) -> Unit,
    onClearHistory: () -> Unit
) {
    val tap = LocalWoodTap.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val selectedChat = state.imageChats.firstOrNull { it.id == state.selectedImageChatId }
    val promptIdeas = listOf(
        "Studio product photo",
        "Blueprint style sketch",
        "Cafe interior render",
        "Marketplace hero image"
    )

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6E8)),
            modifier = Modifier.widthIn(min = 126.dp, max = 152.dp).fillMaxSize()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(8.dp)) {
                Text("History", fontWeight = FontWeight.Bold, color = Color(0xFF8B3F16))
                Button(onClick = {
                    tap()
                    onNewChat()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("New")
                }
                TextButton(onClick = {
                    tap()
                    onClearHistory()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Clear")
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    items(state.imageChats, key = { it.id }) { chat ->
                        ImageChatRow(
                            chat = chat,
                            selected = chat.id == state.selectedImageChatId,
                            onSelect = onSelectChat,
                            onDelete = onDeleteChat
                        )
                    }
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f).fillMaxSize()) {
            item {
                Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAF8)), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("AI Image Studio", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("Model: gemini-2.5-flash-image", style = MaterialTheme.typography.labelSmall, color = Color.DarkGray)
                            }
                            if (state.isGeneratingDesignImage) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                            promptIdeas.forEach { idea ->
                                FilterChip(
                                    selected = state.imagePrompt.contains(idea, ignoreCase = true),
                                    onClick = {
                                        tap()
                                        val suffix = if (state.imagePrompt.isBlank()) idea else "${state.imagePrompt.trim()}\n$idea"
                                        onPromptChange(suffix)
                                    },
                                    label = { Text(idea) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = state.imagePrompt,
                            onValueChange = onPromptChange,
                            label = { Text("Image prompt") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 5
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                enabled = state.imagePrompt.isNotBlank() && !state.isGeneratingDesignImage,
                                onClick = {
                                    tap()
                                    onGenerate()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                if (state.isGeneratingDesignImage) {
                                    Text("Generating...")
                                } else {
                                    Text("Generate Design")
                                }
                            }
                            Button(
                                enabled = selectedChat?.imageBase64 != null && !state.isGeneratingDesignImage,
                                onClick = {
                                    tap()
                                    selectedChat?.imageBase64?.let {
                                        saveBase64ImageToGallery(context, it, selectedChat.title)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Download")
                            }
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth().height(360.dp).padding(10.dp), contentAlignment = Alignment.Center) {
                        val bitmap = selectedChat?.imageBase64?.let { imageBase64 ->
                            runCatching {
                                val imageBytes = Base64.decode(imageBase64, Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            }.getOrNull()
                        }
                        if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Generated Design",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Image preview", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    if (state.isGeneratingDesignImage) "Creating your design..." else "Choose a saved design, camera action, or write a prompt.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImageChatRow(
    chat: ImageChatSession,
    selected: Boolean,
    onSelect: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    val tap = LocalWoodTap.current
    val bg = if (selected) Color(0xFFDCEEDC) else Color(0xFFF6F6F6)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(8.dp))
            .clickable {
                tap()
                onSelect(chat.id)
            }
            .padding(8.dp)
    ) {
        Text(chat.title.ifBlank { "New image" }, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        TextButton(onClick = {
            tap()
            onDelete(chat.id)
        }) {
            Text("Delete")
        }
    }
}

@Composable
fun GoogleTrendsCard(
    trends: List<GoogleDailyTrend>,
    onRemoveTrend: (String) -> Unit,
    onPickTrend: (String) -> Unit
) {
    val tap = LocalWoodTap.current
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F0FF)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(12.dp)) {
            Text("Google-style daily trending searches", fontWeight = FontWeight.Bold)
            Text(
                "Live list when the backend can reach Google Trends RSS (India). Tap “Use trend” to fill the generator, then generate or ask the assistant.",
                style = MaterialTheme.typography.bodySmall
            )
            trends.take(10).forEach { t ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(t.title, modifier = Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = {
                            tap()
                            onPickTrend(t.title)
                        }) {
                            Text("Use")
                        }
                        TextButton(onClick = {
                            tap()
                            onRemoveTrend(t.title)
                        }) {
                            Text("Remove")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FurniturePromptForm(
    form: FurniturePromptFormState,
    isLoading: Boolean,
    onChange: (FurniturePromptFormState) -> Unit,
    onGenerate: () -> Unit
) {
    val tap = LocalWoodTap.current
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xF7FFFDF7)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            Text("AI Furniture Trend Generator", fontWeight = FontWeight.Bold)
            Text("Ask for bamboo, cane, or simple-wood furniture that follows modern wood furniture trends.")
            OutlinedTextField(
                value = form.prompt,
                onValueChange = { onChange(form.copy(prompt = it)) },
                label = { Text("Example: modern cane coffee table with traditional weave") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(form.localMaterialBudget, { onChange(form.copy(localMaterialBudget = it)) }, "Material budget", Modifier.weight(1f))
                NumberField(form.hourlyRate, { onChange(form.copy(hourlyRate = it)) }, "Hourly rate", Modifier.weight(1f))
            }
            NumberField(form.profitMarginPercent, { onChange(form.copy(profitMarginPercent = it)) }, "Profit margin %", Modifier.fillMaxWidth())
            Button(enabled = form.isValid() && !isLoading, onClick = {
                tap()
                onGenerate()
            }) {
                Text("Generate Blueprint")
            }
        }
    }
}

@Composable
fun FurniturePlanCard(
    plan: FurniturePlan,
    selected: Boolean,
    onSelect: (FurniturePlan) -> Unit,
    onOpenImageStudio: (FurniturePlan) -> Unit,
    onRemove: (FurniturePlan) -> Unit
) {
    val tap = LocalWoodTap.current
    val hash = plan.title.hashCode().absoluteValue
    val images = listOf(
        "https://images.unsplash.com/photo-1592078615290-033ee584e267",
        "https://images.unsplash.com/photo-1533090161767-e6ffed986c88",
        "https://images.unsplash.com/photo-1519710164239-da123dc03ef4",
        "https://images.unsplash.com/photo-1505693314120-0d443867891c",
        "https://images.unsplash.com/photo-1505691938895-1758d7feb511"
    )
    val colors = listOf(
        Color(0xCC2F7D4F),
        Color(0xCCC06C2D),
        Color(0xCC8B4A9C),
        Color(0xCC1A5D8B),
        Color(0xCC8B3F16)
    )
    val bgImage = images[hash % images.size]
    val overlayColor = colors[hash % colors.size]

    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().clickable {
            tap()
            onSelect(plan)
        }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = bgImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(overlayColor.copy(alpha = 0.6f), overlayColor.copy(alpha = 0.95f))
                        )
                    )
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(plan.title, fontWeight = FontWeight.Bold, color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Text(if (plan.aiGenerated) "AI generated" else "Trending furniture idea", color = Color(0xFFE0E0E0), style = MaterialTheme.typography.labelSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (selected) {
                            Box(modifier = Modifier.background(Color.White.copy(alpha=0.3f), CircleShape).padding(horizontal = 12.dp, vertical = 6.dp)) {
                                Text("Selected", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        TextButton(onClick = {
                            tap()
                            onOpenImageStudio(plan)
                        }) {
                            Text("Camera", color = Color.White)
                        }
                        TextButton(onClick = {
                            tap()
                            onRemove(plan)
                        }) {
                            Text("Remove", color = Color.White)
                        }
                    }
                }
                Text(
                    plan.trendReason.take(140) + if (plan.trendReason.length > 140) "..." else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Box(modifier = Modifier.background(Color.Black.copy(alpha=0.2f), RoundedCornerShape(6.dp)).padding(8.dp)) {
                    Text(
                        "Sell Rs ${plan.suggestedSellingPrice} • Profit Rs ${plan.expectedProfit}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FurnitureBlogContent(
    plan: FurniturePlan,
    onAnalyzeAndSave: () -> Unit
) {
    val tap = LocalWoodTap.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)) {
        
        // Description Section
        Text("Description", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(plan.trendReason, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Steps/Blueprint Text Section
        Text("Steps to Make", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAF8)), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
            Text(plan.blueprint, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
        }

        // Material Requirements
        Text("Materials Needed", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(plan.materialRequirement, style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(8.dp))

        Spacer(modifier = Modifier.height(8.dp))

        // Cost Analysis & Action
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6E8)), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Financials", fontWeight = FontWeight.Bold, color = Color(0xFFC06C2D))
                Text("Making Cost: Rs ${plan.makingCost}\nSelling Price: Rs ${plan.suggestedSellingPrice}\nExpected Profit: Rs ${plan.expectedProfit}", style = MaterialTheme.typography.bodyMedium)
                
                Button(onClick = {
                    tap()
                    onAnalyzeAndSave()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Analyze Cost & Save to Folder")
                }
            }
        }
    }
}

@Composable
fun ResultSection(title: String, body: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    val tap = LocalWoodTap.current
    val sectionColor = when {
        title.startsWith("1") -> Color(0xFFFFF2CC)
        title.startsWith("2") -> Color(0xFFE8F6FF)
        else -> Color(0xFFEFF7E9)
    }
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = sectionColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(body)
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = {
                    tap()
                    onAction()
                }) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun SavedDesignFolder(
    savedDesigns: List<SavedFurnitureDesign>,
    onDeleteSaved: (Long) -> Unit,
    onLoadDesign: ((SavedFurnitureDesign) -> Unit)? = null,
    onOpenImageStudio: ((SavedFurnitureDesign) -> Unit)? = null
) {
    val tap = LocalWoodTap.current
    var expandedId by remember { mutableStateOf<Long?>(null) }
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE4D6)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            Text("Saved Design Folder", fontWeight = FontWeight.Bold, color = Color(0xFF8B3F16))
            if (savedDesigns.isEmpty()) {
                Text("Saved furniture designs will appear here.")
            } else {
                savedDesigns.forEach { design ->
                    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().animateContentSize()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(10.dp)) {
                            val isExpanded = expandedId == design.id
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    tap()
                                    expandedId = if (isExpanded) null else design.id
                                }.padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(design.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                TextButton(onClick = {
                                    tap()
                                    onDeleteSaved(design.id)
                                }) {
                                    Text("Remove")
                                }
                            }
                            Text("Making Rs ${design.makingCost} | Sell Rs ${design.suggestedSellingPrice} | Profit Rs ${design.expectedProfit}")
                            
                            AnimatedVisibility(visible = isExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                    Text("Description & Trend:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    Text(design.trendReason, style = MaterialTheme.typography.bodySmall)
                                    
                                    Text("Material Requirement:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    Text(design.materialRequirement, style = MaterialTheme.typography.bodySmall)
                                    
                                    Text("Blueprint & Steps:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    Text(design.blueprint, style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (onOpenImageStudio != null) {
                                    TextButton(onClick = {
                                        tap()
                                        onOpenImageStudio(design)
                                    }) {
                                        Text("Open blueprint image")
                                    }
                                }
                                if (onLoadDesign != null) {
                                    TextButton(onClick = {
                                        tap()
                                        onLoadDesign(design)
                                    }) {
                                        Text("Use in Materials")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DesignScreen(state: HastaUiState, onSelectDesign: (DesignItem) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        items(state.designs, key = { it.id }) { design ->
            DesignCard(design, onSelectDesign)
        }
        state.selectedDesign?.let { design ->
            item {
                BlueprintPanel(design)
            }
        }
    }
}

@Composable
fun DesignCard(design: DesignItem, onSelectDesign: (DesignItem) -> Unit) {
    val uriHandler = LocalUriHandler.current
    val tap = LocalWoodTap.current

    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = design.imageUrl,
                contentDescription = design.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(design.title, fontWeight = FontWeight.Bold)
                    Text("${design.category} | ${design.difficulty} | Trend ${design.trendScore}")
                }
                Button(onClick = {
                    tap()
                    onSelectDesign(design)
                }) {
                    Text("Blueprint")
                }
            }
            Text(design.description)
            Text(design.dimensions, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = {
                tap()
                uriHandler.openUri(ApiUrlResolver.resolve(design.blueprintUrl))
            }) {
                Text("Download Blueprint")
            }
        }
    }
}

@Composable
fun BlueprintPanel(design: DesignItem) {
    var scale by remember(design.id) { mutableFloatStateOf(1f) }

    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF4EA)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            Text("Blueprint View", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .pointerInput(design.id) {
                        detectTransformGestures { _, _, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 3f)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(220.dp)
                        .graphicsLayer(scaleX = scale, scaleY = scale)
                ) {
                    val stroke = Stroke(width = 5f, cap = StrokeCap.Round)
                    drawRoundRect(
                        color = Color(0xFF2F6B45),
                        topLeft = Offset(30f, 60f),
                        size = androidx.compose.ui.geometry.Size(360f, 190f),
                        style = stroke
                    )
                    drawLine(Color(0xFF8A5A22), Offset(45f, 95f), Offset(375f, 95f), 4f)
                    drawLine(Color(0xFF8A5A22), Offset(45f, 145f), Offset(375f, 145f), 4f)
                    drawLine(Color(0xFF8A5A22), Offset(45f, 195f), Offset(375f, 195f), 4f)
                    drawLine(Color(0xFF2F6B45), Offset(30f, 280f), Offset(390f, 280f), 4f)
                    drawLine(Color(0xFF2F6B45), Offset(410f, 60f), Offset(410f, 250f), 4f)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(design.dimensions, fontWeight = FontWeight.Bold)
                    Text("Pinch to zoom", style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(design.blueprintNotes)
        }
    }
}

@Composable
fun MaterialScreen(
    state: HastaUiState,
    onSaveBatch: (MaterialFormState, () -> Unit) -> Unit,
    onSuggestPrice: (PriceFormState) -> Unit,
    onClearPrefill: () -> Unit = {}
) {
    var materialForm by remember { mutableStateOf(MaterialFormState()) }
    var priceForm by remember { mutableStateOf(PriceFormState()) }

    LaunchedEffect(state.prefillMaterialFrom) {
        state.prefillMaterialFrom?.let { design ->
            val matCostStr = design.materialCost.toString()
            val labor = design.makingCost - design.materialCost
            val hourlyRate = 120.0
            val hoursStr = if (labor > 0) (labor / hourlyRate).toString() else "0.0"

            materialForm = MaterialFormState(
                productName = design.title,
                bambooPoles = "0",
                caneBundles = "0",
                materialCost = matCostStr,
                hoursWorked = hoursStr
            )
            priceForm = PriceFormState(
                materialCost = matCostStr,
                hoursWorked = hoursStr,
                hourlyRate = hourlyRate.toString(),
                marginPercent = "30"
            )
            onClearPrefill()
        }
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item {
            MaterialForm(materialForm, state.isLoading, { materialForm = it }) {
                onSaveBatch(materialForm) { materialForm = MaterialFormState() }
            }
        }
        item {
            PriceForm(priceForm, state.priceSuggestion, { priceForm = it }) {
                onSuggestPrice(priceForm)
            }
        }
        items(state.materialBatches, key = { it.id }) { batch ->
            MaterialBatchCard(batch)
        }
    }
}

@Composable
fun MaterialForm(form: MaterialFormState, isLoading: Boolean, onChange: (MaterialFormState) -> Unit, onSave: () -> Unit) {
    val tap = LocalWoodTap.current
    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            Text("Material Tracker", fontWeight = FontWeight.Bold)
            OutlinedTextField(form.productName, { onChange(form.copy(productName = it)) }, label = { Text("Product / batch") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(form.bambooPoles, { onChange(form.copy(bambooPoles = it)) }, "Bamboo poles", Modifier.weight(1f))
                NumberField(form.caneBundles, { onChange(form.copy(caneBundles = it)) }, "Cane bundles", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(form.materialCost, { onChange(form.copy(materialCost = it)) }, "Material cost", Modifier.weight(1f))
                NumberField(form.hoursWorked, { onChange(form.copy(hoursWorked = it)) }, "Hours", Modifier.weight(1f))
            }
            Button(enabled = form.isValid() && !isLoading, onClick = {
                tap()
                onSave()
            }) {
                Text("Save Batch")
            }
        }
    }
}

@Composable
fun PriceForm(
    form: PriceFormState,
    suggestion: com.trendpilot.app.model.PriceSuggestionResponse?,
    onChange: (PriceFormState) -> Unit,
    onSuggest: () -> Unit
) {
    val tap = LocalWoodTap.current
    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            Text("Price Suggester", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(form.materialCost, { onChange(form.copy(materialCost = it)) }, "Material cost", Modifier.weight(1f))
                NumberField(form.hoursWorked, { onChange(form.copy(hoursWorked = it)) }, "Hours", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(form.hourlyRate, { onChange(form.copy(hourlyRate = it)) }, "Local hourly rate", Modifier.weight(1f))
                NumberField(form.marginPercent, { onChange(form.copy(marginPercent = it)) }, "Margin %", Modifier.weight(1f))
            }
            Button(enabled = form.isValid(), onClick = {
                tap()
                onSuggest()
            }) {
                Text("Suggest Price")
            }
            suggestion?.let {
                Text("Suggested: Rs ${it.suggestedPrice}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Labor Rs ${it.laborCost} + Material/Cost base Rs ${it.baseCost} + Margin Rs ${it.marginAmount}")
            }
        }
    }
}

@Composable
fun NumberField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter { char -> char.isDigit() || char == '.' }) },
        label = { Text(label) },
        modifier = modifier,
        singleLine = true
    )
}

@Composable
fun MaterialBatchCard(batch: MaterialBatch) {
    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(12.dp)) {
            Text(batch.productName, fontWeight = FontWeight.Bold)
            Text("${batch.bambooPoles} bamboo poles | ${batch.caneBundles} cane bundles")
            Text("Cost Rs ${batch.materialCost} | Hours ${batch.hoursWorked}")
        }
    }
}

fun saveBase64ImageToGallery(context: Context, base64Str: String, title: String) {
    try {
        val imageBytes = Base64.decode(base64Str, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size) ?: return
        
        val filename = "blueprint_${System.currentTimeMillis()}.jpg"
        
        var fos: OutputStream? = null
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
            }
            val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (imageUri != null) {
                fos = resolver.openOutputStream(imageUri)
            }
        } else {
            val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val imageFile = java.io.File(imagesDir, filename)
            fos = java.io.FileOutputStream(imageFile)
        }
        
        fos?.use {
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, it)
            Toast.makeText(context, "Blueprint Saved to Pictures", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to save blueprint: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun MarketplaceScreen(
    state: HastaUiState,
    onCreateListing: (ListingFormState, () -> Unit) -> Unit,
    onDeleteListing: (Long) -> Unit
) {
    var form by remember { mutableStateOf(ListingFormState()) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item {
            ListingForm(form, state.isLoading, { form = it }) {
                onCreateListing(form) { form = ListingFormState() }
            }
        }
        items(state.listings, key = { it.id }) { listing ->
            ListingCard(listing, onDeleteListing)
        }
    }
}

@Composable
fun ListingForm(form: ListingFormState, isLoading: Boolean, onChange: (ListingFormState) -> Unit, onSave: () -> Unit) {
    val tap = LocalWoodTap.current
    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            Text("Direct Marketplace", fontWeight = FontWeight.Bold)
            OutlinedTextField(form.title, { onChange(form.copy(title = it)) }, label = { Text("Product title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(form.description, { onChange(form.copy(description = it)) }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            NumberField(form.price, { onChange(form.copy(price = it)) }, "Sale price", Modifier.fillMaxWidth())
            Button(enabled = form.isValid() && !isLoading, onClick = {
                tap()
                onSave()
            }) {
                Text("List Product")
            }
        }
    }
}

@Composable
fun ListingCard(listing: MarketplaceListing, onDelete: (Long) -> Unit) {
    val tap = LocalWoodTap.current
    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(listing.title, fontWeight = FontWeight.Bold)
                Text("Rs ${listing.price}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Text(listing.description)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(listing.status)
                TextButton(onClick = {
                    tap()
                    onDelete(listing.id)
                }) {
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
fun AssistantScreen(
    state: HastaUiState,
    onAsk: (String) -> Unit,
    onSaveLast: (titleOverride: String?) -> Unit,
    onNewChat: () -> Unit,
    onSelectChat: (Long) -> Unit,
    onDeleteChat: (Long) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var saveTitle by remember { mutableStateOf("") }
    var showHistory by remember { mutableStateOf(true) }
    val tap = LocalWoodTap.current
    val selectedChat = state.assistantChats.firstOrNull { it.id == state.selectedAssistantChatId }
        ?: state.assistantChats.firstOrNull()

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        if (showHistory) {
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6E8)),
                modifier = Modifier.widthIn(min = 128.dp, max = 156.dp).fillMaxSize()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Chats", fontWeight = FontWeight.Bold, color = Color(0xFF8B3F16))
                        TextButton(onClick = {
                            tap()
                            showHistory = false
                        }) {
                            Text("<")
                        }
                    }
                    Button(onClick = {
                        tap()
                        onNewChat()
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("New")
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        items(state.assistantChats, key = { it.id }) { chat ->
                            AssistantChatRow(
                                chat = chat,
                                selected = chat.id == state.selectedAssistantChatId,
                                onSelect = onSelectChat,
                                onDelete = onDeleteChat
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f).fillMaxSize()) {
            if (!showHistory) {
                TextButton(onClick = {
                    tap()
                    showHistory = true
                }) {
                    Text(">")
                }
            }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(selectedChat?.messages.orEmpty()) { message ->
                    MessageBubble(message)
                }
            }
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xF7FFFDF7)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(10.dp)) {
                    Text("Save last assistant answer to your folder", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        saveTitle,
                        { saveTitle = it },
                        label = { Text("Title (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Button(
                        enabled = !state.isLoading,
                        onClick = {
                            tap()
                            onSaveLast(saveTitle.ifBlank { null })
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save to design folder")
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(prompt, { prompt = it }, label = { Text("Ask design assistant") }, modifier = Modifier.weight(1f))
                Button(enabled = prompt.isNotBlank() && !state.isLoading, onClick = {
                    tap()
                    onAsk(prompt)
                    prompt = ""
                }) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Ask")
                    }
                }
            }
        }
    }
}

@Composable
fun AssistantChatRow(
    chat: AssistantChatSession,
    selected: Boolean,
    onSelect: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    val tap = LocalWoodTap.current
    val bg = if (selected) Color(0xFFDCEEDC) else Color(0xFFF6F6F6)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(8.dp))
            .clickable {
                tap()
                onSelect(chat.id)
            }
            .padding(8.dp)
    ) {
        Text(chat.title.ifBlank { "New chat" }, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        TextButton(onClick = {
            tap()
            onDelete(chat.id)
        }) {
            Text("Delete")
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    val bubbleColor = if (message.isUser) Color(0xFFDCEEDC) else MaterialTheme.colorScheme.surface
    val alignment = if (message.isUser) Alignment.End else Alignment.Start

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(if (message.isUser) 0.84f else 0.94f)
        ) {
            Text(message.text, modifier = Modifier.padding(12.dp))
        }
    }
}
