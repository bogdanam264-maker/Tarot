package com.example.tarot

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

fun formatSpread(cards: List<TarotCard>): String {
    val n = cards.size
    val word = when {
        n % 100 in 11..14 -> "карт"
        n % 10 == 1 -> "карта"
        n % 10 in 2..4 -> "карты"
        else -> "карт"
    }
    val lines = cards.mapIndexed { i, card ->
        val position = if (card.reversed) "▼ Перевёрнутая" else "▲ Прямая"
        "${i + 1}. ${card.name} — $position"
    }
    return "✦ Расклад Таро ($n $word) ✦\n" + lines.joinToString("\n")
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Расклад Таро", text))
}

@Composable
fun ActionButtons(vm: TarotViewModel) {
    val context = LocalContext.current
    var taps by remember { mutableIntStateOf(0) }
    var copied by remember { mutableStateOf(false) }

    // каждое нажатие заново запускает двухсекундный отсчёт
    LaunchedEffect(taps) {
        if (taps > 0) {
            copied = true
            delay(2000)
            copied = false
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = {
                vm.shuffle()
                copied = false
            },
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(8.dp)
        ) {
            Text("Перемешать заново", textAlign = TextAlign.Center)
        }
        OutlinedButton(
            onClick = {
                copyToClipboard(context, formatSpread(vm.drawn))
                taps++
            },
            enabled = vm.drawn.isNotEmpty(),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        ) {
            Text(
                if (copied) "Скопировано ✓" else "Скопировать расклад",
                textAlign = TextAlign.Center
            )
        }
    }
}
