package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ImportParser
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LexiconTheme
import com.example.ui.theme.SkySoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ImportWordsDialog(
  nextCategoryIndex: Int,
  onDismiss: () -> Unit,
  onImportBulk: (rawText: String, defaultCategoryName: String) -> Unit,
  onAddSingle: (
    word: String,
    pos: String,
    ipa: String,
    definition: String,
    example: String,
    collocations: String,
    categoryName: String,
  ) -> Unit,
) {
  var mode by remember { mutableIntStateOf(0) } // 0 = Bulk Paste, 1 = Quick Add
  var rawText by remember { mutableStateOf("") }
  var defaultCat by remember { mutableStateOf("Category $nextCategoryIndex: Custom Pack") }

  var singleWord by remember { mutableStateOf("") }
  var singlePos by remember { mutableStateOf("v.") }
  var singleIpa by remember { mutableStateOf("") }
  var singleDef by remember { mutableStateOf("") }
  var singleExample by remember { mutableStateOf("") }
  var singleCollocations by remember { mutableStateOf("") }
  var singleCategory by remember { mutableStateOf("Custom Pack") }

  val parsedPreview by remember(rawText, defaultCat, nextCategoryIndex) {
    derivedStateOf {
      if (rawText.isBlank()) emptyList()
      else ImportParser.parse(rawText, defaultCat, nextCategoryIndex)
    }
  }

  val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CyanGlow,
    unfocusedBorderColor = LexiconTheme.glass.glassBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = CyanGlow,
    focusedLabelColor = SkySoft,
    unfocusedLabelColor = TextMuted,
    focusedContainerColor = Color.White.copy(alpha = 0.05f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    GlassPanel(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 24.dp),
      shape = RoundedCornerShape(28.dp),
      strong = true,
      borderOverride = CyanGlow.copy(alpha = 0.45f),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(EmeraldGlow.copy(alpha = 0.16f))
                .border(1.dp, EmeraldGlow.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.UploadFile,
                contentDescription = null,
                tint = EmeraldGlow,
                modifier = Modifier.size(20.dp),
              )
            }
            Column {
              Text(
                text = "Import Word Pack",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
              )
              Text(
                text = "Paste JSON, pipe-delimited, or plain lists",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_import_button"),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close import dialog", tint = TextMuted)
          }
        }

        // Mode Switcher
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, LexiconTheme.glass.glassBorder, RoundedCornerShape(14.dp))
            .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("Bulk Paste" to 0, "Single Word" to 1).forEach { (label, idx) ->
            val selected = mode == idx
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) CyanGlow.copy(alpha = 0.22f) else Color.Transparent)
                .border(
                  width = 1.dp,
                  color = if (selected) CyanGlow.copy(alpha = 0.55f) else Color.Transparent,
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { mode = idx }
                .testTag(if (idx == 0) "import_mode_bulk" else "import_mode_single"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) SkySoft else TextMuted,
              )
            }
          }
        }

        if (mode == 0) {
          OutlinedTextField(
            value = defaultCat,
            onValueChange = { defaultCat = it },
            label = { Text("Default Category Name") },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("import_category_input"),
          )

          OutlinedTextField(
            value = rawText,
            onValueChange = { rawText = it },
            label = { Text("Paste words here") },
            placeholder = {
              Text(
                "Category 6: Technology\nubiquitous | adj. | Found everywhere | Smartphones are ubiquitous.\nresilient (adj.) - able to recover quickly",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted.copy(alpha = 0.7f),
              )
            },
            minLines = 6,
            maxLines = 10,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("import_bulk_input"),
          )

          // Live Parse Preview Banner
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(EmeraldGlow.copy(alpha = 0.10f))
              .border(1.dp, EmeraldGlow.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(16.dp))
            Text(
              text = if (parsedPreview.isEmpty()) "Supports JSON arrays, word | pos | def | example, or word - def"
              else "Detected ${parsedPreview.size} term${if (parsedPreview.size == 1) "" else "s"} ready to import",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = MaterialTheme.typography.labelMedium.fontSize,
              color = if (parsedPreview.isEmpty()) TextSecondary else EmeraldSoft,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            TextButton(onClick = onDismiss) {
              Text("Cancel", color = TextMuted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = { onImportBulk(rawText, defaultCat) },
              enabled = parsedPreview.isNotEmpty(),
              colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldGlow,
                contentColor = Color(0xFF04101A),
              ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("confirm_bulk_import_button"),
            ) {
              Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Import ${parsedPreview.size}", fontWeight = FontWeight.Bold)
            }
          }
        } else {
          OutlinedTextField(
            value = singleWord,
            onValueChange = { singleWord = it },
            label = { Text("Word *") },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("single_word_input"),
          )

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
              value = singlePos,
              onValueChange = { singlePos = it },
              label = { Text("Type (v./n./adj.)") },
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = singleIpa,
              onValueChange = { singleIpa = it },
              label = { Text("IPA (optional)") },
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f),
            )
          }

          OutlinedTextField(
            value = singleDef,
            onValueChange = { singleDef = it },
            label = { Text("Definition *") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("single_def_input"),
          )

          OutlinedTextField(
            value = singleExample,
            onValueChange = { singleExample = it },
            label = { Text("IELTS Example Sentence") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
              value = singleCategory,
              onValueChange = { singleCategory = it },
              label = { Text("Category") },
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = singleCollocations,
              onValueChange = { singleCollocations = it },
              label = { Text("Collocations") },
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            TextButton(onClick = onDismiss) {
              Text("Cancel", color = TextMuted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                onAddSingle(
                  singleWord,
                  singlePos,
                  singleIpa,
                  singleDef,
                  singleExample,
                  singleCollocations,
                  singleCategory,
                )
              },
              enabled = singleWord.isNotBlank() && singleDef.isNotBlank(),
              colors = ButtonDefaults.buttonColors(
                containerColor = CyanGlow,
                contentColor = Color(0xFF04101A),
              ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("confirm_single_add_button"),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Add Word", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
