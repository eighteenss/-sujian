package com.sujian.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sujian.app.R
import com.sujian.app.data.DefaultGender
import com.sujian.app.data.DefaultTagline
import com.sujian.app.data.DefaultUsername
import com.sujian.app.data.UserProfile
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

enum class AchievementCategory(val title: String) {
    FirstSteps("初见与启程"),
    Growth("记录成长"),
    Persistence("坚持与回访"),
    Organization("整理与归档"),
    Favorites("收藏与偏爱"),
    Reports("回顾与报告"),
    Personalization("个性化与审美"),
    Safety("安全与备份"),
    Festival("节日与纪念"),
    Hidden("隐藏勋章")
}

data class AchievementWallState(
    val achievements: List<AchievementItem>,
    val visibleAchievements: List<AchievementItem>,
    val categories: List<AchievementCategory>,
    val unlockedCount: Int,
    val totalCount: Int
) {
    val recentUnlocked: List<AchievementItem> = visibleAchievements
        .filter { it.unlocked }
        .sortedWith(compareByDescending<AchievementItem> { it.level }.thenBy { it.spec.name })
        .take(6)

    val upcoming: List<AchievementItem> = visibleAchievements
        .filterNot { it.unlocked }
        .sortedBy { it.remaining }
        .take(2)
}

data class AchievementItem(
    val spec: AchievementSpec,
    val current: Int,
    val level: Int,
    val unlocked: Boolean,
    val progress: Float,
    val currentTarget: Int,
    val nextTarget: Int?,
    val obtainedAt: Long?
) {
    val maxLevel: Int = spec.thresholds.size
    val isUpgradeable: Boolean = maxLevel > 1
    val displayLevel: Int = if (unlocked) level.coerceAtLeast(1) else 1
    val frameRes: Int = achievementFrameRes(displayLevel)
    val remaining: Int = (currentTarget - current).coerceAtLeast(0)
    val progressLabel: String = "$current / $currentTarget"
    val levelLabel: String = if (isUpgradeable) "LV$displayLevel / LV$maxLevel" else "LV1"
    val nextLabel: String = when {
        !unlocked -> "距离获得还差 $remaining"
        nextTarget != null -> "下一等级：${nextTarget}，还差 ${(nextTarget - current).coerceAtLeast(0)}"
        else -> "已达成当前规划最高等级"
    }
}

data class AchievementSpec(
    val id: String,
    val name: String,
    val category: AchievementCategory,
    val condition: String,
    val iconRes: Int,
    val thresholds: List<Int>,
    val metric: AchievementMetric,
    val hidden: Boolean = false
)

enum class AchievementMetric {
    AccountSetup,
    SentenceCount,
    FavoriteCount,
    ProfileComplete,
    TagCount,
    SourceCount,
    AlbumCount,
    AnyUnlocked,
    LongSentence300,
    TotalChars,
    SingleDay3,
    SingleDay10,
    LateNight,
    Morning,
    ActiveStreak,
    MonthActiveDays,
    FourMonthActive,
    YearMonthActive,
    ReturnAfter30,
    SourceSentenceCount,
    DraftCount,
    TrashCleared,
    MergeAction,
    SameTagCount,
    SameSourceCount,
    MonthFavoriteCount,
    ThemeWord,
    ReportOpened,
    HeatDays,
    ExportReport,
    TemplateChanged,
    FontChanged,
    ThemeChanged,
    ThemeAdjusted,
    CarouselEnabled,
    CustomCarouselCount,
    BackupCount,
    BackupPath,
    ImportDone,
    OfflinePrivacy,
    PrivateAlbum,
    BirthdayReminder,
    AnyFestivalReminder,
    NewYearReminder,
    QingmingReminder,
    ArborDayReminder,
    TeachersDayReminder,
    ParentsDayReminder,
    RainNight,
    OneCharSentence,
    LongDraft1000,
    OrganizeBurst,
    OldSentenceOpen
}

private data class AchievementMetrics(
    val sentenceCount: Int,
    val favoriteCount: Int,
    val tagCount: Int,
    val sourceCount: Int,
    val albumCount: Int,
    val privateAlbumCount: Int,
    val draftCount: Int,
    val totalChars: Int,
    val longestSentence: Int,
    val maxSingleDayCount: Int,
    val hasLateNight: Boolean,
    val hasMorning: Boolean,
    val activeStreak: Int,
    val currentMonthActiveDays: Int,
    val hasFourActiveMonths: Boolean,
    val hasEveryMonthThisYear: Boolean,
    val hasReturnAfter30Days: Boolean,
    val sourceSentenceCount: Int,
    val maxSameTagCount: Int,
    val maxSameSourceCount: Int,
    val currentMonthFavoriteCount: Int,
    val hasOneCharSentence: Boolean,
    val hasLongDraft: Boolean,
    val oldestEntryAt: Long?,
    val firstEntryAt: Long?,
    val firstFavoriteAt: Long?,
    val firstTaggedAt: Long?,
    val firstSourceAt: Long?,
    val firstAlbumAt: Long?,
    val firstLongSentenceAt: Long?,
    val firstLateNightAt: Long?,
    val firstMorningAt: Long?,
    val firstOneCharAt: Long?,
    val firstLongDraftAt: Long?,
    val profileComplete: Boolean,
    val backupCount: Int,
    val backupAt: Long?,
    val hasBackupPath: Boolean,
    val templateChanged: Boolean,
    val fontChanged: Boolean,
    val themeChanged: Boolean,
    val themeAdjusted: Boolean,
    val carouselEnabled: Boolean,
    val customCarouselCount: Int,
    val lastReminderRecord: String
)

