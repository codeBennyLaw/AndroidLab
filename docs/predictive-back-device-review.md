# 课程详情可预测返回真机复核

> 验证范围更正：下文原有“真机操作证据”均来自 adb 注入手势，不能证明真实手指侧滑已通过。2026-12-19 后续人工复现仍失败，见文末记录；当前不能据早期注入测试宣称该机型已修复。

2026-12-19，针对课程详情侧滑返回反馈复核原有 Debug 应用。

## 本次确认的问题与修改

基线包在连接的荣耀 DNP-AN00（API 37）上能够收到系统边缘手势进度。实际捕获的沉浸式课程预览中，右侧返回会将左侧返回按钮、正文移出屏幕；拖动结束后，NavDisplay 又会切换到普通页面的转场规格。

- 将预览改为居中缩小到 90%，仅向手势方向偏移页面宽度的 2.5%。在两个边缘拖动时，完整详情卡片均保持在屏幕内。
- 预览缩放、位移、圆角和阴影使用同为 350ms 的线性规格，由 Navigation 3 寻址到系统提供的手势进度。普通页面切换继续使用 Material 3 空间动效。
- 记录本次手势起始边缘，预览规格保留到取消或完成的转场结束，随后清理。实际弹栈仍由 NavigationBackHandler 的完成回调触发。
- 同步三节课程引用的 AppNavGraph 源码片段与行号，避免站内源码导读过期。

## 真机操作证据

使用 adb 的 touchscreen motionevent 注入 DOWN、连续 MOVE 和 UP，在手指尚未抬起时经 exec-out 捕获画面。验证包始终为 `com.example.androidlab.debug`，版本 `1.0.0`，以 `install -r` 覆盖安装。

| 路径 | 拖动与释放结果 |
| --- | --- |
| 学习路线 → 从零创建并运行第一个应用 | 左边缘拖动时捕获缩小预览；退回边缘后抬起，仍在课程详情；再次拖动完成后回到学习路线。 |
| 实验室 → Kotlin 入门 → 第 2 步“拆解” | 右边缘拖动时捕获预览；取消后仍处于“拆解”；再次完成后回到课程列表。 |

两类课程均比对了取消前后截图：排除系统状态栏、系统导航栏后的内容区域（1264×2736 画面的 y=138..2670）逐像素一致。

截图和布局快照位于电脑本地忽略目录 `tmp/`，包括 `back-after-650.png`、`intro-after-cancel.png`、`intro-commit-held.png`、`core-cancel-held.png` 和 `core-commit-released.png`。布局通过 `/proc/self/fd/1` 直接传回电脑。调试初期误生成的 `/sdcard/window.xml` 已删除，并检查不存在。未清除应用数据；手机包列表中只有原 Debug 应用。

## 自动化回归

`PredictiveBackTest` 除了检查最终页面，还为入门详情、沉浸课程分别检查：

- 开始事件先经过独立 Compose 帧建立场景，再分帧发送 25%、70% 进度，实际页面高度分别为初始高度的 97.5%、93%，两侧可见下层页面，位移方向与起始边缘一致。
- 连续执行左、右两次取消，检查取消途中高度范围、恢复后的完整边界和当前学习步骤。
- 再次开始并完成手势，检查释放后继续从当前预览缩小，然后只弹出一层；根页面释放系统返回处理权。

验证结果：完整 UI 回归 45 项通过；追加释放中间帧断言后，预测返回专项 6 项再次通过。JVM 测试 23 项通过，Debug 构建成功；lint 为 0 个错误、6 个警告。

## 已安装产物

- APK：`app/build/outputs/apk/debug/AndroidLab-debug-v-1-0-0.apk`
- 大小：9,742,072 字节。
- SHA-256：`720d253446830d32c3d5a926c20ab64d8e686619f2c5440906af6a5d128ea32b`
- 安装后读取手机 base.apk 的 SHA-256，与上述电脑端 APK 一致。

本次证据覆盖该真机的两类课程返回路径，以及模拟器中的分帧回归。其他厂商设备仍需单独实测；标签切换长帧的既有记录见 `tab-navigation-review.md`。

## 后续人工复现：开始事件存在，进度与坐标停在起点

用户在同一台 DNP-AN00 上两次用手指缓慢侧滑到屏幕中央并停留后松手，课程页在拖动期间完全不动。Debug 内存诊断捕获到：

