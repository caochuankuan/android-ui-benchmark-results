我按截图中约 334 px 宽的应用内容区定位元素，不把黑色手机边框画进页面。下面以 334 dp、字体缩放 1.0 为还原基准；截图没有提供源文件、屏幕密度或字体信息，因此色值和尺寸是视觉匹配值，不能保证等同于设计稿原始参数。

以下是一个独立的 Android Views 工程，使用 JDK 17、Gradle 8.7、Android SDK 35。先列工程配置与静态资源，再列页面和交互代码。

`settings.gradle.kts`
```kotlin
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "Equalizer"
include(":app")
```

`build.gradle.kts`
```kotlin
plugins {
    id("com.android.application") version "8.6.1" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
}
```

`gradle.properties`
```properties
android.useAndroidX=true
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
```

`app/build.gradle.kts`
```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.equalizer"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.equalizer"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures { viewBinding = true }
}
dependencies {
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
}
```

`app/src/main/AndroidManifest.xml`
```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:label="Equalizer" android:theme="@style/EqualizerTheme">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity>
    </application>
</manifest>
```

`app/src/main/res/values/colors.xml`
```xml
<resources>
    <color name="page">#FCF8FD</color>
    <color name="header">#ECE3ED</color>
    <color name="card">#F5EEF6</color>
    <color name="purple">#794483</color>
    <color name="track">#E7DEE8</color>
    <color name="badge">#F5D4F8</color>
    <color name="label_fill">#E7D9EB</color>
    <color name="ink">#211923</color>
    <color name="muted">#514952</color>
    <color name="white">#FFFFFF</color>
</resources>
```

`app/src/main/res/values/styles.xml`
```xml
<resources>
    <style name="EqualizerTheme" parent="@android:style/Theme.Material.Light.NoActionBar">
        <item name="android:windowFullscreen">true</item>
        <item name="android:windowBackground">@color/page</item>
        <item name="android:colorAccent">@color/purple</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:fontFamily">sans</item>
    </style>
    <style name="ToolIcon">
        <item name="android:layout_width">32dp</item>
        <item name="android:layout_height">32dp</item>
        <item name="android:padding">8dp</item>
        <item name="android:background">@drawable/tool_circle</item>
    </style>
</resources>
```

`app/src/main/res/drawable/panel.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/card"/>
    <corners android:radius="19dp"/>
</shape>
```

`app/src/main/res/drawable/chip.xml`
```xml
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape><solid android:color="@color/purple"/><corners android:radius="24dp"/></shape>
    </item>
    <item>
        <shape><solid android:color="@color/white"/><corners android:radius="24dp"/></shape>
    </item>
</selector>
```

`app/src/main/res/drawable/tool_circle.xml`
```xml
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="oval"><solid android:color="@color/purple"/></shape>
    </item>
    <item><shape android:shape="oval"><solid android:color="@color/card"/></shape></item>
</selector>
```

`app/src/main/res/drawable/back.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp" android:height="18dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink" android:strokeWidth="2" android:strokeLineCap="round"
        android:strokeLineJoin="round" android:pathData="M20,12H4 M12,4L4,12L12,20"/>
</vector>
```

`app/src/main/res/drawable/wave.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp" android:height="18dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink" android:strokeWidth="2.4" android:strokeLineCap="round"
        android:pathData="M2,11v2 M7,6v12 M12,2v20 M17,7v10 M22,10v4"/>
</vector>
```

`app/src/main/res/drawable/power.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp" android:height="18dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/white" android:strokeWidth="2.2" android:strokeLineCap="round"
        android:pathData="M12,2v10 M6.2,5.5a9,9 0,1 0,11.6 0"/>
</vector>
```

