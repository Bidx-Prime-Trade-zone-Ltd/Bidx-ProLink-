package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SupportMessageEntity
import com.example.ui.ProLinkViewModel
import com.example.ui.theme.ProLinkLightBluePill
import com.example.ui.theme.ProLinkMutedText
import com.example.ui.theme.ProLinkNavy
import com.example.ui.theme.ProLinkSoftBorder
import com.example.ui.theme.ProLinkSoftSurface
import com.example.ui.theme.ProLinkSupportBlue
import com.example.ui.theme.ProLinkSupportHeader
import com.example.ui.theme.ProLinkWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SupportChatFabAndDialog(
    viewModel: ProLinkViewModel,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.supportMessages.collectAsStateWithLifecycle()
    val ticket by viewModel.supportTicket.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadSupportCount.collectAsStateWithLifecycle()

    LaunchedEffect(open) {
        if (open) viewModel.markSupportRead()
    }

    // Floating Support Pill
    Surface(
        onClick = { onOpenChange(true) },
        color = ProLinkSupportBlue,
        contentColor = ProLinkWhite,
        shape = CircleShape,
        shadowElevation = 6.dp,
        modifier = modifier.testTag("support_chat_fab")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.SupportAgent, contentDescription = "Open ProLink Support", modifier = Modifier.size(20.dp))
            Text("Chat Admin", style = MaterialTheme.typography.labelLarge, color = ProLinkWhite)
            if (unreadCount > 0) {
                Surface(color = Color(0xFFF29A32), shape = CircleShape) {
                    Text(
                        text = unreadCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ProLinkNavy,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }

    if (open) {
        var input by remember { mutableStateOf("") }
        val attachLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val info = viewModel.resolvePickedFile(uri)
                if (info != null) {
                    viewModel.sendSupportAttachment(info)
                } else {
                    viewModel.showToast("Could not read selected file.")
                }
            }
        }
        val status = ticket?.status ?: "ai_active"
        val statusLabel = when (status) {
            "admin_attending" -> "ProLink Admin attending"
            "admin_requested" -> "Admin requested — queued for human review"
            "resolved" -> "Resolved — send a message to reopen"
            else -> "AI Assistant active • Instant answers"
        }

        Dialog(
            onDismissRequest = { onOpenChange(false) },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            BackHandler { onOpenChange(false) }
            Surface(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 20.dp),
                shape = RoundedCornerShape(18.dp),
                color = ProLinkWhite
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Surface(color = ProLinkSupportHeader, contentColor = ProLinkWhite) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF4BE089))
                                    )
                                    Text("ProLink Support", style = MaterialTheme.typography.titleMedium, color = ProLinkWhite)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(statusLabel, style = MaterialTheme.typography.bodySmall, color = ProLinkLightBluePill)
                            }
                            IconButton(
                                onClick = { onOpenChange(false) },
                                modifier = Modifier.testTag("support_close_button")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close support chat", tint = ProLinkWhite)
                            }
                        }
                    }

                    // Messages List
                    LazyColumn(
                        modifier = Modifier.weight(1f).background(ProLinkSoftSurface),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            SupportMessageBubble(msg = msg)
                        }
                    }

                    // Human Escalation
                    if (status == "ai_active" || status == "resolved") {
                        Surface(color = ProLinkWhite, border = BorderStroke(1.dp, ProLinkSoftBorder)) {
                            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.requestHumanAdmin() },
                                    modifier = Modifier.fillMaxWidth().height(42.dp).testTag("support_escalate_admin_button")
                                ) {
                                    Text("Connect me to human Admin", color = ProLinkNavy, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Composer & Security Note
                    Surface(color = ProLinkWhite, shadowElevation = 4.dp) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { attachLauncher.launch(arrayOf("image/*", "application/pdf", "*/*")) },
                                    modifier = Modifier.size(48.dp).testTag("support_attach_button")
                                ) {
                                    Icon(Icons.Filled.AttachFile, contentDescription = "Attach file", tint = ProLinkNavy)
                                }
                                OutlinedTextField(
                                    value = input,
                                    onValueChange = { input = it },
                                    placeholder = { Text("Ask Support anything...") },
                                    maxLines = 4,
                                    modifier = Modifier.weight(1f).testTag("support_message_input")
                                )
                                Button(
                                    onClick = {
                                        if (input.isNotBlank()) {
                                            viewModel.sendSupportMessage(input)
                                            input = ""
                                        }
                                    },
                                    enabled = input.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = ProLinkSupportBlue),
                                    modifier = Modifier.height(48.dp).testTag("support_send_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send support message", modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = "Do not share passwords, one-time codes or payment card details.",
                                style = MaterialTheme.typography.labelSmall,
                                color = ProLinkMutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportMessageBubble(msg: SupportMessageEntity) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val isUser = msg.senderRole == "user"
    val roleLabel = when (msg.senderRole) {
        "user" -> "You"
        "admin" -> "ProLink Admin"
        "system" -> "Support update"
        else -> "AI Assistant"
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = when (msg.senderRole) {
                "user" -> ProLinkSupportBlue
                "system" -> ProLinkLightBluePill
                else -> ProLinkWhite
            },
            shape = RoundedCornerShape(14.dp),
            border = if (isUser) null else BorderStroke(1.dp, ProLinkSoftBorder),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUser) ProLinkLightBluePill else ProLinkMutedText
                )
                if (msg.content.isNotBlank()) {
                    Text(
                        text = msg.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isUser) ProLinkWhite else ProLinkNavy
                    )
                }
                if (!msg.attachmentName.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            Icons.Filled.Description,
                            contentDescription = null,
                            tint = if (isUser) ProLinkWhite else ProLinkNavy,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = msg.attachmentName,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isUser) ProLinkWhite else ProLinkNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = timeFormat.format(Date(msg.createdAtMillis)),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUser) ProLinkLightBluePill else ProLinkMutedText
                )
            }
        }
    }
}
