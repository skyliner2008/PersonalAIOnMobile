package com.skyliner2008.jarvis.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import kotlinx.datetime.Clock
import com.skyliner2008.jarvis.i18n.LocalStrings
import com.skyliner2008.jarvis.ui.ChatAttachment
import com.skyliner2008.jarvis.ui.rememberAttachmentPicker
import com.skyliner2008.jarvis.ui.theme.JarvisTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInputBar(
    onSend: (String, List<ChatAttachment>) -> Unit,
    onStartLive: () -> Unit,
    enabled: Boolean,
    voiceAvailable: Boolean,
    /** เปิดหน้าบันทึกการประชุม (โมเดลถอดเสียง) */
    onOpenMeeting: () -> Unit = {},
    /** เปิดหน้าแปลภาษาสด */
    onOpenTranslate: () -> Unit = {}
) {
    val strings = LocalStrings.current
    val chatStr = strings.chat
    var speedDialOpen by remember { mutableStateOf(false) }
    // Popup แบบไม่ focusable จะยิง onDismissRequest จากการแตะข้างนอก "และ" ปล่อยให้ทัชทะลุไปโดนปุ่มหลักด้วย
    // ถ้าไม่กันไว้ กดกากบาทแล้วเมนูจะหุบ-กางใหม่ทันที จึงจำเวลาที่หุบไว้แล้วเมินคลิกที่ตามมาติดๆ
    var dismissedAtMs by remember { mutableStateOf(0L) }
    var text by remember { mutableStateOf("") }
    var attachments by remember { mutableStateOf<List<ChatAttachment>>(emptyList()) }

    val openPicker = rememberAttachmentPicker { picked ->
        attachments = (attachments + picked).distinctBy { it.name }.take(5)
    }

    fun send() {
        if (text.isBlank() && attachments.isEmpty()) return
        val body = text.ifBlank { chatStr.attachFileSub }
        onSend(body, attachments)
        text = ""
        attachments = emptyList()
    }

    Surface(
        color = JarvisTheme.Surface,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            // แถว chips ไฟล์แนบที่เลือกไว้ (ลบทีละไฟล์ได้)
            if (attachments.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    attachments.forEach { att ->
                        Surface(
                            color = JarvisTheme.Cyan.copy(0.12f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                Text(
                                    text = (if (att.isText) "📄 " else "🖼️ ") + att.name,
                                    color = Color.White.copy(0.9f),
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                                IconButton(
                                    onClick = { attachments = attachments - att },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.White.copy(0.6f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.Bottom) {
                // Speed Dial: แนบไฟล์ / บันทึกการประชุม / แปลภาษา รวมไว้ที่ปุ่มเดียว
                // ใช้ Popup ลอยทับด้านบน ปุ่มที่กางออกมาจึงไม่ดันความกว้างของแถบพิมพ์
                Box {
                    if (speedDialOpen) {
                        val actionsHeightPx = with(LocalDensity.current) {
                            (SPEED_DIAL_ITEM * 3 + SPEED_DIAL_GAP * 3).roundToPx()
                        }
                        Popup(
                            alignment = Alignment.TopCenter,
                            offset = IntOffset(0, -actionsHeightPx),
                            onDismissRequest = {
                                speedDialOpen = false
                                dismissedAtMs = Clock.System.now().toEpochMilliseconds()
                            }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(SPEED_DIAL_GAP)
                            ) {
                                SpeedDialAction(
                                    icon = Icons.Default.Translate,
                                    description = chatStr.attachTranslateTitle,
                                    enabled = enabled
                                ) {
                                    speedDialOpen = false
                                    onOpenTranslate()
                                }
                                SpeedDialAction(
                                    icon = Icons.Default.Groups,
                                    description = chatStr.attachMeetingTitle,
                                    enabled = enabled
                                ) {
                                    speedDialOpen = false
                                    onOpenMeeting()
                                }
                                SpeedDialAction(
                                    icon = Icons.Default.AttachFile,
                                    description = chatStr.attachFileTitle,
                                    enabled = enabled
                                ) {
                                    speedDialOpen = false
                                    openPicker()
                                }
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            val sinceDismiss = Clock.System.now().toEpochMilliseconds() - dismissedAtMs
                            if (speedDialOpen || sinceDismiss > SPEED_DIAL_REOPEN_GUARD_MS) {
                                speedDialOpen = !speedDialOpen
                            }
                        },
                        enabled = enabled,
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                if (speedDialOpen) JarvisTheme.Cyan.copy(0.25f) else JarvisTheme.Cyan.copy(0.1f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            if (speedDialOpen) Icons.Default.Close else Icons.Default.MoreVert,
                            contentDescription = if (speedDialOpen) strings.common.close else chatStr.attachTooltip,
                            tint = JarvisTheme.Cyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (voiceAvailable) {
                    IconButton(
                        onClick = onStartLive,
                        enabled = enabled,
                        modifier = Modifier
                            .size(48.dp)
                            .background(JarvisTheme.Cyan.copy(0.1f), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = chatStr.startLive,
                            tint = JarvisTheme.Cyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }

                // Text field
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(chatStr.messagePlaceholder, color = Color.White.copy(0.4f), fontSize = 14.sp) },
                    enabled = enabled,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisTheme.Cyan.copy(0.5f),
                        unfocusedBorderColor = Color.White.copy(0.1f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = JarvisTheme.Cyan,
                        focusedContainerColor = JarvisTheme.Card,
                        unfocusedContainerColor = JarvisTheme.Card
                    ),
                    shape = RoundedCornerShape(20.dp)
                )

                Spacer(Modifier.width(8.dp))

                // Send button
                val canSend = enabled && (text.isNotBlank() || attachments.isNotEmpty())
                IconButton(
                    onClick = { send() },
                    enabled = canSend,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            if (canSend) JarvisTheme.Cyan else Color.White.copy(0.1f),
                            CircleShape
                        )
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = chatStr.send,
                        tint = if (canSend) Color.Black else Color.White.copy(0.3f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/** ขนาดปุ่มย่อยและระยะห่างของ Speed Dial — ใช้คำนวณตำแหน่ง Popup ให้ลอยอยู่เหนือปุ่มหลักพอดี */
private const val SPEED_DIAL_REOPEN_GUARD_MS = 300L
private val SPEED_DIAL_ITEM = 44.dp
private val SPEED_DIAL_GAP = 10.dp

/** ปุ่มย่อยของ Speed Dial — ไอคอนกลมล้วน ไม่มีป้ายชื่อ */
@Composable
private fun SpeedDialAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(SPEED_DIAL_ITEM)
            .background(JarvisTheme.Cyan.copy(0.22f), CircleShape)
    ) {
        Icon(icon, contentDescription = description, tint = JarvisTheme.Cyan, modifier = Modifier.size(22.dp))
    }
}
