package com.sevengates.gates

import com.sevengates.fixtures.FixtureLoader
import org.json.JSONObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TendonExposureLibraryTest {
    private val loader = FixtureLoader()

    @Test
    fun `catalog exports to fixture`() {
        val library = TendonExposureLibrary.default()
        val json = library.exportCatalog()
        val expected = loader.loadText("tendon/exposure_library.json")
        assertTrue(
            JSONObject(expected).similar(JSONObject(json)),
            "Exported catalog should match fixture",
        )
    }

    @Test
    fun `general profile starts with isometrics`() {
        val library = TendonExposureLibrary.default()
        val profile =
            UserProfile(
                ageBand = AgeBand.AGE_18_35,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
            )
        val progression = library.defaultProgression(profile)
        assertEquals(TendonPhase.ISOMETRICS, progression.phase)
        assertEquals(0, progression.step)
    }

    @Test
    fun `menopause and layoff profiles default to isometrics`() {
        val library = TendonExposureLibrary.default()

        val menopauseProfile =
            UserProfile(
                ageBand = AgeBand.AGE_55_PLUS,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
                menopauseOr50Plus = true,
            )
        val menopauseProgression = library.defaultProgression(menopauseProfile)
        assertEquals(TendonPhase.ISOMETRICS, menopauseProgression.phase)
        assertEquals(0, menopauseProgression.step)

        val layoffProfile =
            UserProfile(
                ageBand = AgeBand.AGE_35_55,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
                returningFromLayoff = true,
            )
        val layoffProgression = library.defaultProgression(layoffProfile)
        assertEquals(TendonPhase.ISOMETRICS, layoffProgression.phase)
        assertEquals(0, layoffProgression.step)
    }

    @Test
    fun `profile defaults trim weekly exposure targets`() {
        val library = TendonExposureLibrary.default()

        val generalProfile =
            UserProfile(
                ageBand = AgeBand.AGE_35_55,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
            )
        val menopauseProfile = generalProfile.copy(menopauseOr50Plus = true)

        assertEquals(3, library.weeklyExposureTarget(generalProfile))
        assertEquals(2, library.weeklyExposureTarget(menopauseProfile))
        assertEquals(2, library.weeklyExposureTarget(generalProfile.copy(returningFromLayoff = true)))
    }

    @Test
    fun `catalog fixture deserializes into library`() {
        val json = loader.loadText("tendon/exposure_library.json")
        val library = TendonExposureLibrary.fromJson(json)
        val template = library.templateFor(TendonProgression(TendonPhase.LOW_IMPACT_PLYOS, 1))
        assertEquals("ankle_pogos", template.id)
        assertEquals("Ankle Pogos", template.name)
    }
}
