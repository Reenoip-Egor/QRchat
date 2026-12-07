package com.example.qrchat

import android.Manifest
import android.content.ContentUris
import android.provider.MediaStore
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.animation.core.animate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.composed
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.zxing.BarcodeFormat
import com.google.zxing.ResultPoint
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// =====================================================================
//  Темы: каждый элемент оформления настраивается отдельно
// =====================================================================

/** Ключи элементов и их названия в редакторе темы (порядок = порядок цветов в пресетах). */
private val ThKeys = listOf(
    "bg" to "Фон чата и промежутков",
    "panel" to "Фон экранов",
    "bar" to "Панели и плашки",
    "line" to "Линии и рамки",
    "inb" to "Входящие сообщения",
    "out" to "Исходящие сообщения",
    "accent" to "Акцент: кнопки и ссылки",
    "text" to "Основной текст",
    "hint" to "Второстепенный текст",
    "on" to "Значки и заголовки на панелях",
    "dark" to "Поля и вторичные плашки",
    "danger" to "Опасные действия"
)

private class ThemePreset(val name: String, vararg val v: Long)

private val ThemePresets = listOf(
    ThemePreset("Ч/Б", 0xFF000000, 0xFF161616, 0xFF262626, 0xFF3A3A3A, 0xFF262626, 0xFF3A3A3A, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF9A9A9A, 0xFFFFFFFF, 0xFF303030, 0xFFBDBDBD),
    ThemePreset("Ночь", 0xFF0B1420, 0xFF0B1420, 0xFF14202F, 0xFF223247, 0xFF1B2A3C, 0xFF2F5D8C, 0xFF5AA9FF, 0xFFF2F4F7, 0xFF8A98AB, 0xFFFFFFFF, 0xFF182638, 0xFFFF6B6B),
    ThemePreset("Лес", 0xFF0A120C, 0xFF0A120C, 0xFF14201A, 0xFF1F3126, 0xFF1B2B22, 0xFF235A3A, 0xFF4ADE80, 0xFFEAF5EE, 0xFF86998C, 0xFFFFFFFF, 0xFF18271F, 0xFFFF6B6B),
    ThemePreset("Слива", 0xFF120B18, 0xFF120B18, 0xFF1E1528, 0xFF2F2340, 0xFF2A2036, 0xFF4A3A7A, 0xFFA78BFA, 0xFFF3EFFA, 0xFF9A8FB0, 0xFFFFFFFF, 0xFF241A30, 0xFFFF6B6B),
    ThemePreset("Графит", 0xFF17181A, 0xFF17181A, 0xFF232528, 0xFF33363B, 0xFF2C2F34, 0xFF3B4A63, 0xFF8AB4F8, 0xFFECEEF1, 0xFF9AA0A8, 0xFFFFFFFF, 0xFF2A2C30, 0xFFFF6B6B),
    ThemePreset("Закат", 0xFF140E0C, 0xFF140E0C, 0xFF211613, 0xFF3A2A24, 0xFF2E211C, 0xFF6B4020, 0xFFFB923C, 0xFFF8EEE8, 0xFFA38F85, 0xFFFFFFFF, 0xFF2A1D18, 0xFFFF6B6B),
    ThemePreset("Светлая Ч/Б", 0xFFF2F2F2, 0xFFF2F2F2, 0xFFFFFFFF, 0xFFDEDEDE, 0xFFFFFFFF, 0xFFE4E4E4, 0xFF000000, 0xFF000000, 0xFF707070, 0xFF000000, 0xFFEBEBEB, 0xFF505050)
)

/** Быстрые акцентные цвета: (акцент, исходящий пузырь). */
private val Accents = listOf(
    0xFFFFFFFF to 0xFF303030,
    0xFFD0D0D0 to 0xFF3A3A3A,
    0xFFA0A0A0 to 0xFF444444,
    0xFF707070 to 0xFF505050,
    0xFF000000 to 0xFFE4E4E4,
    0xFF404040 to 0xFFD0D0D0
)

private object Th {
    var preset by mutableStateOf(0)
    var round by mutableStateOf(16)
    val ov = mutableStateMapOf<String, Long>()

    fun c(k: String): Color {
        val o = ov[k]
        if (o != null) return Color(o)
        val i = ThKeys.indexOfFirst { it.first == k }
        return Color(ThemePresets[preset].v[i])
    }

    val isLight: Boolean get() = c("panel").luminance() > 0.5f

    fun encode(): String = "$preset;$round;" + ov.entries.joinToString(",") { "${it.key}=${it.value}" }

    fun load(s: String) {
        try {
            val p = s.split(";")
            preset = p[0].toInt().coerceIn(0, ThemePresets.lastIndex)
            round = p[1].toInt().coerceIn(0, 28)
            ov.clear()
            p.getOrNull(2)?.split(",")?.forEach { e ->
                val kv = e.split("=")
                if (kv.size == 2) ov[kv[0]] = kv[1].toLong()
            }
        } catch (_: Exception) {
            preset = 0; round = 16; ov.clear()
        }
    }

    fun set(k: String, c: Color) {
        ov[k] = c.toArgb().toLong() and 0xFFFFFFFFL
    }
}

private val Bg: Color get() = Th.c("bg")
private val Panel: Color get() = Th.c("panel")
private val Bar: Color get() = Th.c("bar")
private val LineColor: Color get() = Th.c("line")
private val InBubble: Color get() = Th.c("inb")
private val OutBubble: Color get() = Th.c("out")
private val Blue: Color get() = Th.c("accent")
private val TextMain: Color get() = Th.c("text")
private val TextHint: Color get() = Th.c("hint")
private val On: Color get() = Th.c("on")
private val DarkPanel: Color get() = Th.c("dark")
private val Danger: Color get() = Th.c("danger")
private val DangerBg: Color get() = Th.c("danger").copy(alpha = 0.2f)
private val TrackOff: Color get() = Th.c("line")
private val BarSub: Color get() = Th.c("hint")
private val BarWarn: Color get() = Th.c("hint")
private val TimeIn: Color get() = Th.c("hint")
private val TimeOut: Color get() = lerp(Th.c("accent"), Th.c("text"), 0.5f)
private val OnlineGreen: Color get() = Th.c("text")

/** Цвет текста и значков поверх акцента. */
private val OnAccent: Color get() = if (Th.c("accent").luminance() > 0.5f) Color.Black else Color.White

/** Черновики по чатам (как в Telegram). */
private val drafts = mutableStateMapOf<String, String>()

@Suppress("UNUSED_PARAMETER")
private fun avShape(size: Int): Shape = CircleShape

private val AvatarColors = listOf(
    Color(0xFFE56555), Color(0xFFF28C48), Color(0xFF8E85EE),
    Color(0xFF76C84D), Color(0xFF5FBED5), Color(0xFF549CDD), Color(0xFFF2749A)
)

// Фоны чата (индекс сохраняется для каждого чата)
private val BgPalette = listOf(
    Color(0xFF0B1420), Color(0xFF0F1A12), Color(0xFF1A1020), Color(0xFF1F1410),
    Color(0xFF14181F), Color(0xFF1C0F14), Color(0xFF10201F)
)

/** Через сколько миллисекунд в фоне приложение снова просит пароль. */
private const val LOCK_AFTER_MS = 30_000L

/** Единое скругление панелей, полей и кнопок (настраивается в теме). */
private val Round: Dp get() = Th.round.dp

/** Высота всех плавающих панелей. */
private val BarH = 48.dp

/** Сколько места сверху занимает плавающая верхняя плашка (с отступами и строкой статуса). */
@Composable
private fun barTopPad(): Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + BarH + 16.dp

/** Сколько места снизу занимает плавающая нижняя панель. */
@Composable
private fun barBottomPad(): Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 58.dp + 16.dp

/** Системное окно «Сохранить как…» (не зависит от версии androidx.activity). */
class CreateJson : ActivityResultContract<String, android.net.Uri?>() {
    override fun createIntent(context: Context, input: String): Intent =
        Intent(Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("application/json")
            .putExtra(Intent.EXTRA_TITLE, input)

    override fun parseResult(resultCode: Int, intent: Intent?): android.net.Uri? =
        if (resultCode == Activity.RESULT_OK) intent?.data else null
}

class MainActivity : ComponentActivity() {
    private val vm: P2PManager by viewModels()
    private var leftAt = 0L

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        // без системной «подложки» под панелями (на кнопочной навигации она рисует тёмную полосу)
        if (Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        // рисуем и под вырезом камеры, иначе сверху остаётся чёрная полоса
        if (Build.VERSION.SDK_INT >= 28) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.BLACK))
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        Th.load(vm.theme)
        setContent {
            val scheme = if (Th.isLight) lightColorScheme(
                primary = Blue, background = Bg, surface = Panel, onSurface = TextMain, onBackground = TextMain
            ) else darkColorScheme(
                primary = Blue, background = Bg, surface = Panel, onSurface = TextMain, onBackground = TextMain
            )
            MaterialTheme(colorScheme = scheme) {
                val appToolbar = remember { AppToolbar() }
                CompositionLocalProvider(LocalTextToolbar provides appToolbar) {
                    App(vm)
                    AppToolbarPopup(appToolbar)
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        leftAt = SystemClock.elapsedRealtime()
    }

    override fun onStart() {
        super.onStart()
        if (leftAt != 0L && SystemClock.elapsedRealtime() - leftAt > LOCK_AFTER_MS) vm.lockNow()
    }
}

/** Сохраняет текущую тему (после правок в Th). */
private fun saveTh(vm: P2PManager) = vm.saveTheme(Th.encode())

// =====================================================================
//  Иконки: одна система, один стиль (линия 1.8dp, скруглённые концы)
// =====================================================================

enum class MI {
    Back, Search, Send, Qr, Chat, More, Person, Bell, BellOff, Data, Link, Lock, Close, Check,
    Rotate, Mirror, Backspace, Plus, Reply, Copy, Forward, Pin, Unpin, Edit, Delete, Image,
    Clear, Block, ArrowDown, Bookmark, Select, Tag, Palette, Gear
}

@Composable
fun AppIcon(kind: MI, color: Color, dp: Dp = 20.dp, stroke: Dp = 1.8.dp) {
    Canvas(Modifier.size(dp)) {
        val w = this.size.width
        val sw = stroke.toPx()
        val st = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, Offset(w * x1, w * y1), Offset(w * x2, w * y2), sw, StrokeCap.Round)
        fun poly(vararg p: Float, close: Boolean = false) {
            val path = Path()
            path.moveTo(w * p[0], w * p[1])
            var i = 2
            while (i < p.size) { path.lineTo(w * p[i], w * p[i + 1]); i += 2 }
            if (close) path.close()
            drawPath(path, color, style = st)
        }
        when (kind) {
            MI.Back -> { line(0.12f, 0.5f, 0.9f, 0.5f); line(0.12f, 0.5f, 0.5f, 0.12f); line(0.12f, 0.5f, 0.5f, 0.88f) }
            MI.Search -> {
                drawCircle(color, w * 0.28f, Offset(w * 0.43f, w * 0.43f), style = st)
                line(0.64f, 0.64f, 0.9f, 0.9f)
            }
            MI.Send -> {
                val p = Path().apply {
                    moveTo(w * 0.08f, w * 0.1f); lineTo(w * 0.94f, w * 0.5f)
                    lineTo(w * 0.08f, w * 0.9f); lineTo(w * 0.26f, w * 0.5f); close()
                }
                drawPath(p, color)
            }
            MI.Qr -> {
                val f = w * 0.4f
                val r = CornerRadius(w * 0.1f)
                val dot = f * 0.36f
                fun finder(x: Float, y: Float) {
                    drawRoundRect(color, Offset(x + sw / 2, y + sw / 2), Size(f - sw, f - sw), r, style = Stroke(sw))
                    drawRoundRect(color, Offset(x + (f - dot) / 2, y + (f - dot) / 2), Size(dot, dot), CornerRadius(w * 0.04f))
                }
                finder(0f, 0f); finder(w - f, 0f); finder(0f, w - f)
                val q = w * 0.12f
                val g = w * 0.145f
                val x0 = w * 0.56f
                for ((i, j) in listOf(0 to 0, 2 to 0, 1 to 1, 0 to 2, 2 to 2)) {
                    drawRoundRect(color, Offset(x0 + i * g, x0 + j * g), Size(q, q), CornerRadius(w * 0.03f))
                }
            }
            MI.Chat -> {
                val big = CornerRadius(w * 0.2f)
                val small = CornerRadius(w * 0.05f)
                val top = Path().apply { addRoundRect(RoundRect(w * 0.06f, w * 0.06f, w * 0.72f, w * 0.50f, big, big, big, small)) }
                val bottom = Path().apply { addRoundRect(RoundRect(w * 0.28f, w * 0.54f, w * 0.94f, w * 0.94f, big, big, small, big)) }
                drawPath(top, color, style = st)
                drawPath(bottom, color, style = st)
            }
            MI.More -> for (y in listOf(0.2f, 0.5f, 0.8f)) drawCircle(color, w * 0.09f, Offset(w / 2, w * y))
            MI.Person -> {
                drawCircle(color, w * 0.2f, Offset(w / 2, w * 0.32f), style = st)
                drawArc(color, 180f, 180f, false, Offset(w * 0.16f, w * 0.58f), Size(w * 0.68f, w * 0.68f), style = st)
            }
            MI.Bell, MI.BellOff -> {
                val p = Path().apply {
                    moveTo(w * 0.16f, w * 0.76f); lineTo(w * 0.28f, w * 0.58f); lineTo(w * 0.28f, w * 0.42f)
                    cubicTo(w * 0.28f, w * 0.08f, w * 0.72f, w * 0.08f, w * 0.72f, w * 0.42f)
                    lineTo(w * 0.72f, w * 0.58f); lineTo(w * 0.84f, w * 0.76f); close()
                }
                drawPath(p, color, style = st)
                line(0.42f, 0.88f, 0.58f, 0.88f)
                if (kind == MI.BellOff) line(0.10f, 0.10f, 0.90f, 0.90f)
            }
            MI.Data -> { line(0.14f, 0.26f, 0.86f, 0.26f); line(0.14f, 0.5f, 0.62f, 0.5f); line(0.14f, 0.74f, 0.74f, 0.74f) }
            MI.Link -> {
                drawCircle(color, w * 0.24f, Offset(w * 0.34f, w / 2), style = st)
                drawCircle(color, w * 0.24f, Offset(w * 0.66f, w / 2), style = st)
            }
            MI.Lock -> {
                drawArc(color, 180f, 180f, false, Offset(w * 0.28f, w * 0.10f), Size(w * 0.44f, w * 0.6f), style = st)
                drawRoundRect(color, Offset(w * 0.18f, w * 0.42f), Size(w * 0.64f, w * 0.46f), CornerRadius(w * 0.1f), style = st)
            }
            MI.Close -> { line(0.22f, 0.22f, 0.78f, 0.78f); line(0.78f, 0.22f, 0.22f, 0.78f) }
            MI.Check -> poly(0.2f, 0.55f, 0.42f, 0.76f, 0.82f, 0.28f)
            MI.Rotate -> {
                drawArc(color, -50f, 280f, false, Offset(w * 0.15f, w * 0.15f), Size(w * 0.7f, w * 0.7f), style = st)
                line(0.06f, 0.256f, 0.275f, 0.232f)
                line(0.214f, 0.44f, 0.275f, 0.232f)
            }
            MI.Mirror -> {
                line(0.5f, 0.06f, 0.5f, 0.94f)
                poly(0.40f, 0.24f, 0.06f, 0.82f, 0.40f, 0.82f, close = true)
                val r = Path().apply { moveTo(w * 0.60f, w * 0.24f); lineTo(w * 0.94f, w * 0.82f); lineTo(w * 0.60f, w * 0.82f); close() }
                drawPath(r, color)
            }
            MI.Backspace -> {
                poly(0.08f, 0.5f, 0.3f, 0.2f, 0.92f, 0.2f, 0.92f, 0.8f, 0.3f, 0.8f, close = true)
                line(0.5f, 0.38f, 0.74f, 0.62f); line(0.74f, 0.38f, 0.5f, 0.62f)
            }
            MI.Plus -> { line(0.5f, 0.15f, 0.5f, 0.85f); line(0.15f, 0.5f, 0.85f, 0.5f) }
            MI.Reply, MI.Forward -> {
                val rtl = kind == MI.Reply
                fun x(v: Float) = if (rtl) v else 1f - v
                val p = Path().apply {
                    moveTo(w * x(0.14f), w * 0.40f); lineTo(w * x(0.60f), w * 0.40f)
                    cubicTo(w * x(0.85f), w * 0.40f, w * x(0.92f), w * 0.58f, w * x(0.92f), w * 0.86f)
                }
                drawPath(p, color, style = st)
                line(x(0.14f), 0.40f, x(0.40f), 0.14f); line(x(0.14f), 0.40f, x(0.40f), 0.66f)
            }
            MI.Copy -> {
                drawRoundRect(color, Offset(w * 0.34f, w * 0.08f), Size(w * 0.56f, w * 0.60f), CornerRadius(w * 0.1f), style = st)
                drawRoundRect(color, Offset(w * 0.10f, w * 0.32f), Size(w * 0.56f, w * 0.60f), CornerRadius(w * 0.1f), style = st)
            }
            MI.Pin, MI.Unpin -> {
                poly(0.36f, 0.10f, 0.64f, 0.10f, 0.60f, 0.46f, 0.78f, 0.58f, 0.22f, 0.58f, 0.40f, 0.46f, close = true)
                line(0.5f, 0.58f, 0.5f, 0.92f)
                if (kind == MI.Unpin) line(0.12f, 0.12f, 0.88f, 0.88f)
            }
            MI.Edit -> {
                poly(0.18f, 0.82f, 0.22f, 0.62f, 0.64f, 0.20f, 0.80f, 0.36f, 0.38f, 0.78f, close = true)
                line(0.54f, 0.30f, 0.70f, 0.46f)
            }
            MI.Delete -> {
                line(0.14f, 0.26f, 0.86f, 0.26f)
                poly(0.38f, 0.26f, 0.38f, 0.12f, 0.62f, 0.12f, 0.62f, 0.26f)
                drawRoundRect(color, Offset(w * 0.24f, w * 0.32f), Size(w * 0.52f, w * 0.58f), CornerRadius(w * 0.08f), style = st)
                line(0.42f, 0.46f, 0.42f, 0.76f); line(0.58f, 0.46f, 0.58f, 0.76f)
            }
            MI.Image -> {
                drawRoundRect(color, Offset(w * 0.08f, w * 0.14f), Size(w * 0.84f, w * 0.72f), CornerRadius(w * 0.12f), style = st)
                drawCircle(color, w * 0.08f, Offset(w * 0.32f, w * 0.38f))
                poly(0.10f, 0.78f, 0.38f, 0.52f, 0.58f, 0.70f, 0.70f, 0.58f, 0.90f, 0.76f)
            }
            MI.Clear -> {
                drawCircle(color, w * 0.40f, Offset(w / 2, w / 2), style = st)
                line(0.36f, 0.36f, 0.64f, 0.64f); line(0.64f, 0.36f, 0.36f, 0.64f)
            }
            MI.Block -> {
                drawCircle(color, w * 0.40f, Offset(w / 2, w / 2), style = st)
                line(0.22f, 0.78f, 0.78f, 0.22f)
            }
            MI.ArrowDown -> poly(0.2f, 0.38f, 0.5f, 0.68f, 0.8f, 0.38f)
            MI.Bookmark -> poly(0.26f, 0.12f, 0.74f, 0.12f, 0.74f, 0.88f, 0.5f, 0.68f, 0.26f, 0.88f, close = true)
            MI.Select -> {
                drawCircle(color, w * 0.40f, Offset(w / 2, w / 2), style = st)
                poly(0.32f, 0.52f, 0.45f, 0.65f, 0.70f, 0.36f)
            }
            MI.Tag -> {
                line(0.38f, 0.12f, 0.28f, 0.88f); line(0.72f, 0.12f, 0.62f, 0.88f)
                line(0.14f, 0.36f, 0.88f, 0.36f); line(0.12f, 0.64f, 0.86f, 0.64f)
            }
            MI.Palette -> {
                drawCircle(color, w * 0.40f, Offset(w / 2, w / 2), style = st)
                drawCircle(color, w * 0.06f, Offset(w * 0.35f, w * 0.38f))
                drawCircle(color, w * 0.06f, Offset(w * 0.60f, w * 0.34f))
                drawCircle(color, w * 0.06f, Offset(w * 0.68f, w * 0.58f))
            }
            MI.Gear -> {
                drawCircle(color, w * 0.18f, Offset(w / 2, w / 2), style = st)
                for (i in 0 until 8) {
                    val a = Math.toRadians(i * 45.0)
                    val c = Math.cos(a).toFloat(); val s = Math.sin(a).toFloat()
                    line(0.5f + c * 0.30f, 0.5f + s * 0.30f, 0.5f + c * 0.42f, 0.5f + s * 0.42f)
                }
            }
        }
    }
}

@Composable fun BackArrow(color: Color = On) = AppIcon(MI.Back, color)
@Composable fun SearchIcon(color: Color = On) = AppIcon(MI.Search, color)
@Composable fun SendIcon(color: Color) = AppIcon(MI.Send, color, 22.dp)
@Composable fun QrIcon(color: Color) = AppIcon(MI.Qr, color, 24.dp)
@Composable fun ChatIcon(color: Color) = AppIcon(MI.Chat, color, 24.dp)
@Composable fun MoreIcon(color: Color = On) = AppIcon(MI.More, color)
@Composable fun MutedIcon(color: Color = TextHint) = AppIcon(MI.BellOff, color, 14.dp, 1.4.dp)
@Composable fun MirrorIcon(color: Color = Color.White) = AppIcon(MI.Mirror, color, 22.dp)
@Composable fun PersonGlyph() = AppIcon(MI.Person, TextMain, 18.dp)
@Composable fun BellGlyph() = AppIcon(MI.Bell, TextMain, 18.dp)
@Composable fun DataGlyph() = AppIcon(MI.Data, TextMain, 18.dp)
@Composable fun LinkGlyph() = AppIcon(MI.Link, TextMain, 18.dp)
@Composable fun LockGlyph() = AppIcon(MI.Lock, TextMain, 18.dp)

/** Нажатие с лёгким «пружинящим» сжатием — единая анимация всех кнопок. */
fun Modifier.bounceClick(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.95f else 1f, tween(90), label = "press")
    this
        .graphicsLayer { scaleX = sc; scaleY = sc }
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
}

// =====================================================================
//  Компоненты
// =====================================================================

