
package com.vyro.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val VBackground = Color(0xFF080A09)
private val VSurface = Color(0xFF14251E)
private val VAccent = Color(0xFF36745C)
private val VMuted = Color(0xFFA5AEA9)
private val VMessage = Color(0xFF285B4A)

private data class DemoMessage(
    val text: String,
    val sender: String,
    val mine: Boolean,
    val time: String
)

private class DemoChat(
    val id: Int,
    val name: String,
    val initial: String,
    val isGroup: Boolean,
    val members: List<String>,
    val messages: MutableList<DemoMessage>
)

private data class DemoUser(
    val name: String,
    val initial: String,
    val username: String,
    val bio: String,
    val online: Boolean
)

private val demoUsers = listOf(
    DemoUser("علی رضایی", "ع", "@ali_rezaei", "زندگی کوتاهه، از لحظه‌ها لذت ببر", true),
    DemoUser("محمد", "م", "@mohammad", "علاقه‌مند به تکنولوژی و برنامه‌نویسی", false),
    DemoUser("امیر", "ا", "@amir", "همیشه دنبال تجربه‌های جدید", true),
    DemoUser("سارا", "س", "@sara", "ساده زندگی کن", false)
)

private val senderColors = mapOf(
    "علی" to Color(0xFF8FC7A9),
    "علی رضایی" to Color(0xFF8FC7A9),
    "محمد" to Color(0xFF75B99A),
    "امیر" to Color(0xFFFFB45C),
    "سارا" to Color(0xFFD58BFF)
)

private fun findDemoUser(name: String): DemoUser? {
    return demoUsers.find {
        it.name == name || (name == "علی" && it.name == "علی رضایی")
    }
}

@Composable
fun VYROChatListPreview() {
    val chats = remember {
        mutableStateListOf(
            DemoChat(1, "علی رضایی", "ع", false, listOf("علی رضایی"), mutableStateListOf(
                DemoMessage("سلام! خوبی؟", "علی رضایی", false, "۱۴:۲۸"),
                DemoMessage("ممنون، تو خوبی؟", "شما", true, "۱۴:۲۹"),
                DemoMessage("چه خبر؟", "علی رضایی", false, "۱۴:۳۰")
            )),
            DemoChat(2, "محمد", "م", false, listOf("محمد"), mutableStateListOf(
                DemoMessage("فایل رو فرستادم", "محمد", false, "دیروز"),
                DemoMessage("دریافت کردم، ممنون", "شما", true, "دیروز")
            )),
            DemoChat(3, "گروه دوستان", "گ", true, listOf("شما", "علی", "محمد", "امیر"), mutableStateListOf(
                DemoMessage("امروز برنامه چیه؟", "امیر", false, "۱۴:۱۰"),
                DemoMessage("هنوز مشخص نیست", "علی", false, "۱۴:۱۲"),
                DemoMessage("بریم بیرون؟", "شما", true, "۱۴:۱۵")
            )),
            DemoChat(4, "سارا", "س", false, listOf("سارا"), mutableStateListOf(
                DemoMessage("ممنون بابت کمکت", "سارا", false, "شنبه")
            ))
        )
    }

    var selectedChat by remember { mutableStateOf<DemoChat?>(null) }
    var selectedProfile by remember { mutableStateOf<String?>(null) }
    var showGroupProfile by remember { mutableStateOf(false) }
    var showNewChat by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("گفتگوها") }

    when {
        selectedProfile != null -> {
            val name = selectedProfile!!
            val user = findDemoUser(name) ?: DemoUser(
                name, name.take(1), "@user", "هنوز بیوگرافی ثبت نشده است.", false
            )
            UserProfileScreen(user) { selectedProfile = null }
        }

        showNewChat -> {
            NewChatScreen(
                users = demoUsers,
                onBack = { showNewChat = false },
                onPrivateChat = { user ->
                    var existing = chats.find { !it.isGroup && it.name == user.name }
                    if (existing == null) {
                        existing = DemoChat(
                            (chats.maxOfOrNull { it.id } ?: 0) + 1,
                            user.name, user.initial, false, listOf(user.name),
                            mutableStateListOf()
                        )
                        chats.add(0, existing)
                    }
                    selectedChat = existing
                    showNewChat = false
                },
                onCreateGroup = { name, members ->
                    val group = DemoChat(
                        (chats.maxOfOrNull { it.id } ?: 0) + 1,
                        name, name.take(1), true,
                        listOf("شما") + members.map { it.name },
                        mutableStateListOf()
                    )
                    chats.add(0, group)
                    selectedChat = group
                    showNewChat = false
                }
            )
        }

        showGroupProfile && selectedChat != null -> {
            GroupProfileScreen(
                selectedChat!!,
                onBack = { showGroupProfile = false },
                onMemberClick = { selectedProfile = it }
            )
        }

        selectedChat != null -> {
            ChatConversationScreen(
                selectedChat!!,
                onBack = { selectedChat = null },
                onHeaderClick = {
                    if (selectedChat!!.isGroup) showGroupProfile = true
                    else selectedProfile = selectedChat!!.name
                },
                onMemberClick = { selectedProfile = it }
            )
        }

        selectedTab == "تنظیمات" -> {
            SettingsScreen(
                onBack = { selectedTab = "گفتگوها" }
            )
        }

        selectedTab == "مخاطبین" -> {
            ContactsScreen(
                users = demoUsers,
                onUserClick = { selectedProfile = it.name },
                onBack = { selectedTab = "گفتگوها" }
            )
        }

        else -> {
            ChatListScreen(
                chats = chats,
                onChatClick = { selectedChat = it },
                onNewChat = { showNewChat = true },
                selectedTab = selectedTab,
                onTabChange = { selectedTab = it }
            )
        }
    }
}

