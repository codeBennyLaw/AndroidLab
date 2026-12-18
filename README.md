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

当前 90 节课程分为 **54 节核心主线**与 **36 节拓展课程**。核心按 8 个阶段组织，每课采用“场景 → 拆解 → 手操 → 闯关 → 总结”五步流程，包含机制节点、正反代码、工程源码切片及批注、排错卡片和 4 道训练，共 **216 道核心训练**。原路线的 8 个待补专项位于拓展区，不计入已完成课程。

可复用实验包括实时布局调参、单步契约追踪、受限逻辑管道与三表 SQLite、真实重组计数与稳定身份、当前设备系统 API、并发与离线故障模型。文件选择、传感器和 Insets 使用当前设备；网络与工作约束为明确标注的本地模型，逻辑工作台不编译任意 Kotlin。

首页学习工作台提供错题巩固、32 个阶段综合验收与笔记书签回跳。核心与拓展的课程训练共 222 题，训练结果、课内笔记与书签保存到 SQLite。每门核心课可直接精读相关工程源码，按真实符号定位，批注可收藏后回到课程。完整操作与执行边界见[站内连续学习与手操课程](docs/immersive-learning.md)。

## 界面与交互

应用使用 Material 3 Expressive、动态取色、深浅主题和中文排版，学习路线与课程目录独立滚动，顶栏及搜索筛选区固定。窗口变化时切换底部导航、侧边导航与目录/详情双栏。课程支持可预测返回，手势取消恢复原页，完成后弹出一层，根页交由系统返回。

核心课程采用连续五步学习；拓展导读保留适合查阅的概览、实验/导读与练习。外部官方文档仅作为核心课总结末尾的可选阅读。界面历史记录见[Expressive 改造](docs/expressive-modernization.md)和[第四轮专项精修](docs/expressive-fourth-polish.md)。

## 项目结构

```text
app/src/main/java/com/example/androidlab/
├── core/ui/theme/       # Compose 色彩与主题
├── curriculum/          # 五步学习、结构化课程与实验引擎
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

- 拓展专题中的独立工程、服务端或设备任务有对应环境要求；8 个专项节点尚无应用内课程。
- 登录、云同步和远程服务不在当前版本范围。
- Room 当前为版本 4，保留 1→2→3→4 迁移链；旧笔记保留，课内笔记可关联课程与源码行。
- 目前没有为 Release 配置正式签名。

## 后续计划

- 优先将网络离线缓存、WorkManager、文件选择和迁移导读补成可运行实验。
- 按树中阶段目标补齐媒体、组件通信、安全和专项工程。
- 用真实设备记录无障碍、进程恢复、帧时间和内存证据。

性能分析可构建 `:app:assembleProfile`：该变体启用 R8、不可调试、允许 shell 分析，使用 debug 签名且应用 ID 为 `com.example.androidlab.profile`。它与日用 debug 版独立安装；真机滚动与返回手势的复测方法见 [滚动与返回验证](docs/scroll-performance.md)。

第四轮已补齐真实可预测返回、搜索输入竞态、XML/Insets 跨 Activity 返回验证，以及最新的 40 张截图基线，见[第四轮专项精修与验证记录](docs/expressive-fourth-polish.md)。
