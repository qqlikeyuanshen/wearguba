package com.qqlkys.wearguba.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface GubaApiService {
    // Articles
    @GET("webarticlelist/api/Article/Articlelist")
    suspend fun getArticles(
        @Query("code") code: String,
        @Query("sorttype") sortType: Int = 1,
        @Query("ps") ps: Int = 36,
        @Query("p") p: Int = 1,
        @Query("version") version: Int = 200,
        @Query("product") product: String = "Guba",
        @Query("plat") plat: String = "Web",
        @Query("needzd") needzd: Boolean = true
    ): ArticleListResponse

    // Search
    @GET("https://search-codetable.eastmoney.com/codetable/search/web/market")
    suspend fun search(@Query("keyword") kw: String): SearchResult

    // Push2 single-stock quote (f43/f170 are ×100 — ApiClient will ÷100)
    @GET("https://push2.eastmoney.com/api/qt/stock/get")
    suspend fun getStockQuote(
        @Query("secid") secid: String,
        @Query("fields") fields: String = "f43,f57,f58,f60,f170"
    ): StockQuoteRawWrapper

    // Push2 batch quotes (ulist.np/get — f2/f3/f12/f14 are real values, no ÷100 needed)
    @GET("https://push2.eastmoney.com/api/qt/ulist.np/get")
    suspend fun getBatchQuote(
        @Query("secids") secids: String,
        @Query("fields") fields: String = "f2,f3,f12,f14",
        @Query("ut") ut: String = "fa5fd1943c7b386f172d6893dbfba10b",
        @Query("fltt") fltt: Int = 2,
        @Query("invt") invt: Int = 2
    ): BatchQuoteResponse

    // Hot stocks (3rd party API — no AES required)
    @GET("https://stock.quicktiny.cn/api/hotlist/eastmoney")
    suspend fun getHotStocks(@Query("pageSize") pageSize: Int = 50): HotListResponse
}

// --- Push2 raw (×100 values, don't use directly) ---
data class StockQuoteRawWrapper(@SerializedName("data") val data: StockQuoteRaw?)
data class StockQuoteRaw(
    @SerializedName("f43") val f43: Double? = null,
    @SerializedName("f57") val f57: String? = null,
    @SerializedName("f58") val f58: String? = null,
    @SerializedName("f60") val f60: Double? = null,
    @SerializedName("f170") val f170: Double? = null
)

// --- Batch quote ---
data class BatchQuoteResponse(val data: BatchData?)
data class BatchData(val diff: List<Map<String, Any?>>?)
