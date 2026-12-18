# AndroidLab

AndroidLab 是面向 Android 初学者的本地课程与实验室，目标是从 Kotlin 基础逐步走到 XML/View、Jetpack Compose、数据、网络、系统能力和工程发布。课程以 Android 15（API 35）为主要行为基线，按“交互实验”和“代码导读”标明当前完成程度。

## 学习目标

- 从 Kotlin 语法、空安全和集合开始，建立 Android 开发基础。
- 通过 XML/View 与 Compose 两条路线学习界面、状态和导航。
- 使用 ViewModel、Repository、协程、Room/SQLite 组织真实数据流。
- 逐步学习网络、权限、后台任务、文件访问、测试和发布。

## 技术栈

- Kotlin、Jetpack Compose、Material 3 Expressive、Navigation 3
- Room、Kotlin Coroutines、StateFlow
- XML View、AppCompat、Material Components、RecyclerView
- 单模块 Gradle Kotlin DSL 项目
- `minSdk 26`、`compileSdk 37.1`、`targetSdk 35`

编译 SDK 使用 API 37.1，以满足当前 AndroidX Compose 稳定版依赖；应用目标仍为 API 35，便于将运行时行为与 Android 15 学习内容对应。

## 当前课程与实验

学习树包含 **21 个阶段、98 个知识节点**。其中 **90 节已有课程：23 个交互实验、67 节代码导读**；另有 **8 个待补课程节点**，提供范围与项目验收目标。它是覆盖主要方向的路线，当前课程尚不能称为完整 Android 全套教程。详细分支见[学习路线](docs/learning-roadmap.md)。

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

67 节代码导读还覆盖环境搭建、Java 互操作、泛型、状态恢复、Flow/并发错误、SQL/迁移、分页/缓存、安全、相机/位置、无障碍、性能/内存和综合项目等主题。片段解释核心契约，独立练习需自行补齐依赖和业务实现；导读课不等于可运行实验。

首页采用 Google Material 3 组件，分为学习路线、实验室、我的。路线支持树形展开、先修建议、阶段目标和下一课；实验室支持搜索、分类与难度筛选。手机使用底部导航，较大窗口切换导航栏并显示多列课程；正文限制阅读宽度。支持动态取色、深浅主题和保存页面状态。学习进度、主题和实验记录保存在本机 SQLite。

界面采用 Material 3 Expressive 动效、统一中文排版与圆角、动态壁纸配色和深浅主题。一级顶栏固定并随滚动抬升色阶；药丸搜索和筛选 Chip 在宽窗口并排、窄窗口分行，课程列表独立滚动。详情使用可收拢大标题、跟手 Pager、代码复制与换行；Navigation 3 在宽屏提供真实目录/详情双栏，可预测式返回单独处理手势缩放和窗口圆角。[16 项改造与验证记录](docs/expressive-modernization.md)，以及[第二轮精修](docs/expressive-polish.md)。

## 应用内实战与训练

首页“边学边练”与实验室“本 App 实战”可进入八节新课程：目录筛选、状态恢复、稳定 key、真实 SQLite 查询、Navigation 3 返回栈、异步取消、缓存决策与 Room 事务。32 节课提供 64 道有解析的课内训练，SQLite 保存答案与尝试记录；18 节课可离线阅读本版本的相关源码。操作说明和范围见[应用内学习与训练](docs/in-app-practice.md)。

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
├── roadmap/             # 阶段、先修关系与树形引导
└── navigation/          # Compose 导航
```

## 如何运行

1. 使用 Android Studio 打开项目并同步 Gradle。
2. 使用 JDK 21；Gradle Wrapper 固定为 9.9.4。命令行先将 `JAVA_HOME` 指向可用的 JDK 21。
3. 安装 Android SDK Platform 35 和 37.1，以及对应构建工具。
4. 在 Android Studio 中运行 `app` 的 `debug` 变体，或运行：

   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```

应用彩色图标源仍为 `app/src/main/res/mipmap-nodpi/app_logo.png`。Manifest 引用自适应图标 `mipmap-anydpi-v26/ic_launcher.xml`，其前景继续使用这张 PNG；主题单色层位于 `drawable/ic_launcher_monochrome.xml`，通知小图标位于 `drawable/ic_stat_androidlab.xml`。更新 PNG 可替换彩色图标，品牌轮廓变化时应同时调整单色层。

本机可编辑图标素材放在 `design/app-icon/AndroidLabLogo.psd` 和 `design/app-icon/AndroidLabLogo.png`，该目录已加入 `.gitignore`。修改 PSD 并导出 PNG 后，将 PNG 复制到上述应用资源路径即可使用新图标。

Debug 的版本号直接使用正式版本号（当前为 `1.0.0`），不添加后缀。Debug 版使用独立 applicationId `com.example.androidlab.debug`，桌面标签会显示“调试版”，并在主界面显示变体名；Debug 与 Release 都会裁剪未使用代码。Debug 保留类名与源码行号，方便从堆栈和调试器定位代码。Release 使用正式 applicationId `com.example.androidlab` 和“正式版”标签。两种变体共享教学 Demo 和 Room 结构；后续需要测试的功能可以通过 BuildConfig 明确区分。Release 签名和上架配置暂未加入。

## 推荐学习顺序

沿应用内学习树展开。先完成开发起步和语言基础，再学习组件与 UI 技术栈，随后进入架构、异步、数据和网络，最后完成系统、媒体、质量和发布主线。NDK、跨平台、WebView、小组件及其他设备形态作为专项分支。先修关系提供建议，不强制锁课。

## 学习路线

Demo 状态、涉及 API、练习与后续方向记录在 [docs/learning-roadmap.md](docs/learning-roadmap.md)。

## 验证命令

```powershell
.\gradlew.bat :app:testUiTestUnitTest
.\gradlew.bat :app:connectedUiTestAndroidTest
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:testDebugScreenshotTestDefaultTestSuite
```

截图测试使用 AGP test suites，覆盖手机、折叠屏、平板、桌面、大字体和深色界面。它验证宿主渲染和像素回归，不能代替 API 35+ 设备上的手势导航、输入法、TalkBack 和运行性能验证。当前交互、构建变体和验证边界见[Expressive 改造记录](docs/expressive-modernization.md)。

## 已知限制

- 67 节代码导读需要在独立工程中完成练习；8 个专项节点尚无应用内课程。
- 登录、云同步和远程服务不在当前版本范围。
- Room 当前为版本 3，保留 1→2 的笔记迁移，并新增 2→3 训练记录表迁移；迁移与旧数据保留已有设备回归。
- 目前没有为 Release 配置正式签名。

## 后续计划

- 优先将网络离线缓存、WorkManager、文件选择和迁移导读补成可运行实验。
- 按树中阶段目标补齐媒体、组件通信、安全和专项工程。
- 用真实设备记录无障碍、进程恢复、帧时间和内存证据。

性能分析可构建 `:app:assembleProfile`：该变体启用 R8、不可调试、允许 shell 分析，使用 debug 签名且应用 ID 为 `com.example.androidlab.profile`。它与日用 debug 版独立安装；真机滚动与返回手势的复测方法见 [滚动与返回验证](docs/scroll-performance.md)。

第四轮已补齐真实可预测返回、搜索输入竞态、XML/Insets 跨 Activity 返回验证，以及最新的 40 张截图基线，见[第四轮专项精修与验证记录](docs/expressive-fourth-polish.md)。
