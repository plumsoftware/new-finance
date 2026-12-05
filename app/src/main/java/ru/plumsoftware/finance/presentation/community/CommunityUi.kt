package ru.plumsoftware.finance.presentation.community

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import android.content.res.Configuration
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ru.plumsoftware.finance.R
import ru.plumsoftware.finance.ui.ds.CardDivider
import ru.plumsoftware.finance.ui.ds.FCard
import ru.plumsoftware.finance.ui.theme.FinanceTheme
import ru.plumsoftware.finance.ui.theme.FinanceType

@Composable
internal fun CommunityDialog(onDismiss: (Boolean) -> Unit) {
    val context = LocalContext.current
    CommunityDialogContent(
        onDismiss = onDismiss,
        onOpen = { openCommunityChannel(context, it) },
    )
}

@Composable
private fun CommunityDialogContent(
    onDismiss: (Boolean) -> Unit,
    onOpen: (CommunityChannel) -> Boolean,
) {
    var never by rememberSaveable { mutableStateOf(false) }
    Dialog(
        onDismissRequest = { onDismiss(never) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CommunityPanel(never, { never = it }, { onDismiss(never) }, { channel ->
            if (onOpen(channel) && never) onDismiss(true)
        })
    }
}

@Composable
private fun CommunityPanel(
    never: Boolean,
    onNeverChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onOpen: (CommunityChannel) -> Unit,
) {
    val c = FinanceTheme.colors
        // Width is capped on tablets; scrolling keeps all actions accessible in landscape
        // and with enlarged system fonts. No fixed dialog height or single-line text.
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(c.surface)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CommunityHero()
            Text(stringResource(R.string.community_description), style = FinanceType.body, color = c.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp))
            CommunityChannel.entries.forEach { channel ->
                ChannelRow(channel) {
                    onOpen(channel)
                }
            }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .toggleable(value = never, role = Role.Checkbox, onValueChange = onNeverChange)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Checkbox(
                    checked = never,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = c.primary, uncheckedColor = c.textSecondary),
                )
                Text(stringResource(R.string.community_never), style = FinanceType.bodySmall,
                    color = c.textSecondary, modifier = Modifier.weight(1f))
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.community_later), style = FinanceType.title, color = c.primaryTonalText)
            }
        }
}

@Composable
private fun CommunityHero() {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF0B1E3F), Color(0xFF254D87))))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            CommunityChannel.entries.forEach { channel ->
                Box(
                    Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.13f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(painterResource(channel.icon), contentDescription = null, modifier = Modifier.size(40.dp))
                }
            }
        }
        Text(stringResource(R.string.community_eyebrow), style = FinanceType.label, color = Color(0xFFA9C4F5))
        Text(stringResource(R.string.community_title), style = FinanceType.headline, color = Color.White)
    }
}

@Composable
private fun ChannelRow(
    channel: CommunityChannel,
    framed: Boolean = true,
    onClick: () -> Unit,
) {
    val c = FinanceTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .clip(shape)
            .then(if (framed) Modifier.background(c.bg).border(1.dp, c.divider, shape) else Modifier)
            .clickable(role = Role.Button, onClickLabel = stringResource(channel.description), onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(painterResource(channel.icon), contentDescription = null, modifier = Modifier.size(40.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(channel.label), style = FinanceType.title, color = c.textPrimary)
            Text(stringResource(channel.description), style = FinanceType.caption, color = c.textSecondary)
        }
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(c.primaryTonalBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null,
                tint = c.primaryTonalText, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
internal fun CommunityHomeCard() {
    val context = LocalContext.current
    val c = FinanceTheme.colors
    FCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.community_eyebrow), style = FinanceType.label, color = c.primaryTonalText)
            Text(stringResource(R.string.community_title), style = FinanceType.titleLarge, color = c.textPrimary)
            Text(stringResource(R.string.community_home_description), style = FinanceType.bodySmall, color = c.textSecondary)
            // Two stacked rows, not two narrow horizontal columns: works on compact screens.
            CommunityChannel.entries.forEach { channel ->
                ChannelRow(channel) { openCommunityChannel(context, channel) }
            }
        }
    }
}

@Composable
internal fun CommunitySettingsRows() {
    val context = LocalContext.current
    CommunityChannel.entries.forEachIndexed { index, channel ->
        if (index != 0) CardDivider()
        ChannelRow(channel, framed = false) { openCommunityChannel(context, channel) }
    }
}

@Preview(name = "Community — light", widthDp = 390, heightDp = 844, locale = "ru", showBackground = true)
@Preview(name = "Community — dark", widthDp = 390, heightDp = 844, locale = "ru", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Community — compact", widthDp = 320, heightDp = 568, fontScale = 1.3f, locale = "ru", showBackground = true)
@Preview(name = "Community — landscape / large text", widthDp = 640, heightDp = 360, fontScale = 1.5f, locale = "ru", showBackground = true)
@Composable
private fun CommunityPanelPreview() {
    FinanceTheme {
        Box(Modifier.fillMaxSize().background(FinanceTheme.colors.bg), contentAlignment = Alignment.Center) {
            CommunityPanel(false, {}, {}, {})
        }
    }
}
