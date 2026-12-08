package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.util.UiState
import com.example.ternakku.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.ui.res.painterResource
import com.example.ternakku.R

// Ubah input angka jadi format YYYY-MM-DD (tanda '-' ditambah otomatis)
private fun formatTanggalInput(input: String): String {
    val digits = input.filter { it.isDigit() }.take(8)
    return buildString {
        digits.forEachIndexed { i, c ->
            if (i == 4 || i == 6) append('-')
            append(c)
        }
    }
}

// Valid kalau formatnya benar, tanggalnya ada di kalender, dan bukan di masa depan
private fun isValidDate(s: String): Boolean {
    if (s.length != 10) return false
    val date = runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(s)
    }.getOrNull()
    return date != null && date.time <= System.currentTimeMillis()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    id: Int,                    // -1 = tambah, selain itu = edit
    onBack: () -> Unit,
    onSaved: () -> Unit,
    vm: HewanViewModel = viewModel()
) {
    val isEdit = id != -1
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var showPicker by remember { mutableStateOf(false) }

    val tanggalError = tanggal.length == 10 && !isValidDate(tanggal)
    val tanggalIncomplete = tanggal.isNotEmpty() && tanggal.length < 10
    val tanggalOk = tanggal.isEmpty() || isValidDate(tanggal)

    LaunchedEffect(id) { if (isEdit) vm.loadHewan(id) }

    val editState = vm.editState
    LaunchedEffect(editState) {
        if (editState is UiState.Success) {
            val h = editState.data
            nama = h.nama
            jenis = h.jenis
            tanggal = h.tanggalLahir?.take(10) ?: ""
            harga = h.harga.toString()
            status = h.status
        }
    }

    val formState = vm.formState
    LaunchedEffect(formState) {
        if (formState is UiState.Success) {
            vm.resetForm()
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (editState is UiState.Error) {
                Text(editState.message, color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = nama, onValueChange = { nama = it },
                label = { Text("Nama hewan") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jenis, onValueChange = { jenis = it },
                label = { Text("Jenis (contoh: Sapi, Kambing)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tanggal,
                onValueChange = { tanggal = formatTanggalInput(it) },
                label = { Text("Tanggal lahir") },
                placeholder = { Text("YYYY-MM-DD") },
                singleLine = true,
                isError = tanggalError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = {
                    Text(
                        when {
                            tanggalError -> "Tanggal tidak valid atau di masa depan"
                            tanggalIncomplete -> "Lengkapi format YYYY-MM-DD"
                            else -> "Ketik angka (contoh 20240115) atau pilih dari kalender"
                        }
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { showPicker = true }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_celender),
                            contentDescription = "Pilih tanggal"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = harga, onValueChange = { harga = it.filter { c -> c.isDigit() } },
                label = { Text("Harga (Rp)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = status == "tersedia",
                    onClick = { status = "tersedia" },
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = status == "terjual",
                    onClick = { status = "terjual" },
                    label = { Text("Terjual") }
                )
            }

            if (formState is UiState.Error) {
                Text(formState.message, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { vm.save(id, nama, jenis, tanggal, harga, status) },
                enabled = formState !is UiState.Loading && editState !is UiState.Loading && tanggalOk,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (formState is UiState.Loading) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (isEdit) "Simpan Perubahan" else "Simpan")
                }
            }
        }
    }

    if (showPicker) {
        // Date picker bekerja dalam UTC, jadi format juga pakai UTC supaya tanggal tidak geser sehari
        val fmt = remember {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = false
            }
        }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = runCatching { fmt.parse(tanggal)?.time }.getOrNull(),
            selectableDates = object : SelectableDates {
                // Tanggal lahir tidak boleh di masa depan
                override fun isSelectableDate(utcTimeMillis: Long) =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { tanggal = fmt.format(Date(it)) }
                    showPicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}