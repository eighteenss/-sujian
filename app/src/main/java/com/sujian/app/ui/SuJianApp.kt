package com.sujian.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sujian.app.data.SentenceEntry
import com.sujian.app.data.UserProfile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SuJianApp(viewModel: SuJianViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val editorState = uiState.editor
    var currentPage by remember { mutableStateOf(MainPage.Home) }

    if (editorState != null) {
        PublishScreen(
            state = editorState,
            tagOptions = uiState.tagOptions,
            sourceOptions = uiState.sourceOptions,
            onChange = viewModel::updateEditor,
            onBack = viewModel::dismissEditor,
            onSaveDraft = viewModel::dismissEditor,
            onPublish = viewModel::saveEditor
        )
    } else {
        SuJianScreen(
            currentPage = currentPage,
            uiState = uiState,
            onQueryChange = viewModel::setQuery,
            onSearchScopeChange = viewModel::setSearchScope,
            onToggleFavorites = viewModel::toggleFavoritesOnly,
            onCreate = viewModel::startCreate,
            onNavigate = { page -> currentPage = page },
            onEdit = viewModel::startEdit,
            onToggleFavorite = viewModel::toggleFavorite,
            onDelete = viewModel::delete,
            onBackup = viewModel::createBackup,
            onBackupPathChange = viewModel::setBackupPath,
            onProfileSave = viewModel::setProfile,
            onClearBackupStatus = viewModel::clearBackupStatus
        )
    }
}

private enum class MainPage {
    Home,
    Mine,
    Drafts,
    Settings,
    AccountSettings,
    Backup,
    BackupPath
}

@Composable
private fun SuJianScreen(
    currentPage: MainPage,
    uiState: SuJianUiState,
    onQueryChange: (String) -> Unit,
    onSearchScopeChange: (SearchScope) -> Unit,
    onToggleFavorites: () -> Unit,
    onCreate: () -> Unit,
    onNavigate: (MainPage) -> Unit,
    onEdit: (SentenceEntry) -> Unit,
    onToggleFavorite: (SentenceEntry) -> Unit,
    onDelete: (SentenceEntry) -> Unit,
    onBackup: (List<SentenceEntry>) -> Unit,
    onBackupPathChange: (String) -> Unit,
    onProfileSave: (UserProfile) -> Unit,
    onClearBackupStatus: () -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = currentPage == MainPage.Home,
                    onClick = { onNavigate(MainPage.Home) },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("首页") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onCreate,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("＋") }
                )
                NavigationBarItem(
                    selected = currentPage in listOf(MainPage.Mine, MainPage.Drafts, MainPage.Settings, MainPage.AccountSettings, MainPage.Backup, MainPage.BackupPath),
                    onClick = { onNavigate(MainPage.Mine) },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("我的") }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when (currentPage) {
            MainPage.Home -> HomeScreen(
                uiState = uiState,
                modifier = Modifier.padding(padding),
                onQueryChange = onQueryChange,
                onSearchScopeChange = onSearchScopeChange,
                onToggleFavorites = onToggleFavorites,
                onEdit = onEdit,
                onToggleFavorite = onToggleFavorite,
                onDelete = onDelete
            )
            MainPage.Mine -> MineScreen(
                entries = uiState.allEntries,
                profile = uiState.profile,
                modifier = Modifier.padding(padding),
                onDraftsClick = { onNavigate(MainPage.Drafts) },
                onSettingsClick = { onNavigate(MainPage.Settings) }
            )
            MainPage.Drafts -> PlaceholderScreen(
                title = "草稿箱",
                subtitle = "这里会承接未发布句子的草稿列表、恢复编辑和删除能力。",
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Mine) }
            )
            MainPage.Settings -> SettingsScreen(
                modifier = Modifier.padding(padding),
                backupPath = uiState.backupPath,
                onBack = { onNavigate(MainPage.Mine) },
                onAccountClick = { onNavigate(MainPage.AccountSettings) },
                onBackupClick = { onNavigate(MainPage.Backup) },
                onBackupPathClick = { onNavigate(MainPage.BackupPath) }
            )
            MainPage.AccountSettings -> AccountSettingsScreen(
                modifier = Modifier.padding(padding),
                profile = uiState.profile,
                onBack = { onNavigate(MainPage.Settings) },
                onSave = onProfileSave
            )
            MainPage.Backup -> BackupScreen(
                modifier = Modifier.padding(padding),
                entries = uiState.allEntries,
                tagOptions = uiState.tagOptions,
                sourceOptions = uiState.sourceOptions,
                backupStatus = uiState.backupStatus,
                onBack = { onNavigate(MainPage.Settings) },
                onBackup = onBackup,
                onClearBackupStatus = onClearBackupStatus
            )
            MainPage.BackupPath -> BackupPathScreen(
                modifier = Modifier.padding(padding),
                backupPath = uiState.backupPath,
                onBack = { onNavigate(MainPage.Settings) },
                onSave = onBackupPathChange
            )
        }
    }
}

