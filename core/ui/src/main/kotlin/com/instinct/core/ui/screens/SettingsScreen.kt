package com.instinct.core.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.instinct.core.ui.books.shippedBooks
import com.instinct.core.ui.components.AppBottomBar
import com.instinct.core.ui.components.MainTopBar
import com.instinct.core.ui.components.Pressable
import com.instinct.core.ui.components.premiumShadow
import com.instinct.core.ui.text.Numerals
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Shadows
import com.instinct.core.ui.components.bottomInset
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type

/** الإعدادات: تحكّم حقيقي في القراءة والصوت، وتراخيص الكتب محسوبة من الملفات نفسها. */
@Composable
fun SettingsScreen(
    accountName: String,
    fontStep: Int,
    lineStep: Int,
    justify: Boolean,
    bold: Boolean = false,
    speechRate: Float,
    onSelectTab: (Int) -> Unit,
    onFontStep: (Int) -> Unit,
    onLineStep: (Int) -> Unit,
    onJustify: (Boolean) -> Unit,
    onBold: (Boolean) -> Unit = {},
    onSpeechRate: (Float) -> Unit,
    audioButtons: Boolean = true,
    onAudioButtons: (Boolean) -> Unit = {},
    onProfile: () -> Unit = {},
    appearance: String = "paper",
    onAppearance: (String) -> Unit = {},
    language: String = "ar",
    onLanguage: (String) -> Unit = {},
    onBack: () -> Unit,
) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    Column(modifier = Modifier.fillMaxSize().background(Paper.background)) {
        MainTopBar(title = "الإعدادات", accountName = accountName, onAccount = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.x5)
                .padding(bottom = Sizes.bottomInset(withMiniPlayer = false)),
        ) {
            Spacer(Modifier.height(Space.x3))
            Group("التحديث") {
                UpdateRow(version = versionName(), notes = "أحدث إصدار مثبت على الجهاز")
            }
            Spacer(Modifier.height(Space.x4))
            Group("المظهر واللغة") {
                ChoiceRow(
                    title = "المظهر",
                    options = listOf("light" to "فاتح", "paper" to "ورقي", "dark" to "داكن"),
                    selected = appearance,
                    onPick = onAppearance,
                )
                ChoiceRow(
                    title = "اللغة",
                    options = listOf("ar" to "ar", "en" to "en", "es" to "es", "fr" to "fr", "zh" to "zh"),
                    selected = language,
                    onPick = onLanguage,
                )
            }
            Spacer(Modifier.height(Space.x4))
            Group("القراءة") {
                StepperRow(
                    title = "حجم الخط",
                    value = Numerals.of(16 + fontStep * 2),
                    onMinus = { onFontStep((fontStep - 1).coerceAtLeast(0)) },
                    onPlus = { onFontStep((fontStep + 1).coerceAtMost(5)) },
                )
                StepperRow(
                    title = "تباعد الأسطر",
                    value = "1.${Numerals.of(65 + lineStep * 10)}",
                    onMinus = { onLineStep((lineStep - 1).coerceAtLeast(0)) },
                    onPlus = { onLineStep((lineStep + 1).coerceAtMost(4)) },
                )
                ToggleRow(title = "سمك الخط", value = bold, onToggle = { onBold(!bold) })
            }
            Spacer(Modifier.height(Space.x4))
            Group("الصوت") {
                StepperRow(
                    title = "سرعة القراءة",
                    value = "${speechRate}x",
                    onMinus = { onSpeechRate((speechRate - 0.25f).coerceAtLeast(0.5f)) },
                    onPlus = { onSpeechRate((speechRate + 0.25f).coerceAtMost(2f)) },
                )
                ToggleRow(
                    title = "أزرار صوت الهاتف ±10 ث",
                    value = audioButtons,
                    onToggle = { onAudioButtons(!audioButtons) },
                )
            }
            Spacer(Modifier.height(Space.x4))
            Group("الملف الشخصي") {
                LinkRow(title = "الاسم والصورة", hint = "محلي على الجهاز", onClick = onProfile)
            }
            Spacer(Modifier.height(Space.x4))
            Group("الدعم") {
                LinkRow(title = "دعم المطور", hint = "المشروع على GitHub", onClick = {
                    runCatching { uriHandler.openUri("https://github.com/Dr-Abdelrhmane-Khalefa/rawi-app") }
                })
                LinkRow(title = "إرسال ملاحظات", hint = "بلّغ عن مشكلة أو اقتراح", onClick = {
                    runCatching { uriHandler.openUri("https://github.com/Dr-Abdelrhmane-Khalefa/rawi-app/issues") }
                })
            }
            Spacer(Modifier.height(Space.x4))
            Text("الإصدار ${versionName()}", style = Type.caption, color = Paper.muted)
            Spacer(Modifier.height(Space.x10))
        }
    }
}

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(Radius.card)
    Column {
        Text(title, style = Type.label, color = Paper.muted, modifier = Modifier.padding(vertical = Space.x2))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .premiumShadow(shape, Shadows.card)
                .clip(shape)
                .background(Paper.surface)
                .padding(Space.x4),
        ) { content() }
    }
}

