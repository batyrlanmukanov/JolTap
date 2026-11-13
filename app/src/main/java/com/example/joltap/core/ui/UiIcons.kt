package com.example.joltap.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.joltap.R
import com.example.joltap.core.ui.*
import com.example.joltap.core.i18n.*
import com.example.joltap.data.demo.demoCities

@Composable
fun PasswordEye(visible: Boolean) {
    val strings = LocalUiStrings.current
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(22.dp).semantics {
        contentDescription = if (visible) strings[R.string.hide_password] else strings[R.string.show_password]
    }) {
        drawOval(color, Offset(0f, size.height * .2f),
            Size(size.width, size.height * .6f), style = Stroke(1.5.dp.toPx()))
        drawCircle(color, size.width * .14f)
        if (visible) drawLine(color, Offset(0f, size.height), Offset(size.width, 0f), 1.5.dp.toPx())
    }
}
