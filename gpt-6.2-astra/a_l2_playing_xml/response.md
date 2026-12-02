我会按图中封面、时间轴和两排控制键的相对位置做布局。封面是独立位图素材，下面会给出从参考截图裁切的方式，让预览和运行使用同一张图。以 **360dp 宽、字体缩放 1.0** 为还原基准：封面左右留白约 22dp，宽高比 1:1，圆角 16dp；主播放键高 72dp，底部三个模式键共用一个浅色外框。页面使用 `ScrollView + ConstraintLayout`，播放队列打开后使用 `RecyclerView`，不会在默认界面多出一段列表。

有两个还原边界：截图没有提供设备密度或设计源文件，因此 dp、sp 和颜色是按参考图反推的值，不是原稿标注值。**要得到图中完全相同的封面，请把题图作为项目根目录的 `reference.png`**；构建配置会按原图坐标裁切。没有该文件时会联网查询《Husn》的发行封面，第一次 Gradle 同步需要网络。以下是完整的最小工程文件，使用 JDK 17、Gradle 8.7。当前没有实际执行 Android 构建或截图比对。

**`settings.gradle.kts`**
```kotlin
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { google(); mavenCentral() } }
rootProject.name = "HusnPlayer"
include(":app")
```

**`gradle.properties`**
```properties
android.useAndroidX=true
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
```

**`app/build.gradle.kts`**
```kotlin
import groovy.json.JsonSlurper
import java.net.URL
import javax.imageio.ImageIO
plugins { id("com.android.application") version "8.5.2"; id("org.jetbrains.kotlin.android") version "1.9.24" }
val assetsDir = layout.buildDirectory.dir("generated/playerRes").get().asFile
val cover = assetsDir.resolve("drawable-nodpi/husn.png")
val reference = rootProject.file("reference.png")
if (!cover.exists() || reference.exists() && reference.lastModified() > cover.lastModified()) {
    cover.parentFile.mkdirs()
    val image = if (reference.exists()) {
        val src = ImageIO.read(reference)
        src.getSubimage(18 * src.width / 286, 64 * src.height / 581, 246 * src.width / 286, 246 * src.height / 581)
    } else {
        val json = JsonSlurper().parse(URL("https://itunes.apple.com/search?term=anuv%20jain%20husn&country=IN&entity=song&limit=10")) as Map<*, *>
        val song = (json["results"] as List<*>).filterIsInstance<Map<*, *>>().firstOrNull { it["trackName"].toString().equals("Husn", true) && it["artistName"].toString().contains("Anuv Jain", true) } ?: error("未找到发行封面，请在根目录提供 reference.png")
        ImageIO.read(URL(song["artworkUrl100"].toString().replace("100x100bb", "600x600bb")))
    }
    check(ImageIO.write(image, "png", cover))
}
android { namespace = "com.example.husn"; compileSdk = 34; defaultConfig { applicationId = "com.example.husn"; minSdk = 26; targetSdk = 34; versionCode = 1; versionName = "1.0" }; buildFeatures { viewBinding = true }; sourceSets["main"].res.srcDir(assetsDir) }
dependencies { implementation("androidx.constraintlayout:constraintlayout:2.1.4"); implementation("androidx.recyclerview:recyclerview:1.3.2") }
```

**`app/src/main/AndroidManifest.xml`**
```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application android:label="Now Playing" android:theme="@android:style/Theme.Material.Light.NoActionBar"><activity android:name=".MainActivity" android:exported="true"><intent-filter><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/></intent-filter></activity></application></manifest>
```

**`app/src/main/res/values/colors.xml`**
```xml
<resources>
    <color name="ink">#095749</color><color name="transport">#126B59</color><color name="ice">#A9CBDF</color><color name="night">#102B3B</color>
    <color name="mint">#87C9B6</color><color name="mist">#9CC4B7</color><color name="sea">#7CBDAC</color><color name="glass">#BFDCD2</color><color name="rim">#D9EBE4</color><color name="track">#66FFFFFF</color>
</resources>
```

