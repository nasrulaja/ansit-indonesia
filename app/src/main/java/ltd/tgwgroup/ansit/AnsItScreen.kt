package ltd.tgwgroup.ansit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

@Composable
internal fun AnsItScreen(model: MainViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(model) {
        model.events.collect { notice ->
            if (notice.saved) { focus.clearFocus(); keyboard?.hide() }
            snackbar.showSnackbar(notice.text)
        }
    }
    if (state.showAdjustment) {
        OverlayEditor(state.overlay, state.overlaySaving, snackbar, model::saveOverlay, model::cancelAdjustment)
    } else {
        AnsItContent(state, snackbar, model::edit, model::save, model::toggle, model::check,
            model::showGuide, model::dismissGuide, model::restartSystemUi, model::showAdjustment,
            model::editSearch, model::saveSearch, model::cancelValidation, model::editTrigger, model::saveTrigger,
            model::editTriggerSwap, model::editAnswerPrompt, model::saveAnswerPrompt)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AnsItContent(
    state: MainState,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    onEdit: (ApiForm) -> Unit = {},
    onSave: () -> Unit = {},
    onToggle: () -> Unit = {},
    onCheck: () -> Unit = {},
    onShowGuide: () -> Unit = {},
    onDismissGuide: () -> Unit = {},
    onRestart: () -> Unit = {},
    onAdjustment: () -> Unit = {},
    onSearchEdit: (SearchForm) -> Unit = {},
    onSearchSave: () -> Unit = {},
    onCancelValidation: () -> Unit = {},
    onTriggerEdit: (String) -> Unit = {},
    onTriggerSave: () -> Unit = {},
    onTriggerSwap: (Boolean) -> Unit = {},
    onPromptEdit: (String) -> Unit = {},
    onPromptSave: () -> Unit = {},
) {
    var confirmRestart by remember { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    if (showAbout) {
        AboutScreen(onBack = { showAbout = false })
        return
    }
    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { insets ->
        Box(Modifier.fillMaxSize().testTag("main_screen").padding(insets).imePadding(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 600.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp).padding(top = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF111A35)))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("AnsIt", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Soal di layar, jawaban siap kapan saja", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { showAbout = true }, modifier = Modifier.testTag("open_about")) {
                        Icon(Icons.Default.Info, "Tentang AnsIt")
                    }
                }

                ServiceCard(state, onToggle, onCheck, onAdjustment)

                if (!state.hookCurrent || state.root != RootAccess.GRANTED) {
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(if (state.root != RootAccess.GRANTED) "Selesaikan penyiapan awal" else "Modul SystemUI belum siap",
                                    style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(4.dp))
                                Text(if (state.snapshot?.hook == RootServiceStarter.Hook.LOADED) "Versi modul berubah, mulai ulang SystemUI."
                                    else "Beri izin Root, lalu aktifkan cakupan SystemUI di LSPosed.",
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = onShowGuide) { Text("Buka pengaturan") }
                        }
                    }
                }

                TriggerSettingsCard(state, onTriggerEdit, onTriggerSave, onTriggerSwap)
                ConfigurationCard(state, onEdit, onSave, onCancelValidation)
                SearchConfigurationCard(state, onSearchEdit, onSearchSave, onCancelValidation)
                AnswerPromptCard(state, onPromptEdit, onPromptSave)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tahan status bar untuk menjawab berturut-turut", style = MaterialTheme.typography.titleMedium)
                    Text("Tahan di sekitar baterai pada status bar sampai ambang tersimpan (" + state.triggerHoldMillis +
                        " ms); setelah terasa getaran, lepaskan untuk masuk mode menjawab berturut-turut. Ketuk baterai: soal berikutnya (" +
                        (if (state.triggerSavedSwap) "konteks dipertahankan" else "tanpa konteks") + "); ketuk dua kali baterai: soal berikutnya (" +
                        (if (state.triggerSavedSwap) "tanpa konteks" else "konteks dipertahankan") + "); tahan lagi untuk keluar. Jika tata letak baterai tidak dikenali, tahan sisi kanan status bar.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Saat konteks penuh akan muncul \"Konteks sudah penuh\"; ketuk untuk menghapus konteks dan lanjut, tahan untuk keluar. Setelah aplikasi ditutup, layanan yang sudah berjalan tetap aktif; setelah ponsel dimulai ulang, mulai lagi.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onShowGuide) { Text("Panduan penggunaan") }
                    TextButton(onClick = { showAbout = true }) { Text("Tentang AnsIt · " + BuildConfig.VERSION_NAME) }
                }
            }
        }
    }

    if (state.showGuide) {
        ModalBottomSheet(onDismissRequest = onDismissGuide, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            SetupGuide(state, onCheck, { confirmRestart = true }, onDismissGuide)
        }
    }
    if (confirmRestart) {
        AlertDialog(
            onDismissRequest = { confirmRestart = false },
            title = { Text("Mulai ulang SystemUI?") },
            text = { Text("Status bar dan navigation bar akan hilang sebentar, lalu sistem memulai ulang SystemUI. Aktifkan AnsIt di LSPosed terlebih dahulu dan centang hanya \"Antarmuka Sistem (com.android.systemui)\".") },
            confirmButton = { TextButton(onClick = { confirmRestart = false; onRestart() }) { Text("Mulai ulang") } },
            dismissButton = { TextButton(onClick = { confirmRestart = false }) { Text("Batal") } },
        )
    }
}

