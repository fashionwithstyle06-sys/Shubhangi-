package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.db.NotificationEntity
import com.example.db.WatchlistEntity
import com.example.repository.AIAnalysisResult
import com.example.repository.NewsModel
import com.example.repository.StockModel
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AIChatUiState
import com.example.viewmodel.StockViewModel

// Premium Luxury Cyber Dark palette values
val CyberDark = Color(0xFF09090B)
val CyberGray = Color(0xFF141416)
val CyberCard = Color(0xFF1B1B1E)
val CyberBorder = Color(0xFF2C2C35)
val CyberNeonGreen = Color(0xFF00FF87)  // Electric Green
val CyberNeonRed = Color(0xFFFF3B30)    // High impact alerting Red
val CyberGold = Color(0xFFFFB300)       // Warm Amber alerts
val CyberMuted = Color(0xFF8E8E9F)
val CyberWhite = Color(0xFFF5F5FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: StockViewModel = viewModel()
                val userState by viewModel.activeUser.collectAsState(initial = null)

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CyberDark
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Main Core Navigator Routing Switch
                        MainAppContent(viewModel = viewModel)

                        // 1. REGULATORY SPLASH SCREEN DISCLAIMER ONBOARDING OVERLAY
                        val accepted = userState?.acceptedDisclaimer ?: false
                        if (!accepted && userState != null) {
                            DisclaimerOverlay(
                                onAccept = {
                                    viewModel.setDisclaimerAccepted(true)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: StockViewModel) {
    // Elegant high-performance state-based bottom navigation controller
    var currentTab by remember { mutableStateOf("dashboard") }

    val unreadBadgeCount by viewModel.unreadNotifCount.collectAsState(initial = 0)
    val selectedTicker by viewModel.selectedTicker.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CyberDark,
        bottomBar = {
            NavigationBar(
                containerColor = CyberCard,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .border(1.dp, CyberBorder, RoundedCornerShape(16.dp, 16.dp, 0.dp, 0.dp))
                    .clip(RoundedCornerShape(16.dp, 16.dp, 0.dp, 0.dp))
            ) {
                NavigationBarItem(
                    selected = currentTab == "dashboard" || currentTab == "detail",
                    onClick = { currentTab = "dashboard" },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Core Stocks") },
                    label = { Text("Dashboard") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberNeonGreen,
                        selectedTextColor = CyberNeonGreen,
                        unselectedIconColor = CyberMuted,
                        unselectedTextColor = CyberMuted,
                        indicatorColor = CyberDark
                    )
                )

                NavigationBarItem(
                    selected = currentTab == "ai_chat",
                    onClick = { currentTab = "ai_chat" },
                    icon = { Icon(Icons.Default.Info, contentDescription = "AI Expert") },
                    label = { Text("AI Assistant") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberNeonGreen,
                        selectedTextColor = CyberNeonGreen,
                        unselectedIconColor = CyberMuted,
                        unselectedTextColor = CyberMuted,
                        indicatorColor = CyberDark
                    )
                )

                NavigationBarItem(
                    selected = currentTab == "notifications",
                    onClick = { currentTab = "notifications" },
                    icon = {
                        BadgedBox(badge = {
                            if (unreadBadgeCount > 0) {
                                Badge(containerColor = CyberNeonRed) {
                                    Text(
                                        unreadBadgeCount.toString(),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CyberWhite
                                    )
                                }
                            }
                        }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Alert Records")
                        }
                    },
                    label = { Text("Alerts") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberNeonGreen,
                        selectedTextColor = CyberNeonGreen,
                        unselectedIconColor = CyberMuted,
                        unselectedTextColor = CyberMuted,
                        indicatorColor = CyberDark
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                "dashboard" -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToDetail = { ticker ->
                        viewModel.selectedTicker.value = ticker
                        currentTab = "detail"
                    },
                    onNavigateToChat = { currentTab = "ai_chat" },
                    onNavigateToNotif = { currentTab = "notifications" }
                )
                "detail" -> StockDetailScreen(
                    viewModel = viewModel,
                    ticker = selectedTicker,
                    onBack = { currentTab = "dashboard" }
                )
                "ai_chat" -> AIChatScreen(viewModel = viewModel)
                "notifications" -> NotificationsRoom(viewModel = viewModel)
            }
        }
    }
}

// ==========================================
// SCREEN 1 - DASHBOARD VIEW
// ==========================================
@Composable
fun DashboardScreen(
    viewModel: StockViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToNotif: () -> Unit
) {
    val liveStocks by viewModel.liveStocks.collectAsState()
    val watchlistItems by viewModel.watchlist.collectAsState()
    val unreadBadgeCount by viewModel.unreadNotifCount.collectAsState(initial = 0)
    val forceMarketsOpen by viewModel.forceMarketsOpen.collectAsState()
    
    val dateStatus = viewModel.getMarketStatusText()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "StockAI India",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = CyberWhite
                        )
                        Text(
                            text = dateStatus,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (viewModel.isMarketHours() || forceMarketsOpen) CyberNeonGreen else CyberMuted,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    // Notification Bell Badge Target
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(CyberCard, CircleShape)
                            .border(1.dp, CyberBorder, CircleShape)
                            .clickable { onNavigateToNotif() }
                            .testTag("notification_bell"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications bell",
                            tint = CyberWhite
                        )
                        if (unreadBadgeCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(CyberNeonRed, CircleShape)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Market Controls Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberCard),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Force Live India Market Feed",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = CyberWhite
                                )
                                Text(
                                    "Simulates NSE India 9:15 AM - 3:30 PM",
                                    fontSize = 11.sp,
                                    color = CyberMuted
                                )
                            }
                            Switch(
                                checked = forceMarketsOpen,
                                onCheckedChange = { viewModel.forceMarketsOpen.value = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CyberNeonGreen,
                                    checkedTrackColor = Color(0xFF1B5E20)
                                )
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Core Watchlist Items",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberMuted,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Watchlist Cards loop
            if (watchlistItems.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Empty",
                            tint = CyberMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Watchlist empty. Target some assets in detailed analysis.",
                            fontSize = 13.sp,
                            color = CyberMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(watchlistItems) { watchItem ->
                    val matchedStock = liveStocks.find { it.ticker == watchItem.ticker }
                    if (matchedStock != null) {
                        StockWatchlistItemCard(
                            stock = matchedStock,
                            watchItem = watchItem,
                            onClick = { onNavigateToDetail(watchItem.ticker) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        // Floating Action button for AI Chat
        FloatingActionButton(
            onClick = { onNavigateToChat() },
            containerColor = CyberNeonGreen,
            contentColor = CyberDark,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 76.dp, end = 20.dp)
                .size(56.dp)
                .testTag("floating_chat_button")
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Open AI Chat Assist",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun StockWatchlistItemCard(
    stock: StockModel,
    watchItem: WatchlistEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("watchlist_item_${stock.ticker}"),
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stock.ticker,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberWhite
                    )
                    Text(
                        text = stock.name,
                        fontSize = 12.sp,
                        color = CyberMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${stock.currentPrice}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberWhite
                    )
                    val isPositive = stock.pctChange >= 0
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isPositive) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isPositive) "Up" else "Down",
                            tint = if (isPositive) CyberNeonGreen else CyberNeonRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${if (isPositive) "+" else ""}${stock.pctChange}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPositive) CyberNeonGreen else CyberNeonRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = CyberBorder, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Sentiment score indicator bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "AI Sentiment Matrix Index",
                        fontSize = 11.sp,
                        color = CyberMuted,
                        fontWeight = FontWeight.Medium
                    )
                    val label = when {
                        stock.sentiment >= 75 -> "Strong Bullish 🔥"
                        stock.sentiment <= 45 -> "Bearish Volatility 📉"
                        else -> "Sideways Neutral ⚖️"
                    }
                    Text(
                        label,
                        fontSize = 12.sp,
                        color = if (stock.sentiment >= 75) CyberNeonGreen else if (stock.sentiment <= 45) CyberNeonRed else CyberGold,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                // Micro progress percentage
                Text(
                    "${stock.sentiment}% Score",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (stock.sentiment >= 75) CyberNeonGreen else if (stock.sentiment <= 45) CyberNeonRed else CyberGold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            // Progress Track
            val progressWidth = stock.sentiment / 100f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Color(0xFF25252D), RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressWidth)
                        .height(6.dp)
                        .background(
                            color = if (stock.sentiment >= 75) CyberNeonGreen else if (stock.sentiment <= 45) CyberNeonRed else CyberGold,
                            shape = RoundedCornerShape(3.dp)
                        )
                )
            }
        }
    }
}