**`app/src/main/res/drawable/surface.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"><corners android:radius="32dp"/><gradient android:angle="315" android:startColor="@color/mint" android:centerColor="@color/mist" android:endColor="@color/sea"/></shape>
```

**`app/src/main/res/drawable/key.xml`**
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#22095749"><item><shape><solid android:color="@color/glass"/><corners android:radius="48dp"/></shape></item></ripple>
```

**`app/src/main/res/drawable/soft_square.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"><solid android:color="@color/ice"/><corners android:radius="23dp"/></shape>
```

**`app/src/main/res/drawable/cover_frame.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"><solid android:color="@color/transport"/><corners android:radius="16dp"/></shape>
```

**`app/src/main/res/drawable/group_left.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"><solid android:color="@color/glass"/><corners android:topLeftRadius="28dp" android:bottomLeftRadius="28dp" android:topRightRadius="6dp" android:bottomRightRadius="6dp"/></shape>
```

**`app/src/main/res/drawable/group_right.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"><solid android:color="@color/glass"/><corners android:topLeftRadius="6dp" android:bottomLeftRadius="6dp" android:topRightRadius="28dp" android:bottomRightRadius="28dp"/></shape>
```

**`app/src/main/res/drawable/mode_frame.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"><solid android:color="#CFE1DA"/><stroke android:width="2dp" android:color="@color/rim"/><corners android:radius="40dp"/></shape>
```

**`app/src/main/res/drawable/thumb.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval"><size android:width="15dp" android:height="15dp"/><solid android:color="@color/ink"/></shape>
```

**`app/src/main/res/values/styles.xml`**
```xml
<resources>
    <style name="Label"><item name="android:layout_width">wrap_content</item><item name="android:layout_height">wrap_content</item><item name="android:textColor">@color/ink</item><item name="android:includeFontPadding">false</item><item name="android:fontFamily">sans-serif-medium</item></style>
    <style name="Key" parent="Label"><item name="android:layout_width">44dp</item><item name="android:layout_height">44dp</item><item name="android:gravity">center</item><item name="android:textSize">22sp</item><item name="android:background">@drawable/key</item><item name="android:foreground">?android:attr/selectableItemBackgroundBorderless</item><item name="android:focusable">true</item></style>
    <style name="WideKey" parent="Key"><item name="android:layout_width">0dp</item><item name="android:layout_height">match_parent</item><item name="android:layout_weight">1</item><item name="android:layout_marginHorizontal">2dp</item></style>
