# 界面与性能分析记录

> 本文为此前阶段的验证快照；当前界面和验证结果以 [Expressive 改造记录](expressive-modernization.md) 为准。


> 本文记录此前阶段的审查快照。当前课程为 20 阶段、90 节点与 82 节课程；交互及验证结论以 [滚动与返回验证](scroll-performance.md) 为准。

分析日期：2026-12-17。范围包括应用 Kotlin 源码、Compose 列表与状态、XML 实验、Manifest、Room DAO/生成代码及构建配置。目标行为以 Android 15 为主。

本页记录 `d6642d0` 阶段的分析与产物大小。后续图标和动效修改的设计及验证边界见[原生界面与动效约定](motion-design.md)。

## 本轮修正

| 原问题 | 最终行为与依据 |
| --- | --- |
| 首页只有平铺目录，无法了解阶段与缺口 | 14 阶段树形导航，分别标出 50 节课程和 18 个待补节点；阶段有目标与先修建议，节点状态不冒充交互实验 |
| 页面依赖独立自定义颜色、固定单列结构 | Material 3 语义色、Android 12+ 动态取色、原生组件与字体；导航随窗口变化，实验室按可用宽度增加列数，正文限制阅读宽度 |
| 详情将实验与大量说明混在同一长页面 | 分为概览、实验/导读、练习；页签和滚动状态可恢复，大字体使用可滚动标签，正文显示完整标题 |
| 主页面与 XML 页缺少统一系统栏处理 | Activity 显式启用边到边；Compose 使用 Scaffold safeDrawing 并消费 Insets，XML 使用 systemBars/displayCutout/IME Insets；输入页声明 adjustResize |
| 手动深浅主题可能与系统栏和 XML 页不一致 | 主界面、Insets 实验与 XML 页依据已保存主题设置系统栏图标；XML 与 Compose 均支持动态色 |
| 搜索与筛选只在 ViewModel 内存中保存 | 使用 SavedStateHandle，并由拥有 SavedStateRegistry 的标准 CreationExtras 创建；过期课程 ID 不再增加进度 |
| 每次状态更新都重建课程检索文本 | 为静态目录建立一次检索文本索引，筛选复用索引 |
| Room 笔记在一个 Column 中全部组合 | 编辑区域与笔记分开，笔记成为外层 LazyColumn 的独立条目，使用稳定 ID 与 contentType |
| 列表缺少条目类型，时间格式器逐行创建 | 新学习树、课程、详情和设置的 Lazy 条目使用 key/contentType；生命周期日志在页面中缓存格式器，并从可观察配置读取 locale |
| XML 列表旋转丢失用户添加内容，移除后仍可能收到旧位置点击 | 保存并恢复列表数据；删除前检查 bindingAdapterPosition 是否仍有效 |
| Insets 演示允许把返回按钮一起移进系统栏 | 返回与安全区域开关始终放在受保护的 TopAppBar 中，仅正文参与越界实验；正文可滚动 |

## ANR 静态审计

ANR risk: none found in the reviewed application source.

结论表示本次未建立“在主线程执行且发生阻塞”的确认缺陷，不等于真实运行中永远不会 ANR。没有设备 trace、ANR 堆栈或卡顿采样，不能给出运行时性能达标结论。

排除的候选及调用链：

- `MainActivity` 生命周期 → `AppContainer.recordLifecycleEvent` → applicationScope（Main.immediate）→ Repository → suspend DAO。调用发起在主线程，但 Room 生成代码使用 `performSuspending` 执行数据库写入；未启用主线程查询，不构成主线程同步 SQL 阻塞。
- ViewModel 的主题、学习标记和笔记操作也经 suspend DAO；观察查询由 Room Flow 提供。Migration 中的 `execSQL` 属于 Room 打开数据库时的迁移，不是 Activity 主线程直接执行 SQL。
- `Application.onCreate` 创建数据库对象与仓库，源码没有主动调用可写数据库或同步查询；未发现由此建立的长时间阻塞证据。
- 协程演示使用 `delay`，它挂起协程，不是 `Thread.sleep`。课程正文中的阻塞 API 名称和示例字符串不作为宿主执行路径。
- XML Adapter/View 的修改来自 Activity 输入回调；主题的生命周期协程运行在主线程。未发现从 IO/Default 线程修改已挂载 View 的调用链。
- 通知和权限路径涉及系统服务调用，但没有本次慢调用证据，不能仅因涉及 Binder 就判定高等级 ANR。

