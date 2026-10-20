# 🧠 Local Embedding System (EmbeddingGemma 2)

ระบบการสร้าง Vector Embeddings ภายในตัวเครื่อง (On-device) เพื่อรองรับการค้นหาความจำแบบ Offline และเพิ่มความส่วนตัวของข้อมูล

## 📋 ข้อมูลทางเทคนิค (Technical Specs)

- **Model**: EmbeddingGemma 2 (Google DeepMind, 6 ต.ค. 2026, Apache-2.0) — ใช้เฉพาะส่วนข้อความ ไม่โหลด vision/audio encoder
- **Source**: `onnx-community/embeddinggemma-2-ONNX` pin commit `daa72c51243991dfcaf9f9137d2c573d8f7790c0`
- **Format**: ONNX q4 — `model_q4.onnx` (~0.5 MB graph) + `model_q4.onnx_data` (~174 MB น้ำหนัก, external data)
- **Download รวม**: ~205 MB (tokenizer.json 32 MB ถูกแปลงเป็น `tokenizer.bin` ~6 MB แล้วลบทิ้ง)
- **Dimensions**: **768** native (`sentence_embedding` — mean pool + projection + L2 อยู่ในโมเดลแล้ว) ตรงกับ `EMBEDDING_TARGET_DIMS` ไม่ต้อง pad
- **Context**: โมเดลรับ 8K token — แอปตัดที่ `MAX_TOKENS = 2048` (รวม `<bos>`/`<eos>`)
- **Language Support**: หลายภาษา รวมภาษาไทย
- **Runtime**: ONNX Runtime Android 1.23.0 (ตรวจแล้วว่ารันโมเดลนี้ได้ผลเท่ากับ ORT 1.31 บน PC)
- **vectorSpace**: `"embeddinggemma-2"` · **relevanceFloor**: 0.70

### Model I/O
| ชื่อ | รูป | หมายเหตุ |
| :--- | :--- | :--- |
| `input_ids`, `attention_mask` | int64 [1, n] | |
| `image_features`, `video_features`, `audio_features` | float [0, 512] | ส่ง tensor ว่าง (ไม่ใช้ภาพ/เสียง) |
| `sentence_embedding` | float [1, 768] | ใช้ output นี้ (ไม่เฉลี่ยเองจาก `last_hidden_state`) |

### Task prefix (สำคัญต่อคุณภาพ — โมเดลฝึกแบบ asymmetric)
`LocalOnnxEmbeddingProvider.promptFor(taskType)` เติมให้ก่อนส่งเข้าโมเดล:
- `RETRIEVAL_QUERY` → `task: search result | query: `
- `RETRIEVAL_DOCUMENT` (และ taskType อื่นที่ไม่รู้จัก) → `title: none | text: `
- `SEMANTIC_SIMILARITY` → `task: sentence similarity | query: ` (มี classification / clustering / QA / fact checking / code retrieval ด้วย)

## 🏗️ สถาปัตยกรรม (Architecture)

| ไฟล์ | หน้าที่ |
| :--- | :--- |
| `commonMain/.../embedding/EmbeddingProvider.kt` | interface — `vectorSpace`, `relevanceFloor`, `fitToTargetDimension()` |
| `commonMain/.../embedding/LocalOnnxEmbeddingProvider.kt` | stub ฝั่ง common: เติม task prefix → delegate |
| `androidMain/.../embedding/AndroidLocalOnnxManager.kt` | ดาวน์โหลด, สร้าง tokenizer cache, ORT session, inference |
| `androidMain/.../embedding/GemmaBpeTokenizer.kt` | tokenizer Kotlin ล้วน (BPE + byte fallback) |
| `commonMain/.../embedding/EmbeddingProviderRegistry.kt` | เลือก provider: user pref → local → Gemini |
| `commonMain/.../memory/JarvisMemoryManager.kt` | เก็บ/ค้น/re-embed `ArchivalMemory` |

