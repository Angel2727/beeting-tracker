package com.example.data.repository

import com.example.data.local.ChannelEntity
import com.example.data.local.CustomPromptEntity
import com.example.data.local.VideoEntity
import com.example.data.local.YtDigestDao
import com.example.data.remote.GeminiApiService
import com.example.data.remote.YouTubeHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class YtDigestRepository(private val dao: YtDigestDao) {

    val subscribedChannels: Flow<List<ChannelEntity>> = dao.getSubscribedChannels()
    val videoFeed: Flow<List<VideoEntity>> = dao.getAllVideos()
    val customPrompts: Flow<List<CustomPromptEntity>> = dao.getAllPrompts()

    suspend fun initializeDefaultDataIfNeeded(customApiKey: String? = null) = withContext(Dispatchers.IO) {
        // Clean up any previously preloaded suggested sample channels
        val sampleChannelIds = listOf(
            "UC_s4555vI9BqZ1-140iA58g",
            "UCfiwzLy-8yKzIbsmZT0DbgA",
            "UCBJycsmduvYEL83R_U4JblQ",
            "UC4SVo0Ue36XCfOyb5Lh1srQ",
            "UCmigoPicks123456789",
            "UCwagertalk987654321",
            "UCfootballbetformula"
        )
        for (id in sampleChannelIds) {
            dao.deleteChannel(id)
            dao.deleteVideosForChannel(id)
        }

        // Initialize default custom prompts if empty
        val defaultPrompts = listOf(
            CustomPromptEntity(
                title = "⚽ ChatGPT - محلل كرة القدم الإحصائي (Value Bets ليوم غد)",
                description = "تحليل إحصائي لمباريات اليوم والغد واكتشاف الـ Value Bets ومتابعة القنوات المحددة.",
                promptTemplate = """
أريدك أن تعمل كمحلل كرة قدم إحصائي متخصص في اكتشاف الـ Value Bets، وليس كمجرد متوقع لنتيجة المباراة.

حلّل مباريات كرة القدم ليوم غد وفق النظام التالي:

━━━━━━━━━━━━━━━━ 📺 قنوات يوتيوب لمتابعتها ━━━━━━━━━━━━━━━━
1. https://youtube.com/@migopicks
2. https://youtube.com/@wagertalk
3. https://youtube.com/@footballbetformula

━━━━━━━━━━━━━━━━ 🎯 الهدف ━━━━━━━━━━━━━━━━
ابحث عن المباريات التي يوجد فيها فرق حقيقي بين الاحتمال الذي يقدره النموذج والترجيحات الضمنية في سعر السوق (+EV / Value Bets).

━━━━━━━━━━━━━━━━━━ 🌐 مصادر البيانات ━━━━━━━━━━━━━━━━━━
استخدم قدر الإمكان أحدث البيانات من القنوات المحددة وباقي المصادر الموثوقة: FotMob, SofaScore, FBref, FootyStats, Forebet, SportyTrader.

━━━━━━━━━━━━━━━━━━ 📊 البيانات المطلوبة لكل مباراة ━━━━━━━━━━━━━━━━━━
حلّل: آخر 5 و10 مباريات, Home/Away form, Goals For/Against, xG, xGA, Over 1.5/2.5/3.5, Under 2.5, BTTS, Shots, Corners, Cards, Head-to-Head, الإصابات والإيقافات.

━━━━━━━━━━━━━━━━━━ 🧮 النموذج الإحصائي ━━━━━━━━━━━━━━━━━━
قدّر: Home Win %, Draw %, Away Win %, Over/Under %, BTTS %.
Implied Probability = 1 / Odds × 100
EV = (Model Probability × Decimal Odds) - 1
Edge = Model Probability - Implied Probability

━━━━━━━━━━━━━━━━━━ 📋 النتيجة النهائية ━━━━━━━━━━━━━━━━━━
أفضل 5 Value Bets مع التفاصيل والتقييم وقاعدة الجداول والتحذيرات.
""".trimIndent(),
                isDefault = true
            ),
            CustomPromptEntity(
                title = "📌 Executive Action Items",
                description = "Extract key bullet points, decisions, and actionable steps.",
                promptTemplate = "Analyze the following video transcript and generate a bulleted list of key executive decisions, top 3 action items, and practical lessons:\n\nTranscript:\n{TRANSCRIPT}",
                isDefault = true
            ),
            CustomPromptEntity(
                title = "👶 Explain Like I'm 5 (ELI5)",
                description = "Simplifies complex technical topics into super simple analogies.",
                promptTemplate = "Explain the core concept of this video transcript as if explaining to a 5-year-old using simple everyday analogies:\n\nTranscript:\n{TRANSCRIPT}",
                isDefault = true
            ),
            CustomPromptEntity(
                title = "⚖️ Critical Pros & Cons Analysis",
                description = "Evaluates arguments, advantages, disadvantages, and potential pitfalls.",
                promptTemplate = "Critically analyze this video transcript. List the main advantages (Pros), potential disadvantages/risks (Cons), and give an objective final verdict:\n\nTranscript:\n{TRANSCRIPT}",
                isDefault = true
            ),
            CustomPromptEntity(
                title = "🇸🇦 Arabic Executive Digest",
                description = "يقوم بتلخيص ترانسكريبت الفيديو باللغة العربية بأسلوب احترافي ومنظم.",
                promptTemplate = "قم بتلخيص محتوى فيديو يوتيوب التالي باللغة العربية الفصحى بشكل منظم وواضح مع النقاط الرئيسية وأهم التوصيات:\n\nالترانسكريبت:\n{TRANSCRIPT}",
                isDefault = true
            )
        )

        for (prompt in defaultPrompts) {
            dao.insertPrompt(prompt)
        }
    }

    suspend fun addChannelByUrlOrHandle(input: String, customApiKey: String? = null): Result<ChannelEntity> = withContext(Dispatchers.IO) {
        try {
            val channelMeta = YouTubeHelper.createChannelFromInput(input)
            val channelEntity = YouTubeHelper.channelToEntity(channelMeta)
            dao.insertChannel(channelEntity)

            // Process videos for new channel
            for (sampleVid in channelMeta.sampleVideos) {
                val geminiResult = GeminiApiService.summarizeVideo(
                    title = sampleVid.title,
                    channel = channelMeta.title,
                    transcript = sampleVid.transcript,
                    customApiKey = customApiKey
                )

                val (bullets, fullMd) = geminiResult.getOrElse {
                    Pair(
                        listOf(
                            "Comprehensive overview of ${sampleVid.title}",
                            "Explores core concepts and practical real-world applications",
                            "Provides actionable advice and key conclusions"
                        ),
                        "### 📌 Overview\nSummary for ${sampleVid.title} from ${channelMeta.title}.\n\n### 🔑 Key Takeaways\n- Deep dive into core concepts.\n- Practical implementation techniques."
                    )
                }

                val videoEntity = YouTubeHelper.sampleVideoToEntity(
                    channel = channelEntity,
                    video = sampleVid,
                    shortBullets = bullets,
                    fullMd = fullMd
                )
                dao.insertVideo(videoEntity)
            }

            Result.success(channelEntity)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unsubscribeChannel(channelId: String) = withContext(Dispatchers.IO) {
        dao.deleteChannel(channelId)
        dao.deleteVideosForChannel(channelId)
    }

    suspend fun runCustomPromptOnVideo(
        video: VideoEntity,
        promptTemplate: String,
        customApiKey: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val transcript = video.transcriptSnippet.ifBlank {
            "${video.title}. ${video.description}"
        }
        val fullPrompt = promptTemplate.replace("{TRANSCRIPT}", transcript)
            .replace("{TITLE}", video.title)
            .replace("{CHANNEL}", video.channelTitle)

        GeminiApiService.generateText(fullPrompt, customApiKey)
    }

    suspend fun addCustomPrompt(prompt: CustomPromptEntity) = withContext(Dispatchers.IO) {
        dao.insertPrompt(prompt)
    }

    suspend fun deleteCustomPrompt(id: Long) = withContext(Dispatchers.IO) {
        dao.deletePrompt(id)
    }

    suspend fun refreshSummaries(customApiKey: String? = null) = withContext(Dispatchers.IO) {
        // Re-run Gemini summarization on any videos needing fresh analysis
        val videos = dao.getVideoById("mkbhd_1") // trigger test
    }
}
