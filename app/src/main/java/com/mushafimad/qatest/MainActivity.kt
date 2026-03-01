package com.mushafimad.qatest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mushafimad.core.domain.models.MushafType
import com.mushafimad.ui.mushaf.MushafView
import com.mushafimad.ui.theme.ColorSchemeType
import com.mushafimad.ui.theme.ReadingTheme

import com.mushafimad.core.MushafInitializer
import org.koin.android.ext.android.inject
import com.mushafimad.core.domain.repository.QuranRepository

class MainActivity : ComponentActivity() {
    
    // حقن الـ QuranRepository باستخدام Koin عشان نبعته للـ Initializer
    private val quranRepository: QuranRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // دي الخطوة السحرية اللي بتشغل قاعدة البيانات
        MushafInitializer.Companion.getInstance(this).initializeAsync(
            quranRepository,
            {
                // لما يخلص تهيئة، اعرض الواجهة
                setContent {
                    MaterialTheme {
                        QATestScreen()
                    }
                }
            },
            { error ->
                // في حالة الخطأ، ممكن تعرض رسالة للمستخدم بس احنا هنا بنطبع الخطأ مؤقتاً
                error.printStackTrace()
            }
        )
    }
}

@Composable
fun QATestScreen() {
    // State للتحكم في الإعدادات
    var mushafType by remember { mutableStateOf(MushafType.HAFS_1441) }
    var readingTheme by remember { mutableStateOf(ReadingTheme.COMFORTABLE) }
    var colorScheme by remember { mutableStateOf(ColorSchemeType.DEFAULT) }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Header ──────────────────────────────────────────
        Surface(
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = "QA-2.3 — MushafView Theme & Type",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Type: ${mushafType.name}  |  Theme: ${readingTheme.name}  |  Color: ${colorScheme.name}",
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
                mushafType = mushafType,
                readingTheme = readingTheme,
                colorScheme = colorScheme,
                initialPage = 1,
                showNavigationControls = true,
                showPageInfo = true,
                modifier = Modifier.fillMaxSize()
            )
        }

        // ── Controls ─────────────────────────────────────────
        Surface(
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // MushafType
                ControlRow(label = "MushafType") {
                    MushafType.entries.forEach { type ->
                        ToggleButton(
                            label = type.name.replace("HAFS_", ""),
                            selected = mushafType == type,
                            onClick = { mushafType = type }
                        )
                    }
                }

                // ReadingTheme
                ControlRow(label = "Theme") {
                    ReadingTheme.entries.forEach { theme ->
                        ToggleButton(
                            label = theme.name.take(4),
                            selected = readingTheme == theme,
                            onClick = { readingTheme = theme }
                        )
                    }
                }

                // ColorScheme
                ControlRow(label = "Color") {
                    ColorSchemeType.entries.forEach { scheme ->
                        ToggleButton(
                            label = scheme.name.take(4),
                            selected = colorScheme == scheme,
                            onClick = { colorScheme = scheme }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ControlRow(label: String, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.width(60.dp)
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = content
        )
    }
}

@Composable
fun ToggleButton(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
    )
}
