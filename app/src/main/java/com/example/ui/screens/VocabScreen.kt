package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CetDictionary
import com.example.model.VocabEntry
import com.example.model.WordDefinition
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.viewmodel.UiState

private enum class VocabFilter(val label: String) {
    LEARNING("待巩固"),
    ALL("全部生词"),
    MASTERED("已掌握")
}

@Composable
fun VocabScreen(
    vocabState: UiState<List<VocabEntry>>,
    onLookupWord: (String) -> Unit,
    onSaveDefinition: (WordDefinition) -> Unit,
    onToggleMastered: (wordKey: String, mastered: Boolean) -> Unit,
    onDeleteWord: (wordKey: String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(VocabFilter.LEARNING) }
    val allEntries = (vocabState as? UiState.Success)?.data ?: emptyList()
    val savedWordsLower = remember(allEntries) { allEntries.map { it.word.lowercase() }.toSet() }

    val offlineMatches = remember(query) {
        if (query.trim().isBlank()) emptyList() else CetDictionary.searchOffline(query, limit = 18)
    }

    val filteredVocab = remember(allEntries, filter, query) {
        val byStatus = when (filter) {
            VocabFilter.LEARNING -> allEntries.filter { !it.mastered }
            VocabFilter.ALL -> allEntries
            VocabFilter.MASTERED -> allEntries.filter { it.mastered }
        }
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            byStatus
        } else {
            byStatus.filter {
                it.word.contains(trimmed, ignoreCase = true) ||
                    it.meaningZh.contains(trimmed, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Offline Dictionary Status Banner
        item(key = "offline_dict_status") {
            Surface(
                color = EmeraldSuccess.copy(alpha = 0.10f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.OfflinePin,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "离线中英词典已本地部署 · 收录 ${CetDictionary.totalEntries} 个四六级及核心词条（支持中英互查）",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 2. Instant Offline Bilingual Search Input
        item(key = "vocab_search_bar") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("离线中英查词：输入英文单词或中文释义…") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "清空搜索")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (query.trim().isNotEmpty()) onLookupWord(query.trim())
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vocab_search_input")
            )
        }

        // 3. Live Offline Dictionary Results (when typing)
        if (query.trim().isNotEmpty()) {
            item(key = "offline_results_header") {
                Text(
                    text = "离线词典匹配 (${offlineMatches.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (offlineMatches.isEmpty()) {
                item(key = "offline_results_empty") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "本地词典未找到 “${query.trim()}”，可检查拼写或输入词根重试。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(offlineMatches, key = { "dict_${it.word}" }) { def ->
                    val isSaved = savedWordsLower.contains(def.word.lowercase())
                    OfflineDictResultCard(
                        def = def,
                        isSaved = isSaved,
                        onOpenDetail = { onLookupWord(def.word) },
                        onQuickSave = { onSaveDefinition(def) }
                    )
                }
            }

            item(key = "saved_vocab_divider") {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "我的生词本匹配 (${filteredVocab.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 4. Saved Vocab Filter Row
        if (query.trim().isEmpty()) {
            item(key = "vocab_filter_row") {
                val learningCount = allEntries.count { !it.mastered }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VocabFilter.entries) { opt ->
                        val count = when (opt) {
                            VocabFilter.LEARNING -> learningCount
                            VocabFilter.ALL -> allEntries.size
                            VocabFilter.MASTERED -> allEntries.size - learningCount
                        }
                        FilterChip(
                            selected = filter == opt,
                            onClick = { filter = opt },
                            label = { Text("${opt.label} ($count)") },
                            modifier = Modifier.testTag("vocab_filter_${opt.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (vocabState is UiState.Error) {
            item(key = "vocab_error") {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = vocabState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (vocabState is UiState.Loading) {
            item(key = "vocab_loading") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("正在加载本地生词本…", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else if (filteredVocab.isEmpty() && query.trim().isEmpty()) {
            item(key = "vocab_empty") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(22.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdded,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (allEntries.isEmpty()) "生词本空空如也" else "当前分类下暂无生词",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "精听真题时点击题干、选项或原文中的任意英文单词，即可离线秒查中英释义并一键收藏到这里。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredVocab, key = { it.id }) { entry ->
                VocabEntryCard(
                    entry = entry,
                    onClick = { onLookupWord(entry.word) },
                    onToggleMastered = { onToggleMastered(entry.id, !entry.mastered) },
                    onDelete = { onDeleteWord(entry.id) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun OfflineDictResultCard(
    def: WordDefinition,
    isSaved: Boolean,
    onOpenDetail: () -> Unit,
    onQuickSave: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("offline_dict_item_${def.word}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = def.word,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (def.phonetic.isNotBlank()) {
                        Text(
                            text = def.phonetic,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${def.partOfSpeech} ${def.meaningZh}".trim(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onQuickSave,
                modifier = Modifier.testTag("quick_save_${def.word}")
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                    contentDescription = if (isSaved) "已收藏" else "加入生词本",
                    tint = if (isSaved) EmeraldSuccess else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun VocabEntryCard(
    entry: VocabEntry,
    onClick: () -> Unit,
    onToggleMastered: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("vocab_card_${entry.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.word,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (entry.phonetic.isNotBlank() || entry.partOfSpeech.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${entry.phonetic}  ${entry.partOfSpeech}  ·  查过 ${entry.lookupCount} 次",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleMastered,
                        modifier = Modifier.testTag("vocab_master_${entry.id}")
                    ) {
                        Icon(
                            imageVector = if (entry.mastered) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = if (entry.mastered) "取消已掌握" else "标为已掌握",
                            tint = if (entry.mastered) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = entry.meaningZh,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!entry.exampleEn.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = entry.exampleEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!entry.exampleZh.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = entry.exampleZh,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (!entry.sourcePaperTitle.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "出处：${entry.sourcePaperTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
