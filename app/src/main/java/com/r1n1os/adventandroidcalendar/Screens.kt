package com.r1n1os.adventandroidcalendar

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Gold = Color(0xFFFFD54F)
private val Navy = Color(0xFF0A1F3D)
private val Panel = Color(0xFF10294D)

private data class Reveal(val droid: Droid, val isNew: Boolean)

@Composable
fun DroidAdventApp(store: AdventStore) {
    var tab by remember { mutableIntStateOf(0) }
    var reveal by remember { mutableStateOf<Reveal?>(null) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy, Color(0xFF05101F))))
    ) {
        Snow()
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF061326)) {
                    NavigationBarItem(
                        selected = tab == 0, onClick = { tab = 0 },
                        icon = { Text("🎄", fontSize = 20.sp) }, label = { Text("Calendar") }
                    )
                    NavigationBarItem(
                        selected = tab == 1, onClick = { tab = 1 },
                        icon = { Text("🤖", fontSize = 20.sp) },
                        label = { Text("Collection (${store.opened.size}/24)") }
                    )
                }
            }
        ) { pad ->
            Column(Modifier.padding(pad).fillMaxSize()) {
                Header(store)
                if (tab == 0) {
                    CalendarScreen(store) { d, isNew -> reveal = Reveal(d, isNew) }
                } else {
                    CollectionScreen(store) { d -> reveal = Reveal(d, false) }
                }
            }
        }
    }

    reveal?.let { RevealDialog(it.droid, it.isNew) { reveal = null } }
}

@Composable
private fun Header(store: AdventStore) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Droid Advent", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Open a door each day, 1 to 24 December", color = Color(0xFF9FB3D1), fontSize = 12.sp)
        }
        if (store.isAfter24th) {
            if (store.preview) {
                TextButton(onClick = { store.reset() }) { Text("Reset", color = Gold) }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(checked = store.preview, onCheckedChange = { store.setPreview(it) })
                Text("Preview all", color = Color(0xFF9FB3D1), fontSize = 10.sp)
            }
        }
    }
}

// ---------------- Calendar ----------------

@Composable
fun CalendarScreen(store: AdventStore, onReveal: (Droid, Boolean) -> Unit) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(droids, key = { it.day }) { d ->
            val unlocked = store.isUnlocked(d.day)
            val opened = d.day in store.opened
            DoorTile(d, unlocked, opened) {
                when {
                    !unlocked -> Toast.makeText(ctx, "Door ${d.day} opens on ${d.day} December", Toast.LENGTH_SHORT).show()
                    opened -> onReveal(d, false)
                    else -> {
                        store.open(d.day)
                        scope.launch { delay(800); onReveal(d, true) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoorTile(d: Droid, unlocked: Boolean, opened: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val rot by animateFloatAsState(if (opened) -115f else 0f, tween(700), label = "door")
    val pulse = rememberInfiniteTransition(label = "pulse")
    val glow by pulse.animateFloat(
        0.25f, 1f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow"
    )
    val available = unlocked && !opened
    val base = if (d.day % 2 == 0) Color(0xFFC62828) else Color(0xFF2E7D32)

    Box(
        Modifier
            .aspectRatio(0.8f)
            .clip(shape)
            .background(Color(0xFF0B1B33))
            .clickable(onClick = onClick)
    ) {
        // what is behind the door
        if (opened || rot < 0f) {
            Column(
                Modifier.fillMaxSize().padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                DroidArt(d, Modifier.weight(1f, fill = false))
                Text(d.name, color = Color.White, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 1)
            }
        }
        // the door
        if (rot > -90f) {
            val density = LocalContext.current.resources.displayMetrics.density
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = rot
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        cameraDistance = 14f * density
                    }
                    .clip(shape)
                    .background(if (unlocked) base else base.copy(alpha = 0.3f))
                    .then(
                        if (available) Modifier.border(2.5.dp, Gold.copy(alpha = glow), shape)
                        else Modifier.border(1.dp, Color(0x33FFFFFF), shape)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.fillMaxSize().padding(10.dp)
                        .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(8.dp))
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${d.day}", fontSize = 28.sp, fontWeight = FontWeight.Bold,
                        color = if (unlocked) Gold else Color(0x80FFFFFF)
                    )
                    when {
                        available -> Text("Tap to open", fontSize = 10.sp, color = Gold.copy(alpha = glow))
                        !unlocked -> Text("🔒", fontSize = 12.sp)
                    }
                }
                Box(
                    Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)
                        .size(7.dp).clip(CircleShape)
                        .background(if (unlocked) Gold else Color(0x55FFFFFF))
                )
            }
        }
    }
}

// ---------------- Collection ----------------

@Composable
fun CollectionScreen(store: AdventStore, onSelect: (Droid) -> Unit) {
    val got = store.opened
    Column(Modifier.fillMaxSize()) {
        Text(
            if (got.isEmpty()) "Open a door to start your collection."
            else "${got.size} of 24 collected",
            color = Color(0xFF9FB3D1), fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(droids, key = { it.day }) { d ->
                val owned = d.day in got
                Column(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Panel)
                        .then(if (owned) Modifier.clickable { onSelect(d) } else Modifier)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    DroidArt(d, Modifier.fillMaxWidth(), silhouette = if (owned) null else Color(0xFF1E3A63))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (owned) d.name else "Day ${d.day}",
                        color = if (owned) Color.White else Color(0xFF6C84A8),
                        fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 1
                    )
                }
            }
        }
    }
}

// ---------------- Reveal dialog ----------------

@Composable
fun RevealDialog(d: Droid, isNew: Boolean, onDismiss: () -> Unit) {
    val bob by rememberInfiniteTransition(label = "bob").animateFloat(
        -6f, 6f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bobv"
    )
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(
                Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (isNew) "Door ${d.day} is open!" else "Door ${d.day}",
                    color = Gold, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                )
                Box(
                    Modifier.padding(vertical = 12.dp).size(200.dp).graphicsLayer {
                        scaleX = appear.value; scaleY = appear.value
                        translationY = bob.dp.toPx()
                    }
                ) { DroidArt(d, Modifier.fillMaxSize()) }
                Text(d.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(d.blurb, color = Color(0xFF9FB3D1), fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF3E2723))
                ) { Text(if (isNew) "Added to collection" else "Close") }
            }
        }
    }
}

// ---------------- Snow ----------------

@Composable
private fun Snow() {
    val flakes = remember {
        val r = java.util.Random(7)
        List(36) { Triple(r.nextFloat(), r.nextFloat(), 1 + r.nextInt(3)) } // x, offset, speed multiplier
    }
    val t by rememberInfiniteTransition(label = "snow").animateFloat(
        0f, 1f, infiniteRepeatable(tween(18000, easing = LinearEasing)), label = "snowt"
    )
    Canvas(Modifier.fillMaxSize()) {
        flakes.forEach { (x, off, k) ->
            val y = ((t * k + off) % 1f) * size.height
            val sway = sin((t * k + off) * 6.28f * 2f) * 12f
            drawCircle(Color(0x66FFFFFF), 1.5f + k, Offset(x * size.width + sway, y))
        }
    }
}
