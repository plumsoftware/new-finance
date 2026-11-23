package ru.plumsoftware.finance.domain.calculators

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Денежные выражения без Double: приоритет ×/÷, округление до копеек в конце. */
object AmountCalculation {
    private const val OPERATORS = "+−×÷"
    private val maxAmount = BigDecimal("999999999.99")

    fun isOperator(key: String): Boolean = key.length == 1 && key[0] in OPERATORS

    fun press(input: String, key: String): String {
        if (key == "C") return ""
        if (key == "⌫") return input.dropLast(1)
        if (isOperator(key)) {
            if (input.isEmpty()) return input
            return if (input.last() in OPERATORS) input.dropLast(1) + key else input + key
        }
        if (input.length >= 120) return input
        val start = input.indexOfLast { it in OPERATORS } + 1
        val number = input.substring(start)
        val next = when {
            key == "," && ',' !in number -> if (number.isEmpty()) "0," else "$number,"
            key.length == 1 && key[0] in '0'..'9' -> {
                val parts = number.split(',')
                when {
                    parts.size == 2 && parts[1].length >= 2 -> number
                    parts.size == 1 && number == "0" -> key
                    parts.size == 1 && number.length >= 9 -> number
                    else -> number + key
                }
            }
            else -> number
        }
        return input.take(start) + next
    }

    /** null означает незавершённое выражение, деление на ноль или недопустимую сумму. */
    fun minorOrNull(input: String): Long? = runCatching {
        require(input.isNotEmpty() && input.last() !in OPERATORS)
        val numbers = input.split(Regex("[+−×÷]")).map {
            require(it.matches(Regex("[0-9]+(,[0-9]{0,2})?")))
            it.replace(',', '.').toBigDecimal()
        }
        val operators = input.filter { it in OPERATORS }
        require(numbers.size == operators.length + 1)
        var total = BigDecimal.ZERO
        var term = numbers.first()
        var sign = 1
        operators.forEachIndexed { index, operator ->
            val next = numbers[index + 1]
            when (operator) {
                '×' -> term = term.multiply(next, MathContext.DECIMAL128)
                '÷' -> term = term.divide(next, MathContext.DECIMAL128)
                else -> {
                    total = total.add(term.multiply(BigDecimal(sign)))
                    sign = if (operator == '−') -1 else 1
                    term = next
                }
            }
        }
        val result = total.add(term.multiply(BigDecimal(sign))).setScale(2, RoundingMode.HALF_UP)
        require(result >= BigDecimal.ZERO && result <= maxAmount)
        result.movePointRight(2).longValueExact()
    }.getOrNull()
}
