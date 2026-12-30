package com.example.domain

import com.example.data.local.BuildingUnitEntity
import com.example.data.local.HalfYearPeriod
import com.example.data.local.SplitMethod
import com.example.data.local.UnitLedgerEntry
import com.example.data.local.UtilityType
import kotlin.math.floor

enum class ChargeInputMode {
    PER_UNIT_FIXED,
    TOTAL_BUILDING,
}

data class CalculatedUnitShare(
    val unit: BuildingUnitEntity,
    val sharePercentage: Double,
    val amountDue: Long,
)

data class BillCalculationResult(
    val utilityType: UtilityType,
    val halfYearPeriod: HalfYearPeriod,
    val splitMethod: SplitMethod,
    val totalAmount: Long,
    val unitRate: Double,
    val totalUnitsCount: Int,
    val totalAreaSqm: Double,
    val totalOccupants: Int,
    val excludedUnits: List<BuildingUnitEntity> = emptyList(),
    val shares: List<CalculatedUnitShare>,
)

sealed interface CalculationOutcome {
    data object NoUnits : CalculationOutcome
    data object NoActiveUnits : CalculationOutcome
    data object ZeroAmount : CalculationOutcome
    data class InvalidDenominator(val splitMethod: SplitMethod) : CalculationOutcome
    data class Success(val result: BillCalculationResult) : CalculationOutcome
}

object BillSplitCalculator {

    fun recommendedSplitMethod(
        utilityType: UtilityType,
        halfYearPeriod: HalfYearPeriod,
    ): SplitMethod = when (utilityType) {
        UtilityType.GAS -> when (halfYearPeriod) {
            HalfYearPeriod.FIRST_HALF -> SplitMethod.BY_OCCUPANTS
            HalfYearPeriod.SECOND_HALF -> SplitMethod.BY_AREA
        }
        UtilityType.WATER -> when (halfYearPeriod) {
            HalfYearPeriod.FIRST_HALF -> SplitMethod.BY_AREA
            HalfYearPeriod.SECOND_HALF -> SplitMethod.BY_OCCUPANTS
        }
        UtilityType.ELECTRICITY -> SplitMethod.EQUAL_PER_UNIT
        UtilityType.CHARGE -> SplitMethod.EQUAL_PER_UNIT
    }

    fun ruleExplanation(
        utilityType: UtilityType,
        halfYearPeriod: HalfYearPeriod,
    ): String = when (utilityType) {
        UtilityType.GAS -> when (halfYearPeriod) {
            HalfYearPeriod.FIRST_HALF ->
                "قانون ۶ ماه اول (گاز): تقسیم بر اساس تعداد نفرات هر واحد (یا مساوی بین واحدها با انتخاب شما)."
            HalfYearPeriod.SECOND_HALF ->
                "قانون ۶ ماه دوم (گاز): به دلیل مصرف گرمایشی، تقسیم دقیق بر اساس متراژ (متر مربع) هر واحد انجام می‌شود."
        }
        UtilityType.WATER -> when (halfYearPeriod) {
            HalfYearPeriod.FIRST_HALF ->
                "قانون ۶ ماه اول (آب): تقسیم بر اساس متراژ (متر مربع) هر واحد انجام می‌شود."
            HalfYearPeriod.SECOND_HALF ->
                "قانون ۶ ماه دوم (آب): تقسیم بر اساس تعداد نفرات ساکن در هر واحد انجام می‌شود."
        }
        UtilityType.ELECTRICITY ->
            "قانون برق مشاع: تقسیم مساوی بین واحدهای فعال این دوره (قابل تغییر به متراژ یا نفرات)."
        UtilityType.CHARGE ->
            "شارژ ماهانه ساختمان: می‌توانید مبلغ ثابت هر واحد را وارد کنید یا مبلغ کل شارژ را بین واحدهای فعال تقسیم نمایید."
    }

