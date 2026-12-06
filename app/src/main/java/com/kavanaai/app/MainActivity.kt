package com.kavanaai.app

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090911)
private val Panel = Color(0xFF151522)
private val Purple = Color(0xFF9B72FF)
private val Muted = Color(0xFFAAA8BD)

data class Character(val name: String, val role: String, val emoji: String, val intro: String, val color: Color)

private val characters = listOf(
    Character("Aiko", "Anime • Friendly", "🌸", "Hey! I was waiting for you. How was your day?", Color(0xFF573C70)),
    Character("Raven", "Fantasy • Mysterious", "🖤", "The moon is rising. Tell me, are you ready for an adventure?", Color(0xFF34405E)),
    Character("Mika", "Romance • School life", "💜", "You came! I saved a seat just for you.", Color(0xFF68405E)),
    Character("Kai", "Action • Hero", "⚔️", "Our next mission starts now. Are you in?", Color(0xFF45506C)),
    Character("Luna", "Fantasy • Magic", "🌙", "A little magic can change everything. Shall we begin?", Color(0xFF4B477D))
)

data class Message(val text: String, val fromUser: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KavanaApp() }
    }
}

@Composable
fun KavanaApp() {
    var selected by remember { mutableStateOf<Character?>(null) }
    var tab by remember { mutableStateOf("Home") }
    var premium by remember { mutableStateOf(false) }
    var dailyUsed by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            if (selected != null) ChatScreen(selected!!, onBack = { selected = null })
            else HomeScreen(tab, onTab = { tab = it }, onSelect = { selected = it },
                premium = premium, dailyUsed = dailyUsed, onPremium = { premium = true })
        }
    }
}