@Composable
private fun ChatListScreen(
    chats: List<DemoChat>,
    onChatClick: (DemoChat) -> Unit,
    onNewChat: () -> Unit,
    selectedTab: String,
    onTabChange: (String) -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(VBackground).padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("＋", color = Color.White, fontSize = 28.sp,
                modifier = Modifier.clickable { onNewChat() })
            Text("VYRO", color = Color.White, fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        }

        Spacer(Modifier.height(28.dp))
        Text("گفتگوها", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("ارتباط ساده، سریع و امن", color = VMuted, fontSize = 13.sp)
        Spacer(Modifier.height(22.dp))

        LazyColumn(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chats, key = { it.id }) { chat ->
                VYROChatRow(chat) { onChatClick(chat) }
            }
        }

        BottomNavigation(selectedTab, onTabChange)
    }
}

@Composable
private fun BottomNavigation(
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().background(VSurface, RoundedCornerShape(22.dp)).padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        listOf("گفتگوها", "مخاطبین", "تنظیمات").forEach { item ->
            Text(
                item,
                color = if (selected == item) Color.White else VMuted,
                fontSize = 12.sp,
                fontWeight = if (selected == item) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.clickable { onSelect(item) }
            )
        }
    }
}

@Composable
private fun VYROChatRow(chat: DemoChat, onClick: () -> Unit) {
    val lastMessage = chat.messages.lastOrNull()
    Row(
        Modifier.fillMaxWidth().background(VSurface, RoundedCornerShape(20.dp))
            .clickable { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(chat.initial, 50)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(chat.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(5.dp))
            Text(
                if (lastMessage == null) "هنوز پیامی وجود ندارد"
                else if (chat.isGroup) "${lastMessage.sender}: ${lastMessage.text}" else lastMessage.text,
                color = VMuted, fontSize = 12.sp, maxLines = 1
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(lastMessage?.time ?: "", color = VMuted, fontSize = 10.sp)
    }
}

@Composable
private fun SettingsScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(VBackground).padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⚙", color = Color.White, fontSize = 25.sp)
            Text("VYRO", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        }

        Spacer(Modifier.height(28.dp))
        Text("تنظیمات", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text("برنامه رو مطابق سلیقه خودت تنظیم کن", color = VMuted, fontSize = 13.sp)
        Spacer(Modifier.height(22.dp))

        Row(
            Modifier.fillMaxWidth().background(VSurface, RoundedCornerShape(20.dp)).padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar("م", 54)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text("حساب کاربری", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("@my_account", color = VMuted, fontSize = 12.sp)
            }
            Text("›", color = VMuted, fontSize = 25.sp)
        }

        Spacer(Modifier.height(22.dp))
        Text("تنظیمات عمومی", color = VMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            item {
                SettingsItem("◐", "ظاهر برنامه", "پوسته و رنگ‌بندی", "نمایش")
                SettingsItem("♧", "اعلان‌ها", "مدیریت اعلان پیام‌ها", "اعلان")
                SettingsItem("◈", "حریم خصوصی", "وضعیت آنلاین و آخرین بازدید", "حریم خصوصی")
                SettingsItem("♫", "صدا و لرزش", "تنظیم صدای پیام‌ها", "صدا")
                SettingsItem("ⓘ", "درباره VYRO", "نسخه و اطلاعات برنامه", "درباره")
            }
        }

        BottomNavigation("تنظیمات") { }
    }
}

@Composable
private fun SettingsItem(
    icon: String,
    title: String,
    subtitle: String,
    tag: String
) {
    Row(
        Modifier.fillMaxWidth().background(VSurface, RoundedCornerShape(18.dp))
            .clickable { }.padding(horizontal = 15.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).background(Color(0xFF252D3C), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, color = VAccent, fontSize = 20.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = VMuted, fontSize = 11.sp)
        }
        Text("›", color = VMuted, fontSize = 24.sp)
    }
}

