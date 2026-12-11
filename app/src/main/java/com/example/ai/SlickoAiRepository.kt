package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SlickoAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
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

data class AiSentimentPill(
    val label: String,
    val count: Int,
    val isPositive: Boolean
)

data class AiReviewSummaryResult(
    val whatBuyersLove: List<String>,
    val headsUp: List<String>,
    val sentimentPills: List<AiSentimentPill>
)

data class VisualSearchMatchResult(
    val detectedItem: String,
    val suggestedCategory: String,
    val dominantColors: List<String>,
    val styleTags: List<String>,
    val searchKeywords: List<String>,
    val matchedSlugs: List<String>,
    val stylistInsight: String
)

data class TripOutfitDay(
    val dayLabel: String,
    val lookTitle: String,
    val stylingTip: String
)

data class AiTripCapsulePlan(
    val tripTitle: String,
    val climateNote: String,
    val packingSummary: String,
    val outfitDays: List<TripOutfitDay>,
    val recommendedSlugs: List<String>,
    val ownedWardrobeTips: List<String>
)

class SlickoAiRepository {

    private val copilotSystemInstruction = content {
        text(
            "You are Slicko AI Co-Pilot, a sharp, friendly Indian personal shopping assistant for Slicko (Bengaluru hyperlocal & pan-India commerce). " +
                "Always cite prices in INR (₹), highlight genuine savings (such as coupon SLICKO10 for -₹250, HDFC 10% instant discount, Express 60-Min Bengaluru delivery), " +
                "and keep responses crisp, structured, and under 120 words."
        )
    }

