package ru.plumsoftware.finance.presentation.community

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import org.koin.compose.koinInject
import ru.plumsoftware.finance.R
import ru.plumsoftware.finance.ads.AppOpenAdManager
import ru.plumsoftware.finance.ui.ds.*
import ru.plumsoftware.finance.ui.theme.FinanceTheme
import ru.plumsoftware.finance.ui.theme.FinanceType

private enum class Channel(val title: String, val url: String, val icon: Int, val packages: List<String>) {
    TELEGRAM("Telegram", "https://t.me/finance_investo", R.drawable.ic_community_telegram,
        listOf("org.telegram.messenger", "org.telegram.messenger.web", "org.thunderdog.challegram")),
    MAX("MAX", "https://max.ru/channel_finance_investments", R.drawable.ic_community_max,
        listOf("ru.oneme.app")),
}

private fun openChannel(context: Context, channel: Channel, adManager: AppOpenAdManager) {
    fun launch(uri: String, targetPackage: String? = null): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                if (targetPackage != null) setPackage(targetPackage)
                if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    val opened = channel.packages.any { pkg ->
        (channel == Channel.TELEGRAM && launch("tg://resolve?domain=finance_investo", pkg)) ||
            launch(channel.url, pkg)
    } || launch(channel.url)
    if (opened) {
        ChannelPromotionSession.onExternalChannelOpened()
        adManager.suppressNextForeground()
    } else {
        Toast.makeText(context, R.string.community_link_error, Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun CommunityLinks(onChannelClick: (Channel) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Channel.entries.forEach { channel ->
            ChannelRow(channel, stringResource(R.string.community_subscribe), true) { onChannelClick(channel) }
        }
    }
}

@Composable
private fun ChannelRow(channel: Channel, subtitle: String, tonal: Boolean, onClick: () -> Unit) {
    val c = FinanceTheme.colors
    val largeText = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(if (tonal) 18.dp else 0.dp))
            .background(if (tonal) c.bg else c.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 60.dp).padding(horizontal = if (largeText) 8.dp else 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (largeText) 8.dp else 12.dp),
    ) {
        Icon(painterResource(channel.icon), null, tint = Color.Unspecified, modifier = Modifier.size(if (largeText) 32.dp else 40.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.title, style = FinanceType.titleBold, color = c.textPrimary)
            Text(subtitle, style = FinanceType.bodySmall, color = c.textSecondary)
        }
        if (!largeText) Icon(painterResource(R.drawable.ic_chevron_right), null, tint = c.primaryTonalText, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun CommunitySheet(onDismiss: (Boolean) -> Unit) {
    var dontShowAgain by rememberSaveable { mutableStateOf(ChannelPromotionSession.optedOut) }
    val context = LocalContext.current
    val adManager: AppOpenAdManager = koinInject()
    FBottomSheet(onDismiss = { onDismiss(dontShowAgain) }) {
        CommunityContent(
            dontShowAgain = dontShowAgain,
            onCheckedChange = {
                dontShowAgain = it
                ChannelPromotionSession.updateOptOut(it)
            },
            onLater = { onDismiss(dontShowAgain) },
            onChannelClick = {
                if (dontShowAgain) onDismiss(true)
                openChannel(context, it, adManager)
            },
        )
    }
}

@Composable
private fun CommunityContent(
    dontShowAgain: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onLater: () -> Unit,
    onChannelClick: (Channel) -> Unit,
) {
    val c = FinanceTheme.colors
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF0B1E3F), Color(0xFF16468B))))
                .padding(16.dp),
        ) {
            val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
            val showMascot = fontScale <= 1.3f
            val mascotSize = if (maxWidth < 300.dp) 60.dp else 88.dp
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.community_eyebrow), style = FinanceType.label, color = Color(0xFFAECFFF))
                    Text(stringResource(R.string.community_title), style = if (showMascot) FinanceType.headline else FinanceType.titleLarge, color = Color.White)
                }
                if (showMascot) KopiImage(Kopi.HAPPY, mascotSize)
            }
        }
        Text(stringResource(R.string.community_message), style = FinanceType.body, color = c.textSecondary,
            modifier = Modifier.padding(horizontal = 4.dp))
        CommunityLinks(onChannelClick)
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .toggleable(value = dontShowAgain, role = Role.Checkbox, onValueChange = onCheckedChange),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = dontShowAgain, onCheckedChange = null,
                modifier = Modifier.padding(start = 4.dp, end = 12.dp),
                colors = CheckboxDefaults.colors(checkedColor = c.primary, uncheckedColor = c.textSecondary))
            Text(stringResource(R.string.community_dont_show), style = FinanceType.bodySmall, color = c.textSecondary)
        }
        ButtonTonal(stringResource(R.string.community_later), onLater, Modifier.fillMaxWidth())
    }
}

@Composable
fun CommunityBanner() {
    val c = FinanceTheme.colors
    val context = LocalContext.current
    val adManager: AppOpenAdManager = koinInject()
    FCard {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            KopiImage(Kopi.HAPPY, 48.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(R.string.community_banner_title), style = FinanceType.titleBold, color = c.textPrimary)
                Text(stringResource(R.string.community_banner_message), style = FinanceType.bodySmall, color = c.textSecondary)
            }
        }
        VSpace(12.dp)
        CommunityLinks { openChannel(context, it, adManager) }
    }
}

@Composable
fun CommunitySettingsRows() {
    val context = LocalContext.current
    val adManager: AppOpenAdManager = koinInject()
    Channel.entries.forEachIndexed { index, channel ->
        if (index > 0) CardDivider()
        ChannelRow(channel, stringResource(R.string.community_open_channel), false) {
            openChannel(context, channel, adManager)
        }
    }
}

// Standalone previews without Koin or the Android intent side effects.
@Preview(name = "Light • compact", locale = "ru", widthDp = 320, heightDp = 680, showBackground = true)
@Preview(name = "Light • standard", locale = "ru", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "Large text", locale = "ru", widthDp = 320, heightDp = 640, fontScale = 1.5f, showBackground = true)
@Composable
private fun CommunityLightPreview() {
    FinanceTheme(darkTheme = false) {
        Box(Modifier.fillMaxSize().background(FinanceTheme.colors.surface)) {
            CommunityContent(false, {}, {}, {})
        }
    }
}

@Preview(name = "Dark", locale = "ru", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun CommunityDarkPreview() {
    FinanceTheme(darkTheme = true) {
        Box(Modifier.fillMaxSize().background(FinanceTheme.colors.surface)) {
            CommunityContent(true, {}, {}, {})
        }
    }
}
