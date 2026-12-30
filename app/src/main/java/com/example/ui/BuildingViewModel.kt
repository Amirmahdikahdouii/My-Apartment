package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BillWithShares
import com.example.data.local.BuildingUnitEntity
import com.example.data.local.HalfYearPeriod
import com.example.data.local.SplitMethod
import com.example.data.local.ThemePreference
import com.example.data.local.UnitLedgerEntry
import com.example.data.local.UtilityType
import com.example.data.repository.BuildingRepository
import com.example.domain.BillSplitCalculator
import com.example.domain.CalculationOutcome
import com.example.domain.ChargeInputMode
import com.example.domain.PersianFormatter
import com.example.domain.UnitSorter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    CALCULATOR,
    UNITS,
    HISTORY,
}

data class UnitFinancialSummary(
    val unitId: Long,
    val totalBilled: Long,
    val totalPaid: Long,
    val remainingDebt: Long,
    val unpaidCount: Int,
    val entries: List<UnitLedgerEntry>,
)

data class CalculatorDraft(
    val utilityType: UtilityType = UtilityType.GAS,
    val halfYearPeriod: HalfYearPeriod = PersianFormatter.currentJalaliHalfYear(),
    val splitMethod: SplitMethod = BillSplitCalculator.recommendedSplitMethod(
        UtilityType.GAS,
        PersianFormatter.currentJalaliHalfYear(),
    ),
    val chargeInputMode: ChargeInputMode = ChargeInputMode.PER_UNIT_FIXED,
    val excludedUnitIds: Set<Long> = emptySet(),
    val amountInput: String = "",
    val billLabelInput: String = "",
)

data class BuildingUiState(
    val selectedTab: AppTab = AppTab.CALCULATOR,
    val selectedLedgerUnitId: Long? = null,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val buildingName: String = "ساختمان من",
    val units: List<BuildingUnitEntity> = emptyList(),
    val bills: List<BillWithShares> = emptyList(),
    val unitFinancialSummaries: Map<Long, UnitFinancialSummary> = emptyMap(),
    val historyFilter: UtilityType? = null,
    val draft: CalculatorDraft = CalculatorDraft(),
    val calculationOutcome: CalculationOutcome = CalculationOutcome.NoUnits,
    val totalAreaSqm: Double = 0.0,
    val totalOccupants: Int = 0,
    val totalBuildingUnpaidDebt: Long = 0L,
)

