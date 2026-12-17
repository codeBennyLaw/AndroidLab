# 原生界面与动效约定

应用使用 Material 3 默认 Shapes、Typography 与标准 MotionScheme。Android 12+ 默认动态配色，系统深浅模式及手动选择由 SQLite 设置驱动；低版本使用浅蓝与深色回退配色。

## 固定与滚动

- 顶栏和底部导航/侧栏固定，不再挂接 enterAlways 滚动行为。
- 实验室搜索与筛选固定在列表外，只有 LazyVerticalGrid 滚动。紧凑横屏把筛选合并到搜索旁，留出正文高度。
- 学习树覆盖信息及展开/收起工具栏固定；推荐课程、阶段及节点在单一扁平 LazyColumn 中滚动。
- 详情标题和页签固定，各页签分别保存滚动位置；切换时只保留一个内容列表。

## 动效范围

| 场景 | 行为 |
| --- | --- |
| 点击卡片与控件 | 原生涟漪，卡片不整体缩放 |
| 完成标记、计数和进度 | 小范围 effects / spatial 弹簧，完成标记可通过 Snackbar 撤销 |
| 学习树展开 | 旋转箭头；插入或移除节点，不让所有可见条目再做位移动画 |
| 三个主入口、详情页签 | 原生选中指示器；单一页面内容，避免两份大列表交叉绘制 |
| 普通导航 | 使用主题 MotionScheme 的短距离空间变化与淡变；覆盖导航库 700ms 默认淡变 |
| 可预测式返回 | Navigation 3 原生手势进度、取消与提交，页面圆角使用同一可回退过渡；根页面不拦截系统返回桌面 |
| 待机 | 静止，不注册全屏触摸监听或额外循环任务 |

Compose 动画直接遵循系统 MotionDurationScale。测试和预览可通过 LocalMotionEnabled 关闭应用叶节点动效。实验容器不再整块 animateContentSize；运动范围限定到有状态变化的控件。

## 返回与状态

使用可序列化 NavKey 与 rememberNavBackStack，配合保存状态、ViewModelStore 装饰器。课程详情使用每个条目的 ViewModel 所有权；取消返回不提前修改栈或学习状态。快速重复点击当前课程不会叠加同一路由。

设备需要支持并启用相应系统能力。Android 15+ 手势导航与较早版本的开发者选项应按系统实际提供的入口验证，应用不修改系统设置。详见 [Google 可预测返回文档](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture)。

静态截图不能证明帧率或手势连续性。当前检查与复测步骤见 [滚动与返回验证](scroll-performance.md)。
