# JARVIS Wiki Index

ศูนย์รวมเอกสารของโปรเจค `PersonalAIBot (JARVIS)` — Personal AI Assistant & Trading Intelligence Platform บน Android / iOS (`composeApp`) พร้อม 3D Godot Avatar และระบบ `mt5-core-server`  
ใช้เป็น **สมองส่วนนอก (External Brain)** สำหรับทั้งการพัฒนาแอปและระบบเทรด

> **อัพเดทล่าสุด**: 2026-12-21 — Multi-Language UI & AI Sync (TH/EN/ZH/VI/ID + Auto), Gemini 4 Free-Tier Super-Stack, P0/P1 Hardening, APK Optimization (-60+ MB), KMP `commonMain` Cleanup

---

## 🗂️ Sitemap

### 00 System — ระบบเอกสาร
| ไฟล์ | หน้าที่ |
|---|---|
| [[index]] | จุดเริ่มต้นของ wiki (หน้านี้) |
| [[log]] | บันทึกการเปลี่ยนแปลงล่าสุด (2026-09-20 ถึงปัจจุบัน) + ลิงก์ archive |
| [[schema]] | โครงสร้างและแนวทางการจัดหมวดหมู่เอกสาร |
| [[prompt]] | บริบทและแนวทาง prompt/system behavior |
| [[project_progress_summary]] | สรุปภาพรวมความคืบหน้าโปรเจค |

### 01 Architecture — สถาปัตยกรรม
| ไฟล์ | หน้าที่ |
|---|---|
| [[overview]] | ภาพรวมสถาปัตยกรรมแอป (Android/iOS `composeApp` + `mt5-core-server`) |
| [[04_AutoTrading_Workflow]] | Workflow ของ Auto Trading Engine |
| [[multi_provider_architecture]] | Multi-Provider AI Architecture (Gemini, OpenRouter, Groq, NIM, MiniMax) |
| [[memory_strategy]] | แนวทางจัดการ memory หลายชั้น (Vector, Graph, Episodic, Sleep Cycle) |
| [[vision_system]] | ระบบภาพ กล้อง และ Vision Pipeline (ML Kit + SFace + MediaPipe) |

### 02 Components — ส่วนประกอบหลัก
| ไฟล์ | หน้าที่ |
|---|---|
| [[Model_Policy_Free_Tier]] | **นโยบายโมเดล Gemini 4 Free Tier** — Live 4, LiveWorker, Flash-Lite + Gemma 4 spillover (+28.8K RPD), Embedding 2, Decision 2 |
| [[GeminiService]] | การเชื่อมต่อโมเดลหลัก, multi-key rotation, Gemma 4 spillover และ orchestration |
| [[LiveGeminiService]] | Live session (`gemini-4-live`), VAD, resumption, compression, tool bridge |
| [[LiveToolBridge]] | Bridge ระหว่าง Live interaction กับ tools และ Boss/Assistant async jobs |
| [[JarvisViewModel]] | State orchestration ฝั่ง UI และ Phase 1–5 Controllers |
| [[I18n_MultiLanguage]] | **ระบบหลายภาษา (i18n)** — 5 ภาษา + Auto-Detect (TH/EN/ZH/VI/ID), สลับทันทีผ่าน TopBar/Settings + ซิงก์ AI/Live/Alert/TTS/Chart |
| [[LocalEmbeddingSystem]] | On-Device **EmbeddingGemma 2** (ONNX q4, BPE tokenizer, vectorSpace separation) |
| [[Always_AI_Live_Mode]] | ระบบ Always AI Live (Full-screen, Floating Widget, Wake-on-voice, Keyguard) |
| [[Meeting_And_Translate_Modes]] | โหมดประชุม (`gemini-transcribe-live-1`) และแปลภาษาสด (`gemini-4-live-translate`) |
| [[Avatar_Mode]] | **Avatar mode**: หุ่น Godot 4.7 (`:avatar` process) + 3-model vision (SFace, MediaPipe Gesture, EfficientDet-Lite0) + VisionTestScreen |
| [[Pet_Godot_Lab]] | ตัวละครเกม Godot (`pet_godot/`): rig + ท่าทาง + อุปกรณ์ + ตา shader + 12 skits + ฉากข้อมูลโฮโลแกรม 3D |
| [[Pet_Avatar_Canvas]] | *(ถอดออกแล้ว 2026-10-01)* หน้าสัตว์เลี้ยงแบบ Compose Canvas — เก็บเป็นประวัติ |
| [[Pet_Robot_3D]] | *(ถอดออกแล้ว 2026-10-01)* Engine หุ่น 3D แบบเฟรม Blender — เก็บเป็นประวัติ |

### 03 Tools — เครื่องมือ
| ไฟล์ | หน้าที่ |
|---|---|
| [[catalogue]] | สารบัญเครื่องมือทั้งหมดที่เปิดให้ agent ใช้งาน (75+ tools) |

