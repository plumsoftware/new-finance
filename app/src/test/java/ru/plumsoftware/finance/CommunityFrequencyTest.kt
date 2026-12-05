package ru.plumsoftware.finance

import org.junit.Assert.*
import org.junit.Test
import ru.plumsoftware.finance.presentation.community.CommunityFrequency

class CommunityFrequencyTest {
    @Test fun everyThirdEntry() {
        assertEquals(listOf(3, 6, 9, 12), (1..12).filter(CommunityFrequency::prompt))
        assertFalse(CommunityFrequency.prompt(0))
    }
    @Test fun bannerTwoOfThree() {
        assertEquals(listOf(2, 3, 5, 6, 8, 9), (1..9).filter(CommunityFrequency::banner))
    }
    @Test fun countsRealEntriesNotShortReturnsOrChannelClicks() {
        assertTrue(CommunityFrequency.shouldCountEntry(true, null, 0, null))
        assertFalse(CommunityFrequency.shouldCountEntry(false, null, 10_000, null))
        assertFalse(CommunityFrequency.shouldCountEntry(false, 1_000, 3_999, null))
        assertTrue(CommunityFrequency.shouldCountEntry(false, 1_000, 4_000, null))
        assertFalse(CommunityFrequency.shouldCountEntry(false, 2_000, 20_000, 1_500))
        assertTrue(CommunityFrequency.shouldCountEntry(false, 20_000, 30_000, 1_500))
    }
    @Test fun countDoesNotOverflow() {
        assertEquals(1, CommunityFrequency.next(0))
        assertEquals(3, CommunityFrequency.next(2))
        assertEquals(1, CommunityFrequency.next(Int.MAX_VALUE))
    }
}
