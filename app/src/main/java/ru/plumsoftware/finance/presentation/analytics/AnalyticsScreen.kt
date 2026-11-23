package ru.plumsoftware.finance.presentation.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import ru.plumsoftware.finance.AppConfig
import ru.plumsoftware.finance.R
import ru.plumsoftware.finance.data.report.ReportKind
import ru.plumsoftware.finance.domain.analytics.BucketUnit
import ru.plumsoftware.finance.domain.analytics.DateRange
import ru.plumsoftware.finance.domain.analytics.PeriodMode
import ru.plumsoftware.finance.presentation.common.CategoryColors
import ru.plumsoftware.finance.presentation.common.DateFmt
import ru.plumsoftware.finance.presentation.common.Money
import ru.plumsoftware.finance.presentation.export.ReportExportSheet
import ru.plumsoftware.finance.ui.ads.NativeAdContainer
import ru.plumsoftware.finance.ui.ads.NativeAdSession
import ru.plumsoftware.finance.ui.ds.BarChart
import ru.plumsoftware.finance.ui.ds.ChartBar
import ru.plumsoftware.finance.ui.ds.EmojiBadge
import ru.plumsoftware.finance.ui.ds.FCard
import ru.plumsoftware.finance.ui.ds.FChip
import ru.plumsoftware.finance.ui.ds.FProgressBar
import ru.plumsoftware.finance.ui.ds.HSpace
import ru.plumsoftware.finance.ui.ds.Kopi
import ru.plumsoftware.finance.ui.ds.KopiImage
import ru.plumsoftware.finance.ui.ds.LegendDot
import ru.plumsoftware.finance.ui.ds.LocalMascotSnackbar
import ru.plumsoftware.finance.ui.ds.PeriodPickerSheet
import ru.plumsoftware.finance.ui.ds.RootBottomInset
import ru.plumsoftware.finance.ui.ds.SectionTitle
import ru.plumsoftware.finance.ui.ds.SegmentedInk
import ru.plumsoftware.finance.ui.ds.VSpace
import ru.plumsoftware.finance.ui.ds.TextAction
import ru.plumsoftware.finance.ui.ds.masked
import ru.plumsoftware.finance.ui.theme.FinanceTheme
import ru.plumsoftware.finance.ui.theme.FinanceType
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event by viewModel.events.collectAsStateWithLifecycle()
    val c = FinanceTheme.colors
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbar = LocalMascotSnackbar.current
    var showPeriod by rememberSaveable { mutableStateOf(false) }
    var showReport by rememberSaveable { mutableStateOf(false) }
    var reopenReportAfterPeriod by rememberSaveable { mutableStateOf(false) }

    val lastCategoryMsg = stringResource(R.string.analytics_last_category)
    LaunchedEffect(event) {
        if (event == AnalyticsEvent.LastCategory) {
            snackbar.show(lastCategoryMsg, Kopi.THINKING)
            viewModel.consumeEvent()
        }
    }

    val today = LocalDate.now()
    val visibleRange = DateRange(state.range.start, minOf(state.range.end, today).coerceAtLeastDate(state.range.start))
    val periodTitle = periodTitle(state.mode, state.range)

    if (showPeriod) {
        PeriodPickerSheet(
            initial = if (state.mode == PeriodMode.CUSTOM) state.range else null,
            minDate = state.minDate,
            onApply = {
                viewModel.setCustomRange(it)
                showPeriod = false
                if (reopenReportAfterPeriod) {
                    reopenReportAfterPeriod = false
                    showReport = true
                }
            },
            onDismiss = {
                showPeriod = false
                if (reopenReportAfterPeriod) {
                    reopenReportAfterPeriod = false
                    showReport = true
                }
            },
        )
    }
    if (showReport) {
        ReportExportSheet(
            kind = ReportKind.REPORT,
            range = state.range,
            isWholeMonth = state.mode == PeriodMode.MONTH,
            periodLabel = periodTitle,
            excludedIds = state.excludedIds,
            excludedNames = state.excludedNames,
            onChangePeriod = {
                showReport = false
                reopenReportAfterPeriod = true
                showPeriod = true
            },
            onDismiss = { showReport = false },
        )
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(c.bg),
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = RootBottomInset),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.nav_analytics), style = FinanceType.headline, color = c.textPrimary, modifier = Modifier.weight(1f))
                Row(
                    Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(c.surface)
                        .clickable(role = Role.Button) { showReport = true }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(R.drawable.ic_report), null, tint = c.primaryTonalText, modifier = Modifier.size(18.dp))
                    HSpace(6.dp)
                    Text(stringResource(if (state.chartCategoryId == null) R.string.analytics_report else R.string.analytics_overall_report), style = FinanceType.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = c.primaryTonalText)
                }
            }
        }
        item(key = "segment") {
            val modes = listOf(PeriodMode.WEEK, PeriodMode.MONTH, PeriodMode.YEAR, PeriodMode.CUSTOM)
            SegmentedInk(
                activeColor = c.primary,
                options = listOf(
                    stringResource(R.string.analytics_week),
                    stringResource(R.string.analytics_month),
                    stringResource(R.string.analytics_year),
                    stringResource(R.string.analytics_period),
                ),
                selectedIndex = modes.indexOf(state.mode),
                onSelect = { i -> if (modes[i] == PeriodMode.CUSTOM) showPeriod = true else viewModel.setMode(modes[i]) },
            )
        }
        item(key = "range") {
            Row(
                Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.surface)
                    .border(1.dp, c.outline, RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) { showPeriod = true }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_calendar), null, tint = c.textSecondary, modifier = Modifier.size(16.dp))
                HSpace(6.dp)
                Text(DateFmt.range(visibleRange.start, visibleRange.end), style = FinanceType.bodySmall.copy(fontWeight = FontWeight.Medium), color = c.textPrimary)
                HSpace(4.dp)
                Icon(painterResource(R.drawable.ic_chevron_down), null, tint = c.textSecondary, modifier = Modifier.size(16.dp))
            }
        }
        item(key = "chart") { ChartCard(state, periodTitle, viewModel::selectChartCategory) }
        item(key = "chips") { CategoryChips(state, viewModel::toggleCategory, viewModel::restoreAll) }
        item(key = "forecast") { ForecastBlock(state) }
        if (AppConfig.nativeAnalytics.isNotBlank() && !NativeAdSession.isDismissed(AppConfig.nativeAnalytics)) {
            item(key = "ad") { FCard(padding = PaddingValues(0.dp)) { NativeAdContainer(adUnitId = AppConfig.nativeAnalytics) } }
        }
        item(key = "bycat") {
            ByCategory(state) { id ->
                viewModel.selectChartCategory(id)
                // Перед графиком находятся заголовок, переключатель периода и диапазон дат.
                scope.launch { listState.animateScrollToItem(3) }
            }
        }
    }
}

