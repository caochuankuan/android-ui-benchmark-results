我会先检查当前工作区的 Android 项目结构和现有依赖，再按设计图拆分为播放器主布局、可复用 drawable 和 Kotlin 播放状态逻辑。随后会实际构建验证，确保资源引用和 ViewBinding 代码可编译。请提供或挂载 Android 项目工作区。目前我无法访问任何项目文件或终端工具，因此不能可靠地确认包名、`minSdk`、Gradle 配置、ViewBinding 状态及现有主题，也无法按要求完成“放入项目即可运行”的构建验证。

至少需要以下信息：

- 项目包名，例如 `com.example.musicplayer`
- `minSdk` / `targetSdk`
- 当前使用 Material 2、Material 3，还是纯 AndroidX
- 是否已启用 ViewBinding
- 专辑封面原图资源；当前截图中的封面无法仅靠 XML 精确复原

有了项目后，我会直接补齐并验证：

- `res/values/colors.xml`、`dimens.xml`、`styles.xml`
- 全部圆角、描边、进度条、渐变及按钮背景 drawable
- `activity_main.xml`
- `MainActivity.kt`
- 播放/暂停、上一首、下一首、收藏、随机播放、循环模式及进度更新
- 必要的 Gradle/ViewBinding 配置
- Debug 构建结果与可预览入口