@Composable
fun BarButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(RoundedCornerShape(Round)).bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
fun TgBar(
    title: String,
    subtitle: String? = null,
    subtitleColor: Color = BarSub,
    onBack: (() -> Unit)? = null,
    bold: Boolean = false,
    bgEmoji: String = "",
    actions: @Composable RowScope.() -> Unit = {}
) {
    val shape = RoundedCornerShape(Round)
    Box(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Box(Modifier.fillMaxWidth().height(BarH).clip(shape).background(Bar).border(1.dp, LineColor, shape)) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    Spacer(Modifier.width(2.dp))
                    BarButton(onBack) { BackArrow() }
                    Spacer(Modifier.width(2.dp))
                } else Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        title, color = On,
                        fontSize = if (bold) 20.sp else 17.sp,
                        fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) Text(subtitle, color = subtitleColor, fontSize = 12.sp, maxLines = 1)
                }
                actions()
                Spacer(Modifier.width(2.dp))
            }
        }
    }
}

/** Поиск: плавающая панель с отступами от краёв. */
@Composable
fun SearchBar(
    query: String,
    onChange: (String) -> Unit,
    onClose: () -> Unit,
    placeholder: String = "Поиск по чатам"
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val shape = RoundedCornerShape(Round)
    Box(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(
            Modifier.fillMaxWidth().height(BarH).clip(shape).background(Bar).border(1.dp, LineColor, shape),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BarButton(onClose) { BackArrow() }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) Text(placeholder, color = TextHint, fontSize = 16.sp)
                BasicTextField(
                    value = query,
                    onValueChange = onChange,
                    singleLine = true,
                    textStyle = TextStyle(color = On, fontSize = 16.sp),
                    cursorBrush = SolidColor(Blue),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus)
                )
            }
            if (query.isNotEmpty()) {
                BarButton({ onChange("") }) { AppIcon(MI.Close, On, 18.dp) }
            }
        }
    }
}

/** Верхняя панель чата: «назад», профиль и «три точки» — отдельные плашки. */
@Composable
fun ChatTopBar(
    title: String,
    subtitle: String,
    subtitleColor: Color,
    avatarName: String,
    saved: Boolean,
    emoji: String = "",
    bgEmoji: String = "",
    onBack: () -> Unit,
    onProfile: () -> Unit,
    showMore: Boolean,
    more: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(Round)
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(BarH).clip(shape).background(Bar).border(1.dp, LineColor, shape)
                .bounceClick(onClick = onBack),
            contentAlignment = Alignment.Center
        ) { BackArrow() }
        Box(
            Modifier.weight(1f).height(BarH).clip(shape).background(Bar).border(1.dp, LineColor, shape)
                .bounceClick(onClick = onProfile)
        ) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (saved) SavedAvatar(34) else Avatar(avatarName, 34)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            title, color = On, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
                        )
                        if (emoji.isNotBlank()) {
                            Spacer(Modifier.width(4.dp))
                            Text(emoji, fontSize = 15.sp)
                        }
                    }
                    Text(subtitle, color = subtitleColor, fontSize = 11.sp, maxLines = 1)
                }
            }
        }
        if (showMore) {
            Box(
                Modifier.size(BarH).clip(shape).background(Bar).border(1.dp, LineColor, shape),
                contentAlignment = Alignment.Center
            ) { more() }
        }
    }
}

@Composable
fun Avatar(name: String?, size: Int = 44, image: Bitmap? = null) {
    val shape = avShape(size)
    if (image != null) {
        Image(
            bitmap = image.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size.dp).clip(shape)
        )
        return
    }
    val n = name?.trim().orEmpty()
    val letter = n.firstOrNull()?.uppercase() ?: "?"
    val color = AvatarColors[(n.firstOrNull()?.code ?: 0) % AvatarColors.size]
    Box(
        Modifier.size(size.dp).clip(shape).background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(letter, color = Color.White, fontWeight = FontWeight.Medium, fontSize = (size * 0.44f).sp)
    }
}

/** «Избранное»: закладка со слегка скруглёнными краями. */
@Composable
fun SavedAvatar(s: Int = 44) {
    Box(Modifier.size(s.dp).clip(avShape(s)).background(Blue), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size((s * 0.4f).dp)) {
            val w = this.size.width
            val h = this.size.height
            val p = Path().apply {
                moveTo(w * 0.26f, h * 0.11f); lineTo(w * 0.74f, h * 0.11f)
                lineTo(w * 0.74f, h * 0.89f); lineTo(w * 0.5f, h * 0.70f)
                lineTo(w * 0.26f, h * 0.89f); close()
            }
            drawPath(p, OnAccent)
            // обводка с круглым соединением скругляет все углы
            drawPath(p, OnAccent, style = Stroke(w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text,
        color = Blue,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
fun SectionGap() {
    Box(Modifier.fillMaxWidth().height(8.dp).background(Bg))
}

/** Разделительных линий больше нет: только небольшой отступ. */
@Composable
fun Separator(inset: Int = 16) {
    Spacer(Modifier.height(2.dp))
}

/** Остров: скруглённая плашка, внутри которой лежит один блок содержимого. */
@Composable
fun Island(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(Round)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(shape)
            .background(Bar)
            .border(1.dp, LineColor, shape),
        content = content
    )
}

@Composable
fun ActionRow(title: String, subtitle: String? = null, color: Color = TextMain, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = color, fontSize = 15.sp)
        if (subtitle != null) Text(subtitle, color = TextHint, fontSize = 12.sp)
    }
}

/** Строка только для чтения: значение и подпись под ним. */
@Composable
fun InfoRow(label: String, value: String, valueColor: Color = TextMain, onClick: (() -> Unit)? = null) {
    Column(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(value, color = valueColor, fontSize = 15.sp)
        Text(label, color = TextHint, fontSize = 12.sp)
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextMain, fontSize = 15.sp)
            Text(subtitle, color = TextHint, fontSize = 12.sp)
        }
        Spacer(Modifier.width(12.dp))
        val x by animateDpAsState(if (checked) 16.dp else 0.dp, label = "sw")
        Box(
            Modifier
                .width(34.dp).height(18.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (checked) Blue else TrackOff)
                .padding(2.dp)
        ) {
            Box(
                Modifier.offset(x = x).size(14.dp).clip(CircleShape)
                    .background(if (checked) OnAccent else TextHint)
            )
        }
    }
}

/** Тонкий ползунок (3dp дорожка, маленький бегунок). */
@Composable
fun SlimSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onChange: (Float) -> Unit
) {
    val span = range.endInclusive - range.start
    val frac = ((value - range.start) / span).coerceIn(0f, 1f)
    val cb by rememberUpdatedState(onChange)

    fun setFrom(x: Float, w: Float, pad: Float) {
        var f = ((x - pad) / (w - 2 * pad)).coerceIn(0f, 1f)
        if (steps > 0) f = Math.round(f * (steps + 1)) / (steps + 1f)
        cb(range.start + f * span)
    }

    Box(
        Modifier
            .fillMaxWidth()
            .height(26.dp)
            .pointerInput(Unit) {
                detectTapGestures { setFrom(it.x, size.width.toFloat(), 7.dp.toPx()) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    setFrom(change.position.x, size.width.toFloat(), 7.dp.toPx())
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val pad = 7.dp.toPx()
            val cy = size.height / 2f
            val x0 = pad
            val x1 = size.width - pad
            val xv = x0 + (x1 - x0) * frac
            drawLine(TrackOff, Offset(x0, cy), Offset(x1, cy), 3.dp.toPx(), StrokeCap.Round)
            drawLine(Blue, Offset(x0, cy), Offset(xv, cy), 3.dp.toPx(), StrokeCap.Round)
            drawCircle(Blue, 7.dp.toPx(), Offset(xv, cy))
        }
    }
}

@Composable
fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onChange: (Float) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = TextMain, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text(valueText, color = TextHint, fontSize = 13.sp)
        }
        SlimSlider(value, range, steps, onChange)
    }
}

@Composable
fun AccentRow(onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Accents.forEachIndexed { i, pair ->
            val sel = Th.c("accent") == Color(pair.first)
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .border(if (sel) 2.dp else 1.dp, if (sel) TextMain else LineColor, CircleShape)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(Color(pair.first))
                    .clickable { onSelect(i) }
            )
        }
    }
}

@Composable
fun UnderlineField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(Round),
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 4,
        placeholder = if (placeholder != null) {
            { Text(placeholder, color = TextHint) }
        } else null,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Bar,
            unfocusedContainerColor = Bar,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Blue,
            focusedTextColor = TextMain,
            unfocusedTextColor = TextMain
        )
    )
}

/** Подпись + поле ввода. */
@Composable
fun FieldBlock(
    label: String,
    value: String,
    placeholder: String,
    singleLine: Boolean = true,
    onChange: (String) -> Unit
) {
    SectionHeader(label)
    UnderlineField(value, onChange, Modifier.fillMaxWidth(), placeholder, singleLine)
}

/** Точки введённого пароля. */
@Composable
fun PinDots(count: Int, error: Boolean = false, min: Int = 4) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(maxOf(count, min)) { i ->
            val filled = i < count
            val c = if (error) Danger else Blue
            Box(
                Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(if (filled) c else Color.Transparent)
                    .border(1.5.dp, if (filled) c else TextHint, CircleShape)
            )
        }
    }
}

@Composable
private fun RowScope.PinKey(label: String, height: Dp, color: Color = TextMain, icon: MI? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Round)
    Box(
        Modifier
            .weight(1f)
            .height(height)
            .clip(shape)
            .background(Bar)
            .border(1.dp, LineColor, shape)
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) AppIcon(icon, color, 24.dp)
        else Text(label, color = color, fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}

/** Своя цифровая клавиатура: цифры, стереть и подтвердить. */
@Composable
fun PinPad(
    keyHeight: Dp = 60.dp,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onOk: () -> Unit
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (r in listOf("123", "456", "789")) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (d in r) PinKey(d.toString(), keyHeight) { onDigit(d) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PinKey("", keyHeight, TextHint, MI.Backspace) { onBackspace() }
            PinKey("0", keyHeight) { onDigit('0') }
            PinKey("", keyHeight, Blue, MI.Check) { onOk() }
        }
    }
}

@Composable
fun BlueButton(text: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(Round))
            .background(Blue).bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text.uppercase(), color = OnAccent, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
}

@Composable
fun RowScope.Tile(label: String, color: Color = Blue, height: Dp = 56.dp, onClick: () -> Unit) {
    Box(
        Modifier
            .weight(1f)
            .height(height)
            .clip(RoundedCornerShape(Round))
            .background(DarkPanel)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center, maxLines = 2
        )
    }
}

/** Маленькая плашка-чип (тег, выбор из списка). */
@Composable
fun Chip(text: String, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(Round)
    Text(
        text,
        color = if (selected) OnAccent else TextMain,
        fontSize = 13.sp,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) Blue else DarkPanel)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
fun QrView(vm: P2PManager) {
    val bmp = vm.qr
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(Round))
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        if (bmp == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color.Black, strokeWidth = 3.dp)
                Spacer(Modifier.height(12.dp))
                Text("Создаём QR-код…", color = Color(0xFF555555), fontSize = 14.sp)
            }
        } else {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "QR",
                modifier = Modifier.fillMaxSize().padding(10.dp)
            )
        }
    }
}

@Composable
fun ErrorBox(text: String) {
    Text(
        text,
        color = Danger,
        fontSize = 14.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Round))
            .background(DangerBg)
            .padding(12.dp)
    )
}

@Composable
fun EmptyState(title: String, hint: String) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(hint, color = TextHint, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

// =====================================================================
//  Диалоги, меню и редакторы
// =====================================================================

@Composable
fun MenuRow(text: String, color: Color = TextMain, icon: MI? = null, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, color = color, fontSize = 15.sp) },
        leadingIcon = if (icon != null) ({ AppIcon(icon, color) }) else null,
        onClick = onClick
    )
}

/** Отступ вместо линии между группами пунктов меню. */
@Composable
fun MenuDivider() {
    Spacer(Modifier.height(4.dp))
}

/** Единое выпадающее меню в стиле приложения. */
@Composable
fun AppMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(Round)
    MaterialTheme(shapes = MaterialTheme.shapes.copy(extraSmall = shape)) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            modifier = modifier.widthIn(min = 200.dp).background(Bar).border(1.dp, LineColor, shape),
            content = content
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bar,
        shape = RoundedCornerShape(Round),
        title = { Text(title, color = TextMain) },
        text = { Text(text, color = TextHint) },
        confirmButton = {
            TextButton(onClick = { onConfirm(); onDismiss() }) { Text(confirm, color = Danger) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Blue) } }
    )
}

/** Диалог с одним текстовым полем. */
@Composable
fun TextInputDialog(
    title: String,
    initial: String,
    placeholder: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
    maxLen: Int = 40,
    extra: @Composable ColumnScope.(set: (String) -> Unit) -> Unit = {}
) {
    var v by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bar,
        shape = RoundedCornerShape(Round),
        title = { Text(title, color = TextMain) },
        text = {
            Column {
                TextField(
                    value = v,
                    onValueChange = { v = it.take(maxLen) },
                    singleLine = true,
                    shape = RoundedCornerShape(Round),
                    placeholder = { Text(placeholder, color = TextHint) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = DarkPanel,
                        unfocusedContainerColor = DarkPanel,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Blue,
                        focusedTextColor = TextMain,
                        unfocusedTextColor = TextMain
                    )
                )
                Spacer(Modifier.height(10.dp))
                extra { v = it }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(v.trim()); onDismiss() }) { Text("Готово", color = Blue) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Blue) } }
    )
}

/** Картинка-фон чата с учётом настроек. */
@Composable
fun BgImageLayer(
    bitmap: androidx.compose.ui.graphics.ImageBitmap,
    p: P2PManager.BgParams,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    Box(modifier.clipToBounds()) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .then(if (p.blur) Modifier.blur(14.dp, BlurredEdgeTreatment.Rectangle) else Modifier)
                .graphicsLayer {
                    scaleX = p.zoom * (if (p.flipH) -1f else 1f)
                    scaleY = p.zoom * (if (p.flipV) -1f else 1f)
                    rotationZ = p.rot.toFloat()
                    translationX = p.offX * size.width / 2f
                    translationY = p.offY * size.height / 2f
                    alpha = p.alpha
                }
        )
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = p.dim)))
    }
}

// =====================================================================
//  Эмодзи-статусы: мелкие эмодзи вразброс на фоне острова
// =====================================================================

private class Spot(val x: Float, val y: Float, val s: Int, val a: Float, val r: Float)

private val Spots = listOf(
    Spot(0.04f, 0.05f, 14, 0.50f, -15f), Spot(0.16f, 0.30f, 10, 0.40f, 10f),
    Spot(0.07f, 0.62f, 18, 0.55f, 20f), Spot(0.19f, 0.86f, 12, 0.40f, -10f),
    Spot(0.33f, 0.08f, 11, 0.45f, 8f), Spot(0.30f, 0.55f, 9, 0.30f, 0f),
    Spot(0.38f, 0.90f, 15, 0.50f, -20f), Spot(0.62f, 0.06f, 16, 0.50f, 12f),
    Spot(0.66f, 0.58f, 9, 0.30f, -5f), Spot(0.60f, 0.88f, 11, 0.45f, 18f),
    Spot(0.80f, 0.12f, 12, 0.45f, -12f), Spot(0.88f, 0.34f, 18, 0.55f, 15f),
    Spot(0.78f, 0.66f, 10, 0.40f, -8f), Spot(0.90f, 0.84f, 14, 0.50f, 6f),
    Spot(0.93f, 0.03f, 10, 0.40f, -18f), Spot(0.48f, 0.30f, 8, 0.25f, 0f)
)

@Composable
fun StatusScatter(emoji: String, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.clipToBounds()) {
        for (s in Spots) {
            Text(
                emoji,
                fontSize = s.s.sp,
                modifier = Modifier
                    .offset(x = maxWidth * s.x, y = maxHeight * s.y)
                    .graphicsLayer { alpha = s.a; rotationZ = s.r }
            )
        }
    }
}

// =====================================================================
//  Ссылки на соцсети
// =====================================================================

val LinkNetworks = listOf("YouTube", "Discord", "VK", "Telegram", "Instagram", "TikTok", "GitHub", "Twitch", "Другое")

private fun linkUrl(net: String, v: String): String? {
    val t = v.trim()
    if (t.startsWith("http://") || t.startsWith("https://")) return t
    val h = t.trimStart('@')
    return when (net) {
        "Telegram" -> "https://t.me/$h"
        "VK" -> "https://vk.com/$h"
        "YouTube" -> "https://youtube.com/@$h"
        "Instagram" -> "https://instagram.com/$h"
        "TikTok" -> "https://tiktok.com/@$h"
        "GitHub" -> "https://github.com/$h"
        "Twitch" -> "https://twitch.tv/$h"
        else -> null
    }
}

/** Строка ссылки вида «Сеть|значение» → открыть или скопировать. */
@Composable
fun LinkRows(links: List<String>, onRemove: ((Int) -> Unit)? = null) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    links.forEachIndexed { i, e ->
        val net = e.substringBefore('|')
        val v = e.substringAfter('|', "")
        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    val u = linkUrl(net, v)
                    if (u != null) {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(u)))
                        } catch (_: Exception) {
                            Toast.makeText(context, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        clipboard.setText(AnnotatedString(v))
                        Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
                    }
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(v, color = Blue, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(net, color = TextHint, fontSize = 12.sp)
            }
            if (onRemove != null) {
                BarButton({ onRemove(i) }) { AppIcon(MI.Close, Danger, 18.dp) }
            }
        }
    }
}

// =====================================================================
//  Экран блокировки паролем
// =====================================================================

@Composable
fun LockScreen(vm: P2PManager) {
    var pass by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Panel)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        MyAvatar(vm, 88)
        Spacer(Modifier.height(16.dp))
        Text("QRchat", color = TextMain, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        Text("Введите пароль", color = TextHint, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        PinDots(pass.length, error = wrong)
        Box(Modifier.height(32.dp), contentAlignment = Alignment.Center) {
            if (wrong) Text("Неверный пароль", color = Danger, fontSize = 13.sp)
        }
        Spacer(Modifier.weight(1f))
        PinPad(
            onDigit = {
                if (pass.length < 8) {
                    pass += it
                    wrong = false
                    vm.unlock(pass) // верный пароль открывает сразу
                }
            },
            onBackspace = {
                pass = pass.dropLast(1)
                wrong = false
            },
            onOk = {
                if (!vm.unlock(pass)) {
                    wrong = true
                    pass = ""
                }
            }
        )
    }
}

// =====================================================================
//  Обрезка аватарки (как в Telegram): двигайте и масштабируйте пальцами
// =====================================================================

@Composable
fun AvatarCropScreen(vm: P2PManager, src: Bitmap) {
    val img = remember(src) { src.asImageBitmap() }
    var p by remember { mutableStateOf(P2PManager.AvatarParams()) }

    Column(Modifier.fillMaxSize().background(Color.Black).statusBarsPadding().navigationBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BarButton({ vm.cancelAvatar() }) { BackArrow(Color.White) }
            Spacer(Modifier.width(4.dp))
            Text("Фото профиля", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        }

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clipToBounds()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoomChange, _ ->
                            val half = size.width / 2f
                            val z = (p.zoom * zoomChange).coerceIn(1f, 5f)
                            val lim = z - 1f
                            p = p.copy(
                                zoom = z,
                                offX = (p.offX + pan.x / half).coerceIn(-lim, lim),
                                offY = (p.offY + pan.y / half).coerceIn(-lim, lim)
                            )
                        }
                    }
            ) {
                Image(
                    bitmap = img,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = p.zoom * (if (p.flipH) -1f else 1f)
                            scaleY = p.zoom * (if (p.flipV) -1f else 1f)
                            rotationZ = p.rot.toFloat()
                            translationX = p.offX * size.width / 2f
                            translationY = p.offY * size.height / 2f
                        }
                )
                Canvas(
                    Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                ) {
                    val r = size.minDimension / 2f
                    drawRect(Color(0xAA000000))
                    drawCircle(Color.Transparent, radius = r, center = center, blendMode = BlendMode.Clear)
                    drawCircle(Color.White, radius = r, center = center, style = Stroke(1.5.dp.toPx()))
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { vm.cancelAvatar() }) { Text("Отмена", color = Color.White) }
            Spacer(Modifier.weight(1f))
            BarButton({ p = p.copy(rot = (p.rot + 90) % 360) }) {
                AppIcon(MI.Rotate, Color.White, 22.dp)
            }
            BarButton({ p = p.copy(flipH = !p.flipH) }) { MirrorIcon() }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { vm.commitAvatar(p) }) {
                Text("Готово", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// =====================================================================
//  Фон чата (как в Telegram): выбор → предпросмотр → «Применить»
// =====================================================================

private data class WallDraft(
    val image: Bitmap?,
    val color: Int,
    val params: P2PManager.BgParams
)

@Composable
fun WallpaperFlow(vm: P2PManager, chatId: String) {
    var draft by remember { mutableStateOf<WallDraft?>(null) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            vm.loadImage(uri, 1280) { b ->
                if (b != null) draft = WallDraft(b, -1, P2PManager.BgParams())
            }
        }
    }
    BackHandler(enabled = draft != null) { draft = null }

    val d = draft
    if (d == null) {
        WallpaperPicker(
            vm = vm,
            chatId = chatId,
            onGallery = { pick.launch("image/*") },
            onColor = { draft = WallDraft(null, it, P2PManager.BgParams()) },
            onClose = { vm.wallpaperChat = null }
        )
    } else {
        WallpaperPreview(
            vm = vm,
            chatId = chatId,
            d = d,
            onChange = { draft = it },
            onBack = { draft = null }
        )
    }
}

@Composable
private fun WallpaperPicker(
    vm: P2PManager,
    chatId: String,
    onGallery: () -> Unit,
    onColor: (Int) -> Unit,
    onClose: () -> Unit
) {
    val hasImage = vm.chatBgImage.containsKey(chatId)
    val cur = if (hasImage) -2 else vm.chatBg[chatId] ?: -1
    // -3 — «из галереи», -1 — стандартный, 0.. — цвета
    val items = listOf(-3, -1) + BgPalette.indices.toList()
    val global = chatId == P2PManager.GLOBAL_ID

    Box(Modifier.fillMaxSize().background(Panel)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(Modifier.height(barTopPad() - 12.dp))
            if (global) {
                Text(
                    "Эти обои будут во всех чатах, где вы не выбрали свои.",
                    color = TextHint, fontSize = 12.sp
                )
            }
            items.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { i ->
                        val sel = cur == i
                        Box(
                            Modifier
                                .weight(1f)
                                .aspectRatio(0.8f)
                                .clip(RoundedCornerShape(Round))
                                .background(
                                    when {
                                        i == -3 -> DarkPanel
                                        i < 0 -> Bg
                                        else -> BgPalette[i]
                                    }
                                )
                                .border(
                                    if (sel) 2.dp else 1.dp,
                                    if (sel) Blue else LineColor,
                                    RoundedCornerShape(Round)
                                )
                                .clickable { if (i == -3) onGallery() else onColor(i) },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                i == -3 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AppIcon(MI.Plus, Blue, 30.dp, 2.dp)
                                    Text("Из галереи", color = TextMain, fontSize = 13.sp)
                                }
                                i == -1 -> Text("Стандартный", color = TextHint, fontSize = 12.sp)
                                else -> {}
                            }
                            if (sel) {
                                Box(
                                    Modifier.align(Alignment.TopEnd).padding(6.dp).size(20.dp)
                                        .clip(CircleShape).background(Blue),
                                    contentAlignment = Alignment.Center
                                ) { AppIcon(MI.Check, OnAccent, 14.dp, 2.dp) }
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            if (hasImage) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Сейчас стоит ваше фото. Выберите другое или цвет.",
                    color = TextHint, fontSize = 12.sp
                )
            }
        }
        Box(Modifier.align(Alignment.TopCenter)) {
            TgBar(title = if (global) "Обои для всех чатов" else "Фон чата", onBack = onClose)
        }
    }
}

