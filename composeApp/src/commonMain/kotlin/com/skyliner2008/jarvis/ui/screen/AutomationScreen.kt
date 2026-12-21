package com.skyliner2008.jarvis.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyliner2008.jarvis.db.AlertJob
import com.skyliner2008.jarvis.db.ScheduledTask
import com.skyliner2008.jarvis.ui.theme.JarvisTheme
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun AutomationScreen(
    jobs: List<AlertJob>,
    scheduledTasks: List<ScheduledTask>,
    alertAiSummary: Boolean,
    alertVoice: Boolean,
    onAlertAiSummaryChange: (Boolean) -> Unit,
    onAlertVoiceChange: (Boolean) -> Unit,
    alertVoiceEngine: String = "device",
    onAlertVoiceEngineChange: (String) -> Unit = {},
    onDelete: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onRepeatAlert: (Long) -> Unit = {},
    onUpdateInterval: (Long, Long) -> Unit,
    onUpdateCondition: (Long, com.skyliner2008.jarvis.automation.AutomationCondition) -> Unit = { _, _ -> },
    onRename: (Long, String) -> Unit = { _, _ -> },
    alertTestRunning: Boolean = false,
    alertTestStatus: String = "",
    alertTestResults: List<com.skyliner2008.jarvis.automation.AlertDataTester.TestResult> = emptyList(),
    onRunTest: () -> Unit = {},
    onCreateAlert: (String, String, String, String, String, String, Long, String) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onCreateScheduledTask: (String, String, String, Long, String?) -> Unit = { _, _, _, _, _ -> },
    /** re-read the jobs from the database */
    onRefresh: () -> Unit = {}
) {
    var showCreateAlert by remember { mutableStateOf(false) }
    var showCreateTask by remember { mutableStateOf(false) }

    // the alert service writes each check straight to the database (last_run_at); the list here is a snapshot,
    // so a wake job showed "รอเช็คครั้งแรก" for good — even after reopening the app, the process lives on
    LaunchedEffect(Unit) {
        while (true) {
            onRefresh()
            kotlinx.coroutines.delay(15_000)
        }
    }

    val autoStr = com.skyliner2008.jarvis.i18n.LocalStrings.current.automation
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisTheme.Dark),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ─── การตั้งค่าการแจ้งเตือน ───
        item {
            AlertSettingsCard(
                aiSummary = alertAiSummary,
                voice = alertVoice,
                onAiSummaryChange = onAlertAiSummaryChange,
                onVoiceChange = onAlertVoiceChange,
                voiceEngine = alertVoiceEngine,
                onVoiceEngineChange = onAlertVoiceEngineChange
            )
        }

        // ─── Alerts (เฝ้าดูตามเงื่อนไข) ───
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(autoStr.alertsHeader, color = JarvisTheme.Cyan, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onRunTest, enabled = !alertTestRunning) {
                    Text(if (alertTestRunning) autoStr.testingBtn else autoStr.testBtn, color = JarvisTheme.Cyan, fontSize = 13.sp)
                }
                TextButton(onClick = { showCreateAlert = true }) {
                    Text(autoStr.createBtn, color = JarvisTheme.Cyan, fontSize = 13.sp)
                }
            }
        }

        // ─── Auto Test status card (แสดงขณะทดสอบ/หลังทดสอบจนกว่าจะเปลี่ยนหน้า) ──
        if (alertTestStatus.isNotBlank()) {
            item {
                AlertTestStatusCard(
                    running = alertTestRunning,
                    status = alertTestStatus,
                    results = alertTestResults
                )
            }
        }
        if (jobs.isEmpty()) {
            item {
                Text(
                    autoStr.noAlertsHint,
                    color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp
                )
            }
        } else {
            items(jobs.size, key = { jobs[it].id }) { index ->
                val job = jobs[index]
                CronJobCard(
                    job = job,
                    onDelete = { onDelete(job.id) },
                    onRepeat = { onRepeatAlert(job.id) },
                    onUpdateInterval = { interval -> onUpdateInterval(job.id, interval) },
                    onUpdateCondition = { cond -> onUpdateCondition(job.id, cond) },
                    onRename = { name -> onRename(job.id, name) }
                )
            }
        }

        // ─── Scheduled Tasks (ปลุก AI ตามเวลา) ───
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(autoStr.tasksHeader, color = JarvisTheme.Cyan, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { showCreateTask = true }) {
                    Text(autoStr.createBtn, color = JarvisTheme.Cyan, fontSize = 13.sp)
                }
            }
        }
        if (scheduledTasks.isEmpty()) {
            item {
                Text(
                    autoStr.noTasksHint,
                    color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp
                )
            }
        } else {
            items(scheduledTasks.size) { index ->
                ScheduledTaskCard(
                    task = scheduledTasks[index],
                    onDelete = { onDeleteTask(scheduledTasks[index].id) }
                )
            }
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    if (showCreateAlert) {
        CreateAlertDialog(
            onDismiss = { showCreateAlert = false },
            onConfirm = { name, symbol, toolName, field, op, value, interval, delivery ->
                onCreateAlert(name, symbol, toolName, field, op, value, interval, delivery)
                showCreateAlert = false
            }
        )
    }
    if (showCreateTask) {
        CreateScheduledTaskDialog(
            onDismiss = { showCreateTask = false },
            onConfirm = { name, prompt, type, runAt, hhmm ->
                onCreateScheduledTask(name, prompt, type, runAt, hhmm)
                showCreateTask = false
            }
        )
    }
}

