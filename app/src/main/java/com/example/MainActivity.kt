package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppPreferences
import com.example.data.local.BuildingDatabase
import com.example.data.local.ThemePreference
import com.example.data.repository.BuildingRepository
import com.example.ui.AppTab
import com.example.ui.BuildingViewModel
import com.example.ui.UnitFinancialSummary
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.UnitLedgerScreen
import com.example.ui.screens.UnitsScreen
import com.example.ui.theme.BuildingManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = BuildingDatabase.getInstance(applicationContext)
        val preferences = AppPreferences(applicationContext)
        val repository = BuildingRepository(database.buildingDao(), preferences)

        setContent {
            val viewModel: BuildingViewModel = viewModel(
                factory = BuildingViewModel.factory(repository),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val isDark = when (uiState.themePreference) {
                ThemePreference.SYSTEM -> systemDark
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                )
            }

            BuildingManagerTheme(darkTheme = isDark) {
                BuildingManagerApp(
                    viewModel = viewModel,
                    isDarkTheme = isDark,
                )
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildingManagerApp(
    viewModel: BuildingViewModel,
    isDarkTheme: Boolean,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.calc_saved_snackbar)
    var showBuildingNameDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                BuildingViewModel.UiEvent.BillSaved -> {
                    snackbarHostState.showSnackbar(savedMessage)
                }
            }
        }
    }

    val selectedLedgerUnit = remember(state.selectedLedgerUnitId, state.units) {
        state.selectedLedgerUnitId?.let { id -> state.units.firstOrNull { it.id == id } }
    }

    if (selectedLedgerUnit == null && state.selectedTab != AppTab.CALCULATOR) {
        BackHandler {
            viewModel.selectTab(AppTab.CALCULATOR)
        }
    }

    val destinations = remember {
        listOf(
            NavDestination(
                tab = AppTab.CALCULATOR,
                labelRes = R.string.nav_calculator,
                selectedIcon = Icons.Rounded.Calculate,
                unselectedIcon = Icons.Outlined.Calculate,
                testTag = "nav_calculator",
            ),
            NavDestination(
                tab = AppTab.UNITS,
                labelRes = R.string.nav_units,
                selectedIcon = Icons.Rounded.Apartment,
                unselectedIcon = Icons.Outlined.Apartment,
                testTag = "nav_units",
            ),
            NavDestination(
                tab = AppTab.HISTORY,
                labelRes = R.string.nav_history,
                selectedIcon = Icons.Rounded.ReceiptLong,
                unselectedIcon = Icons.Outlined.ReceiptLong,
                testTag = "nav_history",
            ),
        )
    }

    val screenTitle = when {
        selectedLedgerUnit != null -> stringResource(R.string.ledger_screen_title)
        state.selectedTab == AppTab.CALCULATOR -> stringResource(R.string.app_name)
        state.selectedTab == AppTab.UNITS -> stringResource(R.string.nav_units)
        else -> stringResource(R.string.nav_history)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleDarkLight(isDarkTheme) },
                            modifier = Modifier.testTag("theme_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = stringResource(R.string.theme_toggle_cd),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        destinations.forEach { dest ->
                            val selected = state.selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        destinations.forEach { dest ->
                            val selected = state.selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)

                    if (selectedLedgerUnit != null) {
                        val summary = state.unitFinancialSummaries[selectedLedgerUnit.id]
                            ?: UnitFinancialSummary(
                                unitId = selectedLedgerUnit.id,
                                totalBilled = 0L,
                                totalPaid = 0L,
                                remainingDebt = 0L,
                                unpaidCount = 0,
                                entries = emptyList(),
                            )
                        UnitLedgerScreen(
                            buildingName = state.buildingName,
                            unit = selectedLedgerUnit,
                            summary = summary,
                            onToggleSharePaid = viewModel::toggleSharePaid,
                            onBack = viewModel::closeUnitLedger,
                            modifier = contentModifier,
                        )
                    } else {
                        when (state.selectedTab) {
                            AppTab.CALCULATOR -> CalculatorScreen(
                                state = state,
                                onEditBuildingName = { showBuildingNameDialog = true },
                                onGoToUnits = { viewModel.selectTab(AppTab.UNITS) },
                                onSelectUtility = viewModel::selectUtilityType,
                                onSelectHalfYear = viewModel::selectHalfYearPeriod,
                                onSelectSplitMethod = viewModel::selectSplitMethod,
                                onSelectChargeInputMode = viewModel::selectChargeInputMode,
                                onToggleUnitIncluded = viewModel::toggleUnitIncludedInBill,
                                onIncludeAllUnits = viewModel::includeAllUnitsInBill,
                                onAmountChange = viewModel::updateAmountInput,
                                onBillLabelChange = viewModel::updateBillLabelInput,
                                onSaveBill = viewModel::saveCurrentBill,
                                modifier = contentModifier,
                            )

                            AppTab.UNITS -> UnitsScreen(
                                units = state.units,
                                unitFinancialSummaries = state.unitFinancialSummaries,
                                totalAreaSqm = state.totalAreaSqm,
                                totalOccupants = state.totalOccupants,
                                onAddOrUpdateUnit = viewModel::addOrUpdateUnit,
                                onQuickCreateUnits = viewModel::quickCreateUnits,
                                onMoveUnitUp = viewModel::moveUnitUp,
                                onMoveUnitDown = viewModel::moveUnitDown,
                                onReorderUnits = viewModel::reorderUnits,
                                onAutoSortUnits = viewModel::autoSortUnitsByFloorAndNumber,
                                onOpenUnitLedger = viewModel::openUnitLedger,
                                onDeleteUnit = viewModel::deleteUnit,
                                modifier = contentModifier,
                            )

                            AppTab.HISTORY -> HistoryScreen(
                                buildingName = state.buildingName,
                                bills = state.bills,
                                selectedFilter = state.historyFilter,
                                onSelectFilter = viewModel::setHistoryFilter,
                                onToggleSharePaid = viewModel::toggleSharePaid,
                                onDeleteBill = viewModel::deleteBill,
                                modifier = contentModifier,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBuildingNameDialog) {
        var nameInput by remember(state.buildingName) { mutableStateOf(state.buildingName) }
        AlertDialog(
            onDismissRequest = { showBuildingNameDialog = false },
            title = { Text(stringResource(R.string.building_name_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it.take(40) },
                    label = { Text(stringResource(R.string.building_name_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("building_name_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateBuildingName(nameInput)
                        showBuildingNameDialog = false
                    },
                    modifier = Modifier.testTag("save_building_name_button"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBuildingNameDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
