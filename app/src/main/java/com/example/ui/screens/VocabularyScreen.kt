package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.VocabWord
import com.example.ui.CategorySummary
import com.example.ui.LexiconUiState
import com.example.ui.PosFilter
import com.example.ui.StatusFilter
import com.example.ui.components.GlassPanel
import com.example.ui.components.VoiceWaveform
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LexiconTheme
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SkySoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletGlow

@Composable
fun VocabularyScreen(
  state: LexiconUiState,
  onSearchChange: (String) -> Unit,
  onCategoryFilterChange: (Int?) -> Unit,
  onPosFilterChange: (PosFilter) -> Unit,
  onStatusFilterChange: (StatusFilter) -> Unit,
  onClearFilters: () -> Unit,
  onSpeakWord: (VocabWord) -> Unit,
  onSpeakSentence: (VocabWord) -> Unit,
  onToggleFinished: (VocabWord) -> Unit,
  onDeleteWord: (VocabWord) -> Unit,
  onOpenImport: () -> Unit,
  headerContent: @Composable () -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val columns = when {
      maxWidth >= 980.dp -> 3
      maxWidth >= 640.dp -> 2
      else -> 1
    }

    LazyVerticalGrid(
      columns = GridCells.Fixed(columns),
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        headerContent()
      }

      item(span = { GridItemSpan(maxLineSpan) }) {
        VocabularyFilterBar(
          searchQuery = state.searchQuery,
          categories = state.categories,
          selectedCategoryIndex = state.selectedCategoryIndex,
          posFilter = state.posFilter,
          statusFilter = state.statusFilter,
          onSearchChange = onSearchChange,
          onCategoryFilterChange = onCategoryFilterChange,
          onPosFilterChange = onPosFilterChange,
          onStatusFilterChange = onStatusFilterChange,
        )
      }

      item(span = { GridItemSpan(maxLineSpan) }) {
        GlassPanel(
          shape = RoundedCornerShape(16.dp),
          borderOverride = CyanGlow.copy(alpha = 0.25f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(CyanGlow)
              )
              Text(
                text = "Loaded ${state.totalCount} terms across ${state.categories.size} packs. Tap Import to add more.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "${state.filteredWords.size} shown",
              style = MaterialTheme.typography.labelMedium,
              color = CyanGlow,
            )
          }
        }
      }

      if (state.filteredWords.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          EmptyVocabCard(
            hasFilters = state.searchQuery.isNotBlank() ||
              state.selectedCategoryIndex != null ||
              state.posFilter != PosFilter.ALL ||
              state.statusFilter != StatusFilter.ALL,
            onClearFilters = onClearFilters,
            onOpenImport = onOpenImport,
          )
        }
      } else {
        items(state.filteredWords, key = { it.id }) { item ->
          VocabWordCard(
            item = item,
            isSpeakingWord = state.speakingKey == "word_${item.id}",
            isSpeakingSentence = state.speakingKey == "sent_${item.id}",
            onSpeakWord = { onSpeakWord(item) },
            onSpeakSentence = { onSpeakSentence(item) },
            onToggleFinished = { onToggleFinished(item) },
            onDeleteWord = if (item.custom) ({ onDeleteWord(item) }) else null,
          )
        }
      }

      item(span = { GridItemSpan(maxLineSpan) }) {
        Spacer(modifier = Modifier.height(18.dp))
      }
    }
  }
}