@Composable
private fun AlertTestStatusCard(
    running: Boolean,
    status: String,
    results: List<com.skyliner2008.jarvis.automation.AlertDataTester.TestResult>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = JarvisTheme.Card)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(status, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            if (running) {
                androidx.compose.material3.LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = JarvisTheme.Cyan
                )
            }
            results.forEach { r ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (r.ok) "✅" else "❌",
                        fontSize = 12.sp
                    )
                    Text(
                        " ${r.tool}  ",
                        color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp
                    )
                    Text(
                        if (r.ok) "${r.fieldCount} fields" else (r.error ?: "fail"),
                        color = if (r.ok) Color(0xFF00C853) else Color(0xFFFF6B6B),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
            if (!running && results.isNotEmpty()) {
                Text(
                    com.skyliner2008.jarvis.i18n.LocalStrings.current.automation.logcatHint,
                    color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun AlertSettingsCard(
    aiSummary: Boolean,
    voice: Boolean,
    onAiSummaryChange: (Boolean) -> Unit,
    onVoiceChange: (Boolean) -> Unit,
    voiceEngine: String = "device",
    onVoiceEngineChange: (String) -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = JarvisTheme.Card)
    ) {
        Column {
            val autoStr = com.skyliner2008.jarvis.i18n.LocalStrings.current.automation
            // แบบกะทัดรัด: แถวเดียว ไอคอน + toggle 2 ตัวข้างกัน
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⚙️", fontSize = 14.sp)
                CompactToggle(
                    label = autoStr.aiSummaryChip,
                    checked = aiSummary,
                    onChange = onAiSummaryChange,
                    modifier = Modifier.weight(1f)
                )
                CompactToggle(
                    label = autoStr.voiceChip,
                    checked = voice,
                    onChange = onVoiceChange,
                    modifier = Modifier.weight(1f)
                )
            }
            // ตัวเลือก engine เสียง — แสดงเมื่อเปิดเสียงพูด (AI Live = cloud เสียงเหมือนคน จำกัดโควต้า / เครื่อง = Android TTS ทันที ไม่จำกัด)
            if (voice) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 30.dp, end = 12.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VoiceEngineChip(
                        label = autoStr.engineDevice,
                        selected = voiceEngine == "device",
                        onClick = { onVoiceEngineChange("device") },
                        modifier = Modifier.weight(1f)
                    )
                    VoiceEngineChip(
                        label = autoStr.engineLive,
                        selected = voiceEngine == "live",
                        onClick = { onVoiceEngineChange("live") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceEngineChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // Split optional parenthetical subtitle onto a second line so large system font scales never clip mid-word
    val splitIdx = label.indexOfFirst { it == '(' || it == '（' }
    val primary = if (splitIdx > 0) label.substring(0, splitIdx).trim() else label
    val secondary = if (splitIdx > 0) label.substring(splitIdx).trim() else null
    val content: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                primary,
                color = if (selected) Color.Black else Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                lineHeight = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
            if (!secondary.isNullOrBlank()) {
                Text(
                    secondary,
                    color = if (selected) Color.Black.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.55f),
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier.defaultMinSize(minHeight = 38.dp),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = JarvisTheme.Cyan)
        ) {
            content()
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.defaultMinSize(minHeight = 38.dp),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun CompactToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp,
            lineHeight = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 6.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            modifier = Modifier.scale(0.7f),
            colors = SwitchDefaults.colors(checkedTrackColor = JarvisTheme.Cyan)
        )
    }
}

@Composable
private fun ScheduledTaskCard(
    task: ScheduledTask,
    onDelete: () -> Unit
) {
    val allStr = com.skyliner2008.jarvis.i18n.LocalStrings.current
    val autoStr = allStr.automation
    val whenDesc = if (task.schedule_type == "daily") {
        "${autoStr.dailyPrefix}${task.time_hhmm ?: "--:--"}${autoStr.timeSuffix}"
    } else {
        try {
            val lt = Instant.fromEpochMilliseconds(task.run_at)
                .toLocalDateTime(TimeZone.currentSystemDefault())
            "${autoStr.oncePrefix}${lt.date} ${lt.hour.toString().padStart(2, '0')}:${lt.minute.toString().padStart(2, '0')}${autoStr.timeSuffix}"
        } catch (_: Exception) { autoStr.scheduleOnce }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = JarvisTheme.Card)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(task.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    if (task.schedule_type == "daily") "DAILY" else "ONE-TIME",
                    color = JarvisTheme.Cyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text("⏰ $whenDesc", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "\"${task.prompt}\"",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF6B6B))
                }
            }
        }
    }
}


