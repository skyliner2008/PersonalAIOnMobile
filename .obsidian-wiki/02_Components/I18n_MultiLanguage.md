---
title: Multi-Language UI & AI Localization (i18n)
category: component
tags:
  - i18n
  - ui
  - kmp
  - compose
  - ai-sync
sources:
  - composeApp/src/commonMain/kotlin/com/skyliner2008/jarvis/i18n/
  - composeApp/src/androidMain/kotlin/com/skyliner2008/jarvis/i18n/SystemLocale.android.kt
  - composeApp/src/iosMain/kotlin/com/skyliner2008/jarvis/i18n/SystemLocale.ios.kt
  - composeApp/src/commonMain/kotlin/com/skyliner2008/jarvis/ai/JarvisPersona.kt
  - composeApp/src/commonMain/kotlin/com/skyliner2008/jarvis/JarvisViewModel.kt
created: 2026-12-21
updated: 2026-12-21
---

# 🌐 Multi-Language UI & AI Localization (i18n)

ระบบหลายภาษาแบบ Reactive KMP ของ `composeApp` (Android / iOS) รองรับการสลับภาษาทันทีโดยไม่ต้องรีสตาร์ทแอป พร้อมซิงก์ภาษาของ AI, เสียงสนทนาสด (Live Voice), แจ้งเตือน, Android TTS, สรุปการประชุม และกราฟเทรดไปพร้อมกัน

---

## 1. ภาษาที่รองรับ (5 ภาษา + Auto-Detect)

| Enum | Code | แสดงผล | BCP-47 | Chart Locale | หมายเหตุ |
|---|---|---|---|---|---|
| `AppLanguage.SYSTEM` | `system` | 🌐 Auto | ตาม OS | ตาม OS | ค่าเริ่มต้นเมื่อติดตั้งใหม่ — รองรับรหัสเดิม `"in"` → `INDONESIAN` และ fallback → `ENGLISH` |
| `AppLanguage.THAI` | `th` | 🇹🇭 ไทย | `th-TH` | `th-TH` | ภาษาฐานดั้งเดิมของแอป |
| `AppLanguage.ENGLISH` | `en` | 🇺🇸 English | `en-US` | `en-US` | Fallback หลักเมื่อภาษาเครื่องไม่อยู่ใน 5 ภาษา |
| `AppLanguage.CHINESE` | `zh` | 🇨🇳 中文 | `zh-CN` | `zh-CN` | จีนตัวย่อ (Simplified Chinese) |
| `AppLanguage.VIETNAMESE` | `vi` | 🇻🇳 Tiếng Việt | `vi-VN` | `vi-VN` | ภาษาเวียดนาม |
| `AppLanguage.INDONESIAN` | `id` | 🇮🇩 Bahasa Indonesia | `id-ID` | `id-ID` | รองรับทั้ง `"id"` และ `"in"` ของ Android รุ่นเก่า |

---

## 2. สถาปัตยกรรม KMP (`commonMain` / `androidMain` / `iosMain`)

```
composeApp/src/
├── commonMain/kotlin/com/skyliner2008/jarvis/i18n/
│   ├── SystemLocale.kt       # expect fun getSystemLanguageCode(): String
│   ├── AppLanguage.kt        # Enum, resolve(), AI/Alert/Live/Meeting/Greeting prompt helpers
│   ├── AppStrings.kt         # Strongly-typed 13-section string tree + stringsFor()
│   ├── LocaleManager.kt      # StateFlow<AppLanguage>, LocalStrings, ProvideAppStrings
│   ├── StringsTh.kt          # ไทย
│   ├── StringsEn.kt          # English
│   ├── StringsZh.kt          # 中文
│   ├── StringsVi.kt          # Tiếng Việt
│   └── StringsId.kt          # Bahasa Indonesia
├── androidMain/.../i18n/SystemLocale.android.kt   # Locale.getDefault().language
└── iosMain/.../i18n/SystemLocale.ios.kt           # NSLocale.preferredLanguages
```

- **Zero-Restart Reactive UI:** `App.kt` ครอบทั้งหมดด้วย `ProvideAppStrings` ทำให้ทุกหน้าจออ่าน `LocalStrings.current` และ recompose ทันทีที่เปลี่ยนภาษา
- **100% KMP Clean:** ไม่มี `java.*`, `System.currentTimeMillis()`, หรือ `synchronized` ในแพ็กเกจ `i18n/`
- **Persistence:** บันทึกใน SQLite `AppSetting("app_language")` ผ่าน `SettingsController.setAppLanguage()` (โหลดตอนเปิดแอปและอัปเดต `LocaleManager` ทันที)
- **Headless Test Compatibility:** ค่าเริ่มต้นในหน่วยความจำของ `LocaleManager` คือ `AppLanguage.THAI` เพื่อให้ unit test เดิม (`DynamicModelTest`, `PetModeTest`) ที่ตรวจข้อความฐานภาษาไทยผ่าน 100% โดยไม่เปลี่ยนพฤติกรรม ขณะที่ runtime จริงโหลดค่าจาก DB (default `SYSTEM`)

---

## 3. จุดสลับภาษาใน UI

