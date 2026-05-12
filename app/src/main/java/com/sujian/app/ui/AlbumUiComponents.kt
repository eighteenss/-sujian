package com.sujian.app.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.sujian.app.data.AlbumEntry
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

@Composable
fun AlbumCover(
    album: AlbumEntry,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageBitmap = remember(album.coverUri) {
        album.coverUri.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(raw))?.use { input ->
                    BitmapFactory.decodeStream(input)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = "专辑封面",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                Icons.Default.LibraryBooks,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun AlbumHeaderCard(
    album: AlbumEntry,
    sentenceCount: Int,
    updatedText: String,
    onAddSentence: () -> Unit,
    onEditAlbum: () -> Unit,
    onPrivateClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumCover(album = album, modifier = Modifier.size(88.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(album.name, style = MaterialTheme.typography.titleLarge)
                        if (album.isPrivate) {
                            AssistChip(onClick = onPrivateClick, label = { Text("私密") })
                        }
                    }
                    Text(
                        album.description.ifBlank { "暂无专辑描述" },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3
                    )
                    Text(
                        "$sentenceCount 条句子 · 更新于 $updatedText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onAddSentence,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("加入句子")
                }
                OutlinedButton(
                    onClick = onEditAlbum,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("编辑专辑")
                }
            }
        }
    }
}

@Composable
fun AlbumEditDialog(
    album: AlbumEntry,
    sentenceCount: Int,
    targetAlbums: List<AlbumEntry>,
    onDismiss: () -> Unit,
    onConfirm: (AlbumEntry) -> Unit,
    onDeleteAlbum: () -> Unit,
    onBatchRemove: () -> Unit,
    onBatchMove: () -> Unit
) {
    val context = LocalContext.current
    var name by remember(album.id, album.name) { mutableStateOf(album.name) }
    var description by remember(album.id, album.description) { mutableStateOf(album.description) }
    var coverUri by remember(album.id, album.coverUri) { mutableStateOf(album.coverUri) }
    var sortMode by remember(album.id, album.sortMode) { mutableStateOf(album.sortMode) }
    var isPrivate by remember(album.id, album.isPrivate) { mutableStateOf(album.isPrivate) }
    var privatePasswordHash by remember(album.id, album.privatePasswordHash) { mutableStateOf(album.privatePasswordHash) }
    var expanded by remember { mutableStateOf(false) }
    var showPrivatePasswordDialog by remember { mutableStateOf(false) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        copyAlbumCoverFromUri(context, uri)?.let { savedUri -> coverUri = savedUri }
    }
    val trimmed = name.trim()
    val sortOptions = listOf(
        "updated_desc" to "最近更新优先",
        "created_desc" to "最新创建优先",
        "created_asc" to "最早创建优先",
        "updated_asc" to "最早更新优先"
    )

    if (showPrivatePasswordDialog) {
        AlbumEditPasswordSetDialog(
            onDismiss = { showPrivatePasswordDialog = false },
            onConfirm = { password ->
                privatePasswordHash = hashAlbumPassword(password)
                isPrivate = true
                showPrivatePasswordDialog = false
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑专辑") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumCover(album = album.copy(coverUri = coverUri), modifier = Modifier.size(72.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { imagePicker.launch("image/*") },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("更换封面")
                        }
                        if (coverUri.isNotBlank()) {
                            TextButton(onClick = { coverUri = "" }) {
                                Text("清除封面")
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(32) },
                    label = { Text("专辑名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(120) },
                    label = { Text("专辑描述") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                Box {
                    OutlinedButton(onClick = { expanded = true }, shape = RoundedCornerShape(8.dp)) {
                        Text(sortOptions.firstOrNull { it.first == sortMode }?.second ?: "最近更新优先")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        sortOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.second) },
                                onClick = {
                                    sortMode = option.first
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = isPrivate,
                        onCheckedChange = { checked ->
                            if (checked && privatePasswordHash.isBlank()) {
                                showPrivatePasswordDialog = true
                            } else {
                                isPrivate = checked
                                if (!checked) privatePasswordHash = ""
                            }
                        }
                    )
                    Text("设为私密专辑")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onBatchRemove,
                        enabled = sentenceCount > 0,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("批量移除")
                    }
                    OutlinedButton(
                        onClick = onBatchMove,
                        enabled = sentenceCount > 0 && targetAlbums.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("批量移动到")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = trimmed.isNotEmpty(),
                onClick = {
                    onConfirm(
                        album.copy(
                            name = trimmed,
                            description = description.trim(),
                            coverUri = coverUri,
                            sortMode = sortMode,
                            isPrivate = isPrivate,
                            privatePasswordHash = privatePasswordHash
                        )
                    )
                }
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onDeleteAlbum) {
                    Text("删除专辑")
                }
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
            }
        }
    )
}

@Composable
private fun AlbumEditPasswordSetDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val valid = password.length >= 4 && password == confirm

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("设置专辑密码") },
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
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

private fun hashAlbumPassword(password: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}

private fun copyAlbumCoverFromUri(context: Context, source: Uri): String? {
    return runCatching {
        val directory = File(context.filesDir, "album_covers")
        if (!directory.exists()) directory.mkdirs()
        val file = File(directory, "album_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(source)?.use { input ->
            FileOutputStream(file).use { output -> input.copyTo(output) }
        }
        Uri.fromFile(file).toString()
    }.getOrNull()
}
