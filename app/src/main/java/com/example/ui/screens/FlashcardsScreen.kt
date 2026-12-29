package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VocabWord
import com.example.ui.LexiconUiState
import com.example.ui.components.GlassPanel
import com.example.ui.components.VoiceWaveform
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LexiconTheme
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletGlow

@Composable
fun FlashcardsScreen(
  state: LexiconUiState,
  onFlip: () -> Unit,
  onNext: () -> Unit,
  onPrev: () -> Unit,
  onShuffle: () -> Unit,
  onCategoryChange: (Int?) -> Unit,
  onTogglePendingOnly: () -> Unit,
  onSpeakWord: (VocabWord) -> Unit,
  onSpeakSentence: (VocabWord) -> Unit,
  onToggleFinished: (VocabWord) -> Unit,
  headerContent: @Composable () -> Unit,
) {
  var showCatMenu by remember { mutableStateOf(false) }
  val card = state.currentFlashcard
  val deckProgress = if (state.flashcardDeck.isEmpty()) 0f
  else (state.flashcardIndex + 1).toFloat() / state.flashcardDeck.size.toFloat()

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item { headerContent() }

    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 680.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Deck Controls Bar
        GlassPanel(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box {
              val label = state.categories.firstOrNull { it.index == state.flashcardCategoryIndex }
                ?.let { "Cat ${it.index}: ${it.name}" } ?: "All Categories"
              Row(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Color.White.copy(alpha = 0.06f))
                  .border(1.dp, LexiconTheme.glass.glassBorder, RoundedCornerShape(12.dp))
                  .clickable { showCatMenu = true }
                  .padding(horizontal = 12.dp)
                  .testTag("flashcard_category_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(Icons.Rounded.FilterList, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
                Text(label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
              }
              DropdownMenu(
                expanded = showCatMenu,
                onDismissRequest = { showCatMenu = false },
                containerColor = Color(0xFF0B132B),
              ) {
                DropdownMenuItem(
                  text = { Text("All Categories", color = TextPrimary) },
                  onClick = { onCategoryChange(null); showCatMenu = false },
                )
                state.categories.forEach { cat ->
                  DropdownMenuItem(
                    text = { Text("Cat ${cat.index}: ${cat.name}", color = TextPrimary) },
                    onClick = { onCategoryChange(cat.index); showCatMenu = false },
                  )
                }
              }
            }

            Box(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (state.flashcardOnlyPending) EmeraldGlow.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f))
                .border(
                  1.dp,
                  if (state.flashcardOnlyPending) EmeraldGlow.copy(alpha = 0.5f) else LexiconTheme.glass.glassBorder,
                  RoundedCornerShape(12.dp),
                )
                .clickable(onClick = onTogglePendingOnly)
                .padding(horizontal = 12.dp)
                .testTag("flashcard_pending_toggle"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (state.flashcardOnlyPending) "Pending Only ✓" else "Pending Only",
                style = MaterialTheme.typography.labelLarge,
                color = if (state.flashcardOnlyPending) EmeraldSoft else TextSecondary,
              )
            }

            Row(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(VioletGlow.copy(alpha = 0.16f))
                .border(1.dp, VioletGlow.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
                .clickable(onClick = onShuffle)
                .padding(horizontal = 12.dp)
                .testTag("flashcard_shuffle_button"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = VioletGlow, modifier = Modifier.size(16.dp))
              Text("Shuffle", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            }
          }
        }

        if (card == null) {
          GlassPanel(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(44.dp))
              Text("Deck Complete!", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
              Text(
                "All cards in this filter are finished. Turn off Pending Only or pick another category.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center,
              )
            }
          }
        } else {
          // Deck Progress Bar
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Card ${state.flashcardIndex + 1} / ${state.flashcardDeck.size}",
              style = MaterialTheme.typography.labelMedium,
              color = SkySoft,
            )
            Text(
              text = if (state.flashcardFlipped) "BACK • DEFINITION" else "FRONT • TAP TO FLIP",
              style = MaterialTheme.typography.labelSmall,
              color = if (state.flashcardFlipped) VioletGlow else TextMuted,
            )
          }

          LinearProgressIndicator(
            progress = { deckProgress },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(999.dp)),
            color = CyanGlow,
            trackColor = Color.White.copy(alpha = 0.10f),
          )

          // 3D Flip Flashcard
          FlipFlashcard3D(
            word = card,
            isFlipped = state.flashcardFlipped,
            isSpeakingWord = state.speakingKey == "fc_word_${card.id}",
            isSpeakingSentence = state.speakingKey == "fc_sent_${card.id}",
            onFlip = onFlip,
            onSpeakWord = { onSpeakWord(card) },
            onSpeakSentence = { onSpeakSentence(card) },
          )

          // Action Row: Prev / Finish / Next
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Button(
              onClick = onPrev,
              colors = ButtonDefaults.buttonColors(
                containerColor = Color.White.copy(alpha = 0.08f),
                contentColor = TextPrimary,
              ),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .border(1.dp, LexiconTheme.glass.glassBorder, RoundedCornerShape(16.dp))
                .testTag("flashcard_prev_button"),
            ) {
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Prev")
            }

            Button(
              onClick = { onToggleFinished(card) },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (card.finished) EmeraldGlow.copy(alpha = 0.24f) else EmeraldGlow,
                contentColor = if (card.finished) EmeraldSoft else Color(0xFF04101A),
              ),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .weight(1.3f)
                .heightIn(min = 52.dp)
                .then(
                  if (card.finished) Modifier.border(1.dp, EmeraldGlow.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                  else Modifier
                )
                .testTag("flashcard_finish_button"),
            ) {
              Icon(
                if (card.finished) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (card.finished) "Finished" else "Mark Done", fontWeight = FontWeight.Bold)
            }

            Button(
              onClick = onNext,
              colors = ButtonDefaults.buttonColors(
                containerColor = CyanGlow.copy(alpha = 0.22f),
                contentColor = SkySoft,
              ),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .border(1.dp, CyanGlow.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .testTag("flashcard_next_button"),
            ) {
              Text("Next")
              Spacer(modifier = Modifier.width(6.dp))
              Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(18.dp)) }
  }
}

