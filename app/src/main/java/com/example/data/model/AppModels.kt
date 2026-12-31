package com.example.data.model

enum class AppTab(
    val route: String,
    val labelEn: String,
    val labelTe: String
) {
    HOME("home", "Home", "హోమ్"),
    CROP_DOCTOR("crop_doctor", "Doctor", "డాక్టర్"),
    BOOKING("booking", "Booking", "బుకింగ్"),
    MY_BOOKINGS("my_bookings", "Bookings", "నావి"),
    MAPS("maps", "Maps", "మ్యాప్స్")
}

enum class CropType(
    val labelEn: String,
    val labelTe: String,
    val emoji: String
) {
    TOMATO("Tomato", "టమాటా", "🍅"),
    PADDY("Paddy", "వరి", "🌾"),
    GROUNDNUT("Groundnut", "వేరుశనగ", "🥜"),
    CHILLI("Chilli", "మిర్చి", "🌶️"),
    BANANA("Banana", "అరటి", "🍌"),
    MANGO("Mango", "మామిడి", "🥭")
}

enum class MachineGroup(
    val key: String,
    val labelEn: String,
    val labelTe: String
) {
    ALL("ALL", "All", "అన్నీ"),
    LAND_PREP("LAND_PREP", "Land Prep", "దుక్కి & నేల"),
    SOWING("SOWING", "Sowing", "విత్తనం & నాట్లు"),
    CROP_CARE("CROP_CARE", "Crop Care", "పంట సంరక్షణ"),
    HARVEST("HARVEST", "Harvest", "కోత & నూర్పిడి"),
    TRANSPORT("TRANSPORT", "Transport", "రవాణా & నీరు"),
    LABOUR("LABOUR", "Labour", "కూలీలు")
}

enum class ServiceCategory(
    val key: String,
    val labelEn: String,
    val labelTe: String,
    val defaultPriceUnit: String = "hour",
    val group: MachineGroup = MachineGroup.LAND_PREP
) {
    TRACTOR("TRACTOR", "Tractor", "ట్రాక్టర్", "hour", MachineGroup.LAND_PREP),
    FIVE_MADAKALU("FIVE_MADAKALU", "5 Madakalu", "5 మడకలు", "hour", MachineGroup.LAND_PREP),
    NINE_MADAKALU("NINE_MADAKALU", "9 Madakalu", "9 మడకలు", "hour", MachineGroup.LAND_PREP),
    ROTAVATOR("ROTAVATOR", "Rotavator", "రోటవేటర్", "hour", MachineGroup.LAND_PREP),
    PADDY_PLOUGHING("PADDY_PLOUGHING", "Ploughing Paddy", "వరి దున్నుట", "acre", MachineGroup.LAND_PREP),
    MB_PLOUGH("MB_PLOUGH", "MB / Disc Plough", "MB / డిస్క్ నాగలి", "hour", MachineGroup.LAND_PREP),
    SUBSOILER("SUBSOILER", "Subsoiler Plough", "లోతు దుక్కి నాగలి", "hour", MachineGroup.LAND_PREP),
    LASER_LEVELER("LASER_LEVELER", "Laser Leveler", "లేజర్ లెవలర్", "hour", MachineGroup.LAND_PREP),
    POWER_TILLER("POWER_TILLER", "Power Tiller", "పవర్ టిల్లర్", "hour", MachineGroup.LAND_PREP),
    JCB_LOADER("JCB_LOADER", "JCB / Farm Loader", "JCB / పొలం లోడర్", "hour", MachineGroup.LAND_PREP),
    SEED_DRILL("SEED_DRILL", "Seed Drill", "విత్తన యంత్రం", "acre", MachineGroup.SOWING),
    PADDY_TRANSPLANTER("PADDY_TRANSPLANTER", "Paddy Transplanter", "వరి నాటు యంత్రం", "acre", MachineGroup.SOWING),
    SPRAYER("SPRAYER", "Sprayer", "స్ప్రేయర్", "acre", MachineGroup.CROP_CARE),
    WEEDER("WEEDER", "Power Weeder", "కలుపు తీసే యంత్రం", "acre", MachineGroup.CROP_CARE),
    CHAFF_CUTTER("CHAFF_CUTTER", "Chaff / Brush Cutter", "గడ్డి కోసే యంత్రం", "hour", MachineGroup.CROP_CARE),
    HARVESTER("HARVESTER", "Harvester", "హార్వెస్టర్", "acre", MachineGroup.HARVEST),
    PADDY_CUTTER("PADDY_CUTTER", "Paddy Cutting Machine", "వరి కోత యంత్రం", "acre", MachineGroup.HARVEST),
    REAPER_BINDER("REAPER_BINDER", "Reaper & Binder", "రీపర్ బైండర్", "acre", MachineGroup.HARVEST),
    SUGARCANE_HARVESTER("SUGARCANE_HARVESTER", "Sugarcane Harvester", "చెరకు కోత యంత్రం", "acre", MachineGroup.HARVEST),
    MAIZE_HARVESTER("MAIZE_HARVESTER", "Maize Harvester", "మొక్కజొన్న కోత యంత్రం", "acre", MachineGroup.HARVEST),
    GROUNDNUT_DIGGER("GROUNDNUT_DIGGER", "Groundnut Digger", "వేరుశనగ తవ్వే యంత్రం", "acre", MachineGroup.HARVEST),
    POTATO_DIGGER("POTATO_DIGGER", "Turmeric / Root Digger", "దుంప తవ్వే యంత్రం", "acre", MachineGroup.HARVEST),
    THRESHER("THRESHER", "Thresher Machine", "నూర్పిడి యంత్రం", "hour", MachineGroup.HARVEST),
    BALER("BALER", "Straw Baler", "గడ్డి బేలర్", "acre", MachineGroup.HARVEST),
    PADDY_GRASS_ROLLER("PADDY_GRASS_ROLLER", "Paddy Grass Roll Machine", "వరి గడ్డి రోల్ యంత్రం", "acre", MachineGroup.HARVEST),
    TRAILER("TRAILER", "Tractor Trailer", "ట్రాక్టర్ ట్రాలీ", "day", MachineGroup.TRANSPORT),
    WATER_TANKER("WATER_TANKER", "Water Tanker", "నీటి ట్యాంకర్", "day", MachineGroup.TRANSPORT),
    LABOUR("LABOUR", "Labour", "కూలీలు", "day", MachineGroup.LABOUR);

    companion object {
        fun fromKey(key: String): ServiceCategory = when {
            key.equals("FIVE_MOLDS", ignoreCase = true) -> FIVE_MADAKALU
            key.equals("NINE_MOLDS", ignoreCase = true) -> NINE_MADAKALU
            else -> entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: TRACTOR
        }
    }
}

data class CropDiseaseResult(
    val crop: CropType,
    val diseaseNameEn: String,
    val diseaseNameTe: String,
    val severityLabelEn: String,
    val severityLabelTe: String,
    val symptomsEn: List<String>,
    val symptomsTe: List<String>,
    val organicTreatmentEn: String,
    val organicTreatmentTe: String,
    val chemicalTreatmentEn: String,
    val chemicalTreatmentTe: String,
    val sprayDosageEn: String,
    val sprayDosageTe: String,
    val preventionTipEn: String,
    val preventionTipTe: String
)
