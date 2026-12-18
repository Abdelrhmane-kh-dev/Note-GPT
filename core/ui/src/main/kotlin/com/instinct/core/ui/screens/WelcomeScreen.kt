package com.instinct.core.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.togetherWith
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.instinct.core.ui.R
import com.instinct.core.ui.theme.DisplayFont
import com.instinct.core.ui.theme.ArabicFont
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import kotlinx.coroutines.delay

/** حروف ومسافات والنقط والشرطة بس. مفيش أرقام ولا رموز. */
private fun validName(text: String): Boolean {
    if (text.isBlank()) return false
    return text.all { ch -> ch.isLetter() || ch == ' ' || ch == '.' || ch == '_' || ch == '-' }
}

private const val NAME_SLIDE = 2
private const val SLIDE_COUNT = 3

private val PagePad = 24.dp

/** عنوان ثقيل زي الريفيرنس. */
private val TitleStyle = TextStyle(
    fontFamily = DisplayFont,
    fontWeight = FontWeight.Bold,
    fontSize = 27.sp,
    lineHeight = 38.sp,
)

private val SubtitleStyle = TextStyle(
    fontFamily = ArabicFont,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 24.sp,
)

/**
 * الترحيب بالهوية الجديدة: خلفية كريمي متدرجة، خط برتقالي تحت كلمة،
 * ورسمة 3D مقصوصة من الريفيرنس. تحت: زر رجوع برتقالي دايرة والنقط.
 */
@Composable
fun WelcomeScreen(
    // اللوب بيتقفل في اللقطات الثابتة عشان الاختبار مايستناش حركة مالهاش آخر.
    onStart: (String) -> Unit,
    onSkip: () -> Unit = {},
    initialSlide: Int = 0,
    motion: Boolean = true,
) {
    var slide by remember { mutableStateOf(initialSlide) }
    var name by remember { mutableStateOf("") }
    var touched by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var shakeKey by remember { mutableStateOf(0) }
    val context = androidx.compose.ui.platform.LocalContext.current
    var picked by remember { mutableStateOf(com.instinct.core.ui.data.AvatarStore.load(context)) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            com.instinct.core.ui.data.AvatarStore.save(context, uri)
            picked = com.instinct.core.ui.data.AvatarStore.load(context)
        }
    }

    val valid = validName(name)

    LaunchedEffect(name, touched) {
        if (!touched) return@LaunchedEffect
        delay(300)
        showError = !validName(name)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to Paper.background, 0.55f to Paper.background, 1f to Paper.heroCream)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = PagePad)
                .padding(top = Space.x8),
        ) {
            // الهيدر
            Box(modifier = Modifier.fillMaxWidth().height(Sizes.touchTargetMin)) {
                Text(
                    text = "تخطي",
                    style = SubtitleStyle.copy(fontWeight = FontWeight.Medium),
                    color = Paper.accent,
                    modifier = Modifier.align(Alignment.CenterEnd).clickable(onClickLabel = "تخطي", onClick = onSkip).padding(Space.x2),
                )
                if (slide != NAME_SLIDE) {
                    Text(
                        text = "الراوي",
                        style = TitleStyle.copy(fontSize = 24.sp),
                        color = Paper.ink,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // انتقال حقيقي بين السلايدات: السلايد الجديد يدخل من الجهة اللي جاية منها، مش قطع.
            androidx.compose.animation.AnimatedContent(
                targetState = slide,
                transitionSpec = {
                    val forward = targetState > initialState
                    val enter = androidx.compose.animation.slideInHorizontally(animationSpec = androidx.compose.animation.core.tween(420)) { full ->
                        if (forward) full else -full
                    } + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(320))
                    val exit = androidx.compose.animation.slideOutHorizontally(animationSpec = androidx.compose.animation.core.tween(420)) { full ->
                        if (forward) -full else full
                    } + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(320))
                    enter togetherWith exit
                },
                label = "slide",
            ) { shown ->
            when (shown) {
                0 -> IntroSlide(
                    illustration = R.drawable.rawi_ill_1,
                    head = "أفضل تطبيق لقراءة الكتب والاستماع لها بدون إتصال بالإنترنت",
                    word = "مجانًا",
                    tail = null,
                    subtitle = "",
                    ratio = 1290f / 999f,
                    motion = motion,
                )
                1 -> IntroSlide(
                    illustration = R.drawable.rawi_ill_2,
                    head = "استغل تطبيقات الذكاء الإصطناعي لتحويل كتبك لكتب صوتية بصيغة",
                    word = "RAWI",
                    tail = null,
                    subtitle = "",
                    ratio = 1290f / 1034f,
                    motion = motion,
                )
                else -> NameSlide(
                    name = name,
                    showError = showError,
                    picked = picked,
                    content = 1f,
                    shakeKey = shakeKey,
                    onName = { name = it; touched = true },
                    onPick = { picker.launch("image/*") },
                )
            }
            }
            }
            // النقط في مكانها، وزرار «يلا نبدأ» في نفس مكان ومقاس زرار «التالي» في السلايدين اللي قبله.
            Row(
                // الزرار والنقط على نفس المحور الرأسي بالظبط.
                modifier = Modifier.fillMaxWidth().height(Sizes.backCircle),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // «التالي» على اليمين والنقط على الشمال، زي ما استقر عليه مان.
                if (slide == NAME_SLIDE) {
                    CtaButton(
                        label = "ابدأ",
                        height = Sizes.backCircle,
                        onClick = {
                            touched = true
                            if (valid) onStart(name.trim()) else { showError = true; shakeKey += 1 }
                        },
                    )
                } else {
                    CircleButton(onClick = { slide += 1 })
                }
                Spacer(Modifier.weight(1f))
                DotsRow(active = slide)
            }
            Spacer(Modifier.height(Space.x6))
        }
    }
}

