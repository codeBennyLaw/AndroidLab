# 原生界面与动效约定

本轮以 Material 3、系统字体和壁纸动态取色为基础。浅色与深色均使用语义色，静态回退方案补齐 background、surfaceContainer、inverse 和 surfaceTint，避免蓝色组件与默认紫色背景混用。圆角由主题统一为 4 / 8 / 12 / 20 / 28 dp，推荐卡片使用 28 dp，课程卡片和实验容器使用 20 dp。

首页将推荐课程与“开始/继续学习”作为主要操作；覆盖数量保留入口，详细状态和说明按需打开。课程状态仍区分实验、导读和待补，颜色之外同时提供文字与图标。正文、触摸区域和系统栏安全区域沿用原生组件约定。

紧凑横屏压缩推荐卡片的纵向间距，并把标题与提示放在同一区域，使主要按钮更早出现。顶栏向下滚动时收起、向上滚动时恢复；三个首页入口各自保存顶栏状态。

## 动效与反馈

| 场景 | 行为 |
| --- | --- |
| 首页三个入口 | 交叉淡入淡出，目标页面的状态保存以目标索引为键；快速切换允许中断，不等待上一次动画结束 |
| 课程详情与返回 | 进入采用短距离位移加淡入，返回方向一致；重复点击同一路由使用 singleTop |
| 详情页签 | 内容淡变，各页签独立恢复滚动位置 |
| 展开学习阶段 | 箭头旋转、可见 Lazy 条目出现/移除与位置动画；保留单一扁平 LazyColumn |
| 课程点击与完成 | 原生涟漪加轻微按压缩放，图标状态淡变；完成操作提供 Snackbar 与撤销 |
| 学习进度与演示 | 进度平滑追踪新值；计数器文字切换、Room 笔记增删和实验容器尺寸变化提供过渡 |
| 空闲提示 | 推荐入口可见、窗口有焦点、页面处于 RESUMED 且未滚动/触摸时，空闲 6 秒后图标轻微呼吸两次，随后静止 |

反馈、离开、进入和层级导航分别使用 120 / 100 / 220 / 300 ms，统一采用 Material 风格缓动。位移、旋转、缩放和进度通过绘制/布局阶段读取动画值，避免把每帧更新扩散到整个页面。

空闲动效只影响装饰图标，没有加载或同步含义。触摸、键盘输入、滚动、失焦、页面不可见或进入后台会终止当前提示。启用触摸探索时不播放装饰动效；系统动画关闭后，应用自定义过渡直接到达目标状态。没有永久循环的呼吸或旋转任务。

系统动画设置监听在主题层注册一次，并在退出时注销；空闲任务属于当前组合和生命周期，不进入 ViewModel 或数据库。SQLite 只保存学习标记、设置和笔记等业务数据。

## 验证范围

本轮 6 项 JVM 测试通过，6 项仪器测试的源码编译通过。Debug/Release 构建成功，Lint 均为 0 错误、1 个 OldTargetApi 警告；目标 API 35 与学习基线一致。干净构建的 APK 分别为 7,963,329 / 3,974,498 字节，Release 尚未配置正式签名。

当前界面预览：[浅色手机](ui-preview/phone-light.png)、[深色手机](ui-preview/phone-dark.png)、[横屏](ui-preview/landscape.png)、[深色实验室](ui-preview/library-dark.png)。这些是本轮实际渲染结果，未替换测试参考图。

静态回退配色的已检查对比度：

| 文本/背景 | 浅色 | 深色 |
| --- | --- | --- |
| onSurface / surface | 16.30:1 | 14.41:1 |
| onSurfaceVariant / surfaceContainerLow | 8.41:1 | 10.04:1 |
| onPrimaryContainer / primaryContainer | 13.28:1 | 7.22:1 |
| primary / surface | 6.12:1 | 10.90:1 |

壁纸配色由 Material 动态方案生成；上表不代表已经实测所有壁纸。截图固定配色以保证可比较性，覆盖深浅色、375dp 手机、横屏、折叠屏、平板、桌面、200% 字体、RTL 和关闭自定义动效的页面。截图反映静态结果，不代表真实设备的帧率或系统返回手势已验收。

仪器测试增加快速切换、关闭动效后到达目标页面、学习标记撤销场景。本机模拟器仍对 adb shell 查询无响应，因此设备测试、实际空闲播放/中断、触摸探索和输入法行为尚未在设备上验证。

本轮截图渲染会相对旧参考图产生预期视觉差异，6 个新预览尚无参考图。遵循 adaptive 技能“DO NOT update the reference images”的要求，保留已有基线，等待用户审阅具体差异；不将这轮截图检查记作通过。差异报告位于 `app/build/reports/tests/testDebugScreenshotTestDefaultTestSuite/index.html`。

依据：[Material 3 主题](https://developer.android.com/develop/ui/compose/designsystems/material3)、[Compose 动画选择](https://developer.android.com/develop/ui/compose/animation/choose-api)、[动画与可访问性](https://developer.android.com/develop/ui/compose/animation/quick-guide)。
