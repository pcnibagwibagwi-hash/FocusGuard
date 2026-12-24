package com.focusguard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.focusguard.ui.FocusColors

@Composable fun FocusCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(modifier.background(FocusColors.Card, shape).border(1.dp, FocusColors.Border, shape).padding(12.dp),
        content = content)
}

@Composable fun FocusStatCard(label: String, value: String, modifier: Modifier = Modifier) =
    FocusCard(modifier) {
        rowIcon(label)?.let {
            androidx.compose.material3.Icon(androidx.compose.ui.res.painterResource(it), null, tint = FocusColors.Cyan)
        }
        Text(label, style = MaterialTheme.typography.bodySmall, color = FocusColors.TextSecondary)
        Text(value, style = MaterialTheme.typography.labelLarge)
    }
