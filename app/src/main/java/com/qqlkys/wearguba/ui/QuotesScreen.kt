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
import androidx.wear.compose.material.*
import com.qqlkys.wearguba.api.IndexQuote

private val BG = Color(0xFF1A1A2E); private val SF = Color(0xFF22223B)
private val RED = Color(0xFFFF4444); private val GRN = Color(0xFF00C853)
private val TXT = Color(0xFFEEEEEE); private val TXT2 = Color(0xFF999999)

@Composable
fun QuotesScreen(vm: GubaVM, onBack: () -> Unit) {
    val indices by vm.indices.collectAsState()

    Column(Modifier.fillMaxSize().background(BG)) {
        Row(Modifier.fillMaxWidth().background(SF).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack, Modifier.size(30.dp)) { Text("←", fontSize = 14.sp) }
            Spacer(Modifier.width(8.dp))
            Text("实时行情", color = TXT, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        }
        when (val s = indices) {
            is S.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is S.Err -> Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) { Text(s.m, color = TXT2, fontSize = 11.sp) }
            is S.Ok -> {
                Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    s.d.forEach { idx ->
                        if (idx.price > 0) {
                            IndexCard(idx)
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
private fun IndexCard(idx: IndexQuote) {
    val clr = if (idx.changePct >= 0) RED else GRN
    Card(onClick = {}, Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
        Row(Modifier.fillMaxWidth().background(SF, RoundedCornerShape(8.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(idx.name, color = TXT, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(idx.fmtPrice, color = TXT2, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(idx.fmtPrice, color = clr, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(idx.fmtPct, color = clr, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