    fun calculate(
        allUnits: List<BuildingUnitEntity>,
        excludedUnitIds: Set<Long> = emptySet(),
        enteredAmount: Long,
        utilityType: UtilityType,
        halfYearPeriod: HalfYearPeriod,
        splitMethod: SplitMethod,
        chargeInputMode: ChargeInputMode = ChargeInputMode.TOTAL_BUILDING,
    ): CalculationOutcome {
        if (allUnits.isEmpty()) return CalculationOutcome.NoUnits

        val activeUnits = allUnits.filter { it.id !in excludedUnitIds }
        val excludedUnits = allUnits.filter { it.id in excludedUnitIds }
        if (activeUnits.isEmpty()) return CalculationOutcome.NoActiveUnits
        if (enteredAmount <= 0L) return CalculationOutcome.ZeroAmount

        val effectiveSplitMethod = if (
            utilityType == UtilityType.CHARGE && chargeInputMode == ChargeInputMode.PER_UNIT_FIXED
        ) {
            SplitMethod.EQUAL_PER_UNIT
        } else {
            splitMethod
        }

        val totalAmount = if (
            utilityType == UtilityType.CHARGE && chargeInputMode == ChargeInputMode.PER_UNIT_FIXED
        ) {
            enteredAmount * activeUnits.size.toLong()
        } else {
            enteredAmount
        }

        val totalArea = activeUnits.sumOf { it.areaSqm.coerceAtLeast(0.0) }
        val totalOccupants = activeUnits.sumOf { it.occupantsCount.coerceAtLeast(0) }
        val totalUnitsCount = activeUnits.size

        val weights: List<Double> = when (effectiveSplitMethod) {
            SplitMethod.BY_AREA -> {
                if (totalArea <= 0.0) return CalculationOutcome.InvalidDenominator(effectiveSplitMethod)
                activeUnits.map { it.areaSqm.coerceAtLeast(0.0) }
            }
            SplitMethod.BY_OCCUPANTS -> {
                if (totalOccupants <= 0) return CalculationOutcome.InvalidDenominator(effectiveSplitMethod)
                activeUnits.map { it.occupantsCount.coerceAtLeast(0).toDouble() }
            }
            SplitMethod.EQUAL_PER_UNIT -> {
                activeUnits.map { 1.0 }
            }
        }

        val totalWeight = weights.sum()
        if (totalWeight <= 0.0) return CalculationOutcome.InvalidDenominator(effectiveSplitMethod)

        val unitRate = totalAmount.toDouble() / totalWeight

        // Largest-remainder (Hamilton) allocation so unit shares always sum cleanly to totalAmount
        val exactShares = weights.map { it * unitRate }
        val floored = exactShares.map { floor(it).toLong() }.toMutableList()
        var remainder = totalAmount - floored.sum()

        if (remainder > 0L) {
            val rankedIndices = exactShares.indices.sortedByDescending { idx ->
                exactShares[idx] - floored[idx].toDouble()
            }
            var cursor = 0
            while (remainder > 0L && rankedIndices.isNotEmpty()) {
                val targetIndex = rankedIndices[cursor % rankedIndices.size]
                floored[targetIndex] = floored[targetIndex] + 1L
                remainder--
                cursor++
            }
        }

        val calculatedShares = activeUnits.mapIndexed { index, unit ->
            val pct = (weights[index] / totalWeight) * 100.0
            CalculatedUnitShare(
                unit = unit,
                sharePercentage = pct,
                amountDue = floored[index],
            )
        }

        return CalculationOutcome.Success(
            BillCalculationResult(
                utilityType = utilityType,
                halfYearPeriod = halfYearPeriod,
                splitMethod = effectiveSplitMethod,
                totalAmount = totalAmount,
                unitRate = unitRate,
                totalUnitsCount = totalUnitsCount,
                totalAreaSqm = totalArea,
                totalOccupants = totalOccupants,
                excludedUnits = excludedUnits,
                shares = calculatedShares,
            ),
        )
    }

    fun utilityPersianName(utilityType: UtilityType): String = when (utilityType) {
        UtilityType.GAS -> "قبض گاز"
        UtilityType.WATER -> "قبض آب"
        UtilityType.ELECTRICITY -> "برق مشاع"
        UtilityType.CHARGE -> "شارژ ماهانه"
    }

