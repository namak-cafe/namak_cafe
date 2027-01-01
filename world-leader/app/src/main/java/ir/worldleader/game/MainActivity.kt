package ir.worldleader.game

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import org.json.JSONObject
import kotlin.random.Random

private val Ink = Color(0xFF44372F)
private val Cream = Color(0xFFFFF4E2)
private val Paper = Color(0xFFFFFBF3)
private val Orange = Color(0xFFE86E42)
private val Green = Color(0xFF5B9B64)
private val Blue = Color(0xFF397BC7)
private val Muted = Color(0xFF8A8177)

class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        setContent { WorldLeaderRoot() }
    }
}

private data class Player(
    val name: String,
    val age: Int,
    val year: Int = 2027,
    val country: String = "ایران",
    val city: String = "تهران",
    val mode: String = "life",
    val period: String = "معاصر",
    val money: Int = 25000,
    val health: Int = 88,
    val happiness: Int = 68,
    val energy: Int = 85,
    val knowledge: Int = 22,
    val basketball: Int = 8,
    val fame: Int = 3,
    val relationships: Int = 5,
    val job: String = "",
    val education: Int = 10,
    val treasury: Int = 60000,
    val economy: Int = 50,
    val support: Int = 55
) {
    fun encode(): String = JSONObject()
        .put("name", name).put("age", age).put("year", year)
        .put("country", country).put("city", city).put("mode", mode)
        .put("period", period).put("money", money).put("health", health)
        .put("happiness", happiness).put("energy", energy).put("knowledge", knowledge)
        .put("basketball", basketball).put("fame", fame).put("relationships", relationships)
        .put("job", job).put("education", education).put("treasury", treasury)
        .put("economy", economy).put("support", support).toString()

    companion object {
        fun decode(raw: String): Player? = try {
            val j = JSONObject(raw)
            Player(
                name = j.optString("name", "بازیکن"),
                age = j.optInt("age", 17),
                year = j.optInt("year", 2027),
                country = j.optString("country", "ایران"),
                city = j.optString("city", "تهران"),
                mode = j.optString("mode", "life"),
                period = j.optString("period", "معاصر"),
                money = j.optInt("money", 25000),
                health = j.optInt("health", 88),
                happiness = j.optInt("happiness", 68),
                energy = j.optInt("energy", 85),
                knowledge = j.optInt("knowledge", 22),
                basketball = j.optInt("basketball", 8),
                fame = j.optInt("fame", 3),
                relationships = j.optInt("relationships", 5),
                job = j.optString("job", ""),
                education = j.optInt("education", 10),
                treasury = j.optInt("treasury", 60000),
                economy = j.optInt("economy", 50),
                support = j.optInt("support", 55)
            )
        } catch (_: Exception) { null }
    }
}

private data class Building(
    val id: String, val title: String, val icon: ImageVector, val color: Color,
    val x: Float, val y: Float, val minAge: Int = 0, val lockReason: String = ""
)

private data class Action(
    val id: String, val title: String, val detail: String, val icon: ImageVector
)

private data class StoryEvent(
    val title: String, val body: String, val choices: List<String>, val type: String
)

@Composable
private fun WorldLeaderRoot() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("world_leader_save", Context.MODE_PRIVATE) }
    var player by remember { mutableStateOf(prefs.getString("player", null)?.let { Player.decode(it) }) }
    var page by remember { mutableStateOf(if (player == null) "start" else if (player?.mode == "leader") "leader" else "city") }
    var mode by remember { mutableStateOf("life") }
    var period by remember { mutableStateOf("هخامنشیان") }
    var building by remember { mutableStateOf<Building?>(null) }
    var phone by remember { mutableStateOf(false) }
    var profile by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(false) }
    var story by remember { mutableStateOf<StoryEvent?>(null) }
    var message by remember { mutableStateOf("به زندگی خودت خوش آمدی!") }

    LaunchedEffect(player) {
        if (player != null) prefs.edit().putString("player", player!!.encode()).apply()
    }

    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        when (page) {
            "start" -> StartPage(
                hasSave = player != null,
                onMode = { mode = it; page = if (it == "history") "period" else "create" },
                onContinue = { page = if (player?.mode == "leader") "leader" else "city" }
            )
            "period" -> PeriodPage(
                onChoose = { period = it; page = "create" },
                onBack = { page = "start" }
            )
            "create" -> CreatePage(
                mode = mode, period = period,
                onBack = { page = if (mode == "history") "period" else "start" },
                onCreate = { name, age, country, city ->
                    player = Player(
                        name = name.ifBlank { "شهروند" },
                        age = if (mode == "leader") maxOf(25, age) else age,
                        country = country.ifBlank { "ایران" },
                        city = city.ifBlank { "تهران" },
                        mode = mode, period = period,
                        year = if (mode == "history") -550 else 2027
                    )
                    page = if (mode == "leader") "leader" else "city"
                    message = "بازی جدید آغاز شد."
                }
            )
            "leader" -> player?.let { p ->
                LeaderPage(
                    player = p, message = message,
                    onUpdate = { player = it }, onMessage = { message = it },
                    onBack = { page = "start" }, onLife = { page = "city" },
                    onSettings = { settings = true }
                )
            }
            else -> player?.let { p ->
                CityPage(
                    player = p, message = message,
                    onBuilding = { building = it },
                    onPhone = { phone = true }, onProfile = { profile = true },
                    onSettings = { settings = true },
                    onAdvance = {
                        val next = p.copy(
                            age = p.age + 1, year = p.year + 1,
                            money = p.money + if (p.job.isNotBlank()) 6000 else 0,
                            energy = 90,
                            happiness = (p.happiness + 2).coerceAtMost(100),
                            knowledge = (p.knowledge + if (p.age < 19) 2 else 0).coerceAtMost(100)
                        )
                        player = next
                        story = when (Random.nextInt(4)) {
                            0 -> StoryEvent("یک فرصت ورزشی!", "یک مربی محلی متوجه علاقه تو به ورزش شده و پیشنهاد تمرین گروهی داده است.", listOf("قبول می‌کنم", "فعلاً نه"), "sports")
                            1 -> StoryEvent("پیام از یک دوست", "یکی از دوستانت برای انجام یک فعالیت مشترک دعوتت کرده است.", listOf("دعوت را می‌پذیرم", "این بار نمی‌روم"), "social")
                            2 -> StoryEvent("فرصت یادگیری", "یک دوره آموزشی کوتاه با تخفیف برایت پیدا شده است.", listOf("ثبت‌نام می‌کنم", "بعداً بررسی می‌کنم"), "study")
                            else -> StoryEvent("اتفاقی در محله", "گروهی از ساکنان برای بهتر شدن فضای سبز برنامه‌ای برگزار می‌کنند.", listOf("کمک می‌کنم", "شرکت نمی‌کنم"), "community")
                        }
                        message = "سال " + next.year + " آغاز شد؛ وضعیت زندگی به‌روزرسانی شد."
                    },
                    onAction = { id ->
                        val result = perform(player ?: p, id)
                        player = result.first
                        message = result.second
                    },
                    onLeader = { page = "leader" }
                )
            }
        }

        if (building != null && player != null) {
            BuildingDialog(building!!, player!!, onClose = { building = null }, onAction = { id ->
                val result = perform(player!!, id)
                player = result.first
                message = result.second
            })
        }
        if (phone) PhoneDialog(player, onClose = { phone = false }, onAction = { id ->
            if (player != null) {
                val result = perform(player!!, id)
                player = result.first
                message = result.second
            }
            phone = false
        })
        if (profile && player != null) ProfileDialog(player!!, { profile = false })
        if (settings) SettingsDialog(
            onClose = { settings = false },
            onSave = {
                player?.let { prefs.edit().putString("player", it.encode()).apply() }
                message = "بازی ذخیره شد."
                settings = false
            },
            onNew = {
                prefs.edit().remove("player").apply()
                player = null; building = null; phone = false
                profile = false; settings = false; story = null; page = "start"
            }
        )
        if (story != null && player != null) {
            StoryDialog(story!!, onChoose = { index ->
                val p = player!!
                player = when (story!!.type) {
                    "sports" -> if (index == 0) p.copy(basketball = (p.basketball + 4).coerceAtMost(100), fame = (p.fame + 1).coerceAtMost(100)) else p
                    "social" -> if (index == 0) p.copy(relationships = (p.relationships + 5).coerceAtMost(100), happiness = (p.happiness + 3).coerceAtMost(100)) else p
                    "study" -> if (index == 0 && p.money >= 500) p.copy(money = p.money - 500, knowledge = (p.knowledge + 5).coerceAtMost(100)) else p
                    else -> if (index == 0) p.copy(fame = (p.fame + 2).coerceAtMost(100), happiness = (p.happiness + 2).coerceAtMost(100)) else p
                }
                message = if (index == 0) "انتخابت ثبت شد و روی زندگی شخصیت تأثیر گذاشت." else "این فرصت را فعلاً رد کردی."
                story = null
            })
        }
    }
}

