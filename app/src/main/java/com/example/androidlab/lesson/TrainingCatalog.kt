package com.example.androidlab.lesson

data class TrainingQuestion(val id: String, val prompt: String, val code: String,
    val options: List<String>, val accepted: Set<String>, val explanation: String) {
    fun check(answer: String): Boolean = answer.isNotBlank() && accepted.any { normalize(it) == normalize(answer) }
    private fun normalize(value: String) = value.trim()
}

/** Authored exercises; these check one explicit decision/token, not arbitrary Kotlin programs. */
object TrainingCatalog {
    val questionIdsByLesson: Map<String, Set<String>> by lazy {
        byLesson.mapValues { (_, questions) -> questions.map { it.id }.toSet() } +
            com.example.androidlab.curriculum.CoreIndex.ids.associateWith(com.example.androidlab.curriculum.CoreIndex::questionIds)
    }
    private fun choice(prompt: String, code: String, options: List<String>, answer: Int, why: String) =
        TrainingQuestion("decision", prompt, code, options, setOf(answer.toString()), why)
    private fun fill(prompt: String, code: String, answer: String, why: String) =
        TrainingQuestion("implementation", prompt, code, emptyList(), answer.split('|').toSet(), why)
    private fun set(prompt: String, code: String, options: String, answer: Int, why: String,
        task: String, skeleton: String, token: String, reasoning: String) = listOf(
        choice(prompt, code, options.split('；'), answer, why), fill(task, skeleton, token, reasoning))