/** "⏸ ตลาดปิด … เริ่มสแกนเมื่อเปิด อา. 05:00 น." when [symbol]'s market is shut now, else null (Thai time) */
internal fun marketClosedNote(symbol: String, nowMs: Long): String? {
    val market = com.skyliner2008.jarvis.tools.trading.MarketHours.status(symbol, nowMs)
    if (market.open) return null
    val autoStr = com.skyliner2008.jarvis.i18n.LocaleManager.strings.automation
    val opens = market.nextOpenMs?.let { ms ->
        val t = kotlinx.datetime.Instant.fromEpochMilliseconds(ms).toLocalDateTime(kotlinx.datetime.TimeZone.of("Asia/Bangkok"))
        val day = autoStr.weekdaysShort.getOrElse(t.dayOfWeek.ordinal) { "" }
        "${autoStr.marketResumesPrefix}$day ${t.hour.toString().padStart(2, '0')}:${t.minute.toString().padStart(2, '0')}${autoStr.timeSuffix}"
    } ?: ""
    val why = if ((market.reasonTh ?: "").contains("สุดสัปดาห์")) autoStr.marketClosedWeekend else autoStr.marketPause
    return "⏸ $why$opens"
}

@Composable
private fun CronJobCard(
    job: AlertJob,
    onDelete: () -> Unit,
    onRepeat: () -> Unit = {},
    onUpdateInterval: (Long) -> Unit,
    onUpdateCondition: (com.skyliner2008.jarvis.automation.AutomationCondition) -> Unit,
    onRename: (String) -> Unit = {}
) {
    var showEditDialog by remember { mutableStateOf(false) }

    // ── Countdown timer (อัปเดตทุกวินาที) ──
    var nowMs by remember { mutableStateOf(kotlinx.datetime.Clock.System.now().toEpochMilliseconds()) }
    LaunchedEffect(job.last_run_at) {
        while (true) {
            kotlinx.coroutines.delay(1000)
            nowMs = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
        }
    }
    val nextCheckMs = job.last_run_at + job.interval_minutes * 60_000L
    val remainingSec = ((nextCheckMs - nowMs) / 1000L).coerceAtLeast(0L)
    // a wake job skips its scan while its market is shut (gold/FX at the weekend, gold's daily break)
    val closedNote = if (job.tool_name == com.skyliner2008.jarvis.automation.wake.AnticipationEngine.TOOL_NAME) {
        marketClosedNote(job.symbol.substringBefore("@"), nowMs)
    } else null
    val allStr = com.skyliner2008.jarvis.i18n.LocalStrings.current
    val autoStr = allStr.automation
    val common = allStr.common
    val countdownText = when {
        closedNote != null -> closedNote
        job.last_run_at <= 0L -> autoStr.waitingFirstCheck
        remainingSec <= 0L -> autoStr.checkingSoon
        remainingSec < 60L -> "${autoStr.inSecondsPrefix}${remainingSec}${autoStr.secondsUnit}"
        else -> "${autoStr.inSecondsPrefix}${remainingSec / 60L}${autoStr.minutesUnit}${remainingSec % 60L}${autoStr.secondsUnit}"
    }

    val condition = remember(job.condition_json) {
        try {
            com.skyliner2008.jarvis.automation.automationJson.decodeFromString(
                com.skyliner2008.jarvis.automation.AutomationCondition.serializer(), job.condition_json
            )
        } catch (_: Exception) { null }
    }
    val opText = condition?.let {
        when (it.operator) {
            com.skyliner2008.jarvis.automation.ConditionOperator.GT -> ">"
            com.skyliner2008.jarvis.automation.ConditionOperator.LT -> "<"
            com.skyliner2008.jarvis.automation.ConditionOperator.GTE -> ">="
            com.skyliner2008.jarvis.automation.ConditionOperator.LTE -> "<="
            com.skyliner2008.jarvis.automation.ConditionOperator.EQ -> "=="
            com.skyliner2008.jarvis.automation.ConditionOperator.CONTAINS -> "contains"
        }
    } ?: "?"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = JarvisTheme.Card)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(JarvisTheme.Cyan.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(job.symbol.take(8), color = JarvisTheme.Cyan, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.weight(1f))
                // สถานะ: TRIGGERED = แจ้งไปแล้ว
                //  - signal alert: ระบบ re-arm อัตโนมัติ รอสัญญาณใหม่
                //  - alert ทั่วไป: พักเฝ้าดู รอผู้ใช้เลือก "🛑 หยุด" / "🔁 ซ้ำ" จาก notification (หรือสลับ ปิด/เปิด job ในนี้เพื่อเริ่มเฝ้าดูใหม่)
                Text(
                    if (job.is_triggered == 1L) {
                        if (job.tool_name == "trading_signal_alert") autoStr.statusTriggeredWaitNew
                        else if (job.tool_name == com.skyliner2008.jarvis.automation.wake.AnticipationEngine.TOOL_NAME) autoStr.statusTriggeredWakeAi
                        else autoStr.statusTriggeredAction
                    } else autoStr.statusActiveWatching,
                    color = if (job.is_triggered == 1L) Color(0xFFFF5252) else Color(0xFF00C853),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(job.name, color = Color.White, fontWeight = FontWeight.SemiBold)

            // ── เงื่อนไขที่เฝ้าดู ──
            if (condition != null) {
                Text(
                    "🎯 ${condition.field} $opText ${condition.value}",
                    color = JarvisTheme.Cyan.copy(alpha = 0.9f), fontSize = 13.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = JarvisTheme.Cyan)
                Text(
                    text = " Every ${job.interval_minutes} min",
                    color = Color.White.copy(alpha = 0.75f)
                )
                Spacer(modifier = Modifier.weight(1f))
                // ปุ่ม 🔁 แจ้งเตือนซ้ำ — โชว์เฉพาะ alert ทั่วไปที่ TRIGGERED ค้าง (เผื่อผู้ใช้ปัด notification ทิ้ง)
                // signal alert ไม่ต้องมี เพราะ re-arm อัตโนมัติเมื่อแท่งสัญญาณผ่านไป
                if (job.is_triggered == 1L && job.tool_name != "trading_signal_alert" &&
                    job.tool_name != com.skyliner2008.jarvis.automation.wake.AnticipationEngine.TOOL_NAME
                ) {
                    IconButton(onClick = onRepeat) {
                        Icon(Icons.Default.Refresh, contentDescription = autoStr.repeatAlert, tint = Color(0xFF00C853))
                    }
                }
                IconButton(onClick = { showEditDialog = true }) {
                    Icon(Icons.Default.Edit, contentDescription = autoStr.editAlert, tint = Color.White.copy(alpha = 0.8f))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = common.delete, tint = Color(0xFFFF6B6B))
                }
            }

            // ── แสดงค่าล่าสุด + countdown ──
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
                val valueText = if (job.last_value != null) "${job.last_value}" else "—"
                Text(
                    text = "$valueText  •  $countdownText",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showEditDialog && condition != null) {
        AlertEditDialog(
            currentName = job.name,
            currentInterval = job.interval_minutes,
            field = condition.field,
            operatorText = opText,
            currentValue = condition.value,
            currentDelivery = condition.delivery,
            onDismiss = { showEditDialog = false },
            onConfirm = { newName, newInterval, newValue, newDelivery ->
                if (newName != job.name) onRename(newName)
                onUpdateInterval(newInterval)
                if (newValue != condition.value || newDelivery != condition.delivery) {
                    onUpdateCondition(condition.copy(value = newValue, delivery = newDelivery))
                }
                showEditDialog = false
            }
        )
    }
}

