package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.AddChannelDialog
import com.example.ui.components.ChatGptAnalystDialog
import com.example.ui.components.CustomPromptFab
import com.example.ui.components.CustomPromptsDialog
import com.example.ui.components.VideoDetailBottomSheet
import com.example.ui.screens.ChannelsScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RedPrimary
import com.example.ui.theme.YtDigestTheme

enum class AppTab(val title: String) {
    FEED("الفيد الرئيسية"),
    CHANNELS("القنوات"),
    SETTINGS("الإعدادات")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YtDigestApp(viewModel: YtDigestViewModel = viewModel()) {
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    YtDigestTheme(darkTheme = isDarkMode) {
        var currentTab by remember { mutableStateOf(AppTab.FEED) }

        val videoFeed by viewModel.filteredVideoFeed.collectAsStateWithLifecycle()
        val channels by viewModel.channels.collectAsStateWithLifecycle()
        val customPrompts by viewModel.customPrompts.collectAsStateWithLifecycle()
        val latestVideosMap by viewModel.latestVideosMap.collectAsStateWithLifecycle()

        val selectedChannelFilter by viewModel.selectedChannelFilter.collectAsStateWithLifecycle()
        val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
        val selectedVideo by viewModel.selectedVideo.collectAsStateWithLifecycle()

        val showAddChannelDialog by viewModel.showAddChannelDialog.collectAsStateWithLifecycle()
        val showCustomPromptsDialog by viewModel.showCustomPromptsDialog.collectAsStateWithLifecycle()
        val showChatGptDialog by viewModel.showChatGptDialog.collectAsStateWithLifecycle()

        val isGeneratingSummary by viewModel.isGeneratingSummary.collectAsStateWithLifecycle()
        val isExecutingPrompt by viewModel.isExecutingPrompt.collectAsStateWithLifecycle()
        val promptExecutionResult by viewModel.promptExecutionResult.collectAsStateWithLifecycle()
        val activeExecutingPromptTitle by viewModel.activeExecutingPromptTitle.collectAsStateWithLifecycle()

        val customApiKey by viewModel.customApiKey.collectAsStateWithLifecycle()
        val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

        val snackbarHostState = remember { SnackbarHostState() }
        val context = LocalContext.current

        LaunchedEffect(snackbarMessage) {
            snackbarMessage?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.clearSnackbar()
            }
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RedPrimary,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "YT Digest",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = GoldAccent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "AI",
                                    color = GoldAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        androidx.compose.material3.IconButton(
                            onClick = { viewModel.showChatGptDialog(true) },
                            modifier = Modifier.testTag("chatgpt_analyst_btn")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF10A37F), // ChatGPT Emerald Green
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = "ChatGPT Football Analyst",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        NavigationBarItem(
                            selected = currentTab == AppTab.FEED,
                            onClick = { currentTab = AppTab.FEED },
                            label = { Text("الفيد") },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == AppTab.FEED) Icons.Filled.DynamicFeed else Icons.Outlined.DynamicFeed,
                                    contentDescription = "Feed"
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_feed")
                        )

                        NavigationBarItem(
                            selected = currentTab == AppTab.CHANNELS,
                            onClick = { currentTab = AppTab.CHANNELS },
                            label = { Text("القنوات") },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == AppTab.CHANNELS) Icons.Filled.Subscriptions else Icons.Outlined.Subscriptions,
                                    contentDescription = "Channels"
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_channels")
                        )

                        NavigationBarItem(
                            selected = currentTab == AppTab.SETTINGS,
                            onClick = { currentTab = AppTab.SETTINGS },
                            label = { Text("الإعدادات") },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == AppTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                    contentDescription = "Settings"
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_settings")
                        )
                    }
            },
            floatingActionButton = {
                if (currentTab == AppTab.FEED) {
                    CustomPromptFab(
                        onClick = { viewModel.showCustomPromptsDialog(true) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "TabTransition"
                ) { tab ->
                    when (tab) {
                        AppTab.FEED -> FeedScreen(
                            videos = videoFeed,
                            channels = channels,
                            selectedChannelFilter = selectedChannelFilter,
                            searchQuery = searchQuery,
                            isLoading = isGeneratingSummary,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onChannelFilterSelect = viewModel::selectChannelFilter,
                            onVideoClick = viewModel::selectVideo,
                            onRunPromptClick = { video ->
                                viewModel.selectVideo(video)
                                viewModel.showCustomPromptsDialog(true)
                            }
                        )

                        AppTab.CHANNELS -> ChannelsScreen(
                            channels = channels,
                            latestVideosMap = latestVideosMap,
                            onAddChannelClick = { viewModel.showAddChannelDialog(true) },
                            onUnsubscribeClick = { channel ->
                                viewModel.unsubscribeChannel(channel.channelId, channel.title)
                            },
                            onVideoClick = viewModel::selectVideo
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            customApiKey = customApiKey,
                            isDarkMode = isDarkMode,
                            onApiKeyChange = viewModel::updateApiKey,
                            onToggleDarkMode = viewModel::toggleDarkMode
                        )
                    }
                }
            }

            // Dialogs
            if (showAddChannelDialog) {
                val context = androidx.compose.ui.platform.LocalContext.current
                AddChannelDialog(
                    onAddChannel = { input -> viewModel.addChannel(input, context) },
                    onDismiss = { viewModel.showAddChannelDialog(false) }
                )
            }

            if (showCustomPromptsDialog) {
                CustomPromptsDialog(
                    prompts = customPrompts,
                    selectedVideo = selectedVideo,
                    isExecuting = isExecutingPrompt,
                    executionResult = promptExecutionResult,
                    activePromptTitle = activeExecutingPromptTitle,
                    onExecutePrompt = { prompt -> viewModel.executeCustomPrompt(prompt) },
                    onAddPrompt = viewModel::addNewCustomPrompt,
                    onDeletePrompt = viewModel::deleteCustomPrompt,
                    onClearResult = viewModel::clearPromptResult,
                    onDismiss = { viewModel.showCustomPromptsDialog(false) }
                )
            }

            if (showChatGptDialog) {
                ChatGptAnalystDialog(
                    isExecuting = isExecutingPrompt,
                    executionResult = promptExecutionResult,
                    onRunPrompt = { promptText -> viewModel.executeStandalonePrompt(promptText) },
                    onClearResult = viewModel::clearPromptResult,
                    onDismiss = { viewModel.showChatGptDialog(false) }
                )
            }

            selectedVideo?.let { video ->
                VideoDetailBottomSheet(
                    video = video,
                    onRunPromptClick = {
                        viewModel.showCustomPromptsDialog(true)
                    },
                    onDismiss = { viewModel.selectVideo(null) }
                )
            }
        }
    }
}
