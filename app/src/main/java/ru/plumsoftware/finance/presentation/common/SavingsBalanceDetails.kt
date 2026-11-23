package ru.plumsoftware.finance.presentation.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.plumsoftware.finance.R
import ru.plumsoftware.finance.domain.model.BalanceBreakdown
import ru.plumsoftware.finance.ui.ds.FitText
import ru.plumsoftware.finance.ui.ds.masked
import ru.plumsoftware.finance.ui.theme.FinanceType

/** Дополнительные итоги для акцентных карточек главной и счетов. */
@Composable
fun SavingsBalanceDetails(balance: BalanceBreakdown, currency: String) {
    BalanceDetailRow(stringResource(R.string.balance_savings), balance.savingsMinor, currency)
    BalanceDetailRow(stringResource(R.string.balance_with_savings), balance.totalMinor, currency)
}

@Composable
private fun BalanceDetailRow(label: String, amount: Long, currency: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 28.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = FinanceType.bodySmall, color = Color.White.copy(alpha = 0.9f), modifier = Modifier.weight(1f))
        FitText(
            text = masked(Money.format(amount, currency, forceFraction = true)),
            style = FinanceType.titleBold,
            color = Color.White,
            modifier = Modifier.weight(1.2f),
            textAlign = TextAlign.End,
            minSize = 12.sp,
        )
    }
}
