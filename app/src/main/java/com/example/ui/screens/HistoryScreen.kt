package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BillWithShares
import com.example.data.local.SplitMethod
import com.example.data.local.UtilityType
import com.example.domain.BillSplitCalculator
import com.example.domain.PersianFormatter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.halfYearLabel
import com.example.ui.components.rateLabelFor
import com.example.ui.components.shareReportText
import com.example.ui.components.splitMethodShortLabel
import com.example.ui.components.utilityVisuals
import com.example.ui.theme.LocalUtilityColors

@Composable
fun HistoryScreen(
    buildingName: String,
    bills: List<BillWithShares>,
    selectedFilter: UtilityType?,
    onSelectFilter: (UtilityType?) -> Unit,
    onToggleSharePaid: (shareId: Long, isPaid: Boolean) -> Unit,
    onDeleteBill: (billId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var deletingBill by remember { mutableStateOf<BillWithShares?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "history_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { onSelectFilter(null) },
                        label = { Text(stringResource(R.string.history_filter_all)) },
                        modifier = Modifier.testTag("history_filter_all"),
                    )
                }
                items(UtilityType.entries) { type ->
                    val visuals = utilityVisuals(type)
                    FilterChip(
                        selected = selectedFilter == type,
                        onClick = { onSelectFilter(type) },
                        leadingIcon = {
                            Icon(
                                imageVector = visuals.icon,
                                contentDescription = null,
                                tint = visuals.accentColor,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = { Text(stringResource(visuals.shortTitleRes)) },
                        modifier = Modifier.testTag("history_filter_${type.name.lowercase()}"),
                    )
                }
            }
        }

        if (bills.isEmpty()) {
            item(key = "history_empty") {
                EmptyStateCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = stringResource(R.string.history_empty_title),
                    description = stringResource(R.string.history_empty_desc),
                )
            }
        } else {
            items(items = bills, key = { it.bill.id }) { item ->
                HistoryBillCard(
                    item = item,
                    onToggleSharePaid = onToggleSharePaid,
                    onShare = {
                        val b = item.bill
                        val report = BillSplitCalculator.formatShareReport(
                            buildingName = buildingName,
                            billTitle = b.billLabel,
                            utilityType = b.parsedUtilityType,
                            halfYearPeriod = b.parsedHalfYearPeriod,
                            splitMethod = b.parsedSplitMethod,
                            totalAmount = b.totalAmount,
                            unitRate = b.unitRate,
                            dateLabel = PersianFormatter.formatJalaliDate(b.createdAt),
                            excludedUnitsSummary = b.excludedUnitsSummary,
                            shares = item.shares.map { s ->
                                BillSplitCalculator.ShareLine(
                                    unitNumber = s.unitNumber,
                                    residentName = s.residentName,
                                    areaSqm = s.areaSqm,
                                    occupantsCount = s.occupantsCount,
                                    amountDue = s.amountDue,
                                    isPaid = s.isPaid,
                                )
                            },
                        )
                        shareReportText(context, report)
                    },
                    onDelete = { deletingBill = item },
                )
            }
        }
    }

    deletingBill?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingBill = null },
            title = { Text(text = stringResource(R.string.history_delete_confirm_title)) },
            text = { Text(text = stringResource(R.string.history_delete_confirm_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBill(target.bill.id)
                        deletingBill = null
                    },
                    modifier = Modifier.testTag("confirm_delete_bill_button"),
                ) {
                    Text(text = stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingBill = null }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun HistoryBillCard(
    item: BillWithShares,
    onToggleSharePaid: (shareId: Long, isPaid: Boolean) -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    val bill = item.bill
    val visuals = utilityVisuals(bill.parsedUtilityType)
    val utilityColors = LocalUtilityColors.current
    var expanded by remember(bill.id) { mutableStateOf(false) }

    val paidCount = item.shares.count { it.isPaid }
    val totalCount = item.shares.size
    val paidProgress = if (totalCount > 0) paidCount.toFloat() / totalCount.toFloat() else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_bill_card_${bill.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(visuals.containerColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = visuals.icon,
                                contentDescription = null,
                                tint = visuals.accentColor,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            val titleText = buildString {
                                append(stringResource(visuals.titleRes))
                                if (bill.billLabel.isNotBlank()) {
                                    append(" • ")
                                    append(bill.billLabel)
                                }
                            }
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val metaText = if (
                                bill.parsedUtilityType == UtilityType.GAS ||
                                bill.parsedUtilityType == UtilityType.WATER
                            ) {
                                "${PersianFormatter.formatJalaliDate(bill.createdAt)} • ${halfYearLabel(bill.parsedHalfYearPeriod)}"
                            } else {
                                PersianFormatter.formatJalaliDate(bill.createdAt)
                            }
                            Text(
                                text = metaText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (bill.excludedUnitsSummary.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "${stringResource(R.string.history_excluded_units_prefix)} ${bill.excludedUnitsSummary}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = PersianFormatter.formatToman(bill.totalAmount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = visuals.accentColor,
                        )
                        Text(
                            text = "${splitMethodShortLabel(bill.parsedSplitMethod)} • ${rateLabelFor(bill.parsedSplitMethod)}: ${PersianFormatter.formatRate(bill.unitRate)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("share_history_bill_${bill.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.history_share_cd),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_history_bill_${bill.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.history_delete_cd),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { paidProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = utilityColors.paidAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                    )
                    Text(
                        text = "${PersianFormatter.toPersianDigits(paidCount.toString())} از ${PersianFormatter.toPersianDigits(totalCount.toString())} تسویه",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (paidCount == totalCount && totalCount > 0) {
                            utilityColors.paidAccent
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item.shares.forEachIndexed { index, share ->
                        val weightText = when (bill.parsedSplitMethod) {
                            SplitMethod.BY_AREA -> "${PersianFormatter.formatArea(share.areaSqm)} متر²"
                            SplitMethod.BY_OCCUPANTS -> "${PersianFormatter.toPersianDigits(share.occupantsCount.toString())} نفر"
                            SplitMethod.EQUAL_PER_UNIT -> "سهم مساوی"
                        }
                        val statusLine = buildString {
                            append(weightText)
                            append(" • ")
                            if (share.isPaid) {
                                append(stringResource(R.string.history_paid_label))
                                if (share.paidAt != null) {
                                    append(" (")
                                    append(PersianFormatter.formatJalaliDate(share.paidAt))
                                    append(")")
                                }
                            } else {
                                append(stringResource(R.string.history_unpaid_label))
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleSharePaid(share.id, !share.isPaid) }
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                .testTag("history_share_toggle_${share.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = if (share.isPaid) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.RadioButtonUnchecked
                                    },
                                    contentDescription = if (share.isPaid) {
                                        stringResource(R.string.history_paid_label)
                                    } else {
                                        stringResource(R.string.history_unpaid_label)
                                    },
                                    tint = if (share.isPaid) {
                                        utilityColors.paidAccent
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${share.unitNumber}${if (share.residentName.isNotBlank()) " (${share.residentName})" else ""}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = statusLine,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (share.isPaid) {
                                            utilityColors.paidAccent
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                            }
                            Text(
                                text = PersianFormatter.formatToman(share.amountDue),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (share.isPaid) {
                                    utilityColors.paidAccent
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                        if (index < item.shares.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}
