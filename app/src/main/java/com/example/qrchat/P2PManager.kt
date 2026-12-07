package com.example.qrchat

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import org.json.JSONArray
import org.json.JSONObject
import org.webrtc.*
import java.io.File
import java.net.Inet4Address
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

open class SdpAdapter : SdpObserver {
    override fun onCreateSuccess(p0: SessionDescription?) {}
    override fun onSetSuccess() {}
    override fun onCreateFailure(p0: String?) {}
    override fun onSetFailure(p0: String?) {}
}

class P2PManager(app: Application) : AndroidViewModel(app) {

    companion object {
        const val DEFAULT_STUN = "stun:stun.l.google.com:19302"
        const val SAVED_ID = "saved"
        /** Служебный ключ для общих обоев всех чатов. */
        const val GLOBAL_ID = "__global"
        const val DEFAULT_THEME = "0;16;"
        private val IPV4 = Regex("""\d{1,3}(\.\d{1,3}){3}""")
        private const val MAX_HISTORY = 500
        private const val MAX_FMT = 200

        fun encodeFmt(l: List<Fmt>): String {
            if (l.isEmpty()) return ""
            val a = JSONArray()
            for (f in l.take(MAX_FMT)) a.put(JSONArray().put(f.type).put(f.start).put(f.end).put(f.arg))
            return a.toString()
        }

        /** Безопасно разбирает форматирование: отбрасывает мусор и диапазоны за пределами текста. */
        fun decodeFmt(s: String?, len: Int = Int.MAX_VALUE): List<Fmt> {
            if (s.isNullOrBlank()) return emptyList()
            return try {
                val a = JSONArray(s)
                val out = ArrayList<Fmt>()
                for (i in 0 until minOf(a.length(), MAX_FMT)) {
                    val x = a.getJSONArray(i)
                    val st = x.getInt(1).coerceAtLeast(0)
                    val en = x.getInt(2).coerceAtMost(len)
                    val type = x.getString(0)
                    if (en > st && type.length <= 3) out.add(Fmt(type, st, en, x.optString(3, "").take(2000)))
                }
                out
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    enum class Step { MAIN, SHOW_ANSWER, CHAT }
    enum class Tab { QR, CHATS, PROFILE }

    data class Msg(
        val text: String,
        val mine: Boolean,
        val time: Long = System.currentTimeMillis(),
        val id: String = UUID.randomUUID().toString(),
        val replyTo: String? = null,
        val edited: Boolean = false,
        val pinned: Boolean = false,
        /** Эмодзи-эффект, выбранный отправителем. */
        val effect: String? = null,
        /** Моя реакция и реакция собеседника. */
        val myReact: String? = null,
        val peerReact: String? = null,
        /** Тег (используется в «Избранном»). */
        val tag: String? = null,
        /** Форматирование текста (жирный, курсив, спойлер, ссылки и т.д.). */
        val fmt: List<Fmt> = emptyList()
    )

    /**
     * Диапазон форматирования внутри текста сообщения.
     * type: b — жирный, i — курсив, m — моно, s — зачёркнутый, u — подчёркнутый,
     * q — цитата, sp — спойлер, l — ссылка (arg = URL), c — цвет (arg = #RRGGBB).
     */
    data class Fmt(val type: String, val start: Int, val end: Int, val arg: String = "")

    /** Отложенное сообщение: уйдёт автоматически, когда наступит время [at] и есть соединение. */
    data class Sched(
        val id: String,
        val text: String,
        val fmt: List<Fmt>,
        val replyTo: String?,
        val effect: String?,
        val at: Long
    )

    /** Сохранённый чат с одним собеседником. */
    data class ChatItem(
        val id: String,
        val name: String,
        val messages: List<Msg>,
        val nick: String? = null,
        val blocked: Boolean = false,
        val bio: String = "",
        val birth: String = "",
        val pseudonym: String = "",
        val tag: String = "",
        val status: String = "",
        val links: List<String> = emptyList(),
        /** null — ещё не решено, true — доверяю, false — не доверяю. */
        val trusted: Boolean? = null,
        /** Показывает ли собеседник, что он в сети. */
        val showsOnline: Boolean = true,
        val bgEmoji: String = "",
        val archived: Boolean = false,
        val pinned: Boolean = false,
        /** Автоудаление в этом чате: -1 — как в общих настройках. */
        val autoDel: Int = -1,
        /** Отложенные сообщения этого чата. */
        val scheduled: List<Sched> = emptyList()
    ) {
        /** Имя, которое видит владелец телефона: свой ник, настоящее имя (при доверии) или псевдоним. */
        val title: String
            get() = nick?.takeIf { it.isNotBlank() }
                ?: if (trusted == true || pseudonym.isBlank()) name else pseudonym
    }

    /** Эффект сообщения, который нужно показать один раз. */
    data class Fx(val emoji: String, val id: Long, val msgId: String? = null)

    /** Настройки аватарки: масштаб, сдвиг, поворот и отражение. */
    data class AvatarParams(
        val zoom: Float = 1f,
        val offX: Float = 0f,
        val offY: Float = 0f,
        val rot: Int = 0,
        val flipH: Boolean = false,
        val flipV: Boolean = false
    ) {
        fun encode() = "$zoom;$offX;$offY;$rot;$flipH;$flipV"

        companion object {
            fun decode(s: String?): AvatarParams {
                if (s == null) return AvatarParams()
                return try {
                    val p = s.split(";")
                    AvatarParams(
                        p[0].toFloat(), p[1].toFloat(), p[2].toFloat(),
                        p[3].toInt(), p[4].toBoolean(), p[5].toBoolean()
                    )
                } catch (_: Exception) {
                    AvatarParams()
                }
            }
        }
    }

    /** Настройки картинки-фона чата. */
    data class BgParams(
        val zoom: Float = 1f,
        val offX: Float = 0f,
        val offY: Float = 0f,
        val rot: Int = 0,
        val flipH: Boolean = false,
        val flipV: Boolean = false,
        val alpha: Float = 1f,
        val dim: Float = 0.35f,
        val blur: Boolean = false
    ) {
        fun encode() = "$zoom;$offX;$offY;$rot;$flipH;$flipV;$alpha;$dim;$blur"

        companion object {
            fun decode(s: String?): BgParams {
                if (s == null) return BgParams()
                return try {
                    val p = s.split(";")
                    BgParams(
                        p[0].toFloat(), p[1].toFloat(), p[2].toFloat(), p[3].toInt(),
                        p[4].toBoolean(), p[5].toBoolean(), p[6].toFloat(), p[7].toFloat(),
                        p.getOrNull(8)?.toBoolean() ?: false
                    )
                } catch (_: Exception) {
                    BgParams()
                }
            }
        }
    }

    private val prefs = app.getSharedPreferences("qrchat", Context.MODE_PRIVATE)
    private val file = File(app.filesDir, "chats.json")
    private val avatarFile = File(app.filesDir, "avatar.jpg")
    private val avatarSrcFile = File(app.filesDir, "avatar_src.jpg")
    private val io = Executors.newSingleThreadExecutor()

    /** Постоянный идентификатор этого телефона — по нему собеседник узнаёт чат. */
    private var myId: String = prefs.getString("id", null)
        ?: UUID.randomUUID().toString().also { prefs.edit().putString("id", it).apply() }

    // ----- Навигация -----
    var step by mutableStateOf(Step.MAIN)
    var tab by mutableStateOf(Tab.QR)

    // ----- Состояние -----
    var qr by mutableStateOf<Bitmap?>(null)
    /** Текст QR-кода («O|…» или «A|…») — его можно скопировать и отправить вместо показа QR. */
    var qrText by mutableStateOf<String?>(null)
    var error by mutableStateOf<String?>(null)
    var myName by mutableStateOf(prefs.getString("name", "Я") ?: "Я")

    /** Необязательные поля профиля. */
    var mySurname by mutableStateOf(prefs.getString("surname", "") ?: "")
        private set
    var myBio by mutableStateOf(prefs.getString("bio", "") ?: "")
        private set
    var myBirth by mutableStateOf(prefs.getString("birth", "") ?: "")
        private set
    var myPseudo by mutableStateOf(prefs.getString("pseudo", "") ?: "")
        private set
    var myTag by mutableStateOf(prefs.getString("mytag", "") ?: "")
        private set
    var myStatus by mutableStateOf(prefs.getString("mystatus", "") ?: "")
        private set
    var myGreeting by mutableStateOf(prefs.getString("greeting", "") ?: "")
        private set
    /** Фоновый эмодзи профиля (отдельно от эмодзи-статуса; максимум один). */
    var myBgEmoji by mutableStateOf(prefs.getString("mybg", "") ?: "")
        private set
    /** Быстрая реакция (двойное касание и первая в меню). */
    var quickReact by mutableStateOf(prefs.getString("quick", "👍") ?: "👍")
        private set
    /** Жесты свайпа в списке чатов: none / archive / mute / pin / delete. */
    var swipeLeft by mutableStateOf(prefs.getString("sw_l", "archive") ?: "archive")
        private set
    var swipeRight by mutableStateOf(prefs.getString("sw_r", "pin") ?: "pin")
        private set
    /** Ссылки на соцсети: «Сеть|значение». */
    val myLinks = mutableStateListOf<String>()

    var connected by mutableStateOf(true)
    var myAvatar by mutableStateOf<Bitmap?>(
        try {
            if (avatarFile.exists()) BitmapFactory.decodeFile(avatarFile.path) else null
        } catch (_: Exception) {
            null
        }
    )

    var showPeer by mutableStateOf(false)

    /** Одна из аватарок профиля: фото (img), анимация (anim) или эмодзи на цветном фоне (emoji). */
    data class AvatarItem(
        val id: String,
        val kind: String,
        val emoji: String = "",
        val color: Int = 0,
        val frames: Int = 1,
        val fps: Int = 10
    )

    private val avDir = File(app.filesDir, "avatars").apply { mkdirs() }
    /** Все аватарки профиля; показывается та, что под индексом [avatarIdx]. */
    val avatars = mutableStateListOf<AvatarItem>()
    /** Первые кадры всех аватарок (для миниатюр в списке). */
    val avatarThumbs = mutableStateMapOf<String, Bitmap>()
    var avatarIdx by mutableStateOf(prefs.getInt("av_idx", 0))
        private set
    /** Кадры текущей анимированной аватарки (пусто — аватарка статичная). */
    var myAvatarFrames by mutableStateOf<List<Bitmap>>(emptyList())
        private set
    val myAvatarFps: Int get() = avatars.getOrNull(avatarIdx)?.fps ?: 10
    /** Кадры выбранной анимации, которая сейчас настраивается на экране обрезки. */
    var pendingFrames by mutableStateOf<List<Bitmap>?>(null)
    private var pendingFps = 10
    /** Индекс аватарки, открытой в просмотрщике (null — закрыт). */
    var avatarViewer by mutableStateOf<Int?>(null)
    /** Выбранные в галерее, но ещё не обработанные фото (по одному открываются на обрезку). */
    private val avatarQueue = ArrayDeque<Uri>()

    val chats = mutableStateListOf<ChatItem>()
    /** Чаты с выключенными уведомлениями. */
    val muted = mutableStateListOf<String>()
    /** Индекс выбранного фона для каждого чата (нет записи — стандартный). */
    val chatBg = mutableStateMapOf<String, Int>()
    /** Свои картинки-фоны из галереи (по id чата). */
    val chatBgImage = mutableStateMapOf<String, Bitmap>()
    /** Настройки картинки-фона (масштаб, сдвиг, прозрачность и т.д.). */
    val chatBgParams = mutableStateMapOf<String, BgParams>()
    /** Выбранное из галереи фото, которое сейчас обрезается (экран обрезки аватарки). */
    var pendingAvatar by mutableStateOf<Bitmap?>(null)
    /** Чат, для которого открыт экран выбора фона (или GLOBAL_ID — общие обои). */
    var wallpaperChat by mutableStateOf<String?>(null)
    /** Открытая страница настроек профиля (null — главная). */
    var profilePage by mutableStateOf<String?>(null)
    var currentChatId by mutableStateOf<String?>(null)
    /** Чат, с которым прямо сейчас есть живое соединение. */
    var liveChatId by mutableStateOf<String?>(null)
    var testMode by mutableStateOf(false)
        private set
    private val testMessages = mutableStateListOf<Msg>()

    /** Эффект сообщения, ожидающий показа (показывается один раз). */
    var fx by mutableStateOf<Fx?>(null)

    val currentChat: ChatItem? get() = chats.firstOrNull { it.id == currentChatId }
    val messages: List<Msg> get() = if (testMode) testMessages else currentChat?.messages.orEmpty()
    val peerName: String? get() = if (testMode) "Бот" else currentChat?.title
    val isLive: Boolean
        get() = testMode || currentChatId == SAVED_ID || (liveChatId != null && liveChatId == currentChatId)

    // ----- Настройки (сохраняются) -----
    var vibrate by mutableStateOf(prefs.getBoolean("vibrate", true))
        private set
    var keepScreenOn by mutableStateOf(prefs.getBoolean("keep_on", true))
        private set
    var showTime by mutableStateOf(prefs.getBoolean("show_time", true))
        private set
    /** Новогодняя гирлянда сверху и падающий снег — включаются отдельно. */
    var showGarland by mutableStateOf(prefs.getBoolean("garland", true))
        private set
    var showSnow by mutableStateOf(prefs.getBoolean("snow", true))
        private set
    var stunServer by mutableStateOf(prefs.getString("stun", DEFAULT_STUN) ?: DEFAULT_STUN)
        private set
    var accent by mutableStateOf(prefs.getInt("accent", 0))
        private set
    var fontSize by mutableStateOf(prefs.getInt("font", 16))
        private set
    var bubbleRadius by mutableStateOf(prefs.getInt("radius", 14))
        private set
    var avatarRound by mutableStateOf(prefs.getBoolean("av_round", true))
        private set
    var avatarParams by mutableStateOf(AvatarParams.decode(prefs.getString("av_params", null)))
        private set
    /** Тема оформления в виде строки (см. Th в MainActivity). */
    var theme by mutableStateOf(prefs.getString("theme", DEFAULT_THEME) ?: DEFAULT_THEME)
        private set

    // ----- Конфиденциальность -----
    var showOnline by mutableStateOf(prefs.getBoolean("show_online", true))
        private set
    var showBirth by mutableStateOf(prefs.getBoolean("show_birth", true))
        private set
    var showBio by mutableStateOf(prefs.getBoolean("show_bio", true))
        private set
    /** Через сколько часов удалять сообщения (0 — не удалять). */
    var autoDeleteHours by mutableStateOf(prefs.getInt("auto_del", 0))
        private set

    // ----- Пароль на приложение -----
    /** Включён ли пароль. */
    var hasPassword by mutableStateOf(prefs.getString("pw_hash", null) != null)
        private set
    /** Приложение сейчас заблокировано (при старте — если пароль задан). */
    var locked by mutableStateOf(prefs.getString("pw_hash", null) != null)
        private set

    private val main = Handler(Looper.getMainLooper())
    /** Для задач, которые должны пережить закрытие соединения (обои, аватарки, отложенные сообщения). */
    private val ui = Handler(Looper.getMainLooper())
    private val factory: PeerConnectionFactory
    private var pc: PeerConnection? = null
    private var channel: DataChannel? = null
    private var qrDone = false
    private var gen = 0

    // ----- Смена сети -----
    private var discTimer: Runnable? = null
    private var lastOfferBody: String? = null
    private var netSig: String? = null
    private var netCb: ConnectivityManager.NetworkCallback? = null

    /** Ответный код принят, ждём открытия канала (идёт «рукопожатие»). */
    var pairing by mutableStateOf(false)
        private set
    private val pairTimeout = Runnable {
        if (pairing && step != Step.CHAT) pairFail("Не удалось соединиться. Начните обмен кодами заново.")
    }

    /** Короткое сообщение об ошибке, которое само исчезает через 6 секунд. */
    private fun fail(msg: String) {
        error = msg
        main.postDelayed({ if (error == msg) error = null }, if (msg.contains("ICE:")) 15000 else 6000)
    }

    /** Сброс на свежий QR с понятным сообщением. */
    /** Последнее состояние ICE — для подсказки, почему не вышло соединиться. */
    private var lastIce: String? = null

    /** Сколько адресов каждого типа в своём и чужом коде: показывает, где обрыв (сеть, NAT, блокировка STUN). */
    private fun iceDiag(): String {
        val l = try { pc?.localDescription?.description ?: "" } catch (_: Throwable) { "" }
        val r = try { pc?.remoteDescription?.description ?: "" } catch (_: Throwable) { "" }
        fun cnt(s: String, t: String) = Regex("typ $t").findAll(s).count()
        return " (ICE: ${lastIce ?: "нет данных"}; у вас: host ${cnt(l, "host")}, srflx ${cnt(l, "srflx")}; " +
            "у друга: host ${cnt(r, "host")}, srflx ${cnt(r, "srflx")})"
    }

    private fun pairFail(msg: String) {
        val d = iceDiag()
        startHost()
        fail(msg + d)
    }

    private val netRefresh = Runnable {
        if (testMode || liveChatId != null || pairing) return@Runnable
        when (step) {
            Step.MAIN -> startHost()
            Step.SHOW_ANSWER -> lastOfferBody?.let { acceptOffer(it) }
            else -> {}
        }
    }

    private val HELLO = "\u0001"
    private val MSG = "\u0002"
    private val EDIT = "\u0003"
    private val DEL = "\u0004"
    private val REACT = "\u0005"
    private val SEP = "\u001F"

    /** Раз в секунду проверяет, не пора ли отправить отложенные сообщения. */
    private val schedTick = object : Runnable {
        override fun run() {
            try { flushScheduled() } catch (_: Exception) {}
            ui.postDelayed(this, 1000)
        }
    }

    init {
        loadChats()
        loadLinks()
        loadAvatars()
        muted.addAll(prefs.getStringSet("muted", emptySet()) ?: emptySet())
        prefs.all.forEach { (k, v) ->
            if (k.startsWith("bg_") && v is Int) chatBg[k.removePrefix("bg_")] = v
            if (k.startsWith("bgp_") && v is String) chatBgParams[k.removePrefix("bgp_")] = BgParams.decode(v)
        }
        run {
            val ids = (chats.map { it.id } + GLOBAL_ID + SAVED_ID).distinct()
            io.execute {
                for (id in ids) {
                    try {
                        val f = bgFile(id)
                        if (f.exists()) {
                            val b = decodeSampled(f.path, 2048)
                            if (b != null) ui.post { chatBgImage[id] = b }
                        }
                    } catch (_: Throwable) {
                    }
                }
            }
        }
        tab = if (chats.none { it.id != SAVED_ID }) Tab.QR else Tab.CHATS
        if (chats.none { it.id == SAVED_ID }) chats.add(ChatItem(SAVED_ID, "Избранное", emptyList()))
        purgeOld()
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(app).createInitializationOptions()
        )
        factory = PeerConnectionFactory.builder().createPeerConnectionFactory()
        startHost()
        registerNetWatcher()
        ui.postDelayed(schedTick, 1000)
    }

    // ---------- Смена сети ----------
    private fun cancelDisc() {
        discTimer?.let { main.removeCallbacks(it) }
        discTimer = null
    }

    /** Следит за сменой сети (мобильный интернет ↔ Wi-Fi, перезапуск роутера) и обновляет QR. */
    private fun registerNetWatcher() {
        try {
            val cm = getApplication<Application>()
                .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val cb = object : ConnectivityManager.NetworkCallback() {
                override fun onLinkPropertiesChanged(n: Network, lp: LinkProperties) {
                    val sig = n.toString() + lp.linkAddresses.filter { it.address is Inet4Address }.toString()
                    main.post {
                        val old = netSig
                        netSig = sig
                        if (old != null && old != sig) {
                            // сеть или IP сменились: ждём 1.5 с, пока всё устаканится
                            main.removeCallbacks(netRefresh)
                            main.postDelayed(netRefresh, 1500)
                        }
                    }
                }
            }
            cm.registerDefaultNetworkCallback(cb)
            netCb = cb
        } catch (_: Exception) {
        }
    }

    // ---------- Пароль ----------
    private fun hashPass(p: String, salt: String): String {
        val d = MessageDigest.getInstance("SHA-256").digest((salt + p).toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(d, Base64.NO_WRAP)
    }

    fun checkPassword(p: String): Boolean {
        val h = prefs.getString("pw_hash", null) ?: return false
        val s = prefs.getString("pw_salt", "") ?: ""
        return hashPass(p, s) == h
    }

    fun unlock(p: String): Boolean {
        if (!checkPassword(p)) return false
        locked = false
        return true
    }

    fun setPassword(p: String) {
        val salt = UUID.randomUUID().toString()
        prefs.edit().putString("pw_salt", salt).putString("pw_hash", hashPass(p, salt)).apply()
        hasPassword = true
    }

    fun removePassword() {
        prefs.edit().remove("pw_salt").remove("pw_hash").apply()
        hasPassword = false
        locked = false
    }

    fun lockNow() {
        if (hasPassword) locked = true
    }

    // ---------- Навигация по страницам профиля ----------
    fun profileBack() {
        profilePage = when (profilePage) {
            "blacklist" -> "privacy"
            "emoji_status", "emoji_bg" -> "account"
            "chats", "theme", "notify", "privacy", "data", "conn" -> "settings"
            else -> null
        }
    }

    // ---------- Хранилище чатов ----------
    private fun parseChats(arr: JSONArray): List<ChatItem> {
        val res = mutableListOf<ChatItem>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val ms = o.getJSONArray("m")
            val list = (0 until ms.length()).map { j ->
                val m = ms.getJSONObject(j)
                Msg(
                    m.getString("t"), m.getBoolean("o"), m.getLong("ts"),
                    id = m.optString("i", "").ifEmpty { UUID.randomUUID().toString() },
                    replyTo = m.optString("r", "").ifEmpty { null },
                    edited = m.optBoolean("e", false),
                    pinned = m.optBoolean("p", false),
                    effect = m.optString("fx", "").ifEmpty { null },
                    myReact = m.optString("mr", "").ifEmpty { null },
                    peerReact = m.optString("pr", "").ifEmpty { null },
                    tag = m.optString("tg", "").ifEmpty { null },
                    fmt = decodeFmt(m.optString("f", ""), m.getString("t").length)
                )
            }
            val sc = o.optJSONArray("sc")
            val sched = if (sc == null) emptyList() else (0 until sc.length()).mapNotNull { k ->
                try {
                    val s = sc.getJSONObject(k)
                    val tx = s.getString("t")
                    Sched(
                        s.getString("i"), tx, decodeFmt(s.optString("f", ""), tx.length),
                        s.optString("r", "").ifEmpty { null }, s.optString("fx", "").ifEmpty { null },
                        s.getLong("at")
                    )
                } catch (_: Exception) {
                    null
                }
            }
            val lk = o.optJSONArray("lk")
            val links = if (lk == null) emptyList() else (0 until lk.length()).map { lk.getString(it) }
            res.add(
                ChatItem(
                    o.getString("id"), o.getString("n"), list,
                    nick = o.optString("nk", "").ifEmpty { null },
                    blocked = o.optBoolean("bl", false),
                    bio = o.optString("bio", ""),
                    birth = o.optString("bd", ""),
                    pseudonym = o.optString("ps", ""),
                    tag = o.optString("tg", ""),
                    status = o.optString("st", ""),
                    links = links,
                    trusted = when (o.optInt("tr", -1)) { 1 -> true; 0 -> false; else -> null },
                    showsOnline = o.optBoolean("so", true),
                    bgEmoji = o.optString("be", ""),
                    archived = o.optBoolean("ar", false),
                    pinned = o.optBoolean("pn", false),
                    autoDel = o.optInt("ad", -1),
                    scheduled = sched
                )
            )
        }
        return res
    }

    private fun loadChats() {
        try {
            if (!file.exists()) return
            chats.addAll(parseChats(JSONArray(file.readText())))
        } catch (_: Exception) {
        }
    }

    private fun chatsJson(): JSONArray {
        val arr = JSONArray()
        for (c in chats) {
            val ms = JSONArray()
            for (m in c.messages) {
                ms.put(
                    JSONObject().put("t", m.text).put("o", m.mine).put("ts", m.time)
                        .put("i", m.id).put("r", m.replyTo ?: "")
                        .put("e", m.edited).put("p", m.pinned)
                        .put("fx", m.effect ?: "").put("mr", m.myReact ?: "")
                        .put("pr", m.peerReact ?: "").put("tg", m.tag ?: "")
                        .put("f", encodeFmt(m.fmt))
                )
            }
            val sc = JSONArray()
            for (s in c.scheduled) {
                sc.put(
                    JSONObject().put("i", s.id).put("t", s.text).put("f", encodeFmt(s.fmt))
                        .put("r", s.replyTo ?: "").put("fx", s.effect ?: "").put("at", s.at)
                )
            }
            arr.put(
                JSONObject().put("id", c.id).put("n", c.name).put("m", ms)
                    .put("nk", c.nick ?: "").put("bl", c.blocked)
                    .put("bio", c.bio).put("bd", c.birth)
                    .put("ps", c.pseudonym).put("tg", c.tag).put("st", c.status)
                    .put("lk", JSONArray(c.links))
                    .put("tr", when (c.trusted) { true -> 1; false -> 0; null -> -1 })
                    .put("so", c.showsOnline)
                    .put("be", c.bgEmoji).put("ar", c.archived).put("pn", c.pinned).put("ad", c.autoDel)
                    .put("sc", sc)
            )
        }
        return arr
    }

    private fun saveChats() {
        val s = chatsJson().toString()
        io.execute {
            try { file.writeText(s) } catch (_: Exception) {}
        }
    }

    private fun ensureChat(
        id: String, name: String, bio: String, birth: String,
        pseudo: String, tag: String, status: String, links: List<String>, online: Boolean, bgEmoji: String
    ) {
        val i = chats.indexOfFirst { it.id == id }
        if (i < 0) {
            chats.add(
                ChatItem(
                    id, name, emptyList(), bio = bio, birth = birth, pseudonym = pseudo,
                    tag = tag, status = status, links = links, showsOnline = online, bgEmoji = bgEmoji
                )
            )
        } else {
            chats[i] = chats[i].copy(
                name = name, bio = bio, birth = birth, pseudonym = pseudo,
                tag = tag, status = status, links = links, showsOnline = online, bgEmoji = bgEmoji
            )
        }
        saveChats()
    }

    private fun addMsg(chatId: String, m: Msg) {
        val i = chats.indexOfFirst { it.id == chatId }
        if (i < 0) return
        val c = chats[i]
        chats[i] = c.copy(messages = (c.messages + m).takeLast(MAX_HISTORY))
        saveChats()
    }

    /** Удаляет сообщения старше срока автоудаления (кроме «Избранного» и закреплённых). */
    private fun purgeOld() {
        val now = System.currentTimeMillis()
        var changed = false
        for (i in chats.indices) {
            val c = chats[i]
            if (c.id == SAVED_ID) continue
            val h = if (c.autoDel >= 0) c.autoDel else autoDeleteHours
            if (h <= 0) continue
            val limit = now - h * 3_600_000L
            val kept = c.messages.filter { it.time >= limit || it.pinned }
            if (kept.size != c.messages.size) {
                chats[i] = c.copy(messages = kept)
                changed = true
            }
        }
        if (changed) saveChats()
    }

    fun deleteChat(id: String) {
        if (id == SAVED_ID) return
        chats.removeAll { it.id == id }
        muted.remove(id)
        chatBg.remove(id)
        chatBgImage.remove(id)
        chatBgParams.remove(id)
        bgFile(id).delete()
        prefs.edit().putStringSet("muted", muted.toSet()).remove("bg_$id").remove("bgp_$id").apply()
        saveChats()
    }

    fun clearHistory(id: String) {
        val i = chats.indexOfFirst { it.id == id }
        if (i < 0) return
        chats[i] = chats[i].copy(messages = emptyList())
        saveChats()
    }

    private fun updateMsg(chatId: String, msgId: String, f: (Msg) -> Msg?): Boolean {
        val i = chats.indexOfFirst { it.id == chatId }
        if (i < 0) return false
        val c = chats[i]
        val j = c.messages.indexOfFirst { it.id == msgId }
        if (j < 0) return false
        val list = c.messages.toMutableList()
        val r = f(list[j])
        if (r == null) list.removeAt(j) else list[j] = r
        chats[i] = c.copy(messages = list)
        saveChats()
        return true
    }

    fun findMsg(id: String): Msg? = currentChat?.messages?.firstOrNull { it.id == id }

    private fun channelOpen(): Boolean = channel?.state() == DataChannel.State.OPEN

    private fun sendRaw(s: String) {
        channel?.send(DataChannel.Buffer(ByteBuffer.wrap(s.toByteArray(Charsets.UTF_8)), false))
    }

    fun togglePin(msgId: String) {
        val cid = currentChatId ?: return
        updateMsg(cid, msgId) { it.copy(pinned = !it.pinned) }
    }

    /** Тег сообщения (для «Избранного»). */
    fun setMsgTag(msgId: String, tag: String?) {
        val cid = currentChatId ?: return
        updateMsg(cid, msgId) { it.copy(tag = tag) }
    }

    /** Поставить/снять свою реакцию на сообщение. */
    fun react(msgId: String, emoji: String) {
        val cid = currentChatId ?: return
        if (testMode) return
        val m = findMsg(msgId) ?: return
        val nv = if (m.myReact == emoji) null else emoji
        if (cid != SAVED_ID) {
            if (cid != liveChatId || !channelOpen()) {
                error = "Нет соединения"
                return
            }
            sendRaw(REACT + msgId + SEP + (nv ?: ""))
        }
        error = null
        updateMsg(cid, msgId) { it.copy(myReact = nv) }
    }

    fun setTrust(id: String, trusted: Boolean?) {
        val i = chats.indexOfFirst { it.id == id }
        if (i < 0) return
        chats[i] = chats[i].copy(trusted = trusted)
        saveChats()
    }

    fun editMessage(msgId: String, newText: String, fmt: List<Fmt> = emptyList()) {
        val cid = currentChatId ?: return
        if (newText.isBlank()) return
        val m = findMsg(msgId) ?: return
        if (!m.mine || (m.text == newText && m.fmt == fmt)) return
        if (cid != SAVED_ID) {
            if (cid != liveChatId || !channelOpen()) {
                error = "Нет соединения"
                return
            }
            val f = encodeFmt(fmt)
            sendRaw(if (f.isEmpty()) EDIT + msgId + SEP + newText else EDIT + msgId + SEP + f + SEP + newText)
        }
        error = null
        updateMsg(cid, msgId) { it.copy(text = newText, edited = true, fmt = fmt) }
    }

    fun deleteMessage(msgId: String, forAll: Boolean) {
        val cid = currentChatId ?: return
        val m = findMsg(msgId) ?: return
        if (forAll && m.mine && cid == liveChatId && channelOpen()) sendRaw(DEL + msgId)
        updateMsg(cid, msgId) { null }
    }

    /** Куда можно переслать: «Избранное» и чат с тем, кто сейчас в сети. */
    fun forwardTargets(): List<ChatItem> =
        chats.filter { it.id != currentChatId && (it.id == SAVED_ID || it.id == liveChatId) }

    fun forward(msgId: String, targetId: String) {
        val m = findMsg(msgId) ?: return
        if (targetId == SAVED_ID) {
            addMsg(SAVED_ID, Msg(m.text, true, fmt = m.fmt))
        } else if (targetId == liveChatId && channelOpen()) {
            val nm = Msg(m.text, true, fmt = m.fmt)
            sendRaw(wireMsg(nm))
            addMsg(targetId, nm)
        } else {
            error = "Нет соединения"
        }
    }

    fun isMuted(id: String?): Boolean = id != null && muted.contains(id)

    fun unmuteAll() {
        muted.clear()
        prefs.edit().putStringSet("muted", emptySet()).apply()
    }

    fun toggleMute(id: String) {
        if (!muted.remove(id)) muted.add(id)
        prefs.edit().putStringSet("muted", muted.toSet()).apply()
    }

    private fun bgFile(id: String) =
        File(getApplication<Application>().filesDir, "bg_" + id.replace(Regex("[^A-Za-z0-9_-]"), "_") + ".jpg")

    /** Применяет выбранное фото как фон чата (или общий фон, если id = GLOBAL_ID). */
    /** Читает картинку с уменьшением, чтобы большие обои не убивали приложение по памяти. */
    private fun decodeSampled(path: String, maxSide: Int): Bitmap? {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, o)
        var s = 1
        while (maxOf(o.outWidth, o.outHeight) / s > maxSide) s *= 2
        return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = s })
    }

    fun applyBgImage(chatId: String, bmp: Bitmap, p: BgParams) {
        io.execute {
            // сначала пишем во временный файл и только потом подменяем — обои не пропадут при сбое
            val ok = try {
                val f = bgFile(chatId)
                val tmp = File(f.parentFile, f.name + ".tmp")
                tmp.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                f.delete()
                tmp.renameTo(f)
            } catch (_: Throwable) {
                false
            }
            // настройки пишем сразу и синхронно (commit), чтобы они не потерялись при закрытии приложения
            prefs.edit().remove("bg_$chatId").putString("bgp_$chatId", p.encode()).commit()
            ui.post {
                chatBg.remove(chatId)
                chatBgParams[chatId] = p
                if (ok) chatBgImage[chatId] = bmp else error = "Не удалось сохранить обои"
            }
        }
    }

    fun bgParams(id: String?): BgParams = (id?.let { chatBgParams[it] }) ?: BgParams()

    fun setBgParams(id: String, p: BgParams) {
        chatBgParams[id] = p
        val enc = p.encode()
        io.execute { prefs.edit().putString("bgp_$id", enc).commit() }
    }

    fun setNick(id: String, nick: String) {
        val i = chats.indexOfFirst { it.id == id }
        if (i < 0) return
        chats[i] = chats[i].copy(nick = nick.trim().ifEmpty { null })
        saveChats()
    }

    fun toggleBlock(id: String) {
        val i = chats.indexOfFirst { it.id == id }
        if (i < 0 || id == SAVED_ID) return
        chats[i] = chats[i].copy(blocked = !chats[i].blocked)
        saveChats()
    }

    fun setBg(id: String, index: Int) {
        chatBgImage.remove(id)
        if (index < 0) chatBg.remove(id) else chatBg[id] = index
        io.execute {
            bgFile(id).delete()
            val e = prefs.edit()
            if (index < 0) e.remove("bg_$id") else e.putInt("bg_$id", index)
            e.commit()
        }
    }

    // ---------- Навигация по чатам ----------
    fun openChat(id: String) {
        purgeOld()
        currentChatId = id
        showPeer = false
        error = null
        step = Step.CHAT
    }

    /** Выход из чата. Живое соединение при этом закрывается, история остаётся. */
    fun leaveChat() {
        val live = testMode || liveChatId != null
        if (live) startHost() else {
            currentChatId = null
            error = null
            showPeer = false
            step = Step.MAIN
        }
        tab = Tab.CHATS
    }

    // ---------- Профиль ----------
    fun saveName(n: String) {
        myName = n
        prefs.edit().putString("name", n).apply()
    }

    fun saveSurname(s: String) {
        mySurname = s
        prefs.edit().putString("surname", s).apply()
    }

    fun saveBio(s: String) {
        myBio = s
        prefs.edit().putString("bio", s).apply()
    }

    fun saveBirth(s: String) {
        myBirth = s
        prefs.edit().putString("birth", s).apply()
    }

    fun savePseudo(s: String) {
        myPseudo = s
        prefs.edit().putString("pseudo", s).apply()
    }

    fun saveTag(s: String) {
        myTag = s
        prefs.edit().putString("mytag", s).apply()
    }

    /** Первый символ-эмодзи строки (с модификаторами): лимит «один эмодзи». */
    private fun firstGrapheme(s: String): String {
        val t = s.trim()
        if (t.isEmpty()) return ""
        val it = java.text.BreakIterator.getCharacterInstance()
        it.setText(t)
        return t.substring(0, it.next())
    }

    fun saveStatus(s: String) {
        myStatus = firstGrapheme(s)
        prefs.edit().putString("mystatus", myStatus).apply()
    }

    fun saveBgEmoji(s: String) {
        myBgEmoji = firstGrapheme(s)
        prefs.edit().putString("mybg", myBgEmoji).apply()
    }

    fun updateQuickReact(e: String) {
        quickReact = e
        prefs.edit().putString("quick", e).apply()
    }

    fun updateSwipe(left: Boolean, a: String) {
        if (left) { swipeLeft = a; prefs.edit().putString("sw_l", a).apply() }
        else { swipeRight = a; prefs.edit().putString("sw_r", a).apply() }
    }

    fun toggleArchive(id: String) {
        val i = chats.indexOfFirst { it.id == id }
        if (i < 0 || id == SAVED_ID) return
        chats[i] = chats[i].copy(archived = !chats[i].archived, pinned = false)
        saveChats()
    }

    fun toggleChatPin(id: String) {
        val i = chats.indexOfFirst { it.id == id }
        if (i < 0) return
        chats[i] = chats[i].copy(pinned = !chats[i].pinned)
        saveChats()
    }

    fun setChatAutoDel(id: String, hours: Int) {
        val i = chats.indexOfFirst { it.id == id }
        if (i < 0) return
        chats[i] = chats[i].copy(autoDel = hours)
        saveChats()
        purgeOld()
    }

    /** Занятое место по категориям (байты). */
    fun storageStats(): List<Pair<String, Long>> {
        val dir = getApplication<Application>().filesDir
        var bg = 0L
        var av = 0L
        var other = 0L
        dir.listFiles()?.forEach { f ->
            when {
                f.name.startsWith("bg_") -> bg += f.length()
                f.name.startsWith("avatar") -> av += f.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                f != file -> other += f.length()
            }
        }
        return listOf(
            "Сообщения" to file.length(),
            "Обои чатов" to bg,
            "Фото профиля" to av,
            "Прочее" to other
        )
    }

    fun saveGreeting(s: String) {
        myGreeting = s
        prefs.edit().putString("greeting", s).apply()
    }

    private fun loadLinks() {
        try {
            val a = JSONArray(prefs.getString("links", "[]") ?: "[]")
            for (i in 0 until a.length()) myLinks.add(a.getString(i))
        } catch (_: Exception) {
        }
    }

    private fun saveLinks() {
        prefs.edit().putString("links", JSONArray(myLinks.toList()).toString()).apply()
    }

    fun addLink(e: String) {
        myLinks.add(e)
        saveLinks()
    }

    fun removeLink(i: Int) {
        if (i in myLinks.indices) {
            myLinks.removeAt(i)
            saveLinks()
        }
    }

    // ---------- Настройки ----------
    fun updateVibrate(v: Boolean) {
        vibrate = v
        prefs.edit().putBoolean("vibrate", v).apply()
    }

    fun updateKeepScreenOn(v: Boolean) {
        keepScreenOn = v
        prefs.edit().putBoolean("keep_on", v).apply()
    }

    fun updateShowTime(v: Boolean) {
        showTime = v
        prefs.edit().putBoolean("show_time", v).apply()
    }

    fun updateGarland(v: Boolean) {
        showGarland = v
        prefs.edit().putBoolean("garland", v).apply()
    }

    fun updateSnow(v: Boolean) {
        showSnow = v
        prefs.edit().putBoolean("snow", v).apply()
    }

    fun updateShowOnline(v: Boolean) {
        showOnline = v
        prefs.edit().putBoolean("show_online", v).apply()
    }

    fun updateShowBirth(v: Boolean) {
        showBirth = v
        prefs.edit().putBoolean("show_birth", v).apply()
    }

    fun updateShowBio(v: Boolean) {
        showBio = v
        prefs.edit().putBoolean("show_bio", v).apply()
    }

    fun updateAutoDelete(hours: Int) {
        autoDeleteHours = hours
        prefs.edit().putInt("auto_del", hours).apply()
        purgeOld()
    }

    fun saveTheme(s: String) {
        theme = s
        prefs.edit().putString("theme", s).apply()
    }

    fun saveStun(s: String) {
        stunServer = s
        prefs.edit().putString("stun", s).apply()
    }

    // ---------- Аватарка ----------
    /** Рисует квадратную аватарку из исходного фото с учётом настроек. */
    fun renderAvatar(src: Bitmap, p: AvatarParams, size: Int = 256): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(out)
        c.drawColor(0xFF1B1E24.toInt())
        val w = src.width.toFloat()
        val h = src.height.toFloat()
        val base = size / minOf(w, h)
        val m = android.graphics.Matrix()
        m.postTranslate(-w / 2f, -h / 2f)
        m.postScale(if (p.flipH) -1f else 1f, if (p.flipV) -1f else 1f)
        m.postRotate(p.rot.toFloat())
        m.postScale(base * p.zoom, base * p.zoom)
        m.postTranslate(size / 2f + p.offX * size / 2f, size / 2f + p.offY * size / 2f)
        val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG or android.graphics.Paint.ANTI_ALIAS_FLAG)
        c.drawBitmap(src, m, paint)
        return out
    }

    /** Читает картинку из галереи, уменьшая её до max пикселей по большей стороне. */
    fun loadImage(uri: Uri, max: Int, cb: (Bitmap?) -> Unit) {
        val ctx = getApplication<Application>()
        io.execute {
            val bmp = try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                ctx.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / sample > max) sample *= 2
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                ctx.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            } catch (_: Exception) {
                null
            }
            main.post { cb(bmp) }
        }
    }

    // ---------- Несколько аватарок, анимация, эмодзи ----------
    private fun avFile(id: String, n: Int) = File(avDir, "${id}_$n.jpg")

    private fun saveAvatarMeta() {
        val a = JSONArray()
        for (x in avatars) {
            a.put(
                JSONObject().put("i", x.id).put("k", x.kind).put("e", x.emoji)
                    .put("c", x.color).put("n", x.frames).put("f", x.fps)
            )
        }
        prefs.edit().putString("avatars", a.toString()).putInt("av_idx", avatarIdx).apply()
    }

    private fun loadAvatars() {
        try {
            val a = JSONArray(prefs.getString("avatars", "[]") ?: "[]")
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                avatars.add(
                    AvatarItem(
                        o.getString("i"), o.getString("k"), o.optString("e", ""), o.optInt("c", 0),
                        o.optInt("n", 1).coerceIn(1, 60), o.optInt("f", 10).coerceIn(1, 30)
                    )
                )
            }
        } catch (_: Exception) {
        }
        // перенос старой единственной аватарки в новый список
        if (avatars.isEmpty() && avatarFile.exists()) {
            val id = UUID.randomUUID().toString()
            try {
                avatarFile.copyTo(avFile(id, 0), overwrite = true)
                avatars.add(AvatarItem(id, "img"))
                avatarIdx = 0
                saveAvatarMeta()
            } catch (_: Exception) {
            }
        }
        avatarIdx = avatarIdx.coerceIn(0, maxOf(0, avatars.lastIndex))
        val items = avatars.toList()
        io.execute {
            for (x in items) {
                try {
                    decodeSampled(avFile(x.id, 0).path, 360)?.let { b -> ui.post { avatarThumbs[x.id] = b } }
                } catch (_: Exception) {
                }
            }
            loadCurrentFrames()
        }
    }

    /** Читает кадры выбранной аватарки с диска (вызывать в фоне). */
    private fun loadCurrentFrames() {
        val x = avatars.getOrNull(avatarIdx)
        if (x == null) {
            ui.post { myAvatarFrames = emptyList(); myAvatar = null }
            return
        }
        val fr = ArrayList<Bitmap>()
        for (n in 0 until x.frames) {
            try {
                BitmapFactory.decodeFile(avFile(x.id, n).path)?.let { fr.add(it) }
            } catch (_: Exception) {
            }
        }
        ui.post {
            myAvatarFrames = if (fr.size > 1) fr else emptyList()
            myAvatar = fr.firstOrNull()
        }
        try {
            fr.firstOrNull()?.let { b ->
                avatarFile.outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            }
        } catch (_: Exception) {
        }
    }

    fun selectAvatar(i: Int) {
        if (i !in avatars.indices) return
        avatarIdx = i
        saveAvatarMeta()
        io.execute { loadCurrentFrames() }
    }

    /** GIF → набор кадров (до 6 секунд, около 10 кадров в секунду). */
    private fun decodeGifFrames(uri: Uri, maxSide: Int): Pair<List<Bitmap>, Int>? {
        val ctx = getApplication<Application>()
        val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        if (bytes.size > 20_000_000) return null
        @Suppress("DEPRECATION")
        val movie = android.graphics.Movie.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val dur = movie.duration()
        val w = movie.width()
        val h = movie.height()
        if (dur <= 0 || w <= 0 || h <= 0) return null
        val scale = minOf(1f, maxSide / maxOf(w, h).toFloat())
        val bw = (w * scale).toInt().coerceAtLeast(1)
        val bh = (h * scale).toInt().coerceAtLeast(1)
        val len = minOf(dur, 6000)
        val n = (len / 100).coerceIn(2, 40)
        val out = ArrayList<Bitmap>()
        for (i in 0 until n) {
            val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
            val c = android.graphics.Canvas(bmp)
            c.drawColor(0xFF1B1E24.toInt())
            c.scale(scale, scale)
            movie.setTime(i * len / n)
            movie.draw(c, 0f, 0f)
            out.add(bmp)
        }
        return out to (n * 1000 / len).coerceIn(2, 24)
    }

    /** Короткое видео → набор кадров (до 5 секунд, 8 кадров в секунду). */
    private fun decodeVideoFrames(uri: Uri, maxSide: Int): Pair<List<Bitmap>, Int>? {
        val r = android.media.MediaMetadataRetriever()
        try {
            r.setDataSource(getApplication<Application>(), uri)
            val dur = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                ?: return null
            val len = minOf(dur, 5000L)
            val n = (len / 125).toInt().coerceIn(2, 40)
            val out = ArrayList<Bitmap>()
            for (i in 0 until n) {
                val f = r.getFrameAtTime(i * len / n * 1000, android.media.MediaMetadataRetriever.OPTION_CLOSEST)
                    ?: continue
                val s = minOf(1f, maxSide / maxOf(f.width, f.height).toFloat())
                out.add(
                    if (s < 1f) Bitmap.createScaledBitmap(f, (f.width * s).toInt().coerceAtLeast(1), (f.height * s).toInt().coerceAtLeast(1), true)
                    else f
                )
            }
            return if (out.size > 1) out to 8 else null
        } finally {
            try { r.release() } catch (_: Exception) {}
        }
    }

    /** Фото/GIF/видео выбраны в галерее: открывается экран обрезки. */
    fun pickAvatar(uri: Uri) {
        if (avatars.size >= 10) {
            error = "Можно хранить до 10 фото профиля"
            return
        }
        val ctx = getApplication<Application>()
        val type = (try { ctx.contentResolver.getType(uri) } catch (_: Exception) { null }) ?: ""
        if (type.startsWith("video/") || type == "image/gif") {
            io.execute {
                val res = try {
                    if (type == "image/gif") decodeGifFrames(uri, 480) else decodeVideoFrames(uri, 480)
                } catch (_: Throwable) {
                    null
                }
                ui.post {
                    if (res != null && res.first.size > 1) {
                        pendingFps = res.second
                        pendingFrames = res.first
                        pendingAvatar = res.first[0]
                    } else if (type == "image/gif") {
                        loadImage(uri, 1280) { if (it != null) { pendingFrames = null; pendingAvatar = it } }
                    } else {
                        error = "Не удалось прочитать видео"
                    }
                }
            }
        } else {
            loadImage(uri, 1280) { if (it != null) { pendingFrames = null; pendingAvatar = it } }
        }
    }

    /** Несколько фото сразу: каждое по очереди открывается на обрезку. */
    fun pickAvatars(uris: List<Uri>) {
        if (uris.isEmpty()) return
        avatarQueue.clear()
        val room = (10 - avatars.size).coerceAtLeast(0)
        uris.take(room).forEach { avatarQueue.addLast(it) }
        if (uris.size > room) error = "Можно хранить до 10 фото профиля"
        nextQueuedAvatar()
    }

    private fun nextQueuedAvatar() {
        val u = avatarQueue.removeFirstOrNull() ?: return
        pickAvatar(u)
    }

    fun cancelAvatar() {
        pendingAvatar = null
        pendingFrames = null
        avatarQueue.clear()
    }

    /** Все кадры аватарки (для анимированных — несколько) для просмотрщика. */
    fun loadAvatarFrames(x: AvatarItem): List<Bitmap> {
        val out = ArrayList<Bitmap>()
        for (n in 0 until x.frames) {
            try { BitmapFactory.decodeFile(avFile(x.id, n).path)?.let { out.add(it) } } catch (_: Throwable) {}
        }
        return out
    }

    /** Полное изображение аватарки для просмотрщика (первый кадр). */
    fun loadAvatarFull(id: String): Bitmap? =
        try { BitmapFactory.decodeFile(avFile(id, 0).path) } catch (_: Throwable) { null }

    fun commitAvatar(p: AvatarParams) {
        val src = pendingAvatar ?: return
        val frames = pendingFrames
        val fps = pendingFps
        pendingAvatar = null
        pendingFrames = null
        ui.post { nextQueuedAvatar() }
        io.execute {
            try {
                val id = UUID.randomUUID().toString()
                avatarSrcFile.outputStream().use { src.compress(Bitmap.CompressFormat.JPEG, 92, it) }
                val list = if (frames != null && frames.size > 1) frames else listOf(src)
                val size = if (list.size > 1) 256 else 720
                var first: Bitmap? = null
                list.forEachIndexed { n, f ->
                    val out = renderAvatar(f, p, size)
                    if (n == 0) first = out
                    avFile(id, n).outputStream().use { out.compress(Bitmap.CompressFormat.JPEG, 88, it) }
                }
                val item = AvatarItem(id, if (list.size > 1) "anim" else "img", frames = list.size, fps = fps)
                ui.post {
                    avatars.add(item)
                    first?.let { avatarThumbs[id] = it }
                    avatarIdx = avatars.lastIndex
                    avatarParams = p
                    saveAvatarMeta()
                    io.execute { loadCurrentFrames() }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun removeAvatar() = removeAvatarAt(avatarIdx)

    fun removeAvatarAt(i: Int) {
        val x = avatars.getOrNull(i) ?: return
        avatars.removeAt(i)
        avatarThumbs.remove(x.id)
        io.execute { for (n in 0 until x.frames) avFile(x.id, n).delete() }
        if (i < avatarIdx) avatarIdx -= 1
        avatarIdx = avatarIdx.coerceIn(0, maxOf(0, avatars.lastIndex))
        if (avatars.isEmpty()) {
            avatarFile.delete()
            avatarSrcFile.delete()
            avatarParams = AvatarParams()
            prefs.edit().remove("av_params").apply()
        }
        saveAvatarMeta()
        io.execute { loadCurrentFrames() }
    }

    // ---------- Внешний вид ----------
    fun updateAccent(v: Int) {
        accent = v
        prefs.edit().putInt("accent", v).apply()
    }

    fun updateFont(v: Int) {
        fontSize = v
        prefs.edit().putInt("font", v).apply()
    }

    fun updateRadius(v: Int) {
        bubbleRadius = v
        prefs.edit().putInt("radius", v).apply()
    }

    fun updateAvatarRound(v: Boolean) {
        avatarRound = v
        prefs.edit().putBoolean("av_round", v).apply()
    }

    fun resetSettings() {
        vibrate = true
        keepScreenOn = true
        showTime = true
        showGarland = true
        showSnow = true
        stunServer = DEFAULT_STUN
        accent = 0
        fontSize = 16
        bubbleRadius = 14
        avatarRound = true
        theme = DEFAULT_THEME
        prefs.edit()
            .remove("vibrate").remove("keep_on").remove("show_time").remove("garland").remove("snow").remove("stun")
            .remove("accent").remove("font").remove("radius").remove("av_round").remove("theme")
            .apply()
    }

    fun clearAllHistory() {
        for (i in chats.indices) chats[i] = chats[i].copy(messages = emptyList())
        saveChats()
    }

    // ---------- Резервная копия ----------
    fun exportBackup(uri: Uri, done: (Boolean) -> Unit) {
        val ctx = getApplication<Application>()
        val json = JSONObject()
            .put("v", 2)
            .put("id", myId)
            .put("name", myName)
            .put("surname", mySurname)
            .put("bio", myBio)
            .put("birth", myBirth)
            .put("pseudo", myPseudo)
            .put("mytag", myTag)
            .put("mystatus", myStatus)
            .put("mybg", myBgEmoji)
            .put("greeting", myGreeting)
            .put("links", JSONArray(myLinks.toList()))
            .put("chats", chatsJson())
            .put("muted", JSONArray(muted.toList()))
            .put(
                "settings", JSONObject()
                    .put("vibrate", vibrate).put("keep_on", keepScreenOn).put("show_time", showTime)
                    .put("garland", showGarland).put("snow", showSnow)
                    .put("stun", stunServer).put("accent", accent).put("font", fontSize)
                    .put("radius", bubbleRadius).put("av_round", avatarRound)
                    .put("theme", theme).put("show_online", showOnline)
                    .put("show_birth", showBirth).put("show_bio", showBio)
                    .put("auto_del", autoDeleteHours)
                    .put("quick", quickReact).put("sw_l", swipeLeft).put("sw_r", swipeRight)
            )
            .toString()
        io.execute {
            val ok = try {
                ctx.contentResolver.openOutputStream(uri)?.use {
                    it.write(json.toByteArray(Charsets.UTF_8))
                } != null
            } catch (_: Exception) {
                false
            }
            main.post { done(ok) }
        }
    }

    fun importBackup(uri: Uri, done: (Boolean) -> Unit) {
        val ctx = getApplication<Application>()
        io.execute {
            try {
                val text = ctx.contentResolver.openInputStream(uri)?.use {
                    it.readBytes().toString(Charsets.UTF_8)
                } ?: throw IllegalStateException("no stream")
                val o = JSONObject(text)
                val list = parseChats(o.getJSONArray("chats"))
                main.post {
                    applyBackup(o, list)
                    done(true)
                }
            } catch (_: Exception) {
                main.post { done(false) }
            }
        }
    }

    private fun applyBackup(o: JSONObject, list: List<ChatItem>) {
        val bid = o.optString("id", "")
        if (bid.isNotBlank()) {
            myId = bid
            prefs.edit().putString("id", bid).apply()
        }
        val bn = o.optString("name", "")
        if (bn.isNotBlank()) saveName(bn)
        if (o.has("surname")) saveSurname(o.optString("surname", ""))
        if (o.has("bio")) saveBio(o.optString("bio", ""))
        if (o.has("birth")) saveBirth(o.optString("birth", ""))
        if (o.has("pseudo")) savePseudo(o.optString("pseudo", ""))
        if (o.has("mytag")) saveTag(o.optString("mytag", ""))
        if (o.has("mystatus")) saveStatus(o.optString("mystatus", ""))
        if (o.has("mybg")) saveBgEmoji(o.optString("mybg", ""))
        if (o.has("greeting")) saveGreeting(o.optString("greeting", ""))
        o.optJSONArray("links")?.let { a ->
            myLinks.clear()
            for (i in 0 until a.length()) myLinks.add(a.getString(i))
            saveLinks()
        }
        o.optJSONObject("settings")?.let { st ->
            updateVibrate(st.optBoolean("vibrate", vibrate))
            updateKeepScreenOn(st.optBoolean("keep_on", keepScreenOn))
            updateShowTime(st.optBoolean("show_time", showTime))
            updateGarland(st.optBoolean("garland", showGarland))
            updateSnow(st.optBoolean("snow", showSnow))
            saveStun(st.optString("stun", stunServer))
            updateAccent(st.optInt("accent", accent))
            updateFont(st.optInt("font", fontSize))
            updateRadius(st.optInt("radius", bubbleRadius))
            updateAvatarRound(st.optBoolean("av_round", avatarRound))
            saveTheme(st.optString("theme", theme))
            updateShowOnline(st.optBoolean("show_online", showOnline))
            updateShowBirth(st.optBoolean("show_birth", showBirth))
            updateShowBio(st.optBoolean("show_bio", showBio))
            autoDeleteHours = st.optInt("auto_del", autoDeleteHours)
            prefs.edit().putInt("auto_del", autoDeleteHours).apply()
            updateQuickReact(st.optString("quick", quickReact))
            updateSwipe(true, st.optString("sw_l", swipeLeft))
            updateSwipe(false, st.optString("sw_r", swipeRight))
        }
        o.optJSONArray("muted")?.let { arr ->
            muted.clear()
            for (i in 0 until arr.length()) muted.add(arr.getString(i))
            prefs.edit().putStringSet("muted", muted.toSet()).apply()
        }
        chats.clear()
        chats.addAll(list)
        if (chats.none { it.id == SAVED_ID }) chats.add(ChatItem(SAVED_ID, "Избранное", emptyList()))
        saveChats()
        purgeOld()
        startHost()
        tab = Tab.CHATS
    }

    /** Приводит введённый адрес к виду stun:host:port; пусто — значение по умолчанию. */
    private fun normalizedStun(): String {
        val s = stunServer.trim()
        return when {
            s.isEmpty() -> DEFAULT_STUN
            s.startsWith("stun:") || s.startsWith("stuns:") -> s
            else -> "stun:$s"
        }
    }

    // ---------- Общее ----------
    private fun closeConnection() {
        gen++
        main.removeCallbacksAndMessages(null)
        discTimer = null
        pairing = false
        try { channel?.close() } catch (_: Exception) {}
        try { pc?.close() } catch (_: Exception) {}
        channel = null
        pc = null
        testMode = false
        testMessages.clear()
        qrDone = false
        connected = true
        liveChatId = null
        currentChatId = null
        showPeer = false
        qr = null
        qrText = null
        error = null
        fx = null
    }

    /** Возврат на главный экран: готовим новый QR. */
    fun reset() = startHost()

    fun startHost() {
        lastOfferBody = null
        closeConnection()
        step = Step.MAIN
        val conn = createPc()
        if (conn == null) {
            error = "Не удалось создать соединение"
            return
        }
        setupChannel(conn.createDataChannel("chat", DataChannel.Init()))
        conn.createOffer(object : SdpAdapter() {
            override fun onCreateSuccess(p0: SessionDescription?) {
                setLocalAndWait(p0)
            }
            override fun onCreateFailure(p0: String?) {
                main.post { error = "Не удалось создать QR: $p0" }
            }
        }, MediaConstraints())
    }

    // ---------- Тестовый режим ----------
    fun startTest() {
        closeConnection()
        testMode = true
        testMessages.add(Msg("Привет! Это тестовый режим. Напиши что-нибудь.", false))
        step = Step.CHAT
    }

    // ---------- Сканирование ----------
    fun onScanned(code: String) {
        val text = code.trim()
        if (testMode || step == Step.CHAT) return
        if (step == Step.SHOW_ANSWER) {
            fail("Сейчас ждём, пока друг отсканирует ваш ответный код.")
            return
        }
        when {
            text.startsWith("O|") -> {
                if (pairing) {
                    fail("Соединение уже устанавливается. Подождите или нажмите «Начать заново».")
                } else if (text == qrText) {
                    fail("Это ваш собственный код. Покажите его другу или отсканируйте код друга.")
                } else acceptOffer(text.drop(2))
            }
            text.startsWith("A|") -> acceptAnswer(text.drop(2))
            else -> fail("Это не QR-код QRchat")
        }
    }

    private fun acceptOffer(body: String) {
        lastOfferBody = body
        val sdp = try { unpack(true, body) } catch (e: Exception) {
            fail("Не удалось прочитать QR-код")
            return
        }
        closeConnection()
        step = Step.SHOW_ANSWER
        val conn = createPc()
        if (conn == null) {
            startHost()
            error = "Не удалось создать соединение"
            return
        }
        conn.setRemoteDescription(object : SdpAdapter() {
            override fun onSetSuccess() {
                conn.createAnswer(object : SdpAdapter() {
                    override fun onCreateSuccess(p0: SessionDescription?) {
                        setLocalAndWait(p0)
                    }
                    override fun onCreateFailure(p0: String?) {
                        main.post {
                            startHost()
                            error = "Ошибка соединения: $p0"
                        }
                    }
                }, MediaConstraints())
            }
            override fun onSetFailure(p0: String?) {
                main.post {
                    startHost()
                    error = "Ошибка соединения: $p0"
                }
            }
        }, SessionDescription(SessionDescription.Type.OFFER, sdp))
    }

    private fun acceptAnswer(body: String) {
        val conn = pc
        if (pairing) {
            fail("Ответ уже принят — ждём соединения.")
            return
        }
        if (step != Step.MAIN || conn == null) {
            fail("Сейчас этот код не нужен. Сначала покажите свой QR другу.")
            return
        }
        if (qrText == null) {
            fail("Ваш код ещё создаётся — подождите секунду.")
            return
        }
        val answer = try {
            SessionDescription(SessionDescription.Type.ANSWER, unpack(false, body))
        } catch (e: Exception) {
            fail("Не удалось прочитать QR-код")
            return
        }
        error = null
        val g = gen
        conn.setRemoteDescription(object : SdpAdapter() {
            override fun onSetSuccess() {
                main.post {
                    if (g != gen) return@post
                    pairing = true
                    // если за 25 секунд чат не открылся — выходим на свежий QR
                    main.postDelayed(pairTimeout, 25000)
                }
            }
            override fun onSetFailure(p0: String?) {
                main.post {
                    if (g == gen) pairFail("Этот ответ не подошёл. Покажите код другу заново.")
                }
            }
        }, answer)
    }

    // ---------- Сообщения ----------
    private fun showFx(effect: String?, msgId: String? = null) {
        if (effect != null) fx = Fx(effect, System.nanoTime(), msgId)
    }

    /** Сообщение в «проводе»: старый формат без форматирования, новый — с полем fmt перед текстом. */
    private fun wireMsg(m: Msg): String {
        val f = encodeFmt(m.fmt)
        val head = MSG + m.id + SEP + (m.replyTo ?: "") + SEP + (m.effect ?: "")
        return if (f.isEmpty()) head + SEP + m.text else head + SEP + f + SEP + m.text
    }

    fun send(text: String, replyTo: String? = null, effect: String? = null, fmt: List<Fmt> = emptyList()) {
        if (text.isBlank()) return
        if (testMode) {
            testMessages.add(Msg(text, true, replyTo = replyTo, fmt = fmt))
            main.postDelayed({ testMessages.add(Msg("Эхо: $text", false)) }, 700)
            return
        }
        if (currentChatId == SAVED_ID) {
            val sm = Msg(text, true, replyTo = replyTo, effect = effect, fmt = fmt)
            addMsg(SAVED_ID, sm)
            showFx(effect, sm.id)
            return
        }
        val id = liveChatId
        if (id == null || id != currentChatId || channel?.state() != DataChannel.State.OPEN) {
            error = "Нет соединения"
            return
        }
        if (currentChat?.blocked == true) {
            error = "Контакт заблокирован"
            return
        }
        error = null
        val msg = Msg(text, true, replyTo = replyTo, effect = effect, fmt = fmt)
        sendRaw(wireMsg(msg))
        addMsg(id, msg)
        showFx(effect, msg.id)
    }

    // ---------- Отложенные сообщения ----------
    fun schedule(text: String, fmt: List<Fmt>, replyTo: String?, effect: String?, at: Long) {
        val cid = currentChatId ?: return
        if (testMode || text.isBlank()) return
        val i = chats.indexOfFirst { it.id == cid }
        if (i < 0) return
        val s = Sched(UUID.randomUUID().toString(), text, fmt, replyTo, effect, at)
        chats[i] = chats[i].copy(scheduled = (chats[i].scheduled + s).sortedBy { it.at })
        saveChats()
        flushScheduled()
    }

    fun cancelScheduled(chatId: String, id: String) {
        val i = chats.indexOfFirst { it.id == chatId }
        if (i < 0) return
        chats[i] = chats[i].copy(scheduled = chats[i].scheduled.filter { it.id != id })
        saveChats()
    }

    fun rescheduled(chatId: String, id: String, at: Long) {
        val i = chats.indexOfFirst { it.id == chatId }
        if (i < 0) return
        chats[i] = chats[i].copy(
            scheduled = chats[i].scheduled.map { if (it.id == id) it.copy(at = at) else it }.sortedBy { it.at }
        )
        saveChats()
        flushScheduled()
    }

    fun sendScheduledNow(chatId: String, id: String) = rescheduled(chatId, id, System.currentTimeMillis())

    /** Отправляет всё, что уже пора, если сейчас есть соединение с этим чатом (или это «Избранное»). */
    private fun flushScheduled() {
        val now = System.currentTimeMillis()
        val ids = chats.filter { c -> c.scheduled.any { it.at <= now } }.map { it.id }
        for (cid in ids) {
            val c = chats.firstOrNull { it.id == cid } ?: continue
            val deliver = cid == SAVED_ID || (cid == liveChatId && channelOpen() && !c.blocked)
            if (!deliver) continue
            val sent = HashSet<String>()
            for (s in c.scheduled.filter { it.at <= now }) {
                val m = Msg(s.text, true, replyTo = s.replyTo, effect = s.effect, fmt = s.fmt)
                if (cid != SAVED_ID) sendRaw(wireMsg(m))
                addMsg(cid, m)
                sent.add(s.id)
            }
            val j = chats.indexOfFirst { it.id == cid }
            if (j >= 0) {
                chats[j] = chats[j].copy(scheduled = chats[j].scheduled.filter { it.id !in sent })
                saveChats()
            }
        }
    }

    /** Наша «визитка», которая уходит собеседнику сразу после соединения. */
    private fun helloPayload(): String {
        val full = (myName + " " + mySurname).trim()
        val o = JSONObject()
            .put("id", myId)
            .put("n", full)
            .put("p", myPseudo)
            .put("t", myTag)
            .put("s", myStatus)
            .put("e", myBgEmoji)
            .put("o", showOnline)
            .put("l", JSONArray(myLinks.toList()))
        if (showBio) o.put("b", myBio)
        if (showBirth) o.put("d", myBirth)
        return HELLO + o.toString()
    }

    /**
     * Собеседник представился: создаём/находим чат и открываем его.
     * Новый формат — JSON; старый «id|имя» тоже понимаем.
     */
    private fun onHello(payload: String) {
        val id: String
        var name: String
        var bio = ""
        var birth = ""
        var pseudo = ""
        var tag = ""
        var status = ""
        var links: List<String> = emptyList()
        var online = true
        var bgEmoji = ""
        if (payload.startsWith("{")) {
            try {
                val o = JSONObject(payload)
                id = o.optString("id", "").ifEmpty { "peer-" + payload.hashCode() }
                name = o.optString("n", "")
                pseudo = o.optString("p", "")
                tag = o.optString("t", "")
                status = o.optString("s", "")
                bio = o.optString("b", "")
                birth = o.optString("d", "")
                online = o.optBoolean("o", true)
                bgEmoji = o.optString("e", "")
                val a = o.optJSONArray("l")
                if (a != null) links = (0 until a.length()).map { a.getString(it) }
            } catch (_: Exception) {
                return
            }
        } else {
            val sep = payload.indexOf('|')
            id = if (sep > 0) payload.substring(0, sep) else "peer-" + payload.hashCode()
            name = if (sep > 0) payload.substring(sep + 1) else payload
        }
        name = name.ifBlank { "Без имени" }
        if (chats.firstOrNull { it.id == id }?.blocked == true) {
            startHost()
            error = "Контакт заблокирован. Разблокируйте его в профиле."
            return
        }
        ensureChat(id, name, bio, birth, pseudo, tag, status, links, online, bgEmoji)
        main.removeCallbacks(pairTimeout)
        pairing = false
        currentChatId = id
        liveChatId = id
        connected = true
        error = null
        step = Step.CHAT

        // приветствие: уходит само, если чат ещё пустой
        val greet = myGreeting.trim()
        if (greet.isNotEmpty() && channelOpen() &&
            chats.firstOrNull { it.id == id }?.messages?.isEmpty() == true
        ) {
            val msg = Msg(greet, true)
            sendRaw(MSG + msg.id + SEP + "" + SEP + "" + SEP + greet)
            addMsg(id, msg)
        }
    }

    private fun onIncoming(
        text: String, msgId: String? = null, replyTo: String? = null, effect: String? = null,
        fmt: List<Fmt> = emptyList()
    ) {
        val id = liveChatId ?: return
        if (msgId != null && chats.firstOrNull { it.id == id }?.messages?.any { it.id == msgId } == true) return
        val im = if (msgId != null) Msg(text, false, id = msgId, replyTo = replyTo, effect = effect, fmt = fmt)
        else Msg(text, false, effect = effect, fmt = fmt)
        addMsg(id, im)
        // эффект показывается один раз, и только если чат открыт
        if (effect != null && step == Step.CHAT && currentChatId == id && !showPeer) showFx(effect, im.id)
    }

    private fun onWire(s: String) {
        if (!s.startsWith(HELLO) && chats.firstOrNull { it.id == liveChatId }?.blocked == true) return
        when {
            s.startsWith(HELLO) -> onHello(s.drop(1))
            s.startsWith(MSG) -> {
                val p = s.drop(1).split(SEP, limit = 5)
                if (p.size == 5) onIncoming(p[4], p[0], p[1].ifEmpty { null }, p[2].ifEmpty { null }, decodeFmt(p[3], p[4].length))
                else if (p.size == 4) onIncoming(p[3], p[0], p[1].ifEmpty { null }, p[2].ifEmpty { null })
                else if (p.size == 3) onIncoming(p[2], p[0], p[1].ifEmpty { null })
            }
            s.startsWith(EDIT) -> {
                val p = s.drop(1).split(SEP, limit = 3)
                val id = liveChatId
                if (p.size == 3 && id != null) {
                    val fm = decodeFmt(p[1], p[2].length)
                    updateMsg(id, p[0]) { if (it.mine) it else it.copy(text = p[2], edited = true, fmt = fm) }
                } else if (p.size == 2 && id != null) {
                    updateMsg(id, p[0]) { if (it.mine) it else it.copy(text = p[1], edited = true, fmt = emptyList()) }
                }
            }
            s.startsWith(DEL) -> {
                val id = liveChatId
                if (id != null) updateMsg(id, s.drop(1)) { if (it.mine) it else null }
            }
            s.startsWith(REACT) -> {
                val p = s.drop(1).split(SEP, limit = 2)
                val id = liveChatId
                if (p.size == 2 && id != null) {
                    updateMsg(id, p[0]) { it.copy(peerReact = p[1].ifEmpty { null }) }
                }
            }
            else -> onIncoming(s)
        }
    }

    // ---------- Внутреннее ----------
    private fun setLocalAndWait(desc: SessionDescription?) {
        pc?.setLocalDescription(object : SdpAdapter() {
            override fun onSetSuccess() {
                // при непрерывном сборе COMPLETE не наступает: публикуем QR через 4 секунды
                main.postDelayed({ publishQr() }, 4000)
            }
            override fun onSetFailure(p0: String?) {
                main.post { error = "Ошибка соединения: $p0" }
            }
        }, desc)
    }

    private fun publishQr() {
        if (qrDone) return
        val local = pc?.localDescription ?: return
        qrDone = true
        val g = gen
        Thread {
            try {
                val code = pack(local)
                val bmp = makeQr(code)
                main.post { if (g == gen) { qr = bmp; qrText = code } }
            } catch (e: Exception) {
                main.post { if (g == gen) error = "Не удалось создать QR" }
            }
        }.start()
    }

    private fun createPc(): PeerConnection? {
        qrDone = false
        val cfg = PeerConnection.RTCConfiguration(
            listOf(PeerConnection.IceServer.builder(normalizedStun()).createIceServer())
        ).apply {
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
        }
        val g = gen
        val conn = factory.createPeerConnection(cfg, object : PeerConnection.Observer {
            override fun onIceGatheringChange(p0: PeerConnection.IceGatheringState?) {
                if (p0 == PeerConnection.IceGatheringState.COMPLETE) {
                    main.post { if (g == gen) publishQr() }
                }
            }
            override fun onDataChannel(p0: DataChannel?) {
                p0?.let { main.post { if (g == gen) setupChannel(it) } }
            }
            override fun onIceConnectionChange(p0: PeerConnection.IceConnectionState?) {
                main.post {
                    if (g != gen) return@post
                    lastIce = p0?.name
                    when (p0) {
                        PeerConnection.IceConnectionState.CONNECTED,
                        PeerConnection.IceConnectionState.COMPLETED -> {
                            cancelDisc()
                            connected = true
                        }
                        PeerConnection.IceConnectionState.DISCONNECTED -> {
                            // временный сбой (смена сети): даём 8 секунд на возврат
                            if (discTimer == null) {
                                val r = Runnable {
                                    discTimer = null
                                    if (g == gen) connected = false
                                }
                                discTimer = r
                                main.postDelayed(r, 8000)
                            }
                        }
                        PeerConnection.IceConnectionState.FAILED,
                        PeerConnection.IceConnectionState.CLOSED -> {
                            if (pairing && step != Step.CHAT) {
                                pairFail("Не удалось соединиться. Начните обмен кодами заново.")
                            } else {
                                cancelDisc()
                                connected = false
                            }
                        }
                        else -> {}
                    }
                }
            }
            override fun onSignalingChange(p0: PeerConnection.SignalingState?) {}
            override fun onIceConnectionReceivingChange(p0: Boolean) {}
            override fun onIceCandidate(p0: IceCandidate?) {}
            override fun onIceCandidatesRemoved(p0: Array<out IceCandidate>?) {}
            override fun onAddStream(p0: MediaStream?) {}
            override fun onRemoveStream(p0: MediaStream?) {}
            override fun onRenegotiationNeeded() {}
        })
        pc = conn
        return conn
    }

    private fun setupChannel(dc: DataChannel) {
        channel = dc
        val g = gen
        val opened = AtomicBoolean(false)

        fun onOpen() {
            if (!opened.compareAndSet(false, true)) return
            // представляемся собеседнику: id, имя, псевдоним, тег, статус, ссылки и (по настройкам) о себе/дата рождения
            val hello = DataChannel.Buffer(
                ByteBuffer.wrap(helloPayload().toByteArray(Charsets.UTF_8)), false
            )
            dc.send(hello)
            main.post { if (g == gen) connected = true }
        }

        dc.registerObserver(object : DataChannel.Observer {
            override fun onBufferedAmountChange(p0: Long) {}
            override fun onStateChange() {
                when (dc.state()) {
                    DataChannel.State.OPEN -> onOpen()
                    DataChannel.State.CLOSED -> main.post { if (g == gen) connected = false }
                    else -> {}
                }
            }
            override fun onMessage(p0: DataChannel.Buffer?) {
                val data = p0?.data ?: return
                val bytes = ByteArray(data.remaining())
                data.get(bytes)
                val s = String(bytes, Charsets.UTF_8)
                main.post {
                    if (g == gen) {
                        onWire(s)
                    }
                }
            }
        })
        // канал мог открыться до регистрации наблюдателя
        if (dc.state() == DataChannel.State.OPEN) onOpen()
    }

    // ---------- Компактный формат QR ----------
    // O|ufrag;pwd;fingerprintBase64;h1.2.3.4:5000,s5.6.7.8:5000

    private fun pack(local: SessionDescription): String {
        val lines = local.description.split("\r\n", "\n")
        fun g(p: String) = lines.firstOrNull { it.startsWith(p) }?.drop(p.length)?.trim() ?: ""
        val ufrag = g("a=ice-ufrag:")
        val pwd = g("a=ice-pwd:")
        val fp = g("a=fingerprint:sha-256 ")
        require(ufrag.isNotEmpty() && pwd.isNotEmpty() && fp.isNotEmpty()) { "bad sdp" }
        val fb = Base64.encodeToString(
            fp.split(":").map { it.toInt(16).toByte() }.toByteArray(), Base64.NO_WRAP
        )
        val cands = lines.filter { it.startsWith("a=candidate:") }.mapNotNull { l ->
            val p = l.split(" ")
            val ip = p.getOrNull(4)
            if (p.getOrNull(2).equals("udp", true) && ip != null && IPV4.matches(ip)) {
                when (p.getOrNull(7)) {
                    "host" -> "h$ip:${p[5]}"
                    "srflx" -> "s$ip:${p[5]}"
                    else -> null
                }
            } else null
        }.take(6)
        val prefix = if (local.type == SessionDescription.Type.OFFER) "O|" else "A|"
        return prefix + listOf(ufrag, pwd, fb, cands.joinToString(","))
            .joinToString(";")
    }

    private fun unpack(isOffer: Boolean, body: String): String {
        val parts = body.trim().split(";")
        val u = parts[0]
        val p = parts[1]
        val fb = parts[2]
        val cs = parts.getOrElse(3) { "" }
        require(u.isNotEmpty() && p.isNotEmpty() && fb.isNotEmpty())
        val hex = Base64.decode(fb, Base64.NO_WRAP)
            .joinToString(":") { "%02X".format(it.toInt() and 0xFF) }
        val o = mutableListOf(
            "v=0", "o=- 1 2 IN IP4 127.0.0.1", "s=-", "t=0 0",
            "a=group:BUNDLE 0", "a=msid-semantic: WMS",
            "m=application 9 UDP/DTLS/SCTP webrtc-datachannel", "c=IN IP4 0.0.0.0",
            "a=ice-ufrag:$u", "a=ice-pwd:$p", "a=fingerprint:sha-256 $hex",
            "a=setup:" + (if (isOffer) "actpass" else "active"),
            "a=mid:0", "a=sctp-port:5000", "a=max-message-size:262144"
        )
        if (cs.isNotEmpty()) cs.split(",").forEachIndexed { i, c ->
            val t = c[0]
            val r = c.drop(1)
            val j = r.lastIndexOf(':')
            val prio = (if (t == 'h') 2122260223L else 1686052607L) - i
            val type = if (t == 'h') "host" else "srflx raddr 0.0.0.0 rport 0"
            o.add("a=candidate:${i + 1} 1 udp $prio ${r.substring(0, j)} ${r.substring(j + 1)} typ $type")
        }
        return o.joinToString("\r\n") + "\r\n"
    }

    private fun makeQr(text: String, size: Int = 900): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 2
        )
        val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints)
        val pixels = IntArray(size * size) { i ->
            if (m[i % size, i / size]) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    override fun onCleared() {
        try {
            netCb?.let {
                (getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE)
                        as ConnectivityManager).unregisterNetworkCallback(it)
            }
        } catch (_: Exception) {
        }
        ui.removeCallbacksAndMessages(null)
        closeConnection()
        io.shutdown()
        super.onCleared()
    }
}