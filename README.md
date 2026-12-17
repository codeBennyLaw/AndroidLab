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

学习树包含 **14 个阶段、68 个知识节点**。其中 **50 节已有课程：13 个交互实验、37 节代码导读**；另有 **18 个待补课程节点**，提供范围与项目验收目标。它是覆盖主要方向的路线，当前课程尚不能称为完整 Android 全套教程。详细分支见[学习路线](docs/learning-roadmap.md)。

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

37 节代码导读还覆盖环境搭建、Java 互操作、泛型、状态恢复、Flow/并发错误、SQL/迁移、分页/缓存、安全、相机/位置、无障碍、性能/内存和综合项目等主题。片段解释核心契约，独立练习需自行补齐依赖和业务实现；导读课不等于可运行实验。

首页采用 Google Material 3 组件，分为学习路线、实验室、我的。路线支持树形展开、先修建议、阶段目标和下一课；实验室支持搜索、分类与难度筛选。手机使用底部导航，较大窗口切换导航栏并显示多列课程；正文限制阅读宽度。支持动态取色、深浅主题和保存页面状态。学习进度、主题和实验记录保存在本机 SQLite。

圆角与表面色由主题统一管理，推荐入口优先展示，详细覆盖说明按需打开。页面、页签、路线展开、学习标记和进度提供可中断过渡，完成操作可撤销。推荐图标在空闲时轻微呼吸两次后静止，操作、滚动、失焦和后台状态会停止提示；系统关闭动画时自定义过渡直接到达目标状态。设计与验证边界见[原生界面与动效约定](docs/motion-design.md)。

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

应用图标位于 `app/src/main/res/mipmap-nodpi/app_logo.png`，可直接替换该文件以更新图标。

本机可编辑图标素材放在 `design/app-icon/AndroidLabLogo.psd` 和 `design/app-icon/AndroidLabLogo.png`，该目录已加入 `.gitignore`。修改 PSD 并导出 PNG 后，将 PNG 复制到上述应用资源路径即可使用新图标。

Debug 版使用独立 applicationId `com.example.androidlab.debug`，桌面标签会显示“调试版”，并在主界面显示变体名；Debug 与 Release 都会裁剪未使用代码。Debug 保留类名与源码行号，方便从堆栈和调试器定位代码。Release 使用正式 applicationId `com.example.androidlab` 和“正式版”标签。两种变体共享教学 Demo 和 Room 结构；后续需要测试的功能可以通过 BuildConfig 明确区分。Release 签名和上架配置暂未加入。

## 推荐学习顺序

沿应用内学习树展开。先完成开发起步和语言基础，再学习组件与 UI 技术栈，随后进入架构、异步、数据和网络，最后完成系统、媒体、质量和发布主线。NDK、跨平台、WebView、小组件及其他设备形态作为专项分支。先修关系提供建议，不强制锁课。

## 学习路线

Demo 状态、涉及 API、练习与后续方向记录在 [docs/learning-roadmap.md](docs/learning-roadmap.md)。

## 验证命令

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:testDebugScreenshotTestDefaultTestSuite
```

截图测试使用 AGP test suites，覆盖手机、折叠屏、平板、桌面、大字体和深色界面。它验证宿主渲染和像素回归，不能代替 API 35+ 设备上的手势导航、输入法、TalkBack 和运行性能验证。分析结果与本轮验证边界见[界面与性能分析](docs/ui-performance-review.md)。

## 已知限制

- 37 节代码导读未全部配有独立交互实验；18 个专项节点尚无应用内课程。
- 登录、云同步和远程服务不在当前版本范围。
- Room 当前为版本 2，包含从版本 1 增加实验笔记表的迁移示例；更复杂的迁移测试仍待补充。
- 目前没有为 Release 配置正式签名。

## 后续计划

- 优先将网络离线缓存、WorkManager、文件选择和迁移导读补成可运行实验。
- 按树中阶段目标补齐媒体、组件通信、安全和专项工程。
- 用真实设备记录无障碍、进程恢复、帧时间和内存证据。
