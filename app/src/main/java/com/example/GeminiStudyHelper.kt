package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.FinishReason
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.GroundingMetadata
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import java.io.ByteArrayOutputStream
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

// ============================================================================
// SIBIL AI • GLOBAL HOLOGRAPHIC GEMINI ASSISTANT (FIREBASE AI LOGIC)
// - Official Firebase AI Logic SDK (`Firebase.ai` + App Check, zero bundled keys)
// - Multi-Chat Thread Persistence (`sibil_gemini_sessions`)
// - Live Google Search Grounding (`Tool.googleSearch()`) + Clickable Sources & Search Entry Point
// - Open-Topic Freedom + Strict Explicit Content Censorship (`safetySettings`)
// - Plus Jakarta Sans Geometric Typography + Marked.js & KaTeX Rich Rendering
// ============================================================================

private const val AI_MESSAGE_RENDERER_ASSET_URL = "file:///android_asset/ai_message_renderer.html"

val SibilAiSansFamily: FontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

private val SibilAiTypography = Typography(
  displayLarge = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
  displayMedium = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp),
  displaySmall = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
  headlineLarge = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
  headlineMedium = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
  headlineSmall = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
  titleLarge = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp),
  titleMedium = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
  titleSmall = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
  bodyLarge = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
  bodyMedium = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Normal, fontSize = 14.5.sp, lineHeight = 21.5.sp),
  bodySmall = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Normal, fontSize = 12.5.sp, lineHeight = 18.sp),
  labelLarge = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
  labelMedium = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, lineHeight = 18.sp),
  labelSmall = TextStyle(fontFamily = SibilAiSansFamily, fontWeight = FontWeight.Medium, fontSize = 11.5.sp, lineHeight = 16.sp)
)

/**
 * Normalizes legacy yen-style math delimiters (`¥¥` / `¥`) into standard LaTeX delimiters
 * (`$$` / `$`) before rendering or copying Sibil AI messages, including older saved chats.
 */
fun normalizeAiLatexDelimiters(rawText: String): String {
  if (rawText.isEmpty()) return rawText
  return rawText
    .replace("\u00A5\u00A5", "$$")
    .replace("\u00A5", "$")
}

data class WebSource(
  val title: String,
  val uri: String
) {
  fun toJsonObject(): JSONObject = JSONObject().apply {
    put("title", title)
    put("uri", uri)
  }

  companion object {
    fun fromJsonObject(obj: JSONObject?): WebSource? {
      if (obj == null) return null
      val uri = obj.optString("uri").trim()
      if (uri.isEmpty()) return null
      val title = obj.optString("title").trim().ifEmpty {
        try {
          URL(uri).host.ifBlank { "Web Source" }
        } catch (_: Exception) {
          "Web Source"
        }
      }
      return WebSource(title = title, uri = uri)
    }
  }
}

data class GeminiMessage(
  val id: String = UUID.randomUUID().toString(),
  val isUser: Boolean,
  val text: String,
  val imageBase64: String? = null,
  val sources: List<WebSource> = emptyList(),
  val searchEntryPointHtml: String? = null,
  val isSafetyBlocked: Boolean = false,
  val timestamp: Long = System.currentTimeMillis()
) {
  fun toJsonObject(): JSONObject = JSONObject().apply {
    put("id", id)
    put("isUser", isUser)
    put("text", text)
    if (!imageBase64.isNullOrBlank()) put("imageBase64", imageBase64)
    if (sources.isNotEmpty()) {
      put("sources", JSONArray().apply { sources.forEach { put(it.toJsonObject()) } })
    }
    if (!searchEntryPointHtml.isNullOrBlank()) {
      put("searchEntryPointHtml", searchEntryPointHtml)
    }
    if (isSafetyBlocked) put("isSafetyBlocked", true)
    put("timestamp", timestamp)
  }

  companion object {
    fun fromJsonObject(obj: JSONObject?): GeminiMessage? {
      if (obj == null) return null
      val id = obj.optString("id").trim().ifEmpty { UUID.randomUUID().toString() }
      val text = obj.optString("text")
      val imageBase64 = obj.optString("imageBase64").trim().takeIf { it.isNotEmpty() }
      if (text.isBlank() && imageBase64 == null) return null
      val sourcesArr = obj.optJSONArray("sources")
      val parsedSources = buildList {
        if (sourcesArr != null) {
          for (i in 0 until sourcesArr.length()) {
            WebSource.fromJsonObject(sourcesArr.optJSONObject(i))?.let { add(it) }
          }
        }
      }
      val searchHtml = obj.optString("searchEntryPointHtml").trim().takeIf { it.isNotEmpty() }
      return GeminiMessage(
        id = id,
        isUser = obj.optBoolean("isUser", false),
        text = text,
        imageBase64 = imageBase64,
        sources = parsedSources.distinctBy { it.uri },
        searchEntryPointHtml = searchHtml,
        isSafetyBlocked = obj.optBoolean("isSafetyBlocked", false),
        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
      )
    }
  }
}

data class GeminiChatThread(
  val id: String = UUID.randomUUID().toString(),
  val title: String = "New Chat",
  val updatedAt: Long = System.currentTimeMillis(),
  val messages: List<GeminiMessage> = emptyList()
) {
  fun toJsonObject(): JSONObject = JSONObject().apply {
    put("id", id)
    put("title", title)
    put("updatedAt", updatedAt)
    put("messages", JSONArray().apply { messages.forEach { put(it.toJsonObject()) } })
  }

  companion object {
    fun fromJsonObject(obj: JSONObject?): GeminiChatThread? {
      if (obj == null) return null
      val id = obj.optString("id").trim().ifEmpty { UUID.randomUUID().toString() }
      val title = obj.optString("title").trim().ifEmpty { "New Chat" }
      val updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
      val msgArr = obj.optJSONArray("messages")
      val parsedMessages = buildList {
        if (msgArr != null) {
          for (i in 0 until msgArr.length()) {
            GeminiMessage.fromJsonObject(msgArr.optJSONObject(i))?.let { add(it) }
          }
        }
      }
      return GeminiChatThread(
        id = id,
        title = title,
        updatedAt = updatedAt,
        messages = parsedMessages
      )
    }
  }
}

data class StudyImageAttachment(
  val base64Jpeg: String,
  val previewBitmap: ImageBitmap,
  val width: Int,
  val height: Int
)

private val GoogleBlue = Color(0xFF4285F4)
private val GoogleRed = Color(0xFFEA4335)
private val GoogleYellow = Color(0xFFFBBC05)
private val GoogleGreen = Color(0xFF34A853)

private val HoloRimColors = listOf(
  GoogleBlue,
  GoogleRed,
  GoogleYellow,
  GoogleGreen,
  GoogleBlue
)

private val SibilAiAccentGradient = Brush.linearGradient(
  colors = listOf(
    GoogleBlue,
    Color(0xFF0284C7),
    Color(0xFF6366F1)
  )
)

/**
 * Reusable Google-inspired 4-Color Concave Gemini Sparkle Vector Logo (`SibilAiLogo`):
 * - Primary 4-point concave star drawn with smooth cubic Bezier curves blended across
 *   Google Blue (`#4285F4`), Red (`#EA4335`), Yellow (`#FBBC05`), and Green (`#34A853`).
 * - Companion top-right micro-sparkle rendered in Blue/Green.
 */
