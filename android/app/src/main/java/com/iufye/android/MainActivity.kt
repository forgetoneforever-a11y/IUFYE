package com.iufye.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AppBackground = Color(0xFF101820)
private val Panel = Color(0xFF17232D)
private val Accent = Color(0xFF2AABEE)
private val Muted = Color(0xFF8A9AA8)

private data class ChatPreview(
    val name: String,
    val message: String,
    val time: String,
    val initials: String,
    val unread: Int = 0,
    val online: Boolean = false
)

private val demoChats = listOf(
    ChatPreview("Александр", "Окей, тогда до завтра", "12:42", "А", 2, true),
    ChatPreview("Учёба • группа 211", "Илья: скинул фотографии", "11:58", "У", 5),
    ChatPreview("Мария", "Спасибо большое ❤️", "Вчера", "М", online = true),
    ChatPreview("Разработка IUFYE", "Ты: начинаем Android-клиент", "Вт", "I", 1),
    ChatPreview("Избранное", "Заметки и сохранённые сообщения", "Пн", "★")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Accent,
                background = AppBackground,
                surface = Panel,
                onBackground = Color(0xFFF4F7FA),
                onSurface = Color(0xFFF4F7FA)
            )) {
                IufyeApp()
            }
        }
    }
}

@Composable
private fun IufyeApp() {
    var selectedTab by rememberSaveable { mutableStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var openedChat by rememberSaveable { mutableStateOf<String?>(null) }

    val filteredChats = demoChats.filter {
        it.name.contains(query, ignoreCase = true) ||
            it.message.contains(query, ignoreCase = true)
    }

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            NavigationBar(containerColor = Panel) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0; openedChat = null },
                    icon = {
                        BadgedBox(badge = { Badge { Text("3") } }) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Чаты")
                        }
                    },
                    label = { Text("Чаты") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; openedChat = null },
                    icon = { Icon(Icons.Default.Groups, contentDescription = "Контакты") },
                    label = { Text("Контакты") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2; openedChat = null },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Настройки") },
                    label = { Text("Настройки") }
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 0 && openedChat == null) {
                Surface(
                    modifier = Modifier.size(56.dp).clickable { selectedTab = 1 },
                    shape = CircleShape,
                    color = Accent,
                    shadowElevation = 8.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Edit, contentDescription = "Новое сообщение", tint = Color.White)
                    }
                }
            }
        }
    ) { padding ->
        when {
            openedChat != null -> ConversationPlaceholder(
                name = openedChat!!,
                modifier = Modifier.padding(padding),
                onBack = { openedChat = null }
            )
            selectedTab == 0 -> {
                Column(Modifier.fillMaxSize().padding(padding)) {
                    Header()
                    SearchField(query = query, onQueryChange = { query = it })
                    LazyColumn {
                        items(filteredChats) { chat ->
                            ChatRow(chat = chat, onClick = { openedChat = chat.name })
                        }
                    }
                }
            }
            selectedTab == 1 -> SimplePage(
                title = "Контакты",
                subtitle = "Поиск пользователей по имени и username появится после подключения API.",
                modifier = Modifier.padding(padding)
            )
            else -> SimplePage(
                title = "Настройки",
                subtitle = "Профиль, приватность, уведомления и оформление.",
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("IUFYE", color = Accent, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Мессенджер", color = Muted, fontSize = 12.sp)
        }
        Text("⋮", color = Color.White, fontSize = 26.sp)
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(14.dp)).background(Panel).padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = Muted)
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) Text("Поиск", color = Muted)
                    inner()
                }
            }
        )
    }
}

@Composable
private fun ChatRow(chat: ChatPreview, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier.size(54.dp).clip(CircleShape)
                    .background(Color(0xFF29465A)),
                contentAlignment = Alignment.Center
            ) {
                Text(chat.initials, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            }
            if (chat.online) {
                Box(Modifier.size(13.dp).clip(CircleShape).background(Color(0xFF4CCB78)))
            }
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(chat.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(chat.message, color = Muted, fontSize = 13.sp, maxLines = 1)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(chat.time, color = Muted, fontSize = 11.sp)
            if (chat.unread > 0) {
                Box(
                    modifier = Modifier.clip(CircleShape).background(Accent).padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(chat.unread.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ConversationPlaceholder(name: String, modifier: Modifier = Modifier, onBack: () -> Unit) {
    Column(modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Panel).clickable(onClick = onBack).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹", color = Accent, fontSize = 30.sp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Демонстрационный экран", color = Muted, fontSize = 12.sp)
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                "Здесь появится переписка.\nПодключение сообщений — следующий этап.",
                color = Muted,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun SimplePage(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
    }
}
