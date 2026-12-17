# AndroidLab

AndroidLab 是面向 Android 初学者的本地课程与实验室，目标是从 Kotlin 基础逐步走到 XML/View、Jetpack Compose、数据、网络、系统能力和工程发布。课程以 Android 15（API 35）为主要行为基线，按“交互实验”和“代码导读”标明当前完成程度。

## 学习目标

- 从 Kotlin 语法、空安全和集合开始，建立 Android 开发基础。
- 通过 XML/View 与 Compose 两条路线学习界面、状态和导航。
- 使用 ViewModel、Repository、协程、Room/SQLite 组织真实数据流。
- 逐步学习网络、权限、后台任务、文件访问、测试和发布。

## 技术栈

- Kotlin、Jetpack Compose、Material 3、Navigation Compose
- Room、Kotlin Coroutines、StateFlow
- XML View、AppCompat、Material Components、RecyclerView
- 单模块 Gradle Kotlin DSL 项目
- `minSdk 26`、`compileSdk 37.1`、`targetSdk 35`

编译 SDK 使用 API 37.1，以满足当前 AndroidX Compose 稳定版依赖；应用目标仍为 API 35，便于将运行时行为与 Android 15 学习内容对应。

## 当前课程与实验

课程目录包含 28 节内容，其中 13 节有可操作实验、15 节以代码导读和练习讲解为主。完整阶段、前置要求和后续实验范围见[学习路线](docs/learning-roadmap.md)。

已完成的交互实验：

| 课程 | 实际可操作内容 | 主要 API |
| --- | --- | --- |
| Kotlin 入门与空安全 | 输入分数并查看集合处理；体验可空值和默认分支 | `val`、`filter`、`String?`、`?.`、`?:` |
| Android 组件与生命周期 | 启动 XML Activity、观察并清除生命周期日志 | Activity、Intent、Lifecycle、Manifest |
| Compose 基础 | 增减计数器、编辑练习清单 | `rememberSaveable`、`LazyColumn`、Compose State |
| XML RecyclerView | 添加、点击和删除列表项 | RecyclerView、Adapter、ViewHolder |
| XML 与 Compose 对比 | 切换两种实现说明并启动 XML 实验 | Compose、XML View、Navigation |
| ViewModel 与 StateFlow | 修改计数并观察配置变化后的状态保持 | ViewModel、StateFlow、Lifecycle |
| MVVM 数据流 | 切换学习进度并观察 Room 到 UI 的数据流 | ViewModel、Repository、Room、Flow |
| Room 与 SQLite | 增删本地实验笔记，验证本地持久化 | Entity、DAO、SQLite、Migration |
| 协程取消 | 启动、观察进度并取消异步任务 | `launch`、`delay`、结构化并发 |
| Android 15 边到边 | 切换安全区域留白并观察系统栏 Insets | API 35、WindowInsets、`safeDrawing` |
| 通知权限与渠道 | 检查/请求权限、创建渠道并发出通知 | `POST_NOTIFICATIONS`、NotificationChannel |

其余 15 节以代码导读提供 Kotlin 类型、资源和 Manifest、Fragment 导航、Compose 副作用与自适应布局、DataStore、网络缓存、文件选择与分享、WorkManager、前台服务、Photo Picker、Canvas/动画、测试、依赖注入和 R8/CI 等主题。导读课不会显示成已完成的交互 Demo。

首页支持按课程路径、分类、难度和关键字筛选；每节显示预计时长与课程形式。学习进度、主题和实验记录保存在本机 SQLite。

## 项目结构

```text
app/src/main/java/com/example/androidlab/
├── core/ui/theme/       # Compose 色彩与主题
├── data/                # 仓库接口与 Room 实现
├── data/local/          # Entity、DAO、RoomDatabase
├── demo/                # 可运行实验
├── home/                # 首页状态、ViewModel 与界面
├── lesson/              # Demo 目录和详情页
├── model/               # 学习内容模型
└── navigation/          # Compose 导航
```

## 如何运行

1. 使用 Android Studio 打开项目并同步 Gradle。
2. 使用 JDK 21。Gradle Wrapper 固定为 9.9.4；当前工作机的 `JAVA_HOME` 指向 JDK 17，因此命令行需先将 `JAVA_HOME` 指向可用的 JDK 21。
3. 安装 Android SDK Platform 35 和 37.1，以及对应构建工具。
4. 在 Android Studio 中运行 `app` 的 `debug` 变体，或运行：

   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```

应用图标位于 `app/src/main/res/mipmap-nodpi/app_logo.png`，可直接替换该文件以更新图标。

Debug 版使用独立 applicationId `com.example.androidlab.debug`，桌面标签会显示“调试版”，并在主界面显示变体名；Debug 与 Release 都会裁剪未使用代码。Debug 保留类名与源码行号，方便从堆栈和调试器定位代码。Release 使用正式 applicationId `com.example.androidlab` 和“正式版”标签。两种变体共享教学 Demo 和 Room 结构；后续需要测试的功能可以通过 BuildConfig 明确区分。Release 签名和上架配置暂未加入。

## 推荐学习顺序

1. Kotlin 变量、函数、集合与空安全。
2. Android Activity、Intent、Manifest 和生命周期。
3. 根据需要选择 XML/View 或 Compose；之后完成两套 UI 对比。
4. 学习 ViewModel、StateFlow、MVVM、Room 和 SQLite。
5. 继续协程、网络、文件、权限、后台任务、测试和发布。

## 学习路线

Demo 状态、涉及 API、练习与后续方向记录在 [docs/learning-roadmap.md](docs/learning-roadmap.md)。

## 验证命令

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:lintDebug
```

本次 Debug/Release 构建、ViewModel 与课程目录单元测试、Debug lint 均在本机执行，Compose UI 仪器测试源码也已编译。仪器测试尚未运行：当前显示在线的模拟器对 `adb shell` 属性查询无响应。恢复 API 35+ 设备连接后可运行 `:app:connectedDebugAndroidTest`。

## 已知限制

- 15 节代码导读尚未全部配上独立交互实验；网络、后台任务、文件、相机、动画和性能实验会按路线逐步实现。
- 登录、云同步和远程服务不在当前版本范围。
- Room 当前为版本 2，包含从版本 1 增加实验笔记表的迁移示例；更复杂的迁移测试仍待补充。
- 目前没有为 Release 配置正式签名。

## 后续计划

- 增加 ViewModel 与 StateFlow、MVVM、DataStore 和 Room 数据库教学实验。
- 补充文件导出、网络请求、通知与 WorkManager Demo。
- 根据后续实验体验增加数据迁移、Hilt、UI 自动化和 CI 内容。
