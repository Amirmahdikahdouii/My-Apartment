package com.example.domain

import com.example.data.local.BuildingUnitEntity

object UnitSorter {
    private val numberRegex = Regex("\\d+")

    /**
     * Sorts building units with lower floors first, then by natural numeric unit number
     * (e.g. "واحد ۲" before "واحد ۳" and "واحد ۱۰" after "واحد ۹"), then lexicographically.
     */
    fun sortByFloorAndUnit(units: List<BuildingUnitEntity>): List<BuildingUnitEntity> {
        return units.sortedWith(
            compareBy<BuildingUnitEntity>(
                { it.floor },
                { extractLeadingUnitNumber(it.unitNumber) ?: Int.MAX_VALUE },
                { PersianFormatter.normalizeDigitsToAscii(it.unitNumber) },
                { it.id },
            ),
        )
    }

    fun extractLeadingUnitNumber(unitLabel: String): Int? {
        val ascii = PersianFormatter.normalizeDigitsToAscii(unitLabel)
        val match = numberRegex.find(ascii) ?: return null
        return match.value.toIntOrNull()
    }
}
