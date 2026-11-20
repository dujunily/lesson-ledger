package cn.yiweiqiu.lessonledger.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cn.yiweiqiu.lessonledger.core.Dates
import cn.yiweiqiu.lessonledger.ui.components.AppCard
import cn.yiweiqiu.lessonledger.ui.components.EmptyState
import cn.yiweiqiu.lessonledger.ui.components.GlassBackButton
import cn.yiweiqiu.lessonledger.ui.components.GlassTopBar
import cn.yiweiqiu.lessonledger.ui.components.SkipReasonSheet
import cn.yiweiqiu.lessonledger.ui.components.StatusPill
import cn.yiweiqiu.lessonledger.ui.components.bottomBarInset
import cn.yiweiqiu.lessonledger.ui.components.lessonStatusColor
import cn.yiweiqiu.lessonledger.ui.components.topBarInset
import java.time.LocalDate

/**
 * 未上课汇总：近 365 天「没上成」的课，按原因聚合、按月铺开。
 *
 * 为什么会走到这一页：课时簿原来只记得住"请假 1 节"这种数字，
 * 一年下来能看到的只有"少上了 20 节"，至于为什么少、是生病多还是天气多，
 * 全散在聊天记录和记忆里。这一页把原因变成能看的东西——
 * 连续三个月都是"孩子生病"，和都是"天气原因"，家长的反应完全不同。
 */
@Composable
fun SkipSummaryScreen(
    onBack: () -> Unit,
    vm: SkipSummaryViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    // 就地补原因：这一页本来就是"原因"的看板，点一条就能填，
    // 不该逼人退回去翻课程详情找到那一天
    var editing by remember { mutableStateOf<SkipEntry?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topBarInset() + 6.dp,
                bottom = bottomBarInset(24.dp),
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.isEmpty) {
                item(key = "empty") {
                    EmptyState(
                        icon = Icons.Rounded.EventBusy,
                        title = "近一年没有没上的课",
                        description = "请假、缺勤、调课、取消都会记在这里，顺手写一句原因，" +
                            "以后就能看出孩子是因为什么总去不了。",
                    )
                }
            } else {
                item(key = "overview") { OverviewCard(state) }
                item(key = "reasons") { ReasonCard(state) }
                item(key = "detail-header") {
                    Row(
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "明细",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "点一条补 / 改原因",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                state.months.forEach { month ->
                    item(key = "m-${month.year}-${month.month}") {
                        Text(
                            text = "${month.year} 年 ${month.month} 月 · ${month.entries.size} 节",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                        )
                    }
                    item(key = "g-${month.year}-${month.month}") {
                        AppCard(contentPadding = PaddingValues(0.dp)) {
                            month.entries.forEachIndexed { index, entry ->
                                if (index > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                                EntryRow(entry = entry, onClick = { editing = entry })
                            }
                        }
                    }
                }
            }
        }

        GlassTopBar(
            title = "未上课汇总",
            subtitle = "近一年 · 为什么没上",
            modifier = Modifier.align(Alignment.TopCenter),
            scrollBack = { listState.canScrollBackward },
            leading = { GlassBackButton(onBack) },
        )
    }

    editing?.let { entry ->
        SkipReasonSheet(
            status = entry.lesson.status,
            subtitle = "${Dates.formatDate(entry.lesson.scheduledAt)} · ${entry.course.courseName}",
            initialReason = entry.lesson.reason,
            onDismiss = { editing = null },
            onConfirm = { reason ->
                vm.setReason(entry.lesson.id, reason)
                editing = null
            },
        )
    }
}

/** 概览：一共几节没上、四种状态各占多少 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverviewCard(state: SkipSummary) {
    AppCard {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${state.total}",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = " 节没上",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp),
            )
            Spacer(Modifier.weight(1f))
            Text(
                // 只写"11.20 ~ 11.20"会被读成同一天：这个窗口跨了一年，
                // 不带年份就完全看不出统计的是哪一段
                text = "${state.from.year}.${state.from.monthValue} 起",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        // 一条按次数分段的横条：四段颜色和月历、课次胶囊完全同源，
        // 「请假占大头」这种事不用读数字，扫一眼就知道
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
        ) {
            SkipSummaryViewModel.SKIP_STATUSES.forEach { status ->
                val n = state.countOf(status)
                if (n > 0) {
                    Box(
                        modifier = Modifier
                            .weight(n.toFloat())
                            .fillMaxHeight()
                            .padding(end = 2.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(lessonStatusColor(status)),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SkipSummaryViewModel.SKIP_STATUSES.forEach { status ->
                val n = state.countOf(status)
                if (n > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(lessonStatusColor(status)),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${status.label} $n",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** 原因分布：横向条形，长条就是最需要处理的那个原因 */
@Composable
private fun ReasonCard(state: SkipSummary) {
    val scheme = MaterialTheme.colorScheme
    val max = state.byReason.maxOfOrNull { it.count } ?: 0
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "原因分布",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${state.byReason.size} 种",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(10.dp))
        state.byReason.forEach { stat ->
            ReasonBar(
                stat = stat,
                fraction = if (max > 0) stat.count.toFloat() / max else 0f,
                color = if (stat.unfilled) scheme.onSurfaceVariant.copy(alpha = 0.5f) else scheme.primary,
                countText = if (stat.unfilled) "待补" else "${stat.count} 次",
            )
            Spacer(Modifier.height(9.dp))
        }
        if (state.unfilled > 0) {
            Text(
                text = "有 ${state.unfilled} 节没写原因，点下面明细里的课次可以补上",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun ReasonBar(
    stat: ReasonStat,
    fraction: Float,
    color: Color,
    countText: String,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stat.reason,
                style = MaterialTheme.typography.bodySmall,
                color = if (stat.unfilled) scheme.onSurfaceVariant else scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = countText,
                style = MaterialTheme.typography.labelSmall,
                color = if (stat.unfilled) scheme.onSurfaceVariant else color,
                fontWeight = if (stat.unfilled) FontWeight.Normal else FontWeight.Medium,
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(scheme.surfaceVariant.copy(alpha = 0.55f)),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(color),
                )
            }
        }
    }
}

/** 明细里的一节课：什么时候、哪门课、什么状态、为什么 */
@Composable
private fun EntryRow(entry: SkipEntry, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val lesson = entry.lesson
    val date = Dates.toDate(lesson.scheduledAt)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${Dates.formatMonthDay(lesson.scheduledAt)} ${weekday(date)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = buildString {
                    append(entry.course.courseName)
                    entry.child?.let { append(" · ${it.displayName}") }
                },
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            StatusPill(
                text = lesson.status.label,
                color = lessonStatusColor(lesson.status),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (lesson.reason.isBlank()) "没写原因 · 点这里补一句 ›" else "原因：${lesson.reason}",
            style = MaterialTheme.typography.bodySmall,
            color = if (lesson.reason.isBlank()) {
                lessonStatusColor(lesson.status).copy(alpha = 0.85f)
            } else {
                scheme.onSurface
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun weekday(date: LocalDate): String {
    val names = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
    return names[date.dayOfWeek.value - 1]
}
