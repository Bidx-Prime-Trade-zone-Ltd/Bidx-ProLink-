package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalogs.CountriesCatalog
import com.example.data.catalogs.CountryOption
import com.example.ui.theme.ProLinkAmber
import com.example.ui.theme.ProLinkAmberSoft
import com.example.ui.theme.ProLinkAmberText
import com.example.ui.theme.ProLinkDangerBg
import com.example.ui.theme.ProLinkDangerRed
import com.example.ui.theme.ProLinkInputBorder
import com.example.ui.theme.ProLinkLightBluePill
import com.example.ui.theme.ProLinkMutedText
import com.example.ui.theme.ProLinkNavy
import com.example.ui.theme.ProLinkSoftSurface
import com.example.ui.theme.ProLinkSuccessBg
import com.example.ui.theme.ProLinkSuccessGreen
import com.example.ui.theme.ProLinkWhite

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.bidx_prolink_badge),
            contentDescription = "Bidx ProLink logo",
            modifier = Modifier.size(if (compact) 38.dp else 46.dp),
            contentScale = ContentScale.Fit
        )
        Column {
            Text(
                text = buildAnnotatedString {
                    append("Bidx ")
                    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = ProLinkNavy)) {
                        append("ProLink")
                    }
                },
                style = MaterialTheme.typography.titleLarge,
                color = ProLinkNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "SKILLED PEOPLE. QUALITY WORK.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 1.1.sp),
                color = ProLinkMutedText,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProfessionalAvatar(
    name: String,
    portraitUri: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val initials = remember(name) {
        name.trim().split(Regex("\\s+")).take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("").ifBlank { "P" }
    }
    if (portraitUri.isNotBlank()) {
        AsyncImage(
            model = Uri.parse(portraitUri),
            contentDescription = "$name portrait",
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(if (size >= 64.dp) 18.dp else 13.dp))
                .background(ProLinkSoftSurface),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(if (size >= 64.dp) 18.dp else 13.dp))
                .background(ProLinkSoftSurface),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = if (size >= 64.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = ProLinkNavy
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    tone: String = "neutral", // "approved", "pending", "danger", "neutral"
    showCheckIcon: Boolean = false
) {
    val (bg, fg) = when (tone) {
        "approved" -> ProLinkSuccessBg to ProLinkSuccessGreen
        "pending" -> ProLinkAmberSoft to ProLinkAmberText
        "danger" -> ProLinkDangerBg to ProLinkDangerRed
        else -> ProLinkLightBluePill to ProLinkNavy
    }
    Surface(
        color = bg,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showCheckIcon) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PasswordOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(
                onClick = onToggleVisibility,
                modifier = Modifier.testTag("${testTag}_toggle")
            ) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password"
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ProLinkNavy,
            unfocusedBorderColor = ProLinkInputBorder,
            focusedContainerColor = ProLinkWhite,
            unfocusedContainerColor = ProLinkWhite
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth().testTag(testTag)
    )
}

@Composable
fun CountryPickerField(
    selectedCode: String,
    onSelect: (CountryOption) -> Unit,
    label: String = "Home country *",
    helperText: String? = null,
    testTag: String = "country_picker",
    modifier: Modifier = Modifier
) {
    var openDialog by remember { mutableStateOf(false) }
    val selected = CountriesCatalog.BY_CODE[selectedCode]

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ProLinkNavy
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, ProLinkInputBorder, RoundedCornerShape(10.dp))
                .background(ProLinkWhite)
                .clickable { openDialog = true }
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selected?.name ?: "Select your country",
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected != null) ProLinkNavy else ProLinkMutedText
            )
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = "Choose country",
                tint = ProLinkMutedText
            )
        }
        if (!helperText.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = ProLinkMutedText
            )
        }
    }

    if (openDialog) {
        var search by remember { mutableStateOf("") }
        val filtered = remember(search) {
            val q = search.trim().lowercase()
            if (q.isEmpty()) CountriesCatalog.INITIAL_COUNTRIES
            else CountriesCatalog.INITIAL_COUNTRIES.filter {
                it.name.lowercase().contains(q) || it.code.lowercase().contains(q) || it.iso3.lowercase().contains(q)
            }
        }
        AlertDialog(
            onDismissRequest = { openDialog = false },
            title = { Text("Select your home country", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search countries...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(filtered, key = { it.code }) { country ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelect(country)
                                        openDialog = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(country.name, style = MaterialTheme.typography.bodyMedium, color = ProLinkNavy)
                                Text(country.code, style = MaterialTheme.typography.labelSmall, color = ProLinkMutedText)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { openDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun FeedbackBanner(
    message: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    if (message.isBlank()) return
    Surface(
        color = if (isError) ProLinkDangerBg else ProLinkSoftSurface,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, if (isError) Color(0xFFFFD7D2) else ProLinkLightBluePill, RoundedCornerShape(10.dp))
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) ProLinkDangerRed else ProLinkNavy,
            modifier = Modifier.padding(12.dp)
        )
    }
}
