package ru.plumsoftware.finance.presentation.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.plumsoftware.finance.domain.model.AccountWithBalance
import ru.plumsoftware.finance.domain.model.BalanceBreakdown
import ru.plumsoftware.finance.domain.repository.GoalRepository
import ru.plumsoftware.finance.domain.repository.AccountRepository
import ru.plumsoftware.finance.domain.repository.SettingsRepository

data class AccountsUiState(
    val accounts: List<AccountWithBalance> = emptyList(),
    val selectedAccountId: Long = 1L,
    val totalBalanceMinor: Long = 0L,
    val balanceBreakdown: BalanceBreakdown = BalanceBreakdown(),
    val currencyCode: String = "RUB",
)

class AccountsViewModel(
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository,
    goalRepository: GoalRepository,
) : ViewModel() {

    val uiState: StateFlow<AccountsUiState> = kotlinx.coroutines.flow.combine(
        accountRepository.observeAllWithBalances(),
        settingsRepository.settings,
        goalRepository.observeGoals(),
    ) { accounts, settings, goals ->
        val currency = settings.defaultCurrencyCode
        val totalMinor = accounts.filter { it.account.currencyCode == currency }.sumOf { it.calculatedBalanceMinor }
        AccountsUiState(
            accounts = accounts,
            selectedAccountId = settings.selectedAccountId,
            totalBalanceMinor = totalMinor,
            balanceBreakdown = BalanceBreakdown.calculate(accounts, goals, currency),
            currencyCode = currency,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountsUiState())

    fun selectAccount(accountId: Long) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(selectedAccountId = accountId) }
        }
    }

    fun archiveAccount(accountId: Long) {
        viewModelScope.launch {
            accountRepository.archive(accountId)
        }
    }

    fun deleteAccount(accountId: Long) {
        viewModelScope.launch {
            accountRepository.delete(accountId)
            settingsRepository.update { settings ->
                if (settings.selectedAccountId == accountId) {
                    settings.copy(selectedAccountId = 1L)
                } else {
                    settings
                }
            }
        }
    }
}
