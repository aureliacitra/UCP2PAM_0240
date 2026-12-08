package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.component.HewanCard
import com.example.ternakku.util.UiState
import com.example.ternakku.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onLogout: () -> Unit,
    vm: HewanViewModel = viewModel()
) {
    val snackbar = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<Hewan?>(null) }

    // Dipanggil tiap layar ini muncul, jadi setelah tambah/edit daftar otomatis segar
    LaunchedEffect(Unit) { vm.load() }
    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Hewan") },
                actions = { TextButton(onClick = onLogout) { Text("Logout") } }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAdd) { Text("+ Tambah") }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = vm.query,
                onValueChange = { vm.query = it },
                label = { Text("Cari nama atau jenis") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            when (val state = vm.listState) {
                is UiState.Idle, is UiState.Loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                is UiState.Error -> Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { vm.load() }) { Text("Coba lagi") }
                }

                is UiState.Success -> {
                    val items = vm.filtered
                    if (items.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(if (vm.query.isBlank()) "Belum ada data hewan" else "Data tidak ditemukan")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(items, key = { it.id }) { hewan ->
                                HewanCard(
                                    hewan = hewan,
                                    onEdit = { onEdit(hewan.id) },
                                    onDelete = { toDelete = hewan }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { hewan ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus data?") },
            text = { Text("Yakin ingin menghapus \"${hewan.nama}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(hewan.id)
                    toDelete = null
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } }
        )
    }
}