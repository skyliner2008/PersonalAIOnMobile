package com.skyliner2008.jarvis.data

import com.skyliner2008.jarvis.PlatformLock
import com.skyliner2008.jarvis.currentTimeMillis
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/**
 * Centralized dynamic configuration for AI models used in JARVIS.
 * Synchronizes with Google Gemini API's ModelService.ListModels (/v1beta/models)
 * to avoid hardcoded model name traps, prevent 404 errors, and maximize Free Tier utilization.
 *
 * Free Tier Quota Map (verified against AI Studio console 2026-12-21):
 * - Live API (Unlimited RPM & RPD):
 *   • gemini-4-live (65K TPM) — flagship voice & unified fast/background reasoning
 *   • gemini-3.8-live (65K TPM) — primary LiveWorker
 *   • gemini-3.1-flash-live-preview (65K TPM) — secondary LiveWorker / voice fallback
 *   • gemini-3.8-live-extended-thinking (65K TPM) — deep-thinking Live fallback
 *   • gemini-2.5-flash-native-audio-preview-12-2025 (1M TPM) — heavy-context LiveWorker
 *   • gemini-4-live-translate (20K TPM) — real-time speech-to-speech translation (<2s start)
 *   • gemini-transcribe-live-1 (50K TPM) — real-time streaming meeting transcription
 * - Chat / Text-out High-Volume (250K TPM, full native tools + multimodal):
 *   • gemini-3.5-flash-lite (15 RPM / 250K TPM / 500 RPD)
 *   • gemini-3.1-flash-lite (15 RPM / 250K TPM / 500 RPD) → 1,000 RPD combined
 * - Ultra-High-RPD Free-Tier Spillover (Gemma 4 — 30 RPM / 16K TPM / 14.4K RPD each):
 *   • gemma-4-31b-it (14,400 RPD)
 *   • gemma-4-26b-a4b-it (14,400 RPD) → +28,800 RPD spillover when Flash-Lite hits daily cap
 * - Frontier Reasoning Reserve (5 RPM / 250K TPM / 20 RPD each — user-selectable, never spammed):
 *   • gemini-4-hydrogen, gemini-helium, gemini-3.8-flash, gemini-3.6-flash, gemini-3-flash
 * - Specialized High-Quota Free Tier:
 *   • gemini-decision-2 (200 RPM / 50K TPM / 10K RPD) — calibrated yes/no, choice, rubric scoring
 *   • gemini-embedding-2 (100 RPM / 30K TPM / 1K RPD) — multimodal cloud embeddings
 *   • gemini-transcribe-1 (30 RPM / 100K TPM / 300 RPD) — batch audio transcription & diarization
 */
object ModelConfig {

    /**
     * โมเดลแชทหลัก — Free Tier ใช้ตระกูล flash-lite (500 RPD/โมเดล × 2 = 1,000 RPD @ 250K TPM)
     * รองรับ native function calling และ multimodal เต็มรูปแบบ
     */
    const val DEFAULT_MAIN_MODEL = "gemini-3.5-flash-lite"

    /** โมเดลแชทหลักโควตาสูง 500 req/วัน @ 250K TPM (เรียงตามลำดับที่ใช้) */
    val CHAT_MODELS = listOf(
        "gemini-3.5-flash-lite",
        "gemini-3.1-flash-lite"
    )

    /**
     * โมเดล Gemma 4 โควตา Free Tier สูงมาก (30 RPM / 16K TPM / 14,400 RPD ต่อโมเดล = 28,800 RPD รวม)
     * ใช้เป็นตัวสำรองอัตโนมัติ (spillover) เมื่อ Flash-Lite ทั้งสองตัวหมดโควตารายวัน (ต้องคุม prompt ให้พอดี 16K TPM)
     */
    val GEMMA_FREE_MODELS = listOf(
        "gemma-4-31b-it",
        "gemma-4-26b-a4b-it"
    )

    /**
     * โมเดล Frontier / Reasoning บน Free Tier (20 RPD ต่อโมเดล @ 250K TPM)
     * ไม่ใส่ในสายแชทอัตโนมัติเพื่อเก็บโควตาไว้สำหรับงานที่ผู้ใช้เลือกเองหรือ AutoTrading/Reasoning เฉพาะจุด
     */
    val REASONING_FREE_MODELS = listOf(
        "gemini-4-hydrogen",
        "gemini-helium",
        "gemini-3.8-flash",
        "gemini-3.6-flash",
        "gemini-3-flash"
    )