```text
617365693 stack=2 previous=1 state=Idle
617407133 stack=2 previous=1 state=InProgress touchX=19.99707 touchY=1369.0996 progress=0.0 edge=0
617407323 stack=2 previous=1 state=InProgress touchX=19.99707 touchY=1369.0996 progress=0.0 edge=0
617412877 stack=1 state=Idle
```

该路径有上一场景，手势也已开始，但应用没有收到后续有效的触点或进度更新，松手后才完成弹栈。此记录证明人工侧滑与注入手势存在差异；尚不能仅凭这些记录确定系统与库之间的具体责任边界，也不能通过固定时长播放动画冒充跟手进度。

随后临时将同一 Debug 包的 targetSdk 提升至 36 做对照。安装后确认 targetSdk=36，另一次右边缘返回仍只捕获起点 `touchX=1241.5342, touchY=1641.9668, progress=0.0`，随后取消，栈仍为两层。因此撤回 targetSdk 试验，未将其作为修复提交。真实手指侧滑的问题仍未解决；后续需继续核查平台输入到 AndroidX 回调之间的链路。

Debug 诊断记录最多 100 条事件，只在进程内存中保留。可通过下列命令读取，无需 logcat 或在设备上生成文件：

```powershell
adb -s SERIAL shell dumpsys activity com.example.androidlab.debug/com.example.androidlab.MainActivity
```

`tools/verify_predictive_back.py` 为注入手势回归工具，要求先打开课程。它检查左右边缘拖动时正文区域变化、取消后正文与页面文本恢复、完成后出现主页标签。截图和 JSON 均保存在指定的电脑目录；该工具的通过结果仍不替代人工触摸验收。

## 对照五邑课表：系统原始事件同样没有有效进度

已读取五邑课表本地仓库提交 `a18ac3a`（修复主窗口收到返回手势时弹窗缺少预览），并对照其当前 `MainActivity.kt`、`GlassDialog.kt`、`DialogOriginMotion.kt`。该方案在 Activity 和弹窗分别承接开始、进度、取消与完成，开始时锁定弹窗，直接用系统进度驱动预览。AndroidLab 的课程是同一 Activity 内的 Navigation 3 场景，当前已经接入这四个阶段，不涉及该自定义玻璃 Dialog 及背景采样。

做了两项真机对照：

- 在 MainActivity 上显式设置 `enableOnBackInvokedCallback=true`，继承应用级设置之外再声明一次；真实触摸仍停在进度 0，已撤回这项无改善的试验。
- 将原生 `OnBackAnimationCallback` 的四类事件完整转发至 Activity 的返回分发器，同时记录进入 AndroidX 之前的原始事件。用户亲手执行取消与完成，捕获如下时序：

```text
618414231 platform-bridge-registered
618485910 platform-start    touchX=44.68457 touchY=1715.8633 progress=0.0
618485911 platform-progress touchX=44.68457 touchY=1715.8633 progress=0.0
618485914 Navigation 3 InProgress: 同一触点，progress=0.0
618487401 platform-progress touchX=44.68457 touchY=1715.8633 progress=0.0
618487415 platform-cancel
618487416 stack=2 Idle
618487956 platform-start    touchX=27.15625 touchY=1640.623 progress=0.0
618488040 platform-progress touchX=27.15625 touchY=1640.623 progress=0.0
618490073 platform-complete
618490076 stack=1 Idle
618490176 platform-bridge-unregistered
```

这次已确认原生窗口回调被选中：开始、进度回调、取消、完成都到达，但原始进度始终为 0、原始触点始终在起点。没有证据表明 Navigation 3 丢弃了正常的非零进度。宿主完整转发也没有恢复该设备的真实触摸预览，故不能将五邑课表的修复直接当作 AndroidLab 的修复结果。

原始事件探针整理为仅 Debug 下可选的 `DebugPlatformBackProbe`，默认不启用，不改变正式导航路径。若需再次对照，先停止 Debug 进程，再显式携带调试参数启动，进入课程后读取上述 Activity dump：

```powershell
adb -s SERIAL shell am force-stop com.example.androidlab.debug
adb -s SERIAL shell am start -n com.example.androidlab.debug/com.example.androidlab.MainActivity --ez androidlab.debug.platformBackProbe true
```

探针在 NavigationBackHandler 的 SideEffect 启用默认输入之后注册，避免被随后注册的同优先级回调覆盖。仅有可返回场景时注册，回到主页即注销；所有记录均在进程内存中，系统原始事件不写设备文件。正常启动不携带参数时不注册探针。课程预览仍需按真实触摸验收，当前问题未解决。