## Compose 检查范围与边界

检查了状态和稳定性、布局测量、Lazy 布局、动画、Effect/线程、绘制和自定义 Modifier 七类。实际修改集中在状态恢复、索引分配、格式器、列表组合与 Insets。没有引入集合稳定性注解、复杂自定义布局、逐帧状态写回或额外动画库。

树节点是单个 LazyColumn 内的扁平条目，不嵌套同方向滚动列表；连接线使用 `drawBehind`。树的展开集合、当前页签和滚动位置参与保存；搜索由 SavedStateHandle 管理。主题、学习标记和笔记仍以 SQLite 为持久数据源。

没有 Perfetto/Macrobenchmark、启动耗时、帧时间或 heap dump 的实测结果；本轮不声称已提高具体帧率或降低具体启动耗时。Baseline Profile 仍需要在能正常连接的设备上按实际用户旅程采集。

## 构建与包体检查

Debug/Release 均开启代码与资源优化，Release 使用优化默认规则；未发现 `android.enableR8.fullMode=false` 或自定义的整包保留规则。Debug 的 `-dontobfuscate` 用于保留调试名称，不能据此说 Release 关闭了混淆。没有为了演示导读引入 CameraX、Paging、网络或定位运行库。

APK 比较应使用同样条件的干净构建和同一变体。Debug 含工具与调试信息，不能用其体积或速度代替 Release 指标。Release 尚未配置正式签名。

## 验证与待验证项

本轮检查结果：

| 检查 | 结果 |
| --- | --- |
| JVM 单元测试 | 6 项通过 |
| 截图像素检查 | 16 项通过；本次首次建立参考图基线 |
| Compose 仪器测试 | 源码编译通过；设备执行未完成 |
| Debug / Release APK | 均构建成功，分别为 7,060,925 / 3,175,542 字节（约 7.06 / 3.18 MB） |
| Debug / Release Lint | 均为 0 错误、2 警告：保留 API 35 目标的 OldTargetApi，以及现有用户图标的 IconLauncherShape |

- JVM 测试覆盖目录元数据、路线 ID/先修关系、所有课程恰好出现一次、下一课选择、筛选恢复与过期进度处理。
- Compose 仪器测试覆盖搜索/打开课程、下一步推荐，以及展开分支和待补对话框的保存恢复；编译这些测试与在设备执行是两个独立结果。
- 新增 16 张初始截图参考，覆盖路线、课程概览、实验室和我的，以及手机、折叠屏、平板、桌面、大字体和深色组合。采用固定非动态色，便于像素回归；这不能验证所有壁纸配色。
- 本机模拟器显示 `device`，但本轮 `adb shell getprop ro.build.version.sdk` 在 5 秒探测内仍未返回，因此没有执行设备 UI 验证。尚需核对 API 35+ 真机/正常模拟器上的手势与三键导航、输入法、大字体滚动、TalkBack、旋转和进程重建。
- 复杂 Room 迁移测试、真实媒体/后台任务实验、长期数据库规模与运行时性能采样仍是后续范围。

截图入口位于 `app/src/screenshotTestDefaultDebug/reference/`。这是首次创建的参考图；后续应先审阅视觉差异再接受基线更新。

本轮可运行检查：

```powershell
.\gradlew.bat :app:testUiTestUnitTest :app:compileUiTestAndroidTestKotlin
.\gradlew.bat :app:testDebugScreenshotTestDefaultTestSuite
.\gradlew.bat :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease
.\gradlew.bat :app:analyzeReleaseR8Config
```

参考：[Google 自适应导航](https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation)、[截图测试与 AGP test suites](https://developer.android.com/studio/preview/compose-screenshot-testing-with-testsuites)、[Android 15 行为变化](https://developer.android.com/about/versions/15/behavior-changes-15)。
