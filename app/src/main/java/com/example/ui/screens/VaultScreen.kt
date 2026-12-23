package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.VaultItemEntity
import com.example.security.CryptoManager
import com.example.ui.components.BoltCard
import com.example.ui.components.BoltWellTextField
import com.example.ui.components.CartoonCategoryBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.WarningAmber

private val VaultCategories = listOf("All", "Banking", "Social", "Email", "Work", "Shopping", "General")

@Composable
fun VaultScreen(
    items: List<VaultItemEntity>,
    onSaveItem: (Long, String, String, String, String, String, String) -> Unit,
    onDeleteItem: (VaultItemEntity) -> Unit,
    onLockNow: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showEditor by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<VaultItemEntity?>(null) }
    val revealedMap = remember { mutableStateMapOf<Long, Boolean>() }

    val filtered = remember(items, query, selectedCategory) {
        items.filter { item ->
            val matchCat = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
            val q = query.trim().lowercase()
            val matchQ = q.isEmpty() || item.title.lowercase().contains(q) || item.username.lowercase().contains(q) || item.url.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    fun copyToClipboard(label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        onMessage("$label copied to clipboard")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Password Vault", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("AES-256-GCM encrypted locally", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row {
                    IconButton(onClick = onLockNow) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Lock Vault", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { editingItem = null; showEditor = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add credential", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            BoltWellTextField(
                value = query,
                onValueChange = { query = it },
                label = "",
                placeholder = "Search site, app or email...",
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VaultCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Key,
                    title = if (items.isEmpty()) "Your vault is empty" else "No matching credentials",
                    subtitle = "Save logins securely with AES-256 encryption, strength scoring, and a strong password generator.",
                    actionLabel = "Add Credential",
                    onAction = { editingItem = null; showEditor = true }
                )
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val revealed = revealedMap[item.id] == true
                val decryptedPwd = remember(item.id, item.encryptedPassword, item.iv) {
                    CryptoManager.decrypt(item.encryptedPassword, item.iv)
                }
                val iconPair = when (item.category) {
                    "Banking" -> "bank" to "#4B68FF"
                    "Social" -> "heart" to "#EC4899"
                    "Email" -> "wifi" to "#0EA5E9"
                    "Work" -> "briefcase" to "#10B981"
                    "Shopping" -> "shopping" to "#F97316"
                    else -> "shield" to "#8B5CF6"
                }
                val strengthColor = when {
                    item.strengthScore >= 3 -> IncomeEmerald
                    item.strengthScore == 2 -> WarningAmber
                    else -> ExpenseCoral
                }
                BoltCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { editingItem = item; showEditor = true }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CartoonCategoryBadge(iconKey = iconPair.first, colorHex = iconPair.second, size = 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.username, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Surface(shape = RoundedCornerShape(6.dp), color = strengthColor.copy(alpha = 0.14f)) {
                                Text(
                                    text = when {
                                        item.strengthScore >= 3 -> "Strong"
                                        item.strengthScore == 2 -> "Fair"
                                        else -> "Weak"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = strengthColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (revealed) decryptedPwd else "••••••••••••",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(onClick = { revealedMap[item.id] = !revealed }) {
                                Icon(
                                    if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Reveal password",
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(onClick = { copyToClipboard("Password", decryptedPwd) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy password", modifier = Modifier.size(18.dp))
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            IconButton(onClick = { copyToClipboard("Username", item.username) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy username", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }

    if (showEditor) {
        VaultEditorSheet(
            existing = editingItem,
            onDismiss = { showEditor = false },
            onSave = { id, t, c, u, p, url, note ->
                onSaveItem(id, t, c, u, p, url, note)
                showEditor = false
            },
            onDelete = { item ->
                onDeleteItem(item)
                showEditor = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VaultEditorSheet(
    existing: VaultItemEntity?,
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String, String, String, String) -> Unit,
    onDelete: (VaultItemEntity) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "General") }
    var username by remember { mutableStateOf(existing?.username ?: "") }
    var password by remember {
        mutableStateOf(if (existing != null) CryptoManager.decrypt(existing.encryptedPassword, existing.iv) else "")
    }
    var showPassword by remember { mutableStateOf(true) }
    var url by remember { mutableStateOf(existing?.url ?: "") }
    var note by remember {
        mutableStateOf(if (existing != null && existing.encryptedNote.isNotEmpty()) CryptoManager.decrypt(existing.encryptedNote, existing.noteIv) else "")
    }
    var genLength by remember { mutableFloatStateOf(16f) }
    var includeSymbols by remember { mutableStateOf(true) }

    val score = CryptoManager.evaluateStrength(password)
    val scoreColor = when {
        score >= 3 -> IncomeEmerald
        score == 2 -> WarningAmber
        else -> ExpenseCoral
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                if (existing == null) "Add Credential" else "Edit Credential",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            BoltWellTextField(value = title, onValueChange = { title = it }, label = "Website / App", placeholder = "e.g. HDFC Bank, Gmail, GitHub")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VaultCategories.drop(1)) { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }
            BoltWellTextField(value = username, onValueChange = { username = it }, label = "Username / Email", placeholder = "name@example.com")
            BoltWellTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                placeholder = "Enter or generate",
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    Row {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = "Toggle visibility")
                        }
                        IconButton(onClick = {
                            password = CryptoManager.generatePassword(genLength.toInt(), true, true, includeSymbols)
                            showPassword = true
                        }) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Generate strong password", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
            LinearProgressIndicator(
                progress = { ((score + 1) / 5f).coerceIn(0.15f, 1f) },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                color = scoreColor
            )
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Generator length: ${genLength.toInt()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Symbols", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.width(6.dp))
                    Switch(checked = includeSymbols, onCheckedChange = { includeSymbols = it })
                }
            }
            Slider(value = genLength, onValueChange = { genLength = it }, valueRange = 8f..28f)
            BoltWellTextField(value = url, onValueChange = { url = it }, label = "URL (optional)", placeholder = "https://...")
            BoltWellTextField(value = note, onValueChange = { note = it }, label = "Encrypted Note (optional)", placeholder = "PIN, security Q&A, recovery code")

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (existing != null) {
                    OutlinedButton(onClick = { onDelete(existing) }, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Button(
                    onClick = {
                        if (title.isNotBlank() && username.isNotBlank() && password.isNotBlank()) {
                            onSave(existing?.id ?: 0L, title, category, username, password, url, note)
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Securely")
                }
            }
        }
    }
}