@Composable
private fun WallpaperPreview(
    vm: P2PManager,
    chatId: String,
    d: WallDraft,
    onChange: (WallDraft) -> Unit,
    onBack: () -> Unit
) {
    val img = remember(d.image) { d.image?.asImageBitmap() }
    val p = d.params
    val dNow by rememberUpdatedState(d)
    val r = vm.bubbleRadius.dp
    val sm = minOf(3.dp, r)

    Column(Modifier.fillMaxSize().background(Panel)) {
        TgBar(title = "Предпросмотр", onBack = onBack)

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(if (d.color < 0) Bg else BgPalette[d.color])
                .clipToBounds()
                .pointerInput(img) {
                    if (img != null) {
                        detectTransformGestures { _, pan, zoomChange, _ ->
                            val cur = dNow
                            val q = cur.params
                            val z = (q.zoom * zoomChange).coerceIn(1f, 5f)
                            val lim = z - 1f
                            onChange(
                                cur.copy(
                                    params = q.copy(
                                        zoom = z,
                                        offX = (q.offX + pan.x / (size.width / 2f)).coerceIn(-lim, lim),
                                        offY = (q.offY + pan.y / (size.height / 2f)).coerceIn(-lim, lim)
                                    )
                                )
                            )
                        }
                    }
                }
        ) {
            if (img != null) BgImageLayer(img, p)
            Column(
                Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Row(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier.clip(RoundedCornerShape(r, r, r, sm)).background(InBubble)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) { Text("Так будет выглядеть фон", color = TextMain, fontSize = vm.fontSize.sp) }
                }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        Modifier.clip(RoundedCornerShape(r, r, sm, r)).background(OutBubble)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) { Text("Отлично!", color = TextMain, fontSize = vm.fontSize.sp) }
                }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier.clip(RoundedCornerShape(r, r, r, sm)).background(InBubble)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) { Text("Двигайте и масштабируйте фото пальцами", color = TextMain, fontSize = vm.fontSize.sp) }
                }
            }
        }

        Column(Modifier.fillMaxWidth().background(Bar).navigationBarsPadding().padding(12.dp)) {
            if (img != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Затемнение", color = TextMain, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text("${(p.dim * 100).toInt()}%", color = TextHint, fontSize = 13.sp)
                }
                SlimSlider(p.dim, 0f..0.8f) { onChange(d.copy(params = p.copy(dim = it))) }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tile("Размытие", if (p.blur) Blue else TextHint, 44.dp) {
                        onChange(d.copy(params = p.copy(blur = !p.blur)))
                    }
                    Tile("Повернуть", Blue, 44.dp) {
                        onChange(d.copy(params = p.copy(rot = (p.rot + 90) % 360)))
                    }
                    Tile("Зеркало", Blue, 44.dp) {
                        onChange(d.copy(params = p.copy(flipH = !p.flipH)))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            BlueButton("Применить фон") {
                if (d.image != null) vm.applyBgImage(chatId, d.image, d.params)
                else vm.setBg(chatId, d.color)
                vm.wallpaperChat = null
            }
        }
    }
}

// =====================================================================
//  Приложение
// =====================================================================

@Composable
fun App(vm: P2PManager) {
    // цвет значков статус-бара зависит от темы
    val rootView = LocalView.current
    SideEffect {
        val w = (rootView.context as? Activity)?.window
        if (w != null) {
            WindowCompat.getInsetsController(w, rootView).apply {
                isAppearanceLightStatusBars = Th.isLight
                isAppearanceLightNavigationBars = Th.isLight
            }
        }
    }

    if (vm.locked) {
        LockScreen(vm)
        return
    }

    val context = LocalContext.current
    var scanning by remember { mutableStateOf(false) }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            vm.error = null
            scanning = true
        } else {
            vm.error = "Нужен доступ к камере, чтобы сканировать QR"
        }
    }

    fun startScan() {
        val has = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (has) {
            vm.error = null
            scanning = true
        } else permission.launch(Manifest.permission.CAMERA)
    }

    BackHandler(
        enabled = scanning || vm.avatarViewer != null || vm.step != P2PManager.Step.MAIN || vm.pendingAvatar != null ||
                vm.wallpaperChat != null || vm.profilePage != null
    ) {
        when {
            scanning -> scanning = false
            vm.pendingAvatar != null -> vm.cancelAvatar()
            vm.avatarViewer != null -> vm.avatarViewer = null
            vm.wallpaperChat != null -> vm.wallpaperChat = null
            vm.step == P2PManager.Step.MAIN && vm.profilePage != null -> vm.profileBack()
            vm.step == P2PManager.Step.CHAT && vm.showPeer -> vm.showPeer = false
            vm.step == P2PManager.Step.CHAT -> vm.leaveChat()
            else -> vm.reset()
        }
    }

    if (scanning) {
        ScannerScreen(
            onResult = { code ->
                scanning = false
                vm.onScanned(code)
            },
            onClose = { scanning = false }
        )
        return
    }

    val cropSrc = vm.pendingAvatar
    if (cropSrc != null) {
        AvatarCropScreen(vm, cropSrc)
        return
    }
    vm.avatarViewer?.let { i ->
        AvatarViewer(vm, i) { vm.avatarViewer = null }
        return
    }
    val wallChat = vm.wallpaperChat
    if (wallChat != null) {
        WallpaperFlow(vm, wallChat)
        return
    }

    val screen = when (vm.step) {
        P2PManager.Step.MAIN -> vm.profilePage ?: "main"
        P2PManager.Step.SHOW_ANSWER -> "answer"
        P2PManager.Step.CHAT -> if (vm.showPeer) "peer" else "chat"
    }
    Box(Modifier.fillMaxSize().background(Panel)) {
        Crossfade(targetState = screen, animationSpec = tween(160), label = "screen") { k ->
            when (k) {
                "main" -> MainScreen(vm, onScan = { startScan() })
                "answer" -> AnswerScreen(vm)
                "peer" -> PeerScreen(vm)
                "chat" -> ChatScreen(vm)
                else -> ProfilePageScreen(vm, k)
            }
        }
        NewYearLayer(vm.showGarland, vm.showSnow)
    }
}

// =====================================================================
//  Главный экран с плавающей нижней панелью
// =====================================================================

@Composable
fun MainScreen(vm: P2PManager, onScan: () -> Unit) {
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var byMsg by remember { mutableStateOf(false) }

    fun closeSearch() {
        searching = false
        query = ""
        byMsg = false
    }

    BackHandler(enabled = searching) { closeSearch() }

    val top = barTopPad() + if (searching) 44.dp else 0.dp
    val bottom = if (searching) WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 8.dp
    else barBottomPad()

    // плашки лежат поверх содержимого: в промежутках у краёв экрана ничего нет, список едет под ними
    Box(Modifier.fillMaxSize().imePadding()) {
        Crossfade(targetState = vm.tab, animationSpec = tween(180), label = "tab") { t ->
            when (t) {
                P2PManager.Tab.QR -> QrTab(vm, onScan, top, bottom)
                P2PManager.Tab.CHATS -> ChatsTab(vm, query, byMsg, top, bottom)
                P2PManager.Tab.PROFILE -> ProfileTab(vm, top, bottom)
            }
        }

        Box(Modifier.align(Alignment.TopCenter)) {
            if (searching) {
                Column {
                    SearchBar(query, { query = it }, onClose = { closeSearch() })
                    Row(
                        Modifier.padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Chip("Чаты", !byMsg) { byMsg = false }
                        Chip("Сообщения", byMsg) { byMsg = true }
                    }
                }
            } else {
                TgBar(
                    title = if (vm.tab == P2PManager.Tab.PROFILE) "Профиль" else "QRchat",
                    bold = vm.tab != P2PManager.Tab.PROFILE,
                    bgEmoji = vm.myBgEmoji,
                    actions = {
                        BarButton({
                            vm.tab = P2PManager.Tab.CHATS
                            searching = true
                        }) { SearchIcon() }
                        BarButton({
                            if (vm.hasPassword) vm.lockNow()
                            else {
                                // пароль ещё не задан — ведём в настройки, чтобы его поставить
                                vm.tab = P2PManager.Tab.PROFILE
                                vm.profilePage = "privacy"
                            }
                        }) { AppIcon(MI.Lock, On) }
                    }
                )
            }
        }

        if (!searching) {
            Box(Modifier.align(Alignment.BottomCenter)) {
                BottomBar(vm) {
                    closeSearch()
                    vm.tab = it
                }
            }
        }
    }
}

/** Нижняя панель: сплошная, в одном стиле с верхними плашками. */
@Composable
fun BottomBar(vm: P2PManager, onSelect: (P2PManager.Tab) -> Unit) {
    val tab = vm.tab
    val shape = RoundedCornerShape(Round)
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(shape)
                .background(Bar)
                .border(1.dp, LineColor, shape),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomItem("QR-код", tab == P2PManager.Tab.QR, { onSelect(P2PManager.Tab.QR) }) { QrIcon(it) }
            BottomItem("Чаты", tab == P2PManager.Tab.CHATS, { onSelect(P2PManager.Tab.CHATS) }) { ChatIcon(it) }
            BottomItem("Профиль", tab == P2PManager.Tab.PROFILE, { onSelect(P2PManager.Tab.PROFILE) }) { c ->
                Box(
                    Modifier
                        .size(24.dp)
                        .border(1.5.dp, if (tab == P2PManager.Tab.PROFILE) c else Color.Transparent, avShape(24))
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) { MyAvatar(vm, 19) }
            }
        }
    }
}

@Composable
fun RowScope.BottomItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit
) {
    val color by animateColorAsState(if (selected) Blue else TextHint, tween(160), label = "tabColor")
    val bgc by animateColorAsState(
        if (selected) Blue.copy(alpha = 0.16f) else Color.Transparent, tween(160), label = "tabBg"
    )
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(4.dp)
            .clip(RoundedCornerShape(Round))
            .background(bgc)
            .bounceClick(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.height(24.dp), contentAlignment = Alignment.Center) { icon(color) }
        Spacer(Modifier.height(2.dp))
        Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

// =====================================================================
//  Вкладка «QR-код»
// =====================================================================

@Composable
private fun RowScope.ActionButton(text: String, filled: Boolean, icon: MI, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Round)
    Row(
        Modifier
            .weight(1f)
            .height(46.dp)
            .clip(shape)
            .background(if (filled) Blue else DarkPanel)
            .bounceClick(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(icon, if (filled) OnAccent else Blue, 18.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            text, color = if (filled) OnAccent else Blue,
            fontSize = 14.sp, fontWeight = FontWeight.Medium
        )
    }
}

/** Карточка с вашим именем и QR-кодом. */
@Composable
private fun QrCard(vm: P2PManager, hint: String, content: @Composable ColumnScope.() -> Unit = {}) {
    Island {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MyAvatar(vm, 40)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        (vm.myName + " " + vm.mySurname).trim().ifBlank { "Без имени" },
                        color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(if (vm.qr == null) "Создаём код…" else hint, color = TextHint, fontSize = 12.sp)
                }
                if (vm.myStatus.isNotBlank()) Text(vm.myStatus, fontSize = 22.sp)
            }
            Spacer(Modifier.height(14.dp))
            QrView(vm)
            vm.error?.let {
                Spacer(Modifier.height(12.dp))
                ErrorBox(it)
            }
            content()
        }
    }
}

@Composable
fun QrTab(vm: P2PManager, onScan: () -> Unit, top: Dp, bottom: Dp) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(top))
        QrCard(vm, if (vm.pairing) "Соединяем…" else "Шаг 1 — покажите код другу") {
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("Сканировать", true, MI.Qr) { onScan() }
                ActionButton("Обновить", false, MI.Rotate) { vm.startHost() }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("Копировать", false, MI.Copy) {
                    val code = vm.qrText
                    if (code != null) {
                        clipboard.setText(AnnotatedString(code))
                        Toast.makeText(context, "Код скопирован", Toast.LENGTH_SHORT).show()
                    } else Toast.makeText(context, "Код ещё создаётся", Toast.LENGTH_SHORT).show()
                }
                ActionButton("Вставить", false, MI.Plus) {
                    val t = clipboard.getText()?.text?.trim().orEmpty()
                    if (t.isEmpty()) Toast.makeText(context, "Буфер обмена пуст", Toast.LENGTH_SHORT).show()
                    else vm.onScanned(t)
                }
            }
        }
        Island {
            if (vm.pairing) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = Blue, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Соединяем…", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "Ответ принят, чат откроется сам. Если не откроется за полминуты, код создастся заново.",
                            color = TextHint, fontSize = 12.sp
                        )
                    }
                }
                ActionRow("Начать заново", color = Blue) { vm.startHost() }
            } else {
                SectionHeader("Как подключиться")
                HowStep("1", "Вы показываете этот QR другу")
                HowStep("2", "Друг нажимает «Сканировать» — у него появится ответный QR")
                HowStep("3", "Вы нажимаете «Сканировать» и сканируете его ответ — чат откроется у обоих")
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(bottom))
    }
}

@Composable
private fun HowStep(num: String, text: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(Blue),
            contentAlignment = Alignment.Center
        ) { Text(num, color = OnAccent, fontSize = 14.sp, fontWeight = FontWeight.Medium) }
        Spacer(Modifier.width(14.dp))
        Text(text, color = TextMain, fontSize = 15.sp)
    }
}

@Composable
fun AnswerScreen(vm: P2PManager) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            Spacer(Modifier.height(barTopPad()))
            QrCard(vm, "Шаг 2 — покажите этот код") {
                Spacer(Modifier.height(14.dp))
                Text(
                    "Теперь на телефоне того, кто показал вам первый QR, нажмите «Сканировать» и наведите камеру сюда. Чат откроется сам. Не открылся за полминуты — «Начать заново».",
                    color = TextHint, fontSize = 13.sp, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionButton("Начать заново", false, MI.Rotate) { vm.reset() }
                    ActionButton("Копировать код", false, MI.Copy) {
                        val code = vm.qrText
                        if (code != null) {
                            clipboard.setText(AnnotatedString(code))
                            Toast.makeText(context, "Код скопирован", Toast.LENGTH_SHORT).show()
                        } else Toast.makeText(context, "Код ещё создаётся", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Box(Modifier.align(Alignment.TopCenter)) {
            TgBar(title = "Ответ на QR", subtitle = "покажите код другу", onBack = { vm.reset() })
        }
    }
}

// =====================================================================
//  Вкладка «Чаты» (поиск по именам или по сообщениям, свайпы, архив)
// =====================================================================

private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
private val dateFormat = SimpleDateFormat("dd.MM", Locale.getDefault())

private fun timeLabel(ts: Long): String {
    if (ts == 0L) return ""
    val now = Calendar.getInstance()
    val t = Calendar.getInstance().apply { timeInMillis = ts }
    val same = now.get(Calendar.YEAR) == t.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == t.get(Calendar.DAY_OF_YEAR)
    return if (same) timeFormat.format(Date(ts)) else dateFormat.format(Date(ts))
}

private fun swipeLabel(a: String) = when (a) {
    "archive" -> "Архив"
    "mute" -> "Звук"
    "pin" -> "Закрепить"
    "delete" -> "Удалить"
    else -> "Нет"
}

/** Строка списка со свайпом влево/вправо: действия берутся из настроек. */
@Composable
fun SwipeRow(left: String, right: String, onAction: (String) -> Unit, content: @Composable () -> Unit) {
    var drag by remember { mutableStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val shown by animateFloatAsState(drag, if (dragging) snap<Float>() else spring<Float>(), label = "swipe")
    val haptic = LocalHapticFeedback.current
    Box(Modifier.fillMaxWidth()) {
        val act = if (shown < 0) left else right
        if (shown != 0f && act != "none") {
            Box(
                Modifier.matchParentSize().background(DarkPanel).padding(horizontal = 20.dp),
                contentAlignment = if (shown < 0) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Text(swipeLabel(act), color = if (act == "delete") Danger else TextMain, fontSize = 13.sp)
            }
        }
        Box(
            Modifier
                .graphicsLayer { translationX = shown }
                .background(Panel)
                .pointerInput(left, right) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = {
                            val a = if (drag < -120f) left else if (drag > 120f) right else "none"
                            dragging = false
                            drag = 0f
                            if (a != "none") {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onAction(a)
                            }
                        },
                        onDragCancel = { dragging = false; drag = 0f }
                    ) { _, dx ->
                        val nd = (drag + dx).coerceIn(-200f, 200f)
                        if (nd == 0f || (nd < 0 && left != "none") || (nd > 0 && right != "none")) drag = nd
                    }
                }
        ) { content() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatsTab(vm: P2PManager, query: String, byMsg: Boolean, top: Dp, bottom: Dp) {
    val q = query.trim().lowercase().removePrefix("#")
    var toDelete by remember { mutableStateOf<P2PManager.ChatItem?>(null) }
    var toClear by remember { mutableStateOf<P2PManager.ChatItem?>(null) }
    var menuFor by remember { mutableStateOf<String?>(null) }
    var showArchive by remember { mutableStateOf(false) }
    val archivedCount = vm.chats.count { it.archived }

    fun runSwipe(a: String, c: P2PManager.ChatItem) {
        when (a) {
            "archive" -> vm.toggleArchive(c.id)
            "mute" -> if (c.id != P2PManager.SAVED_ID) vm.toggleMute(c.id)
            "pin" -> vm.toggleChatPin(c.id)
            "delete" -> if (c.id != P2PManager.SAVED_ID) toDelete = c
        }
    }

    val list = vm.chats
        .sortedWith(
            compareByDescending<P2PManager.ChatItem> { it.id == P2PManager.SAVED_ID }
                .thenByDescending { it.pinned }
                .thenByDescending { it.messages.lastOrNull()?.time ?: 0L }
        )
        .filter { c -> q.isNotEmpty() || c.archived == showArchive }
        .filter { c ->
            q.isEmpty() ||
                    if (byMsg) c.messages.any { it.text.lowercase().contains(q) || it.tag?.lowercase()?.contains(q) == true }
                    else c.title.lowercase().contains(q) || c.name.lowercase().contains(q)
        }

    val archiveShown = q.isEmpty() && (archivedCount > 0 || showArchive)

    when {
        list.isEmpty() && !archiveShown -> EmptyState(
            "Ничего не найдено",
            "Поиск работает по именам или по сообщениям и тегам ваших чатов"
        )
        else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = top, bottom = bottom)) {
            if (archiveShown) {
                item {
                    Island {
                        ActionRow(
                            if (showArchive) "← К чатам" else "Архив",
                            if (showArchive) null else "Чатов: $archivedCount",
                            color = Blue
                        ) { showArchive = !showArchive }
                    }
                }
            }
            if (q.isEmpty() && !showArchive && vm.chats.none { it.id != P2PManager.SAVED_ID }) {
                item {
                    Island {
                        Column(
                            Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AppIcon(MI.Qr, Blue, 36.dp, 2.dp)
                            Spacer(Modifier.height(10.dp))
                            Text("Пока нет собеседников", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Обменяйтесь QR-кодами с другом — чат появится здесь.",
                                color = TextHint, fontSize = 13.sp, textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(14.dp))
                            BlueButton("Начать чат") { vm.tab = P2PManager.Tab.QR }
                        }
                    }
                }
            }
            items(list, key = { it.id }) { c ->
                val msgHit = if (q.isNotEmpty() && byMsg)
                    c.messages.lastOrNull { it.text.lowercase().contains(q) || it.tag?.lowercase()?.contains(q) == true } else null
                val shown = msgHit ?: c.messages.lastOrNull()
                val isSaved = c.id == P2PManager.SAVED_ID
                val preview = shown?.let { (if (it.mine) "Вы: " else "") + it.text }
                    ?: if (isSaved) "Сохраняйте сюда заметки" else "Нет сообщений"
                SwipeRow(vm.swipeLeft, vm.swipeRight, { runSwipe(it, c) }) {
                    Box {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { vm.openChat(c.id) },
                                    onLongClick = { if (c.id != P2PManager.SAVED_ID) menuFor = c.id }
                                )
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                if (isSaved) SavedAvatar(50) else Avatar(c.title, 50)
                                if (vm.liveChatId == c.id && vm.connected) {
                                    Box(
                                        Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(15.dp)
                                            .clip(CircleShape)
                                            .background(Panel)
                                            .padding(2.5.dp)
                                            .clip(CircleShape)
                                            .background(OnlineGreen)
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        c.title, color = TextMain, fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium, maxLines = 1,
                                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (c.status.isNotBlank()) {
                                        Spacer(Modifier.width(4.dp))
                                        Text(c.status, fontSize = 14.sp)
                                    }
                                    if (c.tag.isNotBlank()) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            c.tag, color = Blue, fontSize = 11.sp, maxLines = 1,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(Round))
                                                .background(DarkPanel)
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                    if (vm.isMuted(c.id)) {
                                        Spacer(Modifier.width(6.dp))
                                        MutedIcon()
                                    }
                                    if (c.pinned) {
                                        Spacer(Modifier.width(6.dp))
                                        Text("📌", fontSize = 12.sp)
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                val draft = drafts[c.id].orEmpty()
                                if (draft.isNotBlank() && q.isEmpty()) {
                                    Row {
                                        Text("Черновик: ", color = Danger, fontSize = 14.sp, maxLines = 1)
                                        Text(
                                            draft, color = TextHint, fontSize = 14.sp,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                } else Text(
                                    preview, color = TextHint, fontSize = 14.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(timeLabel(shown?.time ?: 0L), color = TextHint, fontSize = 12.sp)
                        }
                        AppMenu(
                            expanded = menuFor == c.id,
                            onDismissRequest = { menuFor = null }
                        ) {
                            val muted = vm.isMuted(c.id)
                            MenuRow(
                                if (c.pinned) "Открепить чат" else "Закрепить чат",
                                icon = if (c.pinned) MI.Unpin else MI.Pin
                            ) { vm.toggleChatPin(c.id); menuFor = null }
                            MenuRow(if (c.archived) "Из архива" else "В архив", icon = MI.Data) {
                                vm.toggleArchive(c.id); menuFor = null
                            }
                            MenuRow(
                                if (muted) "Включить уведомления" else "Отключить уведомления",
                                icon = if (muted) MI.Bell else MI.BellOff
                            ) { vm.toggleMute(c.id); menuFor = null }
                            MenuRow(if (c.blocked) "Разблокировать" else "Заблокировать", icon = MI.Block) {
                                vm.toggleBlock(c.id); menuFor = null
                            }
                            MenuDivider()
                            MenuRow("Очистить историю", Danger, MI.Clear) { toClear = c; menuFor = null }
                            MenuRow("Удалить чат", Danger, MI.Delete) { toDelete = c; menuFor = null }
                        }
                    }
                }
                Separator(inset = 78)
            }
        }
    }

    toClear?.let { c ->
        ConfirmDialog(
            title = "Очистить историю?",
            text = "Все сообщения с «${c.title}» будут удалены с этого телефона.",
            confirm = "Очистить",
            onConfirm = { vm.clearHistory(c.id) },
            onDismiss = { toClear = null }
        )
    }

    toDelete?.let { c ->
        ConfirmDialog(
            title = "Удалить чат?",
            text = "История переписки с «${c.title}» будет удалена с этого телефона.",
            confirm = "Удалить",
            onConfirm = { vm.deleteChat(c.id) },
            onDismiss = { toDelete = null }
        )
    }
}

// =====================================================================
//  Вкладка «Профиль»: острова
// =====================================================================

@Composable
private fun PreviewBubble(vm: P2PManager, text: String, mine: Boolean) {
    val r = vm.bubbleRadius.dp
    val sm = minOf(3.dp, r)
    val shape = if (mine) RoundedCornerShape(r, r, sm, r) else RoundedCornerShape(r, r, r, sm)
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        Box(
            Modifier
                .clip(shape)
                .background(if (mine) OutBubble else InBubble)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) { Text(text, color = TextMain, fontSize = vm.fontSize.sp) }
    }
}

/** Пункт настроек: нейтральная плашка под значком, без цветных квадратов. */
@Composable
private fun SettingsRow(
    title: String,
    subtitle: String? = null,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(DarkPanel),
            contentAlignment = Alignment.Center
        ) { icon() }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextMain, fontSize = 16.sp)
            if (subtitle != null) Text(subtitle, color = TextHint, fontSize = 12.sp)
        }
        Text("›", color = TextHint, fontSize = 22.sp)
    }
}