`app/src/main/res/drawable/thumb_flower.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/white"
        android:pathData="M12,0.5Q14,0.5 15,3Q18,1.8 19.2,4.8Q22.2,5 21.3,8.5Q24,10 22.8,12.3Q24,15 21.1,16.3Q21.7,20 18.3,20Q17,23 14.5,21.6Q12,24.5 9.6,22Q6.3,23.1 5.4,20Q2.2,20 2.9,16.8Q0,15.2 1.3,12.5Q0,9.7 2.8,8.2Q2.1,5 5.2,4.7Q6.4,1.7 9.1,3Q10.2,0.5 12,0.5Z"/>
</vector>
```布局分成三块：固定工具栏、可纵向滚动的均衡器面板，以及保留右侧卡片露出效果的横向列表。预设和效果列表都用 `RecyclerView`；频段按面板实际宽度五等分，避免换屏宽后刻度错位。

`app/src/main/res/layout/activity_main.xml`
```xml
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:background="@color/page" tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/bar" android:layout_width="0dp" android:layout_height="46dp"
        android:background="@color/header" android:paddingStart="11dp" android:paddingEnd="11dp"
        android:paddingBottom="6dp" app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent">
        <ImageButton android:id="@+id/back" style="@style/ToolIcon"
            android:src="@drawable/back" android:contentDescription="Back"
            app:layout_constraintStart_toStartOf="parent" app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent"/>
        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:layout_marginStart="12dp" android:text="Equalizer" android:textSize="18sp"
            android:textStyle="bold" app:layout_constraintStart_toEndOf="@id/back"
            app:layout_constraintTop_toTopOf="@id/back" app:layout_constraintBottom_toBottomOf="@id/back"/>
        <ImageButton android:id="@+id/bands" style="@style/ToolIcon"
            android:src="@drawable/wave" android:contentDescription="Switch frequency range"
            android:layout_marginEnd="15dp" app:layout_constraintEnd_toStartOf="@id/power"
            app:layout_constraintTop_toTopOf="@id/back"/>
        <ImageButton android:id="@+id/power" style="@style/ToolIcon"
            android:src="@drawable/power" android:contentDescription="Equalizer power"
            app:layout_constraintEnd_toEndOf="parent" app:layout_constraintTop_toTopOf="@id/back"/>
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView android:layout_width="0dp" android:layout_height="0dp"
        android:scrollbars="none" app:layout_constraintTop_toBottomOf="@id/bar"
        app:layout_constraintBottom_toBottomOf="parent" app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">
        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content"
            android:orientation="vertical" android:paddingBottom="4dp">
            <androidx.recyclerview.widget.RecyclerView android:id="@+id/presets"
                android:layout_width="match_parent" android:layout_height="54dp"
                android:paddingTop="9dp" android:paddingBottom="8dp" android:orientation="horizontal"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                tools:listitem="@layout/item_preset" tools:itemCount="5"/>
            <com.example.equalizer.BandPanel android:id="@+id/panel"
                android:layout_width="match_parent" android:layout_height="304dp"
                android:layout_marginHorizontal="12dp" android:background="@drawable/panel"/>
            <androidx.recyclerview.widget.RecyclerView android:id="@+id/effects"
                android:layout_width="match_parent" android:layout_height="164dp"
                android:layout_marginTop="11dp" android:paddingStart="10dp" android:paddingEnd="10dp"
                android:clipToPadding="false" android:orientation="horizontal"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                tools:listitem="@layout/item_effect" tools:itemCount="3"/>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

`app/src/main/res/layout/item_preset.xml`
```xml
<TextView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/name" android:layout_width="wrap_content" android:layout_height="37dp"
    android:layout_marginEnd="8dp" android:minWidth="56dp" android:paddingHorizontal="12dp"
    android:gravity="center" android:textSize="14sp" android:fontFamily="sans-serif-medium"
    android:background="@drawable/chip" tools:text="ROCK"/>
