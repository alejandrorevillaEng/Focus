package com.ucam.focus.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ucam.focus.ui.theme.TextoPrincipal

/**
 * Superficie mate Midnight & Lavender. Sin bordes estridentes ni sombras exageradas,
 * utilizando contraste tonal y jerarquía de superficies.
 */
@Composable
fun Cristal(
    modifier: Modifier = Modifier,
    forma: Shape = RoundedCornerShape(22.dp),
    oscuro: Boolean = false,
    onClick: (() -> Unit)? = null,
    contenido: @Composable BoxScope.() -> Unit,
) {
    val fondo = if (oscuro) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier
            .animateContentSize()
            .clip(forma)
            .background(fondo)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
    ) {
        CompositionLocalProvider(LocalContentColor provides TextoPrincipal) {
            contenido()
        }
    }
}