private fun perform(p: Player, id: String): Pair<Player, String> = when (id) {
    "rest" -> p.copy(energy = (p.energy + 20).coerceAtMost(100), happiness = (p.happiness + 3).coerceAtMost(100)) to "استراحت کردی؛ انرژی‌ات بیشتر شد."
    "family" -> p.copy(happiness = (p.happiness + 5).coerceAtMost(100), relationships = (p.relationships + 3).coerceAtMost(100)) to "با خانواده وقت گذراندی و رابطه‌ات بهتر شد."
    "gift" -> if (p.money >= 500) p.copy(money = p.money - 500, relationships = (p.relationships + 6).coerceAtMost(100)) to "هدیه خریدی و به یکی از نزدیکانت دادی." else p to "پول کافی برای خرید هدیه نداری."
    "study" -> p.copy(knowledge = (p.knowledge + 4).coerceAtMost(100), education = (p.education + 2).coerceAtMost(100), energy = (p.energy - 8).coerceAtLeast(0)) to "مطالعه کردی؛ دانش و پیشرفت تحصیلی‌ات افزایش یافت."
    "class" -> p.copy(knowledge = (p.knowledge + 2).coerceAtMost(100), education = (p.education + 2).coerceAtMost(100)) to "در کلاس شرکت کردی."
    "basketball" -> p.copy(basketball = (p.basketball + 4).coerceAtMost(100), energy = (p.energy - 14).coerceAtLeast(0), health = (p.health + 1).coerceAtMost(100)) to "تمرین بسکتبال انجام دادی؛ مهارتت افزایش یافت."
    "match" -> if (p.energy >= 20) {
        val win = p.basketball + Random.nextInt(25) >= 55
        if (win) p.copy(fame = (p.fame + 4).coerceAtMost(100), money = p.money + 800, energy = p.energy - 20) to "در مسابقه خوب ظاهر شدی؛ شهرت و درآمدت افزایش یافت."
        else p.copy(energy = p.energy - 20, basketball = (p.basketball + 1).coerceAtMost(100)) to "مسابقه سختی بود؛ تجربه کسب کردی."
    } else p to "انرژی کافی برای مسابقه نداری."
    "checkup" -> if (p.money >= 300) p.copy(money = p.money - 300, health = (p.health + 5).coerceAtMost(100)) to "ویزیت عمومی انجام شد و وضعیت سلامتت بررسی شد." else p to "برای ویزیت پول کافی نداری."
    "snack" -> if (p.money >= 200) p.copy(money = p.money - 200, energy = (p.energy + 8).coerceAtMost(100), happiness = (p.happiness + 2).coerceAtMost(100)) to "خوراکی خریدی؛ انرژی‌ات بیشتر شد." else p to "موجودی کافی نیست."
    "job" -> if (p.age >= 16 && p.job.isBlank()) p.copy(job = "کار پاره‌وقت") to "در یک شغل پاره‌وقت پذیرفته شدی. دستمزد در پایان هر سال پرداخت می‌شود." else if (p.job.isNotBlank()) p to "در حال حاضر شاغل هستی." else p to "برای این شغل باید حداقل ۱۶ سال داشته باشی."
    "volunteer" -> if (p.age >= 18) p.copy(fame = (p.fame + 3).coerceAtMost(100), relationships = (p.relationships + 2).coerceAtMost(100)) to "در فعالیت اجتماعی شرکت کردی و اعتبار به دست آوردی." else p to "این فعالیت از ۱۸ سالگی فعال می‌شود."
    "university" -> if (p.age >= 18) p.copy(knowledge = (p.knowledge + 3).coerceAtMost(100), education = (p.education + 4).coerceAtMost(100)) to "در جلسه آموزشی دانشگاه شرکت کردی." else p to "دانشگاه از ۱۸ سالگی فعال می‌شود."
    "bank" -> p to ("موجودی حساب: " + p.money + " سکه.")
    "social" -> p.copy(fame = (p.fame + 1).coerceAtMost(100), relationships = (p.relationships + 2).coerceAtMost(100)) to "یک پست منتشر کردی و با مخاطبانت تعامل داشتی."
    "news" -> p to "اخبار شهر: امروز یک رویداد محلی و چند فرصت تازه منتشر شده است."
    "contacts" -> p to ("مخاطبین: " + p.relationships + " امتیاز رابطه اجتماعی.")
    "calendar" -> p to ("تقویم زندگی: سال " + p.year + "، سن " + p.age + " سال.")
    "jobs" -> p to "برای دیدن فرصت‌های کاری به ساختمان اشتغال در شهر برو."
    else -> p to "این قابلیت در نسخه بعدی گسترش پیدا می‌کند."
}

