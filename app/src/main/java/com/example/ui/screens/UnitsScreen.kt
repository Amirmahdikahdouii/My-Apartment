package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.local.BuildingUnitEntity
import com.example.domain.PersianFormatter
import com.example.ui.UnitFinancialSummary
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.LocalUtilityColors
import kotlinx.coroutines.launch

@Composable
fun UnitsScreen(
    units: List<BuildingUnitEntity>,
    unitFinancialSummaries: Map<Long, UnitFinancialSummary>,
    totalAreaSqm: Double,
    totalOccupants: Int,
    onAddOrUpdateUnit: (
        existingId: Long?,
        unitNumber: String,
        residentName: String,
        floor: Int,
        areaSqm: Double,
        occupantsCount: Int,
    ) -> Unit,
    onQuickCreateUnits: (count: Int, defaultAreaSqm: Double, defaultOccupants: Int) -> Unit,
    onMoveUnitUp: (Long) -> Unit,
    onMoveUnitDown: (Long) -> Unit,
    onReorderUnits: (List<BuildingUnitEntity>) -> Unit,
    onAutoSortUnits: () -> Unit,
    onOpenUnitLedger: (Long) -> Unit,
    onDeleteUnit: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingUnit by remember { mutableStateOf<BuildingUnitEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showQuickSetupDialog by remember { mutableStateOf(false) }
    var deletingUnit by remember { mutableStateOf<BuildingUnitEntity?>(null) }
    var isReorderMode by remember { mutableStateOf(false) }

    val lazyListState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    var localUnits by remember { mutableStateOf(units) }
    var draggedUnitId by remember { mutableStateOf<Long?>(null) }
    var dragDeltaY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(units, draggedUnitId) {
        if (draggedUnitId == null) {
            localUnits = units
        }
    }

    val latestOnReorder by rememberUpdatedState(onReorderUnits)

    fun startDrag(unitId: Long) {
        draggedUnitId = unitId
        dragDeltaY = 0f
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun updateDrag(deltaY: Float) {
        val activeId = draggedUnitId ?: return
        dragDeltaY += deltaY

        val layoutInfo = lazyListState.layoutInfo
        val draggedInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == activeId } ?: return
        val draggedCenterY = draggedInfo.offset + (draggedInfo.size / 2f) + dragDeltaY

        val targetInfo = layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.key is Long &&
                item.key != activeId &&
                draggedCenterY >= item.offset &&
                draggedCenterY <= (item.offset + item.size)
        }

        if (targetInfo != null) {
            val targetId = targetInfo.key as Long
            val currentList = localUnits.toMutableList()
            val fromIndex = currentList.indexOfFirst { it.id == activeId }
            val toIndex = currentList.indexOfFirst { it.id == targetId }
            if (fromIndex != -1 && toIndex != -1 && fromIndex != toIndex) {
                val moved = currentList.removeAt(fromIndex)
                currentList.add(toIndex, moved)
                localUnits = currentList
                dragDeltaY -= (targetInfo.offset - draggedInfo.offset).toFloat()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }

        val viewportTop = layoutInfo.viewportStartOffset.toFloat()
        val viewportBottom = layoutInfo.viewportEndOffset.toFloat()
        val edgeThreshold = 110f
        val scrollDelta = when {
            draggedCenterY < viewportTop + edgeThreshold -> -24f
            draggedCenterY > viewportBottom - edgeThreshold -> 24f
            else -> 0f
        }
        if (scrollDelta != 0f) {
            coroutineScope.launch {
                lazyListState.scrollBy(scrollDelta)
            }
        }
    }

    fun finishDrag() {
        if (draggedUnitId != null) {
            val finalOrder = localUnits
            draggedUnitId = null
            dragDeltaY = 0f
            latestOnReorder(finalOrder)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "units_summary") {
                UnitsSummaryBar(
                    unitsCount = localUnits.size,
                    totalAreaSqm = totalAreaSqm,
                    totalOccupants = totalOccupants,
                )
            }

            if (localUnits.isEmpty()) {
                item(key = "units_empty") {
                    EmptyStateCard(
                        icon = Icons.Rounded.Apartment,
                        title = stringResource(R.string.unit_empty_title),
                        description = stringResource(R.string.unit_empty_desc),
                        primaryActionLabel = stringResource(R.string.unit_quick_setup),
                        onPrimaryAction = { showQuickSetupDialog = true },
                        primaryActionTag = "quick_setup_units_button",
                        secondaryAction = {
                            OutlinedButton(
                                onClick = { showAddDialog = true },
                                modifier = Modifier.testTag("empty_add_single_unit_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = stringResource(R.string.unit_add_fab))
                            }
                        },
                    )
                }
            } else {
                item(key = "units_quick_actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { showAddDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_unit_button"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.unit_add_fab),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            FilledTonalButton(
                                onClick = { showQuickSetupDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("batch_add_units_button"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.unit_quick_setup),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (localUnits.size > 1) {
                                if (isReorderMode) {
                                    Button(
                                        onClick = { isReorderMode = false },
                                        modifier = Modifier.testTag("reorder_done_button"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.unit_reorder_done),
                                            maxLines = 1,
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { isReorderMode = true },
                                        modifier = Modifier.testTag("reorder_start_button"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapVert,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.unit_reorder_start),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        if (localUnits.size > 1) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isReorderMode) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stringResource(R.string.unit_drag_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(
                                        onClick = onAutoSortUnits,
                                        modifier = Modifier.testTag("auto_sort_floor_unit_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Sort,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.unit_auto_sort_floor),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                itemsIndexed(items = localUnits, key = { _, unit -> unit.id }) { index, unit ->
                    val isDragging = draggedUnitId == unit.id
                    UnitItemCard(
                        unit = unit,
                        orderNumber = index + 1,
                        financialSummary = unitFinancialSummaries[unit.id],
                        isReorderMode = isReorderMode,
                        isDragging = isDragging,
                        dragTranslationY = if (isDragging) dragDeltaY else 0f,
                        canMoveUp = index > 0,
                        canMoveDown = index < localUnits.lastIndex,
                        onMoveUp = { onMoveUnitUp(unit.id) },
                        onMoveDown = { onMoveUnitDown(unit.id) },
                        onDragStart = { startDrag(unit.id) },
                        onDragDelta = { delta -> updateDrag(delta) },
                        onDragEnd = { finishDrag() },
                        onOpenLedger = { onOpenUnitLedger(unit.id) },
                        onEdit = { editingUnit = unit },
                        onDelete = { deletingUnit = unit },
                        modifier = Modifier
                            .zIndex(if (isDragging) 10f else 0f)
                            .then(if (isDragging) Modifier else Modifier.animateItem()),
                    )
                }
            }
        }
    }

    if (showAddDialog || editingUnit != null) {
        val current = editingUnit
        UnitEditorDialog(
            initialUnit = current,
            suggestedNumber = "واحد ${PersianFormatter.toPersianDigits((localUnits.size + 1).toString())}",
            onDismiss = {
                showAddDialog = false
                editingUnit = null
            },
            onSave = { unitNumber, residentName, floor, areaSqm, occupants ->
                onAddOrUpdateUnit(
                    current?.id,
                    unitNumber,
                    residentName,
                    floor,
                    areaSqm,
                    occupants,
                )
                showAddDialog = false
                editingUnit = null
            },
        )
    }

    if (showQuickSetupDialog) {
        QuickSetupUnitsDialog(
            onDismiss = { showQuickSetupDialog = false },
            onConfirm = { count, area, people ->
                onQuickCreateUnits(count, area, people)
                showQuickSetupDialog = false
            },
        )
    }

    deletingUnit?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingUnit = null },
            title = { Text(text = stringResource(R.string.unit_delete_confirm_title)) },
            text = {
                Text(
                    text = "${stringResource(R.string.unit_delete_confirm_msg)} (${target.unitNumber})",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUnit(target.id)
                        deletingUnit = null
                    },
                    modifier = Modifier.testTag("confirm_delete_unit_button"),
                ) {
                    Text(text = stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingUnit = null }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun UnitsSummaryBar(
    unitsCount: Int,
    totalAreaSqm: Double,
    totalOccupants: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SummaryStatTile(
            icon = Icons.Rounded.Apartment,
            label = stringResource(R.string.units_summary_count),
            value = PersianFormatter.toPersianDigits(unitsCount.toString()),
            modifier = Modifier.weight(1f),
        )
        SummaryStatTile(
            icon = Icons.Rounded.SquareFoot,
            label = stringResource(R.string.units_summary_area),
            value = "${PersianFormatter.formatArea(totalAreaSqm)} متر²",
            modifier = Modifier.weight(1f),
        )
        SummaryStatTile(
            icon = Icons.Rounded.Groups,
            label = stringResource(R.string.units_summary_people),
            value = "${PersianFormatter.toPersianDigits(totalOccupants.toString())} نفر",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SummaryStatTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun UnitItemCard(
    unit: BuildingUnitEntity,
    orderNumber: Int,
    financialSummary: UnitFinancialSummary?,
    isReorderMode: Boolean,
    isDragging: Boolean,
    dragTranslationY: Float,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onOpenLedger: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val utilityColors = LocalUtilityColors.current
    val hasEntries = financialSummary != null && financialSummary.entries.isNotEmpty()
    val remainingDebt = financialSummary?.remainingDebt ?: 0L
    val unpaidCount = financialSummary?.unpaidCount ?: 0

    val latestStart by rememberUpdatedState(onDragStart)
    val latestDelta by rememberUpdatedState(onDragDelta)
    val latestEnd by rememberUpdatedState(onDragEnd)

    Card(
        onClick = { if (!isReorderMode && !isDragging) onOpenLedger() },
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = dragTranslationY
                scaleX = if (isDragging) 1.02f else 1f
                scaleY = if (isDragging) 1.02f else 1f
                shadowElevation = if (isDragging) 18f else 0f
            }
            .pointerInput(unit.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { latestStart() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        latestDelta(dragAmount.y)
                    },
                    onDragEnd = { latestEnd() },
                    onDragCancel = { latestEnd() },
                )
            }
            .testTag("unit_card_${unit.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDragging) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        border = BorderStroke(
            width = if (isDragging || isReorderMode) 2.dp else 1.dp,
            color = when {
                isDragging -> MaterialTheme.colorScheme.primary
                isReorderMode -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                else -> MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                    if (isReorderMode) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .pointerInput(unit.id) {
                                    detectVerticalDragGestures(
                                        onDragStart = { latestStart() },
                                        onVerticalDrag = { change, dragAmount ->
                                            change.consume()
                                            latestDelta(dragAmount)
                                        },
                                        onDragEnd = { latestEnd() },
                                        onDragCancel = { latestEnd() },
                                    )
                                }
                                .testTag("drag_handle_unit_${unit.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DragHandle,
                                contentDescription = stringResource(R.string.unit_drag_handle_cd),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = PersianFormatter.toPersianDigits(orderNumber.toString()),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = unit.unitNumber,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = "${stringResource(R.string.unit_floor_prefix)} ${PersianFormatter.toPersianDigits(unit.floor.toString())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (unit.residentName.isNotBlank()) {
                            Text(
                                text = unit.residentName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (isReorderMode) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onMoveUp,
                            enabled = canMoveUp,
                            modifier = Modifier.testTag("move_up_unit_${unit.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = stringResource(R.string.unit_move_up_cd),
                                tint = if (canMoveUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            )
                        }
                        IconButton(
                            onClick = onMoveDown,
                            enabled = canMoveDown,
                            modifier = Modifier.testTag("move_down_unit_${unit.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = stringResource(R.string.unit_move_down_cd),
                                tint = if (canMoveDown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            )
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("edit_unit_${unit.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.unit_edit_cd),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_unit_${unit.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.unit_delete_cd),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                UnitAttributeChip(
                    icon = Icons.Rounded.SquareFoot,
                    label = "${PersianFormatter.formatArea(unit.areaSqm)} ${stringResource(R.string.unit_sqm_suffix)}",
                    modifier = Modifier.weight(1f),
                )
                UnitAttributeChip(
                    icon = Icons.Rounded.Groups,
                    label = "${PersianFormatter.toPersianDigits(unit.occupantsCount.toString())} ${stringResource(R.string.unit_person_suffix)}",
                    modifier = Modifier.weight(1f),
                )
            }

            if (!isReorderMode) {
                Spacer(modifier = Modifier.height(10.dp))
                val statusContainer = when {
                    !hasEntries -> MaterialTheme.colorScheme.surfaceContainerLow
                    remainingDebt > 0L -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                    else -> utilityColors.paidContainer.copy(alpha = 0.55f)
                }
                val statusColor = when {
                    !hasEntries -> MaterialTheme.colorScheme.onSurfaceVariant
                    remainingDebt > 0L -> MaterialTheme.colorScheme.error
                    else -> utilityColors.paidAccent
                }
                val statusText = when {
                    !hasEntries -> stringResource(R.string.unit_status_no_bills)
                    remainingDebt > 0L ->
                        "${stringResource(R.string.unit_status_debt_prefix)} ${PersianFormatter.formatToman(remainingDebt)} (${PersianFormatter.toPersianDigits(unpaidCount.toString())} مورد)"
                    else -> stringResource(R.string.unit_status_settled)
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenLedger)
                        .testTag("open_ledger_unit_${unit.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = stringResource(R.string.unit_open_ledger),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitAttributeChip(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UnitEditorDialog(
    initialUnit: BuildingUnitEntity?,
    suggestedNumber: String,
    onDismiss: () -> Unit,
    onSave: (
        unitNumber: String,
        residentName: String,
        floor: Int,
        areaSqm: Double,
        occupantsCount: Int,
    ) -> Unit,
) {
    var unitNumber by remember(initialUnit) {
        mutableStateOf(initialUnit?.unitNumber ?: suggestedNumber)
    }
    var residentName by remember(initialUnit) {
        mutableStateOf(initialUnit?.residentName ?: "")
    }
    var floor by remember(initialUnit) {
        mutableIntStateOf(initialUnit?.floor ?: 1)
    }
    var areaInput by remember(initialUnit) {
        mutableStateOf(
            initialUnit?.areaSqm?.let {
                if (it == it.toLong().toDouble()) it.toLong().toString() else it.toString()
            } ?: "90",
        )
    }
    var occupantsCount by remember(initialUnit) {
        mutableIntStateOf(initialUnit?.occupantsCount ?: 2)
    }
    var showValidationError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialUnit == null) {
                    stringResource(R.string.unit_add_title)
                } else {
                    stringResource(R.string.unit_edit_title)
                },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = unitNumber,
                    onValueChange = {
                        unitNumber = it
                        showValidationError = false
                    },
                    label = { Text(stringResource(R.string.unit_number_label)) },
                    placeholder = { Text(stringResource(R.string.unit_number_placeholder)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("unit_number_input"),
                )

                OutlinedTextField(
                    value = residentName,
                    onValueChange = { residentName = it },
                    label = { Text(stringResource(R.string.unit_resident_label)) },
                    placeholder = { Text(stringResource(R.string.unit_resident_placeholder)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("unit_resident_input"),
                )

                OutlinedTextField(
                    value = areaInput,
                    onValueChange = { raw ->
                        val cleaned = PersianFormatter.normalizeDigitsToAscii(raw)
                            .filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) {
                            areaInput = cleaned
                            showValidationError = false
                        }
                    },
                    label = { Text(stringResource(R.string.unit_area_label)) },
                    suffix = { Text("متر²") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("unit_area_input"),
                )

                NumberStepperRow(
                    label = stringResource(R.string.unit_occupants_label),
                    valueText = "${PersianFormatter.toPersianDigits(occupantsCount.toString())} نفر",
                    onDecrement = { if (occupantsCount > 0) occupantsCount-- },
                    onIncrement = { if (occupantsCount < 30) occupantsCount++ },
                    decrementTag = "occupants_decrement_button",
                    incrementTag = "occupants_increment_button",
                )

                NumberStepperRow(
                    label = stringResource(R.string.unit_floor_label),
                    valueText = "${stringResource(R.string.unit_floor_prefix)} ${PersianFormatter.toPersianDigits(floor.toString())}",
                    onDecrement = { if (floor > -2) floor-- },
                    onIncrement = { if (floor < 50) floor++ },
                    decrementTag = "floor_decrement_button",
                    incrementTag = "floor_increment_button",
                )

                if (showValidationError) {
                    Text(
                        text = stringResource(R.string.unit_validation_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedArea = PersianFormatter.parseDoubleValue(areaInput)
                    if (unitNumber.isBlank() || parsedArea == null || parsedArea <= 0.0) {
                        showValidationError = true
                    } else {
                        onSave(unitNumber.trim(), residentName.trim(), floor, parsedArea, occupantsCount)
                    }
                },
                modifier = Modifier.testTag("save_unit_dialog_button"),
            ) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun NumberStepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    decrementTag: String,
    incrementTag: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.testTag(decrementTag),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = stringResource(R.string.decrease_occupants_cd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.testTag(incrementTag),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.increase_occupants_cd),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSetupUnitsDialog(
    onDismiss: () -> Unit,
    onConfirm: (count: Int, defaultAreaSqm: Double, defaultOccupants: Int) -> Unit,
) {
    var count by remember { mutableIntStateOf(6) }
    var defaultArea by remember { mutableStateOf("90") }
    var defaultOccupants by remember { mutableIntStateOf(2) }
    var errorVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.unit_quick_setup_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NumberStepperRow(
                    label = stringResource(R.string.unit_quick_setup_count),
                    valueText = "${PersianFormatter.toPersianDigits(count.toString())} واحد",
                    onDecrement = { if (count > 1) count-- },
                    onIncrement = { if (count < 40) count++ },
                    decrementTag = "quick_count_dec",
                    incrementTag = "quick_count_inc",
                )

                OutlinedTextField(
                    value = defaultArea,
                    onValueChange = { raw ->
                        val cleaned = PersianFormatter.normalizeDigitsToAscii(raw)
                            .filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) {
                            defaultArea = cleaned
                            errorVisible = false
                        }
                    },
                    label = { Text(stringResource(R.string.unit_quick_setup_area)) },
                    suffix = { Text("متر²") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_setup_area_input"),
                )

                NumberStepperRow(
                    label = stringResource(R.string.unit_quick_setup_people),
                    valueText = "${PersianFormatter.toPersianDigits(defaultOccupants.toString())} نفر",
                    onDecrement = { if (defaultOccupants > 1) defaultOccupants-- },
                    onIncrement = { if (defaultOccupants < 15) defaultOccupants++ },
                    decrementTag = "quick_people_dec",
                    incrementTag = "quick_people_inc",
                )

                Text(
                    text = stringResource(R.string.unit_quick_setup_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (errorVisible) {
                    Text(
                        text = stringResource(R.string.unit_validation_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val area = PersianFormatter.parseDoubleValue(defaultArea)
                    if (area == null || area <= 0.0) {
                        errorVisible = true
                    } else {
                        onConfirm(count, area, defaultOccupants)
                    }
                },
                modifier = Modifier.testTag("confirm_quick_setup_button"),
            ) {
                Text(text = stringResource(R.string.action_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}
