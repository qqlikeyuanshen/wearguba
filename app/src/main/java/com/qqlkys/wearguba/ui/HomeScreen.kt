package com.qqlkys.wearguba.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import coil.compose.AsyncImage
import com.qqlkys.wearguba.api.Article
import com.qqlkys.wearguba.api.QuoteData

private val BG = Color(0xFF1A1A2E); private val SF = Color(0xFF22223B)
private val ACC = Color(0xFF4361EE); private val RED = Color(0xFFFF4444)
private val GRN = Color(0xFF00C853)
private val TXT = Color(0xFFEEEEEE); private val TXT2 = Color(0xFF999999); private val TXT3 = Color(0xFF666666)

@Composable
fun HomeScreen(vm: GubaVM, onSearch: () -> Unit, onDetail: (Article) -> Unit, onQuotes: () -> Unit, onHot: () -> Unit) {
    val posts by vm.posts.collectAsState()
    val sort by vm.sort.collectAsState()
    val code by vm.code.collectAsState()
    val name by vm.stockName.collectAsState()
    val bq by vm.barQuote.collectAsState()
    val isHome = code == "gssz"

    when (val s = posts) {
        is S.Loading -> Box(Modifier.fillMaxSize().background(BG), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is S.Err -> Box(Modifier.fillMaxSize().background(BG).padding(20.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("😵", fontSize = 24.sp); Spacer(Modifier.height(8.dp))
                Text(s.m, color = TXT2, fontSize = 11.sp); Spacer(Modifier.height(12.dp))
                Button(onClick = { vm.refresh() }, Modifier.height(30.dp)) { Text("重试", fontSize = 10.sp) }
            }
        }
        is S.Ok -> {
            val ls = rememberScalingLazyListState()
            ScalingLazyColumn(Modifier.fillMaxSize().background(BG), state = ls, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                item { TopBar(name, bq, isHome, onQuotes, onHot, onSearch, { vm.goHome() }) }
                item { SortRow(sort) { vm.setSort(it) } }
                items(s.d.size) { i -> PostCard(s.d[i]) { onDetail(s.d[i]) } }
                item { Spacer(Modifier.height(30.dp)) }
            }
        }
        else -> {}
    }
}

@Composable
private fun TopBar(name: String, bq: QuoteData?, isHome: Boolean, onQuotes: () -> Unit, onHot: () -> Unit, onSearch: () -> Unit, onHome: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(SF).padding(horizontal = 6.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(name, color = TXT, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (bq != null && bq.p > 0) {
                val clr = if (bq.pct >= 0) RED else GRN
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(String.format("%.2f", bq.p), color = TXT2, fontSize = 10.sp)
                    Spacer(Modifier.width(4.dp))
                    Text(String.format("%+.2f%%", bq.pct), color = clr, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Button(onClick = onQuotes, Modifier.height(26.dp)) { Text("行情", fontSize = 9.sp) }
        Button(onClick = onHot, Modifier.height(26.dp)) { Text("🔥", fontSize = 12.sp) }
        if (!isHome) { Button(onClick = onHome, Modifier.height(26.dp)) { Text("🏠", fontSize = 12.sp) } }
        Button(onClick = onSearch, Modifier.height(26.dp)) { Text("🔍", fontSize = 12.sp) }
    }
}

@Composable
private fun SortRow(cur: Int, onPick: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(1 to "最新", 2 to "热门").forEach { (t, l) ->
            val sel = cur == t
            Chip(label = { Text(l, fontSize = 10.sp) }, onClick = { onPick(t) }, Modifier.height(22.dp),
                colors = if (sel) ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors())
        }
    }
}

@Composable
private fun PostCard(a: Article, onClick: () -> Unit) {
    Card(onClick = onClick, Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.fillMaxWidth().background(SF, RoundedCornerShape(8.dp)).padding(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val av = a.avatarUrl
                if (av.isNotBlank()) {
                    AsyncImage(model = av, contentDescription = null, modifier = Modifier.size(18.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(6.dp))
                }
                Text(a.nickname ?: "匿名", color = TXT2, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(fmtTime(a.publishTime), color = TXT3, fontSize = 9.sp)
            }
            Spacer(Modifier.height(4.dp))
            Text(a.title, color = TXT, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 17.sp)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (a.stockName != null) Box(Modifier.background(ACC.copy(alpha = 0.15f), RoundedCornerShape(3.dp)).padding(horizontal = 4.dp, vertical = 1.dp)) {
                    Text(a.stockName, color = ACC, fontSize = 9.sp, maxLines = 1)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { Badge("💬", a.commentCount); Badge("👁", a.clickCount) }
            }
        }
    }
}

@Composable private fun Badge(i: String, c: Int) { Text("$i ${fmtCnt(c)}", color = TXT3, fontSize = 9.sp) }
private fun fmtCnt(c: Int) = when { c >= 10000 -> "${c / 10000}万"; c >= 1000 -> "${c / 1000}k"; c > 0 -> "$c"; else -> "" }
private fun fmtTime(t: String?): String {
    if (t.isNullOrBlank()) return ""
    try { val f = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.CHINA); val d = f.parse(t) ?: return t; val diff = System.currentTimeMillis() - d.time; return when { diff < 60_000 -> "刚刚"; diff < 3_600_000 -> "${diff / 60_000}m"; diff < 86_400_000 -> "${diff / 3_600_000}h"; diff < 172_800_000 -> "昨天"; else -> java.text.SimpleDateFormat("MM-dd", java.util.Locale.CHINA).format(d) } } catch (_: Exception) { return t }
}
