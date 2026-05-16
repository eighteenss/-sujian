package com.sujian.app.ui

import android.content.Context
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sujian.app.data.AlbumEntry
import com.sujian.app.data.AlbumSentenceCrossRef
import com.sujian.app.data.HomeCarouselSettings
import com.sujian.app.data.PersonalizationSettings
import com.sujian.app.data.SentenceEntry
import com.sujian.app.data.ReminderSettings
import com.sujian.app.data.SavedSearchFilter
import com.sujian.app.data.UserProfile
import com.sujian.app.data.DefaultGender
import com.sujian.app.data.DefaultTagline
import com.sujian.app.data.DefaultUsername
import com.sujian.app.R
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun SuJianApp(viewModel: SuJianViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val editorState = uiState.editor
    var currentPage by remember { mutableStateOf(MainPage.Home) }
    var currentAlbumId by remember { mutableStateOf<Long?>(null) }
    var currentSentenceDetailId by remember { mutableStateOf<Long?>(null) }
    var detailReturnPage by remember { mutableStateOf(MainPage.Home) }
    var reportReturnPage by remember { mutableStateOf(MainPage.Mine) }
    var pendingPrivateAlbum by remember { mutableStateOf<AlbumEntry?>(null) }
    var unlockedPrivateAlbumIds by remember { mutableStateOf(emptySet<Long>()) }

    if (!uiState.initialSetupComplete) {
        InitialSetupFlow(
            profile = uiState.profile,
            onComplete = { profile ->
                viewModel.completeInitialSetup(profile)
                currentPage = MainPage.Home
            }
        )
        return
    }

    if (editorState != null) {
        PublishScreen(
            state = editorState,
            tagOptions = uiState.tagOptions,
            sourceOptions = uiState.sourceOptions,
            albums = uiState.albums,
            onChange = viewModel::updateEditor,
            onBack = viewModel::requestExitEditor,
            onSaveDraft = viewModel::saveDraft,
            onCreateAlbum = viewModel::createAlbum,
            onPublish = viewModel::saveEditor
        )
    } else {
        SuJianScreen(
            currentPage = currentPage,
            uiState = uiState,
            onQueryChange = viewModel::setQuery,
            onSearchScopeChange = viewModel::setSearchScope,
            onSearchSortChange = viewModel::setSearchSort,
            onToggleFavorites = viewModel::toggleFavoritesOnly,
            onRecordRecentSearch = viewModel::recordRecentSearch,
            onSaveSearchFilter = viewModel::saveCurrentSearchFilter,
            onApplySavedSearchFilter = viewModel::applySavedSearchFilter,
            onCustomCarouselEnabledChange = viewModel::setCustomCarouselEnabled,
            onCustomCarouselSentenceIdsChange = viewModel::setCustomCarouselSentenceIds,
            onCustomCarouselTitleChange = viewModel::setCustomCarouselTitle,
            onCarouselAutoIntervalChange = viewModel::setCarouselAutoIntervalSeconds,
            onDetailFontChange = viewModel::setDetailFontId,
            onThemeSelect = viewModel::setSelectedThemeId,
            onSentenceTemplateSelect = viewModel::setSelectedSentenceTemplateId,
            onThemeSaturationChange = viewModel::setThemeSaturation,
            onThemeTransparencyChange = viewModel::setThemeTransparency,
            onCreate = viewModel::startCreate,
            onNavigate = { page -> currentPage = page },
            onOpenReport = { returnPage ->
                reportReturnPage = returnPage
                currentPage = MainPage.YearReport
            },
            onEdit = viewModel::startEdit,
            onToggleFavorite = viewModel::toggleFavorite,
            onDelete = viewModel::delete,
            onDeletePermanently = viewModel::deletePermanently,
            onOpenSentenceDetail = { entry ->
                currentSentenceDetailId = entry.id
                detailReturnPage = currentPage
                currentPage = MainPage.SentenceDetail
            },
            onEmptyTrash = viewModel::emptyTrash,
            onBackup = viewModel::createBackup,
            onImportBackup = viewModel::importBackup,
            onBackupPathChange = viewModel::setBackupPath,
            onBackupReminderEnabledChange = viewModel::setBackupReminderEnabled,
            onBackupReminderDaysChange = viewModel::setBackupReminderDays,
            onAnniversaryReminderEnabledChange = viewModel::setAnniversaryReminderEnabled,
            onFestivalReminderEnabledChange = viewModel::setFestivalReminderEnabled,
            onBirthdayReminderEnabledChange = viewModel::setBirthdayReminderEnabled,
            onProfileSave = viewModel::setProfile,
            onClearBackupStatus = viewModel::clearBackupStatus,
            onClearImportStatus = viewModel::clearImportStatus,
            onOpenAlbum = { album ->
                if (album.isPrivate && album.id !in unlockedPrivateAlbumIds) {
                    pendingPrivateAlbum = album
                } else {
                    currentAlbumId = album.id
                    currentPage = MainPage.AlbumDetail
                }
            },
            currentAlbumId = currentAlbumId,
            currentSentenceDetailId = currentSentenceDetailId,
            detailReturnPage = detailReturnPage,
            reportReturnPage = reportReturnPage,
            onCreateAlbum = viewModel::createAlbum,
            onRenameAlbum = viewModel::renameAlbum,
            onUpdateAlbum = viewModel::updateAlbum,
            onDeleteAlbum = viewModel::deleteAlbum,
            onAddSentenceToAlbum = viewModel::addSentenceToAlbum,
            onRemoveSentenceFromAlbum = viewModel::removeSentenceFromAlbum,
            onMoveSentenceToAlbum = viewModel::moveSentenceToAlbum,
            onRenameTag = viewModel::renameTag,
            onDeleteTag = viewModel::deleteTag,
            onMergeTag = viewModel::mergeTag,
            onRenameSource = viewModel::renameSource,
            onDeleteSource = viewModel::deleteSource,
            onMergeSource = viewModel::mergeSource
        )
    }

    pendingPrivateAlbum?.let { album ->
        AlbumPasswordVerifyDialog(
            album = album,
            onDismiss = { pendingPrivateAlbum = null },
            onPassed = {
                unlockedPrivateAlbumIds = unlockedPrivateAlbumIds + album.id
                currentAlbumId = album.id
                currentPage = MainPage.AlbumDetail
                pendingPrivateAlbum = null
            }
        )
    }

    uiState.autoDraftPrompt?.let {
        AutoDraftExitDialog(
            onContinueEditing = viewModel::continueEditingAfterAutoDraft,
            onExit = viewModel::keepAutoDraftAndExit
        )
    }

    LaunchedEffect(currentPage, editorState, uiState.allEntries, uiState.profile, uiState.reminderSettings) {
        if (currentPage == MainPage.Home && editorState == null) {
            viewModel.refreshReminderPromptForHome()
        }
    }

    if (uiState.backupReminder.promptVisible && editorState == null) {
        BackupReminderDialog(
            reminderDays = uiState.backupReminder.reminderDays,
            onGoBackup = {
                viewModel.openBackupFromReminder()
                currentPage = MainPage.Backup
            },
            onSnooze = viewModel::snoozeBackupReminder
        )
    }

    if (!uiState.backupReminder.promptVisible && editorState == null) {
        uiState.reminderPopup?.let { reminder ->
            ReminderImageDialog(
                reminder = reminder,
                onDismiss = viewModel::dismissCurrentReminder
            )
        }
    }
}

private enum class MainPage {
    Home,
    Search,
    Sentences,
    SentenceDetail,
    AlbumDetail,
    Mine,
    Drafts,
    Trash,
    Settings,
    AccountSettings,
    AllSentences,
    FavoriteSentences,
    UntaggedSentences,
    TagSentences,
    SourceSentences,
    About,
    FeatureIntro,
    Feedback,
    Help,
    DeveloperNote,
    AchievementWall,
    YearReport,
    Backup,
    BackupPath,
    ImportBackup,
    DataMigrationGuide,
    OfflinePrivacy,
    Security,
    AlbumPasswordSecurity,
    Reminders,
    Personalization,
    ThemeSettings,
    TemplateSettings,
    SentenceTemplateSettings,
    FontSettings,
    CarouselSettings,
    FavoriteCarouselSettings,
    RecentCarouselSettings,
    CustomCarouselSettings
}

private data class OnboardingIntroItem(
    val imageRes: Int,
    val title: String,
    val message: String
)

private data class ThemePreset(
    val id: String,
    val name: String,
    val hint: String,
    val color: Color
)

private data class SentenceTemplatePreset(
    val id: String,
    val name: String,
    val hint: String,
    val previewRes: Int,
    val drawableRes: Int
)

private data class DetailFontOption(
    val id: String,
    val name: String,
    val preview: String,
    val fontFamily: FontFamily?
)

private val themePresets = listOf(
    ThemePreset("mint", "薄荷晨光", "清亮、安静，适合日常摘录", Color(0xFF8FE3C0)),
    ThemePreset("peach", "桃汽午后", "温柔明亮，带一点轻快", Color(0xFFFFB7A5)),
    ThemePreset("lemon", "柠檬信笺", "轻盈醒目，像纸边的阳光", Color(0xFFFFE082)),
    ThemePreset("lilac", "浅紫云影", "柔和、有梦感，不压文字", Color(0xFFC8B6FF)),
    ThemePreset("sky", "晴空碎冰", "干净透亮，适合长段阅读", Color(0xFF91D5FF)),
    ThemePreset("rose", "玫瑰软糖", "明亮但不过甜的收藏感", Color(0xFFFF9EB5)),
    ThemePreset("sage", "鼠尾草风", "低饱和绿，温润耐看", Color(0xFFA8D5BA)),
    ThemePreset("apricot", "杏子微雨", "淡橙与纸色相近，柔软自然", Color(0xFFFFC89A))
)

private val sentenceTemplatePresets = listOf(
    SentenceTemplatePreset(
        id = "classic",
        name = "旧纸留白",
        hint = "沿用当前阅读纸张，适合长段正文",
        previewRes = R.drawable.sujian_reading_template_1,
        drawableRes = R.drawable.reading_template_stretch
    ),
    SentenceTemplatePreset(
        id = "rice",
        name = "米笺晴窗",
        hint = "淡金边框和宣纸纹理，安静耐看",
        previewRes = R.drawable.sentence_template_rice_paper,
        drawableRes = R.drawable.sentence_template_rice_paper_stretch
    ),
    SentenceTemplatePreset(
        id = "mint",
        name = "青雾漫纸",
        hint = "浅绿水墨边缘，适合清爽的摘录",
        previewRes = R.drawable.sentence_template_mint_wash,
        drawableRes = R.drawable.sentence_template_mint_wash_stretch
    ),
    SentenceTemplatePreset(
        id = "peach",
        name = "桃枝小札",
        hint = "浅桃纸面和角花压纹，柔和有祝福感",
        previewRes = R.drawable.sentence_template_peach_letter,
        drawableRes = R.drawable.sentence_template_peach_letter_stretch
    )
)

private val detailFontOptions = listOf(
    DetailFontOption("default", "系统默认", "回到素笺原本的清爽字形", null),
    DetailFontOption("wenkai", "霞鹜文楷", "白云千载空悠悠", FontFamily(Font(R.font.lxgw_wenkai_lite_regular))),
    DetailFontOption("mashan", "马善政行楷", "山月不知心里事", FontFamily(Font(R.font.ma_shan_zheng_regular))),
    DetailFontOption("maocao", "刘建毛草", "人间有味是清欢", FontFamily(Font(R.font.liu_jian_mao_cao_regular))),
    DetailFontOption("longcang", "龙藏体", "灯火可亲，字句可藏", FontFamily(Font(R.font.long_cang_regular))),
    DetailFontOption("zhimang", "志莽行书", "风过素笺，墨色未干", FontFamily(Font(R.font.zhi_mang_xing_regular))),
    DetailFontOption("jason1", "清松手写一", "春水初生，春林初盛", FontFamily(Font(R.font.jason_handwriting_1))),
    DetailFontOption("jason2", "清松手写二", "山中何事，松花酿酒", FontFamily(Font(R.font.jason_handwriting_2))),
    DetailFontOption("jason5", "清松手写五", "一纸晴光，半窗花影", FontFamily(Font(R.font.jason_handwriting_5))),
    DetailFontOption("jason7", "清松手写七", "旧句新读，仍有回声", FontFamily(Font(R.font.jason_handwriting_7))),
    DetailFontOption("jason9", "清松手写九", "慢慢写下，慢慢记得", FontFamily(Font(R.font.jason_handwriting_9))),
    DetailFontOption("beifang_xingshu", "北方行书", "长风入墨，笔意舒展", FontFamily(Font(R.font.beifang_xingshu))),
    DetailFontOption("beifeng_gangbi_kaishu", "北风钢笔楷书", "硬笔有骨，端正清朗", FontFamily(Font(R.font.beifeng_gangbi_kaishu))),
    DetailFontOption("boyang_liuti", "博洋柳体", "柳骨清秀，字有余韵", FontFamily(Font(R.font.boyang_liuti))),
    DetailFontOption("boyang_kaiti", "博洋楷体", "一笔一画，安静停驻", FontFamily(Font(R.font.boyang_kaiti))),
    DetailFontOption("boyang_outi", "博洋欧体", "骨力沉稳，纸上生风", FontFamily(Font(R.font.boyang_outi))),
    DetailFontOption("boyang_xingshu", "博洋行书", "行云入句，轻快自然", FontFamily(Font(R.font.boyang_xingshu))),
    DetailFontOption("boyang_xingkai", "博洋行楷", "楷中带行，温雅耐读", FontFamily(Font(R.font.boyang_xingkai))),
    DetailFontOption("fangzheng_baiqiu_kaishu", "柏求楷书", "温润楷意，清雅成章", FontFamily(Font(R.font.fangzheng_baiqiu_kaishu))),
    DetailFontOption("fangzheng_shoujin", "方正瘦金书", "瘦劲明丽，锋芒清贵", FontFamily(Font(R.font.fangzheng_shoujin))),
    DetailFontOption("fangzheng_yingbi_kaishu", "方正硬笔楷书", "硬笔端方，读来稳当", FontFamily(Font(R.font.fangzheng_yingbi_kaishu))),
    DetailFontOption("fangzheng_yingbi_xingshu", "方正硬笔行书", "硬笔行意，流畅轻盈", FontFamily(Font(R.font.fangzheng_yingbi_xingshu))),
    DetailFontOption("duanning_yingbi_xingshu", "段宁硬笔行书", "笔画舒展，像随手札记", FontFamily(Font(R.font.duanning_yingbi_xingshu))),
    DetailFontOption("hanyi_kaiti", "汉仪楷体", "楷意纯净，适合长读", FontFamily(Font(R.font.hanyi_kaiti))),
    DetailFontOption("chaoshiji_ximaokai", "超世纪细毛楷", "细笔温柔，纸色更淡", FontFamily(Font(R.font.chaoshiji_ximaokai))),
    DetailFontOption("chaoshiji_xixingshu", "超世纪细行书", "细行如风，轻轻落纸", FontFamily(Font(R.font.chaoshiji_xixingshu))),
    DetailFontOption("chaoyan_zete_maokai", "超研泽特毛楷", "毛笔楷意，厚而不重", FontFamily(Font(R.font.chaoyan_zete_maokai))),
    DetailFontOption("chendaiming_yingbi", "陈代明硬笔体", "日常手写，亲切松弛", FontFamily(Font(R.font.chendaiming_yingbi))),
    DetailFontOption("chenxudong", "陈旭东字体", "手写清劲，句子更有呼吸", FontFamily(Font(R.font.chenxudong))),
    DetailFontOption("chenjing", "陈静的字", "轻巧柔和，像私人便签", FontFamily(Font(R.font.chenjing)))
)

private val LocalSentenceFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

private val onboardingIntroItems = listOf(
    OnboardingIntroItem(
        imageRes = R.drawable.onboarding_intro_1,
        title = "你好，我是素笺",
        message = "我会陪你收起那些忽然击中心口的句子，让它们慢慢长成你的私人纸页。"
    ),
    OnboardingIntroItem(
        imageRes = R.drawable.onboarding_intro_2,
        title = "我会替你整理",
        message = "标签、来源、专辑和提醒都交给我，你只管把当下想留下的话写下来。"
    ),
    OnboardingIntroItem(
        imageRes = R.drawable.onboarding_intro_3,
        title = "从一张空白开始",
        message = "先告诉我该怎么称呼你。之后每一次打开，我都会回到你的句子身边。"
    )
)

@Composable
private fun InitialSetupFlow(
    profile: UserProfile,
    onComplete: (UserProfile) -> Unit
) {
    var introIndex by remember { mutableStateOf(0) }
    var accountVisible by remember { mutableStateOf(false) }

    if (accountVisible) {
        InitialAccountSetupScreen(profile = profile, onComplete = onComplete)
    } else {
        InitialIntroScreen(
            index = introIndex,
            onPrevious = { introIndex = (introIndex - 1).coerceAtLeast(0) },
            onNext = { introIndex = (introIndex + 1).coerceAtMost(onboardingIntroItems.lastIndex) },
            onStart = { accountVisible = true }
        )
    }
}

@Composable
private fun InitialIntroScreen(
    index: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onStart: () -> Unit
) {
    val item = onboardingIntroItems[index]
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(item.imageRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.26f))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF201A16)
                )
                Text(
                    text = item.message,
                    style = MaterialTheme.typography.titleMedium,
                    lineHeight = 28.sp,
                    color = Color(0xFF4D4038)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPrevious,
                        enabled = index > 0
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "上一页")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        onboardingIntroItems.forEachIndexed { page, _ ->
                            Box(
                                modifier = Modifier
                                    .size(if (page == index) 10.dp else 7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (page == index) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                            )
                        }
                    }
                    IconButton(
                        onClick = onNext,
                        enabled = index < onboardingIntroItems.lastIndex
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "下一页")
                    }
                }
                if (index == onboardingIntroItems.lastIndex) {
                    Button(
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("开始体验")
                    }
                } else {
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }
}

@Composable
private fun InitialAccountSetupScreen(
    profile: UserProfile,
    onComplete: (UserProfile) -> Unit
) {
    var username by remember(profile) { mutableStateOf(profile.username) }
    var gender by remember(profile) { mutableStateOf(profile.gender.ifBlank { DefaultGender }) }
    var birthdayMillis by remember(profile) {
        mutableStateOf(profile.birthdayMillis.takeIf { it > 0L } ?: todayStartMillisForUi())
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.onboarding_account_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.34f))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("创建你的素笺账号", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "只需要一点点信息，我就能把提醒和报告写得更像你的。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("用户名") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    ProfileGenderSelector(value = gender, onChange = { gender = it })
                    ProfileBirthdaySelector(
                        birthdayMillis = birthdayMillis,
                        onChange = { birthdayMillis = it }
                    )
                    Button(
                        onClick = {
                            onComplete(
                                UserProfile(
                                    avatarUri = profile.avatarUri,
                                    username = username,
                                    tagline = profile.tagline,
                                    gender = gender,
                                    birthdayMillis = birthdayMillis
                                )
                            )
                        },
                        enabled = username.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("进入素笺")
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoDraftExitDialog(
    onContinueEditing: () -> Unit,
    onExit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onContinueEditing,
        title = { Text("已自动保存草稿") },
        text = { Text("刚才的内容已临时保存到草稿箱。继续编辑会删除这条临时草稿；退出会保留它，之后可从草稿箱继续编辑。") },
        confirmButton = {
            Button(onClick = onExit, shape = RoundedCornerShape(8.dp)) {
                Text("退出并保留")
            }
        },
        dismissButton = {
            TextButton(onClick = onContinueEditing) {
                Text("继续编辑")
            }
        }
    )
}

@Composable
private fun BackupReminderDialog(
    reminderDays: Int,
    onGoBackup: () -> Unit,
    onSnooze: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onSnooze,
        title = { Text("备份提醒") },
        text = { Text("距离上次备份已经过去${reminderDays}天啦，记得及时备份哦。") },
        confirmButton = {
            Button(onClick = onGoBackup, shape = RoundedCornerShape(8.dp)) {
                Text("前往备份")
            }
        },
        dismissButton = {
            TextButton(onClick = onSnooze) {
                Text("下次一定")
            }
        }
    )
}

