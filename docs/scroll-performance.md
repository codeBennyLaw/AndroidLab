# 滚动、原生过渡与返回验证

> 本文为此前阶段的验证快照；当前界面和验证结果以 [Expressive 改造记录](expressive-modernization.md) 为准。


范围：真机滚动学习树或课程列表时的卡顿反馈。当前主机未连接反馈设备，以下分别记录代码修正、模拟器功能检查与测量边界。

## 已修正的路径

| 路径 | 最终实现 |
| --- | --- |
| 顶栏随滚动收起 | 移除 enterAlways 与 nestedScroll，顶栏固定 |
| 搜索和筛选跟随课程滚动 | 操作区放在 LazyGrid 外；路线工具栏同样固定 |
| 多种列表动画叠加 | 移除全卡缩放、路线/课程 animateItem、整页交叉淡变及实验容器尺寸动画 |
| 待机与触摸联动 | 移除全屏指针监听、闲置计时与呼吸任务，待机保持静止 |
| 学习进度/主题触发目录筛选 | 筛选只依赖查询条件，在 Default 调度器计算；进度与主题复用结果实例 |
| 普通导航淡变过慢 | 用 MaterialTheme MotionScheme 替代导航库默认 700ms 普通过渡 |
| 系统返回与页面圆角 | Navigation 3 驱动可寻址过渡，详情圆角随同一过渡变化；取消不提前弹栈 |
| 圆角接近零时崩溃 | 设备测试复现空间弹簧负值过冲，几何圆角限制为非负值，并覆盖快速反向切换 |

列表保留稳定 key 和 contentType。滚动值未传入整页组合；箭头旋转与导航圆角在 graphicsLayer 中读取动画值。系统动画倍率由 Compose 处理，不再自行监听全局动画设置。

## 构建和设备分工

| 变体 | 用途 | 配置 |
| --- | --- | --- |
| debug | 日用调试包 | R8、独立 ID、保留类名和行号 |
| release | 正式构建 | R8，正式签名尚未配置 |
| profile | 真机性能复测 | R8、不可调试、debug 签名、shell profileable，ID 为 `com.example.androidlab.profile` |
| uiTest | UI 仪器测试 | 独立 ID、不裁剪，避免测试运行器依赖被宿主 R8 移除 |

实际测试曾在优化后的 Debug + 独立测试 APK 上遇到缺失 Kotlin 运行库入口。未向日用包添加大范围保留规则，改为独立 uiTest 变体。性能数据应来自 profile / release，不能把 uiTest 或 debug 帧率当作正式表现。

```powershell
.\gradlew.bat :app:testUiTestUnitTest :app:compileUiTestAndroidTestKotlin
# 有多个设备时先用 ANDROID_SERIAL 选择目标，再执行：
.\gradlew.bat :app:connectedUiTestAndroidTest
.\gradlew.bat :app:assembleDebug :app:assembleRelease :app:assembleProfile
.\gradlew.bat :app:lintDebug :app:lintRelease :app:lintProfile :app:lintUiTest
.\gradlew.bat :app:testDebugScreenshotTestDefaultTestSuite
```

## 可复现的真机验收

使用反馈设备，记录系统版本、机型、导航方式、刷新率和动画倍率。安装 profile 包，等待设备温度与后台负载稳定。分别进入学习树（收起和展开两种状态）及实验室，预热后各做相同距离与时长的上下滚动，采集至少五轮帧数据与必要的系统 trace。比较帧时长分布、截止时间错过比例与具体主线程/渲染耗时，不只看平均 FPS。

在设备支持并启用可预测式返回的手势导航下，从两个边缘分别缓慢返回、取消、完成。取消应仍在原课程且不改学习状态；完成只退出一层，搜索与列表位置应恢复；根页面返回交给系统。另测旋转、后台恢复、2 倍字体、横屏、系统关闭动画、手势和三键导航的差别。应用不修改设备系统设置。

模拟器软件 GPU 的初步帧采样确有慢帧，且采样时宿主仍有构建负载；这不构成真机掉帧归因或改造前后对照。没有据此宣称达到 60/120fps，也没有宣称已完成真机问题验收。

## 2026-12-17 执行结果

- 干净构建 Debug / Release / Profile 成功；8 项 JVM 测试通过；UI 仪器测试源码编译通过。
- 独立 API 36 模拟器执行 11 项 UI 测试，全部通过。包含搜索与课程动作、路线恢复、固定控件边界、快速切换、撤销、禁用动效、圆角过冲、返回取消/完成及导航栈保存恢复。
- 最终 Debug 和 Profile APK 均完成安装与启动。Profile 另外打开详情、切后台、确认进程终止后恢复原课程，再返回学习树；验证对象是不可调试且 R8 优化后的实际 APK。
- Debug / Release / uiTest Lint 为 0 错误、2 警告，Profile 为 0 错误、3 警告。OldTargetApi 对应指定的 target 35；其余为低 API 忽略 enableOnBackInvokedCallback / profileable shell 属性的提示。
- 22 张静态预览全部渲染；像素回归检查未通过：16 项与旧参考图不同、6 项缺少参考图。遵循 adaptive 技能的 “DO NOT update the reference images”，未覆盖任何参考图。请审阅差异后再接受基线更新。

当前布局：[浅色手机](ui-preview/phone-light.png)、[深色手机](ui-preview/phone-dark.png)、[横屏](ui-preview/landscape.png)、[深色实验室](ui-preview/library-dark.png)。像素差异报告位于 `app/build/reports/tests/testDebugScreenshotTestDefaultTestSuite/index.html`。

上述 UI 测试通过系统返回分发器驱动手势协议，不等同于反馈真机上的实际边缘手势与帧率验收。当前未连接真机，未测 TalkBack、厂商系统和高刷新率设备；未生成应用专属 Baseline Profile。

## 最终 APK

| 产物 | 字节数 | 大小 |
| --- | ---: | ---: |

| `AndroidLab-debug-v-1-0-0.apk` | 7,995,921 | 7.63 MiB |
| `AndroidLab-release-v-1-0-0.apk` | 4,007,098 | 3.82 MiB |
| `AndroidLab-profile-v-1-0-0.apk` | 4,019,426 | 3.83 MiB |

Release 未配置正式签名。对照上一轮干净构建，Debug 增加 32,592 字节，Release 增加 32,600 字节；课程从 50 节增至 82 节。uiTest 是测试用途的非裁剪 APK，不作为日用包体积。

SHA-256：

```text
c144bd1cee96632d371b3b5e7560fc4cd4bcb688b815441ca170a3049c4e1999  AndroidLab-debug-v-1-0-0.apk
6a827e2be0347237fdc45c091f6c20580566e443f74508ef848d73e3cee6747d  AndroidLab-release-v-1-0-0.apk
15dc76d54b6a240c0136ccdfad5b8a0999a1158d57891d6a9725ad11034437dd  AndroidLab-profile-v-1-0-0.apk
```
