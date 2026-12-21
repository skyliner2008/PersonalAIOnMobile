# Current Tasks

สถานะงานของโปรเจค `JARVIS / PersonalAIBot` ณ วันที่ **2026-12-21**

---

## 🟢 Active — สิ่งที่ควรทำต่อ (Prioritized Next Steps)

### 1. Mobile App (`composeApp` — Android / iOS)
- [ ] **ทดสอบ Gemini 4 Free Tier บนเครื่องจริง**: ยืนยัน `gemini-4-live` (Fast Default Mode, voice + tools), `gemini-4-live-translate`, `gemini-transcribe-live-1`, `gemma-4-31b-it` spillover, และ `gemini-embedding-2` backfill บนมือถือจริง
- [ ] **ทดสอบ Release APK (R8 enabled)**: ติดตั้ง `PersonalAIBot-release.apk` บนเครื่องจริงเพื่อยืนยันว่า Godot `AvatarGodotPlugin`, ONNX Runtime, MediaPipe, SQLDelight และ Kotlinx Serialization ทำงานสมบูรณ์หลังเปิด R8
- [ ] **แยก God Classes เพิ่มเติม**: แยก `LiveGeminiService.kt` (2,100+ บรรทัด), `TradingApiService.kt`, `DeviceControlExecutor.kt`, `SettingsDialog.kt` เป็นโมดูลย่อยตามแนวทาง Phase 1–5
- [ ] **เปิดใช้งาน iOS จริง (ถ้าต้องการรันบน iPhone)**: แทนที่ `.format(...)` ใน `commonMain` ด้วย KMP helper และพัฒนา `iosMain` actuals (`PcmAudioEngine` / `VoiceManager` / `CameraPreviewView`)
- [ ] **Dedupe ความจำระยะยาว**: กรองความจำซ้ำ (cosine ≥ 0.95) ใน `ArchivalMemory` และทดสอบปุ่มดาวน์โหลด EmbeddingGemma 2 บนเครื่องจริง

### 2. Server & Research (`mt5-core-server` & Strategy Lab)
- [ ] **บำรุงรักษา `mt5-core-server/data/mt5-core.db` (994 MB)**: ตั้ง retention policy + `VACUUM` และเก็บกวาด backup เก่า (101 MB)
- [ ] **อัปเกรด SDK ฝั่ง server**: เปลี่ยน `@google/generative-ai` (deprecated) เป็น `@google/genai` >= 3.8.0
- [ ] **Wire `POST /api/mt5/auto/external-signal`** และ Shadow P/L Resolver ตามแผน `[[63_Unified_SMC_Watch_Mode_Plan]]`

---

## ✅ Recently Completed (ตุลาคม – ธันวาคม 2026)

### 2026-12-21: Multi-Language UI & AI Sync (TH / EN / ZH / VI / ID + Auto)
- [x] **KMP i18n Architecture (`commonMain` / `androidMain` / `iosMain`)**: สร้าง `SystemLocale` (`expect/actual`), `AppLanguage` (5 ภาษา + `SYSTEM` auto-detect), `AppStrings` (13 หมวด), `LocaleManager` (`LocalStrings` / `ProvideAppStrings`), และ string packs ครบ 5 ภาษา (`StringsTh`, `StringsEn`, `StringsZh`, `StringsVi`, `StringsId`) พร้อมบันทึกใน SQLite `AppSetting("app_language")`
- [x] **1-Tap Language Switcher & Full UI Coverage (26 ไฟล์)**: เพิ่มปุ่มธงชาติ `DropdownMenu` บน `JarvisTopBar` และการ์ดเลือกภาษาด้านบนสุดของ `SettingsDialog` สลับภาษาทันทีโดยไม่ต้องรีสตาร์ท ครอบคลุม Chat, Settings, Permissions (`MainActivity`), Live, Avatar, Drive, Vision, Meeting, Translate (14 ภาษา), Automation, Backtest, Charts (5 locales), Tools, MT5 Terminal (6 tabs + dialogs) และ Auto-Trading
- [x] **AI, Live Voice, Alerts, TTS & Chart Sync**: ซิงก์ภาษาข้าม `JarvisPersona` (Chat/External/Live/Pet), `JarvisViewModel` (auto-reconnect Live session + localized greetings), `SpecialistSessionController` (Meeting summary), `TradingAlertEvaluator`, `LiveVoiceAlertEngine` (Android TTS locale + Live alert prompt), และ `ChartController`
- [x] **Unit Tests & Wiki (`I18nTest.kt`, `[[I18n_MultiLanguage]]`)**: 708 passed / 0 failed (100 suites), Debug APK build ผ่าน (`162.86 MB`)

