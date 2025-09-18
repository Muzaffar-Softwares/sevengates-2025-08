package com.sevengates.gates

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ProfileSafetyBiasTest {
    @Test
    fun test_biasingIncreasesBoneDoseEmphasis() {
        val baseProfile =
            UserProfile(
                ageBand = AgeBand.AGE_55_PLUS,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
            )
        val biasedProfile =
            baseProfile.copy(
                // Explicit menopause/50+ safety emphasis flag
                // The data class will gain this property in implementation
                menopauseOr50Plus = true,
            )

        val engine = GateEngine()
        val ctxBase = PersonalizationContext(profile = baseProfile)
        val ctxBiased = PersonalizationContext(profile = biasedProfile)

        val resBase = engine.personalize(ctxBase)
        val resBiased = engine.personalize(ctxBiased)

        // Plyometric caps should be lower when biasing is enabled
        assertTrue(
            resBiased.budgets.plyoL4ContactsPerLeg < resBase.budgets.plyoL4ContactsPerLeg,
            "L4 plyo cap should be lower with menopause/50+ bias",
        )
        assertTrue(
            resBiased.budgets.plyoL5ContactsPerLeg < resBase.budgets.plyoL5ContactsPerLeg,
            "L5 plyo cap should be lower with menopause/50+ bias",
        )
        // Signal increased emphasis on bone-dose safety to downstream planners
        assertTrue("BONE_DOSE_PRIORITY" in resBiased.flags)
    }
}
