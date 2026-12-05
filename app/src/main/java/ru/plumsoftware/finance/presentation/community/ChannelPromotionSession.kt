package ru.plumsoftware.finance.presentation.community

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner

/** Process-level foreground entries, independent of recomposition and navigation. */
object CommunityFrequency {
    fun next(previous: Int): Int = if (previous >= Int.MAX_VALUE - 1 || previous < 0) 1 else previous + 1
    fun prompt(entry: Int): Boolean = entry > 0 && entry % 3 == 0
    fun banner(entry: Int): Boolean = entry > 0 && entry % 3 != 1
    fun shouldCountEntry(first: Boolean, background: Long?, now: Long, externalClick: Long?): Boolean =
        first || (background != null && now - background >= 3_000L &&
            (externalClick == null || externalClick > background + 1_000L || background - externalClick > 5_000L))
}

object ChannelPromotionSession : DefaultLifecycleObserver {
    private const val PREFS = "community_promotion"
    private const val ENTRY = "entry_count"
    private const val HIDDEN = "hidden"
    private lateinit var preferences: SharedPreferences
    private var entry by mutableIntStateOf(0)
    private var hidden by mutableStateOf(false)
    private var backgroundedAt: Long? = null
    private var firstEntry = true
    private var externalClickAt: Long? = null

    var promptPending by mutableStateOf(false)
        private set

    val showBanner: Boolean get() = !hidden && CommunityFrequency.banner(entry)
    val optedOut: Boolean get() = hidden

    fun register(application: Application) {
        if (::preferences.isInitialized) return
        preferences = application.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        entry = preferences.getInt(ENTRY, 0)
        hidden = preferences.getBoolean(HIDDEN, false)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStop(owner: LifecycleOwner) {
        backgroundedAt = SystemClock.elapsedRealtime()
    }

    override fun onStart(owner: LifecycleOwner) {
        val now = SystemClock.elapsedRealtime()
        val background = backgroundedAt
        backgroundedAt = null
        val external = externalClickAt
        externalClickAt = null
        val count = CommunityFrequency.shouldCountEntry(firstEntry, background, now, external)
        firstEntry = false
        if (!count) return
        entry = CommunityFrequency.next(entry)
        preferences.edit().putInt(ENTRY, entry).apply()
        if (!hidden && CommunityFrequency.prompt(entry)) promptPending = true
    }

    fun onOnboardingCompleted() {
        if (!hidden) promptPending = true
    }

    fun updateOptOut(dontShowAgain: Boolean) {
        if (hidden == dontShowAgain) return
        hidden = dontShowAgain
        preferences.edit().putBoolean(HIDDEN, dontShowAgain).apply()
    }

    fun dismiss(dontShowAgain: Boolean) {
        updateOptOut(dontShowAgain)
        promptPending = false
    }

    fun onExternalChannelOpened() {
        externalClickAt = SystemClock.elapsedRealtime()
    }
}
