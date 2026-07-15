package com.qqlkys.wearguba.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.qqlkys.wearguba.api.StockItem

private val BG = Color(0xFF1A1A2E); private val SF = Color(0xFF22223B)
private val ACC = Color(0xFF4361EE); private val RED = Color(0xFFFF4444); private val GRN = Color(0xFF00C853)
private val TXT = Color(0xFFEEEEEE); private val TXT2 = Color(0xFF999999); private val TXT3 = Color(0xFF666666)

@Composable
fun SearchScreen(vm: GubaVM, onBack: () -> Unit) {
    var q by remember { mutableStateOf("") }
    val s by vm.search.collectAsState()

    Column(Modifier.fillMaxSize().background(BG)) {
        Row(Modifier.fillMaxWidth().background(SF).padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack, Modifier.size(30.dp)) { Text("←", fontSize = 14.sp) }
            Spacer(Modifier.width(6.dp))
            Box(Modifier.weight(1f).background(SF, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 10.dp), contentAlignment = Alignment.CenterStart) {
                if (q.isEmpty()) Text("🔍 搜索股票代码/名称", color = TXT3, fontSize = 12.sp)
                BasicTextField(value = q, onValueChange = { q = it; vm.searchStock(it) }, textStyle = TextStyle(color = TXT, fontSize = 12.sp), cursorBrush = SolidColor(ACC), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }
        when (val st = s) {
            is S.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is S.Err -> Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) { Text(st.m, color = TXT2, fontSize = 11.sp, textAlign = TextAlign.Center) }
            is S.Ok -> {
                val ls = rememberScalingLazyListState()
                ScalingLazyColumn(Modifier.fillMaxSize().padding(horizontal = 6.dp), state = ls, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    items(st.d.size) { i ->
                        val sk = st.d[i]
                        StockRow(sk) { vm.selectStock(sk); onBack() }
                    }
                    item { Spacer(Modifier.height(30.dp)) }
                }
            }
            is S.Idle -> Box(Modifier.fillMaxSize().padding(30.dp), contentAlignment = Alignment.Center) { Text("输入代码或名称搜索", color = TXT2, fontSize = 11.sp, textAlign = TextAlign.Center) }
        }
    }
}

@Composable
private fun StockRow(st: StockItem, onClick: () -> Unit) {
    val q = st.quote
    Card(onClick = onClick, shape = RoundedCornerShape(8.dp)) {
        Row(Modifier.fillMaxWidth().background(SF, RoundedCornerShape(8.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(st.shortName, color = TXT, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${st.code}  ${st.typeName ?: ""}", color = TXT2, fontSize = 10.sp)
            }
            if (q != null && q.p > 0) {
                val clr = if (q.pct >= 0) RED else GRN
                Column(horizontalAlignment = Alignment.End) {
                    Text(String.format("%.2f", q.p), color = clr, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(String.format("%+.2f%%", q.pct), color = clr, fontSize = 10.sp)
                }
            } else {
                Text("→", color = ACC, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
