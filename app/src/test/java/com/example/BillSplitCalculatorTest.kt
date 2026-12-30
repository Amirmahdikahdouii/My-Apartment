package com.example

import androidx.compose.ui.text.AnnotatedString
import com.example.data.local.BuildingUnitEntity
import com.example.data.local.HalfYearPeriod
import com.example.data.local.SplitMethod
import com.example.data.local.UtilityType
import com.example.domain.BillSplitCalculator
import com.example.domain.CalculationOutcome
import com.example.domain.ChargeInputMode
import com.example.domain.PersianFormatter
import com.example.ui.components.PersianThousandVisualTransformation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BillSplitCalculatorTest {

    private val sampleUnits = listOf(
        BuildingUnitEntity(id = 1, unitNumber = "واحد ۱", areaSqm = 100.0, occupantsCount = 4),
        BuildingUnitEntity(id = 2, unitNumber = "واحد ۲", areaSqm = 80.0, occupantsCount = 2),
        BuildingUnitEntity(id = 3, unitNumber = "واحد ۳", areaSqm = 120.0, occupantsCount = 4),
    )

    @Test
    fun seasonalDefaultsMatchBuildingRules() {
        assertEquals(
            SplitMethod.BY_OCCUPANTS,
            BillSplitCalculator.recommendedSplitMethod(UtilityType.GAS, HalfYearPeriod.FIRST_HALF),
        )
        assertEquals(
            SplitMethod.BY_AREA,
            BillSplitCalculator.recommendedSplitMethod(UtilityType.GAS, HalfYearPeriod.SECOND_HALF),
        )
        assertEquals(
            SplitMethod.BY_AREA,
            BillSplitCalculator.recommendedSplitMethod(UtilityType.WATER, HalfYearPeriod.FIRST_HALF),
        )
        assertEquals(
            SplitMethod.BY_OCCUPANTS,
            BillSplitCalculator.recommendedSplitMethod(UtilityType.WATER, HalfYearPeriod.SECOND_HALF),
        )
        assertEquals(
            SplitMethod.EQUAL_PER_UNIT,
            BillSplitCalculator.recommendedSplitMethod(UtilityType.ELECTRICITY, HalfYearPeriod.FIRST_HALF),
        )
        assertEquals(
            SplitMethod.EQUAL_PER_UNIT,
            BillSplitCalculator.recommendedSplitMethod(UtilityType.CHARGE, HalfYearPeriod.FIRST_HALF),
        )
    }

    @Test
    fun gasSecondHalfSplitsByAreaWithExactRate() {
        val outcome = BillSplitCalculator.calculate(
            allUnits = sampleUnits,
            enteredAmount = 300_000L,
            utilityType = UtilityType.GAS,
            halfYearPeriod = HalfYearPeriod.SECOND_HALF,
            splitMethod = SplitMethod.BY_AREA,
        )
        assertTrue(outcome is CalculationOutcome.Success)
        val result = (outcome as CalculationOutcome.Success).result
        assertEquals(1_000.0, result.unitRate, 0.001)
        assertEquals(100_000L, result.shares[0].amountDue)
        assertEquals(80_000L, result.shares[1].amountDue)
        assertEquals(120_000L, result.shares[2].amountDue)
        assertEquals(300_000L, result.shares.sumOf { it.amountDue })
    }

    @Test
    fun excludedUnitsAreOmittedFromPeriodCalculation() {
        val outcome = BillSplitCalculator.calculate(
            allUnits = sampleUnits,
            excludedUnitIds = setOf(2L),
            enteredAmount = 220_000L,
            utilityType = UtilityType.GAS,
            halfYearPeriod = HalfYearPeriod.SECOND_HALF,
            splitMethod = SplitMethod.BY_AREA,
        )
        assertTrue(outcome is CalculationOutcome.Success)
        val result = (outcome as CalculationOutcome.Success).result
        assertEquals(2, result.shares.size)
        assertEquals(1, result.excludedUnits.size)
        assertEquals(2L, result.excludedUnits.first().id)
        assertEquals(1_000.0, result.unitRate, 0.001)
        assertEquals(100_000L, result.shares[0].amountDue)
        assertEquals(120_000L, result.shares[1].amountDue)
    }

    @Test
    fun monthlyChargePerUnitFixedMultipliesByActiveUnits() {
        val outcome = BillSplitCalculator.calculate(
            allUnits = sampleUnits,
            excludedUnitIds = setOf(3L),
            enteredAmount = 350_000L,
            utilityType = UtilityType.CHARGE,
            halfYearPeriod = HalfYearPeriod.FIRST_HALF,
            splitMethod = SplitMethod.EQUAL_PER_UNIT,
            chargeInputMode = ChargeInputMode.PER_UNIT_FIXED,
        )
        assertTrue(outcome is CalculationOutcome.Success)
        val result = (outcome as CalculationOutcome.Success).result
        assertEquals(700_000L, result.totalAmount)
        assertEquals(2, result.shares.size)
        assertEquals(350_000L, result.shares[0].amountDue)
        assertEquals(350_000L, result.shares[1].amountDue)
    }

    @Test
    fun waterSecondHalfSplitsByOccupantsWithExactSum() {
        val outcome = BillSplitCalculator.calculate(
            allUnits = sampleUnits,
            enteredAmount = 500_000L,
            utilityType = UtilityType.WATER,
            halfYearPeriod = HalfYearPeriod.SECOND_HALF,
            splitMethod = SplitMethod.BY_OCCUPANTS,
        )
        assertTrue(outcome is CalculationOutcome.Success)
        val result = (outcome as CalculationOutcome.Success).result
        assertEquals(50_000.0, result.unitRate, 0.001)
        assertEquals(200_000L, result.shares[0].amountDue)
        assertEquals(100_000L, result.shares[1].amountDue)
        assertEquals(200_000L, result.shares[2].amountDue)
        assertEquals(500_000L, result.shares.sumOf { it.amountDue })
    }

    @Test
    fun equalSplitReconcilesNonDivisibleAmountExactly() {
        val outcome = BillSplitCalculator.calculate(
            allUnits = sampleUnits,
            enteredAmount = 100_000L,
            utilityType = UtilityType.ELECTRICITY,
            halfYearPeriod = HalfYearPeriod.FIRST_HALF,
            splitMethod = SplitMethod.EQUAL_PER_UNIT,
        )
        assertTrue(outcome is CalculationOutcome.Success)
        val result = (outcome as CalculationOutcome.Success).result
        assertEquals(100_000L, result.shares.sumOf { it.amountDue })
    }

    @Test
    fun persianThousandVisualTransformationMapsCursorAccurately() {
        val vt = PersianThousandVisualTransformation()

        val four = vt.filter(AnnotatedString("1234"))
        assertEquals("۱,۲۳۴", four.text.text)
        assertEquals(5, four.offsetMapping.originalToTransformed(4))
        assertEquals(4, four.offsetMapping.transformedToOriginal(5))

        val five = vt.filter(AnnotatedString("12345"))
        assertEquals("۱۲,۳۴۵", five.text.text)
        assertEquals(6, five.offsetMapping.originalToTransformed(5))
        assertEquals(5, five.offsetMapping.transformedToOriginal(6))

        val seven = vt.filter(AnnotatedString("1250000"))
        assertEquals("۱,۲۵۰,۰۰۰", seven.text.text)
        assertEquals(9, seven.offsetMapping.originalToTransformed(7))
        assertEquals(7, seven.offsetMapping.transformedToOriginal(9))
        assertEquals(0, seven.offsetMapping.originalToTransformed(0))
        assertEquals(0, seven.offsetMapping.transformedToOriginal(0))
    }

    @Test
    fun unitSorterOrdersLowerFloorsFirstAndNaturalUnitNumbers() {
        val unsorted = listOf(
            BuildingUnitEntity(id = 1, unitNumber = "واحد ۳", floor = 2, areaSqm = 90.0, occupantsCount = 2),
            BuildingUnitEntity(id = 2, unitNumber = "واحد ۱۰", floor = 3, areaSqm = 90.0, occupantsCount = 2),
            BuildingUnitEntity(id = 3, unitNumber = "واحد ۲", floor = 2, areaSqm = 90.0, occupantsCount = 2),
            BuildingUnitEntity(id = 4, unitNumber = "واحد ۱", floor = 1, areaSqm = 90.0, occupantsCount = 2),
            BuildingUnitEntity(id = 5, unitNumber = "واحد ۹", floor = 3, areaSqm = 90.0, occupantsCount = 2),
        )
        val sorted = com.example.domain.UnitSorter.sortByFloorAndUnit(unsorted)
        assertEquals(
            listOf("واحد ۱", "واحد ۲", "واحد ۳", "واحد ۹", "واحد ۱۰"),
            sorted.map { it.unitNumber },
        )
    }

    @Test
    fun persianDigitsParseAndFormatCorrectly() {
        assertEquals(1_250_000L, PersianFormatter.parseLongAmount("۱,۲۵۰,۰۰۰"))
        assertEquals("۱,۲۵۰,۰۰۰ تومان", PersianFormatter.formatToman(1_250_000L))
    }
}