    /** โมเดล Paid-only (0/0 บน Free Tier ตาม AI Studio console 2026-12-21) */
    private val PAID_ONLY_TOKENS = listOf(
        "gemini-4-neon",
        "gemini-4-carbon",
        "gemini-3.1-pro",
        "gemini-2.5-pro",
        "nano-banana-3",
        "lyria-4",
        "genie-4"
    )

    /**
     * Default model for Real-time Voice & Avatar (Live API).
     * `gemini-4-live`: Unified Gemini 4 Live model — Unlimited RPM/RPD, 65K TPM, 128K context,
     * >3x faster Time to First Audio than 3.8 Live.
     */
    const val DEFAULT_LIVE_MODEL = "gemini-4-live"

    /**
     * Deep-reasoning Live model — unified on `gemini-4-live` (via thinking_level = low/medium/high)
     * with `gemini-3.8-live-extended-thinking` kept in [SEED_LIVE_MODELS] as legacy fallback.
     */
    const val DEEP_THINKING_LIVE_MODEL = "gemini-4-live"

    /** โมเดล Live เฉพาะทาง — ใช้เฉพาะโหมดของมัน ไม่เอามาเป็นผู้ช่วยสนทนาทั่วไป */
    const val TRANSLATE_LIVE_MODEL = "gemini-4-live-translate"
    const val TRANSLATE_LIVE_FALLBACK = "gemini-3.5-live-translate-preview"
    const val TRANSCRIBE_LIVE_MODEL = "gemini-transcribe-live-1"
    const val TRANSCRIBE_LIVE_FALLBACK = "gemini-3.5-transcribe-live"

    /** Batch audio transcription with diarization (30 RPM / 100K TPM / 300 RPD on Free Tier) */
    const val TRANSCRIBE_BATCH_MODEL = "gemini-transcribe-1"

    /** Calibrated Decisions API model (200 RPM / 50K TPM / 10,000 RPD on Free Tier, 0 output tokens) */
    const val DECISION_MODEL = "gemini-decision-2"

    /** Multimodal cloud embedding model (100 RPM / 30K TPM / 1,000 RPD on Free Tier) */
    const val EMBEDDING_MODEL = "gemini-embedding-2"
    const val EMBEDDING_FALLBACK_MODEL = "gemini-embedding-001"

    /** โมเดลที่โควตา "ต่อวัน" หมดแล้ว → ดันไปท้าย chain จนกว่าจะรีเซ็ตเที่ยงคืน Pacific */
    private val _quotaExhaustedModels = mutableMapOf<String, Long>()

    // Seed list — ใช้ก่อน sync กับ API เท่านั้น; เรียงตามความคุ้มค่าบน Free Tier
    private val SEED_FALLBACK_MODELS = listOf(
        "gemini-3.5-flash-lite",
        "gemini-3.1-flash-lite",
        "gemma-4-31b-it",
        "gemma-4-26b-a4b-it",
        "gemini-4-hydrogen",
        "gemini-helium",
        "gemini-3.8-flash",
        "gemini-3.6-flash",
        "gemini-3-flash"
    )

    // Dynamically discovered active models from Google API (KMP-safe lock)
    private val dynamicLock = PlatformLock()
    private var _dynamicGeminiModels: List<String> = emptyList()
    private var _dynamicLiveModels: List<String> = emptyList()
    private val _deadModels = mutableSetOf<String>()
    private var _promotedLiveModel: String? = null
    private val _penalizedLiveModels = mutableMapOf<String, Long>()

    /**
     * ลำดับโมเดล Gemini สำรอง — ดึงจาก dynamic active models ที่ API คืนมาจริง
     * คัดกรองโมเดลที่ตาย (404) ออกทั้งหมดโดยอัตโนมัติ
     */
    val GEMINI_FALLBACK_MODELS: List<String>
        get() = getFallbackChain()

