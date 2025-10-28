package com.example.fidelinclicker

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

// ===== DataStore =====
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

// ---------- DataStore setup ----------
private const val DATASTORE_NAME = "fidelin_prefs"
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = DATASTORE_NAME)

private object PrefsKeys {
    val PUNTOS = intPreferencesKey("puntos")
    val ULTIMA_FRASE = stringPreferencesKey("ultima_frase")
    val FRASES_VISTAS = stringSetPreferencesKey("frases_vistas")
    val LOGROS = stringSetPreferencesKey("logros_desbloqueados")
}

// ---------- Modelo de logros ----------
data class Stats(
    val totalClicks: Int,
    val uniqueSeen: Int
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val condition: (Stats) -> Boolean
)

val defaultAchievements = listOf(
    Achievement(
        id = "unique_10",
        title = "Te aburres eh",
        description = "Has visto 10 frases diferentes",
        condition = { it.uniqueSeen >= 10 }
    ),
    Achievement(
        id = "unique_50",
        title = "Me gustan los gachitas",
        description = "Has visto 50 frases diferentes",
        condition = { it.uniqueSeen >= 50 }
    ),
    Achievement(
        id = "unique_151",
        title = "Pokédex completita",
        description = "Has visto 151 frases diferentes",
        condition = { it.uniqueSeen >= 151 }
    ),
    Achievement(
        id = "clicks_500",
        title = "Conubista",
        description = "Has hecho 500 toques",
        condition = { it.totalClicks >= 500 }
    ),
    Achievement(
        id = "clicks_1000",
        title = "¿LA DE TRABAJAR TE LA SABES?",
        description = "Has hecho 1000 toques",
        condition = { it.totalClicks >= 1000 }
    )
)

