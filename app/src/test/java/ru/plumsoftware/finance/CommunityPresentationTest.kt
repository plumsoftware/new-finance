package ru.plumsoftware.finance

import org.junit.Assert.*
import org.junit.Test
import ru.plumsoftware.finance.presentation.community.CommunityPresentation

class CommunityPresentationTest {
    @Test fun promptEveryThirdEntryAndCardEverySecondEntry() {
        var state = CommunityPresentation()
        for (entry in 1..18) {
            state = state.nextEntry()
            assertEquals(entry % 3 == 0, state.pending)
            assertEquals(entry % 2 == 0 && entry % 3 != 0, state.showHomeCard)
            if (state.pending) {
                state = state.dismissed(false)
                assertFalse(state.showHomeCard)
            }
        }
    }

    @Test fun onboardingPromptsImmediatelyAndRestartsCycle() {
        var state = CommunityPresentation(entries = 2).afterOnboarding()
        assertTrue(state.pending)
        assertEquals(0, state.entries)
        state = state.dismissed(false)
        assertFalse(state.nextEntry().pending)
        assertFalse(state.nextEntry().nextEntry().pending)
        assertTrue(state.nextEntry().nextEntry().nextEntry().pending)
    }

    @Test fun neverShowAgainDisablesAutomaticSurfaces() {
        var state = CommunityPresentation().afterOnboarding().dismissed(true)
        repeat(24) {
            state = state.nextEntry()
            assertFalse(state.pending)
            assertFalse(state.showHomeCard)
        }
        assertFalse(state.afterOnboarding().pending)
    }

    @Test fun pendingPromptSurvivesAdditionalEntriesUntilDismissed() {
        val state = CommunityPresentation(entries = 2).nextEntry().nextEntry()
        assertTrue(state.pending)
        assertFalse(state.showHomeCard)
        assertFalse(state.dismissed(false).pending)
    }
}