/**
 * Dialog แก้ไข alert — แก้ได้: ชื่อ (ใช้ในหัว notification และตอน AI พูด),
 * ค่าเปรียบเทียบ (เช่น ราคาเป้าหมาย) และความถี่
 * ส่วน field/operator แก้ไม่ได้ (ลบแล้วสร้างใหม่แทน)
 */
@Composable
private fun AlertEditDialog(
    currentName: String,
    currentInterval: Long,
    field: String,
    operatorText: String,
    currentValue: String,
    currentDelivery: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, interval: Long, value: String, delivery: String) -> Unit
) {
    val allStr = com.skyliner2008.jarvis.i18n.LocalStrings.current
    val autoStr = allStr.automation
    val common = allStr.common
    var nameText by remember { mutableStateOf(currentName) }
    var intervalText by remember { mutableStateOf(currentInterval.toString()) }
    var valueText by remember { mutableStateOf(currentValue) }
    var delivery by remember { mutableStateOf(if (currentDelivery == "direct") "direct" else "ai") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = JarvisTheme.Surface,
        title = { Text(autoStr.editAlertTitle, color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text(autoStr.alertNameLabel, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = JarvisTheme.Cyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "${autoStr.conditionReadonlyPrefix}$field $operatorText${autoStr.conditionReadonlySuffix}",
                    color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp
                )
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it },
                    label = { Text(autoStr.targetValueLabel, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = JarvisTheme.Cyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = intervalText,
                    onValueChange = { if (it.all(Char::isDigit)) intervalText = it },
                    label = { Text(autoStr.intervalMinutesLabel, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = JarvisTheme.Cyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                // ── โหมดส่งแจ้งเตือน ──
                Text(autoStr.deliveryModeLabel, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ai" to autoStr.deliveryAi, "direct" to autoStr.deliveryDirect).forEach { (mode, label) ->
                        val selected = delivery == mode
                        OutlinedButton(
                            onClick = { delivery = mode },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) JarvisTheme.Cyan.copy(alpha = 0.2f) else Color.Transparent,
                                contentColor = if (selected) JarvisTheme.Cyan else Color.White.copy(alpha = 0.7f)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, if (selected) JarvisTheme.Cyan else Color.White.copy(alpha = 0.3f)
                            )
                        ) {
                            Text(label, fontSize = 12.sp)
                        }
                    }
                }
                Text(
                    if (delivery == "ai") autoStr.deliveryAiHint else autoStr.deliveryDirectHint,
                    color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newInterval = (intervalText.toLongOrNull() ?: currentInterval).coerceIn(1, 1440)
                    onConfirm(nameText.trim().ifBlank { currentName }, newInterval, valueText.trim().ifBlank { currentValue }, delivery)
                },
                colors = ButtonDefaults.buttonColors(containerColor = JarvisTheme.Cyan)
            ) {
                Text(common.save, color = JarvisTheme.Dark, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(common.cancel, color = Color.White.copy(alpha = 0.7f))
            }
        }
    )
}

// ─── Create Alert Dialog ─────────────────────────────────────────────────

// ─── Preset ลัดสำหรับ alert ที่ใช้บ่อย ──────────────────────────────────
internal data class AlertPreset(
    val label: String,
    val toolName: String,
    val field: String,
    val op: String,
    val value: String
)

internal val ALERT_PRESETS = listOf(
    AlertPreset("💰 ราคาถึงเป้า", "trading_price", "price", ">=", ""),
    AlertPreset("📉 RSI Oversold", "trading_indicators", "rsi14", "<=", "30"),
    AlertPreset("📈 RSI Overbought", "trading_indicators", "rsi14", ">=", "70"),
    AlertPreset("✨ Golden Cross", "trading_indicators", "ema_cross_state", "==", "GOLDEN_CROSS"),
    AlertPreset("💀 Death Cross", "trading_indicators", "ema_cross_state", "==", "DEATH_CROSS"),
    AlertPreset("🟢 โซน Discount", "trading_smc", "smc_zone_pct", "<=", "20"),
    AlertPreset("🔴 โซน Premium", "trading_smc", "smc_zone_pct", ">=", "80"),
    AlertPreset("💥 Bollinger Squeeze", "trading_indicators", "bb_width", "<=", "3"),
    AlertPreset("🚀 เทรนด์แรง ADX", "trading_technical_analysis", "ADX", ">=", "25"),
    AlertPreset("😱 Extreme Fear", "trading_fear_greed", "value", "<=", "20"),
    AlertPreset("🌟 High Confluence", "trading_deep_analysis_suite", "summaryScore", ">=", "85"),
    AlertPreset("🔄 LSD ขาขึ้น", "trading_deep_analysis_suite", "lsdState", "==", "BULLISH"),
    AlertPreset("⚡ Squeeze Breakout", "trading_deep_analysis_suite", "isSqueeze", "==", "1"),
    AlertPreset("📦 แรงซื้อนำ (Delta)", "trading_deep_analysis_suite", "deltaLabel", "contains", "BUYING"),
    AlertPreset("🔵 SMC Flow BUY", "trading_smc_flow", "smc_signal", "==", "BUY"),
    AlertPreset("🟣 SMC Flow SELL", "trading_smc_flow", "smc_signal", "==", "SELL"),
    AlertPreset("🟡 EMA14/60 ตัดขึ้น", "trading_smc_flow", "ema14_60_signal", "==", "BUY"),
    AlertPreset("🟠 EMA14/60 ตัดลง", "trading_smc_flow", "ema14_60_signal", "==", "SELL"),
    AlertPreset("🎯 เข้า Fib Golden Zone", "trading_smc_flow", "in_fib_golden", "==", "1"),
    AlertPreset("📈 Strategy Consensus BUY", "trading_strategy_signal", "consensus_signal", "==", "STRONG_BUY"),
    AlertPreset("📉 Strategy Consensus SELL", "trading_strategy_signal", "consensus_signal", "==", "STRONG_SELL"),
    AlertPreset("🚀 Donchian Breakout ขึ้น", "trading_strategy_signal", "donchian_signal", "==", "BUY"),
    AlertPreset("🔻 Donchian Breakout ลง", "trading_strategy_signal", "donchian_signal", "==", "SELL"),
    AlertPreset("📡 Signal BUY ใหม่", "trading_signal_alert", "signal_buy", ">=", "1"),
    AlertPreset("📡 Signal SELL ใหม่", "trading_signal_alert", "signal_sell", ">=", "1"),
    AlertPreset("⚡ EMA 14/60 เกือบตัดกัน (เตือนก่อนตัด)", "trading_signal_alert", "ema14_60_near_cross", "==", "1"),
    AlertPreset("🎯 EMA 14/60 Golden Cross (ตัดขึ้น)", "trading_signal_alert", "ema14_60_cross", "==", "GOLDEN_CROSS"),
    AlertPreset("🎯 EMA 14/60 Death Cross (ตัดลง)", "trading_signal_alert", "ema14_60_cross", "==", "DEATH_CROSS")
)

/**
 * Dialog สร้าง Alert — เลือกเงื่อนไขจากรายการที่ระบบทำได้จริงเท่านั้น
 * (AlertFieldCatalog) เพื่อกันการตั้งค่ามั่วที่ background engine ดึงค่าไม่ได้
 * เนื้อหา scroll ได้ — รองรับหน้าจอเตี้ย/ฟอนต์ใหญ่ (แก้ปัญหาช่องล่างสุดกดไม่ได้)
 */
@Composable
private fun CreateAlertDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, symbol: String, toolName: String, field: String, op: String, value: String, interval: Long, delivery: String) -> Unit
) {
    val allStr = com.skyliner2008.jarvis.i18n.LocalStrings.current
    val autoStr = allStr.automation
    val common = allStr.common
    val catalog = com.skyliner2008.jarvis.automation.AlertFieldCatalog
    var name by remember { mutableStateOf("") }
    var symbol by remember { mutableStateOf("") }
    var selectedTool by remember { mutableStateOf(catalog.INDICATORS) }
    var selectedField by remember { mutableStateOf(catalog.INDICATORS.fields.first()) }
    var op by remember { mutableStateOf(">=") }
    var value by remember { mutableStateOf("") }
    var interval by remember { mutableStateOf("15") }
    // โหมดส่งแจ้งเตือน: ai = alert→AI วิเคราะห์→ผู้ใช้ | direct = ส่ง notification+แชทโดยตรง (ประหยัดโทเคน)
    var delivery by remember { mutableStateOf("ai") }

    val operators = listOf(">", "<", ">=", "<=", "==", "contains")
    val allowedOps = if (selectedField.isNumeric) operators else listOf("==", "contains")
    if (op !in allowedOps) op = allowedOps.first()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = JarvisTheme.Surface,
        title = { Text(autoStr.createAlertTitle, color = Color.White, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // ── Preset ลัด (เลื่อนขวา-ซ้ายได้) ──
                Text("⚡ Presets", color = JarvisTheme.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ALERT_PRESETS.forEach { preset ->
                        androidx.compose.material3.SuggestionChip(
                            onClick = {
                                val tool = catalog.tools.firstOrNull { it.toolName == preset.toolName } ?: return@SuggestionChip
                                val field = tool.fields.firstOrNull { it.field == preset.field } ?: return@SuggestionChip
                                selectedTool = tool
                                selectedField = field
                                op = preset.op
                                value = preset.value
                            },
                            label = { Text(preset.label, fontSize = 11.sp) },
                            colors = androidx.compose.material3.SuggestionChipDefaults.suggestionChipColors(
                                containerColor = JarvisTheme.Card,
                                labelColor = Color.White
                            )
                        )
                    }
                }

                // ── ส่วนที่ 1: สิ่งที่เฝ้าดู ──
                Text("1️⃣ ${autoStr.symbolLabel}", color = JarvisTheme.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                AlertTextField(autoStr.symbolLabel, symbol) { symbol = it.uppercase() }
                Text(
                    "💡 @TF (e.g. XAUUSD@15m, default 1h)",
                    color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
                AlertTextField(autoStr.alertNameLabel, name) { name = it }

                // ── ส่วนที่ 2: เงื่อนไข ──
                Text("2️⃣ ${autoStr.operatorLabel}", color = JarvisTheme.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                AlertDropdown(
                    label = "Tool",
                    selected = selectedTool.label,
                    options = catalog.tools.map { it.label }
                ) { idx ->
                    selectedTool = catalog.tools[idx]
                    selectedField = selectedTool.fields.first()
                }
                AlertDropdown(
                    label = "Field",
                    selected = selectedField.label,
                    options = selectedTool.fields.map { it.label }
                ) { idx ->
                    selectedField = selectedTool.fields[idx]
                    // auto-fill ตัวอย่างค่าเพื่อกันตั้งมั่ว
                    if (value.isBlank()) {
                        when (selectedField.field) {
                            "RSI", "rsi14" -> { op = ">="; value = "70" }
                            "value" -> { op = "<="; value = "20" }
                            "summaryScore" -> { op = ">="; value = "85" }
                            "smc_zone_pct" -> { op = "<="; value = "20" }
                            "ema_cross_state" -> { op = "=="; value = "GOLDEN_CROSS" }
                            "lsdState" -> { op = "=="; value = "BULLISH" }
                            "isSqueeze" -> { op = "=="; value = "1" }
                        }
                    }
                }
                if (selectedField.hint.isNotBlank()) {
                    Text(
                        "💡 ${selectedField.hint}",
                        color = JarvisTheme.Cyan.copy(alpha = 0.8f), fontSize = 10.sp,
                        maxLines = 2,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        AlertDropdown(
                            label = autoStr.operatorLabel,
                            selected = op,
                            options = allowedOps
                        ) { idx -> op = allowedOps[idx] }
                    }
                    Box(modifier = Modifier.weight(2f)) {
                        AlertTextField(autoStr.targetValueLabel, value) { value = it }
                    }
                }

                // ── ส่วนที่ 3: ความถี่ ──
                Text("3️⃣ ${autoStr.intervalMinutesLabel}", color = JarvisTheme.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                AlertTextField(autoStr.intervalMinutesLabel, interval) {
                    if (it.all(Char::isDigit)) interval = it
                }

                // ── ส่วนที่ 4: โหมดส่งแจ้งเตือน ──
                Text("4️⃣ ${autoStr.deliveryModeLabel}", color = JarvisTheme.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                AlertDropdown(
                    label = autoStr.deliveryModeLabel,
                    selected = if (delivery == "ai") autoStr.deliveryAi else autoStr.deliveryDirect,
                    options = listOf(autoStr.deliveryAi, autoStr.deliveryDirect)
                ) { idx -> delivery = if (idx == 0) "ai" else "direct" }
                Text(
                    if (delivery == "ai") autoStr.deliveryAiHint else autoStr.deliveryDirectHint,
                    color = JarvisTheme.Cyan.copy(alpha = 0.8f), fontSize = 10.sp,
                    maxLines = 3,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) name = "Alert $symbol"
                    onConfirm(
                        name, symbol, selectedTool.toolName, selectedField.field,
                        op, value, interval.toLongOrNull()?.coerceIn(1, 1440) ?: 15, delivery
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = JarvisTheme.Cyan),
                enabled = symbol.isNotBlank() && value.isNotBlank()
            ) {
                Text(common.add, color = JarvisTheme.Dark, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(common.cancel, color = Color.White.copy(alpha = 0.7f)) }
        }
    )
}

/** Dropdown แบบง่ายสำหรับ dialog (จำกัดทางเลือกให้อยู่ในรายการที่ทำได้จริง) */
@Composable
private fun AlertDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        androidx.compose.material3.OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, maxLines = 1)
                Text(selected, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            Text("▼", color = JarvisTheme.Cyan, fontSize = 11.sp)
        }
        androidx.compose.material3.DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            // ห้ามใส่ verticalScroll/heightIn ตรงนี้ — DropdownMenu วัด popup ด้วย
            // infinity height constraint → scrollable child จะ crash ทันทีที่เปิด
            // (DropdownMenu มี scroll ในตัวอยู่แล้วเมื่อรายการยาว)
            modifier = Modifier.background(JarvisTheme.Card)
        ) {
            options.forEachIndexed { idx, opt ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(opt, color = Color.White, fontSize = 13.sp) },
                    onClick = { onSelect(idx); expanded = false }
                )
            }
        }
    }
}