@Composable
private fun HomeScreen(
    uiState: SuJianUiState,
    modifier: Modifier = Modifier,
    onQueryChange: (String) -> Unit,
    onSearchScopeChange: (SearchScope) -> Unit,
    onToggleFavorites: () -> Unit,
    onEdit: (SentenceEntry) -> Unit,
    onToggleFavorite: (SentenceEntry) -> Unit,
    onDelete: (SentenceEntry) -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "素笺", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "${uiState.allEntries.size} 条本地句子，${uiState.allEntries.count { it.isFavorite }} 条收藏",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            FavoriteCarousel(entries = uiState.allEntries.filter { it.isFavorite }.take(6))
        }

        item {
            TagStatisticsSection(entries = uiState.allEntries)
        }

        item {
            SourceStatisticsSection(entries = uiState.allEntries)
        }

        item {
            SearchAndFilters(
                query = uiState.query,
                searchScope = uiState.searchScope,
                resultCount = uiState.entries.size,
                favoritesOnly = uiState.favoritesOnly,
                onQueryChange = onQueryChange,
                onSearchScopeChange = onSearchScopeChange,
                onToggleFavorites = onToggleFavorites
            )
        }

        if (uiState.entries.isEmpty()) {
            item {
                EmptyState(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    hasQuery = uiState.query.isNotBlank() || uiState.favoritesOnly
                )
            }
        } else {
            items(uiState.entries, key = { it.id }) { entry ->
                SentenceCard(
                    entry = entry,
                    onEdit = { onEdit(entry) },
                    onToggleFavorite = { onToggleFavorite(entry) },
                    onDelete = { onDelete(entry) }
                )
            }
        }
    }
}