@Composable
private fun ContactsScreen(
    users: List<DemoUser>,
    onUserClick: (DemoUser) -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(VBackground).padding(20.dp)) {
        BackHeader("مخاطبین", onBack)
        Spacer(Modifier.height(22.dp))
        Text("مخاطبین شما", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(users) { user ->
                Row(
                    Modifier.fillMaxWidth().background(VSurface, RoundedCornerShape(18.dp))
                        .clickable { onUserClick(user) }.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(user.initial, 46)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(user.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(user.username, color = VMuted, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun NewChatScreen(
    users: List<DemoUser>,
    onBack: () -> Unit,
    onPrivateChat: (DemoUser) -> Unit,
    onCreateGroup: (String, List<DemoUser>) -> Unit
) {
    var groupMode by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    val selectedUsers = remember { mutableStateListOf<DemoUser>() }

    Column(Modifier.fillMaxSize().background(VBackground).padding(20.dp)) {
        BackHeader("گفتگوی جدید", onBack)
        Spacer(Modifier.height(25.dp))
        Text("شروع یک ارتباط جدید", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))

        Row(Modifier.fillMaxWidth().background(VSurface, RoundedCornerShape(18.dp)).padding(5.dp)) {
            listOf("خصوصی", "گروه جدید").forEachIndexed { index, title ->
                val selected = groupMode == (index == 1)
                Box(
                    Modifier.weight(1f).background(if (selected) VAccent else Color.Transparent, RoundedCornerShape(14.dp))
                        .clickable { groupMode = index == 1; selectedUsers.clear() }.padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        if (groupMode) {
            Text("نام گروه", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(9.dp))
            BasicTextField(
        cursorBrush = SolidColor(Color.White),
                value = groupName, onValueChange = { groupName = it },
                modifier = Modifier.fillMaxWidth().background(VSurface, RoundedCornerShape(15.dp)).padding(16.dp),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                            textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,color = Color.White, fontSize = 14.sp),
                decorationBox = { inner ->
                    Box {
                        if (groupName.isEmpty()) Text("مثلاً گروه دوستان", color = VMuted, fontSize = 13.sp)
                        inner()
                    }
                }
            )
            Spacer(Modifier.height(22.dp))
            Text("انتخاب اعضا", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        } else {
            Text("انتخاب مخاطب", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(users) { user ->
                val selected = selectedUsers.contains(user)
                Row(
                    Modifier.fillMaxWidth().background(if (selected) Color(0xFF202C43) else VSurface, RoundedCornerShape(17.dp))
                        .clickable {
                            if (groupMode) {
                                if (selected) selectedUsers.remove(user) else selectedUsers.add(user)
                            } else onPrivateChat(user)
                        }.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(user.initial, 45)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(user.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(user.username, color = VMuted, fontSize = 11.sp)
                    }
                    if (groupMode) Text(if (selected) "✓" else "＋", color = if (selected) VAccent else VMuted, fontSize = 21.sp)
                }
            }
        }

        if (groupMode) {
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().background(VAccent, RoundedCornerShape(17.dp))
                    .clickable {
                        if (groupName.isNotBlank() && selectedUsers.isNotEmpty())
                            onCreateGroup(groupName.trim(), selectedUsers.toList())
                    }.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("ساخت گروه (${selectedUsers.size})", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ChatConversationScreen(
    chat: DemoChat,
    onBack: () -> Unit,
    onHeaderClick: () -> Unit,
    onMemberClick: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(VBackground).padding(horizontal = 14.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp)
                .background(VSurface, RoundedCornerShape(22.dp)).padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹", color = Color.White, fontSize = 34.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.width(12.dp))
            Box(Modifier.clickable { onHeaderClick() }) { Avatar(chat.initial, 44) }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f).clickable { onHeaderClick() }) {
                Text(chat.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(if (chat.isGroup) "${chat.members.size} عضو" else "آنلاین",
                    color = if (chat.isGroup) VMuted else Color(0xFF42D68A), fontSize = 11.sp)
            }
            Text("⋮", color = VMuted, fontSize = 26.sp)
        }

        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text("امروز", color = VMuted, fontSize = 11.sp,
                modifier = Modifier.background(VSurface, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 7.dp))
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(chat.messages) { message ->
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = if (message.mine) Alignment.Start else Alignment.End
                ) {
                    if (chat.isGroup && !message.mine) {
                        Text(message.sender, color = senderColors[message.sender] ?: VAccent,
                            fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp).clickable { onMemberClick(message.sender) })
                        Spacer(Modifier.height(3.dp))
                    }
                    Column(
                        Modifier.widthIn(max = 285.dp).background(
                            if (message.mine) VAccent else VMessage,
                            RoundedCornerShape(
                                topStart = 19.dp, topEnd = 19.dp,
                                bottomStart = if (message.mine) 5.dp else 19.dp,
                                bottomEnd = if (message.mine) 19.dp else 5.dp
                            )
                        ).padding(horizontal = 15.dp, vertical = 11.dp)
                    ) {
                        Text(message.text, color = Color.White, fontSize = 14.sp)
                        Spacer(Modifier.height(5.dp))
                        Text(message.time, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp)
                .background(VSurface, RoundedCornerShape(25.dp)).padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("＋", color = VMuted, fontSize = 25.sp)
            Spacer(Modifier.width(10.dp))
            BasicTextField(
        cursorBrush = SolidColor(Color.White),
                value = input, onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                textStyle = androidx.compose.ui.text.TextStyle(
                            textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,color = Color.White, fontSize = 14.sp),
                decorationBox = { inner ->
                    Box {
                        if (input.isEmpty()) Text("پیامت رو بنویس...", color = VMuted, fontSize = 13.sp)
                        inner()
                    }
                }
            )
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier.size(42.dp).background(VAccent, CircleShape).clickable {
                    if (input.isNotBlank()) {
                        chat.messages.add(DemoMessage(input.trim(), "شما", true, "الان"))
                        input = ""
                    }
                },
                contentAlignment = Alignment.Center
            ) {
                Text("➤", color = Color.White, fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun GroupProfileScreen(
    chat: DemoChat,
    onBack: () -> Unit,
    onMemberClick: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().background(VBackground).padding(horizontal = 20.dp)) {
        BackHeader("پروفایل گروه", onBack)
        Spacer(Modifier.height(30.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(chat.initial, 100)
            Spacer(Modifier.height(15.dp))
            Text(chat.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("${chat.members.size} عضو", color = VMuted, fontSize = 13.sp)
            Spacer(Modifier.height(18.dp))
            Text("گروهی برای گفتگو و هماهنگی دوستان", color = VMuted, fontSize = 13.sp)
        }
        Spacer(Modifier.height(35.dp))
        Text("اعضای گروه", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(15.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(chat.members) { member ->
                val user = findDemoUser(member)
                Row(
                    Modifier.fillMaxWidth().background(VSurface, RoundedCornerShape(18.dp))
                        .clickable { if (member != "شما") onMemberClick(member) }.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(user?.initial ?: member.take(1), 46)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(member, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (member == "شما") "حساب شما" else user?.username ?: "@user", color = VMuted, fontSize = 11.sp)
                    }
                    if (user?.online == true) {
                        Box(Modifier.size(9.dp).background(Color(0xFF42D68A), CircleShape))
                    }
                }
            }
        }
    }
}

@Composable
private fun UserProfileScreen(user: DemoUser, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(VBackground).padding(horizontal = 20.dp)) {
        BackHeader("پروفایل", onBack)
        Spacer(Modifier.height(65.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                Avatar(user.initial, 116)
                Box(Modifier.align(Alignment.BottomEnd).size(17.dp)
                    .background(if (user.online) Color(0xFF42D68A) else VMuted, CircleShape))
            }
            Spacer(Modifier.height(20.dp))
            Text(user.name, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text(user.username, color = VMuted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Text(if (user.online) "آنلاین" else "آفلاین",
                color = if (user.online) Color(0xFF42D68A) else VMuted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(45.dp))
        Text("درباره من", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().background(VSurface, RoundedCornerShape(18.dp)).padding(17.dp)) {
            Text(user.bio, color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
private fun BackHeader(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("‹", color = Color.White, fontSize = 34.sp, modifier = Modifier.clickable { onBack() })
        Spacer(Modifier.width(14.dp))
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Avatar(initial: String, size: Int) {
    Box(
        Modifier.size(size.dp).background(Color(0xFF303038), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(initial, color = Color.White, fontSize = (size / 2.5f).sp, fontWeight = FontWeight.Bold)
    }
}


// جهت اولین حرف قوی متن: true = راست‌به‌چپ، false = چپ‌به‌راست، null = نامشخص
internal fun isRtlText(value: String): Boolean? {
    for (ch in value) {
        when (Character.getDirectionality(ch)) {
            Character.DIRECTIONALITY_RIGHT_TO_LEFT,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC -> return true

            Character.DIRECTIONALITY_LEFT_TO_RIGHT -> return false
            else -> {}
        }
    }
    return null
}

// جای قرارگرفتن متن داخل فیلد: متن انگلیسی به لبه‌ی چپ، متن فارسی به لبه‌ی راست می‌چسبد
@androidx.compose.runtime.Composable
internal fun fieldAlign(value: String): androidx.compose.ui.Alignment {
    val layoutRtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
        androidx.compose.ui.unit.LayoutDirection.Rtl
    val textRtl = isRtlText(value) ?: layoutRtl

    return if (textRtl == layoutRtl) {
        androidx.compose.ui.Alignment.CenterStart
    } else {
        androidx.compose.ui.Alignment.CenterEnd
    }
}
