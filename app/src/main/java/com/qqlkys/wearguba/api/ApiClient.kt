package com.qqlkys.wearguba.api

import com.google.gson.JsonParser
import okhttp3.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.nio.charset.Charset
import java.util.concurrent.TimeUnit

object ApiClient {
    private val okClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS).readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder()
                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 13; Pixel 7)")
                .addHeader("Referer", "https://guba.eastmoney.com/").build())
        }.build()

    private val sseClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS).readTimeout(8, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder()
                .addHeader("Referer", "https://www.sse.com.cn/").build())
        }.build()

    val gubaApi: GubaApiService = Retrofit.Builder()
        .baseUrl("https://gbapi.eastmoney.com/")
        .client(okClient).addConverterFactory(GsonConverterFactory.create())
        .build().create(GubaApiService::class.java)

    // --- SSE index ---
    suspend fun fetchSseIndex(code: String, fallbackName: String): IndexQuote {
        return try {
            val resp = sseClient.newCall(Request.Builder().url("https://yunhq.sse.com.cn:32042/v1/sh1/snap/$code").build()).execute()
            val body = resp.body?.string() ?: throw Exception("empty")
            val root = JsonParser.parseString(body).asJsonObject
            val snap = root.getAsJsonArray("snap")
            IndexQuote(name = snap[0].asString, price = snap[1].asDouble, prevClose = snap[2].asDouble)
        } catch (e: Exception) { IndexQuote(name = fallbackName, error = e.localizedMessage) }
    }

    // --- Push2 single stock (f43/f170 are ×100 → ÷100) ---
    suspend fun fetchQuote(code: String, market: Int = 0): QuoteData? {
        val secid = if (market == 1) "1.$code" else "0.$code"
        return try {
            val raw = gubaApi.getStockQuote(secid).data ?: return null
            QuoteData(p = (raw.f43 ?: 0.0) / 100, pct = (raw.f170 ?: 0.0) / 100, code = code, name = raw.f58, prev = (raw.f60 ?: 0.0) / 100)
        } catch (_: Exception) { null }
    }

    suspend fun fetchPush2Index(secid: String, name: String): IndexQuote {
        return try {
            val raw = gubaApi.getStockQuote(secid).data
            if (raw != null && raw.f43 != null) IndexQuote(name = raw.f58 ?: name, price = raw.f43 / 100, prevClose = (raw.f60 ?: 0.0) / 100)
            else IndexQuote(name = name, error = "无数据")
        } catch (e: Exception) { IndexQuote(name = name, error = e.localizedMessage) }
    }

    // --- Push2 batch (ulist.np/get — f2/f3 are real values, no ÷100) ---
    suspend fun fetchBatchQuotes(stocks: List<StockItem>) {
        if (stocks.isEmpty()) return
        try {
            val resp = gubaApi.getBatchQuote(secids = stocks.joinToString(",") { it.secid })
            val map = (resp.data?.diff ?: return).associateBy { it["f12"]?.toString() ?: "" }
            stocks.forEach { st ->
                val q = map[st.code] ?: return@forEach
                st.quote = QuoteData(
                    p = (q["f2"] as? Number)?.toDouble() ?: 0.0,
                    pct = (q["f3"] as? Number)?.toDouble() ?: 0.0,
                    code = st.code, name = q["f14"] as? String ?: st.shortName
                )
            }
        } catch (_: Exception) {}
    }

    // --- Article body ---
    suspend fun fetchArticleBody(stockCode: String, postId: Long): String {
        return try {
            val url = "https://guba.eastmoney.com/news,$stockCode,$postId.html"
            val resp = okClient.newCall(Request.Builder().url(url).build()).execute()
            val bytes = resp.body?.bytes() ?: return ""
            val head = String(bytes, 0, minOf(1024, bytes.size), Charsets.ISO_8859_1)
            val enc = Regex("charset\\s*=\\s*[\"']?([^\"'\\s>;]+)", RegexOption.IGNORE_CASE).find(head)
                ?.let { try { Charset.forName(it.groupValues[1]) } catch (_: Exception) { null } }
                ?: Charset.forName("GBK")
            val html = String(bytes, enc)
            val block = html.substringAfter("class=\"xeditor_content").substringAfter(">").substringBefore("<div class=\"newsoperation")
            if (block.isBlank()) ""
            else block.replace(Regex("<br\\s*/?>"), "\n").replace(Regex("<p[^>]*>"), "\n").replace("</p>", "\n")
                .replace(Regex("<span[^>]*>"), "").replace("</span>", "").replace("</div>", "")
                .replace(Regex("<a[^>]*>"), "").replace("</a>", "")
                .replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")
                .replace(Regex("\\n\\s*\\n+"), "\n\n").trim()
        } catch (_: Exception) { "" }
    }
}

data class IndexQuote(
    val name: String, val price: Double = 0.0, val prevClose: Double = 0.0, val error: String? = null
) {
    val changePct: Double get() = if (prevClose > 0) (price - prevClose) / prevClose * 100 else 0.0
    val fmtPrice: String get() = String.format("%.2f", price)
    val fmtPct: String get() = String.format("%+.2f%%", changePct)
}
