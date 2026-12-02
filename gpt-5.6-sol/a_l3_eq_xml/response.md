我先检查当前工作区的 Android 项目结构、Gradle 配置和现有资源命名，再按设计图落地页面，避免引入与项目配置不兼容的组件或 API。目前无法直接生成可运行代码，因为这张设计图只展示了页面左侧约 350px 宽的裁切区域，右侧的 “JAZ…” 标签和 “Loudne…” 控件都不完整；同时当前会话未提供可访问的 Android 项目工作区，无法确认包名、`minSdk`、Material 版本及 ViewBinding 配置。

请补充以下内容后，我可以严格按要求输出全部完整文件：

1. 未裁切的原始设计图，建议提供 2x/3x PNG。
2. 页面基准尺寸或目标设备尺寸，例如 `360 × 800 dp`。
3. Android 包名，例如 `com.example.equalizer`。
4. 项目使用 Material 2 还是 Material 3。
5. 最低 Android 版本；未指定时我将按 `minSdk 24`、Kotlin、ViewBinding、ConstraintLayout、RecyclerView 实现。

仅凭当前裁切图强行补全右侧区域会涉及猜测，无法满足“严格还原”和“精确色值”的要求。