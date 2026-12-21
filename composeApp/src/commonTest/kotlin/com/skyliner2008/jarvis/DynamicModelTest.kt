package com.skyliner2008.jarvis

import com.skyliner2008.jarvis.data.GeminiModel
import com.skyliner2008.jarvis.data.ModelConfig
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DynamicModelTest {

    @BeforeTest
    fun setUp() {
        ModelConfig.resetForTesting()
    }

    @AfterTest
    fun tearDown() {
        ModelConfig.resetForTesting()
    }

    @Test
    fun testUpdateAvailableModels_FiltersAndPrioritizesFlash() {
        val sampleModels = listOf(
            GeminiModel(
                name = "models/text-embedding-004",
                displayName = "Text Embedding 004",
                supportedGenerationMethods = listOf("embedContent")
            ),
            GeminiModel(
                name = "models/gemini-2.5-pro",
                displayName = "Gemini 2.5 Pro",
                supportedGenerationMethods = listOf("generateContent")
            ),
            GeminiModel(
                name = "models/gemini-3.8-flash",
                displayName = "Gemini 3.8 Flash",
                supportedGenerationMethods = listOf("generateContent", "countTokens")
            ),
            GeminiModel(
                name = "models/gemini-3.6-flash",
                displayName = "Gemini 3.6 Flash",
                supportedGenerationMethods = listOf("generateContent", "countTokens")
            ),
            GeminiModel(
                name = "models/gemini-3.1-flash-lite",
                displayName = "Gemini 3.1 Flash Lite",
                supportedGenerationMethods = listOf("generateContent", "countTokens")
            ),
            GeminiModel(
                name = "models/imagen-3.0-generate-002",
                displayName = "Imagen 3.0",
                supportedGenerationMethods = listOf("predict")
            )
        )

        ModelConfig.updateAvailableModels(sampleModels)

        val active = ModelConfig.getActiveGeminiModels()

        // Embedding and Imagen must be excluded
        assertFalse(active.contains("text-embedding-004"))
        assertFalse(active.contains("imagen-3.0-generate-002"))

        // Flash and Pro with generateContent must be included
        assertTrue(active.contains("gemini-3.8-flash"))
        assertTrue(active.contains("gemini-3.6-flash"))
        assertTrue(active.contains("gemini-3.1-flash-lite"))
        assertTrue(active.contains("gemini-2.5-pro"))

        // Flash models must be prioritized before Pro models, and 3.8 before 3.6
        val flash38Idx = active.indexOf("gemini-3.8-flash")
        val flash36Idx = active.indexOf("gemini-3.6-flash")
        val pro25Idx = active.indexOf("gemini-2.5-pro")

        assertTrue(flash38Idx < flash36Idx, "3.8-flash should appear before 3.6-flash")
        assertTrue(flash36Idx < pro25Idx, "Flash models should appear before Pro models")
    }

    @Test
    fun testDeadModelBlacklisting() {
        // Mark invalid/non-existent model as dead
        ModelConfig.markModelDead("gemini-3.1-pro")

        assertTrue(ModelConfig.isModelDead("gemini-3.1-pro"))
        assertTrue(ModelConfig.isModelDead("models/gemini-3.1-pro"))

        val fallbackChain = ModelConfig.getFallbackChain("gemini-3.1-pro")
        assertFalse(fallbackChain.contains("gemini-3.1-pro"), "Dead model must NOT be in fallback chain")
        assertTrue(fallbackChain.isNotEmpty(), "Fallback chain should have alternative models")
    }

    @Test
    fun testFallbackChainIncludesPrimaryWhenAlive() {
        val primary = "gemini-3.6-flash"
        val chain = ModelConfig.getFallbackChain(primary)
        assertEquals(primary, chain.firstOrNull(), "Live primary model should be first in chain")
    }

    @Test
    fun testGetBestActiveModel() {
        val best = ModelConfig.getBestActiveModel()
        assertTrue(best.isNotBlank())
        assertFalse(ModelConfig.isModelDead(best))
    }

    @Test
    fun testLiveFallbackChain_PrioritizesPrimaryAndExcludesDead() {
        val chain = ModelConfig.getLiveFallbackChain("gemini-3.1-flash-live-preview")
        assertTrue(chain.isNotEmpty(), "Live fallback chain should not be empty")
        assertEquals("gemini-3.1-flash-live-preview", chain.first(), "Primary live model should be first")
        assertTrue(chain.any { it.contains("2.5-flash-native-audio") }, "Native audio dialog stays as the last-resort fallback")

        // Mark a model as dead and verify it is filtered out
        ModelConfig.markModelDead("gemini-3.1-flash-live-preview")
        val chainAfterDead = ModelConfig.getLiveFallbackChain("gemini-3.1-flash-live-preview")
        assertFalse(chainAfterDead.contains("gemini-3.1-flash-live-preview"), "Dead live model must be excluded from chain")
        assertEquals("gemini-4-live", chainAfterDead.first(), "Chain must fall back to the newest live model (Gemini 4 Live)")
    }

    @Test
    fun testLiveSystemPrompt_GreetsOnceInItsOwnWords() {
        val livePrompt = com.skyliner2008.jarvis.ai.JarvisPersona.LIVE_SYSTEM_PROMPT
        // no word-for-word greeting: the model said it instead of the answer after tool results
        // (logcat 2026-10-01 23:29:08 gold price, 23:29:59 the job handed to the assistant)
        kotlin.test.assertFalse(livePrompt.contains("จาวิสพร้อมคุยแล้ว"), "Live prompt must not give a greeting to repeat")
        assertTrue(livePrompt.contains("ทักทายได้ครั้งเดียวต่อเซสชัน"), "Live prompt must allow one greeting per session")
        assertTrue(livePrompt.contains("การออกเสียงและสำเนียงภาษาไทย"), "Live prompt must enforce natural standard Thai articulation")
    }

    @Test
    fun testPetLiveSystemPrompt_HasNoGreetingToRepeat() {
        val persona = com.skyliner2008.jarvis.ai.JarvisPersona
        val wasPet = persona.isPetMode
        persona.isPetMode = true
        try {
            val petPrompt = persona.LIVE_SYSTEM_PROMPT
            // logcat 2026-10-02 11:42:03: asked for BTC, the pet said its example sentence "สวัสดีฮับบอส! วันนี้เล่นอะไรกันดีฮับ"
            // instead of "got it, my assistant is on it" — the only quoted greetings left are the app's own session openers
            val greetings = Regex("\"สวัสดี[^\"]*\"").findAll(petPrompt).map { it.value }.toSet()
            val openers = setOf("\"สวัสดีฮับ พร้อมเล่นแล้ว\"", "\"สวัสดีจาวิส พร้อมคุยไหม\"")
            assertTrue(greetings.all { it in openers }, "Pet prompt must not give a greeting to repeat: $greetings")
            assertTrue(petPrompt.contains("ห้ามทักทาย"), "Pet prompt must forbid greeting after the first answer")
        } finally {
            persona.isPetMode = wasPet
        }
    }

    @Test
    fun testDefaultLiveModel_IsNewestGemini4Live() {
        // 2026-12-21: Gemini 4 Live (65K TPM, Unlimited RPM/RPD, >3x faster TTFA) is primary
        assertEquals("gemini-4-live", ModelConfig.DEFAULT_LIVE_MODEL)
        assertEquals("gemini-4-live", ModelConfig.DEEP_THINKING_LIVE_MODEL)
        assertEquals("gemini-4-live-translate", ModelConfig.TRANSLATE_LIVE_MODEL)
        assertEquals("gemini-transcribe-live-1", ModelConfig.TRANSCRIBE_LIVE_MODEL)
        assertEquals("gemini-embedding-2", ModelConfig.EMBEDDING_MODEL)
        assertEquals("gemini-decision-2", ModelConfig.DECISION_MODEL)
    }

    @Test
    fun testFreeTierClassificationAndSpillover() {
        // Primary 500 RPD Flash-Lite models come first, followed by 14.4K RPD Gemma 4 spillover
        val chain = ModelConfig.getFallbackChain()
        assertEquals("gemini-3.5-flash-lite", chain[0])
        assertEquals("gemini-3.1-flash-lite", chain[1])
        assertTrue(chain.contains("gemma-4-31b-it"), "Gemma 4 31B (14.4K RPD) must be in spillover chain: $chain")
        assertTrue(chain.contains("gemma-4-26b-a4b-it"), "Gemma 4 26B (14.4K RPD) must be in spillover chain: $chain")
        assertFalse(chain.contains("gemini-4-hydrogen"), "20-RPD frontier model must stay reserved unless chosen by user")
        assertFalse(chain.contains("gemini-2.5-flash-lite"), "Legacy 20-RPD 2.5-flash-lite must not be in auto chain")

        // Paid-only models (0/0 on Free Tier) must be flagged as non-free
        assertFalse(ModelConfig.isFreeTierModel("gemini-4-neon"))
        assertFalse(ModelConfig.isFreeTierModel("gemini-4-carbon"))
        assertFalse(ModelConfig.isFreeTierModel("gemini-3.1-pro"))
        assertTrue(ModelConfig.isFreeTierModel("gemini-4-hydrogen"))
        assertTrue(ModelConfig.isFreeTierModel("gemma-4-31b-it"))
        assertTrue(ModelConfig.isFreeTierModel("gemini-4-live"))

        // RPD-capped live models (20 RPD / 5 RPD) must rank below unlimited-RPD live models
        assertTrue(ModelConfig.isUnlimitedRpdLiveModel("gemini-4-live"))
        assertFalse(ModelConfig.isUnlimitedRpdLiveModel("gemini-live-1"))
        assertFalse(ModelConfig.isUnlimitedRpdLiveModel("gemini-live-duplex-1"))

        // Exhausting both Flash-Lite models spills over cleanly to Gemma 4 (28,800 RPD combined)
        ModelConfig.markModelQuotaExhausted("gemini-3.5-flash-lite", dailyQuota = true)
        ModelConfig.markModelQuotaExhausted("gemini-3.1-flash-lite", dailyQuota = true)
        val afterExhaust = ModelConfig.getFallbackChain()
        assertEquals("gemma-4-31b-it", afterExhaust.first())
    }

    @Test
    fun testPromoteHealthyLiveModel() {
        val model = "gemini-2.5-flash-native-audio-latest"
        ModelConfig.promoteHealthyLiveModel(model)
        val chain = ModelConfig.getLiveFallbackChain()
        assertEquals(model, chain.first(), "Promoted model should be first in chain")
    }

    @Test
    fun testPenalizeLiveModel_DemotesToEnd() {
        val target = "gemini-2.5-flash-native-audio-preview-09-2025"
        ModelConfig.penalizeLiveModel(target, durationMs = 60_000L)
        assertTrue(ModelConfig.isLiveModelPenalized(target))

        val chain = ModelConfig.getLiveFallbackChain(target)
        // Even when passed as primary, penalized model should NOT be first
        assertFalse(chain.first() == target, "Penalized model should not be first in fallback chain")
        assertTrue(chain.contains(target), "Penalized model should still be in chain as fallback")
        assertEquals(target, chain.last(), "Penalized model should be moved to the tail")
    }
}
