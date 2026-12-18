package com.example.androidlab.lesson

import com.example.androidlab.model.*

object ProjectLessonCatalog {
    private fun lesson(id: String, title: String, category: LessonCategory, objective: String, source: String,
        steps: List<String>, notes: List<String>, code: String, challenge: String) = Lesson(
        id, title, category, listOf("AndroidLab 源码", "应用内实操", "课内训练"), Difficulty.INTERMEDIATE,
        objective, objective, "先学习对应基础课；所有操作均可在本页完成，不需要联网。",
        notes.map { it.substringBefore('：') }, steps, notes,
        listOf("实验和完整应用有什么区别？" to "实验隔离一个核心契约；请结合下方随安装包提供的本版本源码，观察正式实现如何处理状态、生命周期和持久化。",
            "标记已学是否代表训练已通过？" to "不是。手动学习标记和自动判定的训练结果分开保存；训练页会显示尝试次数、通过状态与最近结果。"),
        listOf(challenge, "完成训练页的行为判断和代码填空，先自行尝试，再查看解析。"), source,
        if (id == "project-room") DemoType.ROOM_SQLITE else DemoType.PROJECT_LAB, 25, code,
    )

    val lessons = listOf(
        lesson("project-filter", "拆解 AndroidLab：课程搜索与组合筛选", LessonCategory.ARCHITECTURE,
            "操作真正的课程目录，理解多个条件如何相交以及为什么不能每次点击都重建搜索索引。", "home/HomeViewModel.kt",
            listOf("在下方输入 Room 或 Compose，观察真实目录中的结果。", "分别开启实验、未学习筛选；点击一条结果切换本实验中的临时学习状态。", "清空搜索，比较开关组合与结果数；阅读 HomeViewModel 的后台过滤实现。"),
            listOf("filter：每个启用的条件用 AND 相交。", "搜索索引：标题、摘要和技术标签统一 lowercase，再匹配查询。", "事实来源：实验中的标记隔离在内存，正式应用的学习状态由 Room 提供。"),
            "lessons.filter { lesson ->\n    (!interactiveOnly || lesson.isInteractive) &&\n    (!unlearnedOnly || lesson.id !in learnedIds)\n}", "仅保留未学习的 Compose 交互课，解释每个过滤条件。"),
        lesson("project-state", "拆解 AndroidLab：真正重建页面与状态恢复", LessonCategory.COMPOSE,
            "对比 remember 与 rememberSaveable 在 Activity 重建后的真实表现。", "lesson/ProjectLabPanels.kt",
            listOf("给两个计数器分别增加数值。", "点击重建当前 Activity，应用会在原课程恢复。", "观察临时计数归零、可保存计数保留；查看 MainActivity 与导航栈的状态恢复。"),
            listOf("remember：只保留当前组合实例中的对象。", "rememberSaveable：将支持的数据交给保存实例状态机制。", "Room：学习记录与业务数据不应只依赖 Bundle。"),
            "var temporary by remember { mutableIntStateOf(0) }\nvar restored by rememberSaveable { mutableIntStateOf(0) }\nactivity.recreate()", "把可保存计数改成一段草稿，思考长度与 Bundle 容量。"),
        lesson("project-keys", "拆解 AndroidLab：重排课程时保护输入草稿", LessonCategory.COMPOSE,
            "亲手复现列表 key 选错造成的状态串行，再切回稳定 ID 修复。", "home/LessonLibrary.kt",
            listOf("在三张卡片中输入不同备注。", "使用位置 key 时反转顺序，观察备注是否仍属于同一标题。", "切到稳定 key，再输入备注并重排；切换模式会重建实验区，避免混入旧状态。"),
            listOf("key：实体身份与显示位置是两个不同概念。", "rememberSaveable：每个条目的草稿需要归属稳定身份。", "实验边界：本例用三个 key 分组隔离复现；正式课程列表采用 Lazy 网格。"),
            "items(lessons, key = { it.id }, contentType = { \"lesson\" }) { lesson ->\n    LessonCard(lesson)\n}", "在不同排序之间来回切换，验证三个草稿始终跟随正确课程。"),
        lesson("project-sql", "拆解 AndroidLab：应用内 SQLite 查询工作台", LessonCategory.DATA,
            "直接编写并执行真实 SQLite SELECT，练习过滤、排序、计数和聚合。", "lesson/ProjectLabPanels.kt",
            listOf("查看示例 courses 表的五行数据和字段。", "运行预置查询，再手改 WHERE、ORDER BY 和聚合表达式。", "故意拼错字段名，阅读 SQLite 返回的错误，修正后再次执行。"),
            listOf("SQLite：工作台使用独立内存数据库，不接触个人学习记录。", "rawQuery：通过 Cursor 读取列名和数据，结果最多显示 20 行。", "取消：查询在 IO 执行，并传入 CancellationSignal；两秒后取消长查询。"),
            "SELECT title, minutes FROM courses\nWHERE learned = 0\nORDER BY minutes DESC", "查询已学课程数和平均时长；再按 kind 分组统计数量。"),
        lesson("project-navigation", "拆解 AndroidLab：可操作的 Navigation 3 返回栈", LessonCategory.ARCHITECTURE,
            "在本页操作真实 NavDisplay，观察入栈、返回和根页面边界。", "navigation/AppNavGraph.kt",
            listOf("从实验目录进入列表，再进入详情。", "观察下方栈内容，使用实验返回逐级弹出。", "回到根页面后返回按钮禁用；对照正式导航的路由与宽屏详情替换逻辑。"),
            listOf("NavDisplay：内嵌栈由实验返回按钮操作，系统返回交给课程导航。", "返回栈：同级选择与进入子级的历史策略不同。", "可保存状态：生产导航使用序列化 NavKey，实验用可保存的字符串列表聚焦栈行为。"),
            "val scenes = rememberSceneState(decorated, sceneStrategies = emptyList(),\n    onBack = { if (entries.size > 1) entries = entries.dropLast(1) })\nNavDisplay(sceneState = scenes,\n    navigationEventState = rememberNavigationEventState(scenes))\n// 实验返回按钮更新 entries；此处不注册 NavigationBackHandler。", "快速进入详情并返回，确认不会弹空根页面。"),
        lesson("project-search", "拆解 AndroidLab：取消过期的异步搜索", LessonCategory.CONCURRENCY,
            "快速输入并观察协程日志，验证旧任务取消后不会覆盖新结果。", "home/HomeViewModel.kt",
            listOf("输入 Room，等待本地延迟查询完成。", "连续快速修改为 Compose，观察旧任务被取消。", "清空查询并切换页签，理解 LaunchedEffect 的键与组合生命周期。"),
            listOf("LaunchedEffect：键变化会取消旧任务。", "delay：本实验的延迟模拟耗时，不发送网络请求。", "协作取消：取消异常继续传播，finally 只负责日志与清理。"),
            "LaunchedEffect(query) {\n    delay(350)\n    val snapshot = query\n    delay(500)\n    results = catalog.filter { it.title.contains(snapshot, true) }\n}", "连续输入三个不同查询，确认最终结果只属于最后一次查询。"),
        lesson("project-cache", "拆解 AndroidLab：离线缓存与错误状态决策", LessonCategory.NETWORK,
            "控制 200、304、401、500 和断网情境，练习保留缓存与展示错误的规则。", "lesson/OfflineCache.kt",
            listOf("没有缓存时触发断网，观察错误状态。", "接收 200 响应写入本地实验缓存，再断网或触发 500。", "使用 304 复用缓存、使用 401 观察认证提示，最后清空实验重来。"),
            listOf("可控情境：这是本地响应模型，不发真实 HTTP 请求。", "缓存：有缓存的失败显示旧数据并标明状态；无缓存的失败显示空态和原因。", "304：必须先有可复用缓存，不能把缺少缓存当作成功。"),
            "when (status) {\n    200 -> State(body, \"已更新\")\n    304 -> cached?.let { State(it, \"复用缓存\") } ?: missingCache()\n    else -> State(cached, \"同步失败，显示已有内容\")\n}", "列出首次失败、有缓存失败与 304 无缓存的不同 UI。"),
        lesson("project-room", "拆解 AndroidLab：从实验笔记到训练记录事务", LessonCategory.DATA,
            "操作本 App 的真实 Room 笔记，并沿源码理解训练提交怎样持久化与累加次数。", "data/local/TrainingDao.kt",
            listOf("添加一条实验笔记并切换课程，返回后确认记录仍在。", "删除记录，再到训练页先答错后答对。", "退出重开本 App，确认训练次数和通过状态保留；阅读 record 的事务读改写。"),
            listOf("Room 笔记：本课程使用正式本地笔记表，与已有 Room 实验共享。", "训练记录：独立训练表以 lessonId 与 exerciseId 作为联合主键。", "Transaction：次数累加与通过状态合并在同一事务中完成，后续做错不抹去已通过标记。"),
            "@Transaction\nopen suspend fun record(...) {\n    val previous = find(lessonId, exerciseId)\n    upsert(attempt.copy(attempts = (previous?.attempts ?: 0) + 1))\n}", "连续提交不同答案，比较尝试次数、已通过与最近一次结果。"),
    )
}
