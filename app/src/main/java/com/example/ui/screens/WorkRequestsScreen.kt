package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.catalogs.CountriesCatalog
import com.example.data.local.InvoiceLineItem
import com.example.data.local.UserAccountEntity
import com.example.data.local.WorkInvoiceEntity
import com.example.data.local.WorkMessageEntity
import com.example.data.local.WorkRequestEntity
import com.example.ui.PickedFileInfo
import com.example.ui.ProLinkViewModel
import com.example.ui.components.StatusPill
import com.example.ui.theme.ProLinkActionBlue
import com.example.ui.theme.ProLinkDangerRed
import com.example.ui.theme.ProLinkLightBluePill
import com.example.ui.theme.ProLinkMutedText
import com.example.ui.theme.ProLinkNavy
import com.example.ui.theme.ProLinkSoftBorder
import com.example.ui.theme.ProLinkSoftSurface
import com.example.ui.theme.ProLinkSuccessGreen
import com.example.ui.theme.ProLinkWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private data class DraftLineItem(
    val description: String = "",
    val quantity: String = "1",
    val unit: String = "unit",
    val unitPrice: String = "0"
)

@Composable
fun WorkRequestsScreen(
    viewModel: ProLinkViewModel,
    account: UserAccountEntity,
    direction: String, // "all" or "outgoing"
    onExploreClick: () -> Unit
) {
    val allRequests by viewModel.workRequests.collectAsStateWithLifecycle()
    val activeRequest by viewModel.activeWorkRequest.collectAsStateWithLifecycle()
    val messages by viewModel.activeWorkMessages.collectAsStateWithLifecycle()
    val invoices by viewModel.activeWorkInvoices.collectAsStateWithLifecycle()

    LaunchedEffect(allRequests.size) {
        viewModel.markWorkRequestsRead()
    }

    val filteredRequests = remember(allRequests, direction, account.userId) {
        if (direction == "outgoing") {
            allRequests.filter { it.requesterUserId == account.userId }
        } else {
            allRequests
        }
    }

    if (activeRequest != null) {
        WorkRequestThreadView(
            request = activeRequest!!,
            account = account,
            messages = messages,
            invoices = invoices,
            viewModel = viewModel,
            onBack = { viewModel.setActiveWorkRequest(null) }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProLinkSoftSurface)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = if (direction == "outgoing") "My work requests" else "Messages & conversations",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ProLinkNavy
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (direction == "outgoing") {
                            "Track service requests you have sent directly to professionals."
                        } else {
                            "Direct requests, job messages, attachments and itemized invoices."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkMutedText
                    )
                }
            }

            if (filteredRequests.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ProLinkSoftBorder)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = ProLinkActionBlue,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No work requests yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = ProLinkNavy
                            )
                            Text(
                                text = "Browse skilled professionals in ${account.homeCountryName.ifBlank { "your country" }} and send a direct service request to start a conversation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ProLinkMutedText
                            )
                            Button(
                                onClick = onExploreClick,
                                colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                                modifier = Modifier.height(48.dp).testTag("empty_requests_explore_button")
                            ) {
                                Text("Browse professionals")
                            }
                        }
                    }
                }
            } else {
                items(filteredRequests, key = { it.id }) { req ->
                    WorkRequestCard(
                        req = req,
                        currentUserId = account.userId,
                        onOpen = { viewModel.setActiveWorkRequest(req.id) },
                        onUpdateStatus = { newStatus -> viewModel.updateWorkRequestStatus(req.id, newStatus) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkRequestCard(
    req: WorkRequestEntity,
    currentUserId: String,
    onOpen: () -> Unit,
    onUpdateStatus: (String) -> Unit
) {
    val isProfessional = req.professionalUserId == currentUserId
    val isRequester = req.requesterUserId == currentUserId
    val counterpartName = if (isProfessional) req.requesterName else req.professionalName
    val roleLabel = if (isProfessional) "Customer request" else "Sent to professional"
    val tone = when (req.status.lowercase()) {
        "accepted", "completed" -> "approved"
        "declined", "cancelled" -> "danger"
        "pending" -> "pending"
        else -> "neutral"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ProLinkSoftBorder),
        modifier = Modifier.fillMaxWidth().testTag("work_request_card_${req.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(roleLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = ProLinkMutedText)
                    Text(
                        text = counterpartName.ifBlank { "ProLink User" },
                        style = MaterialTheme.typography.titleMedium,
                        color = ProLinkNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(
                    text = req.status.replaceFirstChar { it.uppercase() },
                    tone = tone,
                    showCheckIcon = req.status == "accepted" || req.status == "completed"
                )
            }

            Text(req.jobDescription, style = MaterialTheme.typography.bodyMedium, color = ProLinkNavy)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (req.jobLocation.isNotBlank()) {
                    Text("Location: ${req.jobLocation}", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                }
                if (req.preferredDate.isNotBlank()) {
                    Text("Preferred: ${req.preferredDate}", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                }
            }

            if (req.status == "pending") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isProfessional) {
                        Button(
                            onClick = { onUpdateStatus("accepted") },
                            colors = ButtonDefaults.buttonColors(containerColor = ProLinkSuccessGreen),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("accept_req_${req.id}")
                        ) {
                            Text("Accept")
                        }
                        OutlinedButton(
                            onClick = { onUpdateStatus("declined") },
                            modifier = Modifier.weight(1f).height(44.dp).testTag("decline_req_${req.id}")
                        ) {
                            Text("Decline", color = ProLinkDangerRed)
                        }
                    } else if (isRequester) {
                        OutlinedButton(
                            onClick = { onUpdateStatus("cancelled") },
                            modifier = Modifier.height(42.dp).testTag("cancel_req_${req.id}")
                        ) {
                            Text("Cancel request", color = ProLinkDangerRed)
                        }
                    }
                }
            }

            Button(
                onClick = onOpen,
                colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("open_thread_${req.id}")
            ) {
                Text("Open conversation", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorkRequestThreadView(
    request: WorkRequestEntity,
    account: UserAccountEntity,
    messages: List<WorkMessageEntity>,
    invoices: List<WorkInvoiceEntity>,
    viewModel: ProLinkViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isProfessional = request.professionalUserId == account.userId
    val counterpartName = if (isProfessional) request.requesterName else request.professionalName

    var messageInput by remember { mutableStateOf("") }
    var pendingAttachment by remember { mutableStateOf<PickedFileInfo?>(null) }
    var showInvoiceBuilder by remember { mutableStateOf(false) }
    var previewMessage by remember { mutableStateOf<WorkMessageEntity?>(null) }
    var summaryInvoice by remember { mutableStateOf<WorkInvoiceEntity?>(null) }

    val attachLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val info = viewModel.resolvePickedFile(uri)
            if (info != null) {
                pendingAttachment = info
            } else {
                viewModel.showToast("Could not read selected file.")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProLinkSoftSurface)
    ) {
        // Thread Top Bar
        Surface(color = ProLinkWhite, shadowElevation = 1.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("thread_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to requests", tint = ProLinkNavy)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = counterpartName.ifBlank { "Conversation" },
                                style = MaterialTheme.typography.titleMedium,
                                color = ProLinkNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = request.jobLocation.ifBlank { "Direct work request" },
                                style = MaterialTheme.typography.bodySmall,
                                color = ProLinkMutedText,
                                maxLines = 1
                            )
                        }
                    }
                    StatusPill(
                        text = request.status.replaceFirstChar { it.uppercase() },
                        tone = if (request.status == "accepted") "approved" else "pending"
                    )
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (request.status == "pending" && isProfessional) {
                        Button(
                            onClick = { viewModel.updateWorkRequestStatus(request.id, "accepted") },
                            colors = ButtonDefaults.buttonColors(containerColor = ProLinkSuccessGreen),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("Accept request")
                        }
                    }
                    if (isProfessional || request.status == "accepted") {
                        OutlinedButton(
                            onClick = { showInvoiceBuilder = !showInvoiceBuilder },
                            modifier = Modifier.height(40.dp).testTag("toggle_invoice_builder_button"),
                            border = BorderStroke(1.dp, ProLinkNavy)
                        ) {
                            Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = ProLinkNavy, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (showInvoiceBuilder) "Hide invoice form" else "Create & send invoice", color = ProLinkNavy)
                        }
                    }
                }
            }
        }

        // Scrollable body
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ProLinkSoftBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("JOB SCOPE", style = MaterialTheme.typography.labelSmall, color = ProLinkMutedText)
                        Text(request.jobDescription, style = MaterialTheme.typography.bodyMedium, color = ProLinkNavy)
                        if (request.preferredDate.isNotBlank()) {
                            Text("Preferred date: ${request.preferredDate}", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(visible = showInvoiceBuilder) {
                    InvoiceBuilderCard(
                        account = account,
                        request = request,
                        onSubmit = { invDate, dueDate, currency, fromName, fromAddr, fromContact, billName, billAddr, items, discount, taxPct, notes ->
                            viewModel.createWorkInvoice(
                                workRequestId = request.id,
                                invoiceDate = invDate,
                                dueDate = dueDate,
                                currency = currency,
                                fromName = fromName,
                                fromAddress = fromAddr,
                                fromContact = fromContact,
                                billToName = billName,
                                billToAddress = billAddr,
                                lineItems = items,
                                discountAmount = discount,
                                taxPercent = taxPct,
                                notes = notes,
                                onSuccess = { showInvoiceBuilder = false }
                            )
                        },
                        onCancel = { showInvoiceBuilder = false }
                    )
                }
            }

            if (invoices.isNotEmpty()) {
                items(invoices, key = { "inv_${it.id}" }) { inv ->
                    val itemsList = remember(inv.lineItemsJson) {
                        viewModel.repository.decodeInvoiceItems(inv.lineItemsJson)
                    }
                    InvoiceCard(
                        invoice = inv,
                        items = itemsList,
                        currentUserId = account.userId,
                        onRespond = { status -> viewModel.respondToInvoice(inv.id, status) },
                        onOpenSummary = { summaryInvoice = inv }
                    )
                }
            }

            items(messages, key = { "msg_${it.id}" }) { msg ->
                WorkMessageBubble(
                    msg = msg,
                    isMine = msg.senderUserId == account.userId,
                    onAttachmentClick = { previewMessage = msg }
                )
            }
        }

        // Composer
        Surface(color = ProLinkWhite, shadowElevation = 4.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                pendingAttachment?.let { file ->
                    Surface(
                        color = ProLinkSoftSurface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.Description, contentDescription = null, tint = ProLinkNavy, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(file.displayName, style = MaterialTheme.typography.bodySmall, color = ProLinkNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { pendingAttachment = null }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove attachment", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { attachLauncher.launch(arrayOf("image/*", "application/pdf", "*/*")) },
                        modifier = Modifier.size(48.dp).testTag("work_attach_button")
                    ) {
                        Icon(Icons.Filled.AttachFile, contentDescription = "Attach file", tint = ProLinkNavy)
                    }
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        placeholder = { Text("Write a message or update...") },
                        maxLines = 4,
                        modifier = Modifier.weight(1f).testTag("work_message_input")
                    )
                    Button(
                        onClick = {
                            if (messageInput.isNotBlank() || pendingAttachment != null) {
                                viewModel.sendWorkMessage(
                                    requestId = request.id,
                                    body = messageInput.ifBlank { "Shared an attachment" },
                                    pickedFile = pendingAttachment
                                )
                                messageInput = ""
                                pendingAttachment = null
                            }
                        },
                        enabled = messageInput.isNotBlank() || pendingAttachment != null,
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                        modifier = Modifier.height(48.dp).testTag("work_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    previewMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { previewMessage = null },
            title = { Text(msg.attachmentName ?: "Attachment", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (msg.attachmentMimeType?.startsWith("image/") == true && !msg.attachmentUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(msg.attachmentUri),
                            contentDescription = msg.attachmentName ?: "Image attachment",
                            modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Text(
                            "File: ${msg.attachmentName.orEmpty()}\nType: ${msg.attachmentMimeType.orEmpty()}\nSize: ${formatByteSize(msg.attachmentSizeBytes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ProLinkMutedText
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { previewMessage = null }) { Text("Close") }
            }
        )
    }

    summaryInvoice?.let { inv ->
        val itemsList = viewModel.repository.decodeInvoiceItems(inv.lineItemsJson)
        val summaryText = remember(inv, itemsList) {
            buildString {
                appendLine("BIDX PROLINK — ITEMIZED INVOICE ${inv.invoiceNumber}")
                appendLine("Date: ${inv.invoiceDate}   Due: ${inv.dueDate}")
                appendLine("From: ${inv.fromName} (${inv.fromContact})")
                appendLine("Bill To: ${inv.billToName}")
                appendLine("-----------------------------------")
                itemsList.forEach { item ->
                    appendLine("- ${item.description}: ${item.quantity} ${item.unit} x ${inv.currency} ${"%.2f".format(item.unitPrice)} = ${inv.currency} ${"%.2f".format(item.lineTotal)}")
                }
                appendLine("-----------------------------------")
                appendLine("Subtotal: ${inv.currency} ${"%.2f".format(inv.subtotal)}")
                if (inv.discountAmount > 0) appendLine("Discount: -${inv.currency} ${"%.2f".format(inv.discountAmount)}")
                if (inv.taxAmount > 0) appendLine("Tax (${inv.taxPercent}%): ${inv.currency} ${"%.2f".format(inv.taxAmount)}")
                appendLine("TOTAL: ${inv.currency} ${"%.2f".format(inv.totalAmount)}")
                if (inv.notes.isNotBlank()) appendLine("Notes: ${inv.notes}")
            }
        }
        AlertDialog(
            onDismissRequest = { summaryInvoice = null },
            title = { Text("Invoice ${inv.invoiceNumber}", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(summaryText, style = MaterialTheme.typography.bodySmall, color = ProLinkNavy)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Invoice ${inv.invoiceNumber}")
                            putExtra(Intent.EXTRA_TEXT, summaryText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, "Share invoice"))
                        }.onFailure { viewModel.showToast("No share target available.") }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
            },
            dismissButton = {
                TextButton(onClick = { summaryInvoice = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun WorkMessageBubble(
    msg: WorkMessageEntity,
    isMine: Boolean,
    onAttachmentClick: () -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isMine) ProLinkNavy else ProLinkWhite,
            shape = RoundedCornerShape(14.dp),
            border = if (isMine) null else BorderStroke(1.dp, ProLinkSoftBorder),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isMine) "You" else msg.senderName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMine) ProLinkLightBluePill else ProLinkMutedText
                )
                if (msg.body.isNotBlank()) {
                    Text(
                        text = msg.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isMine) ProLinkWhite else ProLinkNavy
                    )
                }
                if (!msg.attachmentName.isNullOrBlank()) {
                    Surface(
                        color = if (isMine) ProLinkWhite.copy(alpha = 0.14f) else ProLinkSoftSurface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable(onClick = onAttachmentClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Filled.Description,
                                contentDescription = null,
                                tint = if (isMine) ProLinkWhite else ProLinkNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = msg.attachmentName,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isMine) ProLinkWhite else ProLinkNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timeFormat.format(Date(msg.createdAtMillis)),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isMine) ProLinkLightBluePill else ProLinkMutedText
                    )
                    if (isMine && msg.recipientReadAtMillis != null) {
                        Icon(
                            Icons.Filled.DoneAll,
                            contentDescription = "Read",
                            tint = ProLinkLightBluePill,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceCard(
    invoice: WorkInvoiceEntity,
    items: List<InvoiceLineItem>,
    currentUserId: String,
    onRespond: (String) -> Unit,
    onOpenSummary: () -> Unit
) {
    val isSender = invoice.senderUserId == currentUserId
    val tone = when (invoice.status) {
        "accepted", "paid" -> "approved"
        "declined" -> "danger"
        else -> "pending"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ProLinkNavy.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth().testTag("invoice_card_${invoice.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ITEMIZED INVOICE", style = MaterialTheme.typography.labelSmall, color = ProLinkActionBlue)
                    Text(invoice.invoiceNumber, style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                }
                StatusPill(
                    text = invoice.status.replaceFirstChar { it.uppercase() },
                    tone = tone,
                    showCheckIcon = invoice.status == "accepted" || invoice.status == "paid"
                )
            }
            Text(
                "Issued: ${invoice.invoiceDate}   •   Due: ${invoice.dueDate}",
                style = MaterialTheme.typography.bodySmall,
                color = ProLinkMutedText
            )
            Text(
                "From ${invoice.fromName}  ->  Bill To ${invoice.billToName}",
                style = MaterialTheme.typography.bodySmall,
                color = ProLinkNavy
            )
            HorizontalDivider(color = ProLinkSoftSurface)

            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${item.description} (${item.quantity} ${item.unit})",
                        style = MaterialTheme.typography.bodySmall,
                        color = ProLinkNavy,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${invoice.currency} ${"%.2f".format(item.lineTotal)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ProLinkNavy
                    )
                }
            }

            HorizontalDivider(color = ProLinkSoftSurface)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Subtotal", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                Text("${invoice.currency} ${"%.2f".format(invoice.subtotal)}", style = MaterialTheme.typography.bodySmall, color = ProLinkNavy)
            }
            if (invoice.discountAmount > 0.0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Discount", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    Text("-${invoice.currency} ${"%.2f".format(invoice.discountAmount)}", style = MaterialTheme.typography.bodySmall, color = ProLinkSuccessGreen)
                }
            }
            if (invoice.taxAmount > 0.0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tax (${invoice.taxPercent}%)", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
                    Text("${invoice.currency} ${"%.2f".format(invoice.taxAmount)}", style = MaterialTheme.typography.bodySmall, color = ProLinkNavy)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
                Text(
                    "${invoice.currency} ${"%.2f".format(invoice.totalAmount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = ProLinkNavy
                )
            }
            if (invoice.notes.isNotBlank()) {
                Text("Notes: ${invoice.notes}", style = MaterialTheme.typography.bodySmall, color = ProLinkMutedText)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isSender && invoice.status == "sent") {
                    Button(
                        onClick = { onRespond("accepted") },
                        colors = ButtonDefaults.buttonColors(containerColor = ProLinkSuccessGreen),
                        modifier = Modifier.weight(1f).height(44.dp).testTag("accept_invoice_${invoice.id}")
                    ) {
                        Text("Accept invoice")
                    }
                    OutlinedButton(
                        onClick = { onRespond("declined") },
                        modifier = Modifier.weight(1f).height(44.dp).testTag("decline_invoice_${invoice.id}")
                    ) {
                        Text("Decline", color = ProLinkDangerRed)
                    }
                }
                OutlinedButton(
                    onClick = onOpenSummary,
                    modifier = Modifier.height(44.dp).testTag("summary_invoice_${invoice.id}")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = ProLinkNavy, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Summary", color = ProLinkNavy)
                }
            }
        }
    }
}