/** Группа настроек: заголовок над плашкой, плашка-остров и пояснение под ней. */
@Composable
fun Group(title: String? = null, hint: String? = null, content: @Composable ColumnScope.() -> Unit) {
    if (title != null) {
        Text(
            title.uppercase(), color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 28.dp, end = 16.dp, top = 14.dp, bottom = 2.dp)
        )
    }
    Island(content)
    if (hint != null) {
        Text(
            hint, color = TextHint, fontSize = 12.sp,
            modifier = Modifier.padding(start = 28.dp, end = 24.dp, top = 2.dp, bottom = 4.dp)
        )
    }
}

/** Поле ввода внутри плашки: маленькая подпись и текст без рамки. */
@Composable
fun SettingsField(
    label: String,
    value: String,
    placeholder: String,
    singleLine: Boolean = true,
    onChange: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(label, color = TextHint, fontSize = 12.sp)
        Spacer(Modifier.height(2.dp))
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else 4,
            textStyle = TextStyle(color = TextMain, fontSize = 16.sp),
            cursorBrush = SolidColor(Blue),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) Text(placeholder, color = TextHint, fontSize = 16.sp)
                    inner()
                }
            }
        )
    }
}

/** Имя и эмодзи-статус сразу после него (как в Telegram). */
@Composable
fun NameWithStatus(name: String, status: String, size: Int, color: Color = TextMain) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Text(
            name, color = color, fontWeight = FontWeight.Bold, fontSize = size.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
        )
        if (status.isNotBlank()) {
            Spacer(Modifier.width(6.dp))
            Text(status, fontSize = (size + 2).sp)
        }
    }
}

@Composable
fun TagBadge(text: String) {
    Text(
        text, color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(Round))
            .background(DarkPanel)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

// =====================================================================
//  Аватарки: несколько, анимация, эмодзи, встроенная галерея
// =====================================================================

/** Своя аватарка: у больших размеров проигрывает анимацию. */
@Composable
fun MyAvatar(vm: P2PManager, size: Int) {
    val frames = vm.myAvatarFrames
    if (size >= 80 && frames.size > 1) {
        var i by remember(frames) { mutableStateOf(0) }
        val fps = vm.myAvatarFps
        LaunchedEffect(frames, fps) {
            val d = 1000L / fps.coerceIn(2, 24)
            while (true) { delay(d); i = (i + 1) % frames.size }
        }
        Avatar(vm.myName, size, frames[i.coerceAtMost(frames.lastIndex)])
    } else Avatar(vm.myName, size, vm.myAvatar)
}

/** Системный выбор фото: на Android 13+ открывается снизу на пол-экрана и раскрывается на весь, разрешения не нужны. */
class PickPhotos : ActivityResultContract<Int, List<android.net.Uri>>() {
    override fun createIntent(context: Context, input: Int): Intent {
        val max = input.coerceAtLeast(1)
        val mimes = arrayOf("image/*", "video/*")
        return if (Build.VERSION.SDK_INT >= 33) {
            Intent(MediaStore.ACTION_PICK_IMAGES).setType("image/*").apply {
                putExtra(Intent.EXTRA_MIME_TYPES, mimes)
                if (max > 1) putExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, max.coerceAtMost(MediaStore.getPickImagesMaxLimit()))
            }
        } else {
            Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*").apply {
                putExtra(Intent.EXTRA_MIME_TYPES, mimes)
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, max > 1)
            }
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): List<android.net.Uri> {
        if (resultCode != Activity.RESULT_OK || intent == null) return emptyList()
        val out = ArrayList<android.net.Uri>()
        intent.clipData?.let { c -> for (i in 0 until c.itemCount) c.getItemAt(i).uri?.let { out.add(it) } }
        if (out.isEmpty()) intent.data?.let { out.add(it) }
        return out
    }
}

/** Круглая аватарка профиля: листается свайпом, по нажатию открывается просмотр с зумом. */
@Composable
private fun ProfileAvatar(vm: P2PManager) {
    val n = vm.avatars.size
    fun go(d: Int) { if (n > 1) vm.selectAvatar((vm.avatarIdx + d + n) % n) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(96.dp).clip(CircleShape)
                .pointerInput(n) { detectTapGestures { if (n > 0) vm.avatarViewer = vm.avatarIdx } }
                .pointerInput(n) {
                    var acc = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { acc = 0f },
                        onDragEnd = { if (acc < -60f) go(1) else if (acc > 60f) go(-1) }
                    ) { _, dx -> acc += dx }
                }
        ) { MyAvatar(vm, 96) }
        if (n > 1) {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (k in 0 until n) {
                    Box(
                        Modifier.size(if (k == vm.avatarIdx) 7.dp else 5.dp).clip(CircleShape)
                            .background(if (k == vm.avatarIdx) Blue else TextHint)
                    )
                }
            }
        }
    }
}

/** Просмотр аватарок: зум щипком и двойным нажатием, листание прошлых (не удалённых) аватарок. */
@Composable
fun AvatarViewer(vm: P2PManager, start: Int, onClose: () -> Unit) {
    val n = vm.avatars.size
    var idx by remember { mutableStateOf(start.coerceIn(0, maxOf(0, n - 1))) }
    var scale by remember { mutableStateOf(1f) }
    var off by remember { mutableStateOf(Offset.Zero) }
    var swipeAcc by remember { mutableStateOf(0f) }
    var swiped by remember { mutableStateOf(false) }
    LaunchedEffect(n) { if (n == 0) onClose() }
    BackHandler { onClose() }
    if (n == 0) return
    idx = idx.coerceIn(0, n - 1)
    val item = vm.avatars[idx]
    val frames by produceState<List<Bitmap>>(listOfNotNull(vm.avatarThumbs[item.id]), item.id) {
        val f = withContext(Dispatchers.IO) { vm.loadAvatarFrames(item) }
        if (f.isNotEmpty()) value = f
    }
    var fi by remember(item.id) { mutableStateOf(0) }
    LaunchedEffect(frames, item.id) {
        if (frames.size > 1) {
            val d = 1000L / item.fps.coerceIn(2, 24)
            while (true) { delay(d); fi = (fi + 1) % frames.size }
        }
    }
    fun go(d: Int) {
        idx = (idx + d + n) % n
        scale = 1f; off = Offset.Zero
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    swiped = false; swipeAcc = 0f
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = {
                    if (scale > 1f) { scale = 1f; off = Offset.Zero } else scale = 2.5f
                })
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 5f)
                    if (scale > 1.02f) {
                        off += pan
                    } else {
                        off = Offset.Zero
                        swipeAcc += pan.x
                        if (!swiped && n > 1 && kotlin.math.abs(swipeAcc) > 120f) {
                            swiped = true
                            go(if (swipeAcc < 0) 1 else -1)
                        }
                    }
                }
            }
    ) {
        val bmp = frames.getOrNull(fi.coerceAtMost(frames.lastIndex.coerceAtLeast(0)))
        if (bmp != null) {
            Image(
                bmp.asImageBitmap(), null,
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = scale; scaleY = scale; translationX = off.x; translationY = off.y
                },
                contentScale = ContentScale.Fit
            )
        }
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${idx + 1} / $n", color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
            if (idx == vm.avatarIdx) Text("Текущая", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            else Text(
                "Сделать текущей", color = Color.White, fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(Round)).background(Color.White.copy(alpha = 0.18f))
                    .clickable { vm.selectAvatar(idx) }.padding(horizontal = 12.dp, vertical = 6.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "✕", color = Color.White, fontSize = 20.sp,
                modifier = Modifier.clip(CircleShape).clickable { onClose() }.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        if (n > 1) {
            Row(
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                vm.avatars.forEachIndexed { i, a ->
                    val b = vm.avatarThumbs[a.id]
                    Box(
                        Modifier.size(44.dp).clip(CircleShape)
                            .border(if (i == idx) 2.dp else 1.dp, if (i == idx) Color.White else Color.White.copy(alpha = 0.3f), CircleShape)
                            .clickable { idx = i; scale = 1f; off = Offset.Zero }
                    ) {
                        if (b != null) Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                }
            }
        }
    }
}

/** Состояние меню текста: что умеет выделение (копировать, вставить, ...). */
private class TbState(
    val rect: Rect,
    val copy: (() -> Unit)?,
    val paste: (() -> Unit)?,
    val cut: (() -> Unit)?,
    val selectAll: (() -> Unit)?
)

/** Заменяет системную панель Android: сама ничего не рисует, только запоминает действия для нашей панели. */
private class AppToolbar : TextToolbar {
    var st by mutableStateOf<TbState?>(null)
    /** Выделение в поле ввода чата — там вместо всплывающей панели работает панель над полем. */
    var inputActive by mutableStateOf(false)
    override val status: TextToolbarStatus
        get() = if (st != null) TextToolbarStatus.Shown else TextToolbarStatus.Hidden

    override fun hide() { st = null }

    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) {
        st = TbState(rect, onCopyRequested, onPasteRequested, onCutRequested, onSelectAllRequested)
    }
}

/** Небольшая панель над выделенным текстом вне поля ввода (например, в сообщениях). */
@Composable
private fun AppToolbarPopup(tb: AppToolbar) {
    val st = tb.st ?: return
    if (tb.inputActive) return
    val shape = RoundedCornerShape(Round)
    val provider = remember(st.rect) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect, windowSize: IntSize,
                layoutDirection: LayoutDirection, popupContentSize: IntSize
            ): IntOffset {
                var y = st.rect.top.toInt() - popupContentSize.height - 12
                if (y < 0) y = st.rect.bottom.toInt() + 36
                val maxX = (windowSize.width - popupContentSize.width - 8).coerceAtLeast(8)
                val x = (st.rect.center.x.toInt() - popupContentSize.width / 2).coerceIn(8, maxX)
                return IntOffset(x, y)
            }
        }
    }
    Popup(popupPositionProvider = provider, properties = PopupProperties(focusable = false)) {
        Row(
            Modifier.widthIn(max = 340.dp).clip(shape).background(Bar).border(1.dp, LineColor, shape)
                .horizontalScroll(rememberScrollState())
        ) {
            st.cut?.let { c -> TbButton("Вырезать") { c(); tb.hide() } }
            st.copy?.let { c -> TbButton("Копировать") { c(); tb.hide() } }
            st.paste?.let { c -> TbButton("Вставить") { c(); tb.hide() } }
            st.selectAll?.let { c -> TbButton("Выделить всё") { c() } }
        }
    }
}

/** Наша панель над полем ввода: вырезать, копировать, вставить и форматирование (вместо системной панели Android). */
@Composable
private fun FmtBar(tb: AppToolbar, canFormat: Boolean, onFormat: (String) -> Unit) {
    val st = tb.st ?: return
    val shape = RoundedCornerShape(Round)
    Row(
        Modifier.fillMaxWidth().padding(bottom = 6.dp).clip(shape).background(Bar)
            .border(1.dp, LineColor, shape).horizontalScroll(rememberScrollState())
    ) {
        st.cut?.let { c -> TbButton("Вырезать") { c(); tb.hide() } }
        st.copy?.let { c -> TbButton("Копировать") { c(); tb.hide() } }
        st.paste?.let { c -> TbButton("Вставить") { c(); tb.hide() } }
        st.selectAll?.let { c -> TbButton("Выделить всё") { c() } }
        if (canFormat) {
            for ((k, label) in FmtMenuItems) {
                val style = when (k) {
                    "b" -> TextStyle(fontWeight = FontWeight.Bold)
                    "i" -> TextStyle(fontStyle = FontStyle.Italic)
                    "m" -> TextStyle(fontFamily = FontFamily.Monospace)
                    "s" -> TextStyle(textDecoration = TextDecoration.LineThrough)
                    "u" -> TextStyle(textDecoration = TextDecoration.Underline)
                    "sp" -> TextStyle(background = TextMain.copy(alpha = 0.2f))
                    else -> TextStyle()
                }
                TbButton(label, Modifier, style) { onFormat(k) }
            }
        }
    }
}

// ----- Эмодзи-статус и фоновое эмодзи: отдельные настройки на весь экран -----

/** Все эмодзи, которые умеет рисовать это устройство. */
private fun allEmojiList(): List<String> {
    val ranges = listOf(
        0x1F600..0x1F64F, 0x1F300..0x1F5FF, 0x1F680..0x1F6FF, 0x1F900..0x1F9FF,
        0x1FA70..0x1FAFF, 0x2600..0x26FF, 0x2700..0x27BF
    )
    val p = android.graphics.Paint()
    val out = ArrayList<String>()
    for (r in ranges) for (cp in r) {
        val e = String(Character.toChars(cp))
        if (p.hasGlyph(e)) out.add(e)
    }
    return out
}

@Composable
private fun EmojiSettingPage(vm: P2PManager, background: Boolean) {
    val cur = if (background) vm.myBgEmoji else vm.myStatus
    val all by produceState<List<String>>(StatusEmojis) {
        value = withContext(Dispatchers.Default) { (StatusEmojis + allEmojiList()).distinct() }
    }
    val name = (vm.myName + " " + vm.mySurname).trim().ifBlank { "Без имени" }
    fun set(e: String) { if (background) vm.saveBgEmoji(e) else vm.saveStatus(e) }
    Box(Modifier.fillMaxSize().background(Panel)) {
        Column(Modifier.fillMaxSize()) {
            // верхняя половина: как это будет выглядеть
            Box(
                Modifier.weight(1f).fillMaxWidth()
                    .padding(top = barTopPad(), start = 16.dp, end = 16.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(Round)).background(DarkPanel)) {
                    if (vm.myBgEmoji.isNotBlank()) StatusScatter(vm.myBgEmoji, Modifier.matchParentSize())
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.size(110.dp)) {
                            Box(Modifier.fillMaxSize().clip(CircleShape)) { MyAvatar(vm, 110) }
                            if (vm.myStatus.isNotBlank()) {
                                Text(
                                    vm.myStatus, fontSize = 28.sp,
                                    modifier = Modifier.align(Alignment.BottomEnd).clip(CircleShape)
                                        .background(Bar).border(1.dp, LineColor, CircleShape).padding(5.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        NameWithStatus(name, vm.myStatus, 22)
                        if (cur.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Убрать", color = Danger, fontSize = 14.sp,
                                modifier = Modifier.clip(RoundedCornerShape(Round)).clickable { set("") }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
            // нижняя половина: все эмодзи
            LazyVerticalGrid(
                columns = GridCells.Adaptive(46.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 24.dp)
            ) {
                gridItems(all) { e ->
                    Box(
                        Modifier.aspectRatio(1f).clip(RoundedCornerShape(Round))
                            .background(if (e == cur) Blue.copy(alpha = 0.3f) else Color.Transparent)
                            .clickable { set(if (e == cur) "" else e) },
                        contentAlignment = Alignment.Center
                    ) { Text(e, fontSize = 24.sp) }
                }
            }
        }
        Box(Modifier.align(Alignment.TopCenter)) {
            TgBar(title = if (background) "Фоновое эмодзи" else "Эмодзи-статус", onBack = { vm.profileBack() })
        }
    }
}

@Composable
fun ProfileTab(vm: P2PManager, top: Dp, bottom: Dp) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(top))

        // остров 1: аватар, имя, фамилия, тег и две кнопки; фоновый эмодзи рассыпан узором
        run {
            Box(Modifier.fillMaxWidth()) {
                if (vm.myBgEmoji.isNotBlank()) StatusScatter(vm.myBgEmoji, Modifier.matchParentSize())
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ProfileAvatar(vm)
                    Spacer(Modifier.height(10.dp))
                    NameWithStatus((vm.myName + " " + vm.mySurname).trim().ifBlank { "Без имени" }, vm.myStatus, 22)
                    if (vm.myTag.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        TagBadge(vm.myTag)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Tile("Изменить", Blue, 44.dp) { vm.profilePage = "account" }
                        Tile("Настройки", Blue, 44.dp) { vm.profilePage = "settings" }
                    }
                }
            }
        }

        // остров 2: о себе, псевдоним, дата рождения, соцсети
        Island {
            InfoRow(
                "О себе", vm.myBio.ifBlank { "Не указано" },
                if (vm.myBio.isBlank()) TextHint else TextMain
            )
            Separator()
            InfoRow(
                "Псевдоним", vm.myPseudo.ifBlank { "Не указан" },
                if (vm.myPseudo.isBlank()) TextHint else TextMain
            )
            Separator()
            InfoRow(
                "Дата рождения", vm.myBirth.ifBlank { "Не указана" },
                if (vm.myBirth.isBlank()) TextHint else TextMain
            )
            if (vm.myLinks.isNotEmpty()) {
                Separator()
                LinkRows(vm.myLinks.toList())
            }
        }

        Text(
            "QRchat 0.8\nСоединение напрямую между телефонами (WebRTC).\nСообщения не проходят через сервер, история хранится только на вашем телефоне.",
            color = TextHint, fontSize = 12.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(24.dp)
        )
        Spacer(Modifier.height(bottom))
    }
}

@Composable
private fun SettingsHubPage(vm: P2PManager) {
    Island {
        Row(
            Modifier.fillMaxWidth().clickable { vm.profilePage = "account" }.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyAvatar(vm, 54)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    (vm.myName + " " + vm.mySurname).trim().ifBlank { "Без имени" },
                    color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    vm.myBio.ifBlank { "Изменить профиль" }, color = TextHint, fontSize = 13.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Text("›", color = TextHint, fontSize = 22.sp)
        }
    }
    Group {
        SettingsRow("Настройки чатов", "Текст, пузыри, обои, жесты", { ChatIcon(TextMain) }) {
            vm.profilePage = "chats"
        }
        Separator(60)
        SettingsRow("Тема оформления", "Готовые темы и свои цвета", { AppIcon(MI.Palette, TextMain, 18.dp) }) {
            vm.profilePage = "theme"
        }
    }
    Group {
        SettingsRow("Уведомления", "Вибрация и звук", { BellGlyph() }) {
            vm.profilePage = "notify"
        }
        Separator(60)
        SettingsRow("Конфиденциальность", "Пароль, видимость, автоудаление", { LockGlyph() }) {
            vm.profilePage = "privacy"
        }
    }
    Group {
        SettingsRow("Данные и память", "Память, копия, очистка, сброс", { DataGlyph() }) {
            vm.profilePage = "data"
        }
        Separator(60)
        SettingsRow("Соединение", "STUN-сервер", { LinkGlyph() }) {
            vm.profilePage = "conn"
        }
    }
    Text(
        "QRchat 0.8 · соединение напрямую между телефонами, история хранится только у вас.",
        color = TextHint, fontSize = 12.sp, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(24.dp)
    )
}

@Composable
fun ProfilePageScreen(vm: P2PManager, page: String) {
    if (page == "emoji_status" || page == "emoji_bg") {
        EmojiSettingPage(vm, page == "emoji_bg")
        return
    }
    val title = when (page) {
        "account" -> "Изменить профиль"
        "settings" -> "Настройки"
        "chats" -> "Настройки чатов"
        "theme" -> "Тема оформления"
        "notify" -> "Уведомления"
        "privacy" -> "Конфиденциальность"
        "blacklist" -> "Чёрный список"
        "data" -> "Данные и память"
        else -> "Соединение"
    }
    Box(Modifier.fillMaxSize().background(Panel)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            Spacer(Modifier.height(barTopPad()))
            when (page) {
                "account" -> AccountPage(vm)
                "settings" -> SettingsHubPage(vm)
                "chats" -> ChatSettingsPage(vm)
                "theme" -> ThemePage(vm)
                "notify" -> NotifyPage(vm)
                "privacy" -> PrivacyPage(vm)
                "blacklist" -> BlacklistPage(vm)
                "data" -> DataPage(vm)
                else -> ConnPage(vm)
            }
            Spacer(Modifier.height(24.dp))
        }
        Box(Modifier.align(Alignment.TopCenter)) { TgBar(title = title, onBack = { vm.profileBack() }) }
    }
}

private val StatusEmojis = listOf(
    "😀", "😎", "🔥", "💻", "🎧", "📚", "🎮", "🚀", "🌙", "☕", "🎵", "❤️",
    "✨", "🍀", "🐱", "🌊", "⚡", "🎯", "🧠", "🌈", "🍕", "🏔️", "🎨", "🛠️"
)

private val TagPresets = listOf("админ", "главный", "друг", "босс", "новичок", "VIP")

@Composable
private fun LinkDialog(onAdd: (String) -> Unit, onDismiss: () -> Unit) {
    var net by remember { mutableStateOf("Telegram") }
    var v by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bar,
        shape = RoundedCornerShape(Round),
        title = { Text("Ссылка на соцсеть", color = TextMain) },
        text = {
            Column {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LinkNetworks.forEach { n -> Chip(n, n == net) { net = n } }
                }
                Spacer(Modifier.height(10.dp))
                TextField(
                    value = v,
                    onValueChange = { v = it.take(100) },
                    singleLine = true,
                    shape = RoundedCornerShape(Round),
                    placeholder = { Text("@ник или ссылка", color = TextHint) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = DarkPanel,
                        unfocusedContainerColor = DarkPanel,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Blue,
                        focusedTextColor = TextMain,
                        unfocusedTextColor = TextMain
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (v.isNotBlank()) onAdd(net + "|" + v.trim())
                onDismiss()
            }) { Text("Добавить", color = Blue) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Blue) } }
    )
}