// ==========================================
// SCREEN 2 - AI CHAT ASSISTANT
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AIChatScreen(viewModel: StockViewModel) {
    val chatState by viewModel.aiChatState.collectAsState()
    val pastConversations by viewModel.pastConversations.collectAsState()
    val selectedTicker by viewModel.selectedTicker.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberDark)
            .padding(16.dp)
    ) {
        // App header banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "AI Smart Researcher",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = CyberWhite
                )
                Text(
                    "Powered by cloud-side LLM metrics",
                    fontSize = 11.sp,
                    color = CyberMuted
                )
            }
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "AI",
                tint = CyberNeonGreen
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recommendations prompt list
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .background(CyberCard, RoundedCornerShape(20.dp))
                    .border(1.dp, CyberBorder, RoundedCornerShape(20.dp))
                    .clickable {
                        searchQuery = "Should I buy RELIANCE.NS today?"
                        viewModel.selectedTicker.value = "RELIANCE.NS"
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Buy Reliance today?", fontSize = 11.sp, color = CyberWhite)
            }
            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .background(CyberCard, RoundedCornerShape(20.dp))
                    .border(1.dp, CyberBorder, RoundedCornerShape(20.dp))
                    .clickable {
                        searchQuery = "Describe INFY.NS news breakouts status"
                        viewModel.selectedTicker.value = "INFY.NS"
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Infosys News Breakout", fontSize = 11.sp, color = CyberWhite)
            }
        }

        // Active State Body
        Box(modifier = Modifier.weight(1f)) {
            when (val state = chatState) {
                is AIChatUiState.Idle -> {
                    // Display historic reports archives or instructions
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                "Quantitative reports history",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CyberMuted,
                                letterSpacing = 1.sp
                            )
                        }
                        if (pastConversations.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 44.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No analytical archives found. Prompt StockAI above to initiate research forecasts.",
                                        color = CyberMuted,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            items(pastConversations) { convo ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = CyberCard),
                                    border = BorderStroke(1.dp, CyberBorder)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            "QUERY: ${convo.query}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = CyberNeonGreen
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            convo.aiResponse,
                                            fontSize = 13.sp,
                                            color = CyberWhite,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                is AIChatUiState.Loading -> {
                    // Loading Skeleton state
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = CyberNeonGreen)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Dissecting Indian stock order books & news indexes...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = CyberMuted,
                            textAlign = TextAlign.Center
                        )
                        // Simple animated bar skeleton representations
                        Spacer(modifier = Modifier.height(24.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(CyberCard, RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(16.dp)
                                .background(CyberCard, RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(16.dp)
                                .background(CyberCard, RoundedCornerShape(4.dp))
                        )
                    }
                }
                is AIChatUiState.Success -> {
                    // Display high fidelity report JSON Card
                    AIChatReportDetails(
                        analysis = state.result,
                        ticker = selectedTicker,
                        onClear = { viewModel.clearAIChatState() }
                    )
                }
                is AIChatUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            tint = CyberNeonRed,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "API Unavailable",
                            fontWeight = FontWeight.Bold,
                            color = CyberWhite,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                        Text(
                            text = state.error,
                            color = CyberMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Button(
                            onClick = { viewModel.clearAIChatState() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCard),
                            modifier = Modifier.padding(top = 20.dp)
                        ) {
                            Text("Retry", color = CyberWhite)
                        }
                    }
                }
            }
        }

        Divider(color = CyberBorder, thickness = 1.dp)

        // Custom search bar input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_search_input"),
                placeholder = { Text("Search e.g. Buy Reliance industries?", fontSize = 13.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CyberWhite,
                    unfocusedTextColor = CyberWhite,
                    focusedContainerColor = CyberCard,
                    unfocusedContainerColor = CyberCard,
                    focusedBorderColor = CyberNeonGreen,
                    unfocusedBorderColor = CyberBorder
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (searchQuery.isNotBlank()) {
                            viewModel.runStockAIResearch(selectedTicker, searchQuery)
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                    }
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (searchQuery.isNotBlank()) {
                        viewModel.runStockAIResearch(selectedTicker, searchQuery)
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                },
                modifier = Modifier
                    .size(50.dp)
                    .background(CyberNeonGreen, RoundedCornerShape(12.dp))
                    .testTag("ai_search_submit"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = CyberDark)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Submit Analysis Query",
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // persistent banner
        Text(
            text = "Regulatory Disclosure: StockAI does not operate direct buy execution channels.",
            fontSize = 9.sp,
            color = CyberMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
    }
}

@Composable
fun AIChatReportDetails(
    analysis: AIAnalysisResult,
    ticker: String,
    onClear: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_response_report"),
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REPORTS FOR $ticker",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = CyberNeonGreen,
                    letterSpacing = 1.sp
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close report details",
                    tint = CyberMuted,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onClear() }
                )
            }

            // Sentiment Score circle gauge matching the guidelines
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberDark, RoundedCornerShape(12.dp))
                    .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Gauge representation
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .border(
                            4.dp,
                            if (analysis.trendDirection == "bullish") CyberNeonGreen else if (analysis.trendDirection == "bearish") CyberNeonRed else CyberGold,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${analysis.sentimentScore}",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = if (analysis.trendDirection == "bullish") CyberNeonGreen else if (analysis.trendDirection == "bearish") CyberNeonRed else CyberGold
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        "ANALYSIS TREND SENTIMENT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberMuted
                    )
                    Text(
                        text = analysis.trendDirection.uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = if (analysis.trendDirection == "bullish") CyberNeonGreen else if (analysis.trendDirection == "bearish") CyberNeonRed else CyberGold
                    )
                }
            }

            // Key Factors Bullet List layout
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "KEY FACTORS ANALYZED",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CyberMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            analysis.keyFactors.forEach { factor ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        "• ",
                        color = CyberNeonGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = factor,
                        fontSize = 13.sp,
                        color = CyberWhite,
                        lineHeight = 18.sp
                    )
                }
            }

            // Reasoning paragraphs
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "QUANT RESEARCH REASONING",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CyberMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = analysis.reasoning,
                fontSize = 13.sp,
                color = Color(0xFFDCDCE5),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.weight(1f))
            Divider(color = CyberBorder, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Disclaimer bottom block in small grey font
            Text(
                text = analysis.disclaimer,
                fontSize = 10.sp,
                color = CyberMuted,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


// ==========================================
// SCREEN 3 - STOCK DETAIL OUTLOOK
// ==========================================
@Composable
fun StockDetailScreen(
    viewModel: StockViewModel,
    ticker: String,
    onBack: () -> Unit
) {
    val liveStocks by viewModel.liveStocks.collectAsState()
    val watchlistItems by viewModel.watchlist.collectAsState()
    
    val matchedStock = liveStocks.find { it.ticker == ticker }
        ?: StockModel(ticker, "Simulated Commodity Asset", 1200.0, 0.0, 100000, 50, 1200.0)

    val newsList = viewModel.getNewsForSelectedTicker(ticker)
    val historyClosings = viewModel.getHistoryForTicker(ticker)

    // Current watchlist configuration for this specific ticker
    val watchEntity = watchlistItems.find { it.ticker == ticker }
    val isAlertEnabled = watchEntity?.alertEnabled ?: true
    val currentPriceTargetStr = watchEntity?.priceTarget?.toString() ?: "2600.00"

    var targetInputState by remember(currentPriceTargetStr) { mutableStateOf(currentPriceTargetStr) }
    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberDark)
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 56.dp)
    ) {
        // Back Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = CyberWhite,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onBack() }
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = matchedStock.ticker,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberWhite
                    )
                    Text(
                        text = matchedStock.name,
                        fontSize = 12.sp,
                        color = CyberMuted
                    )
                }
            }
        }

        // Price quotes block
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberCard, RoundedCornerShape(12.dp))
                    .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("CURRENT QUOTATION SPOT", fontSize = 11.sp, color = CyberMuted)
                    Text(
                        "₹${matchedStock.currentPrice}",
                        fontSize = 26.sp,
                        color = CyberWhite,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                val isPositive = matchedStock.pctChange >= 0
                Row(
                    modifier = Modifier
                        .background(
                            if (isPositive) Color(0xFF1B5E20) else Color(0xFF7F1D1D),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${if (isPositive) "+" else ""}${matchedStock.pctChange}%",
                        color = if (isPositive) CyberNeonGreen else Color.Red,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Custom canvas line chart drawn from history aggregated values
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CyberCard),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "30-DAY PRICE MOMENTUM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberMuted,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (historyClosings.isNotEmpty()) {
                        VisualPerformanceLineChart(historyList = historyClosings)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("30 Days Ago", fontSize = 10.sp, color = CyberMuted)
                        Text("Live Price", fontSize = 10.sp, color = CyberNeonGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Controls action block (saving price targets)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CyberCard),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Real-Time FCM Push Alerts", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CyberWhite)
                            Text("Notifications are fired immediately when breakouts match", fontSize = 11.sp, color = CyberMuted)
                        }

                        // Toggle alerts
                        Switch(
                            checked = isAlertEnabled,
                            onCheckedChange = { isChecked ->
                                if (watchEntity != null) {
                                    viewModel.toggleWatchlistAlert(watchEntity.id, isChecked)
                                } else {
                                    // If not in watchlist, add it
                                    viewModel.addToWatchlist(ticker, 2600.00)
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = CyberBorder, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Price Target Alignment form input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = targetInputState,
                            onValueChange = { targetInputState = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("set_price_target_input"),
                            label = { Text("Aligned Target Price (₹)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = CyberWhite,
                                unfocusedTextColor = CyberWhite,
                                focusedContainerColor = CyberDark,
                                unfocusedContainerColor = CyberDark,
                                focusedBorderColor = CyberNeonGreen,
                                unfocusedBorderColor = CyberBorder
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                }
                            )
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = {
                                val targetVal = targetInputState.toDoubleOrNull() ?: 2600.0
                                if (watchEntity != null) {
                                    viewModel.updateWatchlistPriceTarget(watchEntity.id, targetVal)
                                } else {
                                    viewModel.addToWatchlist(ticker, targetVal)
                                }
                                focusManager.clearFocus()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberNeonGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("set_price_target_submit")
                        ) {
                            Text("ALIGN", color = CyberDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // News headlines
        item {
            Text(
                "GOOGLE FINANCE BREAKOUT FEED",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CyberMuted,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        items(newsList) { news ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCard),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(news.source, fontSize = 10.sp, color = CyberNeonGreen, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .background(
                                    if (news.sentiment == "Bullish") Color(0xFF1B5E20) else Color(0xFF7F1D1D),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                news.sentiment,
                                fontSize = 9.sp,
                                color = if (news.sentiment == "Bullish") CyberNeonGreen else Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        news.headline,
                        fontSize = 13.sp,
                        color = CyberWhite,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(news.timestamp, fontSize = 10.sp, color = CyberMuted)
                }
            }
        }
    }
}

@Composable
fun VisualPerformanceLineChart(historyList: List<Double>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val minVal = (historyList.minOrNull() ?: 100.0) * 0.99
        val maxVal = (historyList.maxOrNull() ?: 1000.0) * 1.01
        val delta = maxVal - minVal

        val pointsCount = historyList.size
        val widthStep = size.width / (pointsCount - 1).coerceAtLeast(1)

        val path = Path()
        historyList.forEachIndexed { index, price ->
            val x = index * widthStep
            val normalizedY = ((price - minVal) / delta).toFloat()
            // Canvas coordinate inverted: 0 at top, size.height at bottom
            val y = size.height - (normalizedY * size.height)

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        // Draw line performance curve
        drawPath(
            path = path,
            color = CyberNeonGreen,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}


// ==========================================
// SCREEN 4 - NOTIFICATIONS CENTER
// ==========================================
@Composable
fun NotificationsRoom(viewModel: StockViewModel) {
    val notificationArchive by viewModel.notifications.collectAsState()

    var activeFilter by remember { mutableStateOf("all") } // all, instant_alert, weekly_digest

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberDark)
            .padding(16.dp)
    ) {
        // Log title
        Text(
            "Push Alerts Archive",
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = CyberWhite
        )
        Text(
            "Tap alerts to mark them as read",
            fontSize = 11.sp,
            color = CyberMuted,
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Filter chips row matching the requirements
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("all" to "ALL", "instant_alert" to "INSTANT", "weekly_digest" to "WEEKLY").forEach { (type, label) ->
                val selected = activeFilter == type
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Color(0xFF1B5E20) else CyberCard,
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            1.dp,
                            if (selected) CyberNeonGreen else CyberBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { activeFilter = type }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) CyberNeonGreen else CyberMuted
                    )
                }
            }
        }

        // Alerts List Loop
        val filteredList = notificationArchive.filter {
            activeFilter == "all" || it.type == activeFilter
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Archive empty. Start active live simulation feed to compile notifications.",
                            color = CyberMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(filteredList) { alert ->
                    NotificationListItemCard(
                        notif = alert,
                        onMarkRead = { viewModel.markNotificationRead(alert.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationListItemCard(
    notif: NotificationEntity,
    onMarkRead: () -> Unit
) {
    val isUnread = notif.readAt == 0L
    val borderCol = if (isUnread) CyberNeonGreen else CyberBorder

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onMarkRead() },
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notif.type.replace("_", " ").uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = if (notif.type == "instant_alert") CyberNeonRed else CyberGold
                )

                if (isUnread) {
                    Box(
                        modifier = Modifier
                            .background(CyberNeonGreen, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("NEW", fontSize = 8.sp, color = CyberDark, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                notif.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = CyberWhite
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                notif.body,
                fontSize = 12.sp,
                color = Color(0xFFDCDCE5),
                lineHeight = 18.sp
            )
        }
    }
}


// ==========================================
// ONBOARDING SPLASH RISK DISCLAIMER OVERLAY
// ==========================================
@Composable
fun DisclaimerOverlay(onAccept: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE609090B)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.85f),
            colors = CardDefaults.cardColors(containerColor = CyberCard),
            border = BorderStroke(2.dp, CyberBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = "⚠️ REGULATORY & RISK NOTICE",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = CyberNeonRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(CyberDark, RoundedCornerShape(8.dp))
                        .border(1.dp, CyberBorder, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            Text(
                                "Please read this regulatory declaration carefully before navigating or using the StockAI platform.\n\n" +
                                        "1. NO FINANCIAL ADVICE\n" +
                                        "StockAI Assistant provides experimental natural language reports, news indexes, and mathematical sentiment values. None of these insights constitute a licensed trading advise or recommendation to purchase assets.\n\n" +
                                        "2. CAPITAL AT RISK\n" +
                                        "Exchange trading is extremely dangerous. Leveraged placements may exhaust all active margins rapidly. StockAI aggregates external market feeds and carries zero responsibility for live execution losses.\n\n" +
                                        "3. SEBI INDIA REGULATIONS\n" +
                                        "This software system is NOT registered under the Securities and Exchange Board of India (SEBI) rules and policies. Always consult registered financial planners before allocating investment capitals.\n\n" +
                                        "4. NO DECENTRALIZED BROKERAGE\n" +
                                        "The application operates strictly client-side to simulate notification alerts and evaluate historical assets. No real bank integrations are supplied.",
                                fontSize = 12.sp,
                                color = Color(0xFFDCDCE5),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onAccept() },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberNeonGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("accept_disclaimer_button")
                ) {
                    Text(
                        "I AGREE & ACCEPT RISKS",
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberDark,
                        fontSize = 14.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}
