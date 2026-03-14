package com.mushafimad.qatest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mushafimad.ui.player.ReciterPickerDialog
import com.mushafimad.core.domain.models.ReciterInfo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ReciterTestScreen()
                }
            }
        }
    }
}

// قائمة القراء الـ 18 المطلوبة للاختبار
val testReciters = listOf(
    ReciterInfo(1, "عبد الباسط عبد الصمد", "AbdulBaset AbdulSamad", "Mujawwad", "https://server7.mp3quran.net/basit/"),
    ReciterInfo(2, "عبد الباسط عبد الصمد", "AbdulBaset AbdulSamad", "Murattal", "https://server7.mp3quran.net/basit_mtl/"),
    ReciterInfo(3, "مشاري العفاسي", "Mishary Alafasy", "Murattal", "https://server8.mp3quran.net/afs/"),
    ReciterInfo(4, "سعد الغامدي", "Saad Al-Ghamdi", "Murattal", "https://server7.mp3quran.net/s_gmd/"),
    ReciterInfo(5, "محمود خليل الحصري", "Mahmoud Khalil Al-Hussary", "Murattal", "https://server13.mp3quran.net/hussary/"),
    ReciterInfo(6, "ماهر المعيقلي", "Maher Al Muaiqly", "Murattal", "https://server12.mp3quran.net/maher/"),
    ReciterInfo(7, "سعود الشريم", "Saud Al-Shuraim", "Murattal", "https://server7.mp3quran.net/shur/"),
    ReciterInfo(8, "عبد الرحمن السديس", "Abdul Rahman Al-Sudais", "Murattal", "https://server7.mp3quran.net/sds/"),
    ReciterInfo(9, "أحمد العجمي", "Ahmed Al-Ajmy", "Murattal", "https://server10.mp3quran.net/ajm/"),
    ReciterInfo(10, "فارس عباد", "Fares Abbad", "Murattal", "https://server8.mp3quran.net/frs_a/"),
    ReciterInfo(11, "ياسر الدوسري", "Yasser Al-Dosari", "Murattal", "https://server11.mp3quran.net/yasser/"),
    ReciterInfo(12, "ناصر القطامي", "Nasser Al Qatami", "Murattal", "https://server6.mp3quran.net/qtm/"),
    ReciterInfo(13, "محمد صديق المنشاوي", "Mohamed Siddiq Al-Minshawi", "Mujawwad", "https://server10.mp3quran.net/minsh/"),
    ReciterInfo(14, "محمد صديق المنشاوي", "Mohamed Siddiq Al-Minshawi", "Murattal", "https://server10.mp3quran.net/minsh_mtl/"),
    ReciterInfo(15, "إدريس أبكر", "Idrees Abkar", "Murattal", "https://server6.mp3quran.net/abkr/"),
    ReciterInfo(16, "هاني الرفاعي", "Hani Ar-Rifai", "Murattal", "https://server8.mp3quran.net/hani/"),
    ReciterInfo(17, "أبو بكر الشاطري", "Abu Bakr Al Shatri", "Murattal", "https://server11.mp3quran.net/shatri/"),
    ReciterInfo(18, "محمد الجبريل", "Muhammad Jebril", "Murattal", "https://server8.mp3quran.net/jbrl/")
)

@Composable
fun ReciterTestScreen() {
    var showDialog by remember { mutableStateOf(false) }
    var selectedReciter by remember { mutableStateOf<ReciterInfo?>(null) }
    var recitersToPass by remember { mutableStateOf(testReciters) }
    var status by remember { mutableStateOf("Ready") }
    var verificationData by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("QA-5.1 Test App", style = MaterialTheme.typography.headlineMedium)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Status: $status", style = MaterialTheme.typography.titleMedium)
                Text("Selected Reciter: ${selectedReciter?.getDisplayName("ar") ?: "None"}")
                // Added Total Reciters count here
                Text("Total Reciters in List: ${recitersToPass.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
        }

        if (verificationData != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ReciterInfo Verification:", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(verificationData!!)
                }
            }
        }

        Button(onClick = {
            recitersToPass = testReciters
            showDialog = true
            status = "Testing Standard (TC-5.1 - 5.4)"
        }, modifier = Modifier.fillMaxWidth()) { Text("Show ReciterPickerDialog") }

        Button(onClick = {
            selectedReciter = null
            recitersToPass = testReciters
            showDialog = true
            status = "Testing Null Selection (TC-5.5)"
        }, modifier = Modifier.fillMaxWidth()) { Text("Test Null Selection") }

        Button(onClick = {
            recitersToPass = emptyList()
            showDialog = true
            status = "Testing Empty List (TC-5.12)"
        }, modifier = Modifier.fillMaxWidth()) { Text("Test Empty List") }

        Button(onClick = {
            val r = testReciters.first()
            val arName = r.getDisplayName("ar")
            val enName = r.getDisplayName("en")
            val url = r.getAudioUrl(1)
            verificationData = "Arabic: $arName\nEnglish: $enName\nURL Pattern: $url"
            status = "Data Verified on Screen"
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
            Text("Verify ReciterInfo Data (TC-5.9 - 5.11)")
        }
    }

    if (showDialog) {
        ReciterPickerDialog(
            reciters = recitersToPass,
            selectedReciter = selectedReciter,
            onReciterSelected = {
                selectedReciter = it
                showDialog = false
                status = "Callback: onReciterSelected -> ${it.getDisplayName("en")}"
            },
            onDismiss = {
                showDialog = false
                status = "Callback: onDismiss"
            }
        )
    }
}
