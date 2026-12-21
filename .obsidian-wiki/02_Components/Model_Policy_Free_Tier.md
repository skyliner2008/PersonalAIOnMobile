# 🎛️ นโยบายเลือกโมเดล (Gemini API — Free Tier Maximization)

อ้างอิงจาก AI Studio Rate Limits console ของ project จริง (**2026-12-21**) และเอกสาร Gemini API / Live API ทางการ

---

## 1. ข้อเท็จจริงของ Free Tier (อัปเดต 2026-12-21)
- โควตาเป็นของ **project ไม่ใช่ของ API key** — multi-key เพิ่มโควตาได้เมื่อแต่ละ key มาจากคนละ project/บัญชี
- **RPD รีเซ็ตเที่ยงคืน Pacific** (ประมาณ 14:00–15:00 น. ตามเวลาไทย)
- **Live API (WebSocket BidiGenerateContent):** 5 โมเดลสนทนา + 4 โมเดลเฉพาะทาง ได้ **RPM ไม่จำกัด / RPD ไม่จำกัด** (จำกัดเฉพาะ TPM: `65K` สำหรับ Live 3.x/4, `1M` สำหรับ `2.5 Flash Native Audio`, `50K` สำหรับ `Transcribe Live 1`, `20K` สำหรับ `4 Live Translate`) — ส่วน `gemini-live-1` (20 RPD) และ `gemini-live-duplex-1` (5 RPD) มีเพดานรายวัน จึงถูกจัดให้อยู่หลังกลุ่ม Unlimited เสมอ
- **Chat Text-out (`generateContent`):**
  - **Tier 1 — High-Volume Chat (250K TPM, full tools & multimodal):** `gemini-3.5-flash-lite` (500 RPD) + `gemini-3.1-flash-lite` (500 RPD) = **1,000 RPD**
  - **Tier 2 — Ultra-High-RPD Spillover (16K TPM, 30 RPM):** `gemma-4-31b-it` (14,400 RPD) + `gemma-4-26b-a4b-it` (14,400 RPD) = **+28,800 RPD** เมื่อ Flash-Lite ทั้งสองตัวหมดโควตารายวัน (ระบบคุม system prompt ≤ 6K chars และตัด Google Search grounding อัตโนมัติให้พอดี 16K TPM)
  - **Tier 3 — Frontier Reasoning Reserve (250K TPM, 5 RPM, 20 RPD/ตัว):** `gemini-4-hydrogen`, `gemini-helium`, `gemini-3.8-flash`, `gemini-3.6-flash`, `gemini-3-flash` = **100 RPD** (เปิดให้เลือกเองใน Settings / AutoTrading ไม่ใช้ในสายแชทอัตโนมัติ)
  - **Paid-only (0/0 Free Tier):** `gemini-4-neon`, `gemini-4-carbon`, `gemini-3.1-pro`, `gemini-2.5-pro` — ถูกติดธง `isFree = false` เพื่อซ่อนเมื่อเปิด "Show free models only"
- **Specialized Free Tier APIs:**
  - **Decisions API (`gemini-decision-2`):** **200 RPM / 50K TPM / 10,000 RPD** (0 output tokens) — รองรับผ่าน `GeminiDecisionClient`
  - **Cloud Embeddings (`gemini-embedding-2`):** **100 RPM / 30K TPM / 1,000 RPD** — ใช้เป็นหลักใน `GeminiEmbeddingProvider` พร้อมแยก `vectorSpace` อัตโนมัติ
  - **Batch Audio Transcription (`gemini-transcribe-1`):** **30 RPM / 100K TPM / 300 RPD** (เพิ่มขึ้น 12× จาก `3.5-transcribe`)

---

## 2. การจัดสรรบทบาทโมเดลในแอป (`ModelConfig` + `LiveWorker` + `LiveSpecialistService`)

### 2.1 โหมดเสียงสด & Avatar (`LiveGeminiService`)
| ลำดับ | โมเดล | โควตา Free Tier | บทบาท |
|---|---|---|---|
| 1 | `gemini-4-live` (ค่าเริ่มต้น) | ∞ RPM / ∞ RPD · 65K TPM · 128K ctx | เสียงหลัก (Fast Default Mode: ไม่ส่ง `thinking_config` → TTFA เร็วกว่า 3.8 >3×, รองรับ tool ทุกตัว) |
| 2 | `gemini-3.8-live` | ∞ RPM / ∞ RPD · 65K TPM | สำรองเสียงหลัก #1 |
| 3 | `gemini-3.1-flash-live-preview` | ∞ RPM / ∞ RPD · 65K TPM | สำรองเสียงหลัก #2 (Gemini 3 Flash Live) |
| 4 | `gemini-3.8-live-extended-thinking` | ∞ RPM / ∞ RPD · 65K TPM | สำรองเสียงหลัก #3 |
| 5 | `gemini-2.5-flash-native-audio-preview-12-2025` | ∞ RPM / ∞ RPD · **1M TPM** | สำรองสุดท้าย (TPM สูงสุด 1 ล้าน) |