/** Сетка эмодзи для выбора статуса или фона. */
@Composable
private fun EmojiGrid(current: String, onPick: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        StatusEmojis.chunked(8).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                row.forEach { e ->
                    val sel = current == e
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(Round))
                            .background(if (sel) Blue.copy(alpha = 0.3f) else Color.Transparent)
                            .clickable { onPick(if (sel) "" else e) },
                        contentAlignment = Alignment.Center
                    ) { Text(e, fontSize = 20.sp) }
                }
                repeat(8 - row.size) { Spacer(Modifier.size(38.dp)) }
            }
        }
    }
}

@Composable
private fun AccountPage(vm: P2PManager) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(vm.myName) }
    var surname by remember { mutableStateOf(vm.mySurname) }
    var pseudo by remember { mutableStateOf(vm.myPseudo) }
    var bio by remember { mutableStateOf(vm.myBio) }
    var tag by remember { mutableStateOf(vm.myTag) }
    var greeting by remember { mutableStateOf(vm.myGreeting) }
    var linkDialog by remember { mutableStateOf(false) }
    val pick = rememberLauncherForActivityResult(PickPhotos()) { uris -> vm.pickAvatars(uris) }

    fun pickDate() {
        val cal = Calendar.getInstance()
        var yy = cal.get(Calendar.YEAR) - 20
        var mm = cal.get(Calendar.MONTH)
        var dd = cal.get(Calendar.DAY_OF_MONTH)
        val parts = vm.myBirth.split(".")
        if (parts.size == 3) {
            try {
                dd = parts[0].toInt()
                mm = parts[1].toInt() - 1
                yy = parts[2].toInt()
            } catch (_: Exception) {
            }
        }
        val dlg = android.app.DatePickerDialog(
            context,
            android.R.style.Theme_DeviceDefault_Dialog_Alert,
            { _, y, m, d -> vm.saveBirth("%02d.%02d.%04d".format(d, m + 1, y)) },
            yy, mm, dd
        )
        dlg.datePicker.maxDate = System.currentTimeMillis()
        dlg.show()
    }

    Island {
        Column(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.clip(CircleShape).clickable {
                    if (vm.avatars.isNotEmpty()) vm.avatarViewer = vm.avatarIdx else pick.launch(10)
                }
            ) {
                MyAvatar(vm, 104)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (vm.avatars.isEmpty()) "Нажмите, чтобы выбрать фото" else "Нажмите на фото, чтобы открыть",
                color = TextHint, fontSize = 12.sp
            )
        }
        if (vm.avatars.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                vm.avatars.forEachIndexed { i, a ->
                    val b = vm.avatarThumbs[a.id]
                    Box(Modifier.size(64.dp)) {
                        Box(
                            Modifier.fillMaxSize().padding(top = 4.dp, end = 4.dp).clip(CircleShape)
                                .border(if (i == vm.avatarIdx) 2.dp else 1.dp, if (i == vm.avatarIdx) Blue else LineColor, CircleShape)
                                .clickable { vm.selectAvatar(i) }
                        ) {
                            if (b != null) Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            else Avatar(name, 54, null)
                        }
                        Box(
                            Modifier.align(Alignment.TopEnd).size(20.dp).clip(CircleShape).background(Danger)
                                .clickable { vm.removeAvatarAt(i) },
                            contentAlignment = Alignment.Center
                        ) { AppIcon(MI.Close, Color.White, 11.dp, 2.dp) }
                    }
                }
            }
        }
        Separator()
        ActionRow("Добавить фото, GIF или видео", "Можно выбрать сразу несколько", color = Blue) {
            pick.launch((10 - vm.avatars.size).coerceAtLeast(1))
        }
        if (vm.avatars.isNotEmpty()) {
            Separator()
            ActionRow("Удалить текущее фото", color = Danger) { vm.removeAvatar() }
        }
    }

    Group(
        "Основное",
        "Псевдоним видят только те, кто только что отсканировал ваш QR и ещё не нажал «Доверять». После доверия они увидят настоящее имя."
    ) {
        SettingsField("Имя", name, "Ваше имя") {
            name = it.take(30)
            vm.saveName(name.trim().ifBlank { "Я" })
        }
        Separator()
        SettingsField("Фамилия (необязательно)", surname, "Ваша фамилия") {
            surname = it.take(30)
            vm.saveSurname(surname.trim())
        }
        Separator()
        SettingsField("Псевдоним (необязательно)", pseudo, "Как вас увидят, пока не доверяют") {
            pseudo = it.take(30)
            vm.savePseudo(pseudo.trim())
        }
    }

    Group("О себе", "${bio.length}/120") {
        SettingsField("Описание (необязательно)", bio, "Коротко о себе", singleLine = false) {
            bio = it.take(120)
            vm.saveBio(bio.trim())
        }
    }

    Group("Дата рождения") {
        ActionRow(
            if (vm.myBirth.isBlank()) "Выбрать дату" else vm.myBirth,
            if (vm.myBirth.isBlank()) "Необязательно" else "Нажмите, чтобы изменить",
            color = if (vm.myBirth.isBlank()) Blue else TextMain
        ) { pickDate() }
        if (vm.myBirth.isNotBlank()) {
            Separator()
            ActionRow("Удалить дату", color = Danger) { vm.saveBirth("") }
        }
    }

    Group("Тег") {
        SettingsField("Свой тег", tag, "Например, «главный»") {
            tag = it.take(20)
            vm.saveTag(tag.trim())
        }
    }

    Group("Эмодзи") {
        ActionRow("Эмодзи-статус", if (vm.myStatus.isBlank()) "Не выбран" else vm.myStatus, color = Blue) { vm.profilePage = "emoji_status" }
        Separator()
        ActionRow("Фоновое эмодзи", if (vm.myBgEmoji.isBlank()) "Не выбрано" else vm.myBgEmoji, color = Blue) { vm.profilePage = "emoji_bg" }
    }

    Group("Соцсети") {
        LinkRows(vm.myLinks.toList()) { vm.removeLink(it) }
        if (vm.myLinks.isNotEmpty()) Separator()
        ActionRow("Добавить ссылку", "YouTube, Discord, VK, Telegram и другие", color = Blue) { linkDialog = true }
    }

    Group("Приветствие", "Если заполнено, оно уйдёт само, когда откроется новый чат.") {
        SettingsField("Первое сообщение (необязательно)", greeting, "Привет! Рад знакомству") {
            greeting = it.take(200)
            vm.saveGreeting(greeting.trim())
        }
    }

    if (linkDialog) LinkDialog(onAdd = { vm.addLink(it) }, onDismiss = { linkDialog = false })
}

@Composable
private fun SwipeChips(cur: String, onPick: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf("none", "archive", "mute", "pin", "delete").forEach { a ->
            Chip(swipeLabel(a), cur == a) { onPick(a) }
        }
    }
}

@Composable
private fun ChatSettingsPage(vm: P2PManager) {
    Group("Вид сообщений") {
        Column(
            Modifier.fillMaxWidth().background(Bg).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PreviewBubble(vm, "Привет! Как дела?", false)
            PreviewBubble(vm, "Отлично, спасибо", true)
        }
        Spacer(Modifier.height(6.dp))
        SliderRow("Размер текста", "${vm.fontSize}", vm.fontSize.toFloat(), 12f..24f, steps = 11) {
            vm.updateFont(it.toInt())
        }
        SliderRow("Скругление пузырей", "${vm.bubbleRadius}", vm.bubbleRadius.toFloat(), 4f..24f, steps = 19) {
            vm.updateRadius(it.toInt())
        }
        Spacer(Modifier.height(6.dp))
    }
    Group("Быстрая реакция", "Двойное касание по сообщению и первая в меню.") {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReactEmojis.forEach { e ->
                Text(
                    e, fontSize = 22.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(Round))
                        .background(if (vm.quickReact == e) Blue.copy(alpha = 0.3f) else Color.Transparent)
                        .clickable { vm.updateQuickReact(e) }
                        .padding(8.dp)
                )
            }
        }
    }
    Group("Свайп влево", "Действие в списке чатов.") {
        SwipeChips(vm.swipeLeft) { vm.updateSwipe(true, it) }
    }
    Group("Свайп вправо") {
        SwipeChips(vm.swipeRight) { vm.updateSwipe(false, it) }
    }
    Group("Обои", "Общие обои не затрагивают чаты, где вы выбрали свой фон.") {
        ActionRow("Обои для всех чатов", color = Blue) { vm.wallpaperChat = P2PManager.GLOBAL_ID }
        if (vm.chatBg.containsKey(P2PManager.GLOBAL_ID) || vm.chatBgImage.containsKey(P2PManager.GLOBAL_ID)) {
            Separator()
            ActionRow("Сбросить общие обои", color = Danger) { vm.setBg(P2PManager.GLOBAL_ID, -1) }
        }
    }
    Group("Чат") {
        SwitchRow("Не гасить экран", "Пока открыт чат", vm.keepScreenOn) { vm.updateKeepScreenOn(it) }
        Separator()
        SwitchRow("Время сообщений", "Часы и минуты в пузыре", vm.showTime) { vm.updateShowTime(it) }
    }
}

@Composable
private fun ColorDialog(
    title: String,
    initial: Color,
    onPick: (Color) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var r by remember { mutableStateOf(initial.red) }
    var g by remember { mutableStateOf(initial.green) }
    var b by remember { mutableStateOf(initial.blue) }
    val cur = Color(r, g, b)
    val quick = listOf(
        0xFF000000, 0xFF161616, 0xFF262626, 0xFF3A3A3A, 0xFF666666, 0xFF9A9A9A,
        0xFFBDBDBD, 0xFFE4E4E4, 0xFFFFFFFF, 0xFF4C9DFF, 0xFF4ADE80, 0xFFFF6B6B
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bar,
        shape = RoundedCornerShape(Round),
        title = { Text(title, color = TextMain, fontSize = 17.sp) },
        text = {
            Column {
                Box(
                    Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(Round)).background(cur)
                        .border(1.dp, LineColor, RoundedCornerShape(Round))
                )
                Spacer(Modifier.height(6.dp))
                SliderRow("Красный", "${(r * 255).toInt()}", r, 0f..1f) { r = it }
                SliderRow("Зелёный", "${(g * 255).toInt()}", g, 0f..1f) { g = it }
                SliderRow("Синий", "${(b * 255).toInt()}", b, 0f..1f) { b = it }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    quick.forEach { q ->
                        val c = Color(q)
                        Box(
                            Modifier.size(28.dp).clip(CircleShape).background(c)
                                .border(1.dp, LineColor, CircleShape)
                                .clickable { r = c.red; g = c.green; b = c.blue }
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onPick(cur); onDismiss() }) { Text("Применить", color = Blue) } },
        dismissButton = {
            Row {
                TextButton(onClick = { onReset(); onDismiss() }) { Text("Сбросить", color = Danger) }
                TextButton(onClick = onDismiss) { Text("Отмена", color = Blue) }
            }
        }
    )
}

@Composable
private fun ThemePage(vm: P2PManager) {
    var editKey by remember { mutableStateOf<String?>(null) }

    Group("Готовые темы") {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ThemePresets.forEachIndexed { i, t ->
                val sel = Th.preset == i && Th.ov.isEmpty()
                val shape = RoundedCornerShape(Round)
                Column(
                    Modifier.clickable { Th.preset = i; Th.ov.clear(); saveTh(vm) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .size(width = 84.dp, height = 64.dp)
                            .clip(shape)
                            .background(Color(t.v[0]))
                            .border(if (sel) 2.dp else 1.dp, if (sel) Blue else LineColor, shape)
                    ) {
                        Box(
                            Modifier.align(Alignment.TopCenter).padding(6.dp).fillMaxWidth().height(12.dp)
                                .clip(RoundedCornerShape(6.dp)).background(Color(t.v[2]))
                        )
                        Box(
                            Modifier.align(Alignment.BottomStart).padding(6.dp).size(width = 34.dp, height = 14.dp)
                                .clip(RoundedCornerShape(6.dp)).background(Color(t.v[4]))
                        )
                        Box(
                            Modifier.align(Alignment.CenterEnd).padding(6.dp).size(width = 34.dp, height = 14.dp)
                                .clip(RoundedCornerShape(6.dp)).background(Color(t.v[5]))
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(t.name, color = if (sel) Blue else TextHint, fontSize = 12.sp)
                }
            }
        }
    }

    Group("Форма") {
        Spacer(Modifier.height(6.dp))
        SliderRow("Скругление панелей и кнопок", "${Th.round}", Th.round.toFloat(), 0f..28f, steps = 27) {
            Th.round = it.toInt()
            saveTh(vm)
        }
        Spacer(Modifier.height(6.dp))
    }

    Group("Новый год", "Украшения поверх всего интерфейса. Включаются отдельно.") {
        SwitchRow("Гирлянда", "Мигающие огоньки сверху экрана", vm.showGarland) { vm.updateGarland(it) }
        Separator()
        SwitchRow("Снег", "Падающие снежинки", vm.showSnow) { vm.updateSnow(it) }
    }

    Group("Цвет каждого элемента") {
        ThKeys.forEachIndexed { i, (k, label) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { editKey = k }
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(28.dp).clip(CircleShape).background(Th.c(k))
                        .border(1.dp, LineColor, CircleShape)
                )
                Spacer(Modifier.width(14.dp))
                Text(label, color = TextMain, fontSize = 15.sp, modifier = Modifier.weight(1f))
                if (Th.ov.containsKey(k)) Text("изменён", color = Blue, fontSize = 12.sp)
            }
            if (i < ThKeys.lastIndex) Separator(58)
        }
    }

    Group {
        ActionRow("Сбросить свои правки", "Вернуться к выбранной теме", color = Danger) {
            Th.ov.clear()
            Th.round = 16
            saveTh(vm)
        }
    }

    editKey?.let { k ->
        ColorDialog(
            title = ThKeys.first { it.first == k }.second,
            initial = Th.c(k),
            onPick = { Th.set(k, it); saveTh(vm) },
            onReset = { Th.ov.remove(k); saveTh(vm) },
            onDismiss = { editKey = null }
        )
    }
}

@Composable
private fun NotifyPage(vm: P2PManager) {
    Group("Сообщения", "Уведомления можно отключить для отдельного чата в его меню.") {
        SwitchRow("Вибрация", "Отклик при новом сообщении", vm.vibrate) { vm.updateVibrate(it) }
        if (vm.muted.isNotEmpty()) {
            Separator()
            ActionRow(
                "Включить уведомления во всех чатах",
                "Сейчас отключены в ${vm.muted.size}",
                color = Blue
            ) { vm.unmuteAll() }
        }
    }
}

private enum class PassMode { SET, CHANGE, REMOVE }

/** Установка, смена и отключение пароля: полноэкранное окно. */
@Composable
private fun PasswordDialog(vm: P2PManager, mode: PassMode, onDismiss: () -> Unit) {
    // шаги: 0 — текущий пароль, 1 — новый, 2 — повтор нового
    val steps = buildList {
        if (mode != PassMode.SET) add(0)
        if (mode != PassMode.REMOVE) { add(1); add(2) }
    }
    var idx by remember { mutableStateOf(0) }
    var cur by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    val step = steps[idx]

    fun ok() {
        when (step) {
            0 -> if (!vm.checkPassword(cur)) {
                err = "Неверный пароль"; cur = ""
            } else if (mode == PassMode.REMOVE) {
                vm.removePassword(); onDismiss()
            } else { idx++; cur = ""; err = null }
            1 -> if (cur.length < 4) {
                err = "Минимум 4 цифры"
            } else { newPin = cur; cur = ""; idx++; err = null }
            else -> if (cur != newPin) {
                err = "Пароли не совпадают"; cur = ""
            } else { vm.setPassword(newPin); onDismiss() }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Panel)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth()) { BarButton(onDismiss) { BackArrow(TextMain) } }
            Spacer(Modifier.weight(1f))
            Text(
                when (mode) {
                    PassMode.SET -> "Установить пароль"
                    PassMode.CHANGE -> "Изменить пароль"
                    PassMode.REMOVE -> "Отключить пароль"
                },
                color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                when (step) {
                    0 -> "Введите текущий пароль"
                    1 -> "Придумайте пароль (4–8 цифр)"
                    else -> "Повторите пароль"
                },
                color = TextHint, fontSize = 14.sp
            )
            Spacer(Modifier.height(24.dp))
            PinDots(cur.length, error = err != null)
            Box(Modifier.height(32.dp), contentAlignment = Alignment.Center) {
                err?.let { Text(it, color = Danger, fontSize = 13.sp) }
            }
            Spacer(Modifier.weight(1f))
            PinPad(
                onDigit = { if (cur.length < 8) { cur += it; err = null } },
                onBackspace = { cur = cur.dropLast(1); err = null },
                onOk = { ok() }
            )
        }
    }
}

private fun autoDeleteLabel(h: Int) = when (h) {
    0 -> "Выключено"
    1 -> "Через 1 час"
    24 -> "Через 1 день"
    168 -> "Через 1 неделю"
    720 -> "Через 1 месяц"
    else -> "Через $h ч"
}