@Composable
private fun StartPage(hasSave: Boolean, onMode: (String) -> Unit, onContinue: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF244F45), Color(0xFF162F37)))).padding(22.dp)) {
        Column(Modifier.align(Alignment.Center).fillMaxWidth(.86f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("WORLD LEADER", color = Color.White, fontSize = 35.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("زندگی خودت را بساز؛ جهان را تغییر بده", color = Color(0xFFFFD99A), fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeCard("زندگی شخصی", "از یک شهروند شروع کن", Icons.Default.Home, Modifier.weight(1f)) { onMode("life") }
                ModeCard("رهبری کشور", "مدیریت مستقیم یک کشور", Icons.Default.AccountBalance, Modifier.weight(1f)) { onMode("leader") }
                ModeCard("حالت تاریخی", "سناریوهای تاریخی", Icons.Default.History, Modifier.weight(1f)) { onMode("history") }
            }
            if (hasSave) Button(onClick = onContinue, colors = ButtonDefaults.buttonColors(containerColor = Orange)) { Text("ادامه بازی") }
            Text("نسخه ۰.۱ • تک‌نفره • ذخیره محلی", color = Color(0xFFB7C9C3), fontSize = 11.sp)
        }
    }
}

@Composable
private fun ModeCard(title: String, subtitle: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = Color(0xFFF8EAD2)), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(7.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, null, tint = Color(0xFFB85F3B), modifier = Modifier.size(34.dp))
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PeriodPage(onChoose: (String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFF1C3D37)).padding(22.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("انتخاب دوره تاریخی", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("هخامنشیان", "ساسانیان", "صفویان", "قاجار", "جهان معاصر").forEach {
                Button(onClick = { onChoose(it) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE4A55B))) { Text(it, color = Ink) }
            }
        }
        Text("سناریوهای تاریخی در این نسخه آزمایشی هستند.", color = Color(0xFFB7C9C3), fontSize = 11.sp)
        TextButton(onClick = onBack) { Text("بازگشت", color = Color.White) }
    }
}

@Composable
private fun CreatePage(mode: String, period: String, onBack: () -> Unit, onCreate: (String, Int, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf(if (mode == "leader") 40f else 17f) }
    var country by remember { mutableStateOf("ایران") }
    var city by remember { mutableStateOf("تهران") }
    val title = when (mode) { "leader" -> "انتخاب کشور و شروع رهبری"; "history" -> "ساخت شخصیت تاریخی"; else -> "ساخت شخصیت جدید" }
    Column(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF214D46), Color(0xFF192C38)))).padding(14.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        if (mode == "history") Text("دوره: " + period, color = Color(0xFFFFD99A))
        Card(Modifier.fillMaxWidth(.78f), colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام شخصیت") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("کشور") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("شهر") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("سن شروع: " + age.toInt() + " سال", color = Ink, fontWeight = FontWeight.Bold)
                Slider(value = age, onValueChange = { age = it }, valueRange = if (mode == "leader") 25f..75f else 13f..65f)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("بازگشت") }
                    Button(onClick = { onCreate(name, age.toInt(), country, city) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text("شروع بازی") }
                }
            }
        }
    }
}

private fun buildings() = listOf(
    Building("home","خانه",Icons.Default.Home,Color(0xFFE66F51),.035f,.14f),
    Building("school","مدرسه",Icons.Default.School,Color(0xFFE6B34F),.22f,.02f),
    Building("gym","ورزشگاه",Icons.Default.SportsBasketball,Color(0xFF4A9B78),.43f,.16f,13),
    Building("hospital","بیمارستان",Icons.Default.LocalHospital,Color(0xFF5A98C8),.72f,.03f),
    Building("job","اشتغال",Icons.Default.Work,Color(0xFFD68A42),.08f,.55f,16,"حداقل سن ۱۶ سال"),
    Building("shop","فروشگاه",Icons.Default.Storefront,Color(0xFF9B70B5),.36f,.56f),
    Building("university","دانشگاه",Icons.Default.MenuBook,Color(0xFF4B8C9C),.57f,.52f,18,"حداقل سن ۱۸ سال"),
    Building("government","ساختمان دولت",Icons.Default.AccountBalance,Color(0xFF6D88A8),.81f,.50f,18,"حداقل سن ۱۸ سال و ورود به فعالیت اجتماعی")
)