1. **Streaming Download**: Ktor `prepareGet` เขียนลง `.part` แล้วค่อย rename — ไฟล์ขาดกลางทางไม่ถูกนับว่าเสร็จ · ไฟล์ที่มีแล้วข้าม (ต่อจากที่ค้างได้) · ตรวจ HTTP status และขนาดเทียบ Content-Length
2. **External data**: graph อ้าง `model_q4.onnx_data` ด้วยชื่อ — ทั้งสองไฟล์ต้องอยู่โฟลเดอร์เดียวกันและห้ามเปลี่ยนชื่อ
3. **Pure Kotlin Tokenizer** (`GemmaBpeTokenizer`) — ให้ id ตรงกับ HF `tokenizers`:
   - normalizer แทน `' '` ด้วย `▁` (ไม่เติม ▁ นำหน้า) · ทั้งข้อความเป็น "คำ" เดียว
   - BPE แบบ HF `Word::merge_all` (heap รวมคู่ rank ต่ำสุดก่อน, เสมอกันเอาซ้ายสุด) — O(n log n) ไม่ใช่วนทุก merge 515k รอบ
   - ตัวอักษรที่ไม่มีใน vocab → byte token `<0xXX>` ตาม UTF-8 · ห่อด้วย `<bos>`=2 … `<eos>`=1
   - โหลดครั้งแรก: `android.util.JsonReader` อ่านแบบ stream เฉพาะ `model.vocab`/`model.merges` (~3.5 วิ บน S22 Ultra) → เขียน `tokenizer.bin` → ครั้งต่อไปโหลด cache ~1.2 วิ
   - เก็บเป็น primitive array: ตัวอักษรเดี่ยว 19,227 ตัว, byte 256, merges 514,906 คู่ (open addressing `LongArray`)
4. **Vector space tagging** (DB P19): `ArchivalMemory.embedding_model` เก็บ `vectorSpace` ของ vector · ค้นเฉพาะแถวที่ตรงกับโมเดลของ query (`getArchivalEmbeddingsInSpace`)
5. **Re-embed**: `JarvisMemoryManager.backfillEmbeddings()` ทำแถวที่ไม่มี vector / ไม่ระบุโมเดล / ของโมเดลอื่น (ยกเว้น Raw Transcript) เรียงตามความสำคัญ จนหมด — cloud หยุดเมื่อพลาดครั้งแรก (เว้น 700 ms/ครั้ง), local ข้ามแถวที่พลาดและหยุดเมื่อพลาดติดกัน 3 แถว, Mutex กันรันซ้อน · เรียกจาก `JarvisOrchestrator.reembedMemory()` ตอนเปิดแอป, หลังดาวน์โหลดโมเดล และหลัง sleep cycle
6. **Raw Transcript** (`Raw Transcript (pre-sleep):`) ไม่ถูก embed / ค้น / ส่งกลับตอน fallback (`getArchivalByImportance`) — P20 ล้าง vector ที่เคยทำไป
7. **โหลดครั้งเดียว**: `loadModel()` มี Mutex และข้ามถ้าโหลดแล้ว (กดปุ่ม "✓ Ready" ซ้ำเคยสร้าง session ใหม่แล้วปิดตัวที่กำลังใช้) · ลบไฟล์เก่าบน IO thread

## 🎙️ การใช้ใน Live

- **เปิดเซสชัน**: Live ได้ Core Memory (key–value) + ประวัติแชทล่าสุด — ไม่ใช้ embedding
- **ระหว่างคุย**: `recall_memory` → `JarvisOrchestrator.onRecallMemory` → `searchRelevantFacts` (EmbeddingGemma 2) — กฎข้อ 19 ใน
  `JarvisPersona.LIVE_RULES` (และข้อ 15 ของ pet prompt) สั่งให้เรียกก่อนตอบเรื่องในอดีต/เรื่องส่วนตัว · คำอธิบาย tool เป็นไทยบอกว่าใช้เมื่อไร
  (เดิมอังกฤษบรรทัดเดียว และ log 2026-10-13 ทั้งวันไม่มีการเรียกเลย)
- **`remember_fact`**: บันทึก Core Memory + ความจำระยะยาว 1 แถว (value พร้อม vector) — เดิม 2 แถวซ้ำความหมาย
- **หลังคุย**: บทพูดของ Live ถูกบันทึกลง `ChatMessage` → sleep cycle เรียกจาก Live ด้วย (`liveTurnCompleteFlow` / ปิด Live,
  `JarvisViewModel.triggerSleepCycleIfDue`) · ล้มเหลวแล้วรอ 10 นาทีก่อนลองใหม่
- **มัลติโมดัลยังไม่ใช้**: แอปโหลดเฉพาะส่วนข้อความ — ส่วนภาพ (+~109 MB) / เสียง (+~189 MB) ยังไม่มีงานที่คุ้ม
  (Live ฟัง/เห็นเองได้, ข้อความถอดเสียงให้ผลค้นแบบเดียวกัน) · เหมาะถ้าจะทำ "ความจำภาพ" ในอนาคต

## 🚀 ประสิทธิภาพ (Performance)

