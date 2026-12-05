package ru.plumsoftware.finance.presentation.community

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import org.koin.core.context.GlobalContext
import ru.plumsoftware.finance.R
import ru.plumsoftware.finance.ads.AppOpenAdManager

internal enum class CommunityChannel(
    val label: Int,
    val description: Int,
    val icon: Int,
    val url: String,
    val packages: List<String>,
) {
    TELEGRAM(
        R.string.community_telegram, R.string.community_open_telegram,
        R.drawable.ic_community_telegram, "https://t.me/finance_investo",
        listOf("org.telegram.messenger", "org.telegram.messenger.web", "org.thunderdog.challegram"),
    ),
    MAX(
        R.string.community_max, R.string.community_open_max,
        R.drawable.ic_community_max, "https://max.ru/channel_finance_investments",
        listOf("ru.oneme.app"),
    ),
}

internal fun openCommunityChannel(context: Context, channel: CommunityChannel): Boolean {
    val uri = Uri.parse(channel.url)
    // Telegram clients may expose the tg scheme even when their HTTPS filters are disabled.
    val nativeUri = if (channel == CommunityChannel.TELEGRAM) Uri.parse("tg://resolve?domain=finance_investo") else uri
    // An explicit package makes the installed messenger the first choice, even if Android
    // has not granted it default handling of HTTPS links. No package visibility query is needed.
    val candidates = channel.packages.flatMap { pkg ->
        listOf(nativeUri, uri).distinct().map { it to pkg }
    } + listOf(uri to null)
    for ((targetUri, packageName) in candidates) {
        val target = Intent(Intent.ACTION_VIEW, targetUri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            if (packageName != null) setPackage(packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(target)
            CommunitySession.markChannelOpened()
            runCatching { GlobalContext.get().get<AppOpenAdManager>().suppressNextForeground() }
            return true
        } catch (_: ActivityNotFoundException) {
            // Try the next installed client, then the ordinary HTTPS handler.
        } catch (_: SecurityException) {
            // Some devices restrict explicit package intents; keep the HTTPS fallback.
        }
    }
    Toast.makeText(context, R.string.community_link_error, Toast.LENGTH_SHORT).show()
    return false
}