```

`app/src/main/res/drawable/toggle.xml`
```xml
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <layer-list>
            <item><shape><solid android:color="@color/purple"/><corners android:radius="12dp"/></shape></item>
            <item android:gravity="right|center_vertical" android:right="3dp" android:width="14dp" android:height="14dp">
                <shape android:shape="oval"><solid android:color="@color/white"/></shape>
            </item>
        </layer-list>
    </item>
    <item>
        <layer-list>
            <item><shape><solid android:color="@color/track"/><corners android:radius="12dp"/>
                <stroke android:width="1dp" android:color="@color/muted"/></shape></item>
            <item android:gravity="left|center_vertical" android:left="5dp" android:width="10dp" android:height="10dp">
                <shape android:shape="oval"><solid android:color="@color/muted"/></shape>
            </item>
        </layer-list>
    </item>
</selector>
```

`app/src/main/res/layout/item_effect.xml`
```xml
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto" xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="115dp" android:layout_height="164dp" android:layout_marginEnd="10dp"
    android:background="@drawable/panel">
    <com.example.equalizer.EffectDial android:id="@+id/dial"
        android:layout_width="96dp" android:layout_height="94dp" android:layout_marginTop="6dp"
        app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"/>
    <ToggleButton android:id="@+id/toggle" android:layout_width="32dp" android:layout_height="20dp"
        android:layout_marginTop="106dp" android:minHeight="0dp" android:minWidth="0dp"
        android:padding="0dp" android:textOn="" android:textOff="" android:stateListAnimator="@null"
        android:backgroundTint="@null" android:background="@drawable/toggle"
        app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"/>
    <TextView android:id="@+id/name" android:layout_width="wrap_content" android:layout_height="wrap_content"
        android:layout_marginBottom="9dp" android:textSize="14sp" tools:text="Bass Boost"
        app:layout_constraintBottom_toBottomOf="parent" app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>
</androidx.constraintlayout.widget.ConstraintLayout>
```下面两个自定义 View 只负责标准控件不容易还原的部分：花形滑块随增益移动，效果旋钮的波纹沿圆弧延伸。频段支持上下拖动，页面底部的两个圆点可切换频段组；旋钮直接拖动即可改变百分比。

`app/src/main/java/com/example/equalizer/Controls.kt`
```kotlin
package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

abstract class PaintedControl(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    protected val density = resources.displayMetrics.density
    protected val pen = Paint(Paint.ANTI_ALIAS_FLAG)
    protected val w get() = width / density
    protected fun color(id: Int) = context.getColor(id)
    protected fun fill(id: Int) {
        pen.style = Paint.Style.FILL
        pen.color = color(id)
    }
    protected fun label(c: Canvas, text: String, x: Float, y: Float, sp: Float, bold: Boolean = false) {
        fill(R.color.ink)
        pen.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        pen.textSize = sp * resources.displayMetrics.scaledDensity / density
        pen.textAlign = Paint.Align.CENTER
        c.drawText(text, x, y - (pen.ascent() + pen.descent()) / 2f, pen)
    }
    final override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.scale(density, density)
        paintControl(canvas)
        canvas.restore()
    }
    protected abstract fun paintControl(c: Canvas)
    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