@Composable
private fun CityPage(
    player: Player, message: String, onBuilding: (Building) -> Unit,
    onPhone: () -> Unit, onProfile: () -> Unit, onSettings: () -> Unit,
    onAdvance: () -> Unit, onAction: (String) -> Unit, onLeader: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Color(0xFFCEBDA8))) {
        Row(Modifier.fillMaxWidth().height(47.dp).background(Color(0xFF806B5B)).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("WORLD LEADER", color = Color(0xFFFFE7A7), fontWeight = FontWeight.Black, fontSize = 15.sp)
                Spacer(Modifier.width(12.dp))
                Text(player.year.toString() + "  •  " + player.age + " سال", color = Color.White, fontSize = 12.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(player.money.toString() + " سکه", color = Color.White, fontWeight = FontWeight.Bold)
                IconButton(onClick = onProfile) { Icon(Icons.Default.Person, null, tint = Color.White) }
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, null, tint = Color.White) }
            }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            Canvas(Modifier.fillMaxSize()) { drawCityGround() }
            buildings().forEach { b ->
                BuildingPin(
                    b,
                    player.age < b.minAge,
                    Modifier.offset(x = maxWidth*b.x, y = maxHeight*b.y)
                        .width((maxWidth * if (b.id == "gym") .21f else .13f).coerceIn(if (b.id == "gym") 130.dp else 78.dp, if (b.id == "gym") 190.dp else 112.dp))
                ) { onBuilding(b) }
            }
            Card(Modifier.align(Alignment.TopCenter).padding(top = 5.dp), colors = CardDefaults.cardColors(containerColor = Color(0xDDFBF0D9)), shape = RoundedCornerShape(12.dp)) {
                Text(message, Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = Ink, fontSize = 10.sp, maxLines = 1)
            }
        }
        Row(Modifier.fillMaxWidth().height(70.dp).background(Color(0xFF78685D)).padding(horizontal = 7.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Meter("سلامت",player.health,Color(0xFF36A765),Modifier.weight(1f))
            Meter("شادی",player.happiness,Color(0xFFFFC84A),Modifier.weight(1f))
            Meter("انرژی",player.energy,Color(0xFF45B7C8),Modifier.weight(1f))
            Meter("دانش",player.knowledge,Color(0xFF7C9FE1),Modifier.weight(1f))
            Button(onClick = onAdvance, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange)) { Text("یک سال بعد", color = Color.White, fontSize = 11.sp) }
            IconButton(onClick = onPhone, modifier = Modifier.size(49.dp).background(Color(0xFF2C76BC), RoundedCornerShape(13.dp))) { Icon(Icons.Default.PhoneAndroid, null, tint = Color.White, modifier = Modifier.size(27.dp)) }
            TextButton(onClick = onLeader) { Text("جهان", color = Color.White, fontSize = 11.sp) }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCityGround() {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFD8E8B8),Color(0xFFB5D39A))))
    val blocks = listOf(
        floatArrayOf(0f,.04f,.25f,.28f), floatArrayOf(.31f,.04f,.56f,.28f),
        floatArrayOf(.62f,.04f,.96f,.28f), floatArrayOf(.02f,.68f,.27f,.96f),
        floatArrayOf(.35f,.68f,.60f,.97f), floatArrayOf(.68f,.67f,.97f,.96f)
    )
    blocks.forEachIndexed { i,b ->
        val path = Path().apply {
            moveTo(w*b[0],h*b[1]); lineTo(w*b[2],h*(b[1]+.08f))
            lineTo(w*b[2],h*b[3]); lineTo(w*b[0],h*(b[3]-.08f)); close()
        }
        drawPath(path, if (i%2==0) Color(0xFFE4D7B9) else Color(0xFFD5E4B9))
    }
    val road = Color(0xFF777B79)
    drawLine(road,Offset(-w*.05f,h*.50f),Offset(w*1.05f,h*.32f),strokeWidth=h*.17f,cap=StrokeCap.Round)
    drawLine(road,Offset(w*.05f,h*.02f),Offset(w*.94f,h*1.04f),strokeWidth=h*.15f,cap=StrokeCap.Round)
    drawLine(road,Offset(w*.05f,h*.91f),Offset(w*.98f,h*.12f),strokeWidth=h*.12f,cap=StrokeCap.Round)
    // Sidewalk borders and lane markings
    drawLine(Color(0xFFB7B2A2),Offset(-w*.05f,h*.405f),Offset(w*1.05f,h*.225f),strokeWidth=h*.012f)
    drawLine(Color(0xFFB7B2A2),Offset(-w*.05f,h*.595f),Offset(w*1.05f,h*.415f),strokeWidth=h*.012f)
    for (i in 0..13) {
        val t=i/13f
        val x=w*(.03f+t*.94f); val y=h*(.495f-t*.18f)
        drawLine(Color(0xFFFFE9B8),Offset(x,y),Offset(x+w*.018f,y-h*.003f),strokeWidth=h*.008f)
    }
    // Two pedestrian crossings.
    for (i in 0..5) {
        val x=w*(.43f+i*.018f)
        drawLine(Color(0xFFF6F0DF),Offset(x,h*.425f),Offset(x+w*.010f,h*.505f),strokeWidth=h*.018f)
        val x2=w*(.73f+i*.018f)
        drawLine(Color(0xFFF6F0DF),Offset(x2,h*.355f),Offset(x2+w*.010f,h*.435f),strokeWidth=h*.018f)
    }
    // Landscaped park with pond, paved paths and trees.
    drawOval(Color(0xFF79B66E),topLeft=Offset(w*.64f,h*.34f),size=Size(w*.18f,h*.22f))
    drawOval(Color(0xFF65B9D2),topLeft=Offset(w*.70f,h*.40f),size=Size(w*.08f,h*.08f))
    drawLine(Color(0xFFE9D9B8),Offset(w*.66f,h*.47f),Offset(w*.80f,h*.39f),strokeWidth=h*.012f)
    drawLine(Color(0xFFE9D9B8),Offset(w*.67f,h*.54f),Offset(w*.78f,h*.48f),strokeWidth=h*.010f)
    for (i in 0..13) {
        val x=w*(.03f+i*.073f); val y=h*(.12f+(i%3)*.30f)
        drawCircle(Color(0xFF4E8A4A),h*.018f,Offset(x,y))
        drawCircle(Color(0xFF93B96F),h*.012f,Offset(x-h*.006f,y-h*.006f))
    }
    // Small parked cars along the curb.
    val carColors=listOf(Color(0xFFDA6252),Color(0xFF3D79A8),Color(0xFFF0D27B),Color(0xFFECE9DE))
    for (i in 0..3) {
        val x=w*(.20f+i*.065f)
        val y=h*(.35f-i*.012f)
        drawRoundRect(carColors[i],Offset(x,y),Size(w*.035f,h*.022f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(h*.008f))
        drawRoundRect(Color(0xFF9FD2DE),Offset(x+w*.008f,y+h*.003f),Size(w*.018f,h*.009f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(h*.004f))
    }
    // Small landscaped plaza.
    drawRoundRect(Color(0xFFD9C8A6),Offset(w*.31f,h*.72f),Size(w*.17f,h*.12f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(h*.025f))
    drawCircle(Color(0xFF65B9D2),h*.035f,Offset(w*.395f,h*.78f))
    drawCircle(Color(0xFFEDE1BF),h*.045f,Offset(w*.395f,h*.78f),style=Stroke(width=h*.009f))
}

@Composable
private fun BuildingPin(b: Building, locked: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clickable { onClick() }, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(if (b.id == "gym") 92.dp else 82.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val base = if (locked) Color(0xFF858987) else b.color
                val w = size.width
                val h = size.height
                fun shade(k: Float) = Color(
                    (base.red * k).coerceIn(0f, 1f),
                    (base.green * k).coerceIn(0f, 1f),
                    (base.blue * k).coerceIn(0f, 1f),
                    base.alpha
                )
                // Every landmark has its own silhouette and architectural details.
                when (b.id) {
                    "gym" -> {
                        // A recognizable open football stadium: oval bowl, stands, pitch, goals and floodlights.
                        drawOval(Color(0x553B433E), Offset(w*.04f,h*.30f), Size(w*.92f,h*.62f))
                        drawOval(if (locked) Color(0xFF777B78) else Color(0xFFBAC6C0), Offset(w*.05f,h*.12f), Size(w*.90f,h*.72f))
                        drawOval(shade(.72f), Offset(w*.12f,h*.20f), Size(w*.76f,h*.57f))
                        drawOval(if (locked) Color(0xFF858985) else Color(0xFF258D58), Offset(w*.25f,h*.31f), Size(w*.50f,h*.34f))
                        drawRect(Color(0xFFE9E6D4), Offset(w*.27f,h*.32f), Size(w*.46f,h*.32f), style=Stroke(width=h*.012f))
                        drawLine(Color(0xFFE9E6D4), Offset(w*.50f,h*.32f), Offset(w*.50f,h*.64f), strokeWidth=h*.012f)
                        drawCircle(Color(0xFFE9E6D4), h*.055f, Offset(w*.50f,h*.48f), style=Stroke(width=h*.009f))
                        drawRect(Color(0xFFE9E6D4), Offset(w*.27f,h*.42f), Size(w*.07f,h*.12f), style=Stroke(width=h*.009f))
                        drawRect(Color(0xFFE9E6D4), Offset(w*.66f,h*.42f), Size(w*.07f,h*.12f), style=Stroke(width=h*.009f))
                        for (i in 0..7) {
                            val yy=h*(.22f+i*.055f)
                            drawArc(shade(if(locked) .95f else .82f), 200f, 140f, false, Offset(w*.13f,yy), Size(w*.74f,h*.28f), style=Stroke(width=h*.012f))
                        }
                        for (i in 0..2) {
                            val x=w*(.20f+i*.30f)
                            drawLine(Color(0xFF555D61),Offset(x,h*.06f),Offset(x,h*.18f),strokeWidth=w*.012f)
                            drawRect(Color(0xFFFFF4C2),Offset(x-w*.035f,h*.045f),Size(w*.07f,h*.035f))
                        }
                        drawRect(Color(0xFF3A4445),Offset(w*.43f,h*.75f),Size(w*.14f,h*.09f))
                    }
                    "school" -> {
                        // School campus with central entrance, classrooms, playground and flag.
                        drawRoundRect(Color(0x553B433E),Offset(w*.08f,h*.35f),Size(w*.84f,h*.56f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(w*.04f,h*.04f))
                        drawRect(shade(.74f),Offset(w*.12f,h*.34f),Size(w*.76f,h*.48f))
                        drawRect(base,Offset(w*.18f,h*.22f),Size(w*.64f,h*.48f))
                        drawPath(Path().apply { moveTo(w*.14f,h*.23f); lineTo(w*.50f,h*.04f); lineTo(w*.86f,h*.23f); close() },shade(.82f))
                        for(r in 0..2) for(col in 0..4) drawRect(Color(0xFFBFE5EB),Offset(w*(.23f+col*.12f),h*(.32f+r*.09f)),Size(w*.065f,h*.055f))
                        drawRect(Color(0xFF6D4938),Offset(w*.45f,h*.53f),Size(w*.11f,h*.17f))
                        drawRect(Color(0xFF79B96E),Offset(w*.06f,h*.76f),Size(w*.88f,h*.13f))
                        drawRect(Color(0xFFD85D4D),Offset(w*.68f,h*.78f),Size(w*.22f,h*.09f))
                        drawLine(Color.White,Offset(w*.79f,h*.78f),Offset(w*.79f,h*.87f),strokeWidth=h*.008f)
                        drawLine(Ink,Offset(w*.50f,h*.02f),Offset(w*.50f,h*.14f),strokeWidth=w*.012f)
                        drawRect(Color(0xFFE85B4D),Offset(w*.50f,h*.03f),Size(w*.12f,h*.07f))
                    }
                    "hospital" -> {
                        // Multi-storey medical tower with emergency entrance and red cross.
                        drawRect(Color(0x553B433E),Offset(w*.08f,h*.29f),Size(w*.84f,h*.65f))
                        drawRect(shade(.74f),Offset(w*.13f,h*.15f),Size(w*.73f,h*.77f))
                        drawRect(base,Offset(w*.18f,h*.09f),Size(w*.64f,h*.76f))
                        drawRect(Color(0xFFBFE7F2),Offset(w*.25f,h*.25f),Size(w*.50f,h*.50f))
                        for(r in 0..4) for(col in 0..3) drawRect(Color(0xFF6BA7BD),Offset(w*(.28f+col*.115f),h*(.28f+r*.085f)),Size(w*.065f,h*.05f))
                        drawRect(shade(.82f),Offset(w*.12f,h*.77f),Size(w*.76f,h*.15f))
                        drawRect(Color(0xFFFCF7EC),Offset(w*.40f,h*.70f),Size(w*.20f,h*.22f))
                        drawRect(Color(0xFFD83C45),Offset(w*.43f,h*.12f),Size(w*.14f,h*.045f))
                        drawRect(Color(0xFFD83C45),Offset(w*.475f,h*.065f),Size(w*.05f,h*.15f))
                        drawRect(Color(0xFFB5DDE9),Offset(w*.68f,h*.82f),Size(w*.22f,h*.05f))
                    }
                    "university" -> {
                        // Campus with an academic clock tower and two wings.
                        drawRect(shade(.68f),Offset(w*.04f,h*.57f),Size(w*.92f,h*.35f))
                        drawRect(shade(.83f),Offset(w*.08f,h*.42f),Size(w*.30f,h*.42f))
                        drawRect(base,Offset(w*.62f,h*.42f),Size(w*.30f,h*.42f))
                        drawRect(base,Offset(w*.34f,h*.28f),Size(w*.32f,h*.56f))
                        drawPath(Path().apply { moveTo(w*.30f,h*.29f); lineTo(w*.50f,h*.08f); lineTo(w*.70f,h*.29f); close() },shade(.82f))
                        drawRect(Color(0xFFE5D2A7),Offset(w*.43f,h*.43f),Size(w*.14f,h*.41f))
                        drawCircle(Color(0xFFFFE4A2),w*.045f,Offset(w*.50f,h*.19f))
                        for(r in 0..2) for(col in 0..4) {
                            drawRect(Color(0xFFBDE0E9),Offset(w*(.12f+col*.16f),h*(.49f+r*.09f)),Size(w*.07f,h*.055f))
                        }
                        drawRect(Color(0xFF78A95D),Offset(w*.02f,h*.86f),Size(w*.96f,h*.07f))
                    }
                    "government" -> {
                        // Formal civic building with pediment, columns, stairs and flag.
                        drawRect(Color(0x553B433E),Offset(w*.07f,h*.48f),Size(w*.86f,h*.45f))
                        drawRect(shade(.85f),Offset(w*.10f,h*.42f),Size(w*.80f,h*.42f))
                        drawPath(Path().apply { moveTo(w*.08f,h*.43f); lineTo(w*.50f,h*.12f); lineTo(w*.92f,h*.43f); close() },base)
                        drawRect(shade(.75f),Offset(w*.08f,h*.42f),Size(w*.84f,h*.07f))
                        for(i in 0..5) {
                            val x=w*(.18f+i*.128f)
                            drawRoundRect(Color(0xFFF0E4C9),Offset(x,h*.49f),Size(w*.055f,h*.32f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(w*.02f))
                        }
                        drawRect(shade(.68f),Offset(w*.12f,h*.81f),Size(w*.76f,h*.06f))
                        drawRect(shade(.82f),Offset(w*.18f,h*.87f),Size(w*.64f,h*.06f))
                        drawLine(Ink,Offset(w*.82f,h*.04f),Offset(w*.82f,h*.34f),strokeWidth=w*.012f)
                        drawRect(Color(0xFF4E9B65),Offset(w*.82f,h*.05f),Size(w*.12f,h*.09f))
                    }
                    "shop" -> {
                        // Low retail building with a wide glass facade and striped awning.
                        drawRect(Color(0x553B433E),Offset(w*.05f,h*.46f),Size(w*.90f,h*.45f))
                        drawRect(shade(.72f),Offset(w*.10f,h*.34f),Size(w*.80f,h*.53f))
                        drawRect(base,Offset(w*.10f,h*.24f),Size(w*.80f,h*.60f))
                        drawRect(Color(0xFF9DD8E4),Offset(w*.16f,h*.48f),Size(w*.68f,h*.30f))
                        for(i in 0..5) drawLine(Color(0xFF648A91),Offset(w*(.17f+i*.13f),h*.49f),Offset(w*(.17f+i*.13f),h*.77f),strokeWidth=w*.009f)
                        for(i in 0..6) drawRect(if(i%2==0) Color(0xFFE75E52) else Color(0xFFF6D58D),Offset(w*(.12f+i*.11f),h*.37f),Size(w*.11f,h*.08f))
                        drawRect(Color(0xFF665347),Offset(w*.42f,h*.64f),Size(w*.16f,h*.20f))
                    }
                    "job" -> {
                        // Modern office tower with glass curtain wall and a separate lobby.
                        drawRect(Color(0x553B433E),Offset(w*.12f,h*.35f),Size(w*.78f,h*.59f))
                        drawRect(shade(.68f),Offset(w*.22f,h*.08f),Size(w*.62f,h*.83f))
                        drawRect(base,Offset(w*.16f,h*.05f),Size(w*.62f,h*.80f))
                        drawRect(Color(0xFF9BC9D7),Offset(w*.23f,h*.14f),Size(w*.48f,h*.62f))
                        for(r in 0..5) for(col in 0..3) drawRect(Color(0xFF507C91),Offset(w*(.25f+col*.105f),h*(.17f+r*.095f)),Size(w*.055f,h*.055f))
                        drawRect(shade(.75f),Offset(w*.33f,h*.78f),Size(w*.28f,h*.12f))
                    }
                    "home" -> {
                        // Detached home with pitched terracotta roof, chimney, front door and garden.
                        drawRect(Color(0x553B433E),Offset(w*.08f,h*.53f),Size(w*.84f,h*.38f))
                        drawRect(shade(.78f),Offset(w*.18f,h*.38f),Size(w*.64f,h*.46f))
                        drawPath(Path().apply { moveTo(w*.10f,h*.40f); lineTo(w*.50f,h*.08f); lineTo(w*.90f,h*.40f); lineTo(w*.80f,h*.46f); lineTo(w*.50f,h*.22f); lineTo(w*.20f,h*.46f); close() },Color(0xFFB84F3F))
                        drawRect(base,Offset(w*.20f,h*.38f),Size(w*.60f,h*.40f))
                        drawRect(Color(0xFF9DD5E5),Offset(w*.27f,h*.48f),Size(w*.15f,h*.13f))
                        drawRect(Color(0xFF9DD5E5),Offset(w*.58f,h*.48f),Size(w*.15f,h*.13f))
                        drawRect(Color(0xFF694C3B),Offset(w*.43f,h*.60f),Size(w*.15f,h*.18f))
                        drawRect(Color(0xFF9A5141),Offset(w*.69f,h*.10f),Size(w*.07f,h*.20f))
                        drawRect(Color(0xFF78AD64),Offset(w*.06f,h*.82f),Size(w*.88f,h*.08f))
                    }
                }
                if (locked) {
                    drawRect(Color(0x66000000),size=size)
                }
            }
            if (locked) Icon(Icons.Default.Lock,null,tint=Color.White,modifier=Modifier.align(Alignment.TopEnd).size(17.dp).background(Color.Gray,RoundedCornerShape(50)).padding(2.dp))
        }
        Text(b.title,color=Ink,fontSize=10.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,maxLines=1,modifier=Modifier.fillMaxWidth().background(Color(0xDDFBF0D9),RoundedCornerShape(7.dp)).padding(horizontal=3.dp,vertical=2.dp))
    }
}

@Composable
private fun Meter(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal=3.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
        Text(label + " " + value + "٪",color=Color.White,fontSize=9.sp,fontWeight=FontWeight.Bold)
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF514A43))) {
            Box(Modifier.fillMaxWidth(value.coerceIn(0,100)/100f).fillMaxHeight().background(color,RoundedCornerShape(8.dp)))
        }
    }
}

