# QA-2.3: MushafView Theme & MushafType — Test App

## 🎯 الهدف

إنشاء تطبيق Android **جديد ومستقل** (مش جزء من مشروع `mushaf-imad-android`) يختبر الـ parameters التالية في `MushafView`:

- `mushafType` (HAFS_1441 / HAFS_1405)
- `readingTheme` (COMFORTABLE / CALM / NIGHT / WHITE)
- `colorScheme` (DEFAULT / WARM / COOL / SEPIA)

---

## 📦 مكان المشروع الجديد

أنشئ المشروع في:

```
/media/vexxodev/NewVolume2/Projects/ramdan_mobadra/mushaf-qa-test/
```

> ⚠️ لازم يكون مشروع **مستقل تماماً** — وليس module داخل مشروع `mushaf-imad-android`.

---

## 🔧 إعداد المشروع (Setup)

### `settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "mushaf-qa-test"
include(":app")
```

### `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mushafimad.qatest"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mushafimad.qatest"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.10"
    }
}

dependencies {
    // ✅ المكتبة من JitPack (وليس من المشروع المحلي)
    implementation("com.github.YahiaRagae.mushaf-imad-android:mushaf-ui:0.1")

    // Kotlin
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.25")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // AndroidX
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Compose BOM
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
```

### `gradle/wrapper/gradle-wrapper.properties`

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.7-bin.zip
```

---

## 📋 Test Cases المطلوبة

### TC-2.19 — MushafType.HAFS_1441

```kotlin
MushafView(
    mushafType = MushafType.HAFS_1441,
    readingTheme = ReadingTheme.COMFORTABLE,
    colorScheme = ColorSchemeType.DEFAULT,
    initialPage = 1,
    showNavigationControls = true,
    showPageInfo = true,
    modifier = Modifier.fillMaxSize()
)
```

**المتوقع:** عرض مصحف بالتخطيط الحديث (1441 هجري)

---

### TC-2.20 — MushafType.HAFS_1405

```kotlin
MushafView(
    mushafType = MushafType.HAFS_1405,
    readingTheme = ReadingTheme.COMFORTABLE,
    colorScheme = ColorSchemeType.DEFAULT,
    initialPage = 1,
    showNavigationControls = true,
    showPageInfo = true,
    modifier = Modifier.fillMaxSize()
)
```

**المتوقع:** عرض مصحف بتخطيط **مختلف** عن HAFS_1441 (1405 هجري)

---

### TC-2.21 — ReadingTheme.COMFORTABLE

```kotlin
MushafView(
    mushafType = MushafType.HAFS_1441,
    readingTheme = ReadingTheme.COMFORTABLE,   // ← الثيم المطلوب
    colorScheme = ColorSchemeType.DEFAULT,
    initialPage = 1,
    modifier = Modifier.fillMaxSize()
)
```

**المتوقع:** خلفية المصحف تكون **أخضر فاتح** `#E4EFD9`

---

### TC-2.22 — جميع ColorSchemeType

كرر المصحف مع كل قيمة:

- `ColorSchemeType.DEFAULT` → بنفسجي
- `ColorSchemeType.WARM` → برتقالي/بني دافئ
- `ColorSchemeType.COOL` → أخضر/أزرق بارد
- `ColorSchemeType.SEPIA` → عنبري قديم

---

## 🏗️ بنية الـ UI المطلوبة

اعمل شاشة واحدة `MainActivity.kt` تحتوي على:

1. **Header** — يعرض الإعدادات الحالية (MushafType + Theme + ColorScheme)
2. **MushafView** — يأخذ معظم الشاشة ويتغير مع الاختيارات
3. **Bottom Controls** — 3 صفوف من الأزرار:
   - صف لـ `MushafType`: زرين (1441 / 1405)
   - صف لـ `ReadingTheme`: 4 أزرار (COMFORTABLE / CALM / NIGHT / WHITE)
   - صف لـ `ColorScheme`: 4 أزرار (DEFAULT / WARM / COOL / SEPIA)

عند الضغط على أي زر يتغير `MushafView` فوراً.

---

## 📁 هيكل الملفات المطلوب

```
mushaf-qa-test/
├── settings.gradle.kts
├── build.gradle.kts              (root — فارغ أو بـ plugins فقط)
├── local.properties              (sdk.dir=/home/vexxodev/Android/Sdk)
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        └── java/com/mushafimad/qatest/
            └── MainActivity.kt
```

---

## 📄 AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:allowBackup="true"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.NoActionBar"
        android:label="Mushaf QA Test">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

    </application>

</manifest>
```

---

## 📱 MainActivity.kt الكامل

```kotlin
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                QATestScreen()
            }
        }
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
```

---

## 🚀 تشغيل التطبيق

```bash
# من داخل مجلد mushaf-qa-test
echo "sdk.dir=/home/vexxodev/Android/Sdk" > local.properties
./gradlew :app:installDebug
adb shell am start -n com.mushafimad.qatest/.MainActivity
```

---

## ✅ قائمة الـ Test Cases

- [ ] **TC-2.19** — اضغط على "1441" وخد سكرين شوت
- [ ] **TC-2.20** — اضغط على "1405" وخد سكرين شوت (لازم يختلف عن 1441)
- [ ] **TC-2.21** — اضغط "COMP" في Theme وخد سكرين شوت (خلفية خضرا)
- [ ] **TC-2.22** — اضغط كل لون (DEFA / WARM / COOL / SEPI) وخد سكرين شوت لكل واحد

---

## 📝 نموذج تقرير النتائج (للـ GitHub)

```
### Device Info
- Model: [موديل التليفون]
- Android Version: [إصدار الأندرويد]

### TC-2.19 — HAFS_1441: ✅ PASS
[سكرين شوت]

### TC-2.20 — HAFS_1405: ✅ PASS
[سكرين شوت]

### TC-2.21 — ReadingTheme.COMFORTABLE: ✅ PASS
[سكرين شوت]

### TC-2.22 — ColorSchemes: ✅ PASS
DEFAULT: [سكرين شوت]
WARM:    [سكرين شوت]
COOL:    [سكرين شوت]
SEPIA:   [سكرين شوت]

### Test App Repo: [رابط الريبو]
```
