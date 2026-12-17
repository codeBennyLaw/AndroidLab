# AndroidLab

AndroidLab 是一个面向 Android 学习者的本地实验室。每个 Demo 都围绕一个明确的 Android 知识点，提供可操作的演示和简短说明，重点展示 Android 15（API 35）及以上的开发行为。

## 学习目标

- 用 Kotlin 和 Android API 完成小型、可观察的实验。
- 对照 Jetpack Compose 和传统 XML View 的布局、状态与列表实现。
- 通过 Room 学习本地数据持久化和 Flow 驱动界面。
- 先掌握单模块和清晰分包，再按实际需要演进架构。

## 技术栈

- Kotlin、Jetpack Compose、Material 3、Navigation Compose
- Room、Kotlin Coroutines、StateFlow
- XML View、AppCompat、Material Components、RecyclerView
- 单模块 Gradle Kotlin DSL 项目
- `minSdk 26`、`compileSdk 37`、`targetSdk 35`

编译 SDK 使用 API 37，以支持当前 AndroidX 依赖；应用目标仍为 API 35，便于将运行时行为与 Android 15 学习内容对应。

## 当前已完成的 Demo

| Demo | 可操作内容 | 主要 API |
| --- | --- | --- |
| Activity 生命周期 | 查看与清空本地生命周期日志 | Activity、Room、Flow |
| Compose 基础 | 增减计数器、编辑练习清单 | `rememberSaveable`、`LazyColumn`、Compose State |
| XML RecyclerView | 添加、点击和删除列表项 | RecyclerView、Adapter、ViewHolder |
| XML 与 Compose 对比 | 查看两种 UI 组织方式并打开 XML 实验 | Compose、XML View、Navigation |

首页支持搜索名称、摘要和技术名称，按分类及难度筛选，保存已学习进度，并在跟随系统、浅色和深色主题间切换。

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
3. 安装 Android SDK Platform 35 和 37，以及对应构建工具。
4. 在 Android Studio 中运行 `app` 的 `debug` 变体，或运行：

   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```

应用图标位于 `app/src/main/res/mipmap-nodpi/app_logo.png`，可直接替换该文件以更新图标。

Debug 版使用独立 applicationId `com.example.androidlab.debug`，桌面标签会显示“调试版”，并在主界面显示变体名。Release 使用正式 applicationId `com.example.androidlab` 和“正式版”标签。两种变体共享教学 Demo 和 Room 结构；后续需要测试的功能可以通过 BuildConfig 明确区分。Release 签名和上架配置暂未加入。

## 推荐学习顺序

1. Compose 基础，熟悉状态变化和重组。
2. XML RecyclerView，理解 Adapter 与 ViewHolder。
3. XML 与 Compose 对比，建立两套 UI 体系的对应关系。
4. Activity 生命周期，观察旋转、前后台切换及本地日志。

## 学习路线

Demo 状态、涉及 API、练习与后续方向记录在 [docs/learning-roadmap.md](docs/learning-roadmap.md)。

## 验证命令

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:lintDebug
```

Debug APK 构建和 ViewModel 单元测试在本机执行。Compose UI 测试源码可以编译，但本机模拟器在 Gradle 读取设备属性时超时并被识别为未知 API，因而未执行仪器测试。界面实际运行检查需在 Android Studio 的 API 35+ 模拟器或设备上完成。

## 已知限制

- 第一阶段仅包含四个 Demo；网络、后台任务、权限、相机、动画和其他主题仍在学习路线中。
- 登录、云同步和远程服务不在当前版本范围。
- Room 使用版本 1，尚无历史数据库版本迁移案例。
- 目前没有为 Release 配置正式签名。

## 后续计划

- 增加 ViewModel 与 StateFlow、MVVM、DataStore 和 Room 数据库教学实验。
- 补充文件导出、网络请求、通知与 WorkManager Demo。
- 根据后续实验体验增加数据迁移、Hilt、UI 自动化和 CI 内容。