class BuildingViewModel(
    private val repository: BuildingRepository,
) : ViewModel() {

    private val selectedTab = MutableStateFlow(AppTab.CALCULATOR)
    private val selectedLedgerUnitId = MutableStateFlow<Long?>(null)
    private val historyFilter = MutableStateFlow<UtilityType?>(null)
    private val draft = MutableStateFlow(CalculatorDraft())

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val prefsFlow = combine(
        repository.themePreference,
        repository.buildingName,
        repository.hasCustomUnitOrder,
    ) { theme, name, customOrder ->
        Triple(theme, name, customOrder)
    }

    private val persistedFlow = combine(
        repository.units,
        repository.billsWithShares,
        repository.ledgerEntries,
        prefsFlow,
    ) { units, bills, ledger, (theme, name, customOrder) ->
        val orderedUnits = if (customOrder) units else UnitSorter.sortByFloorAndUnit(units)
        PersistedData(orderedUnits, bills, ledger, theme, name)
    }

    val uiState: StateFlow<BuildingUiState> = combine(
        persistedFlow,
        selectedTab,
        selectedLedgerUnitId,
        historyFilter,
        draft,
    ) { persisted, tab, ledgerUnitId, filter, currentDraft ->
        val validUnitIds = persisted.units.map { it.id }.toSet()
        val sanitizedExcluded = currentDraft.excludedUnitIds.intersect(validUnitIds)
        val cleanDraft = if (sanitizedExcluded != currentDraft.excludedUnitIds) {
            currentDraft.copy(excludedUnitIds = sanitizedExcluded)
        } else {
            currentDraft
        }

        val parsedAmount = PersianFormatter.parseLongAmount(cleanDraft.amountInput) ?: 0L
        val outcome = BillSplitCalculator.calculate(
            allUnits = persisted.units,
            excludedUnitIds = sanitizedExcluded,
            enteredAmount = parsedAmount,
            utilityType = cleanDraft.utilityType,
            halfYearPeriod = cleanDraft.halfYearPeriod,
            splitMethod = cleanDraft.splitMethod,
            chargeInputMode = cleanDraft.chargeInputMode,
        )

        val filteredBills = if (filter == null) {
            persisted.bills
        } else {
            persisted.bills.filter { it.bill.parsedUtilityType == filter }
        }

        val entriesByUnit = persisted.ledger.groupBy { it.unitId }
        val financialSummaries = persisted.units.associate { unit ->
            val unitEntries = entriesByUnit[unit.id].orEmpty()
            val totalBilled = unitEntries.sumOf { it.amountDue }
            val totalPaid = unitEntries.filter { it.isPaid }.sumOf { it.amountDue }
            val remainingDebt = (totalBilled - totalPaid).coerceAtLeast(0L)
            val unpaidCount = unitEntries.count { !it.isPaid }
            unit.id to UnitFinancialSummary(
                unitId = unit.id,
                totalBilled = totalBilled,
                totalPaid = totalPaid,
                remainingDebt = remainingDebt,
                unpaidCount = unpaidCount,
                entries = unitEntries,
            )
        }

        val totalUnpaid = persisted.ledger.filter { !it.isPaid }.sumOf { it.amountDue }
        val activeLedgerId = ledgerUnitId?.takeIf { it in validUnitIds }

        BuildingUiState(
            selectedTab = tab,
            selectedLedgerUnitId = activeLedgerId,
            themePreference = persisted.theme,
            buildingName = persisted.buildingName,
            units = persisted.units,
            bills = filteredBills,
            unitFinancialSummaries = financialSummaries,
            historyFilter = filter,
            draft = cleanDraft,
            calculationOutcome = outcome,
            totalAreaSqm = persisted.units.sumOf { it.areaSqm },
            totalOccupants = persisted.units.sumOf { it.occupantsCount },
            totalBuildingUnpaidDebt = totalUnpaid,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BuildingUiState(),
    )

    fun selectTab(tab: AppTab) {
        selectedLedgerUnitId.value = null
        selectedTab.value = tab
    }

    fun openUnitLedger(unitId: Long) {
        selectedLedgerUnitId.value = unitId
    }

    fun closeUnitLedger() {
        selectedLedgerUnitId.value = null
    }

    fun toggleDarkLight(currentlyDark: Boolean) {
        viewModelScope.launch {
            repository.setThemePreference(
                if (currentlyDark) ThemePreference.LIGHT else ThemePreference.DARK,
            )
        }
    }

    fun updateBuildingName(name: String) {
        viewModelScope.launch {
            repository.setBuildingName(name)
        }
    }

    fun selectUtilityType(type: UtilityType) {
        draft.update { current ->
            val recommended = BillSplitCalculator.recommendedSplitMethod(type, current.halfYearPeriod)
            current.copy(
                utilityType = type,
                splitMethod = recommended,
            )
        }
    }

    fun selectHalfYearPeriod(period: HalfYearPeriod) {
        draft.update { current ->
            val recommended = BillSplitCalculator.recommendedSplitMethod(current.utilityType, period)
            current.copy(
                halfYearPeriod = period,
                splitMethod = recommended,
            )
        }
    }

    fun selectSplitMethod(method: SplitMethod) {
        draft.update { it.copy(splitMethod = method) }
    }

    fun selectChargeInputMode(mode: ChargeInputMode) {
        draft.update { it.copy(chargeInputMode = mode) }
    }

    fun toggleUnitIncludedInBill(unitId: Long) {
        draft.update { current ->
            val nextExcluded = if (unitId in current.excludedUnitIds) {
                current.excludedUnitIds - unitId
            } else {
                current.excludedUnitIds + unitId
            }
            current.copy(excludedUnitIds = nextExcluded)
        }
    }

    fun includeAllUnitsInBill() {
        draft.update { it.copy(excludedUnitIds = emptySet()) }
    }

    fun updateAmountInput(rawInput: String) {
        val digitsOnly = PersianFormatter.normalizeDigitsToAscii(rawInput)
            .filter { it.isDigit() }
            .take(12)
        draft.update { it.copy(amountInput = digitsOnly) }
    }

    fun updateBillLabelInput(label: String) {
        draft.update { it.copy(billLabelInput = label.take(60)) }
    }

    fun saveCurrentBill() {
        val state = uiState.value
        val success = state.calculationOutcome as? CalculationOutcome.Success ?: return
        viewModelScope.launch {
            repository.saveCalculatedBill(
                result = success.result,
                billLabel = state.draft.billLabelInput,
            )
            draft.update {
                it.copy(
                    amountInput = "",
                    billLabelInput = "",
                    excludedUnitIds = emptySet(),
                )
            }
            _events.emit(UiEvent.BillSaved)
        }
    }

    fun setHistoryFilter(type: UtilityType?) {
        historyFilter.value = type
    }

    fun toggleSharePaid(shareId: Long, isPaid: Boolean) {
        viewModelScope.launch {
            repository.setSharePaid(shareId, isPaid)
        }
    }

    fun deleteBill(billId: Long) {
        viewModelScope.launch {
            repository.deleteBill(billId)
        }
    }

    fun addOrUpdateUnit(
        existingId: Long?,
        unitNumber: String,
        residentName: String,
        floor: Int,
        areaSqm: Double,
        occupantsCount: Int,
    ) {
        viewModelScope.launch {
            if (existingId == null || existingId == 0L) {
                repository.addUnit(
                    unitNumber = unitNumber,
                    residentName = residentName,
                    floor = floor,
                    areaSqm = areaSqm,
                    occupantsCount = occupantsCount,
                )
            } else {
                val existing = uiState.value.units.firstOrNull { it.id == existingId }
                repository.updateUnit(
                    BuildingUnitEntity(
                        id = existingId,
                        unitNumber = unitNumber.trim(),
                        residentName = residentName.trim(),
                        floor = floor,
                        areaSqm = areaSqm,
                        occupantsCount = occupantsCount,
                        sortOrder = existing?.sortOrder ?: 0,
                        createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                    ),
                )
            }
        }
    }

    fun moveUnitUp(unitId: Long) {
        val current = uiState.value.units.toMutableList()
        val index = current.indexOfFirst { it.id == unitId }
        if (index <= 0) return
        val item = current.removeAt(index)
        current.add(index - 1, item)
        viewModelScope.launch {
            repository.persistUnitsOrder(current, isCustomManualOrder = true)
        }
    }

    fun moveUnitDown(unitId: Long) {
        val current = uiState.value.units.toMutableList()
        val index = current.indexOfFirst { it.id == unitId }
        if (index < 0 || index >= current.lastIndex) return
        val item = current.removeAt(index)
        current.add(index + 1, item)
        viewModelScope.launch {
            repository.persistUnitsOrder(current, isCustomManualOrder = true)
        }
    }

    fun reorderUnits(reordered: List<BuildingUnitEntity>) {
        if (reordered.isEmpty()) return
        viewModelScope.launch {
            repository.persistUnitsOrder(reordered, isCustomManualOrder = true)
        }
    }

    fun autoSortUnitsByFloorAndNumber() {
        val sorted = UnitSorter.sortByFloorAndUnit(uiState.value.units)
        viewModelScope.launch {
            repository.persistUnitsOrder(sorted, isCustomManualOrder = false)
        }
    }

    fun quickCreateUnits(count: Int, defaultAreaSqm: Double, defaultOccupants: Int) {
        if (count <= 0) return
        val existingCount = uiState.value.units.size
        val clampedCount = count.coerceIn(1, 50)
        val batch = (1..clampedCount).map { idx ->
            val number = existingCount + idx
            BuildingUnitEntity(
                unitNumber = "واحد ${PersianFormatter.toPersianDigits(number.toString())}",
                residentName = "",
                floor = ((number - 1) / 2) + 1,
                areaSqm = defaultAreaSqm,
                occupantsCount = defaultOccupants,
            )
        }
        viewModelScope.launch {
            repository.addUnitsBatch(batch)
        }
    }

    fun deleteUnit(unitId: Long) {
        viewModelScope.launch {
            repository.deleteUnit(unitId)
        }
    }

    private data class PersistedData(
        val units: List<BuildingUnitEntity>,
        val bills: List<BillWithShares>,
        val ledger: List<UnitLedgerEntry>,
        val theme: ThemePreference,
        val buildingName: String,
    )

    sealed interface UiEvent {
        data object BillSaved : UiEvent
    }

    companion object {
        fun factory(repository: BuildingRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BuildingViewModel(repository) as T
                }
            }
    }
}
