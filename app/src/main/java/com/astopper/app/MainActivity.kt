package com.astopper.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(this)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) { App(store) }
            }
        }
    }
}

@Composable
fun App(store: Store) {
    var screen by remember { mutableStateOf(if (store.isLoggedIn) "home" else "login") }
    var subject by remember { mutableStateOf("") }
    var points by remember { mutableIntStateOf(store.points) }
    var lastScore by remember { mutableIntStateOf(0) }
    var lastTotal by remember { mutableIntStateOf(0) }

    BackHandler(enabled = screen != "home" && screen != "login") { screen = "home" }

    when (screen) {
        "login" -> LoginScreen(store) { points = store.points; screen = "home" }
        "home" -> HomeScreen(
            store, points,
            onSubject = { subject = it; screen = "quiz" },
            onRewards = { screen = "rewards" },
            onLogout = { store.logout(); points = 0; screen = "login" }
        )
        "quiz" -> QuizScreen(subject) { score, total ->
            val earned = score * Store.POINTS_PER_CORRECT
            store.points += earned
            store.quizzesPlayed += 1
            points = store.points
            lastScore = score; lastTotal = total
            screen = "result"
        }
        "result" -> ResultScreen(lastScore, lastTotal, points) { screen = "home" }
        "rewards" -> RewardsScreen(store, points, { points = store.points }) { screen = "home" }
    }
}

// ------------------------------------------------------------------ Login

@Composable
fun LoginScreen(store: Store, onDone: () -> Unit) {
    var phone by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var place by remember { mutableStateOf("") }
    var ref by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("AS Topper", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Class 10 ki taiyari, rewards ke saath", Modifier.padding(bottom = 24.dp))

        OutlinedTextField(
            phone, { if (it.length <= 10 && it.all(Char::isDigit)) phone = it },
            label = { Text("Mobile number") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(name, { name = it }, label = { Text("Naam") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(place, { place = it }, label = { Text("Jagah (shehar / gaon)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(ref, { ref = it }, label = { Text("Referral code (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                when {
                    !Regex("[6-9]\\d{9}").matches(phone) -> error = "Sahi 10 digit mobile number daalein"
                    name.isBlank() -> error = "Naam daalein"
                    place.isBlank() -> error = "Jagah daalein"
                    else -> {
                        store.register(phone, name.trim(), place.trim())
                        if (ref.isNotBlank()) {
                            val e = store.applyReferral(ref)
                            if (e != null) { error = e; return@Button }
                        }
                        onDone()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Login / Start") }

        Text(
            "Naye user ko ${Store.WELCOME_BONUS} welcome points, aur referral code par ${Store.REFERRAL_BONUS} extra points!",
            Modifier.padding(top = 12.dp), fontSize = 13.sp
        )
    }
}

// ------------------------------------------------------------------ Home

@Composable
fun HomeScreen(store: Store, points: Int, onSubject: (String) -> Unit, onRewards: () -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Namaste, ${store.name}!", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(store.place)
        Spacer(Modifier.height(16.dp))

        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Aapke points", fontSize = 13.sp)
                    Text("$points", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Text(badgeFor(points), fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Subject chuniye (Class 10)", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Bank.subjects.forEach { s ->
            Button(onClick = { onSubject(s) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).height(52.dp)) { Text(s) }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onRewards, modifier = Modifier.fillMaxWidth()) { Text("Rewards & Refer") }
        TextButton(onClick = onLogout, modifier = Modifier.align(Alignment.End)) { Text("Logout") }
    }
}

fun badgeFor(p: Int) = when {
    p >= 500 -> "🏆 Topper"
    p >= 200 -> "🎓 Scholar"
    p >= 50 -> "📘 Learner"
    else -> "🌱 Beginner"
}

// ------------------------------------------------------------------ Quiz

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(subject: String, onFinish: (score: Int, total: Int) -> Unit) {
    val questions = remember(subject) { Bank.forSubject(subject).shuffled() }
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    val q = questions[index]

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("$subject  •  Question ${index + 1}/${questions.size}", fontSize = 14.sp)
        LinearProgressIndicator(progress = { (index + 1f) / questions.size }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
        Spacer(Modifier.height(8.dp))
        Text(q.q, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(16.dp))

        q.options.forEachIndexed { i, opt ->
            val sel = selected
            val container = when {
                sel == null -> MaterialTheme.colorScheme.surfaceVariant
                i == q.answer -> androidx.compose.ui.graphics.Color(0xFFB9F6CA)
                i == sel -> androidx.compose.ui.graphics.Color(0xFFFFCDD2)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            Card(
                onClick = { if (selected == null) { selected = i; if (i == q.answer) score++ } },
                colors = CardDefaults.cardColors(containerColor = container),
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
            ) { Text(opt, Modifier.padding(16.dp), fontSize = 17.sp) }
        }

        selected?.let { sel ->
            Spacer(Modifier.height(12.dp))
            Text(
                if (sel == q.answer) "Sahi jawab! +${Store.POINTS_PER_CORRECT} points" else "Galat. Sahi jawab: ${q.options[q.answer]}",
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    if (index + 1 < questions.size) { index++; selected = null } else onFinish(score, questions.size)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(if (index + 1 < questions.size) "Next" else "Finish") }
        }
    }
}

@Composable
fun ResultScreen(score: Int, total: Int, points: Int, onHome: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Quiz poora hua!", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Text("Score: $score / $total", fontSize = 32.sp)
        Text("+${score * Store.POINTS_PER_CORRECT} points mile", Modifier.padding(top = 8.dp))
        Text("Total points: $points  ${badgeFor(points)}", Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(24.dp))
        Button(onClick = onHome, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Home") }
    }
}

// ------------------------------------------------------------------ Rewards & Referral

@Composable
fun RewardsScreen(store: Store, points: Int, onChanged: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var code by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Rewards", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Points: $points   ${badgeFor(points)}", Modifier.padding(vertical = 8.dp), fontSize = 18.sp)
        Text("Quizzes khele: ${store.quizzesPlayed}")

        Spacer(Modifier.height(16.dp))
        Text("Kaise points kamayein", fontWeight = FontWeight.SemiBold)
        Text("• Har sahi jawab: +${Store.POINTS_PER_CORRECT}\n• Welcome bonus: ${Store.WELCOME_BONUS}\n• Friend ka referral code use karo: +${Store.REFERRAL_BONUS}")
        Spacer(Modifier.height(8.dp))
        Text("Badges: 50 Learner • 200 Scholar • 500 Topper")

        Spacer(Modifier.height(24.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Aapka referral code", fontSize = 13.sp)
                Text(store.referralCode, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { shareCode(ctx, store.referralCode) }) { Text("Dosto ko share karo") }
            }
        }

        Spacer(Modifier.height(20.dp))
        if (!store.referralUsed) {
            OutlinedTextField(code, { code = it }, label = { Text("Dost ka referral code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val e = store.applyReferral(code)
                    msg = e ?: "Badhai ho! +${Store.REFERRAL_BONUS} points mile"
                    onChanged()
                },
                modifier = Modifier.padding(top = 8.dp)
            ) { Text("Apply") }
        } else Text("Referral reward mil chuka hai ✅")
        msg?.let { Text(it, Modifier.padding(top = 8.dp)) }

        Spacer(Modifier.height(20.dp))
        TextButton(onClick = onBack) { Text("← Home") }
    }
}

fun shareCode(ctx: Context, code: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "AS Topper app par Class 10 quiz khelo aur rewards jeeto! Mera referral code use karo: $code")
    }
    ctx.startActivity(Intent.createChooser(send, "Share karo"))
}
