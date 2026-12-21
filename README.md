# 🤖 PersonalAIBot — JARVIS for Android

[![Kotlin](https://img.shields.io/badge/Kotlin-2.1-blue.svg?style=flat&logo=kotlin)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose-Multiplatform-orange.svg?style=flat)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Gemini](https://img.shields.io/badge/AI-Gemini%204%20%26%203.5%20Free%20Tier-green.svg?style=flat&logo=google-gemini)](https://ai.google.dev/)
[![Release APK](https://img.shields.io/github/v/release/skyliner2008/PersonalAIOnMobile?color=brightgreen&label=Download%20Release%20APK&logo=android)](https://github.com/skyliner2008/PersonalAIOnMobile/releases)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)


> **✨ ล่าสุด v1.2.0 (2026-12-21) — Multi-Language UI & AI Sync + Gemini 4 Free-Tier Super-Stack:**
> - **Multi-Language UI & AI Sync (i18n):** รองรับ **5 ภาษา + Auto-Detect** (🇹🇭 ไทย · 🇺🇸 English · 🇨🇳 中文 · 🇻🇳 Tiếng Việt · 🇮🇩 Bahasa Indonesia · 🌐 Auto) ครบทุกหน้าจอด้วย KMP `CompositionLocal` (`LocalStrings`) สลับภาษาได้ทันทีโดยไม่ต้องรีสตาร์ทผ่านปุ่มธงชาติบน TopBar หรือ Settings → Language พร้อมซิงก์ภาษา AI (Chat / Live Voice / Avatar / External Providers), แจ้งเตือนตลาด, Android TTS, สรุปการประชุม และ Trading Chart อัตโนมัติ
> - **Live Voice & Avatar:** อัปเกรดเสียงหลักเป็น **`gemini-4-live`** (∞ RPM/RPD · 65K TPM · TTFA เร็วกว่า 3.8 >3×), แปลสด **`gemini-4-live-translate`**, ประชุม **`gemini-transcribe-live-1`** (50K TPM), และแบ่งงานเบื้องหลังให้ `LiveWorker` 3–4 ถัง (∞ RPD) โดยไม่แย่ง TPM เสียงหลัก
> - **Chat & Free Tier (+29,800 RPD):** `gemini-3.5-flash-lite` + `gemini-3.1-flash-lite` (1,000 RPD @ 250K TPM) → spillover อัตโนมัติไป **`gemma-4-31b-it` / `gemma-4-26b-a4b-it`** (+28,800 RPD) พร้อม **`gemini-4-hydrogen`** (20 RPD reserve), **`gemini-embedding-2`** (1K RPD), และ **`gemini-decision-2`** (10K RPD)
> - **Avatar Mode & On-Device AI:** หุ่นยนต์ 3D Godot 4.7 (`:avatar` process) + 3-model Vision (SFace ONNX, MediaPipe Gesture, EfficientDet-Lite0) + `VisionTestScreen` + **EmbeddingGemma 2** บนเครื่อง
> - **Security, APK & KMP:** ตัด API keys/MT5 token ออกจาก DB backup อัตโนมัติ, ลบ `JarvisService` stub (กันแครช Android 14+), ปิด Activity leak ใน `AvatarStageHost`, ตัด non-arm64 native libs + เปิด R8 + ลบ 4 unused deps, และล้าง JVM-only lock/clock ออกจาก `commonMain` 100%
>
> 📜 อ่านบันทึกการอัปเดตย้อนหลังทั้งหมดได้ที่ [CHANGELOG.md](CHANGELOG.md) และสถาปัตยกรรมเชิงลึกที่ `.obsidian-wiki/00_System/index.md`

## 🌟 ระบบหลัก (Core Systems)

### 🎙️ 1. Live Voice & Voice Profile ↔ Identity
- **Gemini Live API** — สนทนาสดด้วยเสียง (PCM 16kHz) latency ต่ำมากด้วยโมเดลหลัก `gemini-4-live` (Fast Default Mode) รองรับการขัดจังหวะ (barge-in) และ flush คิวเสียงอัตโนมัติ
- **Multi-Language UI & AI Sync** — สลับภาษาแอปทันทีระหว่าง ไทย / English / 中文 / Tiếng Việt / Bahasa Indonesia / 🌐 Auto ผ่าน TopBar หรือ Settings พร้อมซิงก์ภาษา AI, เสียง Live/TTS, แจ้งเตือนตลาด, สรุปประชุม และกราฟเทรด
- **30 Voice Profiles** — เสียงหญิง/ชาย หลายน้ำเสียงและอารมณ์ เลือกได้จาก Settings หรือสั่งด้วยเสียง ("เปลี่ยนเสียงเป็น Leda") — เปลี่ยนแล้ว AI ทักทายยืนยันด้วยเสียงใหม่ทันที
- **เสียงผูกกับตัวตน** — เสียงหญิงพูดลงท้าย "ค่ะ" / เสียงชาย "ครับ" อัตโนมัติ จำข้าม session ผ่าน Core Memory
- **Vision (ตาของ JARVIS)** — เปิดกล้องให้ AI มองโลกจริง พูดสรุปสิ่งที่เห็นทันทีโดยไม่ต้องถามซ้ำ, OCR อ่านข้อความ, Object Detection (AR Overlay), สลับ vision provider ตามโมเดลหลักอัตโนมัติ
- **Live Tool Bridge** — โมเดล Live สั่ง tool ผ่าน native function calling ตรง และประสานงานกับเครื่องมือภายนอกได้อย่างแม่นยำ

### 📱 2. Always AI Live Mode & Device Control (โหมดควบคุม)
- **Full-Screen Live Mode (`AlwaysLiveScreen.kt`)** — อวตารหุ่นยนต์ 3D เคลื่อนไหวตามอารมณ์ 10 สถานะ พร้อมวงแหวน Audio Visualizer 36 แท่ง สลับกล้องหน้า/หลัง และย่อเป็นมินิวิจเจ็ตได้
- **Mini Floating Robot Overlay (`FloatingWidgetService.kt`)** — อวตารมินิ (~80dp) ลอยบนหน้าจอทุกแอป แตะลากย้ายตำแหน่งอิสระ ดูดติดขอบจอ และแตะสองครั้งเพื่อขยายเต็มจอ
- **Hands-Free Full Mobile Automation** — รองรับคำสั่งเสียงควบคุมฮาร์ดแวร์ ปรับเสียง, ไฟฉาย, ความสว่าง, มีเดีย, ล็อกหน้าจอ, ปลุกหน้าจอ, เปิดแอป และนำทาง Google Maps
- **UI Automation (Android Accessibility Service)** — อ่านโครงสร้างหน้าจอ (`device_read_screen`), แตะปุ่ม (`device_tap`), พิมพ์ข้อความ (`device_type_text`) และเลื่อนหน้าจอ (`device_scroll`)
  - `device_read_screen` อ่านทุกหน้าต่างที่โต้ตอบได้ (รวม dialog/popup ขอสิทธิ์) รวมถึงปุ่มไอคอนที่ไม่มีข้อความ แต่ละรายการมีพิกัดกึ่งกลาง `@(x,y)` ให้ส่งต่อเป็น `device_tap(x, y)` ได้ทันที และจำกัดไว้ 80 รายการต่อครั้ง (`ScreenSnapshotFormatter.kt`)
  - gesture (tap/scroll) มี timeout 3 วินาที — ไม่ค้าง Live session แม้ระบบปฏิเสธ gesture
  - `device_screenshot` จับภาพหน้าจอจริง (API 30+) ส่งเข้า Gemini Live ผ่านท่อเดียวกับกล้อง — อ่านแผนที่/รูป/กราฟ/WebView ที่ a11y tree อ่านไม่ออกได้
  - `device_gesture` (กดค้าง, ปัด 4 ทิศ, ลาก) และ `device_type_text(submit=true)` กดส่ง/ค้นหาบนคีย์บอร์ดได้จริง
  - `device_open_app` รอหน้าจอเปลี่ยนแล้วแนบสรุปหน้าจอแรกกลับมาให้ AI ทันที

### 🧠 3. Advanced 6-Layer Memory Engine
- **Layer 1: Core Memory** — จำข้อมูลตัวตนผู้ใช้/AI (identity จัดการผ่าน tool/Settings เท่านั้น กัน heuristic ทับ)
- **Layer 2: Working Memory** — บันทึกประวัติการคุยลง SQLite ทันที (Context Tracking)
- **Layer 3: Archival Memory** — Semantic Search / Vector Embeddings (EmbeddingGemma 2 ในเครื่องผ่าน ONNX หรือ Gemini Cloud — แยก vector space ต่อโมเดล, re-embed อัตโนมัติ)
- **Layer 4: GraphRAG Knowledge Graph** — โครงข่ายความสัมพันธ์แนวคิด + retrieval จริงผ่าน `recall_memory`
- **Layer 5: Memory Consolidation** — "Sleep Cycle" สรุปและย้ายความจำระยะสั้นไประยะยาว (auto-trigger เมื่อแชทสะสม 200 ข้อความ — รวบทั้งหมดในรอบเดียว เหลือ 100 ข้อความล่าสุด)
- **Layer 6: LLM-Wiki (Obsidian)** — ระบบ "สมองส่วนนอก" ที่ AI และมนุษย์จัดการร่วมกันผ่าน Markdown

### 📊 4. Trading Intelligence บนมือถือ (TV-Powered & Unified SMC)
- **ระบบปลุก AI (คาดการณ์ล่วงหน้า)** — ปัจจัย ~115 ตัว 15 หมวดเป็น "นาฬิกาปลุก" เมื่อเกิดเหตุการณ์ AI ดูภาพ 5TF (M1/M5/M15/H1/H4 + DXY/US10Y หรือ BTC/BTC.D + ข่าว) แล้วตัดสินเองว่าควรแจ้งไหม; ระบบเรียนรู้ผลของทุกปัจจัยตามสภาพแวดล้อมและลดชั้นตัวที่ไร้ประโยชน์เอง — แยกจาก Signal Alert (สัญญาณยืนยันเมื่อแท่งปิด)
- **Indicator Alert Provider** — คำนวณ EMA20/50/200, EMA 14/60 Near-Cross & Golden/Death Cross, RSI14, MACD, Stoch, CCI, Bollinger Bands, ATR เองจากแท่งเทียน cache แม่นกว่า TradingView scanner
- **SMC Alert Provider** — ตรวจสอบโครงสร้างตลาด 5 มิติ: Premium/Discount zones, BOS/CHoCH, Order Blocks, FVG และ Liquidity Sweeps
- **Deep Analysis Suite ครบ 5 มิติ** — LSD state + confluence, Orderflow Delta, Fibo Score, Momentum, Squeeze (9 fields) พร้อม TV local fallback
- **Multi-Timeframe ทุก tool** — ระบุ TF ได้ด้วย suffix `symbol@TF` เช่น `XAUUSD@15m` (1m/5m/15m/30m/1h/4h/1D)
- **Chart Dashboard (Lightweight Charts v5.1, offline)** — กราฟ multi-pane ในตัวแอป, overlays EMA/SMA/DC/BB ทุกช่วงพีเรียด, แสดงโซน SMC และจุดสัญญาณ SIG ย้อนหลัง

### 🔔 5. Alert System V2 (ระบบเฝ้าติดตามตลาด)
- **Actionable Notifications** — แจ้งเตือนพร้อมปุ่ม **"🛑 หยุดแจ้งเตือน" / "🔁 แจ้งเตือนซ้ำ"** (manifest receiver ทำงานได้แม้แอปถูกฆ่า)
- **Voice Alert Delivery** — เปิดระบบเสียงพูดแจ้งเตือนเป็นค่าเริ่มต้น พร้อมปลุกหน้าจอขึ้นมาแจ้งเตือนอัตโนมัติแม้ปิดหน้าจออยู่
- **Adaptive Interval** — tick หลักทุก 30 วินาที **ตรงนาฬิกา** (วินาทีที่ 3 และ 33 — เห็นแท่งที่เพิ่งปิดภายในไม่กี่วินาที) + เร่งเช็คอัตโนมัติเมื่อราคาใกล้เป้า (<0.1% → 30 วิ, <0.5% → 1 นาที)
- **เน็ตหลุด ≠ AI เสีย** — ระบบปลุก AI ไม่พักโมเดลเมื่อมือถือไม่มีเน็ต และแจ้งแบบเงียบว่า "มือถือต่ออินเทอร์เน็ตไม่ได้" · ตรวจคำตัดสินของ AI เทียบกราฟจริงจาก logcat ได้ด้วย `python -X utf8 tools/logcat_wake_verdict_audit.py logcat.txt`
- **AlertFieldCatalog** — dropdown ตอนสร้าง alert เลือกได้เฉพาะ tool/field ที่ดึงค่าได้จริง ป้องกันการตั้งเงื่อนไขผิดพลาด
- **สำรอง/กู้คืน & ดูแลพื้นที่** — Settings → สำรอง / กู้คืนข้อมูล (การเรียนรู้ .json, ฐานข้อมูล .zip, Google Drive) และลบ OHLCV ที่ไม่ได้ใช้เกิน 30 วันอัตโนมัติ
- **14+ Preset ลัด** — ราคาถึงเป้า, RSI Overbought/Oversold, Golden/Death Cross, Discount/Premium Zone, Bollinger Squeeze, EMA 14/60 Convergence ฯลฯ

### 🔌 6. Provider System — Multi-Key, Fallback & Auto-Test
- **Providers ปัจจุบัน**: Gemini / OpenRouter / Groq / MiniMax
- **Gemini Multi API Key** — เพิ่ม/แก้/ลบ key ได้หลายอัน หมุนเวียนอัตโนมัติเมื่อติด Limit 429/503
- **Dynamic Model Fallback Chain** — ดึงโมเดลจริงจาก API Google เรียงลำดับตามความเร็ว Flash models และคัดกรองโมเดล 404 ออกอัตโนมัติ
- **Cross-Provider Fallback** — สลับข้ามค่ายไป Groq / OpenRouter ทันทีเมื่อ Gemini ติดโควต้า
- **Model Auto-Tester** — ทดสอบ chat + tool calling ทุกโมเดลอัตโนมัติ

### 🤖 7. Custom Tools — AI สร้าง/แก้/ลบเครื่องมือตัวเอง
- **CRUD ครบวงจรผ่าน AI** — `system_create_agent_tool` (สร้าง/แก้ไข), `system_list_agent_tools` (ดูรายการ), `system_delete_agent_tool` (ลบ)
- **Persist ข้าม session** — บันทึกลง `custom_agent_tools/*.json` โหลดกลับอัตโนมัติตอนเปิดแอป ใช้ได้ทั้งโหมด chat และ live
- **Template Argument Interpolation & Formula Mode** — คำนวณสูตรคณิตศาสตร์และแทนที่ค่าตัวแปรแม่นยำ

### 📁 8. File Tools & Attachments
- **แนบไฟล์ในแชท** — ปุ่ม 📎 แนบได้สูงสุด 5 ไฟล์ (รูป/PDF/DOCX ส่ง inline ให้ Gemini วิเคราะห์; ไฟล์ text ฝังเข้า prompt)
- **file_write รองรับ .xlsx จริง** — เขียน Excel ด้วย zip+XML ในตัว ไม่ต้องพึ่งไลบรารีภายนอก
- **Security Guard** — ป้องกัน path traversal, ควบคุมนามสกุลไฟล์ที่อนุญาต และจำกัดการอ่านไม่เกิน 200K ตัวอักษร

### 🏥 9. JARVIS Diagnostic Engine (Self-Healing)
- **Autonomous Health Verification** — ตรวจสอบการเชื่อมต่อ API, ความถูกต้องของข้อมูล และความสมบูรณ์ของฐานข้อมูลอัตโนมัติ
- **Price Source Sync** — เปรียบเทียบราคาจากหลายแหล่ง (Yahoo, OANDA, TV) เพื่อตรวจสอบ Delay
- **Log Hygiene** — ปิดบัง API key (masking) ใน logcat ป้องกันข้อมูลรั่วไหล

---

## 📊 10. mt5-core-server — Trading Intelligence Engine (Node.js)

> **Status: Production = V26.26 (Modular Codebase & Verification Pass 2026-05-23)**  
> **Runtime ปัจจุบัน: `engineMode: M15_WALL_SCALPING` — decision path ลดรูปเหลือ IndicatorPipeline + PriceMap wall detection**

- **M15 Wall Scalping Simplification** — กลยุทธ์เริ่มต้นเฉพาะ `SCALPING`; wall registry คง identity ข้าม cycle; M15/M30/H1/H4 เป็น anchor, M1/M5 เป็น confirmation
- **V26.26 Modular Codebase** — แยก helpers จาก `autoTradingService.ts` เป็นโมดูลย่อย `decisionLogger.ts` + `strategySelector.ts`
- **Context Levels & Pine Script V8.5** — Daily Pivot Points, Session VWAP, Auto-Fibonacci และ Pine Script สำหรับดู Wall Map บน TradingView
- **Analytics Scripts** — คำสั่งวิเคราะห์ประสิทธิภาพการเทรด:
  ```bash
  # แบบที่ 1: วิเคราะห์แบบระบุวันที่เฉพาะเจาะจง (เช่น วันนี้)
  npm run analyze 2026-09-09

  # แบบที่ 2: วิเคราะห์ภาพรวมทั้งหมด (All Time)
  npm run analyze
  ```

### 🔗 MT5 Full Agent Control (Broker-First)

> **Status: 🟢 Stable (21 MT5 Tools)** — Mobile (KMP) → mt5-core-server (Node.js:8090) → Python Bridge → MetaTrader5 API

- **Broker-First Data** — ราคา, volume, positions, OHLCV จาก MT5 Broker โดยตรง
- **Full Account Control** — equity, balance, margin, P&L, symbols, positions, orders, history, batch close/break-even
- **Advanced Intelligence Suite** — Market Scanner, Correlation Radar, Sentiment Gauge, Institutional Flow, Economic Radar, Trade Journal (AI scoring)
- **Audit Trail** — บันทึกทุก trade action ที่ AI สั่ง พร้อมคะแนนคุณภาพ

---

## 🛠️ Prerequisites (ข้อกำหนดพื้นฐาน)

- **Java JDK 21** (มีมาพร้อม Android Studio ในโฟลเดอร์ `jbr`)
- **Android Studio** เวอร์ชันล่าสุด
- **Node.js** (v18+) — สำหรับรัน `mt5-core-server`
- **Python 3.10+** — สำหรับ `mt5_bridge.py`

---

## 🛠️ Tech Stack (v2026)

| Layer | Technology | Status |
|-------|-----------|--------|
| Language | Kotlin 2.0 (KMP) | Stable |
| UI Framework | Jetpack Compose Multiplatform | Stable |
| Primary Brain | Gemini 3 Series (Free-Tier Optimized, Multi-Key) | Active |
| Primary Live Model | `gemini-3.1-flash-live-preview` (Native Audio, Low Latency) | Active |
| AI Providers | Gemini / OpenRouter / Groq / MiniMax (+ cross-provider fallback) | Active |
| Multimodal | Live Stream (PCM 16kHz + JPEG) | Active |
| Database | SQLDelight + SQLite Persistence | Active |
| Embedding (Mobile) | LocalOnnx (EmbeddingGemma 2 text q4, ~205MB offline, 768d) / Gemini `gemini-embedding-001` | Active |
| Background Service | Android Foreground (DataSync) + Accessibility Service + Manifest Alert Receivers | Active |
| Logic Controller | JarvisOrchestrator (Multi-Provider + Fallback) | Active |
| MT5 Core Server | Node.js + Express (port 8090) — M15_WALL_SCALPING | Active |
| MT5 Python Bridge | Python + MetaTrader5 API | Active |

---

## 📦 Tool Catalogue (Total: 100+ Tools)

### 📱 DEVICE CONTROL TOOLS (31 tools)
- `device_flashlight`: ควบคุมไฟฉาย (ON, OFF, TOGGLE)
- `device_volume`: ปรับระดับเสียง (UP, DOWN, MUTE, UNMUTE, SET %, STATUS) ทุกสตรีม
- `device_brightness`: ปรับความสว่างหน้าจอ (SET %, AUTO)
- `device_media_control`: ควบคุมการเล่นเพลง/สื่อ (PLAY, PAUSE, NEXT, PREV, STOP)
- `device_always_live`: สั่งเปิด/ปิดโหมด Always AI Live (โหมดควบคุม)
- `device_open_app`: เปิดแอปพลิเคชันใดๆ ในเครื่องด้วยชื่อภาษาไทยหรืออังกฤษ
- `device_navigate`: เปิด Google Maps ดูสถานที่หรือเริ่มนำทาง Turn-by-turn
- `device_send_email`: เปิดหน้าต่างเขียนอีเมลพร้อมผู้รับ หัวข้อ และเนื้อหา
- `device_add_calendar`: บันทึกนัดหมายลง Google Calendar
- `device_make_call` & `device_send_sms`: โทรออกและส่งข้อความ SMS
- `device_set_alarm`: ตั้งนาฬิกาปลุกในระบบ Android
- `device_open_url` & `device_search_web`: เปิดเว็บเบราว์เซอร์หรือค้นหา Google
- `device_read_screen`: อ่านข้อมูลหน้าจอปัจจุบันผ่าน Accessibility Service (ทุกหน้าต่าง + พิกัด `@(x,y)` ต่อ element)
- `device_screenshot`: จับภาพหน้าจอจริงส่งให้ AI ดู (Android 11+)
- `device_tap`: แตะปุ่มด้วยข้อความ, view id (แบบสั้นได้) หรือพิกัดจาก `device_read_screen`
- `device_gesture`: กดค้าง / ปัดซ้าย-ขวา-บน-ล่าง / ลากวัตถุ
- `device_type_text`: พิมพ์ข้อความลงในช่องที่โฟกัสอยู่
- `device_scroll`: เลื่อนหน้าจอขึ้นหรือลง
- `device_press_button`: สั่งปุ่มระบบ (Back, Home, Recents, Notifications, Screenshot, Lock Screen, Wake Screen)
- `device_get_app_info`: ตรวจสอบชื่อแอปและหน้าต่างที่กำลังเปิดใช้งานอยู่
- `device_battery_status` & `device_wifi_status`: ตรวจสอบสถานะแบตเตอรี่และเครือข่าย WiFi

### 🧠 BUILT-IN & SYSTEM TOOLS (21 tools)
- `calculate`: คำนวณนิพจน์คณิตศาสตร์
- `get_current_datetime`: ข้อมูลวันเวลาและปฏิทินไทย (วันในสัปดาห์, เดือนไทย, ปี พ.ศ., เวลา Asia/Bangkok)
- `remember_fact`: บันทึกข้อมูลลงความจำระยะยาว
- `recall_memory`: Semantic search จากฐานความรู้
- `convert_units`: แปลงหน่วยสากลและหน่วยไทย (ไร่, งาน, ตารางวา)
- `set_reminder`: ตั้งการเตือน/TODO
- `format_json`: จัดรูปแบบ JSON
- `translate_text`: แปลภาษา
- `summarize_text`: สรุปข้อความยาว
- `search_web`: ค้นหาเว็บ
- `identity_update`: AI ปรับแต่งตัวตน/ข้อมูลผู้ใช้เมื่อถูกสั่ง
- `analyze_and_display_report`: ส่งรายงานยาวลงแชทแล้วพูดสรุป
- `chart_dashboard_control`: ควบคุมหน้ากราฟ เปิด/ปิดกราฟ, ปรับ layout และ indicators
- `system_run_diagnostics`: ตรวจสุขภาพระบบ (Self-healing)
- `system_check_connectivity`: ตรวจการเชื่อมต่อ API
- `system_create_agent_tool`: AI สร้าง/แก้ไข tool เอง (persist ข้าม session)
- `system_list_agent_tools`: ดูรายการ custom tools
- `system_delete_agent_tool`: ลบ custom tool
- `voice_summary`: สรุปเฉพาะส่วนที่พูดในโหมดเสียง
- `mt5_place_order` / `mt5_close_position`: alias ส่ง/ปิดออเดอร์ MT5

### 📊 TRADING TOOLS (29 tools)
- `trading_signal_anticipation`: ⏰ ระบบปลุก AI (คาดการณ์ล่วงหน้า) — create / scan / list_factors / config (เปิด-ปิดปัจจัย, งบการปลุก) / learning / inspect / recommend / status
- `trading_price`: ราคา Real-time (Stocks/Crypto/Forex/Gold — TV primary + fallback)
- `trading_market_snapshot`: ภาพรวมตลาดตามกลุ่มอุตสาหกรรม
- `trading_top_gainers` / `trading_top_losers`: หุ้น/สินทรัพย์ที่พุ่ง/ดิ่งแรงสุด
- `trading_technical_analysis`: TA (RSI, MACD, BB, EMA) รองรับทุกช่วงเวลา @TF
- `trading_multi_timeframe`: ความสอดคล้องทุก TF (W → 15m)
- `trading_bollinger_scan` / `trading_oversold_scan` / `trading_overbought_scan` / `trading_volume_breakout`: Scanners
- `trading_sentiment`: อารมณ์ตลาด
- `trading_news`: ข่าวการเงิน 6 แหล่ง
- `trading_combined`: TA + News + Sentiment
- `trading_fundamental_analysis`: ปัจจัยพื้นฐาน
- `trading_fear_greed`: 🌡️ Crypto Fear & Greed Index
- `trading_macro_calendar`: 📅 ปฏิทินเศรษฐกิจ ForexFactory แปลงเวลาไทยแม่นยำ
- `trading_economic_data`: 🇺🇸 ข้อมูลเศรษฐกิจสหรัฐฯ จาก FRED
- `trading_correlation_matrix`: Correlation ระหว่างสินทรัพย์
- `trading_position_sizing`: คำนวณขนาดไม้ตามความเสี่ยง
- `trading_crypto_overview`: ข้อมูลตลาด Crypto จาก CoinGecko
- `trading_deep_analysis_suite`: วิเคราะห์ 5 มิติ (LSD, Orderflow, Fibo, Momentum, Squeeze)
- `trading_harmonic_scan`: Harmonic Patterns
- `trading_elliot_modern_analysis`: Elliott Wave แบบ Modern
- `trading_strategy_signal`: สัญญาณจากกลยุทธ์ Quantpedia คำนวณในเครื่อง
- `trading_signal_stats`: สถิติผลการเทรดย้อนหลังและผลจริง (Win rate / R-multiple)
- `automation_manage_alerts`: จัดการแจ้งเตือนเงื่อนไขราคาและสัญญาณเทรด
- `automation_manage_schedule`: จัดการงานอัตโนมัติตามเวลา

### 🔗 MT5 BRIDGE TOOLS (21 tools)
- **Core Actions:** `trading_mt5_order`, `trading_mt5_close_position`, `trading_mt5_modify_position`
- **Core Agent:** `trading_mt5_account_info`, `trading_mt5_list_positions`, `trading_mt5_list_orders`, `trading_mt5_list_history`, `trading_mt5_candles`, `trading_mt5_symbol_info`, `trading_mt5_symbol_search`, `trading_mt5_analyze`, `trading_mt5_close_all`, `trading_mt5_break_even_all`, `trading_mt5_snapshot`, `trading_mt5_trade_actions`
- **Advanced Intelligence:** `trading_mt5_market_scanner`, `trading_mt5_correlation_radar`, `trading_mt5_sentiment_gauge`, `trading_mt5_institutional_flow`, `trading_mt5_economic_radar`, `trading_mt5_trade_journal`

### 📈 SMC TOOLS (5 tools)
- `trading_smc_analysis`: Full SMC Dashboard
- `trading_smc_sweeps`: ตรวจจับการกวาดสภาพคล่อง (MTF Liquidity Sweeps)
- `trading_smc_liquidity`: โซนสภาพคล่อง MTF พร้อมดาวระดับความสำคัญ
- `trading_smc_orderblocks`: ตรวจจับ Order Blocks และ Fair Value Gaps (FVG)
- `trading_smc_structure`: ตรวจสอบ Market Structure (BOS / CHoCH, Premium/Discount)

### 📚 STRATEGY LIBRARY (3 tools)
- `strategy_list` / `strategy_search` / `strategy_explain`: คลังกลยุทธ์ Quantpedia 60 แบบ พร้อมคำอธิบายและแนวคิด

### 📁 FILE MANAGEMENT (7 tools)
- `file_list`, `file_read`, `file_write` (รองรับ **.xlsx จริง**), `file_delete`, `file_analyze` (OCR/PDF), `file_move`, `file_search`

### 📷 CAMERA, VISION & VOICE (7 tools)
- `vision_activate` / `vision_deactivate`: เปิด/ปิดตา AI
- `camera_analyze_scene`: วิเคราะห์ภาพจากกล้อง
- `camera_detect_objects`: ตรวจจับวัตถุ (AR Overlay)
- `camera_read_text`: สแกนอ่านตัวหนังสือ (OCR)
- `camera_switch_provider` / `camera_switch_mode`: สลับผู้ให้บริการกล้องและโหมดการทำงาน
- `voice_get_profiles` & `voice_set_profile`: จัดการและเปลี่ยนโปรไฟล์เสียง AI (30 เสียง)

---

## 🚀 Roadmap

1. **Rich Chat Rendering** — แสดงตาราง / รูป / กราฟ / infographic ในแชท
2. **Multi-Agent Orchestration (Swarm)** — กระจายงานให้ AI Agent เฉพาะทางทำงานร่วมกัน
3. **Portfolio Hub** — ติดตามพอร์ตการลงทุนและวิเคราะห์ P&L แบบละเอียด
4. **Strategy Backtester & Evolution** — พัฒนาและค้นหาพารามิเตอร์กลยุทธ์ด้วยระบบพันธุกรรม (Genetic Evolution)
5. **Hardware Extension** — เชื่อมต่อ Smart Home / อุปกรณ์สวมใส่ (Wearables)

---

## 📚 เอกสารอ้างอิง (Obsidian Wiki)

- `.obsidian-wiki/00_System/index.md` — สารบัญใหญ่ของระบบ
- `.obsidian-wiki/00_System/log.md` — บันทึกการพัฒนาทั้งหมด
- `.obsidian-wiki/01_Architecture/` — สถาปัตยกรรมระบบมือถือและ AI
- `.obsidian-wiki/02_Components/Always_AI_Live_Mode.md` — เอกสารระบบโหมดควบคุมและอวตาร 3D
- `.obsidian-wiki/02_Components/Rive_Avatar_Engine.md` — ระบบ Rive Avatar Engine และ 6-Layer Parallel State Machine
- `.obsidian-wiki/04_Tasks/` — บันทึก Changelog และแผนงานรายวัน
- `.obsidian-wiki/07_Trading_Intelligence/` — รายละเอียดระบบการเทรด mt5-core-server และ Unified SMC