@Composable
private fun InvoiceBuilderCard(
    account: UserAccountEntity,
    request: WorkRequestEntity,
    onSubmit: (
        invDate: String,
        dueDate: String,
        currency: String,
        fromName: String,
        fromAddr: String,
        fromContact: String,
        billName: String,
        billAddr: String,
        items: List<InvoiceLineItem>,
        discount: Double,
        taxPct: Double,
        notes: String
    ) -> Unit,
    onCancel: () -> Unit
) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var invoiceDate by remember { mutableStateOf(today) }
    var dueDate by remember { mutableStateOf(today) }
    var currency by remember { mutableStateOf(CountriesCatalog.SUPPORTED_CURRENCIES.first().first) }
    var currencyDialog by remember { mutableStateOf(false) }

    var fromName by remember { mutableStateOf(account.businessName.ifBlank { account.fullName }) }
    var fromAddress by remember { mutableStateOf(account.businessAddress.ifBlank { account.address }) }
    var fromContact by remember { mutableStateOf(account.businessPhone.ifBlank { account.phone }) }
    var billToName by remember { mutableStateOf(request.requesterName) }
    var billToAddress by remember { mutableStateOf(request.jobLocation) }
    var discountStr by remember { mutableStateOf("0") }
    var taxStr by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }

    val lineItems = remember { mutableStateListOf(DraftLineItem(description = "Service / labour", quantity = "1", unit = "job", unitPrice = "100")) }

    val computedItems = lineItems.mapNotNull { row ->
        if (row.description.isBlank()) null
        else {
            val qty = (row.quantity.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
            val price = (row.unitPrice.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
            val total = ((qty * price) * 100.0).roundToInt() / 100.0
            InvoiceLineItem(row.description.trim(), qty, row.unit.ifBlank { "unit" }, price, total)
        }
    }
    val subtotal = computedItems.sumOf { it.lineTotal }
    val discount = (discountStr.toDoubleOrNull() ?: 0.0).coerceIn(0.0, subtotal)
    val taxPct = (taxStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val taxAmt = (((subtotal - discount) * taxPct / 100.0) * 100.0).roundToInt() / 100.0
    val grandTotal = (subtotal - discount + taxAmt).coerceAtLeast(0.0)

    Card(
        colors = CardDefaults.cardColors(containerColor = ProLinkWhite),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ProLinkNavy.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Create & send itemized invoice", style = MaterialTheme.typography.titleMedium, color = ProLinkNavy)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = invoiceDate,
                    onValueChange = { invoiceDate = it },
                    label = { Text("Invoice date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, ProLinkSoftBorder, RoundedCornerShape(10.dp))
                    .clickable { currencyDialog = true }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Currency: $currency", style = MaterialTheme.typography.bodyMedium, color = ProLinkNavy)
                Text("Change", style = MaterialTheme.typography.labelMedium, color = ProLinkActionBlue)
            }
            OutlinedTextField(value = fromName, onValueChange = { fromName = it }, label = { Text("From (business/name)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = fromContact, onValueChange = { fromContact = it }, label = { Text("From contact") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = billToName, onValueChange = { billToName = it }, label = { Text("Bill To") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = billToAddress, onValueChange = { billToAddress = it }, label = { Text("Job / billing address") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            Text("Line items", style = MaterialTheme.typography.titleSmall, color = ProLinkNavy)
            lineItems.forEachIndexed { idx, row ->
                Surface(color = ProLinkSoftSurface, shape = RoundedCornerShape(10.dp)) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = row.description,
                                onValueChange = { v -> lineItems[idx] = row.copy(description = v) },
                                label = { Text("Description") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            if (lineItems.size > 1) {
                                IconButton(onClick = { lineItems.removeAt(idx) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove item", tint = ProLinkDangerRed)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = row.quantity,
                                onValueChange = { v -> lineItems[idx] = row.copy(quantity = v) },
                                label = { Text("Qty") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = row.unit,
                                onValueChange = { v -> lineItems[idx] = row.copy(unit = v) },
                                label = { Text("Unit") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = row.unitPrice,
                                onValueChange = { v -> lineItems[idx] = row.copy(unitPrice = v) },
                                label = { Text("Unit price") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { lineItems.add(DraftLineItem()) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add line item")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = discountStr,
                    onValueChange = { discountStr = it },
                    label = { Text("Discount ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = taxStr,
                    onValueChange = { taxStr = it },
                    label = { Text("Tax (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes & payment terms (optional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Total: $currency ${"%.2f".format(grandTotal)} (Subtotal ${"%.2f".format(subtotal)})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ProLinkNavy
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).height(46.dp)) { Text("Cancel") }
                Button(
                    onClick = {
                        if (computedItems.isNotEmpty()) {
                            onSubmit(invoiceDate, dueDate, currency, fromName, fromAddress, fromContact, billToName, billToAddress, computedItems, discount, taxPct, notes)
                        }
                    },
                    enabled = computedItems.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = ProLinkNavy),
                    modifier = Modifier.weight(1.4f).height(46.dp).testTag("send_invoice_button")
                ) {
                    Text("Send invoice")
                }
            }
        }
    }

    if (currencyDialog) {
        AlertDialog(
            onDismissRequest = { currencyDialog = false },
            title = { Text("Select currency") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(CountriesCatalog.SUPPORTED_CURRENCIES) { (code, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currency = code
                                    currencyDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = ProLinkNavy)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { currencyDialog = false }) { Text("Close") } }
        )
    }
}

private fun formatByteSize(bytes: Long): String {
    if (bytes <= 0L) return "Unknown size"
    return when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${bytes / 1024} KB"
        else -> "${"%.1f".format(bytes / (1024.0 * 1024.0))} MB"
    }
}