| ที่ทดสอบ | ผล |
| :--- | :--- |
| PC (x86, ORT 1.31) | ~97 ms ต่อข้อความ 47 token · RAM ของ session ~82 MB (น้ำหนักถูก map จากไฟล์) |
| S22 Ultra (แอปอยู่หน้าจอ, log ผู้ใช้ 2026-10-13) | 32 token 80 ms · 52 token 118 ms · 133 token 314 ms (~2.3 ms/token) · **2048 token 9.3 วิ** |

ความจำปกติ (สรุป/ข้อเท็จจริง) สั้นกว่า 150 token จึงใช้ไม่ถึง 0.35 วิ · ข้อความยาวช้าแบบทวีคูณ — Raw Transcript ของ sleep cycle
(~20k ตัวอักษร) จึงถูกข้าม ไม่ embed และไม่ค้น (`content NOT LIKE 'Raw Transcript (pre-sleep):%'`) ·
re-embed รอบแรก 16 แถว 54 วิ ส่วนใหญ่เป็น transcript 5 แถว (~9 วิ/แถว)

## ✅ การตรวจสอบ (2026-10-13)

- `GemmaBpeTokenizerTest.matchesHuggingFaceTokenizer` — ตรงกับ HF ครบ 613 ข้อความ (ไทย/อังกฤษ/emoji/ช่องว่างซ้อน/ข้อความยาว 3,446 token) · รันเองด้วย `EG2_TOKENIZER_DIR` (โฟลเดอร์ที่มี `tokenizer.json` + `reference.json`)
- vector ที่มือถือสร้าง เทียบกับ ORT บน PC: cosine 0.992–0.998 (16 แถว — ต่างจากการคำนวณ q4 บน ARM/x86) · `tokenizer.bin` บนมือถือตรงกับ tokenizer.json ทุกส่วน
- ทดสอบคำถามไทย 6 ข้อกับความจำ 6 ชิ้น (Python): ถูกอันดับ 1 ครบ · คะแนนเรื่องที่เกี่ยว 0.72–0.84, ไม่เกี่ยว 0.52–0.71 → `relevanceFloor = 0.70` (Gemini ยังใช้ 0.65)
- ยืนยันกับความจำจริง 19 แถวบนมือถือ (review รอบ 2): คำถามที่มีคำตอบ 6 ข้อ อันดับ 1 ถูกครบ (0.73–0.80) · คำถามที่ไม่มีคำตอบ
  (แพ้อาหาร/แฟน/รถ) สูงสุด 0.67 → ไม่มีผลผ่านเกณฑ์ · ผลที่ผ่านเกณฑ์ยังมีเรื่องข้างเคียงปน (เช่น "บอสอยู่ที่ไหน" ได้ปรัชญาชีวิต 0.75 ตามมา) — LLM คัดเอง
