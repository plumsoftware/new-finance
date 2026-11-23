package ru.plumsoftware.finance.presentation.addtransaction

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.plumsoftware.finance.R
import ru.plumsoftware.finance.ui.ds.ButtonPrimary
import ru.plumsoftware.finance.ui.ds.FBottomSheet
import ru.plumsoftware.finance.ui.theme.FinanceTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionDateSheet(date: LocalDate, onSelect: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val c = FinanceTheme.colors
    // Material DatePicker использует UTC-полночь, а операция хранит местную дату и время.
    val picker = rememberDatePickerState(initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    FBottomSheet(onDismiss = onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
            DatePicker(
                state = picker,
                colors = DatePickerDefaults.colors(
                    containerColor = c.surface,
                    titleContentColor = c.textSecondary,
                    headlineContentColor = c.textPrimary,
                    weekdayContentColor = c.textSecondary,
                    dayContentColor = c.textPrimary,
                    selectedDayContainerColor = c.primary,
                    selectedDayContentColor = Color.White,
                    todayContentColor = c.primary,
                    todayDateBorderColor = c.primary,
                ),
            )
            ButtonPrimary(
                text = stringResource(R.string.done),
                onClick = { picker.selectedDateMillis?.let { onSelect(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) } },
                enabled = picker.selectedDateMillis != null,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
        }
    }
}
