package com.skyliner2008.jarvis.automation.wake

import com.skyliner2008.jarvis.PlatformLock

/**
 * What a wake does when the AI cannot analyse it: no Live worker and no chat model answered.
 *
 * It used to go out as a full alert every time: a notification, a chat card and the voice, at the wake rate (up to
 * 40 an hour), although the AI skips most wakes. Now (the user's decision, 2026-10-03) it sends a quiet list of the
 * events: no voice and a silent notification, at most once per [GAP_MS] per asset. The first one says the AI is
 * down, once, until the AI answers a wake again.
 */
object WakeAiFallback {
    const val GAP_MS = 30 * 60_000L

    const val NOTICE_TH = "⚠️ ตอนนี้ AI วิเคราะห์การปลุกไม่ได้ (Live worker และโมเดลแชทไม่ตอบ) — ระหว่างนี้แจ้งเป็นรายการเหตุการณ์แบบเงียบ " +
        "ไม่มีเสียง ไม่เกิน 1 ครั้ง/30 นาที/สินทรัพย์"

    /** the same, when the phone had no network: the AI was fine, it could not be reached (logcat 2026-10-14 03:01) */
    const val NOTICE_OFFLINE_TH = "📵 มือถือต่ออินเทอร์เน็ตไม่ได้ AI จึงวิเคราะห์การปลุกนี้ไม่ได้ — ระหว่างนี้แจ้งเป็นรายการเหตุการณ์แบบเงียบ " +
        "ไม่มีเสียง ไม่เกิน 1 ครั้ง/30 นาที/สินทรัพย์"

    fun noticeTh(offline: Boolean): String = if (offline) NOTICE_OFFLINE_TH else NOTICE_TH

    /**
     * [send]: post the quiet list now; [sayAiDown]: add [NOTICE_TH]; [sinceLastMs]: since the last quiet list of this
     * asset (null = none yet).
     */
    data class Decision(val send: Boolean, val sayAiDown: Boolean, val sinceLastMs: Long?)

    private val lastSent = mutableMapOf<String, Long>()
    private var noticeShown = false
    private val lock = PlatformLock()

    /** The AI did not answer a wake of [asset] (the symbol without its timeframe). */
    fun onAiFailed(asset: String, nowMs: Long): Decision = lock.withLock {
        val last = lastSent[asset]
        if (last != null && nowMs - last < GAP_MS) return@withLock Decision(send = false, sayAiDown = false, sinceLastMs = nowMs - last)
        lastSent[asset] = nowMs
        val say = !noticeShown
        noticeShown = true
        Decision(send = true, sayAiDown = say, sinceLastMs = last?.let { nowMs - it })
    }

    /** The AI answered a wake: the next failure says it is down again. */
    fun onAiAnswered() = lock.withLock { noticeShown = false }

    internal fun resetForTesting() = lock.withLock {
        lastSent.clear()
        noticeShown = false
    }
}
