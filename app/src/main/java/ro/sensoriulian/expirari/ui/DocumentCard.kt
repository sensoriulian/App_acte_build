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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.ui.theme.AppColors
import kotlin.math.roundToInt

@Composable
fun DocumentCard(doc: DocumentEntity, onClick: () -> Unit, onRenew: () -> Unit) {
    val res = LocalContext.current.resources
    val locale = LocalConfiguration.current.locales[0]
    val urgency = urgencyOf(doc.daysLeft())
    val color = urgency.color
    val shape = RoundedCornerShape(22.dp)

    val inspection = LocalInspectionMode.current
    var target by remember { mutableFloatStateOf(if (inspection) doc.remainingFraction() else 0f) }
    LaunchedEffect(doc.expiryDateMillis, doc.issueDateMillis) { target = doc.remainingFraction() }
    val progress by animateFloatAsState(target, tween(900), label = "progress")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(18.dp, shape, ambientColor = color, spotColor = color)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(color.copy(alpha = 0.20f), AppColors.Surface.copy(alpha = 0.96f), color.copy(alpha = 0.06f))
                )
            )
            .background(AppColors.Surface.copy(alpha = 0.55f))
            .border(1.5.dp, color.copy(alpha = 0.85f), shape)
            .clickable(onClick = onClick)
    ) {
        // Ilustrație mare, ștearsă, în fundal
        Icon(
            docIcon(doc.templateKey, doc.category),
            contentDescription = null,
            tint = color.copy(alpha = 0.10f),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 10.dp, y = (-4).dp)
                .size(120.dp)
        )

        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.12f))
                        .border(1.5.dp, color.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        docIconOutlined(doc.templateKey, doc.category),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(
                    Modifier
                        .weight(1f)
                        .padding(top = 2.dp)
                ) {
                    Text(
                        doc.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sub = listOf(doc.subtitle, doc.owner).filter { it.isNotBlank() }.joinToString(" • ")
                    if (sub.isNotBlank()) {
                        Text(
                            sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.TextDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    StatusPill(urgency)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        remainingLabel(res, doc),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            ProgressWithPercent(progress, color)
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, AppColors.Cyan.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .background(AppColors.Cyan.copy(alpha = 0.10f))
                        .clickable(onClick = onRenew)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Autorenew, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.renewed),
                        color = AppColors.Cyan,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(Modifier.weight(1f))
                val label = stringResource(R.string.expires_label)
                val date = formatShortDate(doc.expiryDateMillis, locale)
                Text(
                    buildAnnotatedString {
                        append(label)
                        append(" ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) { append(date) }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextDim
                )
            }
        }
    }
}

@Composable
private fun ProgressWithPercent(progress: Float, color: Color) {
    val p = progress.coerceIn(0f, 1f)
    Column {
        Row(Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(p.coerceIn(0.06f, 0.94f)))
            Text(
                "${(p * 100).roundToInt()}%",
                color = color,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight((1f - p).coerceIn(0.06f, 0.94f)))
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(p)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.75f), color)))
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
            .border(1.dp, urgency.color.copy(alpha = 0.7f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp)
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
