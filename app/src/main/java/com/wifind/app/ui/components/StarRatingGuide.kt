package com.wifind.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wifind.app.R
import com.wifind.app.data.model.Purpose
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType

/** The five descriptions (1 to 5 stars) for one task. */
private fun guideArray(purpose: Purpose): Int = when (purpose) {
    Purpose.STREAMING -> R.array.star_guide_streaming
    Purpose.ONLINE_CLASS -> R.array.star_guide_online_class
    Purpose.UPLOADING -> R.array.star_guide_uploading
    Purpose.DOWNLOADING -> R.array.star_guide_downloading
    Purpose.BROWSING -> R.array.star_guide_browsing
}

/** Line under the stars: a prompt before choosing, the meaning after. */
@Composable
fun StarHint(purpose: Purpose, stars: Int, error: Boolean, modifier: Modifier = Modifier) {
    if (stars !in 1..5) {
        Text(
            stringResource(R.string.star_guide_tap),
            style = WiFindType.caption,
            color = if (error) WiFindPalette.errorRed else WiFindPalette.ink.copy(alpha = 0.6f),
            modifier = modifier,
        )
        return
    }
    val label = stringArrayResource(R.array.star_labels)[stars - 1]
    val description = stringArrayResource(guideArray(purpose))[stars - 1]
    Text(
        stringResource(R.string.star_guide_line, stars, label, description),
        style = WiFindType.caption,
        color = WiFindPalette.ink,
        modifier = modifier
            .fillMaxWidth()
            .background(ratingColor(stars.toDouble()).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

/** Full guide: every task, 1 to 5 stars. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StarGuideSheet(onDismiss: () -> Unit) {
    val labels = stringArrayResource(R.array.star_labels)
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = WiFindPalette.surface) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WiFindDimens.screenHPadding, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.star_guide_title), style = WiFindType.sectionHeading, color = WiFindPalette.ink)
            Purpose.entries.forEach { purpose ->
                val descriptions = stringArrayResource(guideArray(purpose))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        purpose.label,
                        style = WiFindType.cardTitle.copy(fontWeight = FontWeight.Bold),
                        color = WiFindPalette.ink,
                    )
                    descriptions.forEachIndexed { i, description ->
                        Text(
                            stringResource(R.string.star_guide_line, i + 1, labels[i], description),
                            style = WiFindType.cardSubtitle,
                            color = WiFindPalette.ink,
                        )
                    }
                }
            }
        }
    }
}
