"""Build reviewed offline lesson assets and resolve anchors against this checkout.

The recipes below are authored teaching content, not generated from titles/FAQs.
Run after changing a bundled source file; quality tests reject stale anchors.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / 'app/src/main/java/com/example/androidlab'
ASSETS = ROOT / 'app/src/main/assets/curriculum'

# id ~ stage ~ engine ~ mode ~ scenario ~ bad ~ good ~ explanation ~ mechanism
RECIPES = r'''
kotlin-basics~language~logic~collections~成绩列表包含 59、60、90。产品要求保留及格成绩后翻倍展示，改用 map 过滤却让人数不对。先区分“选择元素”和“变换元素”，再观察每一步新集合。~scores.map { it >= 60 }~scores.filter { it >= 60 }.map { it * 2 }~map 保留元素个数并改变类型；filter 才按谓词保留原元素。>= 包含恰好 60 的边界。~解析整数>按及格线过滤>把每项翻倍>返回新列表
kotlin-null-safety~language~logic~nullable~欢迎页接收外部可空昵称；空串、空白与 null 是三种输入。直接 !! 会崩溃，单纯 Elvis 又不会处理空白。先规范化，再决定默认称呼。~val name = raw!!.trim()~val name = raw?.trim()?.takeIf { it.isNotEmpty() } ?: "同学"~安全调用跳过 null；takeIf 把不符合非空规则的字符串转为 null，Elvis 才走默认分支。~接收可空输入>安全 trim>空白转 null>提供默认值
kotlin-types-collections~language~logic~collections~课程标签来自多个目录，重复标签导致筛选栏重复。需要去重后排序，同时保证源数据不被修改。区分 List 接口、MutableList 与集合转换的返回值。~val tags = original.sorted().also { original.clear() }~val tags = original.distinct().sorted()~distinct 按相等性去重，sorted 返回排序副本；清空原集合会破坏其他观察者的数据。~读取原集合>按 equals 去重>返回排序副本>比较输入与输出
kotlin-oop~language~trace~state~网络页面曾用 loaded 和 error 两个布尔值表示状态，出现“加载中又成功又失败”的组合。用密封类型把允许的状态组合写进类型系统，让 when 覆盖所有分支。~data class Ui(val loading: Boolean, val failed: Boolean)~sealed interface UiState { data object Loading : UiState; data class Ready(val rows: List<Int>) : UiState; data class Failed(val reason: String) : UiState }~把互斥状态建模为互斥分支；每个分支只携带它需要的数据，避免不可能状态。~声明密封状态>创建 Loading>接收结果映射分支>穷尽处理 when
kotlin-generics~language~logic~collections~同一组列表操作要同时复用于课程 ID 与训练得分。把元素类型写死为 Int 会迫使复制代码；高阶函数把变化的规则作为参数传入。~fun firstMatch(items: List<Int>) = items.first { it > 0 }~fun <T> firstMatch(items: List<T>, test: (T) -> Boolean): T? = items.firstOrNull(test)~泛型保留类型约束；firstOrNull 明确表达不存在匹配项，调用者处理 null 而不是捕获越界异常。~声明类型参数>接收谓词>按规则查找>返回可空结果
java-interop~language~trace~nullable~Java 回调的字符串可能为 null，Kotlin 中平台类型不会自动证明非空。边界层先转成 String? 再校验，避免把第三方输入直接带入界面。~val title: String = javaResult.toString()~val title = javaResult?.toString()?.takeIf { it.isNotBlank() } ?: "未命名"~平台类型是互操作边界，不能依赖编译器替外部实现保证非空；默认值应符合业务语义。~收到外部值>转成可空类型>校验业务空值>输出稳定 UI 值
kotlin-functions-dsl~language~logic~collections~为每种过滤条件各写一遍循环会让筛选逻辑分叉。通过谓词和函数组合复用遍历过程，但不要让闭包偷偷修改共享列表。~items.filter { shared.add(it); true }~val selected = items.filter(predicate)~高阶函数让规则成为值；谓词应只决定当前元素是否保留，副作用会使重复执行得到不同结果。~接收函数参数>逐项调用谓词>收集命中元素>返回不可变接口
kotlin-testing-design~language~logic~collections~测试偶尔失败，因为函数读取全局可变筛选条件。把输入和规则显式传入，把结果作为返回值，才便于构造空集合、重复项和边界用例。~fun passed() = globalScores.filter { it >= globalLimit }~fun passed(scores: List<Int>, limit: Int) = scores.filter { it >= limit }~相同参数产生相同结果能隔离环境变化；测试还要覆盖空集与等于阈值，而不只测常见样例。~准备独立输入>调用纯转换>断言输出>检查原输入未变
compose-basics~ui~layout~modifier~给卡片加留白后发现背景没有覆盖留白，点击范围也与视觉不一致。Modifier 是有顺序的包装链，交换 padding 与 background 可以直接看出外层和内层的区别。~Modifier.padding(16.dp).background(color)~Modifier.background(color).padding(16.dp)~两种顺序都合法；如果需求是背景覆盖内边距，应把 background 放在 padding 外面。~父级给出约束>外层背景占位>内层 padding 缩减空间>内容测量并绘制
compose-state-effects~ui~recompose~state~计数器改变后界面没刷新，因为值只是普通变量。把状态存入 Compose State，副作用放到受 key 管理的 Effect；不要在组合体内直接写入读过的状态。~var count = 0~var count by remember { mutableIntStateOf(0) }~普通局部变量既不能触发重组，也会在再次组合时重置；remember 保存当前组合身份中的状态。~读取快照状态>注册读取依赖>事件更新状态>只使依赖范围失效
compose-layout-phases~ui~recompose~phases~一个移动色块让整块课程内容持续重组。问题不在动画是否开启，而在每帧位移值在哪个阶段读取。对比组合读取与 graphicsLayer 中延后读取。~val x = offset.value; Modifier.graphicsLayer { translationX = x }~Modifier.graphicsLayer { translationX = offset.value }~图层属性变化通常可以跳过组合与测量；减少组合次数不是帧率证明，绘制与 GPU 仍有成本。~组合建立 UI 树>测量尺寸>布局确定位置>绘制与图层更新
compose-lazy-performance~ui~recompose~keys~列表反转后输入框草稿跟着位置跑到另一门课。列表项必须用稳定的业务身份绑定状态；contentType 则帮助复用同类结构，两者承担不同职责。~items(rows) { row -> Text(row.title) }~items(rows, key = { it.id }, contentType = { "course" }) { row -> Text(row.title) }~稳定 key 标识哪一项，contentType 标识哪类布局；不得用每次生成的随机值或当前位置充当业务身份。~建立课程身份>按 key 关联状态>重排列表>复用同类布局
compose-material-motion~ui~layout~motion~按钮移动与透明度都套同一条弹簧，会让透明度过冲或反馈拖沓。空间属性和效果属性应分别选择合适规格，并允许动画被新目标打断。~val alpha by animateFloatAsState(target, spring())~val alpha by animateFloatAsState(target, MaterialTheme.motionScheme.fastEffectsSpec())~位移和形状使用空间动效；透明度等效果优先使用效果动效，并为几何与颜色值遵守合法范围。~选择目标状态>配置阻尼和刚度>从当前值重新定向>在目标处稳定
custom-drawing-animation-gestures~ui~layout~drawing~绘制调试边框时每次 draw 都创建大量对象，滑动时出现额外分配。先把尺寸相关资源缓存，再在绘制阶段读取动画值；触摸坐标需要与绘制坐标一致。~Modifier.drawBehind { val path = Path(); drawPath(path, color) }~Modifier.drawWithCache { val path = Path(); onDrawBehind { drawPath(path, color) } }~drawWithCache 按尺寸和所读状态重建缓存；不要把频繁动画值读到缓存创建部分而使缓存逐帧失效。~接收绘制尺寸>创建可复用资源>绘制当前状态>局部失效重画
view-layout-events~ui~system~touch~内层控件明明收到 DOWN，MOVE 却被父容器拿走。触摸分发是一条可被父级拦截的事件链；拦截开始时子控件会收到 CANCEL。~override fun onInterceptTouchEvent(e: MotionEvent) = true~override fun onInterceptTouchEvent(e: MotionEvent) = interceptMoves && e.actionMasked == MotionEvent.ACTION_MOVE~始终拦截会让子 View 无法处理手势；只有明确的滚动意图才应接管，并处理手势终止。~父级 dispatch>父级判断拦截>子级 dispatch 与 onTouch>父级接管发出 CANCEL
view-custom~ui~system~touch~自定义按钮能绘制却无法完成拖动，因为 onTouchEvent 在 DOWN 返回 false。事件消费决定后续序列是否继续派发，绘制和触摸是两条相关但独立的路径。~override fun onTouchEvent(e: MotionEvent) = false~override fun onTouchEvent(e: MotionEvent): Boolean { if (e.actionMasked == MotionEvent.ACTION_UP) performClick(); return true }~可点击自定义 View 应通过 performClick 暴露点击语义；消费 DOWN 后仍需正确处理 UP 与 CANCEL。~收到 ACTION_DOWN>决定消费序列>处理 MOVE 更新>UP 或 CANCEL 清理
xml-recyclerview~ui~system~touch~父容器滚动和 RecyclerView 项目点击互相干扰。先观察真实父子分发，理解 Adapter 数据更新与布局请求都应留在主线程，再讨论嵌套滚动。~Thread { adapter.notifyDataSetChanged() }.start()~runOnUiThread { adapter.notifyDataSetChanged() }~已挂载 View 与 Adapter 的 UI 更新在主线程执行；耗时数据计算移到后台，结果返回主线程后再提交。~后台准备数据>回到 UI 线程>提交列表变化>布局并处理触摸
xml-compose-comparison~ui~system~touch~迁移 XML 页面时把 View 当成普通可变对象从后台更新，造成不一致。Compose 与 View 共享主线程 UI 契约，但更新入口与状态管理方式不同。~scope.launch(Dispatchers.IO) { textView.text = title }~scope.launch { val title = withContext(Dispatchers.IO) { loadTitle() }; textView.text = title }~只把加载工作切换到 IO；已挂载控件的写操作回到 Main，Compose 的 AndroidView.update 也用于同步 UI 状态。~状态源发生变化>UI 线程接收>更新 View 或重组>绘制当前界面
viewmodel-stateflow~architecture~trace~state~旋转后计数还在，杀进程后却丢失。ViewModel 存活范围是配置重建，不是磁盘持久化；StateFlow 的相等值还会被合并。~state.value = state.value.apply { count++ }~state.value = state.value.copy(count = state.value.count + 1)~原地改同一个可变对象会破坏相等性与观察契约；通过不可变新快照表达变化，持久需求另用 Room 或 SavedStateHandle。~事件进入 ViewModel>产生新快照>StateFlow 合并相等值>界面按生命周期收集
mvvm-data-flow~architecture~trace~udf~列表把课程标为已学，详情却显示未学，因为各页面各存一份状态。让写入经过仓库，界面都从 Room 观察流读取最终值。~cardLearned = true; detailLearned = false~viewModelScope.launch { repository.setLessonCompleted(id, true) }~UI 发事件，ViewModel 协调，仓库写入，数据库流回到 UI；持久数据的事实来源只有一处。~UI 发送事件>仓库写入 Room>查询流发出新值>页面渲染同一快照
navigation-state~architecture~trace~navigation~平板右侧切换多门课后，返回要逐门退回。并列目录中的同级选择通常应替换详情，而不是累积手机式层级历史。~stack.add(LessonRoute(id))~if (dual && stack.lastOrNull() is LessonRoute) stack[stack.lastIndex] = LessonRoute(id) else stack.add(LessonRoute(id))~页面选择和进入子级不是同一导航语义；宽屏替换当前详情可避免无意义历史增长。~判断窗口窗格>判断同级选择>替换或压栈>让场景策略展示页面
compose-navigation-adaptive~architecture~layout~constraints~折叠展开时只把字体变大，仍是被拉长的手机单栏。布局应按当前可用窗口选择导航与窗格；窗口状态变化不应销毁课程草稿。~val columns = if (isTabletDevice) 2 else 1~val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())~设备类别不能代表分屏后的可用空间；使用当前窗口信息驱动场景布局，保存业务身份与草稿。~读取当前窗口>计算场景指令>分配目录与详情>恢复课程状态
predictive-back-navigation~architecture~trace~navigation~AndroidLab 曾覆盖 Navigation 3 的预测返回转场，但真实设备侧滑仍不跟手。清除自定义转场，让系统返回事件和 NavDisplay 默认转场协作，并保留正确的取消与完成语义。~predictivePopTransitionSpec = customTransform~NavDisplay(sceneState = scenes, navigationEventState = navigation)~NavigationBackHandler 把系统返回事件接入 Navigation 3；NavDisplay 默认转场负责预览，取消不改栈，完成时才弹出一层。~启用系统返回回调>把事件交给 Navigation 3>取消时保留当前路由>完成时弹出一层
project-state~architecture~system~lifecycle~填写草稿后旋转手机，普通 remember 的值重置。先区分重组、Activity 重建、进程恢复和磁盘持久化，再选择状态保存层级。~var draft by remember { mutableStateOf("") }~var draft by rememberSaveable { mutableStateOf("") }~rememberSaveable 适合可保存的小型 UI 状态；大量业务数据应写 Room，不把整个对象图塞入 Bundle。~记住小型 UI 状态>触发 Activity 重建>从保存状态恢复>验证业务数据来源
project-filter~architecture~logic~collections~连续输入 XML 时旧筛选结果覆盖了新输入。文本编辑状态必须同步更新；耗时目录计算可以异步，但不能反向覆盖用户正在编辑的值。~TextField(uiState.query, onQueryChange)~val query by viewModel.queryInput.collectAsStateWithLifecycle()~输入框读取即时 query，目录使用后台筛选结果；同一状态名不等于相同更新时间。~更新 SavedStateHandle>立即回显输入>后台执行筛选>发布匹配结果
project-keys~architecture~recompose~keys~给三项课程分别输入备注后反转顺序，备注跟着行号移动。观察位置身份与业务身份对保存状态的影响，避免将列表索引误当作稳定 key。~itemsIndexed(rows, key = { index, _ -> index }) { _, row -> Row(row) }~items(rows, key = { it.id }, contentType = { "course" }) { row -> Row(row) }~索引会随着插入与重排变化，业务 ID 才表达同一条记录；不同控件类型另外使用 contentType 区分。~创建三项身份>给每项填写草稿>反转显示顺序>按身份恢复草稿
coroutine-cancellation~async~trace~cancel~课程搜索已离开页面，旧任务仍更新结果。协程取消是协作契约；挂起点与主动检查共同让任务停下来，清理放在 finally。~catch (e: Exception) { showError(e) }~catch (e: CancellationException) { throw e }~吞掉 CancellationException 会把正常取消当作业务错误；CPU 循环还需要 ensureActive 或其他协作检查。~父任务启动>子任务挂起>取消向子级传播>finally 释放资源
flow-operators~async~trace~flow~用户把查询从 Room 改为 Compose，慢请求 Room 最后完成覆盖了新结果。需要 latest 操作取消旧查询，而不是只对输入做 debounce。~queries.collect { query -> results = search(query) }~queries.collectLatest { query -> results = search(query) }~debounce 减少发起次数，latest 负责新请求到来时取消旧 action；底层工作仍须支持协作取消。~接收查询>取消上一个 action>执行最新查询>发布当前查询结果
flow-combine-lab~async~trace~flow~标签变化时列表没刷新，因为只在搜索词改变时计算结果。combine 保留每个上游的最近值，任一上游更新都能重算组合状态。~query.map { filter(it, category.value) }~combine(query, category) { text, kind -> filter(text, kind) }~直接读取另一个 Flow.value 不会为它建立流订阅；combine 才把两个变化源都接进数据流。~等待上游首值>保存每路最新值>任一路更新>组合生成新状态
coroutine-errors~async~trace~cancel~一个可选日志任务失败，却把同屏主查询一起取消。先明确任务是否必须共同成功，再选择 coroutineScope 或 supervisorScope，并分别处理失败。~coroutineScope { launch { optionalLog() }; loadRequired() }~supervisorScope { launch { runCatching { optionalLog() } }; loadRequired() }~supervisorScope 只隔离子任务失败传播，不会自动处理异常；不能把取消异常吞进通用 runCatching 后继续正常工作。~建立父子关系>启动独立子任务>处理失败边界>等待必需任务完成
project-search~async~fault~search~查询刚输入就连续改变，任务取消日志和正常结果混在一起。把每次输入视为一个新任务，观察真实 delay、取消与 finally 的执行顺序。~LaunchedEffect(Unit) { search(query) }~LaunchedEffect(query) { delay(350); search(query) }~Effect 的 key 决定任务何时重启；Unit 会忽略后续查询变化。delay 模拟等待而不阻塞 UI 线程。~输入产生新 key>取消旧 Effect>等待去抖窗口>提交最后一次结果
concurrency-advanced~async~fault~concurrency~两个按钮同时触发认证刷新，产生两份令牌请求。把“检查已有结果与执行刷新”放进同一互斥区，并在获得锁后再次检查。~if (tokenExpired) refreshToken()~mutex.withLock { if (tokenExpired) refreshToken() }~只在锁外检查仍会让等待者重复刷新；Mutex 挂起等待者而不阻塞线程，但不要无界扩大临界区。~并发请求到达>等待互斥区>锁内再次检查>复用本轮刷新结果
sql-fundamentals~data~sql~query~课程页要求按阶段统计未学课程，直接 COUNT 全表把已学也算进来。先过滤行，再分组聚合，最后筛选聚合后的阶段；用多组数据验证边界。~SELECT stage_id,COUNT(*) FROM courses GROUP BY stage_id~SELECT stage_id,COUNT(*) FROM courses WHERE learned=0 GROUP BY stage_id~WHERE 筛选原始行；HAVING 筛选分组结果。COUNT(*) 计行数，COUNT(nullableColumn) 不计 NULL。~FROM 形成行集>WHERE 过滤未学>GROUP BY 聚合>HAVING 筛选组
sql-relations-transactions~data~sql~transaction~课程和训练尝试一对多 JOIN 后，课程数量被放大。先确定结果的粒度，再决定 COUNT(DISTINCT) 或先聚合；多步修改还需要明确事务边界。~SELECT COUNT(*) FROM courses c JOIN attempts a ON a.course_id=c.id~SELECT COUNT(DISTINCT c.id) FROM courses c JOIN attempts a ON a.course_id=c.id~一门课程的多次尝试会复制 JOIN 行。事务保证一组写入共同提交或回滚，但不会自动修正统计粒度。~主外键关联>识别一对多展开>按业务粒度聚合>提交或回滚写入
room-sqlite~data~sql~query~笔记保存成功后列表要手动刷新，因为页面只执行一次查询。让 Room DAO 返回 Flow，写入完成后观察流重新计算，再按生命周期收集。~suspend fun all(): List<LabNoteEntity>~fun observeAll(): Flow<List<LabNoteEntity>>~一次性查询适合快照，Flow 查询适合随表变化更新的 UI；DAO 挂起写入不需要额外包主线程阻塞等待。~定义实体与主键>DAO 写入笔记>表失效触发查询>观察流更新 UI
room-migrations~data~sql~transaction~应用更新后数据库版本变了，旧笔记不能丢。迁移必须从旧结构增量变更到新结构，并让字段类型、可空性与 Room 实体一致。~fallbackToDestructiveMigration()~addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)~破坏性重建不适用于需要保留的学习数据；从实际已发布或测试旧版本构造数据库验证迁移。~打开旧版数据库>执行逐级迁移>Room 校验新结构>读取原有数据
project-sql~data~sql~index~阶段筛选随着课程变多越来越慢。给外键列建索引后用 EXPLAIN QUERY PLAN 检查计划；索引命中与否取决于查询形状，不能只看“建过索引”。~SELECT * FROM courses WHERE stage_id + 0 = 1~SELECT * FROM courses WHERE stage_id = 1~对索引列包表达式可能使普通列索引无法作为查找条件；观察 SEARCH 与 SCAN，并同时核对返回结果。~准备关联样例>执行未命中查询>直接约束索引列>比较查询计划
project-room~data~sql~transaction~两次训练并发提交都读到旧次数 0，最终只写成 1。读旧值、累加、合并已通过状态和 upsert 必须作为同一个事务操作。~val old = find(id); upsert(old.copy(attempts = old.attempts + 1))~@Transaction open suspend fun record() { val old = find(id); upsert(next(old)) }~联合主键限定一课一题；事务串联读改写，曾经通过与最近结果是不同字段，后续答错不抹去通关历史。~用联合主键读旧值>累加尝试次数>合并曾通过状态>事务 upsert
networking-offline-first~network~fault~cache~断网后列表清空，明明本机已有课程。离线优先把本地存储作为读取事实来源，网络只负责同步；旧内容必须标明同步状态。~catch (e: IOException) { rows = emptyList() }~catch (e: IOException) { syncError = e.message }~可用内容与同步状态分开建模；不把失败伪装成成功，也不把公开缓存策略直接套到跨账户私有数据。~读取本地缓存>发起同步>事务更新本地>呈现同步状态
http-errors-cache~network~fault~cache~接口返回 304，却没有任何本地实体可复用。HTTP 状态是协议语义，不是只按 2xx 与其他分支粗分；缓存需要绑定对应资源和验证器。~if (status == 304) showSuccess(body)~if (status == 304 && cached != null) show(cached) else requestFullBody()~304 不携带新实体；401 需要认证决策，503 可按预算退避，断网与协议错误也应区分。~识别响应状态>检查匹配缓存>处理认证或重试>输出可解释状态
paging-lists~network~fault~paging~加载下一页时两次点击发出相同请求，重复行挤满列表。分页需要以查询条件和代次隔离请求，按稳定 ID 合并，并在刷新时废弃旧代次结果。~rows = rows + nextPage~rows = (rows + nextPage).distinctBy { it.id }~去重只处理行身份；完整分页还需 nextKey、结束边界和 generation，不能用列表长度代替服务端游标。~确定查询代次>读取下一页 key>去重合并行>更新结束边界
workmanager-background~network~fault~background~用户要求“有 Wi-Fi 且充电时上传”，直接启动协程在退后台后不可靠。持久后台任务要表达约束、幂等与重试预算，不能承诺准点执行。~while (true) { upload(); delay(1000) }~OneTimeWorkRequestBuilder<UploadWorker>().setConstraints(constraints).build()~WorkManager 适用于可延期且需持久执行的任务；本实验用本地调度模型检查约束，不实际注册后台作业。~提交唯一任务>等待工作约束>执行幂等上传>按预算退避重试
project-cache~network~fault~cache~已有公开课程缓存时遇到 500，应保留内容并反馈同步失败；首次请求就失败则显示错误空态。两种状态不能共用一个“加载失败”页面。~if (failed) body = null~if (failed) state = State(cachedBody, syncError)~内容可用性与新鲜度相互独立；304 无缓存不是命中，认证失败需要避免泄露受保护缓存。~判断是否有缓存>注入响应故障>选择内容与提示>清缓存复测首次失败
background-transfer~network~fault~background~网络切换时重复启动同一个上传，重试生成两份记录。后台传输需要唯一工作身份与幂等请求，进度持久化到可恢复的位置。~enqueue(newUploadEveryClick())~enqueueUniqueWork(uploadId, ExistingWorkPolicy.KEEP, request)~本地唯一任务避免重复调度，服务端幂等键解决请求可能已成功但响应丢失；两层边界都需要设计。~生成唯一业务 ID>等待约束满足>记录可恢复进度>按幂等规则重试
android15-edge-to-edge~platform~system~insets~开启边到边后按钮被导航栏或键盘挡住。系统栏透明并不意味着内容自动安全；对照设备真实 Insets，区分视觉透底与交互避让。~Column(Modifier.fillMaxSize()) { BottomButton() }~Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) { BottomButton() }~Insets 是窗口当前状态；键盘、刘海、导航方式和横屏都会改变它。避免父子重复应用同一留白。~系统派发 Insets>换算 px 与 dp>给交互区应用留白>消费已处理 Insets
accessibility-i18n~platform~system~environment~字体调到两倍后按钮文字被裁掉，RTL 下箭头方向还错。先用局部环境复现，再用语义标签、足够触摸尺寸和逻辑方向布局修正。~Modifier.height(32.dp)~Modifier.heightIn(min = 48.dp)~固定小高度会裁切大字体；触摸尺寸与视觉尺寸要区分，装饰图标应避免重复播报。~覆盖字体与方向>观察布局约束>检查触摸与语义>恢复系统环境
permissions-photo-picker~platform~system~photo~只需选择一张图片却请求全量相册权限，增加授权阻力。通过系统 Photo Picker 获得用户明确选择的 URI，取消结果也属于正常流程。~requestPermissions(arrayOf(READ_MEDIA_IMAGES), 1)~picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))~选择单张媒体优先走系统选择器；URI 访问范围由授权决定，不能把 URI 当作可随意读取的文件路径。~启动系统选图>用户选择或取消>接收所选 URI>在授权范围内使用
saf-files-sharing~platform~system~files~学习笔记要导出再读回，不应索要整个存储空间权限。SAF 让用户选择文档目标，通过 ContentResolver 访问并关闭流。~File(uri.path!!).readText()~resolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }~content URI 不是文件系统路径；处理取消、读写失败和大小上限，并把文件 I/O 放到 IO 调度器。~用户选择文档>获得 content URI>后台打开并关闭流>更新 UI 结果
location-sensors~platform~system~sensors~传感器波形在退到后台后仍持续刷新，浪费电量。监听注册与注销必须对称，跟随可见生命周期；模拟器或设备缺传感器也要正确显示。~manager.registerListener(listener, sensor, rate)~awaitClose { manager.unregisterListener(listener) }~注册成功后要在离开可见生命周期时注销；callbackFlow 配合生命周期收集把资源所有权绑定到观察者。~检查传感器是否存在>STARTED 注册监听>接收物理读数>停止收集注销监听
notification-permission~platform~system~notification~通知渠道建好了却没收到通知，原因可能是权限拒绝或渠道被用户关闭。权限与渠道是两层控制，不能把调用 notify 当作已经展示。~manager.notify(id, notification)~if (notificationsAllowed) manager.notify(id, notification)~在 Android 15 上要考虑通知运行时权限及渠道状态；在用户理解用途后请求授权，拒绝后仍可继续学习。~检查运行时权限>创建或读取渠道>用户触发通知>检查系统设置结果
activity-lifecycle~platform~system~lifecycle~旋转屏幕触发销毁与重建，开发者误以为应用退出。根据事件顺序区分暂时失焦、不可见和实例销毁，持久化不依赖单个 onDestroy。~override fun onDestroy() { saveAllBusinessData() }~fun onUserEdit(value: String) { viewModel.saveDraft(value) }~进程终止时 onDestroy 不保证调用；关键数据随业务事件保存，UI 状态用对应的可保存机制。~onCreate 建立实例>onStart 与 onResume>onPause 与 onStop>重建或进程终止
android-components~platform~system~lifecycle~把 Activity 引用放进单例后旧界面无法释放。先识别组件生命周期和 Context 范围，再选择由应用级对象持有的数据与资源。~object Store { lateinit var activity: Activity }~class Store(private val context: Context) { val app = context.applicationContext }~需要应用资源的长期对象使用 applicationContext；需要 UI 主题或窗口的操作仍由当前 Activity 执行。~创建组件实例>附着窗口与资源>组件进入后台>释放实例相关引用
testing-viewmodel-compose~engineering~logic~collections~只测试一个正确样例让过滤边界错误混进发布。先从需求提取规格，再覆盖空集、相等边界、重复和负值，允许不同实现通过相同结果断言。~assertEquals(listOf(180), passed(listOf(59,90)))~assertEquals(listOf(120,180), passed(listOf(59,60,90)))~测试验证业务契约而非复制实现；参考结果不能由被测函数本身计算，否则同一个错误会互相印证。~提取可观察契约>构造独立用例>运行被测逻辑>比较结果并定位边界
testing-doubles~engineering~fault~cache~测试依赖真实断网和服务器 503，结果随环境漂移。用可控传输替身注入响应，同时保留真实并发、取消和数据转换路径。~val api = ProductionApi()~val api = FakeApi(status = 503, latencyMs = 300)~替身控制外部边界，不替代被测策略；仿真通过不能证明真实 TLS、服务端或系统调度行为。~注入可控依赖>设置故障条件>运行真实策略>断言可观察结果
'''

SOURCES = {
    'logic': ('curriculum/LogicSandbox.kt', 'fun execute', '管道解析与逐步执行在此发生；每个操作都受支持语法与数量上限约束。'),
    'trace': ('home/HomeViewModel.kt', 'private val results', '只让查询条件和必要的学习标记驱动筛选；界面输入另走即时状态。'),
    'layout': ('curriculum/LearningEngines.kt', 'internal fun LayoutEngine', '实验直接组合真实 Modifier；状态变化会驱动当前设备上的测量与绘制。'),
    'recompose': ('curriculum/LearningEngines.kt', 'private fun RecompositionProbe', 'SideEffect 在成功提交组合后计数；图层 lambda 内读取状态可延后失效阶段。'),
    'sql': ('curriculum/RelationalWorkspace.kt', 'fun execute', '查询运行在隔离关系库；取消信号传给 SQLite，事务只修改实验样例。'),
    'system': ('curriculum/DeviceEngine.kt', 'internal fun DeviceEngine', 'Insets 来自当前窗口，px 按当前 density 换算；系统选择器使用 Activity Result。'),
    'fault': ('curriculum/FaultEngine.kt', 'suspend fun request', '响应在本地控制，delay、取消和互斥等待仍由真实协程执行。'),
}
OVERRIDES = {
    'kotlin-basics': ('curriculum/KotlinWorkshop.kt', 'fun passedScores', '解析、过滤与转换各产生一份中间结果；边界包含等于及格线，乘法检查整数溢出。'),
    'kotlin-null-safety': ('curriculum/KotlinWorkshop.kt', 'fun normalizedName', '安全调用、业务空白过滤与 Elvis 分支按顺序组成一个完整的昵称规范化函数。'),
    'kotlin-types-collections': ('curriculum/KotlinWorkshop.kt', 'fun uniqueSorted', '去重后排序产生新结果；显式检查原输入未被破坏。'),
    'kotlin-oop': ('curriculum/KotlinWorkshop.kt', 'sealed interface LoadState', '密封状态把互斥场景编码到类型中，when 为每个合法分支给出显示结果。'),
    'kotlin-generics': ('curriculum/KotlinWorkshop.kt', 'fun <T> firstMatch', '泛型让同一遍历逻辑保留元素类型；谓词描述规则，未命中通过 T? 返回。'),
    'kotlin-functions-dsl': ('curriculum/KotlinWorkshop.kt', 'fun <T> firstMatch', '高阶函数接受谓词，遍历过程复用而条件由调用方提供。'),
    'kotlin-testing-design': ('curriculum/KotlinWorkshop.kt', 'fun passedScores', '输入与阈值显式传参，函数不读取全局状态，便于为边界建立独立断言。'),
    'java-interop': ('curriculum/DeviceEngine.kt', 'val sensor = manager.getDefaultSensor', 'Android Java API 可能返回 null；先建立可空边界并判空，再注册依赖这个对象的监听。'),
    'accessibility-i18n': ('curriculum/SemanticsLab.kt', 'internal fun SemanticsViewport', '独立 ComposeView 中读取真实节点，合并策略影响语义层级；布局、触摸边界与可读标签分别观察。'),
    'coroutine-cancellation': ('lesson/LessonDemoPanels.kt', 'fun CoroutineCancellationPanel', '真实实验启动和取消 Job，挂起等待不会阻塞 UI 线程，任务结束时清理运行状态。'),
    'project-search': ('lesson/ProjectLabPanels.kt', 'private fun SearchCancellationLab', '查询作为 LaunchedEffect 的键，更新后取消旧延迟任务；日志区分正常完成与清理。'),
    'viewmodel-stateflow': ('home/HomeViewModel.kt', 'val learnedLessonIds', 'Flow 映射后按相等性去重，stateIn 将持久状态暴露给界面；初值来自启动快照。'),
    'mvvm-data-flow': ('data/LearningRepository.kt', 'override suspend fun setLessonCompleted', 'Repository 只写入 Room；各页面随后通过同一查询流获得持久结果。'),
    'navigation-state': ('navigation/AppNavGraph.kt', 'onOpenLesson =', '宽屏同级选择替换当前详情；窄屏进入新课程则压栈，避免重复添加同一路由。'),
    'compose-navigation-adaptive': ('navigation/AppNavGraph.kt', 'val strategy =', '设置页临时采用单窗格；同一个场景策略负责目录与详情的窗口适配。'),
    'predictive-back-navigation': ('navigation/AppNavGraph.kt', 'NavDisplay(', 'NavDisplay 接收 NavigationEventState 并使用库默认转场；NavigationBackHandler 连接系统返回事件。'),
    'compose-material-motion': ('core/ui/AppMotion.kt', 'object LabMotion', '空间与效果使用独立规格；关闭动画时返回即时规格。'),
    'project-state': ('lesson/ProjectLabPanels.kt', 'private fun RestorationLab', '同一次真实 Activity 重建中对比 remember 与 rememberSaveable 的不同存活范围。'),
    'project-filter': ('home/HomeViewModel.kt', 'val queryInput', 'queryInput 直接暴露 SavedStateHandle 中的即时值，不等待后台筛选计算。'),
    'project-keys': ('home/LessonLibrary.kt', 'items(state.lessons', '课程列表使用业务 ID 和内容类型表达身份与布局复用。'),
    'flow-combine-lab': ('demo/compose/FlowCombineViewModel.kt', 'class FlowCombineViewModel', 'combine 把每一路最新筛选状态组织成输出，UI 不需要手动同步多个副本。'),
    'room-sqlite': ('data/local/LabNoteDao.kt', 'interface LabNoteDao', 'DAO 返回 Flow 观察笔记，挂起写入和删除交给 Room 调度。'),
    'room-migrations': ('data/local/AndroidLabDatabase.kt', 'val MIGRATION_3_4', '通过 ALTER TABLE 添加可空关联列，已有笔记不需要被删除或伪造课程身份。'),
    'project-room': ('data/local/TrainingDao.kt', '@Transaction', 'record 的查旧值和 upsert 同属事务；通过状态累积，最近结果独立记录。'),
    'project-cache': ('lesson/OfflineCache.kt', 'data class OfflineCache', '模型分离缓存正文与反馈；失败时根据是否有缓存选择空态或旧内容。'),
    'saf-files-sharing': ('curriculum/DeviceEngine.kt', 'private fun DocumentSandbox', '系统文档 URI 通过 ContentResolver 访问，真实文件读写放在 IO 调度器。'),
    'location-sensors': ('curriculum/DeviceEngine.kt', 'private fun SensorSandbox', 'callbackFlow 在开始收集时注册，awaitClose 注销；生命周期控制上游收集。'),
}

ENGINE_BOUNDARY = {
    'logic': ('输入空集合或大整数时结果异常', '观察每步集合输出，并测试空输入与整数溢出', '没有先定义空集合语义，或计算超出 Int 范围', '用边界用例定位操作；保留整数溢出错误而不是静默截断'),
    'trace': ('观察到的真实回调与模型推演不完全一致', '对照步骤卡的前提，再读取真实组件日志', '把简化的教学顺序当作所有设备与所有生命周期路径的保证', '按当前实例、线程与父子任务边界定位；模型仅用于解释已列出的路径'),
    'layout': ('大字体或小窗口下内容溢出', '切换字号、测量尺寸和父级约束，比较 dp 与 px', '固定尺寸与父约束不兼容，或把逻辑尺寸当作物理像素', '按可用空间设置约束，并保证交互目标最小尺寸'),
    'recompose': ('重组次数少了但滚动仍掉帧', '对照绘制成本与设备帧时间，避免只读次数', '把重组次数误当帧率，忽略布局、绘制与 GPU', '先缩小高频状态读取范围，再在优化构建上测量实际帧时间'),
    'sql': ('看起来正确的查询换一组数据就失败', '检查结果粒度、重复行、空结果与 HAVING 条件', '把固定样例的输出硬编码成答案，或误解 JOIN 放大行数', '在三组关系数据上比较结果集，保留等价 SQL 的自由写法'),
    'system': ('系统选择器取消、设备无传感器或 Insets 为零', '读取实际设备能力与返回值，不把取消当作崩溃', '假设所有设备都有同一能力或每次操作都返回非空', '以真实能力为依据呈现状态，按生命周期释放监听和流'),
    'fault': ('重试让失败请求持续堆积', '阅读时间轴中的请求编号、等待时间与取消记录', '没有重试预算、幂等身份或取消边界', '限制重试次数，按指数退避并让新代次或页面退出取消旧任务'),
}

BUG_EXAMPLES = {
    'kotlin-basics': ('''fun passed(input: List<Int>): List<Int> {
    val snapshot = input.toList()
    val limit = 60
    val selected = snapshot.map { it >= limit }
    val doubled = selected.map { it * 2 }
    check(snapshot == input)
    return doubled
}''', '    val selected = snapshot.filter { it >= limit }', 4),
    'kotlin-null-safety': ('''fun displayName(input: String?): String {
    val raw = input
    val normalized = raw?.trim()
    val display = normalized ?: "同学"
    check(display.isNotBlank())
    return display
}
val example = displayName("   ")''', '    val display = normalized?.takeIf { it.isNotEmpty() } ?: "同学"', 4),
    'compose-basics': ('''@Composable fun Tile() {
    val color = MaterialTheme.colorScheme.primaryContainer
    // 需求：背景覆盖 16dp 内边距。
    val style = Modifier.padding(16.dp).background(color)
    Box(style) {
        Text("课程")
    }
}''', '    val style = Modifier.background(color).padding(16.dp)', 4),
    'compose-state-effects': ('''@Composable fun Counter() {
    val label = "练习次数"
    // 点击后应触发重组，重新组合时保留当前值。
    var count = 0
    Button(onClick = { count++ }) {
        Text("$label $count")
    }
}''', '    var count by remember { mutableIntStateOf(0) }', 4),
    'compose-layout-phases': ('''@Composable fun Moving(offset: State<Float>) {
    val size = 48.dp
    // 只移动图层，不让位移的每帧变化使组合失效。
    val motion = Modifier.graphicsLayer(translationX = offset.value)
    Box(Modifier.size(size).then(motion)) {
        Text("A")
    }
}''', '    val motion = Modifier.graphicsLayer { translationX = offset.value }', 4),
    'viewmodel-stateflow': ('''data class CounterUi(var count: Int)
class CounterModel : ViewModel() {
    val state = MutableStateFlow(CounterUi(0))
    fun increment() { state.value.count++ }
    fun reset() {
        state.value = CounterUi(0)
    }
}''', '    fun increment() { state.value = state.value.copy(count = state.value.count + 1) }', 4),
    'flow-operators': ('''suspend fun observe(queries: Flow<String>) {
    var rows = emptyList<String>()
    // 新查询应取消前一个仍在运行的 action。
    queries.collect { query ->
        delay(350)
        rows = search(query)
        render(rows)
    }
}''', '    queries.collectLatest { query ->', 4),
    'sql-fundamentals': ('''SELECT s.title, COUNT(*) AS pending
FROM stages s
JOIN courses c ON c.stage_id = s.id
WHERE c.learned = 1
GROUP BY s.id, s.title
HAVING COUNT(*) >= 2
ORDER BY s.title
-- 目标：统计每阶段的未学课程，只保留至少两门的阶段。''', 'WHERE c.learned = 0', 4),
    'project-room': ('''@Dao abstract class AttemptsDao {
    @Query("SELECT * FROM training_attempts WHERE lessonId=:lesson AND exerciseId=:question")
    abstract suspend fun find(lesson: String, question: String): TrainingAttempt?
    @Suppress("unused")
    open suspend fun record(lesson: String, question: String) {
        val old = find(lesson, question)
        upsert(nextAttempt(old))
    }
    @Upsert abstract suspend fun upsert(value: TrainingAttempt)
}''', '    @Transaction', 4),
    'networking-offline-first': ('''fun display(status: Int, cache: String?): Ui {
    return when (status) {
        200 -> Ui(body = "新目录", syncError = null)
        500 -> Ui(body = null, syncError = "服务失败")
        else -> Ui(body = cache, syncError = "同步失败")
    }
}
// Ui 的 body 表示可用内容，syncError 表示本次同步状态。''', '        500 -> Ui(body = cache, syncError = "服务失败")', 4),
    'activity-lifecycle': ('''class DraftModel(private val save: (String) -> Unit) {
    var draft = ""
    fun onEdit(text: String) {
        draft = text
    }
    fun onActivityDestroyed() { save(draft) }
}
// 需求：进程终止前不保证收到 onActivityDestroyed。''', '        draft = text; save(text)', 4),
    'predictive-back-navigation': ('''val navigation = rememberNavigationEventState(scenes)
NavDisplay(
    sceneState = scenes,
    navigationEventState = navigation,
    predictivePopTransitionSpec = customTransform,
)''', 'NavDisplay(sceneState = scenes, navigationEventState = navigation)', 5),
}

ASSEMBLY = {
    'logic': ['val scores = listOf(59, 60, 90)', 'val passed = scores.filter { it >= 60 }', 'val doubled = passed.map { it * 2 }', 'check(doubled == listOf(120, 180))'],
    'sql': ['BEGIN', 'UPDATE courses SET learned=1 WHERE id=1', 'SELECT learned FROM courses WHERE id=1', 'ROLLBACK'],
    'layout': ['@Composable fun Tile() {', '    val color = MaterialTheme.colorScheme.primaryContainer', '    Box(Modifier.background(color).padding(16.dp)) { Text("课程") }', '}'],
    'recompose': ['@Composable fun MovingTile() {', '    val offset = remember { mutableFloatStateOf(0f) }', '    Box(Modifier.size(48.dp).graphicsLayer { translationX = offset.floatValue })', '}'],
    'system': ['@Composable fun PhotoButton() {', '    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> println(uri) }', '    Button({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text("选图") }', '}'],
    'trace': ['val state = MutableStateFlow(0)', 'val collector = scope.launch { state.collect { render(it) } }', 'state.value = 1', 'collector.cancel()'],
    'fault': ['val mutex = Mutex()', 'var refreshed = false', 'suspend fun refreshOnce() = mutex.withLock { if (!refreshed) { refresh(); refreshed = true } }', 'coroutineScope { repeat(2) { launch { refreshOnce() } } }'],
}
ASSEMBLY_SPECIAL = {
    'kotlin-null-safety': ['val input: String? = "  "', 'val trimmed = input?.trim()', 'val name = trimmed?.takeIf { it.isNotEmpty() } ?: "同学"', 'check(name == "同学")'],
    'kotlin-types-collections': ['val input = listOf(3, 1, 3)', 'val unique = input.distinct()', 'val result = unique.sorted()', 'check(result == listOf(1, 3))'],
    'coroutine-cancellation': ['val job = scope.launch {', '    try { delay(1000) }', '    finally { releaseOwnedResource() }', '}\njob.cancelAndJoin()'],
    'room-migrations': ['val migration = object : Migration(3, 4) {', '    override fun migrate(db: SupportSQLiteDatabase) {', '        db.execSQL("ALTER TABLE lab_notes ADD COLUMN lessonId TEXT")', '    }\n}'],
    'project-room': ['@Transaction\nopen suspend fun record(id: String) {', '    val previous = find(id)', '    upsert(nextAttempt(previous))', '}'],
    'project-state': ['@Composable fun Draft() {', '    var text by rememberSaveable { mutableStateOf("") }', '    TextField(text, { text = it })', '}'],
    'location-sensors': ['val readings = callbackFlow {', '    manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)', '    awaitClose { manager.unregisterListener(listener) }', '}.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)'],
    'predictive-back-navigation': ['val stack = rememberNavBackStack(HomeRoute)', 'val pop = { if (stack.size > 1) stack.removeLastOrNull(); Unit }', 'val scenes = rememberSceneState(entries, listOf(strategy), onBack = pop)', 'val navigation = rememberNavigationEventState(scenes)\nNavigationBackHandler(scenes, navigation, onBackCompleted = pop)\nNavDisplay(sceneState = scenes, navigationEventState = navigation)'],
}

DEEP_DETAILS = {
    'kotlin-basics': [
        '输入并不是立即可用的整数集合。split 先得到字符串，再用 trim 去除空白，用 toIntOrNull 表达转换失败。mapNotNull 会丢弃失败项；如果产品要求报错，就应保留错误位置，而不是静默跳过。本实验明确输入格式，所有中间集合都会展示。',
        'filter 为每个元素执行返回 Boolean 的谓词。59>=60 为 false，60 与 90 为 true，所以结果是 [60,90]。它不修改 scores，也不把元素变成布尔值。边界条件的等号必须来自需求，而不能凭习惯省略。',
        'map 接收每个保留下来的整数并产生新值，因此 [60,90] 经乘二得到 [120,180]。链式调用按从左到右依赖前一步结果。输入、过滤结果和输出同时保留，便于定位哪一步偏离规格。',
        '验收不只运行一个样例：空集合应输出空集合；重复的 60 应输出重复的 120；负值要被过滤。整数乘法越界会明确报错。工作台是受限管道执行器，展示与 Kotlin 集合操作对应的规则，不加载编译器或任意脚本。',
    ],
    'kotlin-null-safety': [
        'String? 表示引用可以没有值，空串则仍是一个合法 String。安全调用 ?. 只在接收者非 null 时执行；它不会自动过滤空字符串。先分别试 null、空白和普通昵称，写清三者的业务预期。',
        'trim 只清理首尾空白。对 null 使用 ?.trim() 仍得到 null，对全空白字符串则得到空串。后续 takeIf 检查清理后的字符串是否应作为有效昵称，避免把空白当成用户有意填写的名字。',
        'takeIf 的谓词返回 false 时产生 null，于是 Elvis 才能选择默认值。不要对空串直接使用 ?: 并期待它生效；也不要用 !! 取消编译器的保护，除非确实已经证明非空不变量。',
        '工作台让你修改真实输入，观察“原值→trim→takeIf→默认分支”的结果。判题同时覆盖空白、null 与首尾空白昵称，避免只背住 Elvis 的符号却没有理解分支触发条件。',
    ],
    'compose-layout-phases': [
        '组合执行可组合函数，建立“显示什么”的树，并跟踪读取了哪些快照状态。高频位移若在这里读取，这个可重启范围就会随每次变化失效。先保持界面结构不变，只改变数值，才能公平对比读取位置。',
        '测量接收父约束并决定尺寸。layout 阶段还会放置子节点；一次状态变化可能只需要重新放置，不一定需要重新组合。不要把“UI 更新”笼统地等同于“整页重组”。',
        '布局放置决定相对坐标；graphicsLayer 的平移可以在不改变布局占位的情况下移动像素。若业务需要其他元素随之重新排布，单纯图层平移并不能替代真正的布局变化。',
        '绘制与图层读取仍有真实成本。实验在 SideEffect 中记录成功提交的组合次数，避免在组合体内写可观察计数形成自激循环。次数差异只能证明此处的组合路径不同，不能证明达到某个设备帧率。',
    ],
    'project-room': [
        '训练表使用 lessonId 与 exerciseId 联合主键：同一课同一题只有一条累计记录，不同课程恰巧使用相同题目名也不会覆盖。查旧值必须在明确的记录身份下进行。',
        '两个并发提交如果都先读到 attempts=0，再各写成 1，就丢失一次计数。@Transaction 覆盖读与写的整个逻辑，避免把独立读操作和独立 upsert 误当成原子读改写。',
        'solved 表示是否曾通过，应采用 previous.solved || correct；lastCorrect 只代表最近这次。这样复习答错会进入错题巩固，但不会抹去历史通过记录。二者表达不同事实，不能共用一个布尔值。',
        'upsert 通过联合主键更新记录，事务失败时不留下半完成的计数。真实工程还要处理跨进程访问与数据库连接并发；事务中只做本地短工作，不等待用户输入或网络响应。',
    ],
    'predictive-back-navigation': [
        'Android 系统返回回调把手势交给应用；清单启用 android:enableOnBackInvokedCallback 后，AndroidX NavigationBackHandler 将其接入 Navigation 3。应用不需要另建一套手势进度状态。',
        'NavDisplay 同时接收场景状态与 rememberNavigationEventState，并用库默认转场显示返回预览。覆盖 predictivePopTransitionSpec 或自行改页面几何属性，会让应用承担另一套预览行为；本应用不再这样做。',
        '手势取消时导航库恢复当前场景，返回栈和学习步骤都保持原样。不在手势开始时调用 pop，也不需要补写一段“取消恢复”动画。',
        '手势完成后 NavigationBackHandler 调用 onBackCompleted，应用只弹出一层。根场景没有应用内返回目标时交由 Android 系统处理；内嵌实验页继续使用自己的局部工具栏返回。',
    ],
}

DEEP_DETAILS.update({
    'compose-basics': [
        '父布局先向子布局传下最小与最大约束，子布局选择满足约束的尺寸，再由父布局放置。Modifier 的每一层都可能改变交给内层的约束。size 是期望而不是绕过父级限制的通行证。',
        'background 在它所在那一层的范围绘制，不会自动追踪你心里认为的“卡片范围”。先 background 再 padding，留白属于背景内部；反过来，外层留白不被内层背景覆盖。',
        'padding 将可用空间向内缩减，再在最终尺寸中加回留白。分别观察实验外框、色块和内容，避免把布局占位、绘制区域与触摸区域当成同一件事。',
        '实际测量使用 px，业务布局常用 dp，字体使用 sp 并受用户字号影响。改变尺寸滑块后同步阅读代码，再交换 Modifier 顺序，描述肉眼可见的差别才算理解。',
    ],
    'compose-state-effects': [
        'Compose 观察的是快照状态读取，不是任意 Kotlin 变量。mutableStateOf 与原始类型 State 让运行时知道哪里依赖某个值；remember 则把状态对象绑定在当前组合身份中。',
        '组合可以被跳过、重启或丢弃，所以组合体内不能顺便发网络请求、写数据库或累计可观察计数。事件回调表达用户动作；LaunchedEffect 按 key 管理需要随界面存活的协程。',
        '状态变化只使依赖它的可重启范围失效，子函数仍可能被跳过。实验在成功提交后的 SideEffect 中增加非快照计数，避免为了观察重组而制造新的重组循环。',
        'remember 不跨 Activity 重建，rememberSaveable 适合小型可保存 UI 值，ViewModel 承担配置变化中的业务状态，Room 承担本地持久数据。根据期望存活范围选择工具，而不是把四者当成逐级“更高级”。',
    ],
    'viewmodel-stateflow': [
        '事件应携带用户意图，由 ViewModel 协调业务与状态。不要把 Activity、View 或当前窗口存进长期状态；数据模型与 UI 实例的生命周期不同。',
        'MutableStateFlow 使用 equals 合并相等值。给同一个对象改内部属性再原样赋回，可能无法让观察者识别变化；用不可变快照 copy 清晰表达新状态。',
        'stateIn 将冷流变成持有最近值的 StateFlow；SharingStarted 决定上游何时运行。WhileSubscribed 允许没有界面订阅时停止工作，后台任务则需要自己的生命周期所有者。',
        'ViewModel 可跨配置重建，但不能保证跨进程存活。SavedStateHandle 保存小型恢复参数，Room 保存持久事实。先重建页面，再真正终止进程恢复，观察二者的差别。',
    ],
    'flow-operators': [
        '输入首先是立即变化的编辑状态，用户每按一次键都应该及时回显。查询结果是稍后得到的派生状态，不能把旧结果携带的查询词写回输入框。',
        'debounce 等待一段时间没有新输入后才向下游发值，解决请求频率问题。它不会单独保证已经发出的旧请求不会晚到，必须明确旧任务的取消与结果代次策略。',
        'collectLatest 在上游发新值时取消上一次 action，再运行新 action。delay 和可取消挂起调用能配合停止；阻塞调用或吞掉 CancellationException 的代码可能破坏预期。',
        '把取消视为控制流，不要当作错误提示给用户。finally 用来清理资源；CPU 密集循环主动检查取消；若依赖本身不能取消，还需要在提交结果时核对当前查询身份。',
    ],
    'sql-fundamentals': [
        'FROM 与 JOIN 先建立参与计算的行集。stages 一行可以对应 courses 多行；继续 JOIN attempts 还可能再次放大。先说清“一行代表课程还是一次尝试”，再决定统计方法。',
        'WHERE 在分组前过滤课程，所以 learned=0 必须在这里限制。把它遗漏，之后 HAVING COUNT(*)>=2 只能筛阶段规模，无法自动恢复“未学”的业务含义。',
        'GROUP BY 将行按阶段聚合，COUNT(*) 计算每组的课程行数。选择阶段标题时同时按阶段 ID 与标题分组，避免依赖未被分组的任意一行值。',
        'HAVING 在聚合后筛选至少两门课的阶段。验收使用初始、部分已学与全部已学三组数据库，最后一组应返回空集。列别名和等价 JOIN 写法不会被当作答案错误。',
    ],
    'networking-offline-first': [
        '界面先订阅本地数据库，让可用内容尽快出现。数据是否存在与同步是否成功是两个维度；单一 loading/error 枚举往往无法表达“有旧数据且同步失败”。',
        '网络请求是同步机制，成功后把响应写入本地，再让数据库观察流更新 UI。直接同时维护网络列表与本地列表，会迫使每个页面自己决定哪个更可信。',
        '多表同步应在事务内发布一致数据，避免界面观察到半批更新。缓存必须区分公开数据与账户私有数据；退出登录或授权失效时，不能沿用公开目录示例的宽松策略。',
        '首次断网显示错误空态；有缓存断网显示旧内容和同步提示；304 需要匹配缓存才能复用。实验响应来自可控模型，真实协程负责延迟、取消与并发，不能据此宣称已经对接生产服务器。',
    ],
    'activity-lifecycle': [
        'onCreate 建立当前 Activity 实例和界面。配置变化通常会销毁旧实例并创建新实例，因此任何仅存在于旧实例字段里的草稿都可能消失。先用本页重建按钮观察，再对照保存策略。',
        'onStart 对应可见，onResume 对应进入前台交互。多窗口中可见与获得焦点不是同义词；不要把失去一次焦点就当作业务会话结束。',
        'onPause 与 onStop 适合缩减或停止由可见界面拥有的工作。传感器监听要成对注销，界面数据流按生命周期收集，不能让后台页面持续执行只为显示而存在的任务。',
        'onDestroy 不保证在进程被终止前调用，所以不要把持久化全部押在这里。重要数据随业务事件写入 Room；小型界面状态进入保存机制，重新创建时从对应所有者恢复。',
    ],
})

def anchor_for(ident, engine):
    path, symbol, note = OVERRIDES.get(ident, SOURCES[engine])
    lines = (SRC / path).read_text(encoding='utf-8-sig').splitlines()
    matching = [i for i, line in enumerate(lines) if symbol in line]
    if not matching:
        raise ValueError(f'{path}: missing symbol {symbol}')
    start = matching[0]
    end = min(len(lines), start + 30)
    # Include nearby context for short DAOs and small model files.
    if end - start < 15:
        start = max(0, end - 20)
    return dict(filePath=path, symbolName=symbol, startLine=start+1, endLine=end,
                annotations={str(matching[0]+1): note}), lines[start:end], note

def main():
    rows = [line.split('~') for line in RECIPES.strip().splitlines()]
    index = {}
    for position, row in enumerate(rows):
        ident, stage, engine, mode, why, wrong, right, explanation, sequence = row
        if ident in ('kotlin-testing-design', 'project-filter'):
            stage = 'engineering'
        if ident == 'room-migrations':
            mode = 'migration'
        if ident == 'project-room':
            mode = 'room-transaction'
        if ident == 'coroutine-errors':
            right = 'supervisorScope { launch { try { optionalLog() } catch (e: CancellationException) { throw e } catch (e: IOException) { log(e) } }; loadRequired() }'
        anchor, code, source_note = anchor_for(ident, engine)
        names = sequence.split('>')
        details = [
            f'前提：{why} 在“{names[0]}”先确认输入与当前环境，而不是直接尝试修改最后一行。',
            f'关键决策：{explanation} 当前应执行“{names[1]}”。',
            f'沿“{names[2]}”检查中间结果。对比反例 {wrong} 与推荐写法 {right}，确认数据、资源或页面身份在哪一步变化。',
            f'验收“{names[3]}”：回到实验修改边界条件，再用本课闯关检查结果。{source_note}',
        ]
        details = DEEP_DETAILS.get(ident, details)
        mechanism = [dict(title=name, detail=detail, state=f'{i+1}. {name} → '+('检查输入与前提' if i == 0 else explanation if i == 1 else right if i == 2 else '观察输出并验证边界'))
                     for i, (name, detail) in enumerate(zip(names, details))]
        bug_example = BUG_EXAMPLES.get(ident)
        bug_line = bug_example[2] if bug_example else 4
        bad_patch = bug_example[0].splitlines()[bug_line-1] if bug_example else wrong
        good_patch = bug_example[1] if bug_example else right
        patches = [bad_patch, good_patch, '删除相关逻辑，忽略这一状态']
        shift = position % 3
        patches = patches[shift:] + patches[:shift]
        patch_index = patches.index(good_patch)
        decisions = [wrong, right, '删除相关逻辑，忽略这一状态']
        decisions = decisions[shift:] + decisions[:shift]
        # The bug exercise requires BOTH selecting the erroneous statement and its patch.
        bug_code = '\n'.join([
            '// 当前页面的相关处理片段',
            '// 前提：调用者已提供本课需要的数据与作用域',
            'val phase = "handling"',
            wrong,
            '// 后续界面或状态观察依赖上面的处理结果',
            'val completedPhase = "observing"',
            '// 将处理结果交给对应 UI / 查询观察者',
            '// 现在找出与本课需求冲突的那一行',
        ])
        if bug_example:
            bug_code = bug_example[0]
        blocks = ASSEMBLY_SPECIAL.get(ident, ASSEMBLY[engine])
        # Stable shuffled presentation; the answer refers to block indices, not visible numbering.
        shuffled = [blocks[2], blocks[0], blocks[3], blocks[1]]
        order = ','.join(str(shuffled.index(block)) for block in blocks)
        challenges = [
            dict(id='deep-bug', kind='bug', prompt='点出错误语句所在行，再选择能满足本课需求的补丁。',
                 code=bug_code, options=patches, answer=f'{bug_line}:{patch_index}', explanation=explanation),
            dict(id='deep-assembly', kind='assembly', prompt=('拼出“开启事务→更新课程→观察未提交结果→回滚”的实验顺序。' if engine == 'sql' else '把代码积木拼成符合依赖与作用域的实现；省略的 import 与调用方由课程上下文提供。'),
                 options=shuffled, answer=order, explanation=' → '.join(names)+'。'+explanation),
            dict(id='deep-trace', kind='trace', prompt='推演本课正常路径：先处理输入，再完成边界与结果。',
                 options=list(reversed(names)), answer='3,2,1,0', explanation='每一步以之前建立的条件为前提。'+' → '.join(names)),
            dict(id='deep-decision', kind='decision', prompt=why+'\n应采用哪种方案？', options=decisions,
                 answer=str(decisions.index(right)), explanation=explanation),
        ]
        if engine in ('logic', 'sql'):
            spec = 'unique' if ident in ('kotlin-types-collections','kotlin-generics','kotlin-functions-dsl','kotlin-testing-design') else 'passed'
            reference = 'distinct | sorted' if spec == 'unique' else 'filter >= 60 | map * 2'
            if ident == 'kotlin-null-safety':
                spec = 'nullable'
                reference = 'trim | nonBlank | default 同学'
            if engine == 'sql':
                spec = 'sql'
                reference = 'SELECT s.title, COUNT(*) FROM stages s JOIN courses c ON c.stage_id=s.id WHERE c.learned=0 GROUP BY s.id,s.title HAVING COUNT(*)>=2 ORDER BY s.title'
            challenges[-1] = dict(id='deep-spec', kind='spec', prompt=('查询每个阶段的未学课程数量，只保留不少于 2 节的阶段，返回阶段标题与数量两列；空结果也必须正确。' if engine == 'sql' else '昵称先去首尾空白；null 或空白使用“同学”。支持 trim、nonBlank、default 同学，以 | 串联。' if spec == 'nullable' else '把整数去重后升序排列。' if spec == 'unique' else '保留 >=60 的整数，再把每项乘 2；不要丢失恰好 60 或重复值。'),
                options=[], answer=reference, explanation='按多组输入的真实结果判断，允许等价写法。', spec=spec)
        boundary = ENGINE_BOUNDARY[engine]
        payload = dict(id=ident, stage=stage, engine=engine, mode=mode, why=why, mechanism=mechanism,
            wrong=wrong, right=right, consequence=explanation, code=code,
            annotations={str(int(i)-anchor['startLine']+1): note for i,note in anchor['annotations'].items()},
            debugging=[dict(symptom=why.split('。')[0],clue='先复现反例，再逐步观察：'+' → '.join(names),cause=explanation,fix=right),
                       dict(zip(('symptom','clue','cause','fix'),boundary))],
            source=anchor, challenges=challenges, takeaway=[explanation, ' → '.join(names), source_note],
            input='59,60,90', program='filter >= 60 | map * 2', reading='https://developer.android.com/courses/android-basics-compose/course')
        out = ASSETS / stage / f'{ident}.json'
        out.parent.mkdir(parents=True,exist_ok=True)
        out.write_text(json.dumps(payload,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
        index[ident]=stage
    for stale in ASSETS.glob('*/*.json'):
        if stale.stem in index and stale.parent.name != index[stale.stem]:
            stale.unlink()
    mapping = ',\n'.join(f'        "{ident}" to "{stage}"' for ident,stage in index.items())
    ids = ', '.join('"'+name+'"' for name in ['deep-bug','deep-assembly','deep-trace'])
    specials = ', '.join('"'+row[0]+'"' for row in rows if row[2] in ('logic','sql'))
    (SRC/'curriculum/CoreIndex.kt').write_text('''package com.example.androidlab.curriculum

/** Generated tiny index; rich lesson content stays in lazily loaded JSON assets. */
object CoreIndex {
    val stageById = mapOf(
'''+mapping+'''
    )
    val ids: Set<String> = stageById.keys
    private val specLessons = setOf('''+specials+''')
    fun questionIds(id: String): Set<String> = if (id !in ids) emptySet() else
        setOf('''+ids+''', if (id in specLessons) "deep-spec" else "deep-decision")
}
''',encoding='utf-8')
    print(f'{len(index)} core lessons, {len(index)*4} challenges, {len(set(index.values()))} stages')

if __name__ == '__main__':
    main()