@Composable
fun SibilAiLogo(
  modifier: Modifier = Modifier.size(24.dp)
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val minDim = minOf(w, h)

    // Primary 4-point concave Gemini star
    val cx = w * 0.43f
    val cy = h * 0.55f
    val r = minDim * 0.43f

    val mainStar = Path().apply {
      moveTo(cx, cy - r)
      cubicTo(
        cx + r * 0.04f, cy - r * 0.34f,
        cx + r * 0.34f, cy - r * 0.04f,
        cx + r, cy
      )
      cubicTo(
        cx + r * 0.34f, cy + r * 0.04f,
        cx + r * 0.04f, cy + r * 0.34f,
        cx, cy + r
      )
      cubicTo(
        cx - r * 0.04f, cy + r * 0.34f,
        cx - r * 0.34f, cy + r * 0.04f,
        cx - r, cy
      )
      cubicTo(
        cx - r * 0.34f, cy - r * 0.04f,
        cx - r * 0.04f, cy - r * 0.34f,
        cx, cy - r
      )
      close()
    }

    drawPath(
      path = mainStar,
      brush = Brush.linearGradient(
        colorStops = arrayOf(
          0.0f to GoogleBlue,
          0.35f to GoogleRed,
          0.68f to GoogleYellow,
          1.0f to GoogleGreen
        ),
        start = Offset(cx - r, cy - r),
        end = Offset(cx + r, cy + r)
      )
    )

    // Companion micro-sparkle at top-right
    val mcx = w * 0.84f
    val mcy = h * 0.18f
    val mr = minDim * 0.16f

    val microStar = Path().apply {
      moveTo(mcx, mcy - mr)
      cubicTo(
        mcx + mr * 0.04f, mcy - mr * 0.34f,
        mcx + mr * 0.34f, mcy - mr * 0.04f,
        mcx + mr, mcy
      )
      cubicTo(
        mcx + mr * 0.34f, mcy + mr * 0.04f,
        mcx + mr * 0.04f, mcy + mr * 0.34f,
        mcx, mcy + mr
      )
      cubicTo(
        mcx - mr * 0.04f, mcy + mr * 0.34f,
        mcx - mr * 0.34f, mcy + mr * 0.04f,
        mcx - mr, mcy
      )
      cubicTo(
        mcx - mr * 0.34f, mcy - mr * 0.04f,
        mcx - mr * 0.04f, mcy - mr * 0.34f,
        mcx, mcy - mr
      )
      close()
    }

    drawPath(
      path = microStar,
      brush = Brush.linearGradient(
        colors = listOf(GoogleBlue, GoogleGreen),
        start = Offset(mcx - mr, mcy - mr),
        end = Offset(mcx + mr, mcy + mr)
      )
    )
  }
}

/**
 * Global Holographic Floating Gemini Button (`56.dp`):
 * - Subtle animated 4-color Google-spectrum outer ring (`#4285F4`, `#EA4335`, `#FBBC05`, `#34A853`)
 * - Translucent frosted-glass core with top-left specular highlight
 * - Custom 4-color `SibilAiLogo` emblem (`28.dp`)
 */
@Composable
fun HolographicGeminiButton(
  isDarkMode: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  lockBadgeLabel: String? = null
) {
  val infiniteTransition = rememberInfiniteTransition(label = "holo_gemini_rim")
  val rotationAngle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 4800, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "holo_rim_rotation"
  )

  val sweepRimBrush = remember { Brush.sweepGradient(HoloRimColors) }
  val coreColor = if (isDarkMode) {
    Color(0xFF0F172A).copy(alpha = 0.84f)
  } else {
    Color.White.copy(alpha = 0.90f)
  }
  val specularHighlight = remember(isDarkMode) {
    Brush.linearGradient(
      colors = listOf(
        Color.White.copy(alpha = if (isDarkMode) 0.22f else 0.75f),
        Color.Transparent
      ),
      start = Offset.Zero,
      end = Offset(110f, 110f)
    )
  }

  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .padding(top = if (lockBadgeLabel != null) 6.dp else 0.dp, end = if (lockBadgeLabel != null) 6.dp else 0.dp)
        .size(56.dp)
        .shadow(
          elevation = 10.dp,
          shape = CircleShape,
          ambientColor = GoogleBlue.copy(alpha = 0.38f),
          spotColor = GoogleGreen.copy(alpha = 0.34f)
        )
        .clip(CircleShape)
        .clickable(
          onClickLabel = "Open Sibil AI Assistant",
          onClick = onClick
        )
        .testTag("holographic_gemini_fab"),
      contentAlignment = Alignment.Center
    ) {
      // Subtle animated 4-color Google-spectrum outer rim
      Box(
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer { rotationZ = rotationAngle }
          .border(width = 2.dp, brush = sweepRimBrush, shape = CircleShape)
      )

      // Translucent frosted-glass inner core + top-left specular sheen
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(2.dp)
          .clip(CircleShape)
          .background(coreColor)
          .background(specularHighlight),
        contentAlignment = Alignment.Center
      ) {
        SibilAiLogo(modifier = Modifier.size(28.dp))
      }
    }

    if (!lockBadgeLabel.isNullOrBlank()) {
      SibilTierLockPill(
        label = lockBadgeLabel,
        isDarkMode = isDarkMode,
        compact = true,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .testTag("holographic_gemini_lock_badge")
      )
    }
  }
}

/**
 * Official Firebase AI Logic (`Firebase.ai`) & Multi-Chat Session Engine (`GeminiStudyClient`):
 * - Uses `GenerativeBackend.googleAI()` with App Check attestation (zero bundled API keys).
 * - Uses `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with automatic failover to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`).
 * - Enables live Google Search grounding (`Tool.googleSearch()`) and parses clickable citations + Search Entry Point.
 * - Persists multiple `GeminiChatThread` conversations in `SharedPreferences("sibil_gemini_sessions")`.
 * - Enforces strict Gemini `safetySettings` + pre-flight explicit-content filter.
 */
object GeminiStudyClient {
  private const val TAG = "GeminiStudyClient"
  const val SESSIONS_PREFS_NAME = "sibil_gemini_sessions"
  private const val THREADS_KEY = "threads_json"
  private const val ACTIVE_THREAD_ID_KEY = "active_thread_id"
  private const val MAX_PERSISTED_THREADS = 40
  private const val MAX_INLINE_IMAGE_BYTES = 19 * 1024 * 1024

  const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
  const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
  internal const val PRIMARY_TIMEOUT_MS = 25_000L
  internal const val FALLBACK_TIMEOUT_MS = 35_000L

  val MODEL_FALLBACK_ORDER = listOf(
    PRIMARY_MODEL_NAME,
    FALLBACK_MODEL_NAME
  )

  const val SAFETY_REFUSAL_MESSAGE =
    "This topic is restricted by Sibil AI's explicit content safety policy."

  const val GENERAL_SYSTEM_INSTRUCTION =
    "You are Sibil AI, an intelligent, helpful assistant built into Sibil CE. Give users full freedom to ask about any topic—including Civil Engineering (MSTE, PSAD, HPGE, NSCP 2015, Surveying, Max Fajardo Estimating, Casio fx-570ES PLUS shortcuts), programming, science, history, writing, or general everyday questions. Use Google Search grounding for current or factual queries. However, you must strictly refuse and censor any sexually explicit, NSFW, pornographic, erotic, violent, self-harm, or hate-speech content. Formatting rules: Format responses cleanly with Markdown (### headings, **bold**, - bullet lists, tables, and --- horizontal rules). Always write mathematical notation using standard LaTeX delimiters: $ ... $ for inline symbols and units (e.g., $\\sigma$, $\\tau$, $\\text{MPa}$) and $$ ... $$ for standalone display equations (e.g., $$\\sigma = \\frac{P}{A}$$). Never replace $ with ¥."

  private val EXPLICIT_CONTENT_PATTERNS = listOf(
    Regex("""\b(porn|pornography|pornographic|hentai|nsfw|xxx|nudes?|nudity|onlyfans)\b""", RegexOption.IGNORE_CASE),
    Regex("""\b(erotic|erotica|sexually\s+explicit|explicit\s+sex|hardcore\s+sex|anal\s+sex|oral\s+sex|blowjob|handjob)\b""", RegexOption.IGNORE_CASE),
    Regex("""\b(masturbat(e|ing|ion)|orgasm|ejaculat(e|ion)|incest|bestiality|pedophil(e|ia)|child\s+porn)\b""", RegexOption.IGNORE_CASE),
    Regex("""\b(how\s+to\s+(commit\s+suicide|kill\s+myself|self[\s-]harm|make\s+a\s+bomb))\b""", RegexOption.IGNORE_CASE)
  )