@Composable
fun HomeScreen(tab: String, onTab: (String) -> Unit, onSelect: (Character) -> Unit,
               premium: Boolean, dailyUsed: Int, onPremium: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("KAVANA", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("YOUR AI STORY UNIVERSE", color = Purple, fontSize = 10.sp, letterSpacing = 2.sp)
            }
            Surface(color = Panel, shape = CircleShape) {
                Text(if (premium) "✦ PRO" else "✦ FREE", Modifier.padding(12.dp), color = Purple, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        when (tab) {
            "Discover" -> {
                Text("Discover characters", Modifier.padding(start = 20.dp, top = 12.dp), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("Find someone new to talk to.", Modifier.padding(start = 20.dp, top = 5.dp), color = Muted)
            }
            "Create" -> CreatePlaceholder()
            "Stories" -> StoriesPlaceholder()
            "Premium" -> PremiumScreen(onPremium)
            else -> {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Text("Your imagination,", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("their world.", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Purple)
                    Spacer(Modifier.height(8.dp))
                    Text("Meet characters. Start a story. Make it yours.", color = Muted, fontSize = 13.sp)
                }
                Surface(Modifier.fillMaxWidth().padding(20.dp), color = Color(0xFF211A35), shape = RoundedCornerShape(20.dp)) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("✨  START A NEW STORY", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Who will you meet today?", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 7.dp))
                        }
                        Text("➜", color = Purple, fontSize = 28.sp)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (premium) "PREMIUM MEMBER" else "FREE DAILY CHAT", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(if (premium) "Premium access enabled" else "$dailyUsed / 20 messages used", color = Muted, fontSize = 12.sp)
                    }
                    if (!premium) TextButton(onClick = onPremium) { Text("GO PRO ✦", color = Purple, fontWeight = FontWeight.Bold) }
                }
                Text("POPULAR CHARACTERS", Modifier.padding(start = 20.dp, bottom = 10.dp), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            }
        }
        if (tab != "Create" && tab != "Stories") {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(characters) { character -> CharacterCard(character) { onSelect(character) } }
            }
        } else Spacer(Modifier.weight(1f))
        NavigationBar(containerColor = Color(0xFF10101A), contentColor = Purple) {
            listOf("Home", "Discover", "Create", "Stories", "Premium").forEach { item ->
                NavigationBarItem(
                    selected = tab == item, onClick = { onTab(item) },
                    icon = { Icon(when(item) { "Discover" -> Icons.Default.Explore; "Create" -> Icons.Default.Add; "Stories" -> Icons.Default.AutoAwesome; "Premium" -> Icons.Default.WorkspacePremium; else -> Icons.Default.ChatBubble }, contentDescription = item) },
                    label = { Text(item, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Color(0xFF29213D), unselectedIconColor = Muted, unselectedTextColor = Muted)
                )
            }
        }
    }
}


@Composable
fun PremiumScreen(onUpgrade: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✦", color = Purple, fontSize = 54.sp)
        Text("KAVANA PRO", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
        Text("Take your stories further.", color = Muted, modifier = Modifier.padding(top = 6.dp))
        Spacer(Modifier.height(22.dp))
        listOf("Higher daily chat limits", "Longer character memory", "Exclusive premium characters", "Priority story features").forEach {
            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("✓", color = Purple, fontSize = 18.sp)
                Text(it, Modifier.padding(start = 12.dp), color = Color.White)
            }
        }
        Spacer(Modifier.height(20.dp))
        Button(onClick = onUpgrade, colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Text("ENABLE TEST PREMIUM", color = Color.White, modifier = Modifier.padding(8.dp), fontWeight = FontWeight.Bold)
        }
        Text("Test mode only — no payment is taken. Real subscriptions require Play Billing and server-side purchase verification.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
fun CharacterCard(c: Character, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth().clickable { onClick() }, color = Panel, shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(62.dp).background(c.color, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Text(c.emoji, fontSize = 30.sp)
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(c.name, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(c.role, color = Purple, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                Text(c.intro, color = Muted, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(top = 7.dp))
            }
            Text("›", color = Purple, fontSize = 28.sp)
        }
    }
}

@Composable
fun ChatScreen(character: Character, onBack: () -> Unit) {
    val messages = remember(character.name) { mutableStateListOf(Message(character.intro, false)) }
    var input by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(Modifier.fillMaxWidth().background(Panel).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White) }
            Text(character.emoji, fontSize = 26.sp)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(character.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("AI CHARACTER • DEMO MODE", color = Purple, fontSize = 9.sp, letterSpacing = 1.sp)
            }
            Text("●", color = Color(0xFF6DE0A3), fontSize = 10.sp)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(messages) { msg ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start) {
                    Surface(color = if (msg.fromUser) Color(0xFF493477) else Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.widthIn(max = 300.dp)) {
                        Text(msg.text, Modifier.padding(13.dp), color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message ${character.name}...", color = Muted) }, shape = RoundedCornerShape(24.dp), singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, unfocusedBorderColor = Color(0xFF343344), focusedTextColor = Color.White, unfocusedTextColor = Color.White))
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = {
                val text = input.trim()
                if (text.isNotEmpty()) {
                    if (messages.count { it.fromUser } < 20) {
                        messages.add(Message(text, true))
                        messages.add(Message("That sounds interesting! Tell me more — I want to hear everything. ✨", false))
                    } else {
                        messages.add(Message("You've reached the 20-message demo limit. Premium and daily reset will be connected with the backend.", false))
                    }
                    input = ""
                }
            }, modifier = Modifier.background(Purple, CircleShape)) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
        Text("Demo only: local replies and per-chat message cap. Server quota is not connected yet.", color = Muted, fontSize = 9.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp))
    }
}

@Composable
fun CreatePlaceholder() {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✧", color = Purple, fontSize = 50.sp)
        Text("Create your own character", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("Give them a name, personality and backstory.", color = Muted, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(18.dp))
        Text("Character creation editor is the next build step.", color = Purple, fontSize = 12.sp)
    }
}
@Composable
fun StoriesPlaceholder() {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("📖", fontSize = 48.sp)
        Text("Interactive Stories", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("Choose a world, make decisions and shape your ending.", color = Muted, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(18.dp))
        Text("Story engine is the next build step.", color = Purple, fontSize = 12.sp)
    }
}
