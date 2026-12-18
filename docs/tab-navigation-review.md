# 标签点按与切页验证

2026-12-18。本轮处理重复点按当前标签没有图标反馈、动画被连续点击打断时跳变，以及切页重复创建列表的问题。

## 已落地

- 图标反馈独立于选中状态。每次点击均触发 70ms 收缩和 Material 空间弹簧回弹，连续点击从当前尺寸衔接，不先跳回原尺寸。动画值只在 `graphicsLayer` 读取，遵循系统动画倍率及测试中的禁用动效设置。
- 首页按首次访问组合标签页，保留最多三页的组合与列表状态。仅测量和放置当前页，不通过三层透明页面叠加隐藏内容，也不再在切页时创建整页透明度动画。代价是保留已经访问过的页面组合，页面离开首页组合时释放。
- 隐藏页不提供触摸目标和无障碍内容，搜索焦点在离页时退出，弹窗随标签失活关闭。标签状态在弹窗和焦点处理的小范围中订阅，页面主体不直接订阅激活状态。
- 紧凑窗口使用标准 Material 3 `NavigationBar`，通过提供 RowScope 导航项的 Scaffold API 接入。泛型 `NavigationSuiteItem` 在 NavigationBar 类型下仍会创建 `ShortNavigationBarItem`，因此没有仅切换类型枚举。其他窗口继续采用原有的自适应导航类型。
- 修正导航、预测返回和列表身份课程的源码锚点。离线源码增加图标反馈及页面保留实现，实际 Debug APK 中 27 份 Kotlin 源码与工作树逐字节一致。

状态读取与绘制阶段的关系参考 [Compose phases](https://developer.android.com/develop/ui/compose/phases)，页面测量和放置规则参考 [Custom layouts](https://developer.android.com/develop/ui/compose/layouts/custom)。

## 自动验证

23 项 JVM 测试通过。26 项模拟器界面测试通过，包含重复点按、动画中断、禁用动效、页面保留、隐藏页测量与点击隔离、激活状态重组范围、切页滚动恢复、保存状态重建、搜索焦点、固定控件、快捷键及预测返回协议。标准导航栏调整后重新验证相应界面路径。

Debug 构建成功。Debug Lint 为 0 错误、6 警告，分别是 OldTargetApi、UnusedAttribute、两处 NewerVersionAvailable、ObsoleteSdkInt 和 UseKtx。本轮没有修改截图基线。

## 原 Debug 真机复测

设备为 HONOR DNP-AN00，系统报告 Android 17 / API 37，动画倍率 1.0。使用原来的 `com.example.androidlab.debug` 覆盖安装，版本保持 1.0.0，没有清除应用数据。设备包列表最终仅有这一份 AndroidLab。此前临时安装的性能分析包已卸载，后续真机调试只使用原 Debug 包。

预热后，按“实验室→我的→学习路线”循环，每轮 12 次点按、共五轮，点按间隔约 400ms 加 ADB 命令开销。另外在学习路线页执行五轮重复点按，每轮 12 次。数据取 `dumpsys gfxinfo` 重置后覆盖整轮的计数及直方图，手机的逐帧历史存在截断，因此没有把历史尾部当作完整样本。P95/P99 是该轮全部已呈现帧的分位数，不是点击响应时间。

| 页面保留后、标准导航栏调整前 | 各轮超时帧 / 总帧 | 各轮 P95（ms） | 各轮 P99（ms） |
| --- | --- | --- | --- |
| 切换标签 | 13/781、12/775、13/773、10/760、7/771 | 15、15、14、14、12 | 46、44、38、38、38 |
| 重复点按当前标签 | 0/775、1/778、0/785、1/785、1/773 | 8、8、8、8、8 | 15、15、12、12、9 |

这一阶段切页合计 55/3860 超时帧，重复点按合计 3/3896。此前独立性能包的数字不作为日用 Debug 的验收结果，也不与这里的数据直接计算改进幅度。

标准导航栏接入后，以同样的原 Debug 包名覆盖安装并重复上述操作。

| 最终原 Debug 操作 | 各轮超时帧 / 总帧 | 各轮 P95（ms） | 各轮 P99（ms） |
| --- | --- | --- | --- |
| 切换标签 | 17/801、9/780、8/753、9/758、6/762 | 19、13、12、9、9 | 44、36、36、36、31 |
| 重复点按当前标签 | 0/777、0/771、0/773、1/777、0/770 | 8、8、8、8、8 | 10、9、8、13、8 |

最终切页合计 49/3854 超时帧，重复点按合计 1/3868。后三轮切页的 P95 为 9–12ms，首轮仍为 19ms，不能只引用预热后的数字。两组存在运行时预热与后台负载差异，不能将差值视作稳定收益。**图标重播和状态恢复已通过功能验证，原 Debug 切页长帧仍存在，不能标记为性能问题完全解决。**

标准导航栏调整前，另对原 Debug 采集 15 秒内存缓冲 Perfetto 跟踪。配置从电脑经 stdin 输入，结果经 stdout 保存到电脑，没有在手机创建配置文件、截图或 trace 文件。Windows ADB shell 的换行传输转换在电脑端还原，原始传输文件保留。这份阶段跟踪的 data_loss 与 LMK 均为 0。

通过 `android_frames.actual_frame_timeline_id` 关联 `actual_frame_timeline_slice.id`，得到 16 个包含 `App Deadline Missed` 的帧。最长主线程 `Choreographer#doFrame` 为 38.55ms，起始时间戳为 780251862810192ns，主线程 utid 为 235。重组最大 22.69ms，测量布局最大 10.16ms，绘制最大 6.44ms。各项最大值来自不同片段，不能相加作为同一帧的分解。没有逐 Composable 调用跟踪，现有证据只支持定位到 Compose 阶段，不能据此断言某个卡片或某个参数就是剩余瓶颈。Buffer Stuffing 和 SurfaceFlinger 的分类单独保留，没有全部归为应用掉帧。

帧分类查询在 Perfetto Trace Processor v59.1 执行，保留多标签分类再汇总包含应用超时的记录。

```sql
INCLUDE PERFETTO MODULE android.frames.timeline;
SELECT f.jank_type, COUNT(*) AS frames
FROM android_frames AS a
JOIN actual_frame_timeline_slice AS f ON a.actual_frame_timeline_id = f.id
WHERE a.process_name = 'com.example.androidlab.debug'
GROUP BY f.jank_type;
```

原始计数、跟踪与查询输出仅保存在电脑忽略目录 `tmp/`。本轮界面测试在模拟器运行，没有向真机安装测试运行器。

随后对原 Debug 的另一次函数采样发现导航等宽测量 `EqualWeightContentMeasurePolicy.measure` 出现在 114 个主线程调用栈样本中，据此尝试标准导航栏。调用栈样本包含父子关系，不能换算成独立耗时；这份函数采样另有 22 条 `perf_cpu_lost_records`，不作为无损跟踪使用。

## 交付产物

`app/build/outputs/apk/debug/AndroidLab-debug-v-1-0-0.apk`，9,738,541 字节，SHA-256 为 `dfb03b93b2a7f1fe7cd39d997c7f3575423f28ec1747c74f4e3ed7c83faa919e`。该产物覆盖更新原 Debug，手机包管理器显示 versionName 为 1.0.0，首次安装时间仍为 2026-12-17。

最终只重新执行 `:app:packageDebug --rerun`，消除增量 ZIP 归档留下的空洞。重新打包前后 ZIP 条目内容逐字节一致，未将归档空洞的缩小算作应用代码或课程内容的体积优化。
