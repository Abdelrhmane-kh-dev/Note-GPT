package com.instinct.core.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.instinct.core.ui.components.MainTopBar
import com.instinct.core.ui.components.Pressable
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type

/** رابط التطبيق اللي بيتبعت مع برومبت التحويل. */
const val RAWI_APP_LINK = "https://github.com/Dr-Abdelrhmane-Khalefa/rawi-app"

/**
 * برومبت التحويل الثابت: نص جاهز يتنسخ زي ما هو لوكيل بيحوّل كتاب لحزمة .rawi.
 * مش بيتولّد وقت الضغط، ومكتوب بخطوات مرقّمة لوكيل ضعيف القدرات.
 */
const val CONVERSION_PROMPT = """حوّل الكتاب المرفق إلى حزمة .rawi واحدة لتطبيق «الراوي». نفّذ الخطوات بالترتيب، ولا تخترع محتوى ولا توقيتات.

1) الحزمة ملف ZIP واحد بامتداد .rawi، وفي جذره بالضبط:
book.json
cover.jpg
sync.json
audio/01.ogg
audio/02.ogg
text/01.txt
text/02.txt

2) book.json في الجذر، UTF-8، بالمفاتيح دي فقط:
- id: حروف إنجليزي صغيرة وأرقام وشرطة فقط، مثال "tawq-alhamama"
- title: إجباري وغير فاضي
- author، narrator
- language: "ar"
- total_pages: رقم صفحات الكتاب الحقيقي
- cover: "cover.jpg"
- chapters: مصفوفة عناوين أو {"title","start_page"}
- parts: مصفوفة {"index","filename","title","duration_ms","bytes","sha256"} وكل قيمة مقيسة من الملف نفسه
- marks: مصفوفة {"part","start_ms","page"}
- pages: مصفوفة بنفس شكل marks، وتتقرأ فقط لو marks فاضية
ممنوع حقل اسمه format. ممنوع أن تكون pages رقمًا، لازم مصفوفة.
مثال:
{"id":"tawq-alhamama","title":"طوق الحمامة","author":"ابن حزم الأندلسي","narrator":"","language":"ar","total_pages":120,"cover":"cover.jpg","chapters":[{"title":"المقدمة","start_page":1}],"parts":[{"index":1,"filename":"audio/01.ogg","title":"الجزء الأول","duration_ms":900000,"bytes":3600000,"sha256":"..."}],"marks":[{"part":1,"start_ms":0,"page":1}],"pages":[]}

3) الغلاف cover.jpg بنسبة 2:3، عرضه 1000 بكسل على الأقل، بلا قص وبلا كتابة عليه. هو الصفحة الأولى من الكتاب.

4) الصوت: Opus داخل .ogg، مونو، 48 كيلوهرتز، 24 إلى 32 كيلوبت/ثانية، ملف لكل جزء من 10 إلى 20 دقيقة، بأسماء audio/01.ogg ثم audio/02.ogg وهكذا.
قبل توليد الصوت كله، اعرض 3 عينات صوتية قصيرة للراوي وخد اختيار صاحب الكتاب.

5) النص: ملف نصي لكل فصل في text/، وكل صفحة تبدأ بسطر [[page:7]] قبل نص الصفحة 7، وهكذا لكل الصفحات. مفيش كتاب صوت فقط؛ النص إجباري دائمًا.

6) sync.json: مزامنة على مستوى الفقرة والكلمة، كل عنصر {"paragraph_id","word_index","start_ms","end_ms"} بتوقيتات مقيسة من الصوت، لا مخمّنة.

7) حجم الحزمة أقل من 300 ميجابايت.

أخطاء ترفض الحزمة: مفيش نص، مفيش غلاف، حقل format موجود، pages رقم، id فيه حروف عربية أو مسافات، غلاف مش 2:3، صوت مش Opus في .ogg، توقيتات مخترعة، أو علامات [[page:N]] ناقصة.

رابط التطبيق: https://github.com/Dr-Abdelrhmane-Khalefa/rawi-app"""

/** شاشة 04 — إضافة كتاب: اختيار ملف، نسخ برومبت التحويل، أو مشاركته. */
@Composable
fun AddBookScreen(
    accountName: String,
    onBack: () -> Unit,
    onPickFile: () -> Unit,
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().background(Paper.background)) {
        MainTopBar(
            title = "إضافة كتاب",
            accountName = accountName,
            onAccount = onBack,
            onBack = onBack,
            showAccount = false,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.x5),
        ) {
            Text(
                "ضيف كتاب نصي أو كتاب نصي بصوت. ملفات PDF النصية وحزم .rawi بس.",
                style = Type.body,
                color = Paper.muted,
            )
            Spacer(Modifier.height(Space.x6))
            AddAction(
                title = "اختر ملف",
                hint = "PDF نصي أو .rawi من جهازك",
                primary = true,
                onClick = onPickFile,
            )
            Spacer(Modifier.height(Space.x3))
            AddAction(
                title = if (copied) "اتنسخ البرومبت" else "نسخ برومبت التحويل",
                hint = "نص جاهز يحوّل أي كتاب لحزمة .rawi",
                primary = false,
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("rawi-conversion-prompt", CONVERSION_PROMPT))
                    copied = true
                },
            )
            Spacer(Modifier.height(Space.x3))
            AddAction(
                title = "شير",
                hint = "ابعت برومبت التحويل ورابط التطبيق",
                primary = false,
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, CONVERSION_PROMPT + "\n\n" + RAWI_APP_LINK)
                    }
                    context.startActivity(Intent.createChooser(send, "شير برومبت التحويل"))
                },
            )
            Spacer(Modifier.height(Space.x10))
        }
    }
}

@Composable
private fun AddAction(title: String, hint: String, primary: Boolean, onClick: () -> Unit) {
    Pressable(onClick = onClick, content = title) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.card))
                .background(if (primary) Paper.accent else Paper.surface)
                .border(1.dp, Paper.hairline, RoundedCornerShape(Radius.card))
                .padding(Space.x5),
        ) {
            Column {
                Text(title, style = Type.h2, color = if (primary) Paper.onSecondary else Paper.ink)
                Spacer(Modifier.height(Space.x1))
                Text(hint, style = Type.caption, color = if (primary) Paper.onSecondary else Paper.muted)
            }
        }
    }
}