@Composable
private fun ReminderImageDialog(
    reminder: ReminderPopupState,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Image(
                painter = painterResource(id = reminder.imageKey.toReminderDrawableRes()),
                contentDescription = reminder.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Fit
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(color = Color.Black, style = stroke)
                    drawLine(
                        color = Color.Black,
                        start = center.copy(x = size.width * 0.34f, y = size.height * 0.34f),
                        end = center.copy(x = size.width * 0.66f, y = size.height * 0.66f),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.Black,
                        start = center.copy(x = size.width * 0.66f, y = size.height * 0.34f),
                        end = center.copy(x = size.width * 0.34f, y = size.height * 0.66f),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

private fun String.toReminderDrawableRes(): Int {
    return when (this) {
        "birthday" -> R.drawable.reminder_birthday
        "new_year" -> R.drawable.reminder_new_year
        "valentine" -> R.drawable.reminder_valentine
        "arbor_day" -> R.drawable.reminder_arbor_day
        "qingming" -> R.drawable.reminder_qingming
        "labor_day" -> R.drawable.reminder_labor_day
        "youth_day" -> R.drawable.reminder_youth_day
        "mothers_day" -> R.drawable.reminder_mothers_day
        "childrens_day" -> R.drawable.reminder_childrens_day
        "fathers_day" -> R.drawable.reminder_fathers_day
        "teachers_day" -> R.drawable.reminder_teachers_day
        "national_day" -> R.drawable.reminder_national_day
        "christmas" -> R.drawable.reminder_christmas
        "spring_festival" -> R.drawable.reminder_spring_festival
        "lantern_festival" -> R.drawable.reminder_lantern_festival
        "dragon_boat" -> R.drawable.reminder_dragon_boat
        "qixi" -> R.drawable.reminder_qixi
        "mid_autumn" -> R.drawable.reminder_mid_autumn
        "double_ninth" -> R.drawable.reminder_double_ninth
        "new_year_eve" -> R.drawable.reminder_new_year_eve
        else -> R.drawable.reminder_new_year
    }
}

private fun Color.adjustSaturation(factor: Float): Color {
    val gray = red * 0.299f + green * 0.587f + blue * 0.114f
    return Color(
        red = (gray + (red - gray) * factor).coerceIn(0f, 1f),
        green = (gray + (green - gray) * factor).coerceIn(0f, 1f),
        blue = (gray + (blue - gray) * factor).coerceIn(0f, 1f),
        alpha = alpha
    )
}

private fun detailFontFamily(fontId: String): FontFamily {
    return detailFontOptions.firstOrNull { it.id == fontId }?.fontFamily ?: FontFamily.Default
}

private fun sentenceTemplateById(templateId: String): SentenceTemplatePreset {
    return sentenceTemplatePresets.firstOrNull { it.id == templateId } ?: sentenceTemplatePresets.first()
}

@Composable
private fun SuJianScreen(
    currentPage: MainPage,
    uiState: SuJianUiState,
    onQueryChange: (String) -> Unit,
    onSearchScopeChange: (SearchScope) -> Unit,
    onSearchSortChange: (SearchSort) -> Unit,
    onToggleFavorites: () -> Unit,
    onRecordRecentSearch: () -> Unit,
    onSaveSearchFilter: () -> Unit,
    onApplySavedSearchFilter: (SavedSearchFilter) -> Unit,
    onCustomCarouselEnabledChange: (Boolean) -> Unit,
    onCustomCarouselSentenceIdsChange: (List<Long>) -> Unit,
    onCustomCarouselTitleChange: (String) -> Unit,
    onCarouselAutoIntervalChange: (Int) -> Unit,
    onDetailFontChange: (String) -> Unit,
    onThemeSelect: (String) -> Unit,
    onSentenceTemplateSelect: (String) -> Unit,
    onThemeSaturationChange: (Float) -> Unit,
    onThemeTransparencyChange: (Float) -> Unit,
    onCreate: () -> Unit,
    onNavigate: (MainPage) -> Unit,
    onOpenReport: (MainPage) -> Unit,
    onEdit: (SentenceEntry) -> Unit,
    onToggleFavorite: (SentenceEntry) -> Unit,
    onDelete: (SentenceEntry) -> Unit,
    onDeletePermanently: (SentenceEntry) -> Unit,
    onOpenSentenceDetail: (SentenceEntry) -> Unit,
    onEmptyTrash: (List<SentenceEntry>) -> Unit,
    onBackup: (List<SentenceEntry>) -> Unit,
    onImportBackup: (String) -> Unit,
    onBackupPathChange: (String) -> Unit,
    onBackupReminderEnabledChange: (Boolean) -> Unit,
    onBackupReminderDaysChange: (Int) -> Unit,
    onAnniversaryReminderEnabledChange: (Boolean) -> Unit,
    onFestivalReminderEnabledChange: (Boolean) -> Unit,
    onBirthdayReminderEnabledChange: (Boolean) -> Unit,
    onProfileSave: (UserProfile) -> Unit,
    onClearBackupStatus: () -> Unit,
    onClearImportStatus: () -> Unit,
    onOpenAlbum: (AlbumEntry) -> Unit,
    currentAlbumId: Long?,
    currentSentenceDetailId: Long?,
    detailReturnPage: MainPage,
    reportReturnPage: MainPage,
    onCreateAlbum: (String) -> Unit,
    onRenameAlbum: (AlbumEntry, String) -> Unit,
    onUpdateAlbum: (AlbumEntry) -> Unit,
    onDeleteAlbum: (AlbumEntry) -> Unit,
    onAddSentenceToAlbum: (Long, Long) -> Unit,
    onRemoveSentenceFromAlbum: (Long, Long) -> Unit,
    onMoveSentenceToAlbum: (Long, Long, Long) -> Unit,
    onRenameTag: (TagItem, TagItem) -> Unit,
    onDeleteTag: (TagItem) -> Unit,
    onMergeTag: (TagItem, TagItem) -> Unit,
    onRenameSource: (SourceItem, SourceItem) -> Unit,
    onDeleteSource: (SourceItem) -> Unit,
    onMergeSource: (SourceItem, SourceItem) -> Unit
) {
    val achievementState = remember(uiState) { buildAchievementWallState(uiState) }
    CompositionLocalProvider(LocalSentenceFontFamily provides detailFontFamily(uiState.personalizationSettings.detailFontId)) {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = currentPage == MainPage.Home || currentPage == MainPage.Search,
                    onClick = { onNavigate(MainPage.Home) },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("首页") }
                )
                NavigationBarItem(
                    selected = currentPage == MainPage.Sentences || currentPage == MainPage.AlbumDetail || currentPage == MainPage.SentenceDetail,
                    onClick = { onNavigate(MainPage.Sentences) },
                    icon = { Icon(Icons.Default.LibraryBooks, contentDescription = null) },
                    label = { Text("句子") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onCreate,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("发布") }
                )
                NavigationBarItem(
                    selected = currentPage != MainPage.Home && currentPage != MainPage.Sentences && currentPage != MainPage.AlbumDetail,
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
                onEdit = onEdit,
                onToggleFavorite = onToggleFavorite,
                onDelete = onDelete,
                onOpenDetail = onOpenSentenceDetail,
                onOpenSearch = { onNavigate(MainPage.Search) },
                onConfigureCustomCarousel = { onNavigate(MainPage.CustomCarouselSettings) }
            )
            MainPage.Search -> SearchScreen(
                uiState = uiState,
                modifier = Modifier.padding(padding),
                onBack = {
                    onRecordRecentSearch()
                    onNavigate(MainPage.Home)
                },
                onQueryChange = onQueryChange,
                onSearchScopeChange = onSearchScopeChange,
                onSearchSortChange = onSearchSortChange,
                onToggleFavorites = onToggleFavorites,
                onRecordRecentSearch = onRecordRecentSearch,
                onSaveSearchFilter = onSaveSearchFilter,
                onApplySavedSearchFilter = onApplySavedSearchFilter,
                onEdit = onEdit,
                onToggleFavorite = onToggleFavorite,
                onDelete = onDelete,
                onOpenDetail = onOpenSentenceDetail
            )
            MainPage.Sentences -> SentenceManagementScreen(
                uiState = uiState,
                modifier = Modifier.padding(padding),
                onAlbumClick = onOpenAlbum,
                onCreateAlbum = onCreateAlbum,
                onTagManagementClick = { onNavigate(MainPage.TagSentences) },
                onSourceManagementClick = { onNavigate(MainPage.SourceSentences) },
                onReportClick = { onOpenReport(MainPage.Sentences) }
            )
            MainPage.AlbumDetail -> {
                val album = uiState.albums.firstOrNull { it.id == currentAlbumId }
                if (album == null) {
                    SentenceManagementScreen(
                        uiState = uiState,
                        modifier = Modifier.padding(padding),
                        onAlbumClick = onOpenAlbum,
                        onCreateAlbum = onCreateAlbum,
                        onTagManagementClick = { onNavigate(MainPage.TagSentences) },
                        onSourceManagementClick = { onNavigate(MainPage.SourceSentences) },
                        onReportClick = { onOpenReport(MainPage.Sentences) }
                    )
                } else {
                    AlbumDetailScreen(
                        album = album,
                        entries = uiState.allEntries,
                        albums = uiState.albums,
                        albumRefs = uiState.albumRefs,
                        modifier = Modifier.padding(padding),
                        onBack = { onNavigate(MainPage.Sentences) },
                        onRenameAlbum = onRenameAlbum,
                        onUpdateAlbum = onUpdateAlbum,
                        onDeleteAlbum = {
                            onDeleteAlbum(album)
                            onNavigate(MainPage.Sentences)
                        },
                        onAddSentence = onAddSentenceToAlbum,
                        onRemoveSentence = onRemoveSentenceFromAlbum,
                        onMoveSentence = onMoveSentenceToAlbum,
                        onEdit = onEdit,
                        onToggleFavorite = onToggleFavorite,
                        onDelete = onDelete,
                        onOpenDetail = onOpenSentenceDetail
                    )
                }
            }
            MainPage.SentenceDetail -> {
                val entry = uiState.allEntries.firstOrNull { it.id == currentSentenceDetailId }
                if (entry == null) {
                    EmptyState(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp),
                        hasQuery = false
                    )
                } else {
                    SentenceDetailScreen(
                        entry = entry,
                        settings = uiState.personalizationSettings,
                        modifier = Modifier.padding(padding),
                        onBack = { onNavigate(detailReturnPage) },
                        onEdit = { onEdit(entry) },
                        onDelete = {
                            onDelete(entry)
                            onNavigate(detailReturnPage)
                        },
                        onToggleFavorite = { onToggleFavorite(entry) }
                    )
                }
            }
            MainPage.Mine -> MineScreen(
                entries = uiState.allEntries,
                profile = uiState.profile,
                achievementState = achievementState,
                modifier = Modifier.padding(padding),
                onDraftsClick = { onNavigate(MainPage.Drafts) },
                onTrashClick = { onNavigate(MainPage.Trash) },
                onSettingsClick = { onNavigate(MainPage.Settings) },
                onAllSentencesClick = { onNavigate(MainPage.AllSentences) },
                onFavoriteSentencesClick = { onNavigate(MainPage.FavoriteSentences) },
                onUntaggedSentencesClick = { onNavigate(MainPage.UntaggedSentences) },
                onTagSentencesClick = { onNavigate(MainPage.TagSentences) },
                onSourceSentencesClick = { onNavigate(MainPage.SourceSentences) },
                onPersonalizationClick = { onNavigate(MainPage.Personalization) },
                onAboutClick = { onNavigate(MainPage.About) },
                onAchievementWallClick = { onNavigate(MainPage.AchievementWall) },
                onYearReportClick = { onOpenReport(MainPage.Mine) }
            )
            MainPage.AchievementWall -> AchievementWallScreen(
                state = achievementState,
                profile = uiState.profile,
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Mine) }
            )
            MainPage.Drafts -> SentenceListScreen(
                title = "草稿箱",
                entries = uiState.drafts,
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Mine) },
                onEdit = onEdit,
                onToggleFavorite = onToggleFavorite,
                onDelete = onDelete,
                onOpenDetail = onEdit
            )
            MainPage.Trash -> TrashScreen(
                entries = uiState.trash,
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Mine) },
                onDeleteSelected = { selected -> selected.forEach(onDeletePermanently) },
                onEmptyTrash = { onEmptyTrash(uiState.trash) }
            )
            MainPage.Settings -> SettingsScreen(
                modifier = Modifier.padding(padding),
                backupPath = uiState.backupPath,
                onBack = { onNavigate(MainPage.Mine) },
                onAccountClick = { onNavigate(MainPage.AccountSettings) },
                onFeatureIntroClick = { onNavigate(MainPage.FeatureIntro) },
                onFeedbackClick = { onNavigate(MainPage.Feedback) },
                onHelpClick = { onNavigate(MainPage.Help) },
                onDeveloperNoteClick = { onNavigate(MainPage.DeveloperNote) },
                onBackupClick = { onNavigate(MainPage.Backup) },
                onBackupPathClick = { onNavigate(MainPage.BackupPath) },
                onImportBackupClick = { onNavigate(MainPage.ImportBackup) },
                onDataMigrationClick = { onNavigate(MainPage.DataMigrationGuide) },
                onOfflinePrivacyClick = { onNavigate(MainPage.OfflinePrivacy) },
                onSecurityClick = { onNavigate(MainPage.Security) },
                onRemindersClick = { onNavigate(MainPage.Reminders) },
                onCarouselSettingsClick = { onNavigate(MainPage.CarouselSettings) }
            )
            MainPage.AccountSettings -> AccountSettingsScreen(
                modifier = Modifier.padding(padding),
                profile = uiState.profile,
                onBack = { onNavigate(MainPage.Settings) },
                onSave = onProfileSave
            )
            MainPage.AllSentences -> SentenceListScreen(
                title = "全部句子",
                entries = uiState.allEntries,
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Mine) },
                onEdit = onEdit,
                onToggleFavorite = onToggleFavorite,
                onDelete = onDelete,
                onOpenDetail = onOpenSentenceDetail
            )
            MainPage.FavoriteSentences -> SentenceListScreen(
                title = "喜欢句子",
                entries = uiState.allEntries.filter { it.isFavorite },
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Mine) },
                onEdit = onEdit,
                onToggleFavorite = onToggleFavorite,
                onDelete = onDelete,
                onOpenDetail = onOpenSentenceDetail
            )
            MainPage.UntaggedSentences -> SentenceListScreen(
                title = "无标签句子",
                entries = uiState.allEntries.filter { splitTags(it.tags).isEmpty() },
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Mine) },
                onEdit = onEdit,
                onToggleFavorite = onToggleFavorite,
                onDelete = onDelete,
                onOpenDetail = onOpenSentenceDetail
            )
            MainPage.TagSentences -> TagManagementScreen(
                title = "标签管理",
                entries = uiState.allEntries,
                tagOptions = uiState.tagOptions,
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Sentences) },
                onRename = onRenameTag,
                onDelete = onDeleteTag,
                onMerge = onMergeTag,
                onEditSentence = onEdit,
                onToggleFavorite = onToggleFavorite,
                onDeleteSentence = onDelete,
                onOpenSentenceDetail = onOpenSentenceDetail
            )
            MainPage.SourceSentences -> SourceManagementScreen(
                title = "来源管理",
                entries = uiState.allEntries,
                sourceOptions = uiState.sourceOptions,
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Sentences) },
                onRename = onRenameSource,
                onDelete = onDeleteSource,
                onMerge = onMergeSource,
                onEditSentence = onEdit,
                onToggleFavorite = onToggleFavorite,
                onDeleteSentence = onDelete,
                onOpenSentenceDetail = onOpenSentenceDetail
            )
            MainPage.About -> AboutScreen(modifier = Modifier.padding(padding), onBack = { onNavigate(MainPage.Mine) })
            MainPage.FeatureIntro -> FeatureIntroScreen(modifier = Modifier.padding(padding), onBack = { onNavigate(MainPage.Settings) })
            MainPage.Feedback -> FeedbackScreen(modifier = Modifier.padding(padding), onBack = { onNavigate(MainPage.Settings) })
            MainPage.Help -> HelpScreen(modifier = Modifier.padding(padding), onBack = { onNavigate(MainPage.Settings) })
            MainPage.DeveloperNote -> DeveloperNoteScreen(modifier = Modifier.padding(padding), onBack = { onNavigate(MainPage.Settings) })
            MainPage.YearReport -> YearReportScreen(
                entries = uiState.allEntries,
                profile = uiState.profile,
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(reportReturnPage) }
            )
            MainPage.Backup -> BackupScreen(
                modifier = Modifier.padding(padding),
                entries = uiState.allEntries,
                tagOptions = uiState.tagOptions,
                sourceOptions = uiState.sourceOptions,
                backupStatus = uiState.backupStatus,
                backupReminder = uiState.backupReminder,
                onBack = { onNavigate(MainPage.Settings) },
                onBackup = onBackup,
                onBackupReminderEnabledChange = onBackupReminderEnabledChange,
                onBackupReminderDaysChange = onBackupReminderDaysChange,
                onClearBackupStatus = onClearBackupStatus
            )
            MainPage.BackupPath -> BackupPathScreen(
                modifier = Modifier.padding(padding),
                backupPath = uiState.backupPath,
                onBack = { onNavigate(MainPage.Settings) },
                onSave = onBackupPathChange
            )
            MainPage.ImportBackup -> ImportBackupScreen(
                modifier = Modifier.padding(padding),
                importStatus = uiState.importStatus,
                onBack = { onNavigate(MainPage.Settings) },
                onImport = onImportBackup,
                onClearImportStatus = onClearImportStatus
            )
            MainPage.DataMigrationGuide -> DataMigrationGuideScreen(
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Settings) }
            )
            MainPage.OfflinePrivacy -> OfflinePrivacyScreen(
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Settings) }
            )
            MainPage.Security -> SecurityScreen(
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Settings) },
                onAlbumPasswordClick = { onNavigate(MainPage.AlbumPasswordSecurity) }
            )
            MainPage.AlbumPasswordSecurity -> AlbumPasswordSecurityScreen(
                modifier = Modifier.padding(padding),
                albums = uiState.albums,
                onBack = { onNavigate(MainPage.Security) },
                onUpdateAlbum = onUpdateAlbum
            )
            MainPage.Reminders -> RemindersScreen(
                modifier = Modifier.padding(padding),
                settings = uiState.reminderSettings,
                onBack = { onNavigate(MainPage.Settings) },
                onAnniversaryEnabledChange = onAnniversaryReminderEnabledChange,
                onFestivalEnabledChange = onFestivalReminderEnabledChange,
                onBirthdayEnabledChange = onBirthdayReminderEnabledChange
            )
            MainPage.Personalization -> PersonalizationScreen(
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Mine) },
                onThemeClick = { onNavigate(MainPage.ThemeSettings) },
                onTemplateClick = { onNavigate(MainPage.TemplateSettings) },
                onFontClick = { onNavigate(MainPage.FontSettings) },
                onCarouselClick = { onNavigate(MainPage.CarouselSettings) }
            )
            MainPage.ThemeSettings -> ThemeSettingsScreen(
                modifier = Modifier.padding(padding),
                settings = uiState.personalizationSettings,
                onBack = { onNavigate(MainPage.Personalization) },
                onThemeSelect = onThemeSelect,
                onSaturationChange = onThemeSaturationChange,
                onTransparencyChange = onThemeTransparencyChange
            )
            MainPage.TemplateSettings -> TemplateSettingsScreen(
                modifier = Modifier.padding(padding),
                onBack = { onNavigate(MainPage.Personalization) },
                onSentenceTemplateClick = { onNavigate(MainPage.SentenceTemplateSettings) }
            )
            MainPage.SentenceTemplateSettings -> SentenceTemplateSettingsScreen(
                modifier = Modifier.padding(padding),
                settings = uiState.personalizationSettings,
                onBack = { onNavigate(MainPage.TemplateSettings) },
                onTemplateSelect = onSentenceTemplateSelect
            )
            MainPage.FontSettings -> FontSettingsScreen(
                modifier = Modifier.padding(padding),
                settings = uiState.personalizationSettings,
                onBack = { onNavigate(MainPage.Personalization) },
                onFontChange = onDetailFontChange
            )
            MainPage.CarouselSettings -> CarouselSettingsScreen(
                modifier = Modifier.padding(padding),
                entries = uiState.allEntries,
                settings = uiState.homeCarouselSettings,
                onBack = { onNavigate(MainPage.Personalization) },
                onIntervalChange = onCarouselAutoIntervalChange,
                onFavoriteClick = { onNavigate(MainPage.FavoriteCarouselSettings) },
                onRecentClick = { onNavigate(MainPage.RecentCarouselSettings) },
                onCustomClick = { onNavigate(MainPage.CustomCarouselSettings) }
            )
            MainPage.FavoriteCarouselSettings -> AutoCarouselDetailScreen(
                modifier = Modifier.padding(padding),
                title = "收藏卡片",
                subtitle = "首页收藏句子轮播会自动展示最近收藏的句子。",
                entries = uiState.allEntries.filter { it.isFavorite }.take(8),
                onBack = { onNavigate(MainPage.CarouselSettings) }
            )
            MainPage.RecentCarouselSettings -> AutoCarouselDetailScreen(
                modifier = Modifier.padding(padding),
                title = "最近创建",
                subtitle = "首页最近创建轮播固定展示最新发布的 8 条句子。",
                entries = uiState.allEntries.sortedByDescending { it.createdAt }.take(8),
                onBack = { onNavigate(MainPage.CarouselSettings) }
            )
            MainPage.CustomCarouselSettings -> CustomCarouselSettingsScreen(
                modifier = Modifier.padding(padding),
                entries = uiState.allEntries,
                settings = uiState.homeCarouselSettings,
                onBack = { onNavigate(MainPage.CarouselSettings) },
                onEnabledChange = onCustomCarouselEnabledChange,
                onTitleChange = onCustomCarouselTitleChange,
                onSelectedIdsChange = onCustomCarouselSentenceIdsChange
            )
        }
    }
}
}

