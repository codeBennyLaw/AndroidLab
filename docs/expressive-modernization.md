# Material 3 Expressive 改造记录

本页为第一轮历史记录，最新调整与验收见[第二轮精修](expressive-polish.md)。

依据用户提供的 16 项指导落地，版本为 1.0.0。课程仍为 20 个阶段、90 个节点、82 节课程（15 个交互实验、67 节导读）；本次重点是原生界面、连续交互、窗口适配与系统体验。

## 逐项实现

| 指导 | 实现与入口 |
| --- | --- |
| 1. 一级导航 | 首页采用先淡出后淡入的 Fade-through 与 0.96 轻微空间变化；标题短促淡变，选中使用实心图标。三个入口各自保留滚动与顶栏色阶状态；新版 Navigation Suite 在低矮窗口使用图标/标签并排的紧凑导航。 |
| 2. 页面转场 | Expressive 空间弹簧与无回弹 effects 分工；Shared Axis X 前后页面协同位移 12% / 8%，附轻微 scrim，并按 RTL 镜像。预测返回使用 Navigation 3 原生手势状态，缩放与 28dp 圆角只在手势会话生效，取消后回退。 |
| 3. 列表变化 | 扁平 Lazy 学习树和课程网格使用稳定 key / contentType 与 animateItem；阶段首尾组成连续的 20dp / 4dp 圆角分组，箭头单独旋转。 |
| 4. 详情页签 | 居中、最大 840dp 的 PrimaryTabRow 与 HorizontalPager 双向同步；指示条在布局阶段读取滑动比例，各页分别恢复 LazyListState。 |
| 5. 顶栏 | 一级页面 pinned 顶栏固定，仅随滚动抬升颜色。覆盖说明和展开/收起进入 actions，移除静态品牌文字与第二行工具栏。详情使用可收拢 LargeTopAppBar，删除正文重复标题。 |
| 6. 表面层级 | 画布使用 surface，分组和普通卡片使用 container / low，代码和实验使用 high，推荐与学习进度使用 primaryContainer 和相应内容色。 |
| 7. 排版与轮廓 | 中文正文行距约 1.5 倍，常用数字样式使用 tnum；主卡 24dp、普通表面 20dp、组内 4dp，搜索、筛选 Chip 和按钮使用药丸轮廓。 |
| 8. 搜索筛选 | SearchBar 原生输入与可清除反馈，实验/未学/难度/主题快捷 Chip；完整筛选、覆盖说明和规划详情均为可拖动 ModalBottomSheet，完整筛选用 FlowRow。搜索与快捷筛选按可用宽度并排或分行，避免紧凑横屏正文被挤出首屏。 |
| 9. 设置页 | 分段主题选择、SQLite 动态壁纸配色开关、首尾圆角分组；总进度与实验/导读分别显示圆头加粗进度和比例。整行动作具备开关语义。 |
| 10. 路线与完成 | 节点使用 Surface + ListItem、柔和时间轴、进入箭头和规划 Badge；详情固定图标切换学习状态，列表用实心主色完成图标，避免长短按钮文字跳宽。 |
| 11. 反馈 | 标记、撤销、主题、实验开关与清空日志加入遵循系统设置的触觉反馈；计数器方向感知滚入，原生图标加减按钮垂直居中。 |
| 12. 代码阅读 | 语言工具条、精确复制、1.5 秒确认、Snackbar、自动换行与水平滚动提示；关键词/字符串/数字/注释按主题角色着色。纹理渐变缓存，换行模式真正移除无限宽滚动约束。 |
| 13. 大屏 | 使用官方 ListDetailSceneStrategy 和路由 metadata，紧凑窗口单页，宽窗口显示目录和课程双栏。双栏详情隐藏返回箭头，选中课程高亮，连续选择替换右侧课程而不堆积历史。“我的”在原生场景内切换为全宽窗格，进入时清除课程详情；避免设置被挤窄和宽屏切换期间的布局异常。 |
| 14. XML 一致性 | DynamicColors 注册于 Application，并跟随 SQLite 开关。XML 使用 CoordinatorLayout / liftOnScroll AppBarLayout，系统栏与 IME 按区域处理；Snackbar 支持删除撤销，避免重复夜间模式更新。 |
| 15. 系统资产 | core-splashscreen 等待首批 Room 数据和内容完成组合后退出；Android 12+ 同步应用专属夜间模式。现有 PNG 作为 Adaptive Icon 前景，补充单色主题层与通知矢量小图标。 |
| 16. 可访问性与键鼠 | 固定界面文案集中为有含义的资源名，统一“分钟”；纯图标操作提供 Tooltip 和语义标签，复合开关合并操作，关键焦点提供描边。支持 Ctrl+K/F、Ctrl+1/2/3、Ctrl+Tab / Ctrl+Shift+Tab、主界面 /、Esc，并同步系统快捷键帮助。 |

## 与性能约束一起落地

一级顶栏保持固定；大标题收拢只属于详情。列表动画响应数据增删和位置变化，未添加持续待机动画、全屏触摸计时或全卡按压缩放。动画几何限制在合法范围，防止弹簧过冲产生负圆角。手势进度布尔状态采用派生读取，圆角、旋转、scrim 和指示条尽量在绘制/布局阶段取值。

