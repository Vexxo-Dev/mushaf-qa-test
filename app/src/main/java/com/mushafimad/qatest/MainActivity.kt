package com.mushafimad.qatest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mushafimad.core.MushafInitializer
import com.mushafimad.core.domain.repository.QuranRepository
import com.mushafimad.ui.mushaf.MushafView
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val quranRepository: QuranRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MushafInitializer.Companion.getInstance(this).initializeAsync(
            quranRepository,
            {
                setContent {
                    MaterialTheme {
                        QA21TestScreen()
                    }
                }
            },
            { error -> error.printStackTrace() }
        )
    }
}

// ── Data model for each initialPage test scenario ─────────────────────────────
private data class PageScenario(val tcLabel: String, val description: String, val page: Int?)

private val pageScenarios = listOf(
    PageScenario("TC-2.8", "null — default (last saved / page 1)", null),
    PageScenario("TC-2.5", "page 1 — Al-Fatiha",                  1),
    PageScenario("TC-2.7", "page 300 — mid-range",                 300),
    PageScenario("TC-2.6", "page 604 — last page",                 604),
)

// ── Main test screen ──────────────────────────────────────────────────────────
@Composable
fun QA21TestScreen() {
    // Start on page 1 so TC-2.1/2.2 (all-defaults except initialPage=1) is visible immediately
    var scenario by remember { mutableStateOf(pageScenarios[1]) }
    // Changing viewKey forces MushafView to be fully re-created with the new initialPage
    var viewKey by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Header ───────────────────────────────────────────
        Surface(
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = "QA-2.1 — MushafView Basic Rendering",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${scenario.tcLabel}  •  initialPage = ${scenario.page?.toString() ?: "null"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = scenario.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── MushafView ───────────────────────────────────────
        // TC-2.1 / TC-2.2: All other params are intentionally left at library defaults
        // to verify Arabic text + tashkeel render correctly out of the box.
        // TC-2.3 / TC-2.4: Rotate the device — this composable adapts automatically.
        key(viewKey) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                MushafView(
                    initialPage = scenario.page,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // ── initialPage Controls ──────────────────────────────
        Surface(
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "initialPage — tap to switch test case",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pageScenarios.forEach { s ->
                        FilterChip(
                            selected = scenario == s,
                            onClick = {
                                scenario = s
                                viewKey++   // re-create MushafView so initialPage is applied fresh
                            },
                            label = {
                                Text(
                                    text = "${s.tcLabel}\n${s.page?.toString() ?: "null"}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
                Text(
                    text = "TC-2.3 / TC-2.4 : rotate the device to test portrait & landscape",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