    /**
     * อัปเดตรายการโมเดลจริงที่ได้จาก Google ModelService.ListModels API
     */
    fun updateAvailableModels(models: List<GeminiModel>) {
        if (models.isEmpty()) return
        val genContentModels = models.filter { model ->
            val methods = model.supportedGenerationMethods ?: emptyList()
            methods.contains("generateContent")
        }.map { it.name.removePrefix("models/").trim() }

        val bidiModels = models.filter { model ->
            val methods = model.supportedGenerationMethods ?: emptyList()
            methods.contains("bidiGenerateContent")
        }.map { it.name.removePrefix("models/").trim() }

        // กรองเฉพาะโมเดลแชท/ข้อความทั่วไป (ตัด embedding, image generator, robotics, tts-only, lyria, decision, genie, omni)
        val filteredChatModels = genContentModels.filter { id ->
            val lc = id.lowercase()
            !lc.contains("embedding") &&
                !lc.contains("image") &&
                !lc.contains("banana") &&
                !lc.contains("robotics") &&
                !lc.contains("lyria") &&
                !lc.contains("clip") &&
                !lc.contains("transcribe") &&
                !lc.contains("tts") &&
                !lc.contains("decision") &&
                !lc.contains("genie") &&
                !lc.contains("omni") &&
                !lc.contains("computer-use") &&
                !lc.contains("1.0") &&
                !lc.contains("1.5") &&
                !lc.contains("2.0")
        }

        // จัดลำดับความสำคัญบน Free Tier:
        // 1. Primary 500 RPD Flash-Lite (3.5-flash-lite, 3.1-flash-lite)
        // 2. High-RPD Gemma 4 (14.4K RPD)
        // 3. Frontier Free-Tier 20 RPD (4-hydrogen, helium, 3.8/3.6/3-flash)
        // 4. Paid-only (0/0 Free Tier) อยู่ท้ายสุด
        val sortedChatModels = filteredChatModels.sortedWith(
            compareBy<String> { chatTierPriority(it) }
                .thenByDescending { extractModelVersion(it) }
                .thenBy { it }
        )

        // Live models: ใช้ bidiGenerateContent จริงจาก API + seed ที่รู้จัก
        // จัดกลุ่ม Unlimited-RPD Live ขึ้นก่อน RPD-capped Live (เช่น gemini-live-1 = 20 RPD, duplex-1 = 5 RPD)
        val liveCandidates = (bidiModels + SEED_LIVE_MODELS)
            .distinct()
            .filter { isConversationalLiveModel(it) }
            .sortedWith(
                compareByDescending<String> { isUnlimitedRpdLiveModel(it) }
                    .thenByDescending { extractModelVersion(it) }
                    .thenBy { it.lowercase().contains("thinking") }
                    .thenBy { it.lowercase().contains("native-audio") }
            )

        dynamicLock.withLock {
            _dynamicGeminiModels = sortedChatModels
            _dynamicLiveModels = liveCandidates
        }

        com.skyliner2008.jarvis.logDebug(
            "ModelConfig",
            "Updated dynamic models from API (${sortedChatModels.size} chat, ${liveCandidates.size} live) | chat=${sortedChatModels.take(6)} | live=$liveCandidates"
        )
    }

    /**
     * Seed สำหรับ Live — ทุกตัวเป็น Unlimited RPM & Unlimited RPD บน Free Tier (ตรวจสอบ 2026-12-21)
     */
    val SEED_LIVE_MODELS = listOf(
        "gemini-4-live",                                  // ใหม่สุด 65K TPM, 128K ctx, TTFA เร็วกว่า 3.8 >3x
        "gemini-3.8-live",                                // 65K TPM, เสถียรสูง
        "gemini-3.1-flash-live-preview",                  // 65K TPM (Gemini 3 Flash Live)
        "gemini-3.8-live-extended-thinking",              // 65K TPM, เหตุผลแน่นกว่า latency สูงกว่า
        "gemini-2.5-flash-native-audio-preview-12-2025"   // 1M TPM — สำรองสุดท้ายและงาน context ยาว
    )

    /**
     * Live model ที่ "คุยโต้ตอบ" ได้จริง — ตัดรุ่นเฉพาะทางที่เปิด WebSocket ได้แต่ใช้เป็นผู้ช่วยไม่ได้
     * (transcribe = แปลงเสียงเป็นข้อความอย่างเดียว, live-translate = แปลภาษาอย่างเดียว, tts = อ่านออกเสียงอย่างเดียว)
     */
    fun isConversationalLiveModel(modelId: String): Boolean {
        val lc = modelId.removePrefix("models/").lowercase()
        if (lc.isBlank()) return false
        if (lc.contains("transcribe") || lc.contains("translate") || lc.contains("tts")) return false
        if (lc.contains("embedding") || lc.contains("image") || lc.contains("banana") || lc.contains("lyria")) return false
        return lc.contains("live") || lc.contains("native-audio") || lc.contains("realtime") || lc.contains("dialog")
    }