@Composable
private fun VocabularyFilterBar(
  searchQuery: String,
  categories: List<CategorySummary>,
  selectedCategoryIndex: Int?,
  posFilter: PosFilter,
  statusFilter: StatusFilter,
  onSearchChange: (String) -> Unit,
  onCategoryFilterChange: (Int?) -> Unit,
  onPosFilterChange: (PosFilter) -> Unit,
  onStatusFilterChange: (StatusFilter) -> Unit,
) {
  var showCategoryMenu by remember { mutableStateOf(false) }
  var showPosMenu by remember { mutableStateOf(false) }
  val selectedCategoryName = categories.firstOrNull { it.index == selectedCategoryIndex }?.let {
    "Cat ${it.index}: ${it.name}"
  } ?: "All Categories"

  GlassPanel(
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        placeholder = {
          Text(
            stringResource(R.string.search_placeholder),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        leadingIcon = {
          Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted)
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextMuted)
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = CyanGlow.copy(alpha = 0.7f),
          unfocusedBorderColor = LexiconTheme.glass.glassBorder,
          focusedTextColor = TextPrimary,
          unfocusedTextColor = TextPrimary,
          cursorColor = CyanGlow,
          focusedContainerColor = Color.White.copy(alpha = 0.06f),
          unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("vocab_search_input"),
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Category dropdown trigger
        Box {
          FilterDropdownPill(
            label = selectedCategoryName,
            icon = Icons.Rounded.FilterList,
            isActive = selectedCategoryIndex != null,
            onClick = { showCategoryMenu = true },
            modifier = Modifier.testTag("category_filter_button"),
          )
          DropdownMenu(
            expanded = showCategoryMenu,
            onDismissRequest = { showCategoryMenu = false },
            containerColor = Color(0xFF0B132B),
          ) {
            DropdownMenuItem(
              text = { Text("All Categories", color = TextPrimary) },
              onClick = {
                onCategoryFilterChange(null)
                showCategoryMenu = false
              },
            )
            categories.forEach { cat ->
              DropdownMenuItem(
                text = {
                  Text(
                    "Cat ${cat.index}: ${cat.name} (${cat.finished}/${cat.total})",
                    color = TextPrimary,
                  )
                },
                onClick = {
                  onCategoryFilterChange(cat.index)
                  showCategoryMenu = false
                },
              )
            }
          }
        }

        // POS dropdown trigger
        Box {
          FilterDropdownPill(
            label = posFilter.label,
            isActive = posFilter != PosFilter.ALL,
            onClick = { showPosMenu = true },
            modifier = Modifier.testTag("pos_filter_button"),
          )
          DropdownMenu(
            expanded = showPosMenu,
            onDismissRequest = { showPosMenu = false },
            containerColor = Color(0xFF0B132B),
          ) {
            PosFilter.entries.forEach { pos ->
              DropdownMenuItem(
                text = { Text(pos.label, color = TextPrimary) },
                onClick = {
                  onPosFilterChange(pos)
                  showPosMenu = false
                },
              )
            }
          }
        }

        // Status Segmented Pills
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, LexiconTheme.glass.glassBorder, RoundedCornerShape(14.dp))
            .padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          StatusFilter.entries.forEach { status ->
            val selected = statusFilter == status
            Box(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(if (selected) CyanGlow.copy(alpha = 0.22f) else Color.Transparent)
                .border(
                  1.dp,
                  if (selected) CyanGlow.copy(alpha = 0.55f) else Color.Transparent,
                  RoundedCornerShape(11.dp),
                )
                .clickable { onStatusFilterChange(status) }
                .padding(horizontal = 12.dp)
                .testTag("status_filter_${status.name.lowercase()}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = status.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) SkySoft else TextMuted,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FilterDropdownPill(
  label: String,
  isActive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
  Row(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(if (isActive) VioletGlow.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f))
      .border(
        1.dp,
        if (isActive) VioletGlow.copy(alpha = 0.5f) else LexiconTheme.glass.glassBorder,
        RoundedCornerShape(14.dp),
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (icon != null) {
      Icon(icon, contentDescription = null, tint = if (isActive) VioletGlow else TextMuted, modifier = Modifier.size(16.dp))
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = if (isActive) TextPrimary else TextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Icon(
      Icons.Rounded.KeyboardArrowDown,
      contentDescription = null,
      tint = TextMuted,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
private fun VocabWordCard(
  item: VocabWord,
  isSpeakingWord: Boolean,
  isSpeakingSentence: Boolean,
  onSpeakWord: () -> Unit,
  onSpeakSentence: () -> Unit,
  onToggleFinished: () -> Unit,
  onDeleteWord: (() -> Unit)?,
) {
  val posColor = when (item.pos.lowercase()) {
    "v." -> CyanGlow
    "n." -> VioletGlow
    "adj." -> EmeraldGlow
    else -> SkySoft
  }
  val finishIconTint by animateColorAsState(
    targetValue = if (item.finished) EmeraldGlow else TextMuted,
    label = "finish_tint",
  )

  GlassPanel(
    shape = RoundedCornerShape(22.dp),
    isFinished = item.finished,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("vocab_card_${item.id}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top row: Category pill + POS + Finish mark
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(999.dp))
              .background(posColor.copy(alpha = 0.16f))
              .border(1.dp, posColor.copy(alpha = 0.42f), RoundedCornerShape(999.dp))
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = item.pos,
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.sp,
              color = posColor,
            )
          }

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(999.dp))
              .background(Color.White.copy(alpha = 0.06f))
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = "Cat ${item.categoryIndex}",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = TextMuted,
              maxLines = 1,
            )
          }

          if (item.custom) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(EmeraldGlow.copy(alpha = 0.14f))
                .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
              Text(
                text = "CUSTOM",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = EmeraldSoft,
              )
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (onDeleteWord != null) {
            IconButton(
              onClick = onDeleteWord,
              modifier = Modifier.testTag("delete_word_${item.id}"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_word),
                tint = RoseGlow.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
              )
            }
          }
          IconButton(
            onClick = onToggleFinished,
            modifier = Modifier.testTag("finish_toggle_${item.id}"),
          ) {
            Icon(
              imageVector = if (item.finished) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
              contentDescription = stringResource(R.string.cd_toggle_finish),
              tint = finishIconTint,
              modifier = Modifier.size(26.dp),
            )
          }
        }
      }

      // Word + IPA + Audio Speak button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = item.word,
            style = MaterialTheme.typography.headlineSmall,
            color = if (item.finished) EmeraldSoft else TextPrimary,
          )
          if (item.ipa.isNotBlank()) {
            Text(
              text = item.ipa,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.sp,
              color = CyanGlow.copy(alpha = 0.85f),
            )
          }
        }

        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSpeakingWord) CyanGlow.copy(alpha = 0.28f) else CyanGlow.copy(alpha = 0.14f))
            .border(1.dp, CyanGlow.copy(alpha = if (isSpeakingWord) 0.8f else 0.38f), RoundedCornerShape(14.dp))
            .clickable(onClick = onSpeakWord)
            .testTag("speak_word_${item.id}"),
          contentAlignment = Alignment.Center,
        ) {
          if (isSpeakingWord) {
            VoiceWaveform(isSpeaking = true, color = SkySoft)
          } else {
            Icon(
              imageVector = Icons.Rounded.VolumeUp,
              contentDescription = stringResource(R.string.cd_pronounce_word),
              tint = SkySoft,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      // Definition
      Text(
        text = item.definition,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )

      // Example Sentence Glass Box
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color.White.copy(alpha = 0.045f))
          .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
          .clickable(onClick = onSpeakSentence)
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (isSpeakingSentence) VioletGlow.copy(alpha = 0.28f) else VioletGlow.copy(alpha = 0.15f)),
          contentAlignment = Alignment.Center,
        ) {
          if (isSpeakingSentence) {
            VoiceWaveform(isSpeaking = true, color = VioletGlow)
          } else {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = stringResource(R.string.cd_pronounce_sentence),
              tint = VioletGlow,
              modifier = Modifier.size(18.dp),
            )
          }
        }
        Text(
          text = "“${item.example}”",
          style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
          color = TextPrimary.copy(alpha = 0.9f),
          modifier = Modifier.weight(1f),
        )
      }

      // Collocations
      if (item.collocations.isNotBlank()) {
        Text(
          text = item.collocations,
          style = MaterialTheme.typography.labelMedium,
          color = TextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun EmptyVocabCard(
  hasFilters: Boolean,
  onClearFilters: () -> Unit,
  onOpenImport: () -> Unit,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_lexicon_empty_1798570376078)
  } else {
    null
  }

  GlassPanel(
    shape = RoundedCornerShape(24.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AsyncImage(
        model = R.drawable.img_lexicon_empty_1798570376078,
        contentDescription = "Lexicon OS illustration",
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxWidth(0.88f)
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(18.dp))
          .border(1.dp, CyanGlow.copy(alpha = 0.25f), RoundedCornerShape(18.dp)),
      )
      Text(
        text = stringResource(R.string.empty_vocab_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
      Text(
        text = stringResource(R.string.empty_vocab_tip),
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (hasFilters) {
          TextButton(onClick = onClearFilters, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("Clear Filters", color = CyanGlow)
          }
        }
        Button(
          onClick = onOpenImport,
          colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldGlow,
            contentColor = Color(0xFF04101A),
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text("Import Pack", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
