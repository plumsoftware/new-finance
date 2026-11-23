package ru.plumsoftware.finance.domain.model

/** Деньги для повседневных трат и отложенные средства в одной валюте. */
data class BalanceBreakdown(
    val availableMinor: Long = 0L,
    val savingsMinor: Long = 0L,
) {
    val totalMinor: Long get() = availableMinor + savingsMinor

    companion object {
        fun calculate(accounts: List<AccountWithBalance>, goals: List<Goal>, currencyCode: String): BalanceBreakdown {
            val active = accounts.filter { !it.account.isArchived && it.account.currencyCode == currencyCode }
            val available = active.filter { it.account.type != AccountType.SAVINGS }.sumOf { it.calculatedBalanceMinor }
            val savingsAccounts = active.filter { it.account.type == AccountType.SAVINGS }.sumOf { it.calculatedBalanceMinor }
            // Пополнения целей уже вычтены из calculatedBalanceMinor. Добавляем остатки целей
            // ровно один раз, включая начальные накопления и завершённые цели.
            val goalsSaved = goals.filter { it.currencyCode == currencyCode }.sumOf { it.savedAmountMinor }
            return BalanceBreakdown(available, savingsAccounts + goalsSaved)
        }
    }
}