    private fun createCopilotModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = copilotSystemInstruction
        )

    private val primaryCopilotModel by lazy {
        createCopilotModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackCopilotModel by lazy {
        createCopilotModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val reviewSummarySchema = Schema.obj(
        properties = mapOf(
            "whatBuyersLove" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 concise positive highlights buyers love"
            ),
            "headsUp" to Schema.array(
                items = Schema.string(),
                description = "1 to 2 honest watch-outs or sizing tips from reviews"
            ),
            "sentimentPills" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Short 2-4 word sentiment phrase"),
                        "count" to Schema.integer(description = "Estimated mention count"),
                        "isPositive" to Schema.boolean(description = "True for praise, false for caution")
                    )
                ),
                description = "3 to 4 tappable sentiment tags"
            )
        )
    )

    private fun createReviewSummaryModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = reviewSummarySchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryReviewModel by lazy {
        createReviewSummaryModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackReviewModel by lazy {
        createReviewSummaryModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val visualSearchSchema = Schema.obj(
        properties = mapOf(
            "detectedItem" to Schema.string(description = "Concise name of the main fashion, footwear, watch, gadget, or lifestyle product visible in the image"),
            "suggestedCategory" to Schema.string(description = "Best matching Slicko category name"),
            "dominantColors" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 color names spotted in the photo"
            ),
            "styleTags" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 aesthetic or fabric tags like Minimalist, Handloom, Streetwear, Festive"
            ),
            "searchKeywords" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 search keywords to match similar products"
            ),
            "matchedSlugs" to Schema.array(
                items = Schema.string(),
                description = "3 to 6 exact product slugs picked strictly from the provided Slicko catalog list, ranked best match first"
            ),
            "stylistInsight" to Schema.string(description = "1 to 2 crisp sentences explaining the visual match and how to style it in Bengaluru")
        )
    )

    private fun createVisualSearchModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = visualSearchSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryVisionModel by lazy {
        createVisualSearchModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackVisionModel by lazy {
        createVisualSearchModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val tripPackerSchema = Schema.obj(
        properties = mapOf(
            "tripTitle" to Schema.string(description = "Catchy capsule title like 'Goa 4-Day Sun & Sand Capsule'"),
            "climateNote" to Schema.string(description = "Short weather & fabric tip for this destination"),
            "packingSummary" to Schema.string(description = "2-sentence overview of how the capsule stays within the INR budget"),
            "outfitDays" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "dayLabel" to Schema.string(description = "e.g. Day 1 • Arrival & Sunset"),
                        "lookTitle" to Schema.string(description = "Short outfit headline"),
                        "stylingTip" to Schema.string(description = "1 concise sentence pairing pieces")
                    )
                ),
                description = "Day-by-day outfit breakdown (2 to 5 days)"
            ),
            "recommendedSlugs" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 exact product slugs strictly from the provided catalog whose combined INR prices respect the budget"
            ),
            "ownedWardrobeTips" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 tips on re-wearing or pairing the shopper's already-delivered items"
            )
        )
    )

    private fun createTripPackerModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = tripPackerSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTripPackerModel by lazy {
        createTripPackerModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackTripPackerModel by lazy {
        createTripPackerModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamCopilotChat(
        history: List<Content>,
        userPrompt: String,
        catalogSummary: String,
        onChunk: (String) -> Unit
    ): String {
        val enrichedPrompt = buildString {
            appendLine("Live Slicko Store Context:")
            appendLine(catalogSummary)
            appendLine()
            append("Shopper Request: ")
            append(userPrompt)
        }
        return runWithFallback(primaryCopilotModel, fallbackCopilotModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateReviewSummary(product: Product): AiReviewSummaryResult {
        val reviewSnippet = product.reviews.joinToString("\n") { r ->
            "- ${r.author} (${r.rating}/5): ${r.comment} [Tags: ${r.tags.joinToString()}]"
        }
        val prompt = """
            Summarize verified Indian shopper reviews for "${product.title}" by ${product.brand} (price ${formatInr(product.priceInr)}, rating ${product.rating}/5 across ${product.reviewCount} reviews).
            Reviews:
            $reviewSnippet
            Return concise bullet points and sentiment pills matching the schema.
        """.trimIndent()

        val jsonString = runWithFallback(primaryReviewModel, fallbackReviewModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val json = JSONObject(jsonString)
        val loveArr = json.getJSONArray("whatBuyersLove")
        val loveList = (0 until loveArr.length()).map { loveArr.getString(it) }
        val headsArr = json.getJSONArray("headsUp")
        val headsList = (0 until headsArr.length()).map { headsArr.getString(it) }
        val pillsArr = json.getJSONArray("sentimentPills")
        val pills = (0 until pillsArr.length()).map { i ->
            val obj = pillsArr.getJSONObject(i)
            AiSentimentPill(
                label = obj.getString("label"),
                count = obj.optInt("count", 42),
                isPositive = obj.optBoolean("isPositive", true)
            )
        }
        return AiReviewSummaryResult(
            whatBuyersLove = loveList,
            headsUp = headsList,
            sentimentPills = pills
        )
    }

    suspend fun streamStylistRationale(
        primary: Product,
        companions: List<Product>,
        onChunk: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine("You are Slicko's AI Outfit & Lifestyle Stylist.")
            appendLine("Primary item: ${primary.title} (${primary.category}, ${formatInr(primary.priceInr)}).")
            appendLine("Paired catalog pieces: ${companions.joinToString { "${it.title} (${formatInr(it.priceInr)})" }}.")
            append("In 2 punchy sentences (max 40 words), explain why this Bengaluru look works together and mention the 15% bundle savings.")
        }
        return runWithFallback(primaryCopilotModel, fallbackCopilotModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun analyzePhotoForVisualSearch(
        bitmap: Bitmap,
        catalog: List<Product>,
        styleHint: String = ""
    ): VisualSearchMatchResult {
        val catalogIndex = catalog.take(40).joinToString("\n") { p ->
            "- slug=${p.slug} | ${p.title} | brand=${p.brand} | cat=${p.category} | price=${formatInr(p.priceInr)} | colors=${p.colors.joinToString("/") { it.name }}"
        }
        val promptText = buildString {
            appendLine("You are Slicko Snap-to-Shop Visual Search Engine for Indian e-commerce.")
            appendLine("Inspect this uploaded photo carefully. Identify the garment, footwear, watch, fragrance, gadget, or accessory, its colors, fabric/vibe, and pick 3 to 6 closest matching product slugs strictly from the Slicko catalog below.")
            if (styleHint.isNotBlank()) {
                appendLine("Shopper hint: $styleHint")
            }
            appendLine("Slicko Catalog:")
            appendLine(catalogIndex)
        }
        val multimodalContent = content {
            image(bitmap)
            text(promptText)
        }

        val jsonString = runWithFallback(primaryVisionModel, fallbackVisionModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(multimodalContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val json = JSONObject(jsonString)
        val validSlugs = catalog.map { it.slug }.toSet()
        val parsedSlugs = json.optJSONArray("matchedSlugs")?.let { arr ->
            (0 until arr.length()).map { arr.getString(it) }.filter { it in validSlugs }
        }.orEmpty()

        return VisualSearchMatchResult(
            detectedItem = json.optString("detectedItem", "Curated Style Match"),
            suggestedCategory = json.optString("suggestedCategory", "Fashion"),
            dominantColors = json.optJSONArray("dominantColors")?.let { arr ->
                (0 until arr.length()).map { arr.getString(it) }
            }.orEmpty(),
            styleTags = json.optJSONArray("styleTags")?.let { arr ->
                (0 until arr.length()).map { arr.getString(it) }
            }.orEmpty(),
            searchKeywords = json.optJSONArray("searchKeywords")?.let { arr ->
                (0 until arr.length()).map { arr.getString(it) }
            }.orEmpty(),
            matchedSlugs = parsedSlugs,
            stylistInsight = json.optString("stylistInsight", "Matched against Slicko's verified Indian catalog with 60-min Bengaluru Express options.")
        )
    }

    suspend fun generateCapsuleTripPlan(
        destination: String,
        days: Int,
        budgetInr: Int,
        vibe: String,
        catalog: List<Product>,
        ownedWardrobeTitles: List<String>
    ): AiTripCapsulePlan {
        val catalogLines = catalog.take(36).joinToString("\n") { p ->
            "- slug=${p.slug} | ${p.title} | ${p.brand} | ${p.category} | ${formatInr(p.priceInr)}"
        }
        val ownedSection = if (ownedWardrobeTitles.isEmpty()) {
            "None recorded yet"
        } else {
            ownedWardrobeTitles.take(6).joinToString(", ")
        }
        val prompt = """
            Build a smart Indian travel capsule wardrobe & packing plan for Slicko.
            Destination: $destination
            Duration: $days days
            Shopping Budget: ${formatInr(budgetInr)}
            Trip Vibe: $vibe
            Shopper's Already-Owned Delivered Items: $ownedSection

            Choose 3 to 5 exact product slugs strictly from the Slicko catalog below whose total stays close to or under ${formatInr(budgetInr)}, and pair them with the shopper's owned items across a day-by-day look plan.
            Slicko Catalog:
            $catalogLines
        """.trimIndent()

        val jsonString = runWithFallback(primaryTripPackerModel, fallbackTripPackerModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val json = JSONObject(jsonString)
        val validSlugs = catalog.map { it.slug }.toSet()
        val daysArr = json.optJSONArray("outfitDays")
        val parsedDays = if (daysArr != null) {
            (0 until daysArr.length()).map { i ->
                val obj = daysArr.getJSONObject(i)
                TripOutfitDay(
                    dayLabel = obj.optString("dayLabel", "Day ${i + 1}"),
                    lookTitle = obj.optString("lookTitle", "Curated Look"),
                    stylingTip = obj.optString("stylingTip", "Pair effortlessly with your travel essentials.")
                )
            }
        } else {
            emptyList()
        }
        val slugs = json.optJSONArray("recommendedSlugs")?.let { arr ->
            (0 until arr.length()).map { arr.getString(it) }.filter { it in validSlugs }
        }.orEmpty()
        val ownedTips = json.optJSONArray("ownedWardrobeTips")?.let { arr ->
            (0 until arr.length()).map { arr.getString(it) }
        }.orEmpty()

        return AiTripCapsulePlan(
            tripTitle = json.optString("tripTitle", "$destination $days-Day Capsule"),
            climateNote = json.optString("climateNote", "Breathable Indian layers recommended"),
            packingSummary = json.optString("packingSummary", "Curated capsule optimized for your ${formatInr(budgetInr)} budget."),
            outfitDays = parsedDays,
            recommendedSlugs = slugs,
            ownedWardrobeTips = ownedTips
        )
    }
}