private fun LocalDate.coerceAtLeastDate(min: LocalDate) = if (isBefore(min)) min else this

@Composable
private fun periodTitle(mode: PeriodMode, range: DateRange): String = when (mode) {
    PeriodMode.MONTH -> DateFmt.monthYear(range.start)
    PeriodMode.YEAR -> range.start.year.toString()
    else -> DateFmt.range(range.start, range.end)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChartCard(state: AnalyticsUiState, periodTitle: String, onSelectCategory: (Long?) -> Unit) {
    val c = FinanceTheme.colors
    val cur = state.currencyCode
    val chartBars = state.bars.map { b ->
        ChartBar(
            value = b.value,
            kind = b.kind,
            axisLabel = b.axisLabel,
            tooltip = "${DateFmt.range(b.start, b.end)}${if (b.start.year == b.end.year) " ${b.start.year}" else ""} · ${masked(Money.format(b.value, cur))}",
        )
    }
    var selectedBarIndex by remember(state.bars, state.chartCategoryId) { mutableStateOf<Int?>(null) }
    val compareText = when {
        state.mode == PeriodMode.YEAR -> stringResource(R.string.analytics_year_avg, masked(Money.formatRounded(state.chartMonthlyAverage, cur)))
        state.chartComparePercent == null -> null
        state.chartComparePercent < 0 -> stringResource(R.string.analytics_less, -state.chartComparePercent)
        state.chartComparePercent > 0 -> stringResource(R.string.analytics_more, state.chartComparePercent)
        else -> stringResource(R.string.analytics_same)
    }
    val categoryName = when (state.chartCategoryId) {
        null -> stringResource(R.string.analytics_all_categories)
        UNCATEGORIZED_CHART_ID -> stringResource(R.string.home_no_category)
        else -> state.chartCategories.find { it.id == state.chartCategoryId }?.name.orEmpty()
    }
    val summary = categoryName + ". " + stringResource(R.string.analytics_chart_summary, periodTitle, masked(Money.formatRounded(state.chartTotal, cur)), compareText.orEmpty())
    FCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.analytics_category_chart_title),
                style = FinanceType.titleSection,
                color = c.textPrimary,
                modifier = Modifier.weight(1f),
            )
            if (state.chartCategoryId != null) {
                TextAction(stringResource(R.string.analytics_all_categories), { onSelectCategory(null) })
            }
        }
        VSpace(10.dp)
        ChartCategoryPicker(state, onSelectCategory)
        VSpace(12.dp)
        Text(categoryName, style = FinanceType.title, color = c.textPrimary)
        VSpace(4.dp)
        Text(stringResource(R.string.analytics_expenses_for, periodTitle), style = FinanceType.bodySmall, color = c.textSecondary)
        Text(masked(Money.formatRounded(state.chartTotal, cur)), style = FinanceType.headlineLarge, color = c.textPrimary)
        if (compareText != null) {
            Text(
                compareText,
                style = FinanceType.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = when {
                    state.mode == PeriodMode.YEAR -> c.textSecondary
                    (state.chartComparePercent ?: 0) > 0 -> c.dangerText
                    else -> c.successText
                },
            )
        }
        if (state.chartCategoryId != null) {
            VSpace(8.dp)
            Text(stringResource(R.string.analytics_category_scope_note), style = FinanceType.caption, color = c.textSecondary)
        }
        VSpace(14.dp)
        if (state.chartTotal == 0L && !state.isLoading) {
            Text(stringResource(R.string.analytics_category_no_expenses), style = FinanceType.bodySmall, color = c.textSecondary)
            VSpace(8.dp)
        }
        selectedBarIndex?.let { index ->
            chartBars.getOrNull(index)?.let { bar ->
                Text(bar.tooltip, style = FinanceType.captionBold, color = c.textPrimary)
                VSpace(8.dp)
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cellWidth = when {
                state.unit == BucketUnit.DAY -> 12.dp
                state.range.start.year != state.range.end.year -> 60.dp
                else -> 26.dp
            }
            val chartWidth = maxOf(maxWidth, cellWidth * state.bars.size)
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                BarChart(
                    modifier = Modifier.width(chartWidth),
                    bars = chartBars,
                    onBarSelected = { selectedBarIndex = it },
                    summary = summary,
                )
            }
        }
        VSpace(10.dp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LegendDot(c.barDefault, stringResource(R.string.analytics_legend_usual))
            LegendDot(c.warning, stringResource(R.string.analytics_legend_high))
            LegendDot(c.primary, stringResource(R.string.analytics_legend_now))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChartCategoryPicker(state: AnalyticsUiState, onSelect: (Long?) -> Unit) {
    val c = FinanceTheme.colors
    val pickerState = rememberLazyListState()
    LaunchedEffect(state.chartCategoryId, state.chartCategories) {
        val index = when (state.chartCategoryId) {
            null -> 0
            UNCATEGORIZED_CHART_ID -> state.chartCategories.size + 1
            else -> state.chartCategories.indexOfFirst { it.id == state.chartCategoryId }.coerceAtLeast(0) + 1
        }
        pickerState.animateScrollToItem(index)
    }
    LazyRow(state = pickerState, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "all") {
            FChip(
                text = stringResource(R.string.analytics_all_categories),
                selected = state.chartCategoryId == null,
                onClick = { onSelect(null) },
                selectedBg = c.primaryTonalBg,
                selectedText = c.primaryTonalText,
                height = 44.dp,
            )
        }
        items(state.chartCategories, key = { it.id }) { category ->
            FChip(
                text = "${category.icon} ${category.name}",
                selected = state.chartCategoryId == category.id,
                onClick = { onSelect(category.id) },
                selectedBg = c.primaryTonalBg,
                selectedText = c.primaryTonalText,
                height = 44.dp,
            )
        }
        item(key = "uncategorized") {
            FChip(
                text = stringResource(R.string.home_no_category),
                selected = state.chartCategoryId == UNCATEGORIZED_CHART_ID,
                onClick = { onSelect(UNCATEGORIZED_CHART_ID) },
                selectedBg = c.primaryTonalBg,
                selectedText = c.primaryTonalText,
                height = 44.dp,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryChips(state: AnalyticsUiState, onToggle: (Long) -> Unit, onRestore: () -> Unit) {
    val c = FinanceTheme.colors
    if (state.categories.isEmpty()) return
    Column {
        SectionTitle(
            stringResource(R.string.analytics_categories_in_stats),
            action = if (state.excludedIds.isNotEmpty()) stringResource(R.string.analytics_restore_all) else null,
            onAction = if (state.excludedIds.isNotEmpty()) onRestore else null,
        )
        VSpace(8.dp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.categories.forEach { s ->
                FChip(
                    text = if (s.excluded) s.category.name else "✓ ${s.category.name}",
                    selected = !s.excluded,
                    onClick = { onToggle(s.category.id) },
                    selectedBg = c.primaryTonalBg,
                    selectedText = c.primaryTonalText,
                    unselectedText = c.excludedText,
                    border = c.outline,
                    height = 34.dp,
                )
            }
        }
        if (state.excludedNames.isNotEmpty()) {
            VSpace(8.dp)
            Text(
                stringResource(R.string.analytics_excluded_note, state.excludedNames.joinToString(", ")),
                style = FinanceType.caption,
                color = c.textSecondary,
            )
        }
    }
}

@Composable
private fun ForecastBlock(state: AnalyticsUiState) {
    val c = FinanceTheme.colors
    val cur = state.currencyCode
    val budget = state.forecastBudget
    val over = budget != null && state.forecast > budget
    FCard(radius = 24.dp, padding = PaddingValues(20.dp), color = c.primary) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (state.forecastIsFinal) stringResource(R.string.analytics_period_total) else forecastTitle(state),
                    style = FinanceType.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Text(
                    masked(Money.formatRounded(state.forecast, cur)),
                    style = FinanceType.headline.copy(fontSize = 26.sp, fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                )
                if (budget != null) {
                    Text(
                        if (!over) stringResource(R.string.home_forecast_ok, masked(Money.formatRounded(budget - state.forecast, cur)))
                        else stringResource(R.string.home_forecast_over, masked(Money.formatRounded(state.forecast - budget, cur))),
                        style = FinanceType.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                }
                VSpace(6.dp)
                Text(
                    buildString {
                        append(stringResource(R.string.analytics_income_line, masked(Money.signed(state.income, true, cur))))
                        state.savedPercent?.takeIf { it > 0 }?.let { append(" · "); append(stringResource(R.string.analytics_saved_pct, it)) }
                    },
                    style = FinanceType.caption,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
            KopiImage(if (over) Kopi.THINKING else Kopi.HAPPY, 74.dp)
        }
    }
}

@Composable
private fun forecastTitle(state: AnalyticsUiState): String = when (state.mode) {
    PeriodMode.MONTH -> stringResource(R.string.analytics_forecast_month, monthGenitive(state.range.start))
    PeriodMode.WEEK -> stringResource(R.string.analytics_forecast_week)
    PeriodMode.YEAR -> stringResource(R.string.analytics_forecast_year)
    PeriodMode.CUSTOM -> stringResource(R.string.analytics_forecast_on, DateFmt.dayMonth(state.range.end))
}

/** «сентября» — родительный падеж месяца из «d MMMM». */
private fun monthGenitive(date: LocalDate): String = DateFmt.dayMonth(date).substringAfter(' ')

@Composable
private fun ByCategory(state: AnalyticsUiState, onSelect: (Long) -> Unit) {
    val c = FinanceTheme.colors
    if (state.categories.isEmpty()) {
        FCard {
            ru.plumsoftware.finance.ui.ds.EmptyState(
                title = stringResource(R.string.analytics_empty),
                pose = Kopi.THINKING,
                mascotSize = 72.dp,
            )
        }
        return
    }
    FCard {
        SectionTitle(stringResource(R.string.report_section_categories))
        VSpace(4.dp)
        Text(stringResource(R.string.analytics_category_open_hint), style = FinanceType.caption, color = c.textSecondary)
        VSpace(4.dp)
        state.categories.forEach { s ->
            val color = CategoryColors.of(s.category)
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .alpha(if (s.excluded) 0.42f else 1f)
                    .clickable(role = Role.Button, onClickLabel = stringResource(R.string.analytics_open_category_chart, s.category.name)) { onSelect(s.category.id) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EmojiBadge(s.category.icon, color, size = 38.dp)
                HSpace(12.dp)
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(s.category.name, style = FinanceType.bodyMedium, color = c.textPrimary, modifier = Modifier.weight(1f), maxLines = 1)
                        Text(masked(Money.formatRounded(s.amount, state.currencyCode)), style = FinanceType.body.copy(fontWeight = FontWeight.SemiBold), color = c.textPrimary)
                    }
                    VSpace(6.dp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FProgressBar(s.relative, color, Modifier.weight(1f), height = 5.dp)
                        HSpace(10.dp)
                        Text(
                            if (s.excluded) stringResource(R.string.analytics_excluded_short) else "${(s.share * 100).toInt()}%",
                            style = FinanceType.caption,
                            color = c.textSecondary,
                        )
                    }
                }
            }
        }
    }
}
