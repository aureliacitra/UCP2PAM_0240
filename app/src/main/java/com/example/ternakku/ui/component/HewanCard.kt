package com.example.ternakku.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.data.model.Hewan
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HewanCard(
    hewan: Hewan,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Ikon hewan menyesuaikan jenis
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(text = hewanEmoji(hewan.jenis), fontSize = 26.sp)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(hewan.nama, style = MaterialTheme.typography.titleMedium)
                    Text(
                        hewan.status.replaceFirstChar { it.uppercase() },
                        color = if (hewan.status == "tersedia") MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Text("Jenis: ${hewan.jenis}")
                Text("Tanggal lahir: ${hewan.tanggalLahir?.take(10) ?: "-"}")
                Text(rupiah(hewan.harga), style = MaterialTheme.typography.titleSmall)
                Row {
                    TextButton(onClick = onEdit) { Text("Edit") }
                    TextButton(onClick = onDelete) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

// Pilih ikon berdasarkan kata kunci pada jenis hewan, default cakar 🐾
private fun hewanEmoji(jenis: String): String {
    val j = jenis.lowercase()
    fun has(vararg words: String) = words.any { j.contains(it) }
    return when {
        has("sapi", "lembu", "banteng") -> "🐄"
        has("kerbau") -> "🐃"
        has("kambing") -> "🐐"
        has("domba", "biri") -> "🐑"
        has("ayam") -> "🐔"
        has("bebek", "itik", "entok") -> "🦆"
        has("angsa") -> "🦢"
        has("kalkun") -> "🦃"
        has("babi") -> "🐖"
        has("kuda") -> "🐎"
        has("kelinci") -> "🐇"
        has("ikan", "lele", "nila", "gurame") -> "🐟"
        has("unta") -> "🐪"
        has("rusa") -> "🦌"
        has("burung", "merpati") -> "🐦"
        else -> "🐾"
    }
}

private fun rupiah(value: Int): String =
    "Rp " + NumberFormat.getNumberInstance(Locale("id", "ID")).format(value)