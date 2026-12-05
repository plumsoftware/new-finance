package ru.plumsoftware.finance.presentation.community

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class CommunityPresentation(
    val entries: Int = 0,
    val pending: Boolean = false,
    val optedOut: Boolean = false,
) {
    val showHomeCard: Boolean
        get() = !optedOut && !pending && entries > 0 && entries % 2 == 0 && entries % 3 != 0

    fun nextEntry(): CommunityPresentation {
        // Six is a complete cycle of the three-entry prompt and two-entry home card.
        val next = entries % 6 + 1
        return copy(entries = next, pending = !optedOut && (pending || next % 3 == 0))
    }

    fun afterOnboarding() = copy(entries = 0, pending = !optedOut)
    fun dismissed(never: Boolean) = copy(pending = false, optedOut = optedOut || never)
}

/** Process-level entry counter: rotation, navigation and brief system interruptions do not count. */
internal object CommunitySession : DefaultLifecycleObserver {
    private const val MIN_BACKGROUND_MS = 3_000L
    private lateinit var preferences: SharedPreferences
    private val mutableState = MutableStateFlow(CommunityPresentation())
    val state = mutableState.asStateFlow()
    private var registered = false
    private var backgroundedAt: Long? = null
    private var externalLaunchAt: Long? = null
    private var returningFromChannel = false

    fun register(application: Application) {
        if (registered) return
        registered = true
        preferences = application.getSharedPreferences("community_presentation", Context.MODE_PRIVATE)
        val optedOut = preferences.getBoolean("opted_out", false)
        mutableState.value = CommunityPresentation(
            entries = preferences.getInt("entries", 0).coerceIn(0, 6),
            pending = !optedOut && preferences.getBoolean("pending", false),
            optedOut = optedOut,
        )
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        val background = backgroundedAt
        backgroundedAt = null
        val skip = returningFromChannel
        returningFromChannel = false
        externalLaunchAt = null
        if (!skip && (background == null || SystemClock.elapsedRealtime() - background >= MIN_BACKGROUND_MS)) {
            save(mutableState.value.nextEntry())
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        val now = SystemClock.elapsedRealtime()
        backgroundedAt = now
        returningFromChannel = externalLaunchAt?.let { now - it <= 10_000L } == true
        externalLaunchAt = null
    }

    fun markChannelOpened() {
        externalLaunchAt = SystemClock.elapsedRealtime()
    }

    fun onboardingFinished() = save(mutableState.value.afterOnboarding())
    fun dismiss(never: Boolean) = save(mutableState.value.dismissed(never))

    private fun save(value: CommunityPresentation) {
        mutableState.value = value
        preferences.edit()
            .putInt("entries", value.entries)
            .putBoolean("pending", value.pending)
            .putBoolean("opted_out", value.optedOut)
            .apply()
    }
}