</resources>
```

**`app/src/main/res/layout/activity_main.xml`**
```xml
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android" xmlns:app="http://schemas.android.com/apk/res-auto" xmlns:tools="http://schemas.android.com/tools" android:layout_width="match_parent" android:layout_height="match_parent" android:background="#202525" android:paddingHorizontal="3dp" android:fillViewport="true" android:scrollbars="none" tools:context=".MainActivity">
<androidx.constraintlayout.widget.ConstraintLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:background="@drawable/surface" android:paddingHorizontal="14dp" android:paddingBottom="10dp">
    <TextView android:id="@+id/down" style="@style/Key" android:layout_width="40dp" android:layout_height="40dp" android:layout_marginTop="16dp" android:text="⌄" android:contentDescription="Close player" app:layout_constraintStart_toStartOf="parent" app:layout_constraintTop_toTopOf="parent"/>
    <TextView style="@style/Label" android:text="Now Playing" android:textSize="16sp" android:layout_marginStart="18dp" app:layout_constraintStart_toEndOf="@id/down" app:layout_constraintTop_toTopOf="@id/down" app:layout_constraintBottom_toBottomOf="@id/down"/>
    <TextView android:id="@+id/output" style="@style/Key" android:layout_height="38dp" android:background="@drawable/group_left" android:text="♫" android:contentDescription="Audio output" android:layout_marginEnd="4dp" app:layout_constraintEnd_toStartOf="@id/queue" app:layout_constraintTop_toTopOf="@id/down"/>
    <TextView android:id="@+id/queue" style="@style/Key" android:layout_height="38dp" android:background="@drawable/group_right" android:text="≡♪" android:textSize="17sp" android:contentDescription="Play queue" app:layout_constraintEnd_toEndOf="parent" app:layout_constraintTop_toTopOf="@id/down"/>
    <ImageView android:id="@+id/cover" android:layout_width="0dp" android:layout_height="0dp" android:layout_marginHorizontal="5dp" android:layout_marginTop="24dp" android:background="@drawable/cover_frame" android:src="@drawable/husn" android:scaleType="centerCrop" android:contentDescription="Husn, Anuv Jain" app:layout_constraintDimensionRatio="1:1" app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent" app:layout_constraintTop_toBottomOf="@id/down" tools:src="@drawable/husn"/>
    <TextView android:id="@+id/title" style="@style/Label" android:layout_marginTop="29dp" android:text="Husn" android:textStyle="bold" android:textSize="24sp" app:layout_constraintTop_toBottomOf="@id/cover" app:layout_constraintStart_toStartOf="@id/cover"/>
    <TextView android:id="@+id/artist" style="@style/Label" android:layout_marginTop="3dp" android:text="Anuv Jain" android:fontFamily="sans-serif" android:textSize="18sp" app:layout_constraintStart_toStartOf="@id/title" app:layout_constraintTop_toBottomOf="@id/title"/>
    <TextView android:id="@+id/details" style="@style/Key" android:text="♬" android:contentDescription="Track information" android:background="@drawable/group_left" android:layout_marginEnd="2dp" app:layout_constraintEnd_toStartOf="@id/more" app:layout_constraintTop_toTopOf="@id/title" app:layout_constraintBottom_toBottomOf="@id/artist"/>
    <TextView android:id="@+id/more" style="@style/Key" android:text="⋮" android:contentDescription="More options" android:background="@drawable/group_right" app:layout_constraintEnd_toEndOf="parent" app:layout_constraintTop_toTopOf="@id/details"/>
    <SeekBar android:id="@+id/seek" android:layout_width="0dp" android:layout_height="36dp" android:layout_marginTop="10dp" android:paddingHorizontal="7dp" android:max="217" android:progress="4" android:progressTint="@color/ink" android:progressBackgroundTint="#477D70" android:thumb="@drawable/thumb" android:contentDescription="Playback position" app:layout_constraintStart_toStartOf="@id/cover" app:layout_constraintEnd_toEndOf="@id/cover" app:layout_constraintTop_toBottomOf="@id/artist"/>
    <TextView android:id="@+id/elapsed" style="@style/Label" android:text="00:04" android:textSize="13sp" android:layout_marginTop="5dp" app:layout_constraintStart_toStartOf="@id/cover" app:layout_constraintTop_toBottomOf="@id/seek"/>
    <TextView style="@style/Label" android:text="HI-RES LOSSLESS" android:textSize="11sp" android:paddingHorizontal="9dp" android:paddingVertical="2dp" android:background="@drawable/key" android:backgroundTint="#81B3A5" app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent" app:layout_constraintTop_toTopOf="@id/elapsed" app:layout_constraintBottom_toBottomOf="@id/elapsed"/>
    <TextView android:id="@+id/duration" style="@style/Label" android:text="03:37" android:textSize="13sp" app:layout_constraintEnd_toEndOf="@id/cover" app:layout_constraintTop_toTopOf="@id/elapsed"/>
    <LinearLayout android:id="@+id/transport" android:layout_width="0dp" android:layout_height="72dp" android:layout_marginHorizontal="8dp" android:layout_marginTop="31dp" app:layout_constraintTop_toBottomOf="@id/elapsed" app:layout_constraintStart_toStartOf="@id/cover" app:layout_constraintEnd_toEndOf="@id/cover">
        <TextView android:id="@+id/prev" style="@style/WideKey" android:text="|◀︎" android:textSize="16sp" android:textColor="#FFFFFF" android:backgroundTint="@color/transport" android:contentDescription="Previous track"/>
        <TextView android:id="@+id/play" style="@style/WideKey" android:text="❚❚" android:textColor="@color/night" android:background="@drawable/soft_square" android:contentDescription="Pause"/>
        <TextView android:id="@+id/next" style="@style/WideKey" android:text="▶︎|" android:textSize="16sp" android:textColor="#FFFFFF" android:backgroundTint="@color/transport" android:contentDescription="Next track"/>
    </LinearLayout>
    <LinearLayout android:layout_width="0dp" android:layout_height="60dp" android:layout_marginHorizontal="23dp" android:layout_marginTop="20dp" android:padding="5dp" android:background="@drawable/mode_frame" app:layout_constraintStart_toStartOf="@id/cover" app:layout_constraintEnd_toEndOf="@id/cover" app:layout_constraintTop_toBottomOf="@id/transport">
        <TextView android:id="@+id/shuffle" style="@style/WideKey" android:text="⤨" android:textColor="#182C27" android:background="@drawable/group_left" android:backgroundTint="#C7D8D2" android:contentDescription="Shuffle"/>
        <TextView android:id="@+id/repeat" style="@style/WideKey" android:text="⇄" android:textColor="#182C27" android:background="@drawable/cover_frame" android:backgroundTint="#C7D8D2" android:contentDescription="Repeat"/>
        <TextView android:id="@+id/heart" style="@style/WideKey" android:text="♡" android:textColor="#182C27" android:background="@drawable/group_right" android:backgroundTint="#C7D8D2" android:contentDescription="Favorite"/>
    </LinearLayout>
