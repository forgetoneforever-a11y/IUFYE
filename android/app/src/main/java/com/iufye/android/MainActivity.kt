package com.iufye.android

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Bg = Color(0xFF0E1621)
private val Panel = Color(0xFF17212B)
private val Accent = Color(0xFF2AABEE)
private val Muted = Color(0xFF8A9AA8)
private val Incoming = Color(0xFF182533)
private val Outgoing = Color(0xFF2B5278)

private data class LocalChat(
    val id: String,
    val name: String,
    val isGroup: Boolean = false,
    val online: Boolean = false,
    val unread: Int = 0
)
private data class LocalMessage(
    val id: String,
    val chatId: String,
    val text: String,
    val time: String,
    val mine: Boolean
)
private data class LocalPost(
    val id: String,
    val author: String,
    val text: String,
    val time: String,
    val likes: Int = 0
)

private class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("iufye_local_v1", Context.MODE_PRIVATE)

    fun loadChats(): List<LocalChat> {
        val raw = prefs.getString("chats", null) ?: return listOf(
            LocalChat("saved", "Избранное", online = true),
            LocalChat("demo1", "Александр", online = true),
            LocalChat("demo2", "Учёба • группа 211", isGroup = true),
            LocalChat("demo3", "Мария"),
            LocalChat("demo4", "Разработка IUFYE", isGroup = true)
        ).also { saveChats(it) }
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                LocalChat(o.getString("id"), o.getString("name"), o.optBoolean("group"), o.optBoolean("online"))
            }
        } catch (_: Exception) { emptyList() }
    }

    fun saveChats(chats: List<LocalChat>) {
        val array = JSONArray()
        chats.forEach { c ->
            array.put(JSONObject().put("id", c.id).put("name", c.name).put("group", c.isGroup).put("online", c.online))
        }
        prefs.edit().putString("chats", array.toString()).apply()
    }

    fun loadPosts(): List<LocalPost> {
        val raw = prefs.getString("wall_posts", null) ?: return listOf(
            LocalPost("welcome", "IUFYE", "Добро пожаловать на стену IUFYE! Здесь будут появляться записи пользователей и новости сообщества.", "Сегодня")
        ).also { savePosts(it) }
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                LocalPost(o.getString("id"), o.getString("author"), o.getString("text"), o.getString("time"), o.optInt("likes"))
            }
        } catch (_: Exception) { emptyList() }
    }

    fun savePosts(posts: List<LocalPost>) {
        val array = JSONArray()
        posts.forEach { p ->
            array.put(JSONObject().put("id", p.id).put("author", p.author).put("text", p.text).put("time", p.time).put("likes", p.likes))
        }
        prefs.edit().putString("wall_posts", array.toString()).apply()
    }

    fun loadProfileName(): String = prefs.getString("profile_name", "Мой профиль") ?: "Мой профиль"
    fun saveProfileName(name: String) { prefs.edit().putString("profile_name", name).apply() }

    fun loadBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)
    fun saveBoolean(key: String, value: Boolean) { prefs.edit().putBoolean(key, value).apply() }

    fun loadMessages(): List<LocalMessage> {
        val raw = prefs.getString("messages", "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                LocalMessage(o.getString("id"), o.getString("chat"), o.getString("text"), o.getString("time"), o.getBoolean("mine"))
            }
        } catch (_: Exception) { emptyList() }
    }

    fun saveMessages(messages: List<LocalMessage>) {
        val array = JSONArray()
        messages.forEach { m ->
            array.put(JSONObject().put("id", m.id).put("chat", m.chatId).put("text", m.text).put("time", m.time).put("mine", m.mine))
        }
        prefs.edit().putString("messages", array.toString()).apply()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(14, 22, 33)
        window.navigationBarColor = android.graphics.Color.rgb(14, 22, 33)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Accent, background = Bg, surface = Panel,
                onBackground = Color.White, onSurface = Color.White
            )) { IufyeApp() }
        }
    }
}

