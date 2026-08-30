package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.service.OCRResult
import com.example.domain.service.SupportedLanguages

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OCRWorkflowDialog(
    isProcessing: Boolean,
    ocrResult: OCRResult?,
    translatedText: String?,
    sourceLang: String,
    targetLang: String,
    errorMessage: String?,
    onTranslate: (source: String, target: String) -> Unit,
    onInsertOriginal: () -> Unit,
    onInsertTranslation: () -> Unit,
    onCreateNewNote: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var curSourceLang by remember { mutableStateOf(sourceLang) }
    var curTargetLang by remember { mutableStateOf(targetLang) }
    var srcExpanded by remember { mutableStateOf(false) }
    var tgtExpanded by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DocumentScanner,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Document OCR & Translate", fontWeight = FontWeight.Bold)
                }

                if (ocrResult != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (ocrResult.isLocal) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = if (ocrResult.isLocal) "Offline OCR" else "AI Cloud OCR",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = if (ocrResult.isLocal) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Extracting text from image...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else if (ocrResult != null) {
                    TabRow(selectedTabIndex = selectedTab) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Extracted Text") }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Translate (OCR)") }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (selectedTab == 0) {
                        // Extracted Text View
                        OutlinedTextField(
                            value = ocrResult.extractedText,
                            onValueChange = {},
                            readOnly = true,
                            maxLines = 10,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ocrResult.lineCount} lines extracted",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(ocrResult.extractedText))
                                    copied = true
                                }
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copy Text"
                                )
                            }
                        }
                    } else {
                        // Translation Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Source Language
                            ExposedDropdownMenuBox(
                                expanded = srcExpanded,
                                onExpandedChange = { srcExpanded = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = SupportedLanguages.list.find { it.code.equals(curSourceLang, ignoreCase = true) }?.name ?: curSourceLang,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Source") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = srcExpanded) },
                                    modifier = Modifier.menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = srcExpanded,
                                    onDismissRequest = { srcExpanded = false }
                                ) {
                                    SupportedLanguages.list.forEach { langItem ->
                                        DropdownMenuItem(
                                            text = { Text("${langItem.flag} ${langItem.name}") },
                                            onClick = {
                                                curSourceLang = langItem.code
                                                srcExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Target Language
                            ExposedDropdownMenuBox(
                                expanded = tgtExpanded,
                                onExpandedChange = { tgtExpanded = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = SupportedLanguages.list.find { it.code.equals(curTargetLang, ignoreCase = true) }?.name ?: curTargetLang,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Target") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tgtExpanded) },
                                    modifier = Modifier.menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = tgtExpanded,
                                    onDismissRequest = { tgtExpanded = false }
                                ) {
                                    SupportedLanguages.list.filter { it.code != "auto" }.forEach { langItem ->
                                        DropdownMenuItem(
                                            text = { Text("${langItem.flag} ${langItem.name}") },
                                            onClick = {
                                                curTargetLang = langItem.code
                                                tgtExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { onTranslate(curSourceLang, curTargetLang) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Translate, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Translate Extracted Text")
                        }

                        if (translatedText != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Translated Result (${curTargetLang.uppercase()}):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = translatedText,
                                onValueChange = {},
                                readOnly = true,
                                maxLines = 8,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (ocrResult != null && !isProcessing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        FilledTonalButton(
                            onClick = onCreateNewNote,
                            modifier = Modifier.testTag("ocr_new_note_btn")
                        ) {
                            Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Note")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        if (selectedTab == 1 && translatedText != null) {
                            Button(
                                onClick = onInsertTranslation,
                                modifier = Modifier.testTag("ocr_insert_trans_btn")
                            ) {
                                Text("Insert Translation")
                            }
                        } else {
                            Button(
                                onClick = onInsertOriginal,
                                modifier = Modifier.testTag("ocr_insert_orig_btn")
                            ) {
                                Text("Insert into Note")
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