@Composable
private fun HomeScreen(
    uiState: SuJianUiState,
    modifier: Modifier = Modifier,
    onEdit: (SentenceEntry) -> Unit,
    onToggleFavorite: (SentenceEntry) -> Unit,
    onDelete: (SentenceEntry) -> Unit,
    onOpenDetail: (SentenceEntry) -> Unit,
    onOpenSearch: () -> Unit,
    onConfigureCustomCarousel: () -> Unit
) {
    val recentEntries = remember(uiState.allEntries) {
        uiState.allEntries.sortedByDescending { it.createdAt }.take(8)
    }
    val customEntries = remember(uiState.allEntries, uiState.homeCarouselSettings) {
        val byId = uiState.allEntries.associateBy { it.id }
        uiState.homeCarouselSettings.customSentenceIds.mapNotNull(byId::get)
    }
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
            HomeSearchBar(onClick = onOpenSearch)
        }

        item {
            SentenceCarousel(
                title = "收藏句子",
                entries = uiState.allEntries.filter { it.isFavorite }.take(8),
                emptyText = "收藏句子后，会在这里轮播展示",
                intervalSeconds = uiState.homeCarouselSettings.autoIntervalSeconds,
                onOpenDetail = onOpenDetail
            )
        }

        item {
            SentenceCarousel(
                title = "最近创建",
                entries = recentEntries,
                emptyText = "新建句子后，会在这里展示最近 8 条",
                intervalSeconds = uiState.homeCarouselSettings.autoIntervalSeconds,
                onOpenDetail = onOpenDetail
            )
        }

        if (uiState.homeCarouselSettings.customEnabled) {
            item {
                SentenceCarousel(
                    title = uiState.homeCarouselSettings.customTitle,
                    entries = customEntries,
                    emptyText = "去设置里选择要展示的句子卡片",
                    actionText = "设置",
                    onAction = onConfigureCustomCarousel,
                    intervalSeconds = uiState.homeCarouselSettings.autoIntervalSeconds,
                    onOpenDetail = onOpenDetail
                )
            }
        }
    }
}

