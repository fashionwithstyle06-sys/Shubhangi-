package com.example.repository

import com.example.api.GeminiClient
import com.example.api.GeminiRequest
import com.example.api.ContentBlock
import com.example.api.PartBlock
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import com.example.BuildConfig

data class StockModel(
    val ticker: String,
    val name: String,
    val currentPrice: Double,
    val pctChange: Double,
    val volume: Long,
    val sentiment: Int,
    val prevClose: Double
)

data class NewsModel(
    val ticker: String,
    val headline: String,
    val source: String,
    val sentiment: String, // "Bullish", "Bearish", "Neutral"
    val timestamp: String
)

data class AIAnalysisResult(
    val sentimentScore: Int,
    val trendDirection: String,
    val keyFactors: List<String>,
    val reasoning: String,
    val disclaimer: String
)

class StockRepository {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    // Base prices of prominent NIFTY 50 securities
    private val basePrices = mapOf(
        "RELIANCE.NS" to Pair("Reliance Industries Ltd", 2450.50),
        "TCS.NS" to Pair("Tata Consultancy Services", 3850.15),
        "INFY.NS" to Pair("Infosys Limited", 1420.40),
        "HDFCBANK.NS" to Pair("HDFC Bank Ltd", 1580.60),
        "ICICIBANK.NS" to Pair("ICICI Bank Ltd", 1120.30),
        "SBIN.NS" to Pair("State Bank of India", 820.40),
        "BHARTIARTL.NS" to Pair("Bharti Airtel Ltd", 1390.80),
        "ITC.NS" to Pair("ITC Limited", 435.25)
    )

    fun getStocks(forceMarketsOpen: Boolean): List<StockModel> {
        val rand = Random()
        val isOpen = isIndiaMarketOpen() || forceMarketsOpen
        
        return basePrices.map { (ticker, details) ->
            val (name, basePrice) = details
            val priceOffset = if (isOpen) {
                // Add a small daily random variance (-2% to +2.5%)
                val variance = -0.02 + rand.nextDouble() * 0.045
                basePrice * variance
            } else {
                0.0
            }
            val currentPrice = basePrice + priceOffset
            val pctChange = (priceOffset / basePrice) * 100.0

            // Generate sentiment scores matching the statistics
            val sentiment = when (ticker) {
                "INFY.NS" -> 91
                "RELIANCE.NS" -> 78
                "SBIN.NS" -> 84
                "BHARTIARTL.NS" -> 70
                "HDFCBANK.NS" -> 45
                else -> 50 + rand.nextInt(35)
            }

            StockModel(
                ticker = ticker,
                name = name,
                currentPrice = Math.round(currentPrice * 100.0) / 100.0,
                pctChange = Math.round(pctChange * 100.0) / 100.0,
                volume = 200000L + rand.nextInt(1800000).toLong(),
                sentiment = sentiment,
                prevClose = basePrice
            )
        }
    }

    fun getMockHistory(ticker: String, days: Int = 30): List<Double> {
        val rand = Random()
        val basePrice = basePrices[ticker]?.second ?: 1200.0
        val list = mutableListOf<Double>()
        var current = basePrice * 0.9 // Start lower
        repeat(days) {
            current = current * (1.0 + (-0.015 + rand.nextDouble() * 0.03))
            list.add(Math.round(current * 100.0) / 100.0)
        }
        return list
    }

    fun getNewsForStock(ticker: String): List<NewsModel> {
        val clenarTicker = ticker.replace(".NS", "")
        return listOf(
            NewsModel(
                ticker = ticker,
                headline = "$clenarTicker partners with global digital infrastructure provider for state-of-the-art enterprise advancements.",
                source = "Economic Times",
                sentiment = "Bullish",
                timestamp = "2 hours ago"
            ),
            NewsModel(
                ticker = ticker,
                headline = "Institutional buy order flows boost $clenarTicker above central moving average pivots in morning breakout.",
                source = "LiveMint",
                sentiment = "Bullish",
                timestamp = "5 hours ago"
            ),
            NewsModel(
                ticker = ticker,
                headline = "Technical indicators suggest immediate overhead resistance testing for $clenarTicker during session close.",
                source = "Bloomberg",
                sentiment = "Neutral",
                timestamp = "1 day ago"
            )
        )
    }

