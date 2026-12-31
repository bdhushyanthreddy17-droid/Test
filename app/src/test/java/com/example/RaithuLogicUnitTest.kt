package com.example

import com.example.data.model.CropType
import com.example.data.model.RainAlertLevel
import com.example.data.model.ServiceCategory
import com.example.data.remote.WeatherService
import com.example.ui.voice.TeluguVoiceMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RaithuLogicUnitTest {

    @Test
    fun `matchCrop recognizes Telugu and English crop names`() {
        assertEquals(CropType.TOMATO, TeluguVoiceMatcher.matchCrop("టమాటా"))
        assertEquals(CropType.PADDY, TeluguVoiceMatcher.matchCrop("వరి పంట"))
        assertEquals(CropType.GROUNDNUT, TeluguVoiceMatcher.matchCrop("వేరుశనగ"))
        assertEquals(CropType.CHILLI, TeluguVoiceMatcher.matchCrop("మిర్చి"))
        assertEquals(CropType.BANANA, TeluguVoiceMatcher.matchCrop("banana"))
        assertEquals(CropType.MANGO, TeluguVoiceMatcher.matchCrop("మామిడి"))
    }

    @Test
    fun `matchServiceCategory recognizes Telugu and English services`() {
        assertEquals(ServiceCategory.FIVE_MADAKALU, TeluguVoiceMatcher.matchServiceCategory("5 madakalu"))
        assertEquals(ServiceCategory.FIVE_MADAKALU, TeluguVoiceMatcher.matchServiceCategory("5 మడకలు కావాలి"))
        assertEquals(ServiceCategory.NINE_MADAKALU, TeluguVoiceMatcher.matchServiceCategory("9 madakalu"))
        assertEquals(ServiceCategory.NINE_MADAKALU, TeluguVoiceMatcher.matchServiceCategory("9 మడకల నాగలి"))
        assertEquals(ServiceCategory.ROTAVATOR, TeluguVoiceMatcher.matchServiceCategory("rotavater"))
        assertEquals(ServiceCategory.ROTAVATOR, TeluguVoiceMatcher.matchServiceCategory("రోటవేటర్"))
        assertEquals(ServiceCategory.PADDY_PLOUGHING, TeluguVoiceMatcher.matchServiceCategory("ploughing the paddy"))
        assertEquals(ServiceCategory.PADDY_PLOUGHING, TeluguVoiceMatcher.matchServiceCategory("వరి దున్నుట"))
        assertEquals(ServiceCategory.TRACTOR, TeluguVoiceMatcher.matchServiceCategory("ట్రాక్టర్ కావాలి"))
        assertEquals(ServiceCategory.HARVESTER, TeluguVoiceMatcher.matchServiceCategory("harvester"))
        assertEquals(ServiceCategory.SPRAYER, TeluguVoiceMatcher.matchServiceCategory("స్ప్రేయర్"))
        assertEquals(ServiceCategory.LABOUR, TeluguVoiceMatcher.matchServiceCategory("కూలీలు"))
    }

    @Test
    fun `matchVillageQuery maps Telugu Tirupati-area villages to English listing names`() {
        assertEquals("Tirupati", TeluguVoiceMatcher.matchVillageQuery("తిరుపతి"))
        assertEquals("Chandragiri", TeluguVoiceMatcher.matchVillageQuery("చంద్రగిరి ట్రాక్టర్"))
        assertEquals("Renigunta", TeluguVoiceMatcher.matchVillageQuery("రేణిగుంట"))
        assertEquals("Pakala", TeluguVoiceMatcher.matchVillageQuery("పాకాల"))
    }

    @Test
    fun `SampleData listings stay near Tirupati with 800-950 tractor madakalu hourly rates`() {
        val allowed = setOf("Tirupati", "Chandragiri", "Renigunta", "Puttur", "Srikalahasti", "Pakala")
        com.example.data.local.SampleData.initialListings.forEach { item ->
            assertTrue("Unexpected village: ${item.village}", item.village in allowed)
            assertTrue("Unexpected mold text in ${item.titleEn}", !item.titleEn.contains("mold", ignoreCase = true))
            if (item.category in listOf("TRACTOR", "FIVE_MADAKALU", "NINE_MADAKALU")) {
                assertEquals("hour", item.priceUnit)
                assertTrue("Rate out of range: ${item.priceAmount}", item.priceAmount in 800..950)
            }
        }
    }

    @Test
    fun `WeatherService classifies rain alert levels accurately`() {
        val service = WeatherService()

        val heavy = service.buildRainAlert(weatherCode = 65, precipitationMm = 8.0, rainProbNext6h = 85)
        assertEquals(RainAlertLevel.HEAVY_RAIN, heavy.first)
        assertTrue(heavy.third.contains("వర్ష హెచ్చరిక"))

        val light = service.buildRainAlert(weatherCode = 2, precipitationMm = 0.0, rainProbNext6h = 45)
        assertEquals(RainAlertLevel.LIGHT_RAIN, light.first)
        assertTrue(light.third.contains("చిరుజల్లులు"))

        val clear = service.buildRainAlert(weatherCode = 0, precipitationMm = 0.0, rainProbNext6h = 10)
        assertEquals(RainAlertLevel.NONE, clear.first)
        assertTrue(clear.third.contains("వర్ష సూచన లేదు"))
    }

    @Test
    fun `ApVillages defaults to Tirupati and rejects non-AP coordinates`() {
        assertEquals("Tirupati", com.example.data.model.ApVillages.defaultVillage.nameEn)
        assertEquals(
            false,
            com.example.data.model.ApVillages.isInsideAndhraPradesh(39.1502, -123.2078)
        )
        assertEquals(
            "Tirupati",
            com.example.data.model.ApVillages.findNearestVillage(39.1502, -123.2078).nameEn
        )
        assertEquals(
            "Renigunta",
            com.example.data.model.ApVillages.findNearestVillage(13.6500, 79.5100).nameEn
        )
        val custom = com.example.data.model.ApVillages.resolveManualVillage("My Farm Village")
        assertEquals("My Farm Village", custom.nameEn)
        assertEquals(13.6288, custom.latitude, 0.0001)
        assertEquals(79.4192, custom.longitude, 0.0001)
    }

    @Test
    fun `ApVillages sanitizes Ukiah and foreign locations to Tirupati Andhra Pradesh`() {
        assertTrue(com.example.data.model.ApVillages.isBlockedForeignLocation("Ukiah"))
        assertTrue(com.example.data.model.ApVillages.isBlockedForeignLocation("Ukiah, Mendocino County, CA"))
        assertEquals(
            "Tirupati, Andhra Pradesh",
            com.example.data.model.ApVillages.sanitizeVillageOrDefault("Ukiah")
        )
        assertEquals(
            "Tirupati, Andhra Pradesh",
            com.example.data.model.ApVillages.sanitizeVillageOrDefault("Live GPS • Mendocino County")
        )
        assertEquals(
            "Tirupati, Andhra Pradesh",
            com.example.data.model.ApVillages.sanitizeVillageOrDefault("")
        )
        assertEquals(
            "Chandragiri",
            com.example.data.model.ApVillages.sanitizeVillageOrDefault("Chandragiri")
        )
    }

    @Test
    fun `AadhaarAuthHelper validates masks hashes and generates 6-digit OTP`() {
        assertEquals(null, com.example.data.local.AadhaarAuthHelper.validateAadhaar("234567890123"))
        assertTrue(com.example.data.local.AadhaarAuthHelper.validateAadhaar("123456789012") != null)
        assertTrue(com.example.data.local.AadhaarAuthHelper.validateAadhaar("222222222222") != null)
        assertTrue(com.example.data.local.AadhaarAuthHelper.validateAadhaar("2345") != null)

        assertEquals(null, com.example.data.local.AadhaarAuthHelper.validateMobile("9876543210"))
        assertTrue(com.example.data.local.AadhaarAuthHelper.validateMobile("1234567890") != null)

        assertEquals("XXXX-XXXX-0123", com.example.data.local.AadhaarAuthHelper.maskAadhaar("234567890123"))
        assertEquals("XXXXXX3210", com.example.data.local.AadhaarAuthHelper.maskMobile("9876543210"))

        val hash1 = com.example.data.local.AadhaarAuthHelper.hashAadhaar("234567890123")
        val hash2 = com.example.data.local.AadhaarAuthHelper.hashAadhaar("2345 6789 0123")
        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)
        assertTrue(!hash1.contains("234567890123"))

        val otp = com.example.data.local.AadhaarAuthHelper.generateOtpCode()
        assertEquals(6, otp.length)
        assertTrue(otp.all { it.isDigit() })
    }

    @Test
    fun `MapsAgentService parseQuery recognizes English and Telugu routes and place searches`() {
        val routeEn = com.example.data.remote.MapsAgentService.parseQuery(
            "Route from Tirupati to Chandragiri",
            "Tirupati"
        )
        assertTrue(routeEn is com.example.data.model.MapsAgentQueryIntent.Directions)
        routeEn as com.example.data.model.MapsAgentQueryIntent.Directions
        assertEquals("Tirupati", routeEn.originText)
        assertEquals("Chandragiri", routeEn.destinationText)

        val routeTe = com.example.data.remote.MapsAgentService.parseQuery(
            "తిరుపతి నుండి రేణిగుంట దారి",
            "Tirupati"
        )
        assertTrue(routeTe is com.example.data.model.MapsAgentQueryIntent.Directions)
        routeTe as com.example.data.model.MapsAgentQueryIntent.Directions
        assertEquals("Tirupati", routeTe.originText)
        assertEquals("Renigunta", routeTe.destinationText)

        val placesTe = com.example.data.remote.MapsAgentService.parseQuery(
            "ఎరువుల షాపు",
            "Tirupati"
        )
        assertTrue(placesTe is com.example.data.model.MapsAgentQueryIntent.PlacesSearch)
        placesTe as com.example.data.model.MapsAgentQueryIntent.PlacesSearch
        assertTrue(placesTe.query.contains("fertilizer shop"))
    }

    @Test
    fun `SavedPasswordHelper generates hashes and verifies session passkeys securely`() {
        val helper = com.example.data.local.SavedPasswordHelper
        val pwd1 = helper.generateSessionPassword()
        val pwd2 = helper.generateSessionPassword()
        assertTrue(pwd1.startsWith("RS-"))
        assertTrue(pwd1.length >= 35)
        assertTrue(pwd1 != pwd2)

        val hash = helper.hashPassword(pwd1)
        assertEquals(64, hash.length)
        assertTrue(helper.verifyPasswordConstantTime(pwd1, hash))
        assertTrue(!helper.verifyPasswordConstantTime(pwd2, hash))
        assertTrue(!helper.verifyPasswordConstantTime("", hash))
        assertTrue(!helper.verifyPasswordConstantTime(pwd1, "invalid_hash"))

        assertEquals("9876543210", helper.normalizeIndianMobile10("+919876543210"))
        assertEquals("9876543210", helper.normalizeIndianMobile10("+91 98765 43210"))
        assertEquals("9876543210", helper.normalizeIndianMobile10("9876543210"))
    }

    @Test
    fun `SampleData seeds at least 2 listings for every agricultural machine category`() {
        ServiceCategory.entries.forEach { cat ->
            val count = com.example.data.local.SampleData.initialListings.count {
                it.category.equals(cat.key, ignoreCase = true)
            }
            assertTrue("Expected >= 2 listings for ${cat.key}, found $count", count >= 2)
        }
    }

    @Test
    fun `matchServiceCategory recognizes all newly added agricultural machines`() {
        assertEquals(ServiceCategory.MB_PLOUGH, TeluguVoiceMatcher.matchServiceCategory("disc plough"))
        assertEquals(ServiceCategory.MB_PLOUGH, TeluguVoiceMatcher.matchServiceCategory("డిస్క్ నాగలి"))
        assertEquals(ServiceCategory.SUBSOILER, TeluguVoiceMatcher.matchServiceCategory("subsoiler"))
        assertEquals(ServiceCategory.SUBSOILER, TeluguVoiceMatcher.matchServiceCategory("లోతు దుక్కి"))
        assertEquals(ServiceCategory.LASER_LEVELER, TeluguVoiceMatcher.matchServiceCategory("laser leveler"))
        assertEquals(ServiceCategory.LASER_LEVELER, TeluguVoiceMatcher.matchServiceCategory("లేజర్ లెవలర్"))
        assertEquals(ServiceCategory.POWER_TILLER, TeluguVoiceMatcher.matchServiceCategory("power tiller"))
        assertEquals(ServiceCategory.POWER_TILLER, TeluguVoiceMatcher.matchServiceCategory("పవర్ టిల్లర్"))
        assertEquals(ServiceCategory.SEED_DRILL, TeluguVoiceMatcher.matchServiceCategory("seed drill"))
        assertEquals(ServiceCategory.SEED_DRILL, TeluguVoiceMatcher.matchServiceCategory("విత్తన యంత్రం"))
        assertEquals(ServiceCategory.PADDY_TRANSPLANTER, TeluguVoiceMatcher.matchServiceCategory("paddy transplanter"))
        assertEquals(ServiceCategory.PADDY_TRANSPLANTER, TeluguVoiceMatcher.matchServiceCategory("వరి నాటు యంత్రం"))
        assertEquals(ServiceCategory.WEEDER, TeluguVoiceMatcher.matchServiceCategory("power weeder"))
        assertEquals(ServiceCategory.WEEDER, TeluguVoiceMatcher.matchServiceCategory("కలుపు తీసే యంత్రం"))
        assertEquals(ServiceCategory.CHAFF_CUTTER, TeluguVoiceMatcher.matchServiceCategory("chaff cutter"))
        assertEquals(ServiceCategory.CHAFF_CUTTER, TeluguVoiceMatcher.matchServiceCategory("గడ్డి కోసే యంత్రం"))
        assertEquals(ServiceCategory.THRESHER, TeluguVoiceMatcher.matchServiceCategory("thresher"))
        assertEquals(ServiceCategory.THRESHER, TeluguVoiceMatcher.matchServiceCategory("నూర్పిడి యంత్రం"))
        assertEquals(ServiceCategory.BALER, TeluguVoiceMatcher.matchServiceCategory("straw baler"))
        assertEquals(ServiceCategory.BALER, TeluguVoiceMatcher.matchServiceCategory("గడ్డి బేలర్"))
        assertEquals(ServiceCategory.TRAILER, TeluguVoiceMatcher.matchServiceCategory("tractor trailer"))
        assertEquals(ServiceCategory.TRAILER, TeluguVoiceMatcher.matchServiceCategory("ట్రాక్టర్ ట్రాలీ"))
        assertEquals(ServiceCategory.WATER_TANKER, TeluguVoiceMatcher.matchServiceCategory("water tanker"))
        assertEquals(ServiceCategory.WATER_TANKER, TeluguVoiceMatcher.matchServiceCategory("నీటి ట్యాంకర్"))
        assertEquals(ServiceCategory.REAPER_BINDER, TeluguVoiceMatcher.matchServiceCategory("reaper binder"))
        assertEquals(ServiceCategory.REAPER_BINDER, TeluguVoiceMatcher.matchServiceCategory("రీపర్ బైండర్"))
        assertEquals(ServiceCategory.SUGARCANE_HARVESTER, TeluguVoiceMatcher.matchServiceCategory("sugarcane harvester"))
        assertEquals(ServiceCategory.SUGARCANE_HARVESTER, TeluguVoiceMatcher.matchServiceCategory("చెరకు కోత యంత్రం"))
        assertEquals(ServiceCategory.MAIZE_HARVESTER, TeluguVoiceMatcher.matchServiceCategory("maize harvester"))
        assertEquals(ServiceCategory.MAIZE_HARVESTER, TeluguVoiceMatcher.matchServiceCategory("మొక్కజొన్న కోత యంత్రం"))
        assertEquals(ServiceCategory.GROUNDNUT_DIGGER, TeluguVoiceMatcher.matchServiceCategory("groundnut digger"))
        assertEquals(ServiceCategory.GROUNDNUT_DIGGER, TeluguVoiceMatcher.matchServiceCategory("వేరుశనగ తవ్వే యంత్రం"))
        assertEquals(ServiceCategory.POTATO_DIGGER, TeluguVoiceMatcher.matchServiceCategory("turmeric digger"))
        assertEquals(ServiceCategory.POTATO_DIGGER, TeluguVoiceMatcher.matchServiceCategory("దుంప తవ్వే యంత్రం"))
        assertEquals(ServiceCategory.JCB_LOADER, TeluguVoiceMatcher.matchServiceCategory("jcb loader"))
        assertEquals(ServiceCategory.JCB_LOADER, TeluguVoiceMatcher.matchServiceCategory("జేసీబీ"))
        assertEquals(ServiceCategory.PADDY_CUTTER, TeluguVoiceMatcher.matchServiceCategory("paddy cutting machine"))
        assertEquals(ServiceCategory.PADDY_CUTTER, TeluguVoiceMatcher.matchServiceCategory("వరి కోత యంత్రం"))
        assertEquals(ServiceCategory.PADDY_GRASS_ROLLER, TeluguVoiceMatcher.matchServiceCategory("paddy grass roll machine"))
        assertEquals(ServiceCategory.PADDY_GRASS_ROLLER, TeluguVoiceMatcher.matchServiceCategory("వరి గడ్డి రోల్ యంత్రం"))
    }
}
