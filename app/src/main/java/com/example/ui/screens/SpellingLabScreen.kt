package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VocabWord
import com.example.ui.LexiconUiState
import com.example.ui.SpellingFeedback
import com.example.ui.SpellingMode
import com.example.ui.components.GlassPanel
import com.example.ui.components.VoiceWaveform
import com.example.ui.theme.AmberGlow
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
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletGlow

@Composable
fun SpellingLabScreen(
  state: LexiconUiState,
  onModeChange: (SpellingMode) -> Unit,
  onCategoryChange: (Int?) -> Unit,
  onTogglePendingOnly: () -> Unit,
  onShuffle: () -> Unit,
  onInputChange: (String) -> Unit,
  onCheck: () -> Unit,
  onRevealHint: () -> Unit,
  onNextWord: () -> Unit,
  onSpeakWord: (VocabWord, Boolean) -> Unit,
  onSpeakMaskedSentence: (VocabWord) -> Unit,
  onMarkFinished: (VocabWord) -> Unit,
  headerContent: @Composable () -> Unit,
) {
  var showCatMenu by remember { mutableStateOf(false) }
  val word = state.currentSpellingWord

  val borderTint by animateColorAsState(
    targetValue = when (state.spellingFeedback) {
      SpellingFeedback.CORRECT -> EmeraldGlow.copy(alpha = 0.7f)
      SpellingFeedback.INCORRECT -> RoseGlow.copy(alpha = 0.7f)
      SpellingFeedback.IDLE -> CyanGlow.copy(alpha = 0.35f)
    },
    label = "spelling_border",
  )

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
        // Streak & Controls Strip
        GlassPanel(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AmberGlow, modifier = Modifier.size(20.dp))
                Text(
                  text = "Streak: ${state.spellStreak}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = EmeraldSoft,
                )
              }
              Text(
                text = "BEST: ${state.bestStreak}",
                style = MaterialTheme.typography.labelMedium,
                color = VioletGlow,
              )
            }

            // Mode switcher + filters
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SpellingMode.entries.forEach { mode ->
                val selected = state.spellingMode == mode
                Box(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) CyanGlow.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f))
                    .border(
                      1.dp,
                      if (selected) CyanGlow.copy(alpha = 0.55f) else LexiconTheme.glass.glassBorder,
                      RoundedCornerShape(12.dp),
                    )
                    .clickable { onModeChange(mode) }
                    .padding(horizontal = 12.dp)
                    .testTag("spelling_mode_${mode.name.lowercase()}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(mode.label, style = MaterialTheme.typography.labelLarge, color = if (selected) SkySoft else TextSecondary)
                }
              }

              Box {
                val label = state.categories.firstOrNull { it.index == state.spellingCategoryIndex }
                  ?.let { "Cat ${it.index}" } ?: "All Cats"
                Row(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, LexiconTheme.glass.glassBorder, RoundedCornerShape(12.dp))
                    .clickable { showCatMenu = true }
                    .padding(horizontal = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Rounded.FilterList, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                  Text(label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                  Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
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
                  .background(if (state.spellingOnlyPending) EmeraldGlow.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                  .border(1.dp, if (state.spellingOnlyPending) EmeraldGlow.copy(alpha = 0.5f) else LexiconTheme.glass.glassBorder, RoundedCornerShape(12.dp))
                  .clickable(onClick = onTogglePendingOnly)
                  .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = if (state.spellingOnlyPending) "Pending ✓" else "Pending",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (state.spellingOnlyPending) EmeraldSoft else TextSecondary,
                )
              }

              Row(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(VioletGlow.copy(alpha = 0.16f))
                  .border(1.dp, VioletGlow.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                  .clickable(onClick = onShuffle)
                  .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = VioletGlow, modifier = Modifier.size(16.dp))
                Text("Shuffle", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
              }
            }
          }
        }

        if (word == null) {
          GlassPanel(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(44.dp))
              Text("No terms in queue", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
              Text("Adjust your category or Pending filter to keep practicing.", style = MaterialTheme.typography.bodyMedium, color = TextMuted, textAlign = TextAlign.Center)
            }
          }
        } else {
          // Main Spelling Lab Card
          GlassPanel(
            shape = RoundedCornerShape(26.dp),
            strong = true,
            borderOverride = borderTint,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "TERM ${state.spellingIndex + 1} / ${state.spellingPool.size}",
                  style = MaterialTheme.typography.labelMedium,
                  color = SkySoft,
                )
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(VioletGlow.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                  Text(
                    text = "${word.pos} • Cat ${word.categoryIndex}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = VioletGlow,
                  )
                }
              }

              // Audio Prompt Buttons
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = { onSpeakWord(word, false) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = CyanGlow.copy(alpha = 0.22f),
                    contentColor = SkySoft,
                  ),
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .border(1.dp, CyanGlow.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .testTag("spelling_speak_button"),
                ) {
                  if (state.speakingKey == "sp_word_${word.id}") {
                    VoiceWaveform(isSpeaking = true, color = SkySoft)
                  } else {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(20.dp))
                  }
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Play Word", fontWeight = FontWeight.SemiBold)
                }

                Button(
                  onClick = { onSpeakWord(word, true) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.06f),
                    contentColor = TextPrimary,
                  ),
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier
                    .weight(0.75f)
                    .heightIn(min = 52.dp)
                    .border(1.dp, LexiconTheme.glass.glassBorder, RoundedCornerShape(16.dp))
                    .testTag("spelling_slow_button"),
                ) {
                  Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp), tint = EmeraldGlow)
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Slow")
                }
              }

              // Masked Hint Card
              val maskedSentence = remember(word.example, word.word) {
                Regex(Regex.escape(word.word), RegexOption.IGNORE_CASE).replace(word.example, "_____")
              }
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .background(Color.White.copy(alpha = 0.045f))
                  .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
                  .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = if (state.spellingMode == SpellingMode.LISTEN) "DEFINITION HINT" else "MATCH THIS DEFINITION",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextMuted,
                )
                Text(
                  text = word.definition,
                  style = MaterialTheme.typography.bodyLarge,
                  color = TextPrimary,
                )
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSpeakMaskedSentence(word) }
                    .padding(top = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Rounded.GraphicEq, contentDescription = "Listen context", tint = VioletGlow, modifier = Modifier.size(16.dp))
                  Text(
                    text = "“$maskedSentence”",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = TextSecondary,
                  )
                }
              }

              // Letter Slot Hint Visualization
              val hintSlots = remember(word.word, state.spellingRevealedCount, state.spellingFeedback) {
                word.word.mapIndexed { idx, ch ->
                  when {
                    ch == '-' || ch == ' ' -> ch.toString()
                    state.spellingFeedback == SpellingFeedback.CORRECT -> ch.uppercase()
                    idx < state.spellingRevealedCount -> ch.uppercase()
                    else -> "_"
                  }
                }.joinToString(" ")
              }
              Text(
                text = hintSlots,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (state.spellingFeedback == SpellingFeedback.CORRECT) EmeraldGlow else SkySoft,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
              )

              // Spelling Input
              OutlinedTextField(
                value = state.spellingInput,
                onValueChange = onInputChange,
                label = { Text("Type the exact spelling") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                  capitalization = KeyboardCapitalization.None,
                  autoCorrectEnabled = false,
                  imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onCheck() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = borderTint,
                  unfocusedBorderColor = LexiconTheme.glass.glassBorder,
                  focusedTextColor = TextPrimary,
                  unfocusedTextColor = TextPrimary,
                  cursorColor = CyanGlow,
                  focusedLabelColor = SkySoft,
                  unfocusedLabelColor = TextMuted,
                  focusedContainerColor = Color.White.copy(alpha = 0.05f),
                  unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("spelling_input"),
              )

              // Feedback Panel
              if (state.spellingFeedback == SpellingFeedback.CORRECT) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldGlow.copy(alpha = 0.16f))
                    .border(1.dp, EmeraldGlow.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldGlow)
                    Column {
                      Text("Exact Match! Streak +1", style = MaterialTheme.typography.titleSmall, color = EmeraldSoft)
                      Text(
                        text = "${word.word} ${word.ipa}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TextSecondary,
                      )
                    }
                  }
                  if (!word.finished) {
                    Button(
                      onClick = { onMarkFinished(word) },
                      colors = ButtonDefaults.buttonColors(containerColor = EmeraldGlow, contentColor = Color(0xFF04101A)),
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                      Text("Lock Done", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                  }
                }
              } else if (state.spellingFeedback == SpellingFeedback.INCORRECT) {
                val diffText = buildAnnotatedString {
                  val target = word.word
                  val attempt = state.spellingLastAttempt
                  for (i in 0 until maxOf(target.length, attempt.length)) {
                    val tChar = target.getOrNull(i)
                    val aChar = attempt.getOrNull(i)
                    if (tChar != null && aChar != null && tChar.equals(aChar, ignoreCase = true)) {
                      withStyle(SpanStyle(color = EmeraldGlow, fontWeight = FontWeight.Bold)) {
                        append(aChar)
                      }
                    } else if (aChar != null) {
                      withStyle(SpanStyle(color = RoseGlow, fontWeight = FontWeight.Bold)) {
                        append(aChar)
                      }
                    }
                  }
                }
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(RoseGlow.copy(alpha = 0.14f))
                    .border(1.dp, RoseGlow.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = RoseGlow)
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Not quite — streak reset", style = MaterialTheme.typography.titleSmall, color = RoseSoft)
                    Text(text = diffText, fontFamily = JetBrainsMonoFontFamily, fontSize = 14.sp)
                    Text(
                      text = "Correct: ${word.word}",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 12.sp,
                      color = EmeraldSoft,
                    )
                  }
                }
              }

              // Action Buttons
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = onRevealHint,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.06f),
                    contentColor = AmberGlow,
                  ),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .weight(0.9f)
                    .heightIn(min = 52.dp)
                    .border(1.dp, AmberGlow.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .testTag("spelling_hint_button"),
                ) {
                  Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Hint")
                }

                if (state.spellingFeedback == SpellingFeedback.CORRECT) {
                  Button(
                    onClick = onNextWord,
                    colors = ButtonDefaults.buttonColors(
                      containerColor = CyanGlow,
                      contentColor = Color(0xFF04101A),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                      .weight(1.6f)
                      .heightIn(min = 52.dp)
                      .testTag("spelling_next_button"),
                  ) {
                    Text("Next Word", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                  }
                } else {
                  Button(
                    onClick = onCheck,
                    enabled = state.spellingInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = EmeraldGlow,
                      contentColor = Color(0xFF04101A),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                      .weight(1.6f)
                      .heightIn(min = 52.dp)
                      .testTag("spelling_check_button"),
                  ) {
                    Text("Check Spelling", fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(18.dp)) }
  }
}