### 04 Tasks — งานและสถานะ
| ไฟล์ | หน้าที่ |
|---|---|
| [[Current_Tasks]] | งานปัจจุบัน สถานะล่าสุด และ Next Steps |
| [[App_Review_Checklist]] | เช็คลิสต์ 15 หมวดของแอปมือถือ |
| [[Changelog_2026-09-16_Free_Tier_Model_Policy_And_Agent_Tasks]] | นโยบาย Free Tier, Live Modes & Agent Multi-Session |
| [[Changelog_2026-09-16_Live_Voice_Review_Fixes]] | ปรับปรุง Live Voice, Barge-in, Resumption & Compression |
| [[Changelog_2026-09-09_Gemini_3_1_Live_Model_Primary]] | ประวัติการปรับ Live Model Primary & Fallback |
| [[Changelog_2026-09-09_Keyboard_IME_AdjustResize_Fix]] | แก้ปัญหาคีย์บอร์ด IME & Edge-to-Edge Insets |
| [[Changelog_2026-09-08_Keyguard_Lockscreen_Overlay_Fix]] | แก้ปัญหา Lockscreen Keyguard & Auto-Sleep |
| [[Changelog_2026-09-08_Live_Voice_Connection_Latency]] | ลด Latency การเชื่อมต่อ Live Voice |
| [[Changelog_2026-09-08_Voice_Alert_Delivery]] | ระบบเสียงพูดแจ้งเตือนและปลุกหน้าจอ |
| [[Changelog_2026-09-06_JARVIS_Device_Control]] | ระบบควบคุมเครื่องด้วย Accessibility (18 tools) |

### 05 Android Skills — ทักษะ Android
- [[agp-9-upgrade]] | [[edge-to-edge]] | [[gradle-troubleshooting]]
- [[migrate-xml-views-to-jetpack-compose]] | [[navigation-3]]
- [[play-billing-library-version-upgrade]] | [[r8-analyzer]]

### 06 Gemini Skills — ทักษะ Gemini API
- [[gemini-api-dev]] — Gemini API Development Guide
- [[gemini-live-api-dev]] — Gemini Live API (WebSocket, Streaming)

### 07 Trading Intelligence — ระบบวิเคราะห์การเทรด & Wake Engine
> 📚 เริ่มจาก [[Trading_Intelligence_MOC]] เพื่อดูเส้นทางอ่านทั้งหมด

- **Foundation**: [[01_Market_Cycles_Wyckoff]] → [[02_Institutional_Mechanics_ICT]] → [[03_Execution_SMC_V10]]
- **Analysis**: [[04_Momentum_and_Scanners]] → [[05_Sentiment_Analysis_Logic]] → [[06_The_Ultimate_Checklist_V12.5]] → [[07_Advanced_Analysis_V12.5]]
- **Modern Stack**: [[08_Universal_Trading_Unity_V14.4]] → [[10_Global_Insights_V16.0]] → [[11_MT5_Full_Agent_Control_V17]]
- **V20–V26 Architecture**: [[17_PerAgent_ModelRanking_V20]] | [[18_V20_Agent_Coordination_Audit]] | [[Smart_Fallback_and_Token_Management]] | [[55_UnifiedZoneExecutionQuality_V2625]] | [[56_ModularCodebaseRefactoring_V2626]] | [[57_DeepDecoupling_AutoTradingService_V2627]]
- **V27–V29 Wake Engine & Fundamentals**: [[63_Unified_SMC_Watch_Mode_Plan]] | [[64_Unified_SMC_App_Integration]] | [[65_AI_Strategy_Supervisor]] | [[66_WakeEngine_Live_Backup_V29]] | [[67_Device_Wake_Alert_Audit]] | [[68_Stock_Fundamental_Financial_Engine]] | [[69_OHLCV_Indicator_Foundation_V27]] | [[70_WakeTrigger_Architecture_V28]]

### 08 Charts Hub
- [[Knowledge_Hub]] | [[Lightweight Charts]] | [[Android wrapper  Lightweight Charts]] | [[iOS wrapper  Lightweight Charts]]

### 09 Roadmap — แผนพัฒนา
| ไฟล์ | หน้าที่ |
|---|---|
| [[00_AI_Agent_Trader_Pro_Roadmap]] | Roadmap หลักของ AI Trading Platform |
| [[08_Mobile_AI_Trading_Intelligence_Plan]] | แผน Mobile AI Trading Intelligence & Closed-Loop |
| [[07_architecture_reform_plan]] | แผนปฏิรูปสถาปัตยกรรม |
| [[01_mt5_core_server_plan]] | แผนพัฒนา `mt5-core-server` |
| [[04_Pro_AI_Trader_Roadmap]] | Pro AI Trader Roadmap |

---

## สถานะปัจจุบัน (2026-12-21)
- **Mobile App (`composeApp`, v1.2.0):** Android production-ready — Multi-Language UI & AI Sync (TH/EN/ZH/VI/ID + Auto), Gemini 4 Free Tier Super-Stack (`gemini-4-live`, `gemini-4-live-translate`, `gemini-transcribe-live-1`, `Flash-Lite` + `Gemma 4` spillover, `gemini-embedding-2`, `gemini-decision-2`), Godot 4.7 `:avatar` + 3-model Vision + EmbeddingGemma 2 + Wake Engine V29, R8 enabled, arm64 ABI trimmed, KMP `commonMain` concurrency/clock cleaned.
- **iOS (`iosMain`):** `commonMain` ปลอด JVM clock/lock/Volatile แล้ว; เหลือเพียง `.format(...)` และ native iOS implementations (`AVAudioEngine`, `AVFoundation`, `Speech`).
- **Database:** SQLDelight `JarvisDatabase` v20 (139 queries verified 100%).
- **mt5-core-server:** Node.js server + Python MT5 bridge (แนะนำทำ SQLite retention/VACUUM บน `mt5-core.db` 994 MB และอัปเกรด `@google/generative-ai` → `@google/genai`).

**Links**: [[catalogue]] | [[Model_Policy_Free_Tier]] | [[I18n_MultiLanguage]] | [[Avatar_Mode]] | [[Trading_Intelligence_MOC]] | [[Current_Tasks]] | [[log]]
