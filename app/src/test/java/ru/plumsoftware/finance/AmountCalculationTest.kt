package ru.plumsoftware.finance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.plumsoftware.finance.domain.calculators.AmountCalculation

class AmountCalculationTest {
    @Test fun respectsPrecedenceAndDecimals() {
        assertEquals(1400L, AmountCalculation.minorOrNull("2+3×4"))
        assertEquals(30L, AmountCalculation.minorOrNull("0,1+0,2"))
        assertEquals(100L, AmountCalculation.minorOrNull("1÷3×3"))
        assertEquals(34L, AmountCalculation.minorOrNull("1÷3+0,01"))
    }

    @Test fun roundsOnlyTheFinalAmount() {
        assertEquals(33L, AmountCalculation.minorOrNull("1÷3"))
        assertEquals(1L, AmountCalculation.minorOrNull("0,01÷2"))
        assertEquals(400L, AmountCalculation.minorOrNull("10−2×3"))
        assertEquals(0L, AmountCalculation.minorOrNull("5−5"))
    }

    @Test fun rejectsIncompleteInvalidAndOutOfRangeAmounts() {
        listOf("", "2+", "1÷0", "2−3", "999999999,99+0,01", "1,,2", "0,001").forEach {
            assertNull(it, AmountCalculation.minorOrNull(it))
        }
    }

    @Test fun editsOperandsAndReplacesOperators() {
        assertEquals("12×", AmountCalculation.press("12+", "×"))
        assertEquals("12+0,", AmountCalculation.press("12+", ","))
        assertEquals("12+0,12", AmountCalculation.press("12+0,12", "3"))
        assertEquals("123456789", AmountCalculation.press("123456789", "0"))
        assertEquals("12+", AmountCalculation.press("12+3", "⌫"))
        assertEquals("", AmountCalculation.press("12+3", "C"))
        assertEquals("", AmountCalculation.press("", "+"))
    }
}
