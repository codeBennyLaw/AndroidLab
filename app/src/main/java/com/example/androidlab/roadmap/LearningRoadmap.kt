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
            lesson("studio-first-app"), lesson("android-resources-manifest"),
        ), "https://developer.android.com/courses/android-basics-compose/course"),
        RoadmapStage("language", "Kotlin 与 Java 基础", "能用类型、函数和集合表达业务规则。", listOf("start"), listOf(
            lesson("kotlin-basics"), lesson("kotlin-null-safety"), lesson("kotlin-types-collections"),
            lesson("kotlin-oop"), lesson("kotlin-generics"), lesson("java-interop"),
            lesson("kotlin-functions-dsl"), lesson("kotlin-testing-design"),
        ), "https://kotlinlang.org/docs/getting-started.html"),
        RoadmapStage("android", "Android 运行与组件", "理解页面生命周期、进程和组件通信的边界。", listOf("language"), listOf(
            lesson("android-components"), lesson("activity-lifecycle"), lesson("app-links"),
            lesson("components-ipc"),
            lesson("runtime-internals"),
        ), "https://developer.android.com/guide/components/fundamentals"),
        RoadmapStage("views", "XML 与 View 技术栈", "能维护传统界面，并与 Compose 互操作。", listOf("android"), listOf(
            lesson("view-layout-events"), lesson("xml-recyclerview"), lesson("fragments-navigation"), lesson("xml-compose-comparison"),
            lesson("view-custom"),
        ), "https://developer.android.com/develop/ui/views/layout/declaring-layout"),
        RoadmapStage("compose", "Compose 与 Material 设计", "能构建适配窗口、主题和辅助功能的声明式界面。", listOf("android"), listOf(
            lesson("compose-basics"), lesson("compose-state-effects"), lesson("compose-navigation-adaptive"),
            lesson("custom-drawing-animation-gestures"), lesson("accessibility-i18n"), lesson("android15-edge-to-edge"),
            lesson("compose-layout-phases"), lesson("compose-lazy-performance"), lesson("compose-material-motion"), lesson("predictive-back-navigation"),
        ), "https://developer.android.com/develop/ui/compose"),
        RoadmapStage("architecture", "状态、导航与应用架构", "能解释事件如何变为 UI，并正确恢复页面状态。", listOf("compose"), listOf(
            lesson("viewmodel-stateflow"), lesson("mvvm-data-flow"), lesson("navigation-state"), lesson("dependency-injection-modules"),
            lesson("architecture-advanced"),
        ), "https://developer.android.com/topic/architecture"),
        RoadmapStage("async", "协程与响应式数据流", "能组织异步工作，处理取消、错误和并发。", listOf("architecture"), listOf(
            lesson("coroutine-cancellation"), lesson("flow-operators"), lesson("flow-combine-lab"), lesson("coroutine-errors"),
            lesson("concurrency-advanced"),
        ), "https://kotlinlang.org/docs/coroutines-guide.html"),
        RoadmapStage("data", "本地数据与文件", "能设计 SQLite 数据、迁移版本并安全共享文件。", listOf("async"), listOf(
            lesson("sql-fundamentals"), lesson("sql-relations-transactions"), lesson("room-sqlite"), lesson("room-migrations"), lesson("datastore-preferences"), lesson("saf-files-sharing"),
        ), "https://developer.android.com/training/data-storage"),
        RoadmapStage("network", "网络与离线优先", "能处理失败、缓存、分页和本地同步。", listOf("data"), listOf(
            lesson("networking-offline-first"), lesson("http-errors-cache"), lesson("paging-lists"), lesson("background-transfer"),
            lesson("realtime-sync"),
        ), "https://developer.android.com/topic/architecture/data-layer/offline-first"),
        RoadmapStage("system", "Android 15+ 系统与安全", "能按平台限制选择后台方案，保护用户数据。", listOf("async", "android"), listOf(
            lesson("notification-permission"), lesson("permissions-photo-picker"), lesson("workmanager-background"),
            lesson("foreground-services"), lesson("security-privacy"), lesson("location-sensors"), lesson("alarms-doze"),
            lesson("platform-compat"),
            lesson("biometric"),
        ), "https://developer.android.com/about/versions/15/behavior-changes-15"),
        RoadmapStage("media", "相机、音视频与图形", "理解媒体资源、后台播放与硬件能力的边界。", listOf("system"), listOf(
            lesson("camera-media"), lesson("media-audio-focus"),
            lesson("media3-playback"),
            lesson("media-processing"),
        ), "https://developer.android.com/media"),
        RoadmapStage("quality", "测试、性能与稳定性", "用测试和运行证据判断正确性、卡顿、ANR 与泄漏。", listOf("network", "compose"), listOf(
            lesson("testing-viewmodel-compose"), lesson("testing-doubles"), lesson("performance-tracing"), lesson("memory-leaks"),
            lesson("quality-production"),
        ), "https://developer.android.com/topic/performance/overview"),
        RoadmapStage("delivery", "构建、发布与综合实战", "能交付可升级、有验证记录的完整应用。", listOf("quality", "data"), listOf(
            lesson("gradle-build-logic"), lesson("release-build-r8-ci"), lesson("capstone-offline-app"),
            lesson("distribution"),
        ), "https://developer.android.com/studio/publish"),
        RoadmapStage("connectivity", "连接、外设与近场通信", "能按协议连接真实外设并处理断开与恢复。", listOf("system"), listOf(
            lesson("device-connectivity"), lesson("ble-gatt"),
            planned("uwb-matter", "UWB、Matter 与连接专项", "设备发现、测距或智能家居协议、认证和功耗。", "选择实际硬件完成连接、安全认证和断线恢复。"),
        ), "https://developer.android.com/develop/connectivity"),
        RoadmapStage("widgets", "桌面入口与小组件", "把本地数据延伸到桌面而不依赖常驻进程。", listOf("compose", "data"), listOf(
            lesson("widgets"),
        ), "https://developer.android.com/develop/ui/compose/glance"),
        RoadmapStage("native", "Native、图形与系统深入", "理解 JNI 边界、原生内存和目标架构。", listOf("delivery"), listOf(
            lesson("ndk"), lesson("native-memory-abi"),
            planned("opengl-vulkan", "OpenGL ES 与 Vulkan 渲染专项", "渲染管线、GPU 同步、纹理与资源生命周期。", "完成原生渲染场景，在真实 GPU 上分析一份 trace 并修复同步或内存问题。"),
            planned("aosp-framework", "AOSP、Framework 与系统服务", "源码构建、Binder 服务、权限与 HAL 边界。", "在独立测试镜像中追踪一次 Framework 到服务的调用并提供源码证据。"),
        ), "https://developer.android.com/ndk"),
        RoadmapStage("multiplatform", "共享逻辑与跨平台集成", "用明确的接口连接平台实现与共享规则。", listOf("architecture", "delivery"), listOf(
            lesson("cross-platform"),
        ), "https://kotlinlang.org/docs/multiplatform/get-started.html"),
        RoadmapStage("devices", "Wear、TV、车载与折叠设备", "为不同输入、屏幕和使用场景交付专属界面。", listOf("compose", "system"), listOf(
            lesson("form-factors"),
            planned("wear-health", "Wear OS Health Services 专项", "锻炼、传感器、后台采样、授权与续航。", "在手表上完成一次可恢复的锻炼记录，验证传感器中断和电量影响。"),
            planned("auto-templates", "车载模板与驾驶场景专项", "支持的应用类别、模板导航、分心限制与车载主机。", "在符合产品类别的测试环境完成模板导航并核对平台质量要求。"),
        ), "https://developer.android.com/guide/topics/large-screens/get-started-with-large-screens"),
        RoadmapStage("hybrid", "Web 与混合技术栈", "限定网页和原生之间的能力与来源边界。", listOf("network", "system"), listOf(
            lesson("web-hybrid"),
            planned("web-pwa", "PWA、TWA 与网页应用分发", "Web App Manifest、来源验证、离线缓存和浏览器能力。", "完成受信任来源验证，对比 TWA、WebView 与外部浏览器的适用场景。"),
        ), "https://developer.android.com/develop/ui/views/layout/webapps"),
        RoadmapStage("projects", "产品实战与技术栈验收", "用多端、离线与交付任务检验综合能力。", listOf("delivery", "network"), listOf(
            lesson("capstone-chat"),
            planned("billing-distribution", "付费、订阅与渠道专项", "渠道支付契约、服务端验单、购买恢复和隐私披露。", "在所选渠道沙盒验证取消、重复回调、恢复购买与服务端授权。"),
            planned("server-contract", "服务端契约与协作专项", "HTTP/WebSocket 协议、鉴权、版本兼容与可观测性。", "实现可部署的测试服务并通过端到端测试验证失败恢复和客户端兼容。"),
        ), "https://developer.android.com/topic/architecture"),
        RoadmapStage("project-labs", "在 AndroidLab 边学边练", "直接操作本应用的技术案例，阅读本版本源码，完成并保存课内训练。", emptyList(),
            com.example.androidlab.lesson.ProjectLessonCatalog.lessons.map { lesson(it.id) }, "https://developer.android.com/courses"),

    )

    val topics: List<RoadmapTopic> = stages.flatMap { it.topics }
    fun lessonFor(topic: RoadmapTopic): Lesson? = topic.lessonId?.let(lessonsById::get)
    fun nextLesson(learnedIds: Set<String>): Lesson? = listOf("studio-first-app", "android-resources-manifest")
        .plus(com.example.androidlab.curriculum.CoreIndex.ids)
        .firstNotNullOfOrNull { id ->
        lessonsById[id]?.takeUnless { id in learnedIds }
    } ?: topics.firstNotNullOfOrNull { topic ->
        lessonFor(topic)?.takeUnless { it.id in learnedIds }
    }
    fun stageFor(lessonId: String): RoadmapStage? = stages.firstOrNull { stage -> stage.topics.any { it.lessonId == lessonId } }
}
