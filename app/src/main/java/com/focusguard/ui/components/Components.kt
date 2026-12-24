package com.focusguard.ui.components

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.focusguard.R
import com.focusguard.ui.FocusColors

private val shape = RoundedCornerShape(14.dp)

@Composable fun FocusPrimaryButton(text: String, onClick: () -> Unit) =
    Box(Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(shape).background(FocusColors.PrimaryGradient)
        .clickable(onClick = onClick), Alignment.Center) { Text(text, style = MaterialTheme.typography.labelLarge) }

@Composable fun FocusOutlinedButton(text: String, icon: Int? = null, onClick: () -> Unit) =
    OutlinedButton(onClick, Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = shape,
        border = BorderStroke(1.dp, FocusColors.Cyan)) {
        if (icon != null) Icon(painterResource(icon), null, Modifier.padding(end = 8.dp))
        Text(text)
    }

@Composable fun FocusToggle(checked: Boolean, onChange: (Boolean) -> Unit) =
    Switch(checked, onChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White,
        checkedTrackColor = FocusColors.Cyan, uncheckedThumbColor = FocusColors.TextSecondary,
        uncheckedTrackColor = FocusColors.TimerTrack))

@Composable fun FocusDurationChip(label: String, selected: Boolean, onClick: () -> Unit) =
    FilterChip(selected, onClick, { Text(label) }, shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = FocusColors.Cyan,
            selectedLabelColor = Color.White, labelColor = FocusColors.TextSecondary))

@Composable fun FocusProgressBar(fraction: Float) =
    LinearProgressIndicator({ fraction.coerceIn(0f, 1f) }, Modifier.fillMaxWidth().padding(top = 8.dp),
        color = FocusColors.Cyan, trackColor = FocusColors.TimerTrack)

@Composable fun FocusScreenHeader(title: String, onBack: (() -> Unit)? = null) =
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) TextButton(onBack, Modifier.semantics { contentDescription = "Back" }) { Text("←", style = MaterialTheme.typography.titleLarge) }
        Text(title, style = MaterialTheme.typography.titleLarge)
    }

@Composable fun FocusTextField(value: String, onChange: (String) -> Unit, hint: String) =
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), placeholder = { Text(hint) }, singleLine = true,
        shape = shape, colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = FocusColors.Input,
            unfocusedContainerColor = FocusColors.Input, unfocusedBorderColor = FocusColors.Border))

@Composable fun FocusSettingsRow(title: String, subtitle: String = "", color: Color = FocusColors.TextPrimary,
    onClick: (() -> Unit)? = null, trailing: @Composable () -> Unit = { Text("›") }) =
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).background(FocusColors.Card, shape)
        .border(1.dp, FocusColors.Border, shape).clickable(enabled = onClick != null) { onClick?.invoke() }
        .padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        rowIcon(title)?.let {
            Icon(painterResource(it), null, Modifier.padding(end = 12.dp),
                tint = if (color == FocusColors.Danger) color else FocusColors.Cyan)
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = color)
            if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = FocusColors.TextSecondary, maxLines = 1)
        }
        trailing()
    }

@Composable fun FocusAppItem(name: String, icon: ImageBitmap, checked: Boolean, onChange: (Boolean) -> Unit) =
    Row(Modifier.fillMaxWidth().background(FocusColors.Card, shape).border(1.dp, FocusColors.Border, shape)
        .padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(icon, null, Modifier.size(32.dp))
        Text(name, Modifier.weight(1f).padding(horizontal = 12.dp))
        FocusToggle(checked, onChange)
    }

@Composable fun FocusBottomNavigation(route: String?, onSelect: (String) -> Unit) =
    NavigationBar(containerColor = FocusColors.Secondary) {
        listOf("home" to R.drawable.ic_home, "routine" to R.drawable.ic_routine,
            "apps" to R.drawable.ic_apps, "stats" to R.drawable.ic_stats).forEach { (name, icon) ->
            NavigationBarItem(route == name, { onSelect(name) }, { Icon(painterResource(icon), null) },
                label = { Text(name.replaceFirstChar { it.uppercase() }) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = FocusColors.Cyan,
                    selectedTextColor = FocusColors.TextPrimary, indicatorColor = FocusColors.Input))
        }
    }

@Composable fun FocusTaskItem(name: String, detail: String, done: Boolean, enabled: Boolean,
    onDone: (Boolean) -> Unit, onClick: () -> Unit) =
    Row(Modifier.fillMaxWidth().background(FocusColors.Card, shape).border(1.dp, FocusColors.Border, shape)
        .clickable(onClick = onClick).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(done, onDone, enabled = enabled, colors = CheckboxDefaults.colors(
            checkedColor = FocusColors.Cyan, checkmarkColor = Color.White, uncheckedColor = FocusColors.TextSecondary))
        Column(Modifier.weight(1f)) {
            Text(name)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = FocusColors.TextSecondary)
        }
        Text("›", color = FocusColors.TextSecondary)
    }

fun rowIcon(title: String): Int? = when (title) {
    "Daily Focus Goal", "Daily Goal", "Focus Score" -> R.drawable.ic_goal
    "Default Timer", "Total Focus", "Screen time today" -> R.drawable.ic_clock
    "Notifications", "Task reminders" -> R.drawable.ic_bell
    "Custom Block Message" -> R.drawable.ic_message
    "Export Data (JSON)", "Import Data (JSON)" -> R.drawable.ic_download
    "Delete All Data" -> R.drawable.ic_trash
    "About" -> R.drawable.ic_info
    "Completed Tasks", "Sessions completed" -> R.drawable.ic_routine
    "Streak" -> R.drawable.ic_stats
    "Blocked Attempts" -> R.drawable.ic_apps
    else -> null
}