// ---------- Activity + TTS ----------
class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        setContent {
            MaterialTheme {
                FidelinClicker(
                    onSpeak = { phrase ->
                        tts?.speak(
                            phrase,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "phrase-${System.currentTimeMillis()}"
                        )
                    }
                )
            }
        }
    }

    override fun onInit(status: Int) {
        tts?.language = Locale("es", "ES")
        tts?.setPitch(1.0f)
        tts?.setSpeechRate(1.0f)
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

// ---------- UI principal ----------
@Composable
fun FidelinClicker(
    onSpeak: (String) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    // Lista de frases
    val frases = remember {

        listOf(
            "🐹 Fidelín no tiene bugs, solo comportamiento emergente.",
            "🐹 Refactorizado por Fidelín mientras dormía sobre el teclado.",
            "🐹 Si funciona en mi jaula, funciona en producción.",
            "🐹 Fidelín no usa Docker, usa un rollo de papel de cocina como contenedor.",
            "🐹 Commit hecho a las 3 a.m. mientras roía un cable HDMI.",
            "🐹 Hecho con amor, cafeína y 47 semillas de girasol.",
            "🐹 Optimizado por Fidelín con una patada al router.",
            "🐹 Si ves este mensaje, es porque Fidelín ha tocado algo que no debía.",
            "🐹 100% libre de errores (porque Fidelín se los comió).",
            "🐹 Fidelín no hace test unitarios, confía en el destino.",
            "🐹 Built by Fidelín, supervised by un humano confuso.",
            "🐹 Fidelín usó rm -rf /, y por eso ahora vivimos en el caos.",
            "🐹 Performance boosted con rueda de ejercicio.",
            "🐹 El código huele a cacahuete, señal de que Fidelín pasó por aquí.",
            "🐹 Fidelín no depura, medita frente al monitor.",
            "🐹 Compilado en la jaula con el poder del amor y la estática.",
            "🐹 Cuando el build falla, Fidelín mira a cámara como en The Office.",
            "🐹 Cuidado: el commit contiene trazas de hámster.",
            "🐹 Fidelín ha firmado este commit con sus dientecillos.",
            "🐹 El README fue redactado por Fidelín tras una noche de queso y caos.",
            "🐹 QA pasó por aquí (QA = ‘Qué Animal’).",
            "🐹 No uses este código en producción... salvo que seas Fidelín.",
            "🐹 Fidelín usa Arch btw.",
            "🐹 El pipeline se rompió porque Fidelín lo consideró arte contemporáneo.",
            "🐹 El hamsterismo es una filosofía, no un framework.",
            "🐹 Si este commit falla, culpa a Bombardilo Cocodrilo.",
            "🐹 Fidelín encontró una forma más eficiente de hacer bucles: dar vueltas literal.",
            "🐹 PR aprobado por Fidelín con una semilla de aprobación.",
            "🐹 Powered by Fidelín — y un poco de locura."
        )
    }

    // ---- Estados en memoria (persistidos con DataStore) ----
    var puntos by rememberSaveable { mutableIntStateOf(0) }
    var ultimaFrase by rememberSaveable { mutableStateOf("Tócame para empezar") }

    // Listas mutables (sin Saver custom; persistimos con DataStore)
    val frasesVistas = remember { mutableStateListOf<String>() }
    val unlocked = remember { mutableStateListOf<String>() }

    var logroReciente by rememberSaveable { mutableStateOf<Achievement?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()

    // ---------- Cargar desde DataStore ----------
    LaunchedEffect(Unit) {
        val prefs = context.dataStore.data.first()
        puntos = prefs[PrefsKeys.PUNTOS] ?: 0
        ultimaFrase = prefs[PrefsKeys.ULTIMA_FRASE] ?: "Tócame para empezar"
        val vistas = prefs[PrefsKeys.FRASES_VISTAS] ?: emptySet()
        frasesVistas.clear(); frasesVistas.addAll(vistas)
        val logros = prefs[PrefsKeys.LOGROS] ?: emptySet()
        unlocked.clear(); unlocked.addAll(logros)
    }

    // ---------- Guardar helper ----------
    fun guardarEstado() {
        scope.launch {
            context.dataStore.edit { p ->
                p[PrefsKeys.PUNTOS] = puntos
                p[PrefsKeys.ULTIMA_FRASE] = ultimaFrase
                p[PrefsKeys.FRASES_VISTAS] = frasesVistas.toSet()
                p[PrefsKeys.LOGROS] = unlocked.toSet()
            }
        }
    }

    // ---------- UI ----------
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Surface(Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
            ) {

                Text(
                    text = "Puntos: $puntos",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors()
                ) {
                    Text(
                        text = "«$ultimaFrase»",
                        modifier = Modifier.padding(16.dp),
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.fidelin),
                    contentDescription = "Fidelin personaje",
                    modifier = Modifier
                        .size(220.dp)
                        .graphicsLayer(
                            scaleX = scale.value,
                            scaleY = scale.value
                        )
                        .clickable {
                            puntos++

                            val frase = frases.random()
                            val yaVista = frasesVistas.contains(frase)
                            val fraseParaMostrar = if (yaVista) "$frase ★" else frase
                            ultimaFrase = fraseParaMostrar

                            if (!yaVista) frasesVistas.add(frase)

                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSpeak(frase)

                            val stats = Stats(puntos, frasesVistas.size)
                            defaultAchievements.forEach { a ->
                                if (!unlocked.contains(a.id) && a.condition(stats)) {
                                    unlocked.add(a.id)
                                    logroReciente = a
                                    snackbarScope.launch {
                                        snackbarHostState.showSnackbar("🔓 Logro: ${a.title}")
                                    }
                                }
                            }

                            guardarEstado()

                            scope.launch {
                                scale.animateTo(
                                    0.9f,
                                    animationSpec = tween(70, easing = LinearOutSlowInEasing)
                                )
                                scale.animateTo(
                                    1f,
                                    animationSpec = tween(120, easing = LinearOutSlowInEasing)
                                )
                            }
                        }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilledTonalButton(onClick = { ultimaFrase = "..." ; guardarEstado() }) {
                        Text("Silenciar frase")
                    }
                    OutlinedButton(onClick = {
                        puntos = 0
                        ultimaFrase = "Reseteado. ¡A empezar!"
                        frasesVistas.clear()
                        unlocked.clear()
                        guardarEstado()
                    }) {
                        Text("Reiniciar")
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "Logros",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                defaultAchievements.forEach { a ->
                    val isDone = unlocked.contains(a.id)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(a.title)
                            Text(a.description, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(if (isDone) "✅" else "⬜")
                    }
                }
            }

            if (logroReciente != null) {
                AlertDialog(
                    onDismissRequest = { logroReciente = null },
                    title = { Text("¡Logro desbloqueado!") },
                    text  = { Text("“${logroReciente!!.title}”\n${logroReciente!!.description}") },
                    confirmButton = {
                        TextButton(onClick = { logroReciente = null }) {
                            Text("OK")
                        }
                    }
                )
            }
        }
    }
}
