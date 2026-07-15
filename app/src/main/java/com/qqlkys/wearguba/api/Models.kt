package com.qqlkys.wearguba.api

import com.google.gson.annotations.SerializedName

// --- Search ---
data class SearchResult(@SerializedName("code") val code: String, @SerializedName("msg") val msg: String, @SerializedName("result") val result: SearchResultData?)
data class SearchResultData(@SerializedName("labelList") val labelList: List<LabelGroup>?)
data class LabelGroup(@SerializedName("name") val name: String, @SerializedName("type") val type: String, @SerializedName("quoteList") val quoteList: List<StockItem>?)
data class StockItem(
    @SerializedName("code") val code: String,
    @SerializedName("shortName") val shortName: String,
    @SerializedName("market") val market: Int? = null,
    @SerializedName("securityTypeName") val typeName: String? = null
) {
    val secid: String get() = when (market) { 1 -> "1.$code"; else -> "0.$code" }
    var quote: QuoteData? = null
}

// --- Push2 (single-stock: f43/f170 are ×100; batch-ulist: f2/f3 are real) ---
data class QuoteResponse(@SerializedName("data") val data: QuoteData?)
data class QuoteData(
    val p: Double = 0.0,   // real price (÷100 if from single-stock, raw if from batch)
    val pct: Double = 0.0, // real change% (÷100 if from single-stock, raw if from batch)
    val code: String? = null,
    val name: String? = null,
    val prev: Double = 0.0  // preClose from single-stock only (f60 ÷100)
)

// --- Articles ---
data class ArticleListResponse(@SerializedName("re") val re: List<Article>, @SerializedName("count") val count: Int = 0)
data class Article(
    @SerializedName("post_id") val postId: Long,
    @SerializedName("post_title") val title: String,
    @SerializedName("stockbar_code") val stockCode: String,
    @SerializedName("stockbar_name") val stockName: String?,
    @SerializedName("stockbar_type") val stockType: Int?,
    @SerializedName("stockbar_exchange") val exchange: Int?,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("user_nickname") val nickname: String?,
    @SerializedName("post_click_count") val clickCount: Int,
    @SerializedName("post_forward_count") val forwardCount: Int,
    @SerializedName("post_like_count") val likeCount: Int = 0,
    @SerializedName("post_comment_count") val commentCount: Int,
    @SerializedName("post_publish_time") val publishTime: String?,
    @SerializedName("post_last_time") val lastTime: String?,
    @SerializedName("post_has_pic") val hasPic: Boolean,
    @SerializedName("post_has_video") val hasVideo: Boolean,
    @SerializedName("post_top_status") val topStatus: Int,
    @SerializedName("user_extendinfos") val userInfoRaw: Any? = null
) {
    val avatarUrl: String get() = userId?.takeIf { it.isNotBlank() }?.let { "https://avator.eastmoney.com/qface/$it/360" } ?: ""
    val userInfo: UserInfo? get() = try { if (userInfoRaw is Map<*, *>) UserInfo((userInfoRaw as Map<*, *>)["asset_rank"]) else null } catch (_: Exception) { null }
}
data class UserInfo(val assetRank: Any? = null) {
    val levelDesc: String? get() = if (assetRank is Map<*, *>) (assetRank as Map<*, *>)["LevelDesc"]?.toString() else null
}

// --- Hot Stocks ---
data class HotListResponse(val success: Boolean, val data: List<HotStockItem>?, val count: Int = 0)
data class HotStockItem(
    val code: String,
    val market: String,
    val fullCode: String,
    val hotRank: Int,
    val rankChange: Int,
    val historyRankChange: Int = 0
) {
    var quote: QuoteData? = null
    val secid: String get() = when (market) { "sh" -> "1.$code"; else -> "0.$code" }
    val name: String get() = quote?.name ?: code
}
