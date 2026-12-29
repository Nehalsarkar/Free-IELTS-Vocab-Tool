package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import com.example.auth.signOut
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AuroraBackground
import com.example.ui.components.GlassPanel
import com.example.ui.components.ImportWordsDialog
import com.example.ui.components.MasteryProgressRing
import com.example.ui.components.neonTextBrush
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.SpellingLabScreen
import com.example.ui.screens.VocabularyScreen
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GlassThemeMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LexiconOsTheme
import com.example.ui.theme.LexiconTheme
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletGlow

private data class NavDestination(
  val tab: StudioTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val Destinations = listOf(
  NavDestination(StudioTab.VOCABULARY, "Vocabulary", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
  NavDestination(StudioTab.FLASHCARDS, "Flashcards", Icons.Rounded.Style, Icons.Outlined.Style),
  NavDestination(StudioTab.SPELLING, "Spelling", Icons.Rounded.Spellcheck, Icons.Outlined.Spellcheck),
  NavDestination(StudioTab.CATEGORIES, "Categories", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
)

@Composable
fun LexiconApp(
  viewModel: LexiconViewModel,
  userEmail: String? = null,
  onSignedOut: () -> Unit = {},
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  LaunchedEffect(state.toastMessage) {
    val msg = state.toastMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.consumeToast()
  }

  LexiconOsTheme(glassThemeMode = state.glassThemeMode) {
    AuroraBackground {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 780.dp

        Scaffold(
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
          snackbarHost = {
            SnackbarHost(
              hostState = snackbarHostState,
              modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            )
          },
          bottomBar = {
            if (!useRail) {
              LexiconBottomBar(
                activeTab = state.activeTab,
                onSelectTab = viewModel::selectTab,
              )
            }
          },
        ) { innerPadding ->
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding)
              .windowInsetsPadding(WindowInsets.statusBars),
          ) {
            if (useRail) {
              LexiconNavigationRail(
                activeTab = state.activeTab,
                onSelectTab = viewModel::selectTab,
                modifier = Modifier
                  .fillMaxHeight()
                  .windowInsetsPadding(WindowInsets.navigationBars),
              )
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
              val sharedHeader: @Composable () -> Unit = {
                StudioHeaderAndHud(
                  state = state,
                  userEmail = userEmail,
                  onAccentChange = viewModel::setAccent,
                  onCycleSpeed = viewModel::cycleSpeed,
                  onThemeChange = viewModel::setGlassTheme,
                  onOpenImport = viewModel::openImportSheet,
                  onSignOut = {
                    signOut(
                      credentialManager = credentialManager,
                      scope = scope,
                      onSignOutComplete = onSignedOut,
                    )
                  },
                )
              }

              AnimatedContent(
                targetState = state.activeTab,
                transitionSpec = {
                  fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                },
                label = "studio_tab_transition",
              ) { tab ->
                when (tab) {
                  StudioTab.VOCABULARY -> VocabularyScreen(
                    state = state,
                    onSearchChange = viewModel::updateSearch,
                    onCategoryFilterChange = viewModel::selectCategoryFilter,
                    onPosFilterChange = viewModel::selectPosFilter,
                    onStatusFilterChange = viewModel::selectStatusFilter,
                    onClearFilters = viewModel::clearFilters,
                    onSpeakWord = { w -> viewModel.speakText(w.word, "word_${w.id}") },
                    onSpeakSentence = { w -> viewModel.speakText(w.example, "sent_${w.id}") },
                    onToggleFinished = viewModel::toggleFinished,
                    onDeleteWord = viewModel::deleteWord,
                    onOpenImport = viewModel::openImportSheet,
                    headerContent = sharedHeader,
                  )

                  StudioTab.FLASHCARDS -> FlashcardsScreen(
                    state = state,
                    onFlip = viewModel::flipFlashcard,
                    onNext = viewModel::nextFlashcard,
                    onPrev = viewModel::prevFlashcard,
                    onShuffle = viewModel::shuffleFlashcards,
                    onCategoryChange = viewModel::setFlashcardCategory,
                    onTogglePendingOnly = viewModel::toggleFlashcardOnlyPending,
                    onSpeakWord = { w -> viewModel.speakText(w.word, "fc_word_${w.id}") },
                    onSpeakSentence = { w -> viewModel.speakText(w.example, "fc_sent_${w.id}") },
                    onToggleFinished = viewModel::toggleFinished,
                    headerContent = sharedHeader,
                  )

                  StudioTab.SPELLING -> SpellingLabScreen(
                    state = state,
                    onModeChange = viewModel::setSpellingMode,
                    onCategoryChange = viewModel::setSpellingCategory,
                    onTogglePendingOnly = viewModel::toggleSpellingOnlyPending,
                    onShuffle = viewModel::shuffleSpellingPool,
                    onInputChange = viewModel::updateSpellingInput,
                    onCheck = viewModel::checkSpelling,
                    onRevealHint = viewModel::revealHintLetter,
                    onNextWord = viewModel::nextSpellingWord,
                    onSpeakWord = { w, slow -> viewModel.speakText(w.word, "sp_word_${w.id}", slowOverride = slow) },
                    onSpeakMaskedSentence = { w ->
                      val masked = Regex(Regex.escape(w.word), RegexOption.IGNORE_CASE)
                        .replace(w.example, "blank")
                      viewModel.speakText(masked, "sp_sent_${w.id}")
                    },
                    onMarkFinished = viewModel::toggleFinished,
                    headerContent = sharedHeader,
                  )

                  StudioTab.CATEGORIES -> CategoriesScreen(
                    state = state,
                    onOpenCategoryInTab = viewModel::openCategoryInTab,
                    onExportPack = {
                      val text = viewModel.buildExportText()
                      val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                      clipboard.setPrimaryClip(ClipData.newPlainText("Lexicon OS Export", text))
                      viewModel.showToast("Exported ${state.totalCount} words to clipboard")
                    },
                    onRequestReset = viewModel::requestResetProgress,
                    headerContent = sharedHeader,
                  )
                }
              }
            }
          }
        }

        if (state.showImportSheet) {
          ImportWordsDialog(
            nextCategoryIndex = (state.categories.maxOfOrNull { it.index } ?: 0) + 1,
            onDismiss = viewModel::closeImportSheet,
            onImportBulk = viewModel::importBulkWords,
            onAddSingle = viewModel::addSingleWord,
          )
        }

        if (state.showResetDialog) {
          AlertDialog(
            onDismissRequest = viewModel::dismissResetDialog,
            containerColor = Color(0xFF0E172E),
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Reset Mastery Progress?") },
            text = {
              Text("This will mark all ${state.totalCount} terms as Pending and reset your current spelling streak. Your custom imported words will stay saved.")
            },
            confirmButton = {
              TextButton(
                onClick = viewModel::confirmResetProgress,
                modifier = Modifier.testTag("confirm_reset_button"),
              ) {
                Text("Reset All", color = RoseGlow, fontWeight = FontWeight.Bold)
              }
            },
            dismissButton = {
              TextButton(onClick = viewModel::dismissResetDialog) {
                Text("Cancel", color = TextMuted)
              }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun StudioHeaderAndHud(
  state: LexiconUiState,
  userEmail: String?,
  onAccentChange: (String) -> Unit,
  onCycleSpeed: () -> Unit,
  onThemeChange: (GlassThemeMode) -> Unit,
  onOpenImport: () -> Unit,
  onSignOut: () -> Unit,
) {
  var showThemeMenu by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Top Futuristic Header Card
    GlassPanel(
      shape = RoundedCornerShape(26.dp),
      strong = true,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Brand row
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                Brush.linearGradient(
                  colors = listOf(CyanGlow.copy(alpha = 0.28f), VioletGlow.copy(alpha = 0.24f), EmeraldGlow.copy(alpha = 0.22f))
                )
              )
              .border(1.dp, CyanGlow.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
          ) {
            val previewPainter = if (LocalInspectionMode.current) {
              painterResource(R.drawable.lexicon_icon_fg_1798570375155)
            } else null
            AsyncImage(
              model = R.drawable.lexicon_icon_fg_1798570375155,
              contentDescription = stringResource(R.string.cd_lexicon_logo),
              placeholder = previewPainter,
              error = previewPainter,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp)),
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(R.string.studio_title),
                style = TextStyle(
                  fontFamily = SpaceGroteskFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 20.sp,
                  brush = neonTextBrush(),
                ),
              )
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(999.dp))
                  .background(CyanGlow.copy(alpha = 0.16f))
                  .border(1.dp, CyanGlow.copy(alpha = 0.40f), RoundedCornerShape(999.dp))
                  .padding(horizontal = 8.dp, vertical = 3.dp),
              ) {
                Text(
                  text = stringResource(R.string.owner_badge),
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 9.sp,
                  color = SkySoft,
                )
              }
            }
            Text(
              text = userEmail?.let { "Cloud synced • $it" } ?: stringResource(R.string.studio_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = TextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = onSignOut,
            modifier = Modifier.testTag("sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = "Sign out",
              tint = TextMuted,
            )
          }
        }

        // Compact Audio & Theme Toolbar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // US / UK Accent toggle
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White.copy(alpha = 0.05f))
              .border(1.dp, LexiconTheme.glass.glassBorder, RoundedCornerShape(12.dp))
              .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            listOf("US", "UK").forEach { code ->
              val selected = state.accentCode == code
              Box(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(9.dp))
                  .background(if (selected) CyanGlow.copy(alpha = 0.24f) else Color.Transparent)
                  .border(1.dp, if (selected) CyanGlow.copy(alpha = 0.55f) else Color.Transparent, RoundedCornerShape(9.dp))
                  .clickable { onAccentChange(code) }
                  .padding(horizontal = 12.dp)
                  .testTag("accent_${code.lowercase()}_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = code,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp,
                  color = if (selected) SkySoft else TextMuted,
                )
              }
            }
          }

          // Speed toggle
          Row(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White.copy(alpha = 0.06f))
              .border(1.dp, LexiconTheme.glass.glassBorder, RoundedCornerShape(12.dp))
              .clickable(onClick = onCycleSpeed)
              .padding(horizontal = 12.dp)
              .testTag("speed_toggle_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
            Text(
              text = "${state.speechSpeed}x",
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
              color = TextPrimary,
            )
          }

          // Glass Transparency Theme Selector
          Box {
            Row(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, LexiconTheme.glass.glassBorder, RoundedCornerShape(12.dp))
                .clickable { showThemeMenu = true }
                .padding(horizontal = 12.dp)
                .testTag("glass_theme_button"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = state.glassThemeMode.displayName,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
              )
              Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
            }
            DropdownMenu(
              expanded = showThemeMenu,
              onDismissRequest = { showThemeMenu = false },
              containerColor = Color(0xFF0B132B),
            ) {
              GlassThemeMode.entries.forEach { mode ->
                DropdownMenuItem(
                  text = { Text(mode.displayName, color = TextPrimary) },
                  onClick = {
                    onThemeChange(mode)
                    showThemeMenu = false
                  },
                )
              }
            }
          }

          // Import CTA
          Row(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(EmeraldGlow.copy(alpha = 0.16f))
              .border(1.dp, EmeraldGlow.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
              .clickable(onClick = onOpenImport)
              .padding(horizontal = 14.dp)
              .testTag("open_import_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = EmeraldSoft, modifier = Modifier.size(18.dp))
            Text(
              text = stringResource(R.string.action_import),
              style = MaterialTheme.typography.labelLarge,
              color = EmeraldSoft,
            )
          }
        }
      }
    }

    // HUD Stats & Progress Ring Strip
    GlassPanel(
      shape = RoundedCornerShape(24.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          MasteryProgressRing(
            progress = state.masteryProgress,
            percent = state.masteryPercent,
            size = 76.dp,
            strokeWidth = 7.dp,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.hud_mastery_label),
              style = MaterialTheme.typography.labelSmall,
              color = CyanGlow,
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "${state.finishedCount}",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
              )
              Text(
                text = "/ ${state.totalCount} terms",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 3.dp),
              )
            }
            Text(
              text = "Tap the check mark on any word to sync mastery across devices.",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
              maxLines = 2,
            )
          }
        }

        if (state.errorMessage != null) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(RoseGlow.copy(alpha = 0.14f))
              .border(1.dp, RoseGlow.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = RoseGlow, modifier = Modifier.size(16.dp))
            Text(
              text = state.errorMessage,
              style = MaterialTheme.typography.bodySmall,
              color = TextPrimary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        } else {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(14.dp))
            Text(
              text = "Firestore cloud sync active",
              style = MaterialTheme.typography.labelSmall,
              color = EmeraldSoft.copy(alpha = 0.85f),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HudMetricTile(
            label = "Remaining",
            value = "${state.remainingCount}",
            subtitle = "to finish",
            valueColor = CyanGlow,
            modifier = Modifier.weight(1f),
          )
          HudMetricTile(
            label = "Categories",
            value = "${state.categories.size}",
            subtitle = "loaded",
            valueColor = VioletGlow,
            modifier = Modifier.weight(1f),
          )
          HudMetricTile(
            label = "Spell Streak",
            value = "${state.spellStreak}",
            subtitle = "best ${state.bestStreak}",
            valueColor = EmeraldGlow,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun HudMetricTile(
  label: String,
  value: String,
  subtitle: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(Color.White.copy(alpha = 0.045f))
      .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
      .padding(vertical = 10.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = TextMuted,
      fontSize = 9.sp,
      maxLines = 1,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 20.sp,
      color = valueColor,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = TextMuted,
      fontSize = 10.sp,
      maxLines = 1,
    )
  }
}

@Composable
private fun LexiconBottomBar(
  activeTab: StudioTab,
  onSelectTab: (StudioTab) -> Unit,
) {
  val glass = LexiconTheme.glass
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .background(glass.glassFillStrong)
      .border(1.dp, glass.glassBorder, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
  ) {
    NavigationBar(
      containerColor = Color.Transparent,
      contentColor = TextPrimary,
      tonalElevation = 0.dp,
      windowInsets = WindowInsets.navigationBars,
    ) {
      Destinations.forEach { dest ->
        val selected = activeTab == dest.tab
        NavigationBarItem(
          selected = selected,
          onClick = { onSelectTab(dest.tab) },
          icon = {
            Icon(
              imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
              contentDescription = dest.label,
            )
          },
          label = {
            Text(
              text = dest.label,
              maxLines = 1,
              fontSize = 11.sp,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
          },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = SkySoft,
            selectedTextColor = SkySoft,
            indicatorColor = CyanGlow.copy(alpha = 0.22f),
            unselectedIconColor = TextMuted,
            unselectedTextColor = TextMuted,
          ),
          modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
        )
      }
    }
  }
}

@Composable
private fun LexiconNavigationRail(
  activeTab: StudioTab,
  onSelectTab: (StudioTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationRail(
    containerColor = LexiconTheme.glass.glassFillStrong,
    contentColor = TextPrimary,
    modifier = modifier.border(1.dp, LexiconTheme.glass.glassBorder),
  ) {
    Spacer(modifier = Modifier.height(16.dp))
    Destinations.forEach { dest ->
      val selected = activeTab == dest.tab
      NavigationRailItem(
        selected = selected,
        onClick = { onSelectTab(dest.tab) },
        icon = {
          Icon(
            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
            contentDescription = dest.label,
          )
        },
        label = { Text(dest.label, fontSize = 11.sp) },
        colors = NavigationRailItemDefaults.colors(
          selectedIconColor = SkySoft,
          selectedTextColor = SkySoft,
          indicatorColor = CyanGlow.copy(alpha = 0.22f),
          unselectedIconColor = TextMuted,
          unselectedTextColor = TextMuted,
        ),
        modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}"),
      )
    }
  }
}