    /**
     * true สำหรับโมเดล Live ที่มี RPD = Unlimited บน Free Tier
     * (แยกจาก `gemini-live-1` ที่ได้ 20 RPD และ `gemini-live-duplex-1` ที่ได้ 5 RPD)
     */
    fun isUnlimitedRpdLiveModel(modelId: String): Boolean {
        val lc = modelId.removePrefix("models/").lowercase()
        if (!isConversationalLiveModel(lc)) return false
        if (lc == "gemini-live-1" || lc.startsWith("gemini-live-1-") || lc.contains("duplex")) return false
        return true
    }

    /** true ถ้าโมเดลนี้คือตระกูล Gemma 4 (16K TPM, 14.4K RPD) */
    fun isGemmaModel(modelId: String): Boolean {
        val lc = modelId.removePrefix("models/").lowercase()
        return lc.startsWith("gemma-")
    }

    /** true ถ้าโมเดลนี้ใช้งานได้บน Free Tier (ไม่ใช่ 0/0 paid-only) */
    fun isFreeTierModel(modelId: String): Boolean {
        val lc = modelId.removePrefix("models/").lowercase()
        if (lc.isBlank()) return false
        if (PAID_ONLY_TOKENS.any { lc.contains(it) }) return false
        if (lc.contains("2.0-") || lc.contains("1.5-") || lc.contains("1.0-")) return false
        return true
    }

    /** ป้ายสรุปโควตา Free Tier สำหรับแสดงใน Settings UI */
    fun freeTierQuotaLabel(modelId: String): String {
        val lc = modelId.removePrefix("models/").lowercase()
        return when {
            !isFreeTierModel(lc) -> "Paid only"
            lc.contains("native-audio") -> "Free ∞/วัน · 1M TPM"
            lc == "gemini-transcribe-live-1" -> "Free ∞/วัน · 50K TPM"
            lc.contains("transcribe-live") || lc.contains("live-translate") -> "Free ∞/วัน · 20K TPM"
            lc == "gemini-live-duplex-1" -> "Free 5/วัน · 65K TPM"
            lc == "gemini-live-1" -> "Free 20/วัน · 65K TPM"
            isUnlimitedRpdLiveModel(lc) -> "Free ∞/วัน · 65K TPM"
            lc in CHAT_MODELS -> "Free 500/วัน · 250K TPM"
            lc.startsWith("gemma-4") -> "Free 14.4K/วัน · 16K TPM"
            lc.startsWith("gemini-decision") -> "Free 10K/วัน · 200 RPM"
            lc.startsWith("gemini-embedding") -> "Free 1K/วัน · 100 RPM"
            lc == "gemini-transcribe-1" -> "Free 300/วัน · 100K TPM"
            lc == "gemini-4-hydrogen" || lc == "gemini-helium" || lc.contains("flash") -> "Free 20/วัน · 250K TPM"
            else -> "Free Tier"
        }
    }

    /** ลำดับความสำคัญในรายการแชท (เลขน้อย = ขึ้นก่อน) */
    private fun chatTierPriority(id: String): Int {
        val lc = id.removePrefix("models/").lowercase()
        return when {
            lc in CHAT_MODELS -> 0                                            // 500 RPD @ 250K TPM (primary)
            lc.startsWith("gemma-4") -> 1                                     // 14.4K RPD @ 16K TPM (spillover)
            lc.contains("lite") && !lc.contains("2.5") && isFreeTierModel(lc) -> 2
            lc == "gemini-4-hydrogen" || lc == "gemini-helium" -> 3           // 20 RPD Gemini 4
            isFlashModel(lc) && isFreeTierModel(lc) -> 4                      // 20 RPD Gemini 3.x Flash
            isFreeTierModel(lc) -> 5
            else -> 9                                                         // Paid-only (Pro / Neon / Carbon)
        }
    }

