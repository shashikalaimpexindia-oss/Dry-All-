package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Displays the official attached Dry All® brand logo directly from bundled PNG resources.
 * Set [showTagline] = true for the full lockup ("Full Range of HVAC&R Line Products"),
 * or false for the crisp standalone Dry All® wordmark + wave-globe emblem.
 * Set [onDarkSurface] = true to frame the logo inside a clean white pill badge.
 */
@Composable
fun DryAllLogo(
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
    showTagline: Boolean = true,
    onDarkSurface: Boolean = false
) {
    val resId = if (showTagline) R.drawable.logo_dry_all_full else R.drawable.logo_dry_all_mark
    val desc = stringResource(R.string.brand_name)

    if (onDarkSurface) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = desc,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(height)
                )
            }
        }
    } else {
        Image(
            painter = painterResource(id = resId),
            contentDescription = desc,
            contentScale = ContentScale.Fit,
            modifier = modifier.height(height)
        )
    }
}