@Composable
private fun IufyeApp() {
    val context = LocalContext.current
    val store = remember { LocalStore(context) }
    var chats by remember { mutableStateOf(store.loadChats()) }
    var messages by remember { mutableStateOf(store.loadMessages()) }
    var posts by remember { mutableStateOf(store.loadPosts()) }
    var profileName by rememberSaveable { mutableStateOf(store.loadProfileName()) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var openedId by rememberSaveable { mutableStateOf<String?>(null) }
    var showNewChat by remember { mutableStateOf(false) }
    var newChatName by remember { mutableStateOf("") }
    var notifications by remember { mutableStateOf(store.loadBoolean("notifications_enabled", true)) }
    var newChatIsGroup by remember { mutableStateOf(false) }
    var showNewPost by remember { mutableStateOf(false) }
    var postDraft by remember { mutableStateOf("") }
    var showEditProfile by remember { mutableStateOf(false) }
    var profileDraft by remember { mutableStateOf(profileName) }

    fun addChat(name: String, isGroup: Boolean = false) {
        val clean = name.trim()
        if (clean.isNotEmpty()) {
            val chat = LocalChat("local_" + System.currentTimeMillis(), clean, isGroup = isGroup)
            chats = listOf(chat) + chats
            store.saveChats(chats)
            openedId = chat.id
            tab = 0
            newChatName = ""
            newChatIsGroup = false
            showNewChat = false
        }
    }
    fun publishPost(text: String) {
        val clean = text.trim()
        if (clean.isNotEmpty()) {
            val time = SimpleDateFormat("dd.MM.yyyy • HH:mm", Locale.getDefault()).format(Date())
            posts = listOf(LocalPost(System.currentTimeMillis().toString(), profileName, clean, time)) + posts
            store.savePosts(posts)
            postDraft = ""
            showNewPost = false
            tab = 1
        }
    }
    fun sendMessage(chatId: String, text: String) {
        val clean = text.trim()
        if (clean.isNotEmpty()) {
            val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            messages = messages + LocalMessage(System.currentTimeMillis().toString(), chatId, clean, time, true)
            store.saveMessages(messages)
        }
    }

    val activeChat = chats.firstOrNull { it.id == openedId }
    val visibleChats = chats.filter { it.name.contains(query, true) }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            if (openedId == null) NavigationBar(containerColor = Panel, contentColor = Color.White) {
                NavigationBarItem(tab == 0, { tab = 0 }, icon = { Icon(Icons.Default.Chat, null) }, label = { Text("Чаты") })
                NavigationBarItem(tab == 1, { tab = 1 }, icon = { Icon(Icons.Default.DynamicFeed, null) }, label = { Text("Лента") })
                NavigationBarItem(tab == 2, { tab = 2 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Профиль") })
                NavigationBarItem(tab == 3, { tab = 3 }, icon = { Icon(Icons.Default.Contacts, null) }, label = { Text("Контакты") })
                NavigationBarItem(tab == 4, { tab = 4 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Настройки") })
            }
        },
        floatingActionButton = {
            if (openedId == null && tab == 0) FloatingActionButton(
                onClick = { showNewChat = true }, containerColor = Accent, contentColor = Color.White
            ) { Icon(Icons.Default.Edit, contentDescription = "Создать чат") }
            if (openedId == null && (tab == 1 || tab == 2)) FloatingActionButton(
                onClick = { showNewPost = true }, containerColor = Accent, contentColor = Color.White
            ) { Icon(Icons.Default.Add, contentDescription = "Новая запись") }
        }
    ) { padding ->
        when {
            activeChat != null -> ChatScreen(
                chat = activeChat,
                messages = messages.filter { it.chatId == activeChat.id },
                onBack = { openedId = null },
                onSend = { sendMessage(activeChat.id, it) },
                onOpenProfile = { openedId = null; tab = 2 },
                contentPadding = padding
            )
            tab == 0 -> Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("IUFYE", color = Accent, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("Мессенджер", color = Muted, fontSize = 12.sp)
                    }
                    IconButton(onClick = { tab = 2 }) { Icon(Icons.Default.MoreVert, "Меню", tint = Color.White) }
                }
                SearchBox(query, { query = it }, "Поиск")
                LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
                    items(visibleChats, key = { it.id }) { chat ->
                        val last = messages.lastOrNull { it.chatId == chat.id }
                        ChatRow(chat, last?.text ?: if (chat.id == "saved") "Заметки и сохранённые сообщения" else "Начните переписку", last?.time ?: "", onClick = { openedId = chat.id })
                    }
                    if (visibleChats.isEmpty()) item {
                        EmptyState("Ничего не найдено", "Попробуйте изменить поисковый запрос.")
                    }
                }
            }
            tab == 1 -> FeedScreen(posts = posts, profileName = profileName, padding = padding)
            tab == 2 -> ProfileScreen(
                profileName = profileName,
                posts = posts.filter { it.author == profileName },
                onNewPost = { showNewPost = true },
                onEdit = { profileDraft = profileName; showEditProfile = true },
                padding = padding
            )
            tab == 3 -> Column(Modifier.fillMaxSize().padding(padding)) {
                PageTitle("Контакты", "Локальные контакты для проверки интерфейса")
                listOf("Александр", "Мария", "Илья", "София").forEach { name ->
                    ChatRow(LocalChat("contact_$name", name, online = name == "Александр"), "Нажмите, чтобы создать локальный чат", "", onClick = { addChat(name) })
                }
                Text("Настоящий поиск пользователей появится после подключения сервера.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(20.dp))
            }
            else -> Column(Modifier.fillMaxSize().padding(padding)) {
                PageTitle("Настройки", "Локальные параметры приложения")
                SettingsRow(Icons.Default.Person, "Мой профиль", "Локальный профиль устройства") { tab = 2 }
                SettingsRow(Icons.Default.Notifications, "Уведомления", "Настройка локального режима") { notifications = !notifications }
                Row(Modifier.fillMaxWidth().clickable { notifications = !notifications }.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Локальная настройка уведомлений", Modifier.weight(1f), color = Color.White)
                    Switch(notifications, { notifications = it; store.saveBoolean("notifications_enabled", it) })
                }
                SettingsRow(Icons.Default.Storage, "Хранилище", "Сообщения и чаты хранятся на этом устройстве") { }
                SettingsRow(Icons.Default.Info, "О приложении", "IUFYE Android • локальная версия 0.3") { }
            }
        }
    }

    if (showNewPost) AlertDialog(
        onDismissRequest = { showNewPost = false },
        containerColor = Panel,
        title = { Text("Новая запись") },
        text = {
            OutlinedTextField(
                value = postDraft, onValueChange = { postDraft = it },
                modifier = Modifier.fillMaxWidth(), minLines = 4, maxLines = 7,
                placeholder = { Text("Что у вас нового?") }
            )
        },
        confirmButton = {
            TextButton(onClick = { publishPost(postDraft) }, enabled = postDraft.isNotBlank()) { Text("Опубликовать") }
        },
        dismissButton = { TextButton(onClick = { showNewPost = false }) { Text("Отмена") } }
    )

    if (showEditProfile) AlertDialog(
        onDismissRequest = { showEditProfile = false },
        containerColor = Panel,
        title = { Text("Имя профиля") },
        text = { OutlinedTextField(value = profileDraft, onValueChange = { profileDraft = it }, singleLine = true) },
        confirmButton = {
            TextButton(onClick = {
                val clean = profileDraft.trim()
                if (clean.isNotEmpty()) {
                    val oldName = profileName
                    profileName = clean
                    store.saveProfileName(clean)
                    posts = posts.map { if (it.author == oldName) it.copy(author = clean) else it }
                    store.savePosts(posts)
                }
                showEditProfile = false
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Отмена") } }
    )

    if (showNewChat) AlertDialog(
        onDismissRequest = { showNewChat = false },
        containerColor = Panel,
        title = { Text("Новый чат") },
        text = { OutlinedTextField(value = newChatName, onValueChange = { newChatName = it }, singleLine = true, label = { Text("Имя собеседника или название") }) },
        confirmButton = { TextButton(onClick = { addChat(newChatName) }) { Text("Создать") } },
        dismissButton = { TextButton(onClick = { showNewChat = false }) { Text("Отмена") } }
    )
}

@Composable
private fun ChatScreen(
    chat: LocalChat,
    messages: List<LocalMessage>,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onOpenProfile: () -> Unit,
    contentPadding: PaddingValues
) {
    var draft by rememberSaveable(chat.id) { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(contentPadding).background(Bg)) {
        Row(Modifier.fillMaxWidth().background(Panel).padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Accent) }
            Column(Modifier.weight(1f).clickable(onClick = onOpenProfile)) {
                Text(chat.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(if (chat.online) "в сети" else if (chat.isGroup) "группа" else "локальный чат", color = Muted, fontSize = 12.sp)
            }
            IconButton(onClick = {}) { Icon(Icons.Default.Call, "Позвонить", tint = Muted) }
            IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, "Ещё", tint = Muted) }
        }
        if (messages.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("Это начало вашей переписки.\nНапишите первое сообщение.", color = Muted, lineHeight = 22.sp)
        } else LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages, key = { it.id }) { msg ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.mine) Arrangement.End else Arrangement.Start) {
                    Column(Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp)).background(if (msg.mine) Outgoing else Incoming).padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(msg.text, color = Color.White, fontSize = 15.sp)
                        Text(msg.time, color = Color(0xFFB8C9D8), fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Panel).padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.AttachFile, "Вложение", tint = Muted) }
            OutlinedTextField(
                value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Сообщение…") }, maxLines = 4, shape = RoundedCornerShape(24.dp)
            )
            IconButton(onClick = { onSend(draft); draft = "" }, enabled = draft.isNotBlank()) {
                Icon(Icons.Default.Send, "Отправить", tint = if (draft.isNotBlank()) Accent else Muted)
            }
        }
    }
}