    /**
     * โควตารายวันของโมเดลนี้หมดแล้ว (429 แบบ PerDay) — ดันไปท้าย chain จนกว่าจะรีเซ็ต
     * Free Tier: flash-lite = 500/วัน, gemma-4 = 14.4K/วัน, flash/hydrogen = 20/วัน, รีเซ็ตเที่ยงคืน Pacific
     */
    fun markModelQuotaExhausted(modelName: String, dailyQuota: Boolean) {
        val clean = modelName.removePrefix("models/").trim()
        if (clean.isBlank()) return
        val now = currentTimeMillis()
        val until = if (dailyQuota) nextPacificResetMs() else now + 60_000L
        dynamicLock.withLock { _quotaExhaustedModels[clean] = until }
        val minutesLeft = (until - now) / 60_000L
        com.skyliner2008.jarvis.logDebug(
            "ModelConfig",
            "🪫 Model '$clean' quota exhausted (${if (dailyQuota) "daily" else "per-minute"}) — deprioritized for ~${minutesLeft} min"
        )
    }

    fun isModelQuotaExhausted(modelName: String): Boolean {
        val clean = modelName.removePrefix("models/").trim()
        val now = currentTimeMillis()
        return dynamicLock.withLock {
            val until = _quotaExhaustedModels[clean] ?: return@withLock false
            if (until > now) true else {
                _quotaExhaustedModels.remove(clean)
                false
            }
        }
    }

    /**
     * โมเดลที่ใช้เป็นสายแชทอัตโนมัติได้บน Free Tier:
     * - ตระกูล Flash-Lite รุ่นปัจจุบัน (500 req/วัน @ 250K TPM): 3.5-flash-lite, 3.1-flash-lite
     * - ตระกูล Gemma 4 (14.4K req/วัน @ 16K TPM): gemma-4-31b-it, gemma-4-26b-a4b-it (spillover)
     * ไม่อนุญาตโมเดล 20 req/วัน (เช่น 2.5-flash-lite, 3.8-flash, 4-hydrogen) ในสายอัตโนมัติ เพื่อเก็บไว้ใช้เมื่อผู้ใช้เลือกเอง
     */
    fun isChatAllowedModel(modelId: String): Boolean {
        val clean = modelId.removePrefix("models/").lowercase()
        if (clean in CHAT_MODELS) return true
        if (clean in GEMMA_FREE_MODELS || clean.startsWith("gemma-4")) return true
        if (clean.contains("2.5") || clean.contains("2.0") || clean.contains("1.5")) return false
        return clean.contains("lite") && clean.startsWith("gemini-") && !isLiveModel(clean) && !clean.contains("tts") && !clean.contains("image")
    }

    /**
     * โควตารายวันของโมเดลแชทหลักหมดทั้งหมดหรือยัง — ใช้แจ้งผู้ใช้แทนการปล่อยให้ error ดิบๆ
     * @return ข้อความแจ้งเตือน หรือ null ถ้ายังใช้ได้
     */
    fun chatQuotaExhaustedMessage(): String? {
        val usable = getFallbackChain().filter { !isModelQuotaExhausted(it) }
        if (usable.isNotEmpty()) return null
        return "⚠️ โควตาแชทรายวันของ Gemini free tier หมดแล้ว (Flash-Lite 500×2 + Gemma 4 14.4K×2) " +
            "โควตาจะรีเซ็ตเที่ยงคืนเวลา Pacific (ประมาณ 14:00–15:00 ตามเวลาไทย) — " +
            "ระหว่างนี้ยังใช้โหมดเสียง (Gemini 4 Live) ได้ตามปกติเพราะไม่จำกัดจำนวนครั้ง"
    }

    /**
     * ชื่อที่อ่านง่ายจาก model id — ใช้แทน label ที่ hardcode ไว้ (ชื่อโมเดลเปลี่ยนบ่อย)
     * เช่น "gemini-4-live" → "Gemini 4 Live", "gemma-4-31b-it" → "Gemma 4 31B"
     */
    fun displayNameFor(modelId: String): String {
        val clean = modelId.removePrefix("models/").trim()
        if (clean.isBlank()) return modelId
        val isPreview = clean.contains("preview")
        val words = clean.split("-").filter { it.isNotBlank() && it != "preview" && it != "it" }
        val pretty = words.joinToString(" ") { part ->
            when {
                part.equals("gemini", true) -> "Gemini"
                part.equals("gemma", true) -> "Gemma"
                part.equals("tts", true) -> "TTS"
                part.matches(Regex("\\d+[bB]")) -> part.uppercase()
                part.matches(Regex("a\\d+[bB]")) -> part.uppercase()
                part.firstOrNull()?.isDigit() == true -> part
                else -> part.replaceFirstChar { it.uppercase() }
            }
        }
        return if (isPreview) "$pretty (preview)" else pretty
    }

