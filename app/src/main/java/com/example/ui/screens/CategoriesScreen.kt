package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CategorySummary
import com.example.ui.LexiconUiState
import com.example.ui.StudioTab
import com.example.ui.components.GlassPanel
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LexiconTheme
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.SkySoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VioletGlow

@Composable
fun CategoriesScreen(
  state: LexiconUiState,
  onOpenCategoryInTab: (Int, StudioTab) -> Unit,
  onExportPack: () -> Unit,
  onRequestReset: () -> Unit,
  headerContent: @Composable () -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val columns = when {
      maxWidth >= 960.dp -> 3
      maxWidth >= 620.dp -> 2
      else -> 1
    }

    LazyVerticalGrid(
      columns = GridCells.Fixed(columns),
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(span = { GridItemSpan(maxLineSpan) }) { headerContent() }

      item(span = { GridItemSpan(maxLineSpan) }) {
        GlassPanel(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Button(
              onClick = onExportPack,
              colors = ButtonDefaults.buttonColors(
                containerColor = CyanGlow.copy(alpha = 0.20f),
                contentColor = SkySoft,
              ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .border(1.dp, CyanGlow.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .testTag("export_pack_button"),
            ) {
              Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Export Pack", fontWeight = FontWeight.SemiBold)
            }

            Button(
              onClick = onRequestReset,
              colors = ButtonDefaults.buttonColors(
                containerColor = RoseGlow.copy(alpha = 0.14f),
                contentColor = RoseSoft,
              ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .border(1.dp, RoseGlow.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
                .testTag("reset_progress_button"),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Reset Progress", fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }

      items(state.categories, key = { it.index }) { category ->
        CategoryProgressCard(
          category = category,
          onStudyVocab = { onOpenCategoryInTab(category.index, StudioTab.VOCABULARY) },
          onStudyFlashcards = { onOpenCategoryInTab(category.index, StudioTab.FLASHCARDS) },
          onStudySpelling = { onOpenCategoryInTab(category.index, StudioTab.SPELLING) },
        )
      }

      item(span = { GridItemSpan(maxLineSpan) }) {
        Spacer(modifier = Modifier.height(18.dp))
      }
    }
  }
}

@Composable
private fun CategoryProgressCard(
  category: CategorySummary,
  onStudyVocab: () -> Unit,
  onStudyFlashcards: () -> Unit,
  onStudySpelling: () -> Unit,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = category.progress.coerceIn(0f, 1f),
    animationSpec = tween(550),
    label = "cat_progress_${category.index}",
  )
  val isComplete = category.total > 0 && category.finished == category.total

  GlassPanel(
    shape = RoundedCornerShape(22.dp),
    isFinished = isComplete,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("category_card_${category.index}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(
                Brush.linearGradient(
                  colors = if (isComplete) listOf(EmeraldGlow.copy(alpha = 0.3f), CyanGlow.copy(alpha = 0.2f))
                  else listOf(CyanGlow.copy(alpha = 0.25f), VioletGlow.copy(alpha = 0.25f))
                )
              )
              .border(
                1.dp,
                if (isComplete) EmeraldGlow.copy(alpha = 0.5f) else CyanGlow.copy(alpha = 0.4f),
                RoundedCornerShape(12.dp),
              ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = category.index.toString().padStart(2, '0'),
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = if (isComplete) EmeraldSoft else SkySoft,
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = category.name,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${category.finished} / ${category.total} mastered",
              style = MaterialTheme.typography.labelMedium,
              color = TextMuted,
            )
          }
        }

        Text(
          text = "${category.percent}%",
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = if (isComplete) EmeraldGlow else CyanGlow,
        )
      }

      // Gradient Progress Bar
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(Color.White.copy(alpha = 0.08f))
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(animatedProgress)
            .height(8.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(
              Brush.horizontalGradient(
                colors = listOf(CyanGlow, VioletGlow, EmeraldGlow)
              )
            )
        )
      }

      // Quick-Jump Mode Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CategoryActionChip(
          label = "Study",
          icon = Icons.Rounded.AutoStories,
          accent = CyanGlow,
          onClick = onStudyVocab,
          modifier = Modifier.weight(1f),
        )
        CategoryActionChip(
          label = "Cards",
          icon = Icons.Rounded.Style,
          accent = VioletGlow,
          onClick = onStudyFlashcards,
          modifier = Modifier.weight(1f),
        )
        CategoryActionChip(
          label = "Spell",
          icon = Icons.Rounded.Spellcheck,
          accent = EmeraldGlow,
          onClick = onStudySpelling,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun CategoryActionChip(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(accent.copy(alpha = 0.12f))
      .border(1.dp, accent.copy(alpha = 0.34f), RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = TextPrimary,
      maxLines = 1,
    )
  }
}