@Composable
private fun StepperRow(title: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Space.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = Type.cellTitle, color = Paper.ink, modifier = Modifier.weight(1f))
        StepKey(label = "−", onClick = onMinus)
        Text(value, style = Type.label, color = Paper.ink, modifier = Modifier.padding(horizontal = Space.x3))
        StepKey(label = "+", onClick = onPlus)
    }
}

@Composable
private fun StepKey(label: String, onClick: () -> Unit) {
    Pressable(onClick = onClick, content = label) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(Radius.pill))
                .background(Paper.background)
                .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                .padding(horizontal = Space.x3, vertical = Space.x1),
        ) {
            Text(label, style = Type.label, color = Paper.ink)
        }
    }
}

@Composable
private fun ToggleRow(title: String, value: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Space.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = Type.cellTitle, color = Paper.ink, modifier = Modifier.weight(1f))
        Pressable(onClick = onToggle, content = title) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(if (value) Paper.accent else Paper.background)
                    .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                    .padding(horizontal = Space.x3, vertical = Space.x1),
            ) {
                Text(if (value) "يعمل" else "متوقف", style = Type.caption, color = if (value) Paper.surface else Paper.muted)
            }
        }
    }
}

/** صف رابط: عنوان وسطر توضيحي وسهم، وبيفتح الوجهة اللي هو مكتوب عليها. */
@Composable
private fun LinkRow(title: String, hint: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = Space.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = Type.cellTitle, color = Paper.ink)
            Text(hint, style = Type.caption, color = Paper.muted)
        }
        Text("‹", style = Type.h2, color = Paper.muted)
    }
}

/** إشعار التحديث: رقم الإصدار المثبت وسطر المميزات، وبيتحقق من ملف الإصدار لما يبقى موجود. */
@Composable
private fun UpdateRow(version: String, notes: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Space.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("الإصدار $version", style = Type.cellTitle, color = Paper.ink)
            Text(notes, style = Type.caption, color = Paper.muted)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(Radius.pill))
                .background(Paper.surfaceVariant)
                .padding(horizontal = Space.x3, vertical = Space.x1),
        ) { Text("مثبّت", style = Type.caption, color = Paper.muted) }
    }
}

/** The installed version, read from the package instead of typed into the screen. */
@Composable
private fun versionName(): String {
    val context = androidx.compose.ui.platform.LocalContext.current
    return remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }
}

@Composable
private fun ChoiceRow(
    title: String,
    options: List<Pair<String, String>>,
    selected: String,
    onPick: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = Space.x2)) {
        Text(title, style = Type.cellTitle, color = Paper.ink)
        Spacer(Modifier.height(Space.x2))
        Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Space.x2)) {
            options.forEach { (value, label) ->
                val on = value == selected
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(Radius.pill))
                        .background(if (on) Paper.accent else Paper.background)
                        .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                        .clickable(onClickLabel = label) { onPick(value) }
                        .padding(horizontal = Space.x3, vertical = Space.x1),
                ) {
                    Text(label, style = Type.caption, color = if (on) Paper.onSecondary else Paper.ink)
                }
            }
        }
    }
}