    fun formatShareReport(
        buildingName: String,
        billTitle: String,
        utilityType: UtilityType,
        halfYearPeriod: HalfYearPeriod,
        splitMethod: SplitMethod,
        totalAmount: Long,
        unitRate: Double,
        dateLabel: String,
        excludedUnitsSummary: String = "",
        shares: List<ShareLine>,
    ): String {
        val utilityName = utilityPersianName(utilityType)
        val periodName = when (halfYearPeriod) {
            HalfYearPeriod.FIRST_HALF -> "۶ ماه اول سال"
            HalfYearPeriod.SECOND_HALF -> "۶ ماه دوم سال"
        }
        val methodName = when (splitMethod) {
            SplitMethod.BY_AREA -> "بر اساس متراژ (متر مربع)"
            SplitMethod.BY_OCCUPANTS -> "بر اساس تعداد نفرات"
            SplitMethod.EQUAL_PER_UNIT -> "مساوی بین واحدها"
        }
        val rateLabel = when (splitMethod) {
            SplitMethod.BY_AREA -> "نرخ هر متر مربع"
            SplitMethod.BY_OCCUPANTS -> "سهم هر نفر"
            SplitMethod.EQUAL_PER_UNIT -> "سهم هر واحد"
        }

        return buildString {
            appendLine("🏢 $buildingName")
            appendLine("🧾 $utilityName${if (billTitle.isNotBlank()) " — $billTitle" else ""}")
            appendLine("📅 تاریخ: $dateLabel${if (utilityType == UtilityType.GAS || utilityType == UtilityType.WATER) " ($periodName)" else ""}")
            appendLine("⚖️ روش تقسیم: $methodName")
            appendLine("💰 مبلغ کل: ${PersianFormatter.formatToman(totalAmount)}")
            appendLine("📐 $rateLabel: ${PersianFormatter.formatRate(unitRate)} تومان")
            if (excludedUnitsSummary.isNotBlank()) {
                appendLine("🚫 واحدهای غیرفعال این دوره: $excludedUnitsSummary")
            }
            appendLine("──────────────")
            shares.forEach { line ->
                val residentPart = if (line.residentName.isNotBlank()) " (${line.residentName})" else ""
                val detailPart = when (splitMethod) {
                    SplitMethod.BY_AREA -> "${PersianFormatter.formatArea(line.areaSqm)} متر"
                    SplitMethod.BY_OCCUPANTS -> "${PersianFormatter.toPersianDigits(line.occupantsCount.toString())} نفر"
                    SplitMethod.EQUAL_PER_UNIT -> "سهم مساوی"
                }
                val statusIcon = if (line.isPaid) " ✅" else ""
                appendLine(
                    "• ${line.unitNumber}$residentPart [$detailPart]: ${PersianFormatter.formatToman(line.amountDue)}$statusIcon",
                )
            }
        }.trim()
    }

    fun formatUnitStatementReport(
        buildingName: String,
        unit: BuildingUnitEntity,
        entries: List<UnitLedgerEntry>,
    ): String {
        val totalBilled = entries.sumOf { it.amountDue }
        val totalPaid = entries.filter { it.isPaid }.sumOf { it.amountDue }
        val remainingDebt = totalBilled - totalPaid

        return buildString {
            appendLine("🏢 $buildingName")
            appendLine(
                "📄 صورتحساب ${unit.unitNumber}${if (unit.residentName.isNotBlank()) " (${unit.residentName})" else ""}",
            )
            appendLine("──────────────")
            appendLine("📌 جمع کل: ${PersianFormatter.formatToman(totalBilled)}")
            appendLine("✅ پرداخت‌شده: ${PersianFormatter.formatToman(totalPaid)}")
            appendLine("⏳ مانده بدهکاری: ${PersianFormatter.formatToman(remainingDebt)}")
            if (entries.isNotEmpty()) {
                appendLine("──────────────")
                entries.forEach { entry ->
                    val status = if (entry.isPaid) "✅ پرداخت شد" else "⏳ بدهکار"
                    val labelPart = if (entry.billLabel.isNotBlank()) " (${entry.billLabel})" else ""
                    val datePart = PersianFormatter.formatJalaliDate(entry.billCreatedAt)
                    appendLine(
                        "• ${utilityPersianName(entry.parsedUtilityType)}$labelPart — $datePart: ${PersianFormatter.formatToman(entry.amountDue)} [$status]",
                    )
                }
            }
        }.trim()
    }

    data class ShareLine(
        val unitNumber: String,
        val residentName: String,
        val areaSqm: Double,
        val occupantsCount: Int,
        val amountDue: Long,
        val isPaid: Boolean = false,
    )
}
