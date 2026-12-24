package io.github.prateekthakur272.tagyard.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/**
 * A button that is its own progress bar: it fills as [progress] grows, or sweeps while the length
 * is unknown. [icon] hints at what tapping does, when [onClick] is given.
 */
@Composable
fun ProgressButton(
    label: String,
    progress: Float?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    @DrawableRes icon: Int? = null,
    iconDescription: String? = null,
) {
    val fill = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
    val filled by animateFloatAsState(progress ?: 0f, label = "progress")
    val sweep by rememberInfiniteTransition(label = "sweep").animateFloat(
        initialValue = -0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "sweep",
    )
    val semantics = if (progress == null) Modifier.progressSemantics() else Modifier.progressSemantics(progress)
    Surface(
        modifier.defaultMinSize(minWidth = 84.dp, minHeight = 40.dp).then(semantics),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.primary,
    ) {
        Row(
            Modifier
                .drawBehind {
                    if (progress == null) {
                        drawRect(fill, Offset(size.width * sweep, 0f), Size(size.width * 0.4f, size.height))
                    } else {
                        drawRect(fill, size = Size(size.width * filled, size.height))
                    }
                }
                .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
                .defaultMinSize(minWidth = 84.dp, minHeight = 40.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            if (icon != null) Icon(painterResource(icon), iconDescription, Modifier.size(18.dp))
        }
    }
}
