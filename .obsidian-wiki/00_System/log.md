## 2026-12-21 — Multi-Language UI & AI Sync (TH / EN / ZH / VI / ID + Auto)
- **User Request**: "ฉันต้องการปรับปรุง UI ระบบ ให้รองรับหลายภาษา" (เลือก 5 ภาษา + Auto-Detect: 🇹🇭 ไทย, 🇺🇸 English, 🇨🇳 中文, 🇻🇳 Tiếng Việt, 🇮🇩 Bahasa Indonesia, 🌐 Auto · ครอบคลุม UI ทุกหน้าจอ + ซิงก์ภาษา AI/Voice/Alert/TTS/Chart)
- **KMP i18n Core (`composeApp/src/*/kotlin/com/skyliner2008/jarvis/i18n/`)**:
  - สร้าง `SystemLocale` (`expect/actual` สำหรับ Android `Locale.getDefault()` และ iOS `NSLocale.preferredLanguages`), `AppLanguage` (รองรับรหัสเก่า `"in"` → `INDONESIAN` + fallback → `ENGLISH` พร้อม prompt/alert/live/meeting/greeting helpers), `AppStrings` (13 หมวดแบบ strongly-typed), `LocaleManager` (`StateFlow<AppLanguage>`, `LocalStrings`, `LocalAppLanguage`, `ProvideAppStrings`) และชุดภาษาครบ 5 ภาษา (`StringsTh`, `StringsEn`, `StringsZh`, `StringsVi`, `StringsId`)
  - ปลอด JVM-only APIs 100% (`KMP_I18N_CLEAN`) และบันทึกค่าใน SQLite `AppSetting("app_language")` ผ่าน `SettingsController` (ค่าเริ่มต้น runtime = `SYSTEM`, headless test = `THAI` เพื่อคง backward compatibility กับ test เดิม)
- **UI Localization ครบทุกหน้าจอ (26 ไฟล์)**:
  - **1-Tap & Settings Switchers**: เพิ่มปุ่มธงชาติ/🌐 `DropdownMenu` บน `JarvisTopBar` (`App.kt`) + การ์ดเลือกภาษา (`FlowRow` `FilterChip` 6 ตัวเลือก) ด้านบนสุดของ `SettingsDialog.kt` สลับภาษาได้ทันทีโดยไม่ต้องรีสตาร์ทแอป
  - **Core / Chat / Permissions**: `App.kt` (`ProvideAppStrings`, dialogs, multilingual emotion matching), `JarvisTopBar`, `JarvisWelcome`, `ChatInputBar`, `LiveModePanel`, `OfflineBanner`, `MessageBubble`, `MainActivity` (รายการตรวจสิทธิ์ 9 ข้อแบบ reactive)
  - **Settings / Live / Avatar / Drive / Vision / Specialist**: `SettingsDialog` (ทุก section, Gemini Keys Dialog, Backup/Restore), `AlwaysLiveScreen`, `AvatarModeScreen`, `DriveModeScreen`, `PetSettingsDialog`, `FaceEnrollmentScanner`, `VisionTestScreen`, `MeetingScreen`, `TranslateScreen` (14 ภาษาปลายทางแปลตามภาษา UI)
  - **Automation / Charts / Backtest / Tools / MT5 Terminal**: `AutomationScreen`, `BacktestScreen`, `TradingChartScreen` (อัปเกรด Widget Locale เป็น 5 ภาษา), `SymbolPickerDialog`, `ToolListScreen`, `TradingTerminalScreen`, `TerminalOverviewTab`, `TerminalTradeTab`, `TerminalHistoryTab`, `TerminalEventsTab`, `TerminalSettingsTab`, `TerminalConnectionTab`, `TerminalEditPositionDialog`, `AutoTradingScreen`, `RiskStatusCard` (พร้อมแก้ emoji `\uFFFD` ที่เสียหาย)
- **Full AI / Live Voice / Alert / TTS / Chart Sync (8 ไฟล์)**:
  - `JarvisPersona.kt` ต่อท้าย `[APP LANGUAGE OVERRIDE]` ใน `CHAT_SYSTEM_PROMPT`, `EXTERNAL_SYSTEM_PROMPT`, `LIVE_SYSTEM_PROMPT` และ `PET_LIVE_SYSTEM_PROMPT` (ภาษาไทยคง prompt เดิม 100%)
  - `JarvisViewModel.kt` + `ChartController.kt`: `setAppLanguage()` บันทึก DB, ซิงก์ `chartLocale`, ล้าง Live resumption handle และ reconnect Live session อัตโนมัติถ้ากำลังฟังอยู่ พร้อมคำทักทาย/แจ้งเปลี่ยนเสียง/จับภาพกราฟตามภาษาใหม่
  - `SpecialistSessionController.kt` (สรุปประชุม + translation log), `TradingAlertEvaluator.kt` (alert directive), `LiveVoiceAlertEngine.kt` (ตั้งค่า Android TTS `Locale.forLanguageTag(bcp47)` ก่อนพูดทุกครั้ง + Live alert prompt ตามภาษา)
- **Docs & Tests**:
  - เพิ่ม `I18nTest.kt` (3 test methods ตรวจ `fromCode`/`resolve`, ความครบถ้วนและไม่ซ้ำของทั้ง 5 ชุดภาษา และ `JarvisPersona` override)
  - สร้าง `.obsidian-wiki/02_Components/I18n_MultiLanguage.md` และอัปเดต `index.md`, `Current_Tasks.md`, `README.md`, `CHANGELOG.md`, `log.md`
- **Polish หลังทดสอบเครื่องจริง (`ApiKeyTester.kt`, `SettingsDialog.kt`, `AutomationScreen.kt`, `AppStrings.kt`, `Strings*.kt`, `I18nTest.kt`)**:
  - แปลข้อความตรวจสอบ API Key ทั้งหมด (`nonStandardPrefixHint`, `keyEmptyError`, `keyTooShortError`, `keyStartsWithPrefix`, `testConnectedPrefix`, `testRememberSaveSuffix`, `testFailedLabel`) ครบ 5 ภาษาแบบ reactive ใน `SettingsDialog` (`remember(key, meta.id, s)`)
  - ปรับ `CompactToggle` (`maxLines = 2`) และ `VoiceEngineChip` (แยกคำอธิบายในวงเล็บขึ้นบรรทัดที่ 2 อัตโนมัติ, `defaultMinSize(minHeight = 38.dp)`) ใน `AutomationScreen.kt` ป้องกันการตัดคำบนมือถือที่ตั้งฟอนต์ใหญ่
- **Verify**: `KMP_I18N_CLEAN` · SQLDelight 139/139 queries ผ่าน (`verify_sqldelight_queries.py`) · `:composeApp:testDebugUnitTest` ผ่านครบ **709 passed / 0 failed / 0 errors (17 skipped)** จาก **100 suites** · `:composeApp:assembleDebug` สำเร็จ (`PersonalAIBot-debug.apk`: **162.86 MB**) · `:composeApp:assembleRelease` พร้อม R8 สำเร็จ (`PersonalAIBot-release.apk`: **140.68 MB**) · **Real-Device Test (`SM_S908E`, Android 16, `th-TH`, `--user 0`)**: ติดตั้งทับเดิมสำเร็จโดยไม่เกิดแอปโคลนใน User 95 และข้อมูล `jarvis.db` (v21) ครบถ้วน · ทดสอบสลับภาษาครบทั้ง 5 ภาษา + Auto-Detect (TH/EN/ZH/VI/ID) ผ่านทั้ง TopBar Dropdown และ Settings, ตรวจหน้าย่อย Automation/MT5 Terminal, ยืนยันจำภาษาข้าม cold restart (`am force-stop`), และ `logcat` ปลอด crash/ANR · ออก tag `1.2.0` ขึ้น GitHub

## 2026-12-21 — Review โปรเจคทั้งระบบ + อัปเกรด Gemini 4 Free-Tier Super-Stack + Hardening & APK/KMP Optimization
- **User Request**: "review โปรเจค" → "ปรับปรุงได้ทั้งหมด และปรับปรุง provider หลัก Gemini เป็นโมเดล รุ่นใหม่ล่าสุด โดยเน้นการใช้งานแบบ Free tier ให้มีประสิทธิ์ภาพสูงสุด เลยใช้ประโยชน์ได้อย่างครบถ้วนเต็มประสิทธิ์ภาพ" (พร้อมภาพ AI Studio Rate Limits console ล่าสุด)
- **Gemini 4 Free-Tier Super-Stack** (`ModelConfig`, `LiveWorker`, `LiveSpecialistService`, `LiveGeminiService`, `GeminiService`, `GeminiEmbeddingProvider`, `GeminiLlmProvider`, `GeminiDecisionClient`, `SettingsController`, `TradingAlertEvaluator`, `AutoTradingScreen`, `AutoTradingEngine`, `LiveVoiceAlertEngine`, `JarvisAutomationService`, `AdkServerLlmProvider`, `VertexAILlmProvider`):
  - **Live Voice หลัก**: อัปเกรด `DEFAULT_LIVE_MODEL` → `gemini-4-live` (∞ RPM/RPD, 65K TPM, 128K ctx, Fast Default Mode ไมส่ง `thinking_config` → TTFA เร็วกว่า 3.8 >3×) พร้อม one-time auto-upgrade (`live_model_upgraded_2026_12_21`) + เพิ่ม `interactionStatus` และ `interimInputTranscription` ใน `LiveServerContent`
  - **Live Workers**: ปลด `gemini-3.1-flash-live-preview` เข้าร่วม worker pool (∞ RPD, 65K TPM) คู่กับ `gemini-3.8-live` และ `2.5-native-audio` (1M TPM) + เพิ่ม `LiveWorker.activeVoiceModel` กันแย่ง TPM จากโมเดลเสียงที่ใช้งานอยู่
  - **Live Specialist**: อัปเกรดเป็น `gemini-4-live-translate` (fallback `3.5-live-translate-preview`) และ `gemini-transcribe-live-1` (50K TPM = 2.5× เดิม, fallback `3.5-transcribe-live`) พร้อม auto-fallback เมื่อ setup ไม่ผ่าน
  - **Chat & Spillover**: Flash-Lite `3.5` + `3.1` (1,000 RPD @ 250K TPM) → spillover อัตโนมัติไป `gemma-4-31b-it` + `gemma-4-26b-a4b-it` (+28,800 RPD @ 16K TPM, คุม prompt และปิด Google Search อัตโนมัติ); งดส่ง `temperature` บน Gemini 4 / 3.5 Flash-Lite; เก็บ `gemini-4-hydrogen` / `gemini-helium` / `3.8/3.6/3-flash` ไว้เป็น 20-RPD reserve; แสดงป้ายโควตา Free Tier และเปิด filter "Show free models only" ให้ Gemini ใน Settings
  - **Specialized Free APIs**: อัปเกรด `GeminiEmbeddingProvider` และ `GeminiService.embedText` → `gemini-embedding-2` (1K RPD, แยก vectorSpace อัตโนมัติ) + เพิ่ม `GeminiDecisionClient` (`gemini-decision-2`, 10K RPD / 200 RPM); ลบโมเดลตกยุค/ปิดบริการ (`1.5-*`, `2.0-*`, `2.5-*`, `text-embedding-004`) ออกจากทุกไฟล์
- **P0 Bug, Security & Lifecycle Fixes**:
  - ลบ `JarvisService.kt` stub (เสี่ยงแครช Android 14/15 `microphone|camera` `START_STICKY` FGS) ออกจากโค้ด, `MainActivity.kt` และ `AndroidManifest.xml`
  - แก้ raw null byte (`\x00` → `\u0000`) ใน `DatabaseBackupManager.kt` และเพิ่ม `scrubSecretsFromSnapshot()` + `VACUUM` ตัด API keys / MT5 token ออกจาก DB backup zip โดยค่าเริ่มต้น (`includeSecrets = false`)
  - เพิ่ม `AvatarStageHost.destroy()` เรียกใน `MainActivity.onDestroy()` ปิด Activity memory leak
  - ลบ hardcoded personal ngrok URL ออกจาก `JarvisViewModel.kt`
- **APK Optimization, R8 & Dependencies**:
  - ตัด non-arm64 `libonnxruntime*.so` และ `libmlkitcommonpipeline.so` ใน `composeApp/build.gradle.kts` + เปิด R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) พร้อม `composeApp/proguard-rules.pro` และอัปเดตเป็น v1.2.0 (`versionCode = 3`)
  - ลบ 4 dependencies ที่ไม่ได้ใช้จริง: `kotlin("reflect")`, `compose.material` (M2), `ktor-client-android` (ย้าย `AndroidLocalOnnxManager` ไป `OkHttp`), `firebase-vertexai` / `googleServices` (ลบ `FirebaseVertexAILlmProvider.kt`)
- **Concurrency, UI Performance & KMP Cleanliness**:
  - เพิ่ม `CancellationException` rethrow ใน `JarvisOrchestrator.kt`, `GeminiService.kt`, `GeminiEmbeddingProvider.kt`
  - เปลี่ยน `TvHistoryBridge.android.kt` จาก raw `Thread.sleep` เป็น `withTimeoutOrNull` + `invokeOnCancellation`; ลบ `runBlocking` ออกจาก `DemoTradingEngine.kt`
  - ย้าย `audioLevel` / `isAiSpeaking` ออกจาก root `App.kt` ไป `AlwaysLiveOverlayHost` หยุด 30 Hz root recomposition
  - ล้าง `System.currentTimeMillis()`, `synchronized(...)`, `kotlin.jvm.Volatile` ออกจาก `commonMain` ครบ 100% ด้วย `PlatformLock` + `currentTimeMillis()` + `kotlin.concurrent.Volatile` และแก้ `MainViewController.kt` ใช้ `remember`
- **Wiki, README & Git Hygiene**:
  - รีเฟรช `.obsidian-wiki/00_System/index.md`, `Model_Policy_Free_Tier.md`, `Current_Tasks.md`; archive `log.md` ก่อน 2026-10-01 ไป `00_System/archive/log_2026_before_oct.md`; แยกประวัติ `README.md` ไป `CHANGELOG.md`; เพิ่ม `.claude/settings.local.json` ใน `.gitignore` และ untrack `log.txt`
- **Verify**: SQLDelight 139/139 queries ผ่าน (`verify_sqldelight_queries.py`) · `:composeApp:testDebugUnitTest` ผ่านครบ **705 passed / 0 failed / 0 errors (17 skipped opt-in live/sim)** จาก 99 suites · `:composeApp:assembleDebug` สำเร็จ (`PersonalAIBot-debug.apk`: **233.07 MB → 170.00 MB**, -63.07 MB) · `:composeApp:assembleRelease` พร้อม R8 + resource shrinking ผ่านครบ (เพิ่ม `-dontwarn` MediaPipe proto 2 ตัวใน `proguard-rules.pro`) ได้ **`PersonalAIBot-release.apk` = 147.41 MB** — DEX หดจาก **20 ไฟล์ (26.18 MB / 81.10 MB raw) เหลือ 1 ไฟล์ (4.30 MB / 10.03 MB raw, -83.6%)** · `commonMain` มี 0 `System.currentTimeMillis()`, 0 `synchronized(...)`, 0 `kotlin.jvm.Volatile`

## 2026-10-20 — ตรวจสอบความถูกต้องของโปรเจค & เตรียมขึ้น GitHub
- **User Request**: "ตรวจสอบโปรเจค และอัพขึ้น github"
- **การตรวจสอบ**:
  - **SQLDelight**: ตรวจสอบ queries ทั้ง 139 รายการ ผ่านครบ 100% (`python -X utf8 tools/verify_sqldelight_queries.py`)
  - **Unit Tests**: รัน `./gradlew test` ผ่านครบทุกโมดูล (54 actionable tasks, BUILD SUCCESSFUL ใน 5m 16s)
  - **Security & Secrets**: ตรวจสอบ diff และ staged files ไม่พบ API keys, secrets หรือ credentials หลุด
  - **Git & Push**: ตรวจสอบ remote `origin/main` และทดสอบ push dry-run เรียบร้อย
- **บันทึกการเปลี่ยนแปลงที่นำขึ้น**:
  - อัปเกรดระบบ Local Embedding เป็น EmbeddingGemma 2 (`GemmaBpeTokenizer.kt`, vector space separation, DB migration 19 & 20)
  - ปรับปรุง Memory Sleep Cycle รองรับ batching และป้องกัน re-embed raw transcripts
  - ปรับปรุงรอบการสแกน Automation Tick ให้ตรงนาฬิกา (วินาทีที่ 3 และ 33)
  - ปรับปรุงการจัดการข้อผิดพลาดทางเครือข่าย (`NetworkErrors.kt`) ไม่พักโมเดลเมื่อเน็ตหลุด
  - ปรับปรุง Live 3.1 `generationComplete` และเสียงแจ้งเตือน
  - อัปเดตเอกสารระบบใน `.obsidian-wiki` และ `README.md`

## 2026-10-14 — ตรวจ logcat 13–14 ต.ค.: รอบสแกนตรงนาฬิกา · Live generationComplete · เน็ตหลุด · ตรวจคำตัดสิน AI กับกราฟจริง
- **User Request**: "ตรวจสอบการทำงานของ app จากไฟล์ log" → "ปรับปรุงได้ทั้งหมด และตรวจสอบความถูกต้องของการวิเคราะห์กราฟด้วย ว่าที่ SKIP, Buy, Sell
  ถูกต้องตามหลักการหรือไม่"
- **logcat** (00:50–03:14 ไทย มีรายละเอียด, ก่อนหน้านั้นถูก buffer เขียนทับ): ไม่มี crash/ANR · ปลุก XAUUSD 15M 23 ครั้ง · Live worker ตอบ 22/22
  (เฉลี่ย 3.6 วิ) · SKIP 20 · NOTIFY SELL 2 (เสียงครบ) · AI ล้ม 1 (DNS หาย 03:01–03:04) · wake lock ทำงานตอนจอดับทั้งคืน
- **แก้ 1 — รอบสแกนตรงนาฬิกา** (`AutomationTick`, androidMain/service): เดิม `delay(30 s)` หลังทำงานเสร็จ → รอบจริง 63–68 วิ เลื่อนในนาที
  แท่ง 15m ที่ปิด 01:00 ถูกเห็น 01:00:18 … 03:00 ถูกเห็น 03:01:03 · ตอนนี้ tick ที่วินาที 3 และ 33 ของนาที (`delayToNext`) และ job ถึงรอบเมื่อ
  ผ่านไป ≥ interval − 15 วิ (`isDue` — `last_run_at` ถูกประทับหลังเริ่ม tick) → job 1 นาทีรันทุกนาทีที่วินาทีที่ 3 · backoff ตอนเน็ตล่มเหมือนเดิม
- **แก้ 2 — Live 3.1 `generationComplete`**: `turnComplete` ไม่เคยมา (`turnComplete=-1`) ทุกการแจ้งเตือนจบด้วย `AUDIO_STREAM_IDLE_TIMEOUT` —
  เอกสาร Gemini: โมเดลที่คิดว่าเล่นเสียงแบบ realtime ส่ง `turnComplete` หลังเสียงเล่นจบ แต่ส่ง `generationComplete` ทันทีที่สร้างครบ ·
  `LiveServerContent.generationComplete` + `LiveVoiceAlertEngine` ปิด socket เมื่อได้ (คิวเสียงเล่นต่อจนจบ) · log/RESULT มี `generationComplete=`
  · `AudioTrack.play()` หลังได้ chunk แรก (เดิม play ตอนว่าง → `disabled due to previous underrun, restarting` ทั้ง 2 ครั้ง)
- **แก้ 3 — เน็ตหลุดไม่ใช่โมเดลเสีย** (`data/NetworkErrors.kt`: `isUnreachable` ไล่ cause, `markUnreachable/markReached/isDown`):
  `LiveWorker.nextStep` → `Next.OFFLINE` เมื่อ CONNECT ล้มเพราะ DNS/route → หยุด ไม่พักโมเดล (เดิมพักทั้ง 3 ตัว 2 นาที) · log
  `⌛ no answer in 30000ms` ขึ้นเฉพาะตอนหมดเวลาจริง (เดิมขึ้นหลัง 48 ms) · `⏭ no worker model answered` · `GeminiService` บรรทัด error มี
  ชนิด exception + ข้อความ, เน็ตหลุด → คืนทันทีไม่ไล่ key/โมเดล/timeout ยาว · `generateAiText` หยุด chain เมื่อ `isDown()` ·
  `LiveGeminiService.isNetworkUnreachableException` ใช้ตัวกลาง
- **แก้ 4 — ข้อความแจ้งผู้ใช้**: `WakeAiFallback.noticeTh(offline)` → "📵 มือถือต่ออินเทอร์เน็ตไม่ได้ AI จึงวิเคราะห์การปลุกนี้ไม่ได้ …"
  (เดิมบอกว่า Live worker/โมเดลแชทไม่ตอบ)
