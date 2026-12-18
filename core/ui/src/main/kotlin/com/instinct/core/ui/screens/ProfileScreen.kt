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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.instinct.core.ui.components.Pressable
import com.instinct.core.ui.components.premiumShadow
import com.instinct.core.ui.icons.InstinctIcons
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Shadows
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * الملف الشخصي: الصورة والاسم فوق، وتحتها صفوف حقيقية — الإعدادات، الاقتباسات، وعن الراوي.
 * الاسم والصورة محفوظين على الجهاز بس، والصفحة بتقول كده صريح.
 */
@Composable
fun ProfileScreen(
    name: String = "عبد الرحمن",
    avatar: androidx.compose.ui.graphics.ImageBitmap? = null,
    onDone: (String) -> Unit = {},
    onSettings: () -> Unit = {},
    onQuotes: () -> Unit = {},
    onAbout: () -> Unit = {},
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var saved by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(com.instinct.core.ui.data.AvatarStore.load(context)) }
    val shown = avatar ?: saved
    var editedName by androidx.compose.runtime.remember(name) { androidx.compose.runtime.mutableStateOf(name) }
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            com.instinct.core.ui.data.AvatarStore.save(context, uri)
            saved = com.instinct.core.ui.data.AvatarStore.load(context)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Space.x5),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Space.x10))
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .clickable(onClickLabel = "صورة الحساب") { picker.launch("image/*") }
                .background(Paper.heroCream)
                .border(Sizes.hairline, Paper.hairline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (shown != null) {
                androidx.compose.foundation.Image(
                    bitmap = shown,
                    contentDescription = "صورة الحساب",
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = name.trim().firstOrNull()?.toString().orEmpty(),
                    style = Type.display.copy(fontSize = 40.sp),
                    color = Paper.accent,
                )
            }
        }
        Spacer(Modifier.height(Space.x4))
        androidx.compose.foundation.text.BasicTextField(
            value = editedName,
            onValueChange = { editedName = it },
            singleLine = true,
            textStyle = Type.screenTitle.copy(color = Paper.ink, textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x6),
        )
        Spacer(Modifier.height(Space.x1))
        Text("حسابك محفوظ على جهازك", style = Type.caption, color = Paper.muted)

        Spacer(Modifier.height(Space.x8))
        ProfileRow("الإعدادات", "الصوت، المظهر، واللغة", InstinctIcons.settings(), onSettings)
        Spacer(Modifier.height(Space.x3))
        ProfileRow("اقتباساتي", "كل اللي حفظته من الكتب", InstinctIcons.bookmark(), onQuotes)
        Spacer(Modifier.height(Space.x3))
        ProfileRow("عن الراوي", "الإصدار والتراخيص", InstinctIcons.star(), onAbout)

        Spacer(Modifier.height(Space.x8))
        Pressable(
            onClick = { onDone(editedName.trim()) },
            content = "دخول للمكتبة",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Sizes.buttonHeight)
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(Paper.accent),
                contentAlignment = Alignment.Center,
            ) { Text("كمّل", style = Type.label, color = Paper.surface) }
        }
        Spacer(Modifier.height(Space.x8))
    }
}

/** صف في الملف: أيقونة، عنوان وسطر صغير، وسهم. */
@Composable
private fun ProfileRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.painter.Painter, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .premiumShadow(RoundedCornerShape(Radius.card), Shadows.card)
            .clip(RoundedCornerShape(Radius.card))
            .background(Paper.surface)
            .clickable(onClickLabel = title, onClick = onClick)
            .padding(horizontal = Space.x4, vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Paper.accent, modifier = Modifier.size(Sizes.iconSm))
        Spacer(Modifier.size(Space.x3))
        Column(Modifier.weight(1f)) {
            Text(title, style = Type.label, color = Paper.ink)
            Text(subtitle, style = Type.caption, color = Paper.muted)
        }
        Icon(InstinctIcons.chevronLeft(), contentDescription = null, tint = Paper.muted, modifier = Modifier.size(Sizes.iconSm))
    }
}