    /**
     * โมเดลสำหรับงานปริมาณมาก/เบื้องหลัง บน Free Tier
     * — ตระกูล flash-lite (500 req/วัน @ 250K TPM) มาก่อน แล้วตามด้วย gemma-4 (14.4K req/วัน)
     */
    fun getHighVolumeModel(): String {
        val pool = getActiveGeminiModels()
        return pool.firstOrNull { it in CHAT_MODELS && !isModelQuotaExhausted(it) }
            ?: pool.firstOrNull { it.startsWith("gemma-4") && !isModelQuotaExhausted(it) }
            ?: CHAT_MODELS.firstOrNull { !isModelQuotaExhausted(it) }
            ?: GEMMA_FREE_MODELS.firstOrNull { !isModelQuotaExhausted(it) }
            ?: DEFAULT_MAIN_MODEL
    }

    /** true ถ้าโมเดลไม่ควรรับ parameter `temperature` (ตามคู่มือ Gemini 4 / 3.5 Flash-Lite migration) */
    fun omitTemperature(modelId: String): Boolean {
        val lc = modelId.removePrefix("models/").lowercase()
        return lc.startsWith("gemini-4") || lc.startsWith("gemini-3.5-flash-lite") || lc == "gemini-helium"
    }

    /** เที่ยงคืนถัดไปตามเวลา Pacific — เวลารีเซ็ต RPD ของ Gemini API */
    private fun nextPacificResetMs(): Long {
        val zone = runCatching { kotlinx.datetime.TimeZone.of("America/Los_Angeles") }
            .getOrElse { kotlinx.datetime.TimeZone.UTC }
        val now = kotlinx.datetime.Clock.System.now()
        val localDate = now.toLocalDateTime(zone).date
        val nextMidnight = localDate.plus(1, kotlinx.datetime.DateTimeUnit.DAY)
            .atStartOfDayIn(zone)
        return nextMidnight.toEpochMilliseconds()
    }

    /**
     * เลื่อนโมเดล Live ที่เชื่อมต่อสำเร็จและสุขภาพดีขึ้นเป็นอันดับ 1
     */
    fun promoteHealthyLiveModel(modelName: String) {
        val clean = modelName.removePrefix("models/").trim()
        if (clean.isBlank() || isModelDead(clean)) return
        dynamicLock.withLock {
            _promotedLiveModel = clean
            _penalizedLiveModels.remove(clean)
            if (_dynamicLiveModels.isNotEmpty()) {
                val reordered = mutableListOf(clean)
                _dynamicLiveModels.forEach { if (it != clean) reordered.add(it) }
                _dynamicLiveModels = reordered
            }
        }
        com.skyliner2008.jarvis.logDebug("ModelConfig", "🚀 Promoted healthy live model: '$clean' to top priority")
    }

    /**
     * ทำโทษโมเดล Live ที่เกิด timeout/ขัดข้องชั่วคราว ให้ถอยไปอยู่ท้าย chain
     * ป้องกันไม่ให้การเชื่อมต่อถัดไปต้องเสียเวลากับโมเดลเดิมซ้ำๆ
     */
    fun penalizeLiveModel(modelName: String, durationMs: Long = 60_000L) {
        val clean = modelName.removePrefix("models/").trim()
        if (clean.isBlank()) return
        val expiry = currentTimeMillis() + durationMs
        dynamicLock.withLock {
            _penalizedLiveModels[clean] = expiry
            if (_promotedLiveModel == clean) {
                _promotedLiveModel = null
            }
        }
        com.skyliner2008.jarvis.logDebug("ModelConfig", "⏳ Penalized live model '$clean' for ${durationMs / 1000}s due to timeout/failure")
    }

    fun isLiveModelPenalized(modelName: String): Boolean {
        val clean = modelName.removePrefix("models/").trim()
        val now = currentTimeMillis()
        return dynamicLock.withLock {
            val exp = _penalizedLiveModels[clean] ?: return@withLock false
            if (exp > now) {
                true
            } else {
                _penalizedLiveModels.remove(clean)
                false
            }
        }
    }