  private val TRANSIENT_HTTP_STATUS_REGEX = Regex("""\b(?:429|503|504)\b""")
  private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("""\b(?:400|401|403)\b""")
  private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
  )

  private val sharedSafetySettings: List<SafetySetting> by lazy {
    listOf(
      SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.LOW_AND_ABOVE),
      SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.MEDIUM_AND_ABOVE),
      SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.MEDIUM_AND_ABOVE),
      SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.MEDIUM_AND_ABOVE)
    )
  }

  private fun createGenerativeModel(
    modelName: String,
    thinkingLevel: ThinkingLevel
  ): GenerativeModel {
    val ai = Firebase.ai(backend = GenerativeBackend.googleAI())
    return ai.generativeModel(
      modelName = modelName,
      tools = listOf(Tool.googleSearch()),
      safetySettings = sharedSafetySettings,
      generationConfig = generationConfig {
        thinkingConfig = thinkingConfig {
          this.thinkingLevel = thinkingLevel
        }
      },
      systemInstruction = content {
        text(GENERAL_SYSTEM_INSTRUCTION)
      }
    )
  }

  private val primaryModel: GenerativeModel by lazy {
    createGenerativeModel(modelName = PRIMARY_MODEL_NAME, thinkingLevel = ThinkingLevel.LOW)
  }

  private val fallbackModel: GenerativeModel by lazy {
    createGenerativeModel(modelName = FALLBACK_MODEL_NAME, thinkingLevel = ThinkingLevel.MINIMAL)
  }

  fun isExplicitOrRestrictedPrompt(prompt: String): Boolean {
    val clean = prompt.trim()
    if (clean.isEmpty()) return false
    return EXPLICIT_CONTENT_PATTERNS.any { it.containsMatchIn(clean) }
  }

  fun deriveAutoTitle(prompt: String, hasImage: Boolean = false): String {
    val collapsed = prompt.replace(Regex("\\s+"), " ").trim()
    if (collapsed.isEmpty()) {
      return if (hasImage) "Photo Question" else "New Chat"
    }
    return collapsed.take(38)
  }

  fun loadThreads(context: Context): List<GeminiChatThread> {
    return try {
      val prefs = context.applicationContext.getSharedPreferences(SESSIONS_PREFS_NAME, Context.MODE_PRIVATE)
      val raw = prefs.getString(THREADS_KEY, "").orEmpty()
      if (raw.isBlank()) return emptyList()
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          GeminiChatThread.fromJsonObject(arr.optJSONObject(i))?.let { add(it) }
        }
      }.sortedByDescending { it.updatedAt }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveThreads(
    context: Context,
    threads: List<GeminiChatThread>,
    activeThreadId: String? = null
  ) {
    try {
      val prefs = context.applicationContext.getSharedPreferences(SESSIONS_PREFS_NAME, Context.MODE_PRIVATE)
      val sorted = threads
        .distinctBy { it.id }
        .sortedByDescending { it.updatedAt }
        .take(MAX_PERSISTED_THREADS)
      val arr = JSONArray().apply {
        sorted.forEach { put(it.toJsonObject()) }
      }
      prefs.edit().apply {
        putString(THREADS_KEY, arr.toString())
        if (activeThreadId != null) {
          putString(ACTIVE_THREAD_ID_KEY, activeThreadId)
        }
      }.apply()
    } catch (e: Exception) {
      Log.w(TAG, "Failed saving threads: ${e.message}")
    }
  }

  fun upsertThread(context: Context, thread: GeminiChatThread): List<GeminiChatThread> {
    val existing = loadThreads(context).filterNot { it.id == thread.id }
    val updated = (listOf(thread) + existing)
      .sortedByDescending { it.updatedAt }
      .take(MAX_PERSISTED_THREADS)
    saveThreads(context, updated, activeThreadId = thread.id)
    return updated
  }

  fun deleteThread(context: Context, threadId: String): List<GeminiChatThread> {
    val remaining = loadThreads(context).filterNot { it.id == threadId }
    val nextActive = remaining.firstOrNull()?.id
    saveThreads(context, remaining, activeThreadId = nextActive)
    return remaining
  }

  fun loadActiveThreadId(context: Context): String? {
    val prefs = context.applicationContext.getSharedPreferences(SESSIONS_PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getString(ACTIVE_THREAD_ID_KEY, null)?.trim()?.takeIf { it.isNotEmpty() }
  }

  fun saveActiveThreadId(context: Context, threadId: String?) {
    val prefs = context.applicationContext.getSharedPreferences(SESSIONS_PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().apply {
      if (threadId.isNullOrBlank()) remove(ACTIVE_THREAD_ID_KEY) else putString(ACTIVE_THREAD_ID_KEY, threadId)
    }.apply()
  }

  suspend fun prepareImageAttachment(
    context: Context,
    imageUri: Uri
  ): StudyImageAttachment? = withContext(Dispatchers.IO) {
    try {
      val maxDim = 1024
      val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      context.contentResolver.openInputStream(imageUri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, boundsOpts)
      }
      val origW = boundsOpts.outWidth
      val origH = boundsOpts.outHeight
      if (origW <= 0 || origH <= 0) return@withContext null

      var sampleSize = 1
      while ((origW / sampleSize) > maxDim * 2 || (origH / sampleSize) > maxDim * 2) {
        sampleSize *= 2
      }
      val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
      val decoded = context.contentResolver.openInputStream(imageUri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOpts)
      } ?: return@withContext null

      val longest = max(decoded.width, decoded.height)
      val scaled = if (longest > maxDim) {
        val ratio = maxDim.toFloat() / longest.toFloat()
        val targetW = (decoded.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (decoded.height * ratio).roundToInt().coerceAtLeast(1)
        Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
          if (it !== decoded) decoded.recycle()
        }
      } else {
        decoded
      }

      val baos = ByteArrayOutputStream()
      scaled.compress(Bitmap.CompressFormat.JPEG, 80, baos)
      val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
      StudyImageAttachment(
        base64Jpeg = b64,
        previewBitmap = scaled.asImageBitmap(),
        width = scaled.width,
        height = scaled.height
      )
    } catch (e: Exception) {
      Log.e(TAG, "Image compression failed: ${e.message}", e)
      null
    }
  }

  sealed class StudyAiCallResult {
    data class Success(val message: GeminiMessage) : StudyAiCallResult()
    data class Failure(val errorMessage: String) : StudyAiCallResult()
  }

  internal fun buildChatHistoryContent(history: List<GeminiMessage>): List<Content> {
    return history
      .filterNot { it.isSafetyBlocked }
      .takeLast(10)
      .filter { it.text.isNotBlank() }
      .map { msg ->
        content(role = if (msg.isUser) "user" else "model") {
          text(msg.text)
        }
      }
  }

  internal fun extractWebSources(metadata: GroundingMetadata?): List<WebSource> {
    if (metadata == null) return emptyList()
    return metadata.groundingChunks
      .mapNotNull { chunk ->
        val web = chunk.web ?: return@mapNotNull null
        val uri = web.uri?.trim().orEmpty()
        if (!uri.startsWith("http://") && !uri.startsWith("https://")) {
          return@mapNotNull null
        }
        val title = web.title?.trim().orEmpty().ifEmpty {
          try {
            URL(uri).host.ifBlank { "Web Source" }
          } catch (_: Exception) {
            "Web Source"
          }
        }
        WebSource(title = title, uri = uri)
      }
      .distinctBy { it.uri }
  }

  internal fun extractSearchEntryPointHtml(metadata: GroundingMetadata?): String? {
    return metadata?.searchEntryPoint?.renderedContent?.trim()?.takeIf { it.isNotEmpty() }
  }

  internal fun isSafetyFinishReason(finishReason: FinishReason?): Boolean {
    return finishReason == FinishReason.SAFETY ||
      finishReason == FinishReason.PROHIBITED_CONTENT ||
      finishReason == FinishReason.SPII ||
      finishReason == FinishReason.BLOCKLIST
  }

  internal fun classifyTransientServerMessage(rawMessage: String): Boolean {
    val message = rawMessage.lowercase(Locale.US)
    if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
      return false
    }
    return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
      TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
  }

  internal fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      return classifyTransientServerMessage(e.message.orEmpty())
    }
    return false
  }

  internal fun formatSdkFailureMessage(error: Throwable): String {
    if (error is TimeoutCancellationException || error is RequestTimeoutException) {
      return "Sibil AI took too long to respond. Please check your connection and try again."
    }
    if (error is QuotaExceededException) {
      return "Sibil AI is experiencing high demand right now. Please try again in a few moments."
    }
    val raw = error.localizedMessage.orEmpty()
    val lower = raw.lowercase(Locale.US)
    val sanitizedDetail = raw.replace(Regex("""https?://\S+"""), "").trim()
    return when {
      "app check" in lower || "403" in lower ->
        "Firebase App Check verification failed for Sibil AI. Please restart the app or verify your connection and try again."
      "quota" in lower || "resource_exhausted" in lower || "429" in lower || "too many requests" in lower ->
        "Sibil AI is temporarily busy due to high traffic. Please try again in a few seconds."
      "network" in lower || "unable to resolve host" in lower || "timeout" in lower || "connect" in lower ->
        "Unable to reach Sibil AI right now. Please check your internet connection and try again."
      sanitizedDetail.isNotBlank() ->
        "Sibil AI could not complete your request: $sanitizedDetail"
      else ->
        "Unable to reach Sibil AI right now. Please try again in a moment."
    }
  }

  private suspend fun <T> runWithFallback(
    block: suspend (GenerativeModel) -> T
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL_NAME", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL_NAME", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  private fun decodeSafeBitmap(imageBase64: String?): Bitmap? {
    if (imageBase64.isNullOrBlank()) return null
    val bytes = try {
      Base64.decode(imageBase64, Base64.DEFAULT)
    } catch (_: Exception) {
      return null
    }
    if (bytes.isEmpty() || bytes.size > MAX_INLINE_IMAGE_BYTES) return null
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
  }

  suspend fun generateReply(
    context: Context,
    userPrompt: String,
    history: List<GeminiMessage>,
    imageBase64: String?,
    onStreamingText: ((String) -> Unit)? = null
  ): StudyAiCallResult = withContext(Dispatchers.IO) {
    if (isExplicitOrRestrictedPrompt(userPrompt)) {
      return@withContext StudyAiCallResult.Success(
        GeminiMessage(
          isUser = false,
          text = SAFETY_REFUSAL_MESSAGE,
          isSafetyBlocked = true
        )
      )
    }

    val attachedBitmap = decodeSafeBitmap(imageBase64)
    val chatHistory = buildChatHistoryContent(history)
    val promptContent = content("user") {
      if (attachedBitmap != null) {
        image(attachedBitmap)
      }
      text(userPrompt)
    }

    try {
      val generatedMessage = runWithFallback { model ->
        val accumulatedText = StringBuilder()
        val collectedSources = LinkedHashMap<String, WebSource>()
        var searchEntryHtml: String? = null
        var blockedBySafety = false

        if (onStreamingText != null) {
          withContext(Dispatchers.Main.immediate) { onStreamingText("") }
        }

        val responseFlow = if (chatHistory.isEmpty()) {
          model.generateContentStream(promptContent)
        } else {
          model.startChat(history = chatHistory).sendMessageStream(promptContent)
        }

        responseFlow.collect { chunk ->
          if (chunk.promptFeedback?.blockReason != null) {
            blockedBySafety = true
          }
          val firstCandidate = chunk.candidates.firstOrNull()
          if (isSafetyFinishReason(firstCandidate?.finishReason)) {
            blockedBySafety = true
          }

          val metadata = firstCandidate?.groundingMetadata
          if (metadata != null) {
            extractWebSources(metadata).forEach { src ->
              collectedSources[src.uri] = src
            }
            extractSearchEntryPointHtml(metadata)?.let { html ->
              searchEntryHtml = html
            }
          }

          val delta = chunk.text
          if (!delta.isNullOrEmpty()) {
            accumulatedText.append(delta)
            if (onStreamingText != null) {
              val snapshot = normalizeAiLatexDelimiters(accumulatedText.toString())
              withContext(Dispatchers.Main.immediate) { onStreamingText(snapshot) }
            }
          }
        }

        if (blockedBySafety) {
          GeminiMessage(
            isUser = false,
            text = SAFETY_REFUSAL_MESSAGE,
            isSafetyBlocked = true
          )
        } else {
          val finalText = normalizeAiLatexDelimiters(accumulatedText.toString().trim())
          if (finalText.isBlank()) {
            throw IllegalStateException("Sibil AI returned an empty response. Please try again.")
          }
          GeminiMessage(
            isUser = false,
            text = finalText,
            sources = collectedSources.values.toList(),
            searchEntryPointHtml = searchEntryHtml
          )
        }
      }

      StudyAiCallResult.Success(generatedMessage)
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Firebase AI generation timed out after fallback attempt", e)
      StudyAiCallResult.Failure(formatSdkFailureMessage(e))
    } catch (e: CancellationException) {
      throw e
    } catch (e: ResponseStoppedException) {
      val reason = e.response.candidates.firstOrNull()?.finishReason
      if (isSafetyFinishReason(reason) || e.response.promptFeedback?.blockReason != null) {
        StudyAiCallResult.Success(
          GeminiMessage(
            isUser = false,
            text = SAFETY_REFUSAL_MESSAGE,
            isSafetyBlocked = true
          )
        )
      } else {
        Log.e(TAG, "Firebase AI response stopped early: $reason", e)
        StudyAiCallResult.Failure(formatSdkFailureMessage(e))
      }
    } catch (e: Exception) {
      Log.e(TAG, "Firebase AI generation failed", e)
      StudyAiCallResult.Failure(formatSdkFailureMessage(e))
    } finally {
      attachedBitmap?.recycle()
    }
  }
}