- ผู้ใช้เดิมจะได้รับ one-time auto-upgrade (`live_model_upgraded_2026_12_21`) ไปยัง `gemini-4-live` ครั้งเดียว จากนั้นเคารพการเลือกของผู้ใช้ตลอด

### 2.2 Live Workers เบื้องหลัง (`LiveWorker` — แยก TPM จากเสียงหลักเสมอ)
`LiveWorker.activeVoiceModel` ซิงก์กับโมเดลเสียงที่ผู้ใช้อยู่เสมอ ทำให้ worker **ไม่แย่ง TPM ของเสียงหลัก** — เมื่อย้ายเสียงหลักไป `gemini-4-live`, โมเดล `gemini-3.1-flash-live-preview` จึงว่างขึ้นมาร่วมเป็น worker pool ทำให้มีถัง Unlimited-RPD แยกกัน 3–4 ถัง:

| ชนิดงาน (`Kind`) | ลำดับโมเดล Worker | ใช้กับ |
|---|---|---|
| `THINKING` / `GENERAL` / `SEARCH` | `gemini-3.8-live` → `gemini-3.1-flash-live-preview` → `2.5-native-audio` (1M TPM) → `3.8-extended-thinking` | วิเคราะห์ปลุก AI (Wake Engine), Strategy Supervisor, สรุปแจ้งเตือน, search/translate/summarize จาก Live |
| `HEAVY` | `2.5-native-audio` (**1M TPM**) → `gemini-3.8-live` → `gemini-3.1-flash-live-preview` | ข้อความยาว > 12,000 ตัวอักษร |

### 2.3 โหมดประชุม & โหมดแปลภาษา (`LiveSpecialistService`)
| โหมด | โมเดลหลัก | โมเดลสำรอง (Auto-fallback) | โควตา Free Tier |
|---|---|---|---|
| บันทึกการประชุม (`MEETING`) | `gemini-transcribe-live-1` | `gemini-3.5-transcribe-live` | ∞ RPM / ∞ RPD · **50K TPM** (2.5× เดิม), 88 ภาษา |
| แปลภาษาสด (`TRANSLATE`) | `gemini-4-live-translate` | `gemini-3.5-live-translate-preview` | ∞ RPM / ∞ RPD · 20K TPM, เริ่มแปล <2 วิ, ต่อเนื่อง 60 นาที |

### 2.4 แชทพิมพ์ & งานเบื้องหลัง (`GeminiService` + `TradingAlertEvaluator`)
| ลำดับ | โมเดล | โควตา Free Tier | หมายเหตุ |
|---|---|---|---|
| 1 | `gemini-3.5-flash-lite` | 500 RPD · 250K TPM | แชทหลัก (งดส่ง `temperature` ตามคู่มือ migration) |
| 2 | `gemini-3.1-flash-lite` | 500 RPD · 250K TPM | แชทสำรอง #1 (รวม Flash-Lite = 1,000 RPD) |
| 3 | `gemma-4-31b-it` | **14,400 RPD** · 16K TPM | Spillover อัตโนมัติเมื่อ Flash-Lite หมด (ตัด Google Search + คุม prompt) |
| 4 | `gemma-4-26b-a4b-it` | **14,400 RPD** · 16K TPM | Spillover #2 (รวม Gemma 4 = +28,800 RPD) |
| Opt-in | `gemini-4-hydrogen`, `gemini-helium`, `3.8/3.6/3-flash` | 20 RPD/ตัว · 250K TPM | เลือกใช้เองใน Settings หรือ AutoTrading |

---

## 3. กติกาการตัดโมเดลเก่า/ตาย (Deprecated & Shut-Down)
- ตัดโมเดลที่ปิดบริการหรือโควตาต่ำกว่ามาตรฐานออกจาก seed/fallback ทั้งหมด: `gemini-1.0-*`, `gemini-1.5-*`, `gemini-2.0-*`, `gemini-2.5-flash`, `gemini-2.5-flash-lite` (เหลือ 20 RPD), `gemini-3.5-flash`, `gemini-3.7-flash`, `gemini-4-argon`, `text-embedding-004`
- `SettingsController` ทำ auto-migrate ค่าเก่าที่บันทึกใน SQLite ไปยัง `DEFAULT_MAIN_MODEL` (`gemini-3.5-flash-lite`) และ `DEFAULT_LIVE_MODEL` (`gemini-4-live`) อัตโนมัติ
- ใน Settings UI แสดงป้ายโควตา Free Tier ต่อท้ายชื่อโมเดล (เช่น `[Free 500/วัน · 250K TPM]`, `[Free 14.4K/วัน · 16K TPM]`, `[Free ∞/วัน · 65K TPM]`, `[Paid only]`) และเปิดใช้ตัวกรอง **Show free models only** สำหรับ provider `gemini` ได้แล้ว

---
**Links**: [[LiveGeminiService]] | [[Always_AI_Live_Mode]] | [[Avatar_Mode]] | [[LocalEmbeddingSystem]] | [[index]]
