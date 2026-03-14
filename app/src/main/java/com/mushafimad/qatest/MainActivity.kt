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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mushafimad.core.domain.models.MushafType
import com.mushafimad.core.domain.models.LastReadPosition
import com.mushafimad.core.domain.repository.ReadingHistoryRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val readingHistoryRepository: ReadingHistoryRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    var isReady by remember { mutableStateOf(false) }

                    // التأكد من تهيئة قاعدة البيانات قبل عرض واجهة الاختبار
                    LaunchedEffect(Unit) {
                        delay(800) // وقت كافٍ لنسخ ملف Realm من Assets في MushafApp
                        isReady = true
                    }

                    if (isReady) {
                        LastReadPositionTestScreen(readingHistoryRepository)
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Initializing Core Services...")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LastReadPositionTestScreen(repository: ReadingHistoryRepository) {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Ready to test QA-7.3") }
    var hafs1441Data by remember { mutableStateOf<LastReadPosition?>(null) }
    var hafs1405Data by remember { mutableStateOf<LastReadPosition?>(null) }
    var flowUpdateCount by remember { mutableIntStateOf(0) }

    // TC-7.15: Monitor Flow
    LaunchedEffect(Unit) {
        try {
            repository.getLastReadPositionFlow(MushafType.HAFS_1441).collect {
                if (it != null) {
                    flowUpdateCount++
                }
            }
        } catch (e: Exception) {
            status = "Flow Error: ${e.message}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("QA-7.3: Last Read Position API", style = MaterialTheme.typography.headlineSmall)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Status: $status", color = MaterialTheme.colorScheme.primary)
                Text("Flow Emitted Updates: $flowUpdateCount")
            }
        }

        // TC-7.13: updateLastReadPosition
        Button(onClick = {
            scope.launch {
                try {
                    // (MushafType, chapter, verse, page, scroll)
                    repository.updateLastReadPosition(MushafType.HAFS_1441, 2, 255, 42, 0.5f)
                    status = "TC-7.13: Saved HAFS_1441 (Ch:2, Vs:255, Pg:42)"
                } catch (e: Exception) {
                    status = "Error TC-7.13: ${e.message}"
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Update HAFS_1441 (TC-7.13)")
        }

        // TC-7.14: getLastReadPosition
        Button(onClick = {
            scope.launch {
                try {
                    val pos = repository.getLastReadPosition(MushafType.HAFS_1441)
                    hafs1441Data = pos
                    status = if (pos != null) "TC-7.14: Retrieved Successfully" else "TC-7.14: No data found"
                } catch (e: Exception) {
                    status = "Error TC-7.14: ${e.message}"
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Get HAFS_1441 (TC-7.14)")
        }

        // TC-7.16: isRecent()
        Button(onClick = {
            scope.launch {
                try {
                    val pos = repository.getLastReadPosition(MushafType.HAFS_1441)
                    if (pos != null) {
                        status = "TC-7.16: isRecent() -> ${pos.isRecent()}"
                    } else {
                        status = "TC-7.16: Save data first"
                    }
                } catch (e: Exception) {
                    status = "Error TC-7.16: ${e.message}"
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Check isRecent() (TC-7.16)")
        }

        // TC-7.17: Store HAFS_1405 independently
        Button(onClick = {
            scope.launch {
                try {
                    repository.updateLastReadPosition(MushafType.HAFS_1405, 1, 1, 1, 0.0f)
                    status = "TC-7.17: HAFS_1405 stored independently"
                } catch (e: Exception) {
                    status = "Error TC-7.17: ${e.message}"
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Update HAFS_1405 (TC-7.17)")
        }

        // TC-7.18: Get HAFS_1405
        Button(onClick = {
            scope.launch {
                try {
                    val pos = repository.getLastReadPosition(MushafType.HAFS_1405)
                    hafs1405Data = pos
                    status = if (pos != null) "TC-7.18: HAFS_1405 Retrieved" else "TC-7.18: No data"
                } catch (e: Exception) {
                    status = "Error TC-7.18: ${e.message}"
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Get HAFS_1405 (TC-7.18)")
        }

        // Verification Display Areas
        if (hafs1441Data != null) {
            InfoCard(
                title = "HAFS_1441 Details (TC-7.14)",
                content = "Chapter: ${hafs1441Data!!.chapterNumber}\nPage: ${hafs1441Data!!.pageNumber}\nVerse: ${hafs1441Data!!.verseNumber}\nScroll: ${hafs1441Data!!.scrollPosition}"
            )
        }

        if (hafs1405Data != null) {
            InfoCard(
                title = "HAFS_1405 Details (TC-7.18)",
                content = "Chapter: ${hafs1405Data!!.chapterNumber}\nPage: ${hafs1405Data!!.pageNumber}\nVerse: ${hafs1405Data!!.verseNumber}"
            )
        }
    }
}

@Composable
fun InfoCard(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}