### 2026-12-21: Full Project Review, Gemini 4 Free-Tier Super-Stack & Hardening
- [x] **Gemini 4 Free Tier Super-Stack (`ModelConfig`, `LiveWorker`, `LiveSpecialistService`, `LiveGeminiService`, `GeminiService`, `GeminiEmbeddingProvider`, `GeminiLlmProvider`, `GeminiDecisionClient`)**:
  - อัปเกรด Live Voice หลักเป็น `gemini-4-live` (Fast Default Mode, ∞ RPD/RPM, >3× faster TTFA) พร้อม one-time auto-upgrade (`live_model_upgraded_2026_12_21`)
  - ปลดปล่อย `gemini-3.1-flash-live-preview` เข้าร่วม `LiveWorker` pool + เพิ่ม `activeVoiceModel` dynamic exclusion
  - อัปเกรด Specialist Live เป็น `gemini-4-live-translate` และ `gemini-transcribe-live-1` (50K TPM = 2.5× เดิม) พร้อม auto-fallback
  - เพิ่ม Gemma 4 (`gemma-4-31b-it`, `gemma-4-26b-a4b-it` = +28,800 RPD) เป็น spillover ต่อจาก Flash-Lite (1,000 RPD) พร้อมคุม prompt 16K TPM และงดส่ง `temperature` บน Gemini 4 / 3.5 Flash-Lite
  - เพิ่ม `gemini-4-hydrogen` / `gemini-helium` ในกลุ่ม 20-RPD reserve, ติดป้ายโควตา Free Tier และเปิด filter "Show free models only" สำหรับ Gemini ใน Settings
  - อัปเกรด Cloud Embedding เป็น `gemini-embedding-2` (1K RPD) และเพิ่ม `GeminiDecisionClient` (`gemini-decision-2`, 10K RPD / 200 RPM)
  - กวาดล้างโมเดลตกยุค (`gemini-1.5-*`, `gemini-2.0-*`, `gemini-2.5-*`, `text-embedding-004`) ออกจากทุก service/screen/provider
- [x] **P0 Bug, Security & Leak Fixes**:
  - ลบ `JarvisService` stub (เสี่ยงแครช Android 14/15 `START_STICKY` mic/camera FGS) ออกจากโค้ดและ Manifest
  - แก้ raw null byte (`\x00` → `\u0000`) ใน `DatabaseBackupManager.kt` และเพิ่ม `scrubSecretsFromSnapshot()` + `VACUUM` ตัด API keys / MT5 token ออกจากไฟล์ DB backup โดยค่าเริ่มต้น
  - ปิด Activity memory leak ใน `AvatarStageHost.destroy()` และเรียกใน `MainActivity.onDestroy()`
  - ลบ hardcoded personal ngrok URL ออกจาก `JarvisViewModel.kt`
- [x] **APK Size, R8 & Dependency Cleanup**:
  - ตัด non-arm64 `libonnxruntime*.so` & `libmlkitcommonpipeline.so` ใน `composeApp/build.gradle.kts` (ประหยัด ~60+ MB)
  - เปิด R8 `isMinifyEnabled = true` + `isShrinkResources = true` พร้อม `proguard-rules.pro` และขยับเป็น v1.2.0 (`versionCode = 3`)
  - ลบ 4 dependencies ที่ไม่ได้ใช้จริง: `kotlin("reflect")`, `compose.material` (M2), `ktor-client-android`, `firebase-vertexai` / `googleServices` (ลบ `FirebaseVertexAILlmProvider.kt`)
- [x] **Concurrency, UI Performance & KMP Cleanup**:
  - แก้ `CancellationException` rethrow ใน `JarvisOrchestrator.kt`, `GeminiService.kt`, `GeminiEmbeddingProvider.kt`
  - เปลี่ยน `TvHistoryBridge.android.kt` จาก raw `Thread.sleep` เป็น `withTimeoutOrNull` + `invokeOnCancellation`
  - ลบ `runBlocking` ออกจาก `DemoTradingEngine.kt`
  - ย้าย `audioLevel` / `isAiSpeaking` ออกจาก root `App.kt` ไป `AlwaysLiveOverlayHost` (หยุด 30 Hz root recomposition)
  - ล้าง `System.currentTimeMillis()`, `synchronized(...)` และ `kotlin.jvm.Volatile` ออกจาก `commonMain` ครบ 100% ด้วย `PlatformLock` + `currentTimeMillis()` + `kotlin.concurrent.Volatile` และแก้ `MainViewController.kt` ใช้ `remember`
- [x] **Wiki, README & Repo Hygiene**:
  - อัปเดต `index.md`, `Model_Policy_Free_Tier.md`, `Current_Tasks.md`, archive `log.md` เก่า, แยก `CHANGELOG.md` ออกจาก `README.md`, เพิ่ม `.claude/settings.local.json` ใน `.gitignore` และ untrack `log.txt`

### 2026-10-01 – 2026-10-20: Avatar Godot 4.7, 3-Model Vision, EmbeddingGemma 2 & Wake Engine
- [x] **EmbeddingGemma 2 On-Device (`GemmaBpeTokenizer`, DB v19–v20, vectorSpace separation)** + Sleep Cycle batching + Live `recall_memory`
- [x] **Clock-aligned `AutomationTick` + `NetworkErrors` offline resilience + Live `generationComplete` + Wake prompt trend audit**
- [x] **Avatar Mode (Godot 4.7 `:avatar`)**: 3-model Vision (SFace ONNX, MediaPipe Gesture, EfficientDet-Lite0 + `ThingStabilizer`), `VisionTestScreen`, 2D→3D motion loading, tool hologram scenes, self-care/sleep dimmer

---

## 📎 Related Docs
- [[index]] — Wiki Home
- [[Model_Policy_Free_Tier]] — นโยบายโมเดล Gemini 4 Free Tier
- [[I18n_MultiLanguage]] — ระบบหลายภาษา (5 ภาษา + Auto + AI Sync)
- [[Avatar_Mode]] — ระบบ Avatar & Vision
- [[App_Review_Checklist]] — เช็คลิสต์ 15 หมวดของแอปมือถือ
- [[log]] — บันทึก Changelog ล่าสุด
