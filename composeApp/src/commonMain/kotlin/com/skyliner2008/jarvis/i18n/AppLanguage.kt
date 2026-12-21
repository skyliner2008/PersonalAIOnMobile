package com.skyliner2008.jarvis.i18n

/**
 * Supported application UI & AI response languages.
 *
 * [SYSTEM] automatically follows the device's system locale (falling back to [ENGLISH]
 * if the OS language is not one of the 5 bundled languages).
 */
enum class AppLanguage(
    val code: String,
    val flag: String,
    val nativeName: String,
    val bcp47: String,
    val chartLocale: String,
    val aiLanguageName: String,
) {
    SYSTEM(
        code = "system",
        flag = "🌐",
        nativeName = "Auto",
        bcp47 = "",
        chartLocale = "",
        aiLanguageName = "System"
    ),
    THAI(
        code = "th",
        flag = "🇹🇭",
        nativeName = "ไทย",
        bcp47 = "th-TH",
        chartLocale = "th_TH",
        aiLanguageName = "Thai (ภาษาไทย)"
    ),
    ENGLISH(
        code = "en",
        flag = "🇺🇸",
        nativeName = "English",
        bcp47 = "en-US",
        chartLocale = "en",
        aiLanguageName = "English"
    ),
    CHINESE(
        code = "zh",
        flag = "🇨🇳",
        nativeName = "简体中文",
        bcp47 = "zh-CN",
        chartLocale = "zh_CN",
        aiLanguageName = "Simplified Chinese (简体中文)"
    ),
    VIETNAMESE(
        code = "vi",
        flag = "🇻🇳",
        nativeName = "Tiếng Việt",
        bcp47 = "vi-VN",
        chartLocale = "vi_VN",
        aiLanguageName = "Vietnamese (Tiếng Việt)"
    ),
    INDONESIAN(
        code = "id",
        flag = "🇮🇩",
        nativeName = "Bahasa Indonesia",
        bcp47 = "id-ID",
        chartLocale = "id",
        aiLanguageName = "Indonesian (Bahasa Indonesia)"
    );

    /**
     * Resolves [SYSTEM] to a concrete bundled language using [systemCode].
     * Note: JVM/Android legacy locale returns "in" for Indonesian — handled alongside "id".
     */
    fun resolve(systemCode: String = getSystemLanguageCode()): AppLanguage {
        if (this != SYSTEM) return this
        val norm = systemCode.trim().lowercase().substringBefore("-").substringBefore("_")
        return when (norm) {
            "th" -> THAI
            "en" -> ENGLISH
            "zh" -> CHINESE
            "vi" -> VIETNAMESE
            "id", "in" -> INDONESIAN
            else -> ENGLISH
        }
    }

    /**
     * Authoritative language directive appended to [com.skyliner2008.jarvis.ai.JarvisPersona]
     * system prompts when the user selects a non-Thai language.
     * Returns empty string for [THAI] so the default Thai prompt remains byte-for-byte intact.
     */
    fun aiPromptLanguageOverride(isLiveVoice: Boolean = false, isPetMode: Boolean = false): String {
        val concrete = resolve()
        if (concrete == THAI) return ""
        val voiceExtra = if (isLiveVoice) {
            "\n- VOICE PRONUNCIATION: Speak naturally and fluently in ${concrete.aiLanguageName} with authentic native phrasing. " +
                "Do NOT use Thai particles (ครับ/ค่ะ/ฮับ) or Thai sentences unless the user explicitly speaks Thai. " +
                "Do NOT output markdown, bullet symbols, or emojis."
        } else {
            "\n- Use ${concrete.aiLanguageName} for all explanations, headings, tables, and summaries (keep ticker symbols and standard technical abbreviations like RSI, MACD, EMA, SMC, SL, TP intact)."
        }
        val petExtra = if (isPetMode) {
            "\n- Maintain your cute, playful, warm robotic pet personality in ${concrete.aiLanguageName} with short, lively 1-2 sentence replies."
        } else ""
        return """
            |[APP LANGUAGE OVERRIDE — HIGHEST PRIORITY]
            |The user has set the app interface language to ${concrete.aiLanguageName}.
            |- ALWAYS respond, greet, report tool results, and converse in ${concrete.aiLanguageName} by default, overriding any Thai-language rules written above.
            |- If the user explicitly writes or speaks in another language, you may adapt naturally to that turn, otherwise stick to ${concrete.aiLanguageName}.$voiceExtra$petExtra
        """.trimMargin()
    }

    /** Plain-text style directive for background AI alert summaries (TradingAlertEvaluator). */
    fun alertStyleDirective(): String = when (resolve()) {
        THAI -> "คุณคือ JARVIS ผู้ช่วยส่วนตัว พูดสั้น กระชับ สุภาพ เป็นมิตร ใช้ภาษาไทยเป็นหลัก " +
            "ตอบเป็นข้อความธรรมดาเท่านั้น ห้ามใช้ markdown ห้ามใส่หัวข้อหรือตาราง ห้ามใส่ code block หรือ chart"
        ENGLISH -> "You are JARVIS, a personal AI assistant. Be brief, clear, polite, and friendly in English. " +
            "Respond in plain text only. Do NOT use markdown, headers, tables, code blocks, or chart fences."
        CHINESE -> "你是私人AI助手 JARVIS。请用简洁、清晰、友好且礼貌的简体中文回答。" +
            "仅输出纯文本，禁止使用 Markdown、标题、表格、代码块或图表代码。"
        VIETNAMESE -> "Bạn là trợ lý AI cá nhân JARVIS. Trả lời ngắn gọn, rõ ràng, lịch sự và thân thiện bằng tiếng Việt. " +
            "Chỉ trả lời văn bản thuần túy, không dùng markdown, tiêu đề, bảng, code block hay biểu đồ."
        INDONESIAN -> "Anda adalah asisten AI pribadi JARVIS. Jawab singkat, jelas, sopan, dan ramah dalam Bahasa Indonesia. " +
            "Jawab hanya dengan teks biasa. Jangan gunakan markdown, judul, tabel, blok kode, atau grafik."
        SYSTEM -> ENGLISH.alertStyleDirective()
    }

    /** Live Voice signal alert summary instruction (LiveVoiceAlertEngine). */
    fun liveSignalAlertSystemPrompt(): String = when (resolve()) {
        THAI -> """
            [LIVE SIGNAL ALERT MODE]
            คุณกำลังทำหน้าที่เป็นเสียงแจ้งเตือนสัญญาณเทรดของ JARVIS ไม่ใช่นักวิเคราะห์แบบเต็มรูปแบบ
            วิเคราะห์ payload ที่ผู้ใช้ส่งมาแล้วพูดสรุปเป็นภาษาไทยให้กระชับ ชัดเจน และฟังจบเร็ว
            จำกัดคำตอบให้กระชับ: 1-2 ประโยค ประมาณ 25-40 คำ พูดสรุปให้จบประโยคอย่างสมบูรณ์ และลงท้ายด้วย ค่ะ เสมอ เพื่อให้เสียงแจ้งเตือนชัดเจนและเป็นธรรมชาติ
            ต้องกล่าวให้ครบเท่าที่ข้อมูลมี: Signal/Strategy และ Entry/SL/TP; ถ้าข้อมูลยาวเกิน ให้ตัด Context/Risk ก่อน แต่ห้ามตัดราคาและทิศทาง
            หากข้อมูลไม่ครบ ให้พูดเฉพาะข้อมูลที่มี ห้ามเดา ห้ามเพิ่มราคา อินดิเคเตอร์ ข่าว หรือเหตุการณ์ตลาด
            ห้ามรับประกันผลกำไร ไม่ต้องอธิบายเหตุผลเชิงลึก ไม่ต้องมีคำเกริ่น คำลงท้าย หรือคำเชิญให้ทำสิ่งอื่น
            จบคำตอบทันทีหลังข้อมูลสำคัญครบ
            พูดเป็นภาษาพูดต่อเนื่อง ไม่มี Markdown ไม่มีตาราง ไม่มี bullet และไม่พูดถึงกระบวนการคิดภายใน
        """.trimIndent()
        ENGLISH -> """
            [LIVE SIGNAL ALERT MODE]
            You are acting as JARVIS's voice trading signal announcer, not a full analyst.
            Analyze the payload and speak a concise, clear alert summary in natural English.
            Limit to 1-2 complete sentences (~25-40 words). Include Signal/Strategy and Entry/SL/TP whenever present; never omit direction or price levels.
            Do not fabricate numbers, indicators, or news. Never guarantee profits. No filler greetings or markdown/tables/bullets.
        """.trimIndent()
        CHINESE -> """
            [LIVE SIGNAL ALERT MODE]
            你现在担任 JARVIS 的交易信号语音播报员，而非完整分析师。
            请分析收到的信号数据，并用简洁、清晰、自然的简体中文语音播报。
            限制为 1-2 句完整的话（约 30-50 字），务必包含信号方向/策略以及入场价/止损/止盈（如有）；绝不遗漏价格与方向。
            切勿编造数字或新闻，不保证收益，不使用 Markdown、表格或列表。
        """.trimIndent()
        VIETNAMESE -> """
            [LIVE SIGNAL ALERT MODE]
            Bạn đang đóng vai giọng đọc cảnh báo tín hiệu giao dịch của JARVIS, không phải chuyên gia phân tích dài dòng.
            Hãy tóm tắt ngắn gọn, rõ ràng bằng tiếng Việt tự nhiên trong 1-2 câu hoàn chỉnh (~25-40 từ).
            Nêu đầy đủ tín hiệu/chiến lược và Entry/SL/TP nếu có; không bỏ sót hướng và mức giá. Không bịa số liệu, không đảm bảo lợi nhuận, không dùng markdown hay bảng.
        """.trimIndent()
        INDONESIAN -> """
            [LIVE SIGNAL ALERT MODE]
            Anda bertugas sebagai penyiar suara sinyal trading JARVIS, bukan analis penuh.
            Ringkas data sinyal dalam Bahasa Indonesia yang singkat, jelas, dan alami dalam 1-2 kalimat utuh (~25-40 kata).
            Sebutkan Sinyal/Strategi serta Entry/SL/TP yang tersedia; jangan hilangkan arah atau harga. Jangan mengarang angka, jangan menjamin profit, tanpa markdown atau tabel.
        """.trimIndent()
        SYSTEM -> ENGLISH.liveSignalAlertSystemPrompt()
    }

    /** Live Voice plain-read instruction (LiveVoiceAlertEngine). */
    fun liveReadAlertSystemPrompt(): String = when (resolve()) {
        THAI -> "[STRICT] หน้าที่ตอนนี้คืออ่านข้อความแจ้งเตือนที่ได้รับออกเสียงเป็นภาษาไทยตรงๆ ด้วยน้ำเสียงและบุคลิกข้างต้น ห้ามเพิ่มเติม ห้ามตอบโต้ ห้ามเรียกเครื่องมือ"
        ENGLISH -> "[STRICT] Read the received alert message aloud directly in natural English using the voice and persona above. Do not add commentary, converse, or call tools."
        CHINESE -> "[STRICT] 请直接用上述语气和人格以自然的简体中文朗读收到的提醒内容。不要添加额外内容、不要对话、不要调用工具。"
        VIETNAMESE -> "[STRICT] Đọc trực tiếp nội dung cảnh báo nhận được bằng tiếng Việt tự nhiên theo giọng điệu trên. Không thêm bình luận, không hội thoại, không gọi công cụ."
        INDONESIAN -> "[STRICT] Bacakan langsung pesan peringatan yang diterima dalam Bahasa Indonesia alami sesuai gaya di atas. Jangan menambah komentar, berdialog, atau memanggil alat."
        SYSTEM -> ENGLISH.liveReadAlertSystemPrompt()
    }

    /** Active Live Session alert injection prompt (LiveVoiceAlertEngine). */
    fun activeLiveAlertPrompt(fullText: String, liveSummary: Boolean): String = when (resolve()) {
        THAI -> if (liveSummary) {
            "[SYSTEM][แจ้งเตือนสัญญาณเทรด] ข้อมูล: $fullText\n" +
                "โปรดพูดแจ้งผู้ใช้เป็นภาษาไทย 1-2 ประโยค ระบุ Signal/ทิศทาง และ Entry/SL/TP เท่าที่มีในข้อมูล " +
                "ห้ามเดาหรือเพิ่มตัวเลข ห้ามใช้ markdown (การ์ดรายละเอียดลงแชทแล้ว)"
        } else {
            "[SYSTEM][แจ้งเตือน] $fullText\nโปรดแจ้งผู้ใช้สั้นๆ 1-2 ประโยคอย่างเป็นธรรมชาติ ห้ามใช้ markdown " +
                "เรียกสินทรัพย์ตามชื่อในข้อความนี้เท่านั้น ห้ามเอาสินทรัพย์จากบทสนทนาก่อนหน้ามาใส่"
        }
        ENGLISH -> if (liveSummary) {
            "[SYSTEM][Trading Signal Alert] Data: $fullText\n" +
                "Speak a concise 1-2 sentence alert in English stating the Signal/direction and available Entry/SL/TP. " +
                "Do not invent numbers or use markdown (details card is already in chat)."
        } else {
            "[SYSTEM][Alert] $fullText\nBriefly inform the user in 1-2 natural English sentences without markdown. " +
                "Only mention assets named in this alert."
        }
        CHINESE -> if (liveSummary) {
            "[SYSTEM][交易信号提醒] 数据：$fullText\n" +
                "请用 1-2 句简洁的简体中文语音告知用户信号方向及可用的入场价/止损/止盈。切勿编造数字或使用 Markdown（详情卡已发到聊天中）。"
        } else {
            "[SYSTEM][提醒] $fullText\n请用 1-2 句自然的简体中文简要告知用户，不要使用 Markdown，仅提及本提醒中的资产。"
        }
        VIETNAMESE -> if (liveSummary) {
            "[SYSTEM][Cảnh báo tín hiệu giao dịch] Dữ liệu: $fullText\n" +
                "Hãy thông báo bằng tiếng Việt 1-2 câu ngắn gọn nêu Tín hiệu/hướng và Entry/SL/TP có sẵn. " +
                "Không tự bịa số liệu, không dùng markdown (thẻ chi tiết đã gửi vào chat)."
        } else {
            "[SYSTEM][Cảnh báo] $fullText\nThông báo ngắn gọn 1-2 câu bằng tiếng Việt tự nhiên, không dùng markdown, chỉ nhắc đúng tài sản trong thông báo này."
        }
        INDONESIAN -> if (liveSummary) {
            "[SYSTEM][Peringatan Sinyal Trading] Data: $fullText\n" +
                "Ucapkan peringatan singkat 1-2 kalimat dalam Bahasa Indonesia yang menyebutkan Sinyal/arah serta Entry/SL/TP yang ada. " +
                "Jangan mengarang angka atau memakai markdown (kartu detail sudah ada di chat)."
        } else {
            "[SYSTEM][Peringatan] $fullText\nSampaikan secara singkat 1-2 kalimat alami dalam Bahasa Indonesia tanpa markdown, hanya sebutkan aset dalam pesan ini."
        }
        SYSTEM -> ENGLISH.activeLiveAlertPrompt(fullText, liveSummary)
    }

    /** Meeting auto-summary prompt (SpecialistSessionController). */
    fun meetingSummaryPrompt(transcript: String): String = when (resolve()) {
        THAI -> "นี่คือบันทึกคำต่อคำจากการประชุม โปรดสรุปเป็นภาษาไทยในรูปแบบ markdown:\n" +
            "1. สรุปย่อ 3-5 บรรทัด\n2. ประเด็นสำคัญเป็นหัวข้อ\n3. สิ่งที่ต้องทำต่อ (ใครทำอะไร ถ้าระบุได้)\n4. คำถาม/ข้อสงสัยที่ยังค้าง\n\n" +
            "บันทึก:\n$transcript"
        ENGLISH -> "Here is a verbatim meeting transcript. Please summarize it in English using markdown:\n" +
            "1. Executive summary (3-5 lines)\n2. Key points as bullet headings\n3. Action items (owner & task if mentioned)\n4. Open questions / unresolved items\n\n" +
            "Transcript:\n$transcript"
        CHINESE -> "以下是会议逐字记录，请使用简体中文并以 Markdown 格式进行总结：\n" +
            "1. 3-5 行核心摘要\n2. 要点列表\n3. 待办事项（如有提及请注明负责人）\n4. 尚待解决的问题\n\n" +
            "会议记录：\n$transcript"
        VIETNAMESE -> "Đây là bản ghi chép cuộc họp. Hãy tóm tắt bằng tiếng Việt theo định dạng markdown:\n" +
            "1. Tóm tắt ngắn 3-5 dòng\n2. Các ý chính theo mục\n3. Việc cần làm tiếp theo (ai làm gì nếu có)\n4. Câu hỏi / vấn đề còn tồn đọng\n\n" +
            "Bản ghi:\n$transcript"
        INDONESIAN -> "Berikut adalah transkrip rapat. Mohon ringkas dalam Bahasa Indonesia dengan format markdown:\n" +
            "1. Ringkasan singkat 3-5 baris\n2. Poin-poin penting\n3. Tindak lanjut / Action items (siapa & tugas jika disebut)\n4. Pertanyaan / hal yang belum selesai\n\n" +
            "Transkrip:\n$transcript"
        SYSTEM -> ENGLISH.meetingSummaryPrompt(transcript)
    }

    /** Session opener prompt for Gemini Live (Control / Pet modes). */
    fun liveGreeting(isPet: Boolean): String = when (resolve()) {
        THAI -> if (isPet) "สวัสดีฮับ พร้อมเล่นแล้ว" else "สวัสดีจาวิส พร้อมคุยไหม"
        ENGLISH -> if (isPet) "Hi there! Ready to play!" else "Hello JARVIS, are you ready to talk?"
        CHINESE -> if (isPet) "嗨！准备好一起玩了吗？" else "你好 JARVIS，准备好聊天了吗？"
        VIETNAMESE -> if (isPet) "Chào bạn! Sẵn sàng chơi chưa nào!" else "Chào JARVIS, bạn sẵn sàng trò chuyện chưa?"
        INDONESIAN -> if (isPet) "Halo! Siap bermain bersama?" else "Halo JARVIS, apakah kamu siap mengobrol?"
        SYSTEM -> ENGLISH.liveGreeting(isPet)
    }

    fun voiceChangedGreeting(newVoice: String): String = when (resolve()) {
        THAI -> "เปลี่ยนมาใช้เสียง $newVoice แล้ว ลองทักทายสั้นๆ ด้วยเสียงใหม่นี้"
        ENGLISH -> "Switched to voice $newVoice. Give a brief greeting using this new voice."
        CHINESE -> "已切换为 $newVoice 语音。请用这个新声音简短打个招呼。"
        VIETNAMESE -> "Đã chuyển sang giọng $newVoice. Hãy chào ngắn gọn bằng giọng mới này."
        INDONESIAN -> "Beralih ke suara $newVoice. Sapa singkat menggunakan suara baru ini."
        SYSTEM -> ENGLISH.voiceChangedGreeting(newVoice)
    }

    fun chartCapturePrompt(): String = when (resolve()) {
        THAI -> "วิเคราะห์ภาพกราฟนี้ให้หน่อยครับ (Capture จากระบบจาร์วิส)"
        ENGLISH -> "Please analyze this captured chart image (from JARVIS Chart System)."
        CHINESE -> "请分析这张截取的图表图像（来自 JARVIS 图表系统）。"
        VIETNAMESE -> "Hãy phân tích hình ảnh biểu đồ này giúp tôi (chụp từ hệ thống JARVIS)."
        INDONESIAN -> "Tolong analisis gambar grafik ini (tangkapan dari sistem JARVIS)."
        SYSTEM -> ENGLISH.chartCapturePrompt()
    }

    companion object {
        val selectable: List<AppLanguage> = listOf(SYSTEM, THAI, ENGLISH, CHINESE, VIETNAMESE, INDONESIAN)
        val concreteLanguages: List<AppLanguage> = listOf(THAI, ENGLISH, CHINESE, VIETNAMESE, INDONESIAN)

        fun fromCode(code: String?): AppLanguage {
            val norm = code?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.code == norm } ?: SYSTEM
        }
    }
}