    /**
     * ดึง Live fallback chain แบบ dynamic — นำ primaryModel / promoted model ขึ้นต้น (ถ้ามี)
     * ตามด้วยโมเดล Live จริงที่ active (Unlimited-RPD มาก่อน) โดยตัด dead models ทิ้ง และดันโมเดลที่ติด penalty ไปท้ายสุด
     */
    fun getLiveFallbackChain(primaryModel: String? = null): List<String> {
        val now = currentTimeMillis()
        val (pool, promoted, penalized) = dynamicLock.withLock {
            _penalizedLiveModels.entries.removeAll { it.value <= now }
            val active = if (_dynamicLiveModels.isNotEmpty()) _dynamicLiveModels else SEED_LIVE_MODELS
            val dead = _deadModels.toSet()
            val available = active.filter { it !in dead }
            Triple(available, _promotedLiveModel, _penalizedLiveModels.keys.toSet())
        }

        val primaryClean = primaryModel?.removePrefix("models/")?.trim()
        val unpenalizedResult = mutableListOf<String>()
        val penalizedResult = mutableListOf<String>()

        fun addCandidate(m: String) {
            if (m.isBlank() || isModelDead(m)) return
            if (m in unpenalizedResult || m in penalizedResult) return
            if (m in penalized) {
                penalizedResult.add(m)
            } else {
                unpenalizedResult.add(m)
            }
        }

        // 1. Primary requested model
        if (!primaryClean.isNullOrBlank()) {
            addCandidate(primaryClean)
        }
        // 2. Previously promoted healthy live model
        if (!promoted.isNullOrBlank()) {
            addCandidate(promoted)
        }
        // 3. Dynamic or seed models
        for (m in pool) {
            addCandidate(m)
        }
        for (m in SEED_LIVE_MODELS) {
            addCandidate(m)
        }

        val combined = unpenalizedResult + penalizedResult
        return if (combined.isNotEmpty()) combined else SEED_LIVE_MODELS.filter { !isModelDead(it) }
    }

    /**
     * ดึง fallback chain แบบ dynamic สำหรับ Free Tier:
     * 1. primaryModel (ถ้าผู้ใช้เลือกเองใน Settings)
     * 2. Flash-Lite 500 RPD × 2 (250K TPM, full tools)
     * 3. โมเดล chat-allowed อื่นจาก API (รวม Gemma 4 14.4K RPD × 2 เป็น spillover เมื่อ Flash-Lite หมด)
     * 4. ดันโมเดลที่ติด 429 รายวันไปท้ายสุด
     */
    fun getFallbackChain(primaryModel: String? = null): List<String> {
        val pool = dynamicLock.withLock {
            val active = if (_dynamicGeminiModels.isNotEmpty()) _dynamicGeminiModels else SEED_FALLBACK_MODELS
            val dead = _deadModels.toSet()
            active.filter { it !in dead }
        }

        val primaryClean = primaryModel?.removePrefix("models/")?.trim()
        val result = mutableListOf<String>()
        // 1. โมเดลที่ผู้ใช้เลือกเองใน Settings มาก่อนเสมอ (แม้จะเป็น 20 RPD ก็เคารพการตั้งค่า)
        if (!primaryClean.isNullOrBlank() && !isModelDead(primaryClean)) {
            result.add(primaryClean)
        }
        // 2. โมเดลแชทหลัก: Flash-Lite 500 req/วัน @ 250K TPM
        for (m in CHAT_MODELS) {
            if (m !in result && !isModelDead(m)) result.add(m)
        }
        // 3. โมเดลแชทโควตาสูงอื่นๆ ที่ API คืนมา
        for (m in pool) {
            if (m !in result && isChatAllowedModel(m) && !isGemmaModel(m)) result.add(m)
        }
        // 4. Spillover โควตาสูงมาก: Gemma 4 (14,400 RPD/โมเดล × 2 = 28,800 RPD)
        for (m in GEMMA_FREE_MODELS) {
            if (m !in result && !isModelDead(m)) result.add(m)
        }
        for (m in pool) {
            if (m !in result && isGemmaModel(m) && isChatAllowedModel(m)) result.add(m)
        }
        if (result.isEmpty()) return listOf(DEFAULT_MAIN_MODEL)
        val (available, exhausted) = result.partition { !isModelQuotaExhausted(it) }
        return available + exhausted
    }