private fun actionsFor(id: String): List<Action> = when(id) {
    "home" -> listOf(Action("rest","استراحت","افزایش انرژی و شادی",Icons.Default.Bedtime),Action("family","وقت با خانواده","بهبود رابطه خانوادگی",Icons.Default.Groups),Action("gift","خرید هدیه","هزینه ۵۰۰ سکه",Icons.Default.CardGiftcard))
    "school" -> listOf(Action("study","مطالعه","افزایش دانش و تحصیلات",Icons.Default.MenuBook),Action("class","شرکت در کلاس","پیشرفت تحصیلی",Icons.Default.School))
    "gym" -> listOf(Action("basketball","تمرین بسکتبال","افزایش مهارت و مصرف انرژی",Icons.Default.SportsBasketball),Action("match","مسابقه بسکتبال","نتیجه بر اساس مهارت",Icons.Default.EmojiEvents))
    "hospital" -> listOf(Action("checkup","ویزیت پزشک عمومی","هزینه ۳۰۰ سکه",Icons.Default.LocalHospital))
    "job" -> listOf(Action("job","درخواست کار پاره‌وقت","از سن ۱۶ سالگی",Icons.Default.Work))
    "shop" -> listOf(Action("snack","خرید خوراکی","هزینه ۲۰۰ سکه",Icons.Default.Restaurant))
    "university" -> listOf(Action("university","جلسه آموزشی","افزایش دانش",Icons.Default.MenuBook))
    "government" -> listOf(Action("volunteer","فعالیت اجتماعی","افزایش اعتبار اجتماعی",Icons.Default.Groups))
    else -> emptyList()
}

