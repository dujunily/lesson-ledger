package cn.yiweiqiu.lessonledger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cn.yiweiqiu.lessonledger.domain.LessonStatus
import cn.yiweiqiu.lessonledger.ui.forms.FormSheet
import cn.yiweiqiu.lessonledger.ui.forms.Gap

/**
 * 各状态对应的常用原因。
 *
 * 文案固定成这几个，是为了让「未上课汇总」能按原因聚合出有意义的排名 ——
 * 如果每次让人手打，同一个意思会散成「孩子生病」「宝宝不舒服」「发烧」三条，
 * 统计出来全是 1 次，图表也就没用了。自由输入仍然保留，兜住列表之外的情况。
 */
fun skipReasonOptions(status: LessonStatus): List<String> = when (status) {
    LessonStatus.LEAVE -> listOf("孩子生病", "家里有事", "出门旅行", "天气原因", "临时有事")
    LessonStatus.ABSENT -> listOf("忘了上课", "临时有事", "堵车迟到", "孩子不想去", "孩子生病")
    LessonStatus.RESCHEDULED -> listOf("时间冲突", "老师调整", "场地原因", "天气原因", "孩子状态不好")
    LessonStatus.CANCELLED -> listOf("机构停课", "假期停课", "不再继续", "换机构了")
    else -> emptyList()
}

/**
 * 「这节课为什么没上」——请假 / 缺勤 / 调课 / 取消时弹出来。
 *
 * 常用原因点一下就填进输入框（再点一次取消），也可以直接手打；
 * 允许留空保存：临时标记状态是高频动作，硬拦着不让过会让人干脆不改状态。
 * 留空的会在汇总里归到「未填原因」，之后点那条记录还能补上。
 */
@Composable
fun SkipReasonSheet(
    status: LessonStatus,
    /** 卡头显示的「11-06 · hiphop」这类上下文，让人确认改的是哪一节 */
    subtitle: String,
    initialReason: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember(initialReason) { mutableStateOf(initialReason) }
    val options = skipReasonOptions(status)
    val color = lessonStatusColor(status)

    FormSheet(
        title = "${status.label}原因",
        onDismiss = onDismiss,
        onConfirm = { onConfirm(text.trim()) },
        confirmLabel = "保存",
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
            )
        }
        Gap(14)

        if (options.isNotEmpty()) {
            FieldLabel("常用原因")
            ChipSelector(
                options = options.map { it to it },
                // 输入框里正好是某个常用原因时，那颗 chip 就是选中态
                selected = if (text in options) setOf(text) else emptySet(),
                onToggle = { key -> text = if (text == key) "" else key },
            )
            Gap(14)
        }

        AppTextField(
            value = text,
            onValueChange = { text = it },
            label = "原因",
            supportingText = "可以自己写，例如「发烧 39 度，医生让休息三天」",
            singleLine = false,
        )
        Gap(6)
        Text(
            text = if (text.isBlank()) {
                "不填也能保存，之后在「未上课汇总」里可以补"
            } else {
                "这条原因会进「未上课汇总」，按月看哪种情况最常发生"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
        )
    }
}