@Composable
private fun SearchBox(value: String, onChange: (String) -> Unit, hint: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clip(RoundedCornerShape(14.dp)).background(Panel).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Search, null, tint = Muted)
        Spacer(Modifier.width(10.dp))
        BasicTextField(value, onChange, modifier = Modifier.fillMaxWidth(), singleLine = true, textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White), decorationBox = { inner ->
            Box { if (value.isEmpty()) Text(hint, color = Muted); inner() }
        })
    }
}

@Composable
private fun ChatRow(chat: LocalChat, preview: String, time: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(54.dp).clip(CircleShape).background(Color(0xFF29465A)), contentAlignment = Alignment.Center) {
            Text(chat.name.take(1).uppercase(), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(chat.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(preview, color = Muted, fontSize = 13.sp, maxLines = 1)
        }
        if (time.isNotBlank()) Text(time, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}
@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column { Text(title, color = Color.White); Text(subtitle, color = Muted, fontSize = 12.sp) }
    }
}
@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun FeedScreen(posts: List<LocalPost>, profileName: String, padding: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(padding)) {
        PageTitle("Новости", "Последние записи сообщества и пользователей")
        if (posts.isEmpty()) {
            EmptyState("Пока записей нет", "Нажмите +, чтобы опубликовать первую запись.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(posts, key = { it.id }) { post -> PostCard(post) }
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    profileName: String,
    posts: List<LocalPost>,
    onNewPost: () -> Unit,
    onEdit: () -> Unit,
    padding: PaddingValues
) {
    Column(Modifier.fillMaxSize().padding(padding)) {
        Column(
            Modifier.fillMaxWidth().background(Panel).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(86.dp).clip(CircleShape).background(Color(0xFF29465A)), contentAlignment = Alignment.Center) {
                Text(profileName.take(1).uppercase(), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text(profileName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Профиль IUFYE", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onEdit) { Icon(Icons.Default.Edit, null); Spacer(Modifier.width(6.dp)); Text("Изменить") }
                Button(onClick = onNewPost, colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                    Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Запись")
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Мои записи", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text(posts.size.toString(), color = Muted, fontSize = 13.sp)
        }
        if (posts.isEmpty()) EmptyState("Записей пока нет", "Ваши публикации будут отображаться здесь.")
        else LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(posts, key = { it.id }) { post -> PostCard(post) }
        }
    }
}

@Composable
private fun PostCard(post: LocalPost) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF29465A)), contentAlignment = Alignment.Center) {
                Text(post.author.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(post.author, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(post.time, color = Muted, fontSize = 11.sp)
            }
            Icon(Icons.Default.MoreHoriz, null, tint = Muted)
        }
        Text(post.text, color = Color(0xFFE7EDF3), fontSize = 15.sp, lineHeight = 21.sp)
        HorizontalDivider(color = Color(0xFF263746))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.FavoriteBorder, null, tint = Muted, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(6.dp))
            Text(post.likes.toString(), color = Muted, fontSize = 12.sp)
            Spacer(Modifier.width(20.dp))
            Icon(Icons.Default.ChatBubbleOutline, null, tint = Muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Комментировать", color = Muted, fontSize = 12.sp)
        }
    }
}