// ─── Create Scheduled Task Dialog ────────────────────────────────────────

@Composable
private fun CreateScheduledTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, prompt: String, type: String, runAt: Long, timeHhmm: String?) -> Unit
) {
    val allStr = com.skyliner2008.jarvis.i18n.LocalStrings.current
    val autoStr = allStr.automation
    val common = allStr.common
    var name by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("one_time") }
    var hhmm by remember { mutableStateOf("08:00") }
    var inMinutes by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = JarvisTheme.Surface,
        title = { Text(autoStr.createTaskTitle, color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AlertTextField(autoStr.alertNameLabel, name) { name = it }
                AlertTextField(autoStr.promptLabel, prompt) { prompt = it }
                AlertTextField("${autoStr.scheduleOnce} (one_time) / ${autoStr.scheduleDaily} (daily)", type) { type = it.lowercase() }
                if (type == "daily") {
                    AlertTextField(autoStr.timeLabel, hhmm) { hhmm = it }
                } else {
                    AlertTextField(autoStr.intervalMinutesLabel, inMinutes) { if (it.all(Char::isDigit)) inMinutes = it }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val now = kotlinx.datetime.Clock.System.now()
                    val minutes = inMinutes.toLongOrNull()?.coerceIn(1, 525600) ?: 30
                    val runAt = if (type == "daily") 0L else now.plus(kotlin.time.Duration.parseIsoString("PT${minutes}M")).toEpochMilliseconds()
                    val timeHhmm = if (type == "daily") hhmm.padStart(5, '0') else null
                    onConfirm(name.ifBlank { "Scheduled Task" }, prompt, type, runAt, timeHhmm)
                },
                colors = ButtonDefaults.buttonColors(containerColor = JarvisTheme.Cyan),
                enabled = prompt.isNotBlank()
            ) {
                Text(common.add, color = JarvisTheme.Dark, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(common.cancel, color = Color.White.copy(alpha = 0.7f)) }
        }
    )
}

@Composable
private fun AlertTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = JarvisTheme.Cyan,
            unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
