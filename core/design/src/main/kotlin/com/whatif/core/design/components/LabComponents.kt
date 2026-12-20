package com.whatif.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.whatif.core.design.theme.WhatIfTheme
import com.whatif.core.model.ScenarioMode

/**
 * Minimalist geometric WHAT IF bifurcation emblem drawn cleanly on Compose Canvas.
 */
@Composable
fun BifurcationEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "WHAT IF Possibility Engine emblem" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = (w * 0.075f).coerceAtLeast(2.5f)
        val midY = h * 0.5f
        val splitX = w * 0.42f

        // Trunk line
        drawLine(
            color = primary,
            start = Offset(w * 0.12f, midY),
            end = Offset(splitX, midY),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )

        // Upper electric-blue arc
        val upperPath = Path().apply {
            moveTo(splitX, midY)
            cubicTo(w * 0.62f, midY, w * 0.62f, h * 0.22f, w * 0.88f, h * 0.22f)
        }
        drawPath(
            path = upperPath,
            color = primary,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )

        // Lower scientific-violet arc
        val lowerPath = Path().apply {
            moveTo(splitX, midY)
            cubicTo(w * 0.62f, midY, w * 0.62f, h * 0.78f, w * 0.88f, h * 0.78f)
        }
        drawPath(
            path = lowerPath,
            color = secondary,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )

        // Split junction node & terminal nodes
        drawCircle(color = tertiary, radius = strokePx * 1.15f, center = Offset(splitX, midY))
        drawCircle(color = primary, radius = strokePx * 0.9f, center = Offset(w * 0.88f, h * 0.22f))
        drawCircle(color = secondary, radius = strokePx * 0.9f, center = Offset(w * 0.88f, h * 0.78f))
    }
}

@Composable
fun LabSurfaceCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val labColors = WhatIfTheme.labColors
    val containerColor = when {
        selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        elevated -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val border = BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) MaterialTheme.colorScheme.primary else labColors.hairlineBorder,
    )

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            color = containerColor,
            border = border,
        ) {
            Column(
                modifier = Modifier.padding(WhatIfTheme.spacing.lg),
                content = content,
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            color = containerColor,
            border = border,
        ) {
            Column(
                modifier = Modifier.padding(WhatIfTheme.spacing.lg),
                content = content,
            )
        }
    }
}

@Composable
fun ModeBadge(
    mode: ScenarioMode,
    modifier: Modifier = Modifier,
) {
    val labColors = WhatIfTheme.labColors
    val isInfinite = mode == ScenarioMode.INFINITE_WORLDS
    val accent = if (isInfinite) labColors.infiniteWorldsAccent else labColors.personalAccent
    val container = if (isInfinite) labColors.infiniteWorldsContainer else labColors.personalContainer
    val label = if (isInfinite) "Infinite Worlds" else "Personal Possibilities"
    val icon = if (isInfinite) Icons.Rounded.Public else Icons.Rounded.Explore

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = container,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
        }
    }
}

@Composable
fun TelemetryChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = containerColor,
    ) {
        Text(
            text = text,
            style = WhatIfTheme.numericType.deltaBadge,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun EpistemicDisclaimerBanner(
    modifier: Modifier = Modifier,
    text: String = "Conditional exploration — outcomes reflect your encoded assumptions, never real-world predictions.",
) {
    val labColors = WhatIfTheme.labColors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, labColors.hairlineBorder),
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(labColors.statusWarning),
            )
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = labColors.statusWarning,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun LabStatePlaceholder(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(WhatIfTheme.spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, WhatIfTheme.labColors.hairlineBorder),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(16.dp)
                    .size(32.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (primaryActionLabel != null && onPrimaryAction != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onPrimaryAction) {
                Text(text = primaryActionLabel)
            }
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onSecondaryAction) {
                Text(text = secondaryActionLabel)
            }
        }
    }
}

@Composable
fun LabConfirmationDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        },
    )
}