/** سلايد تعريف: رسمة، عنوان بكلمة بخط برتقالي، وسطر وصف. */
@Composable
private fun IntroSlide(
    illustration: Int,
    head: String,
    word: String,
    tail: String?,
    subtitle: String,
    ratio: Float,
    motion: Boolean = true,
) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.Start) {
        Spacer(Modifier.weight(1f))
        // لوب هادي على الرسمة: طفو خفيف مع تكبير بسيط، مالهوش نهاية وملوش صوت.
        val loop = if (motion) {
            val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "art")
            val bob = transition.animateFloat(
                initialValue = -7f,
                targetValue = 7f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(3200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
                ),
                label = "float",
            )
            val breathe = transition.animateFloat(
                initialValue = 1f,
                targetValue = 1.015f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(3200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
                ),
                label = "breathe",
            )
            bob.value to breathe.value
        } else {
            0f to 1f
        }
        Image(
            painter = painterResource(illustration),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
                .graphicsLayer {
                    translationY = loop.first.dp.toPx()
                    scaleX = loop.second
                    scaleY = loop.second
                },
        )
        Spacer(Modifier.height(Space.x5))
        TitleRow(head = head, word = word, tail = tail)
        Spacer(Modifier.height(Space.x3))
        Text(
            text = subtitle,
            style = SubtitleStyle,
            color = Paper.ink.copy(alpha = 0.62f),
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.weight(0.55f))
    }
}

/** العنوان: كلمة واحدة بخط برتقالي تحتها. */
@Composable
private fun TitleRow(head: String, word: String, tail: String?) {
    // العنوان كله نص واحد بيتلف طبيعي؛ الكلمة المميزة جواه بلون الطين وتحتها خط،
    // بدل صف بيدفع الكلمة بره الشاشة لما النص يطول.
    val text = buildAnnotatedString {
        append(head)
        append(" ")
        pushStyle(
            SpanStyle(color = Paper.accent),
        )
        append(word)
        pop()
        if (tail != null) {
            append(" ")
            append(tail)
        }
    }
    Text(
        text = text,
        style = TitleStyle,
        color = Paper.ink,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** سلايد الاسم: النص فوق، وتحته دايرة الصورة، وبعدهم حقل الاسم. */
@Composable
private fun NameSlide(
    name: String,
    showError: Boolean,
    picked: ImageBitmap?,
    content: Float,
    shakeKey: Int = 0,
    onName: (String) -> Unit,
    onPick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.Start,
        // الفراغ الزيادة بيتوزع بالتساوي بين عناصر الكتلة، مش بيترمي كله فوق أو تحت.
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        // العنوان وسطره عنصر واحد، والفراغ مبيتوزعش بينهم.
        Column(modifier = Modifier.fillMaxWidth()) {
            TitleRow(head = "ابدأ", word = "رحلتك", tail = "مع الراوي")
            Spacer(Modifier.height(Space.x2))
            Text(
                text = "سجّل اسمك وصورتك لاكتشاف كامل مميزات التطبيق.",
                style = SubtitleStyle,
                color = Paper.ink.copy(alpha = 0.62f),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1290f / 580f)
                .graphicsLayer { scaleX = 1.1f; scaleY = 1.1f },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.fillMaxSize().clickable(onClick = onPick),
            ) {
                Image(
                    painter = painterResource(R.drawable.rawi_ill_3),
                    contentDescription = "صورتك",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
                if (picked != null) {
                    Image(
                        bitmap = picked,
                        contentDescription = "صورتك",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.align(Alignment.Center).size(Sizes.avatarBig).clip(CircleShape),
                    )
                }
            }
        }

        // الاسم والحقل والسطر الصغير عنصر واحد، والفراغ تحته بيرفع الكتلة فوق شوية.
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = Space.x16)) {
            Text(
                text = "الاسم *",
                style = SubtitleStyle.copy(fontWeight = FontWeight.Medium),
                color = Paper.ink,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(Space.x2))
            NameField(name = name, showError = showError, shakeKey = shakeKey, onChange = onName)
            Text(
                text = if (showError) {
                    if (name.isBlank()) "اكتب اسمك الأول" else "الاسم من غير أرقام ولا رموز. النقطة والشرطة بس"
                } else {
                    "يُحفظ محليًا على جهازك فقط"
                },
                style = SubtitleStyle.copy(fontSize = 13.sp),
                color = if (showError) Paper.error else Paper.ink.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth().padding(top = Space.x2),
            )
        }
    }
}