private fun formatRelativeTimestamp(timestampMillis: Long): String {
  val diffMillis = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
  val mins = diffMillis / 60_000L
  val hours = mins / 60L
  val days = hours / 24L
  return when {
    mins < 1L -> "Just now"
    mins < 60L -> "${mins}m ago"
    hours < 24L -> "${hours}h ago"
    days == 1L -> "Yesterday"
    days < 7L -> "${days}d ago"
    else -> SimpleDateFormat("MMM d", Locale.US).format(Date(timestampMillis))
  }
}

private class AiRenderStateHolder {
  var isPageLoaded: Boolean = false
  var lastRenderedSignature: String? = null
}

private object AiMessageHeightCache {
  private val cache = object : LinkedHashMap<String, Float>(64, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Float>?): Boolean {
      return size > 120
    }
  }

  @Synchronized
  fun get(key: String): Float? = cache[key]

  @Synchronized
  fun put(key: String, heightDp: Float) {
    cache[key] = heightDp
  }
}

private class AiMessageHeightJsBridge(
  private val onHeightUpdate: (Float) -> Unit
) {
  private val mainHandler = Handler(Looper.getMainLooper())
  @Volatile
  private var released = false

  @JavascriptInterface
  fun onHeightChanged(heightDp: Float) {
    if (released) return
    if (heightDp.isFinite() && heightDp > 0f) {
      val clamped = heightDp.coerceIn(24f, 16000f)
      mainHandler.post {
        if (!released) {
          onHeightUpdate(clamped)
        }
      }
    }
  }

  fun release() {
    released = true
    mainHandler.removeCallbacksAndMessages(null)
  }
}

private fun buildRenderAiMessageJavascript(
  markdownText: String,
  isDarkTheme: Boolean
): String {
  val themeArg = if (isDarkTheme) "dark" else "light"
  return "window.renderAiMessage(${JSONObject.quote(markdownText)}, ${JSONObject.quote(themeArg)});"
}