筛选在 Default 调度器中计算，只有启用“未学习”筛选时才把进度纳入过滤条件。初始主题、进度和恢复的筛选先用于构建第一份 UI 状态，避免恢复时先显示错误的全量目录。Room 是设置与学习记录的事实来源；启动器图标继续引用 `mipmap-nodpi/app_logo.png`，原设计素材不进入 Git。

代码着色是面向示例阅读的轻量词法层，不承担编译器语义分析。Kotlin 的后缀递减与 SQL 行注释分别识别，复制保留原始文本。代码自动换行和元信息 FlowRow 的处理优先保证窄窗口及大字体可读。

## 验证与继续复测

2026-12-18 对最终应用代码（`a35a71a`）及回归用例（`2bc05bd`）执行：

| 范围 | 结果 |
| --- | --- |
| 构建 | 干净构建后生成 debug / release / profile / uiTest 与测试 APK；正式交付安装包命名继续采用 `AndroidLab-变体-v-1-0-0.apk`。 |
| JVM | 12 项全部通过，覆盖目录与路线、Flow、启动快照、筛选和代码词法边界。 |
| 设备 | API 36 独立模拟器上 17 项全部通过；设置页用例另在 1600×1000dp、200% 字体下通过。覆盖 Pager、代码复制与换行、快捷键、列表与状态恢复、预测返回回调、SQLite 重开和 XML 撤销。 |
| 优化包运行 | 最终 debug / profile 均安装并冷启动成功。不可调试的 R8 profile 包通过宽屏大字体设置、浅/深色切换不改变系统夜间模式、双栏选课和设置切换、收窄后保留课程，以及后台真实杀进程后恢复同一课程；确认恢复使用新 PID。 |
| Lint | debug / release / uiTest 均 0 错误、3 警告；profile 为 0 错误、4 警告。涉及 targetSdk 35、旧系统忽略新清单属性、minSdk 26 的资源限定，以及 profile 的 shell 分析属性。 |
| 截图 | 25 张成功渲染；像素断言有 16 张与旧基线不同、9 张缺少参考图。未修改或接受任何截图参考基线。 |

构建与本地测试命令：

```powershell
.\gradlew.bat clean
.\gradlew.bat :app:assembleDebug :app:assembleRelease :app:assembleProfile :app:assembleUiTest :app:assembleUiTestAndroidTest :app:testUiTestUnitTest :app:lintDebug :app:lintRelease :app:lintProfile :app:lintUiTest
.\gradlew.bat :app:testDebugScreenshotTestDefaultTestSuite
```

设备测试使用 `adb -s emulator-5556 shell am instrument -w com.example.androidlab.uitest.test/androidx.test.runner.AndroidJUnitRunner` 定向运行，避免占用其他已运行的模拟器。截图任务因上述差异返回非零；构建、JVM、设备和 Lint 结果独立统计。

| 包 | 字节 | 大小 | 签名与用途 |
| --- | ---: | ---: | --- |
| debug | 8,767,162 | 8.36 MiB | debug 签名，可日用安装与调试。 |
| release | 4,397,892 | 4.19 MiB | 尚未正式签名。 |
| profile | 4,410,208 | 4.21 MiB | debug 签名，不可调试，供 shell 性能分析。 |

SHA-256：

```text
debug   334994d191b71906b58a0c07b555f5e415b990ff429cb85d872a1965a95e8978
release 2a959a5a341d45f7283cfc5fcf4af81633bccd9b9f3d373a49bff7b42b6dad41
profile 9c2e86fec8a8aaa056eb357e498e824b78c96a45dd8221f8edec5bdd14c1ed48
```

预览覆盖手机、紧凑横屏、折叠屏、平板、桌面、RTL、深色和 200% 字体，新增真实 Navigation 3 双栏预览。像素基线需在审阅后更新，未自动覆盖旧图。

| 手机浅色 | 手机深色 | 学习进度与设置 |
| --- | --- | --- |
| ![手机浅色](ui-preview/phone-light.png) | ![手机深色](ui-preview/phone-dark.png) | ![我的](ui-preview/profile.png) |

![原生课程双栏](ui-preview/tablet-list-detail.png)

![紧凑横屏](ui-preview/landscape.png)

![深色课程库](ui-preview/library-dark.png)

![R8 优化包在宽屏及 200% 字体下的设置](ui-preview/profile-wide-large-font.png)

真机滚动仍需使用不可调试的 profile 包，在相同刷新率、温度和数据下采集帧数据。模拟器、静态预览和回调测试分别只能证明对应范围，不用于声称所有机型零掉帧。TalkBack 实际播报、硬件振感和 OEM 行为仍需目标真机验收。

主要实现：`home/`、`roadmap/RoadmapScreen.kt`、`navigation/AppNavGraph.kt`、`lesson/LessonDetailScreen.kt`、`lesson/CodeBlock.kt`、`core/ui/`、`demo/xmlviews/` 与 `MainActivity.kt`。

参考：[Material 自适应场景](https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail)、[MotionScheme](https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme)、[启动屏](https://developer.android.com/develop/ui/views/launch/splash-screen)、[应用夜间模式实现](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/services/core/java/com/android/server/UiModeManagerService.java)。