@Composable
private fun FavoriteCarousel(entries: List<SentenceEntry>) {
    SectionCard(title = "收藏句子卡片") {
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "收藏句子后，会在这里轮播展示",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(entries, key = { it.id }) { entry ->
                    Card(
                        modifier = Modifier.width(260.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("收藏", style = MaterialTheme.typography.labelMedium)
                            }
                            Text(
                                text = entry.body,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatDate(entry.createdAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagStatisticsSection(entries: List<SentenceEntry>) {
    val total = entries.size
    val tagged = entries.count { splitTags(it.tags).isNotEmpty() }
    val untagged = total - tagged
    val categoryCounts = entries
        .flatMap { parseTags(it.tags, it.tagCategories) }
        .groupingBy { it.category }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }

    SectionCard(title = "句子标签统计", leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) }) {
        Text(
            text = "共统计 $total 个句子｜已打标签 $tagged 个｜未打标签 $untagged 个",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SummaryBanner(total = total, primaryLabel = "已打标签", primary = tagged, secondaryLabel = "未打标签", secondary = untagged)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val cards = (categoryCounts + if (untagged > 0) listOf("未打标签" to untagged) else emptyList()).ifEmpty {
                listOf("暂无标签" to 0)
            }
            cards.take(6).forEachIndexed { index, item ->
                StatisticMiniCard(
                    title = item.first,
                    value = item.second,
                    percent = if (total == 0) 0 else (item.second * 100f / total).roundToInt(),
                    color = statColors[index % statColors.size]
                )
            }
        }
        OutlinedButton(onClick = {}, enabled = false, shape = RoundedCornerShape(8.dp)) {
            Text("刷新统计")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SourceStatisticsSection(entries: List<SentenceEntry>) {
    val total = entries.size
    val totalWords = entries.sumOf { it.body.length }
    val sourceCounts = entries
        .groupingBy { entry -> entry.sourceCategory.ifBlank { if (entry.source.isBlank()) "未标来源" else "未分类" } }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }
    val chartItems = sourceCounts.ifEmpty { listOf("暂无来源" to 0) }.take(5)

    SectionCard(title = "句子来源统计", leadingIcon = { Icon(Icons.Default.LibraryBooks, contentDescription = null) }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DonutChart(
                items = chartItems.mapIndexed { index, item ->
                    ChartSlice(item.first, item.second, statColors[index % statColors.size])
                },
                modifier = Modifier.size(132.dp)
            )
            HeatmapPlaceholder(
                entries = entries,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = "最近三个月新建句子分布｜共检测到 $total 条记录",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider()
        Text(
            text = "共统计 $total 个句子卡片，字数一共 $totalWords 个",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            chartItems.forEachIndexed { index, item ->
                StatisticMiniCard(
                    title = item.first,
                    value = item.second,
                    percent = if (total == 0) 0 else (item.second * 100f / total).roundToInt(),
                    color = statColors[index % statColors.size]
                )
            }
        }
    }
}

@Composable
private fun MineScreen(
    entries: List<SentenceEntry>,
    profile: UserProfile,
    modifier: Modifier = Modifier,
    onDraftsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val favoriteCount = entries.count { it.isFavorite }
    val untaggedCount = entries.count { splitTags(it.tags).isEmpty() }
    val yearProgress = currentYearProgress()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(42.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    ProfileAvatar(profile.avatarUri, modifier = Modifier.fillMaxSize())
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(profile.username, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        profile.tagline,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("2026 已过 ${yearProgress.percent}%｜余 ${yearProgress.remainingDays} 天")
                    LinearProgressIndicator(
                        progress = { yearProgress.percent / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        item {
            SectionCard(title = "功能") {
                MenuRow(Icons.Default.Palette, "自定义主题", "预留主题编辑入口")
                MenuRow(Icons.Default.BookmarkBorder, "模板", "预留句子模板管理入口")
                MenuRow(Icons.Default.Shuffle, "随机回忆", "预留随机抽取旧句子入口")
                MenuRow(Icons.Default.Inbox, "草稿箱", "未发布句子会在这里继续编辑", onClick = onDraftsClick)
                MenuRow(Icons.Default.Settings, "设置", "备份、路径和应用偏好入口", onClick = onSettingsClick)
            }
        }

        item {
            SectionCard(title = "句子") {
                QuickEntryGrid(
                    entries = listOf(
                        "全部句子" to entries.size,
                        "喜欢句子" to favoriteCount,
                        "无标签句子" to untaggedCount,
                        "标签管理" to entries.flatMap { parseTags(it.tags, it.tagCategories) }.distinctBy { it.name }.size,
                        "来源管理" to entries.mapNotNull { it.source.takeIf(String::isNotBlank) }.distinct().size
                    )
                )
            }
        }

        item {
            SectionCard(title = "关于") {
                MenuRow(Icons.Default.Info, "关于素笺", "v1.0（2026-05-08）")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    modifier: Modifier = Modifier,
    backupPath: String,
    onBack: () -> Unit,
    onAccountClick: () -> Unit,
    onBackupClick: () -> Unit,
    onBackupPathClick: () -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text("设置") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionCard(title = "基础设置") {
                    MenuRow(Icons.Default.Person, "账号设置", "头像、用户名和个性标签", onClick = onAccountClick)
                }
            }
            item {
                SectionCard(title = "数据") {
                    MenuRow(Icons.Default.LibraryBooks, "数据备份", "按月份和属性筛选后保存 zip", onClick = onBackupClick)
                    MenuRow(Icons.Default.Settings, "备份路径设置", backupPath, onClick = onBackupPathClick)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountSettingsScreen(
    modifier: Modifier = Modifier,
    profile: UserProfile,
    onBack: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    val context = LocalContext.current
    var avatarUri by remember(profile) { mutableStateOf(profile.avatarUri) }
    var username by remember(profile) { mutableStateOf(profile.username) }
    var tagline by remember(profile) { mutableStateOf(profile.tagline) }
    var showAvatarPicker by remember { mutableStateOf(false) }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) avatarUri = copyAvatarFromUri(context, uri).orEmpty()
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) avatarUri = saveAvatarBitmap(context, bitmap).orEmpty()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text("账号设置") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionCard(title = "个人资料") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(42.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            ProfileAvatar(avatarUri, modifier = Modifier.fillMaxSize())
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(username.ifBlank { "十八" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                tagline.ifBlank { "留下一部分自己，剩下的继续向前" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = { showAvatarPicker = true }, shape = RoundedCornerShape(8.dp)) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("更换头像")
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "账号信息") {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("用户名") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = tagline,
                        onValueChange = { tagline = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("个性标签") },
                        minLines = 2,
                        shape = RoundedCornerShape(8.dp)
                    )
                    Button(
                        onClick = {
                            onSave(UserProfile(avatarUri = avatarUri, username = username, tagline = tagline))
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("保存")
                    }
                }
            }
        }
    }

    if (showAvatarPicker) {
        AlertDialog(
            onDismissRequest = { showAvatarPicker = false },
            title = { Text("设置头像") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            showAvatarPicker = false
                            galleryLauncher.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("从相册选取")
                    }
                    OutlinedButton(
                        onClick = {
                            showAvatarPicker = false
                            cameraLauncher.launch(null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("调用相机拍摄")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAvatarPicker = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun BackupScreen(
    modifier: Modifier = Modifier,
    entries: List<SentenceEntry>,
    tagOptions: List<TagItem>,
    sourceOptions: List<SourceItem>,
    backupStatus: BackupStatus?,
    onBack: () -> Unit,
    onBackup: (List<SentenceEntry>) -> Unit,
    onClearBackupStatus: () -> Unit
) {
    val groups = remember(entries) { entries.toBackupMonthGroups() }
    val monthKeys = remember(groups) { groups.map { it.key }.toSet() }
    var selectedMonths by remember { mutableStateOf<Set<String>>(emptySet()) }
    var expandedMonths by remember { mutableStateOf<Set<String>>(emptySet()) }
    var favoriteOnly by remember { mutableStateOf(false) }
    var selectedSources by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedTags by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(monthKeys) {
        if (selectedMonths.isEmpty()) selectedMonths = monthKeys
    }

    val filteredEntries = remember(entries, favoriteOnly, selectedSources, selectedTags) {
        entries.filter { entry ->
            val favoriteMatched = !favoriteOnly || entry.isFavorite
            val sourceMatched = selectedSources.isEmpty() || sourceKey(entry.source, entry.sourceCategory) in selectedSources
            val tagMatched = selectedTags.isEmpty() || parseTags(entry.tags, entry.tagCategories).any { tagKey(it) in selectedTags }
            favoriteMatched && sourceMatched && tagMatched
        }
    }
    val selectedEntries = remember(filteredEntries, selectedMonths) {
        filteredEntries.filter { monthKey(it.createdAt) in selectedMonths }
    }
    val selectedSizeMb = estimateBackupSizeMb(selectedEntries)
    val running = backupStatus == BackupStatus.Running

    Scaffold(
        modifier = modifier,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                        }
                    },
                    title = { Text("数据备份") },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
                Surface(color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("已选择句子卡片 ${selectedEntries.size} 条", style = MaterialTheme.typography.titleSmall)
                        Text("预计备份大小 ${"%.2f".format(selectedSizeMb)} MB", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background, shadowElevation = 4.dp) {
                Button(
                    onClick = { onBackup(selectedEntries) },
                    enabled = selectedEntries.isNotEmpty() && !running,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (running) "备份中..." else "确认备份")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionCard(title = "月份选择") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { selectedMonths = monthKeys }, shape = RoundedCornerShape(8.dp)) {
                            Text("一键全选所有月份")
                        }
                        OutlinedButton(onClick = { selectedMonths = emptySet() }, shape = RoundedCornerShape(8.dp)) {
                            Text("清空选择")
                        }
                    }
                    if (groups.isEmpty()) {
                        Text("还没有句子卡片可备份", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        groups.forEach { group ->
                            val monthFiltered = filteredEntries.filter { monthKey(it.createdAt) == group.key }
                            MonthBackupRow(
                                group = group,
                                previewEntries = monthFiltered,
                                selected = group.key in selectedMonths,
                                expanded = group.key in expandedMonths,
                                onToggleSelected = {
                                    selectedMonths = if (group.key in selectedMonths) selectedMonths - group.key else selectedMonths + group.key
                                },
                                onToggleExpanded = {
                                    expandedMonths = if (group.key in expandedMonths) expandedMonths - group.key else expandedMonths + group.key
                                }
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "二级筛选") {
                    FilterChip(
                        selected = favoriteOnly,
                        onClick = { favoriteOnly = !favoriteOnly },
                        label = { Text("只保存收藏") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (favoriteOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    Text("来源", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sourceOptions.forEach { source ->
                            val key = sourceKey(source.name, source.category)
                            FilterChip(
                                selected = key in selectedSources,
                                onClick = { selectedSources = if (key in selectedSources) selectedSources - key else selectedSources + key },
                                label = { Text("${source.category} · ${source.name}") }
                            )
                        }
                    }

                    Text("标签", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        tagOptions.forEach { tag ->
                            val key = tagKey(tag)
                            FilterChip(
                                selected = key in selectedTags,
                                onClick = { selectedTags = if (key in selectedTags) selectedTags - key else selectedTags + key },
                                label = { Text("${tag.category} · ${tag.name}") }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            favoriteOnly = false
                            selectedSources = emptySet()
                            selectedTags = emptySet()
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("清空筛选")
                    }
                }
            }
        }
    }

    when (backupStatus) {
        is BackupStatus.Success -> AlertDialog(
            onDismissRequest = onClearBackupStatus,
            title = { Text("备份完成") },
            text = { Text("压缩包已保存到：\n${backupStatus.path}") },
            confirmButton = {
                TextButton(onClick = onClearBackupStatus) {
                    Text("知道了")
                }
            }
        )
        is BackupStatus.Error -> AlertDialog(
            onDismissRequest = onClearBackupStatus,
            title = { Text("备份失败") },
            text = { Text(backupStatus.message) },
            confirmButton = {
                TextButton(onClick = onClearBackupStatus) {
                    Text("知道了")
                }
            }
        )
        BackupStatus.Running, null -> Unit
    }
}

@Composable
private fun MonthBackupRow(
    group: BackupMonthGroup,
    previewEntries: List<SentenceEntry>,
    selected: Boolean,
    expanded: Boolean,
    onToggleSelected: () -> Unit,
    onToggleExpanded: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = selected, onCheckedChange = { onToggleSelected() })
                Column(modifier = Modifier.weight(1f)) {
                    Text(group.label, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "共 ${group.entries.size} 条，当前筛选 ${previewEntries.size} 条",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleExpanded) {
                    Icon(Icons.Default.ExpandMore, contentDescription = if (expanded) "收起" else "展开")
                }
            }
            if (expanded) {
                if (previewEntries.isEmpty()) {
                    Text("当前筛选下无可备份句子", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    previewEntries.forEach { entry ->
                        Text(
                            text = entry.body,
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackupPathScreen(
    modifier: Modifier = Modifier,
    backupPath: String,
    onBack: () -> Unit,
    onSave: (String) -> Unit
) {
    var draft by remember(backupPath) { mutableStateOf(backupPath) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text("备份路径设置") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionCard(title = "当前保存路径") {
                Text(backupPath, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SectionCard(title = "自定义路径") {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("zip 压缩包保存目录") },
                    minLines = 2,
                    shape = RoundedCornerShape(8.dp)
                )
                Button(
                    onClick = { onSave(draft) },
                    enabled = draft.isNotBlank(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("保存路径")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaceholderScreen(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text(title) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(42.dp))
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    leadingIcon: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                leadingIcon?.invoke()
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            content()
        }
    }
}

@Composable
private fun SummaryBanner(
    total: Int,
    primaryLabel: String,
    primary: Int,
    secondaryLabel: String,
    secondary: Int
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "总计 $total 个｜$primaryLabel $primary 个｜$secondaryLabel $secondary 个",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun StatisticMiniCard(
    title: String,
    value: Int,
    percent: Int,
    color: Color
) {
    Card(
        modifier = Modifier.width(136.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.16f)) {
                Text("$percent%", modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp), color = color)
            }
        }
    }
}

private data class ChartSlice(val label: String, val value: Int, val color: Color)

@Composable
private fun DonutChart(items: List<ChartSlice>, modifier: Modifier = Modifier) {
    val total = items.sumOf { it.value }.coerceAtLeast(1)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            var startAngle = -90f
            items.forEach { item ->
                val sweep = item.value * 360f / total
                drawArc(
                    color = item.color,
                    startAngle = startAngle,
                    sweepAngle = if (item.value == 0) 360f else sweep,
                    useCenter = false,
                    size = Size(size.width, size.height),
                    style = Stroke(width = 26.dp.toPx(), cap = StrokeCap.Butt)
                )
                startAngle += sweep
            }
        }
        Text("来源", style = MaterialTheme.typography.labelLarge)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeatmapPlaceholder(entries: List<SentenceEntry>, modifier: Modifier = Modifier) {
    val activeDays = entries.map { it.createdAt / 86_400_000L }.toSet()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("新建句子热力图", style = MaterialTheme.typography.titleSmall)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(42) { index ->
                val isActive = activeDays.size > index % 14
                Box(
                    modifier = Modifier
                        .size(width = 10.dp, height = 18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f + (index % 3) * 0.15f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        )
                )
            }
        }
    }
}

@Composable
private fun MenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null
) {
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }

    if (onClick == null) {
        content()
    } else {
        TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickEntryGrid(entries: List<Pair<String, Int>>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        entries.forEach { item ->
            FilledTonalButton(
                onClick = {},
                enabled = false,
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("${item.first} ${item.second}")
            }
        }
    }
}

private data class YearProgress(val percent: Int, val remainingDays: Int)

private data class BackupMonthGroup(
    val key: String,
    val label: String,
    val entries: List<SentenceEntry>
)

private fun List<SentenceEntry>.toBackupMonthGroups(): List<BackupMonthGroup> {
    return groupBy { monthKey(it.createdAt) }
        .map { (key, monthEntries) ->
            BackupMonthGroup(
                key = key,
                label = monthLabel(monthEntries.first().createdAt),
                entries = monthEntries.sortedByDescending { it.createdAt }
            )
        }
        .sortedByDescending { it.key }
}

private fun monthKey(timestamp: Long): String {
    return SimpleDateFormat("yyyy-MM", Locale.CHINA).format(Date(timestamp))
}

private fun monthLabel(timestamp: Long): String {
    return SimpleDateFormat("yyyy 年 M 月", Locale.CHINA).format(Date(timestamp))
}

private fun sourceKey(name: String, category: String): String {
    return "${category.ifBlank { "未分类" }}:$name"
}

private fun tagKey(tag: TagItem): String {
    return "${tag.category}:${tag.name}"
}

private fun estimateBackupSizeMb(entries: List<SentenceEntry>): Double {
    val bytes = entries.sumOf { entry ->
        entry.body.toByteArray(Charsets.UTF_8).size +
            entry.tags.toByteArray(Charsets.UTF_8).size +
            entry.tagCategories.toByteArray(Charsets.UTF_8).size +
            entry.source.toByteArray(Charsets.UTF_8).size +
            entry.sourceCategory.toByteArray(Charsets.UTF_8).size +
            entry.note.toByteArray(Charsets.UTF_8).size +
            160
    }
    return bytes / 1024.0 / 1024.0
}

private fun currentYearProgress(): YearProgress {
    val now = Calendar.getInstance(Locale.CHINA)
    val start = Calendar.getInstance(Locale.CHINA).apply {
        set(Calendar.MONTH, Calendar.JANUARY)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val end = Calendar.getInstance(Locale.CHINA).apply {
        set(Calendar.MONTH, Calendar.DECEMBER)
        set(Calendar.DAY_OF_MONTH, 31)
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }
    val elapsed = (now.timeInMillis - start.timeInMillis).coerceAtLeast(0)
    val duration = (end.timeInMillis - start.timeInMillis).coerceAtLeast(1)
    val remaining = ((end.timeInMillis - now.timeInMillis).coerceAtLeast(0) / 86_400_000L).toInt()
    return YearProgress(percent = (elapsed * 100f / duration).roundToInt(), remainingDays = remaining)
}

private val statColors = listOf(
    Color(0xFF159B65),
    Color(0xFF2F80ED),
    Color(0xFFD85B25),
    Color(0xFF8A4FBA),
    Color(0xFFE09A00),
    Color(0xFF757575)
)

@Composable
private fun SearchAndFilters(
    query: String,
    searchScope: SearchScope,
    resultCount: Int,
    favoritesOnly: Boolean,
    onQueryChange: (String) -> Unit,
    onSearchScopeChange: (SearchScope) -> Unit,
    onToggleFavorites: () -> Unit
) {
    var scopeExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "清空搜索")
                        }
                    }
                },
                singleLine = true,
                label = { Text("搜索${searchScope.label}") },
                shape = RoundedCornerShape(8.dp)
            )

            Box {
                OutlinedButton(onClick = { scopeExpanded = true }) {
                    Text(searchScope.label)
                    Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = scopeExpanded,
                    onDismissRequest = { scopeExpanded = false }
                ) {
                    SearchScope.entries.forEach { scope ->
                        DropdownMenuItem(
                            text = { Text(scope.label) },
                            onClick = {
                                onSearchScopeChange(scope)
                                scopeExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = favoritesOnly,
                onClick = onToggleFavorites,
                label = { Text("收藏") },
                leadingIcon = {
                    Icon(
                        imageVector = if (favoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            Text(
                text = "找到 $resultCount 条",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PublishScreen(
    state: EditorState,
    tagOptions: List<TagItem>,
    sourceOptions: List<SourceItem>,
    onChange: ((EditorState) -> EditorState) -> Unit,
    onBack: () -> Unit,
    onSaveDraft: () -> Unit,
    onPublish: () -> Unit
) {
    var tagDialogOpen by remember { mutableStateOf(false) }
    var sourceDialogOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text(if (state.editing == null) "发布句子" else "编辑句子") },
                actions = {
                    TextButton(onClick = onSaveDraft, enabled = state.body.isNotBlank()) {
                        Text("存草稿")
                    }
                    Button(onClick = onPublish, enabled = state.canSave) {
                        Text(if (state.editing == null) "发布" else "保存")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2.4f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "为句子添加图片（可选）",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedTextField(
                            value = state.body,
                            onValueChange = { value -> onChange { it.copy(body = value.take(140)) } },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 7,
                            label = { Text("摘一片轻盈的文字，让它栖居于此……") },
                            shape = RoundedCornerShape(8.dp)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = state.isFavorite,
                                onClick = { onChange { it.copy(isFavorite = !it.isFavorite) } },
                                label = { Text("收藏") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${state.characterCount}/140",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActionRow(
                            icon = { Icon(Icons.Default.BookmarkBorder, contentDescription = null) },
                            title = if (state.selectedTags.isEmpty()) "添加标签" else "标签：${state.selectedTags.joinToString("、") { it.name }}",
                            onClick = { tagDialogOpen = true }
                        )
                        ActionRow(
                            icon = { Icon(Icons.Default.LibraryBooks, contentDescription = null) },
                            title = state.source?.let { "来源：${it.category} · ${it.name}" } ?: "添加来源",
                            onClick = { sourceDialogOpen = true }
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = state.note,
                    onValueChange = { value -> onChange { it.copy(note = value) } },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    label = { Text("备注") },
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }

    if (tagDialogOpen) {
        TagPickerDialog(
            selected = state.selectedTags,
            options = tagOptions,
            onDismiss = { tagDialogOpen = false },
            onSelectedChange = { tags -> onChange { it.copy(selectedTags = tags) } }
        )
    }

    if (sourceDialogOpen) {
        SourcePickerDialog(
            selected = state.source,
            options = sourceOptions,
            onDismiss = { sourceDialogOpen = false },
            onSelectedChange = { source -> onChange { it.copy(source = source) } }
        )
    }
}

@Composable
private fun ActionRow(
    icon: @Composable () -> Unit,
    title: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    ) {
        icon()
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(Icons.Default.ExpandMore, contentDescription = null)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagPickerDialog(
    selected: List<TagItem>,
    options: List<TagItem>,
    onDismiss: () -> Unit,
    onSelectedChange: (List<TagItem>) -> Unit
) {
    var customName by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf(defaultTagCategories.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加标签") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { option ->
                        val isSelected = selected.any { it.name == option.name && it.category == option.category }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onSelectedChange(
                                    if (isSelected) selected.filterNot { it.name == option.name && it.category == option.category }
                                    else selected + option
                                )
                            },
                            label = { Text("${option.category} · ${option.name}") },
                            leadingIcon = { Icon(Icons.Default.Label, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }

                Text(text = "新建标签", style = MaterialTheme.typography.titleSmall)
                CategoryChips(
                    categories = defaultTagCategories,
                    selected = customCategory,
                    onSelected = { customCategory = it }
                )
                OutlinedTextField(
                    value = customCategory,
                    onValueChange = { customCategory = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("标签类别，可自定义") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("标签名称") },
                    singleLine = true
                )
                Button(
                    onClick = {
                        val item = TagItem(customName.trim(), customCategory.trim().ifBlank { defaultTagCategories.first() })
                        if (item.name.isNotBlank() && selected.none { it.name == item.name && it.category == item.category }) {
                            onSelectedChange(selected + item)
                            customName = ""
                        }
                    },
                    enabled = customName.isNotBlank()
                ) {
                    Text("新建并选中")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("完成")
            }
        },
        dismissButton = {
            TextButton(onClick = { onSelectedChange(emptyList()) }) {
                Text("清空")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SourcePickerDialog(
    selected: SourceItem?,
    options: List<SourceItem>,
    onDismiss: () -> Unit,
    onSelectedChange: (SourceItem?) -> Unit
) {
    var customName by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf(defaultSourceCategories.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加来源") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { option ->
                        FilterChip(
                            selected = selected == option,
                            onClick = { onSelectedChange(option) },
                            label = { Text("${option.category} · ${option.name}") }
                        )
                    }
                }

                Text(text = "新建来源", style = MaterialTheme.typography.titleSmall)
                CategoryChips(
                    categories = defaultSourceCategories,
                    selected = customCategory,
                    onSelected = { customCategory = it }
                )
                OutlinedTextField(
                    value = customCategory,
                    onValueChange = { customCategory = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("来源类别，可自定义") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("来源名称") },
                    singleLine = true
                )
                Button(
                    onClick = {
                        val item = SourceItem(customName.trim(), customCategory.trim().ifBlank { defaultSourceCategories.first() })
                        if (item.name.isNotBlank()) {
                            onSelectedChange(item)
                            customName = ""
                        }
                    },
                    enabled = customName.isNotBlank()
                ) {
                    Text("新建并选中")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("完成")
            }
        },
        dismissButton = {
            TextButton(onClick = { onSelectedChange(null) }) {
                Text("清空")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryChips(
    categories: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.forEach { category ->
            FilterChip(
                selected = selected == category,
                onClick = { onSelected(category) },
                label = { Text(category) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceCard(
    entry: SentenceEntry,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = entry.body,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = if (entry.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (entry.isFavorite) "取消收藏" else "收藏",
                        tint = if (entry.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val tagItems = parseTags(entry.tags, entry.tagCategories)
            if (tagItems.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tagItems.forEach { tag ->
                        AssistChip(onClick = {}, label = { Text("${tag.category} · ${tag.name}") })
                    }
                }
            }

            if (entry.source.isNotBlank() || entry.note.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (entry.source.isNotBlank()) {
                        MetaLine(label = "来源", value = "${entry.sourceCategory.ifBlank { "未分类" }} · ${entry.source}")
                    }
                    if (entry.note.isNotBlank()) {
                        MetaLine(label = "备注", value = entry.note)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatDate(entry.createdAt),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "删除")
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(avatarUri: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val imageBitmap = remember(avatarUri) {
        avatarUri.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(raw))?.use { input ->
                    BitmapFactory.decodeStream(input)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            contentDescription = "头像",
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("素", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun copyAvatarFromUri(context: Context, source: Uri): String? {
    return runCatching {
        val file = avatarFile(context)
        context.contentResolver.openInputStream(source)?.use { input ->
            FileOutputStream(file).use { output -> input.copyTo(output) }
        }
        Uri.fromFile(file).toString()
    }.getOrNull()
}

private fun saveAvatarBitmap(context: Context, bitmap: Bitmap): String? {
    return runCatching {
        val file = avatarFile(context)
        FileOutputStream(file).use { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)
        }
        Uri.fromFile(file).toString()
    }.getOrNull()
}

private fun avatarFile(context: Context): File {
    val directory = File(context.filesDir, "profile")
    if (!directory.exists()) directory.mkdirs()
    return File(directory, "avatar.jpg")
}

@Composable
private fun MetaLine(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier, hasQuery: Boolean) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (hasQuery) "没有匹配记录" else "还没有记录",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = if (hasQuery) "调整搜索范围或筛选条件后再试。"
                else "点右下角新建，第一条句子会保存在手机本地。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("yyyy年M月d日 HH:mm", Locale.CHINA).format(Date(timestamp))
}