- `model_q4.onnx_data` ถูก mmap (Rss 0 MB หลังโหลด — โหลดหน้าเมื่อใช้)
- ความจำซ้ำ: คู่ที่ cosine ≥ 0.95 มี 2 คู่ (#4/#9, #15/#16) — sleep cycle สร้าง fact ซ้ำความหมาย (ยังไม่ได้ทำ dedupe)

## 🛠️ วิธีการบำรุงรักษา (Maintenance)

- **ไฟล์**: `context.filesDir/embeddinggemma2/` — `model_q4.onnx`, `model_q4.onnx_data`, `tokenizer.bin`
- **ไฟล์เก่า** `multilingual_mini_lm_q4.onnx` / `multilingual_tokenizer.json` ถูกลบอัตโนมัติตอนเปิดแอป
- **เปลี่ยนโมเดล**: แก้ `baseUrl`/ชื่อไฟล์ใน `AndroidLocalOnnxManager`, ตรวจชื่อ input/output (log `EmbeddingGemma 2 loaded — inputs=… outputs=…`), เปลี่ยน `VECTOR_SPACE` (ความจำทั้งหมดจะถูก re-embed เอง), ปรับ `relevanceFloor`, และถ้า tokenizer เปลี่ยนรูปแบบให้เพิ่ม `CACHE_VERSION`
- **tokenizer ใหม่**: สร้าง `reference.json` ด้วย `tokenizers.Tokenizer.from_file(...).encode(text).ids` แล้วรัน `matchesHuggingFaceTokenizer`

## 🔗 ระบบการเชื่อมต่อ (Device Pairing & Approval)

เพื่อให้การทำงานระหว่าง Android และ Core Server มีความปลอดภัย ระบบจึงใช้กลไกการ Pairing:
1. **Request**: แอปมือถือส่งคำขอเชื่อมต่อพร้อม Generated Token ไปยัง Server (`/api/auth/pair/request`)
2. **Approval**: ผู้ใช้ต้องเปิด Dashboard ของ Server ไปที่ Tab **System** เพื่อดูคำขอที่ค้างอยู่ (Pending Requests)
3. **Admin Verification**: การ Approve หรือ Reject ต้องใช้ `ADMIN_TOKEN` ในการยืนยันตัวตนเจ้าของเซิร์ฟเวอร์
4. **Token Issuance**: เมื่อ Approve แล้ว Server จะสร้าง API Token ให้มือถือใช้งานโดยอัตโนมัติ และมือถือจะเปลี่ยนสถานะเป็น `APPROVED`

## ⚠️ ข้อควรระวัง (Warnings)

- **Large Heap**: ต้องเปิดใช้งาน `android:largeHeap="true"` ใน `AndroidManifest.xml` เสมอ
- **อย่าเทียบ vector ข้ามโมเดล**: ขนาด 768 เท่ากันแต่คนละ space — ทุก vector ต้องบันทึกคู่กับ `vectorSpace`
- **อย่าลืม task prefix**: ไม่มี prefix คุณภาพการค้นหาตกชัดเจน
- **Gemini embedding**: ใช้ `gemini-embedding-001` ตัวเดียว (`text-embedding-004` ถูกปิด 14 ม.ค. 2026)

## 🐞 Bugfix Log

### 2026-10-13 — เปลี่ยน MiniLM → EmbeddingGemma 2 + แยก vector space
**ปัญหาเดิม**: vector ของ MiniLM (pad 384→768) ปนกับ Gemini ในคอลัมน์เดียว — cosine ข้ามโมเดลไม่มีความหมาย · `backfillEmbeddings()` ไม่มีใครเรียก และดูแค่ 100 แถว · `taskType` ไม่ถูกใช้ฝั่ง local · MiniLM ฝึกที่ 128 token แต่ตัดที่ 512
**Fix**: ดูหัวข้อด้านบน (DB P19, task prefix, re-embed อัตโนมัติ, tokenizer ใหม่, ลบ `LocalKotlinTokenizer`/`embedWithFallback`)

### 2026-05-03 — ปุ่ม "Download Local Model" ไม่อัพเดตสถานะ
**อาการ**: กดดาวน์โหลดแล้ว Settings UI ไม่ขึ้นว่าสำเร็จ + เปิด-ปิด app ใหม่ ปุ่มยังเป็น "Download Local Model (120MB)" แม้ไฟล์โมเดลมีในเครื่องแล้ว

**Root cause** (3 จุด):
1. **`MainActivity.onDownloadLocalModel`** ห่อด้วย `lifecycleScope.launch { ... }` แล้ว return ทันที → suspend lambda กลับให้ caller (JarvisVM) ก่อน `downloadModelFiles()` จะเริ่ม → JarvisVM ตั้ง progress = 2f ทันที (log: "Model download complete" 5ms ก่อน "Downloading Multilingual model")
2. **`JarvisViewModel.init`** เรียก `onDownloadLocalModel(checkOnly=true)` แต่ไม่ได้ตรวจ `localOnnx.isAvailable()` หลัง init เพื่อมาร์ก progress = 2f → cold start ไม่ persist สถานะ "Ready"
3. **`JarvisViewModel.downloadLocalModel`** ตั้ง `_modelDownloadProgress.value = 2f` แบบ blind ไม่ verify ว่า OrtSession โหลดสำเร็จจริง

**Fix**:
- MainActivity: เปลี่ยน `lifecycleScope.launch` → `coroutineScope { ... }` (suspend ตรงกับ caller's contract)
- JarvisViewModel.init: เพิ่ม `if (localOnnx.isAvailable()) _modelDownloadProgress.value = 2f` หลัง checkOnly
- JarvisViewModel.downloadLocalModel: verify `isAvailable()` หลัง download เสร็จก่อนตั้ง 2f (ไม่งั้น fallback -1f)

---
**Last Updated**: 2026-10-13 (MiniLM-L12-v2 → EmbeddingGemma 2, DB P19 vector space)
**Status**: 🟢 ใช้งานบนเครื่องจริงแล้ว (ยังไม่ได้ทดสอบปุ่มดาวน์โหลดบนมือถือ — ไฟล์ถูก push ผ่าน adb)
