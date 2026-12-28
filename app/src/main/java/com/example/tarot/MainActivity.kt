package com.example.tarot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import kotlin.random.Random

// ---------- Колода: 78 карт ----------

private val majorArcana = listOf(
    "Шут", "Маг", "Верховная Жрица", "Императрица", "Император", "Иерофант",
    "Влюблённые", "Колесница", "Сила", "Отшельник", "Колесо Фортуны",
    "Справедливость", "Повешенный", "Смерть", "Умеренность", "Дьявол",
    "Башня", "Звезда", "Луна", "Солнце", "Суд", "Мир"
)
private val ranks = listOf(
    "Туз", "Двойка", "Тройка", "Четвёрка", "Пятёрка", "Шестёрка", "Семёрка",
    "Восьмёрка", "Девятка", "Десятка", "Паж", "Рыцарь", "Королева", "Король"
)
private val suits = listOf("Жезлов", "Кубков", "Мечей", "Пентаклей")
private val allCards = majorArcana + suits.flatMap { suit -> ranks.map { "$it $suit" } }

data class TarotCard(val name: String, val reversed: Boolean)

// ---------- Логика (сохраняется при повороте экрана) ----------

class TarotViewModel : ViewModel() {
    var count by mutableIntStateOf(3)
        private set
    val deck = mutableStateListOf<TarotCard>()
    val drawn = mutableStateListOf<TarotCard>()

    init { shuffle() }

    fun shuffle() {
        drawn.clear()
        deck.clear()
        // новый порядок каждый раз, 50% шанс перевёрнутой карты
        deck.addAll(allCards.shuffled().map { TarotCard(it, Random.nextBoolean()) })
    }

    fun chooseCount(n: Int) {
        if (n != count) {
            count = n
            shuffle()
        }
    }

    fun draw(card: TarotCard) {
        if (drawn.size < count && deck.remove(card)) drawn.add(card)
    }
}

// ---------- Интерфейс ----------

private val Night = Color(0xFF0F0A1C)
private val Panel = Color(0xFF1D1534)
private val Violet = Color(0xFF432A70)
private val Gold = Color(0xFFD9B65D)
private val Moon = Color(0xFFEDE8F7)
private val Rose = Color(0xFFE58BA3)

class MainActivity : ComponentActivity() {
    private val vm: TarotViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            val colors = darkColorScheme(
                primary = Gold, onPrimary = Night,
                background = Night, onBackground = Moon
            )
            MaterialTheme(colorScheme = colors) {
                Scaffold(containerColor = Night) { padding ->
                    TarotScreen(vm, Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
fun TarotScreen(vm: TarotViewModel, modifier: Modifier = Modifier) {
    val done = vm.drawn.size == vm.count

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text("✦ Таро ✦", color = Gold, fontSize = 34.sp,
                fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
        }
        item { Text("Сколько карт тянуть?") }
        item { CountPicker(vm.count, vm::chooseCount) }
        item {
            Text(
                if (done) "Расклад готов"
                else "Листайте и выбирайте: ${vm.drawn.size} из ${vm.count}"
            )
        }
        item {
            LazyRow(
                modifier = Modifier.alpha(if (done) 0.35f else 1f),
                horizontalArrangement = Arrangement.spacedBy((-28).dp)
            ) {
                items(vm.deck) { card -> CardBack { vm.draw(card) } }
            }
        }
        item { Button(onClick = { vm.shuffle() }) { Text("Перемешать заново") } }
        itemsIndexed(vm.drawn) { i, card -> DrawnCard(i + 1, card) }
    }
}

@Composable
fun CountPicker(selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(1, 2, 3, 4, 5, 6, 7, 8, 10, 13).chunked(5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { n ->
                    val active = n == selected
                    Box(
                        Modifier.size(52.dp).clip(CircleShape)
                            .background(if (active) Gold else Panel)
                            .clickable { onSelect(n) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$n", color = if (active) Night else Moon, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CardBack(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.size(96.dp, 160.dp).clip(shape)
            .background(Brush.verticalGradient(listOf(Violet, Panel)))
            .border(2.dp, Gold, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text("✦", color = Gold, fontSize = 32.sp)
    }
}

@Composable
fun DrawnCard(number: Int, card: TarotCard) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Panel).padding(16.dp)
    ) {
        Text("$number. ${card.name}", fontSize = 20.sp, fontFamily = FontFamily.Serif)
        Text(
            if (card.reversed) "▼ Перевёрнутая" else "▲ Прямая",
            color = if (card.reversed) Rose else Gold
        )
    }
}
