# 课时簿 · LessonLedger

<p align="center">
  <a href="https://github.com/dujunily/lesson-ledger/releases/latest"><img src="https://img.shields.io/github/v/release/dujunily/lesson-ledger?color=FF8A4C&label=%E4%B8%8B%E8%BD%BD" alt="Release"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin + Compose">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT"></a>
</p>

<p align="center">
  <img src="docs/hero.png" alt="课时簿">
</p>

> 记录孩子上了哪些课外班、每次交多少钱、还剩多少节课、这笔钱到底值不值。

一个**纯本地优先**的安卓记账 App：数据默认只存在手机里；要换手机或两台设备共用一份账本时，再同步进你自己的坚果云（标准 WebDAV），不经过任何第三方服务器，也没有账号体系。

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-today.webp" width="215"><br><sub><b>今天</b>　今天几节课、本周进度、接下来七天</sub></td>
    <td align="center"><img src="docs/screenshots/02-courses.webp" width="215"><br><sub><b>课程</b>　剩余课时、待消耗金额、下次上课</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/05-stats.webp" width="215"><br><sub><b>统计</b>　支出、近 6 月柱状图、科目占比</sub></td>
    <td align="center"><img src="docs/screenshots/07-settings.webp" width="215"><br><sub><b>设置</b>　外观、上课提醒、同步、备份</sub></td>
  </tr>
</table>

> 截图为按页面布局生成的**演示图**（示例孩子「小满」、示例课程「钢琴一对一」「游泳私教」「围棋启蒙」），不含任何真实账本内容。

## 功能

- **一门课一个账本**：缴费记批次，上课按 FIFO 扣减，每节课都能追到具体是哪一笔钱付的
- **课时和钱都算得清**：金额按分、课时按半节存，不用浮点；支持赠送课时、退费、有效单价、待消耗金额
- **打卡**：月历记录已上 / 已上 0.5 节 / 请假 / 缺勤 / 调课；请假、缺勤、调课前必须写原因
- **上课提醒**：课程当天提前提醒，可设提前时间；重启后自动重排
- **统计**：本月 / 近 6 月 / 全年支出与净支出、柱状图、科目占比、机构 Top 5、未上课汇总、导出 CSV
- **外观**：跟随系统 + 8 套主题色，深浅色与沉浸式玻璃效果
- **同步**：可选坚果云 WebDAV；支持家庭共享、冲突处理、备份加密
- **数据**：导出 / 导入 JSON，一键清空

## 下载安装

到 [Releases](https://github.com/dujunily/lesson-ledger/releases/latest) 下载最新的 APK，支持 Android 8.0 及以上。首次安装时系统可能提示「未知来源」，选择继续安装即可。

## 构建

- JDK 17、Android SDK 35

```bash
./gradlew :app:assembleDebug
```

Debug 包输出在 `app/build/outputs/apk/debug/`。详细使用说明、同步配置与发布签名见 [docs/manual.md](docs/manual.md)。

## 许可

MIT License，见 [LICENSE](LICENSE)。
