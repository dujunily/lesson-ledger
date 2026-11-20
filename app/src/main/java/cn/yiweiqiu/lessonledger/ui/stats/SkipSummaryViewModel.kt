package cn.yiweiqiu.lessonledger.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.yiweiqiu.lessonledger.core.Dates
import cn.yiweiqiu.lessonledger.data.repo.LedgerRepository
import cn.yiweiqiu.lessonledger.domain.Child
import cn.yiweiqiu.lessonledger.domain.Course
import cn.yiweiqiu.lessonledger.domain.LedgerData
import cn.yiweiqiu.lessonledger.domain.Lesson
import cn.yiweiqiu.lessonledger.domain.LessonStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/** 没上成的一节课，连同它属于哪门课、哪个孩子 */
data class SkipEntry(
    val lesson: Lesson,
    val course: Course,
    val child: Child?,
)

/** 一种原因出现了几次 */
data class ReasonStat(
    val reason: String,
    val count: Int,
    /** true = 用户当时没写原因，归到「未填原因」 */
    val unfilled: Boolean = false,
)

/** 按自然月分组的明细 */
data class SkipMonthGroup(
    val year: Int,
    val month: Int,
    val entries: List<SkipEntry>,
)

data class SkipSummary(
    val from: LocalDate,
    val to: LocalDate,
    val total: Int = 0,
    /** 请假 / 缺勤 / 调课 / 取消 各几次 */
    val byStatus: Map<LessonStatus, Int> = emptyMap(),
    /** 原因按次数降序 */
    val byReason: List<ReasonStat> = emptyList(),
    /** 明细按月分组，最近的月份在前 */
    val months: List<SkipMonthGroup> = emptyList(),
    val unfilled: Int = 0,
) {
    val isEmpty: Boolean get() = total == 0

    /** 同一门课最多因为什么没上，明细里可以用一句话点出来 */
    fun countOf(status: LessonStatus): Int = byStatus[status] ?: 0

    companion object {
        fun empty() = SkipSummary(from = Dates.today(), to = Dates.today())
    }
}

/**
 * 「未上课汇总」：从今天往前 365 天，把请假 / 缺勤 / 调课 / 取消全部捞出来，
 * 按原因聚合、按月份铺开。
 *
 * 窗口固定在一年：这一年的账本来就不长，再往前翻意义也不大，
 * 而「哪种情况最常发生」需要一个足够长的样本才有说服力——三个月只能看出运气。
 */
@HiltViewModel
class SkipSummaryViewModel @Inject constructor(
    private val repo: LedgerRepository,
) : ViewModel() {

    val uiState = repo.data
        .map { compute(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SkipSummary.empty())

    /** 在汇总页就地补原因，不用为了改一行字跳回课程详情 */
    fun setReason(lessonId: String, reason: String) {
        viewModelScope.launch { repo.setLessonReason(lessonId, reason) }
    }

    private fun compute(data: LedgerData): SkipSummary {
        val today = Dates.today()
        val from = today.minusDays(WINDOW_DAYS.toLong())
        val courses = data.courses.associateBy { it.id }

        val entries = data.lessons.asSequence()
            .filter { !it.deleted && it.status in SKIP_STATUSES }
            .mapNotNull { lesson ->
                val course = courses[lesson.courseId] ?: return@mapNotNull null
                SkipEntry(lesson, course, data.childById(course.childId))
            }
            // 只卡下界，不卡上界：提前给下周的课请个假再正常不过，
            // 那节课确实不会上了，凭什么不算进汇总？把上界设在"今天"
            // 会让刚记的请假当场从这一页消失，看着像没记上。
            .filter { Dates.toDate(it.lesson.scheduledAt) >= from }
            .sortedByDescending { it.lesson.scheduledAt }
            .toList()

        if (entries.isEmpty()) {
            return SkipSummary(from = from, to = today)
        }

        val byStatus = SKIP_STATUSES.mapNotNull { status ->
            entries.count { it.lesson.status == status }.takeIf { it > 0 }?.let { status to it }
        }.toMap()

        // 原因按文本原样聚合：常用原因是固定文案，同一个意思不会散成好几条；
        // 空的原因单独归一类，它是"该补没补"的待办，不该被悄悄藏掉。
        val groups = entries.groupBy { it.lesson.reason.trim() }
        val byReason = groups.map { (reason, list) ->
            ReasonStat(
                reason = reason.ifBlank { NO_REASON },
                count = list.size,
                unfilled = reason.isBlank(),
            )
        }.sortedWith(compareByDescending<ReasonStat> { it.count }.thenBy { it.unfilled })

        val months = entries
            .groupBy { YearMonth.from(Dates.toDate(it.lesson.scheduledAt)) }
            .map { (ym, list) -> SkipMonthGroup(ym.year, ym.monthValue, list) }

        return SkipSummary(
            from = from,
            to = today,
            total = entries.size,
            byStatus = byStatus,
            byReason = byReason,
            months = months,
            unfilled = groups[""].orEmpty().size,
        )
    }

    companion object {
        const val WINDOW_DAYS = 365
        const val NO_REASON = "未填原因"

        /** 「没上成」的四种状态，顺序即展示顺序 */
        val SKIP_STATUSES = listOf(
            LessonStatus.LEAVE,
            LessonStatus.ABSENT,
            LessonStatus.RESCHEDULED,
            LessonStatus.CANCELLED,
        )
    }
}