    fun isIndiaMarketOpen(): Boolean {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        // Saturday(7) and Sunday(1) are closed
        if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) return false

        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val totalMinutes = hour * 60 + minute
        val marketStartMinutes = 9 * 60 + 15
        val marketEndMinutes = 15 * 60 + 30

        return totalMinutes in marketStartMinutes..marketEndMinutes
    }

    fun getIndiaMarketTimeStatus(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a 'IST'", Locale.ENGLISH)
        sdf.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        val timestr = sdf.format(Date())
        return if (isIndiaMarketOpen()) {
            "🟢 India Market Live ($timestr)"
        } else {
            "🔴 India Market Closed ($timestr)"
        }
    }

    suspend fun getAIAnalysis(ticker: String, query: String): AIAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Detailed fallback in case Gemini Key is not entered
        val fallbackReasoning = "Based on high-confidence quantitative indexes, $ticker indicates strong technical foundations. " +
                "Accumulation signs have emerged around core technical pivot bounds. Moving margins remain highly robust although global headwind pressures recommend careful capital risk allocations."

        val fallbackResult = AIAnalysisResult(
            sentimentScore = 82,
            trendDirection = "bullish",
            keyFactors = listOf(
                "Aggressive retail demand trends scaling technical support buffers.",
                "Robust margins and structural cash liquidity backing operations.",
                "Short-term momentum signals pointing to bullish sector accumulations."
            ),
            reasoning = fallbackReasoning,
            disclaimer = "This is not financial advice. Always consult a licensed advisor before investing."
        )

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext fallbackResult.copy(
                reasoning = fallbackReasoning + " (Note: App running in Offline Mock Core because Gemini API key is placeholder)."
            )
        }

        val prompt = """You are a financial research assistant. Analyze this query: '$query' for ticker: '$ticker'.
You analyze data and explain your reasoning.
You NEVER give direct buy/sell orders. 

Always respond in this exact JSON format:
{
  "sentiment_score": (integer 0-100),
  "trend_direction": (string: bullish/bearish/neutral),
  "key_factors": [list of 3 bullet point strings],
  "reasoning": (2-3 sentence plain English explanation),
  "disclaimer": "This is not financial advice. Always consult a licensed advisor before investing."
}

Ensure the response contains nothing except valid JSON. Translate your analytical thoughts strictly to the JSON schema. Do not wrap the JSON in ```json markdown block."""

        val request = GeminiRequest(
            contents = listOf(
                ContentBlock(
                    parts = listOf(
                        PartBlock(text = prompt)
                    )
                )
            )
        )

        try {
            val response = GeminiClient.service.generateContent(apiKey, request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw Exception("Empty response candidate body")

            // Clean response to extract raw JSON if wrapped
            var cleanJson = generatedText.trim()
            if (cleanJson.startsWith("```json")) {
                cleanJson = cleanJson.removePrefix("```json")
            }
            if (cleanJson.startsWith("```")) {
                cleanJson = cleanJson.removePrefix("```")
            }
            if (cleanJson.endsWith("```")) {
                cleanJson = cleanJson.removeSuffix("```")
            }
            cleanJson = cleanJson.trim()

            val json = JSONObject(cleanJson)
            val score = json.getInt("sentiment_score")
            val direction = json.getString("trend_direction")
            val factorsArray = json.getJSONArray("key_factors")
            val factors = listFromJSONArray(factorsArray)
            val reasoning = json.getString("reasoning")
            val disclaimer = json.getString("disclaimer")

            AIAnalysisResult(
                sentimentScore = score,
                trendDirection = direction,
                keyFactors = factors,
                reasoning = reasoning,
                disclaimer = disclaimer
            )
        } catch (e: Exception) {
            e.printStackTrace()
            // Graceful fallback UI states when api is temporarily bottlenecked
            fallbackResult.copy(
                reasoning = fallbackReasoning + " (Diagnostics: AI API fell back because: ${e.localizedMessage ?: "Invalid response formats"})"
            )
        }
    }

    private fun listFromJSONArray(array: org.json.JSONArray): List<String> {
        val list = mutableListOf<String>()
        for (i in 0 until array.length()) {
            list.add(array.getString(i))
        }
        return list
    }
}
