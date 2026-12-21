package com.skyliner2008.jarvis.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skyliner2008.jarvis.JarvisViewModel
import com.skyliner2008.jarvis.data.providers.ApiKeyTester
import com.skyliner2008.jarvis.i18n.AppLanguage
import com.skyliner2008.jarvis.i18n.LocalStrings
import com.skyliner2008.jarvis.ui.theme.JarvisTheme
import kotlinx.coroutines.launch

// ─── UI Tokens (P1, 2026-04-30) ──────────────────────────────────────────────
// Mobile-friendly defaults: easier to read at arm's length on a phone screen.
private val SectionTitleSize = 16.sp
private val LabelSize = 14.sp
private val BodySize = 14.sp
private val HelperSize = 11.sp
private val FieldHeight = 48.dp
private val CardPadding = 16.dp
private val SectionSpacing = 12.dp

private data class ProviderMeta(
    val id: String,
    val displayName: String,
    val keyPrefixHint: String,
    val placeholder: String,
)

private val ProviderMetas = listOf(
    ProviderMeta("gemini",     "Google Gemini",    "API Key",   "Paste Gemini API key"),
    ProviderMeta("openrouter", "OpenRouter",       "sk-or-…",  "sk-or-…"),
    ProviderMeta("groq",       "Groq",             "gsk_…",    "gsk_…"),
    ProviderMeta("minimax",    "MiniMax",          "minimax-…", "minimax-…"),
)

/** provider ที่ปุ่ม "Show free models only" ใช้ได้ (Gemini กรองโมเดล 0/0 paid-only ออก, Groq ฟรีทั้งหมด) */
private val freeFilterProviders = setOf("gemini", "openrouter", "groq")

