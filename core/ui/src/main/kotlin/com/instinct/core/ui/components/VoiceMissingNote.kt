package com.instinct.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type

/** The phone has no Arabic voice, so the listen button says what to install instead of going quiet. */
@Composable
fun VoiceMissingNote(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper.surfaceVariant)
            .padding(horizontal = Space.x4, vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "لا يوجد صوت عربي على الجهاز. ثبّت صوتًا عربيًا من إعدادات الهاتف، ثم «تحويل النص إلى كلام».",
            style = Type.caption,
            color = Paper.ink,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(Space.x3))
        Pressable(onClick = onDismiss, content = "حسنًا") {
            Text("حسنًا", style = Type.label, color = Paper.accent)
        }
    }
}