@Composable
private fun AnswerPromptCard(state: MainState, onEdit: (String) -> Unit, onSave: () -> Unit) {
    val enabled = !state.promptLoading && !state.promptSaving
    val limit = AnswerPromptConfig.MAX_LENGTH
    val tooLong = state.promptText.length > limit
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Prompt menjawab", style = MaterialTheme.typography.titleLarge)
            Text("Tambahkan bahasa jawaban, format, atau tingkat kedetail penjelasan. Kosongkan untuk memakai prompt bawaan.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(state.promptText, onEdit, enabled = enabled, minLines = 3, maxLines = 6,
                label = { Text("Permintaan khusus") },
                placeholder = { Text("Contoh: jawab soal bahasa Inggris dalam bahasa Inggris; untuk soal hitung cukup tambahkan satu baris rumus kunci.") },
                supportingText = { Text("${state.promptText.length} / $limit") },
                isError = tooLong, modifier = Modifier.fillMaxWidth().testTag("answer_prompt"))
            if (state.promptReadFailed) {
                Text("Gagal membaca prompt, simpan ulang.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically) {
                if (state.promptText.isNotEmpty()) {
                    TextButton(onClick = { onEdit("") }, enabled = enabled,
                        modifier = Modifier.testTag("clear_answer_prompt")) { Text("Kosongkan") }
                    Spacer(Modifier.width(8.dp))
                }
                FilledTonalButton(onClick = onSave, enabled = enabled && state.promptDirty && !tooLong,
                    modifier = Modifier.testTag("save_answer_prompt")) {
                    Text(if (state.promptSaving) "Menyimpan" else "Simpan prompt")
                }
            }
        }
    }
}