@Composable
private fun FlipFlashcard3D(
  word: VocabWord,
  isFlipped: Boolean,
  isSpeakingWord: Boolean,
  isSpeakingSentence: Boolean,
  onFlip: () -> Unit,
  onSpeakWord: () -> Unit,
  onSpeakSentence: () -> Unit,
) {
  val rotation by animateFloatAsState(
    targetValue = if (isFlipped) 180f else 0f,
    animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
    label = "flashcard_flip_rotation",
  )
  val density = LocalDensity.current.density

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 340.dp)
      .graphicsLayer {
        rotationY = rotation
        cameraDistance = 14f * density
      }
      .clickable(onClick = onFlip)
      .testTag("flashcard_flip_surface"),
  ) {
    if (rotation <= 90f) {
      // FRONT FACE
      GlassPanel(
        shape = RoundedCornerShape(28.dp),
        isFinished = word.finished,
        borderOverride = if (word.finished) EmeraldGlow.copy(alpha = 0.5f) else CyanGlow.copy(alpha = 0.42f),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 340.dp),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 340.dp)
            .padding(24.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(CyanGlow.copy(alpha = 0.16f))
                .border(1.dp, CyanGlow.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
              Text(
                text = "CAT ${word.categoryIndex} • ${word.categoryName}",
                style = MaterialTheme.typography.labelSmall,
                color = SkySoft,
              )
            }
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(VioletGlow.copy(alpha = 0.18f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
              Text(
                text = word.pos,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = VioletGlow,
              )
            }
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = word.word,
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 36.sp,
              color = TextPrimary,
              textAlign = TextAlign.Center,
            )
            if (word.ipa.isNotBlank()) {
              Text(
                text = word.ipa,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 14.sp,
                color = CyanGlow,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CyanGlow.copy(alpha = 0.18f))
                .border(1.dp, CyanGlow.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .clickable(onClick = onSpeakWord)
                .padding(horizontal = 18.dp)
                .testTag("flashcard_speak_word"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (isSpeakingWord) {
                VoiceWaveform(isSpeaking = true, color = SkySoft)
              } else {
                Icon(
                  Icons.Rounded.VolumeUp,
                  contentDescription = stringResource(R.string.cd_pronounce_word),
                  tint = SkySoft,
                  modifier = Modifier.size(20.dp),
                )
              }
              Text("Listen Pronunciation", style = MaterialTheme.typography.labelLarge, color = SkySoft)
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
            Text(
              text = "Tap card to reveal definition & example",
              style = MaterialTheme.typography.bodySmall,
              color = TextMuted,
            )
          }
        }
      }
    } else {
      // BACK FACE (mirrored so text reads left-to-right after 180deg flip)
      GlassPanel(
        shape = RoundedCornerShape(28.dp),
        isFinished = word.finished,
        borderOverride = VioletGlow.copy(alpha = 0.5f),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 340.dp)
          .graphicsLayer { rotationY = 180f },
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 340.dp)
            .padding(24.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = word.word,
              style = MaterialTheme.typography.titleLarge,
              color = CyanGlow,
            )
            Text(
              text = word.pos,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.sp,
              color = VioletGlow,
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("DEFINITION", style = MaterialTheme.typography.labelSmall, color = TextMuted)
              Text(
                text = word.definition,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, lineHeight = 25.sp),
                color = TextPrimary,
              )
            }

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
                .clickable(onClick = onSpeakSentence)
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text("IELTS EXAMPLE SENTENCE", style = MaterialTheme.typography.labelSmall, color = VioletGlow)
                if (isSpeakingSentence) {
                  VoiceWaveform(isSpeaking = true, color = VioletGlow)
                } else {
                  Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = VioletGlow, modifier = Modifier.size(18.dp))
                }
              }
              Text(
                text = "“${word.example}”",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = TextSecondary,
              )
            }

            if (word.collocations.isNotBlank()) {
              Text(
                text = "Collocations: ${word.collocations}",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldSoft,
              )
            }
          }

          Text(
            text = "Tap card to flip back",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.align(Alignment.CenterHorizontally),
          )
        }
      }
    }
  }
}
