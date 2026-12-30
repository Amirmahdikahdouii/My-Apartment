package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BuildingUnitEntity
import com.example.data.local.HalfYearPeriod
import com.example.data.local.SplitMethod
import com.example.data.local.UtilityType
import com.example.domain.BillCalculationResult
import com.example.domain.BillSplitCalculator
import com.example.domain.CalculatedUnitShare
import com.example.domain.CalculationOutcome
import com.example.domain.ChargeInputMode
import com.example.domain.PersianFormatter
import com.example.ui.BuildingUiState
import com.example.ui.components.BuildingHeroBanner
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PersianThousandVisualTransformation
import com.example.ui.components.rateLabelFor
import com.example.ui.components.shareReportText
import com.example.ui.components.splitMethodLabel
import com.example.ui.components.splitMethodShortLabel
import com.example.ui.components.utilityVisuals

@Composable
fun CalculatorScreen(
    state: BuildingUiState,
    onEditBuildingName: () -> Unit,
    onGoToUnits: () -> Unit,
    onSelectUtility: (UtilityType) -> Unit,
    onSelectHalfYear: (HalfYearPeriod) -> Unit,
    onSelectSplitMethod: (SplitMethod) -> Unit,
    onSelectChargeInputMode: (ChargeInputMode) -> Unit,
    onToggleUnitIncluded: (Long) -> Unit,
    onIncludeAllUnits: () -> Unit,
    onAmountChange: (String) -> Unit,
    onBillLabelChange: (String) -> Unit,
    onSaveBill: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val draft = state.draft
    val visuals = utilityVisuals(draft.utilityType)
    val recommendedMethod = BillSplitCalculator.recommendedSplitMethod(
        draft.utilityType,
        draft.halfYearPeriod,
    )
    val showSeasonSelector = draft.utilityType == UtilityType.GAS || draft.utilityType == UtilityType.WATER
    val showChargeModeSelector = draft.utilityType == UtilityType.CHARGE
    val showSplitMethodSelector = !(draft.utilityType == UtilityType.CHARGE &&
        draft.chargeInputMode == ChargeInputMode.PER_UNIT_FIXED)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "hero_banner") {
            BuildingHeroBanner(
                buildingName = state.buildingName,
                unitsCount = state.units.size,
                totalAreaSqm = state.totalAreaSqm,
                totalOccupants = state.totalOccupants,
                onEditBuildingName = onEditBuildingName,
                onUnitsMetricClick = onGoToUnits,
            )
        }

        item(key = "utility_selector") {
            UtilityTypeSelectorGrid(
                selected = draft.utilityType,
                onSelect = onSelectUtility,
            )
        }

        if (showSeasonSelector) {
            item(key = "season_selector") {
                HalfYearSelectorCard(
                    selected = draft.halfYearPeriod,
                    onSelect = onSelectHalfYear,
                )
            }
        }

        if (showChargeModeSelector) {
            item(key = "charge_mode_selector") {
                ChargeInputModeCard(
                    selected = draft.chargeInputMode,
                    onSelect = onSelectChargeInputMode,
                )
            }
        }

        if (showSplitMethodSelector) {
            item(key = "rule_and_method") {
                SplitMethodCard(
                    utilityType = draft.utilityType,
                    halfYearPeriod = draft.halfYearPeriod,
                    selectedMethod = draft.splitMethod,
                    recommendedMethod = recommendedMethod,
                    onSelectMethod = onSelectSplitMethod,
                )
            }
        }

        if (state.units.isNotEmpty()) {
            item(key = "active_units_selector") {
                ActiveUnitsPeriodSelectorCard(
                    units = state.units,
                    excludedUnitIds = draft.excludedUnitIds,
                    onToggleUnit = onToggleUnitIncluded,
                    onIncludeAll = onIncludeAllUnits,
                )
            }
        }

        item(key = "amount_input_card") {
            BillInputCard(
                utilityType = draft.utilityType,
                chargeInputMode = draft.chargeInputMode,
                amountRaw = draft.amountInput,
                billLabel = draft.billLabelInput,
                onAmountChange = onAmountChange,
                onBillLabelChange = onBillLabelChange,
            )
        }

        when (val outcome = state.calculationOutcome) {
            CalculationOutcome.NoUnits -> {
                item(key = "no_units_prompt") {
                    EmptyStateCard(
                        icon = Icons.Rounded.Apartment,
                        title = stringResource(R.string.calc_no_units_title),
                        description = stringResource(R.string.calc_no_units_desc),
                        primaryActionLabel = stringResource(R.string.calc_go_to_units),
                        onPrimaryAction = onGoToUnits,
                        primaryActionTag = "calc_go_to_units_button",
                    )
                }
            }

            CalculationOutcome.NoActiveUnits -> {
                item(key = "no_active_units_prompt") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.calc_no_active_units_error),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            OutlinedButton(
                                onClick = onIncludeAllUnits,
                                modifier = Modifier.testTag("error_include_all_units_button"),
                            ) {
                                Text(text = stringResource(R.string.active_units_select_all))
                            }
                        }
                    }
                }
            }

            CalculationOutcome.ZeroAmount -> {
                item(key = "enter_amount_hint") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Calculate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.calc_enter_amount_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            is CalculationOutcome.InvalidDenominator -> {
                item(key = "invalid_denominator") {
                    val errorText = if (outcome.splitMethod == SplitMethod.BY_OCCUPANTS) {
                        stringResource(R.string.calc_zero_occupants_error)
                    } else {
                        stringResource(R.string.calc_zero_area_error)
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = errorText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            OutlinedButton(onClick = onGoToUnits) {
                                Text(text = stringResource(R.string.calc_go_to_units))
                            }
                        }
                    }
                }
            }

            is CalculationOutcome.Success -> {
                val result = outcome.result
                item(key = "result_summary") {
                    CalculationSummaryCard(
                        result = result,
                        accentColor = visuals.accentColor,
                        containerColor = visuals.containerColor,
                        onSave = onSaveBill,
                        onShare = {
                            val excludedSummary = result.excludedUnits.joinToString("، ") { it.unitNumber }
                            val report = BillSplitCalculator.formatShareReport(
                                buildingName = state.buildingName,
                                billTitle = draft.billLabelInput,
                                utilityType = result.utilityType,
                                halfYearPeriod = result.halfYearPeriod,
                                splitMethod = result.splitMethod,
                                totalAmount = result.totalAmount,
                                unitRate = result.unitRate,
                                dateLabel = PersianFormatter.formatJalaliDate(System.currentTimeMillis()),
                                excludedUnitsSummary = excludedSummary,
                                shares = result.shares.map {
                                    BillSplitCalculator.ShareLine(
                                        unitNumber = it.unit.unitNumber,
                                        residentName = it.unit.residentName,
                                        areaSqm = it.unit.areaSqm,
                                        occupantsCount = it.unit.occupantsCount,
                                        amountDue = it.amountDue,
                                    )
                                },
                            )
                            shareReportText(context, report)
                        },
                    )
                }

                item(key = "breakdown_header") {
                    Text(
                        text = stringResource(R.string.calc_breakdown_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                    )
                }

                items(
                    items = result.shares,
                    key = { "share_${it.unit.id}" },
                ) { share ->
                    CalculatedShareRowCard(
                        share = share,
                        splitMethod = result.splitMethod,
                        accentColor = visuals.accentColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun UtilityTypeSelectorGrid(
    selected: UtilityType,
    onSelect: (UtilityType) -> Unit,
) {
    val rows = remember {
        listOf(
            listOf(UtilityType.GAS, UtilityType.WATER),
            listOf(UtilityType.ELECTRICITY, UtilityType.CHARGE),
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowTypes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowTypes.forEach { type ->
                    val visuals = utilityVisuals(type)
                    val isSelected = type == selected
                    val containerColor by animateColorAsState(
                        targetValue = if (isSelected) visuals.containerColor else MaterialTheme.colorScheme.surface,
                        animationSpec = tween(200),
                        label = "utility_bg",
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) visuals.accentColor else MaterialTheme.colorScheme.outlineVariant,
                        animationSpec = tween(200),
                        label = "utility_border",
                    )
                    Card(
                        onClick = { onSelect(type) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("utility_${type.name.lowercase()}_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) visuals.accentColor else MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = visuals.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.surface else visuals.accentColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = stringResource(visuals.titleRes),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChargeInputModeCard(
    selected: ChargeInputMode,
    onSelect: (ChargeInputMode) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.charge_mode_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selected == ChargeInputMode.PER_UNIT_FIXED,
                    onClick = { onSelect(ChargeInputMode.PER_UNIT_FIXED) },
                    label = {
                        Text(
                            text = stringResource(R.string.charge_mode_per_unit),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("charge_mode_per_unit"),
                )
                FilterChip(
                    selected = selected == ChargeInputMode.TOTAL_BUILDING,
                    onClick = { onSelect(ChargeInputMode.TOTAL_BUILDING) },
                    label = {
                        Text(
                            text = stringResource(R.string.charge_mode_total),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("charge_mode_total"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveUnitsPeriodSelectorCard(
    units: List<BuildingUnitEntity>,
    excludedUnitIds: Set<Long>,
    onToggleUnit: (Long) -> Unit,
    onIncludeAll: () -> Unit,
) {
    val activeCount = units.count { it.id !in excludedUnitIds }
    val hasExcluded = excludedUnitIds.isNotEmpty()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${stringResource(R.string.active_units_title)} (${PersianFormatter.toPersianDigits(activeCount.toString())} از ${PersianFormatter.toPersianDigits(units.size.toString())})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (hasExcluded) {
                    TextButton(
                        onClick = onIncludeAll,
                        modifier = Modifier.testTag("active_units_select_all_button"),
                    ) {
                        Text(text = stringResource(R.string.active_units_select_all))
                    }
                }
            }

            Text(
                text = stringResource(R.string.active_units_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                units.forEach { unit ->
                    val isActive = unit.id !in excludedUnitIds
                    FilterChip(
                        selected = isActive,
                        onClick = { onToggleUnit(unit.id) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isActive) Icons.Rounded.Check else Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            Text(
                                text = unit.unitNumber,
                                textDecoration = if (isActive) TextDecoration.None else TextDecoration.LineThrough,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.testTag("period_unit_toggle_${unit.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun HalfYearSelectorCard(
    selected: HalfYearPeriod,
    onSelect: (HalfYearPeriod) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.period_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HalfYearOptionTile(
                    title = stringResource(R.string.period_first_half),
                    subtitle = stringResource(R.string.period_first_half_sub),
                    icon = Icons.Rounded.WbSunny,
                    selected = selected == HalfYearPeriod.FIRST_HALF,
                    onClick = { onSelect(HalfYearPeriod.FIRST_HALF) },
                    testTag = "period_first_half_button",
                    modifier = Modifier.weight(1f),
                )
                HalfYearOptionTile(
                    title = stringResource(R.string.period_second_half),
                    subtitle = stringResource(R.string.period_second_half_sub),
                    icon = Icons.Rounded.AcUnit,
                    selected = selected == HalfYearPeriod.SECOND_HALF,
                    onClick = { onSelect(HalfYearPeriod.SECOND_HALF) },
                    testTag = "period_second_half_button",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HalfYearOptionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(180),
        label = "period_bg",
    )
    Card(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SplitMethodCard(
    utilityType: UtilityType,
    halfYearPeriod: HalfYearPeriod,
    selectedMethod: SplitMethod,
    recommendedMethod: SplitMethod,
    onSelectMethod: (SplitMethod) -> Unit,
) {
    val explanation = BillSplitCalculator.ruleExplanation(utilityType, halfYearPeriod)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.split_method_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (selectedMethod == recommendedMethod) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = stringResource(R.string.smart_rule_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    SplitMethod.BY_OCCUPANTS,
                    SplitMethod.BY_AREA,
                    SplitMethod.EQUAL_PER_UNIT,
                ).forEach { method ->
                    val isSelected = selectedMethod == method
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectMethod(method) },
                        label = {
                            Text(
                                text = splitMethodShortLabel(method),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("split_method_${method.name.lowercase()}"),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp),
                    )
                    AnimatedContent(
                        targetState = explanation,
                        label = "rule_text",
                    ) { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BillInputCard(
    utilityType: UtilityType,
    chargeInputMode: ChargeInputMode,
    amountRaw: String,
    billLabel: String,
    onAmountChange: (String) -> Unit,
    onBillLabelChange: (String) -> Unit,
) {
    val isPerUnitCharge = utilityType == UtilityType.CHARGE &&
        chargeInputMode == ChargeInputMode.PER_UNIT_FIXED
    val parsedAmount = PersianFormatter.parseLongAmount(amountRaw)
    val visualTransformation = remember { PersianThousandVisualTransformation() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = amountRaw,
                onValueChange = onAmountChange,
                visualTransformation = visualTransformation,
                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                label = {
                    Text(
                        if (isPerUnitCharge) {
                            stringResource(R.string.charge_per_unit_amount_label)
                        } else {
                            stringResource(R.string.calc_bill_amount_label)
                        },
                    )
                },
                placeholder = {
                    Text(
                        if (isPerUnitCharge) {
                            stringResource(R.string.charge_per_unit_placeholder)
                        } else {
                            stringResource(R.string.calc_bill_amount_placeholder)
                        },
                    )
                },
                suffix = { Text(stringResource(R.string.currency_toman)) },
                supportingText = if (parsedAmount != null && parsedAmount > 0L) {
                    {
                        Text(
                            text = PersianFormatter.formatToman(parsedAmount),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                } else {
                    null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bill_amount_input"),
            )

            OutlinedTextField(
                value = billLabel,
                onValueChange = onBillLabelChange,
                label = { Text(stringResource(R.string.calc_bill_title_label)) },
                placeholder = { Text(stringResource(R.string.calc_bill_title_placeholder)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bill_label_input"),
            )
        }
    }
}

@Composable
private fun CalculationSummaryCard(
    result: BillCalculationResult,
    accentColor: Color,
    containerColor: Color,
    onSave: () -> Unit,
    onShare: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calculation_summary_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rateLabelFor(result.splitMethod),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${PersianFormatter.formatRate(result.unitRate)} ${stringResource(R.string.currency_toman)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = splitMethodLabel(result.splitMethod),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = PersianFormatter.formatToman(result.totalAmount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            if (result.excludedUnits.isNotEmpty()) {
                val excludedText = result.excludedUnits.joinToString("، ") { it.unitNumber }
                Text(
                    text = "${stringResource(R.string.history_excluded_units_prefix)} $excludedText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider(color = accentColor.copy(alpha = 0.2f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_bill_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.calc_save_bill))
                }
                OutlinedButton(
                    onClick = onShare,
                    border = BorderStroke(1.dp, accentColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accentColor),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_bill_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.calc_share_bill))
                }
            }
        }
    }
}

@Composable
private fun CalculatedShareRowCard(
    share: CalculatedUnitShare,
    splitMethod: SplitMethod,
    accentColor: Color,
) {
    val weightBadge = when (splitMethod) {
        SplitMethod.BY_AREA -> "${PersianFormatter.formatArea(share.unit.areaSqm)} متر²"
        SplitMethod.BY_OCCUPANTS -> "${PersianFormatter.toPersianDigits(share.unit.occupantsCount.toString())} نفر"
        SplitMethod.EQUAL_PER_UNIT -> "سهم مساوی"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calculated_share_unit_${share.unit.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = share.unit.unitNumber,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = weightBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (share.unit.residentName.isNotBlank()) {
                        Text(
                            text = share.unit.residentName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = PersianFormatter.formatToman(share.amountDue),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                    )
                    Text(
                        text = PersianFormatter.formatPercent(share.sharePercentage),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (share.sharePercentage / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}
