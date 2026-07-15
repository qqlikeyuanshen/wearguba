package com.qqlkys.wearguba.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qqlkys.wearguba.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class S<out T> { object Idle : S<Nothing>(); object Loading : S<Nothing>(); data class Ok<T>(val d: T) : S<T>(); data class Err(val m: String) : S<Nothing>() }

class GubaVM : ViewModel() {
    private val _code = MutableStateFlow("gssz"); val code: StateFlow<String> = _code
    private val _stockName = MutableStateFlow("股市实战"); val stockName: StateFlow<String> = _stockName
    private val _sort = MutableStateFlow(1); val sort: StateFlow<Int> = _sort
    private val _posts = MutableStateFlow<S<List<Article>>>(S.Idle); val posts: StateFlow<S<List<Article>>> = _posts
    private val _search = MutableStateFlow<S<List<StockItem>>>(S.Idle); val search: StateFlow<S<List<StockItem>>> = _search
    private val _indices = MutableStateFlow<S<List<IndexQuote>>>(S.Idle); val indices: StateFlow<S<List<IndexQuote>>> = _indices
    private val _barQuote = MutableStateFlow<QuoteData?>(null); val barQuote: StateFlow<QuoteData?> = _barQuote
    private var _currentArticle: Article? = null
    fun setArticle(a: Article) { _currentArticle = a }
    fun getArticle(): Article? = _currentArticle

    init { loadPosts("gssz"); loadIndices() }

    fun loadIndices() {
        viewModelScope.launch {
            _indices.value = S.Loading
            try {
                val sh = ApiClient.fetchSseIndex("000001", "上证")
                val kc = ApiClient.fetchSseIndex("000688", "科创50")
                val sz = fetchPush2Index("0.399001", "深证")
                val cy = fetchPush2Index("0.399006", "创业")
                val bj = fetchPush2Index("0.899050", "北证")
                _indices.value = S.Ok(listOfNotNull(sh, kc, sz, cy, bj))
            } catch (e: Exception) { _indices.value = S.Err("指数加载失败") }
        }
    }

    private suspend fun fetchPush2Index(secid: String, name: String): IndexQuote {
        return ApiClient.fetchPush2Index(secid, name)
    }

    fun loadPosts(c: String, s: Int = _sort.value) {
        viewModelScope.launch {
            _posts.value = S.Loading
            try {
                val r = ApiClient.gubaApi.getArticles(code = c, sortType = s).re
                _posts.value = S.Ok(r.takeIf { it.isNotEmpty() } ?: throw Exception("暂无帖子"))
            } catch (e: Exception) { _posts.value = S.Err(e.localizedMessage ?: "加载失败") }
        }
    }

    fun setSort(s: Int) { _sort.value = s; loadPosts(_code.value, s) }

    fun searchStock(kw: String) {
        viewModelScope.launch {
            if (kw.isBlank()) { _search.value = S.Idle; return@launch }
            _search.value = S.Loading
            try {
                val r = ApiClient.gubaApi.search(kw = kw)
                val stocks = r.result?.labelList?.flatMap { g -> g.quoteList ?: emptyList() }
                    ?.filter { st -> st.shortName.isNotBlank() } ?: emptyList()
                // Fetch batch quotes for search results
                if (stocks.isNotEmpty()) ApiClient.fetchBatchQuotes(stocks)
                _search.value = if (stocks.isNotEmpty()) S.Ok(stocks) else S.Err("未找到")
            } catch (_: Exception) { _search.value = S.Err("搜索失败") }
        }
    }

    fun selectStock(stock: StockItem) {
        selectStock(stock.code, stock.shortName, stock.market ?: 0)
    }
    fun selectStock(code: String, name: String, market: Int = 0) {
        _code.value = code; _stockName.value = name; _sort.value = 1
        loadPosts(code)
        viewModelScope.launch {
            _barQuote.value = ApiClient.fetchQuote(code, market)
        }
    }

    fun goHome() {
        _code.value = "gssz"; _stockName.value = "股市实战"; _sort.value = 1; _barQuote.value = null
        loadPosts("gssz")
    }

    fun refresh() { loadPosts(_code.value, _sort.value); loadIndices() }
}