@Composable
private fun BuildingDialog(b: Building, p: Player, onClose: () -> Unit, onAction: (String) -> Unit) {
    val locked=p.age < b.minAge
    Dialog(onDismissRequest=onClose,properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Card(Modifier.fillMaxWidth(.92f).fillMaxHeight(.88f),shape=RoundedCornerShape(25.dp),colors=CardDefaults.cardColors(containerColor=Cream)) {
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Text(b.title,color=Ink,fontSize=24.sp,fontWeight=FontWeight.Black)
                    IconButton(onClick=onClose) { Icon(Icons.Default.Close,null,tint=Orange) }
                }
                if (locked) {
                    Spacer(Modifier.height(18.dp))
                    Icon(Icons.Default.Lock,null,tint=Muted,modifier=Modifier.size(44.dp).align(Alignment.CenterHorizontally))
                    Text("این مکان هنوز قفل است",color=Ink,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
                    Text(b.lockReason.ifBlank{"با افزایش سن یا پیشرفت در بازی فعال می‌شود."},color=Muted,textAlign=TextAlign.Center,modifier=Modifier.align(Alignment.CenterHorizontally).padding(12.dp))
                } else {
                    Text("فعالیت‌های قابل انجام",color=Muted,fontSize=12.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                        items(actionsFor(b.id)) { a -> ActionCard(a) { onAction(a.id) } }
                    }
                }
                Button(onClick=onClose,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Orange)) { Text("بازگشت") }
            }
        }
    }
}