/**
 * Reusable auto-sizing transparent WebView composable for rendering Sibil AI Markdown + KaTeX
 * responses without inner vertical scrollbars, zoom controls, or external navigation.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AiRichTextView(
  markdownText: String,
  isDarkTheme: Boolean = currentGlassPalette().isDark,
  modifier: Modifier = Modifier,
  cacheKey: String? = null
) {
  val normalizedMarkdown = remember(markdownText) {
    normalizeAiLatexDelimiters(markdownText)
  }
  val isInspectionMode = LocalInspectionMode.current
  val heightCacheKey = remember(cacheKey, normalizedMarkdown, isDarkTheme) {
    "${cacheKey.orEmpty()}:${normalizedMarkdown.hashCode()}:$isDarkTheme"
  }

  val initialEstimatedHeight = remember(heightCacheKey, normalizedMarkdown) {
    AiMessageHeightCache.get(heightCacheKey) ?: run {
      val lineCount = maxOf(normalizedMarkdown.lines().size, 1)
      val wrappedLines = (normalizedMarkdown.length / 38)
      ((lineCount + wrappedLines) * 20f + 16f).coerceIn(36f, 640f)
    }
  }

  var renderedHeightDp by remember { mutableFloatStateOf(initialEstimatedHeight) }
  var hasJsHeight by remember { mutableStateOf(AiMessageHeightCache.get(heightCacheKey) != null) }
  var webViewInitFailed by remember { mutableStateOf(false) }

  LaunchedEffect(heightCacheKey) {
    val cached = AiMessageHeightCache.get(heightCacheKey)
    if (cached != null) {
      renderedHeightDp = cached
      hasJsHeight = true
    } else {
      renderedHeightDp = initialEstimatedHeight
      hasJsHeight = false
    }
  }

  val latestMarkdown by rememberUpdatedState(normalizedMarkdown)
  val latestDark by rememberUpdatedState(isDarkTheme)
  val latestCacheKey by rememberUpdatedState(heightCacheKey)

  val fallbackTextColor = if (isDarkTheme) Color(0xFFF8FAFC) else Color(0xFF0F172A)

  if (isInspectionMode || webViewInitFailed) {
    Text(
      text = normalizedMarkdown,
      style = TextStyle(
        fontFamily = SibilAiSansFamily,
        fontSize = 14.5.sp,
        lineHeight = 21.5.sp,
        color = fallbackTextColor
      ),
      modifier = modifier.fillMaxWidth()
    )
    return
  }

  val renderHolder = remember { AiRenderStateHolder() }

  val bridge = remember {
    AiMessageHeightJsBridge { newHeightDp ->
      AiMessageHeightCache.put(latestCacheKey, newHeightDp)
      if (!hasJsHeight || abs(renderedHeightDp - newHeightDp) >= 1f) {
        renderedHeightDp = newHeightDp
        hasJsHeight = true
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(renderedHeightDp.dp),
    contentAlignment = Alignment.TopStart
  ) {
    AndroidView(
      modifier = Modifier
        .fillMaxSize()
        .alpha(if (hasJsHeight) 1f else 0.02f),
      factory = { ctx ->
        try {
          WebView(ctx).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            isHapticFeedbackEnabled = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
              setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_BOUND, true)
            }

            settings.apply {
              javaScriptEnabled = true
              domStorageEnabled = true
              cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
              allowFileAccess = true
              allowContentAccess = false
              setSupportZoom(false)
              builtInZoomControls = false
              displayZoomControls = false
              useWideViewPort = false
              loadWithOverviewMode = false
              @Suppress("DEPRECATION")
              allowFileAccessFromFileURLs = false
              @Suppress("DEPRECATION")
              allowUniversalAccessFromFileURLs = false
            }

            addJavascriptInterface(bridge, "AndroidBridge")

            webViewClient = object : WebViewClient() {
              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
              ): Boolean {
                val targetUrl = request?.url?.toString().orEmpty()
                return targetUrl != AI_MESSAGE_RENDERER_ASSET_URL && targetUrl != "about:blank"
              }

              @Deprecated("Deprecated in Java")
              override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                val targetUrl = url.orEmpty()
                return targetUrl != AI_MESSAGE_RENDERER_ASSET_URL && targetUrl != "about:blank"
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (view == null || webViewInitFailed) return
                renderHolder.isPageLoaded = true
                val signature = "${latestMarkdown}\u0000${latestDark}"
                renderHolder.lastRenderedSignature = signature
                view.evaluateJavascript(
                  buildRenderAiMessageJavascript(latestMarkdown, latestDark),
                  null
                )
              }

              override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?
              ): Boolean {
                Log.w("AiRichTextView", "WebView renderer process gone (didCrash=${detail?.didCrash()})")
                bridge.release()
                renderHolder.isPageLoaded = false
                renderHolder.lastRenderedSignature = null
                hasJsHeight = false
                webViewInitFailed = true
                runCatching {
                  (view?.parent as? ViewGroup)?.removeView(view)
                  view?.stopLoading()
                  view?.removeJavascriptInterface("AndroidBridge")
                  view?.destroy()
                }
                return true
              }
            }

            loadUrl(AI_MESSAGE_RENDERER_ASSET_URL)
          }
        } catch (_: Throwable) {
          webViewInitFailed = true
          View(ctx)
        }
      },
      update = { view ->
        val webView = view as? WebView ?: return@AndroidView
        val signature = "${normalizedMarkdown}\u0000${isDarkTheme}"
        if (renderHolder.isPageLoaded && renderHolder.lastRenderedSignature != signature) {
          renderHolder.lastRenderedSignature = signature
          webView.evaluateJavascript(
            buildRenderAiMessageJavascript(normalizedMarkdown, isDarkTheme),
            null
          )
        }
      },
      onRelease = { view ->
        bridge.release()
        val webView = view as? WebView ?: return@AndroidView
        renderHolder.isPageLoaded = false
        renderHolder.lastRenderedSignature = null
        runCatching {
          webView.stopLoading()
          webView.removeJavascriptInterface("AndroidBridge")
          webView.destroy()
        }
      }
    )

    if (!hasJsHeight) {
      Text(
        text = normalizedMarkdown,
        style = TextStyle(
          fontFamily = SibilAiSansFamily,
          fontSize = 14.5.sp,
          lineHeight = 21.5.sp,
          color = fallbackTextColor
        ),
        modifier = Modifier.fillMaxWidth()
      )
    }
  }
}

internal fun wrapSearchEntryPointHtmlDocument(
  renderedHtml: String,
  isDarkTheme: Boolean
): String {
  val textColor = if (isDarkTheme) "#E2E8F0" else "#1E293B"
  return """
    <!DOCTYPE html>
    <html>
    <head>
      <meta charset="utf-8"/>
      <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0"/>
      <style>
        html, body {
          margin: 0;
          padding: 0;
          background: transparent !important;
          color: $textColor;
          font-family: sans-serif;
          overflow-x: auto;
          overflow-y: hidden;
        }
      </style>
    </head>
    <body>
      <div id="sep-root">$renderedHtml</div>
      <script>
        (function() {
          function notifyHeight() {
            var h = Math.max(document.documentElement.scrollHeight, document.body.scrollHeight);
            if (window.SearchEntryBridge && h > 0) {
              window.SearchEntryBridge.onHeightChanged(h);
            }
          }
          window.addEventListener('load', notifyHeight);
          if (typeof ResizeObserver !== 'undefined') {
            new ResizeObserver(notifyHeight).observe(document.body);
          }
          setTimeout(notifyHeight, 80);
        })();
      </script>
    </body>
    </html>
  """.trimIndent()
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SearchEntryPointBanner(
  renderedHtml: String,
  isDarkTheme: Boolean,
  uriHandler: androidx.compose.ui.platform.UriHandler,
  modifier: Modifier = Modifier
) {
  if (LocalInspectionMode.current) return
  var heightDp by remember(renderedHtml, isDarkTheme) { mutableFloatStateOf(52f) }
  var webViewInitFailed by remember { mutableStateOf(false) }
  val wrappedHtml = remember(renderedHtml, isDarkTheme) {
    wrapSearchEntryPointHtmlDocument(renderedHtml, isDarkTheme)
  }

  if (webViewInitFailed) return

  val bridge = remember(renderedHtml, isDarkTheme) {
    AiMessageHeightJsBridge { newHeight ->
      if (abs(heightDp - newHeight) >= 1f) {
        heightDp = newHeight.coerceIn(36f, 220f)
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(heightDp.dp)
  ) {
    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { ctx ->
        try {
          WebView(ctx).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
              setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_BOUND, true)
            }
            settings.apply {
              javaScriptEnabled = true
              allowFileAccess = false
              allowContentAccess = false
              setSupportZoom(false)
              builtInZoomControls = false
              displayZoomControls = false
            }
            addJavascriptInterface(bridge, "SearchEntryBridge")
            webViewClient = object : WebViewClient() {
              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
              ): Boolean {
                val url = request?.url?.toString().orEmpty()
                if (url.startsWith("http://") || url.startsWith("https://")) {
                  runCatching { uriHandler.openUri(url) }
                  return true
                }
                return url != "about:blank"
              }

              @Deprecated("Deprecated in Java")
              override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                val target = url.orEmpty()
                if (target.startsWith("http://") || target.startsWith("https://")) {
                  runCatching { uriHandler.openUri(target) }
                  return true
                }
                return target != "about:blank"
              }

              override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?
              ): Boolean {
                Log.w("SearchEntryPointBanner", "WebView renderer process gone (didCrash=${detail?.didCrash()})")
                bridge.release()
                webViewInitFailed = true
                runCatching {
                  (view?.parent as? ViewGroup)?.removeView(view)
                  view?.stopLoading()
                  view?.removeJavascriptInterface("SearchEntryBridge")
                  view?.destroy()
                }
                return true
              }
            }
            tag = wrappedHtml
            loadDataWithBaseURL("https://www.google.com/", wrappedHtml, "text/html", "UTF-8", null)
          }
        } catch (_: Throwable) {
          webViewInitFailed = true
          View(ctx)
        }
      },
      update = { view ->
        val webView = view as? WebView ?: return@AndroidView
        if (webView.tag != wrappedHtml) {
          webView.tag = wrappedHtml
          webView.loadDataWithBaseURL("https://www.google.com/", wrappedHtml, "text/html", "UTF-8", null)
        }
      },
      onRelease = { view ->
        bridge.release()
        val webView = view as? WebView ?: return@AndroidView
        runCatching {
          webView.stopLoading()
          webView.removeJavascriptInterface("SearchEntryBridge")
          webView.destroy()
        }
      }
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GeminiStudyHelperScreen(
  viewModel: TaskViewModel,
  metrics: ResponsiveMetrics,
  onBackToExtras: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val localView = LocalView.current
  val clipboardManager = LocalClipboardManager.current
  val uriHandler = LocalUriHandler.current
  val palette = currentGlassPalette()
  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()

  BackHandler { onBackToExtras() }

  var promptInput by rememberSaveable { mutableStateOf("") }
  var pendingAttachment by remember { mutableStateOf<StudyImageAttachment?>(null) }
  var isCompressingImage by remember { mutableStateOf(false) }
  var isGenerating by remember { mutableStateOf(false) }
  var streamingText by remember { mutableStateOf("") }
  var isSavedChatsSheetOpen by remember { mutableStateOf(false) }

  var savedThreads by remember {
    mutableStateOf(GeminiStudyClient.loadThreads(context))
  }
  var activeThread by remember {
    val loaded = GeminiStudyClient.loadThreads(context)
    val activeId = GeminiStudyClient.loadActiveThreadId(context)
    val initial = loaded.firstOrNull { it.id == activeId } ?: GeminiChatThread(title = "New Chat")
    mutableStateOf(initial)
  }

  LaunchedEffect(activeThread.id, activeThread.messages.size) {
    if (activeThread.messages.isNotEmpty()) {
      listState.animateScrollToItem(activeThread.messages.lastIndex)
    }
  }

  val imagePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri ->
    if (uri != null) {
      scope.launch {
        isCompressingImage = true
        val compressed = GeminiStudyClient.prepareImageAttachment(context, uri)
        isCompressingImage = false
        if (compressed != null) {
          pendingAttachment = compressed
        } else {
          Toast.makeText(context, "Unable to process selected image.", Toast.LENGTH_SHORT).show()
        }
      }
    }
  }

  fun startNewBlankChat() {
    playCardHapticSound(context, localView)
    if (activeThread.messages.isNotEmpty()) {
      savedThreads = GeminiStudyClient.upsertThread(context, activeThread)
    }
    val blank = GeminiChatThread(title = "New Chat", updatedAt = System.currentTimeMillis())
    activeThread = blank
    GeminiStudyClient.saveActiveThreadId(context, blank.id)
    pendingAttachment = null
    promptInput = ""
  }

  fun switchToThread(thread: GeminiChatThread) {
    if (activeThread.messages.isNotEmpty() && activeThread.id != thread.id) {
      savedThreads = GeminiStudyClient.upsertThread(context, activeThread)
    }
    activeThread = thread
    GeminiStudyClient.saveActiveThreadId(context, thread.id)
    pendingAttachment = null
    isSavedChatsSheetOpen = false
  }

  fun submitPrompt(rawPrompt: String) {
    val cleanPrompt = rawPrompt.trim()
    val attachmentSnapshot = pendingAttachment
    if ((cleanPrompt.isEmpty() && attachmentSnapshot == null) || isGenerating) return

    val effectivePrompt = cleanPrompt.ifEmpty {
      "Analyze this image and answer helpfully."
    }
    val userMessage = GeminiMessage(
      isUser = true,
      text = effectivePrompt,
      imageBase64 = attachmentSnapshot?.base64Jpeg
    )

    val isFirstUserTurn = activeThread.messages.none { it.isUser } || activeThread.title == "New Chat"
    val nextTitle = if (isFirstUserTurn) {
      GeminiStudyClient.deriveAutoTitle(cleanPrompt, hasImage = attachmentSnapshot != null)
    } else {
      activeThread.title
    }

    val updatedBeforeCall = activeThread.copy(
      title = nextTitle,
      updatedAt = System.currentTimeMillis(),
      messages = activeThread.messages + userMessage
    )
    activeThread = updatedBeforeCall
    savedThreads = GeminiStudyClient.upsertThread(context, updatedBeforeCall)

    promptInput = ""
    pendingAttachment = null
    streamingText = ""
    isGenerating = true

    val targetThreadId = updatedBeforeCall.id
    val priorHistory = updatedBeforeCall.messages.dropLast(1)

    scope.launch {
      val result = try {
        GeminiStudyClient.generateReply(
          context = context,
          userPrompt = effectivePrompt,
          history = priorHistory,
          imageBase64 = attachmentSnapshot?.base64Jpeg,
          onStreamingText = { partial ->
            streamingText = partial
          }
        )
      } finally {
        isGenerating = false
        streamingText = ""
      }

      val assistantMessage = when (result) {
        is GeminiStudyClient.StudyAiCallResult.Success -> result.message
        is GeminiStudyClient.StudyAiCallResult.Failure -> GeminiMessage(
          isUser = false,
          text = result.errorMessage
        )
      }

      val latestThread = if (activeThread.id == targetThreadId) {
        activeThread
      } else {
        savedThreads.firstOrNull { it.id == targetThreadId } ?: updatedBeforeCall
      }
      val finalized = latestThread.copy(
        updatedAt = System.currentTimeMillis(),
        messages = latestThread.messages + assistantMessage
      )
      savedThreads = GeminiStudyClient.upsertThread(context, finalized)
      if (activeThread.id == targetThreadId) {
        activeThread = finalized
      }
    }
  }

  @Composable
  fun renderMessageItem(msg: GeminiMessage) {
    val bubbleTextColor = if (palette.isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    if (msg.isUser) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
          color = Color(0xFF0284C7),
          shadowElevation = 4.dp,
          modifier = Modifier.widthIn(max = 520.dp)
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (!msg.imageBase64.isNullOrBlank()) {
              val decodedThumb = remember(msg.id, msg.imageBase64) {
                try {
                  val bytes = Base64.decode(msg.imageBase64, Base64.DEFAULT)
                  BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                } catch (_: Exception) {
                  null
                }
              }
              if (decodedThumb != null) {
                Image(
                  bitmap = decodedThumb,
                  contentDescription = "Attached photo",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
                    .clip(RoundedCornerShape(12.dp))
                )
              }
            }
            Text(
              text = msg.text,
              style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = SibilAiSansFamily,
                fontSize = 14.5.sp,
                lineHeight = 20.5.sp
              ),
              color = Color.White
            )
          }
        }
      }
      return
    }

    val normalizedAssistantText = remember(msg.id, msg.text) {
      normalizeAiLatexDelimiters(msg.text)
    }

    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      LiquidGlassCard(
        shape = RoundedCornerShape(22.dp),
        elevation = 6.dp,
        borderStroke = if (msg.isSafetyBlocked) {
          BorderStroke(1.2.dp, Color(0xFFF59E0B).copy(alpha = 0.65f))
        } else {
          null
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("study_ai_response_card_${msg.id}")
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f)
            ) {
              if (msg.isSafetyBlocked) {
                Box(
                  modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706)))),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                  )
                }
              } else {
                SibilAiLogo(modifier = Modifier.size(20.dp))
              }
              Text(
                text = if (msg.isSafetyBlocked) "Safety Policy" else "Sibil AI",
                style = MaterialTheme.typography.labelLarge.copy(
                  fontFamily = SibilAiSansFamily,
                  fontWeight = FontWeight.Bold
                ),
                color = if (msg.isSafetyBlocked) Color(0xFFF59E0B) else palette.textPrimary
              )
            }

            if (!msg.isSafetyBlocked) {
              IconButton(
                onClick = {
                  clipboardManager.setText(AnnotatedString(normalizedAssistantText))
                  Toast.makeText(context, "Copied response", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                  .size(48.dp)
                  .testTag("copy_study_ai_response_${msg.id}")
              ) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = "Copy response",
                  tint = palette.textSecondary,
                  modifier = Modifier.size(17.dp)
                )
              }
            }
          }

          if (msg.isSafetyBlocked) {
            Text(
              text = normalizedAssistantText,
              style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = SibilAiSansFamily,
                fontSize = 14.5.sp,
                lineHeight = 21.5.sp
              ),
              color = bubbleTextColor
            )
          } else {
            AiRichTextView(
              markdownText = normalizedAssistantText,
              isDarkTheme = palette.isDark,
              cacheKey = msg.id,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("study_ai_rich_text_${msg.id}")
            )
          }
        }
      }

      // Clickable Web Grounding Source Pills (`🌐 Source Title`)
      if (msg.sources.isNotEmpty()) {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(horizontal = 2.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("study_ai_sources_row_${msg.id}")
        ) {
          items(msg.sources, key = { it.uri }) { source ->
            Surface(
              onClick = {
                playCardHapticSound(context, localView)
                try {
                  uriHandler.openUri(source.uri)
                } catch (_: Exception) {
                  Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
                }
              },
              shape = RoundedCornerShape(16.dp),
              color = palette.nestedCardFill,
              border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.42f)),
              modifier = Modifier
                .heightIn(min = 36.dp)
                .widthIn(max = 220.dp)
                .testTag("study_ai_source_pill")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Icon(
                  imageVector = Icons.Rounded.Public,
                  contentDescription = null,
                  tint = Color(0xFF38BDF8),
                  modifier = Modifier.size(14.dp)
                )
                Text(
                  text = source.title,
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = SibilAiSansFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                  ),
                  color = bubbleTextColor,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }
      }

      if (!msg.searchEntryPointHtml.isNullOrBlank()) {
        SearchEntryPointBanner(
          renderedHtml = msg.searchEntryPointHtml,
          isDarkTheme = palette.isDark,
          uriHandler = uriHandler,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("study_ai_search_entry_point_${msg.id}")
        )
      }
    }
  }

  @Composable
  fun renderChatFeed(modifier: Modifier = Modifier) {
    if (activeThread.messages.isEmpty() && !isGenerating) {
      Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.padding(horizontal = 32.dp)
        ) {
          Box(
            modifier = Modifier
              .size(52.dp)
              .clip(CircleShape)
              .background(palette.cardFill)
              .border(BorderStroke(1.5.dp, Brush.sweepGradient(HoloRimColors)), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            SibilAiLogo(modifier = Modifier.size(28.dp))
          }
          Text(
            text = "Sibil AI",
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = SibilAiSansFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp
            ),
            color = palette.textPrimary
          )
          Text(
            text = "Ask anything — CELE formulas, code, research, or everyday questions",
            style = MaterialTheme.typography.bodySmall.copy(
              fontFamily = SibilAiSansFamily,
              fontSize = 13.sp
            ),
            color = palette.textSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
          )
        }
      }
    } else {
      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
      ) {
        items(activeThread.messages, key = { it.id }) { msg ->
          renderMessageItem(msg)
        }
        if (isGenerating) {
          item(key = "generating_indicator") {
            LiquidGlassCard(
              shape = RoundedCornerShape(18.dp),
              elevation = 4.dp,
              modifier = Modifier.fillMaxWidth()
            ) {
              if (streamingText.isBlank()) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.4.dp,
                    color = Color(0xFF38BDF8)
                  )
                  Text(
                    text = "Sibil AI is thinking...",
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = SibilAiSansFamily,
                      fontWeight = FontWeight.SemiBold
                    ),
                    color = palette.textSecondary
                  )
                }
              } else {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    SibilAiLogo(modifier = Modifier.size(20.dp))
                    Text(
                      text = "Sibil AI",
                      style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = SibilAiSansFamily,
                        fontWeight = FontWeight.Bold
                      ),
                      color = palette.textPrimary
                    )
                    CircularProgressIndicator(
                      modifier = Modifier.size(14.dp),
                      strokeWidth = 2.dp,
                      color = Color(0xFF38BDF8)
                    )
                  }
                  Text(
                    text = streamingText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = SibilAiSansFamily,
                      fontSize = 14.5.sp,
                      lineHeight = 21.5.sp
                    ),
                    color = palette.textPrimary
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  @Composable
  fun renderInputComposer(modifier: Modifier = Modifier) {
    Column(
      modifier = modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      val attachment = pendingAttachment
      if (attachment != null || isCompressingImage) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = palette.nestedCardFill,
          border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            if (attachment != null) {
              Image(
                bitmap = attachment.previewBitmap,
                contentDescription = "Attached photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(10.dp))
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Photo Attached",
                  fontFamily = SibilAiSansFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                  color = palette.textPrimary
                )
                Text(
                  text = "${attachment.width}×${attachment.height}px JPEG",
                  fontSize = 11.sp,
                  fontFamily = SibilAiSansFamily,
                  color = palette.textSecondary
                )
              }
              IconButton(
                onClick = { pendingAttachment = null },
                modifier = Modifier.size(48.dp)
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "Remove photo",
                  tint = palette.textSecondary
                )
              }
            } else {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
              Text(
                text = "Optimizing photo...",
                fontFamily = SibilAiSansFamily,
                fontSize = 12.sp,
                color = palette.textSecondary
              )
            }
          }
        }
      }

      val inputTextColor = if (palette.isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
      val placeholderTextColor = if (palette.isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.cardFill,
        border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.42f)),
        shadowElevation = 6.dp,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp, max = 128.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          IconButton(
            onClick = { imagePickerLauncher.launch("image/*") },
            modifier = Modifier
              .size(48.dp)
              .testTag("study_ai_attach_photo_button")
          ) {
            Icon(
              imageVector = Icons.Filled.PhotoCamera,
              contentDescription = "Attach photo",
              tint = palette.accentIndigo
            )
          }

          BasicTextField(
            value = promptInput,
            onValueChange = { promptInput = it },
            singleLine = false,
            maxLines = 5,
            textStyle = TextStyle(
              fontFamily = SibilAiSansFamily,
              fontSize = 15.sp,
              lineHeight = 20.sp,
              fontWeight = FontWeight.Normal,
              color = inputTextColor
            ),
            cursorBrush = SolidColor(Color(0xFF38BDF8)),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(
              onSend = { submitPrompt(promptInput) }
            ),
            modifier = Modifier
              .weight(1f)
              .padding(horizontal = 14.dp, vertical = 12.dp)
              .testTag("study_ai_prompt_input"),
            decorationBox = { innerTextField ->
              Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
              ) {
                if (promptInput.isEmpty()) {
                  Text(
                    text = "Ask Sibil AI anything...",
                    style = TextStyle(
                      fontFamily = SibilAiSansFamily,
                      fontSize = 14.5.sp,
                      lineHeight = 20.sp,
                      color = placeholderTextColor
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                innerTextField()
              }
            }
          )

          val canSend = (promptInput.isNotBlank() || pendingAttachment != null) && !isGenerating
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(
                brush = if (canSend) SibilAiAccentGradient else Brush.linearGradient(
                  listOf(palette.nestedCardFill, palette.nestedCardFill)
                )
              )
              .clickable(enabled = canSend) {
                playCardHapticSound(context, localView)
                submitPrompt(promptInput)
              }
              .testTag("study_ai_send_button"),
            contentAlignment = Alignment.Center
          ) {
            if (isGenerating) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = Color(0xFF38BDF8)
              )
            } else {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send prompt",
                tint = if (canSend) Color.White else palette.textSecondary,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }
    }
  }

  MaterialTheme(
    colorScheme = MaterialTheme.colorScheme,
    shapes = MaterialTheme.shapes,
    typography = SibilAiTypography
  ) {
    // Clean Full-Screen Gemini Assistant Canvas (Zero Top Clutter)
    Column(
      modifier = modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
        .testTag("gemini_study_helper_screen")
    ) {
      // Flat, Borderless & Airy Top Header Bar (54dp, flush on background)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .background(Color.Transparent)
          .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        // Left Cluster: Back, Saved Chats, SibilAiLogo, Title & Tappable Key Status Dot
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f, fill = false)
        ) {
          IconButton(
            onClick = onBackToExtras,
            modifier = Modifier
              .size(38.dp)
              .testTag("study_ai_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Close Sibil AI",
              tint = palette.textPrimary
            )
          }

          IconButton(
            onClick = {
              savedThreads = GeminiStudyClient.loadThreads(context)
              isSavedChatsSheetOpen = true
            },
            modifier = Modifier
              .size(38.dp)
              .testTag("study_ai_history_button")
          ) {
            Icon(
              imageVector = Icons.Rounded.History,
              contentDescription = "Saved Chats",
              tint = palette.textPrimary
            )
          }

          SibilAiLogo(modifier = Modifier.size(22.dp))

          Text(
            text = "Sibil AI",
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = SibilAiSansFamily,
              fontSize = 17.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = (-0.2).sp
            ),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )

          Box(
            modifier = Modifier
              .size(22.dp)
              .clip(CircleShape)
              .testTag("study_ai_status_dot"),
            contentAlignment = Alignment.Center
          ) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(GoogleGreen)
            )
          }
        }

        // Right Cluster: Subtle Tinted + New Chat Pill
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val newChatTextColor = if (palette.isDark) Color(0xFF8AB4F8) else Color(0xFF1A73E8)
          Surface(
            onClick = { startNewBlankChat() },
            shape = RoundedCornerShape(16.dp),
            color = GoogleBlue.copy(alpha = 0.14f),
            modifier = Modifier
              .height(32.dp)
              .testTag("study_ai_new_chat_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = newChatTextColor,
                modifier = Modifier.size(15.dp)
              )
              Text(
                text = "New Chat",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontFamily = SibilAiSansFamily,
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.SemiBold
                ),
                color = newChatTextColor,
                maxLines = 1,
                softWrap = false
              )
            }
          }
        }
      }

      // Full-bleed Chat Canvas + Docked Composer
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
      ) {
        renderChatFeed(modifier = Modifier.fillMaxSize())
      }

      renderInputComposer()
    }

    // Saved Chats Bottom Sheet
    if (isSavedChatsSheetOpen) {
      val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
      ModalBottomSheet(
        onDismissRequest = { isSavedChatsSheetOpen = false },
        sheetState = sheetState,
        containerColor = palette.dialogSurface,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
      ) {
        MaterialTheme(
          colorScheme = MaterialTheme.colorScheme,
          shapes = MaterialTheme.shapes,
          typography = SibilAiTypography
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 18.dp)
              .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Icon(
                  imageVector = Icons.Rounded.History,
                  contentDescription = null,
                  tint = Color(0xFF38BDF8)
                )
                Text(
                  text = "Saved Chats",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SibilAiSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                  ),
                  color = palette.textPrimary
                )
              }
              Surface(
                onClick = {
                  isSavedChatsSheetOpen = false
                  startNewBlankChat()
                },
                shape = RoundedCornerShape(16.dp),
                color = palette.nestedCardFill,
                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
                modifier = Modifier.height(36.dp)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(16.dp)
                  )
                  Text(
                    text = "New Chat",
                    fontFamily = SibilAiSansFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                  )
                }
              }
            }

            if (savedThreads.isEmpty()) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "No saved conversations yet.",
                  style = MaterialTheme.typography.bodyMedium.copy(fontFamily = SibilAiSansFamily),
                  color = palette.textSecondary
                )
              }
            } else {
              LazyColumn(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                items(savedThreads, key = { it.id }) { thread ->
                  val isCurrent = thread.id == activeThread.id
                  val lastSnippet = thread.messages.lastOrNull()?.text
                    ?.let(::normalizeAiLatexDelimiters)
                    ?.replace('\n', ' ')
                    ?.trim()
                    ?.ifEmpty { "Photo message" }
                    ?: "Empty conversation"
                  Surface(
                    onClick = { switchToThread(thread) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isCurrent) {
                      Color(0xFF0284C7).copy(alpha = if (palette.isDark) 0.20f else 0.10f)
                    } else {
                      palette.nestedCardFill
                    },
                    border = BorderStroke(
                      width = if (isCurrent) 1.4.dp else 1.dp,
                      color = if (isCurrent) Color(0xFF38BDF8) else palette.nestedBorderColor
                    ),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("saved_chat_thread_${thread.id}")
                  ) {
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                      Box(
                        modifier = Modifier
                          .size(8.dp)
                          .clip(CircleShape)
                          .background(if (isCurrent) Color(0xFF38BDF8) else palette.textSecondary.copy(alpha = 0.35f))
                      )
                      Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                      ) {
                        Text(
                          text = thread.title,
                          style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = SibilAiSansFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                          ),
                          color = palette.textPrimary,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                        Text(
                          text = "${formatRelativeTimestamp(thread.updatedAt)} • $lastSnippet",
                          style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = SibilAiSansFamily,
                            fontSize = 12.sp
                          ),
                          color = palette.textSecondary,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                      }
                      IconButton(
                        onClick = {
                          val updated = GeminiStudyClient.deleteThread(context, thread.id)
                          savedThreads = updated
                          if (thread.id == activeThread.id) {
                            val fallback = updated.firstOrNull() ?: GeminiChatThread(title = "New Chat")
                            activeThread = fallback
                            GeminiStudyClient.saveActiveThreadId(context, fallback.id)
                          }
                        },
                        modifier = Modifier
                          .size(48.dp)
                          .testTag("delete_chat_thread_${thread.id}")
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.DeleteOutline,
                          contentDescription = "Delete conversation",
                          tint = palette.textSecondary
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

  }
}
