package com.example.androidlab.lesson

import com.example.androidlab.model.DemoType
import com.example.androidlab.model.Difficulty
import com.example.androidlab.model.Lesson
import com.example.androidlab.model.LessonCategory

object LessonCatalog {
    val all: List<Lesson> = listOf(
        Lesson(
            id = "activity-lifecycle",
            title = "Activity 生命周期",
            category = LessonCategory.BASICS,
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
        ),
        Lesson(
            id = "compose-basics",
            title = "Compose 基础",
            category = LessonCategory.UI,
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
        ),
        Lesson(
            id = "xml-recyclerview",
            title = "XML RecyclerView 列表",
            category = LessonCategory.UI,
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
            category = LessonCategory.UI,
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
        ),
    )
}
