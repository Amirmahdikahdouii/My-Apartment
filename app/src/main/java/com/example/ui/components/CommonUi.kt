package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.HalfYearPeriod
import com.example.data.local.SplitMethod
import com.example.data.local.UtilityType
import com.example.domain.PersianFormatter
import com.example.ui.theme.LocalUtilityColors

data class UtilityVisuals(
    val titleRes: Int,
    val shortTitleRes: Int,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color,
)

@Composable
fun utilityVisuals(type: UtilityType): UtilityVisuals {
    val palette = LocalUtilityColors.current
    return when (type) {
        UtilityType.GAS -> UtilityVisuals(
            titleRes = R.string.utility_gas,
            shortTitleRes = R.string.utility_gas_short,
            icon = Icons.Rounded.LocalFireDepartment,
            accentColor = palette.gasAccent,
            containerColor = palette.gasContainer,
        )
        UtilityType.WATER -> UtilityVisuals(
            titleRes = R.string.utility_water,
            shortTitleRes = R.string.utility_water_short,
            icon = Icons.Rounded.WaterDrop,
            accentColor = palette.waterAccent,
            containerColor = palette.waterContainer,
        )
        UtilityType.ELECTRICITY -> UtilityVisuals(
            titleRes = R.string.utility_electricity,
            shortTitleRes = R.string.utility_electricity_short,
            icon = Icons.Rounded.Bolt,
            accentColor = palette.powerAccent,
            containerColor = palette.powerContainer,
        )
        UtilityType.CHARGE -> UtilityVisuals(
            titleRes = R.string.utility_charge,
            shortTitleRes = R.string.utility_charge_short,
            icon = Icons.Rounded.Payments,
            accentColor = palette.chargeAccent,
            containerColor = palette.chargeContainer,
        )
    }
}

@Composable
fun splitMethodLabel(method: SplitMethod): String = when (method) {
    SplitMethod.BY_AREA -> stringResource(R.string.split_by_area)
    SplitMethod.BY_OCCUPANTS -> stringResource(R.string.split_by_occupants)
    SplitMethod.EQUAL_PER_UNIT -> stringResource(R.string.split_equal_units)
}

@Composable
fun splitMethodShortLabel(method: SplitMethod): String = when (method) {
    SplitMethod.BY_AREA -> stringResource(R.string.split_by_area_short)
    SplitMethod.BY_OCCUPANTS -> stringResource(R.string.split_by_occupants_short)
    SplitMethod.EQUAL_PER_UNIT -> stringResource(R.string.split_equal_units_short)
}

@Composable
fun halfYearLabel(period: HalfYearPeriod): String = when (period) {
    HalfYearPeriod.FIRST_HALF -> stringResource(R.string.period_first_half)
    HalfYearPeriod.SECOND_HALF -> stringResource(R.string.period_second_half)
}

@Composable
fun rateLabelFor(method: SplitMethod): String = when (method) {
    SplitMethod.BY_AREA -> stringResource(R.string.rate_per_sqm)
    SplitMethod.BY_OCCUPANTS -> stringResource(R.string.rate_per_person)
    SplitMethod.EQUAL_PER_UNIT -> stringResource(R.string.rate_per_unit)
}

@Composable
fun BuildingHeroBanner(
    buildingName: String,
    unitsCount: Int,
    totalAreaSqm: Double,
    totalOccupants: Int,
    onEditBuildingName: () -> Unit,
    onUnitsMetricClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_building_banner_1798393988328)
    } else {
        null
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp),
        ) {
            AsyncImage(
                model = R.drawable.img_building_banner_1798393988328,
                contentDescription = stringResource(R.string.hero_banner_cd),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC0A1D24),
                                Color(0x990D2B33),
                                Color(0xE60B151D),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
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
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0x382DD4BF)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apartment,
                                contentDescription = null,
                                tint = Color(0xFF5EEAD4),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = buildingName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xCCCCFBF1),
                            )
                        }
                    }
                    IconButton(
                        onClick = onEditBuildingName,
                        modifier = Modifier.testTag("edit_building_name_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.edit_building_name_cd),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x45000000))
                        .clickable(onClick = onUnitsMetricClick)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("hero_summary_strip"),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeroMetricItem(
                        label = stringResource(R.string.units_summary_count),
                        value = PersianFormatter.toPersianDigits(unitsCount.toString()),
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(26.dp)
                            .background(Color(0x33FFFFFF)),
                    )
                    HeroMetricItem(
                        label = stringResource(R.string.units_summary_area),
                        value = "${PersianFormatter.formatArea(totalAreaSqm)} متر²",
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(26.dp)
                            .background(Color(0x33FFFFFF)),
                    )
                    HeroMetricItem(
                        label = stringResource(R.string.units_summary_people),
                        value = "${PersianFormatter.toPersianDigits(totalOccupants.toString())} نفر",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xB8E2E8F0),
            maxLines = 1,
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    primaryActionTag: String = "empty_primary_action",
    secondaryAction: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (primaryActionLabel != null && onPrimaryAction != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onPrimaryAction,
                    modifier = Modifier.testTag(primaryActionTag),
                ) {
                    Text(text = primaryActionLabel)
                }
            }
            if (secondaryAction != null) {
                Spacer(modifier = Modifier.height(8.dp))
                secondaryAction()
            }
        }
    }
}

fun shareReportText(context: Context, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, "ارسال گزارش قبض")
    context.startActivity(chooser)
}