@Composable
private fun ActionCard(a: Action, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().height(112.dp).clickable { onClick() },shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFE5EEF0))) {
        Column(Modifier.fillMaxSize().padding(8.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            Icon(a.icon,null,tint=Blue,modifier=Modifier.size(29.dp))
            Text(a.title,color=Ink,fontWeight=FontWeight.Bold,fontSize=13.sp,textAlign=TextAlign.Center)
            Text(a.detail,color=Muted,fontSize=10.sp,textAlign=TextAlign.Center,maxLines=2)
        }
    }
}

@Composable
private fun PhoneDialog(p: Player?, onClose: () -> Unit, onAction: (String) -> Unit) {
    Dialog(onDismissRequest=onClose,properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Card(Modifier.fillMaxWidth(.90f).fillMaxHeight(.88f),shape=RoundedCornerShape(28.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF2374C8))) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Text("گوشی شخصیت  •  " + (p?.year ?: 2027),color=Color.White,fontWeight=FontWeight.Bold)
                    IconButton(onClick=onClose) { Icon(Icons.Default.Close,null,tint=Color.White) }
                }
                LazyVerticalGrid(columns=GridCells.Fixed(3),modifier=Modifier.weight(1f),contentPadding=PaddingValues(8.dp),verticalArrangement=Arrangement.spacedBy(10.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    val apps=listOf(
                        Triple("شبکه اجتماعی",Icons.Default.PhotoCamera,"social"),
                        Triple("بانک",Icons.Default.AccountBalance,"bank"),
                        Triple("اخبار",Icons.Default.Newspaper,"news"),
                        Triple("استخدام",Icons.Default.Work,"jobs"),
                        Triple("مخاطبین",Icons.Default.Groups,"contacts"),
                        Triple("تقویم",Icons.Default.CalendarMonth,"calendar")
                    )
                    items(apps) { app ->
                        Card(Modifier.fillMaxWidth().height(105.dp).clickable { onAction(app.third) },colors=CardDefaults.cardColors(containerColor=Color(0xFFE6F4FF)),shape=RoundedCornerShape(17.dp)) {
                            Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                                Icon(app.second,null,tint=Blue,modifier=Modifier.size(34.dp))
                                Text(app.first,color=Ink,fontWeight=FontWeight.Bold,fontSize=13.sp)
                            }
                        }
                    }
                }
                Text("برنامه‌های گوشی در نسخه‌های بعدی گسترش پیدا می‌کنند.",color=Color.White,fontSize=11.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun ProfileDialog(p: Player,onClose:()->Unit) {
    Dialog(onDismissRequest=onClose) {
        Card(Modifier.fillMaxWidth(.78f),colors=CardDefaults.cardColors(containerColor=Cream),shape=RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Text("پروفایل شخصیت",fontSize=22.sp,fontWeight=FontWeight.Black,color=Ink)
                Text(p.name+" • "+p.age+" سال",color=Orange,fontWeight=FontWeight.Bold)
                Text("کشور: "+p.country+"  |  شهر: "+p.city,color=Ink)
                Text("شغل: "+p.job.ifBlank{"فعلاً بدون شغل"},color=Ink)
                Text("بسکتبال: "+p.basketball+"  |  دانش: "+p.knowledge,color=Ink)
                Text("شهرت: "+p.fame+"  |  روابط: "+p.relationships,color=Ink)
                Button(onClick=onClose,modifier=Modifier.fillMaxWidth()) { Text("بستن") }
            }
        }
    }
}

