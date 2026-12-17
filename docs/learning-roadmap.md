# AndroidLab 学习路线

状态说明：**已完成** 表示实验已实现并通过项目构建；**计划中** 表示尚未实现。

| 阶段 | Demo | 状态 | 涉及 API / 技术 | 实验记录与练习 |
| --- | --- | --- | --- | --- |
| 基础 | Activity 生命周期 | 已完成 | Activity、Room、Flow | 旋转设备及切换前后台，观察回调顺序；尝试保存旋转前状态。 |
| Compose 与 XML | Compose 基础 | 已完成 | `rememberSaveable`、State、LazyColumn | 编辑清单并旋转屏幕；尝试把状态移动到 ViewModel。 |
| Compose 与 XML | XML RecyclerView | 已完成 | RecyclerView、Adapter、ViewHolder | 添加、点击和删除条目；尝试增加拖动排序。 |
| Compose 与 XML | XML 与 Compose 对比 | 已完成 | XML View、Compose、Navigation | 比较状态和布局表达；尝试用 AndroidView 嵌入传统列表。 |
| 状态与架构 | ViewModel + StateFlow | 计划中 | ViewModel、StateFlow | 把 Compose 计数器状态移到 ViewModel，并测试旋转后的行为。 |
| 状态与架构 | MVVM 数据流 | 计划中 | ViewModel、Repository、UI State | 用任务列表观察状态单向流动。 |
| 状态与架构 | Hilt | 计划中 | `@Inject`、`@Binds`、作用域 | 对比手写依赖容器和注入框架。 |
| 数据存储 | DataStore | 计划中 | Preferences DataStore、Flow | 保存昵称、主题与学习状态。 |
| 数据存储 | Room 迁移 | 进行中 | Entity、DAO、Migration | 当前进度、主题和生命周期事件已由 Room 持久化；后续增加实体字段并写版本迁移演示。 |
| 数据存储 | 文件读写与分享 | 计划中 | Storage Access Framework、URI | 导出学习记录并通过系统分享面板发送。 |
| 网络 | Retrofit 请求与缓存 | 计划中 | Retrofit、OkHttp、协程、Room | 使用公开测试接口，并让离线 Mock 数据仍可操作。 |
| 后台任务 | 通知与 WorkManager | 计划中 | Notification、Worker | 创建可取消的一次性实验任务并查看状态。 |
| 系统能力 | 权限、相册和相机 | 计划中 | Activity Result API、Photo Picker | 比较权限授予与 URI 授权流程。 |
| UI 深入 | Canvas、动画、手势、自适应布局 | 计划中 | Canvas、Compose Animation、Pointer Input、Window Size | 逐步观察绘制、运动和不同窗口尺寸下的行为。 |
| 工程化 | 单元测试、Compose UI 测试、构建变体 | 进行中 | JUnit、Compose UI Test、BuildConfig | 当前已加入首页交互和 ViewModel 筛选测试；后续扩展成功、空数据与错误状态。 |

## 当前环境记录

- 项目以 Android 15（API 35）为主要学习和运行目标，`compileSdk` 使用 37 满足当前 AndroidX 依赖要求。
- Debug 版 applicationId 为 `com.example.androidlab.debug`，适合本机安装；Release 版使用 `com.example.androidlab`。
- 当前工作机 `JAVA_HOME` 指向 JDK 17，但 JDK 21 已安装。命令行构建需显式将 `JAVA_HOME` 设为 `C:\Program Files\Java\jdk-21`。
- 2026-12-17 Debug 构建与 JVM 单元测试可在本机执行。当前连接的模拟器读取设备属性超时，Gradle 报告未知 API，因此 Compose 仪器测试尚未运行；界面运行行为仍需在 API 35+ 模拟器或设备验证。
