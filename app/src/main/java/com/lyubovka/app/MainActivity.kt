package com.lyubovka.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Lyubovka() }
    }
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF883B57), onPrimary = Color.White,
    primaryContainer = Color(0xFFF8DDE4), onPrimaryContainer = Color(0xFF471D30),
    background = Color(0xFFFFF7F8), onBackground = Color(0xFF2C2024),
    surface = Color(0xFFFFFBFB), onSurface = Color(0xFF2C2024),
    surfaceVariant = Color(0xFFF3E7EA), onSurfaceVariant = Color(0xFF67565D),
    outline = Color(0xFFD5C1C7), secondary = Color(0xFF815447)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFF0ABC1), onPrimary = Color(0xFF51223A),
    primaryContainer = Color(0xFF5A2E43), onPrimaryContainer = Color(0xFFFFE6EE),
    background = Color(0xFF191517), onBackground = Color(0xFFF5E7EA),
    surface = Color(0xFF241C20), onSurface = Color(0xFFF5E7EA),
    surfaceVariant = Color(0xFF362931), onSurfaceVariant = Color(0xFFDBC6CF),
    outline = Color(0xFF654B58), secondary = Color(0xFFEAB6A4)
)

@Composable
private fun Lyubovka(model: ChatViewModel = viewModel()) {
    val systemDark = isSystemInDarkTheme()
    var overrideDark by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val dark = overrideDark ?: systemDark
    BackHandler(enabled = model.opened.value) { model.opened.value = false }
    val view = LocalView.current
    SideEffect {
        (view.context as? ComponentActivity)?.let { activity ->
            WindowCompat.getInsetsController(activity.window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    val scheme = if (dark) DarkColors else LightColors
    val background by animateColorAsState(scheme.background, tween(250), label = "theme")
    MaterialTheme(colorScheme = scheme) {
        Surface(color = background, modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
                AnimatedContent(
                    targetState = model.opened.value,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
                    label = "screen"
                ) { opened ->
                    if (opened) ChatScreen(model, dark, { overrideDark = !dark })
                    else Welcome(dark, { overrideDark = !dark }) { model.opened.value = true }
                }
            }
        }
    }
}

@Composable
private fun ThemeButton(dark: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.testTag("theme_button")) {
        Icon(if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            contentDescription = if (dark) "Светлая тема" else "Тёмная тема")
    }
}

@Composable
private fun HeartMark(size: Int = 48) {
    Box(
        Modifier.size(size.dp).clip(RoundedCornerShape((size / 3).dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Favorite, null, Modifier.size((size / 2).dp),
            tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun Welcome(dark: Boolean, onTheme: () -> Unit, onOpen: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            ThemeButton(dark, onTheme)
        }
        Spacer(Modifier.weight(1f))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            HeartMark(96)
            Spacer(Modifier.height(24.dp))
            Text("Любовка", fontSize = 42.sp, fontWeight = FontWeight.Bold,
                letterSpacing = (-1.5).sp)
            Spacer(Modifier.height(8.dp))
            Text("Ваше пространство для двоих", style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(36.dp))
            Surface(color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Предварительная версия", fontWeight = FontWeight.SemiBold)
                        Text("Вход и синхронизация ещё не подключены.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onOpen, modifier = Modifier.fillMaxWidth().height(56.dp)
            .testTag("open_demo"), shape = RoundedCornerShape(18.dp)) {
            Text("Открыть демо-чат", fontSize = 16.sp)
        }
        Spacer(Modifier.height(14.dp))
        Text("v0.1 · без подключения к интернету",
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ChatScreen(model: ChatViewModel, dark: Boolean, onTheme: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    var menu by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    LaunchedEffect(model.messages.lastOrNull()?.id) {
        if (model.messages.isNotEmpty()) listState.animateScrollToItem(model.messages.lastIndex + 1)
    }
    Column(Modifier.fillMaxSize()) {
        Surface(color = colors.surface) {
            Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { model.opened.value = false }) {
                    Icon(Icons.Rounded.ArrowBack, "На главный экран")
                }
                HeartMark(42)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Любовка", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Text("Демо · локальный чат", fontSize = 12.sp, color = colors.onSurfaceVariant)
                }
                IconButton(onClick = { notice = "Голосовые звонки появятся в v0.4." }) {
                    Icon(Icons.Rounded.Phone, "Позвонить")
                }
                ThemeButton(dark, onTheme)
                Box {
                    IconButton(onClick = { menu = true }) {
                        Icon(Icons.Rounded.MoreVert, "Ещё")
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("Очистить демо-чат") },
                            onClick = { menu = false; confirmClear = true })
                    }
                }
            }
        }
        HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 15.dp)
            .testTag("messages"), state = listState,
            contentPadding = PaddingValues(vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item(key = "intro") {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(shape = CircleShape, color = colors.surfaceVariant) {
                        Text("Сегодня", Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant)
                    }
                    if (model.messages.isEmpty()) {
                        Spacer(Modifier.height(48.dp))
                        HeartMark(60)
                        Spacer(Modifier.height(14.dp))
                        Text("Здесь начнётся ваш разговор", fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text("Попробуйте написать сообщение. Оно останется только в этом демо.",
                            color = colors.onSurfaceVariant, textAlign = TextAlign.Center,
                            fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            items(model.messages, key = { it.id }) { message -> MessageBubble(message) }
        }
        Surface(color = colors.surface, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom) {
                IconButton(onClick = { notice = "Отправка фотографий появится в v0.3." }) {
                    Icon(Icons.Rounded.Photo, "Добавить фото", tint = colors.primary)
                }
                OutlinedTextField(
                    value = model.draft.value,
                    onValueChange = model::updateDraft,
                    placeholder = { Text("Сообщение") },
                    modifier = Modifier.weight(1f).testTag("message_input"),
                    shape = RoundedCornerShape(23.dp),
                    minLines = 1, maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.surfaceVariant,
                        unfocusedContainerColor = colors.surfaceVariant,
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.outline.copy(alpha = 0.45f)
                    )
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(onClick = model::sendLocal,
                    enabled = model.draft.value.isNotBlank(),
                    modifier = Modifier.size(48.dp).testTag("send_button")) {
                    Icon(Icons.Rounded.Send, "Отправить в демо")
                }
            }
        }
    }
    notice?.let { message ->
        AlertDialog(onDismissRequest = { notice = null }, title = { Text("Пока недоступно") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text("Понятно") } })
    }
    if (confirmClear) {
        AlertDialog(onDismissRequest = { confirmClear = false }, title = { Text("Очистить демо-чат?") },
            text = { Text("Все локальные сообщения и черновик будут удалены из этого сеанса.") },
            confirmButton = { TextButton(onClick = { model.clear(); confirmClear = false }) { Text("Очистить") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Отмена") } })
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val outgoing = message.direction == Direction.OUTGOING
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(topStart = 19.dp, topEnd = 19.dp,
        bottomStart = if (outgoing) 19.dp else 5.dp, bottomEnd = if (outgoing) 5.dp else 19.dp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (outgoing) Arrangement.End else Arrangement.Start) {
        Surface(
            color = if (outgoing) colors.primaryContainer else colors.surface,
            contentColor = if (outgoing) colors.onPrimaryContainer else colors.onSurface,
            shape = shape,
            modifier = Modifier.fillMaxWidth(0.82f).border(0.5.dp,
                colors.outline.copy(alpha = 0.32f), shape)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(message.text, fontSize = 16.sp, lineHeight = 22.sp)
                Spacer(Modifier.height(5.dp))
                Text("${message.time} · только локально",
                    modifier = Modifier.align(Alignment.End),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant)
            }
        }
    }
}
