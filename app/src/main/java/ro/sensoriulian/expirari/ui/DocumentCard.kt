package ro.sensoriulian.expirari.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.ui.theme.AppColors
import ro.sensoriulian.expirari.util.Dates

@Composable
fun DocumentCard(doc: DocumentEntity, onClick: () -> Unit, onRenew: () -> Unit) {
    val res = LocalContext.current.resources
    val urgency = urgencyOf(doc.daysLeft())
    val color = urgency.color
    val shape = RoundedCornerShape(20.dp)

    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(doc.expiryDateMillis, doc.issueDateMillis) { target = doc.remainingFraction() }
    val progress by animateFloatAsState(target, tween(900), label = "progress")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, shape, ambientColor = color, spotColor = color)
            .clip(shape)
            .background(AppColors.Surface.copy(alpha = 0.94f))
            .border(1.2.dp, color.copy(alpha = 0.7f), shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(docIcon(doc.templateKey, doc.category), contentDescription = null, tint = color)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        doc.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (doc.subtitle.isNotBlank()) {
                        Text(
                            doc.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.TextDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                StatusPill(urgency)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(
                        remainingLabel(res, doc),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Text(
                        stringResource(R.string.expires_on, Dates.format(doc.expiryDateMillis)),
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.TextDim
                    )
                }
                FilledTonalButton(
                    onClick = onRenew,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = AppColors.Cyan.copy(alpha = 0.14f),
                        contentColor = AppColors.Cyan
                    )
                ) {
                    Icon(Icons.Filled.Autorenew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.renewed))
                }
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun StatusPill(urgency: Urgency) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(urgency.color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            stringResource(urgency.labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = urgency.color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier.padding(top = 8.dp, bottom = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        color = AppColors.Cyan,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun EmptyState(title: String, text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = AppColors.TextDim)
    }
}
