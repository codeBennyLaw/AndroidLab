# 站内连续学习与手操课程

AndroidLab 1.0.0 的课程入口分为 **54 节核心主线**和 **36 节拓展课程**。核心按语言、界面、架构、异步、数据、网络、系统与工程组织为 8 个阶段；原路线中的 8 个待补专项仍留在拓展区，未计入已完成课程。

## 学习流程

每门核心课依次提供场景、拆解、手操、闯关和总结。顶部可以直接跳转章节，各步骤独立保存滚动位置，课程步骤和输入草稿参与界面状态恢复。官方链接位于总结末尾，作为可选阅读。

拆解包含可点按的机制节点、成对的错误与推荐写法、实际工程上下文及批注、两组症状—线索—根因—处理卡片。Kotlin 集合与空安全、Compose 基础/状态/阶段、ViewModel、Flow 取消、SQL、Room 事务、离线数据与生命周期提供更细的分步机制说明。

## 实验的执行边界

| 实验家族 | 应用内实际执行内容 |
| --- | --- |
| 布局与代码联动 | 真实 Compose Modifier 顺序、Row/Column、Arrangement、尺寸、阻尼与刚度调参，同步显示代码与实测 px |
| 单步追踪 | 可暂停的契约步骤推演；导航与 Flow 主题嵌入真实 NavDisplay / combine 实验，ViewModel、单向数据流与协程取消接入实际状态/任务操作 |
| 逻辑与 SQL | 受限整数/空值管道逐步执行；独立 SQLite 中的 stages/courses/attempts 三表、JOIN、聚合、索引计划、事务；共用应用迁移 SQL 演练失败回滚，真实 Room 并发提交 8 次记录 |
| 重组与身份 | SideEffect 记录真实提交组合次数，绘制阶段短暂闪边；对比组合读取与图层读取；稳定 key 草稿与重排对比 |
| 真机系统能力 | 当前窗口 Insets、局部 RTL/字号、真实 Semantics 测试视口与 48dp 网格、Photo Picker 图片预览、SAF 文本导出读回、加速度读数/波形、真实 View 父子触摸流、通知与 Activity 重建 |
| 故障注入 | 可控响应、缓存、并发去重、约束与退避模型；协程 delay、Mutex 和取消实际执行 |

单步模型不是任意程序的调试器。管道语言仅执行界面列出的操作，不编译任意 Kotlin。后台约束是模型，不会在手机后台注册 WorkManager 任务；网络响应在本地控制。重组计数不是 FPS 或帧时间。Semantics 检查通过 Compose 测试观察接口读取课内独立视口的实际节点，支持合并切换，范围限定在该视口。

## 验收、错题与阶段综合关

核心共 **216 题**，每课 4 题。题库覆盖点行选补丁、代码积木、执行推演、工程决策与多用例规格验收五类。点行题必须同时选对错误行和补丁；积木题检查作用域与依赖顺序。SQL 在三组数据库上执行并比较结果集；整数管道覆盖空集、边界、重复与负数，空值管道覆盖 null、空白及普通昵称，允许等价实现。

拓展课程保留 6 道既有训练，应用课程进度统计共 222 题。每个核心阶段另有 4 个跨课程综合关，共 32 个独立阶段验收，全部通过后显示阶段徽章。

首页“错题巩固 · 阶段闯关 · 笔记书签”进入学习工作台。未通过或最近答错的当前题目进入错题列表；复练正确后移出。“曾通过”和“最近结果”分别保存，旧题目仍留在数据库，但不计入当前题库的进度。查看参考不计通过，手动已学习标记单独统计。

## 源码与本地数据

每门核心课有 SourceAnchor，打开即显示本课相关符号的源码切片和真实行号。可直接选择批注行或逐行定位，为当前行写笔记或收藏书签；工作台可回跳到课程手操步骤并高亮书签行。核心内容按阶段位于 `app/src/main/assets/curriculum/`，Kotlinx Serialization 在 IO 调度器按课解码并缓存，不在滚动过程中解析全库。