@Composable
private fun StoryDialog(e: StoryEvent,onChoose:(Int)->Unit) {
    Dialog(onDismissRequest={}) {
        Card(Modifier.fillMaxWidth(.82f),colors=CardDefaults.cardColors(containerColor=Paper),shape=RoundedCornerShape(23.dp)) {
            Column(Modifier.padding(19.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.AutoAwesome,null,tint=Orange,modifier=Modifier.size(38.dp))
                Text(e.title,color=Ink,fontSize=22.sp,fontWeight=FontWeight.Black)
                Text(e.body,color=Muted,textAlign=TextAlign.Center)
                e.choices.forEachIndexed { i,c ->
                    Button(onClick={onChoose(i)},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=if(i==0) Green else Blue)) { Text(c) }
                }
            }
        }
    }
}

@Composable
private fun SettingsDialog(onClose:()->Unit,onSave:()->Unit,onNew:()->Unit) {
    Dialog(onDismissRequest=onClose) {
        Card(Modifier.fillMaxWidth(.75f),colors=CardDefaults.cardColors(containerColor=Cream),shape=RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Text("تنظیمات بازی",color=Ink,fontSize=22.sp,fontWeight=FontWeight.Bold)
                Button(onClick=onSave,modifier=Modifier.fillMaxWidth()) { Text("ذخیره بازی") }
                OutlinedButton(onClick=onNew,modifier=Modifier.fillMaxWidth()) { Text("شروع بازی جدید") }
                TextButton(onClick=onClose,modifier=Modifier.fillMaxWidth()) { Text("بستن") }
            }
        }
    }
}

@Composable
private fun LeaderPage(
    player:Player,message:String,onUpdate:(Player)->Unit,onMessage:(String)->Unit,
    onBack:()->Unit,onLife:()->Unit,onSettings:()->Unit
) {
    var country by remember { mutableStateOf(player.country) }
    Column(Modifier.fillMaxSize().background(Color(0xFFE4E0D4))) {
        Row(Modifier.fillMaxWidth().height(50.dp).background(Color(0xFF253E4A)).padding(horizontal=14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            Text("WORLD LEADER • حالت رهبری",color=Color.White,fontWeight=FontWeight.Black,fontSize=16.sp)
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text(player.year.toString()+"  |  خزانه: "+player.treasury,color=Color.White,fontSize=12.sp)
                IconButton(onClick=onSettings) { Icon(Icons.Default.Settings,null,tint=Color.White) }
            }
        }
        Row(Modifier.weight(1f).fillMaxWidth().padding(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Card(Modifier.weight(1.1f).fillMaxHeight(),colors=CardDefaults.cardColors(containerColor=Color(0xFFDAE8D4)),shape=RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxSize().padding(13.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("نقشه نمایشی جهان",color=Ink,fontSize=19.sp,fontWeight=FontWeight.Bold)
                    Canvas(Modifier.fillMaxWidth().weight(1f)) {
                        drawRect(Color(0xFFB4D8E3))
                        val shapes=listOf(
                            floatArrayOf(.08f,.20f,.30f,.14f,.37f,.35f,.27f,.56f,.12f,.48f),
                            floatArrayOf(.39f,.20f,.55f,.12f,.68f,.25f,.63f,.43f,.51f,.56f,.42f,.42f),
                            floatArrayOf(.60f,.51f,.76f,.48f,.89f,.60f,.83f,.78f,.70f,.72f)
                        )
                        shapes.forEach { a ->
                            val path=Path().apply { moveTo(size.width*a[0],size.height*a[1]); var i=2; while(i<a.size){lineTo(size.width*a[i],size.height*a[i+1]);i+=2};close() }
                            drawPath(path,Color(0xFF72A66D))
                        }
                    }
                    Text("نقشه این نسخه نمایشی است؛ مرزهای دقیق کشورها در مرحله نقشه جهانی اضافه می‌شوند.",color=Muted,fontSize=10.sp)
                }
            }
            Card(Modifier.weight(1f).fillMaxHeight(),colors=CardDefaults.cardColors(containerColor=Paper),shape=RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxSize().padding(13.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Text("مدیریت کشور",color=Ink,fontSize=21.sp,fontWeight=FontWeight.Black)
                    Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                        listOf("ایران","آلمان","فرانسه","ژاپن").forEach { c ->
                            FilterChip(selected=country==c,onClick={country=c},label={Text(c,fontSize=10.sp)})
                        }
                    }
                    Text("کشور انتخاب‌شده: "+country,color=Orange,fontWeight=FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                        Metric("اقتصاد",player.economy)
                        Metric("حمایت عمومی",player.support)
                        Metric("بودجه",player.treasury/1000)
                    }
                    Button(onClick={
                        if(player.treasury>=1000){onUpdate(player.copy(treasury=player.treasury-1000,economy=(player.economy+2).coerceAtMost(100),support=(player.support+1).coerceAtMost(100)));onMessage("بودجه‌ای برای زیرساخت اختصاص دادی.")}
                        else onMessage("خزانه برای این تصمیم کافی نیست.")
                    },modifier=Modifier.fillMaxWidth()) { Text("سرمایه‌گذاری زیرساخت") }
                    Button(onClick={
                        if(player.treasury>=800){onUpdate(player.copy(treasury=player.treasury-800,support=(player.support+3).coerceAtMost(100)));onMessage("بودجه آموزش عمومی افزایش یافت.")}
                        else onMessage("بودجه کافی نیست.")
                    },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Green)) { Text("سرمایه‌گذاری آموزش") }
                    Button(onClick={onUpdate(player.copy(support=(player.support+1).coerceAtMost(100)));onMessage("گفت‌وگوی دیپلماتیک آغاز شد.")},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Orange)) { Text("گفت‌وگوی دیپلماتیک") }
                    Text(message,color=Muted,fontSize=10.sp,maxLines=2)
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Color(0xFF253E4A)).padding(7.dp),horizontalArrangement=Arrangement.SpaceBetween) {
            TextButton(onClick=onBack) { Text("منوی اصلی",color=Color.White) }
            TextButton(onClick=onLife) { Text("رفتن به زندگی شخصی",color=Color.White) }
        }
    }
}

@Composable
private fun Metric(title:String,value:Int) {
    Column(horizontalAlignment=Alignment.CenterHorizontally) {
        Text(title,color=Muted,fontSize=10.sp)
        Text(value.toString(),color=Ink,fontWeight=FontWeight.Black,fontSize=18.sp)
    }
}
