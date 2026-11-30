package com.wifind.app.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.repository.SpotSummary
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindGradients
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.Freshness
import com.wifind.app.R
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.stringResource
import java.util.Locale

fun ratingLabel(value: Double): String = String.format(Locale.US, "%.1f/5", value)

fun ratingColor(value: Double) = when {
    value >= 4.0 -> WiFindPalette.ratingGood
    value >= 3.0 -> WiFindPalette.ratingFair
    else -> WiFindPalette.ratingPoor
}

fun spotSubtitle(summary: SpotSummary, purpose: Purpose? = null): String {
    val best = if (purpose != null && summary.avgByPurpose.containsKey(purpose)) purpose else summary.bestPurpose
    val age = summary.lastTestedEpochMs.takeIf { it > 0 }?.let { Freshness.label(it) }
    return when {
        best == null -> "No ratings yet"
        age == null -> "Best for ${best.label}"
        else -> "Best for ${best.label} · $age"
    }
}

@Composable
fun spotIcon(name: String): Painter {
    val n = name.lowercase()
    return when {
        "library" in n || "libr" in n -> AppIcons.spotLibrary()
        "lab" in n || "computer" in n || "cics" in n -> AppIcons.spotLab()
        "lounge" in n || "canteen" in n || "cafe" in n || "bench" in n -> AppIcons.spotLounge()
        else -> AppIcons.spotBuilding()
    }
}

fun Modifier.wiCard(
    color: androidx.compose.ui.graphics.Color = WiFindPalette.card,
    shape: Shape = RoundedCornerShape(WiFindDimens.cardRadius),
    elevation: Dp = 3.dp,
): Modifier = this
    .shadow(elevation, shape, clip = false)
    .clip(shape)
    .background(color)
    .border(BorderStroke(WiFindDimens.hairline, WiFindPalette.cardBorder), shape)

@Composable
fun SpotCard(
    summary: SpotSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    purpose: Purpose? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .wiCard()
            .clickable(onClick = onClick)
            .heightIn(min = 70.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = spotIcon(summary.spot.name),
            contentDescription = null,
            tint = WiFindPalette.ink,
            modifier = Modifier.size(30.dp),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = summary.spot.name,
                style = WiFindType.cardTitle,
                color = WiFindPalette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = spotSubtitle(summary, purpose),
                style = WiFindType.cardSubtitle,
                color = WiFindPalette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        RatingText(summary.ratingFor(purpose))
    }
}

@Composable
fun RatingText(value: Double?, modifier: Modifier = Modifier) {
    if (value == null) {
        Text("No ratings yet", style = WiFindType.cardSubtitle, color = WiFindPalette.ink, modifier = modifier)
    } else {
        Text(ratingLabel(value), style = WiFindType.rating, color = ratingColor(value), modifier = modifier)
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
) {
    val shape = RoundedCornerShape(WiFindDimens.buttonRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .shadow(3.dp, shape, clip = false)
            .clip(shape)
            .background(WiFindGradients.navyVertical)
            .clickable(enabled = !loading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = WiFindPalette.onNavy,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp),
            )
        } else {
            Text(text, style = WiFindType.buttonLabel, color = WiFindPalette.onNavy)
        }
    }
}

@Composable
fun BackCircle(onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 30.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(WiFindPalette.ink)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = WiFindPalette.onNavy,
            modifier = Modifier.size(size * 0.6f),
        )
    }
}

@Composable
fun BackTitleRow(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiFindDimens.screenHPadding, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackCircle(onClick = onBack)
        Spacer(Modifier.width(24.dp))
        Text(title, style = WiFindType.screenTitle, color = WiFindPalette.ink)
    }
}

@Composable
fun ScreenTitle(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, style = WiFindType.screenTitle, color = WiFindPalette.ink)
        Text(subtitle, style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
    }
}

@Composable
fun WiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: Painter? = null,
    onDone: () -> Unit = {},
    textStyle: TextStyle = TextStyle(fontSize = 15.sp, color = WiFindPalette.ink),
) {
    val shape = RoundedCornerShape(WiFindDimens.buttonRadius)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = textStyle.copy(fontFamily = WiFindType.cardSubtitle.fontFamily),
        cursorBrush = SolidColor(WiFindPalette.navy),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .wiCard(shape = shape, elevation = 2.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    Icon(leadingIcon, null, tint = WiFindPalette.ink, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = textStyle.copy(color = WiFindPalette.cardBorder), maxLines = 1)
                    }
                    inner()
                }
            }
        },
    )
}

@Composable
fun SuggestionList(
    names: List<Pair<String, String>>,
    onPick: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (names.isEmpty()) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .wiCard(color = WiFindPalette.surface, elevation = 6.dp),
    ) {
        names.forEach { (id, name) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPick(id) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.pin(), null, tint = WiFindPalette.ink, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(name, style = WiFindType.cardSubtitle.copy(fontSize = 13.sp), color = WiFindPalette.ink)
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
        Text(
            value,
            style = WiFindType.cardSubtitle.copy(fontWeight = FontWeight.Bold),
            color = WiFindPalette.ink,
        )
    }
}

@Composable
fun NoticeCard(title: String, body: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .wiCard(color = WiFindPalette.connectionCard)
            .padding(16.dp),
    ) {
        Text(title, style = WiFindType.cardTitle, color = WiFindPalette.ink)
        Spacer(Modifier.height(4.dp))
        Text(body, style = WiFindType.cardSubtitle, color = WiFindPalette.ink)
    }
}

@Composable
fun HistoryItem(
    report: ConnectivityReport,
    spotName: String,
    onEdit: (Purpose) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val carrier = report.carrier
    val networkGen = report.networkGen
    val age = Freshness.label(report.createdEpochMs)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .wiCard()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header: spot name + carrier + age
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(spotName, style = WiFindType.cardTitle, color = WiFindPalette.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Column(horizontalAlignment = Alignment.End) {
                Text(age, style = WiFindType.caption, color = WiFindPalette.ink.copy(alpha = 0.6f))
                if (carrier != Carrier.UNKNOWN) {
                    Text(carrier.label, style = WiFindType.caption.copy(fontWeight = FontWeight.Medium), color = WiFindPalette.navy)
                }
                if (networkGen.label.isNotBlank()) {
                    Text(networkGen.label, style = WiFindType.caption, color = WiFindPalette.ink.copy(alpha = 0.7f))
                }
            }
        }

        // Purpose ratings as star rows
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Purpose.entries.forEach { purpose ->
                val stars = report.rating(purpose)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(purpose.label, style = WiFindType.body1, color = WiFindPalette.ink, modifier = Modifier.width(120.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (i in 1..5) {
                            val filled = i <= stars
                            Icon(
                                if (filled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (filled) "Star $i filled" else "Star $i empty",
                                tint = if (filled) ratingColor(stars.toDouble()) else WiFindPalette.ink.copy(alpha = 0.3f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    // Edit button
                    androidx.compose.material3.IconButton(onClick = { onEdit(purpose) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${purpose.label} rating", tint = WiFindPalette.navy, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Bottom action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            androidx.compose.material3.TextButton(onClick = onDelete) {
                Text(stringResource(R.string.history_delete), style = WiFindType.buttonLabel, color = WiFindPalette.errorRed)
            }
        }
    }
}