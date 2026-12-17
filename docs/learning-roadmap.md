# AndroidLab 学习路线

目标是从 Kotlin 初学者开始，逐步完成传统 XML/View、Jetpack Compose、现代 Android 架构与数据层、联网应用、系统能力和工程发布。课程以 Android 15（API 35）为主要行为基线，并在涉及权限、后台执行和系统窗口时说明版本差异。

## 如何阅读课程状态

- **交互实验**：应用内有可操作的真实功能，并可在课程详情页观察结果。
- **代码导读**：应用内有目标、步骤、API 解释、常见问题、源码提示和代码片段；该主题的独立可运行实验尚未补齐。
- 课程路线的存在不代表所有平台 API 都已经做成演示。首页会为每节课标出课程形式和预计时间。

当前目录包含 **28 节课程：13 节交互实验、15 节代码导读**。数据完全保存在本机；演示不依赖远程账号或服务。

## 阶段 0：Kotlin 入门

| 课程 | 形式 | 先掌握什么 |
| --- | --- | --- |
| Kotlin 入门：变量、函数与集合 | 交互实验 | `val` / `var`、函数、`filter`、`map`；输入分数并观察集合处理结果 |
| Kotlin 空安全：可空类型与默认值 | 交互实验 | `String?`、`?.`、`let`、`?:`；对比空输入和有效值 |
| Kotlin 类型、data class 与集合 | 代码导读 | 数据模型、枚举、sealed 类型和不可变集合 |

后续练习：类与接口、扩展函数、泛型、作用域函数、异常、包与 Gradle Kotlin DSL。遇到新语法时优先说明类型和空值行为，再进入 Android API。

## 阶段 1：Android 应用基础

| 课程 | 形式 | 先掌握什么 |
| --- | --- | --- |
| 资源、Manifest 与应用配置 | 代码导读 | 资源 ID、组件声明、启动入口、夜间和语言限定资源 |
| Android 组件：Activity 与显式 Intent | 交互实验 | 应用内页面启动、组件注册和 Manifest 导出边界 |
| Activity 生命周期 | 交互实验 | 生命周期回调、配置变化、前后台切换和本地日志 |

下一组课程会加入 saved state、进程重建、任务与返回栈、隐式 Intent、深层链接、服务和广播。进程被系统终止时不保证 Activity 收到最后一个回调。

## 阶段 2A：传统 XML / View 技术栈

| 课程 | 形式 | 先掌握什么 |
| --- | --- | --- |
| XML RecyclerView 列表 | 交互实验 | XML 布局、Adapter、ViewHolder、增删与列表复用 |
| Fragment、返回栈与页面导航 | 代码导读 | Fragment 生命周期、Navigation 和返回行为 |

后续实验：ConstraintLayout、ViewBinding、Fragment Result、Navigation Component、RecyclerView 的 DiffUtil / ListAdapter、自定义 View，以及旧项目逐页迁移到 Compose。

## 阶段 2B：Jetpack Compose 技术栈

| 课程 | 形式 | 先掌握什么 |
| --- | --- | --- |
| Compose 基础 | 交互实验 | Composable、状态、重组、`rememberSaveable` 和 `LazyColumn` |
| Compose 状态、重组与副作用 | 代码导读 | 状态提升、Effect API 和组合生命周期 |
| Compose Navigation 与自适应布局 | 代码导读 | 导航目的地、返回栈和按窗口空间调整布局 |
| Canvas、动画与手势 | 代码导读 | 基础绘制、状态动画、指针输入和无障碍替代操作 |
| XML 与 Compose 对比 | 交互实验 | 同一应用内共存、布局表达与迁移思路 |

后续实验：表单验证、列表筛选、Material 3 组件、动画状态机、窗口尺寸、TalkBack、键盘和减少动态效果。

## 阶段 3：状态、架构与可维护性

| 课程 | 形式 | 先掌握什么 |
| --- | --- | --- |
| ViewModel 与 StateFlow | 交互实验 | 状态持有、单向数据流和配置变化后的状态保留 |
| MVVM 数据流 | 交互实验 | 从 UI 事件经过 ViewModel、Repository 到 Room，再通过 Flow 返回 |
| 依赖注入与模块边界 | 代码导读 | 构造函数注入、Hilt 的适用时机和模块拆分取舍 |

