package ru.plumsoftware.finance.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.plumsoftware.finance.R
import ru.plumsoftware.finance.domain.budget.DailyBudget
import ru.plumsoftware.finance.presentation.common.Money
import ru.plumsoftware.finance.ui.ds.FProgressBar
import ru.plumsoftware.finance.ui.ds.VSpace
import ru.plumsoftware.finance.ui.ds.masked
import ru.plumsoftware.finance.ui.theme.FinanceType

/** Компактный раскрывающийся дневной лимит внутри primary-карточки баланса. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DailyBudgetSummary(budget: DailyBudget?, currency: String, onConfigure: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "dailyBudgetChevron")
    val toggleLabel = stringResource(if (expanded) R.string.home_daily_limit_collapse else R.string.home_daily_limit_expand)
    val stateLabel = stringResource(if (expanded) R.string.home_daily_limit_expanded else R.string.home_daily_limit_collapsed)
    val monthExhausted = budget != null && budget.spentMonth >= budget.budget
    val exceeded = budget != null && budget.left < 0L
    val status = stringResource(when {
        budget == null -> R.string.home_no_budget_title
        monthExhausted -> R.string.home_budget_exhausted
        exceeded -> R.string.home_daily_limit_exceeded
        else -> R.string.home_can_spend_today
    })

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.13f)),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .clickable(role = Role.Button, onClickLabel = toggleLabel) { expanded = !expanded }
                    .semantics { stateDescription = stateLabel }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(stringResource(R.string.home_daily_limit_title), style = FinanceType.bodyMedium, color = Color.White)
                        if (budget != null) {
                            Text(
                                text = masked(Money.format(when {
                                    monthExhausted -> 0L
                                    exceeded -> -budget.left
                                    else -> budget.left
                                }, currency)),
                                style = FinanceType.bodyMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    VSpace(2.dp)
                    Text(status, style = FinanceType.caption, color = Color.White.copy(alpha = 0.85f))
                }
                Icon(
                    painterResource(R.drawable.ic_chevron_down),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp).rotate(rotation),
                )
            }
            Box(Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.2f)))
            Box(
                Modifier
                    .padding(horizontal = 2.dp)
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button, onClickLabel = stringResource(R.string.home_daily_limit_configure)) { onConfigure() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_nav_settings),
                    contentDescription = stringResource(R.string.home_daily_limit_configure),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
                if (budget == null) {
                    Text(stringResource(R.string.home_daily_limit_no_data), style = FinanceType.bodySmall, color = Color.White.copy(alpha = 0.85f))
                } else {
                    FProgressBar(
                        progress = if (monthExhausted) 1f else budget.todayRatio,
                        color = Color.White,
                        track = Color.White.copy(alpha = 0.22f),
                        height = 5.dp,
                    )
                    VSpace(8.dp)
                    Text(
                        text = if (monthExhausted && budget.monthOverspend > 0L) {
                            stringResource(R.string.home_month_overspend, masked(Money.format(budget.monthOverspend, currency)))
                        } else {
                            stringResource(
                                R.string.home_spent_of_daily,
                                masked(Money.format(budget.spentToday, currency)),
                                masked(Money.format(budget.daily.coerceAtLeast(0L), currency)),
                            )
                        },
                        style = FinanceType.caption,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
        }
    }
}