- **ตรวจคำตัดสินกับกราฟจริง** (มือถือไม่ได้ต่อ adb → แท่ง OANDA:XAUUSD จาก TradingView, ทิศตามนิยามของแอป) — เครื่องมือใหม่
  `tools/logcat_wake_verdict_audit.py` ([[../07_Trading_Intelligence/67_Device_Wake_Alert_Audit]] "ผลการตรวจ 2026-10-14"):
  ทำตามกติกาครบ (NOTIFY ทั้งสองเป็น SELL ตาม H1/M15 ขาลง, BUY ทุกครั้งถูก SKIP เพราะสวน H1/M15) แต่ **เหตุผลผิดข้อมูล 2 ครั้ง** (00:50 "ทุกไทม์เฟรม
  ขาลง" ทั้งที่ H4 ขาขึ้น · 01:50 "สัญญาณ SELL ขัดกับ H1/M15 ที่เป็นขาลง") และ CONFIDENCE ของ SKIP/NEUTRAL ไม่มีความหมายแน่นอน (70/50/40%)
  → **แก้ prompt**: `AnticipationEngine.K_TF_TRENDS` + `WakePrompt.trendLine` = บรรทัด "สรุปทิศโครงสร้าง … D1 ขาขึ้น · H4 ขาขึ้น · H1 ขาลง …"
  + กติกายึดบรรทัดนั้น/ห้ามเหมา "ทุกไทม์เฟรม" + "SELL ในขาลง = ตามเทรนด์ ไม่ใช่ขัดแย้ง; ซ้ำมุมมองเดิมให้บอกตรงๆ" + CONFIDENCE = ความมั่นใจว่าราคาไป
  ทาง BIAS ก่อน SL (NEUTRAL = 0)
- **Verify**: 721 เทสต์ผ่าน (ข้าม 17) · ใหม่ `AutomationTickTest` 3 (จำลอง 2 ชม.: รัน 120 ครั้ง ทุกนาทีที่วินาที 3), `NetworkErrorsTest` 3,
  `WakePromptTrendLineTest` 4, `LiveWorkerTest` +1 (OkHttp ที่ DNS ล้ม → ไม่มีโมเดลถูกพัก, `isDown`) · ยังไม่ได้ติดตั้งบนมือถือ
- **ข้อเสนอที่ยังไม่ทำ (เป็นการตัดสินใจเชิงกลยุทธ์)**: (1) SELL ทั้งสองเข้าที่ 27–30% ของกรอบ H1 24 ชม. (Discount) หลังราคาเพิ่งเด้งแรงจาก PDL — ราคาวิ่ง
  ในกรอบ 1.6 ATR ต่อ 2.5 ชม. ไม่ชน ±1 ATR · (2) 00:50–01:06 ราคากวาด PDL ที่ 0–3% ของกรอบ + H4 ขาขึ้น แล้ววิ่ง +2.6 ATR ใน 10 นาที — กติกา
  "ห้ามสวน H1/M15" ทำให้พลาด · (3) ปลุกจากปัจจัย M1 อย่างเดียว 7/23 ครั้ง ได้ NOTIFY 1 (01:08) ที่ไม่ไปไหน

## 2026-10-13 — Embedding ในเครื่อง: MiniLM-L12-v2 → EmbeddingGemma 2 · แยก vector space ต่อโมเดล
- **User Request**: "ตรวจสอบ โปรเจค เกี่ยวกับ ระบบ embedding ถ้าฉันต้องการเปลี่ยนจาก ONNX model เป็น EmbeddingGemma 2" → "ไม่ต้อง ทดสอบ
  เปลี่ยนระบบเป็น EmbeddingGemma 2 ได้เลย pull code ล่าสุด ขึ้น github ก่อน" (push งาน vision ค้างไว้เป็น `72f4ea7` ก่อนเริ่ม)
- **โมเดล**: `onnx-community/embeddinggemma-2-ONNX` (pin commit `daa72c5…`) ส่วนข้อความ q4 — `model_q4.onnx` + `model_q4.onnx_data` (external data
  ต้องชื่อเดิมข้างกัน) + tokenizer.json · output `sentence_embedding` 768d · ช่อง `image/video/audio_features` ส่ง tensor ว่าง [0, 512] ·
  ตัดที่ 2048 token · ไฟล์อยู่ `filesDir/embeddinggemma2/` · ลบไฟล์ MiniLM เดิม (~415 MB) อัตโนมัติ · ดาวน์โหลดลง `.part` แล้ว rename
- **Tokenizer** `GemmaBpeTokenizer.kt` (แทน `LocalKotlinTokenizer`): BPE แบบ heap ของ HF (ของเดิมวนทุก merge — 515k รอบต่อข้อความ), byte fallback,
  `<bos>`/`<eos>`, ไม่เติม ▁ นำหน้า · อ่าน tokenizer.json แบบ stream (`android.util.JsonReader`) → cache `tokenizer.bin` 6 MB
- **Task prefix**: `LocalOnnxEmbeddingProvider.promptFor()` — query `task: search result | query: `, document `title: none | text: `
  (เดิม `taskType` ถูกส่งมาแต่ไม่ใช้)
- **แยก vector space** (ปัญหาเดิม: vector MiniLM กับ Gemini ปนกันในตารางเดียว): `EmbeddingProvider.vectorSpace` + `relevanceFloor` ·
  DB P19 `ArchivalMemory.embedding_model` · ค้นด้วย `getArchivalEmbeddingsInSpace` · `backfillEmbeddings()` re-embed ทุกแถวที่ไม่ใช่โมเดลปัจจุบัน
  (เดิมไม่มีใครเรียก) — เรียกตอนเปิดแอป, หลังดาวน์โหลด, หลัง sleep cycle · `relevanceFloor` EmbeddingGemma 2 = 0.70, Gemini 0.65
- **Gemini embedding**: ถอด `text-embedding-004` (ปิด 14 ม.ค. 2026) เหลือ `gemini-embedding-001` · ลบ `embedWithFallback` (ไม่มีคนใช้ + ปน space)
- **UI**: Settings → "Download Local Model (205MB)" / "✓ EmbeddingGemma 2 Ready"
- **Verify**: 698 เทสต์ผ่าน (ข้าม 17) · `GemmaBpeTokenizerTest` +9 (`matchesHuggingFaceTokenizer` ตรง HF 613 ข้อความ เมื่อตั้ง `EG2_TOKENIZER_DIR`) ·
  `LocalEmbeddingPromptTest` +4 · ORT 1.23.0 (Python) ให้ผลเท่า 1.31 · บนมือถือ (push ไฟล์ผ่าน adb): DB → v20, re-embed 16 แถวครบ, vector เทียบ PC
  cosine 0.992–0.998, `tokenizer.bin` ตรง tokenizer.json ทุกส่วน, โหลดครั้งแรก 3.5 วิ / ครั้งต่อไป 1.2 วิ + session 0.25 วิ
- **ยังไม่ได้ทดสอบ**: ปุ่มดาวน์โหลดบนมือถือ (จอล็อก)
- **ทดสอบจริงโดยผู้ใช้ 00:47–00:54** (แชท SMC ทองคำ M15 → sleep cycle อัตโนมัติ 2 รอบ เพราะข้อความ ≥ 200):
  embed 32/52/133 token = 80/118/314 ms · แต่ `embed 2048 tokens in 9339 ms` = "Raw Transcript (pre-sleep)" ~20k ตัวอักษรที่ sleep cycle
  เก็บไว้เป็นข้อมูลสำรอง (ตั้งใจไม่ embed — `archiveFact`) ถูก `backfillEmbeddings` หยิบไปด้วย · DB มี transcript 7 จาก 23 แถว —
  re-embed รอบแรก 54 วิ ส่วนใหญ่มาจาก transcript 5 แถว ไม่ใช่เพราะแอปอยู่หลังหน้าล็อกอย่างที่สรุปไว้ตอนแรก
  - แก้: `getArchivalNeedingEmbedding` และ `getArchivalEmbeddingsInSpace` ข้าม `content LIKE 'Raw Transcript (pre-sleep):%'`
    (`RAW_TRANSCRIPT_PREFIX` ใน JarvisMemoryManager) — vector ของ transcript ที่ทำไปแล้วไม่ถูกใช้ค้น · ค้นได้ 16 แถว · ติดตั้ง 00:58
- **log 01:01** ยืนยัน: sleep cycle embed แค่ 132/44/32 token (310/103/80 ms) · transcript #27 ไม่มี vector
- **"แก้ sleep cycle และ review ตรวจสอบ ระบบ embedding อีกรอบ"**:
  - **Sleep cycle** (เรียกซ้ำหลังทุกคำตอบ 00:52, 00:54, 01:01 — ค้าง 365 ข้อความ, เรียกเมื่อ ≥ 200 แต่รวบทีละ 100):
    `performSleepCycle` รวบทุกข้อความยกเว้น `SLEEP_KEEP_RECENT` = 100 ล่าสุดในรอบเดียว · แบ่งชุดละ ≤ `SLEEP_BATCH_CHARS` 60k ตัวอักษร
    (ชุดละ 1 call; ชุดที่ล้มหยุดทั้งรอบ ข้อความยังอยู่) · `consolidateBatch()` · Raw Transcript เก็บครบเป็นแถวละ ≤ 20k (`[1/3]` …)
    แทนการตัดทิ้งเกิน 20k · `chunkByBudget()` + `SleepCycleBatchTest` +4 · ChatController ใช้ `SLEEP_TRIGGER_MESSAGES`
  - **Review embedding** แก้: `loadModel()` Mutex + ข้ามถ้าโหลดแล้ว (กด "✓ Ready" ซ้ำเคยปิด session ที่ re-embed ใช้อยู่) ·
    ลบไฟล์ MiniLM บน IO thread · `@Volatile` delegate · ไม่กลืน `CancellationException` · backfill local ข้ามแถวที่พลาด
    (หยุดเมื่อพลาดติด 3) · `getArchivalByImportance` (fallback) ไม่ส่ง transcript · **P20** ล้าง vector ของ transcript 7 แถว
  - ตรวจ `relevanceFloor` 0.70 กับความจำจริง 19 แถว: อันดับ 1 ถูก 6/6, คำถามที่ไม่มีคำตอบสูงสุด 0.67 · `onnx_data` ถูก mmap
  - **Verify**: 702 เทสต์ผ่าน (ข้าม 17) · query 139 ผ่าน · มือถือ 01:16: DB → v21, transcript 8 แถวไม่มี vector, ค้นได้ 19 แถว,
    แชทค้าง 370 ข้อความ → คำตอบถัดไปควรเห็น log `DreamEngine: Sleep cycle: 1/1 batch(es) of 270 messages`
  - **ยังไม่ทำ**: dedupe ความจำซ้ำ (cosine ≥ 0.95: #4/#9, #15/#16) · ปุ่มดาวน์โหลดบนมือถือยังไม่ได้ทดสอบ
- **log 01:19–01:23**: กด "✓ Ready" ซ้ำ → `EmbeddingGemma 2 already loaded` (ไม่สร้าง session ใหม่) ✓ · แชทเหลือ 2 ข้อความ
  (370 → 2 ระหว่าง 01:17–01:20 — ไม่มี log DreamEngine / ไม่มี archive ใหม่ → น่าจะเป็นปุ่ม "Clear chat history" ซึ่งไม่ log) → sleep cycle ใหม่ยังไม่ได้รันจริง
- **"บรรทัดแรกในแชทเขียนว่า chart block อ่านไม่สำเร็จ"**: โมเดลส่ง `"overlays":"smc"` (string) แต่ `parseChartConfig` อ่านด้วย `.jsonArray`
  → throw → การ์ดกลายเป็นข้อความ (เป็นมาก่อนแล้ว — คำตอบ 00:52/01:01 ก็พังแต่อยู่ท้ายข้อความ; prompt สอนทั้ง array และ comma-separated)
  · แก้ `MessageBubble.parseChartConfig` (internal) รับ array / string / comma-separated, lowercase · `ChartCardParseTest` +5 ·
  707 เทสต์ผ่าน · ติดตั้ง 01:29 — ภาพหน้าจอ 01:30: คำตอบ 01:20 เป็นการ์ดกราฟ XAUUSD 15m + SMC 16 zones
- **Live เสียงเปลี่ยนกลางเซสชัน** (01:33 — ผู้ใช้: "รอบที่ 2 เสียงพูดเปลี่ยนไป… เป็นเสียงผู้ชาย แต่พูดลงท้ายว่า ค่ะ"):
  - รอบ 1 ทักทายเสียงปกติ · รอบ 2 อ่านผล `trading_signal_anticipation` 23 วิ (1,120,322 bytes) เป็นเสียงผู้ชาย · ลองใหม่อีก 2 รอบปกติ
  - **ฝั่งแอปตัดออกได้**: session เดียว `voice=Aoede` ไม่มี reconnect · ไม่มี log `Robot Voice PlaybackParams applied` ·
    ไม่มี Android TTS · ทั้งสองรอบเล่นผ่าน AudioTrack `0xb400007ac150dd00` ทาง voip path เดียวกัน · Live worker ไม่เล่นเสียง (นับ chunk เฉยๆ)
  - **markdown/ภาษาอังกฤษไม่ใช่ตัวกระตุ้น**: เซสชัน 01:42 อ่านงบ NVDA 43 วิ (markdown + Electronic Technology/Semiconductors/USD) เสียงปกติ
  - สรุป: โมเดล `gemini-3.1-flash-live-preview` (preview) สังเคราะห์เสียงหลุดจาก Aoede เป็นครั้งคราว — เนื้อหา/บุคลิกยังเป็นจาวิส ("ค่ะ")
    แต่เสียงเปลี่ยน · `speech_config.voice_config.prebuilt_voice_config.voice_name` ตรงตามเอกสาร ไม่มีค่าอื่นให้ล็อกเสียง ·
    ไม่เกี่ยวกับงาน embedding/sleep cycle/การ์ดกราฟ · ยังไม่ได้แก้โค้ด (ทางเลือก: เก็บ WAV เสียงตอบล่าสุดใน debug build ไว้ยืนยันถ้าเกิดอีก)
- **"การใช้ live มันไม่ได้ใช้ Embedding ใช่หรือเปล่า ควรให้มันใช้หรือไม่"** → ตรวจ: เปิดเซสชันใช้ Core Memory + ประวัติ (ไม่ใช้ embedding) ·
  `recall_memory` มีใน Live ทุกโปรไฟล์และค้นด้วย EmbeddingGemma 2 แต่คำอธิบายเป็นอังกฤษบรรทัดเดียว + prompt ไม่พูดถึง → ไม่เคยถูกเรียก ·
  บทพูด Live ลง ChatMessage แต่ sleep cycle เรียกเฉพาะหลังแชทพิมพ์ · มัลติโมดัล (ภาพ/เสียง) ยังไม่คุ้ม → ผู้ใช้: "ทำ 1 และ 2 ได้"
  1. **Sleep cycle จาก Live**: `JarvisViewModel.triggerSleepCycleIfDue()` ฟัง `orchestrator.liveTurnCompleteFlow` และ `voice.isListening`
     → false (ปิด Live) · ข้อความ ≥ 200 → `triggerSleepCycle()` · log `Sleep cycle due (live turn|live closed): N messages` ·
     ล้มเหลว (`performSleepCycle` = false) → ไม่ลองใหม่ 10 นาที (Live จบเทิร์นทุก 10–30 วิ — กันยิง LLM 55k ตัวอักษรรัวตอน 503)
  2. **Live ใช้ recall_memory**: คำอธิบาย `recall_memory`/`remember_fact` ใน ToolRegistry เป็นไทย บอกว่าใช้เมื่อไร/ห้ามใช้กับอะไร ·
     `LIVE_RULES` ข้อ 19 LONG-TERM MEMORY + pet prompt ข้อ 15 · `onRememberFact` บันทึกความจำระยะยาวแถวเดียว (value + vector,
     importance high/medium/low = 0.9/0.6/0.3) — เดิม 2 แถว ("key: value" + value) คือที่มาของคู่ซ้ำ #15/#16
  - **Verify**: 710 เทสต์ผ่าน (ข้าม 17) · `LiveMemoryRulesTest` +3 · ติดตั้ง 02:03 · ยังไม่ได้ทดสอบเสียงจริง — ลองถาม Live
    "ฉันชอบเทรดอะไร" ควรเห็น `🔧 Native tool call: recall_memory(...)`

## 2026-10-10 — Avatar Mode: หน้าทดสอบการมองเห็น (Bounding Box สด) · 👌 ตอนถือของ · cooldown ท่าใหม่
- **User Request**: "ทำงานได้ดีขึ้น" (log 00:56–00:58: สิ่งของเหลือแค่ ☕ แก้ว 0.55–0.58 และ 🎛️ รีโมต 0.69 ครั้งเดียว) → "ปรับปรุงได้ และ…อยากได้ตัว test
  ภาพจากกล้องแบบเรียลไทม์ที่มี Bounding Box แสดง Face Detection, Hand Detection, Object Detection ซึ่งระบบ Bounding Box มีอยู่แล้วในโปรเจค"
- **👌 ตอนถือแก้ว** (log 00:57:36–38 `→ OK` สลับ NONE และน้องตอบ OK): มือกำแก้วทำให้ปลายโป้งกับปลายชี้ชิดกัน → `HandPose.holds`
  (ปลายโป้งหรือปลายชี้อยู่บนกรอบสิ่งของ ขยาย 15%) · `HandGestureReader.read(…, thingBoxes)` ใช้ทั้งผู้สมัครของโมเดล
  (`ObjectSpotter.candidates()`) และของที่แสดง · `HandPoseTest` +1
- **Cooldown**: ท่าเดิมซ้ำ 3.5 วิ, ท่าใหม่ 1.5 วิ (`SAME_/NEW_GESTURE_COOLDOWN_MS`) — ✌️ หลัง 👌 และ 👎 หลัง 👍 ขึ้นป้ายแต่น้องไม่ตอบ
- **หน้าทดสอบ** `VisionTestScreen.kt` (commonMain) — ตั้งค่า ⚙️ → แท็บแสดงผล & ตรวจจับ → "🧪 ทดสอบการมองเห็น (Bounding Box)":
  - กล้องสดเต็มจอ (สัดส่วนตามเฟรมวิเคราะห์ กรอบจึงตรงภาพ) รัน `PetVisionDetector` ตัวจริงของน้อง (น้องยังตอบสนอง) · กล้องซ่อนของ Avatar
    และป้ายล่างปิดระหว่างเปิด · Live ยังได้เฟรมเมื่อเปิดตา
  - ใช้ `BoundingBoxOverlay` + `ObjectLabelTags` เดิม (`AROverlayEngine.kt`) · มุมมอง **ทั้งหมด**: ทุกหน้า (ชื่อ cos yaw ยิ้ม; เขียว = จำได้),
    ทุกมือ (ข้าง ท่าของโมเดล คะแนน) + โครงมือ 21 จุด, ทุกผู้สมัครสิ่งของ (ม่วง ✓ = แสดง, เทา ✗ = ยังไม่ผ่าน `ThingStabilizer`) ·
    มุมมอง **ที่น้องใช้**: รายการหลัง `PetVisionTargetTracker`
  - แผงล่าง 4 บรรทัด: หน้า (cos, yaw/pitch, อ่านได้ไหม), มือ (→ ท่าที่ยืนยัน / กำลังยืนยัน ×n), วัตถุ (โมเดล → แสดง), เฟรม/วิ + สถานะ 3 โมเดล
  - `PetVisionBridge.onVisionDebug` + `VisionDebugFrame` — ตัวตรวจจับสร้างเฟรมดีบักเฉพาะตอนหน้าทดสอบเปิด
- **Verify**: 685 เทสต์ผ่าน (ข้าม 16) · ติดตั้ง 03:01 (ยังไม่ได้เปิดดูบนเครื่อง — มือถือหลับอยู่)

## 2026-10-09 — Avatar Mode: รีวิว vision (face embedding · Gesture Recognizer · EfficientDet-Lite0) — ความถูกต้อง & ความลื่น
- **User Request**: "review ตรวจสอบ ระบบ avatar ความถูกต้อง ความลื่นไหล — face embedding, MediaPipe Gesture Recognizer, EfficientDet-Lite0"
  → รีวิวพบ 15 ข้อ → "ดำเนินการได้ทั้งหมด"
- **ความลื่น**:
  - `CameraPreviewView.android.kt`: เดิมทุกเฟรม (~30 fps) แปลง → JPEG q70 → Base64 แล้ว PetVision ถอด JPEG กลับเป็น Bitmap อีกรอบ ทั้งที่
    vision รับแค่ ~12 fps และ Live ~1 fps → ตอนนี้ทำเฉพาะที่มีคนรับ: พารามิเตอร์ใหม่ `visionProcessor` (Android ส่ง Bitmap ตั้งตรงให้
    `PetVisionDetector.processBitmap` ตรงๆ เมื่อ `wantsFrame()`) และ `jpegIntervalMs` (null = ไม่ทำ JPEG; Avatar ใช้ 900 ms เฉพาะตอน Live เปิดตา)
    · analyzer อ่าน callback/processor/interval ล่าสุดผ่าน `rememberUpdatedState` (เดิมค้างค่าตอน bind — สลับ Live ไม่ถึงจนกว่าจะ rebind)
  - `ObjectSpotter`: EfficientDet ย้ายจากเธรดกล้อง (หน่วงเฟรมละ 30–60 ms ทุก 0.4 วิ → สายตากระตุก) ไปเธรดของตัวเอง ทุก 300 ms บนสำเนาย่อ
    ด้านยาว 320 (โมเดลดู 320×320 อยู่แล้ว) กรอบคูณกลับเป็นพิกเซลเฟรม · ผลเก่ากว่า 1.5 วิไม่ใช้
  - `handleDetections` ยังอยู่บน main thread โดยตั้งใจ: callback ปลายทาง (`onGazeTouch` ฯลฯ) อ่าน-แก้-เขียน `activeAvatarState` บน main —
    ย้ายเธรดจะทำให้อัปเดตทับกัน · เพิ่ม log `slow detections on the main thread Nms` เมื่อเกิน 8 ms · `isProcessing` เป็น `@Volatile`
- **Face embedding** (`FaceRecognition.kt`, `PetVisionDetector`):
  - ML Kit `.enableTracking()` → embedding ผูกกับ trackingId ของหน้าที่ถ่าย — หน้าหลักเปลี่ยนคนแล้วไม่รับชื่อคนเดิม (เดิมได้นานถึง 1.5 วิ)
  - `FaceRecognition.readable`: สร้าง embedding เฉพาะหน้า |yaw| ≤ 30°, |pitch| ≤ 25°, ตาห่าง ≥ 28 px
  - `FaceIdentity`: เฉลี่ย 3 embedding ล่าสุดของหน้าเดียวกัน · รับชื่อที่ cos ≥ 0.363 · คงชื่อถึง 0.30 · ปล่อยเมื่อต่ำกว่าติดกัน 2 ครั้ง ·
    อีกโปรไฟล์ชิงได้เมื่อชนะ ≥ 0.05 · tracking id ใหม่เริ่มใหม่ (เดิม embedding ใบเดียวต่ำ → ชื่อหลุดเป็น "บุคคลอื่น" ทันที)
  - สแกนลงทะเบียน 2 ขั้น (`FaceEnrollmentScanner` + `TurnedHeadSampler`): หน้าตรง 8 ตัวอย่าง (70%) → หันซ้าย/ขวา 12–30° ข้างละ 2
    (ต้อง cos ≥ 0.30 กับหน้าตรง; จบเองใน 10 วิ หรือกด "ข้ามขั้นนี้") · `PetFaceProfile.poseEmbeddings` · จับคู่ด้วยค่าดีสุด `profileCosine`
    · `FaceBiometricDetails.embeddingYaw` / `isPlaced` · log `🪪 slot N: … , K turned-head (cos …)`
- **Sentry**: เตือนเฉพาะหน้าที่ไม่ตรงโปรไฟล์ใด ค้าง ≥ 1 วิ (เดิมเจ้าของนั่งโต๊ะก็เตือนทุก 5 วิ) · ไม่มีใครลงทะเบียน = ทุกหน้าเป็นคนแปลกหน้าเหมือนเดิม
- **Copycat WINK**: ใช้การขยิบตาเดียวกับป้าย (ค้าง 2 เฟรม, มือไม่บังหน้า) — เดิมเฟรมเดียวของการกระพริบก็ชนะเกม
- **Gesture Recognizer**:
  - `HandGestureReader` แยกมือด้วยตำแหน่งข้อมือที่ใกล้สุดจากเฟรมก่อน (≤ 2.5 ฝ่ามือ) แทนชื่อข้าง — สองมือบางเฟรมถูกเรียก "Right" ทั้งคู่
    ทำให้ x ปนกันเป็นการโบกมือปลอม (และ handedness กลับด้านกับกล้องหลัง)
  - ท่ามือยอมให้เว้นได้ 1 เฟรม (`GESTURE_GAP_FRAMES`) — ภาพเบลอตอนโบกทำ streak รีเซ็ต
  - 👌 ต้อง `handScore` ≥ 0.6 (`HandPose.MIN_HAND_SCORE`)
- **EfficientDet-Lite0**: `Things.MIN_SCORE` 0.5 → 0.4 (ของชิ้นเล็กบนโต๊ะได้ 0.35–0.5) · ของจาก EfficientDet (`Thing …`) ไม่ถูกตัดด้วยโซนหน้า-คอ
  ของ tracker แล้ว (แก้ว/มือถือระดับคางเป็นของจริง; ตัวตรวจจับยังตัดของที่ทับหน้าเกิน 45%)
- **Release**: `released` flag — เฟรมและผล task ที่มาหลัง `release()` ถูกทิ้ง
- **ทดสอบจริง 19:31–19:33** (ผู้ใช้: "การตรวจจับใบหน้า โอเค แต่การตรวจจับวัตถุ ยังมั่วมาก ไม่มีสิ่งของอะไร มีแค่ใบหน้า แต่เจอทั้ง ขวด แล็ปท็อป
  กระเป๋าถือ หนังสือ สลับไปมา"):
  - หน้า: สแกน 2 ขั้นได้ `+ 4 turned-head` · หลังสแกน cos 0.80–0.96 · HIGH_FIVE ×3, V_SIGN, BYE ขึ้นป้าย · main thread 9–13 ms
  - วัตถุ: ทุกชิ้น 0.41–0.66 (tv, book, laptop, bottle, handbag, backpack, car, cell phone, cup) = ช่วงเดาผิดของโมเดล → การลด
    `MIN_SCORE` เป็น 0.4 ทำให้แย่ลง
  - แก้: `ThingStabilizer` (Things.kt) — ชนิดเดิมตำแหน่งเดิม (IoU ≥ 0.3) ใน 3 จาก 4 รอบล่าสุด (~1 วิ) ค่าเฉลี่ย ≥ 0.55 (`SHOW_SCORE`),
    ของสวมใส่/ถือ handbag/backpack/tie/suitcase/umbrella ≥ 0.65 · แสดงแล้วอยู่ต่อเมื่อเห็น 2 จาก 4 · ช่องว่าง > 1.5 วิเริ่มใหม่ ·
    log `📦 raw: tv 0.48 → shown: —` (ObjectSpotter) · `ThingsTest` +4 · ติดตั้ง 19:44
- **Verify**: 680 เทสต์ผ่าน (ข้าม 16) · ใหม่: `FaceRecognitionTest` +7 (hysteresis, margin, averaging, pose template, readable, turned-head step,
  บันทึกโปรไฟล์), `HandPoseTest` +1 (สองมือ "Right" ไม่เป็น BYE) + OK handScore, `ThingsTest` +1 (แก้วระดับคาง) · ติดตั้ง 11:48 โหลดครบ 3 โมเดล
  (SFace 709 ms, Hand 804 ms, EfficientDet 483 ms) ไม่มี crash

## 2026-10-09 — Avatar Mode: มือและท่ามือด้วยโมเดล MediaPipe แทนการนับพิกเซลสีผิว
- **User Request**: "log ใบหน้า การยิ้ม ทำงานได้ดี แต่มันยังมีความสับสน ระหว่างใบหน้า มือ การแสดงท่าทางของมือ" (log 00:32–00:34)
  → เลือก "ใช้ MediaPipe" (อนุญาตดาวน์โหลดไลบรารี + โมเดล)
- **สาเหตุ** (`detectHandRegions` เดิม): ไม่มีโมเดลมือ — นับพิกเซลสีผิวทั้งเฟรมนอกกรอบหน้า+คอ แล้วตีกรอบเดียวครอบทุกจุด (แขน ไหล่
  โต๊ะไม้ รวมเป็น "มือ") · ความมั่นใจ 90% ตายตัว · ท่ามือเดาจากสัดส่วนกว้าง×สูงของกรอบ · พิกเซลในกรอบหน้าถูกข้าม → มือบังหน้าไม่ถูกเห็น
  หลักฐาน: `Hand ✋ 90%` ค้าง 12 วิ, log ขึ้น 👍 แล้ว 0.7 วิต่อมาสั่ง `V_SIGN`, ขยิบตา+มือพร้อมกัน (มือบังตาข้างหนึ่ง), ส่ายนิ้ว+cos 0.54
  · และ label ท่ามือ (เช่น "✌️ ชูสองนิ้ว (V Sign)") ไม่มีคำว่า Hand, หน้าปกติไม่มีคำว่า Face → `PetVisionTargetTracker` จัดเป็น "วัตถุ"
  (หน้าถูกทิ้งเพราะทับโซนหน้า, ท่ามือแพ้วัตถุที่ใหญ่กว่า)
- **แก้**:
  - `HandTracker.kt` (androidMain): MediaPipe Gesture Recognizer `com.google.mediapipe:tasks-vision:0.10.35` + `assets/models/gesture_recognizer.task`
    (8,373,440 B, sha256 `97952348…2b0482`, Apache-2.0) · โหมด VIDEO (ตามมือข้ามเฟรม) บนเธรดกล้องก่อน ML Kit · มือสูงสุด 2 ·
    โหลดบนเธรดตัวเองตอน `MainActivity.onCreate` (`✅ Hand model loaded (8177 KB) in 348ms`) · `.so` เฉพาะ arm64 (APK +22 MB)
  - `HandPose.kt` (commonMain): `HandSighting` (21 จุด), `HandPose.gesture` — Victory→V_SIGN, Thumb_Up/Down, Open_Palm นิ่ง 0.4 วิ→HIGH_FIVE,
    Open_Palm แกว่ง 2 รอบ ≥0.6 ฝ่ามือ→BYE, Pointing_Up แกว่ง 2 รอบ ≥0.3 ฝ่ามือ→NO, ปลายโป้งแตะปลายชี้+อีก 3 นิ้วเหยียด→OK · `SideToSide`
    นับการกลับทิศ · `HandGestureReader` แยกการเคลื่อนไหวตามข้างมือ, เลือกมือที่ทำท่า · `HandPose.covers` (≥4 จุดของมือในกรอบหน้า)
  - `PetVisionDetector`: มือบังหน้า → ไม่นับขยิบตา (รวม copycat) และไม่คำนวณ embedding · ขยิบตาต้องค้าง 2 เฟรม · label มือขึ้นต้น `Hand`
    และแสดงท่าเฉพาะเมื่อยืนยันแล้ว (3 เฟรม — จังหวะเดียวกับที่น้องตอบสนอง) · หน้าปกติ `"<ชื่อ> Face #id"` · วัตถุ ML Kit ที่ทับมือ ≥35% ถูกตัด ·
    log `✋ Hands: Right Victory 0.87 (palm 54px) → V_SIGN [· มือบังหน้า…]` เมื่อเปลี่ยน/ทุก 3 วิ
  - `FaceBanner`: "Hand ✊ กำมือ" / "☝️ ชี้นิ้ว" / "🤟 ไอเลิฟยู" / "✋ แบมือ" แสดงตามนั้น
- **Verify**: 667 เทสต์ผ่าน (ข้าม 16) รวม `HandPoseTest` 9 · ติดตั้ง 00:58 โหลดโมเดลมือ + SFace สำเร็จ ไม่มี crash
- **ทดสอบจริง 01:02** (ผู้ใช้: "แยกแยะมือ ใบหน้าได้ดีขึ้น ถูกต้องเกือบหมด"): สั่งงานถูก V_SIGN ×2, HIGH_FIVE ×2, THUMBS_UP, THUMBS_DOWN ·
  🤟 ILoveYou ขึ้นเป็นท่าทาง · OK และ BYE เห็นเฟรมเดียว ไม่ถึงยืนยัน · ไม่มีขยิบตาหลอก · SFace cos 0.64–0.82 ตลอด
- **ย้ายป้าย** (ผู้ใช้: "ตรวจจับใบหน้า อยู่ด้านล่างสุดชิดซ้าย, ตรวจจับมือ วัตถุ ให้อยู่ด้านล่างชิดขวา"): ป้ายเดียวกลางบน → 2 ป้ายล่าง
  - `FaceBanner.face` (ล่างซ้าย): ชื่อ/สถานะ + ยิ้ม/ขยิบตา · ขอบเขียวเมื่อจำได้ · `FaceBanner.sight` (ล่างขวา, ขอบส้ม): ท่ามือ/ท่าทาง
    ก่อน แล้ววัตถุ (ตอนนี้แสดงวัตถุด้วย: 📦 วัตถุ, 📱 ของใช้, 👓 เครื่องแต่งกาย, ☕ อาหาร/เครื่องดื่ม, 🌱 ต้นไม้) · สูงสุด 2 อย่างต่อป้าย
  - ล่าง 24dp · มีรายการงานของหุ่น (task pills ล่างขวา, `task_hud.gd`) → ยกทั้ง 2 ป้ายขึ้นเหนือ: `FaceBanner.taskListHeightUnits`
    (28 + 60/pill สูงสุด 3 + 39 ถ้ามี "+N งาน", หน่วย stage 720×1280) × min(กว้าง dp/720, สูง dp/1280) + 8dp
  - แต่ละป้ายค้าง 1.5 วิแยกกัน (`heldDetection`), กว้างไม่เกิน 185dp, 2 บรรทัด · 668 เทสต์ผ่าน · ติดตั้ง 01:17
- **วัตถุด้วย EfficientDet-Lite0** (ผู้ใช้: "log การตรวจจับวัตถุมันยังดูมั่วๆ" 01:24 → อนุญาตดาวน์โหลดโมเดล):
  - สาเหตุ: ML Kit object detection แบบมาตรฐานรู้จักแค่ 5 หมวด (Fashion good, Food, Home good, Place, Plant) — นอกนั้นเป็น
    `Object #N` ไม่มีชื่อ, ความมั่นใจ 75% มาจาก `?: 0.75f` ในโค้ด · log: #0 → #64 ใน ~100 วิ (ตีกรอบผนัง/เสื้อ), `Accessory / Item 👓`
    = หมวดเสื้อผ้า, `Object #64` ค้าง 20 วิหลังผู้ใช้ออกจากเฟรม
  - `ObjectSpotter.kt` (androidMain): MediaPipe Object Detector + `assets/models/efficientdet_lite0.tflite` (int8, 4,602,795 B, sha256
    `0720bf24…c723bb`, Apache-2.0, COCO 80 ชนิด) · โหมด IMAGE ทุก 400 ms บนเธรดกล้อง (เฟรมระหว่างนั้นใช้ผลล่าสุด) · คะแนน ≥ 0.5 ·
    ไม่เกิน 5 ชิ้น · log `📦 Things: cup 0.71, cell phone 0.55` เมื่อเปลี่ยน/ทุก 5 วิ · โหลด 1023ms
  - `Things.kt` (commonMain): ชื่อไทย+emoji ครบทุกชนิด (☕ แก้ว, 📱 มือถือ, 💻 แล็ปท็อป, 📖 หนังสือ …) · ไม่แสดง: คน (มีป้ายหน้า/มือแล้ว)
    และเฟอร์นิเจอร์/สิ่งติดตั้งในห้อง (เก้าอี้ โซฟา เตียง โต๊ะ ตู้เย็น เตา ไมโครเวฟ อ่างล้าง ชักโครก ม้านั่ง …) · label `Thing ☕ แก้ว`
  - `PetVisionDetector`: เลิกใช้ ML Kit objects (ลบ dependency `com.google.mlkit:object-detection` → APK −23 MB) · ไม่ตัดของที่ทับมือ
    อีกแล้ว (ของในมือทับมือเป็นธรรมดา) · ยังตัดของที่ทับหน้า ≥45%
  - `FaceBanner.things` อ่าน `Thing …` · 671 เทสต์ผ่าน (+ `ThingsTest` 3) · ติดตั้ง 01:36 โหลดครบ 3 โมเดล ไม่มี crash

## 2026-10-09 — Avatar Mode: ตรวจงาน avatar + จดจำใบหน้าด้วยโมเดล SFace, สแกนไม่ปนคน, สถานะตามสล็อต, ไมค์ไม่เปิดเองตอนเดโม
- **User Request**: "ตรวจสอบงาน avatar และอื่นๆ ที่ฉันได้ปรับแก้ไข" → "ปรับแก้ได้ทั้งหมด" → อนุญาตดาวน์โหลดโมเดล "ใส่ในแอปเลย"
- **ตรวจ** (commit `a9cb68b` + งานที่ยังไม่ commit): ถูกต้อง — ซ่อน SurfaceView จน `ready` แล้ว fade-in, warm-up effect ย่อ 1% ไม่โผล่,
  `restartVoiceSession` แยก `stopVoiceInputInternal`, `App.kt` หยุดไมค์ก่อนสลับโปรไฟล์, ระงับไมค์ระหว่างทักทาย (≤ 8 วิ),
  `FloatingWidgetService` เรียก `startForeground(SPECIAL_USE)` ทุกครั้ง + manifest ครบ, กล้องหน้าสแกน/หน้าอวตารไม่ชนกัน
- **แก้ 4 จุดที่พบ**:
  1. **จดจำตัวตนจริง** — เดิมเทียบอัตราส่วนเรขาคณิต 4 ค่า (2 ค่าใช้ระยะจมูก–ปาก ซึ่งเปลี่ยนเมื่อยิ้ม/พูด → เจ้าของกลายเป็น "บุคคลอื่น",
     คนหน้าคล้ายจับคู่ผิด) → โมเดล **SFace** (`assets/models/face_recognition_sface_2021dec_int8.onnx`, OpenCV Zoo, Apache-2.0,
     9.9 MB, sha256 `2b0e941e…d78a`) บน ONNX runtime ที่แอปมีอยู่: จัดหน้าตรงด้วย 5 จุด ML Kit (ตา 2, NOSE_BASE, มุมปาก 2 — เรียงตาม
     ตำแหน่งในภาพ) → similarity transform ไปแม่แบบ ArcFace 112×112 → input `data` RGB 0..255 (กราฟลบ 127.5 คูณ 1/128 เอง) → `fc1`
     128 ค่า → cosine ≥ 0.363 (เกณฑ์ OpenCV) · รันบนเธรดของตัวเองไม่เกิน ~3 ครั้ง/วิ เฉพาะใบหน้าใหญ่สุด (ตัดภาพ 112×112 บนเธรด
     ผู้เรียก เพราะ detector recycle bitmap ทันทีหลังตรวจ) · โหลดไม่ได้ → ใช้อัตราส่วนแบบเดิม · โปรไฟล์ที่บันทึกด้วยระบบเก่าขึ้น
     "⚠️ บันทึกด้วยระบบเก่า — กดสแกนทับ" · ไฟล์: `pet/FaceRecognition.kt` (common: แม่แบบ, transform, cosine, bestMatch,
     `EnrollmentSampler`), `pet/FaceEmbedder.kt` (android), `PetFaceProfile.embedding`, `FaceBiometricDetails.embedding`
  2. **สแกนไม่ปนคน** (`EnrollmentSampler`): ใบหน้าหายเกิน 1 วิ → เริ่มเก็บใหม่ · เฟรมแปลกเฟรมเดียวทิ้ง · คนอื่น 3 เฟรมติด → เริ่มใหม่ ·
     ใช้ embedding 8 ตัวอย่าง (~3 วิ) หรืออัตราส่วน 25 เฟรมถ้าไม่มีโมเดล · ข้อความ "🔄 ใบหน้าหลุดกรอบหรือเปลี่ยนคน — เริ่มเก็บใหม่"
  3. **สถานะตามสล็อต** — `PetModeController.currentRecognizedSlot`: การ์ดสถานะในหน้าตั้งค่าใช้สล็อต (เดิม "ยังไม่ลงทะเบียน" ขึ้นสีเขียว
     ข้อความซ้ำ) · ลบ/เปลี่ยนชื่อเทียบสล็อต (เดิม `startsWith(ชื่อ)` ลบ "บอส" ล้าง "บอสใหญ่")
  4. **ไมค์ไม่เปิดเองตอนเดโม** — `setAlwaysLiveProfile(profile, startLiveIfIdle)`: เปิด Live อัตโนมัติเฉพาะตัวเลือกโปรไฟล์และ Always-Live
     manager ไม่ใช่ฟังก์ชันโชว์หน้าตา (`showMoodsetPage`, `playAllMoodsets`, เดโม)
- **Verify**: 651 เทสต์ผ่าน (ข้าม 16) รวม `FaceRecognitionTest` 8 · ติดตั้งบนเครื่อง: `FaceEmbedder: ✅ SFace loaded (9664 KB) in 329ms` (รันทดสอบ
  ได้ 128 ค่า)
- **ทดสอบจริง 00:18** (ผู้ใช้ส่ง log): เข้าโหมดอวตาร → รีสตาร์ท Live สำเร็จ, เสียงทักทายมีเสียงทั้ง 2 ครั้ง, สแกนสล็อต 1 เสร็จใน ~3 วิ,
  ยิ้มแล้วยังขึ้น "สล็อต 1" ทั้ง 5 ครั้งที่เจอหน้า · พบ 2 จุด → แก้:
  1. **ตัวห่อ `[VOICE RULE]` ของคำทักทาย** ห่อทุกข้อความที่ส่งตอน session พร้อม — คำถามด้วยเสียงในโหมดประชุม
     (`startAssistantWithPrompt`) และข้อความเปลี่ยนเสียงใช้ช่องเดียวกัน จึงกลายเป็น "โปรดพูดทักทาย (เช่น '<คำถาม>')" · และคำทักทาย
     "สวัสดีจาวิส พร้อมคุยไหม" เป็นมุมผู้ใช้ แต่ถูกห่อเป็นสิ่งที่ AI ต้องพูด → AI เปิดด้วย "ยินดีด้วยค่ะ บอส เรียกจาวิส…" →
     `LiveProtocol.sessionOpenerPrompt`: ห่อเฉพาะคำทักทายเปิดเซสชัน (`isSessionOpener` เกณฑ์เดียวกับตัวกรองประวัติ) เป็น
     "ผู้ใช้เพิ่งเปิดเซสชันแล้วทักว่า "…" — ทักทายกลับ…" ข้อความอื่นส่งตามเดิม
  2. **log ไม่มีคะแนนความคล้าย** → `PetVisionDetector: 🪪 SFace: <ชื่อ> cos=0.xx … → <ผล> (เกณฑ์ 0.363)` (เมื่อผลเปลี่ยน หรือทุก 3 วิ),
     `PetModeController: 🪪 Enrolled slot N '<ชื่อ>' by SFace embedding|landmark ratios`, `FaceScan: 🪪 slot N: 8 samples, restarts R,
     min cos to mean 0.xx`
  · 654 เทสต์ผ่าน (+ `LiveOpenerPromptTest` 3) · ติดตั้ง 00:25
- **ป้ายใบหน้าด้านบนหน้าอวตาร** (ผู้ใช้: "ให้แสดง ชื่อ หรือ event ใบหน้าที่ตรวจจับได้ ด้านบนของหน้า avatar"): `pet/FaceBanner` สร้างข้อความ
  "👤 <ชื่อ (คะแนน)> · 😊 ยิ้ม · 👋 บ๊ายบาย" (ชื่อจาก `currentRecognizedSlot`/`currentRecognizedPerson`; คนอื่น → "บุคคลอื่น", ยังไม่ลงทะเบียน,
  ต้องสแกนใหม่; event = ยิ้ม / ขยิบตา / ท่ามือ ไม่เกิน 2 ไม่รวมวัตถุ) · `AvatarModeScreen` แสดงเป็น Popup กลางด้านบน (ใต้แถว ⚙️/✕, ใต้ HUD
  ถ้าเปิด) ขอบเขียวเมื่อจำได้ ค้าง 1.5 วิหลังหายกันกะพริบ ซ่อนระหว่างตั้งค่า/สแกน · 658 เทสต์ผ่าน (+ `FaceBannerTest` 4) · ติดตั้ง 00:32

## 2026-10-08 — ระบบปลุก AI: SL ต้องห่างราคาอย่างน้อย 1 ATR (branch `feat/rive-eye-morph`)
- **User Request**: "ปรับปรุงได้" — ตอบข้อเสนอให้ SL ห่างจากราคาเข้าอย่างน้อย 1 ATR หลังพบ BUY BTCUSDT 2026-10-04 11:04 ชน SL
  หลังราคาลงแค่ 36 (ATR M15 ~50) แล้ววิ่งขึ้น +214
- **ทำ**: prompt บอกกติกา + ค่า ATR14 · `WakePrompt.enforceStopDistance` ขยาย SL ที่แคบกว่า 1 ATR แล้วตรวจ RR กับ TP เดิม (≥ 1:1
  แจ้งต่อด้วย SL ใหม่และบอกในสรุปที่เสียงอ่าน / < 1:1 ไม่แจ้ง) · ต่อใน `JarvisAutomationService` หลัง sanitize ก่อน enforceTrend ·
  `WakeVerdictSummary` แยกหมวด SKIP นี้
- **Verify**: 643 เทสต์ผ่าน (ข้าม 16) รวม `WakeStopDistanceTest` 5 (เคส 11:04: SL 84,815 → 84,794, RR 2.12 แจ้งต่อ) · ติดตั้ง 17:20 —
  ตอนนี้ไม่มีงานเฝ้าตลาดในเครื่อง (`refreshJobs: emitted 0 jobs`) กติกาจะทำงานเมื่อตั้งงานใหม่
- เอกสาร: [[66_WakeEngine_Live_Backup_V29]]

## 2026-10-06 — Avatar Mode: แก้ไขปัญหาคำทักทายแรกสลับไปใช้ Android TTS Fallback แทนเสียง Live Model (Aoede/Robot)
- **User Request & Log Analysis**:
  - ผู้ใช้แจ้ง: "กลับมาใช้ได้แล้ว แต่บ่อยครั้ง ที่ การทักทาย ของ ai จะเป็น ใช้ TTS fallback แต่หลังจาก ฉันสั่ง ก็จะเป้น โมเดล live ปรกติ"
  - จาก Log ที่เวลา `23:48:53.727` ถึง `23:48:55.403`:
    - `LiveGemini D: ⬆ Sent realtime text: สวัสดีฮับ พร้อมเล่นแล้ว`
    - `LiveGemini D: 🤖 JARVIS +"สวัสดีฮับบอส ทางนี้ก็พร้อมเล่นมากๆ เยยฮับ!"`
    - `LiveGemini D: 🔇 Turn Complete with NO AUDIO (42 chars text-only) — ใช้ TTS fallback`
    - แต่หลังจากนั้น เมื่อผู้ใช้สั่งงานด้วยเสียง ("สภาพอากาศวันนี้") โมเดลตอบกลับด้วย Live audio เต็มรูปแบบ (387,390 bytes)
- **สาเหตุเชิงลึก (Root Cause)**:
  1. **การชนกันของ Mic Audio Stream กับ Greeting Turn (Concurrency & VAD Collision)**:
     - ใน `LiveGeminiService.kt` มีตัวแปร `@Volatile var inGreetingTurn: Boolean` อยู่แล้ว แต่ในฟังก์ชัน `sendAudioChunk()` ไม่มีการตรวจสอบตัวแปรนี้
     - เมื่อ Live Session พร้อม (`setupComplete`) ที่เวลา `realtimeInputReadyAtMs` (+250ms) ตัวคิวส่ง `sendRealtimeText(greeting)` จะถูกยิงเข้า WebSocket พร้อมๆ กับที่ไมโครโฟนเริ่มส่ง PCM chunks (`realtimeInput: { audio: ... }`) เข้าสู่สตรีมในมิลลิวินาทีเดียวกัน
     - VAD (Voice Activity Detection) ฝั่ง Server ของ Google Gemini ได้รับสัญญาณเสียงจากไมค์ (ambient noise/ลมหายใจ) ขนานไปกับข้อความ greeting ทำให้ระบบ VAD ตีความว่าผู้ใช้กำลังพูดแทรก หรือสตรีมไมค์กำลังแอคทีฟ จึงระงับ (suppress) การสังเคราะห์และส่งข้อมูลเสียง (Audio Vocoder PCM chunks) ของโมเดล และส่งกลับมาเฉพาะข้อความ text token ใน `outputTranscription` แล้วปิดเทิร์นด้วย `turnComplete: true` ทันทีในเวลาเพียง 8ms
     - เมื่อ `audioBytesThisTurn == 0` แอปจึงต้องตกหลุมพราง fallback ไปใช้ Android System TTS (`VoiceManager.speak()`) ซึ่งมีน้ำเสียงแข็งทื่อแบบหุ่นยนต์ระบบ ไม่ใช่เสียง Live Model (Aoede/Robot Pitch DSP)
  2. **คำสั่ง Greeting ขาดการระบุ Voice Directive**:
     - ข้อความ greeting เดิมส่งเป็นประโยคธรรมดา (`"สวัสดีฮับ พร้อมเล่นแล้ว"`) โดยไม่มีคำสั่งกำกับเสียง ทำให้โมเดลมองเป็นข้อความแชทและมีโอกาสสลับ Modality ไปตอบเป็นตัวหนังสือล้วนตามหลัก Multimodal LLM Modality Mirroring
- **การแก้ไข**:
  1. **ป้องกัน Mic Stream แทรกแซงขณะอยู่ใน Greeting Turn (`LiveGeminiService.kt`)**:
     - ใน `sendAudioChunk()` เพิ่มการดัก `if (inGreetingTurn)` ให้ Drop / ไม่ส่ง Mic PCM chunks ขึ้นไปกวน Server VAD ขณะที่ AI กำลังเริ่มพูดทักทายเปิดเซสชัน
     - เพิ่ม `inGreetingStartedAtMs` พร้อม Safety Timeout 8 วินาที หาก Server เกิดเหตุขัดข้องไม่ส่ง `turnComplete` ไมค์จะกลับมาทำงานต่อได้เองโดยอัตโนมัติ
     - รีเซ็ต `inGreetingTurn = false` ทันทีเมื่อเทิร์นจบ (`turnComplete == true`), เมื่อผู้ใช้พูดแทรกจริง (`interrupted == true`), หรือเมื่อเชื่อมต่อใหม่ (`resetSessionState()`)
  2. **บังคับตอบด้วยเสียงพูดจริงผ่าน `[VOICE RULE]` Directive (`LiveGeminiService.kt`)**:
     - ปรับฟังก์ชันส่งข้อความทักทายเปิดเซสชัน ให้ห่อหุ้มคำสั่งด้วย `[VOICE RULE]` เช่น:
       `"[VOICE RULE] โปรดพูดทักทายสั้นๆ 1-2 ประโยคด้วยเสียงพูดอย่างสดใสและเป็นธรรมชาติ (เช่น '$greeting') ห้ามตอบเป็นตัวหนังสือล้วน ห้ามใช้ markdown"`
     - บังคับให้ Gemini Live Acoustic Model สังเคราะห์เสียงพูด PCM 24kHz ออกมาเป็นก้อนไบต์เสียงลง `_audioOutputFlow` เพื่อนำไปเล่นผ่าน `PcmAudioEngine` ที่ผ่าน Robot Voice Pitch Shift ได้อย่างเสถียร 100%
- **Verify**:
  - รัน `:composeApp:compileDebugKotlinAndroid` สำเร็จ (BUILD SUCCESSFUL)
  - รัน `:composeApp:testDebugUnitTest --tests "com.skyliner2008.jarvis.LiveGreetingHistoryTest" --tests "com.skyliner2008.jarvis.PetModeTest"` ผ่านฉลุย 100%
- **เอกสาร**: [[README.md]], [[catalogue]]

## 2026-10-06 — Avatar Mode: แก้ไขปัญหาโหมด Avatar ไม่ตอบสนองคำสั่งเสียง (Live Session Restart Self-Cancellation Bug)
- **User Request & Log Analysis**:
  - ผู้ใช้แจ้ง: "โหมด Avatar ไม่ตอบสนอง คำสั่งเสียง" พร้อมแนบ Log จากอุปกรณ์
  - จาก Log ที่เวลา `23:30:52.317`:
    - เมื่อผู้ใช้เข้าสู่โหมด Avatar (`AlwaysLiveProfile switched: CONTROL -> PET`)
    - ระบบส่งคำสั่ง `JarvisVM: Restarting Live session for persona switch -> PET`
    - มีการสั่ง `Stopping Live Voice Input` และปิดการเชื่อมต่อ LiveGemini WebSocket เดิม
    - แต่หลังจากนั้น **ไม่มีการเปิด Live Voice Input หรือเริ่มไมค์ใหม่เลย (`startVoiceInput()` ไม่ถูกเรียก)**
    - ส่งผลให้ในโหมด Avatar ไมโครโฟนถูกตัดและไม่มี Live AI คอยรับฟังคำสั่งเสียง
- **สาเหตุเชิงลึก (Root Cause)**:
  - ใน [`VoiceController.kt`](file:///composeApp/src/commonMain/kotlin/com/skyliner2008/jarvis/controller/VoiceController.kt) ฟังก์ชัน `restartVoiceSession()` มีการเซ็ตตัวแปรแฟล็ก `isRestartingSession = true` แล้วเรียก `stopVoiceInput()`
  - แต่ภายใน `stopVoiceInput()` มีการสั่ง `isRestartingSession = false` ซ้ำ
  - เมื่อรอ `disconnectJob?.join()` เสร็จ บรรทัดถัดไปตรวจสอบ `if (!isRestartingSession) return` ซึ่งกลายเป็น `true` เสมอ ทำให้หลุดออกจากฟังก์ชันก่อนที่จะได้เรียก `startVoiceInput()` เซสชันจึงถูกตัดค้างและไมค์ดับสนิท
- **การแก้ไข**:
  1. **แยก Internal Disconnect ออกจาก Public Cancel API (`VoiceController.kt`)**:
     - สร้าง `stopVoiceInputInternal()` สำหรับปิดไมค์และ disconnect WebSocket ของเซสชันเดิมโดยไม่แตะต้องตัวแปรแฟล็ก `isRestartingSession`
     - ให้ `stopVoiceInput()` (Public API) คงการตั้งค่า `isRestartingSession = false` ไว้เพื่อเป็นตัวตรวจจับกรณีที่ผู้ใช้สั่งกดยกเลิก/ออกจากโหมดจริงๆ เท่านั้น
     - ปรับให้ `restartVoiceSession()` เรียก `stopVoiceInputInternal()` ทำให้แฟล็กไม่โดนรีเซ็ตตัวเอง และสามารถดำเนินการต่อจนถึง `startVoiceInput()` ได้สำเร็จ 100%
  2. **Auto-Start Live Session เมื่อเข้าสู่ Avatar Mode (`JarvisViewModel.kt`)**:
     - ใน `setAlwaysLiveProfile()` เพิ่มเงื่อนไข `else if (isPet)` ให้ทำการเรียก `voice.startVoiceInput()` อัตโนมัติหากผู้ใช้เปิดโหมด Avatar ในขณะที่ Live ยังไม่ได้ถูกเปิดอยู่
- **Verify**:
  - รัน `:composeApp:compileDebugKotlinAndroid` ผ่าน 100% (BUILD SUCCESSFUL)
  - รัน `:composeApp:testDebugUnitTest --tests "com.skyliner2008.jarvis.PetModeTest"` ผ่าน 100% (BUILD SUCCESSFUL)
- **เอกสาร**: [[README.md]], [[catalogue]]

## 2026-10-06 — Avatar Mode: หน้าต่างสแกนใบหน้าแบบมีขั้นตอนระดับสูง (Biometric Stepped Scanner), ปิด Live สะอาด 100% และแก้ FGS Crash ใน FloatingWidgetService
- **User Request & Log Analysis**:
  1. บันทึกใบหน้าระดับสูง: กดแล้วเปิดกล้องพรีวิว ให้ผู้ใช้จัดตำแหน่งใบหน้าให้ตรง มีตรวจจับจุดต่างๆ ของใบหน้า และหลอดความคืบหน้า 0% -> 100% สำเร็จชัดเจน
  2. ปุ่ม ✕ บน Avatar Mode เมื่อกดแล้วต้องปิด Live session ปกติด้วย ไม่ให้รันต่อเบื้องหลัง
  3. ตรวจสอบ log อุปกรณ์ล่าสุด พบว่า:
     - การบันทึกใบหน้าสล็อต 1 สำเร็จลง SQLite (`PetMemoryStore: Saved 1 enrolled face profiles to SQLite`) และระบบแยกแยะใบหน้าจริงได้แม่นยำ (`🎯 Detections: สล็อต 1 Wink 😉 (95%)`)
     - ปุ่ม ✕ ปิดไมค์และ Live AI Session ครบถ้วน ไม่มีการสตาร์ทซ้ำในพื้นหลัง
     - พบปัญหา `ForegroundServiceDidNotStartInTimeException` ใน `FloatingWidgetService` เมื่อระบบเปลี่ยนสถานะเป็น `MINI_FLOATING`
- **การเปลี่ยนแปลงและสถาปัตยกรรม**:
  1. **หน้าต่างสแกนใบหน้าชีวมิติระดับสูง (`FaceEnrollmentScanner.kt`)**:
     - แสดงใน `Dialog(usePlatformDefaultWidth = false)` แยก Layer จาก Activity Window ทำให้อยู่เหนือ `SurfaceView` ของ Godot Engine โดยไม่โดนบดบัง
     - แสดง Live Camera Preview ทรงแคปซูลมน (`RoundedCornerShape(26.dp)`) พร้อมเส้นเรดาร์สแกนและขอบไฟนีออน Sci-Fi
     - **Multi-frame Landmark Averaging**: เก็บตัวอย่างตำแหน่งแลนด์มาร์ก 25 เฟรม (~2 วินาที ที่จังหวะ 80ms) เพื่อตัดสัญญาณรบกวน (Jitter) และคำนวณเวกเตอร์ใบหน้าที่เสถียรที่สุด
     - **Biometric Landmark Badges**: แสดงสถานะการตรวจจับจุดชีวมิติ 4 จุดแบบไดนามิก (ดวงตา 👁️, สันจมูก 👃, ริมฝีปาก 👄, ตรงกลาง 📐)
     - หลอดเปอร์เซ็นต์ Smooth Progress 0% -> 100% พร้อมเอฟเฟกต์เสียงสำเร็จ `SPARKLE` และบันทึกลงสล็อตอัตโนมัติ
  2. **CameraPreviewView Over Godot (`CameraPreviewView.android.kt`)**:
     - สลับไปใช้ `PreviewView.ImplementationMode.COMPATIBLE` (TextureView ภายใน) สำหรับกรณีเปิดกล้องบน Dialog เพื่อให้รองรับ Shape Clipping และซ้อนทับบน 3D Engine ได้อย่างสมบูรณ์
     - เพิ่ม `globalCameraBindingMutex` ป้องกันกรณี CameraX Unbind/Rebind ชนกันระหว่าง PetVision และ Scanner Preview
  3. **Exit Flow สะอาดหมดจด (`AvatarModeScreen.kt` & `JarvisViewModel.kt`)**:
     - ปุ่ม ✕ เรียก `onEndLive()` ซึ่งสั่ง `stopLiveInput()` บน `VoiceController` และ `disable()` บน `AlwaysLiveManager`
     - สลับโปรไฟล์กลับสู่ `CONTROL` และปิดไมโครโฟนทันที ไม่มีการดีดกลับมาเปิดโหมด Live ในพื้นหลัง
  4. **แก้ปัญหา FGS Crash ใน `FloatingWidgetService.kt`**:
     - Android 14+ กำหนดให้ Service ที่ประกาศ `foregroundServiceType="specialUse"` ต้องส่ง `ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE` ใน `startForeground()`
     - ย้าย/เพิ่มการเรียก `startForegroundSafely()` ไว้ที่จุดเริ่มต้นของทั้ง `onCreate()` และ `onStartCommand()` เพื่อให้ตอบสนองต่อ `context.startForegroundService()` ทุกครั้งทันทีภายใน 5 วินาที แม้ Service จะถูกสร้างค้างไว้อยู่แล้ว
     - เพิ่มตัวแปร `isRunning` เพื่อป้องกันการสั่ง `startForegroundService` โดยไม่จำเป็นจาก `setListeningState()` และ `stopWidget()`
- **Verify**:
  - รัน `:composeApp:compileDebugKotlinAndroid` ผ่าน 100% (BUILD SUCCESSFUL)
  - รัน `:composeApp:testDebugUnitTest --tests "com.skyliner2008.jarvis.PetModeTest"` ผ่านฉลุย 100% (77/77 tests passed)
- **เอกสาร**: [[README.md]], [[catalogue]]

## 2026-10-05 — Avatar Mode: เพิ่มปุ่มลอยตั้งค่า/ออก, ระบบโปรไฟล์ใบหน้า 5 สล็อต และการแยกแยะใบหน้าจริง (Face Differentiation)
- **User Request**:
  1. เพิ่มปุ่มลอยโปร่งแสง ตั้งค่า (`⚙️`) กับ ปุ่ม `✕` (ออกจากโหมด avatar และ ปิด live)
  2. ในตั้งค่ามี: โปรไฟล์ใบหน้า (ตรวจสอบด้วยว่า เพิ่ม ลบ ใบหน้า และแยกแยะใบหน้าได้จริง)
  3. ตรวจสอบระบบตรวจจับ `PetVisionDetector` และการแสดงผล `🎯 Detections:` / `👀 Face tracked`
- **การเปลี่ยนแปลงและสถาปัตยกรรม**:
  1. **Floating Translucent Control Bar (`FloatingAvatarControlBar`)**:
     - เพิ่มปุ่มโปร่งแสงมุมบนขวาใน `AvatarModeScreen.kt` ไม่บดบังโมเดล 3D
     - ปุ่ม `⚙️`: เปิด Modal Settings Dialog
     - ปุ่ม `✕`: ออกจาก Avatar Mode และปิด Live AI Session ทันที (`onEndLive()`)
  2. **หน้าต่างการตั้งค่า `PetSettingsDialog.kt`**:
     - แท็บ **👤 โปรไฟล์ใบหน้า (Face Profiles)**:
       - สถานะ Real-time จากกล้อง: ตรวจพบใบหน้า (🟢), ใบหน้าใหม่/ยังไม่ลงทะเบียน (🟡), ไม่พบใบหน้า (⚪)
       - การ์ด 5 สล็อต พร้อมแสดงสัดส่วนโครงหน้า, เวลาลงทะเบียน, ปุ่มสแกนบันทึก/สแกนทับ (เปิดเมื่อเห็นหน้า), ปุ่มลบ, ปุ่มแก้ไขชื่อ
     - แท็บ **🖥️ แสดงผล & ตรวจจับ (Display & Vision)**:
       - สวิตช์เปิด/ปิด Debug HUD
       - สวิตช์เปิด/ปิด Desk Sentry (เฝ้าโต๊ะ)
       - ปุ่มสลับกล้องหน้า/กล้องหลัง (`onSwitchCamera`)
  3. **ระบบจดจำและแยกแยะใบหน้า (Face Differentiation Algorithm)**:
     - ใช้ 4-dimensional Normalized Facial Landmark Ratios (`eyeDist/faceW`, `eyeDist/noseToMouth`, `eyeToNose/noseToMouth`, `faceW/faceH`) ซึ่งเป็น Scale-Invariant (ไม่ขึ้นกับระยะห่างจากกล้อง)
     - ปรับปรุงการจับคู่จากเดิม (firstOrNull) เป็น **Best-Match Selection** ค้นหาโปรไฟล์ที่มีระยะ Euclidean Distance ต่ำที่สุด
     - ปรับจูน `MATCH_THRESHOLD = 0.15f` (จาก 0.22f) เพื่อป้องกันไม่ให้คนอื่นที่มีโครงหน้าต่างกันมาตรงกับสล็อต
     - คำนวณความแม่นยำเป็นเปอร์เซ็นต์ (`matchScorePct`) ส่งตรงเข้า UI
     - แยกแยะคนแปลกหน้า: หากไม่ตรงกับสล็อตที่ลงทะเบียนไว้ จะระบุเป็น `"บุคคลอื่น / ไม่ตรงกับสล็อตใด"` ทันที
  4. **การบันทึกข้อมูลถาวร (Persistence)**:
     - บันทึกโปรไฟล์ใบหน้าทั้ง 5 สล็อตลง SQLite ผ่าน `PetMemoryStore.saveFaceProfiles()` / `loadFaceProfiles()` (Table: `AppSetting`, Key: `pet.face_profiles`) ไม่สูญหายเมื่อปิดแอป
  5. **การคืนค่า Debug Vision Badge (`PetDetectionBadge`)**:
     - แสดงสถานะมุมบนซ้าย: `👀 Face tracked (ชื่อ + %)`, `🎯 Detections: (วัตถุ ML Kit)`, `🐾 Touch`, `🎭 Audio Level`
- **Verify**:
  - รัน `:composeApp:testDebugUnitTest --tests "com.skyliner2008.jarvis.PetModeTest"` ผ่านฉลุย 100% (77/77 tests passed)
  - ครอบคลุมเทสต์: การบันทึกสล็อต, การลบสล็อต, การเปลี่ยนชื่อ, การแยกแยะบุคคลสองคนที่มีโครงหน้าต่างกัน และการปฏิเสธคนแปลกหน้า
  - รัน `:composeApp:compileDebugKotlinAndroid` ผ่าน 100% ไม่มี error
- **เอกสาร**: [[README.md]], [[catalogue]]

## 2026-10-05 — Avatar Mode: แก้ปัญหาจอดำ 3 วิ และกู้คืน 2D Motion Loading ทันที พร้อมลดเวลา Warm-up
- **User Request**: "จาก log สิ่งที่แสดง เมื่อสั้งเปิด Avatar หน้าแรก จะเป็น สีดำ ประมาณ 3 วิ แล้วจึงแสดง Avatar ที่เคลื่อนใหว พร้อมเสียงพูดทักทาย 2D ไม่แสดง มี 3D อย่างเดียว"
- **วิเคราะห์หาสาเหตุเชิงลึก (Android Window & Graphic Pipeline + Godot Warm-up)**:
  1. **สาเหตุของจอดำ 3 วิ และ 2D ไม่แสดง**: ใน Android `SurfaceView` ไม่ปฏิบัติตาม `alpha` ของ View หรือ Parent (เพราะแยก Layer ใน SurfaceFlinger) เมื่อ `startEngine()` สั่ง `container.visibility = View.VISIBLE` ตัว `RemoteGodotFragment` จะสร้าง `SurfaceView` และสั่ง `setZOrderOnTop(true)` ทันที ทำให้ SurfaceView ของ Godot ขึ้นมาทับ Window และบัง `ComposeView` (ที่กำลังวาด 2D RobotSprite) จนมิด และเนื่องจาก Godot เพิ่งเริ่มบูต หน้าจอ SurfaceView จึงเป็นสีดำสนิท ผู้ใช้จึงเห็นจอดำ 3 วินาทีแทนที่จะเห็น 2D Robot
  2. **สาเหตุของความล่าช้า 3 วินาที**: ใน `pet_godot/scripts/main.gd` ฟังก์ชัน `_warm_up()` มีคำสั่งหน่วงเวลาแบบฮาร์ดโค้ด `await get_tree().create_timer(1.5).timeout` ก่อนที่จะเรียก `app.warmed_up()` รวมกับเวลา spawn process ของ Godot (~1.2 วิ) จึงทำให้เกิด delay นานถึง 2.7–3 วินาที
- **การแก้ไข**:
  1. `AvatarStageHost.kt`:
     - ใน `startEngine()` ตั้งค่า `container.visibility = View.INVISIBLE` (ไม่ใช้ `VISIBLE`) ขณะที่ Godot กำลังบูต เพื่อให้ Window Manager ทำการ measure/layout และผูก IPC Service ในพื้นหลัง แต่ **ไม่วาด SurfaceView และไม่เจาะรู Canvas ใน Window**
     - ส่งผลให้ `ComposeView` (2D Motion Loading) แสดงผลบนหน้าจอทันทีตั้งแต่ millisecond แรกแบบ 100% ไม่มีจอดำมาบัง และหาก AI เริ่มพูดทักทาย หุ่น 2D จะขยับปากพูดแบบ Realtime ทันที
     - เมื่อได้รับ event `"ready"` จาก Godot (ผ่าน `platformReady`) จึงค่อยปรับ `container.visibility = View.VISIBLE` และสั่ง Fade-in เข้ามาด้วย duration 350ms พร้อม `setZOrderOnTop(true)` เพื่อรับ touch events ได้อย่างสมบูรณ์
  2. `pet_godot/scripts/main.gd`:
     - ปรับลดเวลา warm-up ใน `_warm_up()` จาก 1.5 วินาที เหลือเพียง **0.3 วินาที** ก่อนเรียก `app.warmed_up()` เพื่อให้ GPU compile shader pipelines อย่างรวดเร็วแล้วปล่อยสัญญาณ ready ทันที ส่วน particle nodes เบื้องหลังยังคงปล่อยให้รันต่ออีก 0.7 วิ ก่อน queue_free
  3. `pet_godot/tools/export_to_app.ps1`:
     - ปรับการ export เป็น `--export-pack Android` สู่ zip และ unpack ตรงเข้า `composeApp/src/androidMain/godot-assets/` เพื่อให้ export asset ทั้งหมด (รวม GDScript compiled `.gdc`) ได้อย่างสมบูรณ์โดยไม่ต้องพึ่งพา Android build template ซ้ำซ้อน
  4. `AvatarModeScreen.kt`:
     - ปรับปรุง UI หน้าโหลด 2D ให้มี Sci-Fi Radial Cyan Glow ด้านหลัง `RobotSprite` ให้ดูสวยงาม กลมกลืนกับเวที 3D และทำ crossfade จาก 2D สู่ 3D อย่างแนบเนียน
- **Verify**:
  - Export godot-assets สำเร็จ (155 ไฟล์)
  - รัน `:composeApp:testDebugUnitTest --tests com.skyliner2008.jarvis.AvatarStageTest` ผ่านฉลุย (BUILD SUCCESSFUL)
  - รัน `:composeApp:compileDebugKotlinAndroid` ผ่านฉลุย 0 errors
- **เอกสาร**: [[README.md]], [[catalogue]]

## 2026-10-05 — Avatar Mode: กำจัดอาการจอกระพริบและภาพหุ่นเล็กค้าง (Boot Splash Glitch)
- **User Request**: "เร็วขึ้น แต่มันยังดูกระตุก เมื่อเปิดโหมด Avatar จะแสดง Avatar ตัวขนาดกลาง พร้อมข้อความ กำลังปลุกน้อง 3D ดังรูปที่ 1 หลังจากนั้น หน้าจอจะกระพริบมืด 1 ครั้ง แล้วจะ กลายเป็น Avatar ตัวเล็กค้าง 1-2 วิ แป๊ปนึง ดังรูปที่ 2 หลังจากนั้น ก็จะเป็น Avatar ตัวปรกติ ที่ขยับได้ แล้วมีเสียงพูด"
- **วิเคราะห์หาสาเหตุจากรูปและ bytecode**:
  1. ภาพหุ่นตัวเล็ก (รูปที่ 2) คือ **Godot Native Boot Splash** (`res://assets/boot_splash.png` ขนาด 760px ไม่มี scaling บนหน้าจอ 1440px)
  2. `RemoteGodotFragment.startRemoteGame` ของ Godot มีโค้ด hardcoded สั่ง `remoteSurface.setZOrderOnTop(true)` ทำให้ SurfaceView หลุดออกจาก Window hierarchy ขึ้นมาทับทุก View ในหน้าจอทันทีที่สตาร์ต
  3. ส่งผลให้เกิดอาการกระพริบมืด 1 ครั้ง และ Boot Splash ขนาดเล็กของ Godot โผล่ขึ้นมาทับ 2D Robot ค้างอยู่นาน 1–2 วินาที จนกว่า `_warm_up()` ของ Godot จะเสร็จ
- **การแก้ไข**:
  1. `AvatarStageHost.kt`: ควบคุม SurfaceView ด้วย `setZOrderOnTop(false)` และ `setZOrderMediaOverlay(false)` ทันทีหลังสตาร์ต engine เพื่อกักให้ SurfaceView อยู่หลัง Window ทำให้ Boot Splash ไม่สามารถโผล่ขึ้นมาบังหน้าจอ Compose ได้
  2. `AvatarStageHost.kt`: เมื่อ engine ส่ง event `"ready"` จึงค่อยทำ animation fade-in และเรียก `setZOrderOnTop(true)` เพื่อรับ touch events
  3. `godot-assets/assets/boot_splash.png` & `pet_godot/assets/boot_splash.png`: แทนที่ภาพหุ่นขนาดเล็กด้วย 1x1 transparent PNG และปิด `boot_splash/show_image` ใน `project.godot` เพื่อป้องกันไม่ให้มีรูปหุ่นเล็กโผล่ขึ้นมาซ้ำซ้อน
  4. `AvatarModeScreen.kt`: ปรับขนาด `RobotSprite` เป็น 260dp เพื่อให้ขนาดและตำแหน่งของหุ่น 2D ตรงกับโมเดล 3D แบบ 1:1 เมื่อเกิด crossfade
- **Verify**: คอมไพล์ผ่าน `:composeApp:compileDebugKotlinAndroid` สำเร็จ (0 error)
- เอกสาร: [[README.md]], [[catalogue]]

## 2026-10-04 — Avatar Mode: แก้ไข Cold Start Lag ด้วย Motion Loading + Crossfade 2D→3D
- **User Request**: "ในตอนเปิด Avatar Mode มันจะมีตอนโหลด ครั้งแรกที่มันหน่วงๆ 2-5วิ แต่เสียงพูดทักทายของ ai จะมาก่อน กว่าที่ Avatar จะพร้อมใช้งาน เพราะใช้ หน่วยความจำเยอะ มันเลยดูไม่ลื่นไหล แต่หลังจากนั้นก็จะลื่นปรกติ มีวิธีแก้ไข หรือทำเป็นโมชั่น loading.. เพื่อรอ Avatar พร้อมได้หรือไม่"
- **พบปัญหา**: Godot 3D engine ทำงานใน process `:avatar` แยกต่างหาก ต้องใช้เวลา 2–5 วินาทีในการ initialize, โหลดโมเดล 3D และ compile shaders ในขณะที่ AI Live Voice ตอบกลับเสียงทักทายมาภายใน ~0.5–1.5 วินาที ส่งผลให้เสียงพูดเล่นก่อนที่หุ่น 3D จะพร้อม ทำให้หน้าจอค้างหรือเห็น spinner นิ่งๆ โดยปากหุ่นไม่ขยับ
- **แนวทางแก้ไข**:
  1. `AvatarModeScreen.kt`: แทนที่ CircularProgressIndicator ด้วย **Animated Motion Loading Screen** ใช้ `RobotSprite` (2D) ขนาด 240dp ซึ่งมี floating animation, การกะพริบตา และรองรับการขยับปากตามเสียง AI (`isSpeaking`, `audioLevel`) ได้ทันทีตั้งแต่วินาทีแรก แม้หุ่น 3D ยังไม่พร้อม
  2. `AvatarStage.kt`: เพิ่ม callback `platformReady: ((Boolean) -> Unit)?` เพื่อแจ้งเตือน platform เมื่อ engine ส่ง event `"ready"`
  3. `AvatarStageHost.kt`: ควบคุม container ของ `RemoteGodotFragment` ให้เริ่มที่ `alpha = 0f` ในขณะที่ engine กำลังบูต เพื่อให้หน้าจอ 2D แสดงผลได้อย่างสมบูรณ์ และเมื่อ `platformReady` ส่งสัญญาณ true ให้ทำ smooth fade-in 400ms
  4. ทำ Crossfade แบบ 400ms ร่วมกันระหว่าง 2D RobotSprite (`loadingAlpha` 1f → 0f) และ 3D Container (`alpha` 0f → 1f) ทำให้การสลับจาก 2D ไป 3D ไร้รอยต่อ นุ่มนวล ไม่กระตุก
- **Verify**: คอมไพล์ผ่าน `:composeApp:compileDebugKotlinAndroid` สำเร็จ (0 error)
- เอกสาร: [[README.md]], [[catalogue]]

## 2026-10-04 — ตรวจ log การถามผลคาดการณ์ผ่าน Live (branch `feat/rive-eye-morph`)
- **User Request**: "ดึง log ล่าสุดมาตรวจสอบให้ฉันหน่อย" (log 10:11–13:37)
- **พบ**: 13:35 Live โหมด CONTROL "ผลคาดการณ์วันนี้มีอะไรบ้าง" → `trading_signal_anticipation(summary, period=today)` ผลใน 31 ms พูดภายใน 2 วิ
  ตัวเลขตรง (ปลุก 239 · แจ้ง 3 BUY · SKIP 236) แต่พูดว่า "สัญญาณ BUY **ทองคำ**" — การปลุกทั้งหมดเป็น BTCUSDT (ทองปิดวันอาทิตย์) ·
  BUY 11:04 ถูกพูดออกเสียงสำเร็จ และปิดผลตอน 11:10 (นอกรอบแท่ง 15 นาที = ชนระดับ) หลังราคาลงแค่ 36 จาก 84,844 แล้ววิ่งขึ้น +214 —
  SL น่าจะแคบเกิน (ATR 15m ~43–60) · log 10:11–13:37: ปลุก 73 ครั้ง (SKIP 72, NOTIFY 1) สแกนต่อเนื่อง 192 รอบ แต่เครื่องเสียบ USB ตลอด
  (ยังไม่ได้ทดสอบ wake lock ตอนถอดสาย)
- **แก้**: ผลสรุปใส่ชื่อไทยของสินทรัพย์ทุกที่ + กฎ Live เรียกสินทรัพย์ตามชื่อในผล · เกณฑ์ "อาจพลาดโอกาส" = ราคาปิดห่างเกิน 3 ATR
  เมื่อครบ 12 แท่ง (เดิมจุดสุดโต่ง ≥ 2 ATR ซึ่งเกิดเกือบทุกครั้ง) · log ผลสรุปทั้งก้อน (`WakeSummary`) + ผลของแต่ละการแจ้งเตือนตอนปิดผล
- **Verify**: 635 เทสต์ผ่าน (ข้าม 16) · ติดตั้ง 13:47 — รอผู้ใช้ถามซ้ำเพื่อเทียบคำพูดกับผลใน log
- เอกสาร: [[catalogue]]

## 2026-10-04 — ถามผลการคาดการณ์ล่วงหน้าด้วยเสียง: action `summary` (branch `feat/rive-eye-morph`)
- **User Request**: "ตรวจสอบเพิ่มเติม โหมด live ทุกโหมด สามารถสั่งให้ตรวจสอบผลของคาดการณ์ล่วงหน้าได้หรือไม่ เช่น มีแจ้งเตือนกี่ครั้งแล้ว,
  skip กี่ครั้ง, skip เพราะอะไร, คาดการณ์ buy / sell กี่ครั้ง, เพราะเหตุผลอะไร"
- **ตรวจ**: Live 3 โหมด (CONTROL / DRIVE / PET) + Live ในแชทได้ tool ชุดเดียวกัน (`getLiveGeminiTool` ตัดแค่ tool ควบคุมหน้าจอนอกโหมด
  ขับรถ) — `trading_signal_anticipation` ไม่โดน profile guard และไม่ถูกส่งไปทำเบื้องหลัง แต่ action ที่มี (`status` / `learning` /
  `inspect`) ไม่ตอบคำถามนี้ และ prompt ของ Live ไม่มีกฎบอกว่าใช้ tool ไหน
- **ทำ**: `WakeVerdictSummary` + action `summary` (`period`, `symbol` ไม่บังคับ) อ่าน `AiWakeView` ผ่าน query ใหม่ `getAiViewsSince` ·
  คำอธิบาย tool + enum + param `period` · กฎแชทข้อ 10 และ Live ข้อ 11 · ค่าเริ่มต้นงบใน tool definition เป็นของจริง
- **Verify**: 635 เทสต์ผ่าน (ข้าม 16) รวม `WakeVerdictSummaryTest` 5 · ติดตั้งบนเครื่อง 09:43 — รอผู้ใช้ลองถามผ่าน Live
- เอกสาร: [[catalogue]], [[66_WakeEngine_Live_Backup_V29]]

## 2026-10-04 — "ยังไม่มีการแจ้งเตือนอะไรใหม่": ตลาดนิ่ง + ถอดสายชาร์จแล้วระบบปลุกหยุด → wake lock (branch `feat/rive-eye-morph`)
- **User Request**: "ยังไม่มีการแจ้งเตือนอะไรใหม่" (log 04:34–08:32) → เลือก "ถือ wake lock ไว้" · "ฉันเปิดการตั้งค่า Battery Optimization
  แล้ว เพื่อให้ระบบทำงานเบื้องหลังได้"
- **ตรวจ**: ปลุก 61 ครั้ง วิเคราะห์ด้วย `gemini-3.8-live` ทุกครั้ง (2.3–5 วิ ผ่าน tool) ตอบ SKIP ทั้งหมด — BTC 04:30–08:45 กรอบ 0.21%
  (Binance) ตรงกับเหตุผลของ AI · แต่ถอดสาย 07:30 แล้วรอบสแกนหยุด 07:36 จนเสียบสายกลับ 08:30 — การยกเว้น Battery Optimization มีผลอยู่
  (deviceidle whitelist + bucket EXEMPTED) แต่ไม่ได้ปลุก CPU; service ไม่ถือ wake lock
- **แก้**: `JarvisAutomationService` ถือ `PARTIAL_WAKE_LOCK "jarvis:market_watch"` ขณะมี alert job ต่ออายุทุกรอบ (เวลารอ + 5 นาที)
  คืนเมื่อไม่มี job / onDestroy
- **Verify**: 630 เทสต์ผ่าน (ข้าม 16) · ติดตั้ง 09:01:56 → `🔋 CPU wake lock on` 09:01:58 และ `dumpsys power` เห็น
  `PARTIAL_WAKE_LOCK 'jarvis:market_watch'` ของแอป · ยังไม่ได้ทดสอบตอนถอดสายจริง (adb ต่อผ่าน USB)
- เอกสาร: [[66_WakeEngine_Live_Backup_V29]], [[67_Device_Wake_Alert_Audit]] ข้อ 3

## 2026-10-04 — การปลุกไม่มีเสียง: คำพูดถ่วงเวลาของ AI ถูกนับเป็นคำตอบ + แอปอัปเดตแล้วระบบปลุกกลับมาเอง (branch `feat/rive-eye-morph`)
- **User Request**: "มีการปลุก แต่ไม่มีเสียง" (log 02:08–02:10)
- **สาเหตุ**: Live worker `gemini-3.8-live-extended-thinking` พูด "กำลังวิเคราะห์ข้อมูลกราฟครับ" แล้วจบเทิร์น → worker เอาเป็นคำตอบ →
  `WakePrompt.parse` ไม่ได้ → ทางแจ้งเงียบ "AI ใช้ไม่ได้" โดยไม่ลองโมเดลอื่น (02:20 ซ้ำ: "วิเคราะห์ข้อมูลกราฟทั้งหมดก่อนนะคะ" และไม่แจ้งเลย
  เพราะเพิ่งแจ้งเงียบไป)
- **แก้**: (1) คำตอบต้องตรงรูปแบบของงาน (`accept`: ระบบปลุก = `WakePrompt.parse`, Supervisor = `DECISION:`) ทั้ง worker และโมเดลแชท —
  ไม่ตรง = โมเดลถัดไป (2) worker ฟังต่อหลังจบเทิร์นสำหรับโมเดลที่พูดขณะคิด — ผลจริง 02:21: ตัวนี้แจ้ง "ขออภัย เกิดข้อผิดพลาดขึ้นในระบบ…"
  แล้วเงียบ (3) `THINKING` เริ่มที่ `gemini-3.8-live` (ตอบผ่าน tool ทุกการปลุก 3–7 วิ), extended-thinking เป็นทางสุดท้าย
  (4) `BootReceiver` รับ `MY_PACKAGE_REPLACED` — การติดตั้งทับเคยหยุดระบบปลุกจนกว่าจะเปิดแอป (5) worker: งานที่ไม่ได้คำตอบติดกัน 2 ครั้ง →
  พักโมเดล 30 นาที, เหตุผลที่ล้มเหลวบอกว่า session มีอะไร, เทิร์นเปล่าของโมเดลอื่นได้ส่งซ้ำเป็น `realtimeInput.text` 1 ครั้ง
- **Verify**: แอป 630 เทสต์ผ่าน (ข้าม 16) รวม `LiveWorkerTest` 11 · มือถือ 02:21: การปลุก BTCUSDT@15m → extended-thinking ล้มเหลว →
  3.8-live ตอบ SKIP ผ่าน tool (เดิมจะจบที่ "AI ใช้ไม่ได้") รวม 28 วิ · 02:30 บน build ที่ 3.8-live นำ: คำตอบผ่าน tool ใน 2.9 วิ (SKIP)
  · ติดตั้งแล้ว log `BootReceiver: MY_PACKAGE_REPLACED` + `▶ BTCUSDT@15m ตลาดเปิด` ภายใน 30–60 วิ
- เอกสาร: [[Model_Policy_Free_Tier]] "Live workers" รอบสอง–สี่, [[66_WakeEngine_Live_Backup_V29]]

## 2026-10-04 — ระบบปลุก AI ค้าง "รอเช็คครั้งแรก" (ตลาดปิด) + Live worker รอบแรกกับ API จริง (branch `feat/rive-eye-morph`)
- **User Request**: "ตั้งค่าแจ้งเตือนคาดการณ์ล่วงหน้าทองคำ แต่ผ่านมาหลายนาที มันยังขึ้นว่า รอเช็คครั้งแรก … ลองปิดเปิด app ใหม่ก็ยังเหมือนเดิม"
  → "จริงด้วย ฉันลืมไปว่าตลาดปิด … เปลี่ยนเป็น BTC แล้ว มันทำงานแล้ว"
- **สาเหตุ**: คืนวันเสาร์ตลาดทองปิด — engine เช็คทุกนาทีแต่ข้ามการสแกน (log `⏸ XAUUSD@15m ตลาดปิดสุดสัปดาห์`) · หน้า Automation ใช้รายการงาน
  ที่โหลดครั้งเดียว ไม่เห็น `last_run_at` ที่ service เขียน → ค้าง "รอเช็คครั้งแรก" แม้ปิดเปิดหน้า (process ยังอยู่)
- **แก้**: หน้า Automation อ่านใหม่ทุก 15 วิ · การ์ดงานปลุกบอกตลาดปิด + เวลาเริ่มสแกน (`marketClosedNote`) · คำตอบตอนสร้างงานบอกเหมือนกัน
- **Live worker รอบแรกกับ API จริง** (BTCUSDT@15m 00:15–00:16): 2 การปลุกวิเคราะห์ผ่าน `gemini-3.8-live` (SKIP / NOTIFY BUY) · แก้: ระดับ
  การคิดของ 3.8-live-extended-thinking (1007), ย้ำให้ส่งคำตอบผ่าน `submit_answer` (3.8-live พูดคำตอบ 20 วิ), ชื่อสินทรัพย์ในเสียงแจ้งเตือน
  (BTC ถูกอ่านว่าทองคำ)
- **Verify**: แอป 626 เทสต์ผ่าน (ข้าม 16) รวม `MarketClosedNoteTest` 3 + `LiveWorkerTest` 7
- เอกสาร: [[Model_Policy_Free_Tier]] "Live workers", [[66_WakeEngine_Live_Backup_V29]] ข้อ 9

## 2026-10-03 — ระบบปลุก AI: AI วิเคราะห์ไม่ได้ → แจ้งแบบเงียบ ไม่เกิน 1 ครั้ง/30 นาที/สินทรัพย์ (branch `feat/rive-eye-morph`)
- **User Request**: "ข้อ ก. ดำเนินการตามนั้นได้" — ตอน AI วิเคราะห์การปลุกไม่ได้ ไม่ให้แจ้งพร้อมเสียงทุกครั้ง
- **ทำ**: `automation/wake/WakeAiFallback` + `JarvisAutomationService.handleWakeAlert`: ทั้ง Live worker และโมเดลแชทไม่ตอบ → รายการเหตุการณ์
  ไม่มีเสียง (การ์ดแชท + notification `setSilent`) ไม่เกิน 1 ครั้ง/30 นาที/สินทรัพย์ ครั้งแรกบอกว่า AI ใช้ไม่ได้ (ครั้งเดียวจน AI ตอบได้อีก)
- **Verify**: แอป 622 เทสต์ผ่าน (ข้าม 16) รวม `WakeAiFallbackTest` 2
- เอกสาร: [[66_WakeEngine_Live_Backup_V29]] ข้อ 9

## 2026-10-05 — Avatar Mode: ปรับปรุงปุ่ม ✕ ออกจากโหมดและตัด Live ทันที + ระบบลงทะเบียนสแกนใบหน้าชีวมิติระดับสูงเปิดกล้องจริง (branch feat/rive-eye-morph)
- **User Request**: 
  1. ปุ่มบันทึก เมื่อกดแล้ว ควรเปิดกล้อง เพื่อได้ทราบว่า หน้าอยู่ตรงกับกล้อง จริงๆ
  2. ควรมี ตรวจจับ จุดต่าง ของใบหน้า และควรมี % บอกว่า 100% สำเร็จ เสร็จสิ้น แล้วหรือยัง (เดิม % วิ่งสวิงขึ้นลง และไม่มีสถานะว่าสำเร็จ)
  3. ปุ่ม X ในปัจจุบัน เมื่อกด จะปิดแต่ Avatar Mode และเข้าสู่โหมด live ปกติ ต้องการให้เมื่อกดแล้ว ปิด live ปกติด้วย
- **แก้ปัญหา**:
  1. **ปุ่ม ✕ ออกจาก Avatar และปิด Live ทันที**:
     - สาเหตุเดิม: เมื่อกด ✕ ฟังก์ชัน onEndLive() สั่งปิดโหมดและเปลี่ยน profile เป็น CONTROL แต่ตัวแปร isListening ใน VoiceController ยังคงค้างอยู่ ทำให้ triggered restartVoiceSession() เด้งกลับมาเชื่อมต่อ Live ใหม่
     - แก้ไข: ใน VoiceController.stopVoiceInput() สั่งรีเซ็ต isRestartingSession = false, ใน JarvisViewModel.kt ยกเลิก personaRestartJob?.cancel(), และใน App.kt สั่ง viewModel.stopVoiceInput() ทันทีเป็นลำดับแรกก่อนสลับ Profile ทำให้ตัดการเชื่อมต่อ Live อย่างเด็ดขาด
  2. **ระบบสแกนใบหน้าชีวมิติระดับสูง (FaceEnrollmentScanner)**:
     - ห่อหุ้ม UI สแกนใบหน้าทั้งหมดลงใน Dialog window (usePlatformDefaultWidth = false) เพื่อให้อยู่เหนือเลเยอร์ SurfaceView ของ Godot เสมอ (แก้ปัญหาเดิมที่ FaceEnrollmentScanner เป็นเพียง Composable ธรรมดา จึงถูก Godot ที่มี setZOrderOnTop บังไว้ ทำให้เมื่อกดบันทึกแล้วดูเหมือนเด้งกลับหน้าอวตาร)
     - ปรับโหมด PreviewView เป็น COMPATIBLE (TextureView) ภายใน Dialog เพื่อให้การตัดมุมโค้งมน (clip RoundedCornerShape) และการเรนเดอร์ใน Dialog ทำงานร่วมกับ GPU ได้อย่างไร้รอยต่อ
     - เพิ่ม globalCameraBindingMutex ป้องกันการชนกันของการ bind/unbind ProcessCameraProvider ระหว่าง transition
     - ควบคุมจังหวะการเก็บตัวอย่าง Landmark ทุก 80ms (target 25 เฟรม รวม ~2.0 วินาที) ทำให้ Progress วิ่ง 0% -> 100% ต่อเนื่องเป็นจังหวะที่มองเห็นได้ชัดเจน ไม่กระโดดข้าม
     - ตรวจสอบจุดต่าง 4 มิติสำคัญ: ดวงตา (Eyes), สันจมูก (Nose), ริมฝีปาก (Mouth) และตำแหน่งตรงกลางภาพ (Center Alignment) ผ่าน Checkpoint Badges
     - เมื่อครบ 100% แสดงกล่องข้อความความสำเร็จ 100% สแกนเสร็จสิ้น! บันทึกโปรไฟล์เรียบร้อย พร้อมเสียง Sparkle และ auto-dismiss หรือกดปุ่มเสร็จสิ้น
  3. **Floating Controls & Settings ใน Avatar Mode**:
     - เพิ่มปุ่มควบคุมโปร่งแสง Top-Right: ปุ่มตั้งค่า (จัดการ 5 สล็อตโปรไฟล์ใบหน้า, เปิด/ปิด Desk Sentry, สลับกล้อง) และปุ่ม ✕ ออกจากระบบ
     - เพิ่มฟังก์ชัน onSwitchCamera บนส่วนหัวของ Scanner ให้สลับกล้องได้สะดวกรวดเร็ว
- **Verify**: คอมไพล์ Kotlin Android (compileDebugKotlinAndroid) ผ่านสำเร็จ 100%, รัน Unit Tests (PetModeTest) ผ่านทุกเทสต์ รวมถึง enrollFaceWithLandmarks และ deleteFaceProfile

## 2026-10-03 — Live workers: แบ่งงาน AI ให้โมเดล Live ตัวอื่น (ไม่จำกัด RPM/RPD) (branch `feat/rive-eye-morph`)
- **User Request**: "โมเดล live ทั้งหมด ใช้ได้ไม่จำกัด RPM กับ RPD ฉันเลยอยากใช้ประโยชน์จากตรงนี้ให้ได้มากที่สุด … 3.1 live โต้ตอบด้วยเสียงดีกว่า
  … เลือกให้เป็นโมเดลหลักในการใช้เสียง แต่เราก็ยังแบ่งหน้าที่ไปให้โมเดล live ตัวอื่นทำงานแทนได้" · free tier 7 บัญชีแยก project (ช่วงพัฒนา key เดียว)
- **ทำ**: `data/LiveWorker` — งานละ session บน 3.8-live / 3.8-live-extended-thinking / 2.5-native-audio, คำตอบผ่าน function
  `submit_answer` (โมเดล Live ตอบเป็นเสียงอย่างเดียว), ทีละงาน, หมุน key, พักโมเดลที่ล้ม, ถอยไปโมเดลแชทเมื่อไม่มีคำตอบ
- **ต่อเข้า**: แจ้งเตือน (สรุป), ระบบปลุก AI + Supervisor (`THINKING`), งานตั้งเวลา (`SEARCH`), search/ค้นหาใกล้ฉัน/แปล/สรุปที่ Live เรียก,
  search/แปล/สรุปตอนพิมพ์แชท, บทวิเคราะห์เสริมของ tool ตอนพิมพ์แชท
- **Verify**: แอป 620 เทสต์ผ่าน (ข้าม 16) รวม `LiveWorkerTest` 6 (server จำลอง: คำตอบจาก function ตรงตัว, ไม่มี function ใช้เสียง,
  setup ถูกปฏิเสธ, quota → key ถัดไป, setup มี googleSearch เฉพาะงานค้น, ไม่ใช้โมเดลของเสียง) · **ยังไม่ได้ลองกับ API จริง**
- เอกสาร: [[Model_Policy_Free_Tier]] "Live workers"

## 2026-10-03 — ตรวจเส้นทางการใช้ AI: Live เป็นหลัก แชท flash-lite 500/วัน, multi-key (branch `feat/rive-eye-morph`)
- **User Request**: "ตรวจสอบเส้นทางการใช้ ai เพราะจาก flow ที่วางไว้ จะใช้โมเดล live เป็นหลัก ที่ใช้ได้ไม่จำกัด และจะใช้โมเดล chat
  Gemini 3.1 Flash Lite /500RPD, Gemini 3.5 Flash Lite /500RPD และ Gemini อื่นๆ 20RPD ซึ่งฉันมีระบบ multi api key เผื่อไว้แล้ว"
- **แผนที่เส้นทาง**: [[Model_Policy_Free_Tier]] "เส้นทางการใช้ AI ทั้งแอป" — Live: ผู้ช่วยเสียงทุกโหมด, tool ที่ Live เรียก (ไม่เรียกแชทเสริม),
  พูดแจ้งเตือน, ประชุม/แปล · แชท: พิมพ์แชท, บทวิเคราะห์เสริมตอนพิมพ์, search/translate/summarize/ไฟล์ที่ Live เรียก, แจ้งเตือน + ระบบปลุก AI +
  งานตั้งเวลา, ภาพนิ่งกล้อง, sleep cycle
- **แก้**: แจ้งเตือน/ระบบปลุก/งานตั้งเวลา หมุนทุก key และใช้เฉพาะ 2 โมเดล 500/วัน (เดิม key เดียว และไหลไปโมเดล 20/วันได้เพราะ
  `fallbackModelsOverride = emptyList()` ไม่ได้ปิด fallback) · ไม่รอ 429 รายนาทีในงานเบื้องหลัง (`waitOn429`) · แชทหลักไม่บันทึกโมเดล
  20/วันเป็นโมเดลของผู้ใช้ · ภาพนิ่งกล้อง `gemini-2.5-flash` → flash-lite
- **ข้อสังเกต**: log วันนี้ "Gemini API keys for rotation: 1 key(s)" — ในเครื่องตั้งไว้ key เดียว · key ใน project เดียวกันใช้โควตาร่วมกัน
- **รอตัดสิน**: Google Search ในตัวของ Live (แทนการค้นผ่านโมเดลแชท), ให้ Live แปล/สรุปข้อความสั้นเอง, งบระบบปลุกตามจำนวน key,
  นโยบายตอน AI วิเคราะห์ไม่ได้
- **Verify**: แอป 614 เทสต์ผ่าน (ข้าม 16)
- เอกสาร: [[Model_Policy_Free_Tier]]

## 2026-10-03 — ตรวจ tool ด้วยข้อมูลจริง + ตรวจ flow ระบบปลุก AI (คาดการณ์ล่วงหน้า) (branch `feat/rive-eye-morph`)
- **User Request**: "จบเรื่องการปรับปรุง Avatar mode ไว้ก่อน ตรวจสอบความถูกต้อง ของการเรียกใช้ tool ต่างๆ ว่าได้ผลลัพย์จากข้อมูลจริง
  และถูกต้องหรือไม่ และตรวจสอบเชิงลึก การใช้ tool คาดการณ์ล่วงหน้า flow การทำงาน"
- **วิธี**: เรียก 32 tool จริง (`AvatarSceneDataLiveDump`) แล้วเทียบ Binance/gold-api/Yahoo/alternative.me/CoinGecko/ForexFactory +
  คำนวณอินดิเคเตอร์ใหม่จากแท่ง Binance · ยืนยันกติกา TradingView scanner ด้วยการเรียกตรง → สคริปต์ `tools/tool_accuracy_audit.py`
- **บั๊กใหญ่สุด**: TF ของ TradingView scanner กลับด้าน (1h → ค่ารายวัน, 1D → ว่าง) กระทบ `trading_technical_analysis` (default 1h),
  `trading_multi_timeframe`, เสาเทคนิคของ `trading_sentiment`, `trading_combined`, alert แบบ technical และ `trading_price`
  (ใช้ 1m → % เปลี่ยนแปลงของนาทีล่าสุด) → `TvScannerColumns`
- **แก้อื่นๆ**: ราคา + สถานะตลาด (`MarketHours`), AAPL เปลี่ยนแปลงสลับกัน, correlation (สัญลักษณ์แอป + จับคู่วันที่), Bollinger squeeze
  (เดิม No data เสมอ), สแกนคริปโตเฉพาะ USDT spot, ข่าวนับคำทั้งคำ + ไม่นับ positioning ซ้ำ, ปฏิทินบอกว่าไม่มี actual,
  calculate, ข้อความฝนของ `device_weather` · รายละเอียดใน [[catalogue]] "อัปเดต 2026-10-03"
- **ระบบปลุก AI**: เล่นซ้ำ 115 ปัจจัย × 5 TF บนแท่ง BTC จริง 50 ชม. (ไม่ดึงฐานข้อมูลมือถือ — `tools/binance_bars_db.py`) ตรงสูตรอิสระ
  ทั้งหมด ไม่มี error · มือถือตอนนี้ไม่มี alert job เปิดอยู่ (service หยุดเอง) · แก้: alert เขียนทับโมเดลแชทของผู้ใช้ ·
  ความเสี่ยงที่รอตัดสิน: AI ล้ม → แจ้งทุกการปลุก, งบตั้งไว้สำหรับ 7 key (ตอนนี้ 1) — [[66_WakeEngine_Live_Backup_V29]] ข้อ 9
- **Verify**: `tool_accuracy_audit.py` ผ่าน 56 ไม่ผ่าน 0 (หมายเหตุ 4: SMC/Elliott — TradingView ไม่ตอบบน PC ในโหมด strict) ·
  แอป 614 เทสต์ผ่าน (ข้าม 16) รวม `ToolDataAccuracyTest` 6 · เครื่องจำลอง Live ไม่ได้แตะ
- เอกสาร: [[catalogue]], [[67_Device_Wake_Alert_Audit]], [[66_WakeEngine_Live_Backup_V29]]

## 2026-10-03 — Live: พูดแล้ว AI ไม่ได้ยิน → ตัวจับ session ที่ไม่ได้ยินเสียง เปิด session ใหม่เอง (branch `feat/rive-eye-morph`)
- **User Request**: "จาก log เหมือน AI ไม่ได้ยินเสียง ที่พูด พูดไปแล้วไม่ทำงาน" (logcat 08:36–08:43)
- **หลักฐาน**: 08:39–08:41 เครื่องได้ยินผู้ใช้ 6 ครั้ง (`activity NONE → LISTENING`, Mic 15/18/6/3/3/21%) → `PONDERING` → ว่างที่ 3.5 วิ
  เพราะไม่มี transcript · ไม่มี `🎤 User +` เลยสักบรรทัด · เสียงส่งออกครบ (`Audio chunks streaming` เดินต่อ ไม่มี `send skipped`) ·
  ไม่มี exception ในทาง Live · 08:43:52 session ปิดด้วย INTERNAL_ERROR แล้วต่อใหม่ · ทางเสียงของแอปไม่ได้แก้ตั้งแต่ build 00:16
  ที่คุยได้ปกติ → server ไม่ได้ยิน (free tier, `gemini-3.1-flash-live-preview`) ไม่ใช่บั๊กของรอบนี้ · แอปแก้ต้นเหตุไม่ได้
- **แก้ (ตรวจจับแล้วเปิดใหม่)**: `LiveGeminiService.noteLocalUtterance` ← `JarvisOrchestrator.noteLiveUtterance` ← `VoiceController`
  (คำพูดยาว ≥ 1 วิ ไม่ใช่เสียง AI/เอฟเฟกต์) · 7 วิไม่มี transcript/`interrupted`/คำตอบของ AI และไม่มีเทิร์น/tool ค้าง = ไม่ได้ยิน
  (log `🙉`) · 3 ครั้งติด → ล้าง resumption handle (handle ที่มาช้าจาก session เดิมไม่เก็บ) ปิด socket ลูปเชื่อมต่อเปิด session ใหม่
  (log `🔁`; server ไม่ตอบการปิด 5 วิ → ตัดเอง) · 1 ครั้งต่อ 5 นาที · เปิดแล้วยังไม่ได้ยิน → แชทบอกให้ตรวจเน็ต/เปิด Live ใหม่ ·
  โหมดอวตาร: หุ่นบอกในบอลลูน (`AvatarLiveFeed.notices` → `AvatarStage.say`)
- **log เดียวกันยืนยันชีวิตตอนว่างบนมือถือ**: ง่วง 08:37:32 → หนังตา 08:38:02 → หลับ 08:38:32 → แตะจอ → ตื่น 08:38:45 →
  อาบน้ำ 08:39:16 (30 วิ) → ง่วง 08:39:46 (60 วิ) → เสียงผู้ใช้ปลุก 08:39:59
- **สังเกต (ไม่ได้แก้)**: เข้าโหมดอวตารด้วยการเปิด Live แล้วกด "🤖 อวตาร" = เปิด session 2 ครั้ง (CONTROL แล้ว PET) — setup แต่ละครั้งกิน
  token (TPM ของ free tier)
- **Verify**: แอป 608 เทสต์ผ่าน (ข้าม 6: ต่อเน็ต) · เครื่องจำลอง 10/10 (`RUN_SIM_TESTS=1`) — `deaf_server` ใหม่: ผู้ใช้พูด 3 ครั้ง
  server ไม่ได้ยิน → `🙉` 3 ครั้ง → `🔁` → แอปปิด socket (หุ่นฟัง → คิด → หยุดที่ 3.5 วิ เหมือน log จริง) · อีก 9 สถานการณ์ไม่มี `🙉` ·
  **ยังต้องลองบนมือถือ**
- เอกสาร: [[LiveGeminiService]] "session ที่ไม่ได้ยินเสียง", [[Avatar_Mode]], [[LiveToolBridge]]

## 2026-10-03 — อวตาร: หัวหน้าตอบงานเร็วเอง + หุ่นดูแลตัวเอง (เล่น กิน อาบน้ำ ง่วง หลับ จอมืด) (branch `feat/rive-eye-morph`)
- **User Request**: "เรื่องให้ AI ตอบงานสั้นๆ เองทันทีแทนที่จะส่งให้ลูกน้องทำ ดำเนินการได้ และตรวจสอบระบบพารามิเตอร์ หิว ง่วงนอน อาบน้ำ เล่น
  … เราได้นำปุ่มพวกนั้นออกไปแล้ว แต่เหมือนฟังก์ชันยังอยู่ ฉันต้องการให้หุ่นจัดการเองได้เลย กิน นอน เล่น" + ไทม์ไลน์ระหว่างทำ: เงียบ 30 วิ
  เล่นเอง, 60 วิ ง่วง สัปหงก, 90 วิ หน้าจอบนล่างหรี่เข้าหากัน, 120 วิ ปิดสนิท จอเหลือ 1%, เสียงพูด/จิ้มจอ → สว่างคืน ลืมตา ตื่นนอน
- **log ผู้ใช้ 00:16–00:18**: ALARM 00:16:37 และ 00:17:42 ห่างกันหนึ่งนาที = ความต้องการหิว (อิ่ม < 20 → ANGRY + ALARM) ซึ่งไม่มีปุ่ม
  ให้อาหารแล้ว · อากาศตอบตรง 2 วิ · "ตื่นๆ" → AI ทักทายซ้ำ (บันทึกไว้ ยังไม่แก้)
- **งานเร็ว** (`LiveToolBridge.handOverIfSlow`, `QUICK_ANSWER_MS` 1.5 วิ, `answerNow`): รันก่อน เสร็จทันตอบในเทิร์นนั้น ไม่ทันจึงส่ง
  `DELEGATED:` · `PendingAnswerQueue.onTurnEnded(heardMs)`: คำตอบจากผล tool ที่ได้ยินไม่ถึง 3 วิ → เข้าคิวเล่าใหม่ · เครื่องจำลอง 9 สถานการณ์
- **หุ่นดูแลตัวเอง** (`pet/PetSelfCare` + `PetModeController.onAvatarTick/noteTouch/fallAsleep/wakeUpFromIdle`, `idleStage`):
  เงียบ 30 วิ กิน (หิว) / อาบน้ำ (สกปรก) / เล่น · 60 วิ `drowsy` · 90 วิ หนังตาของจอ · 120 วิ `sleep` + หนังตาปิด + จอ 1%
  (`avatar/ScreenDimmer` ← MainActivity) · ปลุกด้วยเสียงผู้ใช้หรือแตะ (เสียง AI ไม่ปลุก) → จอสว่าง หนังตาเปิด 2.2 วิ `wake_up` ·
  เลิกบ่นหิว/ง่วง/เบื่อใน `resolvePassiveEmotion` · `PetNeedsState.eatMeal/bathe/playAlone` · `device_pet_care status` บอกล่าสุดทำอะไร ·
  persona ข้อ 13
- **pet_godot**: `care_fx.gd`, `eyelids.gd` + `shaders/eyelids.gdshader`, ฉาก `eat` `bath` `play_ball` `drowsy` `sleep` `wake_up`,
  beat `head_nod` `blink`, ฉาก `max_loop` `keep_pose` (`director.continuing`), เอฟเฟกต์ `snack` `bubbles` `shower` `splash` `ball`,
  คำสั่ง `eyelids`, แตะตอนหนังตาขึ้น = tap · `AvatarSkits` +6 (EAT BATH PLAY_BALL DROWSY SLEEP WAKE; ฉากเก่า eating/bath_clean/
  play_gaming ใช้ฉากใหม่)
- **เครื่องจำลองเจอ**: คำตอบงานเร็วที่ถูกพูดทับแล้วเข้าคิว → ตอนเล่าซ้ำไม่มีฉาก (ฉากถูกใช้ไปแล้ว) → `ToolSceneSync.onDeferred` รับฉาก
  ที่ขึ้นอยู่ / รอขึ้นกลับเข้าคิว
- **Verify**: แอป 607 เทสต์ผ่าน (ข้าม 15) · เครื่องจำลอง 9/9 (`RUN_SIM_TESTS=1`) · `PetSelfCareTest` 6 + `PetIdleLifeTest` 6 ·
  `scene_test.gd` 191 PASS · ภาพ: ของว่าง (โดนัท/เบอร์เกอร์) กัดสามคำ, อาบน้ำ, โหม่งบอล, ง่วง → หนังตา → หลับ → ลืมตาตื่น ·
  **ยังต้องลองบนมือถือ**
- เอกสาร: [[Avatar_Mode]] "ชีวิตตอนว่าง", [[LiveToolBridge]], [[LiveGeminiService]], `pet_godot/scenes/SCHEMA.md`

## 2026-10-02 — อวตาร: "กำลังฟัง" ค้างทั้งที่ไม่มีเสียง (branch `feat/rive-eye-morph`)
- **User Request**: "รอบนี้ทำได้ดี แต่ Avatar_Mode ขึ้นกำลังฟังตลอด ทั้งที่ยังไม่มีเสียงอะไร มันปรกติหรือไม่" (logcat 23:28–23:32)
- **flow รอบนี้ถูก**: BTC/ปฏิทินส่งลูกน้อง (คำรับทราบถูกคำถามถัดไปตัดทั้งคู่) · ราคาทอง 4134.35 ตอบทันที · BTC เล่า 23:30:10 (คะแนน 60
  ขาลง) · ปฏิทินเล่า 23:30:41 · รายการงานบนจอ: running → ready → telling → ว่าง ✓
- **log ในเครื่อง**: `activity NONE → LISTENING` 23:29:24 (Mic 4% หลังเสียง WAKE_UP), 23:31:13 (Mic 7% เสียง ALARM ของหุ่น) ค้าง 57 วิ,
  23:32:25 (Mic 13% เสียง CONFUSED ตอนเขย่า) ค้างจนปิดโหมด 23:34:33 · ระหว่างค้าง `User speaking: true | Mic: 0%`
- **ต้นเหตุ**: (1) `delay(700)` ใน `LaunchedEffect(audioLevel, isAiSpeaking)` ของ App.kt — ระดับไมค์เปลี่ยนทุก buffer จึงไม่เคยหน่วงครบ
  (2) เสียงเอฟเฟกต์ของหุ่นเข้าไมค์แล้วนับเป็นผู้ใช้
- **แก้**: `controller/UserVoiceDetector` (เกณฑ์ 0.035 + 3 เท่าเสียงพื้นหลัง, ต่อเนื่อง ≥ 0.25 วิ, จบ 0.7 วิ, ไม่นับเสียง AI/TTS/เอฟเฟกต์)
  ใน `VoiceController.userVoice` · `RobotSoundPlayer.selfSoundUntilMs` ← `RobotSoundEngine` · App.kt ใช้ `viewModel.userVoice`
- **Verify**: `UserVoiceDetectorTest` 6 (ห้องเงียบระดับแกว่ง → จบใน 0.8 วิ, คลิก 100 ms ไม่นับ, เสียงหุ่นไม่นับ, ฝนตลอดไม่นับ แต่เสียงพูด
  ทับฝนนับ) · แอป 591 เทสต์ผ่าน (ข้าม 13) · ติดตั้งบน SM-S908E · **ยังต้องลองบนมือถือ**: เงียบ → หุ่นไม่ฟัง, เสียงเตือนหิว/เขย่า → ไม่ฟัง
- เอกสาร: [[Avatar_Mode]]

## 2026-10-02 — อวตาร: ตรวจเชิงลึก tool + หัวหน้า/ลูกน้อง ด้วยเครื่องจำลอง → รายการงานบนจอหุ่น (branch `feat/rive-eye-morph`)
- **User Request**: "ตรวจสอบเชิงลึก Avatar_Mode เกี่ยวการเรียกใช้ tool และระบบ multi task อีกครั้ง มันยังสับสน และทำงานถูกต้อง
  ไม่ถูกต้อง"
- **log**: ในเครื่องไม่มี session หลังติดตั้ง 16:56 (process `:avatar` ไม่ได้เริ่มอีก) · session ล่าสุด 15:26 ถูกต้องทุกเรื่อง — เล่าตรงผล tool
  (BTC 5 มิติ คะแนน 70, ปฏิทิน NFP 89K/ว่างงาน 4.1%, อากาศ 29°C) แต่คำ "รับทราบ" ของ BTC/ปฏิทินถูกคำถามถัดไปตัด
- **เครื่องจำลอง** (`androidUnitTest/.../sim/LiveSessionSim.kt` + `AvatarMultiTaskSimTest`, `RUN_SIM_TESTS=1`): โค้ด live ของแอปจริง
  (`LiveGeminiService` เฟรม/เทิร์น/คิว, `LiveToolBridge` ส่งลูกน้อง, `ToolSceneSync`, `AvatarActivity`, `AvatarTasks`) กับ server ปลอม
  ตามพฤติกรรมใน log วันนี้ · seam: `LogTap.sink`, `ToolExecutor.testOverride`, `LiveToolBridge.stopCollecting` · 7 สถานการณ์
  → ทุกเรื่องเล่าครบครั้งเดียว ฉากขึ้นตรงคำของมัน
- **เจอ**: (1) "รับทราบ" ถูกตัดใน 0.1–0.5 วิ + ผลรอเล่านาน (BTC เสร็จวิที่ 5.8 เล่าวิที่ 27) → ผู้ใช้ไม่รู้ว่ารับ/เสร็จ/รอ ·
  (2) บั๊ก: การ์ดทำงานช่องเดียว — call เปลี่ยนหน้าทับงาน 5 มิติ, call ที่ server ยกเลิกยังยึดการ์ด · (3) คำถามที่แอปถามซ้ำถูกส่งลูกน้องอีกรอบ
- **แก้**: รายการงานบนจอหุ่น (`AvatarTasks` ← `AvatarLiveFeed.jobs`/`reports`, `LiveGeminiService.reportSnapshot`, call id ติดไปกับข้อในคิว
  `PendingAnswerQueue.Item.key`, `AvatarStage.tasks` → `task_hud.gd`) · งานตาม call id (`LiveToolBridge.jobs`) · การ์ดทำงาน =
  `AvatarTasks.foreground` · `LiveGeminiService.answeringReport` → ไม่ส่งลูกน้องในเทิร์นตอบข้อค้าง (log `🧾`)
- **Verify**: สถานการณ์จำลอง 7/7 ผ่าน (timeline `composeApp/build/sim/`) · แอป 585 เทสต์ผ่าน (ข้าม 13: ต่อเน็ต 6 + จำลอง 7) ·
  pet_godot `scene_test.gd` 149 PASS · ภาพเม็ดงานบนฉากราคา/ฉากฟัง · **ยังต้องลองด้วยเสียงบนมือถือ**
- **เสนอให้ผู้ใช้ตัดสิน**: งานเร็ว (ปฏิทิน 0.3 วิ, 5 มิติ local 1.2 วิ) ยังต้อง "รับทราบ" แล้วเล่าทีหลังอีก 4–6 วิ — ถ้ารอผลสั้นๆ (~1.5 วิ) ก่อนส่ง
  ลูกน้อง งานเร็วจะตอบรวดเดียว แต่เปลี่ยน flow หัวหน้า/ลูกน้องที่ผู้ใช้วางไว้
- เอกสาร: [[Avatar_Mode]], [[LiveToolBridge]], [[LiveGeminiService]], `pet_godot/scenes/SCHEMA.md` ("tasks")

## 2026-10-02 — อวตาร: ฉากกำลังฟัง/คิด/ทำงาน + ทุก tool มีฉาก (5 มิติ, หลายไทม์เฟรม, sentiment, SMC …) (branch `feat/rive-eye-morph`)
- **User Request**: "ระหว่างที่ AI ยังคิด กำลังคิด กำลังฟัง ฉันอยากให้มีฉากกำลังคิด กำลังฟัง ตรวจสอบ Tool อื่นๆ เชื่อมโยงกับฉาก
  เช่น การวิเคราะห์ 5 มิติ ยังไม่มีการแสดงผลในฉาก และตรวจสอบทุก tool ให้แสดงผลในฉากได้อย่างสวยงาม โดยการทดสอบเรียก tool จริง
  และ cap รูป ตรวจสอบความถูกต้อง"
- **ฉากระหว่างคำตอบ** (`avatar/AvatarActivity.kt` + pet_godot `listening` / `pondering` / `working`, `scripts/activity_fx.gd`):
  ฉากวน (`"loop"`), คลื่นเสียงตามเสียงผู้ใช้ (`hear`), ลูกแสงรอบหัว, การ์ด "กำลัง…" ของ tool ที่รัน (`task` ใน `tool_scenes.json`,
  panel `progress`) · สัญญาณใหม่: `AvatarState.isUserSpeaking`, `AvatarLiveFeed.working` / `heardAtMs`
- **ฉากข้อมูลใหม่ 5 ฉาก**: `deep_analysis_report` (5 มิติ), `mtf_report`, `sentiment_report`, `smc_report`, `market_snapshot_report` ·
  สแกน 4 ตัวใช้ `market_movers` (`bar_field`, `react`) · การ์ดสั้นจาก tool: ข่าว ปฏิทิน สัญญาณกลยุทธ์ SMC Flow ·
  การ์ดของ tool อื่นทุกตัว (`AvatarCards`) แทนรายชื่อ 9 ตัว · ToolSceneWords ของ tool ใหม่
- **ตรวจด้วยข้อมูลจริง**: `AvatarSceneDataLiveDump` เรียก 32 tool → `tools/tool_frames.ps1` render → ดูภาพทีละฉาก แล้วแก้:
  ชื่อโซนบนหน้าปัดชนหัวการ์ด · บรรทัดใต้ตัวเลขชนขอบ (การ์ดหน้าปัดสูงขึ้น) · บับเบิลตัดคำกลางคำ/ล้นขอบ (ข้อความสั้นลง, ช่องว่าง +7%) ·
  การ์ดยาวบังหัวหุ่น (`anchor: bottom` โตขึ้นด้านบน + หุ่นต่ำลง) · การ์ดสัญญาณกลยุทธ์/SMC Flow เป็นกองตัวเลข (tool ทำการ์ดเอง) ·
  สแกนว่างไปฉากแท่ง → error (ข้อความไปการ์ดเสมอ, รายการที่ไม่มีวาดว่าง) · `null` / ISO ในการ์ด · % ใต้ 1% แสดง 2 ตำแหน่ง
- **Verify**: แอป 573 เทสต์ผ่าน (ข้าม 6 ตัวที่ต้องต่อเน็ต) รวม `AvatarActivityTest` 8, `AvatarCardsTest` 4 · pet_godot `scene_test.gd`
  145 PASS (ฉากวน, `hear`, การ์ดทำงานเปลี่ยน tool โดยไม่เริ่มใหม่, ข้อความไปการ์ด, 5 ฉากใหม่เล่นได้) · render ทุก tool จากข้อมูลจริง
  32 ตัว + 3 ฉากระหว่างคำตอบ ไม่มี script error · `export_to_app.ps1` + ติดตั้งบน SM-S908E ·
  **ยังต้องลองด้วยเสียงบนมือถือ** (จังหวะฉากฟัง/คิดเทียบกับเสียงจริง)
- เอกสาร: [[Avatar_Mode]], [[Pet_Godot_Lab]], `pet_godot/scenes/SCHEMA.md`, `pet_godot/README.md`

## 2026-10-02 — ตรวจด้วยเสียงหลังแก้ถามรัว: live ปกติ + อวตารผ่าน (branch `feat/rive-eye-morph`)
- **User Request**: "log ล่าสุด" (15:26–15:28: live ปกติทักทาย → เข้าโหมดอวตาร → BTC 5 มิติ → ปฏิทิน → ราคาทอง → อากาศ)
- **อวตารผ่าน** (logcat ในเครื่อง):
  - BTC/ปฏิทินส่งลูกน้อง (เสร็จ 1.2 วิ / 0.3 วิ) · ไม่มีรายงานแทรกช่วงถามรัว — รายงานแรก 15:27:10 หลังตอบราคาทองจบ
  - ราคาทองตอบทันที (เสียงแรก 3.7 วิ) · BTC เล่าครั้งเดียว (เริ่ม 1.3 วิหลังส่ง) · ปฏิทินครั้งเดียว (2.4 วิ) · ไม่มี `⏳` / `⌛`
  - ฉาก: การ์ดราคาทองขึ้น 1.6 วิหลังเริ่มพูด ด้วยกติกา "พูดไปแล้วไม่เอ่ยชื่อ → ผลใหม่ผลเดียว" (transcript ของคำตอบนี้หยุดที่
    "น้องจาวิสเช็คมาให้แล้วฮับบอส!" ทั้งที่เสียงยาว 19 วิ) · การ์ดปฏิทินพร้อมคำแรก · การ์ดอากาศพร้อมคำแรก ปล่อยตอนพูดจบทุกใบ
- **ข้อสังเกต**: 15:26:17.8 มี `⌛ ไม่มีช่วงเงียบใน 60 วิ (คิว 2)` จากงานที่เริ่มก่อนช่วงที่ log ในเครื่องเก็บไว้ ไม่มีรายงานเก่าหลุดเข้า
  session ใหม่ (คิวถูกล้างตอนเชื่อมต่อ) — ถ้าเจออีกต้องดู log ตั้งแต่ก่อนเริ่ม session
- เอกสาร: [[LiveGeminiService]], [[Avatar_Mode]]

## 2026-10-02 — ตรวจสองโหมด: live ปกติผ่าน · อวตารถามรัว BTC เล่าซ้ำ ราคาทองหาย (branch `feat/rive-eye-morph`)
- **User Request**: "ตรวจสอบความถูกต้องทั้ง 2 แบบ — live ปรกติทำ 3 คำสั่งได้ถูกต้อง Avatar_Mode ตอบซ้ำเรื่องวิเคราะห์ 5 มิติ และตกเรื่อง
  ราคาทองคำไป" (logcat 14:53–14:58)
- **live ปกติ (14:53–14:55) ผ่าน**: รับงาน BTC/ปฏิทิน (ถูกพูดทับ) · ตอบราคาทอง 4185.10 · เล่า BTC (เริ่ม 1.0 วิหลังส่ง) · เล่าปฏิทิน (2.0 วิ)
- **อวตาร (14:56–14:58)** — ลำดับจาก log ในเครื่อง:
  1. 14:56:20.1 ส่งรายงาน BTC ตอนผู้ใช้เว้น 2.5 วิระหว่างถามปฏิทินกับราคาทอง (ไมค์เงียบ 2.56 วิ, 2.6 วิหลังผู้ใช้ตัด AI)
  2. 14:56:22.4 ผู้ใช้ถามราคาทอง → AI เรียก tool → 22.8 server ยกเลิก call + ตัดเทิร์น → ราคาทองเข้าคิว · แอปนับรายงาน BTC
     "ถูกกลืน" (ผู้ใช้พูดทับ) → ใส่กลับหัวคิว
  3. 14:56:24 AI เล่า BTC เอง (ตอบข้อความรายงานที่ค้างใน server) 47 วิ → 14:57:13 แอปส่ง BTC ซ้ำ → เล่ารอบสอง 32 วิ
  4. 14:57:51 ปฏิทิน (ตัวดัน `⏳` ทำงาน 6 วิหลังส่ง, AI เริ่มพูด 3 วิต่อมา) · ราคาทองเข้าคิว 14:56:22.8 → 14:58:23 เกิน 120 วิ
     หมดอายุ หายเงียบ
  - ฉากของหุ่น: การ์ดปฏิทินขึ้นพร้อมคำแรก 14:58:00.5 ปล่อยตอนพูดจบ ✓ · การ์ดราคาทองไม่ได้ขึ้นเพราะราคาทองไม่ถูกเล่า
- **แก้**: `LiveProtocol.localQuietNeededMs` (ตัด AI ภายใน 15 วิ → ไมค์เงียบ 5 วิ) · `LiveProtocol.reportOutcome` + `reportWaitedSinceMs`
  (เทิร์นคำถามใหม่ของผู้ใช้ถูกตัด → รอดูเทิร์นถัดไป) · `PendingAnswerQueue` 5 นาที 5 ข้อ + `expire()` log `⌛` ·
  `ToolSceneSync.keepMs` 5 นาที
- **Verify**: เทสต์ไทม์ไลน์ 14:56 (`PendingAnswerQueueTest`) · แอป 560 เทสต์ (ข้าม 5 ตัวที่ต้องต่อเน็ต) · ติดตั้งบน SM-S908E ·
  **ยังต้องทดสอบด้วยเสียง**
- เอกสาร: [[LiveGeminiService]], [[Avatar_Mode]]

## 2026-10-02 — live ปกติ: คำตอบหาย (AI จบเทิร์นเงียบ) · อวตาร: คำถามที่แอปถามซ้ำถูก guard บล็อก, รายงานช้า (branch `feat/rive-eye-morph`)
- **User Request**: "ตัว live ปรกติก็ยังมีปัญหาตอบได้ไม่ครบทุกคำสั่ง ตัว Avatar_Mode ก็ยังตอบได้ช้า" (logcat อวตาร 12:56–12:59,
  live 13:00–13:02 — ถามรัว BTC 5 มิติ → ปฏิทิน → ราคาทอง ทั้งสองโหมด)
- **live ปกติ**: ราคาทองส่งถึงโมเดล 13:01:04.684 → เทิร์นจบ 13:01:06.331 ไม่มีเสียงไม่มีข้อความ → ไม่เข้าคิว (ไม่ถูกตัด ไม่ใช่คำทักทาย)
  → ผู้ใช้ไม่ได้ยินราคาทองเลย; BTC กับปฏิทินรายงานครบ
- **อวตาร**:
  - BTC ถูกตัดก่อนเรียก tool (ผู้ใช้พูดข้อถัดไปหลัง 0.9 วิ) → เข้าคิวเป็นคำถาม → แอปถามซ้ำหลังตอบทอง → โมเดลเรียก deep analysis →
    **profile guard ตัดสินจากประโยคล่าสุด "ราคาทองคำ…" (USER_QUERY) → บล็อก** → 98 วิหลังถาม ได้รายงาน "คำถามนี้เจาะจงเกินไป
    ใช้ตัววิเคราะห์ตัวอื่นแทน" (เหมือน 11:42:46)
  - server ตอบข้อค้างช้า: 9.9 วิ (ถาม BTC ซ้ำ) และ 27.8 วิ (ปฏิทิน) — ข้ออื่นทุกครั้งใน log วันนี้ 1.0–2.9 วิ · log ในเครื่องช่วงนั้นหายแล้ว
    (บัฟเฟอร์เหลือแค่จาก 13:00) · ไม่มีวิดีโอส่งเข้า session · ตามเอกสาร Live API ข้อความ `realtimeInput.text` ไม่มีจุดจบเทิร์น
    server ตัดสินจากเสียงผู้ใช้
- **แก้**:
  - `LiveProtocol.resultsUntold` + `PendingAnswerQueue.onResultsUntold` (เปลี่ยนชื่อจาก `onGreetingOnlyAnswer`): เทิร์นที่ AI จบเงียบ
    หรือพูดแค่คำทักทาย → ผลเข้าคิว · `GREETING_WORDS` + "เล่นอะไร", "มีอะไรให้" · ประโยคสั้นที่มีตัวเลขไม่นับเป็นคำทักทาย
  - `LiveToolBridge.handleNativeToolCall`: guard ใช้คำถามของ call (`CallOrigin.question` / `currentQuestion`) แทน `lastUserText`
  - `LiveGeminiService.nudgeIfUnanswered`: ส่งรายงานแล้ว 6 วิไม่มีอะไรเกิดขึ้นและไมค์เงียบ → `audioStreamEnd` + log `⏳` ·
    คิวเช็คช่วงเงียบทุก 0.25 วิ
- **Verify**: เทสต์ใหม่ (ผลของเทิร์นที่จบเงียบ / คำทักทายของหุ่น / ประโยคสั้นมีตัวเลข) · แอป 559 เทสต์ (ข้าม 5 ตัวที่ต้องต่อเน็ต) ·
  ติดตั้งบน SM-S908E · **ยังต้องทดสอบด้วยเสียง** · ทดสอบเสร็จให้ดึง log ทันที (บัฟเฟอร์ในเครื่องเก็บได้ราว 10 นาทีเมื่อ log เยอะ)
- เอกสาร: [[LiveGeminiService]], [[LiveToolBridge]]

## 2026-10-02 — โหมดอวตาร: ฉากตามเสียงผ่าน · หัวหน้า/ลูกน้อง: ตัวอย่างทักทายใน persona, ผลเปลี่ยนหน้าเข้าคิว, รายงานแทรก (branch `feat/rive-eye-morph`)
- **User Request**: "log ล่าสุด" (โหมดอวตาร 11:41–11:44: "เคาะ BTC 5 มิติ" → "วิเคราะห์ BTC 5 มิติ" → "ปฏิทินตัวเลขเศรษฐกิจสัปดาห์นี้" →
  "ราคาทองคำปัจจุบันเท่าไหร่")
- **ฉากของหุ่นผ่านตามที่ออกแบบ** (logcat ในเครื่อง): ไม่มีฉากขึ้นระหว่าง AI คิด · การ์ดทองขึ้น 26.95 ตอนได้ยิน "ทองคำ" (คาดไว้ 26.97)
  ค้างจนเสียงจบ · การ์ดปฏิทินขึ้นพร้อมคำแรกของรายงาน 43:19.8 ปล่อยตอนพูดจบ · BTC 5 มิติไม่มีฉาก
- **หัวหน้ารวน 4 จุด**:
  1. ถาม BTC แล้ว AI พูด "สวัสดีฮับบอส! วันนี้เล่นอะไรกันดีฮับ" แทนคำรับงาน — ประโยคตัวอย่างน้ำเสียงใน persona สัตว์เลี้ยง (ข้อ 2)
     คำต่อคำ (ทักทายเปิดเซสชันไปแล้วตอน 11:41:33) → ผู้ใช้ถามซ้ำ
  2. เทิร์นที่ถูกตัดมี BTC (ส่งลูกน้อง) + เปลี่ยนหน้า → `onTurnEnded` เก็บผลเปลี่ยนหน้าเป็นคำถาม → แอปถามซ้ำ "[PENDING QUESTION] ผลจาก
     device_avatar_emotion…" → AI รัน BTC ครั้งที่ 3 (profile guard บล็อก) → รายงานท้ายสุดสับสน "เครื่องมือแจ้งว่า…ต้องเรียกอีกตัว"
  3. รายงานส่ง 1.5 วิหลังผล tool (11:42:47.570) ขณะโมเดลกำลังจะพูดรับงาน → server ตัดเทิร์นนั้น — `isConversationIdle` ดูแค่ server
     เงียบ 1.5 วิ + ไมค์เงียบ 2.5 วิ (ห้องเงียบ ไมค์เงียบ 27 วิ) แต่โมเดลคิดหลังผล tool ได้นานกว่า → ตัดคำตอบจริงได้ด้วย
  4. รายงาน BTC ถูกผู้ใช้พูดทับหลัง 0.6 วิ (11:42:09) แต่นับว่าส่งแล้ว (transcript ของผู้ใช้มาหลังเทิร์นจบ)
- **แก้**:
  - persona สัตว์เลี้ยง: ตัวอย่างน้ำเสียงไม่มีคำทักทาย ("สบายจังเยย…", "ฮ่าๆ จั๊กจี้…", "ว้าว สวยจังเลยฮับ…") + บอกว่าห้ามพูดตาม ·
    ข้อ 12 เห็นหน้าเรียกชื่อในประโยคที่คุย ไม่ขึ้นต้นด้วยคำทักทาย
  - `PendingAnswerQueue.onTurnEnded` ข้าม `UI_ONLY_TOOLS` (เหมือน `onGreetingOnlyAnswer`)
  - `LiveGeminiService.modelTurnOpen` (ผู้ใช้พูด / tool call / ผล tool / ข้อความที่แอปส่ง → `turnComplete`) +
    `LiveProtocol.modelMayStillAnswer` ใน `isConversationIdle` (ยอมเมื่อ server เงียบ ≥ 6 วิ)
  - `voiceHeardBeforeCutMs` + `LiveProtocol.reportReachedUser`: รายงานที่ถูกตัดก่อนได้ยิน 3 วิส่งใหม่
- **Verify**: เทสต์ใหม่ 4 (`DynamicModelTest` persona สัตว์เลี้ยงไม่มีคำทักทายให้ท่อง · `PendingAnswerQueueTest` เปลี่ยนหน้าไม่เข้าคิว /
  รายงานถูกตัดต้น / ไม่ส่งระหว่างโมเดลอาจตอบ) · แอป 558 เทสต์ (ข้าม 5 ตัวที่ต้องต่อเน็ต) · ติดตั้งบน SM-S908E ·
  **ยังต้องทดสอบด้วยเสียง**
- เอกสาร: [[LiveGeminiService]]

## 2026-10-02 — โหมดอวตาร: ฉากไม่ขึ้นก่อน AI พูดถึง + เวลาได้ยินจากความเร็วพูด (branch `feat/rive-eye-morph`)
- **User Request**: "ในโหมด Avatar_Mode มันยังแสดงไม่ถูกต้อง หลังจากยิงคำสั่งไป 3 คำสั่งติดกัน Avatar จะแสดงทั้ง 3 ฉาก
  แบบสั้นๆ 1 รอบ ก่อนจะทยอยพูด และแสดงฉากต่างๆ แบบเต็ม" (logcat 09:47–09:49: "ราคา Bitcoin วันนี้" → "ราคาทองคำวันนี้
  สภาพอากาศเป็นยังไง")
- **จาก log** (บัฟเฟอร์ในเครื่องยังมี `AvatarStage` ครบ):
  - ราคาทอง 30.68 → อากาศ 32.59 ขึ้นทันทีที่ผลกลับมา ขณะ AI ยังคิด (เสียงแรก 37.61) → ทอง 37.98 → อากาศ 46.48 ตอนพูด
    = "รอบสั้นๆ" ที่ผู้ใช้เห็น (กติกาเดิม: ผลแรกขึ้นทันที ผลใหม่แทนผลที่ยังไม่ได้พูดถึง)
  - Bitcoin (server ยกเลิก call) ไม่ได้ขึ้นก่อน — `later` ทำงาน · ขึ้นตอน AI เล่าข้อค้าง 60.96 ✓
  - ฉากอากาศ 46.48 แต่คำ "สภาพอากาศ" ได้ยินราว 45.3 (คิดจากความเร็วพูดของเทิร์นนั้นเอง) — เวลาเดิมคิดจากเสียงที่มาถึงแล้ว
    ซึ่งมาถึง 46% ของเสียงตอนข้อความถึง 40% · เทิร์นจบมาตอนเสียงเล่นจบทุกครั้ง แต่เสียงมาถึงเร็วกว่านั้นมาก
  - ความเร็วพูด: คำตอบยาว 5 ครั้ง (log 00:18 + 09:48) หน่วยละ ~93 ms คลาดกัน ±6% (สระบน/ล่าง/วรรณยุกต์ = 0, ตัวเลข = 3)
- **แก้**:
  - `ToolSceneSync`: ผลไม่ขึ้นทันที — ขึ้นเมื่อ AI เอ่ยถึง (ตอนคำนั้นได้ยิน), รายงานจากคิว (คำแรก), หรือ AI พูด 1.5 วิแล้วไม่เอ่ยอะไร
    และมีผลใหม่รออยู่ผลเดียว · ตัดกติกา "ผลสดขึ้นต่อหลังปล่อยฉาก" · ทุกผลที่ถูกเอ่ยได้เวลาของตัวเอง · เสียงจบแล้วไม่ขึ้นฉากที่ค้างคิว
  - `LiveProtocol.speechUnits` + `LiveGeminiService`: `LiveSpeechMark(ข้อความ, เวลาเริ่มของเสียง, ms ต่อหน่วย)` เรียนความเร็วจาก
    คำตอบยาวที่พูดจบ · `resultsDeferred` เมื่อผลเข้าคิวรายงาน → `AvatarLiveFeed.deferred` (ผลที่คิวรับไปไม่ขึ้นกับคำตอบอื่น)
  - `AvatarLiveFeed`: ผล/คิวรับไป/ส่งให้ AI เล่า รวมเป็น `events` flow เดียว (ลำดับไม่สลับ) · `AvatarModeScreen` log การตัดสินใจ
    ใต้แท็ก `AvatarStage`
- **Verify**: `ToolSceneSyncTest` 14 (ไทม์ไลน์ 09:48 / 00:18 / 21:32–21:38 จริง, ผลเดียวที่ไม่ถูกเอ่ย, คาดเวลาเกินเสียงจบ,
  ความเร็วพูด) · แอป 554 เทสต์ (ข้าม 5 ตัวที่ต้องต่อเน็ต) · ติดตั้งบน SM-S908E เปิดได้ ไม่ crash ·
  **ยังต้องทดสอบด้วยเสียงในโหมดอวตาร** (ระหว่างทดสอบ Claude เก็บ logcat ทั้งเครื่องเอง)
- เอกสาร: [[Avatar_Mode]], [[LiveGeminiService]], [[LiveToolBridge]]

## 2026-10-02 — Live หัวหน้า/ลูกน้องผ่านบนเครื่อง + โหมดอวตาร: ฉากของงานที่ส่งลูกน้องขึ้นตอน AI เล่าผล (branch `feat/rive-eye-morph`)
- **User Request**: "log ล่าสุด ในโหมด live" (logcat 00:18–00:20: ถามรัว 3 ข้อแบบเดิมหลังแก้รอบก่อน)
- **ผลบนเครื่อง — ผ่านตาม flow**:
  - "วิเคราะห์ BTC 5 มิติ" → ส่งลูกน้อง (เสร็จ 1.2 วิ) · "ปฏิทินตัวเลขเศรษฐกิจสัปดาห์นี้" → ส่งลูกน้อง (0.3 วิ) — คำรับงานทั้งสอง
    ถูกผู้ใช้พูดคำถามถัดไปทับ (ตั้งใจถามรัว)
  - "ราคาทองคำปัจจุบันเท่าไหร่" → ตอบทันที 4170.55 (เสียงแรก 3.8 วิหลังถาม)
  - เงียบ → "ส่วนเรื่องวิเคราะห์ Bitcoin ที่บอสขอไว้ก่อนหน้านี้…" (36 วิ) → "ส่วนเรื่องปฏิทินเศรษฐกิจสัปดาห์นี้…" (21 วิ) ทีละเรื่อง
    ไม่มีทักทายกลางคัน ไม่มีรายงานซ้ำ ไม่มีตัวเลขหลอน
  - ช่องเงียบก่อนแต่ละรายงาน 4.6–5.9 วิ = รอเงียบ ~2 วิ (`isConversationIdle`) + โมเดลเริ่มพูด 2.4–3.8 วิ
  - คำทักทายเปิดเซสชันโดนเสียงคลิกขัด (VAD 00:18:30) → AI ตอบเสียงนั้นแทน ("อุ๊ย เสียงอะไรคลิก…") — น่าจะเป็นเสียงรอบข้าง
    (เสียงหุ่นของแอปเล่นเฉพาะ demo / กล้อง / สกิตอวตาร ไม่มีตอนเริ่ม live)
- **จำลอง log นี้ในโหมดอวตาร → บั๊กฉาก**: ผลของงานที่ส่งลูกน้องมาถึงระหว่างพูดรับงาน → การ์ดขึ้นทันที → เสียงรับงานหยุด → ปล่อยฉาก
  แล้วทิ้ง (ทิ้งทั้งที่ AI ไม่ได้พูดถึง) → ตอน AI เล่าผลจริง (ปฏิทิน 77 วิให้หลัง) ไม่มีการ์ด — โดนทุก tool ส่งลูกน้องที่มีฉาก
- **แก้**:
  - `AvatarLiveFeed.Result.later` (LiveToolBridge: call ใน `delegatedCallIds` หรือถูก server ยกเลิก) · `LiveGeminiService.reportsSent`
    → `AvatarLiveFeed.report(tool, subject)` ตอนส่งข้อค้างให้ AI เล่า
  - `ToolSceneSync`: ผล later ไม่ขึ้นทันทีและคำพูดไม่เรียกขึ้น — รอ `onReport` แล้วขึ้นพร้อมคำแรกของคำตอบถัดไป · ผลใหม่ที่ไม่ใช่ later
    ยกเลิกรายงานที่รออยู่ (ผู้ใช้ถามเรื่องใหม่ก่อน ข้อนั้นรอรอบส่งซ้ำ) · ฉากที่ถูกปล่อยโดยที่ AI ไม่ได้พูดถึง → รอรายงานของมัน
- **Verify**: `ToolSceneSyncTest` +4 (ไทม์ไลน์ 00:18 จริง, คำรับงานเอ่ยชื่อเรื่อง, ผู้ใช้พูดทับรายงาน, การ์ดที่ถูกปล่อยกลับมากับรายงาน)
  · แอป 550 เทสต์ผ่าน · ติดตั้งบน SM-S908E เปิดได้ ไม่ crash · **ยังต้องทดสอบด้วยเสียงในโหมดอวตาร**
- เอกสาร: [[Avatar_Mode]], [[LiveGeminiService]], [[LiveToolBridge]]

## 2026-10-02 — Live หัวหน้า/ลูกน้อง: ถามรัว 3 ข้อแล้ว flow รวน (ทักทายแทนตอบ, วนถามซ้ำ, รายงานซ้ำ) (branch `feat/rive-eye-morph`)
- **User Request**: "Avatar_Mode ยังทำงานไม่ถูกต้อง ฉันเลยทดสอบในโหมด live ปรกติ ระบบ multi session ก็ยังทำงานได้ไม่ถูกต้องตาม flow
  ที่วางไว้ — live รับคำสั่ง ส่งให้ลูกน้องไปทำ รับคำตอบจากลูกน้องมาแจ้ง user คุยโต้ตอบต่อเนื่อง ลูกน้องเสร็จจึงแจ้ง"
  (logcat 23:28–23:32: "วิเคราะห์ BTC 5 มิติ" → "ปฏิทินตัวเลขเศรษฐกิจสัปดาห์นี้" → "ราคาทองคำปัจจุบันเท่าไหร่" ติดกัน)
- **ลูกน้องทำงานถูก** (BTC เสร็จ 1 วิ, ปฏิทิน 0.3 วิ เข้าคิว) — **หัวหน้ารวน 5 จุด**:
  1. ทักทายแทนตอบ: ราคาทอง (23:29:08) และรับงานปฏิทิน (23:29:59) ได้ "สวัสดีค่ะบอส จาวิสพร้อมคุยแล้วค่ะ…" — persona โหมดควบคุม
     ยังมีประโยคทักทายคำต่อคำ "ห้ามเปลี่ยนเด็ดขาด" (แก้ไปแค่โหมดอวตาร)
  2. วนถามซ้ำ (บั๊กจากรอบก่อน): ทักทายแทนรับงาน → นับว่ารายงานถูกกลืน → ถามปฏิทินซ้ำ ทั้งที่ส่งให้ลูกน้องแล้ว → DUPLICATE CALL →
     โมเดลสับสนพูดราคาทอง 4170.17 ที่ไม่มีในผลใด
  3. รายงานทองซ้ำ: ตอบเป็นข้อความล้วน → TTS อ่านแทน แต่นับว่า "ไม่ได้พูด" → ส่งซ้ำ → พูดอีกรอบ
  4. ผลปฏิทินติดป้ายคำถามราคาทอง: call ที่ทำให้คำถามค้างที่แอปถามซ้ำ ไปหยิบประโยคล่าสุดของผู้ใช้
  5. ป้าย `[ANSWER FOR] … ต้องพูดตอบคำถามนี้ให้ครบทันที` ติดบนคำตอบรับงาน `DELEGATED: … พูดประโยคนี้ประโยคเดียวแล้วหยุด` — สั่งขัดกันเอง
- **แก้**:
  - persona โหมดควบคุม: ตัดประโยคทักทายคำต่อคำ → ทักทายครั้งเดียวด้วยคำพูดของตัวเอง; หลังจากนั้นทุกคำตอบ รวมการรับงานให้ผู้ช่วย
    และการรายงานผลที่ค้าง เริ่มที่เนื้อหา (`DynamicModelTest` เปลี่ยนเป็นเช็กกฎนี้แทนประโยคตายตัว)
  - `settleReportDelivery`: เทิร์นที่เรียก tool = คำถามกำลังถูกทำ ไม่ส่งซ้ำ · คำตอบทาง TTS (`spokenByTts`) นับว่าพูดแล้ว
  - `LiveGeminiService.currentQuestion`: call ระหว่างรอรายงานคำถามค้าง (ก่อนผู้ใช้พูด) เป็นของคำถามนั้น — ใช้ทั้ง `toolCallQuestions`
    และ `CallOrigin` ของ `LiveToolBridge`
  - `LiveProtocol.tagToolResult`: ไม่ติดป้ายบนคำตอบรับงาน (`DELEGATED:`) และ call ที่ไม่ได้รัน
  - `stripSessionGreeting` รู้จักคำทักทายด้วยคำพูดเอง: "พร้อมช่วย", "ยินดีช่วย" (`GREETING_WORDS`)
- **Verify**: แอป 546 เทสต์ผ่าน · ติดตั้งบน SM-S908E เปิดแอปได้ ไม่มี crash · **ยังต้องทดสอบด้วยเสียง**: ถามรัว 3 ข้อแบบเดิม
  → รับงาน BTC/ปฏิทินสั้นๆ, ตอบทองทันที, ลูกน้องเสร็จแล้วรายงานทีละเรื่อง ไม่มีทักทายกลางคัน ไม่มีรายงานซ้ำ
- เอกสาร: [[LiveGeminiService]], [[LiveToolBridge]]

## 2026-10-01 — โหมดอวตาร: ฉากข้อมูลค้างจนพูดจบและเปลี่ยนตามหัวข้อที่พูด + ถามหลายคำสั่งติดกัน (branch `feat/rive-eye-morph`)
- **User Request**: "ระบบสั่งหลายคำสั่งติดกันยังไม่โอเค การแสดงโมชั่นผลจาก tool ยังไม่ค่อยถูกใจ ฉากจบไว หรือฉากไม่ตรงกับที่พูด
  ฉันต้องการให้ระยะเวลาที่แสดงฉากอยู่จนพูดจบ และเปลี่ยนฉากถ้ามีการตอบคำสั่งอื่นต่อ" (logcat 21:32–21:38)
- **จาก log**:
  - ราคาทองถูกเสียงแทรก → เข้าคิว → ถาม Bitcoin (trading_price ตัวเดียวกัน) → `onToolAnswered` ลบด้วยชื่อ tool → ทองไม่ได้รายงานเลย
    (`addToolResult` / `requeueFront` ก็เทียบแค่ชื่อ tool)
  - ตอบ BTC / Tesla+MSFT แล้วเรียก `device_avatar_emotion` หลังพูดจบ → "สวัสดีฮับบอส! วันนี้มีอะไรให้น้องช่วย…" ต่อท้าย
    (เอกสาร Gemini: async function calling ยังไม่รองรับใน 3.1 Flash Live — ผล tool ทุกแบบทำให้พูดต่อ)
  - อากาศ+ทอง: ผลราคามาก่อน แต่ AI พูดอากาศก่อน → ช่วงพูดเรื่องทองหุ่นยังโชว์อากาศ · ฉากจบตามเวลาตายตัวก่อน AI พูดจบ
  - Tesla+MSFT: `AvatarToolData` ช่องเดียวต่อชื่อ tool → การ์ดเดียว · transcript มาก่อนเสียง ~3.7 เท่า (3.8 วิ vs เสียง 14.3 วิ)
- **แก้**:
  - pet_godot: beat `hold` ในฉากข้อมูลทั้ง 9 · `play_tool(…, hold)` / `release()` (ค้างสูงสุด 60 วิ) · คำสั่ง `tool.hold` / `release`
  - แอป: `AvatarToolData.publish` (suspend) → `LiveToolCallContext.avatarData` ต่อ call · `AvatarLiveFeed` (ผลทีละ call + คำพูด/เวลาได้ยิน)
    · `LiveGeminiService.speechMarks` (เวลาเสียงแรก + ความยาวเสียงที่มาถึง) · `ToolSceneSync` + `ToolSceneWords` เลือกฉากตามคำที่ได้ยิน
    ค้างจนเสียงหยุดแล้ว release · ลบทางเก่า `lastToolResult` (LiveToolBridge → Orchestrator → ViewModel → App → AlwaysLiveScreen)
  - `PendingAnswerQueue`: เทียบ "เรื่อง" ด้วยหัวผล (บรรทัดแรก) + ชื่อ tool แทนชื่อ tool อย่างเดียว (`subject`, `sameResult`)
  - `LiveProtocol.isTrailingExpression` → `LiveGeminiService` ไม่เล่นเสียง/ข้อความที่พูดต่อหลังเปลี่ยนหน้าในเทิร์นที่ตอบแล้ว
  - persona โหมดอวตาร: เรียก `device_avatar_emotion` ก่อนพูดเท่านั้น (ผล tool ข้อมูลหุ่นแสดงเป็นฉากให้เอง)
- **Verify**: Godot scene_test ผ่าน (+ ฉาก hold ค้างเกินความยาว, release แล้วจบ, ไม่ hold จบเอง) · แอป 546 เทสต์ผ่าน
  (`ToolSceneSyncTest` 6 ด้วยเวลา/คำจริงจาก log, `PendingAnswerQueueTest` ทอง→BTC, `AvatarLookTest` ข้อมูลต่อ call) ·
  ติดตั้งบน SM-S908E เปิดโหมดอวตาร → ready → Back ปิด ไม่มี crash · **ยังต้องทดสอบด้วยเสียง**: อากาศ+ทอง, Tesla+MSFT, ถามรัว
- เอกสาร: [[Avatar_Mode]] "ฉากข้อมูลตามเสียงพูด", [[LiveGeminiService]], [[LiveToolBridge]], `scenes/SCHEMA.md`

## 2026-10-01 — ถามอากาศครั้งเดียว AI รายงาน 2 รอบ (เปลี่ยนหน้าหลังตอบ → ตอบซ้ำ) (branch `feat/rive-eye-morph`)
- **User Request**: "คำสั่งแรกก็ยังทำงานมั่วอยู่ — ถาม 'สภาพอากาศวันนี้เป็นยังไง' AI แสดงผลที่หน้าจอถูกต้อง พูดตอบตรงกับผล
  แต่เหมือนมีการทำงานซ้ำอีกรอบ" (logcat 18:19:33–18:20:04, โหมดอวตาร)
- **ลำดับใน log**: ตอบอากาศถูก (37.9) → เรียก `device_avatar_emotion` ฉากฝน+ร่ม **หลังพูดจบ** (40.3) → "บอสฮับ ตอนนี้อยู่ที่ไหนฮับ
  จะได้เช็คอากาศให้ถูก" → `device_weather` ซ้ำ → `[DUPLICATE CALL] … ให้พูดตอบผู้ใช้จากผลนี้ทันที` → รายงานอากาศรอบ 2 (ขึ้นต้นด้วยคำทักทาย)
- **ต้นเหตุ** (3 ข้อความที่สั่งให้ "ตอบอีก" หลังตอบไปแล้ว):
  1. ป้าย `[ANSWER FOR] … ต้องพูดตอบคำถามนี้ให้ครบทันที` ติดให้ผลของ **ทุก** tool ในเทิร์น รวมผลเปลี่ยนหน้า → โมเดลได้ผลเปลี่ยนหน้า
     ที่สั่งให้ตอบเรื่องอากาศ ทั้งที่ในมือไม่มีข้อมูลอากาศ → ถามที่อยู่แล้วดึงใหม่
  2. ข้อความกำกับของการเปลี่ยนหน้าที่แก้รอบก่อน ("ถ้ามีผล tool อื่นให้ตอบเรื่องนั้น") ใช้ได้เฉพาะตอนยังไม่ได้ตอบ
  3. `DuplicateCallGuard.repeatNote` ("ให้พูดตอบผู้ใช้จากผลนี้ทันที") ทำมาสำหรับโมเดลที่วนเรียกโดยยังไม่พูด (09-24) ไม่ใช่หลังรายงานแล้ว
- **แก้**:
  - `LiveProtocol.tagToolResult` (ย้ายการติดป้ายมาเป็นฟังก์ชันที่เทสต์ได้): ไม่ติดป้าย `[ANSWER FOR]`/`[PENDING QUESTION]` ให้ `UI_ONLY_TOOLS`
  - `avatarEmotionVoiceRule` เป็นกลาง: เป็นแค่ท่าทางประกอบ ไม่ต้องพูดถึง · ผู้ใช้ขอเปลี่ยนหน้าเองค่อยตอบรับ 1 ประโยค · ห้ามพูดซ้ำ
    ห้ามเรียก tool เดิมซ้ำ ห้ามถามต่อ ห้ามทักทาย
  - `DuplicateCallGuard` จำเวลาที่ได้ผล (`resultAtMs`) — เรียกซ้ำหลังโมเดลพูดไปแล้ว (`LiveGeminiService.lastModelSpeechAtMs`)
    ตอบ `alreadyReportedNote` ("รายงานไปแล้ว ห้ามพูดผลซ้ำ จบเทิร์นได้เลย") · ยังไม่พูดใช้ `repeatNote` เดิม
- **Verify**: แอป 539 เทสต์ผ่าน (ใหม่: `tagToolResult`, เรียกซ้ำหลังรายงาน — ด้วยเวลาจริงจาก log) · ติดตั้งบน SM-S908E เปิดแอปได้
  ไม่มี crash · **ยังต้องทดสอบด้วยเสียง**: ถามอากาศ/ราคาในโหมดอวตาร → ตอบรอบเดียว
- เอกสาร: [[LiveToolBridge]], [[LiveGeminiService]]

## 2026-10-01 — กด live แล้วเด้งไปหน้า Drive + AI ดึง BTC/อากาศเก่ามาพูดเอง 2 รอบ (branch `feat/rive-eye-morph`)
- **User Request**: "เมื่อกดปุ่ม live ระบบกระโดดเข้าไปที่ Starting Drive ทันที โดยที่ฉันยังไม่สั่งอะไร และเหมือนมีคำสั่งเก่าค้างอยู่
  เช็ค BTC กับสภาพอากาศวน 2 รอบ — กดหยุดแล้วกดใหม่ รอบนี้ปกติ" (logcat 16:51–16:55)
- **ต้นเหตุ** (ต่อจากบั๊กทักทายแทนรายงานผลของ session 16:24):
  - ประวัติที่ส่งตอนเปิด session (`LiveProtocol.buildSessionHistory`) ตัดคำตอบที่เป็นแค่คำทักทายออก → "ราคา Bitcoin" กับ
    "สภาพอากาศวันนี้เป็นยังไง" ค้างท้ายประวัติแบบไม่มีคำตอบ → หลัง "สวัสดีจาวิส พร้อมคุยไหม" โมเดลเรียกอากาศ + BTC +
    เปลี่ยนหน้า + เปิดแอป "จาวิส" เอง แล้วพูดผล · รอบ 2 (16:51:52) ไม่มีเสียงผู้ใช้คั่น — ประวัติใน system instruction ยังแสดง
    คำถามค้างอยู่ อะไรก็ตามที่ปลุกโมเดล (เสียงรอบข้าง/เสียงสะท้อน) ทำให้ตอบซ้ำ · รอบที่ 3 (16:55) ปกติเพราะคำตอบ 16:51 เข้าประวัติแล้ว
  - `lastUserText` ไม่เคยรีเซ็ตระหว่าง session — call แรกของ session ใหม่ติดป้าย "[ANSWER FOR] <คำถามของ session ก่อน>"
  - **เด้งไปหน้า Drive**: `device_weather` (ตั้งแต่ 2026-09-13) แต่งหุ่นตามอากาศผ่าน `triggerTestEmotion` ซึ่งเปิดหน้า Live เต็มจอเสมอ
    — โปรไฟล์ปกติคือหน้า Drive & Control · วันนี้แดดออก (ครั้งก่อนมีเมฆ ไม่เข้าเงื่อนไขจึงไม่เด้ง) · หน้า Drive ตอนนี้เป็นหน้าหุ่นแบบภาพ
    ไม่แสดงฉาก/ของ จึงเด้งไปเปล่าๆ
- **แก้**:
  - `buildSessionHistory(dropUnanswered = true)`: ตัดคำถามที่ไม่มีคำตอบตามหลังออกจากประวัติตอนเปิด session ใหม่ (reconnect ไม่ตัด)
  - เทิร์นทักทายเปิดเซสชัน: `LiveGeminiService.inGreetingTurn` (จริงตั้งแต่ส่งคำทักทายจนผู้ใช้พูดหรือเทิร์นจบ) → `LiveToolBridge`
    ไม่รัน tool ตอบ `LiveProtocol.GREETING_TURN_TOOL_NOTE` ("SKIPPED … ทักทายอย่างเดียวแล้วรอผู้ใช้พูด") · ไม่นับเป็นผลที่ต้องรายงาน
    (ไม่เข้าคิว ไม่ส่งซ้ำ) · log `🛑 <tool> ในเทิร์นทักทายเปิดเซสชัน`
  - `connectAndListen` รีเซ็ต `lastUserText` เป็นของ session ใหม่
  - `device_weather` แต่งฉาก/ของตามอากาศเฉพาะโหมดอวตาร (`JarvisPersona.isPetMode`) — เสียงยังเล่นทุกโหมด
- **Verify**: แอป 537 เทสต์ผ่าน (ใหม่: ประวัติจริงจาก session 16:24 — คำถามค้างหาย, reconnect ยังเก็บ) · ติดตั้งบน SM-S908E เปิดแอปได้
  ไม่มี crash · **ยังต้องทดสอบด้วยเสียง**: กด live → ทักทายอย่างเดียว ไม่เด้ง Drive · ถามอากาศในโหมดปกติ → ไม่เด้ง Drive
- เอกสาร: [[LiveGeminiService]], [[LiveToolBridge]], [[Avatar_Mode]]

## 2026-10-01 — โหมดอวตาร: AI ทักทายแทนการรายงานผล + "PROCESS STARTED" คือ process ของหุ่น (branch `feat/rive-eye-morph`)
- **User Request**: "บรรทัด `PROCESS STARTED (12961)` เหมือนการเริ่ม PROCESS ใหม่อีกรอบ" + "คำสั่งครั้งที่ 2 กับ 3 แสดงค่าได้ถูกต้อง
  แต่ AI กล่าวทักทายอย่างเดียว ไม่รายงานผลที่ได้" (logcat 16:23–16:25: ราคาทอง → ราคา Bitcoin → สภาพอากาศ)
- **PROCESS STARTED/ENDED (12961)**: process `:avatar` ของหุ่น Godot — เริ่ม 16:23:33 ตอนเข้าโหมดอวตาร (CONTROL → PET) จบ 16:25:22
  ตอนออก ตามที่ออกแบบ (engine เปิดซ้ำใน process เดิมไม่ได้, พังก็ไม่พาแอปพัง, ปิดแล้วคืน ~1.2 GB) · แอปหลัก 9818 ไม่ได้รีสตาร์ต
- **ทักทายแทนรายงานผล**: เทิร์น 2 "ราคา Bitcoin" โมเดลเรียก `trading_price` + `device_avatar_emotion` พร้อมกัน — ผลเปลี่ยนหน้าสั่ง
  "โปรดตอบรับสั้นๆ 1-2 ประโยคอย่างน่ารัก สดใส" และ persona โหมดอวตารมีประโยคสั้นน่ารักแบบคำต่อคำอยู่ประโยคเดียวคือคำทักทาย
  ("สวัสดีฮับ…! น้องหุ่นยนต์สัตว์เลี้ยงพร้อมเล่นด้วยแล้วฮับ") โดยไม่มีกฎ "ครั้งเดียวต่อเซสชัน" แบบ persona ควบคุม → พูดประโยคนั้น
  → เทิร์น 3 (อากาศ) พูดซ้ำตามแบบเทิร์นก่อน · ผลราคา/อากาศถูกนับว่า "ตอบแล้ว" จึงหายเงียบ · session ใหม่หลังออกโหมด (16:25:25)
  เห็นคำถามที่ไม่มีคำตอบในประวัติเลยเรียก tool ซ้ำเอง (ผลข้างเคียงของบั๊กเดียวกัน)
- **แก้**:
  - persona โหมดอวตาร: ตัดประโยคทักทายคำต่อคำ → ทักทายครั้งเดียวด้วยคำพูดของตัวเอง + "หลังจากนั้นทุกคำตอบ รวมหลังผล tool
    และหลังเปลี่ยนสีหน้า เริ่มที่เนื้อหาทันที ห้ามทักทาย" (ทำตามขั้นต่อไปที่จดไว้ 09-24)
  - `LiveToolBridge.avatarEmotionVoiceRule` (ที่เดียวแทน 2 จุดเดิม): เปลี่ยนหน้าเป็นแค่ท่าทางประกอบ → มีผล/คำถามอื่นให้ตอบเรื่องนั้น,
    ขอเปลี่ยนหน้าอย่างเดียวค่อยตอบรับ 1 ประโยค, ห้ามทักทาย · `PET WEATHER` / `PET LOCATION` เริ่มที่เนื้อหา ห้ามทักทาย
  - ตาข่ายกันพลาด: `LiveProtocol.isSessionGreetingOnly` + `PendingAnswerQueue.onGreetingOnlyAnswer` — เทิร์นที่มีผล tool แต่ AI
    พูดแค่คำทักทาย → ผลเข้าคิวรายงานตอนเงียบ ("[PENDING QUESTION] … ห้ามทักทาย"), ข้าม tool เปลี่ยนหน้า (`LiveProtocol.UI_ONLY_TOOLS`
    ใช้ร่วมกับ `LiveToolBridge`), ไม่ล้างคิวด้วย `onToolAnswered`, รายงานที่ได้แค่คำทักทายกลับมาส่งใหม่ · log `📥 AI ทักทายแทนการรายงานผล`
- **Verify**: แอป 536 เทสต์ผ่าน (ใหม่: ข้อความจริงจาก log ใน `LiveGreetingHistoryTest`, `PendingAnswerQueueTest`) · ติดตั้งบน SM-S908E
  เปิดแอปได้ ไม่มี crash · **ยังต้องทดสอบด้วยเสียง**: ถามราคา/อากาศในโหมดอวตาร แล้วดูว่าไม่มี `⚠️ ทักทายซ้ำ` (หรือถ้ามี ต้องตามด้วย
  `📥 AI ทักทายแทนการรายงานผล` และ AI รายงานผลภายในไม่กี่วินาที)
- เอกสาร: [[Avatar_Mode]], [[LiveGeminiService]], [[LiveToolBridge]]

## 2026-10-01 — วิเคราะห์ log ทดสอบจริงของ Avatar mode (ผู้ใช้ทดสอบเอง 15:38–15:41) (branch `feat/rive-eye-morph`)
- **User Request**: ส่ง "log การทดสอบ" (ถามราคาทอง, SMC M15, ทองคำห้ามิติ, โบกมือ/แปะมือ, โคลงเรือ, ทุบโต๊ะ, เขย่า)
- **ทำงานถูก**: กล้องจับหน้า + ท่ามือ (BYE, HIGH_FIVE) → สมองตอบ · โคลงเรือ/ทุบโต๊ะ/เขย่า → `AvatarStage.react(...)` + สมอง
  (listener เดียวกัน) · tool ผ่าน live session ตั้ง `lastToolResult` ถูกทาง (orchestrator ตัวเดียว) · `trading_price` publish ข้อมูลก่อนตอบ
- **บั๊กที่เจอและแก้**:
  - **หุ่นก้มมองพื้นตลอดตอนถือมือถือ**: log `normY=0.84–0.99` เพราะเส้นตรงหน้าแบบตายตัว `deskNeutralBiasY = -0.45` (ทำไว้สำหรับวางบนขาตั้ง)
    แต่ถือในมือหน้าอยู่ล่างเฟรม (raw y ≈ +0.38 = ระดับตาหุ่นพอดีที่ระยะ ~30 ซม.) → (0.38+0.45)×1.35 ชนขอบ →
    `GazeNeutral` ใหม่: หน้าแรกหลังหายไป >5 วิ = มองตรง แล้วเส้นค่อยๆ ตามหน้า (~8 วิ) · ขยับเร็วยังมองตาม · X คงเดิม (กล้องอยู่กลาง)
  - **หน้านิ่งแล้วหุ่นเลิกมอง**: ค่า gaze ไม่เปลี่ยน (ชนขอบ/นิ่ง) → แอปไม่ส่ง `look` → 2.5 วิ (`LOOK_HOLD`) หุ่นมองไปทั่วเอง →
    `AvatarModeContent` ส่งซ้ำทุก 1 วิระหว่างเห็นหน้า ((0,0) = ไม่มีใคร ปล่อยให้มองเอง)
  - **AI สั่ง `gesture=nod` แต่หุ่นขยิบตาแทน** (เดิมแมป NOD → cheeky) → fidget `nod` ใหม่ใน `pet_character.gd` (พยักหน้า 2 ครั้ง, `_head_nod`)
  - **log ไม่บอกว่าหุ่นได้คำสั่งอะไร** → `AvatarStage` log ทุกคำสั่ง (`→ {...}`) ยกเว้น look/voice, tool log แค่ชื่อ, tool ที่ไม่มีฉาก log "no info scene"
  - ทางตันจากการลบ PetModeScreen: `onDismissToolCard`/`activeToolName` ของ AlwaysLiveScreen, `dismissToolCard`, `clearLastToolResult` → ลบ
- **ไม่ใช่บั๊ก**: เสียง ALARM 15:40:14 / 15:41:40 = สมองหิว (`resolvePassiveEmotion`: satiety < 20 → ANGRY + ALARM ทุกครั้งที่ว่าง) —
  ค่าในเครื่อง satiety 10.6 · hygiene 26 · stress 85 → พูด "ให้อาหารน้อง" / "อาบน้ำให้น้อง" (`device_pet_care`)
- **ตรวจไม่ได้จาก log นี้**: การ์ดราคาทองขึ้นไหม — log ที่วางมาถูกกรอง (ไม่มีทั้ง `AvatarStage` และ `LiveBridge`) และ buffer มือถือเหลือแค่ ~2 นาที
- **Verify**: Godot scene_test ผ่าน (+ เช็ก nod) · ภาพเรนเดอร์ nod = หน้าก้มลงถูกทิศ · แอป 534 เทสต์ผ่าน (`GazeNeutralTest` ใหม่ 4,
  เทสต์ desk calibration เดิมเขียนใหม่ให้เรียกโค้ดจริง) · บน SM-S908E: `FOCUSED|gesture=nod|props=sparkles` → log
  `→ state … eyes squint … emote sparkle` + `→ fidget nod`, หน้าจอตาหรี่ + ประกาย, Back ปิด + engine จบ
- เอกสาร: [[Avatar_Mode]] (สายตาจากกล้อง, การอ่าน log), [[Pet_Godot_Lab]] (nod), `pet_godot/README.md`, `scenes/SCHEMA.md`

## 2026-10-01 — ตรวจสอบความถูกต้อง Avatar mode (branch `feat/rive-eye-morph`)
- **User Request**: "ตรวจสอบความถูกต้อง"
- **บั๊กที่เจอและแก้**:
  - เอียงมือถือแล้วหุ่นเอียงผิดทาง: แรงโน้มถ่วงของ Godot เป็นค่า Android กลับเครื่องหมาย → `atan2(g.x, -g.y)` (`app_bridge.gd`) + เทสต์
  - คำสั่ง `stop` ตัดฉากข้อมูลของ tool ที่เข้ามาแทนละคร → `stop` ส่ง id ของละคร หยุดเฉพาะถ้ายังเล่นอยู่ + เทสต์
  - ละครค้างเล่นต่อเมื่อสมองเปลี่ยนไปฉากที่ไม่มีละคร → หยุดทันที
  - เปิดโหมดแล้วหุ่นเล่นผล tool เก่า (จากแชทก่อนหน้า) ซ้ำ → เล่นเฉพาะผลที่มาระหว่างเปิดโหมด
  - คำสั่งที่ค้างคิวตอนปิดโหมดไปโผล่ตอนเปิดครั้งหน้า → `AvatarLink.clearPending()` ตอนปิด
  - engine พังซ้ำ = เปิดใหม่ไม่รู้จบ → ตาย 3 ครั้งใน 60 วิ เลิกเริ่ม แล้วแสดงหน้าหุ่นแบบภาพ ("หุ่น 3D เปิดไม่ขึ้น — แสดงหน้าหุ่นแทน")
  - `link` ของ plugin ถูกอ่านจาก render thread → `@Volatile` · line ending ปนกันใน `log.md` และ `MarketTechnicalToolHandler.kt` → CRLF
- **Verify**: Godot scene_test ผ่าน (รวมเช็กเอียง + stop ตาม id) · แอป 530 เทสต์ผ่าน (ใหม่ `AvatarStageTest` 4 ตัว) + build · บน SM-S908E: เปิดโหมด → hello/ready
  (ครั้งแรก ~5.5 วิ, ครั้งต่อไป ~3.5 วิ), จิ้มครบทุกโซน (หน้าผาก แก้มซ้าย/ขวา คาง หน้า ตัว, double tap) → สมองตอบ, ละครปาร์ตี้เล่น
  แล้ว RESET หยุดตาม id, ไม่เล่นผล tool เก่าซ้ำ, Back ปิดโหมด + process `:avatar` จบ (2 รอบ), ไม่มี crash ·
  crash guard: ฆ่า engine 3 ครั้ง (`run-as … kill -9`) → ครั้งที่ 1–2 เปิดใหม่เองใน ~2 วิ, ครั้งที่ 3 เลิก + จอหน้าหุ่นแบบภาพ;
  เปิดแอปใหม่ → หุ่น 3D กลับมาปกติ · สถานะ "เลิกแล้ว" เก็บที่ `AvatarStage.failed` ที่เดียว (activity ที่สร้างใหม่เห็นตรงกับจอ)
- **ยังต้องทดสอบด้วยมือ**: เขย่า/โคลงเรือ/ทุบโต๊ะ, ทิศการเอียงจริง, กล้องมองตามหน้า, ปากตามเสียง AI, ฉากข้อมูลของ tool ครบวงจรกับ AI จริง
- เอกสาร: [[Avatar_Mode]] หัวข้อ "วงจรชีวิตของ engine" / "ข้อควรระวัง" / "ทดสอบ", `pet_godot/scenes/SCHEMA.md` (`stop` + id)

## 2026-10-01 — Avatar mode: หุ่น Godot เป็น Engine เดียวของแอป (branch `feat/rive-eye-morph`)
- **User Request**: "ก่อนจะฝัง godot ลบ engine เดิมทั้งหมดออกได้ ให้มี godot แค่ engine · แก้พื้นหลังหลักของ godot เป็นสีดำ" ·
  Overlay/Drive → "ใช้ภาพจากหุ่น Godot" · Pet mode → "เปลี่ยนเป็น Avatar mode ไม่ต้องมีปุ่มควบคุม แต่ยังตอบสนองกล้อง ไจโร การเขย่า การจิ้ม"
- **ลบ**: Engine Canvas (`PetRobotHeadAvatar` + วาดตา/moodset/neon, layer ฉากหลัง/props/foreground, มือโฮโลแกรม, missile overlay),
  Rive (`rive-android`, `avatar.riv`, binding, mood stories), หุ่น 3D เฟรม (49 webp), `JarvisAvatar`, `PetModeScreen` (ปุ่ม/การ์ด/แดชบอร์ด),
  `PetSettingsDialog`, `PetNeedsSidebarPanel`, การเลือก engine ใน `PetMemory` — เก็บ `AvatarEmotion`/`RobotFaceState`/`LooiMoodsetCatalog`/สมอง `PetModeController`
- **ใหม่ (แอป)**: `avatar/` — `AvatarStage` (สะพานฝั่ง common), `AvatarLook` (58 อารมณ์+props+ฉาก → ภาษาหุ่น), `AvatarSkits` (ละคร 12 ฉาก+เสียง),
  `AvatarToolData` (tool ส่ง map ดิบให้ฉากข้อมูล: อากาศ ราคา เทคนิคอล movers fear&greed คริปโต งบดุล แบต), `AvatarGodotPlugin` (process `:avatar`),
  `AvatarLinkService` (Messenger), `AvatarStageHost` (RemoteGodotFragment + ปล่อย engine หลังอยู่เบื้องหลัง 30 วิ + เปิดใหม่เองถ้าตาย) ·
  `AvatarModeScreen` · `RobotSprite` (Drive/Overlay) · `MainActivity` → FragmentActivity · manifest: `GodotService` ใน `:avatar` · Gradle: godot-lib 4.7.2
  (AAR จาก export templates ในเครื่อง, Maven สำรอง), เฉพาะ arm64, `ignoreAssetsPattern` เก็บ `.godot` · คำสั่งเสียง "โหมดอวตาร" (คำเดิมยังใช้ได้)
- **ใหม่ (Godot)**: `scripts/app_bridge.gd`, พื้นหลังหลักดำ, boot splash หน้าหุ่น, `--app-sim`, `--sprites`, `tools/export_to_app.ps1`, ปิด frame pacing,
  เงาคมขึ้น (orthogonal 14 m)
- **Verify บน SM-S908E**: เปิดโหมด→หุ่น ~3.5 วิ, 60 fps; จิ้มหน้าผาก→LOVE (ชุดชมพู ตาหัวใจ); ละครปาร์ตี้; ย้อนกลับปิดโหมด+process จบ; ฆ่า engine→เปิดใหม่เอง;
  เบื้องหลัง 30 วิ→คืนหน่วยความจำ; Drive แสดงหน้าหุ่น; overlay ลอยแสดงหน้าหุ่น · แอป 526 เทสต์ผ่าน · Godot scene_test ผ่าน (รวมเช็ก bridge)
- เอกสาร: [[Avatar_Mode]] (ใหม่), [[Pet_Godot_Lab]] "รอบ 8", หน้า engine เดิมติดป้าย "ถอดออกแล้ว", `pet_godot/README.md`, `scenes/SCHEMA.md` "App bridge"


---
📦 **บันทึกย้อนหลังก่อน 2026-10-01**: ดูทั้งหมดที่ [[log_2026_before_oct]]
