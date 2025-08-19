package mfa.ai.trend_hairstyles.ui.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb


fun Color.toRgbHexString(): String {
    return String.format("#%06X", 0xFFFFFF and this.toArgb())
}