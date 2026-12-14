package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.GlacierIce
import com.example.ui.theme.MutedCloud
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.SoftMist
import com.example.ui.theme.SoftRose

@Composable
fun AddUrlDialog(
    onDismiss: () -> Unit,
    onAddUrl: (url: String, title: String) -> Unit
) {
    var urlInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = CharcoalMist,
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = null,
                        tint = GlacierIce,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Add Direct Video URL",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SoftMist
                    )
                }

                Text(
                    text = "Paste a direct downloadable video link (MP4, MOV, MKV, WEBM, or M3U8).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedCloud
                )

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        errorText = null
                    },
                    label = { Text("Video URL") },
                    placeholder = { Text("https://example.com/video.mp4") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GlacierIce,
                        unfocusedBorderColor = BorderHairline,
                        focusedContainerColor = SlateGlass,
                        unfocusedContainerColor = SlateGlass,
                        focusedTextColor = SoftMist,
                        unfocusedTextColor = SoftMist,
                        focusedLabelColor = GlacierIce,
                        unfocusedLabelColor = MutedCloud,
                        cursorColor = GlacierIce
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_url_input")
                )

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Title (optional)") },
                    placeholder = { Text("My Aerial Video") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GlacierIce,
                        unfocusedBorderColor = BorderHairline,
                        focusedContainerColor = SlateGlass,
                        unfocusedContainerColor = SlateGlass,
                        focusedTextColor = SoftMist,
                        unfocusedTextColor = SoftMist,
                        focusedLabelColor = GlacierIce,
                        unfocusedLabelColor = MutedCloud,
                        cursorColor = GlacierIce
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_url_title_input")
                )

                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftRose
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    val btnShape = RoundedCornerShape(50)
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = btnShape,
                        border = BorderStroke(1.dp, BorderHairline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftMist),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusScale(
                                shape = btnShape,
                                focusedBorderColor = GlacierIce,
                                unfocusedBorderColor = Color.Transparent,
                                scaleFocused = 1.06f
                            )
                            .testTag("add_url_cancel_button")
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            val trimmed = urlInput.trim()
                            val isValid = trimmed.startsWith("https://", ignoreCase = true) ||
                                trimmed.startsWith("http://", ignoreCase = true)
                            if (!isValid) {
                                errorText = "Enter a valid link starting with https:// or http://"
                            } else {
                                onAddUrl(trimmed, titleInput.trim())
                                onDismiss()
                            }
                        },
                        shape = btnShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlacierIce,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusScale(
                                shape = btnShape,
                                focusedBorderColor = SoftMist,
                                unfocusedBorderColor = Color.Transparent,
                                scaleFocused = 1.06f
                            )
                            .testTag("add_url_submit_button")
                    ) {
                        Text("Add Video")
                    }
                }
            }
        }
    }
}
