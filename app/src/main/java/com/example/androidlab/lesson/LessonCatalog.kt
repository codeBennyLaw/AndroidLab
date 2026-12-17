package com.example.androidlab.lesson

import com.example.androidlab.model.DemoType
import com.example.androidlab.model.Difficulty
import com.example.androidlab.model.Lesson
import com.example.androidlab.model.LessonCategory

object LessonCatalog {
    val all: List<Lesson> = (listOf(
        Lesson(
            id = "kotlin-basics",
            title = "Kotlin 入门：变量、函数与集合",
            category = LessonCategory.KOTLIN,
            technologies = listOf("val / var", "函数", "List", "filter"),
            difficulty = Difficulty.BEGINNER,
            summary = "从不可变变量开始，用函数和集合处理一组数据。",
            objective = "读懂基础 Kotlin 表达式，知道何时使用 val、函数和集合操作。",
            prerequisites = "无需 Android 经验；先熟悉键盘输入和简单的数学表达式。",
            apis = listOf("val", "var", "fun", "List", "filter", "map"),
            steps = listOf(
                "输入几项用逗号分隔的分数，观察空格如何被清理。",
                "查看过滤后的及格分数和平均值。",
                "对照下面的代码，找出每一步返回的新集合。",
            ),
            codeNotes = listOf(
                "val 表示变量引用不可重新赋值，是默认选择；只有确实需要改写引用时才用 var。",
                "函数用 fun 声明，参数和返回值写出类型后，调用关系更容易读懂。",
                "filter 和 map 会生成新集合，不会原地改写原始列表。",
            ),
            faq = listOf(
                "val 修饰的集合一定不能改吗？" to "val 不允许把变量重新指向另一个对象；集合本身是否可变还取决于它的类型。",
                "为什么优先用不可变 List？" to "不可变接口能减少意外改动，让数据变化通过明确的返回值表达。",
            ),
            exercises = listOf("把及格线改为 80 分。", "用 map 把每个分数转换成带等级的文字。"),
            sourceHint = "lesson/LessonCatalog.kt 与 lesson/LessonDemoPanels.kt",
            demoType = DemoType.KOTLIN_BASICS,
            estimatedMinutes = 15,
            codeExample = """val scores = input.split(",").mapNotNull { it.trim().toIntOrNull() }
val passed = scores.filter { it >= 60 }
val average = passed.average()""",
        ),
        Lesson(
            id = "kotlin-null-safety",
            title = "Kotlin 空安全：可空类型与默认值",
            category = LessonCategory.KOTLIN,
            technologies = listOf("String?", "?.", "?:", "let"),
            difficulty = Difficulty.BEGINNER,
            summary = "用可空类型、安全调用和 Elvis 运算符处理缺失输入。",
            objective = "理解 Kotlin 如何在编译期提醒空值风险，并用明确的默认分支处理它。",
            prerequisites = "完成 Kotlin 入门课程，知道变量和条件表达式。",
            apis = listOf("nullable type", "safe call", "Elvis operator", "let"),
            steps = listOf(
                "留空输入框，观察程序选择的默认称呼。",
                "输入名字并去掉前后空格，观察安全调用结果。",
                "检查示例中的问号分别表示可空类型还是安全访问。",
            ),
            codeNotes = listOf(
                "String? 明确表示变量可能没有值；普通 String 则不能直接接收 null。",
                "?. 只有在左侧不为 null 时才访问后续属性或调用函数。",
                "?: 为空值提供默认结果，避免用 !! 把崩溃风险推迟到运行时。",
            ),
            faq = listOf(
                "什么时候用 !!？" to "业务代码通常应避免 !!；先判断、转换或提供默认值，只有不变量已被可靠保证时才考虑强制断言。",
                "空字符串和 null 一样吗？" to "不一样。空字符串仍然是一个 String；示例会先把空白输入转换成 null，再走默认分支。",
            ),
            exercises = listOf("让输入的名字最多显示 12 个字符。", "分别用 if 和 ?: 写出同一条默认逻辑。"),
            sourceHint = "lesson/LessonCatalog.kt 与 lesson/LessonDemoPanels.kt",
            demoType = DemoType.KOTLIN_BASICS,
            estimatedMinutes = 12,
            codeExample = """val name: String? = input.trim().takeIf { it.isNotEmpty() }
val greeting = name?.let { "你好，${'$'}it" } ?: "你好，Android 学习者""".trimIndent(),
        ),
        Lesson(
            id = "android-components",
            title = "Android 组件：Activity 与显式 Intent",
            category = LessonCategory.ANDROID,
            technologies = listOf("Activity", "Intent", "Manifest"),
            difficulty = Difficulty.BEGINNER,
            summary = "从应用入口进入另一个 Activity，观察组件声明和页面跳转。",
            objective = "理解 Activity 的职责、显式 Intent 的目标，以及 Manifest 声明如何参与启动。",
            prerequisites = "完成 Kotlin 入门，知道类和对象的基本概念。",
            apis = listOf("Activity", "Intent", "AndroidManifest.xml", "startActivity"),
            steps = listOf(
                "点击按钮打开独立的 XML 列表 Activity。",
                "使用系统返回操作回到课程详情。",
                "查看 Manifest 中的 Activity 声明，并定位 startActivity 调用。",
            ),
            codeNotes = listOf(
                "Activity 是 Android 管理的应用组件，负责承载一个界面入口。",
                "显式 Intent 直接指定目标 Activity，适合应用内部明确的页面跳转。",
                "非 Launcher Activity 在 Manifest 中设为 exported=false，避免被其他应用直接启动。",
            ),
            faq = listOf(
                "为什么页面不能直接 new Activity？" to "Activity 生命周期和实例由系统管理，应通过 Intent 请求系统启动目标组件。",
                "Intent 一定会离开当前应用吗？" to "不会。显式 Intent 可以启动本应用内的组件；隐式 Intent 则根据 action 等信息匹配处理者。",
            ),
            exercises = listOf("为实验页增加一个返回首页按钮。", "用 Intent extra 传入标题并在目标页读取。"),
            sourceHint = "MainActivity.kt、AndroidManifest.xml 与 demo/xmlviews/RecyclerViewDemoActivity.kt",
            demoType = DemoType.ANDROID_COMPONENTS,
            estimatedMinutes = 12,
            codeExample = """val intent = Intent(this, RecyclerViewDemoActivity::class.java)
startActivity(intent)""",
        ),
        Lesson(
            id = "activity-lifecycle",
            title = "Activity 生命周期",
            category = LessonCategory.ANDROID,
            technologies = listOf("Activity", "Room", "Logcat"),
            difficulty = Difficulty.BEGINNER,
            summary = "把 Activity 的生命周期回调记录下来，观察旋转和后台切换。",
            objective = "理解 onCreate 到 onDestroy 的调用顺序，以及配置变化为什么会导致 Activity 重建。",
            prerequisites = "知道 Activity 是 Android 中承载界面的组件。",
            apis = listOf("ComponentActivity", "Lifecycle", "Room", "StateFlow"),
            steps = listOf(
                "进入本页，先观察当前已经发生的生命周期事件。",
                "旋转屏幕或将应用切到后台，再回到应用。",
                "对照事件顺序思考哪些阶段适合初始化和释放资源。",
            ),
            codeNotes = listOf(
                "MainActivity 在回调中写入 Room，页面通过 Flow 自动收到新的事件。",
                "列表只展示最近 50 条记录，清空操作会删除本地实验日志。",
                "Android 15 仍然遵循同一套生命周期规则，但系统可能因资源压力提前销毁后台 Activity。",
            ),
            faq = listOf(
                "为什么旋转会出现 onDestroy？" to "旋转改变了配置，系统通常会销毁旧 Activity 并创建新实例。",
                "onStop 和 onDestroy 一定都会出现吗？" to "正常离开页面通常会出现，但进程被直接终止时不保证收到最后回调。",
            ),
            exercises = listOf("为每条事件增加页面可见时间。", "比较旋转前后的 savedInstanceState。"),
            sourceHint = "MainActivity.kt、data/local/ 与 LifecycleDemoPanel",
            demoType = DemoType.LIFECYCLE,
            estimatedMinutes = 15,
            codeExample = """override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent { AndroidLabApp(repository) }
}""",
        ),
        Lesson(
            id = "compose-basics",
            title = "Compose 基础",
            category = LessonCategory.COMPOSE,
            technologies = listOf("Text", "Button", "LazyColumn", "State"),
            difficulty = Difficulty.BEGINNER,
            summary = "用状态驱动一个计数器和可编辑的学习清单。",
            objective = "通过一个小实验理解 Composable、rememberSaveable 和重组。",
            prerequisites = "会读 Kotlin 函数和基本的集合操作。",
            apis = listOf("@Composable", "rememberSaveable", "mutableStateOf", "LazyColumn"),
            steps = listOf(
                "点击加减按钮，观察数字由状态变化驱动。",
                "输入一个练习内容并加入清单。",
                "旋转屏幕，思考为什么计数和清单仍然存在。",
            ),
            codeNotes = listOf(
                "状态放在页面附近，事件通过 lambda 向上交给页面。",
                "rememberSaveable 可以在常见配置变化时保存可序列化的 UI 状态。",
                "LazyColumn 只组合当前需要显示的列表项，适合较长列表。",
            ),
            faq = listOf(
                "重组是不是重新创建整个页面？" to "重组是 Compose 重新执行受影响的 Composable，框架会跳过不需要更新的部分。",
            ),
            exercises = listOf("给清单增加完成勾选。", "把计数器状态移动到 ViewModel。"),
            sourceHint = "demo/compose/ComposeBasicsPanel.kt",
            demoType = DemoType.COMPOSE_BASICS,
            estimatedMinutes = 15,
            codeExample = """var count by rememberSaveable { mutableIntStateOf(0) }
Button(onClick = { count++ }) {
    Text("当前次数：${'$'}count")
}""",
        ),
        Lesson(
            id = "xml-recyclerview",
            title = "XML RecyclerView 列表",
            category = LessonCategory.VIEWS,
            technologies = listOf("XML", "RecyclerView", "ViewHolder"),
            difficulty = Difficulty.BEGINNER,
            summary = "使用 XML 布局和 Adapter 完成添加、删除与点击列表项。",
            objective = "看到 RecyclerView 如何复用子 View，并理解 Adapter 与 ViewHolder 的职责。",
            prerequisites = "知道 XML 布局文件描述 View 层级。",
            apis = listOf("RecyclerView", "Adapter", "ViewHolder", "ViewBinding 思路"),
            steps = listOf(
                "打开 XML 列表实验，添加几条学习内容。",
                "点击一行观察选中反馈，再删除其中一项。",
                "滚动列表，结合代码查看 ViewHolder 的复用过程。",
            ),
            codeNotes = listOf(
                "列表项布局由 item_recycler_demo.xml 描述，Activity 通过 setContentView 加载页面。",
                "Adapter 负责把数据绑定到 ViewHolder，删除后调用 notifyItemRemoved 更新界面。",
                "Compose 中的 LazyColumn 负责了更多列表更新工作，但复用思想仍然相通。",
            ),
            faq = listOf(
                "为什么不用在每次滚动时创建 View？" to "RecyclerView 会回收离开屏幕的 ViewHolder，减少创建和布局成本。",
            ),
            exercises = listOf("增加拖动排序。", "把列表数据迁移到 ViewModel 并保存到 Room。"),
            sourceHint = "demo/xmlviews/RecyclerViewDemoActivity.kt 与 res/layout/",
            demoType = DemoType.XML_RECYCLERVIEW,
        ),
        Lesson(
            id = "xml-compose-comparison",
            title = "XML 与 Compose 对比",
            category = LessonCategory.COMPOSE,
            technologies = listOf("XML View", "Compose", "状态管理"),
            difficulty = Difficulty.INTERMEDIATE,
            summary = "用同一个小任务对比两种 UI 技术的布局和状态表达方式。",
            objective = "建立 View 系统与 Compose 的对应关系，知道什么时候应该优先选择哪种写法。",
            prerequisites = "完成 Compose 基础或 XML RecyclerView 其中一个实验。",
            apis = listOf("setContentView", "setContent", "TextView", "Text", "LazyColumn"),
            steps = listOf(
                "先在 Compose 预览中编辑标题和列表。",
                "再打开 XML RecyclerView 实验观察 ViewHolder 版本。",
                "比较状态保存、布局描述和点击事件的代码位置。",
            ),
            codeNotes = listOf(
                "XML 通过布局文件描述 View 树，事件通常在 Activity 或 Fragment 中绑定。",
                "Compose 通过 Kotlin 函数描述 UI，状态改变后由框架重新执行受影响部分。",
                "两种技术可以在同一个应用中共存，AndroidView 和 ComposeView 可以作为桥接。",
            ),
            faq = listOf(
                "项目必须二选一吗？" to "不必。旧页面可以保留 XML，新页面可以使用 Compose，迁移应按真实收益推进。",
            ),
            exercises = listOf("给 XML 版本增加空状态。", "用 AndroidView 把 RecyclerView 嵌入 Compose 页面。"),
            sourceHint = "lesson/LessonDetailScreen.kt 与 demo/xmlviews/",
            demoType = DemoType.XML_COMPOSE_COMPARISON,
            estimatedMinutes = 12,
            codeExample = """setContentView(R.layout.activity_recycler_view_demo)
setContent {
    RecyclerViewDemoScreen()
}""",
        ),
        Lesson(
            id = "viewmodel-stateflow",
            title = "ViewModel 与 StateFlow：让状态跨越旋转",
            category = LessonCategory.ARCHITECTURE,
            technologies = listOf("ViewModel", "StateFlow", "collectAsStateWithLifecycle"),
            difficulty = Difficulty.INTERMEDIATE,
            summary = "把计数状态移出 Composable，并观察配置变化后的状态保留。",
            objective = "区分短暂 UI 状态和页面状态，理解 ViewModel、StateFlow 与生命周期感知收集的关系。",
            prerequisites = "完成 Compose 基础，理解可变状态会触发界面更新。",
            apis = listOf("ViewModel", "MutableStateFlow", "StateFlow", "viewModelScope"),
            steps = listOf(
                "点击加减按钮，观察 StateFlow 值变化后数字立即更新。",
                "旋转设备或重建 Activity，再观察 ViewModel 中的值。",
                "比较页面局部 remember 状态和 ViewModel 持有状态的生命周期。",
            ),
            codeNotes = listOf(
                "ViewModel 不保存 Activity、View 或 Context，适合持有页面状态与业务操作。",
                "MutableStateFlow 由 ViewModel 更新，UI 只读取只读 StateFlow。",
                "collectAsStateWithLifecycle 会随页面生命周期启停收集，减少不可见时的无用工作。",
            ),
            faq = listOf(
                "ViewModel 能防止进程被杀后数据丢失吗？" to "不能。ViewModel 跨配置变化保留；进程重建需要 SavedStateHandle 或持久化存储。",
                "为什么不把 MutableStateFlow 暴露给 UI？" to "只读 StateFlow 限制状态修改入口，避免界面绕过 ViewModel 直接改变业务状态。",
            ),
            exercises = listOf("增加重置按钮。", "把计数器改成带上限的步进器并为边界编写测试。"),
            sourceHint = "demo/compose/StateFlowCounterViewModel.kt 与 lesson/LessonDemoPanels.kt",
            demoType = DemoType.VIEWMODEL_STATEFLOW,
            estimatedMinutes = 20,
            codeExample = """private val _count = MutableStateFlow(0)
val count: StateFlow<Int> = _count.asStateFlow()

fun increment() { _count.update { it + 1 } }""",
        ),
        Lesson(
            id = "mvvm-data-flow",
            title = "MVVM 数据流：从点击到 SQLite",
            category = LessonCategory.ARCHITECTURE,
            technologies = listOf("UI State", "ViewModel", "Repository", "Room"),
            difficulty = Difficulty.INTERMEDIATE,
            summary = "沿着一次学习进度变更，追踪界面、ViewModel、Repository 和 Room 的职责。",
            objective = "用单向数据流组织界面事件和持久状态，避免 UI 直接操作数据库。",
            prerequisites = "了解 Composable、ViewModel 和 Kotlin Flow。",
            apis = listOf("StateFlow", "viewModelScope", "Repository", "Room DAO", "Flow"),
            steps = listOf(
                "点击下方按钮切换当前课程的学习状态。",
                "观察 ViewModel 发出操作、Repository 写入数据库、Room Flow 更新界面。",
                "打开 Room 课程，继续观察数据库的增删查操作。",
            ),
            codeNotes = listOf(
                "UI 把用户动作转换成事件，不知道数据库表和 SQL 的细节。",
                "ViewModel 协调页面状态与操作，并用 viewModelScope 管理协程。",
                "Repository 隔离数据来源；Room 的 Flow 在表变化后通知观察者。",
            ),
            faq = listOf(
                "为什么 UI 不直接调用 DAO？" to "直接依赖数据库会让页面难以测试，也会把存储实现泄漏到界面层。",
                "Repository 一定要包装每个 DAO 吗？" to "小应用可保持精简；当数据来源或业务规则需要隔离时再增加清晰的边界。",
            ),
            exercises = listOf("在学习状态旁记录更新时间。", "为切换状态写一个 ViewModel 单元测试。"),
            sourceHint = "home/HomeViewModel.kt、data/LearningRepository.kt 与 data/local/",
            demoType = DemoType.MVVM_DATA_FLOW,
            estimatedMinutes = 18,
            codeExample = """Button(onClick = { viewModel.toggleLearned(id, isLearned) })

viewModelScope.launch {
    repository.setLessonCompleted(id, !isLearned)
}""",
        ),
        Lesson(
            id = "room-sqlite",
            title = "Room 与 SQLite：本地记录的增删查",
            category = LessonCategory.DATA,
            technologies = listOf("Entity", "DAO", "Room", "SQLite"),
            difficulty = Difficulty.INTERMEDIATE,
            summary = "添加和删除一条本地实验笔记，观察 Room 如何把实体映射到 SQLite 表。",
            objective = "理解 Entity、DAO、Database、Repository 的职责，并知道 Room 最终使用 SQLite 保存数据。",
            prerequisites = "理解 Kotlin data class、接口和协程基础。",
            apis = listOf("@Entity", "@Dao", "@Query", "RoomDatabase", "Migration"),
            steps = listOf(
                "添加一条实验笔记，观察列表由数据库 Flow 更新。",
                "删除笔记并重新打开页面，确认数据库状态已变化。",
                "查看 Entity、DAO 和 1→2 数据库迁移代码。",
            ),
            codeNotes = listOf(
                "Entity 描述表和列；DAO 用注解声明 SQL 查询与写入，不需要手写 Cursor。",
                "Room 在编译期检查查询与实体映射，运行时通过 SQLite 执行读写。",
                "结构变化时增加数据库版本和 Migration，避免用户升级后旧数据与新表结构不一致。",
            ),
            faq = listOf(
                "Room 是另一种数据库吗？" to "Room 是 SQLite 之上的 Android 持久化库，帮助定义结构、查询和编译期检查。",
                "为什么写入要放在协程中？" to "数据库读写可能耗时，挂起函数让调用方切换线程而不阻塞主线程。",
            ),
            exercises = listOf("为笔记增加分类列并编写迁移。", "按更新时间倒序排列并增加关键词查询。"),
            sourceHint = "data/local/LabNoteEntity.kt、LabNoteDao.kt 与 AndroidLabDatabase.kt",
            demoType = DemoType.ROOM_SQLITE,
            estimatedMinutes = 25,
            codeExample = """@Entity(tableName = "lab_notes")
data class LabNoteEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val text: String)

@Query("SELECT * FROM lab_notes ORDER BY id DESC")
fun observeAll(): Flow<List<LabNoteEntity>>""",
        ),
        Lesson(
            id = "coroutine-cancellation",
            title = "协程：挂起、进度与取消",
            category = LessonCategory.CONCURRENCY,
            technologies = listOf("CoroutineScope", "Job", "delay", "Cancellation"),
            difficulty = Difficulty.INTERMEDIATE,
            summary = "启动一个可取消的异步任务，观察取消如何沿协程结构传播。",
            objective = "理解挂起函数不会阻塞主线程，以及取消协程是协作式而非强制终止线程。",
            prerequisites = "会读 Kotlin 函数和基本的状态变量。",
            apis = listOf("CoroutineScope", "launch", "Job", "delay", "CancellationException"),
            steps = listOf(
                "启动演示任务，观察每个阶段的进度。",
                "完成前按取消，查看 finally 清理状态。",
                "再次运行并等待结束，比较成功与取消路径。",
            ),
            codeNotes = listOf(
                "CoroutineScope 决定任务的生命周期；Compose 的 rememberCoroutineScope 适合响应当前界面事件。",
                "delay 会挂起协程，不会像 Thread.sleep 一样占住主线程。",
                "取消通过检查协作点传播；finally 适合释放资源或更新收尾状态。",
            ),
            faq = listOf(
                "取消任务会立刻杀死线程吗？" to "不会。协程检查取消状态并在挂起点响应；阻塞式工作需要改用可取消 API 或正确切换调度器。",
                "为什么 catch 后还要重新抛出取消异常？" to "吞掉 CancellationException 会破坏结构化并发，让调用方误以为任务正常完成。",
            ),
            exercises = listOf("给任务增加重试次数。", "把进度更新间隔改为 500 毫秒并记录耗时。"),
            sourceHint = "lesson/CoroutineCancellationPanel.kt",
            demoType = DemoType.COROUTINE_CANCELLATION,
            estimatedMinutes = 18,
            codeExample = """val job = scope.launch {
    try {
        repeat(5) { step ->
            delay(300)
            showProgress(step + 1)
        }
    } finally {
        markFinished()
    }
}""",
        ),
        Lesson(
            id = "android15-edge-to-edge",
            title = "Android 15：边到边与 WindowInsets",
            category = LessonCategory.PLATFORM,
            technologies = listOf("API 35", "WindowInsets", "safeDrawing", "enableEdgeToEdge"),
            difficulty = Difficulty.INTERMEDIATE,
            summary = "在系统栏下绘制内容，再切换安全区域内边距，观察 Insets 如何避让。",
            objective = "理解 target API 35 的边到边窗口行为，并用 WindowInsets 保护重要内容。",
            prerequisites = "会使用 Compose Column、Modifier 和 dp。",
            apis = listOf("WindowInsets", "WindowInsets.safeDrawing", "windowInsetsPadding", "enableEdgeToEdge"),
            steps = listOf(
                "打开独立边到边实验，观察背景延伸到状态栏与导航栏。",
                "切换安全区域留白，比较正文位置和系统栏区域。",
                "记录顶部、底部 Insets 值，并尝试旋转屏幕。",
            ),
            codeNotes = listOf(
                "Android 15 上面向 API 35 的应用进入边到边布局，不能假设系统栏区域会自动留空。",
                "WindowInsets 提供系统栏等遮挡区域的尺寸；safeDrawing 可用于保护交互内容。",
                "背景通常延伸到屏幕边缘，按钮和文字则按安全区域内边距布局。",
            ),
            faq = listOf(
                "加 statusBarsPadding 就够了吗？" to "页面还需要考虑导航栏、显示挖孔和输入法等场景；按内容选择合适的 Insets，不要重复消费。",
                "边到边是否只影响 Android 15？" to "API 35 的强制行为是本课重点；AndroidX 的 enableEdgeToEdge 可在更早版本采用一致布局方式。",
            ),
            exercises = listOf("让背景延伸到系统栏但保持按钮可见。", "分别观察竖屏、横屏和手势导航下的 Insets。"),
            sourceHint = "demo/platform/EdgeToEdgeDemoActivity.kt 与 lesson/LessonDemoPanels.kt",
            demoType = DemoType.EDGE_TO_EDGE,
            estimatedMinutes = 20,
            codeExample = """enableEdgeToEdge()

Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
    Text("重要内容避开系统栏")
}""",
        ),
        Lesson(
            id = "notification-permission",
            title = "通知：运行时权限与通知渠道",
            category = LessonCategory.PLATFORM,
            technologies = listOf("POST_NOTIFICATIONS", "NotificationChannel", "NotificationManager"),
            difficulty = Difficulty.INTERMEDIATE,
            summary = "在 Android 13+ 请求通知权限，创建渠道并发送一条本地通知。",
            objective = "分清通知运行时权限、通知渠道和单条通知，按 Android 版本执行正确流程。",
            prerequisites = "了解 Activity、Manifest 权限和 Intent。",
            apis = listOf("POST_NOTIFICATIONS", "ActivityResultContracts", "NotificationChannel", "NotificationCompat"),
            steps = listOf(
                "查看当前通知授权状态。",
                "在需要时发起系统权限请求。",
                "创建通知渠道并发送实验通知，随后到系统设置观察渠道。",
            ),
            codeNotes = listOf(
                "Android 13（API 33）及以上的通知权限由用户在运行时决定。",
                "Android 8（API 26）及以上每条通知都属于一个渠道，用户可独立调整渠道行为。",
                "应在用户理解用途后再请求权限；拒绝后保留页面功能并解释如何在设置中恢复。",
            ),
            faq = listOf(
                "拿到权限后为什么还要建渠道？" to "运行时权限决定应用能否发通知；渠道决定该类通知的名称、重要性和系统设置入口。",
                "Android 12 也需要请求 POST_NOTIFICATIONS 吗？" to "运行时通知权限流程从 API 33 开始，较早版本不显示这项权限弹窗。",
            ),
            exercises = listOf("增加一个低重要性渠道并比较通知表现。", "拒绝权限后引导用户打开应用通知设置。"),
            sourceHint = "AndroidManifest.xml 与 lesson/NotificationLessonPanel.kt",
            demoType = DemoType.NOTIFICATION,
            estimatedMinutes = 18,
            codeExample = """if (Build.VERSION.SDK_INT >= 33) {
    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
}

notificationManager.createNotificationChannel(channel)""",
        ),
    ) + GuidedLessonCatalog.lessons + FoundationLessonCatalog.lessons + AdvancedLessonCatalog.lessons + ProjectLessonCatalog.lessons).sortedWith(
        compareBy<Lesson>({ it.category.ordinal }, { if (it.isInteractive) 0 else 1 }),
    )
}