    val byLesson: Map<String, List<TrainingQuestion>> = mapOf(
        "kotlin-basics" to set("输出的通过人数是多少？", "listOf(59, 60, 90).filter { it >= 60 }.size", "1；2；3", 1, "60 和 90 均符合 >= 60，原集合不变。", "补上保留及格分数的操作名。", "scores.___ { it >= 60 }", "filter", "filter 按谓词保留元素；map 改变每个元素。"),
        "kotlin-null-safety" to set("空白输入将得到什么？", "val name = \" \".trim().takeIf { it.isNotEmpty() } ?: \"同学\"", "空字符串；null；同学", 2, "takeIf 不满足时返回 null，Elvis 分支提供默认值。", "补上空值默认运算符。", "val name = input ___ \"同学\"", "?:", "?: 只在左值为 null 时采用默认值。"),
        "kotlin-types-collections" to set("能修改列表内容一定取决于 val/var 吗？", "val names = mutableListOf(\"Compose\")\nnames.add(\"Room\")", "val 禁止 add；允许，引用未重赋值；必须改为 var", 1, "val 限制引用重赋值；集合可变性由类型决定。", "补上把课程 ID 映射到对象的操作。", "lessons.___ { it.id }", "associateBy", "associateBy 以 ID 构建 Map；重复键会覆盖，因此目录 ID 必须唯一。"),
        "kotlin-oop" to set("UI 状态只有加载、成功、失败，应优先用什么表达？", "when (state) { /* 穷尽分支 */ }", "Any；sealed interface；全局字符串", 1, "封闭层级便于穷尽处理，字符串容易拼错且无法携带类型安全数据。", "补上表示不可继承且携带结构化值的类关键字。", "___ class LessonId(val value: String)", "data", "data class 自动生成 equals、hashCode 和 copy；不自动保证内容不可变。"),
        "activity-lifecycle" to set("页面进入后台后，应该依靠哪个事实决定学习记录是否保留？", "onStop()\n// 进程稍后可能被系统回收", "进程永不退出；已提交到 Room；onDestroy 一定回调", 1, "不能依靠 onDestroy 保存关键记录，系统杀进程时不保证回调。", "补上启动 Activity 的 API。", "context.___(Intent(context, RecyclerViewDemoActivity::class.java))", "startActivity", "Intent 指定目标 Activity；组件需在 Manifest 注册。"),
        "android-resources-manifest" to set("本 App 要允许系统从桌面启动，哪个组件需要导出？", "<intent-filter><action android:name=\"android.intent.action.MAIN\" /></intent-filter>", "所有 Activity；仅启动入口等必要组件；所有数据库", 1, "最小化导出范围；内部 XML 实验 Activity 无需对外导出。", "补上开启可预测返回回调的清单属性值。", "android:enableOnBackInvokedCallback=\"___\"", "true", "开启回调契约后仍需导航库处理进度、取消与提交。"),
        "compose-basics" to set("只修改普通局部变量会自动刷新计数文本吗？", "var count = 0\nButton(onClick = { count++ }) { Text(\"\$count\") }", "一定刷新；不会被 Compose 观察；需要死循环刷新", 1, "普通变量不是可观察状态，重组还可能重新初始化它。", "补上可观察整数状态创建函数。", "var count by remember { ___(0) }", "mutableIntStateOf", "专用 Int 状态减少装箱，写入后触发读取它的组合范围更新。"),
        "compose-state-effects" to set("LaunchedEffect(query) 的 query 改变时会发生什么？", "LaunchedEffect(query) { delay(350); search(query) }", "之前任务继续且无法取消；取消旧任务并启动新任务；整个应用重启", 1, "键变化会取消旧协程；被调用代码需要遵守协作取消。", "补上跨 Activity 重建保存小型输入的 API。", "var query by ___ { mutableStateOf(\"\") }", "rememberSaveable", "适合 Bundle 可保存的 UI 状态，业务记录仍使用 Room。"),
        "compose-lazy-performance" to set("重排时，列表 key 应当选什么？", "items(lessons, key = { ___ })", "当前索引；每帧随机数；稳定的 lesson.id", 2, "位置会变化；稳定 ID 让条目的输入和滚动状态跟随课程。", "补上后台计算所在调度器。", "filterFlow.flowOn(Dispatchers.___)", "Default", "CPU 过滤放在 Default；flowOn 影响其上游，不改变下游 UI 收集线程。"),
        "compose-layout-phases" to set("只改变绘制透明度时，优先在哪里读取逐帧值？", "Modifier.graphicsLayer { alpha = alphaState.value }", "绘制/图层阶段；整个目录构建时；数据库主键中", 0, "把逐帧读取局部化，避免整份课程树逐帧重组。", "补上自定义绘制背景的 Modifier。", "Modifier.___ { drawCircle(color) }", "drawBehind", "装饰性绘制可作为 Modifier 附在已有布局上。"),
        "viewmodel-stateflow" to set("MutableStateFlow 再次赋相等的值会怎样？", "val state = MutableStateFlow(1)\nstate.value = 1", "一定再次通知；基于相等性合并；抛异常", 1, "StateFlow 按 equals 合并相等状态，不能用它无条件发送一次性事件。", "补上 ViewModel 自动管理的协程作用域。", "___.launch { repository.setThemeMode(mode) }", "viewModelScope", "ViewModel 清除时取消其协程，不等于业务数据持久化。"),
        "mvvm-data-flow" to set("本 App 点击已学后，UI 的正式状态应从哪里更新？", "点击 → ViewModel → Repository → Room → Flow → UI", "每个卡片自己存一份永久标志；Room 观察流；刷新整个 Activity", 1, "以持久数据流作为事实来源，避免列表和详情各自分叉。", "补上生命周期感知的状态收集 API。", "val state by vm.uiState.___()", "collectAsStateWithLifecycle", "在合适生命周期中收集，后台无需持续驱动页面 UI。"),
        "navigation-state" to set("宽屏已显示目录和详情，再选择另一课应该怎样？", "目录 | 课程 A → 选择课程 B", "不断压栈；替换当前详情；打开浏览器", 1, "本 App 的宽屏交互替换右侧详情，避免同级课程堆积历史。", "补上序列化路由的注解。", "@___ data class LessonRoute(val lessonId: String) : NavKey", "Serializable", "可序列化路由配合 rememberNavBackStack 支持恢复。"),
        "compose-navigation-adaptive" to set("进入宽屏设置页时应如何处理课程详情？", "Ctrl+3 → 我的", "仅改左侧标签；同步导航状态并清除详情；缩小文字", 1, "全局目的地与窗格布局需共享同一状态入口。", "补上课程双栏使用的场景策略类型。", "remember___<NavKey>()", "ListDetailSceneStrategy", "Navigation 3 SceneStrategy 负责相关页面的自适应组合。"),
        "sql-fundamentals" to set("为什么应使用绑定参数？", "SELECT * FROM courses WHERE title = ?", "避免把输入拼成 SQL 语法；代替权限校验；自动加密数据库", 0, "绑定值与 SQL 结构分离，权限和加密仍是其他层的责任。", "补上只保留学习标记为真的查询条件。", "SELECT title FROM courses ___ learned = 1", "WHERE|where", "WHERE 在返回行前筛选；注意 NULL 与布尔整数的区别。"),
        "sql-relations-transactions" to set("一个训练提交要读取旧次数并写入新次数，应怎样组织？", "旧次数 + 1 → upsert", "独立异步读写即可；同一事务；先删除全库", 1, "事务把读改写作为一致操作，避免并发丢失计数。", "补上 Room 事务注解。", "@___ open suspend fun record() { /* read + write */ }", "Transaction", "事务失败会回滚，不应在事务中等待用户输入或远程网络。"),
        "room-sqlite" to set("关闭并重开数据库后，哪份记录仍应存在？", "addLabNote(\"观察 Room Flow\")", "已经提交的笔记；remember 的临时文本；仅存在日志中的值", 0, "Room 写入 SQLite，remember 只属于当前组合生命周期。", "补上观察查询使用的返回类型。", "fun observeAll(): ___<List<LabNoteEntity>>", "Flow", "Room 表变化触发查询；界面按生命周期收集结果。"),
        "room-migrations" to set("数据库 2→3 新增训练表，如何保留已有笔记？", "version = 3", "删除数据库；添加 Migration(2, 3)；只改版本号", 1, "显式迁移新增表并保留旧表，迁移后 Room 还会校验结构。", "补上 SQLite 建表语句的关键字。", "___ TABLE training_attempts (...) ", "CREATE|create", "迁移 SQL 的字段类型、非空及主键需与 Room 实体完全一致。"),
        "coroutine-cancellation" to set("捕获所有 Exception 后不重新抛出取消异常有什么风险？", "try { delay(1000) } catch (e: Exception) { /* 忽略 */ }", "吞掉协作取消；自动加速任务；等于事务回滚", 0, "CancellationException 需要继续传播，否则上层无法正常控制生命周期。", "补上等待同时支持取消的挂起函数。", "___(350)", "delay", "delay 不阻塞主线程；Thread.sleep 会阻塞当前线程。"),
        "flow-operators" to set("对每次查询发起耗时任务，希望新查询取消旧任务，应选择？", "queries.___ { query -> search(query) }", "collectLatest；forEach；Thread.sleep", 0, "collectLatest 取消上一个 action；仍需耗时任务支持协作取消。", "补上过滤连续相等状态的操作符。", "flow.___()", "distinctUntilChanged", "减少无意义的下游处理；StateFlow 自带相等值合并。"),
        "networking-offline-first" to set("断网且已有本地数据时，合理的阅读行为是？", "网络失败 / 本地缓存非空", "清空列表；展示缓存并标明状态；不断弹权限框", 1, "读取可用本地数据，同时准确反馈同步失败，不能把旧数据冒充最新。", "HTTP 304 表示可复用缓存，补上状态码。", "if (status == ___) useCachedBody()", "304", "304 响应不包含新的实体正文；客户端需有对应可用缓存。"),
        "http-errors-cache" to set("401 应直接无限重试吗？", "HTTP 401", "是，直到成功；否，应处理认证状态；改成 200", 1, "认证失败与临时服务器故障应分开处理，不应形成无限重试。", "补上临时服务故障常见状态码。", "HTTP ___ Service Unavailable", "503", "503 可能伴随 Retry-After；重试策略仍需限次、退避与取消。"),
        "android15-edge-to-edge" to set("让列表可滚入透明手势栏，底部安全区应放在哪里？", "LazyColumn(...) ", "列表 contentPadding；固定裁掉父容器底部；忽略安全区", 0, "contentPadding 保护首尾项目，滚动时仍可绘入系统栏区域。", "补上读取输入法底部 Insets 的类型。", "WindowInsets.___", "ime", "不要再给已经消费同一 Insets 的父子同时补相同留白。"),
        "release-build-r8-ci" to set("R8 profile 包不可调试，主要用于什么？", "isDebuggable = false", "真实性能采样；作为正式签名；代替所有功能测试", 0, "调试开销会影响性能测量；签名与测试覆盖是独立问题。", "补上构建变体的调试开关值。", "isDebuggable = ___ // profile", "false", "本 App profile 使用 debug 签名但不可调试，两者互不等价。"),
        "project-filter" to set("仅看交互实验和未学习同时开启，应该怎样筛选？", "interactiveOnly = true; unlearnedOnly = true", "任意满足即可；取两个条件交集；只按标题", 1, "条件用 AND 相交；关闭条件视为 true，而不是过滤掉全部。", "补上条件相交运算符。", "isInteractive ___ !isLearned", "&&", "HomeViewModel 的每个启用条件都必须满足。"),
        "project-state" to set("点击重建 Activity 后哪一个计数器应恢复？", "remember / rememberSaveable", "仅 remember；仅 rememberSaveable；都永久保存到磁盘", 1, "前者只存在当前组合；后者通过保存实例状态恢复，非永久业务存储。", "补上真正重建当前 Activity 的调用。", "activity.___()", "recreate", "重建不是重新绘制；本课程的临时状态会随之重置。"),
        "project-keys" to set("编辑卡片文字后反转列表，使用索引 key 有什么风险？", "key(index) { rememberSaveable { ... } }", "草稿跟位置串行；必定崩溃；会自动写入 Room", 0, "位置相同的组合会复用原有局部状态，草稿可能附到另一课程。", "补上稳定标识。", "key(lesson.___) { Editor(lesson) }", "id", "稳定、唯一且可保存的 key 让局部状态跟随实体。"),
        "project-sql" to set("返回已学数量应使用哪个聚合？", "courses(id, title, learned)", "COUNT(*) WHERE learned=1；ORDER BY；DROP TABLE", 0, "先 WHERE 筛选，再 COUNT 聚合；此工作台运行真正的 SQLite 查询。", "补上按 ID 从大到小排序的关键字。", "ORDER BY id ___", "DESC|desc", "DESC 降序；ASC 升序。"),
        "project-navigation" to set("栈为目录→列表→详情，返回一次后停在哪里？", "[目录, 列表, 详情]", "目录；列表；退出应用", 1, "本实验移除栈顶详情，保留上一级列表；根栈不继续弹出。", "补上移除最后一个元素的不可变 List 操作。", "entries = entries.___(1)", "dropLast", "实际导航还需要处理可保存路由、双栏及系统返回契约。"),
        "project-search" to set("输入很快时为什么旧的本地搜索不会覆盖新的结果？", "LaunchedEffect(query) { delay(350); filter(query) }", "旧任务被取消；所有结果都可靠主线程顺序；依靠随机延迟", 0, "LaunchedEffect 键变化会取消旧任务。记录日志可以观察取消与完成。", "补上本 App 搜索索引构建方法。", "\"${'$'}{lesson.title} ${'$'}{lesson.summary}\".___()", "lowercase", "查询也要做同样规范化，才能进行一致匹配。"),
        "project-cache" to set("首次加载失败，没有缓存时应显示什么？", "请求失败 / cache == null", "空白冒充成功；错误和重试入口；伪造缓存", 1, "首次失败与有缓存的失败应区分；数据新鲜度应透明。", "补上成功响应码。", "if (status == ___) cache = body", "200", "本实验使用可控的本地响应情境，不发送真实 HTTP 请求。"),
        "project-room" to set("用户做错后再次答对，训练记录应如何变化？", "attempts=1, solved=false → 再提交正确答案", "次数归零；attempts=2 且 solved=true；覆盖学习笔记", 1, "训练独立于手动已学标记和笔记；已通过保持，最近一次正确性另存。", "补上记录训练尝试的 DAO 方法名。", "trainingDao.___(lessonId, exerciseId, answer, correct)", "record", "record 在同一 Room 事务中读取旧次数并 upsert 新记录。"),
    )
}
