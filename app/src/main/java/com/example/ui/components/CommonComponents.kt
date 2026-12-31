package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MachineGroup
import com.example.data.model.ServiceCategory
import com.example.ui.theme.BerryRoseContainer
import com.example.ui.theme.BerryRoseDark
import com.example.ui.theme.BerryRoseLight
import com.example.ui.theme.BerryRoseRim
import com.example.ui.theme.BerryRoseSoft
import com.example.ui.theme.BusyContainer
import com.example.ui.theme.BusySlate
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralRim
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.FieldEmeraldContainer
import com.example.ui.theme.FieldEmeraldDark
import com.example.ui.theme.FieldEmeraldLight
import com.example.ui.theme.FieldEmeraldRim
import com.example.ui.theme.FieldEmeraldSoft
import com.example.ui.theme.HarvestGoldBright
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.HarvestGoldDark
import com.example.ui.theme.HarvestGoldRim
import com.example.ui.theme.HarvestGoldSoft
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LeafMintRim
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.LotusIndigoContainer
import com.example.ui.theme.LotusIndigoDark
import com.example.ui.theme.LotusIndigoLight
import com.example.ui.theme.LotusIndigoRim
import com.example.ui.theme.LotusIndigoSoft
import com.example.ui.theme.MonsoonBlueContainer
import com.example.ui.theme.MonsoonBlueDark
import com.example.ui.theme.MonsoonBlueLight
import com.example.ui.theme.MonsoonBlueRim
import com.example.ui.theme.MonsoonBlueSoft
import com.example.ui.theme.OnBerryRoseContainer
import com.example.ui.theme.OnCoralContainer
import com.example.ui.theme.OnFieldEmeraldContainer
import com.example.ui.theme.OnHarvestGoldContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.OnLotusIndigoContainer
import com.example.ui.theme.OnMonsoonBlueContainer
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.PaddyGreenLight
import com.example.ui.theme.TeluguFontFamily

fun ServiceCategory.icon(): ImageVector = when (this) {
    ServiceCategory.TRACTOR -> Icons.Rounded.Agriculture
    ServiceCategory.FIVE_MADAKALU -> Icons.Rounded.Build
    ServiceCategory.NINE_MADAKALU -> Icons.Rounded.PrecisionManufacturing
    ServiceCategory.ROTAVATOR -> Icons.Rounded.Grass
    ServiceCategory.PADDY_PLOUGHING -> Icons.Rounded.Waves
    ServiceCategory.MB_PLOUGH -> Icons.Rounded.Hardware
    ServiceCategory.SUBSOILER -> Icons.Rounded.Layers
    ServiceCategory.LASER_LEVELER -> Icons.Rounded.Straighten
    ServiceCategory.POWER_TILLER -> Icons.Rounded.Engineering
    ServiceCategory.JCB_LOADER -> Icons.Rounded.Construction
    ServiceCategory.SEED_DRILL -> Icons.Rounded.Grain
    ServiceCategory.PADDY_TRANSPLANTER -> Icons.Rounded.Spa
    ServiceCategory.SPRAYER -> Icons.Rounded.WaterDrop
    ServiceCategory.WEEDER -> Icons.Rounded.CleaningServices
    ServiceCategory.CHAFF_CUTTER -> Icons.Rounded.ContentCut
    ServiceCategory.HARVESTER -> Icons.Rounded.LocalFlorist
    ServiceCategory.PADDY_CUTTER -> Icons.Rounded.ContentCut
    ServiceCategory.REAPER_BINDER -> Icons.Rounded.Eco
    ServiceCategory.SUGARCANE_HARVESTER -> Icons.Rounded.Yard
    ServiceCategory.MAIZE_HARVESTER -> Icons.Rounded.Grain
    ServiceCategory.GROUNDNUT_DIGGER -> Icons.Rounded.Terrain
    ServiceCategory.POTATO_DIGGER -> Icons.Rounded.Terrain
    ServiceCategory.THRESHER -> Icons.Rounded.SettingsSuggest
    ServiceCategory.BALER -> Icons.Rounded.Compress
    ServiceCategory.PADDY_GRASS_ROLLER -> Icons.Rounded.Autorenew
    ServiceCategory.TRAILER -> Icons.Rounded.LocalShipping
    ServiceCategory.WATER_TANKER -> Icons.Rounded.Water
    ServiceCategory.LABOUR -> Icons.Rounded.Groups
}

data class MachineColorTheme(
    val gradientStart: Color,
    val gradientEnd: Color,
    val containerBg: Color,
    val softBg: Color,
    val rimColor: Color,
    val onContainer: Color
)

private val EmeraldMachineTheme = MachineColorTheme(
    gradientStart = PaddyGreenLight,
    gradientEnd = PaddyGreenDark,
    containerBg = LeafMintContainer,
    softBg = LeafMintSoft,
    rimColor = LeafMintRim,
    onContainer = OnLeafMint
)

private val GoldMachineTheme = MachineColorTheme(
    gradientStart = HarvestGoldBright,
    gradientEnd = HarvestGoldDark,
    containerBg = HarvestGoldContainer,
    softBg = HarvestGoldSoft,
    rimColor = HarvestGoldRim,
    onContainer = OnHarvestGoldContainer
)

