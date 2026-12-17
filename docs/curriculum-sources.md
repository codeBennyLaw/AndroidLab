# 课程来源与练习边界

课程以 Android 15 / API 35 为运行时主线；更高版本差异按对应平台文档补充。代码片段用于解释核心契约，省略的类型、依赖、配置和服务端需在练习工程补齐。下面链接是继续深入和核对版本行为的来源，不表示宿主已集成所有库。

| 方向 | 官方资料 | 练习环境 |
| --- | --- | --- |
| 语言、函数与并发 | [Kotlin](https://kotlinlang.org/docs/home.html)、[协程](https://kotlinlang.org/docs/coroutines-guide.html) | JVM 测试；应用内 Flow combine 实验 |
| 组件与消息循环 | [组件基础](https://developer.android.com/guide/components/fundamentals)、[AIDL](https://developer.android.com/develop/background-work/services/aidl) | IPC 需两个独立 APK；宿主提供生命周期实验 |
| Compose 列表与阶段 | [Compose 性能](https://developer.android.com/develop/ui/compose/performance)、[布局阶段](https://developer.android.com/develop/ui/compose/phases) | 真机、不可调试优化构建与同条件帧数据 |
| 形状与动画 | [MotionScheme](https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme) | 应用内圆角与弹簧实验，检查系统动画倍率 |
| 系统返回与恢复 | [Navigation 3 动画](https://developer.android.com/guide/navigation/navigation-3/animate-destinations)、[导航状态](https://developer.android.com/guide/navigation/navigation-3/save-state) | 宿主课程详情；支持并启用该功能的设备手势导航 |
| 数据与同步 | [Room](https://developer.android.com/training/data-storage/room)、[离线优先](https://developer.android.com/topic/architecture/data-layer/offline-first) | 宿主 SQLite 笔记；关系、网络协议与同步服务需独立工程 |
| 平台兼容 | [Android 15 目标行为](https://developer.android.com/about/versions/15/behavior-changes-15)、[前台服务类型](https://developer.android.com/about/versions/15/changes/foreground-service-types) | 区分 OS 与 target；超时、音频焦点与后台任务分别验证 |
| 连接 | [蓝牙权限](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions)、[后台连接](https://developer.android.com/develop/connectivity/bluetooth/ble/background) | BLE / NFC / 伴生设备需硬件与独立权限配置 |
| 身份与网页 | [身份凭据](https://developer.android.com/identity)、[WebView 安全](https://developer.android.com/privacy-and-security/risks/insecure-webview-native-bridges) | 系统凭据、认证服务与网页来源边界需独立工程 |
| 媒体 | [Media3](https://developer.android.com/media/media3)、[媒体处理](https://developer.android.com/media) | 播放服务、Codec 与焦点实验需真实音视频源；未打包媒体引擎 |
| 桌面与多设备 | [Glance](https://developer.android.com/develop/ui/compose/glance)、[设备专项](https://developer.android.com/guide) | 独立组件与设备工程，不能用手机预览代替验收 |
| Native | [JNI](https://developer.android.com/training/articles/perf-jni)、[16 KB 页面](https://developer.android.com/guide/practices/page-sizes) | NDK / CMake / ABI 与 native 符号工具链，目标硬件 |
| 跨平台 | [KMP](https://kotlinlang.org/docs/multiplatform/get-started.html)、[Flutter 混合工程](https://docs.flutter.dev/add-to-app) | 独立多平台工程；宿主未打包 Flutter 引擎 |
| 测量与分发 | [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)、[发布](https://developer.android.com/studio/publish) | 优化构建、签名、真实旧数据与可复现操作 |

每节新增课程给出独立操作步骤、代码解释、误区和项目验收。15 个交互实验与 67 节导读分别计数；8 个待补专项保留清晰标记，不计入课程完成分母。
