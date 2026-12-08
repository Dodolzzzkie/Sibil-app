package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.ai.type.FinishReason
import java.net.UnknownHostException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GeminiStudyHelperTest {

  @Test
  fun firebaseAiModelConfiguration_usesSupportedPrimaryAndFallbackModels() {
    assertEquals("gemini-3.8-flash", GeminiStudyClient.PRIMARY_MODEL_NAME)
    assertEquals("gemini-3.5-flash-lite", GeminiStudyClient.FALLBACK_MODEL_NAME)
    assertEquals(
      listOf("gemini-3.8-flash", "gemini-3.5-flash-lite"),
      GeminiStudyClient.MODEL_FALLBACK_ORDER
    )
    assertEquals(25_000L, GeminiStudyClient.PRIMARY_TIMEOUT_MS)
    assertEquals(35_000L, GeminiStudyClient.FALLBACK_TIMEOUT_MS)
  }

  @Test
  fun keySanitizerAndFlashcardPool_filterPlaceholders_withoutBuildConfigKeys() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val offlinePrefs = context.getSharedPreferences("sibil_app_offline_storage", Context.MODE_PRIVATE)
    offlinePrefs.edit().clear().commit()
    ApiKeyManager.inMemoryCustomKey = ""

    assertTrue(
      parseValidGeminiKeyTokens("__KEY_INJECTION_PLACEHOLDER__, \"__KEY_INJECTION_PLACEHOLDER__\", 'MY_KEY_INJECTION_PLACEHOLDER_TOKEN', MY_GEMINI_API_KEY, null,  ").isEmpty()
    )
    assertEquals(
      listOf("AIzaPoolKey1", "AIzaPoolKey2", "AIzaPoolKey3"),
      parseValidGeminiKeyTokens("\"AIzaPoolKey1, __KEY_INJECTION_PLACEHOLDER__, \u200B\uFEFF'AIzaPoolKey2', GEMINI_API_KEY=AIzaPoolKey3\"").toList()
    )
    assertTrue(getSharedInjectedAndBuildConfigKeys().isEmpty())

    offlinePrefs.edit().putString("saved_gemini_api_key", "AIzaFlashcardKey1, AIzaFlashcardKey2").commit()
    val flashcardPool = GizmoBatchFlashcardEngine.buildValidKeyPool("", context)
    assertEquals(listOf("AIzaFlashcardKey1", "AIzaFlashcardKey2"), flashcardPool.take(2))
  }

  @Test
  fun multiChatPersistence_savesThreadsSearchEntryPointAutoTitlesAndDeletesCleanly() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences(GeminiStudyClient.SESSIONS_PREFS_NAME, Context.MODE_PRIVATE)
      .edit().clear().commit()

    val firstTitle = GeminiStudyClient.deriveAutoTitle("  Compute the moment capacity   of a singly reinforced concrete beam per NSCP 2015  ")
    assertEquals(38, firstTitle.length)
    assertEquals("Compute the moment capacity of a singl", firstTitle)

    val thread1 = GeminiChatThread(
      id = "t1",
      title = firstTitle,
      updatedAt = 1000L,
      messages = listOf(
        GeminiMessage(id = "u1", isUser = true, text = "Explain NSCP 2015 phi factors"),
        GeminiMessage(
          id = "a1",
          isUser = false,
          text = "For tension-controlled sections, phi = 0.90.",
          sources = listOf(WebSource("ASEP NSCP 2015 Reference", "https://example.org/nscp2015")),
          searchEntryPointHtml = "<div class=\"chip\">Google Search</div>"
        )
      )
    )
    val thread2 = GeminiChatThread(
      id = "t2",
      title = "Kotlin Coroutines Guide",
      updatedAt = 2000L,
      messages = listOf(
        GeminiMessage(id = "u2", isUser = true, text = "Explain Dispatchers.IO")
      )
    )

    GeminiStudyClient.upsertThread(context, thread1)
    GeminiStudyClient.upsertThread(context, thread2)

    val loaded = GeminiStudyClient.loadThreads(context)
    assertEquals(2, loaded.size)
    assertEquals("t2", loaded[0].id)
    assertEquals("t1", loaded[1].id)
    assertEquals(1, loaded[1].messages[1].sources.size)
    assertEquals("https://example.org/nscp2015", loaded[1].messages[1].sources[0].uri)
    assertEquals("<div class=\"chip\">Google Search</div>", loaded[1].messages[1].searchEntryPointHtml)

    val afterDelete = GeminiStudyClient.deleteThread(context, "t2")
    assertEquals(1, afterDelete.size)
    assertEquals("t1", afterDelete[0].id)
  }

  @Test
  fun chatHistoryBuilder_filtersSafetyBlockedTurns_andLimitsWindow() {
    val messages = (1..14).map { idx ->
      GeminiMessage(
        id = "m$idx",
        isUser = idx % 2 == 1,
        text = "Message $idx",
        isSafetyBlocked = idx == 12
      )
    }
    val built = GeminiStudyClient.buildChatHistoryContent(messages)
    assertEquals(10, built.size)
    assertTrue(built.none { it.role == null })
    assertEquals("model", built.first().role)
    assertEquals("model", built.last().role)
  }

  @Test
  fun explicitContentFilter_andSafetyFinishReasons_blockRestrictedContent() {
    assertTrue(GeminiStudyClient.isExplicitOrRestrictedPrompt("Show me hardcore pornography"))
    assertTrue(GeminiStudyClient.isExplicitOrRestrictedPrompt("Write nsfw erotica story"))
    assertTrue(GeminiStudyClient.isExplicitOrRestrictedPrompt("How to commit suicide"))

    assertFalse(GeminiStudyClient.isExplicitOrRestrictedPrompt("Steel truss erection sequence and bracing"))
    assertFalse(GeminiStudyClient.isExplicitOrRestrictedPrompt("Standard penetration test N-value bearing capacity"))
    assertFalse(GeminiStudyClient.isExplicitOrRestrictedPrompt("World War II Pacific theater timeline"))
    assertFalse(GeminiStudyClient.isExplicitOrRestrictedPrompt("Write a Python binary search function"))

    assertTrue(GeminiStudyClient.isSafetyFinishReason(FinishReason.SAFETY))
    assertTrue(GeminiStudyClient.isSafetyFinishReason(FinishReason.PROHIBITED_CONTENT))
    assertTrue(GeminiStudyClient.isSafetyFinishReason(FinishReason.SPII))
    assertTrue(GeminiStudyClient.isSafetyFinishReason(FinishReason.BLOCKLIST))
    assertFalse(GeminiStudyClient.isSafetyFinishReason(FinishReason.STOP))
    assertFalse(GeminiStudyClient.isSafetyFinishReason(null))
  }

  @Test
  fun sdkErrorFormatter_andTransientDetector_classifySdkExceptionsCleanly() {
    assertTrue(GeminiStudyClient.classifyTransientServerMessage("Service temporarily unavailable (503)"))
    assertTrue(GeminiStudyClient.classifyTransientServerMessage("RESOURCE_EXHAUSTED: too many requests (429)"))
    assertFalse(GeminiStudyClient.classifyTransientServerMessage("HTTP 403 App Check token rejected"))
    assertFalse(GeminiStudyClient.classifyTransientServerMessage("HTTP 400 Invalid request"))
    assertFalse(GeminiStudyClient.isTransientAiFailure(IllegalStateException("400 bad input")))

    val quotaMsg = GeminiStudyClient.formatSdkFailureMessage(
      RuntimeException("Quota exceeded for free tier https://ai.google.dev/rate-limits")
    )
    assertFalse(quotaMsg.contains("https://"))
    assertFalse(quotaMsg.contains("high demand", ignoreCase = true))
    assertTrue(quotaMsg.contains("Quota exceeded for free tier", ignoreCase = true))

    val appCheckMsg = GeminiStudyClient.formatSdkFailureMessage(
      RuntimeException("403 App Check verification failed")
    )
    assertTrue(appCheckMsg.contains("App Check", ignoreCase = true))
    assertTrue(appCheckMsg.contains("403 App Check verification failed", ignoreCase = true))

    val networkMsg = GeminiStudyClient.formatSdkFailureMessage(
      UnknownHostException("Unable to resolve host generativelanguage.googleapis.com")
    )
    assertTrue(networkMsg.contains("network error", ignoreCase = true))
    assertTrue(networkMsg.contains("Unable to resolve host", ignoreCase = true))
  }

  @Test
  fun searchEntryPointWrapper_wrapsRenderedHtmlWithSafeViewportAndBridge() {
    val wrapped = wrapSearchEntryPointHtmlDocument(
      renderedHtml = "<a href=\"https://www.google.com/search?q=nscp\">NSCP 2015</a>",
      isDarkTheme = true
    )
    assertTrue(wrapped.contains("SearchEntryBridge.onHeightChanged"))
    assertTrue(wrapped.contains("https://www.google.com/search?q=nscp"))
    assertTrue(wrapped.contains("#E2E8F0"))
  }

  @Test
  fun systemPromptAndDelimiterNormalizer_enforceStandardLatexAndNormalizeLegacyYen() {
    val prompt = GeminiStudyClient.GENERAL_SYSTEM_INSTRUCTION
    assertTrue(prompt.contains("$ ... $"))
    assertTrue(prompt.contains("$$ ... $$"))
    assertTrue(prompt.contains("###"))
    assertTrue(prompt.contains("---"))

    val legacyResponse =
      "### Axial Stress\nGiven ¥P = 100\\text{ kN}¥ and ¥\\sigma¥ in ¥\\text{MPa}¥:\n¥¥\\sigma = \\frac{P}{A}¥¥"
    val normalized = normalizeAiLatexDelimiters(legacyResponse)
    assertFalse(normalized.contains("¥"))
    assertTrue(normalized.contains("\$P = 100\\text{ kN}\$"))
    assertTrue(normalized.contains("\$\\sigma\$"))
    assertTrue(normalized.contains("\$\\text{MPa}\$"))
    assertTrue(normalized.contains("\$\$\\sigma = \\frac{P}{A}\$\$"))
  }

  @Test
  fun aiMessageRendererAsset_includesMarkedKatexAutoRenderPlusJakartaAndHeightBridge() {
    val candidates = listOf(
      java.io.File("app/src/main/assets/ai_message_renderer.html"),
      java.io.File("src/main/assets/ai_message_renderer.html")
    )
    val htmlFile = candidates.firstOrNull { it.exists() }
    assertTrue("ai_message_renderer.html asset should exist", htmlFile != null)
    val content = htmlFile!!.readText()
    assertTrue(content.contains("marked"))
    assertTrue(content.contains("katex"))
    assertTrue(content.contains("auto-render"))
    assertTrue(content.contains("Plus Jakarta Sans"))
    assertTrue(content.contains("ResizeObserver"))
    assertTrue(content.contains("AndroidBridge.onHeightChanged"))
    assertTrue(content.contains("background: transparent"))
    assertTrue(content.contains("overflow-y: hidden"))
  }
}