</androidx.constraintlayout.widget.ConstraintLayout>
</ScrollView>
```

**`app/src/main/res/layout/item_track.xml`**
```xml
<TextView xmlns:android="http://schemas.android.com/apk/res/android" xmlns:tools="http://schemas.android.com/tools" android:id="@+id/name" android:layout_width="match_parent" android:layout_height="64dp" android:gravity="center_vertical" android:paddingHorizontal="24dp" android:textSize="16sp" android:textColor="@color/ink" android:background="?android:attr/selectableItemBackground" tools:text="Husn · Anuv Jain     03:37"/>
```

**`app/src/main/java/com/example/husn/MainActivity.kt`**
```kotlin
package com.example.husn

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.SeekBar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.husn.databinding.ActivityMainBinding
import com.example.husn.databinding.ItemTrackBinding
import java.util.Locale

private data class Track(val name: String, val artist: String, val seconds: Int)
private fun time(s: Int) = String.format(Locale.ROOT, "%02d:%02d", s / 60, s % 60)

class MainActivity : Activity() {
    private lateinit var b: ActivityMainBinding
    private val tracks = listOf(Track("Husn", "Anuv Jain", 217), Track("Husn (Demo)", "Anuv Jain", 174), Track("Husn (Instrumental)", "Anuv Jain", 203))
    private val handler = Handler(Looper.getMainLooper())
    private var index = 0
    private var position = 4
    private var playing = true
    private var shuffle = false
    private var repeat = false
    private var dragging = false
    private val favorites = mutableSetOf<Int>()
    private val tick = object : Runnable {
        override fun run() {
            if (playing && !dragging) {
                if (position < tracks[index].seconds) position++ else select(if (repeat) index else following())
                render()
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.cover.clipToOutline = true
        state?.let { index = it.getInt("index"); position = it.getInt("position"); playing = it.getBoolean("playing"); shuffle = it.getBoolean("shuffle"); repeat = it.getBoolean("repeat"); favorites.addAll(it.getIntArray("favorites").orEmptyList()) }
        b.down.setOnClickListener { finish() }
        b.play.setOnClickListener { playing = !playing; render() }
        b.next.setOnClickListener { select(following()) }
        b.prev.setOnClickListener { select(if (position > 3) index else (index + tracks.size - 1) % tracks.size) }
        b.shuffle.setOnClickListener { shuffle = !shuffle; render() }
        b.repeat.setOnClickListener { repeat = !repeat; render() }
        b.heart.setOnClickListener { if (!favorites.add(index)) favorites.remove(index); render() }
        b.output.setOnClickListener { message("Audio output", "This device") }
        b.details.setOnClickListener { val t = tracks[index]; message(t.name, "${t.artist}\n${time(t.seconds)} · HI-RES LOSSLESS") }
        b.queue.setOnClickListener { showQueue() }
        b.more.setOnClickListener {
            PopupMenu(this, b.more).apply {
                menu.add("Play queue").setOnMenuItemClickListener { showQueue(); true }
                menu.add("Track information").setOnMenuItemClickListener { b.details.performClick(); true }
            }.show()
        }
        b.seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, value: Int, user: Boolean) { if (user) { position = value; b.elapsed.text = time(value) } }
            override fun onStartTrackingTouch(bar: SeekBar) { dragging = true }
            override fun onStopTrackingTouch(bar: SeekBar) { dragging = false }
        })
        render()
    }

    private fun IntArray?.orEmptyList(): List<Int> = this?.toList() ?: emptyList()
    private fun following() = if (shuffle) tracks.indices.filter { it != index }.random() else (index + 1) % tracks.size
    private fun select(i: Int) { index = i; position = 0; playing = true; render() }
    private fun message(title: String, text: String) { AlertDialog.Builder(this).setTitle(title).setMessage(text).setPositiveButton("OK", null).show() }
    private fun render() = with(b) {
        val t = tracks[index]
        title.text = t.name; artist.text = t.artist; duration.text = time(t.seconds); elapsed.text = time(position)
        seek.max = t.seconds; seek.progress = position
        play.text = if (playing) "❚❚" else "▶︎"; play.contentDescription = if (playing) "Pause" else "Play"
        heart.text = if (index in favorites) "♥" else "♡"
        this.shuffle.setTextColor(if (this@MainActivity.shuffle) 0xff008461.toInt() else 0xff182c27.toInt())
        this.repeat.setTextColor(if (this@MainActivity.repeat) 0xff008461.toInt() else 0xff182c27.toInt())
    }
    private fun showQueue() {
        val list = RecyclerView(this).apply { layoutManager = LinearLayoutManager(this@MainActivity) }
        val dialog = AlertDialog.Builder(this).setTitle("Play queue").setView(list).setNegativeButton("Close", null).create()
        list.adapter = QueueAdapter(tracks) { select(it); dialog.dismiss() }
        dialog.show()
    }
    override fun onResume() { super.onResume(); handler.postDelayed(tick, 1000) }
    override fun onPause() { handler.removeCallbacks(tick); super.onPause() }
    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putInt("index", index); out.putInt("position", position); out.putBoolean("playing", playing)
        out.putBoolean("shuffle", shuffle); out.putBoolean("repeat", repeat); out.putIntArray("favorites", favorites.toIntArray())
    }
}

private class QueueAdapter(private val tracks: List<Track>, private val choose: (Int) -> Unit) : RecyclerView.Adapter<QueueAdapter.Row>() {
    class Row(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, type: Int) = Row(ItemTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun getItemCount() = tracks.size
    override fun onBindViewHolder(holder: Row, position: Int) {
        val t = tracks[position]
        holder.binding.root.text = "${t.name} · ${t.artist}     ${time(t.seconds)}"
        holder.binding.root.setOnClickListener { choose(position) }
    }
}
```

播放状态、进度拖动、切歌、队列选择、循环、随机和收藏均为本地 Mock 交互，不会播放音频。小图标使用系统字形近似，具体轮廓会随设备字体变化；像素级验收时应以设计原始矢量图标替换。