@Composable
private fun PrivacyPage(vm: P2PManager) {
    var dialog by remember { mutableStateOf<PassMode?>(null) }
    var autoDialog by remember { mutableStateOf(false) }
    val blockedCount = vm.chats.count { it.blocked }

    Group(
        "Безопасность",
        "Пароль — только цифры (4–8). Он спрашивается при запуске и когда приложение было свёрнуто дольше 30 секунд. " +
                "Если забудете пароль, придётся очистить данные приложения — история чатов пропадёт."
    ) {
        if (!vm.hasPassword) {
            ActionRow("Пароль на приложение", "Выключен", color = Blue) { dialog = PassMode.SET }
        } else {
            ActionRow("Изменить пароль", "Пароль включён", color = Blue) { dialog = PassMode.CHANGE }
            Separator()
            ActionRow("Заблокировать сейчас", color = Blue) { vm.lockNow() }
            Separator()
            ActionRow("Отключить пароль", color = Danger) { dialog = PassMode.REMOVE }
        }
    }

    Group("Что видят собеседники", "Изменения применятся при следующем соединении по QR.") {
        SwitchRow("Показывать, что я в сети", "Иначе будет «был(а) недавно»", vm.showOnline) { vm.updateShowOnline(it) }
        Separator()
        SwitchRow("Показывать дату рождения", "Только тем, кому вы доверяете", vm.showBirth) { vm.updateShowBirth(it) }
        Separator()
        SwitchRow("Показывать «О себе»", "Только тем, кому вы доверяете", vm.showBio) { vm.updateShowBio(it) }
    }

    Group(
        "Сообщения",
        "Старые сообщения удаляются с этого телефона. «Избранное» и закреплённые сообщения не трогаются."
    ) {
        ActionRow("Автоудаление сообщений", autoDeleteLabel(vm.autoDeleteHours), color = TextMain) { autoDialog = true }
    }

    Group("Контакты") {
        ActionRow(
            "Чёрный список",
            if (blockedCount == 0) "Пусто" else "Заблокировано: $blockedCount",
            color = TextMain
        ) { vm.profilePage = "blacklist" }
    }

    dialog?.let { PasswordDialog(vm, it) { dialog = null } }

    if (autoDialog) {
        AlertDialog(
            onDismissRequest = { autoDialog = false },
            containerColor = Bar,
            shape = RoundedCornerShape(Round),
            title = { Text("Автоудаление", color = TextMain) },
            text = {
                Column {
                    listOf(0, 1, 24, 168, 720).forEach { h ->
                        TextButton(
                            onClick = { vm.updateAutoDelete(h); autoDialog = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                autoDeleteLabel(h),
                                color = if (vm.autoDeleteHours == h) Blue else TextMain,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { autoDialog = false }) { Text("Отмена", color = Blue) } }
        )
    }
}

@Composable
private fun BlacklistPage(vm: P2PManager) {
    val blocked = vm.chats.filter { it.blocked }
    val others = vm.chats.filter { !it.blocked && it.id != P2PManager.SAVED_ID }
    var toBlock by remember { mutableStateOf<P2PManager.ChatItem?>(null) }

    Group("Заблокированные", "Заблокированные контакты не смогут вам писать.") {
        if (blocked.isEmpty()) {
            Text(
                "Список пуст", color = TextHint, fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
            )
        } else {
            blocked.forEachIndexed { i, c ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(c.title, 44)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            c.title, color = TextMain, fontSize = 16.sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text("Заблокирован", color = Danger, fontSize = 12.sp)
                    }
                    TextButton(onClick = { vm.toggleBlock(c.id) }) { Text("Разблокировать", color = Blue) }
                }
                if (i < blocked.lastIndex) Separator(74)
            }
        }
    }

    if (others.isNotEmpty()) {
        Group("Добавить из чатов") {
            others.forEachIndexed { i, c ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { toBlock = c }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(c.title, 44)
                    Spacer(Modifier.width(14.dp))
                    Text(
                        c.title, color = TextMain, fontSize = 16.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    Text("Заблокировать", color = Danger, fontSize = 13.sp)
                }
                if (i < others.lastIndex) Separator(74)
            }
        }
    }

    toBlock?.let { c ->
        ConfirmDialog(
            title = "Заблокировать контакт?",
            text = "Сообщения от «${c.title}» приходить не будут, и написать ему вы тоже не сможете, пока не разблокируете.",
            confirm = "Заблокировать",
            onConfirm = { vm.toggleBlock(c.id) },
            onDismiss = { toBlock = null }
        )
    }
}

private fun fmtSize(b: Long) = when {
    b >= 1_048_576 -> "%.1f МБ".format(b / 1_048_576.0)
    b >= 1024 -> "${b / 1024} КБ"
    else -> "$b Б"
}

/** Кольцевая диаграмма занятого места по категориям. */
@Composable
private fun StorageChart(stats: List<Pair<String, Long>>) {
    val total = stats.sumOf { it.second }.coerceAtLeast(1L)
    val shades = listOf(1f, 0.7f, 0.45f, 0.25f)
    val ink = TextMain
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(110.dp)) {
            val sw = 18.dp.toPx()
            val d = size.minDimension - sw
            var start = -90f
            stats.forEachIndexed { i, (_, v) ->
                val sweep = 360f * v / total
                if (sweep > 0f) {
                    drawArc(
                        ink.copy(alpha = shades[i % 4]), start, maxOf(sweep - 2f, 0.5f), false,
                        Offset(sw / 2, sw / 2), Size(d, d), style = Stroke(sw)
                    )
                }
                start += sweep
            }
        }
        Spacer(Modifier.width(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            stats.forEachIndexed { i, (n, v) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(ink.copy(alpha = shades[i % 4])))
                    Spacer(Modifier.width(8.dp))
                    Text(n, color = TextMain, fontSize = 14.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(fmtSize(v), color = TextHint, fontSize = 13.sp)
                }
            }
            Text("Всего: " + fmtSize(stats.sumOf { it.second }), color = TextHint, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DataPage(vm: P2PManager) {
    val context = LocalContext.current
    var confirmImport by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmClearAll by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(CreateJson()) { uri ->
        if (uri != null) {
            vm.exportBackup(uri) { ok ->
                Toast.makeText(
                    context,
                    if (ok) "Копия сохранена" else "Не удалось сохранить копию",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            vm.importBackup(uri) { ok ->
                if (ok) Th.load(vm.theme)
                Toast.makeText(
                    context,
                    if (ok) "Данные восстановлены" else "Не удалось прочитать файл",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Group("Используемая память") { StorageChart(remember { vm.storageStats() }) }

    Group("Резервная копия", "Копия пригодится, если очистить хранилище приложения.") {
        ActionRow("Сохранить копию", "Чаты и настройки в файл", color = Blue) {
            exportLauncher.launch("qrchat-backup.json")
        }
        Separator()
        ActionRow("Восстановить из копии", "Заменит текущие чаты и настройки", color = Blue) {
            confirmImport = true
        }
    }
    Group("Очистка") {
        ActionRow("Очистить историю всех чатов", color = Danger) { confirmClearAll = true }
        Separator()
        ActionRow("Сбросить настройки", "Внешний вид и параметры чата", color = Danger) { confirmReset = true }
    }

    if (confirmImport) {
        ConfirmDialog(
            title = "Восстановить из копии?",
            text = "Текущие чаты и настройки на этом телефоне будут заменены данными из файла.",
            confirm = "Выбрать файл",
            onConfirm = { importLauncher.launch("*/*") },
            onDismiss = { confirmImport = false }
        )
    }
    if (confirmClearAll) {
        ConfirmDialog(
            title = "Очистить все чаты?",
            text = "Все сообщения во всех чатах, включая «Избранное», будут удалены с этого телефона.",
            confirm = "Очистить",
            onConfirm = { vm.clearAllHistory() },
            onDismiss = { confirmClearAll = false }
        )
    }
    if (confirmReset) {
        ConfirmDialog(
            title = "Сбросить настройки?",
            text = "Тема, размер текста и параметры чата вернутся к стандартным.",
            confirm = "Сбросить",
            onConfirm = {
                vm.resetSettings()
                Th.load(vm.theme)
            },
            onDismiss = { confirmReset = false }
        )
    }
}

@Composable
private fun ConnPage(vm: P2PManager) {
    var stun by remember { mutableStateOf(vm.stunServer) }
    Group(
        "STUN-сервер",
        "Помогает телефонам найти друг друга через интернет. Изменения применятся при обновлении QR-кода."
    ) {
        SettingsField("Адрес", stun, P2PManager.DEFAULT_STUN) {
            stun = it.trim()
            vm.saveStun(stun)
        }
        Separator()
        ActionRow("Сбросить по умолчанию", color = Blue) {
            stun = P2PManager.DEFAULT_STUN
            vm.saveStun(stun)
        }
    }
    Group {
        ActionRow("Обновить QR-код", color = Blue) { vm.startHost() }
    }
}

// =====================================================================
//  Камера
// =====================================================================

@Composable
fun ScannerScreen(onResult: (String) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = (context as ComponentActivity).lifecycle
    var torch by remember { mutableStateOf(false) }
    var scannerView by remember { mutableStateOf<DecoratedBarcodeView?>(null) }
    var handled by remember { mutableStateOf(false) }

    DisposableEffect(scannerView) {
        val v = scannerView
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> v?.resume()
                Lifecycle.Event.ON_PAUSE -> v?.pause()
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        v?.resume()
        onDispose {
            lifecycle.removeObserver(observer)
            v?.pause()
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                DecoratedBarcodeView(ctx).apply {
                    this.barcodeView.decoderFactory =
                        DefaultDecoderFactory(listOf(BarcodeFormat.QR_CODE))
                    viewFinder.visibility = View.GONE
                    statusView.visibility = View.GONE
                    decodeContinuous(object : BarcodeCallback {
                        override fun barcodeResult(result: BarcodeResult?) {
                            val text = result?.text ?: return
                            if (!handled) {
                                handled = true
                                onResult(text)
                            }
                        }

                        override fun possibleResultPoints(resultPoints: MutableList<ResultPoint>?) {}
                    })
                    scannerView = this
                }
            }
        )

        val t by rememberInfiniteTransition(label = "scan").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
            label = "line"
        )

        Canvas(
            Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            val side = size.minDimension * 0.72f
            val topLeft = Offset(
                (size.width - side) / 2f,
                (size.height - side) / 2f - 40.dp.toPx()
            )
            drawRect(Color.Black)
            drawRoundRect(
                color = Color.Transparent,
                topLeft = topLeft,
                size = Size(side, side),
                cornerRadius = CornerRadius(16.dp.toPx()),
                blendMode = BlendMode.Clear
            )
            drawCornerBrackets(topLeft, side, 34.dp.toPx(), 4.dp.toPx(), Color.White)

            val inset = 14.dp.toPx()
            val y = topLeft.y + inset + (side - inset * 2) * t
            drawLine(
                color = Color.White,
                start = Offset(topLeft.x + inset, y),
                end = Offset(topLeft.x + side - inset, y),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(52.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BarButton(onClose) { BackArrow(Color.White) }
            Spacer(Modifier.width(4.dp))
            Text("Сканер", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 18.sp)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(Round))
                    .background(if (torch) Color.White else Color(0xFF1B1E24))
                    .clickable {
                        torch = !torch
                        if (torch) scannerView?.setTorchOn() else scannerView?.setTorchOff()
                    }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (torch) "Фонарик вкл" else "Фонарик",
                    color = if (torch) Color.Black else Color.White,
                    fontSize = 13.sp, fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.width(12.dp))
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(20.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Round))
                .background(Color(0xFF1B1E24))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Наведите камеру на QR-код", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                "Держите код в рамке — распознаем автоматически",
                color = Color(0xFF8B94A3), fontSize = 13.sp, textAlign = TextAlign.Center
            )
        }
    }
}

private fun DrawScope.drawCornerBrackets(
    topLeft: Offset, side: Float, len: Float, width: Float, color: Color
) {
    val l = topLeft.x
    val t = topLeft.y
    val r = l + side
    val b = t + side
    fun line(a: Offset, c: Offset) = drawLine(color, a, c, strokeWidth = width, cap = StrokeCap.Round)
    line(Offset(l, t + len), Offset(l, t)); line(Offset(l, t), Offset(l + len, t))
    line(Offset(r - len, t), Offset(r, t)); line(Offset(r, t), Offset(r, t + len))
    line(Offset(l, b - len), Offset(l, b)); line(Offset(l, b), Offset(l + len, b))
    line(Offset(r - len, b), Offset(r, b)); line(Offset(r, b), Offset(r, b - len))
}

// =====================================================================
//  Чат
// =====================================================================

private val longDateFormat = SimpleDateFormat("d MMMM", Locale.getDefault())

private fun dayLabel(ts: Long): String {
    fun same(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    val t = Calendar.getInstance().apply { timeInMillis = ts }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        same(today, t) -> "Сегодня"
        same(yesterday, t) -> "Вчера"
        else -> longDateFormat.format(Date(ts))
    }
}

/** Сообщения вперемешку с «разделителями дат». */
private fun buildRows(list: List<P2PManager.Msg>): List<Any> {
    val out = ArrayList<Any>()
    var last = ""
    for (m in list) {
        val d = dayLabel(m.time)
        if (d != last) { out.add(d); last = d }
        out.add(m)
    }
    return out
}

@Composable
private fun DateChip(label: String) {
    val shape = RoundedCornerShape(Round)
    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text(
            label, color = On, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(shape).background(Bar).border(1.dp, LineColor, shape)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/** Панель режима выбора сообщений. */
@Composable
fun SelectionBar(count: Int, onClose: () -> Unit, onCopy: () -> Unit, onForward: () -> Unit, onDelete: () -> Unit) {
    val shape = RoundedCornerShape(Round)
    Box(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(
            Modifier.fillMaxWidth().height(BarH).clip(shape).background(Bar).border(1.dp, LineColor, shape),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.width(2.dp))
            BarButton(onClose) { AppIcon(MI.Close, On) }
            Text(
                "Выбрано: $count", color = On, fontSize = 17.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).padding(start = 6.dp)
            )
            BarButton(onCopy) { AppIcon(MI.Copy, On) }
            BarButton(onForward) { AppIcon(MI.Forward, On) }
            BarButton(onDelete) { AppIcon(MI.Delete, Danger) }
            Spacer(Modifier.width(2.dp))
        }
    }
}

/** Быстрый набор в меню сообщения. */
private val CompactReacts = listOf("👍", "❤️", "😂", "😮", "😢", "🔥")

/** Полный набор реакций (раскрывается стрелкой в меню сообщения). */
private val ReactEmojis = listOf(
    "👍", "👎", "❤️", "🔥", "🥰", "👏", "😁", "🤔", "🤯", "😱", "🤬", "😢",
    "🎉", "🤩", "🤮", "💩", "🙏", "👌", "🕊", "🤡", "🥱", "🥴", "😍", "🐳",
    "🌚", "🌭", "💯", "🤣", "⚡", "🍌", "🏆", "💔", "🤨", "😐", "🍓", "🍾",
    "💋", "😈", "😴", "😭", "🤓", "👻", "👀", "🎃", "🙈", "😇", "😨", "🤝",
    "🤗", "🫡", "🎅", "🎄", "☃️", "💅", "🤪", "🗿", "🆒", "💘", "🙉", "🦄",
    "😘", "💊", "🙊", "😎", "👾", "🤷", "😡", "😮", "😂", "❄️", "🎁", "🥂",
    "⭐", "✨", "🎆", "🧦", "🦌", "🍪", "🔔", "🫶", "🤌", "💪", "🥳", "😅"
).distinct()
private val EffectEmojis = listOf("🎉", "🔥", "❤️", "👍", "😂", "🎈", "⭐")

@Composable
private fun ReactChip(e: String, mine: Boolean, onClick: (() -> Unit)?) {
    Text(
        e, fontSize = 13.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(Round))
            .background(if (mine) Blue.copy(alpha = 0.35f) else DarkPanel)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 6.dp, vertical = 1.dp)
    )
}

/** Эмодзи-эффект как в Telegram: большой эмодзи выскакивает из сообщения, вокруг разлетаются мелкие. */
@Composable
fun EffectOverlay(emoji: String, nonce: Long, origin: Offset?, onDone: () -> Unit) {
    val prog = remember(nonce) { Animatable(0f) }
    LaunchedEffect(nonce) {
        delay(120) // даём сообщению встать на место
        prog.animateTo(1f, tween(2200, easing = LinearEasing))
        onDone()
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val ox = origin?.x ?: with(density) { (maxWidth * 0.75f).toPx() }
        val oy = origin?.y ?: with(density) { (maxHeight * 0.8f).toPx() }
        val t = prog.value
        if (t > 0f) {
            // большой эмодзи: пружинистое появление, затем плавное исчезновение
            val pop = when {
                t < 0.12f -> t / 0.12f * 1.25f
                t < 0.2f -> 1.25f - (t - 0.12f) / 0.08f * 0.25f
                else -> 1f
            }
            val bigAlpha = if (t < 0.7f) 1f else ((1f - t) / 0.3f).coerceIn(0f, 1f)
            Text(
                emoji, fontSize = 72.sp,
                modifier = Modifier
                    .offset { IntOffset((ox - 36.dp.toPx()).toInt(), (oy - 44.dp.toPx() - t * 30.dp.toPx()).toInt()) }
                    .graphicsLayer { scaleX = pop; scaleY = pop; alpha = bigAlpha }
            )
            // мелкие: разлетаются от сообщения во все стороны
            for (i in 0 until 16) {
                val ang = (i * 360f / 16f + (i % 3) * 9f) * Math.PI.toFloat() / 180f
                val dist = (110 + (i * 37) % 170).dp
                val sz = 16 + (i * 11) % 18
                val d = (i % 4) * 0.04f
                val k = ((t - 0.06f - d) / 0.7f).coerceIn(0f, 1f)
                val ease = 1f - (1f - k) * (1f - k)
                val a = if (k <= 0f) 0f else if (k < 0.7f) 1f else (1f - k) / 0.3f
                Text(
                    emoji, fontSize = sz.sp,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (ox + cos(ang) * dist.toPx() * ease - sz.dp.toPx() / 2).toInt(),
                                (oy + sin(ang) * dist.toPx() * ease - sz.dp.toPx() / 2 + k * 20.dp.toPx()).toInt()
                            )
                        }
                        .graphicsLayer { alpha = a; rotationZ = ease * (if (i % 2 == 0) 40f else -40f) }
                )
            }
        }
    }
}

// =====================================================================
//  Форматирование текста (как в Telegram)
// =====================================================================

private fun parseHex(s: String): Color? =
    try { Color(android.graphics.Color.parseColor(s)) } catch (_: Exception) { null }

private fun colorHex(c: Color): String = String.format("#%06X", c.toArgb() and 0xFFFFFF)

/** Пропускает только безопасные схемы: http, https, mailto, tel. */
private fun safeUrl(raw: String): String? {
    var u = raw.trim()
    if (u.isEmpty() || u.length > 2000 || u.any { it.isWhitespace() }) return null
    if (!u.contains("://") && !u.startsWith("mailto:", true) && !u.startsWith("tel:", true)) u = "https://$u"
    val ok = listOf("http://", "https://", "mailto:", "tel:").any { u.startsWith(it, ignoreCase = true) }
    return if (ok) u else null
}

private fun openUrl(ctx: Context, raw: String) {
    val u = safeUrl(raw) ?: return
    try {
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW, android.net.Uri.parse(u)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
    }
}

/**
 * Собирает текст со стилями. [editing] = true — для поля ввода (спойлер только затемняется),
 * иначе спойлер скрыт, пока его не нажали.
 */
private fun buildFmtText(
    text: String,
    fmt: List<P2PManager.Fmt>,
    base: Color,
    accent: Color,
    tint: Color,
    hideSpoilers: Boolean,
    revealed: Set<Int>,
    editing: Boolean = false
): AnnotatedString {
    if (fmt.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        // спойлеры добавляем последними, чтобы они перекрывали остальные стили
        val order = fmt.withIndex().sortedBy { if (it.value.type == "sp") 1 else 0 }
        for ((idx, f) in order) {
            val s = f.start.coerceIn(0, text.length)
            val e = f.end.coerceIn(0, text.length)
            if (e <= s) continue
            when (f.type) {
                "b" -> addStyle(SpanStyle(fontWeight = FontWeight.Bold), s, e)
                "i" -> addStyle(SpanStyle(fontStyle = FontStyle.Italic), s, e)
                "m" -> addStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = tint), s, e)
                "s" -> addStyle(SpanStyle(textDecoration = TextDecoration.LineThrough), s, e)
                "u" -> addStyle(SpanStyle(textDecoration = TextDecoration.Underline), s, e)
                "q" -> addStyle(SpanStyle(background = tint, fontStyle = FontStyle.Italic), s, e)
                "l" -> {
                    addStyle(SpanStyle(color = accent, textDecoration = TextDecoration.Underline), s, e)
                    if (!editing) addStringAnnotation("url", f.arg, s, e)
                }
                "c" -> parseHex(f.arg)?.let { addStyle(SpanStyle(color = it), s, e) }
                "sp" -> when {
                    editing -> addStyle(SpanStyle(background = base.copy(alpha = 0.25f)), s, e)
                    hideSpoilers && idx !in revealed -> {
                        addStyle(SpanStyle(color = Color.Transparent, background = base.copy(alpha = 0.35f)), s, e)
                        addStringAnnotation("spoiler", idx.toString(), s, e)
                    }
                    else -> addStyle(SpanStyle(background = base.copy(alpha = 0.12f)), s, e)
                }
            }
        }
    }
}

/** Сдвигает диапазоны форматирования после правки текста в поле ввода. */
private fun adjustFmt(old: String, new: String, fmt: List<P2PManager.Fmt>): List<P2PManager.Fmt> {
    if (fmt.isEmpty() || old == new) return fmt
    var p = 0
    val maxP = minOf(old.length, new.length)
    while (p < maxP && old[p] == new[p]) p++
    var s = 0
    val maxS = minOf(old.length, new.length) - p
    while (s < maxS && old[old.length - 1 - s] == new[new.length - 1 - s]) s++
    val remEnd = old.length - s
    val ins = new.length - p - s
    val delta = new.length - old.length
    val out = ArrayList<P2PManager.Fmt>()
    for (f in fmt) {
        val a = when {
            f.start < p -> f.start
            f.start >= remEnd -> f.start + delta
            else -> p
        }
        val extend = ins > 0 && f.end == p && f.type != "l"
        val b = when {
            extend -> p + ins
            f.end <= p -> f.end
            f.end >= remEnd -> f.end + delta
            else -> p + ins
        }
        val aa = a.coerceIn(0, new.length)
        val bb = b.coerceIn(0, new.length)
        if (bb > aa) out.add(f.copy(start = aa, end = bb))
    }
    return out
}

/**
 * Применяет действие меню к выделению [s, e):
 * "n" — убрать всё форматирование, "-x" — убрать тип x, "c"/"l" — цвет/ссылка (с аргументом),
 * остальное — переключатель (если уже всё выделение так оформлено — снимает).
 */
private fun applyFmtOp(fmt: List<P2PManager.Fmt>, type: String, arg: String, s: Int, e: Int): List<P2PManager.Fmt> {
    if (e <= s) return fmt
    fun cut(pred: (P2PManager.Fmt) -> Boolean): List<P2PManager.Fmt> {
        val out = ArrayList<P2PManager.Fmt>()
        for (f in fmt) {
            if (!pred(f) || f.end <= s || f.start >= e) { out.add(f); continue }
            if (f.start < s) out.add(f.copy(end = s))
            if (f.end > e) out.add(f.copy(start = e))
        }
        return out
    }
    val res = when {
        type == "n" -> cut { true }
        type.startsWith("-") -> cut { it.type == type.drop(1) }
        type == "c" || type == "l" -> cut { it.type == type } + P2PManager.Fmt(type, s, e, arg)
        else -> {
            val covered = BooleanArray(e - s)
            for (f in fmt) if (f.type == type) for (i in maxOf(f.start, s) until minOf(f.end, e)) covered[i - s] = true
            if (covered.all { it }) cut { it.type == type }
            else cut { it.type == type } + P2PManager.Fmt(type, s, e)
        }
    }
    return res.sortedBy { it.start }
}

/** Поле ввода показывает форматирование прямо во время набора. */
private class FmtTransformation(
    val fmt: List<P2PManager.Fmt>, val base: Color, val accent: Color, val tint: Color
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText = TransformedText(
        buildFmtText(text.text, fmt, base, accent, tint, hideSpoilers = false, revealed = emptySet(), editing = true),
        OffsetMapping.Identity
    )
}

/** Текст сообщения: форматирование, спойлеры по нажатию, ссылки, выделение отдельных фраз. */
@Composable
private fun FmtText(text: String, fmt: List<P2PManager.Fmt>, fontSize: Int, selectable: Boolean) {
    val ctx = LocalContext.current
    var revealed by remember(text) { mutableStateOf(setOf<Int>()) }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val tint = TextMain.copy(alpha = 0.14f)
    val ann = remember(text, fmt, revealed, selectable, TextMain, Blue) {
        buildFmtText(text, fmt, TextMain, Blue, tint, hideSpoilers = !selectable, revealed = revealed)
    }
    val interactive = !selectable && fmt.any { it.type == "l" || it.type == "sp" }
    val mod = if (interactive) Modifier.pointerInput(ann) {
        // не потребляем события, чтобы долгое нажатие и жесты пузыря продолжали работать
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val up = waitForUpOrCancellation()
            if (up != null && up.uptimeMillis - down.uptimeMillis < viewConfiguration.longPressTimeoutMillis) {
                val l = layout
                if (l != null) {
                    val off = l.getOffsetForPosition(up.position)
                    val sp = ann.getStringAnnotations("spoiler", off, off).firstOrNull()
                    if (sp != null) {
                        sp.item.toIntOrNull()?.let { revealed = revealed + it }
                    } else {
                        ann.getStringAnnotations("url", off, off).firstOrNull()?.let { openUrl(ctx, it.item) }
                    }
                }
            }
        }
    } else Modifier
    val content: @Composable () -> Unit = {
        Text(ann, color = TextMain, fontSize = fontSize.sp, modifier = mod, onTextLayout = { layout = it })
    }
    if (selectable) SelectionContainer { content() } else content()
}

// ----- Контекстное меню выделенного текста (кастомный TextToolbar) -----

private val FmtMenuItems = listOf(
    "sp" to "Скрыть",
    "b" to "Жирный",
    "i" to "Курсив",
    "m" to "Моно",
    "s" to "Зачёркнутый",
    "u" to "Подчёркнутый",
    "q" to "Цитата",
    "l" to "Добавить ссылку",
    "n" to "Обычный",
    "c" to "Выделить цветом"
)

@Composable
private fun TbButton(label: String, modifier: Modifier = Modifier, style: TextStyle = TextStyle(), onClick: () -> Unit) {
    Text(
        label, color = TextMain, fontSize = 14.sp, style = style, maxLines = 1,
        modifier = modifier.clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 11.dp)
    )
}

// =====================================================================
//  Отправка по времени
// =====================================================================

@Composable
private fun CalendarGlyph(color: Color, dp: Dp = 22.dp) {
    Canvas(Modifier.size(dp)) {
        val w = this.size.width
        val sw = w * 0.085f
        drawRoundRect(
            color, topLeft = Offset(w * 0.12f, w * 0.18f), size = Size(w * 0.76f, w * 0.70f),
            cornerRadius = CornerRadius(w * 0.12f), style = Stroke(width = sw)
        )
        drawLine(color, Offset(w * 0.12f, w * 0.40f), Offset(w * 0.88f, w * 0.40f), sw)
        drawLine(color, Offset(w * 0.33f, w * 0.08f), Offset(w * 0.33f, w * 0.26f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.67f, w * 0.08f), Offset(w * 0.67f, w * 0.26f), sw, StrokeCap.Round)
        drawCircle(color, w * 0.06f, Offset(w * 0.5f, w * 0.64f))
    }
}

private val schedDayFmt = SimpleDateFormat("d MMM, EEE", Locale.getDefault())
private val schedShortFmt = SimpleDateFormat("d MMM", Locale.getDefault())

private fun schedStamp(at: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = at }
    val t = Calendar.getInstance()
    val tm = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
    fun same(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    val day = when {
        same(c, t) -> "сегодня"
        same(c, tm) -> "завтра"
        else -> schedShortFmt.format(Date(at))
    }
    return day + " в " + timeFormat.format(Date(at))
}