逐步加入 UI State、错误建模、SavedStateHandle、Repository 测试和 feature 边界。先用显式构造函数表达依赖；当依赖图或协作规模产生实际负担时，再引入 Hilt 与 Gradle 多模块。

## 阶段 4：SQLite 与本地数据

| 课程 | 形式 | 先掌握什么 |
| --- | --- | --- |
| Room 与 SQLite | 交互实验 | Entity、DAO、SQLite 查询、Flow 和 1→2 数据库迁移 |
| DataStore | 代码导读 | 轻量设置的异步读取与更新，以及和 Room 的选择边界 |

后续实验：数据库关系、分页、索引、事务、Migration 测试、DataStore 偏好、文件选择、JSON 导入导出和系统分享。Room 是 SQLite 之上的持久化库，不取代 SQL 数据库本身。

## 阶段 5：协程、网络与离线数据

| 课程 | 形式 | 先掌握什么 |
| --- | --- | --- |
| 协程：挂起、进度与取消 | 交互实验 | `launch`、`delay`、结构化并发和协作式取消 |
| HTTP、Retrofit 与离线优先 | 代码导读 | API、序列化、加载/错误状态和 Room 缓存 |
| 文件、Storage Access Framework 与分享 | 代码导读 | Content URI、系统文件选择器和 Sharesheet |

后续实验：公开测试 API、本地 Mock、请求超时、重试、分页、缓存过期、错误映射和断网体验。网络演示须有本地数据路径，不把可用性建立在第三方服务永远在线的假设上。

## 阶段 6：Android 15 系统能力

| 课程 | 形式 | 先掌握什么 |
| --- | --- | --- |
| Android 15：边到边与 WindowInsets | 交互实验 | API 35 目标应用的系统栏、窗口 Insets 和安全绘制区域 |
| 通知：运行时权限与通知渠道 | 交互实验 | Android 13+ 通知授权、渠道和发送本地通知 |
| 权限与 Photo Picker | 代码导读 | 最小权限、用户选择访问、URI 授权和拒绝后的路径 |
| WorkManager | 代码导读 | 有约束的可延后任务、状态观察与取消 |
| Foreground Service | 代码导读 | 持续用户可见任务、服务类型和后台启动限制 |

下一组实验：照片选择器、媒体 URI、精确闹钟与普通提醒的区别、前台服务类型、系统分享，以及 API 26、33、35 的行为差异。优先采用系统 Picker；只有功能确实需要广泛访问时才请求相应权限。

## 阶段 7：测试、性能与发布

| 课程 | 形式 | 先掌握什么 |
| --- | --- | --- |
| ViewModel、Repository 与 Compose UI 测试 | 代码导读 | Fake、协程测试调度器、语义查询和状态断言 |
| 构建变体、R8、签名与 CI | 代码导读 | Debug/Release、代码优化、签名安全和自动构建 |

后续实验：Room Migration 测试、Macrobenchmark、Baseline Profile、Lint、ABI APK 拆分、AAB、崩溃堆栈 mapping 文件和发布校验。发布签名密钥不得提交进仓库。

## 三条实践路线

- **Compose 新应用**：Kotlin → Activity/状态 → Compose → Navigation/自适应布局 → ViewModel/MVVM → Room/DataStore → 网络 → 系统 API → 测试与发布。
- **XML 维护与开发**：Kotlin → Activity/Intent → XML/View → RecyclerView/Fragment → Navigation → ViewModel/MVVM → Room → Compose 混合迁移 → 测试与发布。
- **全栈 Android 工程能力**：完成以上 UI 路线后，继续学习后台工作、权限与媒体、文件分享、架构边界、CI、性能分析和版本适配。

## Android 15 与当前工程

- `targetSdk = 35`，重点课程以 Android 15 行为为主；`compileSdk = 37.1` 用于满足项目当前 AndroidX 依赖要求。
- API 35 目标应用需正确处理边到边窗口；重要控件按 `WindowInsets` 留在安全区域，背景可以延伸到系统栏。
- 通知权限从 API 33 开始在运行时请求；Android 8（API 26）及以上创建通知时还要关联渠道。
- Debug 与 Release 使用不同 applicationId 和标识；两者都用 R8 移除未使用代码，Debug 保留类名和源码行号以方便调试。
- 课程进度、主题、生命周期事件和实验笔记都存入本地 SQLite / Room，不需要登录或云端服务。
