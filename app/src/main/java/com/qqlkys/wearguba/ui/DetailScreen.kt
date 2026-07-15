package com.qqlkys.wearguba.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import coil.compose.AsyncImage
import com.qqlkys.wearguba.api.Article
import com.qqlkys.wearguba.api.ApiClient
import kotlinx.coroutines.launch

private val BG = Color(0xFF1A1A2E); private val SF = Color(0xFF22223B)
private val ACC = Color(0xFF4361EE); private val GOLD = Color(0xFFFFB800)
private val TXT = Color(0xFFEEEEEE); private val TXT2 = Color(0xFF999999); private val TXT3 = Color(0xFF666666)
private val TXTBG = Color(0xFF2A2A3E)

@Composable
fun DetailScreen(a: Article, onBack: () -> Unit) {
    val ss = rememberScrollState()
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    var bodyText by remember { mutableStateOf<String?>(null) }
    var bodyError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(BG)) {
        Row(Modifier.fillMaxWidth().background(SF).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack, Modifier.size(30.dp)) { Text("←", fontSize = 12.sp) }
            Spacer(Modifier.width(6.dp))
            Text("帖子详情", color = TXT, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        }
        Column(Modifier.fillMaxSize().verticalScroll(ss).padding(12.dp)) {
            Text(a.title, color = TXT, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp)
            Spacer(Modifier.height(12.dp))
            Card(onClick = {}, shape = RoundedCornerShape(8.dp)) {
                Row(Modifier.fillMaxWidth().background(SF, RoundedCornerShape(8.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (a.avatarUrl.isNotBlank()) { AsyncImage(model = a.avatarUrl, contentDescription = null, modifier = Modifier.size(24.dp).clip(CircleShape), contentScale = ContentScale.Crop); Spacer(Modifier.width(8.dp)) }
                    Column { Text(a.nickname ?: "匿名用户", color = TXT, fontSize = 14.sp, fontWeight = FontWeight.Medium); a.userInfo?.levelDesc?.let { Text(it, color = GOLD, fontSize = 9.sp) } }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(onClick = {}, shape = RoundedCornerShape(8.dp)) {
                Row(Modifier.fillMaxWidth().background(SF, RoundedCornerShape(8.dp)).padding(10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatItem("👁", a.clickCount); StatItem("💬", a.commentCount); StatItem("🔄", a.forwardCount)
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(onClick = {}, shape = RoundedCornerShape(6.dp)) {
                Column(Modifier.fillMaxWidth().background(SF, RoundedCornerShape(6.dp)).padding(8.dp)) {
                    Text("🕐 ${a.publishTime ?: "未知"}", color = TXT2, fontSize = 10.sp)
                    Text("🔄 ${a.lastTime ?: "未知"}", color = TXT2, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            // View body / View in browser
            if (bodyText == null && bodyError == null) {
                Button(onClick = {
                    scope.launch {
                        loading = true
                        val b = ApiClient.fetchArticleBody(a.stockCode, a.postId)
                        loading = false
                        if (b.isBlank()) bodyError = "暂无正文" else bodyText = b
                    }
                }, Modifier.fillMaxWidth().height(36.dp)) {
                    if (loading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp) else Text("📖 查看正文", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else if (bodyError != null) {
                Card(onClick = {}, shape = RoundedCornerShape(8.dp)) {
                    Column(Modifier.fillMaxWidth().background(TXTBG).padding(12.dp)) {
                        Text(bodyError!!, color = TXT2, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Button(onClick = {
                            bodyError = null
                            scope.launch {
                                loading = true
                                val b = ApiClient.fetchArticleBody(a.stockCode, a.postId)
                                loading = false
                                if (b.isBlank()) bodyError = "暂无正文" else bodyText = b
                            }
                        }, Modifier.height(28.dp)) { Text("重试", fontSize = 10.sp) }
                    }
                }
            } else if (bodyText != null) {
                Card(onClick = {}, shape = RoundedCornerShape(8.dp)) {
                    Column(Modifier.fillMaxWidth().background(TXTBG).padding(12.dp)) {
                        Text("正文", color = ACC, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(bodyText!!, color = TXT, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
            // Open thread in browser for comments
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                val url = "https://guba.eastmoney.com/news,${a.stockCode},${a.postId}.html"
                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }, Modifier.fillMaxWidth().height(36.dp)) {
                Text("💬 查看评论 (${a.commentCount})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable private fun StatItem(icon: String, v: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 18.sp); Spacer(Modifier.height(2.dp))
        Text("$v", color = TXT, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
