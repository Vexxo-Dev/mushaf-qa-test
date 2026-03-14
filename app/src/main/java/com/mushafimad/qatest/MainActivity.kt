package com.mushafimad.qatest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mushafimad.core.MushafInitializer
import com.mushafimad.core.domain.models.Verse
import com.mushafimad.core.domain.repository.QuranRepository
import com.mushafimad.ui.mushaf.MushafView
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val quranRepository: QuranRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        MushafInitializer.Companion.getInstance(this).initializeAsync(
            quranRepository,
            {
                setContent {
                    MaterialTheme {
                        QA24TestScreen()
                    }
                }
            },
            { error -> error.printStackTrace() }
        )
    }
}

@Composable
fun QA24TestScreen() {
    var lastSelectedVerse by remember { mutableStateOf<Verse?>(null) }
    var lastPage by remember { mutableStateOf<Int?>(null) }
    
    var enableCallbacks by remember { mutableStateOf(true) }
    var currentHighlight by remember { mutableStateOf<Verse?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // ── Header ───────────────────────────────────────────
        Surface(
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = "QA-2.4 — Callbacks & Persistence",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Page: ${lastPage ?: "--"} | Verse: ${lastSelectedVerse?.toString() ?: "--"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── MushafView ───────────────────────────────────────
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            MushafView(
                initialPage = null, // so it restores from previous save
                highlightedVerse = currentHighlight,
                onVerseSelected = if (enableCallbacks) { { verse -> lastSelectedVerse = verse } } else null,
                onPageChanged = if (enableCallbacks) { { page -> lastPage = page } } else null,
                modifier = Modifier.fillMaxSize()
            )
        }

        // ── Controls ─────────────────────────────────────────
        Surface(
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Callbacks toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Callbacks", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(70.dp))
                    FilterChip(
                        selected = enableCallbacks,
                        onClick = { enableCallbacks = !enableCallbacks },
                        label = { Text(if (enableCallbacks) "ON" else "OFF") }
                    )
                }
                
                // Highlight controls
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Highlight", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(70.dp))
                    Button(
                        onClick = { currentHighlight = lastSelectedVerse },
                        enabled = lastSelectedVerse != null && currentHighlight != lastSelectedVerse
                    ) {
                        Text("Set Last")
                    }
                    Button(
                        onClick = { currentHighlight = null },
                        enabled = currentHighlight != null
                    ) {
                        Text("Clear")
                    }
                }
            }
        }
    }
}