/** รายการเช็กสิทธิ์/การตั้งค่าระบบ (สร้างจากฝั่ง Android แล้วส่งเข้ามา) */
data class SetupCheckItem(
    val title: String,
    val description: String,
    val granted: Boolean,
    val onFix: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(
    viewModel: JarvisViewModel,
    onDismiss: () -> Unit,
    onStartWidget: () -> Unit = {},
    onStopWidget: () -> Unit = {},
    requestAllFilesPermission: () -> Unit = {},
    allFilesAccessGranted: Boolean = false,
    setupChecks: List<SetupCheckItem> = emptyList(),
) {
    val allStrings = LocalStrings.current
    val s = allStrings.settings
    val common = allStrings.common
    val currentAppLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val currentApiKey by viewModel.apiKey.collectAsStateWithLifecycle()
    val currentModel by viewModel.selectedModel.collectAsStateWithLifecycle()
    val currentLiveModel by viewModel.liveModelName.collectAsStateWithLifecycle()
    val isWidgetEnabled by viewModel.floatingWidgetEnabled.collectAsStateWithLifecycle()
    val currentOpenRouterKey by viewModel.openRouterApiKey.collectAsStateWithLifecycle()
    val currentGroqKey by viewModel.groqApiKey.collectAsStateWithLifecycle()
    val currentNvidiaNimKey by viewModel.nvidiaNimApiKey.collectAsStateWithLifecycle()
    val currentMinimaxKey by viewModel.minimaxApiKey.collectAsStateWithLifecycle()
    val currentFallbackModels by viewModel.geminiFallbackModels.collectAsStateWithLifecycle()
    val geminiApiKeys by viewModel.geminiApiKeys.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.modelDownloadProgress.collectAsStateWithLifecycle()
    val autoTradingConfig by viewModel.autoTrading.config.collectAsStateWithLifecycle()
    val mt5PairingStatus by viewModel.mt5PairingStatus.collectAsStateWithLifecycle()
    val mt5BridgeBaseUrl by viewModel.mt5BridgeBaseUrl.collectAsStateWithLifecycle()

    var geminiKey by remember(currentApiKey) { mutableStateOf(currentApiKey) }
    var openRouterKey by remember(currentOpenRouterKey) { mutableStateOf(currentOpenRouterKey) }
    var groqKey by remember(currentGroqKey) { mutableStateOf(currentGroqKey) }
    var nvidiaNimKey by remember(currentNvidiaNimKey) { mutableStateOf(currentNvidiaNimKey) }
    var minimaxKey by remember(currentMinimaxKey) { mutableStateOf(currentMinimaxKey) }
    var fallbackText by remember(currentFallbackModels) {
        mutableStateOf(currentFallbackModels.joinToString("\n"))
    }
    var apiKeyVisible by remember { mutableStateOf(false) }

    var mainModel by remember(currentModel) { mutableStateOf(currentModel) }
    var liveModel by remember(currentLiveModel) { mutableStateOf(currentLiveModel) }
    var widgetActive by remember(isWidgetEnabled) { mutableStateOf(isWidgetEnabled) }

    var selectedProvider by remember { mutableStateOf(if (mainModel.contains("/")) mainModel.substringBefore("/") else "gemini") }
    var providerExpanded by remember { mutableStateOf(false) }
    var mainExpanded by remember { mutableStateOf(false) }
    var liveExpanded by remember { mutableStateOf(false) }
    var voiceExpanded by remember { mutableStateOf(false) }
    val currentVoice by viewModel.voiceName.collectAsStateWithLifecycle()
    val savedShowFreeOnly by viewModel.showFreeModelsOnly.collectAsStateWithLifecycle()
    var showFreeOnly by remember(savedShowFreeOnly) { mutableStateOf(savedShowFreeOnly) }
    var providerModels by remember { mutableStateOf<List<com.skyliner2008.jarvis.data.providers.LlmModelInfo>>(emptyList()) }
    var liveModels by remember { mutableStateOf<List<com.skyliner2008.jarvis.data.providers.LlmModelInfo>>(emptyList()) }
    var isLoadingModels by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableStateOf(0) }
    var modelSearch by remember { mutableStateOf("") }
    var showGeminiKeysDialog by remember { mutableStateOf(false) }
    var autoTestStatus by remember { mutableStateOf<String?>(null) }

    /** key ของ provider ที่เลือก (blank = ยังไม่ได้ตั้งค่า) */
    fun keyFor(providerId: String): String = when (providerId) {
        "gemini" -> geminiKey
        "openrouter" -> openRouterKey
        "groq" -> groqKey
        "nvidia_nim" -> nvidiaNimKey
        "minimax" -> minimaxKey
        else -> ""
    }

    // Main models: reload เมื่อ provider / free-filter / refresh เปลี่ยน
    LaunchedEffect(selectedProvider, showFreeOnly, refreshTick) {
        // free filter ใช้ได้กับ provider ที่มี free tier (Groq/NIM ทุก model ฟรีอยู่แล้ว)
        if (selectedProvider !in freeFilterProviders && showFreeOnly) {
            showFreeOnly = false
            return@LaunchedEffect // รอ trigger รอบใหม่จาก showFreeOnly
        }
        isLoadingModels = true
        providerModels = viewModel.getModelsForProvider(
            selectedProvider,
            showFreeOnly,
            keyFor(selectedProvider).ifBlank { null }
        )
        // Auto-sync: ถ้า model ปัจจุบันไม่ได้อยู่ใน provider ที่เลือก
        // (เช่นเพิ่งสลับ provider) → เลือก model ตัวแรกของ provider ให้อัตโนมัติ
        // กันกรณี mismatch เงียบๆ (routing ใช้ prefix ของ modelName เป็นหลัก)
        if (providerModels.isNotEmpty()) {
            val belongs = if (selectedProvider == "gemini") !mainModel.contains("/")
                          else mainModel.startsWith("$selectedProvider/")
            if (!belongs) {
                val first = providerModels.first()
                mainModel = if (selectedProvider == "gemini") first.id
                            else "$selectedProvider/${first.id}"
            }
        }
        isLoadingModels = false
    }

    // Live models: Live mode รองรับเฉพาะ Google Gemini (Live API)
    // — ดึงจาก gemini เสมอ ไม่ขึ้นกับ provider ที่เลือกในส่วน Main Model
    LaunchedEffect(geminiKey) {
        liveModels = viewModel.getLiveCapableModels("gemini", geminiKey.ifBlank { null })
    }

    var sectLanguage by remember { mutableStateOf(true) }
    var sectApiKeys by remember { mutableStateOf(true) }
    var sectModels by remember { mutableStateOf(true) }
    var sectFallback by remember { mutableStateOf(false) }
    var sectLive by remember { mutableStateOf(false) }
    var sectIdentity by remember { mutableStateOf(false) }
    var sectLocalAi by remember { mutableStateOf(false) }
    var sectWidget by remember { mutableStateOf(false) }
    var sectPermissions by remember { mutableStateOf(false) }

    // ─── Identity state (โหลดจาก JarvisPersona ปัจจุบัน) ───────────────────
    val currentIdentity = com.skyliner2008.jarvis.ai.JarvisPersona.identity
    var agentName by remember { mutableStateOf(currentIdentity.agentName) }
    var agentCreature by remember { mutableStateOf(currentIdentity.agentCreature) }
    var agentVibe by remember { mutableStateOf(currentIdentity.agentVibe) }
    var agentGender by remember { mutableStateOf(currentIdentity.agentGender) }
    var userName by remember { mutableStateOf(currentIdentity.userName) }
    var userCallName by remember { mutableStateOf(currentIdentity.userCallName) }
    var userNotes by remember { mutableStateOf(currentIdentity.userNotes) }

    val scope = rememberCoroutineScope()
    val testResults = remember { mutableStateMapOf<String, ApiKeyTester.TestResult?>() }
    val testing = remember { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing),
    ) {
        // ─── Language Selector section ──────────────────────────────────────
        SectionCard(
            title = s.languageSectionTitle,
            icon = Icons.Default.Translate,
            expanded = sectLanguage,
            onToggle = { sectLanguage = !sectLanguage },
            trailing = {
                val activeResolved = currentAppLanguage.resolve()
                Text(
                    "${activeResolved.flag} ${activeResolved.nativeName}",
                    color = JarvisTheme.Cyan,
                    fontSize = HelperSize,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(end = 6.dp),
                )
            },
        ) {
            Text(
                s.languageSyncHint,
                color = Color.White.copy(alpha = 0.65f),
                fontSize = HelperSize,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AppLanguage.selectable.forEach { lang ->
                    val selected = currentAppLanguage == lang
                    val label = if (lang == AppLanguage.SYSTEM) {
                        val resolved = lang.resolve()
                        "${lang.flag} ${s.languageAutoLabel} (${resolved.nativeName})"
                    } else {
                        "${lang.flag} ${lang.nativeName}"
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setAppLanguage(lang) },
                        label = {
                            Text(
                                label,
                                fontSize = BodySize,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = JarvisTheme.Surface,
                            labelColor = Color.White.copy(alpha = 0.85f),
                            selectedContainerColor = JarvisTheme.Cyan.copy(alpha = 0.22f),
                            selectedLabelColor = JarvisTheme.Cyan,
                        ),
                    )
                }
            }
        }

        // ─── API Keys section ───────────────────────────────────────────────
        SectionCard(
            title = s.apiKeysTitle,
            icon = Icons.Default.Key,
            expanded = sectApiKeys,
            onToggle = { sectApiKeys = !sectApiKeys },
            trailing = {
                IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                    Icon(
                        imageVector = if (apiKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = s.toggleVisibility,
                        tint = JarvisTheme.Cyan,
                    )
                }
            },
        ) {
            ProviderMetas.forEach { meta ->
                run {
                    val key: String
                    val setter: (String) -> Unit
                    when (meta.id) {
                        "gemini" -> { key = geminiKey; setter = { geminiKey = it } }
                        "openrouter" -> { key = openRouterKey; setter = { openRouterKey = it } }
                        "groq" -> { key = groqKey; setter = { groqKey = it } }
                        "nvidia_nim" -> { key = nvidiaNimKey; setter = { nvidiaNimKey = it } }
                        "minimax" -> { key = minimaxKey; setter = { minimaxKey = it } }
                        else -> { key = ""; setter = { } }
                    }
                    ProviderKeyCard(
                        meta = meta,
                        key = key,
                        onKeyChange = setter,
                        visible = apiKeyVisible,
                        testing = testing[meta.id] == true,
                        result = testResults[meta.id],
                        onTest = {
                            scope.launch {
                                testing[meta.id] = true
                                testResults[meta.id] = viewModel.testApiKey(meta.id, key)
                                if (testResults[meta.id]?.ok == true && selectedProvider == meta.id) {
                                    providerModels = viewModel.getModelsForProvider(meta.id, showFreeOnly, key)
                                }
                                if (testResults[meta.id]?.ok == true && meta.id == "gemini") {
                                    liveModels = viewModel.getLiveCapableModels("gemini", key)
                                }
                                testing[meta.id] = false
                            }
                        },
                        trailingAction = if (meta.id == "gemini") {
                            {
                                // ปุ่มจัดการ multi API keys (free tier หลายเมล์)
                                IconButton(onClick = { showGeminiKeysDialog = true }, modifier = Modifier.size(28.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Key,
                                        contentDescription = "${s.manageGeminiKeysDesc} (${geminiApiKeys.size})",
                                        tint = if (geminiApiKeys.size > 1) JarvisTheme.Green else JarvisTheme.Cyan,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        } else null,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        // ─── Main Model section ─────────────────────────────────────────────
        SectionCard(
            title = s.mainModelTitle,
            icon = Icons.Default.Memory,
            expanded = sectModels,
            onToggle = { sectModels = !sectModels },
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // ปุ่ม Auto Test (Groq / OpenRouter free) — ไล่เทสทุก model ว่า chat/tools ใช้ได้จริง
                    if (selectedProvider == "groq" || selectedProvider == "openrouter") {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    autoTestStatus = s.autoTestStart
                                    val pass = viewModel.autoTestProviderModels(selectedProvider) { c, t, id ->
                                        autoTestStatus = "${s.autoTestProgressPrefix}$c/$t: $id"
                                    }
                                    autoTestStatus = "${s.autoTestDonePrefix}$pass${s.autoTestDoneSuffix}"
                                    providerModels = viewModel.getModelsForProvider(
                                        selectedProvider, showFreeOnly, keyFor(selectedProvider).ifBlank { null }
                                    )
                                }
                            },
                            enabled = autoTestStatus?.startsWith("🧪") != true,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = s.autoTestModels,
                                tint = if (autoTestStatus?.startsWith("🧪") == true) Color.White.copy(alpha = 0.3f) else JarvisTheme.Green,
                            )
                        }
                    }
                    IconButton(onClick = { refreshTick++ }, enabled = !isLoadingModels) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = s.refreshModelList,
                            tint = if (isLoadingModels) Color.White.copy(alpha = 0.3f) else JarvisTheme.Cyan,
                        )
                    }
                }
            },
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = providerExpanded,
                    onExpandedChange = { providerExpanded = !providerExpanded },
                    modifier = Modifier.weight(1f),
                ) {
                    OutlinedTextField(
                        value = selectedProvider.uppercase(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(s.providerLabel, fontSize = HelperSize) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = providerExpanded) },
                        modifier = Modifier
                            .menuAnchor(type = MenuAnchorType.PrimaryNotEditable, enabled = true)
                            .fillMaxWidth()
                            .heightIn(min = FieldHeight),
                        colors = fieldColors(),
                    )
                    ExposedDropdownMenu(
                        expanded = providerExpanded,
                        onDismissRequest = { providerExpanded = false },
                        containerColor = JarvisTheme.Card,
                    ) {
                        ProviderMetas.forEach { meta ->
                            DropdownMenuItem(
                                text = { Text(meta.id.uppercase(), color = Color.White, fontSize = BodySize) },
                                onClick = { selectedProvider = meta.id; providerExpanded = false },
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(
                    expanded = mainExpanded,
                    onExpandedChange = { mainExpanded = !mainExpanded },
                    modifier = Modifier.weight(1.5f),
                ) {
                    val display = if (isLoadingModels) common.loading else mainModel.substringAfter("/")
                    OutlinedTextField(
                        value = display,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(s.modelLabel, fontSize = HelperSize) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mainExpanded) },
                        modifier = Modifier
                            .menuAnchor(type = MenuAnchorType.PrimaryNotEditable, enabled = true)
                            .fillMaxWidth()
                            .heightIn(min = FieldHeight),
                        colors = fieldColors(),
                    )
                    ExposedDropdownMenu(
                        expanded = mainExpanded,
                        onDismissRequest = { mainExpanded = false },
                        containerColor = JarvisTheme.Card,
                    ) {
                        if (providerModels.isEmpty() && !isLoadingModels) {
                            val emptyHint = when {
                                keyFor(selectedProvider).isBlank() -> s.noApiKeyHint
                                else -> s.loadModelsFailedHint
                            }
                            DropdownMenuItem(
                                text = { Text(emptyHint, color = Color.White.copy(alpha = 0.5f), fontSize = BodySize) },
                                onClick = {},
                            )
                        }
                        // Search filter — มีประโยชน์มากกับ OpenRouter (200+ models)
                        if (providerModels.size > 8) {
                            DropdownMenuItem(
                                text = {
                                    OutlinedTextField(
                                        value = modelSearch,
                                        onValueChange = { modelSearch = it },
                                        placeholder = { Text("${s.searchModelsPlaceholder} (${providerModels.size} ${s.modelsUnit})", color = Color.White.copy(alpha = 0.35f), fontSize = HelperSize) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = fieldColors(),
                                    )
                                },
                                onClick = {},
                            )
                        }
                        val filteredModels = providerModels.filter {
                            modelSearch.isBlank()
                                || it.displayName.contains(modelSearch, ignoreCase = true)
                                || it.id.contains(modelSearch, ignoreCase = true)
                        }
                        filteredModels.forEach { model ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(model.displayName, color = Color.White, fontSize = BodySize)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (model.isFree) Text("FREE", color = JarvisTheme.Cyan, fontSize = HelperSize)
                                            if (model.supportsFunctions) Text("🔧 tools", color = JarvisTheme.Green, fontSize = HelperSize)
                                            if (model.supportsVision) Text("👁 vision", color = JarvisTheme.Purple, fontSize = HelperSize)
                                        }
                                    }
                                },
                                onClick = {
                                    mainModel = if (selectedProvider == "gemini") model.id else "$selectedProvider/${model.id}"
                                    mainExpanded = false
                                },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            // สถานะ auto-test (แสดงระหว่างเทส/หลังเทสเสร็จ)
            autoTestStatus?.let { status ->
                Text(
                    status,
                    color = if (status.startsWith("✅")) JarvisTheme.Green else JarvisTheme.Amber,
                    fontSize = HelperSize,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            // Free-only filter — ใช้ได้กับ provider ที่มี free tier
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Checkbox(
                    checked = showFreeOnly,
                    onCheckedChange = { showFreeOnly = it; viewModel.setShowFreeModelsOnly(it) },
                    enabled = selectedProvider in freeFilterProviders,
                    colors = CheckboxDefaults.colors(
                        checkedColor = JarvisTheme.Cyan,
                        uncheckedColor = Color.White.copy(alpha = 0.5f),
                        checkmarkColor = JarvisTheme.Card,
                        disabledCheckedColor = Color.White.copy(alpha = 0.2f),
                        disabledUncheckedColor = Color.White.copy(alpha = 0.2f),
                    ),
                )
                Text(
                    s.showFreeOnly,
                    color = if (selectedProvider in freeFilterProviders) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.4f),
                    fontSize = BodySize,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Checkbox(
                    checked = autoTradingConfig.preferFreeOnly,
                    onCheckedChange = { viewModel.autoTrading.updatePreferFreeOnly(it) },
                    colors = CheckboxDefaults.colors(
                        checkedColor = JarvisTheme.Cyan,
                        uncheckedColor = Color.White.copy(alpha = 0.5f),
                        checkmarkColor = JarvisTheme.Card,
                    ),
                )
                Column {
                    Text(s.smartFreeFallback, color = Color.White, fontSize = BodySize, fontWeight = FontWeight.SemiBold)
                    Text(
                        s.smartFreeFallbackDesc,
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = HelperSize,
                    )
                }
            }
        }

        // ─── Gemini Fallback Chain (จัดลำดับเอง) ───────────────────────────
        SectionCard(
            title = s.fallbackTitle,
            icon = Icons.Default.Memory,
            expanded = sectFallback,
            onToggle = { sectFallback = !sectFallback },
        ) {
            Text(
                s.fallbackDesc,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = HelperSize,
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = fallbackText,
                onValueChange = { fallbackText = it },
                placeholder = {
                    Text(
                        com.skyliner2008.jarvis.data.ModelConfig.GEMINI_FALLBACK_MODELS.joinToString("\n"),
                        color = Color.White.copy(alpha = 0.35f),
                        fontSize = HelperSize,
                    )
                },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors(),
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = {
                    fallbackText = com.skyliner2008.jarvis.data.ModelConfig.GEMINI_FALLBACK_MODELS.joinToString("\n")
                }) {
                    Text(s.resetDefault, color = JarvisTheme.Cyan, fontSize = HelperSize)
                }
                TextButton(onClick = { fallbackText = "" }) {
                    Text(s.clearUseDefault, color = Color.White.copy(alpha = 0.5f), fontSize = HelperSize)
                }
            }
            Text(
                s.fallbackFooter,
                color = Color.White.copy(alpha = 0.45f),
                fontSize = HelperSize,
            )
        }

        // ─── Live / Multi-Modal Model section ──────────────────────────────
        SectionCard(
            title = s.liveModelTitle,
            icon = Icons.Default.Bolt,
            expanded = sectLive,
            onToggle = { sectLive = !sectLive },
        ) {
            ExposedDropdownMenuBox(
                expanded = liveExpanded,
                onExpandedChange = { liveExpanded = !liveExpanded },
            ) {
                OutlinedTextField(
                    value = liveModel.removePrefix("models/"),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(s.liveModelLabel, fontSize = HelperSize) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = liveExpanded) },
                    modifier = Modifier
                        .menuAnchor(type = MenuAnchorType.PrimaryNotEditable, enabled = true)
                        .fillMaxWidth()
                        .heightIn(min = FieldHeight),
                    colors = fieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = liveExpanded,
                    onDismissRequest = { liveExpanded = false },
                    containerColor = JarvisTheme.Card,
                ) {
                    if (liveModels.isEmpty()) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (geminiKey.isBlank()) s.liveNeedsGeminiKey
                                    else s.noLiveModelsFound,
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = BodySize,
                                )
                            },
                            onClick = {},
                        )
                    }
                    liveModels.forEach { model ->
                        DropdownMenuItem(
                            text = { Text(model.displayName.ifBlank { model.id }, color = Color.White, fontSize = BodySize) },
                            onClick = { liveModel = model.id; liveExpanded = false },
                        )
                    }
                }
            }
            Text(
                s.liveModelFooter,
                color = Color.White.copy(alpha = 0.55f),
                fontSize = HelperSize,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        // ─── Identity section ───────────────────────────────────────────────
        SectionCard(
            title = s.identityTitle,
            icon = Icons.Default.Person,
            expanded = sectIdentity,
            onToggle = { sectIdentity = !sectIdentity },
        ) {
            Text(
                s.identityDesc,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = HelperSize,
            )
            Text(s.agentIdentityHeader, color = JarvisTheme.Cyan, fontSize = HelperSize, fontWeight = FontWeight.Bold)
            IdentityField(s.agentNameLabel, agentName, { agentName = it }, s.agentNamePlaceholder)
            IdentityField(s.agentCreatureLabel, agentCreature, { agentCreature = it }, s.agentCreaturePlaceholder)
            IdentityField(s.agentVibeLabel, agentVibe, { agentVibe = it }, s.agentVibePlaceholder)
            IdentityField(s.agentGenderLabel, agentGender, { agentGender = it }, s.agentGenderPlaceholder)
            // ── Voice Profile (Live mode) — เลือกเสียงแล้ว sync เพศ/บุคลิกอัตโนมัติ ──
            ExposedDropdownMenuBox(
                expanded = voiceExpanded,
                onExpandedChange = { voiceExpanded = !voiceExpanded },
            ) {
                OutlinedTextField(
                    value = currentVoice,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(s.voiceProfileLabel, fontSize = HelperSize) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = voiceExpanded) },
                    modifier = Modifier
                        .menuAnchor(type = MenuAnchorType.PrimaryNotEditable, enabled = true)
                        .fillMaxWidth()
                        .heightIn(min = FieldHeight),
                    colors = fieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = voiceExpanded,
                    onDismissRequest = { voiceExpanded = false },
                    containerColor = JarvisTheme.Card,
                ) {
                    com.skyliner2008.jarvis.data.GeminiVoiceProfiles.all.forEach { p ->
                        val icon = if (p.gender == com.skyliner2008.jarvis.data.VoiceGender.FEMALE) "♀" else "♂"
                        DropdownMenuItem(
                            text = { Text("${p.name} ($icon) — ${p.tone}", color = Color.White, fontSize = BodySize) },
                            onClick = {
                                voiceExpanded = false
                                agentGender = if (p.gender == com.skyliner2008.jarvis.data.VoiceGender.FEMALE) s.femaleGender else s.maleGender
                                agentVibe = "${p.tone} (${s.voiceProfileTag} ${p.name})"
                                viewModel.selectVoiceProfile(p.name)
                            },
                        )
                    }
                }
            }
            Text(
                s.voiceProfileHint,
                color = Color.White.copy(alpha = 0.55f),
                fontSize = HelperSize,
                modifier = Modifier.padding(top = 6.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(s.userIdentityHeader, color = JarvisTheme.Cyan, fontSize = HelperSize, fontWeight = FontWeight.Bold)
            IdentityField(s.userNameLabel, userName, { userName = it }, s.userNamePlaceholder)
            IdentityField(s.userCallNameLabel, userCallName, { userCallName = it }, s.userCallNamePlaceholder)
            IdentityField(s.userNotesLabel, userNotes, { userNotes = it }, s.userNotesPlaceholder, singleLine = false)
        }

        // ─── Local AI section ───────────────────────────────────────────────
        SectionCard(
            title = s.localAiTitle,
            icon = Icons.Default.Memory,
            expanded = sectLocalAi,
            onToggle = { sectLocalAi = !sectLocalAi },
        ) {
            Text(
                s.localAiDesc,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = BodySize,
            )
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { viewModel.downloadLocalModel() },
                enabled = downloadProgress < 0f || downloadProgress >= 2f,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (downloadProgress >= 2f) JarvisTheme.Cyan.copy(alpha = 0.4f) else JarvisTheme.Cyan,
                    disabledContainerColor = JarvisTheme.Surface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = FieldHeight),
            ) {
                val btnText = when {
                    downloadProgress in 0f..1f -> "${s.downloadingPrefix}${(downloadProgress * 100).toInt()}%"
                    downloadProgress >= 2f -> s.modelReady
                    else -> s.downloadLocalModel
                }
                Text(
                    btnText,
                    color = if (downloadProgress >= 2f) Color.White else JarvisTheme.Dark,
                    fontWeight = FontWeight.Bold,
                    fontSize = BodySize,
                )
            }
            if (downloadProgress in 0f..1f) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { downloadProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = JarvisTheme.Cyan,
                    trackColor = JarvisTheme.Surface,
                )
            }
        }

        // ─── Floating Widget section ────────────────────────────────────────
        SectionCard(
            title = s.floatingWidgetTitle,
            icon = Icons.Default.Bolt,
            expanded = sectWidget,
            onToggle = { sectWidget = !sectWidget },
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.floatingWidgetTitle, color = Color.White, fontSize = BodySize, fontWeight = FontWeight.Medium)
                    Text(
                        s.floatingWidgetDesc,
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = HelperSize,
                    )
                }
                Switch(
                    checked = widgetActive,
                    onCheckedChange = { active ->
                        widgetActive = active
                        viewModel.setFloatingWidgetEnabled(active)
                        if (active) onStartWidget() else onStopWidget()
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = JarvisTheme.Card,
                        checkedTrackColor = JarvisTheme.Cyan,
                    ),
                )
            }
        }

        // ─── Backup / Restore section ───────────────────────────────────────
        BackupSection()

        // ─── Setup Checklist section ────────────────────────────────────────
        SectionCard(
            title = s.setupChecklistTitle,
            icon = Icons.Default.Warning,
            expanded = sectPermissions,
            onToggle = { sectPermissions = !sectPermissions },
        ) {
            if (setupChecks.isEmpty()) {
                val tint = if (allFilesAccessGranted) JarvisTheme.Green else JarvisTheme.Amber
                Surface(
                    color = tint.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (allFilesAccessGranted) s.filePermGranted else s.filePermRequired,
                            color = tint,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = BodySize,
                        )
                        if (!allFilesAccessGranted) {
                            Button(
                                onClick = requestAllFilesPermission,
                                colors = ButtonDefaults.buttonColors(containerColor = JarvisTheme.Purple.copy(alpha = 0.35f)),
                                modifier = Modifier.heightIn(min = FieldHeight),
                            ) {
                                Text(s.grantPermission, color = Color.White, fontSize = BodySize)
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    setupChecks.forEach { item ->
                        val tint = if (item.granted) JarvisTheme.Green else JarvisTheme.Amber
                        Surface(
                            color = tint.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        (if (item.granted) "✓ " else "⚠ ") + item.title,
                                        color = tint,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = BodySize,
                                    )
                                    Text(item.description, color = Color.Gray, fontSize = 12.sp)
                                }
                                if (!item.granted) {
                                    Button(
                                        onClick = item.onFix,
                                        colors = ButtonDefaults.buttonColors(containerColor = JarvisTheme.Purple.copy(alpha = 0.35f)),
                                        modifier = Modifier.heightIn(min = FieldHeight),
                                    ) {
                                        Text(s.configureBtn, color = Color.White, fontSize = BodySize)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ─── Save / Cancel ──────────────────────────────────────────────────
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onDismiss,
                modifier = Modifier.weight(1f).heightIn(min = FieldHeight),
                colors = ButtonDefaults.buttonColors(containerColor = JarvisTheme.Surface),
            ) {
                Text(common.cancel, color = Color.White, fontSize = BodySize)
            }
            Button(
                onClick = {
                    viewModel.updateSettings(
                        key = geminiKey,
                        model = mainModel,
                        liveModel = liveModel,
                        voice = viewModel.voiceName.value,
                        preferFree = autoTradingConfig.preferFreeOnly,
                    )
                    viewModel.updateExternalApiKeys(
                        openRouter = openRouterKey,
                        minimax = minimaxKey,
                        groq = groqKey,
                        nvidiaNim = nvidiaNimKey,
                    )
                    // fallback chain: 1 บรรทัด = 1 โมเดล เรียงจากตัวที่จะลองก่อน
                    viewModel.updateGeminiFallbackModels(
                        fallbackText.lines().map { it.trim() }.filter { it.isNotBlank() }
                    )
                    viewModel.updateIdentity(
                        agentName = agentName,
                        agentCreature = agentCreature,
                        agentVibe = agentVibe,
                        agentGender = agentGender,
                        userName = userName,
                        userCallName = userCallName,
                        userNotes = userNotes,
                    )
                    onDismiss()
                },
                modifier = Modifier.weight(1f).heightIn(min = FieldHeight),
                colors = ButtonDefaults.buttonColors(containerColor = JarvisTheme.Cyan),
            ) {
                Text(common.save, color = JarvisTheme.Dark, fontWeight = FontWeight.Bold, fontSize = BodySize)
            }
        }

        // ─── Gemini Multi-Key Manager dialog ────────────────────────────────
        if (showGeminiKeysDialog) {
            GeminiKeysDialog(
                keys = geminiApiKeys,
                primaryKey = geminiKey,
                onAdd = { viewModel.addGeminiApiKey(it) },
                onEdit = { old, new -> viewModel.editGeminiApiKey(old, new) },
                onDelete = { viewModel.removeGeminiApiKey(it) },
                onDismiss = { showGeminiKeysDialog = false },
            )
        }
    }
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    trailing: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        color = JarvisTheme.Card,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(CardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
            ) {
                Icon(icon, contentDescription = null, tint = JarvisTheme.Cyan, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(8.dp))
                Text(
                    title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = SectionTitleSize,
                    modifier = Modifier.weight(1f),
                )
                trailing?.invoke()
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                )
            }
            AnimatedVisibility(visible = expanded, enter = expandVertically(), exit = shrinkVertically()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    content()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProviderKeyCard(
    meta: ProviderMeta,
    key: String,
    onKeyChange: (String) -> Unit,
    visible: Boolean,
    testing: Boolean,
    result: ApiKeyTester.TestResult?,
    onTest: () -> Unit,
    trailingAction: @Composable (() -> Unit)? = null,
) {
    val s = LocalStrings.current.settings
    val formatHint = remember(key, meta.id, s) { ApiKeyTester.validateFormat(meta.id, key) }
    val geminiSoftHint = remember(key, meta.id, s) {
        if (meta.id == "gemini") ApiKeyTester.geminiPrefixHint(key) else null
    }
    Surface(
        color = JarvisTheme.Surface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    meta.displayName,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = LabelSize,
                    modifier = Modifier.weight(1f),
                )
                trailingAction?.invoke()
                StatusDot(result = result, testing = testing)
            }
            OutlinedTextField(
                value = key,
                onValueChange = onKeyChange,
                placeholder = {
                    val ph = if (meta.id == "gemini") s.pasteGeminiKeyPlaceholder else meta.placeholder
                    Text(ph, color = Color.White.copy(alpha = 0.35f), fontSize = BodySize)
                },
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().heightIn(min = FieldHeight),
                colors = fieldColors(),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                val hintColor = when {
                    formatHint != null && key.isNotBlank() -> JarvisTheme.Red
                    result != null && !result.ok -> JarvisTheme.Red
                    result != null && result.ok -> JarvisTheme.Green
                    geminiSoftHint != null && key.isNotBlank() -> JarvisTheme.Amber
                    else -> Color.White.copy(alpha = 0.5f)
                }
                val hintText = when {
                    formatHint != null && key.isNotBlank() -> formatHint
                    result != null -> result.displayMessage
                    geminiSoftHint != null && key.isNotBlank() -> geminiSoftHint
                    key.isBlank() -> "${s.prefixLabel}${meta.keyPrefixHint}"
                    else -> s.formatOkHint
                }
                Text(hintText, color = hintColor, fontSize = HelperSize, modifier = Modifier.weight(1f))
                TextButton(onClick = onTest, enabled = !testing && key.isNotBlank()) {
                    Text(
                        if (testing) s.testing else s.test,
                        color = JarvisTheme.Cyan,
                        fontSize = BodySize,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusDot(result: ApiKeyTester.TestResult?, testing: Boolean) {
    val color = when {
        testing -> JarvisTheme.Cyan
        result == null -> Color.White.copy(alpha = 0.25f)
        result.ok -> JarvisTheme.Green
        else -> JarvisTheme.Red
    }
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = JarvisTheme.Cyan.copy(alpha = 0.6f),
    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = JarvisTheme.Surface,
    unfocusedContainerColor = JarvisTheme.Surface,
    cursorColor = JarvisTheme.Cyan,
)

/** ช่องกรอกข้อมูล Identity — label + placeholder + helper */
@Composable
private fun IdentityField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = HelperSize) },
        placeholder = { Text(placeholder, color = Color.White.copy(alpha = 0.35f), fontSize = BodySize) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        modifier = Modifier.fillMaxWidth(),
        colors = fieldColors(),
    )
}

@Composable
private fun ServerProviderStatusCard(
    meta: ProviderMeta,
    pairingStatus: String,
    serverUrl: String
) {
    val s = LocalStrings.current.settings
    val statusColor = when (pairingStatus) {
        "APPROVED" -> JarvisTheme.Green
        "PENDING", "PAIRING_REQUEST_SENT" -> JarvisTheme.Amber
        else -> JarvisTheme.Red
    }
    val statusLabel = when (pairingStatus) {
        "APPROVED" -> s.statusApproved
        "PENDING" -> s.statusPending
        "PAIRING_REQUEST_SENT" -> s.statusPairingSent
        else -> s.statusNotConnected
    }
    val statusDesc = when (pairingStatus) {
        "APPROVED" -> s.statusApprovedDesc
        "PENDING" -> "${s.statusPendingDesc}\n$serverUrl"
        "PAIRING_REQUEST_SENT" -> s.statusPairingSentDesc
        else -> s.statusNotConnectedDesc
    }

    Surface(
        color = JarvisTheme.Surface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    meta.displayName,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = LabelSize,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    statusLabel,
                    color = statusColor,
                    fontSize = HelperSize,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                statusDesc,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = HelperSize,
                lineHeight = 16.sp
            )
        }
    }
}


// ─── Gemini Multi-Key Manager ────────────────────────────────────────────────
/**
 * Dialog จัดการ Gemini API keys หลายอัน (free tier หลายเมล์)
 * — add / edit / del เป็นปุ่มไอคอนเล็กต่อแถว
 * การเปลี่ยนแปลง persist ทันทีผ่าน ViewModel (ไม่ต้องกด Save ของหน้า Settings)
 * key ที่ใช้งานหลัก (primary จากช่อง Gemini ด้านบน) จะถูก merge เป็นหัว rotation chain อัตโนมัติ
 */
@Composable
private fun GeminiKeysDialog(
    keys: List<String>,
    primaryKey: String,
    onAdd: (String) -> Unit,
    onEdit: (old: String, new: String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val allStrings = LocalStrings.current
    val s = allStrings.settings
    val common = allStrings.common
    var newKeyText by remember { mutableStateOf("") }
    var editingKey by remember { mutableStateOf<String?>(null) }
    var editText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = JarvisTheme.Card,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Key, contentDescription = null, tint = JarvisTheme.Cyan, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(8.dp))
                Text("${s.geminiKeysTitlePrefix} (${keys.size})", color = Color.White, fontSize = SectionTitleSize, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    s.geminiKeysDesc,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = HelperSize,
                )

                // ── รายการ keys ──
                if (keys.isEmpty()) {
                    Text(
                        s.noBackupKeys,
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = HelperSize,
                    )
                }
                keys.forEach { k ->
                    Surface(color = JarvisTheme.Surface, shape = RoundedCornerShape(8.dp)) {
                        if (editingKey == k) {
                            // ── โหมดแก้ไข ──
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            ) {
                                OutlinedTextField(
                                    value = editText,
                                    onValueChange = { editText = it },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    colors = fieldColors(),
                                )
                                IconButton(onClick = {
                                    onEdit(k, editText)
                                    editingKey = null
                                }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Check, contentDescription = common.save, tint = JarvisTheme.Green, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { editingKey = null }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = common.cancel, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
                                }
                            }
                        } else {
                            // ── โหมดแสดง ──
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                                    Text(
                                        com.skyliner2008.jarvis.maskApiKey(k),
                                        color = Color.White,
                                        fontSize = BodySize,
                                    )
                                    if (k == primaryKey) {
                                        Text(s.primaryActive, color = JarvisTheme.Green, fontSize = HelperSize)
                                    }
                                }
                                IconButton(onClick = {
                                    editingKey = k
                                    editText = k
                                }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = common.edit, tint = JarvisTheme.Cyan, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onDelete(k) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = common.delete, tint = JarvisTheme.Red, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                // ── เพิ่ม key ใหม่ ──
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newKeyText,
                        onValueChange = { newKeyText = it },
                        placeholder = { Text(s.pasteNewGeminiKey, color = Color.White.copy(alpha = 0.35f), fontSize = HelperSize) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = fieldColors(),
                    )
                    Spacer(Modifier.size(4.dp))
                    IconButton(
                        onClick = {
                            if (newKeyText.isNotBlank()) {
                                onAdd(newKeyText)
                                newKeyText = ""
                            }
                        },
                        enabled = newKeyText.isNotBlank(),
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = s.addKey,
                            tint = if (newKeyText.isNotBlank()) JarvisTheme.Green else Color.White.copy(alpha = 0.3f),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(common.done, color = JarvisTheme.Cyan, fontWeight = FontWeight.Bold)
            }
        },
    )
}

// ─── Backup / Restore ────────────────────────────────────────────────────────

/**
 * สำรอง/กู้คืน: การเรียนรู้ของระบบปลุก AI (.json) และฐานข้อมูลทั้งหมด (.zip)
 * ปลายทาง/ต้นทางเลือกผ่านหน้าต่างไฟล์ของระบบ → เลือก Google Drive ได้
 */
@Composable
private fun BackupSection() {
    val allStrings = LocalStrings.current
    val s = allStrings.settings
    val common = allStrings.common
    var expanded by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<com.skyliner2008.jarvis.ui.BackupStatus?>(null) }
    var confirmRestore by remember { mutableStateOf(false) }
    val controller = com.skyliner2008.jarvis.ui.rememberBackupController { status = it }
    if (!controller.supported) return
    var summary by remember { mutableStateOf("") }
    LaunchedEffect(expanded, status) {
        if (expanded) summary = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { controller.storageSummary() }.getOrDefault("")
        }
    }

    SectionCard(
        title = s.backupTitle,
        icon = Icons.Default.Memory,
        expanded = expanded,
        onToggle = { expanded = !expanded },
    ) {
        Text(
            s.backupDesc,
            color = Color.White.copy(alpha = 0.6f), fontSize = HelperSize,
        )
        if (summary.isNotBlank()) {
            Text(summary, color = JarvisTheme.Cyan.copy(alpha = 0.85f), fontSize = HelperSize)
        }

        Text(s.learningBackupTitle, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = BodySize)
        Text(
            s.learningBackupDesc,
            color = Color.White.copy(alpha = 0.6f), fontSize = HelperSize,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            BackupButton(s.exportBtn, Modifier.weight(1f), controller.exportLearning)
            BackupButton(s.importBtn, Modifier.weight(1f), controller.importLearning)
        }

        Text(s.fullDbTitle, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = BodySize)
        Text(
            s.fullDbDesc,
            color = Color.White.copy(alpha = 0.6f), fontSize = HelperSize,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            BackupButton(s.backupBtn, Modifier.weight(1f), controller.backupDatabase)
            BackupButton(s.restoreBtn, Modifier.weight(1f)) { confirmRestore = true }
        }

        Text(s.ohlcvStoreTitle, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = BodySize)
        Text(
            s.ohlcvStoreDesc,
            color = Color.White.copy(alpha = 0.6f), fontSize = HelperSize,
        )
        BackupButton(s.pruneNowBtn, Modifier.fillMaxWidth()) {
            status = com.skyliner2008.jarvis.ui.BackupStatus.Done(runCatching { controller.pruneNow() }.getOrElse { "${common.errorPrefix}${it.message}" })
        }

        when (val st = status) {
            is com.skyliner2008.jarvis.ui.BackupStatus.Busy ->
                Text("⏳ ${st.message}", color = JarvisTheme.Cyan, fontSize = BodySize)
            is com.skyliner2008.jarvis.ui.BackupStatus.Done ->
                Text("✓ ${st.message}", color = JarvisTheme.Green, fontSize = BodySize)
            is com.skyliner2008.jarvis.ui.BackupStatus.Failed ->
                Text("✗ ${st.message}", color = JarvisTheme.Red, fontSize = BodySize)
            is com.skyliner2008.jarvis.ui.BackupStatus.RestoreReady -> Surface(
                color = JarvisTheme.Amber.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(st.message, color = JarvisTheme.Amber, fontSize = BodySize)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        BackupButton(s.restartAndRestore, Modifier.weight(1f), controller.restartNow)
                        BackupButton(common.cancel, Modifier.weight(1f), controller.cancelRestore)
                    }
                }
            }
            null -> Unit
        }
    }

    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            title = { Text(s.confirmRestoreTitle) },
            text = { Text(s.confirmRestoreBody) },
            confirmButton = {
                TextButton(onClick = { confirmRestore = false; controller.restoreDatabase() }) {
                    Text(s.chooseBackupFile, color = JarvisTheme.Amber)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRestore = false }) { Text(common.cancel) }
            },
        )
    }
}

@Composable
private fun BackupButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = JarvisTheme.Purple.copy(alpha = 0.35f)),
        modifier = modifier.heightIn(min = FieldHeight),
    ) {
        Text(label, color = Color.White, fontSize = BodySize)
    }
}