private val BlueMachineTheme = MachineColorTheme(
    gradientStart = MonsoonBlueLight,
    gradientEnd = MonsoonBlueDark,
    containerBg = MonsoonBlueContainer,
    softBg = MonsoonBlueSoft,
    rimColor = MonsoonBlueRim,
    onContainer = OnMonsoonBlueContainer
)

private val CoralMachineTheme = MachineColorTheme(
    gradientStart = CoralLight,
    gradientEnd = CoralDark,
    containerBg = CoralContainer,
    softBg = CoralSoft,
    rimColor = CoralRim,
    onContainer = OnCoralContainer
)

private val TealMachineTheme = MachineColorTheme(
    gradientStart = FieldEmeraldLight,
    gradientEnd = FieldEmeraldDark,
    containerBg = FieldEmeraldContainer,
    softBg = FieldEmeraldSoft,
    rimColor = FieldEmeraldRim,
    onContainer = OnFieldEmeraldContainer
)

private val IndigoMachineTheme = MachineColorTheme(
    gradientStart = LotusIndigoLight,
    gradientEnd = LotusIndigoDark,
    containerBg = LotusIndigoContainer,
    softBg = LotusIndigoSoft,
    rimColor = LotusIndigoRim,
    onContainer = OnLotusIndigoContainer
)

private val RoseMachineTheme = MachineColorTheme(
    gradientStart = BerryRoseLight,
    gradientEnd = BerryRoseDark,
    containerBg = BerryRoseContainer,
    softBg = BerryRoseSoft,
    rimColor = BerryRoseRim,
    onContainer = OnBerryRoseContainer
)

fun MachineGroup.colorTheme(): MachineColorTheme = when (this) {
    MachineGroup.ALL -> EmeraldMachineTheme
    MachineGroup.LAND_PREP -> GoldMachineTheme
    MachineGroup.SOWING -> TealMachineTheme
    MachineGroup.CROP_CARE -> BlueMachineTheme
    MachineGroup.HARVEST -> CoralMachineTheme
    MachineGroup.TRANSPORT -> IndigoMachineTheme
    MachineGroup.LABOUR -> RoseMachineTheme
}

fun ServiceCategory.colorTheme(): MachineColorTheme = when (this) {
    ServiceCategory.TRACTOR -> EmeraldMachineTheme
    ServiceCategory.FIVE_MADAKALU -> GoldMachineTheme
    ServiceCategory.NINE_MADAKALU -> EmeraldMachineTheme
    ServiceCategory.ROTAVATOR -> TealMachineTheme
    ServiceCategory.PADDY_PLOUGHING -> BlueMachineTheme
    ServiceCategory.MB_PLOUGH -> CoralMachineTheme
    ServiceCategory.SUBSOILER -> IndigoMachineTheme
    ServiceCategory.LASER_LEVELER -> TealMachineTheme
    ServiceCategory.POWER_TILLER -> RoseMachineTheme
    ServiceCategory.JCB_LOADER -> GoldMachineTheme
    ServiceCategory.SEED_DRILL -> GoldMachineTheme
    ServiceCategory.PADDY_TRANSPLANTER -> EmeraldMachineTheme
    ServiceCategory.SPRAYER -> BlueMachineTheme
    ServiceCategory.WEEDER -> RoseMachineTheme
    ServiceCategory.CHAFF_CUTTER -> GoldMachineTheme
    ServiceCategory.HARVESTER -> CoralMachineTheme
    ServiceCategory.PADDY_CUTTER -> EmeraldMachineTheme
    ServiceCategory.REAPER_BINDER -> CoralMachineTheme
    ServiceCategory.SUGARCANE_HARVESTER -> TealMachineTheme
    ServiceCategory.MAIZE_HARVESTER -> GoldMachineTheme
    ServiceCategory.GROUNDNUT_DIGGER -> BlueMachineTheme
    ServiceCategory.POTATO_DIGGER -> IndigoMachineTheme
    ServiceCategory.THRESHER -> RoseMachineTheme
    ServiceCategory.BALER -> EmeraldMachineTheme
    ServiceCategory.PADDY_GRASS_ROLLER -> GoldMachineTheme
    ServiceCategory.TRAILER -> TealMachineTheme
    ServiceCategory.WATER_TANKER -> BlueMachineTheme
    ServiceCategory.LABOUR -> IndigoMachineTheme
}

@Composable
fun AvailabilityBadge(
    availableToday: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (availableToday) LeafMintContainer else BusyContainer
    val textColor = if (availableToday) OnLeafMint else BusySlate
    val dotColor = if (availableToday) Color(0xFF1B8A3F) else Color(0xFF8A948C)
    val label = if (availableToday) "Available Today" else "Busy Today"

    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(7.dp),
                shape = RoundedCornerShape(50),
                color = dotColor
            ) {}
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TeluguSubtitle(
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = TeluguFontFamily,
            fontWeight = FontWeight.Medium
        ),
        color = color,
        modifier = modifier
    )
}
