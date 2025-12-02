package com.kstudio.krteagacampus   // ← pon aquí EXACTAMENTE tu package (lo ves arriba en el archivo)

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Usamos directamente MaterialTheme para no depender de tu theme custom
            MaterialTheme(
                colorScheme = darkColorScheme()
            ) {
                KrteagaCampusApp()
            }
        }
    }
}

/* -----------------------------
   APP ROOT
   ----------------------------- */

@Composable
fun KrteagaCampusApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var userKNumber by remember { mutableStateOf<String?>(null) }

    // Fondo astral suave
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF141831),
                        Color(0xFF050511),
                        Color.Black
                    ),
                    radius = 1200f
                )
            )
    ) {
        if (!isLoggedIn) {
            LoginScreen(
                onLogin = { kNumber ->
                    userKNumber = kNumber
                    isLoggedIn = true
                }
            )
        } else {
            CampusScreen(userKNumber = userKNumber ?: "K-000")
        }
    }
}

/* -----------------------------
   LOGIN · NÚMERO K + EMAIL
   ----------------------------- */

@Composable
fun LoginScreen(
    onLogin: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var kNumber by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(0xFF080A20).copy(alpha = 0.96f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "LA TEORÍA DE LA CAJA",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFBFC4FF),
                letterSpacing = 0.2.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "CAMPUS KRTEAGA",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF5F5FF),
                letterSpacing = 0.26.sp
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Para entrar necesitas tu correo y tu Número K.\n" +
                        "La Caja no acepta turistas, solo viajeros.",
                fontSize = 12.sp,
                color = Color(0xFFD0D3FF),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                singleLine = true,
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFB9B2FF),
                    unfocusedBorderColor = Color(0xFF6E6AAF),
                    focusedLabelColor = Color(0xFFB9B2FF)
                )
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = kNumber,
                onValueChange = { kNumber = it },
                singleLine = true,
                label = { Text("Número K") },
                placeholder = { Text("Ej: K-26") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFB9FFF3),
                    unfocusedBorderColor = Color(0xFF6E6AAF),
                    focusedLabelColor = Color(0xFFB9FFF3)
                )
            )

            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = error ?: "",
                    fontSize = 11.sp,
                    color = Color(0xFFFFB3B3)
                )
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = {
                    if (email.isBlank() || kNumber.isBlank()) {
                        error = "La Caja te mira raro: falta correo o Número K."
                    } else {
                        error = null
                        onLogin(kNumber.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB9FFF3),
                    contentColor = Color(0xFF050515)
                )
            ) {
                Text(
                    text = "Entrar en el Campus",
                    fontSize = 13.sp,
                    letterSpacing = 0.12.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Si aún no tienes Número K, habla con @krteaga.",
                fontSize = 11.sp,
                color = Color(0xFFAEB2FF),
                textAlign = TextAlign.Center
            )
        }
    }
}

/* -----------------------------
   CAMPUS + TOP BAR
   ----------------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusScreen(userKNumber: String) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Campus KRTEAGA · $userKNumber",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        DualClockRow()
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF080A20).copy(alpha = 0.96f),
                    titleContentColor = Color(0xFFF5F5FF)
                )
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        CampusHomeBody(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        )
    }
}

/* -----------------------------
   DOBLE RELOJ MADRID / TOKYO
   ----------------------------- */

@Composable
fun DualClockRow() {
    val madridZone = remember { ZoneId.of("Europe/Madrid") }
    val tokyoZone = remember { ZoneId.of("Asia/Tokyo") }

    var now by remember { mutableStateOf(ZonedDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            delay(1_000L)
        }
    }

    val formatterTime = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }
    val formatterDate = remember { DateTimeFormatter.ofPattern("EEE, dd MMM") }

    val madrid = now.withZoneSameInstant(madridZone)
    val tokyo = now.withZoneSameInstant(tokyoZone)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Madrid · ${formatterTime.format(madrid)}",
                fontSize = 11.sp,
                color = Color(0xFFB9FFF3)
            )
            Text(
                text = formatterDate.format(madrid),
                fontSize = 10.sp,
                color = Color(0xFFCED0FF)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "Tokio · ${formatterTime.format(tokyo)}",
                fontSize = 11.sp,
                color = Color(0xFFBCA6FF)
            )
            Text(
                text = formatterDate.format(tokyo),
                fontSize = 10.sp,
                color = Color(0xFFCED0FF)
            )
        }
    }
}

/* -----------------------------
   CUERPO PRINCIPAL DEL CAMPUS
   ----------------------------- */

@Composable
fun CampusHomeBody(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(16.dp)
            .background(
                color = Color(0xFF070922).copy(alpha = 0.96f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(18.dp)
    ) {
        Text(
            text = "Bienvenido al Campus de la Caja.",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFF4F4FF)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Aquí empiezan las prácticas de descodificación humana. " +
                    "Cada módulo es una llave, cada llave un pequeño giro de percepción.",
            fontSize = 13.sp,
            color = Color(0xFFD5D8FF)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Hoy:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFB9FFF3)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "• Explora el módulo de Decodificación.\n" +
                    "• Escribe al menos una reflexión en tu diario interno.\n" +
                    "• Observa qué parte de ti se resiste y por qué.",
            fontSize = 12.sp,
            color = Color(0xFFDFE1FF),
            lineHeight = 18.sp
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "En la siguiente fase meteremos:\n" +
                    "actividades interactivas, cuestionarios, notas compartidas,\n" +
                    "y toda la locura organizada de la Caja.",
            fontSize = 11.sp,
            color = Color(0xFFAEB2FF)
        )
    }
}