1. **TopBar 1-Tap Switcher (`JarvisTopBar.kt` + `App.kt`):** ปุ่มธงชาติ/🌐 มุมบน เปิด `DropdownMenu` เลือกได้ทั้ง Auto และ 5 ภาษาทันทีจากหน้าหลัก
2. **Settings (`SettingsDialog.kt`):** การ์ด **Language / ภาษา** ด้านบนสุดพร้อม `FlowRow` ของ `FilterChip` ทั้ง 6 ตัวเลือก
3. **Chart Widget Settings (`TradingChartScreen.kt`):** รองรับเลือก Locale ของ TradingView/Lightweight Charts ครบทั้ง 5 ภาษา และซิงก์อัตโนมัติเมื่อเปลี่ยนภาษาแอป

---

## 4. ขอบเขตการแปล UI (ครบทุกหน้าจอ — 13 หมวด)

- **Core & Chat:** `App.kt`, `JarvisTopBar`, `JarvisWelcome`, `ChatInputBar`, `LiveModePanel`, `OfflineBanner`, `MessageBubble`, และรายการตรวจสอบสิทธิ์ 9 ข้อใน `MainActivity.kt`
- **Settings & Backup:** `SettingsDialog` (ทุก section, Gemini Multi-Key Dialog, Backup/Restore, Model Tester)
- **Live / Avatar / Drive / Vision:** `AlwaysLiveScreen`, `AvatarModeScreen`, `DriveModeScreen`, `PetSettingsDialog`, `FaceEnrollmentScanner`, `VisionTestScreen` (รวม keyword จับอารมณ์หลายภาษาใน `AlwaysLiveOverlayHost`)
- **Specialist Modes:** `MeetingScreen`, `TranslateScreen` (ชื่อภาษาปลายทางทั้ง 14 ภาษาแปลตามภาษา UI)
- **Automation, Charts, Backtest & Tools:** `AutomationScreen`, `TradingChartScreen`, `SymbolPickerDialog`, `BacktestScreen`, `ToolListScreen`
- **MT5 Terminal & Auto-Trading:** `TradingTerminalScreen`, `TerminalOverviewTab`, `TerminalTradeTab`, `TerminalHistoryTab`, `TerminalEventsTab`, `TerminalSettingsTab`, `TerminalConnectionTab`, `TerminalEditPositionDialog`, `AutoTradingScreen`, `RiskStatusCard`

---

## 5. การซิงก์ภาษา AI, Voice, Alert, TTS และกราฟ

| ระบบ | ไฟล์หลัก | พฤติกรรมเมื่อเปลี่ยนภาษา |
|---|---|---|
| Chat & External Providers | `JarvisPersona.kt` | ต่อท้าย `[APP LANGUAGE OVERRIDE]` ใน `CHAT_SYSTEM_PROMPT` และ `EXTERNAL_SYSTEM_PROMPT` (ไทยคืนค่าว่าง รักษา prompt เดิม 100%) |
| Live Voice & Avatar Mode | `JarvisPersona.kt`, `JarvisViewModel.kt` | ฉีด directive ภาษาใน `LIVE_SYSTEM_PROMPT` + `PET_LIVE_SYSTEM_PROMPT`; `setAppLanguage()` ล้าง resumption handle และ reconnect Live session อัตโนมัติถ้ากำลังฟังอยู่ พร้อมคำทักทายตามภาษาใหม่ |
| Background Trading Alerts | `TradingAlertEvaluator.kt` | อ่าน `app_language` จาก DB แล้วฉีด `alertStyleDirective()` ให้ AI สรุปแจ้งเตือนเป็นภาษาที่ผู้ใช้เลือก |
| Live Voice Alert & Android TTS | `LiveVoiceAlertEngine.kt` | ตั้งค่า `tts.language = Locale.forLanguageTag(lang.bcp47)` ก่อนพูดทุกครั้ง และส่ง system prompt/คำสั่งเสียงตามภาษาที่เลือก |
| Meeting Auto-Summary | `SpecialistSessionController.kt` | ใช้ `meetingSummaryPrompt()` สรุปผลการประชุมและหัวข้อ translation log ตามภาษา UI |
| Trading Charts | `ChartController.kt`, `JarvisViewModel.kt` | ซิงก์ `chartLocale` (`th-TH`, `en-US`, `zh-CN`, `vi-VN`, `id-ID`) อัตโนมัติเมื่อเปิดแอปและเมื่อเปลี่ยนภาษา |

---

## 6. การทดสอบ

- `composeApp/src/commonTest/kotlin/com/skyliner2008/jarvis/I18nTest.kt` ตรวจสอบ:
  - `AppLanguage.fromCode()` และ `SYSTEM.resolve()` (รวมรหัสเดิม `"in"` → `INDONESIAN` และ fallback → `ENGLISH`)
  - ความครบถ้วนและไม่ซ้ำกันของ string packs ทั้ง 5 ภาษาในทุก 13 หมวด + ชื่อภาษาแปล 14 ภาษา + ชื่อวัน 7 วัน + prompt/greeting helpers
  - การทำงานของ `[APP LANGUAGE OVERRIDE]` ใน `JarvisPersona` สำหรับ Chat, External, Live, และ Pet Mode

---

## 📎 Related Docs
- [[index]] — Wiki Home
- [[JarvisViewModel]] — State Orchestration
- [[LiveGeminiService]] — Live Voice Session
- [[Meeting_And_Translate_Modes]] — โหมดประชุม & แปลภาษาสด
- [[Avatar_Mode]] — โหมด Avatar Godot 4.7
- [[Current_Tasks]] — สถานะงานปัจจุบัน
