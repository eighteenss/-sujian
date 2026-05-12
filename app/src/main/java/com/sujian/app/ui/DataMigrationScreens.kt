package com.sujian.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportBackupScreen(
    modifier: Modifier = Modifier,
    importStatus: ImportStatus?,
    onBack: () -> Unit,
    onImport: (String) -> Unit,
    onClearImportStatus: () -> Unit
) {
    var backupPath by remember { mutableStateOf("") }
    val running = importStatus == ImportStatus.Running

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text("数据导入") },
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
            DataPanel(title = "导入备份") {
                Text(
                    text = "填写备份 json 文件路径后导入。当前版本先恢复文本数据，导入预览、冲突处理和图片 zip 恢复会在后续阶段补齐。",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = backupPath,
                    onValueChange = { backupPath = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("备份文件路径") },
                    minLines = 2,
                    shape = RoundedCornerShape(8.dp)
                )
                Button(
                    onClick = { onImport(backupPath.trim()) },
                    enabled = backupPath.isNotBlank() && !running,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (running) "导入中..." else "开始导入")
                }
            }
        }
    }

    when (importStatus) {
        is ImportStatus.Success -> AlertDialog(
            onDismissRequest = onClearImportStatus,
            title = { Text("导入完成") },
            text = { Text("已导入 ${importStatus.count} 条句子。") },
            confirmButton = {
                TextButton(onClick = onClearImportStatus) {
                    Text("知道了")
                }
            }
        )
        is ImportStatus.Error -> AlertDialog(
            onDismissRequest = onClearImportStatus,
            title = { Text("导入失败") },
            text = { Text(importStatus.message) },
            confirmButton = {
                TextButton(onClick = onClearImportStatus) {
                    Text("知道了")
                }
            }
        )
        ImportStatus.Running, null -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataMigrationGuideScreen(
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
                title = { Text("数据迁移说明") },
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
                DataPanel(title = "换机步骤") {
                    Text("1. 在旧手机进入设置 > 数据备份，选择需要保存的月份、标签和来源。")
                    Text("2. 备份完成后，把备份文件复制到新手机可访问的目录。")
                    Text("3. 在新手机进入设置 > 数据导入，填写备份文件路径并执行导入。")
                }
            }
            item {
                DataPanel(title = "当前限制") {
                    Text("第一版导入先保证文本数据可恢复。")
                    Text("后续还需要补齐导入预览、stableId 冲突处理、图片真实文件打包和完整性检查。")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflinePrivacyScreen(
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
                title = { Text("离线与隐私说明") },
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
                DataPanel(title = "本地离线") {
                    Text("素笺当前按本地离线应用设计，句子、标签、来源、专辑等数据保存在手机本地数据库。")
                    Text("当前版本没有接入云端账号、云数据库或自动同步服务。")
                }
            }
            item {
                DataPanel(title = "你需要注意") {
                    Text("卸载应用、清除应用数据或更换手机前，请先使用数据备份。")
                    Text("备份文件需要由你自己保存和迁移，应用不会自动上传。")
                }
            }
        }
    }
}

@Composable
private fun DataPanel(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