class BandPanel(context: Context, attrs: AttributeSet?) : PaintedControl(context, attrs) {
    var preset = "POP"
    var gains = intArrayOf(-1, 2, 4, 5, 5, 3, 1, 0, 2, 4)
    var page = 0
    var onEdit: () -> Unit = {}
    private val hz = listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz",
        "1kHz", "2kHz", "4kHz", "8kHz", "16kHz")
    private val flower = context.getDrawable(R.drawable.thumb_flower)!!
    private val step get() = (w - 16f) / 5f
    private var active = -1
    init { isClickable = true }
    fun flip() {
        page = 1 - page
        invalidate()
    }
    override fun paintControl(c: Canvas) {
        val mid = w / 2
        val pill = max(27f, preset.length * 4.5f + 10f)
        fill(R.color.label_fill)
        c.drawRoundRect(mid-pill, 16f, mid+pill, 46f, 15f, 15f, pen)
        label(c, preset, mid, 31f, 14f, true)
        for (i in 0 until 5) {
            val x = 8f + step * (i + 0.5f)
            val index = page * 5 + i
            val v = gains[index]
            val top = 155f - v * 4.15f
            fill(R.color.badge)
            c.drawCircle(x, 72f, 15f, pen)
            label(c, if (v > 0) "+$v" else "$v", x, 72f, 10f, true)
            fill(R.color.track)
            c.drawRoundRect(x-15.5f, 93f, x+15.5f, 247f, 16f, 16f, pen)
            fill(R.color.purple)
            c.drawRoundRect(x-15.5f, top, x+15.5f, 247f, 16f, 16f, pen)
            c.save()
            c.translate(x - 8f, top + 7.5f)
            flower.setBounds(0, 0, 16, 16)
            flower.draw(c)
            c.restore()
            label(c, hz[index], x, 260f, 10f)
        }
        for (i in 0..1) {
            fill(if (page == i) R.color.purple else R.color.track)
            c.drawCircle(mid - 6f + i*13f, 285f, if (page == i) 4f else 3f, pen)
        }
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (!isEnabled) return false
        val x = e.x / density
        val y = e.y / density
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (y >= 270f) { active = -2; return true }
                if (y !in 90f..250f) return false
                active = page * 5 + ((x - 8f) / step).toInt().coerceIn(0, 4)
                parent.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_UP -> {
                if (active == -2 && y >= 270f) flip()
                active = -1
                parent.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                active = -1
                parent.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        if (active >= 0) {
            val value = ((170.5f-y)/4.15f).roundToInt().coerceIn(-15, 15)
            if (gains[active] != value) {
                gains[active] = value
                preset = "CUSTOM"
                onEdit()
                invalidate()
            }
        }
        return true
    }
}

class EffectDial(context: Context, attrs: AttributeSet?) : PaintedControl(context, attrs) {
    var value = 29
    var engaged = true
    var onValue: (Int) -> Unit = {}
    private val path = Path()
    private var initialY = 0f
    private var initialValue = 0
    init { isClickable = true }
    override fun paintControl(c: Canvas) {
        val x = w / 2
        val y = 50f
        val r = 43.5f
        fill(R.color.track)
        pen.style = Paint.Style.STROKE
        pen.strokeWidth = 3f
        pen.strokeCap = Paint.Cap.ROUND
        c.drawArc(x-r, y-r, x+r, y+r, 136f, 268f, false, pen)
        val fraction = if (engaged) value / 100f else 0f
        pen.color = color(if (engaged) R.color.purple else R.color.muted)
        path.reset()
        var endX = x
        var endY = y
        for (i in 0..120) {
            val t = i / 120.0
            val angle = Math.toRadians(136.0 + 268 * fraction * t)
            val radius = r + 2.1 * sin(2 * PI * t * fraction * 15) * sin(PI * t)
            endX = x + (cos(angle) * radius).toFloat()
            endY = y + (sin(angle) * radius).toFloat()
            if (i == 0) path.moveTo(endX, endY) else path.lineTo(endX, endY)
        }
        c.drawPath(path, pen)
        pen.style = Paint.Style.FILL
        c.drawCircle(endX, endY, 6.3f, pen)
        label(c, "${if (engaged) value else 0}%", x, y, 16f)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (!isEnabled || !engaged) return false
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                initialY = e.y
                initialValue = value
                parent.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                value = (initialValue + (initialY-e.y)/density).roundToInt().coerceIn(0, 100)
                onValue(value)
                invalidate()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent.requestDisallowInterceptTouchEvent(false)
                if (e.actionMasked == MotionEvent.ACTION_UP) performClick()
            }
        }
        return true
    }
}
````app/src/main/java/com/example/equalizer/MainActivity.kt`
```kotlin
package com.example.equalizer

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.*