/** حقل الاسم: مستطيل أبيض بحد رفيع. */
@Composable
private fun NameField(name: String, showError: Boolean, shakeKey: Int = 0, onChange: (String) -> Unit) {
    val border = if (showError) Paper.error else Paper.hairline
    // رجّة أفقية خفيفة عند لمس «ابدأ» والاسم غير صالح: 3 ذبذبات، سعة 4dp، 240 مللي.
    val shake = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(shakeKey) {
        if (shakeKey > 0) {
            shake.animateTo(4f, androidx.compose.animation.core.tween(40))
            shake.animateTo(-4f, androidx.compose.animation.core.tween(40))
            shake.animateTo(4f, androidx.compose.animation.core.tween(40))
            shake.animateTo(-4f, androidx.compose.animation.core.tween(40))
            shake.animateTo(0f, androidx.compose.animation.core.tween(80))
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = shake.value.dp)
            .height(Sizes.fieldTall)
            .clip(RoundedCornerShape(Radius.input))
            .background(Paper.surface)
            .border(Sizes.hairline, border, RoundedCornerShape(Radius.input))
            .padding(horizontal = Space.x5),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = name,
            onValueChange = onChange,
            singleLine = true,
            textStyle = SubtitleStyle.copy(color = Paper.ink),
            cursorBrush = SolidColor(Paper.accent),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (name.isEmpty()) {
                        Text(
                            text = "اكتب اسمك هنا",
                            style = SubtitleStyle,
                            color = Paper.ink.copy(alpha = 0.38f),
                        )
                    }
                    inner()
                }
            },
        )
    }
}

/** زر الرجوع: دايرة برتقالية بسهم أبيض شمال. */
@Composable
private fun CircleButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(Sizes.backCircle)
            .clip(CircleShape)
            .background(Paper.accent)
            .semantics { contentDescription = "التالي" }
            .clickable(onClickLabel = "التالي", onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // السهم بيشاور يمين، زي ما مان طلب.
        ArrowIcon(direction = 1, size = Sizes.iconLg, color = Paper.surface)
    }
}

/** سهم بسيط. */
@Composable
private fun ArrowIcon(
    direction: Int,
    size: androidx.compose.ui.unit.Dp,
    color: Color,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Sizes.hairline.toPx() * 2.2f
        drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.12f, h / 2f), androidx.compose.ui.geometry.Offset(w * 0.88f, h / 2f), stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        if (direction < 0) {
            drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.12f, h / 2f), androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.22f), stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.12f, h / 2f), androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.78f), stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        } else {
            drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.88f, h / 2f), androidx.compose.ui.geometry.Offset(w * 0.58f, h * 0.22f), stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.88f, h / 2f), androidx.compose.ui.geometry.Offset(w * 0.58f, h * 0.78f), stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

/** النقط: النشطة بارة برتقالية طويلة. */
@Composable
private fun DotsRow(active: Int, modifier: Modifier = Modifier, centered: Boolean = false) {
    Row(
        modifier = modifier,
        horizontalArrangement = if (centered) Arrangement.spacedBy(Space.x2, Alignment.CenterHorizontally) else Arrangement.spacedBy(Space.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(SLIDE_COUNT) { i ->
            if (i == active) {
                Box(
                    modifier = Modifier
                        .width(Sizes.dotsPillW)
                        .height(Sizes.dotsPillH)
                        .clip(RoundedCornerShape(Radius.full))
                        .background(Paper.accent),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(Sizes.dotDot)
                        .clip(CircleShape)
                        .background(Paper.ink.copy(alpha = 0.22f)),
                )
            }
        }
    }
}

/** «ابدأ الآن»: حبة كريمي بعرض الصفحة بسهم ونص. */
@Composable
private fun CtaButton(label: String, height: androidx.compose.ui.unit.Dp = Sizes.ctaHeight, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .widthIn(min = Sizes.ctaHeight * 2.6f)
            .height(height)
            .clip(RoundedCornerShape(Radius.full))
            .background(Paper.accent)
            .semantics { contentDescription = "التالي" }
            .clickable(onClickLabel = "التالي", onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.x3),
        ) {
            Text(
                text = label,
                style = SubtitleStyle.copy(fontWeight = FontWeight.Medium),
                color = Paper.surface,
            )
        }
    }
}