fun buildAchievementWallState(uiState: SuJianUiState): AchievementWallState {
    val specs = achievementSpecs()
    val baseMetrics = buildAchievementMetrics(uiState)
    val firstPass = specs.map { spec -> buildAchievementItem(spec, baseMetrics, anyUnlocked = 0) }
    val anyUnlocked = if (firstPass.any { it.unlocked }) 1 else 0
    val items = specs.map { spec -> buildAchievementItem(spec, baseMetrics, anyUnlocked) }
    val visible = items.filter { !it.spec.hidden || it.unlocked }
    return AchievementWallState(
        achievements = items,
        visibleAchievements = visible,
        categories = AchievementCategory.entries.filter { category -> visible.any { it.spec.category == category } },
        unlockedCount = visible.count { it.unlocked },
        totalCount = visible.size
    )
}

@Composable
fun AchievementWallEntryStrip(
    state: AchievementWallState,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("勋章墙", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "已点亮 ${state.unlockedCount} / ${state.totalCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (state.recentUnlocked.isEmpty()) {
                repeat(3) { LockedBadgePlaceholder() }
            } else {
                state.recentUnlocked.take(4).forEach { item ->
                    AchievementBadgeImage(item = item, size = 34.dp, iconSize = 20.dp)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
private fun LockedBadgePlaceholder() {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AchievementWallScreen(
    state: AchievementWallState,
    profile: UserProfile,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var selectedCategory by remember(state.categories) { mutableStateOf(state.categories.firstOrNull() ?: AchievementCategory.FirstSteps) }
    var selectedItem by remember { mutableStateOf<AchievementItem?>(null) }
    val visibleItems = remember(state.visibleAchievements, selectedCategory) {
        state.visibleAchievements.filter { it.spec.category == selectedCategory }
    }
    val latest = state.recentUnlocked.firstOrNull()

    selectedItem?.let { item ->
        AchievementDetailDialog(item = item, onDismiss = { selectedItem = null })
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
                title = { Text("勋章墙") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AchievementWallHeader(
                    profile = profile,
                    unlocked = state.unlockedCount,
                    total = state.totalCount,
                    latest = latest,
                    upcoming = state.upcoming,
                    onBadgeClick = { selectedItem = it }
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.categories, key = { it.name }) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text("${category.title} ${state.visibleAchievements.count { it.spec.category == category && it.unlocked }}/${state.visibleAchievements.count { it.spec.category == category }}") }
                        )
                    }
                }
            }
            visibleItems.chunked(3).forEach { rowItems ->
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { item ->
                            AchievementGridCell(
                                item = item,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedItem = item }
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementWallHeader(
    profile: UserProfile,
    unlocked: Int,
    total: Int,
    latest: AchievementItem?,
    upcoming: List<AchievementItem>,
    onBadgeClick: (AchievementItem) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(29.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    ProfileAvatar(profile.avatarUri, modifier = Modifier.fillMaxSize())
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(profile.username, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("每一枚都是你和文字相处过的痕迹", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("$unlocked", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("枚勋章", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else unlocked.toFloat() / total },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AchievementSummaryCard(
                    title = "已获得",
                    subtitle = latest?.let { "${it.spec.name} · ${it.levelLabel}" } ?: "开始记录后会点亮",
                    badge = latest,
                    modifier = Modifier.weight(1f),
                    onClick = latest?.let { { onBadgeClick(it) } }
                )
                AchievementSummaryCard(
                    title = "即将获得",
                    subtitle = upcoming.firstOrNull()?.let { "${it.spec.name} · 还差 ${it.remaining}" } ?: "暂无待完成项",
                    badge = upcoming.firstOrNull(),
                    modifier = Modifier.weight(1f),
                    onClick = upcoming.firstOrNull()?.let { { onBadgeClick(it) } }
                )
            }
        }
    }
}

@Composable
private fun AchievementSummaryCard(
    title: String,
    subtitle: String,
    badge: AchievementItem?,
    modifier: Modifier,
    onClick: (() -> Unit)?
) {
    Card(
        modifier = modifier
            .height(86.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (badge != null) {
                AchievementBadgeImage(item = badge, size = 54.dp, iconSize = 31.dp)
            } else {
                LockedBadgePlaceholder()
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AchievementGridCell(
    item: AchievementItem,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AchievementBadgeImage(item = item, size = 86.dp, iconSize = 50.dp)
        Text(
            item.spec.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            if (item.unlocked) item.levelLabel else "未点亮",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun AchievementBadgeImage(
    item: AchievementItem,
    size: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp
) {
    val alpha = if (item.unlocked) 1f else 0.34f
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(id = item.frameRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().alpha(alpha),
            contentScale = ContentScale.Fit
        )
        Image(
            painter = painterResource(id = item.spec.iconRes),
            contentDescription = item.spec.name,
            modifier = Modifier.size(iconSize).alpha(alpha),
            contentScale = ContentScale.Fit
        )
        if (!item.unlocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(size / 2))
                    .background(Color.Gray.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(size * 0.22f), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AchievementDetailDialog(item: AchievementItem, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("知道了") }
        },
        title = { Text(item.spec.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                AchievementBadgeImage(item = item, size = 154.dp, iconSize = 88.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text(item.spec.category.title) })
                    AssistChip(onClick = {}, label = { Text(item.levelLabel) })
                }
                DetailLine("当前状态", if (item.unlocked) "已获得" else "未获得")
                DetailLine("获取方式", item.spec.condition)
                DetailLine("获得时间", item.obtainedAt?.let { formatAchievementDate(it) } ?: "尚未获得")
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("升级进度", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(item.progressLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LinearProgressIndicator(
                        progress = { item.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(item.nextLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (item.isUpgradeable) {
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        (1..item.maxLevel).forEach { level ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(
                                    modifier = Modifier.size(18.dp),
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (level <= item.level) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ) {}
                                Text("LV$level", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(value, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun buildAchievementItem(spec: AchievementSpec, metrics: AchievementMetrics, anyUnlocked: Int): AchievementItem {
    val current = metricValue(spec.metric, metrics, anyUnlocked)
    val level = spec.thresholds.count { current >= it }
    val unlocked = level > 0
    val target = when {
        !unlocked -> spec.thresholds.first()
        level < spec.thresholds.size -> spec.thresholds[level]
        else -> spec.thresholds.last()
    }
    val base = if (unlocked && level > 1) spec.thresholds[level - 2] else 0
    val progress = if (target <= base) 1f else ((current - base).toFloat() / (target - base)).coerceIn(0f, 1f)
    val obtainedAt = if (unlocked) obtainedAt(spec.metric, metrics) else null
    return AchievementItem(
        spec = spec,
        current = current,
        level = level.coerceAtMost(spec.thresholds.size),
        unlocked = unlocked,
        progress = progress,
        currentTarget = target,
        nextTarget = if (unlocked && level < spec.thresholds.size) spec.thresholds[level] else null,
        obtainedAt = obtainedAt
    )
}

private fun buildAchievementMetrics(uiState: SuJianUiState): AchievementMetrics {
    val entries = uiState.allEntries
    val drafts = uiState.drafts
    val now = Calendar.getInstance(Locale.CHINA)
    val dayCounts = entries.groupingBy { dayKey(it.createdAt) }.eachCount()
    val activeDays = dayCounts.keys.map { dayStartMillis(it) }.sorted()
    val currentMonthKey = "${now.get(Calendar.YEAR)}-${now.get(Calendar.MONTH)}"
    val monthCounts = entries.groupingBy { monthKeyForAchievement(it.createdAt) }.eachCount()
    val currentYear = now.get(Calendar.YEAR)
    val thisYearMonths = entries.mapNotNull { monthOfYearIf(it.createdAt, currentYear) }.toSet()
    val favoriteMonthCount = entries.count { it.isFavorite && monthKeyForAchievement(it.createdAt) == currentMonthKey }
    val tagsByEntry = entries.map { parseTags(it.tags, it.tagCategories) }
    val maxTag = tagsByEntry.flatten().groupingBy { it.name }.eachCount().values.maxOrNull() ?: 0
    val maxSource = entries.filter { it.source.isNotBlank() }.groupingBy { it.source }.eachCount().values.maxOrNull() ?: 0
    val sorted = entries.sortedBy { it.createdAt }
    val returnAfter30 = sorted.zipWithNext().any { (a, b) -> b.createdAt - a.createdAt >= TimeUnit.DAYS.toMillis(30) }
    val oneChar = entries.firstOrNull { it.body.trim().length == 1 }
    val longDraft = drafts.firstOrNull { it.body.length > 1000 }
    val late = entries.firstOrNull { hourOf(it.createdAt).let { hour -> hour >= 23 || hour < 5 } }
    val morning = entries.firstOrNull { hourOf(it.createdAt) in 5..7 }
    val tagged = entries.firstOrNull { splitTags(it.tags).isNotEmpty() }
    val sourced = entries.firstOrNull { it.source.isNotBlank() }
    val favorite = entries.firstOrNull { it.isFavorite }
    val longSentence = entries.firstOrNull { it.body.length > 300 }
    return AchievementMetrics(
        sentenceCount = entries.size,
        favoriteCount = entries.count { it.isFavorite },
        tagCount = tagsByEntry.flatten().distinctBy { it.name }.size,
        sourceCount = entries.mapNotNull { it.source.takeIf(String::isNotBlank) }.distinct().size,
        albumCount = uiState.albums.size,
        privateAlbumCount = uiState.albums.count { it.isPrivate },
        draftCount = drafts.count { !it.isAutoDraft },
        totalChars = entries.sumOf { it.body.length },
        longestSentence = entries.maxOfOrNull { it.body.length } ?: 0,
        maxSingleDayCount = dayCounts.values.maxOrNull() ?: 0,
        hasLateNight = late != null,
        hasMorning = morning != null,
        activeStreak = longestConsecutiveDays(activeDays),
        currentMonthActiveDays = dayCounts.keys.count { monthKeyForAchievement(dayStartMillis(it)) == currentMonthKey },
        hasFourActiveMonths = hasConsecutiveMonths(monthCounts.keys, 4),
        hasEveryMonthThisYear = (0..11).all { it in thisYearMonths },
        hasReturnAfter30Days = returnAfter30,
        sourceSentenceCount = entries.count { it.source.isNotBlank() },
        maxSameTagCount = maxTag,
        maxSameSourceCount = maxSource,
        currentMonthFavoriteCount = favoriteMonthCount,
        hasOneCharSentence = oneChar != null,
        hasLongDraft = longDraft != null,
        oldestEntryAt = entries.minOfOrNull { it.createdAt },
        firstEntryAt = entries.minOfOrNull { it.createdAt },
        firstFavoriteAt = favorite?.createdAt,
        firstTaggedAt = tagged?.createdAt,
        firstSourceAt = sourced?.createdAt,
        firstAlbumAt = uiState.albums.minOfOrNull { it.createdAt },
        firstLongSentenceAt = longSentence?.createdAt,
        firstLateNightAt = late?.createdAt,
        firstMorningAt = morning?.createdAt,
        firstOneCharAt = oneChar?.createdAt,
        firstLongDraftAt = longDraft?.createdAt,
        profileComplete = uiState.initialSetupComplete &&
            uiState.profile.username.isNotBlank() &&
            uiState.profile.username != DefaultUsername &&
            uiState.profile.gender.isNotBlank() &&
            uiState.profile.gender != DefaultGender &&
            uiState.profile.birthdayMillis > 0L,
        backupCount = if (uiState.backupReminder.lastBackupAt > 0L) 1 else 0,
        backupAt = uiState.backupReminder.lastBackupAt.takeIf { it > 0L },
        hasBackupPath = uiState.backupPath.isNotBlank(),
        templateChanged = uiState.personalizationSettings.selectedSentenceTemplateId != "classic",
        fontChanged = uiState.personalizationSettings.detailFontId != "wenkai",
        themeChanged = uiState.personalizationSettings.selectedThemeId != "mint",
        themeAdjusted = uiState.personalizationSettings.themeSaturation != 1f || uiState.personalizationSettings.themeTransparency != 0.18f,
        carouselEnabled = uiState.homeCarouselSettings.customEnabled,
        customCarouselCount = uiState.homeCarouselSettings.customSentenceIds.size,
        lastReminderRecord = uiState.reminderSettings.lastReminderRecord
    )
}

private fun metricValue(metric: AchievementMetric, m: AchievementMetrics, anyUnlocked: Int): Int = when (metric) {
    AchievementMetric.AccountSetup -> 1
    AchievementMetric.SentenceCount -> m.sentenceCount
    AchievementMetric.FavoriteCount -> m.favoriteCount
    AchievementMetric.ProfileComplete -> if (m.profileComplete) 1 else 0
    AchievementMetric.TagCount -> m.tagCount
    AchievementMetric.SourceCount -> m.sourceCount
    AchievementMetric.AlbumCount -> m.albumCount
    AchievementMetric.AnyUnlocked -> anyUnlocked
    AchievementMetric.LongSentence300 -> if (m.longestSentence > 300) 1 else 0
    AchievementMetric.TotalChars -> m.totalChars
    AchievementMetric.SingleDay3, AchievementMetric.SingleDay10 -> m.maxSingleDayCount
    AchievementMetric.LateNight -> if (m.hasLateNight) 1 else 0
    AchievementMetric.Morning -> if (m.hasMorning) 1 else 0
    AchievementMetric.ActiveStreak -> m.activeStreak
    AchievementMetric.MonthActiveDays -> m.currentMonthActiveDays
    AchievementMetric.FourMonthActive -> if (m.hasFourActiveMonths) 1 else 0
    AchievementMetric.YearMonthActive -> if (m.hasEveryMonthThisYear) 1 else 0
    AchievementMetric.ReturnAfter30 -> if (m.hasReturnAfter30Days) 1 else 0
    AchievementMetric.SourceSentenceCount -> m.sourceSentenceCount
    AchievementMetric.DraftCount -> m.draftCount
    AchievementMetric.TrashCleared -> 0
    AchievementMetric.MergeAction -> 0
    AchievementMetric.SameTagCount -> m.maxSameTagCount
    AchievementMetric.SameSourceCount -> m.maxSameSourceCount
    AchievementMetric.MonthFavoriteCount -> m.currentMonthFavoriteCount
    AchievementMetric.ThemeWord -> 0
    AchievementMetric.ReportOpened -> 0
    AchievementMetric.HeatDays -> m.currentMonthActiveDays
    AchievementMetric.ExportReport -> 0
    AchievementMetric.TemplateChanged -> if (m.templateChanged) 1 else 0
    AchievementMetric.FontChanged -> if (m.fontChanged) 1 else 0
    AchievementMetric.ThemeChanged -> if (m.themeChanged) 1 else 0
    AchievementMetric.ThemeAdjusted -> if (m.themeAdjusted) 1 else 0
    AchievementMetric.CarouselEnabled -> if (m.carouselEnabled) 1 else 0
    AchievementMetric.CustomCarouselCount -> m.customCarouselCount
    AchievementMetric.BackupCount -> m.backupCount
    AchievementMetric.BackupPath -> if (m.hasBackupPath) 1 else 0
    AchievementMetric.ImportDone -> 0
    AchievementMetric.OfflinePrivacy -> 0
    AchievementMetric.PrivateAlbum -> m.privateAlbumCount
    AchievementMetric.BirthdayReminder -> if (m.lastReminderRecord.contains("生日")) 1 else 0
    AchievementMetric.AnyFestivalReminder -> if (m.lastReminderRecord.contains("节") || m.lastReminderRecord.contains("新年") || m.lastReminderRecord.contains("除夕")) 1 else 0
    AchievementMetric.NewYearReminder -> if (m.lastReminderRecord.contains("新年") || m.lastReminderRecord.contains("除夕")) 1 else 0
    AchievementMetric.QingmingReminder -> if (m.lastReminderRecord.contains("清明")) 1 else 0
    AchievementMetric.ArborDayReminder -> if (m.lastReminderRecord.contains("植树")) 1 else 0
    AchievementMetric.TeachersDayReminder -> if (m.lastReminderRecord.contains("教师")) 1 else 0
    AchievementMetric.ParentsDayReminder -> if (m.lastReminderRecord.contains("父亲") || m.lastReminderRecord.contains("母亲")) 1 else 0
    AchievementMetric.RainNight -> 0
    AchievementMetric.OneCharSentence -> if (m.hasOneCharSentence) 1 else 0
    AchievementMetric.LongDraft1000 -> if (m.hasLongDraft) 1 else 0
    AchievementMetric.OrganizeBurst -> 0
    AchievementMetric.OldSentenceOpen -> 0
}

private fun obtainedAt(metric: AchievementMetric, m: AchievementMetrics): Long? = when (metric) {
    AchievementMetric.AccountSetup, AchievementMetric.ProfileComplete -> m.firstEntryAt ?: System.currentTimeMillis()
    AchievementMetric.SentenceCount -> m.firstEntryAt
    AchievementMetric.FavoriteCount -> m.firstFavoriteAt
    AchievementMetric.TagCount -> m.firstTaggedAt
    AchievementMetric.SourceCount, AchievementMetric.SourceSentenceCount -> m.firstSourceAt
    AchievementMetric.AlbumCount, AchievementMetric.PrivateAlbum -> m.firstAlbumAt
    AchievementMetric.AnyUnlocked -> m.firstEntryAt ?: m.backupAt
    AchievementMetric.LongSentence300 -> m.firstLongSentenceAt
    AchievementMetric.TotalChars -> m.firstEntryAt
    AchievementMetric.SingleDay3, AchievementMetric.SingleDay10 -> m.firstEntryAt
    AchievementMetric.LateNight -> m.firstLateNightAt
    AchievementMetric.Morning -> m.firstMorningAt
    AchievementMetric.ActiveStreak,
    AchievementMetric.MonthActiveDays,
    AchievementMetric.FourMonthActive,
    AchievementMetric.YearMonthActive,
    AchievementMetric.ReturnAfter30,
    AchievementMetric.SameTagCount,
    AchievementMetric.SameSourceCount,
    AchievementMetric.MonthFavoriteCount,
    AchievementMetric.HeatDays -> m.firstEntryAt
    AchievementMetric.DraftCount, AchievementMetric.LongDraft1000 -> m.firstLongDraftAt
    AchievementMetric.BackupCount, AchievementMetric.BackupPath -> m.backupAt
    AchievementMetric.FontChanged,
    AchievementMetric.TemplateChanged,
    AchievementMetric.ThemeChanged,
    AchievementMetric.ThemeAdjusted,
    AchievementMetric.CarouselEnabled,
    AchievementMetric.CustomCarouselCount -> m.firstEntryAt ?: System.currentTimeMillis()
    AchievementMetric.BirthdayReminder,
    AchievementMetric.AnyFestivalReminder,
    AchievementMetric.NewYearReminder,
    AchievementMetric.QingmingReminder,
    AchievementMetric.ArborDayReminder,
    AchievementMetric.TeachersDayReminder,
    AchievementMetric.ParentsDayReminder -> System.currentTimeMillis()
    else -> null
}

private fun achievementFrameRes(level: Int): Int = when (level.coerceIn(1, 5)) {
    1 -> R.drawable.achievement_frame_lv1_bronze
    2 -> R.drawable.achievement_frame_lv2_silver
    3 -> R.drawable.achievement_frame_lv3_gold
    4 -> R.drawable.achievement_frame_lv4_jade
    else -> R.drawable.achievement_frame_lv5_star
}

private fun achievementSpecs(): List<AchievementSpec> = listOf(
    AchievementSpec("chushi_sujian", "初识素笺", AchievementCategory.FirstSteps, "完成初始账号设置。", R.drawable.achievement_chushi_sujian, listOf(1), AchievementMetric.AccountSetup),
    AchievementSpec("diyipian_zhi", "第一片纸", AchievementCategory.FirstSteps, "发布第 1 条句子。", R.drawable.achievement_diyipian_zhi, listOf(1), AchievementMetric.SentenceCount),
    AchievementSpec("qiaoqiao_shoucang", "悄悄收藏", AchievementCategory.FirstSteps, "收藏第 1 条句子。", R.drawable.achievement_qiaoqiao_shoucang, listOf(1), AchievementMetric.FavoriteCount),
    AchievementSpec("youming_youxing", "有名有姓", AchievementCategory.FirstSteps, "设置用户名、性别、生日。", R.drawable.achievement_youming_youxing, listOf(1), AchievementMetric.ProfileComplete),
    AchievementSpec("kaishi_zhengli", "开始整理", AchievementCategory.FirstSteps, "首次添加标签或来源。", R.drawable.achievement_kaishi_zhengli, listOf(1), AchievementMetric.TagCount),
    AchievementSpec("diyimei_yinzhang", "第一枚印章", AchievementCategory.FirstSteps, "获得任意 1 枚勋章。", R.drawable.achievement_diyimei_yinzhang, listOf(1), AchievementMetric.AnyUnlocked),

    AchievementSpec("juzi_mengya", "句子萌芽", AchievementCategory.Growth, "累计发布 10 条句子。", R.drawable.achievement_juzi_mengya, listOf(10), AchievementMetric.SentenceCount),
    AchievementSpec("zhishang_chenglin", "纸上成林", AchievementCategory.Growth, "累计发布 50 / 100 / 300 / 500 / 1000 条句子。", R.drawable.achievement_zhishang_chenglin, listOf(50, 100, 300, 500, 1000), AchievementMetric.SentenceCount),
    AchievementSpec("changju_shoucangjia", "长句收藏家", AchievementCategory.Growth, "发布过 1 条超过 300 字的句子。", R.drawable.achievement_changju_shoucangjia, listOf(1), AchievementMetric.LongSentence300),
    AchievementSpec("wanzi_zhaji", "万字札记", AchievementCategory.Growth, "累计正文总字数达到 1万 / 5万 / 10万 / 30万 / 50万字。", R.drawable.achievement_wanzi_zhaji, listOf(10000, 50000, 100000, 300000, 500000), AchievementMetric.TotalChars),
    AchievementSpec("jinri_youguang", "今日有光", AchievementCategory.Growth, "单日发布 3 条句子。", R.drawable.achievement_jinri_youguang, listOf(3), AchievementMetric.SingleDay3),
    AchievementSpec("linggan_quanyong", "灵感泉涌", AchievementCategory.Growth, "单日发布 10 条句子。", R.drawable.achievement_linggan_quanyong, listOf(10), AchievementMetric.SingleDay10),
    AchievementSpec("shenye_shuxie", "深夜书写", AchievementCategory.Growth, "在 23:00-05:00 发布句子。", R.drawable.achievement_shenye_shuxie, listOf(1), AchievementMetric.LateNight),
    AchievementSpec("qingchen_diyiju", "清晨第一句", AchievementCategory.Growth, "在 05:00-08:00 发布句子。", R.drawable.achievement_qingchen_diyiju, listOf(1), AchievementMetric.Morning),

    AchievementSpec("sanri_liuhen", "三日留痕", AchievementCategory.Persistence, "连续 3 天有发布或编辑记录。", R.drawable.achievement_sanri_liuhen, listOf(3), AchievementMetric.ActiveStreak),
    AchievementSpec("qiri_chengjian", "七日成笺", AchievementCategory.Persistence, "连续 3 / 7 / 14 / 30 / 100 天有记录。", R.drawable.achievement_qiri_chengjian, listOf(3, 7, 14, 30, 100), AchievementMetric.ActiveStreak),
    AchievementSpec("yuexia_changlai", "月下常来", AchievementCategory.Persistence, "一个自然月内至少 15 天有记录。", R.drawable.achievement_yuexia_changlai, listOf(15), AchievementMetric.MonthActiveDays),
    AchievementSpec("siji_buduan", "四季不断", AchievementCategory.Persistence, "连续 4 个自然月每月都有记录。", R.drawable.achievement_siji_buduan, listOf(1), AchievementMetric.FourMonthActive),
    AchievementSpec("nianlun_dianliang", "年轮点亮", AchievementCategory.Persistence, "一年内每个月都有记录。", R.drawable.achievement_nianlun_dianliang, listOf(1), AchievementMetric.YearMonthActive),
    AchievementSpec("jiubie_chongfeng", "久别重逢", AchievementCategory.Persistence, "超过 30 天未打开后再次发布句子。", R.drawable.achievement_jiubie_chongfeng, listOf(1), AchievementMetric.ReturnAfter30),

    AchievementSpec("biaoqian_chucheng", "标签初成", AchievementCategory.Organization, "创建或使用 5 个标签。", R.drawable.achievement_biaoqian_chucheng, listOf(5), AchievementMetric.TagCount),
    AchievementSpec("biaoqian_zhiwang", "标签织网", AchievementCategory.Organization, "创建或使用 5 / 20 / 50 / 100 个标签。", R.drawable.achievement_biaoqian_zhiwang, listOf(5, 20, 50, 100), AchievementMetric.TagCount),
    AchievementSpec("laiyuan_youju", "来源有据", AchievementCategory.Organization, "创建或使用 5 个来源。", R.drawable.achievement_laiyuan_youju, listOf(5), AchievementMetric.SourceCount),
    AchievementSpec("shuzhai_youyuan", "书摘有源", AchievementCategory.Organization, "累计 30 条句子带有来源。", R.drawable.achievement_shuzhai_youyuan, listOf(30), AchievementMetric.SourceSentenceCount),
    AchievementSpec("zhuanji_xiaozhu", "专辑小筑", AchievementCategory.Organization, "创建第 1 个专辑。", R.drawable.achievement_zhuanji_xiaozhu, listOf(1), AchievementMetric.AlbumCount),
    AchievementSpec("guidang_jiangren", "归档匠人", AchievementCategory.Organization, "创建 5 / 20 个专辑。", R.drawable.achievement_guidang_jiangren, listOf(5, 20), AchievementMetric.AlbumCount),
    AchievementSpec("caogao_shouhuzhe", "草稿守护者", AchievementCategory.Organization, "保存过 10 条草稿。", R.drawable.achievement_caogao_shouhuzhe, listOf(10), AchievementMetric.DraftCount),
    AchievementSpec("qingli_zhuomian", "清理桌面", AchievementCategory.Organization, "清空过垃圾桶或完成一次永久删除确认。", R.drawable.achievement_qingli_zhuomian, listOf(1), AchievementMetric.TrashCleared),
    AchievementSpec("hebing_youxu", "合并有序", AchievementCategory.Organization, "完成一次标签或来源合并。", R.drawable.achievement_hebing_youxu, listOf(1), AchievementMetric.MergeAction),

    AchievementSpec("xinshang_ju", "心上句", AchievementCategory.Favorites, "收藏 10 条句子。", R.drawable.achievement_xinshang_ju, listOf(10), AchievementMetric.FavoriteCount),
    AchievementSpec("jinse_shuqian", "金色书签", AchievementCategory.Favorites, "收藏 10 / 50 / 100 / 300 / 500 条句子。", R.drawable.achievement_jinse_shuqian, listOf(10, 50, 100, 300, 500), AchievementMetric.FavoriteCount),
    AchievementSpec("pianai_xianying", "偏爱显影", AchievementCategory.Favorites, "同一标签下累计 20 条句子。", R.drawable.achievement_pianai_xianying, listOf(20), AchievementMetric.SameTagCount),
    AchievementSpec("laiyuan_zhixing", "来源之星", AchievementCategory.Favorites, "同一来源下累计 20 条句子。", R.drawable.achievement_laiyuan_zhixing, listOf(20), AchievementMetric.SameSourceCount),
    AchievementSpec("yuedu_zhencang", "月度珍藏", AchievementCategory.Favorites, "一个自然月内收藏 10 条句子。", R.drawable.achievement_yuedu_zhencang, listOf(10), AchievementMetric.MonthFavoriteCount),
    AchievementSpec("wode_zhutici", "我的主题词", AchievementCategory.Favorites, "某个标签连续 3 个月都是最常用标签。", R.drawable.achievement_wode_zhutici, listOf(1), AchievementMetric.ThemeWord),

    AchievementSpec("diyici_huiwang", "第一次回望", AchievementCategory.Reports, "首次打开报告中心。", R.drawable.achievement_diyici_huiwang, listOf(1), AchievementMetric.ReportOpened),
    AchievementSpec("zhouguang_yiye", "周光一页", AchievementCategory.Reports, "查看过 1 次周报。", R.drawable.achievement_zhouguang_yiye, listOf(1), AchievementMetric.ReportOpened),
    AchievementSpec("yuese_chengce", "月色成册", AchievementCategory.Reports, "查看过 1 次月报。", R.drawable.achievement_yuese_chengce, listOf(1), AchievementMetric.ReportOpened),
    AchievementSpec("niandu_changxin", "年度长信", AchievementCategory.Reports, "查看过 1 次年报。", R.drawable.achievement_niandu_changxin, listOf(1), AchievementMetric.ReportOpened),
    AchievementSpec("reli_dianliang", "热力点亮", AchievementCategory.Reports, "本月热力图点亮 7 天。", R.drawable.achievement_reli_dianliang, listOf(7), AchievementMetric.HeatDays),
    AchievementSpec("manyue_xingtu", "满月星图", AchievementCategory.Reports, "本月热力图点亮 20 天。", R.drawable.achievement_manyue_xingtu, listOf(20), AchievementMetric.HeatDays),
    AchievementSpec("daochu_liunian", "导出留念", AchievementCategory.Reports, "保存或分享过报告图。", R.drawable.achievement_daochu_liunian, listOf(1), AchievementMetric.ExportReport),
    AchievementSpec("niandu_zhencangjia", "年度珍藏家", AchievementCategory.Reports, "查看并保存年度报告。", R.drawable.achievement_niandu_zhencangjia, listOf(1), AchievementMetric.ExportReport),

    AchievementSpec("huanyizhang_zhi", "换一张纸", AchievementCategory.Personalization, "切换过句子卡片模板。", R.drawable.achievement_huanyizhang_zhi, listOf(1), AchievementMetric.TemplateChanged),
    AchievementSpec("ziyou_fenggu", "字有风骨", AchievementCategory.Personalization, "切换过句子字体。", R.drawable.achievement_ziyou_fenggu, listOf(1), AchievementMetric.FontChanged),
    AchievementSpec("zhuti_tiaoseshi", "主题调色师", AchievementCategory.Personalization, "选择过自定义主题。", R.drawable.achievement_zhuti_tiaoseshi, listOf(1), AchievementMetric.ThemeChanged),
    AchievementSpec("zhishang_huayuan", "纸上花园", AchievementCategory.Personalization, "调整过主题饱和度或透明度。", R.drawable.achievement_zhishang_huayuan, listOf(1), AchievementMetric.ThemeAdjusted),
    AchievementSpec("lunbo_daoyan", "轮播导演", AchievementCategory.Personalization, "开启或配置过首页自定义轮播。", R.drawable.achievement_lunbo_daoyan, listOf(1), AchievementMetric.CarouselEnabled),
    AchievementSpec("siren_zhangui", "私人展柜", AchievementCategory.Personalization, "自定义轮播中选择过 3 条以上句子。", R.drawable.achievement_siren_zhangui, listOf(3), AchievementMetric.CustomCarouselCount),

    AchievementSpec("diyici_beifen", "第一次备份", AchievementCategory.Safety, "完成首次数据备份。", R.drawable.achievement_diyici_beifen, listOf(1), AchievementMetric.BackupCount),
    AchievementSpec("wenwen_shouhao", "稳稳收好", AchievementCategory.Safety, "完成 1 / 3 次备份，并逐步形成长期备份习惯。", R.drawable.achievement_wenwen_shouhao, listOf(1, 3, 6, 12, 24), AchievementMetric.BackupCount),
    AchievementSpec("lujing_zhanggui", "路径掌柜", AchievementCategory.Safety, "设置过备份路径。", R.drawable.achievement_lujing_zhanggui, listOf(1), AchievementMetric.BackupPath),
    AchievementSpec("qianyi_lianxi", "迁移练习", AchievementCategory.Safety, "完成一次数据导入。", R.drawable.achievement_qianyi_lianxi, listOf(1), AchievementMetric.ImportDone),
    AchievementSpec("lixian_anxin", "离线安心", AchievementCategory.Safety, "查看过离线与隐私说明。", R.drawable.achievement_lixian_anxin, listOf(1), AchievementMetric.OfflinePrivacy),
    AchievementSpec("simi_shujia", "私密书架", AchievementCategory.Safety, "创建或设置过私密专辑密码。", R.drawable.achievement_simi_shujia, listOf(1), AchievementMetric.PrivateAlbum),

    AchievementSpec("shengri_youjian", "生日有笺", AchievementCategory.Festival, "生日当天看到生日祝福。", R.drawable.achievement_shengri_youjian, listOf(1), AchievementMetric.BirthdayReminder),
    AchievementSpec("jieri_laixin", "节日来信", AchievementCategory.Festival, "触发过任意节日祝福。", R.drawable.achievement_jieri_laixin, listOf(1), AchievementMetric.AnyFestivalReminder),
    AchievementSpec("suimo_huisheng", "岁末回声", AchievementCategory.Festival, "触发过新年或除夕祝福。", R.drawable.achievement_suimo_huisheng, listOf(1), AchievementMetric.NewYearReminder),
    AchievementSpec("qingming_yinian", "清明一念", AchievementCategory.Festival, "触发过清明节祝福。", R.drawable.achievement_qingming_yinian, listOf(1), AchievementMetric.QingmingReminder),
    AchievementSpec("chunfeng_zhongshu", "春风种树", AchievementCategory.Festival, "触发过植树节祝福。", R.drawable.achievement_chunfeng_zhongshu, listOf(1), AchievementMetric.ArborDayReminder),
    AchievementSpec("ganxie_shizhang", "感谢师长", AchievementCategory.Festival, "触发过教师节祝福。", R.drawable.achievement_ganxie_shizhang, listOf(1), AchievementMetric.TeachersDayReminder),
    AchievementSpec("fumu_xinjian", "父母心笺", AchievementCategory.Festival, "触发过父亲节或母亲节祝福。", R.drawable.achievement_fumu_xinjian, listOf(1), AchievementMetric.ParentsDayReminder),

    AchievementSpec("yuye_shuxie", "雨夜书写", AchievementCategory.Hidden, "雨天夜间发布句子。", R.drawable.achievement_yuye_shuxie, listOf(1), AchievementMetric.RainNight, hidden = true),
    AchievementSpec("yizi_yiju", "一字一句", AchievementCategory.Hidden, "发布过只有 1 个字的句子。", R.drawable.achievement_yizi_yiju, listOf(1), AchievementMetric.OneCharSentence, hidden = true),
    AchievementSpec("changxin_weiwan", "长信未完", AchievementCategory.Hidden, "保存过超过 1000 字的草稿。", R.drawable.achievement_changxin_weiwan, listOf(1), AchievementMetric.LongDraft1000, hidden = true),
    AchievementSpec("zhenglippi_fazuo", "整理癖发作", AchievementCategory.Hidden, "一天内完成 10 次标签、来源或专辑整理动作。", R.drawable.achievement_zhenglippi_fazuo, listOf(1), AchievementMetric.OrganizeBurst, hidden = true),
    AchievementSpec("jiuju_chongfeng", "旧句重逢", AchievementCategory.Hidden, "打开 180 天前发布的句子详情。", R.drawable.achievement_jiuju_chongfeng, listOf(1), AchievementMetric.OldSentenceOpen, hidden = true)
)

private fun dayKey(timestamp: Long): String {
    val c = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = timestamp }
    return "${c.get(Calendar.YEAR)}-${c.get(Calendar.DAY_OF_YEAR)}"
}

private fun dayStartMillis(key: String): Long {
    val parts = key.split("-")
    return Calendar.getInstance(Locale.CHINA).apply {
        set(Calendar.YEAR, parts.getOrNull(0)?.toIntOrNull() ?: 1970)
        set(Calendar.DAY_OF_YEAR, parts.getOrNull(1)?.toIntOrNull() ?: 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun monthKeyForAchievement(timestamp: Long): String {
    val c = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = timestamp }
    return "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH)}"
}

private fun monthOfYearIf(timestamp: Long, year: Int): Int? {
    val c = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = timestamp }
    return c.get(Calendar.MONTH).takeIf { c.get(Calendar.YEAR) == year }
}

private fun hourOf(timestamp: Long): Int = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = timestamp }.get(Calendar.HOUR_OF_DAY)

private fun longestConsecutiveDays(days: List<Long>): Int {
    if (days.isEmpty()) return 0
    var best = 1
    var run = 1
    days.zipWithNext().forEach { (a, b) ->
        if (b - a == TimeUnit.DAYS.toMillis(1)) {
            run += 1
            best = maxOf(best, run)
        } else if (b != a) {
            run = 1
        }
    }
    return best
}

private fun hasConsecutiveMonths(keys: Set<String>, target: Int): Boolean {
    if (keys.size < target) return false
    val values = keys.mapNotNull {
        val parts = it.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull()
        val month = parts.getOrNull(1)?.toIntOrNull()
        if (year != null && month != null) year * 12 + month else null
    }.sorted()
    var run = 1
    values.zipWithNext().forEach { (a, b) ->
        run = if (b - a == 1) run + 1 else 1
        if (run >= target) return true
    }
    return false
}

private fun formatAchievementDate(timestamp: Long): String {
    return SimpleDateFormat("yyyy年M月d日", Locale.CHINA).format(Date(timestamp))
}