@Composable
private fun TriggerSettingsCard(state: MainState, onEdit: (String) -> Unit, onSave: () -> Unit,
                                onSwap: (Boolean) -> Unit) {
    val millis = state.triggerText.toIntOrNull()
    val valid = millis != null && millis in TriggerConfig.MIN_MS..TriggerConfig.MAX_MS
    val enabled = !state.triggerLoading && !state.triggerSaving
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Pengaturan pemicu", style = MaterialTheme.typography.titleLarge)
            Text("Atur berapa lama menahan baterai sebelum masuk mode menjawab berturut-turut. Hanya merespons saat layanan berjalan dan siap; setelah berhenti, tahan lama tidak diambil alih.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(state.triggerText, onEdit, enabled = enabled, singleLine = true,
                label = { Text("Ambang pemicu (milidetik)") }, supportingText = { Text("200–3000 ms, bawaan 650 ms") },
                isError = !valid, modifier = Modifier.fillMaxWidth().testTag("trigger_millis"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done))
            Slider(value = (millis ?: TriggerConfig.DEFAULT_MS).coerceIn(TriggerConfig.MIN_MS, TriggerConfig.MAX_MS).toFloat(),
                onValueChange = { onEdit(((it / 50).roundToInt() * 50).toString()) }, enabled = enabled,
                valueRange = TriggerConfig.MIN_MS.toFloat()..TriggerConfig.MAX_MS.toFloat(), steps = 55,
                modifier = Modifier.testTag("trigger_slider"))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Tukar ketuk/ketuk dua kali", style = MaterialTheme.typography.bodyLarge)
                    Text(if (state.triggerSwap) "Ketuk: pertahankan konteks, ketuk dua kali: hapus konteks" else "Ketuk: hapus konteks, ketuk dua kali: pertahankan konteks",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.triggerSwap, onCheckedChange = onSwap, enabled = enabled,
                    modifier = Modifier.testTag("swap_taps"))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (state.triggerDirty) "Ada perubahan belum disimpan" else "Tahan untuk masuk, tahan lagi untuk keluar",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = { onEdit(TriggerConfig.DEFAULT_MS.toString()) }, enabled = enabled,
                    modifier = Modifier.testTag("reset_trigger")) { Text("Kembalikan bawaan") }
            }
            FilledTonalButton(onClick = onSave, enabled = enabled && valid,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_trigger")) {
                if (state.triggerSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (state.triggerSaving) "Menyimpan…" else "Simpan pengaturan pemicu")
            }
            state.triggerNote?.let { Text(it, style = MaterialTheme.typography.bodySmall,
                color = if (state.triggerError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceCard(state: MainState, onToggle: () -> Unit, onCheck: () -> Unit, onAdjustment: () -> Unit) {
    val running = state.service == RootServiceStarter.State.RUNNING
    val scheme = MaterialTheme.colorScheme
    val container = scheme.surfaceContainer
    val content = scheme.onSurface
    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = container, contentColor = content)) {
        Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Layanan jawaban", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(when (state.service) {
                        RootServiceStarter.State.RUNNING -> "Berjalan"
                        RootServiceStarter.State.STOPPED -> "Berhenti"
                        RootServiceStarter.State.UNKNOWN -> if (state.root == RootAccess.UNAVAILABLE) "Status sementara tidak tersedia" else "Siap untuk dimulai"
                    }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
                IconButton(onClick = onCheck, enabled = !state.busy, modifier = Modifier.testTag("service_refresh")) {
                    if (state.operation == Operation.CHECK || state.operation == Operation.UPDATE)
                        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = content)
                    else Icon(Icons.Default.Refresh, "Periksa ulang layanan dan modul")
                }
            }
            Text(when (state.operation) {
                Operation.UPDATE -> "Memperbarui layanan Root yang berjalan ke versi saat ini…"
                Operation.RESTART -> "Menunggu SystemUI memuat ulang modul…"
                Operation.START -> "Memulai layanan dari paket terpasang saat ini…"
                Operation.STOP -> "Membatalkan tugas dan menghentikan layanan…"
                Operation.ADJUST -> "Menyembunyikan jawaban saat ini dan masuk mode penyesuaian…"
                else -> if (running) "Tahan area baterai di status bar untuk masuk mode menjawab berturut-turut; ketuk/ketuk dua kali baterai untuk lanjut."
                    else "Simpan konfigurasi model, lalu aktifkan layanan untuk mulai."
            }, style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(if (state.root == RootAccess.GRANTED) "Root sudah diizinkan" else "Root belum diperiksa", content)
                StatusPill(if (state.hookCurrent) "Modul aktif" else "Modul belum siap", content)
            }
            Button(onClick = onToggle, enabled = !state.busy && (running || (!state.saving && !state.searchSaving)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("service_control")) {
                if (running) Box(Modifier.size(16.dp).clip(RoundedCornerShape(3.dp)).background(LocalContentColor.current))
                else Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(when (state.operation) {
                    Operation.START -> "Memulai…"
                    Operation.STOP -> "Menghentikan…"
                    Operation.UPDATE -> "Memperbarui layanan…"
                    else -> when (state.service) {
                        RootServiceStarter.State.RUNNING -> "Hentikan"
                        RootServiceStarter.State.STOPPED -> "Mulai"
                        RootServiceStarter.State.UNKNOWN -> "Izinkan dan periksa"
                    }
                })
            }
            state.error?.let { Text(it, color = scheme.error, style = MaterialTheme.typography.bodySmall) }
            FilledTonalButton(onClick = onAdjustment, enabled = !state.overlayLoading && !state.busy && !state.saving && !state.searchSaving,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("adjustment_mode")) {
                Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Mode penyesuaian")
            }
            Text(if (state.checkedAt == null) "Penggunaan pertama perlu menyelesaikan penyiapan Root dan LSPosed"
                else "Terakhir diperiksa " + android.text.format.DateFormat.format("HH:mm:ss", state.checkedAt) +
                    if (running && state.serviceCurrent) " · layanan versi saat ini" else " · ketuk kanan atas untuk menyegarkan",
                style = MaterialTheme.typography.labelSmall, color = content.copy(alpha = .7f))
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(shape = CircleShape, color = color.copy(alpha = .08f), contentColor = color) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ConfigurationCard(state: MainState, onEdit: (ApiForm) -> Unit, onSave: () -> Unit, onCancel: () -> Unit) {
    val form = state.form
    var showKey by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val enabled = !state.saving && !state.searchSaving
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Konfigurasi model", style = MaterialTheme.typography.titleLarge)
                Text("Gunakan API kompatibel OpenAI yang mendukung input gambar. Saat menjawab berturut-turut, ketuk dua kali untuk mempertahankan konteks putaran sebelumnya.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedTextField(form.address, { onEdit(form.copy(address = it)) }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Alamat API") }, placeholder = { Text("https://api.example.com/v1") }, singleLine = true,
                enabled = enabled, supportingText = { Text("Mendukung alamat dasar atau alamat /chat/completions lengkap") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next))
            OutlinedTextField(form.key, { onEdit(form.copy(key = it)) }, modifier = Modifier.fillMaxWidth(),
                label = { Text("API Key") }, singleLine = true, enabled = enabled,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = { TextButton(onClick = { showKey = !showKey }) { Text(if (showKey) "Sembunyikan" else "Tampilkan") } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next))
            OutlinedTextField(form.model, { onEdit(form.copy(model = it)) }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Nama model") }, placeholder = { Text("Isi ID model yang mendukung input visual") }, singleLine = true, enabled = enabled,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); keyboard?.hide() }))
            if (state.dirty) Text("Ada perubahan belum disimpan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("Pengujian mengirim satu gambar uji lokal; jika pencarian aktif, pemanggilan alat juga akan diperiksa.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            FilledTonalButton(onClick = onSave, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("model_save_check")) {
                if (state.saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (state.saving) "Menguji…" else "Uji dan simpan")
            }
            state.modelCheck?.let { Text(it, style = MaterialTheme.typography.bodySmall,
                color = if (state.modelCheckPassed == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
            if (state.saving) TextButton(onClick = onCancel, modifier = Modifier.testTag("cancel_model_check")) { Text("Batal uji") }
        }
    }
}

@Composable
private fun SearchConfigurationCard(state: MainState, onEdit: (SearchForm) -> Unit, onSave: () -> Unit, onCancel: () -> Unit) {
    val form = state.search
    val enabled = !state.saving && !state.searchSaving
    var showKey by remember { mutableStateOf(false) }
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Pencarian web DeepSeek", style = MaterialTheme.typography.titleLarge)
            Text("Memungkinkan model utama mencari di web publik saat diperlukan. Jika diaktifkan, model utama harus mendukung input gambar sekaligus pemanggilan alat.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Izinkan AI mencari sesuai kebutuhan", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = form.enabled, onCheckedChange = { onEdit(form.copy(enabled = it)) }, enabled = enabled,
                    modifier = Modifier.testTag("search_enabled"))
            }
            OutlinedTextField(form.key, { onEdit(form.copy(key = it)) }, modifier = Modifier.fillMaxWidth().testTag("search_key"),
                label = { Text("DeepSeek API Key") }, singleLine = true, enabled = enabled,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = { TextButton(onClick = { showKey = !showKey }) { Text(if (showKey) "Sembunyikan" else "Tampilkan") } },
                supportingText = { Text("Gunakan Key platform DeepSeek; menonaktifkan pencarian tetap menyimpan Key.") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done))
            if (state.searchDirty) Text("Ada perubahan belum disimpan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("Saat diaktifkan, pencarian uji akan dijalankan; konfigurasi disimpan setelah pengujian berhasil. Permintaan uji mengikuti aturan biaya API.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FilledTonalButton(onClick = onSave, enabled = enabled,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("search_save_check")) {
                if (state.searchSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (state.searchSaving) { if (form.enabled) "Menguji…" else "Menyimpan…" }
                    else if (form.enabled) "Uji dan simpan" else "Simpan status nonaktif")
            }
            state.searchCheck?.let { Text(it, style = MaterialTheme.typography.bodySmall,
                color = if (state.searchCheckPassed == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
            if (state.searchSaving) TextButton(onClick = onCancel, modifier = Modifier.testTag("cancel_search_check")) { Text("Batal uji") }
        }
    }
}

@Composable
private fun SetupGuide(state: MainState, onCheck: () -> Unit, onRestart: () -> Unit, onDismiss: () -> Unit) {
    Column(Modifier.fillMaxWidth().testTag("setup_guide").verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Siapkan AnsIt", style = MaterialTheme.typography.headlineSmall)
                Text("Setelah pemasangan pertama dan pembaruan, periksa di sini.", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Tutup panduan penggunaan") }
        }
        SetupStep("1", "Izinkan akses Root", if (state.root == RootAccess.GRANTED) "Izin Root sudah terkonfirmasi."
            else "Ketuk tombol di bawah, lalu izinkan AnsIt pada dialog pengelola Root; jika pernah ditolak, ubah menjadi izinkan di pengelola terlebih dahulu.", state.root == RootAccess.GRANTED) {
            FilledTonalButton(onClick = onCheck, enabled = !state.busy) {
                Text(if (state.operation == Operation.CHECK) "Menunggu izin dan pemeriksaan…" else if (state.root == RootAccess.GRANTED) "Periksa ulang" else "Izinkan dan periksa")
            }
        }
        HorizontalDivider()
        SetupStep("2", "Aktifkan modul LSPosed", "Buka LSPosed → Modul → AnsIt, aktifkan modul. Centang cakupan hanya \"Antarmuka Sistem (com.android.systemui)\", lalu kembali ke sini.", state.hookCurrent) {
            Text(when {
                state.hookCurrent -> "Terkonfirmasi: SystemUI memuat modul versi ini"
                state.snapshot?.hook == RootServiceStarter.Hook.LOADED -> "Terdeteksi modul versi lama, SystemUI perlu dimulai ulang"
                state.snapshot?.hook == RootServiceStarter.Hook.ABSENT -> "Modul versi ini belum terdeteksi; periksa cakupan lalu mulai ulang SystemUI"
                else -> "Status modul belum diperiksa; hanya menyalakan sakelar modul tidak cukup"
            }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        HorizontalDivider()
        SetupStep("3", "Mulai ulang SystemUI agar modul aktif", "Aktivasi pertama atau pembaruan modul memerlukan mulai ulang SystemUI. Status bar dan navigation bar akan hilang sebentar, lalu sistem memulihkannya.", state.hookCurrent) {
            FilledTonalButton(onClick = onRestart, enabled = state.root == RootAccess.GRANTED && !state.busy) {
                Text(if (state.operation == Operation.RESTART) "Memulai ulang dan memeriksa…" else "Mulai ulang SystemUI")
            }
        }
        Text("Setelah selesai, isi dan simpan konfigurasi model, lalu ketuk \"Mulai\".",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(if (state.hookCurrent) "Selesai, atur model" else "Mengerti") }
    }
}

@Composable
private fun SetupStep(number: String, title: String, detail: String, done: Boolean, action: @Composable () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(shape = CircleShape, color = if (done) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(32.dp)) {
            Box(contentAlignment = Alignment.Center) {
                if (done) Icon(Icons.Default.Check, contentDescription = "Selesai", modifier = Modifier.size(18.dp))
                else Text(number, style = MaterialTheme.typography.labelLarge)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            action()
        }
    }
}

@Preview(name = "Stopped · Light", widthDp = 393, heightDp = 900, showBackground = true)
@Composable
private fun StoppedPreview() = AnsItTheme(dark = false) {
    AnsItContent(MainState(root = RootAccess.GRANTED, hookCurrent = true, overlayLoading = false,
        snapshot = RootServiceStarter.Snapshot(RootServiceStarter.State.STOPPED, "", "", RootServiceStarter.Hook.LOADED, "", "")))
}

@Preview(name = "Running · Dark", widthDp = 393, heightDp = 900, showBackground = true)
@Composable
private fun RunningPreview() = AnsItTheme(dark = true) {
    AnsItContent(MainState(root = RootAccess.GRANTED, hookCurrent = true, serviceCurrent = true, overlayLoading = false,
        snapshot = RootServiceStarter.Snapshot(RootServiceStarter.State.RUNNING, "", "", RootServiceStarter.Hook.LOADED, "", "")))
}
