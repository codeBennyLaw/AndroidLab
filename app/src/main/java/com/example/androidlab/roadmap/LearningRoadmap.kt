package com.example.androidlab.roadmap

import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.model.Lesson

data class RoadmapTopic(
    val id: String,
    val title: String,
    val lessonId: String? = null,
    val scope: String = "",
    val checkpoint: String = "",
)

data class RoadmapStage(
    val id: String,
    val title: String,
    val outcome: String,
    val prerequisites: List<String>,
    val topics: List<RoadmapTopic>,
    val referenceUrl: String,
)

/** Coverage and personal learning progress are intentionally separate concepts. */
object LearningRoadmap {
    private val lessonsById = LessonCatalog.all.associateBy { it.id }
    private fun lesson(id: String) = RoadmapTopic(id, lessonsById.getValue(id).title, lessonId = id)
    private fun planned(id: String, title: String, scope: String, checkpoint: String) =
        RoadmapTopic(id, title, scope = scope, checkpoint = checkpoint)

    val stages = listOf(
        RoadmapStage("start", "开发起步", "能创建工程、运行应用，并读懂构建与日志。", emptyList(), listOf(
            lesson("studio-first-app"), lesson("android-resources-manifest"), lesson("gradle-build-logic"),
        ), "https://developer.android.com/courses/android-basics-compose/course"),
        RoadmapStage("language", "Kotlin 与 Java 基础", "能用类型、函数和集合表达业务规则。", listOf("start"), listOf(
            lesson("kotlin-basics"), lesson("kotlin-null-safety"), lesson("kotlin-types-collections"),
            lesson("kotlin-oop"), lesson("kotlin-generics"), lesson("java-interop"),
        ), "https://kotlinlang.org/docs/getting-started.html"),
        RoadmapStage("android", "Android 运行与组件", "理解页面生命周期、进程和组件通信的边界。", listOf("language"), listOf(
            lesson("android-components"), lesson("activity-lifecycle"), lesson("app-links"),
            planned("components-ipc", "Service、BroadcastReceiver、ContentProvider 与 Binder", "组件生命周期、导出策略、跨进程调用、ContentResolver、权限校验。", "实现受权限保护的 Provider，在另一个应用中调用，并说明 Binder 线程模型。"),
            planned("runtime-internals", "进程、线程、Looper 与应用启动", "Zygote、ART、主线程消息循环、Handler、任务栈与进程优先级。", "画出点击图标到首帧的路径，定位一次主线程阻塞。"),
        ), "https://developer.android.com/guide/components/fundamentals"),
        RoadmapStage("views", "XML 与 View 技术栈", "能维护传统界面，并与 Compose 互操作。", listOf("android"), listOf(
            lesson("view-layout-events"), lesson("xml-recyclerview"), lesson("fragments-navigation"), lesson("xml-compose-comparison"),
            planned("view-custom", "自定义 View 与触摸分发进阶", "MeasureSpec、嵌套滚动、事件拦截、绘制缓存和 View/Compose 互操作。", "实现可滚动刻度尺，兼容父容器滚动、键盘与 TalkBack。"),
        ), "https://developer.android.com/develop/ui/views/layout/declaring-layout"),
        RoadmapStage("compose", "Compose 与 Material 设计", "能构建适配窗口、主题和辅助功能的声明式界面。", listOf("android"), listOf(
            lesson("compose-basics"), lesson("compose-state-effects"), lesson("compose-navigation-adaptive"),
            lesson("custom-drawing-animation-gestures"), lesson("accessibility-i18n"), lesson("android15-edge-to-edge"),
        ), "https://developer.android.com/develop/ui/compose"),
        RoadmapStage("architecture", "状态、导航与应用架构", "能解释事件如何变为 UI，并正确恢复页面状态。", listOf("compose"), listOf(
            lesson("viewmodel-stateflow"), lesson("mvvm-data-flow"), lesson("navigation-state"), lesson("dependency-injection-modules"),
            planned("architecture-advanced", "领域建模、MVI 与模块化权衡", "单向数据流、领域用例、多模块边界、错误模型、跨模块导航。", "将一个功能独立成模块，解释为何需要或不需要领域层。"),
        ), "https://developer.android.com/topic/architecture"),
        RoadmapStage("async", "协程与响应式数据流", "能组织异步工作，处理取消、错误和并发。", listOf("architecture"), listOf(
            lesson("coroutine-cancellation"), lesson("flow-operators"), lesson("coroutine-errors"),
            planned("concurrency-advanced", "并发一致性与通道", "Mutex、Channel、背压、原子更新、调度器与资源竞争。", "为并发写入实现可取消的串行化策略，并测试竞态。"),
        ), "https://kotlinlang.org/docs/coroutines-guide.html"),
        RoadmapStage("data", "本地数据与文件", "能设计 SQLite 数据、迁移版本并安全共享文件。", listOf("async"), listOf(
            lesson("sql-fundamentals"), lesson("room-sqlite"), lesson("room-migrations"), lesson("datastore-preferences"), lesson("saf-files-sharing"),
        ), "https://developer.android.com/training/data-storage"),
        RoadmapStage("network", "网络与离线优先", "能处理失败、缓存、分页和本地同步。", listOf("data"), listOf(
            lesson("networking-offline-first"), lesson("http-errors-cache"), lesson("paging-lists"),
            planned("realtime-sync", "实时连接、认证与同步冲突", "WebSocket、令牌刷新并发、退避重连、增量同步、冲突合并和幂等性。", "让两个客户端离线修改同一记录，恢复联网后按规则解决冲突。"),
        ), "https://developer.android.com/topic/architecture/data-layer/offline-first"),
        RoadmapStage("system", "Android 15+ 系统与安全", "能按平台限制选择后台方案，保护用户数据。", listOf("async", "android"), listOf(
            lesson("notification-permission"), lesson("permissions-photo-picker"), lesson("workmanager-background"),
            lesson("foreground-services"), lesson("security-privacy"), lesson("location-sensors"),
            planned("platform-compat", "Android 15 行为核对与新版本适配", "API 35 边到边、前台服务超时、后台启动限制；按设备版本与 targetSdk 分别建立矩阵。", "在 API 35 与更高版本验证启动、通知和后台任务，并记录差异。"),
            planned("device-connectivity", "蓝牙、NFC 与设备连接", "BLE 扫描与连接、附近设备权限、NFC、连接生命周期与耗电。", "在真实硬件上连接一个 BLE 外设，验证拒绝权限、断线与重连。"),
            planned("biometric", "BiometricPrompt 与凭据登录", "生物识别、设备凭据、Credential Manager 与服务端授权。", "实现取消与失败可恢复的身份验证，不将本地成功当作服务端授权。"),
        ), "https://developer.android.com/about/versions/15/behavior-changes-15"),
        RoadmapStage("media", "相机、音视频与图形", "理解媒体资源、后台播放与硬件能力的边界。", listOf("system"), listOf(
            lesson("camera-media"),
            planned("media3-playback", "Media3 播放与媒体会话", "Player、MediaSession、音频焦点、后台播放、画中画与进度恢复。", "实现旋转与切后台不丢进度的播放器，处理耳机拔出和音频焦点丢失。"),
            planned("media-processing", "录音、编码与媒体处理", "AudioRecord、MediaCodec、MediaMuxer、录制权限与 Android 15 媒体处理服务。", "完成可取消的转码任务，失败后关闭资源并移除不完整文件。"),
        ), "https://developer.android.com/media"),
        RoadmapStage("quality", "测试、性能与稳定性", "用测试和运行证据判断正确性、卡顿、ANR 与泄漏。", listOf("network", "compose"), listOf(
            lesson("testing-viewmodel-compose"), lesson("testing-doubles"), lesson("performance-tracing"), lesson("memory-leaks"),
            planned("quality-production", "生产稳定性与可观测性", "ANR 归因、崩溃符号还原、StrictMode、Macrobenchmark、Baseline Profile、电量与网络监测。", "提交一份有 trace、堆栈或 heap 证据的性能问题报告，并完成同条件复测。"),
        ), "https://developer.android.com/topic/performance/overview"),
        RoadmapStage("delivery", "构建、发布与综合实战", "能交付可升级、有验证记录的完整应用。", listOf("quality", "data"), listOf(
            lesson("release-build-r8-ci"), lesson("capstone-offline-app"),
            planned("distribution", "分发、升级与持续交付", "AAB/APK、签名轮换、版本迁移、分阶段发布、崩溃回滚与依赖供应链。", "在旧版上覆盖安装，核对签名、数据库、备份恢复与映射文件。"),
        ), "https://developer.android.com/studio/publish"),
        RoadmapStage("specialize", "按产品方向继续深入", "在原生主线之上选择一个方向完成真实项目。", listOf("delivery"), listOf(
            planned("widgets", "桌面小组件与 Glance", "RemoteViews、Glance、更新频率、交互 PendingIntent 与尺寸适配。", "实现显示 SQLite 摘要的小组件，验证添加、缩放与数据刷新。"),
            planned("ndk", "NDK、JNI 与原生图形", "CMake、JNI 生命周期、native 内存、符号还原、OpenGL ES/Vulkan 入门。", "接入小型 native 算法，验证线程、ABI 与资源释放。"),
            planned("cross-platform", "Kotlin Multiplatform 与 Flutter 互操作", "共享数据/领域层、平台能力抽象、嵌入式混合页面与构建边界。", "共享一个有测试的数据用例，对比原生与跨平台实现成本。"),
            planned("form-factors", "Wear OS、TV、Auto 与折叠屏专项", "不同设备的输入、导航、生命周期、功耗与商店要求。", "选择一个目标设备完成可安装项目，不能用手机布局拉伸代替。"),
            planned("web-hybrid", "WebView 与混合应用安全", "来源白名单、JS 桥、文件访问、Cookie 会话与进程隔离。", "实现受限网页容器，测试不可信链接与桥调用，明确禁止的能力。"),
        ), "https://developer.android.com/guide"),
    )

    val topics: List<RoadmapTopic> = stages.flatMap { it.topics }
    fun lessonFor(topic: RoadmapTopic): Lesson? = topic.lessonId?.let(lessonsById::get)
    fun nextLesson(learnedIds: Set<String>): Lesson? = topics.firstNotNullOfOrNull { topic ->
        lessonFor(topic)?.takeUnless { it.id in learnedIds }
    }
    fun stageFor(lessonId: String): RoadmapStage? = stages.firstOrNull { stage -> stage.topics.any { it.lessonId == lessonId } }
}
