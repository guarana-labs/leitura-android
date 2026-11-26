package br.guaranalabs.leitura_android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/*
 * Rounder than Material's defaults, app-wide. Each component picks its size from here:
 * extraSmall → text fields, menus, snackbars · small → chips · medium → cards ·
 * large → large surfaces · extraLarge → bottom sheets and dialogs.
 */
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