    /**
     * บันทึกว่าโมเดลนี้ตาย/ถูกปลดระวาง/404 เพื่อตัดออกจากทุก chain
     */
    fun markModelDead(modelName: String) {
        val clean = modelName.removePrefix("models/").trim()
        if (clean.isBlank()) return
        dynamicLock.withLock {
            _deadModels.add(clean)
            _dynamicGeminiModels = _dynamicGeminiModels.filter { it != clean }
            _dynamicLiveModels = _dynamicLiveModels.filter { it != clean }
        }
        com.skyliner2008.jarvis.logError(
            "ModelConfig",
            "⚠️ Model '$clean' marked as DEAD (404/unsupported). Purged from active pool."
        )
    }

    fun isModelDead(modelName: String): Boolean {
        val clean = modelName.removePrefix("models/").trim()
        return dynamicLock.withLock { clean in _deadModels }
    }

    fun isModelSupported(modelName: String): Boolean {
        val clean = modelName.removePrefix("models/").trim()
        if (isModelDead(clean)) return false
        return dynamicLock.withLock {
            if (_dynamicGeminiModels.isEmpty()) true
            else clean in _dynamicGeminiModels
        }
    }

    /** โมเดลหลักที่ดีที่สุด ณ ปัจจุบันบน Free Tier (Flash-Lite ก่อน) */
    fun getBestActiveModel(): String {
        return dynamicLock.withLock {
            _dynamicGeminiModels.firstOrNull { it !in _deadModels && it in CHAT_MODELS }
                ?: _dynamicGeminiModels.firstOrNull { it !in _deadModels && isFreeTierModel(it) }
                ?: DEFAULT_MAIN_MODEL
        }
    }

    /** โมเดล Live ที่ดีที่สุด ณ ปัจจุบัน (Gemini 4 Live) */
    fun getBestLiveModel(): String {
        return dynamicLock.withLock {
            _dynamicLiveModels.firstOrNull { it !in _deadModels && isUnlimitedRpdLiveModel(it) }
                ?: _dynamicLiveModels.firstOrNull { it !in _deadModels }
                ?: DEFAULT_LIVE_MODEL
        }
    }

    /** รายชื่อโมเดล active ทั้งหมด */
    fun getActiveGeminiModels(): List<String> {
        return dynamicLock.withLock {
            val dead = _deadModels.toSet()
            if (_dynamicGeminiModels.isNotEmpty()) _dynamicGeminiModels.filter { it !in dead }
            else SEED_FALLBACK_MODELS.filter { it !in dead }
        }
    }

    private fun isFlashModel(id: String): Boolean {
        val lc = id.lowercase()
        return lc.contains("flash") || lc == "gemini-4-hydrogen" || lc == "gemini-helium"
    }

    private fun extractModelVersion(id: String): Double {
        val lc = id.removePrefix("models/").lowercase()
        if (lc == "gemini-helium") return 4.0
        val regex = Regex("""(?:gemini|gemma)-(\d+(?:\.\d+)?)""")
        val match = regex.find(lc)
        return match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
    }

    /** Checks if a model name is intended for Live mode (bidirectional WebSocket). */
    fun isLiveModel(modelName: String): Boolean {
        val m = modelName.lowercase().removePrefix("models/")
        return m.contains("live") || m.contains("flash-live") || m.contains("native-audio") || m.contains("realtime")
    }

    /**
     * Checks if a model supports native function calling (Bidi or Tool use).
     */
    fun supportsNativeTools(modelName: String): Boolean {
        val m = modelName.lowercase().removePrefix("models/")
        if (m.contains("gemini")) {
            return !m.contains("embedding") && !m.contains("imagen") && !m.contains("1.0") && !m.contains("decision")
        }
        // Gemma 4 instruction-tuned models support structured function calling
        if (m.startsWith("gemma-4")) return true
        // OpenAI
        if (m.startsWith("gpt-") || m.startsWith("o1-") || m.startsWith("o3-") || m.startsWith("o4-")) return true
        // Claude
        if (m.contains("claude-")) return true
        // OpenRouter / Groq / NIM providers
        return m.startsWith("openai/") ||
            m.startsWith("anthropic/") ||
            m.startsWith("google/") ||
            m.startsWith("meta-llama/") ||
            m.startsWith("qwen/") ||
            m.startsWith("deepseek/")
    }

    /** Resets internal in-memory caches and sets for unit tests. */
    fun resetForTesting() {
        dynamicLock.withLock {
            _deadModels.clear()
            _dynamicGeminiModels = emptyList()
            _dynamicLiveModels = emptyList()
            _promotedLiveModel = null
            _penalizedLiveModels.clear()
            _quotaExhaustedModels.clear()
        }
    }
}