Room 结构升级至 4：给已有 lab_notes 增加可空 lessonId、sourcePath、sourceLine。保留 1→2→3→4 迁移链，未关联课程的旧笔记仍可读取。训练沿用 training_attempts 事务，阶段关使用独立的 stage 身份，不混入课程题数。

维护课程内容时修改 `tools/generate_curriculum.py` 的教学配方和批注，再运行：

```powershell
python tools/generate_curriculum.py
.\gradlew.bat :app:testUiTestUnitTest
```

生成器按当前工作树重新解析源码符号、行号和切片，清除同一课程改阶段后留下的旧副本。质量测试检查核心覆盖、3–5 题约束、五类题型、源码切片逐行一致及参考答案；短于 15 行的完整源文件允许完整展示。SQL JVM 测试通过 SQLite JDBC 执行，不做字符串匹配判题。

## 验证与维护边界

- JVM 已执行 23 项测试，包括核心资产、源码锚点、空安全/整数管道、SQLite 多数据集结果及索引/回滚。
- 独立 API 36 模拟器最终执行 36 项设备测试通过，其中 8 项覆盖新增学习流程、全部核心源码切片、错行到正确补丁、三表查询、书签重开、迁移失败回滚、真实 Room 并发与 Semantics 节点。其余覆盖导航返回、旧数据迁移、训练、设置和 XML 等原有交互。
- 40 项组件截图回归通过。本轮更新 20 张预期变化的基线，抽查手机深浅色、平板、大字体、RTL、实验室、我的和双栏等 8 份代表图；它们不替代新学习流程的实际 APK 检查。
- Debug、Release、Profile 构建通过；Debug/Release Lint 均为 0 错误、6 警告。包括既定目标版本/资源提示、两项依赖更新提示和迁移实验显式事务的 KTX 建议，未用屏蔽整类检查的方式消除提示。
- 新增 JSON、源码读取、文档读写、图片解码与 SQL 路径确认在 IO 执行；View 更新和语义节点读取留在 Main。可取消 SQL 显式传递 CancellationSignal，当前实验输入与输出设有边界。没有把挂起等待或 delay 当作主线程阻塞。
- 第一轮整套设备回归包含旧入口断言失败，并遇到 System UI 无响应弹窗；更新断言、恢复测试环境后，最终整套 36 项通过。
- 尚未完成反馈真机上的帧时间、TalkBack 和设备能力矩阵验证；不能据此承诺所有厂商设备或完整 Android 工程工具链均可在本机闭环。

## 最终安装包

Debug 使用隔离输出目录重新构建，再复制到标准交付路径；版本号为 `1.0.0`。三个 APK 内的 25 份 Kotlin 源码和 54 份课程资产均与工作树逐文件字节一致。

| 产物 | 字节 | MiB |
| --- | ---: | ---: |
| AndroidLab-debug-v-1-0-0.apk | 9,720,217 | 9.27 |
| AndroidLab-release-v-1-0-0.apk | 4,860,592 | 4.64 |
| AndroidLab-profile-v-1-0-0.apk | 4,872,908 | 4.65 |

```text
debug   1756350d16b864be9b31aeb66163e608fa85e2b1613b4cb0c59bb1bc7654573e
release 282f784974e73443fbe9127b319b7fab158c08c89d5cc8114023e951f12bf014
profile 570fd54fc17a0118cfb1497372a890203951bb685d6fed876459974e12a0cb67
```

优化 Debug 包实屏：[学习路线](learning-preview/immersive-roadmap.png)、[场景](learning-preview/immersive-scenario.png)、[管道手操与源码](learning-preview/immersive-pipeline.png)、[课内闯关](learning-preview/immersive-challenges.png)、[阶段工作台](learning-preview/immersive-stage-hub.png)。

平台契约参考：[Compose 阶段](https://developer.android.com/develop/ui/compose/phases)、[Compose 性能实践](https://developer.android.com/codelabs/jetpack-compose-performance)、[系统 Photo Picker](https://developer.android.com/training/data-storage/shared/photo-picker/standard)、[SQLite 事务](https://www.sqlite.org/lang_transaction.html)、[SQLite 查询计划](https://www.sqlite.org/eqp.html)。