@Composable
private fun HomeSearchBar(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                "搜索句子、标签、来源和备注",
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Text("筛选", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun SentenceCarousel(
    title: String,
    entries: List<SentenceEntry>,
    emptyText: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    intervalSeconds: Int,
    onOpenDetail: (SentenceEntry) -> Unit
) {
    var index by remember(entries.map { it.id }) { mutableStateOf(0) }
    val current = entries.getOrNull(index.coerceAtMost((entries.size - 1).coerceAtLeast(0)))
    LaunchedEffect(entries.map { it.id }, index, intervalSeconds) {
        if (entries.size > 1) {
            delay(intervalSeconds.coerceIn(3, 60) * 1000L)
            index = if (index >= entries.lastIndex) 0 else index + 1
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (actionText != null && onAction != null) {
                TextButton(onClick = onAction) { Text(actionText) }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.82f))
        ) {
            if (current == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(emptyText, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                HomeCarouselCard(entry = current, modifier = Modifier.fillMaxSize().clickable { onOpenDetail(current) })
                if (entries.size > 1) {
                    IconButton(
                        onClick = { index = if (index <= 0) entries.lastIndex else index - 1 },
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "上一张", tint = Color.White)
                    }
                    IconButton(
                        onClick = { index = if (index >= entries.lastIndex) 0 else index + 1 },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "下一张", tint = Color.White)
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val dotCount = entries.size.coerceAtLeast(1)
            repeat(dotCount) { dot ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(if (dot == index && entries.isNotEmpty()) 8.dp else 6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (dot == index && entries.isNotEmpty()) Color.White else Color(0xFFB8B2AA))
                )
            }
        }
    }
}

@Composable
private fun HomeCarouselCard(entry: SentenceEntry, modifier: Modifier = Modifier) {
    val sentenceFont = LocalSentenceFontFamily.current
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = entry.body,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            fontFamily = sentenceFont,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis
        )
        SentenceCardMetaLine(entry = entry)
        Text(
            text = formatDate(entry.createdAt),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SearchScreen(
    uiState: SuJianUiState,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearchScopeChange: (SearchScope) -> Unit,
    onSearchSortChange: (SearchSort) -> Unit,
    onToggleFavorites: () -> Unit,
    onRecordRecentSearch: () -> Unit,
    onSaveSearchFilter: () -> Unit,
    onApplySavedSearchFilter: (SavedSearchFilter) -> Unit,
    onEdit: (SentenceEntry) -> Unit,
    onToggleFavorite: (SentenceEntry) -> Unit,
    onDelete: (SentenceEntry) -> Unit,
    onOpenDetail: (SentenceEntry) -> Unit
) {
    BackHandler(onBack = onBack)
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text("搜索") },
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
            item {
                SearchAssistSection(
                    uiState = uiState,
                    onQueryChange = onQueryChange,
                    onSearchScopeChange = onSearchScopeChange,
                    onSearchSortChange = onSearchSortChange,
                    onRecordRecentSearch = onRecordRecentSearch,
                    onSaveSearchFilter = onSaveSearchFilter,
                    onApplySavedSearchFilter = onApplySavedSearchFilter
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
                        onDelete = { onDelete(entry) },
                        onOpenDetail = {
                            onRecordRecentSearch()
                            onOpenDetail(entry)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchAssistSection(
    uiState: SuJianUiState,
    onQueryChange: (String) -> Unit,
    onSearchScopeChange: (SearchScope) -> Unit,
    onSearchSortChange: (SearchSort) -> Unit,
    onRecordRecentSearch: () -> Unit,
    onSaveSearchFilter: () -> Unit,
    onApplySavedSearchFilter: (SavedSearchFilter) -> Unit
) {
    val popularTags = remember(uiState.allEntries) {
        uiState.allEntries
            .flatMap { parseTags(it.tags, it.tagCategories).map { tag -> tag.name } }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(10)
            .map { it.key }
    }
    var sortExpanded by remember { mutableStateOf(false) }

    SectionCard(title = "搜索条件") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (uiState.query.isNotBlank()) {
                AssistChip(onClick = {}, label = { Text("关键词：${uiState.query}") })
            }
            AssistChip(onClick = {}, label = { Text("范围：${uiState.searchScope.label}") })
            AssistChip(onClick = {}, label = { Text("排序：${uiState.searchSort.label}") })
            if (uiState.favoritesOnly) {
                AssistChip(onClick = {}, label = { Text("只看收藏") })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                OutlinedButton(onClick = { sortExpanded = true }, shape = RoundedCornerShape(8.dp)) {
                    Text(uiState.searchSort.label)
                    Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                    SearchSort.entries.forEach { sort ->
                        DropdownMenuItem(
                            text = { Text(sort.label) },
                            onClick = {
                                onSearchSortChange(sort)
                                sortExpanded = false
                            }
                        )
                    }
                }
            }
            OutlinedButton(onClick = onSaveSearchFilter, shape = RoundedCornerShape(8.dp)) {
                Icon(Icons.Default.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("保存筛选")
            }
        }
        if (uiState.recentSearches.isNotEmpty()) {
            Text("最近搜索", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.recentSearches.forEach { item ->
                    AssistChip(
                        onClick = {
                            onQueryChange(item)
                            onSearchScopeChange(SearchScope.All)
                            onRecordRecentSearch()
                        },
                        label = { Text(item) }
                    )
                }
            }
        }
        if (popularTags.isNotEmpty()) {
            Text("热门标签", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                popularTags.forEach { tag ->
                    FilterChip(
                        selected = uiState.searchScope == SearchScope.Tags && uiState.query == tag,
                        onClick = {
                            onQueryChange(tag)
                            onSearchScopeChange(SearchScope.Tags)
                        },
                        label = { Text(tag) }
                    )
                }
            }
        }
        if (uiState.savedSearchFilters.isNotEmpty()) {
            Text("已保存筛选", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.savedSearchFilters.forEach { filter ->
                    AssistChip(onClick = { onApplySavedSearchFilter(filter) }, label = { Text(filter.name) })
                }
            }
        }
    }
}

@Composable
private fun ManagementActionSection(
    tagCount: Int,
    sourceCount: Int,
    onTagManagementClick: () -> Unit,
    onSourceManagementClick: () -> Unit,
    onReportClick: () -> Unit
) {
    SectionCard(title = "管理") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ManagementActionButton(
                    title = "标签管理",
                    subtitle = "$tagCount 个标签",
                    icon = { Icon(Icons.Default.Label, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    onClick = onTagManagementClick
                )
                ManagementActionButton(
                    title = "来源管理",
                    subtitle = "$sourceCount 个来源",
                    icon = { Icon(Icons.Default.LibraryBooks, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    onClick = onSourceManagementClick
                )
            }
            ManagementActionButton(
                title = "报告中心",
                subtitle = "周报、月报、年报",
                icon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                onClick = onReportClick
            )
        }
    }
}

@Composable
private fun ManagementActionButton(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            icon()
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SentenceStatisticsPanel(entries: List<SentenceEntry>) {
    val total = entries.size
    val tagged = entries.count { splitTags(it.tags).isNotEmpty() }
    val untagged = total - tagged
    val tagItems = remember(entries) {
        val counts = entries
            .flatMap { parseTags(it.tags, it.tagCategories) }
            .groupingBy { it.name }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
        val withUntagged = counts + if (untagged > 0) listOf("未打标签" to untagged) else emptyList()
        withUntagged.take(6).let { list ->
            list + List((6 - list.size).coerceAtLeast(0)) { "暂无标签" to 0 }
        }
    }
    val sourceItems = remember(entries) {
        entries
            .groupingBy { entry -> entry.sourceCategory.ifBlank { if (entry.source.isBlank()) "未标来源" else "未分类" } }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
            .ifEmpty { listOf("暂无来源" to 0) }
            .take(6)
            .mapIndexed { index, item -> ChartSlice(item.first, item.second, brightChartColors[index % brightChartColors.size]) }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Category, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(
                        "标签统计",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    "共 $total 条｜已标 $tagged｜未标 $untagged",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                tagItems.chunked(2).forEachIndexed { rowIndex, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEachIndexed { columnIndex, item ->
                            FlatTagStatCard(
                                title = item.first,
                                value = item.second,
                                color = statColors[(rowIndex * 2 + columnIndex) % statColors.size],
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(250.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.LibraryBooks, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(
                        "来源统计",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                InteractiveDonutChart(items = sourceItems, modifier = Modifier.fillMaxWidth().height(150.dp))
                SourceLegend(items = sourceItems)
            }
        }
    }
}

@Composable
private fun FlatTagStatCard(
    title: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(value.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagStatisticsSection(entries: List<SentenceEntry>, modifier: Modifier = Modifier) {
    val total = entries.size
    val tagged = entries.count { splitTags(it.tags).isNotEmpty() }
    val untagged = total - tagged
    val categoryCounts = entries
        .flatMap { parseTags(it.tags, it.tagCategories) }
        .groupingBy { it.category }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }

    SectionCard(title = "句子标签统计", modifier = modifier, leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) }) {
        Text(
            text = "共统计 $total 个句子｜已打标签 $tagged 个｜未打标签 $untagged 个",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "已标 $tagged｜未标 $untagged",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val cards = (categoryCounts + if (untagged > 0) listOf("未打标签" to untagged) else emptyList()).ifEmpty {
                listOf("暂无标签" to 0)
            }
            cards.take(6).forEachIndexed { index, item ->
                StatisticMiniCard(
                    title = item.first,
                    value = item.second,
                    percent = if (total == 0) 0 else (item.second * 100f / total).roundToInt(),
                    color = statColors[index % statColors.size],
                    compact = true
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SourceStatisticsSection(entries: List<SentenceEntry>, modifier: Modifier = Modifier) {
    val total = entries.size
    val totalWords = entries.sumOf { it.body.length }
    val sourceCounts = entries
        .groupingBy { entry -> entry.sourceCategory.ifBlank { if (entry.source.isBlank()) "未标来源" else "未分类" } }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }
    val chartItems = sourceCounts.ifEmpty { listOf("暂无来源" to 0) }.take(5)

    SectionCard(title = "句子来源统计", modifier = modifier, leadingIcon = { Icon(Icons.Default.LibraryBooks, contentDescription = null) }) {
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
        }
        if (false) {
        Text(
            text = "当前月份新建句子分布｜共检测到 $total 条记录",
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

}

@Composable
private fun CurrentMonthHeatmapSection(entries: List<SentenceEntry>) {
    val context = LocalContext.current
    SectionCard(title = "本月热力图", leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val count = currentMonthHeatmap(entries).dayCounts.values.sum()
                    Toast.makeText(context, "本月共新增 $count 条句子", Toast.LENGTH_SHORT).show()
                }
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            CurrentMonthHeatmap(entries = entries)
        }
    }
}

@Composable
private fun SentenceManagementScreen(
    uiState: SuJianUiState,
    modifier: Modifier = Modifier,
    onAlbumClick: (AlbumEntry) -> Unit,
    onCreateAlbum: (String) -> Unit,
    onTagManagementClick: () -> Unit,
    onSourceManagementClick: () -> Unit,
    onReportClick: () -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    if (showCreateDialog) {
        AlbumNameDialog(
            title = "新建专辑",
            initialName = "",
            confirmText = "保存",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreateAlbum(name)
                showCreateDialog = false
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("句子", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "统计、专辑和句子归档都在这里管理",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            ManagementActionSection(
                tagCount = uiState.tagOptions.size,
                sourceCount = uiState.sourceOptions.size,
                onTagManagementClick = onTagManagementClick,
                onSourceManagementClick = onSourceManagementClick,
                onReportClick = onReportClick
            )
        }
        item {
            SentenceStatisticsPanel(entries = uiState.allEntries)
        }
        item { CurrentMonthHeatmapSection(entries = uiState.allEntries) }
        item {
            AlbumsSection(
                summaries = uiState.albumSummaries,
                onCreate = { showCreateDialog = true },
                onAlbumClick = onAlbumClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TagManagementScreen(
    title: String = "标签管理",
    entries: List<SentenceEntry>,
    tagOptions: List<TagItem>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onRename: (TagItem, TagItem) -> Unit,
    onDelete: (TagItem) -> Unit,
    onMerge: (TagItem, TagItem) -> Unit,
    onEditSentence: (SentenceEntry) -> Unit,
    onToggleFavorite: (SentenceEntry) -> Unit,
    onDeleteSentence: (SentenceEntry) -> Unit,
    onOpenSentenceDetail: (SentenceEntry) -> Unit
) {
    var selectedTag by remember { mutableStateOf<TagItem?>(null) }
    var editingTag by remember { mutableStateOf<TagItem?>(null) }
    var deletingTag by remember { mutableStateOf<TagItem?>(null) }
    var mergingTag by remember { mutableStateOf<TagItem?>(null) }
    val counts = remember(entries) {
        entries.flatMap { parseTags(it.tags, it.tagCategories) }
            .groupingBy { tagKey(it) }
            .eachCount()
    }
    val items = remember(tagOptions, counts) {
        tagOptions.distinctBy { tagKey(it) }.sortedWith(compareBy<TagItem> { it.category }.thenBy { it.name })
    }

    selectedTag?.let { tag ->
        SentenceListScreen(
            title = "${tag.name} · ${counts[tagKey(tag)] ?: 0} 条",
            entries = entries.filter { entry -> parseTags(entry.tags, entry.tagCategories).any { it == tag } },
            modifier = modifier,
            onBack = { selectedTag = null },
            onEdit = onEditSentence,
            onToggleFavorite = onToggleFavorite,
            onDelete = onDeleteSentence,
            onOpenDetail = onOpenSentenceDetail
        )
        return
    }

    editingTag?.let { tag ->
        TagEditDialog(
            title = "编辑标签",
            initial = tag,
            onDismiss = { editingTag = null },
            onConfirm = { updated ->
                onRename(tag, updated)
                editingTag = null
            }
        )
    }
    deletingTag?.let { tag ->
        ConfirmDeleteDialog(
            title = "删除标签",
            text = "会从 ${counts[tagKey(tag)] ?: 0} 条句子中移除“${tag.name}”。",
            onDismiss = { deletingTag = null },
            onConfirm = {
                onDelete(tag)
                deletingTag = null
            }
        )
    }
    mergingTag?.let { from ->
        MergeTargetDialog(
            title = "合并标签",
            options = items.filter { it != from },
            label = { "${it.category} · ${it.name}" },
            onDismiss = { mergingTag = null },
            onSelected = { target ->
                onMerge(from, target)
                mergingTag = null
            }
        )
    }

    ManagementListScaffold(
        title = title,
        modifier = modifier,
        onBack = onBack
    ) {
        items(items, key = { tagKey(it) }) { tag ->
            ManagementListRow(
                title = tag.name,
                subtitle = "${tag.category} · ${counts[tagKey(tag)] ?: 0} 条句子",
                onView = { selectedTag = tag },
                onEdit = { editingTag = tag },
                onMerge = { mergingTag = tag },
                onDelete = { deletingTag = tag }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SourceManagementScreen(
    title: String = "来源管理",
    entries: List<SentenceEntry>,
    sourceOptions: List<SourceItem>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onRename: (SourceItem, SourceItem) -> Unit,
    onDelete: (SourceItem) -> Unit,
    onMerge: (SourceItem, SourceItem) -> Unit,
    onEditSentence: (SentenceEntry) -> Unit,
    onToggleFavorite: (SentenceEntry) -> Unit,
    onDeleteSentence: (SentenceEntry) -> Unit,
    onOpenSentenceDetail: (SentenceEntry) -> Unit
) {
    var selectedSource by remember { mutableStateOf<SourceItem?>(null) }
    var editingSource by remember { mutableStateOf<SourceItem?>(null) }
    var deletingSource by remember { mutableStateOf<SourceItem?>(null) }
    var mergingSource by remember { mutableStateOf<SourceItem?>(null) }
    val counts = remember(entries) {
        entries.filter { it.source.isNotBlank() }
            .groupingBy { sourceKey(it.source, it.sourceCategory) }
            .eachCount()
    }
    val items = remember(sourceOptions, counts) {
        sourceOptions.distinctBy { sourceKey(it.name, it.category) }.sortedWith(compareBy<SourceItem> { it.category }.thenBy { it.name })
    }

    selectedSource?.let { source ->
        SentenceListScreen(
            title = "${source.name} · ${counts[sourceKey(source.name, source.category)] ?: 0} 条",
            entries = entries.filter { it.source == source.name && it.sourceCategory == source.category },
            modifier = modifier,
            onBack = { selectedSource = null },
            onEdit = onEditSentence,
            onToggleFavorite = onToggleFavorite,
            onDelete = onDeleteSentence,
            onOpenDetail = onOpenSentenceDetail
        )
        return
    }

    editingSource?.let { source ->
        SourceEditDialog(
            title = "编辑来源",
            initial = source,
            onDismiss = { editingSource = null },
            onConfirm = { updated ->
                onRename(source, updated)
                editingSource = null
            }
        )
    }
    deletingSource?.let { source ->
        ConfirmDeleteDialog(
            title = "删除来源",
            text = "会清空 ${counts[sourceKey(source.name, source.category)] ?: 0} 条句子的来源。",
            onDismiss = { deletingSource = null },
            onConfirm = {
                onDelete(source)
                deletingSource = null
            }
        )
    }
    mergingSource?.let { from ->
        MergeTargetDialog(
            title = "合并来源",
            options = items.filter { it != from },
            label = { "${it.category} · ${it.name}" },
            onDismiss = { mergingSource = null },
            onSelected = { target ->
                onMerge(from, target)
                mergingSource = null
            }
        )
    }

    ManagementListScaffold(
        title = title,
        modifier = modifier,
        onBack = onBack
    ) {
        items(items, key = { sourceKey(it.name, it.category) }) { source ->
            ManagementListRow(
                title = source.name,
                subtitle = "${source.category} · ${counts[sourceKey(source.name, source.category)] ?: 0} 条句子",
                onView = { selectedSource = source },
                onEdit = { editingSource = source },
                onMerge = { mergingSource = source },
                onDelete = { deletingSource = source }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManagementListScaffold(
    title: String,
    modifier: Modifier,
    onBack: () -> Unit,
    content: LazyListScope.() -> Unit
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
private fun ManagementListRow(
    title: String,
    subtitle: String,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onMerge: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Label, contentDescription = null)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactManageButton(text = "查看", onClick = onView, modifier = Modifier.weight(1f))
                CompactManageButton(text = "编辑", onClick = onEdit, modifier = Modifier.weight(1f))
                CompactManageButton(text = "合并", onClick = onMerge, modifier = Modifier.weight(1f))
                CompactManageButton(text = "删除", onClick = onDelete, modifier = Modifier.weight(1f), tonal = false)
            }
        }
    }
}

@Composable
private fun CompactManageButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tonal: Boolean = true
) {
    val content: @Composable RowScope.() -> Unit = {
        Text(
            text,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
            textAlign = TextAlign.Center
        )
    }
    val buttonModifier = modifier
        .height(40.dp)
        .defaultMinSize(minWidth = 1.dp, minHeight = 40.dp)
    if (tonal) {
        OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 0.dp),
            content = content
        )
    } else {
        TextButton(
            onClick = onClick,
            modifier = buttonModifier,
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 0.dp),
            content = content
        )
    }
}

@Composable
private fun TagEditDialog(
    title: String,
    initial: TagItem,
    onDismiss: () -> Unit,
    onConfirm: (TagItem) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial.name) }
    var category by remember(initial) { mutableStateOf(initial.category) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("标签名") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("类别") })
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(TagItem(name.trim(), category.trim().ifBlank { initial.category })) }, enabled = name.isNotBlank(), shape = RoundedCornerShape(8.dp)) {
                Text("保存")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun SourceEditDialog(
    title: String,
    initial: SourceItem,
    onDismiss: () -> Unit,
    onConfirm: (SourceItem) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial.name) }
    var category by remember(initial) { mutableStateOf(initial.category) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("来源名") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("类别") })
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(SourceItem(name.trim(), category.trim().ifBlank { initial.category })) }, enabled = name.isNotBlank(), shape = RoundedCornerShape(8.dp)) {
                Text("保存")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun ConfirmDeleteDialog(
    title: String,
    text: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { Button(onClick = onConfirm, shape = RoundedCornerShape(8.dp)) { Text("删除") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun <T> MergeTargetDialog(
    title: String,
    options: List<T>,
    label: (T) -> String,
    onDismiss: () -> Unit,
    onSelected: (T) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.ifEmpty { emptyList() }.forEach { item ->
                    OutlinedButton(onClick = { onSelected(item) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                        Text(label(item))
                    }
                }
                if (options.isEmpty()) {
                    Text("暂无可合并目标", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun AlbumsSection(
    summaries: List<AlbumSummary>,
    onCreate: () -> Unit,
    onAlbumClick: (AlbumEntry) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LibraryBooks, contentDescription = null)
                Text(
                    "我的专辑",
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onCreate) {
                    Icon(Icons.Default.Add, contentDescription = "新建专辑")
                }
            }

            if (summaries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    Text("还没有专辑", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    summaries.forEach { summary ->
                        AlbumRow(summary = summary, onClick = { onAlbumClick(summary.album) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumRow(summary: AlbumSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AlbumCover(album = summary.album, modifier = Modifier.size(58.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(summary.album.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${summary.sentenceCount} 条句子",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlbumDetailScreen(
    album: AlbumEntry,
    entries: List<SentenceEntry>,
    albums: List<AlbumEntry>,
    albumRefs: List<AlbumSentenceCrossRef>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onRenameAlbum: (AlbumEntry, String) -> Unit,
    onUpdateAlbum: (AlbumEntry) -> Unit,
    onDeleteAlbum: () -> Unit,
    onAddSentence: (Long, Long) -> Unit,
    onRemoveSentence: (Long, Long) -> Unit,
    onMoveSentence: (Long, Long, Long) -> Unit,
    onEdit: (SentenceEntry) -> Unit,
    onToggleFavorite: (SentenceEntry) -> Unit,
    onDelete: (SentenceEntry) -> Unit,
    onOpenDetail: (SentenceEntry) -> Unit
) {
    val context = LocalContext.current
    var showRenameDialog by remember(album.id, album.name) { mutableStateOf(false) }
    var showDeleteConfirm by remember(album.id) { mutableStateOf(false) }
    var showAddDialog by remember(album.id) { mutableStateOf(false) }
    var showEditDialog by remember(album.id, album.name, album.description, album.coverUri, album.sortMode, album.isPrivate) {
        mutableStateOf(false)
    }
    var batchMode by remember(album.id) { mutableStateOf<AlbumBatchMode?>(null) }
    var selectedBatchIds by remember(album.id) { mutableStateOf(emptySet<Long>()) }
    var showBatchMoveTargetDialog by remember(album.id) { mutableStateOf(false) }
    var albumNeedingPrivatePassword by remember(album.id) { mutableStateOf<AlbumEntry?>(null) }
    var showPrivatePasswordChange by remember(album.id) { mutableStateOf(false) }
    var movingEntry by remember(album.id) { mutableStateOf<SentenceEntry?>(null) }

    val sentenceIds = remember(album.id, albumRefs) {
        albumRefs.filter { it.albumId == album.id }.map { it.sentenceId }.toSet()
    }
    val albumEntries = remember(entries, sentenceIds) { entries.filter { it.id in sentenceIds } }
    val selectedAlbumEntries = remember(albumEntries, selectedBatchIds) {
        albumEntries.filter { it.id in selectedBatchIds }
    }
    val targetAlbums = remember(albums, album.id) { albums.filter { it.id != album.id } }

    if (showRenameDialog) {
        AlbumNameDialog(
            title = "编辑专辑名称",
            initialName = album.name,
            confirmText = "保存",
            onDismiss = { showRenameDialog = false },
            onConfirm = { name ->
                onRenameAlbum(album, name)
                showRenameDialog = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除专辑？") },
            text = { Text("只会删除专辑和归档关系，不会删除句子本身。") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteAlbum()
                }) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
            }
        )
    }

    if (showAddDialog) {
        AddSentencesToAlbumDialog(
            album = album,
            entries = entries,
            selectedIds = sentenceIds,
            onDismiss = { showAddDialog = false },
            onAdd = { sentenceId -> onAddSentence(album.id, sentenceId) }
        )
    }

    if (showEditDialog) {
        AlbumEditDialog(
            album = album,
            sentenceCount = albumEntries.size,
            targetAlbums = targetAlbums,
            onDismiss = { showEditDialog = false },
            onConfirm = { updated ->
                val normalized = if (!updated.isPrivate) {
                    updated.copy(privatePasswordHash = "")
                } else {
                    updated
                }
                if (normalized.isPrivate && normalized.privatePasswordHash.isBlank()) {
                    albumNeedingPrivatePassword = normalized
                } else {
                    onUpdateAlbum(normalized)
                    if (normalized.isPrivate && !album.isPrivate) {
                        Toast.makeText(context, "私密专辑设置成功", Toast.LENGTH_SHORT).show()
                    }
                    showEditDialog = false
                }
            },
            onDeleteAlbum = {
                showEditDialog = false
                showDeleteConfirm = true
            },
            onBatchRemove = {
                showEditDialog = false
                batchMode = AlbumBatchMode.Remove
                selectedBatchIds = emptySet()
            },
            onBatchMove = {
                showEditDialog = false
                batchMode = AlbumBatchMode.Move
                selectedBatchIds = emptySet()
            }
        )
    }

    albumNeedingPrivatePassword?.let { targetAlbum ->
        AlbumPasswordSetDialog(
            title = "设置专辑密码",
            confirmText = "确定",
            onDismiss = { albumNeedingPrivatePassword = null },
            onConfirm = { password ->
                onUpdateAlbum(targetAlbum.copy(isPrivate = true, privatePasswordHash = hashPrivatePassword(password)))
                albumNeedingPrivatePassword = null
                showEditDialog = false
                Toast.makeText(context, "私密专辑设置成功", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showPrivatePasswordChange) {
        AlbumPasswordSetDialog(
            title = "修改专辑密码",
            confirmText = "保存",
            onDismiss = { showPrivatePasswordChange = false },
            onConfirm = { password ->
                onUpdateAlbum(album.copy(isPrivate = true, privatePasswordHash = hashPrivatePassword(password)))
                showPrivatePasswordChange = false
                Toast.makeText(context, "专辑密码已更新", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showBatchMoveTargetDialog) {
        AlertDialog(
            onDismissRequest = { showBatchMoveTargetDialog = false },
            title = { Text("移动到专辑") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    targetAlbums.forEach { targetAlbum ->
                        OutlinedButton(
                            onClick = {
                                selectedAlbumEntries.forEach { entry ->
                                    onMoveSentence(album.id, targetAlbum.id, entry.id)
                                }
                                selectedBatchIds = emptySet()
                                batchMode = null
                                showBatchMoveTargetDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(targetAlbum.name)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showBatchMoveTargetDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    movingEntry?.let { entry ->
        MoveSentenceDialog(
            entry = entry,
            currentAlbum = album,
            albums = albums,
            onDismiss = { movingEntry = null },
            onMove = { targetAlbum ->
                onMoveSentence(album.id, targetAlbum.id, entry.id)
                movingEntry = null
            }
        )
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
                title = { Text(album.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                actions = {},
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AlbumHeaderCard(
                    album = album,
                    sentenceCount = albumEntries.size,
                    updatedText = formatDate(album.updatedAt),
                    onAddSentence = { showAddDialog = true },
                    onEditAlbum = { showEditDialog = true },
                    onPrivateClick = { showPrivatePasswordChange = true }
                )
            }
            if (batchMode != null) {
                item {
                    SectionCard(title = if (batchMode == AlbumBatchMode.Remove) "批量移除" else "批量移动到") {
                        Text(
                            "已选择 ${selectedAlbumEntries.size} 条句子。请先勾选需要处理的句子，再执行操作。",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    batchMode = null
                                    selectedBatchIds = emptySet()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("取消")
                            }
                            Button(
                                onClick = {
                                    if (batchMode == AlbumBatchMode.Remove) {
                                        selectedAlbumEntries.forEach { entry ->
                                            onRemoveSentence(album.id, entry.id)
                                        }
                                        selectedBatchIds = emptySet()
                                        batchMode = null
                                    } else {
                                        showBatchMoveTargetDialog = true
                                    }
                                },
                                enabled = selectedAlbumEntries.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (batchMode == AlbumBatchMode.Remove) "移除所选" else "选择专辑")
                            }
                        }
                    }
                }
            }

            if (albumEntries.isEmpty()) {
                item {
                    EmptyState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        hasQuery = false
                    )
                }
            } else {
                items(albumEntries, key = { it.id }) { entry ->
                    AlbumSentenceCard(
                        entry = entry,
                        canMove = albums.any { it.id != album.id },
                        selectionMode = batchMode != null,
                        selected = entry.id in selectedBatchIds,
                        onSelectedChange = { checked ->
                            selectedBatchIds = if (checked) {
                                selectedBatchIds + entry.id
                            } else {
                                selectedBatchIds - entry.id
                            }
                        },
                        onEdit = { onEdit(entry) },
                        onToggleFavorite = { onToggleFavorite(entry) },
                        onDelete = { onDelete(entry) },
                        onOpenDetail = { onOpenDetail(entry) },
                        onRemove = { onRemoveSentence(album.id, entry.id) },
                        onMove = { movingEntry = entry }
                    )
                }
            }
        }
    }
}

private enum class AlbumBatchMode {
    Remove,
    Move
}

@Composable
private fun AlbumSentenceCard(
    entry: SentenceEntry,
    canMove: Boolean,
    selectionMode: Boolean,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onOpenDetail: () -> Unit,
    onRemove: () -> Unit,
    onMove: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (selectionMode) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(checked = selected, onCheckedChange = onSelectedChange)
                Box(modifier = Modifier.weight(1f)) {
                    SentenceCard(entry = entry, onEdit = onEdit, onToggleFavorite = onToggleFavorite, onDelete = onDelete, onOpenDetail = onOpenDetail)
                }
            }
        } else {
            SentenceCard(entry = entry, onEdit = onEdit, onToggleFavorite = onToggleFavorite, onDelete = onDelete, onOpenDetail = onOpenDetail)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onRemove,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("移出专辑")
            }
            OutlinedButton(
                onClick = onMove,
                enabled = canMove,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("移动到")
            }
        }
        }
    }
}

@Composable
private fun AlbumNameDialog(
    title: String,
    initialName: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    val trimmed = name.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(24) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("专辑名称") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(trimmed) }, enabled = trimmed.isNotBlank()) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun AddSentencesToAlbumDialog(
    album: AlbumEntry,
    entries: List<SentenceEntry>,
    selectedIds: Set<Long>,
    onDismiss: () -> Unit,
    onAdd: (Long) -> Unit
) {
    var query by remember(album.id) { mutableStateOf("") }
    val filtered = remember(entries, selectedIds, query) {
        entries
            .filter { it.id !in selectedIds }
            .filter { query.isBlank() || it.body.contains(query, ignoreCase = true) || it.tags.contains(query, ignoreCase = true) || it.source.contains(query, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("加入句子") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("搜索句子、标签或来源") },
                    singleLine = true
                )
                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("没有可加入的句子", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filtered, key = { it.id }) { entry ->
                            SelectableSentenceRow(
                                entry = entry,
                                actionText = "加入",
                                onClick = { onAdd(entry.id) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("完成") }
        }
    )
}

@Composable
private fun MoveSentenceDialog(
    entry: SentenceEntry,
    currentAlbum: AlbumEntry,
    albums: List<AlbumEntry>,
    onDismiss: () -> Unit,
    onMove: (AlbumEntry) -> Unit
) {
    val targets = albums.filter { it.id != currentAlbum.id }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("移动到") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    entry.body,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                targets.forEach { album ->
                    MenuRow(
                        icon = Icons.Default.LibraryBooks,
                        title = album.name,
                        subtitle = "移动到这个专辑",
                        onClick = { onMove(album) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun SelectableSentenceRow(
    entry: SentenceEntry,
    actionText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(entry.body, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    entry.source.ifBlank { formatDate(entry.createdAt) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(onClick = onClick) { Text(actionText) }
        }
    }
}

@Composable
private fun MineScreen(
    entries: List<SentenceEntry>,
    profile: UserProfile,
    achievementState: AchievementWallState,
    modifier: Modifier = Modifier,
    onDraftsClick: () -> Unit,
    onTrashClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAllSentencesClick: () -> Unit,
    onFavoriteSentencesClick: () -> Unit,
    onUntaggedSentencesClick: () -> Unit,
    onTagSentencesClick: () -> Unit,
    onSourceSentencesClick: () -> Unit,
    onPersonalizationClick: () -> Unit,
    onAboutClick: () -> Unit,
    onAchievementWallClick: () -> Unit,
    onYearReportClick: () -> Unit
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
            AchievementWallEntryStrip(
                state = achievementState,
                onClick = onAchievementWallClick
            )
        }

        item {
            Card(
                modifier = Modifier.clickable(onClick = onYearReportClick),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${yearProgress.year} 已过 ${yearProgress.percent}%｜余 ${yearProgress.remainingDays} 天")
                    LinearProgressIndicator(
                        progress = { yearProgress.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        item {
            SectionCard(title = "功能") {
                MenuRow(Icons.Default.EmojiEvents, "勋章墙", "查看成就、等级和升级进度", onClick = onAchievementWallClick)
                MenuRow(Icons.Default.Palette, "个性化", "主题、模板、字体和轮播图", onClick = onPersonalizationClick)
                MenuRow(Icons.Default.Inbox, "草稿箱", "未发布句子会在这里继续编辑", onClick = onDraftsClick)
                MenuRow(Icons.Default.Delete, "垃圾桶", "已删除句子会保留 30 天", onClick = onTrashClick)
                MenuRow(Icons.Default.Settings, "设置", "备份、路径和应用偏好入口", onClick = onSettingsClick)
            }
        }

        item {
            SectionCard(title = "\u53e5\u5b50") {
                QuickEntryGrid(
                    entries = listOf(
                        QuickEntry("\u5168\u90e8\u53e5\u5b50", entries.size, onAllSentencesClick),
                        QuickEntry("\u559c\u6b22\u53e5\u5b50", favoriteCount, onFavoriteSentencesClick),
                        QuickEntry("\u65e0\u6807\u7b7e\u53e5\u5b50", untaggedCount, onUntaggedSentencesClick),
                        QuickEntry("\u6807\u7b7e\u7ba1\u7406", entries.flatMap { parseTags(it.tags, it.tagCategories) }.distinctBy { it.name }.size, onTagSentencesClick),
                        QuickEntry("\u6765\u6e90\u7ba1\u7406", entries.mapNotNull { it.source.takeIf(String::isNotBlank) }.distinct().size, onSourceSentencesClick)
                    )
                )
            }
        }

        item {
            SectionCard(title = "\u5173\u4e8e") {
                MenuRow(Icons.Default.Info, "\u5173\u4e8e\u7d20\u7b3a", "v2.1", onClick = onAboutClick)
            }
        }
    }
}

private enum class YearReportLayout(val label: String, val columns: Int) {
    ThreeByFour("3×4", 3),
    FourByThree("4×3", 4),
    TwelveByThirtyOne("12×31", 1)
}

private enum class ReportType {
    Week,
    Month,
    Year
}

private data class ReportMetric(
    val label: String,
    val value: String,
    val hint: String
)

private fun yearReportLayoutLabel(layout: YearReportLayout): String = when (layout) {
    YearReportLayout.ThreeByFour -> "3×4"
    YearReportLayout.FourByThree -> "4×3"
    YearReportLayout.TwelveByThirtyOne -> "12×31"
}

private fun yearReportLayoutColumns(layout: YearReportLayout): Int = when (layout) {
    YearReportLayout.ThreeByFour -> 3
    YearReportLayout.FourByThree -> 4
    YearReportLayout.TwelveByThirtyOne -> 1
}

private fun reportTypeLabel(type: ReportType): String = when (type) {
    ReportType.Week -> "周报"
    ReportType.Month -> "月报"
    ReportType.Year -> "年报"
}

private fun reportBackgroundRes(type: ReportType): Int = when (type) {
    ReportType.Week -> R.drawable.report_bg_week
    ReportType.Month -> R.drawable.report_bg_month
    ReportType.Year -> R.drawable.report_bg_year
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun YearReportScreen(
    entries: List<SentenceEntry>,
    profile: UserProfile,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val now = Calendar.getInstance(Locale.CHINA)
    val currentYear = now.get(Calendar.YEAR)
    val availableYears = remember(entries) {
        (entries.map {
            Calendar.getInstance(Locale.CHINA).apply { timeInMillis = it.createdAt }.get(Calendar.YEAR)
        } + currentYear).distinct().sortedDescending()
    }
    var reportType by remember { mutableStateOf(ReportType.Week) }
    var selectedYear by remember(availableYears) { mutableStateOf(availableYears.firstOrNull() ?: currentYear) }
    var selectedAnchorMillis by remember { mutableStateOf(now.timeInMillis) }
    var yearMenuOpen by remember { mutableStateOf(false) }
    var filterOpen by remember { mutableStateOf(false) }
    var favoriteOnly by remember { mutableStateOf(false) }
    var selectedSources by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedTags by remember { mutableStateOf<Set<String>>(emptySet()) }
    var layout by remember { mutableStateOf(YearReportLayout.ThreeByFour) }
    val periodLabel = remember(reportType, selectedYear, selectedAnchorMillis) {
        reportPeriodLabel(reportType, selectedYear, selectedAnchorMillis)
    }

    val sourceOptions = remember(entries) {
        entries.filter { it.source.isNotBlank() }
            .map { sourceKey(it.source, it.sourceCategory) to it.source }
            .distinctBy { it.first }
            .sortedBy { it.second }
    }
    val tagOptions = remember(entries) {
        entries.flatMap { parseTags(it.tags, it.tagCategories) }
            .distinctBy { tagKey(it) }
            .sortedWith(compareBy<TagItem> { it.category }.thenBy { it.name })
    }
    val filteredEntries = remember(entries, reportType, selectedYear, selectedAnchorMillis, favoriteOnly, selectedSources, selectedTags) {
        entries.filter { entry ->
            val periodMatched = entryInReportPeriod(entry, reportType, selectedYear, selectedAnchorMillis)
            val favoriteMatched = !favoriteOnly || entry.isFavorite
            val sourceMatched = selectedSources.isEmpty() || sourceKey(entry.source, entry.sourceCategory) in selectedSources
            val tagMatched = selectedTags.isEmpty() || parseTags(entry.tags, entry.tagCategories).any { tagKey(it) in selectedTags }
            periodMatched && favoriteMatched && sourceMatched && tagMatched
        }
    }
    val reportMetrics = remember(filteredEntries) { buildReportMetrics(filteredEntries) }
    val hasFilter = favoriteOnly || selectedSources.isNotEmpty() || selectedTags.isNotEmpty()

    if (filterOpen) {
        AlertDialog(
            onDismissRequest = { filterOpen = false },
            confirmButton = {
                TextButton(onClick = { filterOpen = false }) { Text("完成") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        favoriteOnly = false
                        selectedSources = emptySet()
                        selectedTags = emptySet()
                    }
                ) { Text("清空") }
            },
            title = { Text("筛选报告") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(
                        selected = favoriteOnly,
                        onClick = { favoriteOnly = !favoriteOnly },
                        label = { Text("只看收藏") }
                    )
                    Text("来源", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sourceOptions.ifEmpty { listOf("" to "暂无来源") }.forEach { item ->
                            FilterChip(
                                selected = item.first in selectedSources,
                                enabled = item.first.isNotBlank(),
                                onClick = {
                                    selectedSources = if (item.first in selectedSources) selectedSources - item.first else selectedSources + item.first
                                },
                                label = { Text(item.second) }
                            )
                        }
                    }
                    Text("标签", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        tagOptions.ifEmpty { listOf(TagItem("暂无标签", "")) }.forEach { tag ->
                            val key = tagKey(tag)
                            FilterChip(
                                selected = key in selectedTags,
                                enabled = tag.category.isNotBlank() || tag.name != "暂无标签",
                                onClick = {
                                    selectedTags = if (key in selectedTags) selectedTags - key else selectedTags + key
                                },
                                label = { Text(tag.name) }
                            )
                        }
                    }
                }
            }
        )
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
                title = {
                    Box {
                        Row(
                            modifier = Modifier.clickable(enabled = reportType == ReportType.Year) { yearMenuOpen = true },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("报告中心")
                            if (reportType == ReportType.Year) {
                                Text("· $selectedYear 年", style = MaterialTheme.typography.bodyMedium)
                                Icon(Icons.Default.ExpandMore, contentDescription = "选择年份", modifier = Modifier.size(20.dp))
                            }
                        }
                        DropdownMenu(expanded = yearMenuOpen, onDismissRequest = { yearMenuOpen = false }) {
                            availableYears.forEach { year ->
                                DropdownMenuItem(
                                    text = { Text("$year 年") },
                                    onClick = {
                                        selectedYear = year
                                        yearMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { filterOpen = true }) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "筛选",
                            tint = if (hasFilter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = {
                        if (reportType == ReportType.Year) {
                            val uri = saveYearReportImage(context, selectedYear, profile, filteredEntries, layout)
                            Toast.makeText(context, if (uri != null) "年报图片已保存到相册" else "保存失败", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "周报、月报图片导出会在海报模板阶段统一完善", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "保存图片")
                    }
                    IconButton(onClick = {
                        if (reportType == ReportType.Year) {
                            val uri = saveYearReportImage(context, selectedYear, profile, filteredEntries, layout)
                            if (uri != null) {
                                shareImage(context, uri)
                            } else {
                                Toast.makeText(context, "生成分享图片失败", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(context, "周报、月报分享图会在海报模板阶段统一完善", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "分享")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            if (reportType == ReportType.Year) {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 6.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 28.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            YearReportLayout.ThreeByFour,
                            YearReportLayout.FourByThree,
                            YearReportLayout.TwelveByThirtyOne
                        ).forEach { option ->
                            FilterChip(
                                selected = layout == option,
                                onClick = { layout = option },
                                label = { Text(yearReportLayoutLabel(option)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Image(
                painter = painterResource(id = reportBackgroundRes(reportType)),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.22f),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.72f))
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item { YearReportProfile(profile) }
                item {
                    ReportTypeTabs(
                        selected = reportType,
                        onSelect = { reportType = it }
                    )
                }
                item {
                    ReportPeriodCard(
                        type = reportType,
                        periodLabel = periodLabel,
                        onPrevious = {
                            if (reportType == ReportType.Year) {
                                selectedYear -= 1
                            } else {
                                selectedAnchorMillis = shiftReportAnchor(reportType, selectedAnchorMillis, -1)
                            }
                        },
                        onNext = {
                            if (reportType == ReportType.Year) {
                                selectedYear += 1
                            } else {
                                selectedAnchorMillis = shiftReportAnchor(reportType, selectedAnchorMillis, 1)
                            }
                        }
                    )
                }
                item { ReportMetricGrid(reportMetrics) }
                when (reportType) {
                    ReportType.Week -> {
                        item { WeekReportHeatmap(entries = filteredEntries, anchorMillis = selectedAnchorMillis) }
                    }
                    ReportType.Month -> {
                        item {
                            val calendar = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = selectedAnchorMillis }
                            ReportHeatmapCard(title = "月度热力图") {
                                YearReportMonthHeatmap(
                                    data = monthHeatmap(filteredEntries, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH)),
                                    modifier = Modifier.fillMaxWidth(),
                                    compact = false
                                )
                            }
                        }
                    }
                    ReportType.Year -> {
                        val months = (0..11).toList()
                        when (layout) {
                            YearReportLayout.ThreeByFour, YearReportLayout.FourByThree -> {
                                val columnCount = yearReportLayoutColumns(layout)
                                items(months.chunked(columnCount)) { rowMonths ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                        rowMonths.forEach { month ->
                                            YearReportMonthHeatmap(
                                                data = monthHeatmap(filteredEntries, selectedYear, month),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(columnCount - rowMonths.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            YearReportLayout.TwelveByThirtyOne -> {
                                items(months) { month ->
                                    YearReportMonthHeatmap(
                                        data = monthHeatmap(filteredEntries, selectedYear, month),
                                        modifier = Modifier.fillMaxWidth(),
                                        compact = false
                                    )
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
private fun ReportTypeTabs(
    selected: ReportType,
    onSelect: (ReportType) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(ReportType.Week, ReportType.Month, ReportType.Year).forEach { type ->
            FilterChip(
                selected = selected == type,
                onClick = { onSelect(type) },
                label = { Text(reportTypeLabel(type)) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ReportPeriodCard(
    type: ReportType,
    periodLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.Default.ArrowBack, contentDescription = "上一${reportTypeLabel(type)}")
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(reportTypeLabel(type), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(periodLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Default.ChevronRight, contentDescription = "下一${reportTypeLabel(type)}")
            }
        }
    }
}

@Composable
private fun ReportMetricGrid(metrics: List<ReportMetric>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        metrics.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { metric ->
                    ReportMetricCard(metric = metric, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ReportMetricCard(metric: ReportMetric, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(metric.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(metric.value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(metric.hint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ReportHeatmapCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun WeekReportHeatmap(entries: List<SentenceEntry>, anchorMillis: Long) {
    val days = remember(anchorMillis) { weekDayStarts(anchorMillis) }
    val counts = remember(entries, anchorMillis) {
        days.associateWith { dayStart ->
            entries.count { it.createdAt >= dayStart && it.createdAt < dayStart + 24L * 60L * 60L * 1000L }
        }
    }
    val maxCount = counts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
    ReportHeatmapCard(title = "周度热力图") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            days.forEach { day ->
                val count = counts[day] ?: 0
                val alpha = if (count == 0) 0.18f else 0.34f + count.toFloat() / maxCount * 0.56f
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (count == 0) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.primary.copy(alpha = alpha.coerceIn(0.34f, 0.9f))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(count.toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(SimpleDateFormat("E", Locale.CHINA).format(Date(day)), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun YearReportProfile(profile: UserProfile) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            ProfileAvatar(profile.avatarUri, modifier = Modifier.fillMaxSize())
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(profile.username, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(profile.tagline, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun YearReportMonthHeatmap(
    data: CurrentMonthHeatmapData,
    modifier: Modifier = Modifier,
    compact: Boolean = true
) {
    val cellSize = if (compact) 11.dp else 16.dp
    val gap = if (compact) 3.dp else 5.dp
    val maxCount = data.dayCounts.values.maxOrNull() ?: 1
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(data.monthLabel, style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            listOf("日", "一", "二", "三", "四", "五", "六").forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.width(cellSize),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            data.cells.chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    week.forEach { day ->
                        if (day == null) {
                            Box(modifier = Modifier.size(cellSize))
                        } else {
                            val count = data.dayCounts[day] ?: 0
                            val alpha = if (count == 0) 0.13f else 0.32f + (count.toFloat() / maxCount * 0.58f)
                            Box(
                                modifier = Modifier
                                    .size(cellSize)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        if (count == 0) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = alpha.coerceIn(0.32f, 0.9f))
                                    )
                            )
                        }
                    }
                }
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
    onFeatureIntroClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    onHelpClick: () -> Unit,
    onDeveloperNoteClick: () -> Unit,
    onBackupClick: () -> Unit,
    onBackupPathClick: () -> Unit,
    onImportBackupClick: () -> Unit,
    onDataMigrationClick: () -> Unit,
    onOfflinePrivacyClick: () -> Unit,
    onSecurityClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onCarouselSettingsClick: () -> Unit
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
                SectionCard(title = "\u57fa\u7840\u8bbe\u7f6e") {
                    MenuRow(Icons.Default.Person, "\u8d26\u53f7\u8bbe\u7f6e", "\u5934\u50cf\u3001\u7528\u6237\u540d\u548c\u4e2a\u6027\u6807\u7b7e", onClick = onAccountClick)
                    MenuRow(Icons.Default.Info, "\u529f\u80fd\u4ecb\u7ecd", "\u4e86\u89e3\u5e94\u7528\u7684\u4e3b\u8981\u529f\u80fd", onClick = onFeatureIntroClick)
                    MenuRow(Icons.Default.Info, "\u79bb\u7ebf\u4e0e\u9690\u79c1\u8bf4\u660e", "\u8bf4\u660e\u672c\u5730\u5b58\u50a8\u3001\u5907\u4efd\u548c\u4e0d\u4e0a\u4f20\u8fb9\u754c", onClick = onOfflinePrivacyClick)
                    MenuRow(Icons.Default.Edit, "\u53cd\u9988", "\u67e5\u770b\u8054\u7cfb\u65b9\u5f0f\u5e76\u53cd\u9988\u95ee\u9898", onClick = onFeedbackClick)
                    MenuRow(Icons.Default.Search, "\u5e2e\u52a9", "\u5e38\u89c1\u95ee\u9898\u548c\u4f7f\u7528\u6307\u5357", onClick = onHelpClick)
                }
            }
            item {
                SectionCard(title = "\u6570\u636e") {
                    MenuRow(Icons.Default.LibraryBooks, "\u6570\u636e\u5907\u4efd", "\u6309\u6708\u4efd\u548c\u5c5e\u6027\u7b5b\u9009\u540e\u4fdd\u5b58 zip", onClick = onBackupClick)
                    MenuRow(Icons.Default.FileDownload, "\u6570\u636e\u5bfc\u5165", "\u4ece\u5907\u4efd\u6587\u4ef6\u6062\u590d\u53e5\u5b50\u6570\u636e", onClick = onImportBackupClick)
                    MenuRow(Icons.Default.Info, "\u6570\u636e\u8fc1\u79fb\u8bf4\u660e", "\u4e86\u89e3\u6362\u673a\u5907\u4efd\u4e0e\u5bfc\u5165\u6b65\u9aa4", onClick = onDataMigrationClick)
                    MenuRow(Icons.Default.Settings, "\u5907\u4efd\u8def\u5f84\u8bbe\u7f6e", backupPath, onClick = onBackupPathClick)
                }
            }
            item {
                SectionCard(title = "\u5176\u4ed6\u8bbe\u7f6e") {
                    MenuRow(Icons.Default.Settings, "\u5b89\u5168", "\u7ba1\u7406\u79c1\u5bc6\u4e13\u8f91\u5bc6\u7801", onClick = onSecurityClick)
                    MenuRow(Icons.Default.CalendarToday, "提醒", "纪念日、节日和生日祝福弹窗", onClick = onRemindersClick)
                    MenuRow(Icons.Default.BookmarkBorder, "\u5f00\u53d1\u8005\u5bc4\u8bed", "\u5173\u4e8e\u7d20\u7b3a\u4ece idea \u5230\u843d\u5730\u7684\u8bb0\u5f55", onClick = onDeveloperNoteClick)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemindersScreen(
    modifier: Modifier = Modifier,
    settings: ReminderSettings,
    onBack: () -> Unit,
    onAnniversaryEnabledChange: (Boolean) -> Unit,
    onFestivalEnabledChange: (Boolean) -> Unit,
    onBirthdayEnabledChange: (Boolean) -> Unit
) {
    SimpleTopScreen(title = "提醒", modifier = modifier, onBack = onBack) {
        SectionCard(title = "弹窗提醒") {
            ReminderToggleRow(
                title = "纪念日提醒",
                subtitle = "使用素笺满一年等节点，以及句子周年回顾",
                checked = settings.anniversaryEnabled,
                onCheckedChange = onAnniversaryEnabledChange
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            ReminderToggleRow(
                title = "节日提醒",
                subtitle = "公历节日和 2026-2035 年内置农历节日",
                checked = settings.festivalEnabled,
                onCheckedChange = onFestivalEnabledChange
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            ReminderToggleRow(
                title = "生日祝福",
                subtitle = "账号生日当天最多弹出一次祝福图",
                checked = settings.birthdayEnabled,
                onCheckedChange = onBirthdayEnabledChange
            )
        }
        SectionCard(title = "提醒频率") {
            Text(
                "所有弹窗只在打开应用进入首页后触发；多个提醒同时满足时按生日祝福、纪念日提醒、节日提醒、句子周年回顾的顺序展示。同一类型关闭后当天不再重复出现。",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        SectionCard(title = "最近一次提醒") {
            Text(
                settings.lastReminderRecord.ifBlank { "暂无提醒记录" },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ReminderToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalizationScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onThemeClick: () -> Unit,
    onTemplateClick: () -> Unit,
    onFontClick: () -> Unit,
    onCarouselClick: () -> Unit
) {
    SimpleTopScreen(title = "个性化", modifier = modifier, onBack = onBack) {
        SectionCard(title = "外观与展示") {
            MenuRow(Icons.Default.Palette, "自定义主题", "选择明亮的马卡龙色彩并微调参数", onClick = onThemeClick)
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            MenuRow(Icons.Default.BookmarkBorder, "模板", "预留句子模板管理入口", onClick = onTemplateClick)
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            MenuRow(Icons.Default.TextFields, "字体", "只影响句子详情页正文显示", onClick = onFontClick)
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            MenuRow(Icons.Default.PhotoLibrary, "轮播图", "首页轮播展示、自动切换时间和自定义卡片", onClick = onCarouselClick)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSettingsScreen(
    modifier: Modifier = Modifier,
    settings: PersonalizationSettings,
    onBack: () -> Unit,
    onThemeSelect: (String) -> Unit,
    onSaturationChange: (Float) -> Unit,
    onTransparencyChange: (Float) -> Unit
) {
    var editingTheme by remember { mutableStateOf<ThemePreset?>(null) }
    editingTheme?.let { theme ->
        ThemeTuneDialog(
            theme = theme,
            settings = settings,
            onDismiss = { editingTheme = null },
            onSaturationChange = onSaturationChange,
            onTransparencyChange = onTransparencyChange
        )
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
                title = { Text("自定义主题") },
                actions = { Spacer(modifier = Modifier.width(120.dp)) },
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
                SectionCard(title = "启用") {
                    Text(
                        "当前主题会影响应用主色、背景和浅色卡片层次。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                SectionCard(title = "预置主题") {
                    themePresets.forEach { theme ->
                        ThemePresetRow(
                            theme = theme,
                            settings = settings,
                            selected = settings.selectedThemeId == theme.id,
                            onSelect = { onThemeSelect(theme.id) },
                            onTune = { editingTheme = theme }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePresetRow(
    theme: ThemePreset,
    settings: PersonalizationSettings,
    selected: Boolean,
    onSelect: () -> Unit,
    onTune: () -> Unit
) {
    val adjusted = theme.color.adjustSaturation(settings.themeSaturation)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(adjusted.copy(alpha = (1f - settings.themeTransparency).coerceIn(0.4f, 1f)))
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(theme.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(theme.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (selected) {
            Icon(Icons.Default.Check, contentDescription = "已选择", tint = Color.Gray)
        } else {
            Spacer(modifier = Modifier.size(24.dp))
        }
        IconButton(onClick = onTune) {
            Icon(Icons.Default.MoreVert, contentDescription = "调整主题")
        }
    }
}

@Composable
private fun ThemeTuneDialog(
    theme: ThemePreset,
    settings: PersonalizationSettings,
    onDismiss: () -> Unit,
    onSaturationChange: (Float) -> Unit,
    onTransparencyChange: (Float) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(theme.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text("调整这套主题的色彩表现。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("饱和度 ${"%.0f".format(settings.themeSaturation * 100)}%")
                    Slider(
                        value = settings.themeSaturation,
                        onValueChange = onSaturationChange,
                        valueRange = 0.4f..1.6f
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("透明度 ${"%.0f".format(settings.themeTransparency * 100)}%")
                    Slider(
                        value = settings.themeTransparency,
                        onValueChange = onTransparencyChange,
                        valueRange = 0f..0.6f
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("完成")
            }
        }
    )
}

@Composable
private fun TemplateSettingsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onSentenceTemplateClick: () -> Unit
) {
    SimpleTopScreen(title = "模板", modifier = modifier, onBack = onBack) {
        SectionCard(title = "模板管理") {
            MenuRow(
                icon = Icons.Default.BookmarkBorder,
                title = "句子卡片模板",
                subtitle = "切换句子详情页的纸张背景",
                onClick = onSentenceTemplateClick
            )
        }
    }
}

@Composable
private fun SentenceTemplateSettingsScreen(
    modifier: Modifier = Modifier,
    settings: PersonalizationSettings,
    onBack: () -> Unit,
    onTemplateSelect: (String) -> Unit
) {
    var previewTemplate by remember { mutableStateOf<SentenceTemplatePreset?>(null) }
    previewTemplate?.let { template ->
        AlertDialog(
            onDismissRequest = { previewTemplate = null },
            title = { Text(template.name) },
            text = {
                Image(
                    painter = painterResource(template.previewRes),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            },
            confirmButton = {
                TextButton(onClick = { previewTemplate = null }) {
                    Text("完成")
                }
            }
        )
    }

    SimpleTopScreen(title = "句子卡片模板", modifier = modifier, onBack = onBack) {
        SectionCard(title = "预置模板") {
            sentenceTemplatePresets.forEach { template ->
                SentenceTemplatePresetRow(
                    template = template,
                    selected = settings.selectedSentenceTemplateId == template.id,
                    onSelect = { onTemplateSelect(template.id) },
                    onPreview = { previewTemplate = template }
                )
            }
        }
    }
}

@Composable
private fun SentenceTemplatePresetRow(
    template: SentenceTemplatePreset,
    selected: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Image(
            painter = painterResource(template.previewRes),
            contentDescription = null,
            modifier = Modifier
                .width(42.dp)
                .height(58.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(template.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(template.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (selected) {
            Icon(Icons.Default.Check, contentDescription = "已选择", tint = Color.Gray)
        } else {
            Spacer(modifier = Modifier.size(24.dp))
        }
        IconButton(onClick = onPreview) {
            Icon(Icons.Default.MoreVert, contentDescription = "预览模板")
        }
    }
}

@Composable
private fun FontSettingsScreen(
    modifier: Modifier = Modifier,
    settings: PersonalizationSettings,
    onBack: () -> Unit,
    onFontChange: (String) -> Unit
) {
    SimpleTopScreen(title = "字体", modifier = modifier, onBack = onBack) {
        SectionCard(title = "句子字体") {
            detailFontOptions.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onFontChange(option.id) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(option.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (option.id == "default") "使用应用原本的默认字体" else option.preview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (settings.detailFontId == option.id) {
                        Icon(Icons.Default.Check, contentDescription = "已选择", tint = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(28.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CarouselSettingsScreen(
    modifier: Modifier = Modifier,
    entries: List<SentenceEntry>,
    settings: HomeCarouselSettings,
    onBack: () -> Unit,
    onIntervalChange: (Int) -> Unit,
    onFavoriteClick: () -> Unit,
    onRecentClick: () -> Unit,
    onCustomClick: () -> Unit
) {
    val favoriteCount = entries.count { it.isFavorite }.coerceAtMost(8)
    val recentCount = entries.size.coerceAtMost(8)
    val customCount = settings.customSentenceIds.size
    SimpleTopScreen(title = "轮播图", modifier = modifier, onBack = onBack) {
        SectionCard(title = "自动切换") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("切换时间", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(
                    onClick = { onIntervalChange(settings.autoIntervalSeconds - 1) },
                    enabled = settings.autoIntervalSeconds > 3,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("-")
                }
                Text("${settings.autoIntervalSeconds} 秒", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
                    onClick = { onIntervalChange(settings.autoIntervalSeconds + 1) },
                    enabled = settings.autoIntervalSeconds < 60,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("+")
                }
            }
            Text(
                "可设置范围：3 到 60 秒，默认 5 秒。三组首页轮播共用这个切换时间。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SectionCard(title = "展示区") {
            MenuRow(Icons.Default.Favorite, "收藏卡片", "当前展示 $favoriteCount 条收藏句子", onClick = onFavoriteClick)
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            MenuRow(Icons.Default.CalendarToday, "最近创建", "固定展示最近 $recentCount 条句子", onClick = onRecentClick)
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            MenuRow(
                Icons.Default.PhotoLibrary,
                settings.customTitle,
                if (settings.customEnabled) "已开启，当前选择 $customCount 条" else "未开启，点击进入设置",
                onClick = onCustomClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AutoCarouselDetailScreen(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    entries: List<SentenceEntry>,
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionCard(title = "已选顺序") {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (entries.isEmpty()) {
                        Text("暂无可展示句子", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            entries.forEachIndexed { index, entry ->
                                AssistChip(onClick = {}, label = { Text("${index + 1}. ${entry.body.take(10)}") })
                            }
                        }
                    }
                }
            }
            items(entries, key = { it.id }) { entry ->
                CarouselSentenceSelectRow(entry = entry, selected = true, onSelectedChange = null)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CustomCarouselSettingsScreen(
    modifier: Modifier = Modifier,
    entries: List<SentenceEntry>,
    settings: HomeCarouselSettings,
    onBack: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onTitleChange: (String) -> Unit,
    onSelectedIdsChange: (List<Long>) -> Unit
) {
    val selectedIds = settings.customSentenceIds
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text("自定义轮播") },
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
                SectionCard(title = "显示设置") {
                    ReminderToggleRow(
                        title = "启用首页自定义轮播",
                        subtitle = "开启后首页最下方显示你挑选的句子",
                        checked = settings.customEnabled,
                        onCheckedChange = onEnabledChange
                    )
                    Text(
                        "已选择 ${selectedIds.size} 条。勾选顺序就是首页展示顺序，最多建议 12 条。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (settings.customEnabled) {
                item {
                    SectionCard(title = "名称") {
                        OutlinedTextField(
                            value = settings.customTitle,
                            onValueChange = onTitleChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("首页展示名称") },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
                if (selectedIds.isNotEmpty()) {
                    item {
                        SectionCard(title = "已选顺序") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                selectedIds.forEachIndexed { index, id ->
                                    val entry = entries.firstOrNull { it.id == id }
                                    AssistChip(
                                        onClick = {},
                                        label = { Text("${index + 1}. ${entry?.body?.take(8) ?: "已删除"}") }
                                    )
                                }
                            }
                        }
                    }
                }
                items(entries.sortedByDescending { it.createdAt }, key = { it.id }) { entry ->
                    val selected = entry.id in selectedIds
                    CarouselSentenceSelectRow(
                        entry = entry,
                        selected = selected,
                        onSelectedChange = { checked ->
                            val updated = if (checked) (selectedIds + entry.id).distinct() else selectedIds - entry.id
                            onSelectedIdsChange(updated)
                        },
                        onRowClick = {
                            val updated = if (selected) selectedIds - entry.id else (selectedIds + entry.id).distinct()
                            onSelectedIdsChange(updated)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CarouselSentenceSelectRow(
    entry: SentenceEntry,
    selected: Boolean,
    onSelectedChange: ((Boolean) -> Unit)?,
    onRowClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onRowClick != null) Modifier.clickable(onClick = onRowClick) else Modifier)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = onSelectedChange
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(entry.body, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                SentenceCardMetaLine(entry = entry)
                Text(
                    formatDate(entry.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SecurityScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onAlbumPasswordClick: () -> Unit
) {
    SimpleTopScreen(title = "安全", modifier = modifier, onBack = onBack) {
        SectionCard(title = "私密内容") {
            MenuRow(
                Icons.Default.Settings,
                "专辑密码",
                "重置或覆写已设为私密的专辑密码",
                onClick = onAlbumPasswordClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlbumPasswordSecurityScreen(
    modifier: Modifier = Modifier,
    albums: List<AlbumEntry>,
    onBack: () -> Unit,
    onUpdateAlbum: (AlbumEntry) -> Unit
) {
    val context = LocalContext.current
    val privateAlbums = albums.filter { it.isPrivate }
    var selectedAlbumId by remember(privateAlbums) { mutableStateOf(privateAlbums.firstOrNull()?.id) }
    val selectedAlbum = privateAlbums.firstOrNull { it.id == selectedAlbumId }
    var overwriteAlbum by remember { mutableStateOf<AlbumEntry?>(null) }
    var resetAlbum by remember { mutableStateOf<AlbumEntry?>(null) }

    overwriteAlbum?.let { album ->
        AlbumPasswordSetDialog(
            title = "覆写专辑密码",
            confirmText = "保存",
            onDismiss = { overwriteAlbum = null },
            onConfirm = { password ->
                onUpdateAlbum(album.copy(privatePasswordHash = hashPrivatePassword(password), isPrivate = true))
                overwriteAlbum = null
                Toast.makeText(context, "专辑密码已覆写", Toast.LENGTH_SHORT).show()
            }
        )
    }

    resetAlbum?.let { album ->
        AlertDialog(
            onDismissRequest = { resetAlbum = null },
            title = { Text("重置专辑密码？") },
            text = { Text("这会清空密码，并取消该专辑的私密状态。") },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateAlbum(album.copy(isPrivate = false, privatePasswordHash = ""))
                    resetAlbum = null
                    if (selectedAlbumId == album.id) selectedAlbumId = privateAlbums.firstOrNull { it.id != album.id }?.id
                    Toast.makeText(context, "已取消私密状态", Toast.LENGTH_SHORT).show()
                }) {
                    Text("确认重置")
                }
            },
            dismissButton = {
                TextButton(onClick = { resetAlbum = null }) {
                    Text("取消")
                }
            }
        )
    }

    SimpleTopScreen(title = "专辑密码", modifier = modifier, onBack = onBack) {
        if (privateAlbums.isEmpty()) {
            SectionCard(title = "暂无私密专辑") {
                Text("当前没有设置为私密状态的专辑。", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            SectionCard(title = "选择私密专辑") {
                privateAlbums.forEach { album ->
                    FilterChip(
                        selected = album.id == selectedAlbumId,
                        onClick = { selectedAlbumId = album.id },
                        label = { Text(album.name) }
                    )
                }
            }
            SectionCard(title = selectedAlbum?.name ?: "专辑密码") {
                Text("先选择某个私密专辑，再对它的密码进行处理。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { selectedAlbum?.let { resetAlbum = it } },
                        enabled = selectedAlbum != null,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("重置")
                    }
                    Button(
                        onClick = { selectedAlbum?.let { overwriteAlbum = it } },
                        enabled = selectedAlbum != null,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("覆写密码")
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumPasswordSetDialog(
    title: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val valid = password.length >= 4 && password == confirm

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it.take(32) },
                    label = { Text("专辑密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it.take(32) },
                    label = { Text("再次输入") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                Text("密码至少 4 位。", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { onConfirm(password) }) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun AlbumPasswordVerifyDialog(
    album: AlbumEntry,
    onDismiss: () -> Unit,
    onPassed: () -> Unit
) {
    var password by remember(album.id) { mutableStateOf("") }
    var error by remember(album.id) { mutableStateOf(false) }
    val expectedHash = album.privatePasswordHash

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("输入专辑密码") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(album.name, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it.take(32)
                        error = false
                    },
                    label = { Text("密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = error,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                if (error) {
                    Text("密码不正确", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (expectedHash.isBlank() || hashPrivatePassword(password) == expectedHash) {
                    onPassed()
                } else {
                    error = true
                }
            }) {
                Text("进入")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

private fun hashPrivatePassword(password: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}

@Composable
private fun NinePatchBackground(
    drawableRes: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val drawable = remember(drawableRes, context) {
        context.resources.getDrawable(drawableRes, context.theme).mutate()
    }
    Canvas(modifier = modifier) {
        drawIntoCanvas { canvas ->
            drawable.setBounds(0, 0, size.width.roundToInt(), size.height.roundToInt())
            drawable.draw(canvas.nativeCanvas)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SentenceDetailScreen(
    entry: SentenceEntry,
    settings: PersonalizationSettings,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val context = LocalContext.current
    val selectedTemplate = sentenceTemplateById(settings.selectedSentenceTemplateId)
    val detailHeight = remember(entry.body, entry.imageUri) {
        val textLines = (entry.body.length / 18) + 1
        val textHeight = textLines.coerceAtLeast(1) * 30 + 124
        val imageHeight = if (entry.imageUri.isNotBlank()) 180 else 0
        (textHeight + imageHeight + 120).coerceAtLeast(320).dp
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
                title = { Text("句子详情") },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "删除")
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (entry.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (entry.isFavorite) "取消收藏" else "收藏",
                            tint = if (entry.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            val uri = saveSentenceImage(context, entry)
                            Toast.makeText(
                                context,
                                if (uri != null) "句子图片已保存" else "图片保存失败",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = "导出图片")
                    }
                },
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
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(detailHeight)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    NinePatchBackground(
                        drawableRes = selectedTemplate.drawableRes,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 28.dp, vertical = 54.dp)
                            .padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        if (entry.imageUri.isNotBlank()) {
                            StoredImage(
                                imageUri = entry.imageUri,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.8f)
                                    .clip(RoundedCornerShape(6.dp)),
                                contentDescription = "句子图片"
                            )
                        }
                        Text(
                            text = entry.body,
                            modifier = Modifier.padding(start = entry.textIndent.dp),
                            style = entryTextStyle(entry)
                                .merge(TextStyle(lineHeight = 30.sp, fontFamily = LocalSentenceFontFamily.current)),
                            color = MaterialTheme.colorScheme.onSurface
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SentenceListScreen(
    title: String,
    entries: List<SentenceEntry>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onEdit: (SentenceEntry) -> Unit,
    onToggleFavorite: (SentenceEntry) -> Unit,
    onDelete: (SentenceEntry) -> Unit,
    onOpenDetail: (SentenceEntry) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "\u8fd4\u56de")
                    }
                },
                title = { Text(title) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (entries.isEmpty()) {
            EmptyState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                hasQuery = false
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("\u5171 ${entries.size} \u6761\u53e5\u5b50\u5361\u7247", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(entries, key = { it.id }) { entry ->
                    SentenceCard(
                        entry = entry,
                        onEdit = { onEdit(entry) },
                        onToggleFavorite = { onToggleFavorite(entry) },
                        onDelete = { onDelete(entry) },
                        onOpenDetail = { onOpenDetail(entry) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrashScreen(
    entries: List<SentenceEntry>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onDeleteSelected: (List<SentenceEntry>) -> Unit,
    onEmptyTrash: () -> Unit
) {
    var selectedIds by remember(entries) { mutableStateOf(emptySet<Long>()) }
    val selectedEntries = entries.filter { it.id in selectedIds }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text("垃圾桶") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = "清理说明") {
                    Text(
                        "删除的句子会在这里保留 30 天，超过保留时间后会在下次启动应用时自动清除。",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                onDeleteSelected(selectedEntries)
                                selectedIds = emptySet()
                            },
                            enabled = selectedEntries.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("删除选中")
                        }
                        Button(
                            onClick = {
                                onEmptyTrash()
                                selectedIds = emptySet()
                            },
                            enabled = entries.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("清空垃圾桶")
                        }
                    }
                }
            }

            if (entries.isEmpty()) {
                item {
                    EmptyState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        hasQuery = false
                    )
                }
            } else {
                item {
                    Text("共 ${entries.size} 条已删除句子，已选择 ${selectedEntries.size} 条", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(entries, key = { it.id }) { entry ->
                    TrashEntryCard(
                        entry = entry,
                        selected = entry.id in selectedIds,
                        onSelectedChange = { checked ->
                            selectedIds = if (checked) selectedIds + entry.id else selectedIds - entry.id
                        },
                        onDelete = { onDeleteSelected(listOf(entry)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrashEntryCard(
    entry: SentenceEntry,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val sentenceFont = LocalSentenceFontFamily.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(checked = selected, onCheckedChange = onSelectedChange)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    entry.body,
                    style = entryTextStyle(entry).merge(TextStyle(fontFamily = sentenceFont)),
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "删除时间：${formatDate(entry.deletedAt.takeIf { it > 0L } ?: entry.updatedAt)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "彻底删除")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AboutScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    var showLatestTip by remember { mutableStateOf(false) }

    LaunchedEffect(showLatestTip) {
        if (showLatestTip) {
            delay(2600)
            showLatestTip = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "\u8fd4\u56de")
                        }
                    },
                    title = { Text("\u5173\u4e8e\u7d20\u7b3a") },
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
                    SectionCard(title = "\u7248\u672c\u4fe1\u606f") {
                        Text("\u5e94\u7528\u540d\u79f0\uff1a\u7d20\u7b3a")
                        Text("\u5f53\u524d\u7248\u672c\uff1av2.1")
                        Text("\u66f4\u65b0\u65e5\u671f\uff1a2026-05-10")
                        Text("\u8fd0\u884c\u65b9\u5f0f\uff1a\u79bb\u7ebf\u672c\u5730\u8bb0\u5f55\uff0c\u4e0d\u4f9d\u8d56\u4e91\u7aef\u6570\u636e\u5e93")
                        Button(onClick = { showLatestTip = true }, shape = RoundedCornerShape(8.dp)) {
                            Text("\u68c0\u67e5\u66f4\u65b0")
                        }
                    }
                }
            }
        }

        if (showLatestTip) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 72.dp),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.inverseSurface,
                shadowElevation = 8.dp
            ) {
                Text(
                    "\u5f53\u524d\u5e94\u7528\u5df2\u7ecf\u662f\u6700\u65b0\u7248\u672c",
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
            }
        }
    }
}

private data class FeatureSection(
    val title: String,
    val items: List<Pair<String, String>>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeatureIntroScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val sections = listOf(
        FeatureSection(
            "首页与回看",
            listOf(
                "三组轮播" to "首页聚合收藏句子、最近创建和自定义轮播，支持自动切换和进入句子详情。",
                "轻搜索入口" to "顶部搜索入口进入独立搜索页，可查看最近搜索、热门标签和当前筛选条件。",
                "提醒弹窗" to "进入应用时会按设置展示生日、纪念日、节日和句子周年回顾。"
            )
        ),
        FeatureSection(
            "句子记录",
            listOf(
                "发布与草稿" to "发布页支持正文、标签、来源、备注、收藏、图片、富文本样式和可选专辑；未发布内容可保存到草稿箱。",
                "阅读详情" to "双击句子卡片可进入详情页，按模板、字体和正文长度展示阅读卡片，并支持保存或分享图片。",
                "垃圾桶" to "删除后的句子会先进入垃圾桶，可恢复、永久删除、批量清理，并在保留期后自动清理。"
            )
        ),
        FeatureSection(
            "整理与检索",
            listOf(
                "搜索筛选" to "可按全部、正文、标签、来源、备注、无标签、无来源检索，并按创建时间、更新时间或长度排序。",
                "标签与来源管理" to "句子管理页集中维护标签和来源，支持查看关联句子、重命名、删除、合并和修改类别。",
                "我的专辑" to "专辑用于把句子归档成册，支持封面、描述、排序、批量移动、私密专辑和密码校验。"
            )
        ),
        FeatureSection(
            "统计与成长",
            listOf(
                "句子统计" to "句子管理页展示标签统计、来源统计和当月热力图，帮助回看记录分布。",
                "报告中心" to "报告中心支持周报、月报、年报切换，汇总新增数量、常用标签、常见来源、最长句子和收藏类别。",
                "成就勋章墙" to "我的页展示勋章入口，按记录、整理、回顾、个性化、备份等维度记录长期使用进度。"
            )
        ),
        FeatureSection(
            "我的与个性化",
            listOf(
                "账号资料" to "可设置头像、用户名、性别、生日和个性签名，新安装用户会先完成初始化资料。",
                "个性化" to "主题、句子模板、字体和轮播图统一放在个性化入口中，可调整阅读气质和首页展示。",
                "关于与反馈" to "关于页展示版本信息；反馈页保留电话、QQ 和微信联系方式。"
            )
        ),
        FeatureSection(
            "本地数据与安全",
            listOf(
                "离线存储" to "句子、草稿、专辑、设置和个人资料保存在手机本地 Room/SQLite 与本地偏好中，不依赖云端同步。",
                "备份导出" to "数据备份可按月份、收藏、来源和标签筛选后导出 zip，并包含句子图片和富文本字段。",
                "导入迁移" to "设置页提供 zip/json 导入和数据迁移说明，导入时会按 stableId 跳过已存在句子，减少重复。"
            )
        )
    )
    var expanded by remember { mutableStateOf<String?>(null) }

    SimpleTopScreen(title = "\u529f\u80fd\u4ecb\u7ecd", modifier = modifier, onBack = onBack) {
        sections.forEach { section ->
            SectionCard(title = section.title) {
                TextButton(onClick = { expanded = if (expanded == section.title) null else section.title }) {
                    Text(if (expanded == section.title) "\u6536\u8d77" else "\u5c55\u5f00\u4e0b\u4e09\u89d2")
                    Icon(Icons.Default.ExpandMore, contentDescription = null)
                }
                if (expanded == section.title) {
                    section.items.forEach { item ->
                        SectionCard(title = item.first) {
                            Text(item.second, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    SimpleTopScreen(title = "\u53cd\u9988", modifier = modifier, onBack = onBack) {
        ContactCard("\u7535\u8bdd\u53f7\u7801", "18054026723")
        ContactCard("QQ\u53f7", "2235506411")
        ContactCard("\u5fae\u4fe1\u53f7", "ly18054026723")
    }
}

@Composable
private fun HelpScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val helps = listOf(
        "怎么新建或编辑一句话？" to "点击底部“发布”进入发布页，填写正文后可直接发布，也可添加标签、来源、图片、备注、富文本样式和专辑。编辑已发布句子时返回不会生成草稿分身。",
        "退出发布页时内容会丢吗？" to "新建句子时可手动点“存草稿”。如果从新建页直接返回，应用会先生成临时草稿并询问是否保留；草稿可在“我的 > 草稿箱”继续编辑。",
        "怎么快速找回某一句？" to "在首页点搜索入口进入独立搜索页，可按正文、标签、来源、备注、无标签或无来源检索，也可使用最近搜索、热门标签、收藏筛选和排序。",
        "标签、来源和专辑分别做什么？" to "标签适合标记主题，来源适合记录出处，专辑适合把多条句子收成一个册子。标签/来源在“句子”页管理，专辑也在“句子”页的“我的专辑”中维护。",
        "私密专辑怎么使用？" to "在专辑编辑中打开私密状态并设置密码。之后进入该私密专辑需要验证密码，也可以在“我的 > 设置 > 安全 > 专辑密码”重设或覆盖密码。",
        "删除的句子还能恢复吗？" to "可以。删除后先进入“我的 > 垃圾桶”，在那里可以恢复、永久删除或清空；超过保留期的垃圾桶内容会自动清理。",
        "备份文件在哪里，换手机怎么迁移？" to "进入“我的 > 设置 > 数据备份”选择范围并导出 zip；保存位置可在“备份路径设置”里查看或调整。换手机前先备份，换机后从“数据导入”导入 zip/json。",
        "备份会包含图片和样式吗？" to "会。当前备份会写入句子正文、标签、来源、备注、收藏、图片备份路径和富文本样式字段；导入 zip 时会尽量恢复图片到当前设备的私有图片目录。",
        "句子会上传到网上吗？" to "不会。当前版本是离线本地应用，数据保存在手机本地 Room/SQLite 数据库和本地偏好中；如果需要换机或留档，请手动导出备份。",
        "首页轮播和阅读样式在哪里调？" to "进入“我的 > 个性化”，可调整主题、句子模板、字体和轮播图。轮播图里可以设置自动切换时间，也可以配置首页自定义轮播。",
        "生日、节日和纪念日提醒怎么关闭？" to "进入“我的 > 设置 > 提醒”，可分别关闭纪念日提醒、节日提醒和生日祝福。备份提醒则在“数据备份”页的自动备份提醒卡片中设置。",
        "头像或个人资料不对怎么办？" to "进入“我的 > 设置 > 账号设置”，可重新选择头像、修改用户名、性别、生日和个性签名，保存后会同步到我的页顶部资料区。"
    )
    SimpleTopScreen(title = "\u5e2e\u52a9", modifier = modifier, onBack = onBack) {
        helps.forEach { item ->
            SectionCard(title = item.first) {
                Text(item.second, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DeveloperNoteScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    SimpleTopScreen(title = "\u5f00\u53d1\u8005\u5bc4\u8bed", modifier = modifier, onBack = onBack) {
        SectionCard(title = "\u4ece\u4e00\u4e2a\u5410\u69fd\u5f00\u59cb") {
            Text(
                "\u6211\u505a\u7d20\u7b3a\u7684\u5ff5\u5934\uff0c\u8d77\u521d\u5176\u5b9e\u5f88\u7b80\u5355\u3002\u4e94\u6708\u56db\u53f7\u665a\u4e0a\uff0c\u6211\u548c\u820d\u53cb\u5410\u69fd\uff1a\u5e02\u9762\u4e0a\u8bb0\u5f55\u53e5\u5b50\u6587\u6848\u7684\u8f6f\u4ef6\uff0c\u6709\u7684\u529f\u80fd\u5806\u5f97\u4e71\uff0c\u7528\u8d77\u6765\u4e0d\u987a\u624b\uff1b\u6709\u7684\u5219\u628a\u57fa\u7840\u80fd\u529b\u653e\u8fdb VIP \u548c\u5e7f\u544a\u91cc\u3002\u820d\u53cb\u968f\u53e3\u8bf4\uff1a\u90a3\u4f60\u81ea\u5df1\u505a\u4e00\u4e2a\u5457\u3002\u6211\u5f53\u65f6\u89c9\u5f97\u8fd9\u4ef6\u4e8b\u5f88\u8d39\u52b2\uff0c\u4e5f\u4e0d\u4e00\u5b9a\u80fd\u6210\uff0c\u4f46\u540e\u6765\u60f3\u60f3\uff0c\u597d\u50cf\u4e5f\u4e0d\u662f\u4e0d\u80fd\u505a\u3002\n\n\u6240\u4ee5\u7d20\u7b3a\u7684\u76ee\u6807\u4e00\u5f00\u59cb\u5c31\u5f88\u660e\u786e\uff1a\u5b83\u4e0d\u8981\u590d\u6742\uff0c\u4e0d\u8981\u4e91\u7aef\u7ed1\u5b9a\uff0c\u4e0d\u8981\u5e7f\u544a\u6253\u6270\uff0c\u53ea\u8981\u628a\u201c\u8bb0\u4e0b\u4e00\u53e5\u8bdd\u201d\u8fd9\u4ef6\u4e8b\u505a\u5f97\u8db3\u591f\u987a\u624b\u3002\u4ece\u6700\u521d\u7684\u672c\u5730 Room \u6570\u636e\u5e93\u3001\u53e5\u5b50\u5217\u8868\u3001\u65b0\u5efa\u7f16\u8f91\uff0c\u5230\u540e\u6765\u7684\u5e95\u90e8\u5bfc\u822a\u3001\u6211\u7684\u9875\u3001\u8349\u7a3f\u7bb1\u3001\u6570\u636e\u5907\u4efd\u3001\u8d26\u53f7\u8bbe\u7f6e\uff0c\u6bcf\u4e00\u6b65\u90fd\u662f\u56f4\u7ed5\u4e00\u4e2a\u9700\u6c42\uff1a\u8ba9\u53e5\u5b50\u80fd\u88ab\u5b89\u9759\u5730\u6536\u597d\uff0c\u4e5f\u80fd\u5728\u9700\u8981\u65f6\u5feb\u901f\u627e\u56de\u6765\u3002\n\n\u6211\u5e0c\u671b\u5b83\u6700\u7ec8\u662f\u4e00\u4e2a\u5e72\u51c0\u3001\u79bb\u7ebf\u3001\u53ef\u9760\u7684\u5c0f\u5de5\u5177\u3002\u5b83\u4e0d\u9700\u8981\u50cf\u5927\u5e73\u53f0\u4e00\u6837\u201c\u4ec0\u4e48\u90fd\u505a\u201d\uff0c\u53ea\u8981\u5728\u4f60\u60f3\u7559\u4e0b\u4e00\u53e5\u8bdd\u7684\u65f6\u5019\uff0c\u6253\u5f00\u5b83\uff0c\u5199\u4e0b\u6765\uff0c\u6536\u8d77\u6765\uff0c\u5c31\u591f\u4e86\u3002",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun ContactCard(title: String, value: String) {
    SectionCard(title = title) {
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleTopScreen(
    title: String,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "\u8fd4\u56de")
                    }
                },
                title = { Text(title) },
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
                Column(verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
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
    var gender by remember(profile) { mutableStateOf(profile.gender.ifBlank { DefaultGender }) }
    var birthdayMillis by remember(profile) { mutableStateOf(profile.birthdayMillis.takeIf { it > 0L } ?: todayStartMillisForUi()) }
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
                            Text(username.ifBlank { DefaultUsername }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                tagline.ifBlank { DefaultTagline },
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
                    ProfileGenderSelector(value = gender, onChange = { gender = it })
                    ProfileBirthdaySelector(
                        birthdayMillis = birthdayMillis,
                        onChange = { birthdayMillis = it }
                    )
                    Button(
                        onClick = {
                            onSave(
                                UserProfile(
                                    avatarUri = avatarUri,
                                    username = username,
                                    tagline = tagline,
                                    gender = gender,
                                    birthdayMillis = birthdayMillis
                                )
                            )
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
    backupReminder: BackupReminderState,
    onBack: () -> Unit,
    onBackup: (List<SentenceEntry>) -> Unit,
    onBackupReminderEnabledChange: (Boolean) -> Unit,
    onBackupReminderDaysChange: (Int) -> Unit,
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
                BackupReminderSettingsCard(
                    state = backupReminder,
                    onEnabledChange = onBackupReminderEnabledChange,
                    onDaysChange = onBackupReminderDaysChange
                )
            }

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
private fun BackupReminderSettingsCard(
    state: BackupReminderState,
    onEnabledChange: (Boolean) -> Unit,
    onDaysChange: (Int) -> Unit
) {
    SectionCard(title = "自动备份提醒") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "上次备份时间：${formatBackupReminderTime(state.lastBackupAt)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (state.enabled) {
                    val days = state.daysUntilNextReminder()
                    Text(
                        text = if (days == null) "完成一次备份后开始计算下次提醒" else "距下次备份提醒还有 ${days} 天",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(checked = state.enabled, onCheckedChange = onEnabledChange)
        }

        if (state.enabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("提醒周期", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(
                    onClick = { onDaysChange(state.reminderDays - 1) },
                    enabled = state.reminderDays > 1,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("-")
                }
                Text("${state.reminderDays} 天", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
                    onClick = { onDaysChange(state.reminderDays + 1) },
                    enabled = state.reminderDays < 365,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("+")
                }
            }
            Text(
                "可设置范围：1 到 365 天，默认 30 天。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatBackupReminderTime(value: Long): String {
    if (value <= 0L) return "暂无备份记录"
    return SimpleDateFormat("yyyy年M月d日 HH:mm", Locale.CHINA).format(Date(value))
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
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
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
    color: Color,
    compact: Boolean = false
) {
    Card(
        modifier = Modifier.width(if (compact) 76.dp else 136.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 8.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value.toString(), style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.16f)) {
                Text("$percent%", modifier = Modifier.padding(horizontal = if (compact) 6.dp else 10.dp, vertical = 3.dp), color = color, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private data class ChartSlice(val label: String, val value: Int, val color: Color)

@Composable
private fun InteractiveDonutChart(items: List<ChartSlice>, modifier: Modifier = Modifier) {
    var selectedIndex by remember(items) { mutableStateOf<Int?>(null) }
    val total = items.sumOf { it.value }.coerceAtLeast(1)
    val selected = selectedIndex?.let { items.getOrNull(it) }
    val percent = selected?.let { (it.value * 100f / total).roundToInt() }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .size(142.dp)
                .pointerInput(items) {
                    detectTapGestures { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = offset.x - center.x
                        val dy = offset.y - center.y
                        val distance = kotlin.math.sqrt(dx * dx + dy * dy)
                        val outer = min(size.width, size.height) / 2f
                        val inner = outer - 26.dp.toPx()
                        if (distance !in inner..outer) {
                            selectedIndex = null
                            return@detectTapGestures
                        }
                        val touchAngle = ((atan2(dy, dx) * 180f / PI.toFloat()) + 450f) % 360f
                        var start = 0f
                        selectedIndex = items.indexOfFirst { item ->
                            val sweep = item.value * 360f / total
                            val matched = touchAngle >= start && touchAngle < start + sweep
                            start += sweep
                            matched
                        }.takeIf { it >= 0 }
                    }
                }
        ) {
            var startAngle = -90f
            val strokeWidth = 24.dp.toPx()
            items.forEachIndexed { index, item ->
                val sweep = if (item.value == 0) 0f else item.value * 360f / total
                val midAngle = (startAngle + sweep / 2f) * PI.toFloat() / 180f
                val pull = if (selectedIndex == index) 9.dp.toPx() else 0f
                val offset = Offset(cos(midAngle) * pull, sin(midAngle) * pull)
                drawArc(
                    color = item.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = offset,
                    size = Size(size.width, size.height),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(selected?.label ?: "来源", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (percent != null) {
                Text("$percent%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SourceLegend(items: List<ChartSlice>) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        items.filter { it.value > 0 }.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(item.color)
                )
                Text(
                    item.label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(item.value.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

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

@Composable
private fun CurrentMonthHeatmap(entries: List<SentenceEntry>, modifier: Modifier = Modifier) {
    val monthHeatmap = remember(entries) { currentMonthHeatmap(entries) }
    val maxCount = monthHeatmap.dayCounts.values.maxOrNull() ?: 1
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("${monthHeatmap.monthLabel}热力图", style = MaterialTheme.typography.titleSmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("日", "一", "二", "三", "四", "五", "六").forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.width(24.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            monthHeatmap.cells.chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    week.forEach { day ->
                        if (day == null) {
                            Box(modifier = Modifier.size(24.dp))
                        } else {
                            val count = monthHeatmap.dayCounts[day] ?: 0
                            val alpha = if (count == 0) 0.18f else 0.32f + (count.toFloat() / maxCount * 0.58f)
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (count == 0) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = alpha.coerceIn(0.32f, 0.9f))
                                    )
                            )
                        }
                    }
                }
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

private data class QuickEntry(
    val title: String,
    val count: Int,
    val onClick: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickEntryGrid(entries: List<QuickEntry>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        entries.forEach { item ->
            FilledTonalButton(
                onClick = item.onClick,
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("${item.title} ${item.count}")
            }
        }
    }
}

private data class YearProgress(
    val year: Int,
    val percent: Int,
    val progress: Float,
    val remainingDays: Int
)

private data class CurrentMonthHeatmapData(
    val monthLabel: String,
    val cells: List<Int?>,
    val dayCounts: Map<Int, Int>
)

private fun currentMonthHeatmap(entries: List<SentenceEntry>): CurrentMonthHeatmapData {
    val now = Calendar.getInstance(Locale.CHINA)
    return monthHeatmap(entries, now.get(Calendar.YEAR), now.get(Calendar.MONTH))
}

private fun monthHeatmap(entries: List<SentenceEntry>, year: Int, month: Int): CurrentMonthHeatmapData {
    val monthStart = Calendar.getInstance(Locale.CHINA).apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val daysInMonth = monthStart.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = monthStart.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    val dayCounts = entries
        .mapNotNull { entry ->
            val calendar = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = entry.createdAt }
            if (calendar.get(Calendar.YEAR) == year && calendar.get(Calendar.MONTH) == month) {
                calendar.get(Calendar.DAY_OF_MONTH)
            } else {
                null
            }
        }
        .groupingBy { it }
        .eachCount()
    val datedCells = List(firstDayOffset) { null } + (1..daysInMonth).map { it }
    val trailingCells = (7 - datedCells.size % 7).takeIf { it < 7 } ?: 0
    return CurrentMonthHeatmapData(
        monthLabel = SimpleDateFormat("M 月", Locale.CHINA).format(monthStart.time),
        cells = datedCells + List(trailingCells) { null },
        dayCounts = dayCounts
    )
}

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

private fun entryInReportPeriod(
    entry: SentenceEntry,
    type: ReportType,
    selectedYear: Int,
    anchorMillis: Long
): Boolean {
    val calendar = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = entry.createdAt }
    return when (type) {
        ReportType.Year -> calendar.get(Calendar.YEAR) == selectedYear
        ReportType.Month -> {
            val anchor = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = anchorMillis }
            calendar.get(Calendar.YEAR) == anchor.get(Calendar.YEAR) &&
                calendar.get(Calendar.MONTH) == anchor.get(Calendar.MONTH)
        }
        ReportType.Week -> {
            val start = weekStartMillis(anchorMillis)
            entry.createdAt >= start && entry.createdAt < start + 7L * 24L * 60L * 60L * 1000L
        }
    }
}

private fun reportPeriodLabel(type: ReportType, selectedYear: Int, anchorMillis: Long): String {
    return when (type) {
        ReportType.Year -> "$selectedYear 年"
        ReportType.Month -> SimpleDateFormat("yyyy 年 M 月", Locale.CHINA).format(Date(anchorMillis))
        ReportType.Week -> {
            val days = weekDayStarts(anchorMillis)
            val start = SimpleDateFormat("M.d", Locale.CHINA).format(Date(days.first()))
            val end = SimpleDateFormat("M.d", Locale.CHINA).format(Date(days.last()))
            "$start - $end"
        }
    }
}

private fun shiftReportAnchor(type: ReportType, anchorMillis: Long, amount: Int): Long {
    return Calendar.getInstance(Locale.CHINA).apply {
        timeInMillis = anchorMillis
        when (type) {
            ReportType.Week -> add(Calendar.WEEK_OF_YEAR, amount)
            ReportType.Month -> add(Calendar.MONTH, amount)
            ReportType.Year -> add(Calendar.YEAR, amount)
        }
    }.timeInMillis
}

private fun weekDayStarts(anchorMillis: Long): List<Long> {
    val start = weekStartMillis(anchorMillis)
    return (0..6).map { start + it * 24L * 60L * 60L * 1000L }
}

private fun weekStartMillis(anchorMillis: Long): Long {
    return Calendar.getInstance(Locale.CHINA).apply {
        timeInMillis = anchorMillis
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun buildReportMetrics(entries: List<SentenceEntry>): List<ReportMetric> {
    val commonTag = entries
        .flatMap { parseTags(it.tags, it.tagCategories) }
        .groupingBy { it.name }
        .eachCount()
        .maxByOrNull { it.value }
    val commonSource = entries
        .map { it.source.ifBlank { "未标来源" } }
        .groupingBy { it }
        .eachCount()
        .maxByOrNull { it.value }
    val longest = entries.maxByOrNull { it.body.length }
    val favoriteCategory = entries
        .filter { it.isFavorite }
        .flatMap { parseTags(it.tags, it.tagCategories).map { tag -> tag.category.ifBlank { "未分类" } } }
        .groupingBy { it }
        .eachCount()
        .maxByOrNull { it.value }

    return listOf(
        ReportMetric("新增数量", "${entries.size}", "本周期写下的句子"),
        ReportMetric("最常用标签", commonTag?.key ?: "暂无", commonTag?.let { "${it.value} 次" } ?: "还没有标签"),
        ReportMetric("最常见来源", commonSource?.key ?: "暂无", commonSource?.let { "${it.value} 条" } ?: "还没有来源"),
        ReportMetric("最长句子", longest?.body?.length?.toString() ?: "0", longest?.body?.take(18) ?: "还没有句子"),
        ReportMetric("最常收藏类别", favoriteCategory?.key ?: "暂无", favoriteCategory?.let { "${it.value} 条收藏" } ?: "收藏句子暂无类别")
    )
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
    val year = now.get(Calendar.YEAR)
    val passedDays = now.get(Calendar.DAY_OF_YEAR)
    val totalDays = now.getActualMaximum(Calendar.DAY_OF_YEAR).coerceAtLeast(1)
    val progress = (passedDays.toFloat() / totalDays).coerceIn(0f, 1f)
    return YearProgress(
        year = year,
        percent = (progress * 100f).roundToInt(),
        progress = progress,
        remainingDays = (totalDays - passedDays).coerceAtLeast(0)
    )
}

private fun saveYearReportImage(
    context: Context,
    year: Int,
    profile: UserProfile,
    entries: List<SentenceEntry>,
    layout: YearReportLayout
): Uri? {
    return runCatching {
        val bitmap = createYearReportBitmap(context, year, profile, entries, layout)
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "sujian_year_report_${year}_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/SuJian")
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        resolver.openOutputStream(uri)?.use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        } ?: return null
        uri
    }.getOrNull()
}

private fun saveSentenceImage(context: Context, entry: SentenceEntry): Uri? {
    return runCatching {
        val bitmap = createSentenceExportBitmap(entry)
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "sujian_sentence_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/SuJian")
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        resolver.openOutputStream(uri)?.use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        } ?: return null
        uri
    }.getOrNull()
}

private fun createSentenceExportBitmap(entry: SentenceEntry): Bitmap {
    val width = 1080
    val height = 1920
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(42, 37, 32)
        textSize = 48f
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.NORMAL)
    }
    val subPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(116, 104, 92)
        textSize = 30f
    }
    canvas.drawColor(android.graphics.Color.rgb(252, 249, 243))
    paint.color = android.graphics.Color.rgb(246, 240, 229)
    canvas.drawRoundRect(72f, 96f, width - 72f, height - 96f, 42f, 42f, paint)
    paint.color = android.graphics.Color.rgb(225, 213, 193)
    paint.style = android.graphics.Paint.Style.STROKE
    paint.strokeWidth = 3f
    canvas.drawRoundRect(96f, 128f, width - 96f, height - 128f, 28f, 28f, paint)
    paint.style = android.graphics.Paint.Style.FILL

    var y = 260f
    wrapExportText(entry.body, textPaint, width - 240f).take(26).forEach { line ->
        canvas.drawText(line, 132f + entry.textIndent * 2f, y, textPaint)
        y += 76f
    }
    canvas.drawText(formatDate(entry.createdAt), 132f, height - 220f, subPaint)
    canvas.drawText("素笺", width - 220f, height - 220f, subPaint)
    return bitmap
}

private fun wrapExportText(text: String, paint: android.graphics.Paint, maxWidth: Float): List<String> {
    val lines = mutableListOf<String>()
    text.split('\n').forEach { paragraph ->
        var line = ""
        paragraph.forEach { char ->
            val next = line + char
            if (paint.measureText(next) > maxWidth && line.isNotEmpty()) {
                lines += line
                line = char.toString()
            } else {
                line = next
            }
        }
        if (line.isNotBlank()) lines += line
    }
    return lines.ifEmpty { listOf("") }
}

private fun shareImage(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "分享素笺年报"))
}

private fun createYearReportBitmap(
    context: Context,
    year: Int,
    profile: UserProfile,
    entries: List<SentenceEntry>,
    layout: YearReportLayout
): Bitmap {
    val width = 1080
    val columns = layout.columns
    val monthWidth = (width - 96 - (columns - 1) * 28) / columns
    val monthHeight = if (layout == YearReportLayout.TwelveByThirtyOne) 300 else 230
    val rows = (12 + columns - 1) / columns
    val height = 260 + rows * monthHeight + (rows - 1) * 34 + 92
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(35, 32, 29)
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
    }
    val subPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(92, 86, 78)
    }
    canvas.drawColor(android.graphics.Color.rgb(252, 249, 243))

    paint.color = android.graphics.Color.rgb(232, 226, 216)
    canvas.drawCircle(96f, 112f, 48f, paint)
    val avatarInitial = profile.username.firstOrNull()?.toString() ?: "素"
    textPaint.textSize = 44f
    textPaint.textAlign = android.graphics.Paint.Align.CENTER
    canvas.drawText(avatarInitial, 96f, 128f, textPaint)
    textPaint.textAlign = android.graphics.Paint.Align.LEFT
    textPaint.textSize = 52f
    canvas.drawText(profile.username, 168f, 104f, textPaint)
    subPaint.textSize = 34f
    canvas.drawText(profile.tagline, 168f, 154f, subPaint)
    textPaint.textSize = 38f
    canvas.drawText("$year 年报", 48f, 228f, textPaint)

    var y = 276f
    val monthGap = 28
    val rowGap = 34
    (0..11).forEach { month ->
        val col = month % columns
        val row = month / columns
        val x = 48f + col * (monthWidth + monthGap)
        y = 276f + row * (monthHeight + rowGap)
        drawReportMonth(canvas, x, y, monthWidth.toFloat(), monthHeatmap(entries, year, month))
    }

    subPaint.textSize = 28f
    subPaint.textAlign = android.graphics.Paint.Align.CENTER
    canvas.drawText("由素笺生成 · 本地离线句子记录", width / 2f, height - 42f, subPaint)
    return bitmap
}

private fun drawReportMonth(
    canvas: android.graphics.Canvas,
    x: Float,
    y: Float,
    width: Float,
    data: CurrentMonthHeatmapData
) {
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(35, 32, 29)
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        textSize = 34f
    }
    val labelPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(96, 91, 84)
        textSize = 22f
        textAlign = android.graphics.Paint.Align.CENTER
    }
    canvas.drawText(data.monthLabel, x, y, textPaint)
    val cell = (width - 6 * 8f) / 7f
    val startY = y + 42f
    listOf("日", "一", "二", "三", "四", "五", "六").forEachIndexed { index, label ->
        canvas.drawText(label, x + index * (cell + 8f) + cell / 2f, startY, labelPaint)
    }
    val maxCount = data.dayCounts.values.maxOrNull() ?: 1
    data.cells.chunked(7).forEachIndexed { weekIndex, week ->
        week.forEachIndexed { dayIndex, day ->
            if (day != null) {
                val count = data.dayCounts[day] ?: 0
                val alpha = if (count == 0) 34 else (88 + count * 150 / maxCount).coerceIn(88, 230)
                paint.color = if (count == 0) {
                    android.graphics.Color.argb(alpha, 232, 226, 216)
                } else {
                    android.graphics.Color.argb(alpha, 49, 91, 82)
                }
                val left = x + dayIndex * (cell + 8f)
                val top = startY + 18f + weekIndex * (cell + 8f)
                canvas.drawRoundRect(left, top, left + cell, top + cell, 7f, 7f, paint)
            }
        }
    }
}

private val statColors = listOf(
    Color(0xFF159B65),
    Color(0xFF2F80ED),
    Color(0xFFD85B25),
    Color(0xFF8A4FBA),
    Color(0xFFE09A00),
    Color(0xFF757575)
)

private val brightChartColors = listOf(
    Color(0xFF18C37E),
    Color(0xFF4F8CFF),
    Color(0xFFFFB020),
    Color(0xFFFF6B6B),
    Color(0xFF9B6BFF),
    Color(0xFF24C6DC)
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
    albums: List<AlbumEntry>,
    onChange: ((EditorState) -> EditorState) -> Unit,
    onBack: () -> Unit,
    onSaveDraft: () -> Unit,
    onCreateAlbum: (String) -> Unit,
    onPublish: () -> Unit
) {
    var tagDialogOpen by remember { mutableStateOf(false) }
    var sourceDialogOpen by remember { mutableStateOf(false) }
    var albumDialogOpen by remember { mutableStateOf(false) }
    val canSaveDraft = state.editing?.isDraft != false
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        copySentenceImageFromUri(context, uri)?.let { savedUri ->
            onChange { it.copy(imageUri = savedUri) }
        }
    }
    BackHandler(onBack = onBack)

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
                    if (canSaveDraft) {
                        TextButton(onClick = onSaveDraft, enabled = state.body.isNotBlank()) {
                            Text("存草稿")
                        }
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
                        SentenceImagePicker(
                            imageUri = state.imageUri,
                            onPick = { imagePicker.launch("image/*") },
                            onClear = { onChange { it.copy(imageUri = "") } }
                        )

                        OutlinedTextField(
                            value = state.body,
                            onValueChange = { value -> onChange { it.copy(body = value) } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = state.textIndent.dp),
                            minLines = 7,
                            label = { Text("摘一片轻盈的文字，让它栖居于此……") },
                            textStyle = editorTextStyle(state),
                            shape = RoundedCornerShape(8.dp)
                        )

                        RichTextToolbar(state = state, onChange = onChange)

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
                                text = "${state.characterCount} 字",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PublishActionButton(
                                icon = { Icon(Icons.Default.BookmarkBorder, contentDescription = null) },
                                title = if (state.selectedTags.isEmpty()) "添加标签" else "标签：${state.selectedTags.joinToString("、") { it.name }}",
                                modifier = Modifier.weight(1f),
                                onClick = { tagDialogOpen = true }
                            )
                            PublishActionButton(
                                icon = { Icon(Icons.Default.LibraryBooks, contentDescription = null) },
                                title = state.source?.let { "来源：${it.category} · ${it.name}" } ?: "添加来源",
                                modifier = Modifier.weight(1f),
                                onClick = { sourceDialogOpen = true }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PublishActionButton(
                                icon = { Icon(Icons.Default.Inbox, contentDescription = null) },
                                title = selectedAlbumTitle(albums, state.selectedAlbumIds),
                                modifier = Modifier.weight(1f),
                                onClick = { albumDialogOpen = true }
                            )
                            PublishActionButton(
                                icon = { Icon(Icons.Default.Palette, contentDescription = null) },
                                title = "设置模板",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    Toast.makeText(context, "模板设置稍后完善", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }

            if (false) {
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
                        ActionRow(
                            icon = { Icon(Icons.Default.Inbox, contentDescription = null) },
                            title = selectedAlbumTitle(albums, state.selectedAlbumIds),
                            onClick = { albumDialogOpen = true }
                        )
                    }
                }
                }
            }

            item {
                PublishNoteArea(
                    note = state.note,
                    onNoteChange = { value -> onChange { it.copy(note = value) } }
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

    if (albumDialogOpen) {
        AlbumPickerDialog(
            albums = albums,
            selectedIds = state.selectedAlbumIds,
            onDismiss = { albumDialogOpen = false },
            onSelectedChange = { selectedIds -> onChange { it.copy(selectedAlbumIds = selectedIds) } },
            onCreateAlbum = onCreateAlbum
        )
    }
}

@Composable
private fun PublishActionButton(
    icon: @Composable () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 10.dp)
    ) {
        icon()
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start
        )
        Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PublishNoteArea(
    note: String,
    onNoteChange: (String) -> Unit
) {
    val context = LocalContext.current
    var touched by remember { mutableStateOf(false) }
    LaunchedEffect(note, touched) {
        if (touched && note.isNotBlank()) {
            delay(650)
            Toast.makeText(context, "备注成功", Toast.LENGTH_SHORT).show()
            touched = false
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
        ) {
            val segment = 12.dp.toPx()
            val gap = 8.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = Color.Gray.copy(alpha = 0.45f),
                    start = androidx.compose.ui.geometry.Offset(x, 0f),
                    end = androidx.compose.ui.geometry.Offset((x + segment).coerceAtMost(size.width), 0f),
                    strokeWidth = 1.dp.toPx()
                )
                x += segment + gap
            }
        }
        OutlinedTextField(
            value = note,
            onValueChange = { value ->
                touched = true
                onNoteChange(value)
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            label = {
                Text(
                    "备注",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                )
            },
            shape = RoundedCornerShape(8.dp)
        )
    }

}

@Composable
private fun SentenceImagePicker(
    imageUri: String,
    onPick: () -> Unit,
    onClear: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2.4f)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        if (imageUri.isNotBlank()) {
            StoredImage(
                imageUri = imageUri,
                modifier = Modifier.fillMaxSize(),
                contentDescription = "句子图片"
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(onClick = onPick, shape = RoundedCornerShape(8.dp)) {
                    Text("更换")
                }
                FilledTonalButton(onClick = onClear, shape = RoundedCornerShape(8.dp)) {
                    Text("移除")
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                OutlinedButton(onClick = onPick, shape = RoundedCornerShape(8.dp)) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("选择图片")
                }
            }
        }
    }
}

@Composable
private fun RichTextToolbar(
    state: EditorState,
    onChange: ((EditorState) -> EditorState) -> Unit
) {
    val colors = listOf("#24211E", "#315B52", "#8A5A44", "#D49B2A", "#B3261E")

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        item { FormatTextChip("B", state.isBold) { onChange { it.copy(isBold = !it.isBold) } } }
        item { FormatTextChip("I", state.isItalic) { onChange { it.copy(isItalic = !it.isItalic) } } }
        item { FormatTextChip("U", state.isUnderline) { onChange { it.copy(isUnderline = !it.isUnderline) } } }
        item { FormatTextChip("左", state.textAlign == "start") { onChange { it.copy(textAlign = "start") } } }
        item { FormatTextChip("中", state.textAlign == "center") { onChange { it.copy(textAlign = "center") } } }
        item { FormatTextChip("右", state.textAlign == "end") { onChange { it.copy(textAlign = "end") } } }
        item { FormatTextChip("缩-", false) { onChange { it.copy(textIndent = (it.textIndent - 12).coerceAtLeast(0)) } } }
        item { FormatTextChip("缩+", state.textIndent > 0) { onChange { it.copy(textIndent = (it.textIndent + 12).coerceAtMost(48)) } } }
        item { FormatTextChip("A-", false) { onChange { it.copy(textSize = (it.textSize - 2).coerceAtLeast(14)) } } }
        item { FormatTextChip("${state.textSize}sp", false) { onChange { it.copy(textSize = (it.textSize + 2).coerceAtMost(30)) } } }
        colors.forEach { color ->
            item {
                TextButton(
                    onClick = { onChange { it.copy(textColor = color) } },
                    modifier = Modifier.size(36.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (state.textColor == color) 28.dp else 22.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(parseHexColor(color))
                    )
                }
            }
        }
    }
}

@Composable
private fun FormatTextChip(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = text,
                fontWeight = if (text == "B") FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (text == "I") FontStyle.Italic else FontStyle.Normal,
                textDecoration = if (text == "U") TextDecoration.Underline else TextDecoration.None
            )
        }
    )
}

private fun editorTextStyle(state: EditorState): TextStyle {
    return TextStyle(
        color = parseHexColor(state.textColor),
        fontSize = state.textSize.sp,
        fontWeight = if (state.isBold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (state.isItalic) FontStyle.Italic else FontStyle.Normal,
        textDecoration = if (state.isUnderline) TextDecoration.Underline else TextDecoration.None,
        textAlign = when (state.textAlign) {
            "center" -> TextAlign.Center
            "end" -> TextAlign.End
            else -> TextAlign.Start
        }
    )
}

private fun entryTextStyle(entry: SentenceEntry): TextStyle {
    return TextStyle(
        color = parseHexColor(entry.textColor),
        fontSize = entry.textSize.sp,
        fontWeight = if (entry.isBold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (entry.isItalic) FontStyle.Italic else FontStyle.Normal,
        textDecoration = if (entry.isUnderline) TextDecoration.Underline else TextDecoration.None,
        textAlign = when (entry.textAlign) {
            "center" -> TextAlign.Center
            "end" -> TextAlign.End
            else -> TextAlign.Start
        }
    )
}

private fun parseHexColor(raw: String): Color {
    return runCatching { Color(android.graphics.Color.parseColor(raw)) }.getOrDefault(Color(0xFF24211E))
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

private fun selectedAlbumTitle(albums: List<AlbumEntry>, selectedIds: Set<Long>): String {
    if (selectedIds.isEmpty()) return "加入专辑"
    val names = albums.filter { it.id in selectedIds }.map { it.name }
    return if (names.isEmpty()) "已选择 ${selectedIds.size} 个专辑" else "专辑：${names.joinToString("、")}"
}

@Composable
private fun AlbumPickerDialog(
    albums: List<AlbumEntry>,
    selectedIds: Set<Long>,
    onDismiss: () -> Unit,
    onSelectedChange: (Set<Long>) -> Unit,
    onCreateAlbum: (String) -> Unit
) {
    var customName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("加入专辑") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (albums.isEmpty()) {
                    Text(
                        "还没有专辑，可以先新建一个，也可以不选择专辑直接保存。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    albums.forEach { album ->
                        val checked = album.id in selectedIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onSelectedChange(
                                        if (checked) selectedIds - album.id else selectedIds + album.id
                                    )
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    onSelectedChange(
                                        if (checked) selectedIds - album.id else selectedIds + album.id
                                    )
                                }
                            )
                            Icon(Icons.Default.LibraryBooks, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                album.name,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HorizontalDivider()
                Text("现场新建专辑", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it.take(24) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("专辑名称") }
                    )
                    Button(
                        onClick = {
                            val name = customName.trim()
                            if (name.isNotBlank()) {
                                onCreateAlbum(name)
                                customName = ""
                            }
                        },
                        enabled = customName.isNotBlank()
                    ) {
                        Text("新建")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("完成")
            }
        },
        dismissButton = {
            TextButton(onClick = { onSelectedChange(emptySet()) }) {
                Text("清空")
            }
        }
    )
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun SentenceCard(
    entry: SentenceEntry,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val sentenceFont = LocalSentenceFontFamily.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onDoubleClick = onOpenDetail
            ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (entry.imageUri.isNotBlank()) {
                StoredImage(
                    imageUri = entry.imageUri,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2.4f)
                        .clip(RoundedCornerShape(6.dp)),
                    contentDescription = "句子图片"
                )
            }
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = entry.body,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = entry.textIndent.dp),
                    style = entryTextStyle(entry).merge(TextStyle(fontFamily = sentenceFont)),
                    maxLines = 8,
                    overflow = TextOverflow.Ellipsis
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
            if (false && tagItems.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tagItems.forEach { tag ->
                        AssistChip(onClick = {}, label = { Text("${tag.category} · ${tag.name}") })
                    }
                }
            }

            if (false && (entry.source.isNotBlank() || entry.note.isNotBlank())) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (entry.source.isNotBlank()) {
                        MetaLine(label = "来源", value = "${entry.sourceCategory.ifBlank { "未分类" }} · ${entry.source}")
                    }
                    if (entry.note.isNotBlank()) {
                        MetaLine(label = "备注", value = entry.note)
                    }
                }
            }

            SentenceCardMetaLine(entry = entry)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatDate(entry.createdAt),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (false) IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑")
                }
                if (false) IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "删除")
                }
            }
        }
    }
}

@Composable
private fun SentenceCardMetaLine(entry: SentenceEntry) {
    val tags = parseTags(entry.tags, entry.tagCategories)
    val hasSource = entry.source.isNotBlank()
    if (tags.isEmpty() && !hasSource) return

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (tags.isNotEmpty()) {
            MetaInlineLabel("标签")
            Text(
                text = tags.joinToString("  ") { it.name },
                modifier = Modifier.weight(1f, fill = false),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
        if (hasSource) {
            Spacer(modifier = Modifier.width(10.dp))
            MetaInlineLabel("来源")
            Text(
                text = "${entry.sourceCategory.ifBlank { "未分类" }} · ${entry.source}",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetaInlineLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(end = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.tertiary,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun ProfileGenderSelector(value: String, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("保密", "男", "女")

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("性别：${value.ifBlank { DefaultGender }}", modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
            Icon(Icons.Default.ExpandMore, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ProfileBirthdaySelector(birthdayMillis: Long, onChange: (Long) -> Unit) {
    val calendar = remember(birthdayMillis) {
        Calendar.getInstance(Locale.CHINA).apply { timeInMillis = birthdayMillis.takeIf { it > 0L } ?: todayStartMillisForUi() }
    }
    var year by remember(birthdayMillis) { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var month by remember(birthdayMillis) { mutableStateOf(calendar.get(Calendar.MONTH) + 1) }
    var day by remember(birthdayMillis) { mutableStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }

    fun commit(nextYear: Int = year, nextMonth: Int = month, nextDay: Int = day) {
        val maxDay = maxDayOfMonth(nextYear, nextMonth)
        val safeDay = nextDay.coerceIn(1, maxDay)
        year = nextYear
        month = nextMonth
        day = safeDay
        onChange(
            Calendar.getInstance(Locale.CHINA).apply {
                set(Calendar.YEAR, nextYear)
                set(Calendar.MONTH, nextMonth - 1)
                set(Calendar.DAY_OF_MONTH, safeDay)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("生日", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DatePartDropdown(
                label = "年",
                value = year,
                options = ((Calendar.getInstance(Locale.CHINA).get(Calendar.YEAR) - 100)..Calendar.getInstance(Locale.CHINA).get(Calendar.YEAR)).toList().reversed(),
                modifier = Modifier.weight(1.2f),
                onChange = { commit(nextYear = it) }
            )
            DatePartDropdown(
                label = "月",
                value = month,
                options = (1..12).toList(),
                modifier = Modifier.weight(1f),
                onChange = { commit(nextMonth = it) }
            )
            DatePartDropdown(
                label = "日",
                value = day,
                options = (1..maxDayOfMonth(year, month)).toList(),
                modifier = Modifier.weight(1f),
                onChange = { commit(nextDay = it) }
            )
        }
    }
}

@Composable
private fun DatePartDropdown(
    label: String,
    value: Int,
    options: List<Int>,
    modifier: Modifier = Modifier,
    onChange: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text("$value$label", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Column(
                modifier = Modifier
                    .height(240.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text("$option$label") },
                        onClick = {
                            onChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

private fun todayStartMillisForUi(): Long {
    return Calendar.getInstance(Locale.CHINA).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun maxDayOfMonth(year: Int, month: Int): Int {
    return Calendar.getInstance(Locale.CHINA).apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, 1)
    }.getActualMaximum(Calendar.DAY_OF_MONTH)
}

@Composable
private fun StoredImage(
    imageUri: String,
    modifier: Modifier = Modifier,
    contentDescription: String?
) {
    val context = LocalContext.current
    val imageBitmap = remember(imageUri) {
        imageUri.takeIf { it.isNotBlank() }?.let { raw ->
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
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ProfileAvatar(avatarUri: String, modifier: Modifier = Modifier) {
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

private fun copySentenceImageFromUri(context: Context, source: Uri): String? {
    return runCatching {
        val directory = File(context.filesDir, "sentence_images")
        if (!directory.exists()) directory.mkdirs()
        val file = File(directory, "sentence_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(source)?.use { input ->
            FileOutputStream(file).use { output -> input.copyTo(output) }
        }
        Uri.fromFile(file).toString()
    }.getOrNull()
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
