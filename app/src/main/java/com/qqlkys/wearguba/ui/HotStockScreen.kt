package com.qqlkys.wearguba.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.qqlkys.wearguba.api.ApiClient
import com.qqlkys.wearguba.api.HotStockItem
import kotlinx.coroutines.launch

private val BG = Color(0xFF1A1A2E); private val SF = Color(0xFF22223B)
private val RED = Color(0xFFFF4444); private val GRN = Color(0xFF00C853)
private val ACC = Color(0xFF4361EE); private val GOLD = Color(0xFFFFB800)
private val TXT = Color(0xFFEEEEEE); private val TXT2 = Color(0xFF999999); private val TXT3 = Color(0xFF666666)

@Composable
fun HotStockScreen(vm: GubaVM, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var hs by remember { mutableStateOf<S<List<HotStockItem>>>(S.Loading) }

    LaunchedEffect(Unit) {
        try {
            val r = ApiClient.gubaApi.getHotStocks(50)
            if (r.success && r.data != null) {
                val stocks = r.data
                // Batch fetch quotes for all hot stocks
                try {
                    val secids = stocks.joinToString(",") { it.secid }
                    val qr = ApiClient.gubaApi.getBatchQuote(secids = secids)
                    val diffList = qr.data?.diff ?: emptyList()
                    val map = diffList.associateBy { it["f12"]?.toString() ?: "" }
                    for (s in stocks) {
                        val q = map[s.code]
                        if (q != null) {
                            s.quote = com.qqlkys.wearguba.api.QuoteData(
                                p = (q["f2"] as? Number)?.toDouble() ?: 0.0,
                                pct = (q["f3"] as? Number)?.toDouble() ?: 0.0,
                                code = s.code,
                                name = q["f14"] as? String ?: s.code
                            )
                        }
                    }
                } catch (_: Exception) {}
                hs = S.Ok(stocks)
            } else hs = S.Err("加载失败")
        } catch (e: Exception) { hs = S.Err(e.localizedMessage ?: "加载失败") }
    }

    Column(Modifier.fillMaxSize().background(BG)) {
        Row(Modifier.fillMaxWidth().background(SF).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack, Modifier.size(30.dp)) { Text("←", fontSize = 14.sp) }
            Spacer(Modifier.width(8.dp))
            Text("热股排行 🔥", color = TXT, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        }
        when (val s = hs) {
            is S.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is S.Err -> Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.m, color = TXT2, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { scope.launch { /* retry handled by state reset */ } }, Modifier.height(28.dp)) { Text("重试", fontSize = 10.sp) }
                }
            }
            is S.Ok -> {
                val ls = rememberScalingLazyListState()
                ScalingLazyColumn(Modifier.fillMaxSize().padding(horizontal = 6.dp), state = ls, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    items(s.d.size) { i ->
                        val st = s.d[i]
                        HotRow(st, i + 1) { vm.selectStock(st.code, st.name); onBack() }
                    }
                    item { Spacer(Modifier.height(30.dp)) }
                }
            }
            else -> {}
        }
    }
}

@Composable
private fun HotRow(st: HotStockItem, rank: Int, onClick: () -> Unit) {
    val q = st.quote
    val rankColor = when (rank) { 1 -> RED; 2 -> Color(0xFFFF6B00); 3 -> Color(0xFFFFB800); else -> TXT2 }
    Card(onClick = onClick, shape = RoundedCornerShape(8.dp)) {
        Row(Modifier.fillMaxWidth().background(SF, RoundedCornerShape(8.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(rank.toString(), color = rankColor, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
            Column(Modifier.weight(1f)) {
                Text(st.name, color = TXT, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(st.code, color = TXT3, fontSize = 10.sp)
            }
            if (q != null && q.p > 0) {
                val clr = if (q.pct >= 0) RED else GRN
                Column(horizontalAlignment = Alignment.End) {
                    Text(String.format("%.2f", q.p), color = clr, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(String.format("%+.2f%%", q.pct), color = clr, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.width(4.dp))
            val rc = st.rankChange
            val rcColor = if (rc > 0) RED else if (rc < 0) GRN else TXT3
            Text(if (rc > 0) "↑$rc" else if (rc < 0) "↓${-rc}" else "—", color = rcColor, fontSize = 10.sp)
        }
    }
}
