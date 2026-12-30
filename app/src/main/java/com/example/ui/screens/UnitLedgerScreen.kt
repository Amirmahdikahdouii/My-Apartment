package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BuildingUnitEntity
import com.example.data.local.UnitLedgerEntry
import com.example.data.local.UtilityType
import com.example.domain.BillSplitCalculator
import com.example.domain.PersianFormatter
import com.example.ui.UnitFinancialSummary
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.shareReportText
import com.example.ui.components.utilityVisuals
import com.example.ui.theme.LocalUtilityColors

private enum class LedgerStatusFilter {
    ALL,
    UNPAID_ONLY,
    PAID_ONLY,
}

@Composable
fun UnitLedgerScreen(
    buildingName: String,
    unit: BuildingUnitEntity,
    summary: UnitFinancialSummary,
    onToggleSharePaid: (shareId: Long, isPaid: Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val utilityColors = LocalUtilityColors.current
    var statusFilter by remember { mutableStateOf(LedgerStatusFilter.ALL) }
    var categoryFilter by remember { mutableStateOf<UtilityType?>(null) }

    val filteredEntries = remember(summary.entries, statusFilter, categoryFilter) {
        summary.entries.filter { entry ->
            val statusMatches = when (statusFilter) {
                LedgerStatusFilter.ALL -> true
                LedgerStatusFilter.UNPAID_ONLY -> !entry.isPaid
                LedgerStatusFilter.PAID_ONLY -> entry.isPaid
            }
            val categoryMatches = categoryFilter == null || entry.parsedUtilityType == categoryFilter
            statusMatches && categoryMatches
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "ledger_header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("ledger_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.ledger_back_cd),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Column {
                            Text(
                                text = unit.unitNumber,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val subtitle = buildString {
                                if (unit.residentName.isNotBlank()) {
                                    append(unit.residentName)
                                    append(" • ")
                                }
                                append("${PersianFormatter.formatArea(unit.areaSqm)} متر² • ${PersianFormatter.toPersianDigits(unit.occupantsCount.toString())} نفر")
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            val report = BillSplitCalculator.formatUnitStatementReport(
                                buildingName = buildingName,
                                unit = unit,
                                entries = summary.entries,
                            )
                            shareReportText(context, report)
                        },
                        modifier = Modifier.testTag("ledger_share_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.ledger_share_cd),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        item(key = "ledger_summary_cards") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LedgerMetricCard(
                    title = stringResource(R.string.ledger_total_billed),
                    amount = summary.totalBilled,
                    accentColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.weight(1f),
                )
                LedgerMetricCard(
                    title = stringResource(R.string.ledger_total_paid),
                    amount = summary.totalPaid,
                    accentColor = utilityColors.paidAccent,
                    containerColor = utilityColors.paidContainer.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f),
                )
                LedgerMetricCard(
                    title = stringResource(R.string.ledger_remaining_debt),
                    amount = summary.remainingDebt,
                    accentColor = if (summary.remainingDebt > 0L) {
                        MaterialTheme.colorScheme.error
                    } else {
                        utilityColors.paidAccent
                    },
                    containerColor = if (summary.remainingDebt > 0L) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                    } else {
                        utilityColors.paidContainer.copy(alpha = 0.45f)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item(key = "ledger_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = statusFilter == LedgerStatusFilter.ALL,
                            onClick = { statusFilter = LedgerStatusFilter.ALL },
                            label = { Text(stringResource(R.string.history_filter_all)) },
                            modifier = Modifier.testTag("ledger_status_all"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = statusFilter == LedgerStatusFilter.UNPAID_ONLY,
                            onClick = { statusFilter = LedgerStatusFilter.UNPAID_ONLY },
                            label = { Text(stringResource(R.string.ledger_filter_unpaid)) },
                            modifier = Modifier.testTag("ledger_status_unpaid"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = statusFilter == LedgerStatusFilter.PAID_ONLY,
                            onClick = { statusFilter = LedgerStatusFilter.PAID_ONLY },
                            label = { Text(stringResource(R.string.ledger_filter_paid)) },
                            modifier = Modifier.testTag("ledger_status_paid"),
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = categoryFilter == null,
                            onClick = { categoryFilter = null },
                            label = { Text(stringResource(R.string.history_filter_all)) },
                        )
                    }
                    items(UtilityType.entries) { type ->
                        val visuals = utilityVisuals(type)
                        FilterChip(
                            selected = categoryFilter == type,
                            onClick = { categoryFilter = type },
                            leadingIcon = {
                                Icon(
                                    imageVector = visuals.icon,
                                    contentDescription = null,
                                    tint = visuals.accentColor,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text(stringResource(visuals.shortTitleRes)) },
                            modifier = Modifier.testTag("ledger_cat_${type.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        if (filteredEntries.isEmpty()) {
            item(key = "ledger_empty") {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = stringResource(R.string.ledger_empty_title),
                    description = stringResource(R.string.ledger_empty_desc),
                )
            }
        } else {
            item(key = "ledger_hint") {
                Text(
                    text = stringResource(R.string.ledger_tap_to_toggle_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            items(items = filteredEntries, key = { it.shareId }) { entry ->
                LedgerEntryRowCard(
                    entry = entry,
                    onTogglePaid = { onToggleSharePaid(entry.shareId, !entry.isPaid) },
                )
            }
        }
    }
}

@Composable
private fun LedgerMetricCard(
    title: String,
    amount: Long,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = PersianFormatter.formatInteger(amount),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.currency_toman),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LedgerEntryRowCard(
    entry: UnitLedgerEntry,
    onTogglePaid: () -> Unit,
) {
    val visuals = utilityVisuals(entry.parsedUtilityType)
    val utilityColors = LocalUtilityColors.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ledger_entry_${entry.shareId}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (entry.isPaid) {
                utilityColors.paidAccent.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onTogglePaid)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(visuals.containerColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = visuals.icon,
                        contentDescription = null,
                        tint = visuals.accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val label = buildString {
                        append(stringResource(visuals.titleRes))
                        if (entry.billLabel.isNotBlank()) {
                            append(" • ")
                            append(entry.billLabel)
                        }
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = PersianFormatter.formatJalaliDate(entry.billCreatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (entry.isPaid && entry.paidAt != null) {
                        Text(
                            text = "${stringResource(R.string.ledger_paid_date_prefix)} ${PersianFormatter.formatJalaliDate(entry.paidAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = utilityColors.paidAccent,
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = PersianFormatter.formatToman(entry.amountDue),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.isPaid) utilityColors.paidAccent else MaterialTheme.colorScheme.error,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (entry.isPaid) {
                            stringResource(R.string.history_paid_label)
                        } else {
                            stringResource(R.string.history_unpaid_label)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entry.isPaid) utilityColors.paidAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = if (entry.isPaid) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.RadioButtonUnchecked
                        },
                        contentDescription = null,
                        tint = if (entry.isPaid) utilityColors.paidAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
