页面把总资产和收益放在深墨绿卡片上，涨跌沿用国内理财应用常见的红涨绿跌语义，并保留正负号，让判断不只依赖颜色。走势图、资产分布和持仓共用一组模拟账户数据：模拟转入或转出后，总资产、环图占比和现金持仓会同步更新。隐私开关同时遮蔽金额、收益率和图表，避免隐藏总额后仍能从明细反推余额。以下单文件面向启用了 Compose 的 Android 工程，使用 `activity-compose`、Compose Material 3、`material-icons-extended` 和 `ui-tooling-preview`，未在本环境执行 Gradle 编译。

```kotlin
package com.example.wealth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import java.util.Locale

private val Ink = Color(0xFF163C35); private val Muted = Color(0xFF566B65); private val Paper = Color(0xFFF7F9F6); private val Rise = Color(0xFFA53739); private val Fall = Color(0xFF087453)
private val colors = listOf(Color(0xFF197C69), Color(0xFFCC9650), Color(0xFF657BB6)); private val groups = listOf("现金", "固收", "权益"); private val shape = RoundedCornerShape(8.dp)
private data class Holding(val name: String, val risk: String, val group: Int, val cents: Long, val gain: Long, val rate: Double)
private val holdings = listOf(Holding("活钱宝 · 货币", "R1", 0, 2480000, 134, 1.68), Holding("安盈季享 · 纯债", "R2", 1, 6000000, 1856, 3.42), Holding("沪深 300 指数", "R4", 2, 3268000, 9680, 8.64), Holding("均衡优选 · 混合", "R3", 2, 1852000, -2410, -2.31))
private val daily = listOf(14,32,-18,41,23,50,31,-12,28,44,69,51,27,-26,34,52,48,75,46,22,-11,53,66,34,-18,61,42,76,58).map { it * 100L } + holdings.sumOf { it.gain }
private fun money(c: Long) = String.format(Locale.CHINA, "%,.2f", c / 100.0)
private fun signed(c: Long) = (if (c > 0) "+" else "") + money(c)
private fun pct(n: Double) = String.format(Locale.CHINA, "%+.2f%%", n)
private fun tone(n: Double) = if (n > 0) Rise else if (n < 0) Fall else Muted
class MainActivity : ComponentActivity() { override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { Dashboard() } } }
@Composable private fun Label(s: String, size: Int = 14, color: Color = Ink, bold: Boolean = false) { Text(s, color = color, fontSize = size.sp, lineHeight = (size + 5).sp, letterSpacing = 0.sp, fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal) }
@Composable private fun Between(left: @Composable () -> Unit, right: @Composable () -> Unit) { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { left(); right() } }
@Composable private fun Tabs(names: List<String>, index: Int, pick: (Int) -> Unit) { Row(Modifier.clip(shape).background(Color(0xFFE7ECE8)).padding(2.dp)) { names.forEachIndexed { i, s -> Box(Modifier.clip(shape).background(if (i == index) Color.White else Color.Transparent).selectable(i == index, role = Role.Tab) { pick(i) }.padding(horizontal = 10.dp, vertical = 7.dp)) { Label(s, 12, if (i == index) Ink else Muted, i == index) } } } }
@Composable fun Dashboard() {
    var hidden by rememberSaveable { mutableStateOf(false) }; var month by rememberSaveable { mutableIntStateOf(0) }; var sort by rememberSaveable { mutableIntStateOf(0) }; var action by rememberSaveable { mutableIntStateOf(-1) }; var delta by rememberSaveable { mutableLongStateOf(0L) }; var plan by rememberSaveable { mutableStateOf(false) }
    val rows = remember(delta) { holdings.map { if (it.group == 0) it.copy(cents = it.cents + delta) else it } }; val total = rows.sumOf { it.cents }; val gain = rows.sumOf { it.gain }; val actions = listOf("转入","转出","定投计划","收益账单")
    MaterialTheme(colorScheme = lightColorScheme(primary = Ink, surface = Paper, onSurface = Ink)) { Column(Modifier.fillMaxSize().background(Paper).systemBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Between({ Label("我的资产", 26, bold = true) }, { Label("06.01  /  模拟账户", 12, Muted) })
        Column(Modifier.fillMaxWidth().background(Ink, shape).padding(18.dp)) { Between({ Label("总资产（元）", 14, Color.White) }, { IconButton({ hidden = !hidden }) { Icon(if (hidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, if (hidden) "显示资产" else "隐藏资产", tint = Color.White) } }); Label(if (hidden) "******" else money(total), 34, Color.White, true); Spacer(Modifier.height(18.dp)); Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) { listOf("昨日收益（元）" to signed(gain), "累计收益率" to pct(4.86)).forEach { (k,v) -> Column { Label(k,12,Color(0xFFC8DAD3)); Label(if (hidden) "****" else v,17,if (hidden) Color.White else if (v.startsWith("-")) Color(0xFFA2EAC3) else Color(0xFFFFB8AB),true) } } } }
        Row { val icons = listOf(Icons.Outlined.SouthWest, Icons.Outlined.NorthEast, Icons.Outlined.EventRepeat, Icons.Outlined.ReceiptLong); actions.forEachIndexed { i,s -> Column(Modifier.weight(1f).clip(shape).clickable { action = i }.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(icons[i], null, tint = Ink); Spacer(Modifier.height(6.dp)); Label(s,13) } } }
        HorizontalDivider(); Between({ Label("每日收益",19,bold = true) }, { Tabs(listOf("近 7 日","近 1 月"),month) { month = it } }); if (hidden) Label("收益走势已隐藏",14,Muted) else Crossfade(month, label = "收益周期") { Trend(daily.takeLast(if (it == 0) 7 else 30)) }
        HorizontalDivider(); Label("资产分布",19,bold = true); if (hidden) Label("资产占比已隐藏",14,Muted) else Allocation(rows)
        HorizontalDivider(); Between({ Label("我的持仓",19,bold = true) }, { Tabs(listOf("按金额","按收益"),sort) { sort = it } }); Crossfade(sort,label = "持仓排序") { mode -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { rows.sortedByDescending { if (mode == 0) it.cents else it.gain }.forEach { Position(it,hidden) } } }
    }; if (action >= 0) { AlertDialog(onDismissRequest = { action = -1 }, title = { Label(actions[action],20,bold = true) }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { when (action) { 0,1 -> Label(if (action == 1 && rows.first().cents < 100000) "现金余额不足。" else "模拟${actions[action]} 1,000.00 元至${if (action == 0) "现金账户" else "关联银行卡"}。"); 2 -> Label("安盈季享 · 纯债\n每月 1 日投入 500.00 元\n当前状态：${if (plan) "执行中" else "未启用"}"); else -> rows.forEach { Between({ Label(it.name,13) }, { Label(if (hidden) "****" else signed(it.gain),13,if (hidden) Muted else tone(it.gain.toDouble())) }) } } } }, confirmButton = { TextButton(enabled = action != 1 || rows.first().cents >= 100000, onClick = { when (action) { 0 -> delta += 100000L; 1 -> delta -= 100000L; 2 -> plan = !plan }; action = -1 }) { Text(when (action) { 0,1 -> "确认模拟${actions[action]}"; 2 -> if (plan) "暂停定投" else "启用定投"; else -> "完成" }) } }, dismissButton = { if (action != 3) TextButton({ action = -1 }) { Text("取消") } }) } }
}
@Composable private fun Trend(data: List<Long>) {
    val low = minOf(0L,data.minOrNull() ?: 0L); val high = maxOf(1L,data.maxOrNull() ?: 1L); val start = if (data.size == 7) "05.25" else "05.02"
    Label("期间合计  ${signed(data.sum())} 元",14,tone(data.sum().toDouble()),true); Spacer(Modifier.height(6.dp))
    Canvas(Modifier.fillMaxWidth().height(116.dp).semantics { contentDescription = "每日收益，最低${money(low)}元，最高${money(high)}元" }) { val pad = 5.dp.toPx(); fun y(v: Long): Float = size.height - pad - (v-low).toFloat()/(high-low)*(size.height-2*pad)
        val pts = data.mapIndexed { i,v -> Offset(pad+i*(size.width-2*pad)/(data.size-1),y(v)) }; listOf(y(low),y(0),y(high)).distinct().forEach { drawLine(Color(0xFFD8E1DB),Offset(0f,it),Offset(size.width,it),1.dp.toPx()) }; val line = Path().apply { moveTo(pts.first().x,pts.first().y); pts.drop(1).forEach { lineTo(it.x,it.y) } }; val fill = Path().apply { addPath(line); lineTo(pts.last().x,size.height); lineTo(pts.first().x,size.height); close() }; drawPath(fill,Brush.verticalGradient(listOf(colors[0].copy(alpha=.23f),Color.Transparent))); drawPath(line,colors[0],style=Stroke(2.dp.toPx(),cap=StrokeCap.Round,join=StrokeJoin.Round)); drawCircle(colors[0],3.dp.toPx(),pts.last()) }
    Between({ Label(start,12,Muted) }, { Label("05.31",12,Muted) })
}
@Composable private fun Allocation(rows: List<Holding>) { val parts = groups.indices.map { i -> rows.filter { it.group == i }.sumOf { it.cents }.toFloat()/rows.sumOf { it.cents } }; Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) { Box(Modifier.size(108.dp),contentAlignment = Alignment.Center) { Canvas(Modifier.fillMaxSize().padding(9.dp)) { var angle = -90f; parts.forEachIndexed { i,p -> val sweep = p*360f; if (sweep > 0f) drawArc(colors[i],angle,(sweep-minOf(2f,sweep/4)).coerceAtLeast(0f),false,style=Stroke(13.dp.toPx())); angle += sweep } }; Label("配置占比",13,Muted) }; Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp)) { parts.forEachIndexed { i,p -> Between({ Row(verticalAlignment=Alignment.CenterVertically) { Spacer(Modifier.size(8.dp).background(colors[i],shape)); Spacer(Modifier.width(8.dp)); Label(groups[i]) } }, { Label(String.format(Locale.CHINA,"%.1f%%",p*100),14,bold=true) }) } } } }
@Composable private fun Position(p: Holding, hidden: Boolean) { Column(Modifier.fillMaxWidth().background(Color.White,shape).border(1.dp,Color(0xFFE2E8E3),shape).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { Between({ Label(p.name,16,bold=true) }, { Label("${groups[p.group]} · ${p.risk}",12,Muted) }); Row { listOf("持有金额" to money(p.cents),"日收益" to signed(p.gain),"持有收益率" to pct(p.rate)).forEachIndexed { i,(k,v) -> Column(Modifier.weight(if (i == 0) 1.3f else 1f)) { Label(k,12,Muted); Label(if (hidden) "****" else v,14,if (hidden || i == 0) Ink else tone(if (i == 1) p.gain.toDouble() else p.rate),true) } } } } }
@Preview(showBackground = true, showSystemUi = true)
@Composable private fun DashboardPreview() { Dashboard() }
```