/** Барабан выбора: прокрутка с примагничиванием к центральной строке. */
@Composable
private fun Wheel(items: List<String>, index: Int, onIndex: (Int) -> Unit, modifier: Modifier = Modifier) {
    val itemH = 40.dp
    val state = rememberLazyListState(initialFirstVisibleItemIndex = index.coerceIn(0, items.lastIndex))
    val itemPx = with(LocalDensity.current) { itemH.toPx() }
    val cur by remember(items.size) {
        derivedStateOf {
            (state.firstVisibleItemIndex + if (state.firstVisibleItemScrollOffset > itemPx / 2) 1 else 0)
                .coerceIn(0, items.lastIndex)
        }
    }
    LaunchedEffect(cur) { onIndex(cur) }
    LaunchedEffect(state.isScrollInProgress) {
        if (!state.isScrollInProgress) state.animateScrollToItem(cur)
    }
    Box(modifier.height(itemH * 5)) {
        Box(
            Modifier.align(Alignment.Center).fillMaxWidth().height(itemH)
                .clip(RoundedCornerShape(Round)).background(DarkPanel)
        )
        LazyColumn(
            state = state,
            contentPadding = PaddingValues(vertical = itemH * 2),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(items) { i, label ->
                Box(Modifier.fillMaxWidth().height(itemH), contentAlignment = Alignment.Center) {
                    Text(
                        label,
                        color = if (i == cur) TextMain else TextHint,
                        fontSize = if (i == cur) 18.sp else 15.sp,
                        fontWeight = if (i == cur) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Нижний лист выбора даты и времени: прижат к левому, правому и нижнему краям,
 * сверху не доходит до верха экрана, верхние углы скруглены по теме.
 */
@Composable
private fun ScheduleSheet(
    show: Boolean,
    title: String,
    initial: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val prog by animateFloatAsState(if (show) 1f else 0f, tween(240), label = "sheet")
    if (!show && prog <= 0.001f) return
    BackHandler(enabled = show) { onDismiss() }

    val days = remember(show) {
        val base = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        (0 until 366).map { i -> (base.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i) } }
    }
    val dayLabels = remember(days) {
        days.mapIndexed { i, c ->
            when (i) { 0 -> "Сегодня"; 1 -> "Завтра"; else -> schedDayFmt.format(c.time) }
        }
    }
    val init = remember(show, initial) { Calendar.getInstance().apply { timeInMillis = initial } }
    val startDay = remember(show, initial) {
        val t = days[0].timeInMillis
        ((init.timeInMillis - t) / 86_400_000L).toInt().coerceIn(0, days.lastIndex)
    }
    var dayIdx by remember(show, initial) { mutableStateOf(startDay) }
    var hour by remember(show, initial) { mutableStateOf(init.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember(show, initial) { mutableStateOf(init.get(Calendar.MINUTE)) }

    val target = (days[dayIdx.coerceIn(0, days.lastIndex)].clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
    }.timeInMillis
    val valid = target > System.currentTimeMillis()

    val hours = remember { (0..23).map { "%02d".format(it) } }
    val minutes = remember { (0..59).map { "%02d".format(it) } }
    val shape = RoundedCornerShape(topStart = Round, topEnd = Round)

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f * prog))
                .pointerInput(Unit) { detectTapGestures { onDismiss() } }
        )
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer { translationY = (1f - prog) * size.height }
                .clip(shape)
                .background(Bar)
                .border(1.dp, LineColor, shape)
                .pointerInput(Unit) { detectTapGestures { } }
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.width(36.dp).height(4.dp).clip(CircleShape).background(LineColor))
            Spacer(Modifier.height(12.dp))
            Text(title, color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Wheel(dayLabels, dayIdx, { dayIdx = it }, Modifier.weight(2.2f))
                Wheel(hours, hour, { hour = it }, Modifier.weight(1f))
                Text(":", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Wheel(minutes, minute, { minute = it }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            val btnShape = RoundedCornerShape(Round)
            Box(
                Modifier.fillMaxWidth().height(48.dp).clip(btnShape)
                    .background(if (valid) Blue else DarkPanel)
                    .then(if (valid) Modifier.clickable { onConfirm(target) } else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (valid) "Отправить " + schedStamp(target) else "Выберите время в будущем",
                    color = if (valid) OnAccent else TextHint,
                    fontWeight = FontWeight.Medium, fontSize = 15.sp
                )
            }
        }
    }
}

/** Экран отложенных сообщений чата. */
@Composable
private fun ScheduledScreen(vm: P2PManager, chatId: String, onClose: () -> Unit) {
    val chat = vm.chats.firstOrNull { it.id == chatId }
    val list = chat?.scheduled.orEmpty()
    var menuFor by remember { mutableStateOf<String?>(null) }
    var editFor by remember { mutableStateOf<P2PManager.Sched?>(null) }
    val now by produceState(System.currentTimeMillis()) {
        while (true) { delay(1000); value = System.currentTimeMillis() }
    }
    LaunchedEffect(list.isEmpty()) { if (list.isEmpty()) onClose() }
    BackHandler { onClose() }
    val online = chatId == P2PManager.SAVED_ID || (vm.liveChatId == chatId && vm.connected)
    val r = vm.bubbleRadius.dp

    Box(Modifier.fillMaxSize().background(Panel)) {
        Column(Modifier.fillMaxSize()) {
            TgBar(
                title = "Отложенные сообщения",
                subtitle = if (list.size == 1) "1 сообщение" else "${list.size} сообщ.",
                onBack = onClose
            )
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(list, key = { it.id }) { s ->
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                        Box {
                            Column(
                                Modifier
                                    .widthIn(max = 336.dp)
                                    .clip(RoundedCornerShape(r))
                                    .background(OutBubble)
                                    .clickable { menuFor = s.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                FmtText(s.text, s.fmt, vm.fontSize, selectable = false)
                            }
                            AppMenu(expanded = menuFor == s.id, onDismissRequest = { menuFor = null }) {
                                MenuRow("Отправить сейчас", icon = MI.Send) {
                                    menuFor = null; vm.sendScheduledNow(chatId, s.id)
                                }
                                MenuRow("Изменить время", icon = MI.Edit) { menuFor = null; editFor = s }
                                MenuDivider()
                                MenuRow("Удалить", Danger, MI.Delete) { menuFor = null; vm.cancelScheduled(chatId, s.id) }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        val overdue = s.at <= now
                        Text(
                            when {
                                overdue && online -> "Отправляется…"
                                overdue -> "Время пришло. Собеседник не в сети — уйдёт, когда он подключится"
                                online -> "Отправится автоматически " + schedStamp(s.at)
                                else -> "Запланировано на " + schedStamp(s.at) + " · собеседник сейчас не в сети"
                            },
                            color = if (overdue && !online) Danger else TextHint,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        ScheduleSheet(
            show = editFor != null,
            title = "Изменить время отправки",
            initial = editFor?.at ?: System.currentTimeMillis() + 3_600_000L,
            onDismiss = { editFor = null },
            onConfirm = { at -> editFor?.let { vm.rescheduled(chatId, it.id, at) }; editFor = null }
        )
    }
}

// =====================================================================
//  Новогоднее оформление: гирлянда и снег
// =====================================================================

private class Flake(var x: Float, var y: Float, val r: Float, val v: Float, val sway: Float, var ph: Float)

@Composable
private fun NewYearLayer(garland: Boolean, snow: Boolean) {
    if (!garland && !snow) return
    val flakes = remember { List(70) { Flake(Math.random().toFloat(), Math.random().toFloat(), 1.2f + Math.random().toFloat() * 2.6f, 0.04f + Math.random().toFloat() * 0.10f, 0.01f + Math.random().toFloat() * 0.03f, Math.random().toFloat() * 6.28f) } }
    var frame by remember { mutableStateOf(0L) }
    val blink = rememberInfiniteTransition(label = "garland")
    val phase by blink.animateFloat(
        0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart), label = "phase"
    )
    if (snow) {
        LaunchedEffect(Unit) {
            var last = 0L
            while (true) {
                withFrameNanos { n ->
                    if (last != 0L) {
                        val dt = ((n - last) / 1_000_000_000f).coerceAtMost(0.05f)
                        for (f in flakes) {
                            f.y += f.v * dt
                            f.ph += dt * 1.3f
                            f.x += sin(f.ph) * f.sway * dt
                            if (f.y > 1.03f) { f.y = -0.03f; f.x = Math.random().toFloat() }
                            if (f.x < -0.05f) f.x = 1.05f
                            if (f.x > 1.05f) f.x = -0.05f
                        }
                    }
                    last = n
                    frame = n
                }
            }
        }
    }
    val colors = listOf(Color(0xFFFF5252), Color(0xFFFFD54F), Color(0xFF69F0AE), Color(0xFF64B5F6), Color(0xFFE040FB))
    Canvas(Modifier.fillMaxSize()) {
        if (snow) {
            val tick = frame
            for (f in flakes) {
                drawCircle(Color.White.copy(alpha = 0.55f + 0.3f * (f.r / 3.8f)), f.r.dp.toPx() * 0.6f, Offset(f.x * size.width, f.y * size.height))
            }
            if (tick < 0) return@Canvas
        }
        if (garland) {
            val w = size.width
            val arcs = 4
            val aw = w / arcs
            val sag = 14.dp.toPx()
            val wire = Color(0xFF2E4A36)
            var bulb = 0
            for (k in 0 until arcs) {
                val x0 = k * aw
                val p0 = Offset(x0, 2.dp.toPx())
                val p1 = Offset(x0 + aw / 2f, 2.dp.toPx() + sag * 2f)
                val p2 = Offset(x0 + aw, 2.dp.toPx())
                val path = Path().apply { moveTo(p0.x, p0.y); quadraticBezierTo(p1.x, p1.y, p2.x, p2.y) }
                drawPath(path, wire, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
                val n = 5
                for (i in 1..n) {
                    val t = i / (n + 1f)
                    val u = 1f - t
                    val bx = u * u * p0.x + 2 * u * t * p1.x + t * t * p2.x
                    val by = u * u * p0.y + 2 * u * t * p1.y + t * t * p2.y
                    val c = colors[bulb % colors.size]
                    val glow = (sin(2f * Math.PI.toFloat() * (phase + bulb * 0.19f)) * 0.5f + 0.5f)
                    val a = 0.45f + 0.55f * glow
                    drawLine(wire, Offset(bx, by), Offset(bx, by + 4.dp.toPx()), 1.6.dp.toPx())
                    drawCircle(c.copy(alpha = 0.22f * a), 9.dp.toPx(), Offset(bx, by + 9.dp.toPx()))
                    drawCircle(c.copy(alpha = a), 4.2.dp.toPx(), Offset(bx, by + 9.dp.toPx()))
                    bulb++
                }
            }
        }
    }
}

/** Плашка «доверять ли этому пользователю». */
@Composable
private fun TrustBanner(real: String, pseudo: String, onYes: () -> Unit, onNo: () -> Unit) {
    val shape = RoundedCornerShape(Round)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 6.dp)
            .clip(shape)
            .background(Bar)
            .border(1.dp, LineColor, shape)
            .padding(12.dp)
    ) {
        Text("Доверять этому пользователю?", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Text(
            if (pseudo.isNotBlank())
                "Если доверяете — будет показано настоящее имя «$real». Если нет — только псевдоним «$pseudo»."
            else
                "Если доверяете — вы увидите всё, что человек открыл о себе. Если нет — это останется скрытым.",
            color = TextHint, fontSize = 13.sp
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tile("Доверять", Blue, 40.dp) { onYes() }
            Tile("Не доверять", Danger, 40.dp) { onNo() }
        }
    }
}

/** Одно сообщение: пузырь с «хвостом» у последнего в серии, свайп влево — ответ, долгое нажатие — меню. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageItem(
    vm: P2PManager,
    m: P2PManager.Msg,
    prev: P2PManager.Msg?,
    next: P2PManager.Msg?,
    orig: P2PManager.Msg?,
    peer: String,
    canReply: Boolean,
    isSaved: Boolean,
    selected: Boolean,
    selecting: Boolean,
    menuOpen: Boolean,
    onMenu: (Boolean) -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onForward: () -> Unit,
    onPin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSelect: () -> Unit,
    onReact: (String) -> Unit,
    onTag: () -> Unit,
    fxHit: Boolean,
    onFxPos: (Offset) -> Unit,
    onJump: (String) -> Unit
) {
    val r = vm.bubbleRadius.dp
    val sm = minOf(3.dp, r)
    val tail = next == null || next.mine != m.mine
    val shape = if (m.mine) RoundedCornerShape(r, r, if (tail) sm else r, r)
    else RoundedCornerShape(r, r, r, if (tail) sm else r)
    val gapTop = if (prev != null && prev.mine == m.mine) 2.dp else 8.dp
    val haptic = LocalHapticFeedback.current
    // режим выделения отдельных фраз в тексте сообщения
    var textSel by remember { mutableStateOf(false) }

    // плавное появление
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val appear by animateFloatAsState(if (appeared) 1f else 0f, tween(200), label = "appear")

    // свайп влево = ответить
    var drag by remember { mutableStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val dragShown by animateFloatAsState(
        drag, if (dragging) snap<Float>() else spring<Float>(), label = "drag"
    )

    Box(Modifier.fillMaxWidth().padding(top = gapTop)) {
        if (canReply) {
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
                    .size(32.dp)
                    .graphicsLayer { alpha = (-dragShown / 90f).coerceIn(0f, 1f) }
                    .clip(CircleShape)
                    .background(Bar),
                contentAlignment = Alignment.Center
            ) { AppIcon(MI.Reply, Blue, 16.dp) }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = appear
                    translationY = (1f - appear) * 14.dp.toPx()
                    translationX = dragShown
                }
                .then(
                    if (canReply && !selecting) Modifier.pointerInput(m.id) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragging = true },
                            onDragEnd = {
                                if (drag < -90f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onReply()
                                }
                                dragging = false
                                drag = 0f
                            },
                            onDragCancel = { dragging = false; drag = 0f }
                        ) { _, dx -> drag = (drag + dx).coerceIn(-120f, 0f) }
                    } else Modifier
                ),
            horizontalArrangement = if (m.mine) Arrangement.End else Arrangement.Start
        ) {
            Box {
                Column(
                    Modifier
                        .widthIn(max = 336.dp)
                        .onGloballyPositioned { c ->
                            if (fxHit) {
                                val p = c.positionInRoot()
                                onFxPos(Offset(p.x + c.size.width / 2f, p.y + c.size.height / 2f))
                            }
                        }
                        .clip(shape)
                        .background(if (m.mine) OutBubble else InBubble)
                        .then(if (selected) Modifier.border(1.dp, TextHint, shape) else Modifier)
                        .combinedClickable(
                            onClick = { if (selecting) onSelect() else if (textSel) textSel = false },
                            onDoubleClick = if (textSel) null else ({ if (!selecting) onReact(vm.quickReact) }),
                            onLongClick = if (textSel) null else ({
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (selecting) onSelect() else onMenu(true)
                            })
                        )
                        .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 5.dp)
                ) {
                    if (m.replyTo != null) {
                        Row(
                            Modifier
                                .padding(bottom = 4.dp)
                                .height(IntrinsicSize.Min)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkPanel)
                                .clickable { m.replyTo?.let(onJump) }
                        ) {
                            Box(Modifier.width(3.dp).fillMaxHeight().background(Blue))
                            Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Text(
                                    when {
                                        orig == null -> "Сообщение удалено"
                                        orig.mine -> "Вы"
                                        else -> peer
                                    },
                                    color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1
                                )
                                if (orig != null) {
                                    Text(
                                        orig.text, color = TextMain, fontSize = 13.sp,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (m.tag != null) {
                        Text("#" + m.tag, color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    FmtText(m.text, m.fmt, vm.fontSize, textSel && !selecting)
                    if (vm.showTime || m.edited || m.effect != null) {
                        Row(Modifier.align(Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                            if (m.effect != null) {
                                Text(m.effect, fontSize = 11.sp)
                                Spacer(Modifier.width(4.dp))
                            }
                            if (m.edited) {
                                Text("изменено", color = if (m.mine) TimeOut else TimeIn, fontSize = 11.sp)
                                if (vm.showTime) Spacer(Modifier.width(4.dp))
                            }
                            if (vm.showTime) {
                                Text(
                                    timeFormat.format(Date(m.time)),
                                    color = if (m.mine) TimeOut else TimeIn, fontSize = 11.sp
                                )
                                if (m.mine) {
                                    Spacer(Modifier.width(3.dp))
                                    AppIcon(MI.Check, TimeOut, 13.dp, 1.6.dp)
                                }
                            }
                        }
                    }
                    if (m.myReact != null || m.peerReact != null) {
                        Row(
                            Modifier.padding(top = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            m.peerReact?.let { ReactChip(it, false, null) }
                            m.myReact?.let { e -> ReactChip(e, true) { onReact(e) } }
                        }
                    }
                }
                if (selected) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-4).dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Blue),
                        contentAlignment = Alignment.Center
                    ) { AppIcon(MI.Check, OnAccent, 12.dp, 2.dp) }
                }
                AppMenu(
                    expanded = menuOpen,
                    onDismissRequest = { onMenu(false) },
                    modifier = Modifier.width(260.dp)
                ) {
                    // реакции: листаются вбок
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (e in listOf(vm.quickReact) + ReactEmojis.filter { it != vm.quickReact }) {
                            Text(
                                e, fontSize = 24.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onMenu(false); onReact(e) }
                                    .padding(6.dp)
                            )
                        }
                    }
                    MenuDivider()
                    if (canReply) MenuRow("Ответить", icon = MI.Reply) { onMenu(false); onReply() }
                    // одна кнопка: копирует всё сообщение и включает выделение, чтобы взять отдельную фразу
                    MenuRow("Копировать", icon = MI.Copy) {
                        onMenu(false); onCopy(); textSel = true
                    }
                    MenuRow("Переслать", icon = MI.Forward) { onMenu(false); onForward() }
                    MenuRow(if (m.pinned) "Открепить" else "Закрепить", icon = if (m.pinned) MI.Unpin else MI.Pin) {
                        onMenu(false); onPin()
                    }
                    if (isSaved) MenuRow(if (m.tag == null) "Тег" else "Изменить тег", icon = MI.Tag) {
                        onMenu(false); onTag()
                    }
                    if (m.mine && canReply) MenuRow("Изменить", icon = MI.Edit) { onMenu(false); onEdit() }
                    MenuRow("Выбрать", icon = MI.Select) { onMenu(false); onSelect() }
                    MenuDivider()
                    MenuRow("Удалить", Danger, MI.Delete) { onMenu(false); onDelete() }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(vm: P2PManager) {
    val context = LocalContext.current
    val chatId = vm.currentChatId
    val chat = vm.currentChat
    var tfv by remember(chatId) { mutableStateOf(TextFieldValue(drafts[chatId ?: ""] ?: "")) }
    var inFmt by remember(chatId) { mutableStateOf(emptyList<P2PManager.Fmt>()) }
    val text by remember(chatId) { derivedStateOf { tfv.text } }
    fun setText(s: String, f: List<P2PManager.Fmt> = emptyList()) {
        tfv = TextFieldValue(s, TextRange(s.length))
        inFmt = f
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val clipboard = LocalClipboardManager.current
    val messages = vm.messages
    val isSaved = chatId == P2PManager.SAVED_ID

    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var activeTag by remember { mutableStateOf<String?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var effectMenu by remember { mutableStateOf(false) }
    var fxPos by remember { mutableStateOf<Offset?>(null) }
    var replyTo by remember { mutableStateOf<P2PManager.Msg?>(null) }
    var editing by remember { mutableStateOf<P2PManager.Msg?>(null) }
    var msgMenu by remember { mutableStateOf<String?>(null) }
    var toDelete by remember { mutableStateOf<List<P2PManager.Msg>?>(null) }
    var toForward by remember { mutableStateOf<List<String>?>(null) }
    var tagFor by remember { mutableStateOf<P2PManager.Msg?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDeleteChat by remember { mutableStateOf(false) }
    val selected = remember { mutableStateListOf<String>() }
    val selecting = selected.isNotEmpty()

    // форматирование текста и отложенные сообщения
    var colorDlg by remember { mutableStateOf(false) }
    var linkDlg by remember { mutableStateOf(false) }
    var sheetOpen by remember { mutableStateOf(false) }
    var showSched by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val appTb = LocalTextToolbar.current as? AppToolbar
    var inputFocused by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { appTb?.inputActive = false } }
    val schedCount = chat?.scheduled?.size ?: 0
    val fmtTransform = remember(inFmt, TextMain, Blue) {
        FmtTransformation(inFmt, TextMain, Blue, TextMain.copy(alpha = 0.14f))
    }

    fun applyFormat(k: String) {
        val sel = tfv.selection
        if (sel.collapsed) return
        when (k) {
            "c" -> colorDlg = true
            "l" -> linkDlg = true
            else -> inFmt = applyFmtOp(inFmt, k, "", sel.min, sel.max)
        }
    }

    fun closeSearch() {
        searching = false
        query = ""
        activeTag = null
    }

    fun copyText(list: List<P2PManager.Msg>) {
        clipboard.setText(AnnotatedString(list.joinToString("\n") { it.text }))
        Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
    }

    BackHandler(enabled = searching || selecting) {
        if (selecting) selected.clear() else closeSearch()
    }

    LaunchedEffect(messages.size) { selected.retainAll(messages.map { it.id }.toSet()) }
    LaunchedEffect(text) { if (editing == null && chatId != null) drafts[chatId] = text }
    LaunchedEffect(vm.fx?.id) { fxPos = null }

    DisposableEffect(vm.keepScreenOn) {
        view.keepScreenOn = vm.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    val q = query.trim().lowercase().removePrefix("#")
    val tagsAll = if (isSaved) messages.mapNotNull { it.tag }.distinct() else emptyList()
    val filtering = searching && (q.isNotEmpty() || activeTag != null)
    val shown = if (filtering) messages.filter { m ->
        (activeTag == null || m.tag == activeTag) &&
                (q.isEmpty() || m.text.lowercase().contains(q) || m.tag?.lowercase()?.contains(q) == true)
    } else messages
    val rows = remember(shown) { buildRows(shown) }

    var prevCount by remember { mutableStateOf(messages.size) }
    LaunchedEffect(messages.lastOrNull()?.id) {
        val grew = messages.size > prevCount
        prevCount = messages.size
        if (rows.isNotEmpty() && !searching) {
            listState.scrollToItem(rows.lastIndex)
            if (grew && vm.vibrate && !messages.last().mine && !vm.isMuted(chatId)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    val atBottom by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()
            last == null || last.index >= info.totalItemsCount - 1
        }
    }

    val live = vm.liveChatId != null && vm.liveChatId == vm.currentChatId
    val blocked = chat?.blocked == true
    val status = when {
        isSaved -> "заметки для себя"
        blocked -> "заблокирован"
        live && vm.connected -> if (chat?.showsOnline != false) "в сети" else "был(а) недавно"
        live -> "соединение потеряно"
        else -> "не в сети"
    }

    // обои: свои у чата, иначе общие
    val own = chatId != null && (vm.chatBgImage.containsKey(chatId) || vm.chatBg.containsKey(chatId))
    val bgKey = if (own) chatId!! else P2PManager.GLOBAL_ID
    val bgColor = vm.chatBg[bgKey]?.let { BgPalette.getOrNull(it) } ?: Bg
    val bgImage = vm.chatBgImage[bgKey]
    val bgBitmap = remember(bgImage) { bgImage?.asImageBitmap() }
    val bgParams = vm.bgParams(bgKey)
    val peer = vm.peerName ?: "Собеседник"
    val pinned = messages.lastOrNull { it.pinned }
    val panelShape = RoundedCornerShape(Round)

    fun jumpTo(id: String) {
        val i = rows.indexOfFirst { it is P2PManager.Msg && it.id == id }
        if (i >= 0) scope.launch { listState.animateScrollToItem(i) }
    }

    fun doSend(effect: String?) {
        val e = editing
        if (e != null) {
            vm.editMessage(e.id, text, inFmt)
            if (vm.error == null) {
                editing = null
                setText("")
            }
        } else {
            vm.send(text, replyTo?.id, effect, inFmt)
            if (vm.error == null) {
                setText("")
                replyTo = null
            }
        }
    }

    Box(Modifier.fillMaxSize().background(bgColor)) {
        if (bgBitmap != null) BgImageLayer(bgBitmap, bgParams)

        Column(Modifier.fillMaxSize().imePadding()) {
            when {
                selecting -> SelectionBar(
                    count = selected.size,
                    onClose = { selected.clear() },
                    onCopy = { copyText(messages.filter { it.id in selected }); selected.clear() },
                    onForward = { toForward = messages.filter { it.id in selected }.map { it.id } },
                    onDelete = { toDelete = messages.filter { it.id in selected } }
                )
                searching -> {
                    SearchBar(
                        query, { query = it }, onClose = { closeSearch() },
                        placeholder = if (isSaved) "Поиск или #тег" else "Поиск в чате"
                    )
                    if (tagsAll.isNotEmpty()) {
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Chip("Все", activeTag == null) { activeTag = null }
                            tagsAll.forEach { t ->
                                Chip("#$t", activeTag == t) { activeTag = if (activeTag == t) null else t }
                            }
                        }
                    }
                }
                else -> ChatTopBar(
                    title = vm.peerName ?: "Чат",
                    subtitle = status,
                    subtitleColor = if (live && !vm.connected) BarWarn else BarSub,
                    avatarName = vm.peerName ?: "?",
                    saved = isSaved,
                    emoji = if (isSaved) "" else (chat?.status ?: ""),
                    bgEmoji = if (isSaved) "" else (chat?.bgEmoji ?: ""),
                    onBack = { vm.leaveChat() },
                    onProfile = { vm.showPeer = true },
                    showMore = chatId != null,
                    more = {
                        Box {
                            BarButton({ menuOpen = true }) { MoreIcon() }
                            AppMenu(
                                expanded = menuOpen,
                                onDismissRequest = { menuOpen = false },
                                modifier = Modifier.widthIn(min = 220.dp)
                            ) {
                                MenuRow("Поиск по чату", icon = MI.Search) { menuOpen = false; searching = true }
                                MenuRow("Изменить фон", icon = MI.Image) { menuOpen = false; vm.wallpaperChat = chatId }
                                if (!isSaved) {
                                    val muted = vm.isMuted(chatId)
                                    MenuRow(
                                        if (muted) "Включить уведомления" else "Отключить уведомления",
                                        icon = if (muted) MI.Bell else MI.BellOff
                                    ) {
                                        chatId?.let { vm.toggleMute(it) }
                                        menuOpen = false
                                    }
                                }
                                MenuDivider()
                                MenuRow("Очистить историю", Danger, MI.Clear) { menuOpen = false; confirmClear = true }
                                if (!isSaved) {
                                    MenuRow("Удалить чат", Danger, MI.Delete) { menuOpen = false; confirmDeleteChat = true }
                                }
                            }
                        }
                    }
                )
            }

            if (chat != null && !isSaved && live && chat.trusted == null && !searching && !selecting) {
                TrustBanner(
                    real = chat.name,
                    pseudo = chat.pseudonym,
                    onYes = { vm.setTrust(chat.id, true) },
                    onNo = { vm.setTrust(chat.id, false) }
                )
            }

            if (pinned != null && !searching && !selecting) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .clip(panelShape)
                        .background(Bar)
                        .border(1.dp, LineColor, panelShape)
                        .clickable { jumpTo(pinned.id) }
                        .padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(2.dp).height(32.dp).background(Blue))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                        Text("Закреплённое сообщение", color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text(
                            pinned.text, color = TextMain, fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                    BarButton({ vm.togglePin(pinned.id) }) { AppIcon(MI.Close, TextHint, 18.dp) }
                }
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (messages.isEmpty() && !searching) {
                    Text(
                        if (isSaved) "Сохраняйте сюда заметки и мысли"
                        else if (vm.isLive) "Соединение установлено. Напишите первое сообщение"
                        else "Сообщений пока нет",
                        color = On,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp)
                            .clip(panelShape)
                            .background(Bar)
                            .border(1.dp, LineColor, panelShape)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                if (filtering && shown.isEmpty()) {
                    Text(
                        "Ничего не найдено",
                        color = On,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(panelShape)
                            .background(Bar)
                            .border(1.dp, LineColor, panelShape)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                LazyColumn(
                    Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    // сообщения всегда прижаты к низу, как в Telegram
                    verticalArrangement = Arrangement.spacedBy(0.dp, Alignment.Bottom)
                ) {
                    itemsIndexed(rows, key = { _, r -> if (r is P2PManager.Msg) r.id else "d_$r" }) { idx, r ->
                        if (r is P2PManager.Msg) {
                            val prev = rows.getOrNull(idx - 1) as? P2PManager.Msg
                            val next = rows.getOrNull(idx + 1) as? P2PManager.Msg
                            val orig = r.replyTo?.let { rid -> messages.firstOrNull { it.id == rid } }
                            MessageItem(
                                vm = vm, m = r, prev = prev, next = next, orig = orig, peer = peer,
                                canReply = vm.isLive && !blocked,
                                isSaved = isSaved,
                                selected = r.id in selected,
                                selecting = selecting,
                                menuOpen = msgMenu == r.id,
                                onMenu = { open -> msgMenu = if (open) r.id else null },
                                onReply = { replyTo = r; editing = null },
                                onCopy = { copyText(listOf(r)) },
                                onForward = { toForward = listOf(r.id) },
                                onPin = { vm.togglePin(r.id) },
                                onEdit = { editing = r; replyTo = null; setText(r.text, r.fmt) },
                                onDelete = { toDelete = listOf(r) },
                                onSelect = { if (r.id in selected) selected.remove(r.id) else selected.add(r.id) },
                                onReact = { e -> vm.react(r.id, e) },
                                onTag = { tagFor = r },
                                fxHit = vm.fx?.msgId == r.id,
                                onFxPos = { fxPos = it },
                                onJump = { id -> jumpTo(id) }
                            )
                        } else DateChip(r as String)
                    }
                }

                val fabShow = !atBottom && rows.isNotEmpty()
                val fabAlpha by animateFloatAsState(if (fabShow) 1f else 0f, tween(160), label = "fab")
                if (fabAlpha > 0.01f) {
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .graphicsLayer {
                                alpha = fabAlpha
                                scaleX = 0.8f + 0.2f * fabAlpha
                                scaleY = 0.8f + 0.2f * fabAlpha
                            }
                            .size(44.dp)
                            .clip(panelShape)
                            .background(Bar)
                            .border(1.dp, LineColor, panelShape)
                            .bounceClick(enabled = fabShow) {
                                scope.launch { listState.animateScrollToItem(rows.lastIndex) }
                            },
                        contentAlignment = Alignment.Center
                    ) { AppIcon(MI.ArrowDown, On) }
                }
            }

            vm.error?.let {
                Text(
                    it, color = Danger, fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .clip(panelShape)
                        .background(DangerBg)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            if (blocked) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(panelShape)
                        .background(Bar)
                        .border(1.dp, LineColor, panelShape)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Контакт заблокирован. Сообщения от него не приходят.",
                        color = TextHint, fontSize = 13.sp, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    chatId?.let { BlueButton("Разблокировать") { vm.toggleBlock(it) } }
                }
            } else if (vm.isLive) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (appTb != null && inputFocused && appTb.st != null) {
                        FmtBar(appTb, !tfv.selection.collapsed) { applyFormat(it) }
                    }
                    val ctx = editing ?: replyTo
                    if (ctx != null) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(panelShape)
                                .background(Bar)
                                .border(1.dp, LineColor, panelShape)
                                .padding(start = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.width(2.dp).height(32.dp).background(Blue))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (editing != null) "Редактирование"
                                    else "Ответ: " + (if (ctx.mine) "Вы" else peer),
                                    color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Medium
                                )
                                Text(
                                    ctx.text, color = TextMain, fontSize = 13.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            BarButton({
                                if (editing != null) setText("")
                                editing = null
                                replyTo = null
                            }) { AppIcon(MI.Close, TextHint, 18.dp) }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(panelShape)
                                .background(Bar)
                                .border(1.dp, LineColor, panelShape)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (text.isEmpty()) Text("Сообщение", color = TextHint, fontSize = 16.sp)
                            run {
                                BasicTextField(
                                    value = tfv,
                                    onValueChange = { nv ->
                                        if (nv.text != tfv.text) inFmt = adjustFmt(tfv.text, nv.text, inFmt)
                                        tfv = nv
                                    },
                                    maxLines = 4,
                                    textStyle = TextStyle(color = TextMain, fontSize = 16.sp),
                                    cursorBrush = SolidColor(Blue),
                                    visualTransformation = fmtTransform,
                                    modifier = Modifier.fillMaxWidth()
                                        .padding(end = if (schedCount > 0) 30.dp else 0.dp)
                                        .onFocusChanged {
                                            inputFocused = it.isFocused
                                            appTb?.inputActive = it.isFocused
                                        }
                                )
                            }
                            // кнопка календарика: есть запланированные сообщения
                            if (schedCount > 0) {
                                Box(
                                    Modifier.align(Alignment.CenterEnd).size(30.dp).clip(CircleShape)
                                        .clickable { showSched = true },
                                    contentAlignment = Alignment.Center
                                ) { CalendarGlyph(Blue, 20.dp) }
                            }
                        }
                        val canSend = text.isNotBlank()
                        val sendBg by animateColorAsState(if (canSend) Blue else Bar, tween(150), label = "sendBg")
                        Box {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(panelShape)
                                    .background(sendBg)
                                    .border(1.dp, if (canSend) Blue else LineColor, panelShape)
                                    .combinedClickable(
                                        enabled = canSend,
                                        onClick = { doSend(null) },
                                        // долгое нажатие — выбрать эффект сообщения
                                        onLongClick = {
                                            if (editing == null) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                effectMenu = true
                                            }
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) { SendIcon(if (canSend) OnAccent else TextHint) }
                            AppMenu(
                                expanded = effectMenu,
                                onDismissRequest = { effectMenu = false }
                            ) {
                                if (editing == null) {
                                    MenuRow("Отправить по времени…") {
                                        effectMenu = false
                                        focusManager.clearFocus()
                                        sheetOpen = true
                                    }
                                    MenuDivider()
                                }
                                Text(
                                    "Эффект сообщения", color = TextHint, fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                )
                                Row(Modifier.padding(horizontal = 6.dp)) {
                                    for (e in EffectEmojis) {
                                        Text(
                                            e, fontSize = 26.sp,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { effectMenu = false; doSend(e) }
                                                .padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // история без живого соединения
                Column(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(panelShape)
                        .background(Bar)
                        .border(1.dp, LineColor, panelShape)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Собеседник не в сети. Чтобы продолжить переписку, снова обменяйтесь QR-кодами.",
                        color = TextHint, fontSize = 13.sp, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    BlueButton("К QR-коду") {
                        vm.step = P2PManager.Step.MAIN
                        vm.tab = P2PManager.Tab.QR
                    }
                    if (schedCount > 0) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.clip(panelShape).clickable { showSched = true }.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CalendarGlyph(Blue, 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Отложенные сообщения: $schedCount", color = Blue, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // эффект сообщения: показывается один раз
        vm.fx?.let { f -> EffectOverlay(f.emoji, f.id, fxPos) { vm.fx = null } }

        if (showSched && chatId != null) ScheduledScreen(vm, chatId) { showSched = false }

        ScheduleSheet(
            show = sheetOpen,
            title = "Отправить сообщение",
            initial = System.currentTimeMillis() + 3_600_000L,
            onDismiss = { sheetOpen = false },
            onConfirm = { at ->
                vm.schedule(text, inFmt, replyTo?.id, null, at)
                setText("")
                replyTo = null
                sheetOpen = false
                Toast.makeText(context, "Сообщение запланировано", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // ----- Диалоги -----
    if (colorDlg) {
        val sel = tfv.selection
        ColorDialog(
            title = "Цвет текста",
            initial = TextMain,
            onPick = { c -> inFmt = applyFmtOp(inFmt, "c", colorHex(c), sel.min, sel.max) },
            onReset = { inFmt = applyFmtOp(inFmt, "-c", "", sel.min, sel.max) },
            onDismiss = { colorDlg = false }
        )
    }
    if (linkDlg) {
        val sel = tfv.selection
        TextInputDialog(
            title = "Добавить ссылку",
            initial = "",
            placeholder = "https://…",
            maxLen = 500,
            onSave = { u ->
                val ok = safeUrl(u)
                if (ok != null) inFmt = applyFmtOp(inFmt, "l", ok, sel.min, sel.max)
                else Toast.makeText(context, "Нужна ссылка http(s), mailto или tel", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { linkDlg = false }
        )
    }
    tagFor?.let { m ->
        TextInputDialog(
            title = "Тег сообщения",
            initial = m.tag ?: "",
            placeholder = "например, покупки",
            onSave = { vm.setMsgTag(m.id, it.removePrefix("#").ifBlank { null }) },
            onDismiss = { tagFor = null }
        ) { set ->
            if (tagsAll.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tagsAll.forEach { t -> Chip("#$t") { set(t) } }
                }
            }
        }
    }

    toDelete?.let { list ->
        val canAll = list.all { it.mine } && vm.isLive && !isSaved
        AlertDialog(
            onDismissRequest = { toDelete = null },
            containerColor = Bar,
            shape = RoundedCornerShape(Round),
            title = {
                Text(
                    if (list.size > 1) "Удалить сообщения (${list.size})?" else "Удалить сообщение?",
                    color = TextMain
                )
            },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            list.forEach { vm.deleteMessage(it.id, false) }
                            selected.clear(); toDelete = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Удалить у меня", color = Danger) }
                    if (canAll) {
                        TextButton(
                            onClick = {
                                list.forEach { vm.deleteMessage(it.id, true) }
                                selected.clear(); toDelete = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Удалить у всех", color = Danger) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Отмена", color = Blue) } }
        )
    }

    toForward?.let { ids ->
        val targets = vm.forwardTargets()
        AlertDialog(
            onDismissRequest = { toForward = null },
            containerColor = Bar,
            shape = RoundedCornerShape(Round),
            title = { Text("Переслать в…", color = TextMain) },
            text = {
                if (targets.isEmpty()) {
                    Text(
                        "Нет доступных чатов. Пересылать можно в «Избранное» и в чат с собеседником, который сейчас в сети.",
                        color = TextHint
                    )
                } else {
                    Column {
                        targets.forEach { t ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(Round))
                                    .clickable {
                                        ids.forEach { id -> vm.forward(id, t.id) }
                                        selected.clear()
                                        toForward = null
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (t.id == P2PManager.SAVED_ID) SavedAvatar(36) else Avatar(t.title, 36)
                                Spacer(Modifier.width(12.dp))
                                Text(t.title, color = TextMain, fontSize = 16.sp, maxLines = 1)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { toForward = null }) { Text("Отмена", color = Blue) } }
        )
    }

    if (confirmClear && chatId != null) {
        ConfirmDialog(
            title = "Очистить историю?",
            text = "Все сообщения в этом чате будут удалены с этого телефона.",
            confirm = "Очистить",
            onConfirm = { vm.clearHistory(chatId) },
            onDismiss = { confirmClear = false }
        )
    }

    if (confirmDeleteChat && chatId != null) {
        ConfirmDialog(
            title = "Удалить чат?",
            text = "Чат и вся переписка будут удалены с этого телефона.",
            confirm = "Удалить",
            onConfirm = {
                vm.deleteChat(chatId)
                vm.leaveChat()
            },
            onDismiss = { confirmDeleteChat = false }
        )
    }
}

// =====================================================================
//  Профиль собеседника
// =====================================================================

@Composable
fun PeerScreen(vm: P2PManager) {
    val chat = vm.currentChat
    val id = vm.currentChatId
    val saved = id == P2PManager.SAVED_ID
    val peer = id != null && !saved
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmBlock by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(false) }
    var nameText by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf(false) }
    var autoDlg by remember { mutableStateOf(false) }

    val name = chat?.title ?: "Собеседник"
    val blocked = chat?.blocked == true
    val trusted = chat?.trusted == true
    val live = !saved && vm.liveChatId != null && vm.liveChatId == id
    val status = when {
        saved -> "заметки для себя"
        blocked -> "заблокирован"
        live && vm.connected -> if (chat?.showsOnline != false) "в сети" else "был(а) недавно"
        live -> "соединение потеряно"
        else -> "не в сети"
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            Spacer(Modifier.height(barTopPad()))
            run {
                Box(Modifier.fillMaxWidth()) {
                    if (peer && chat != null && chat.bgEmoji.isNotBlank()) {
                        StatusScatter(chat.bgEmoji, Modifier.matchParentSize())
                    }
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (saved) SavedAvatar(96) else Avatar(name, 96)
                        Spacer(Modifier.height(12.dp))
                        NameWithStatus(name, if (peer && chat != null) chat.status else "", 22)
                        if (peer && chat != null && chat.tag.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            TagBadge(chat.tag)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            status, fontSize = 14.sp,
                            color = when {
                                blocked -> Danger
                                live && vm.connected -> OnlineGreen
                                live -> BarWarn
                                else -> TextHint
                            }
                        )
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Tile("Чат") { vm.showPeer = false }
                if (peer && id != null) {
                    val muted = vm.isMuted(id)
                    Tile(if (muted) "Звук выкл" else "Звук вкл", if (muted) TextHint else Blue) {
                        vm.toggleMute(id)
                    }
                }
            }

            if (peer && chat != null && id != null) {
                Island {
                    if (!trusted) {
                        if (chat.pseudonym.isNotBlank()) InfoRow("Псевдоним", chat.pseudonym)
                        else InfoRow("Профиль", "Скрыт, пока вы не доверяете", TextHint)
                    } else {
                        InfoRow("Настоящее имя", chat.name)
                        if (chat.pseudonym.isNotBlank()) { Separator(); InfoRow("Псевдоним", chat.pseudonym) }
                        if (chat.bio.isNotBlank()) { Separator(); InfoRow("О себе", chat.bio) }
                        if (chat.birth.isNotBlank()) { Separator(); InfoRow("Дата рождения", chat.birth) }
                        if (chat.links.isNotEmpty()) { Separator(); LinkRows(chat.links) }
                    }
                    Separator()
                    ActionRow(
                        if (trusted) "Не доверять — показывать псевдоним" else "Доверять — показать настоящее имя",
                        color = Blue
                    ) { vm.setTrust(id, !trusted) }
                }
            }

            if (id != null) {
                Island {
                    ActionRow("Изменить фон чата", color = Blue) { vm.wallpaperChat = id }
                    Separator()
                    ActionRow("Очистить историю", color = Danger) { confirmClear = true }
                    if (peer) {
                        Separator()
                        ActionRow("Удалить чат", color = Danger) { confirmDelete = true }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Box(Modifier.align(Alignment.TopCenter)) {
            TgBar(
                title = "Профиль",
                onBack = { vm.showPeer = false },
                bgEmoji = if (peer) chat?.bgEmoji ?: "" else "",
                actions = {
                    if (peer && id != null) {
                        Box {
                            BarButton({ menu = true }) { MoreIcon() }
                            AppMenu(menu, { menu = false }) {
                                MenuRow("Автоудаление сообщений", icon = MI.Clear) {
                                    menu = false
                                    autoDlg = true
                                }
                                MenuRow("Изменить контакт", icon = MI.Edit) {
                                    menu = false
                                    nameText = chat?.nick ?: ""
                                    editName = true
                                }
                                MenuRow(if (blocked) "Разблокировать" else "Заблокировать", Danger, MI.Block) {
                                    menu = false
                                    if (blocked) vm.toggleBlock(id) else confirmBlock = true
                                }
                            }
                        }
                    }
                }
            )
        }
    }

    if (autoDlg && id != null) {
        AlertDialog(
            onDismissRequest = { autoDlg = false },
            containerColor = Bar,
            shape = RoundedCornerShape(Round),
            title = { Text("Автоудаление", color = TextMain) },
            text = {
                Column {
                    listOf(-1, 0, 1, 24, 168, 720).forEach { h ->
                        TextButton(
                            onClick = { vm.setChatAutoDel(id, h); autoDlg = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (h == -1) "Как в общих настройках" else autoDeleteLabel(h),
                                color = if (chat?.autoDel == h) Blue else TextMain,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { autoDlg = false }) { Text("Отмена", color = Blue) } }
        )
    }

    if (editName && id != null) {
        TextInputDialog(
            title = "Изменить контакт",
            initial = nameText,
            placeholder = chat?.name ?: "Имя",
            onSave = { vm.setNick(id, it) },
            onDismiss = { editName = false }
        ) {
            Text(
                "Имя видно только вам. Пустое поле вернёт имя по доверию.",
                color = TextHint, fontSize = 12.sp
            )
        }
    }

    if (confirmBlock && id != null) {
        ConfirmDialog(
            title = "Заблокировать контакт?",
            text = "Сообщения от него приходить не будут, и написать ему вы тоже не сможете, пока не разблокируете.",
            confirm = "Заблокировать",
            onConfirm = { vm.toggleBlock(id) },
            onDismiss = { confirmBlock = false }
        )
    }

    if (confirmClear && id != null) {
        ConfirmDialog(
            title = "Очистить историю?",
            text = "Все сообщения в этом чате будут удалены с этого телефона.",
            confirm = "Очистить",
            onConfirm = { vm.clearHistory(id) },
            onDismiss = { confirmClear = false }
        )
    }

    if (confirmDelete && id != null) {
        ConfirmDialog(
            title = "Удалить чат?",
            text = "Чат и вся переписка будут удалены с этого телефона.",
            confirm = "Удалить",
            onConfirm = {
                vm.deleteChat(id)
                vm.leaveChat()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}