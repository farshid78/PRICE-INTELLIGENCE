package com.farshid78.priceintelligence.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap

@Composable
expect fun RemoteImage(url: String, contentDescription: String?, modifier: Modifier = Modifier)