class MainActivity : Activity() {
    private lateinit var b: ActivityMainBinding
    private val curves = linkedMapOf(
        "FLAT" to IntArray(10),
        "ROCK" to intArrayOf(5, 4, 2, 0, -2, -1, 2, 4, 5, 4),
        "POP" to intArrayOf(-1, 2, 4, 5, 5, 3, 1, 0, 2, 4),
        "HIP HOP" to intArrayOf(6, 5, 3, 1, -1, -1, 1, 2, 3, 4),
        "JAZZ" to intArrayOf(3, 2, 1, 2, -1, -1, 0, 2, 3, 4))
    private val names = listOf("Bass Boost", "Virtualizer", "Loudness")
    private var amounts = intArrayOf(29, 0, 0)
    private var switches = booleanArrayOf(true, false, false)
    private var powered = true

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.panel.preset = state?.getString("preset") ?: "POP"
        b.panel.gains = state?.getIntArray("gains") ?: curves.getValue("POP").clone()
        b.panel.page = state?.getInt("page") ?: 0
        powered = state?.getBoolean("power", true) ?: true
        amounts = state?.getIntArray("amounts") ?: amounts
        switches = state?.getBooleanArray("switches") ?: switches
        b.presets.adapter = Rows(curves.size, { ItemPresetBinding.inflate(layoutInflater, it, false).root }) { v, i ->
            val t = ItemPresetBinding.bind(v).root
            val key = curves.keys.elementAt(i)
            t.text = key; t.isSelected = key == b.panel.preset; t.isEnabled = powered
            t.setTextColor(getColor(if (t.isSelected) R.color.white else R.color.ink))
            t.setOnClickListener { b.panel.preset = key; b.panel.gains = curves.getValue(key).clone(); refresh() }
        }
        b.effects.adapter = Rows(names.size, { ItemEffectBinding.inflate(LayoutInflater.from(it.context), it, false).root }) { v, i ->
            val row = ItemEffectBinding.bind(v)
            row.name.text = names[i]; row.toggle.contentDescription = names[i]
            row.toggle.setOnCheckedChangeListener(null)
            row.toggle.isChecked = switches[i]; row.toggle.isEnabled = powered
            row.dial.engaged = switches[i]; row.dial.value = amounts[i]; row.dial.isEnabled = powered
            row.dial.contentDescription = "${names[i]} intensity"; row.dial.invalidate()
            row.dial.onValue = { amounts[i] = it }
            row.toggle.setOnCheckedChangeListener { _, on -> switches[i] = on; row.dial.engaged = on; row.dial.invalidate() }
        }
        b.panel.onEdit = { b.presets.adapter?.notifyDataSetChanged() }
        b.back.setOnClickListener { finish() }; b.bands.setOnClickListener { b.panel.flip() }
        b.power.setOnClickListener { powered = !powered; refresh() }; refresh()
    }
    private fun refresh() {
        b.power.isSelected = powered; b.power.setColorFilter(getColor(if (powered) R.color.white else R.color.ink))
        b.panel.isEnabled = powered; b.bands.isEnabled = powered; b.panel.invalidate()
        listOf(b.panel, b.presets, b.effects).forEach { it.alpha = if (powered) 1f else 0.48f }
        b.presets.adapter?.notifyDataSetChanged(); b.effects.adapter?.notifyDataSetChanged()
    }
    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putString("preset", b.panel.preset); out.putIntArray("gains", b.panel.gains); out.putInt("page", b.panel.page)
        out.putBoolean("power", powered); out.putIntArray("amounts", amounts); out.putBooleanArray("switches", switches)
    }
    private class Rows(val count: Int, val create: (ViewGroup) -> View, val bind: (View, Int) -> Unit) : RecyclerView.Adapter<Rows.Holder>() {
        class Holder(v: View) : RecyclerView.ViewHolder(v)
        override fun getItemCount() = count
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(create(parent))
        override fun onBindViewHolder(holder: Holder, position: Int) = bind(holder.itemView, position)
    }
}
```

默认状态为截图中的 **POP**：前五段增益为 `-1 / +2 / +4 / +5 / +5`，Bass Boost 开启且为 `29%`。这是可交互的 Mock 页面，不会修改设备音效。可用 `gradle :app:assembleDebug` 构建；当前未执行编译或模拟器逐像素比对。