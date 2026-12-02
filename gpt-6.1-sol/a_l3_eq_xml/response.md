下面提供一个可运行的 Android 示例，使用 **XML + Kotlin + ViewBinding**，包含顶部操作栏、横向音效预设、五段可拖动均衡器、分页指示器，以及可横向滚动的音效控制卡片。

以截图宽度为基准，将页面适配到 **360dp**：左右留白 16dp，主面板圆角 22dp，主紫色为 `#7D4184`。截图中的色值会受到缩放、抗锯齿及显示环境影响，以下使用按截图视觉取样的近似值；截图本身没有明显渐变或投影，因此保留纯色、低层次差异的效果。

支持以下交互：

- 点击预设，更新五段均衡器数值。
- 上下拖动频段滑块，调节 `-12～+12 dB`。
- 点击右上角电源，切换启用状态。
- 拖动下方旋钮，改变百分比。
- 点击音效开关，切换启用状态。
- 页面支持纵向滚动，预设和音效卡片支持横向滚动。

项目包名为 `com.example.equalizer`，使用 JDK 17。以下为完整文件。

### 1. `settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Equalizer"
include(":app")
```

### 2. `build.gradle.kts`

```kotlin
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}
```

### 3. `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

### 4. `app/build.gradle.kts`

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

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
}
```

### 5. `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:label="Equalizer"
        android:supportsRtl="true"
        android:theme="@style/Theme.Equalizer">

        <activity
            android:name=".MainActivity"
            android:exported="true">

            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>

        </activity>
    </application>

</manifest>
```

### 6. `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="window_background">#242525</color>
    <color name="page_background">#FFFAFF</color>
    <color name="toolbar_background">#ECE3EC</color>
    <color name="panel_background">#F6EFF7</color>

    <color name="primary">#7D4184</color>
    <color name="primary_disabled">#BFA7C2</color>

    <color name="text_primary">#211B23</color>
    <color name="text_secondary">#443B48</color>

    <color name="preset_normal">#FFFCFF</color>
    <color name="preset_title_background">#E8DAEC</color>

    <color name="band_track">#E7DEE9</color>
    <color name="band_bubble">#F6D6FA</color>

    <color name="knob_track">#E7E0EA</color>
    <color name="knob_inactive">#4D4650</color>

    <color name="switch_track_off">#E7E0E9</color>
    <color name="switch_border_off">#817985</color>
    <color name="switch_thumb_off">#8A828D</color>

    <color name="page_dot_inactive">#E6DFE9</color>
    <color name="white">#FFFFFF</color>
    <color name="transparent">#00000000</color>
</resources>
```

### 7. `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.Equalizer" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowActionModeOverlay">true</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:statusBarColor">@color/page_background</item>
        <item name="android:navigationBarColor">@color/page_background</item>
        <item name="android:windowLightNavigationBar">true</item>
        <item name="android:windowBackground">@color/window_background</item>
        <item name="android:colorAccent">@color/primary</item>
        <item name="colorAccent">@color/primary</item>
        <item name="android:windowNoTitle">true</item>
    </style>

</resources>
```

### 8. `app/src/main/res/drawable/bg_screen.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/page_background" />

    <corners
        android:topLeftRadius="32dp"
        android:topRightRadius="32dp"
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp" />

</shape>
```

### 9. `app/src/main/res/drawable/bg_panel.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/panel_background" />
    <corners android:radius="22dp" />

</shape>
```

### 10. `app/src/main/res/drawable/bg_circle_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">

    <solid android:color="@color/panel_background" />

</shape>
```

### 11. `app/src/main/res/drawable/bg_power.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_selected="true">
        <shape android:shape="oval">
            <solid android:color="@color/primary" />
        </shape>
    </item>

    <item>
        <shape android:shape="oval">
            <solid android:color="@color/primary_disabled" />
        </shape>
    </item>

</selector>
```

### 12. `app/src/main/res/drawable/bg_preset.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/primary" />
            <corners android:radius="22dp" />
        </shape>
    </item>

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/preset_normal" />
            <corners android:radius="22dp" />
        </shape>
    </item>

</selector>
```

### 13. `app/src/main/res/color/preset_text.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:state_selected="true"
        android:color="@color/white" />
    <item android:color="@color/text_primary" />
</selector>
```

### 14. `app/src/main/res/drawable/bg_panel_title.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/preset_title_background" />
    <corners android:radius="20dp" />

</shape>
```

### 15. `app/src/main/res/drawable/bg_band_bubble.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">

    <solid android:color="@color/band_bubble" />

</shape>
```

### 16. `app/src/main/res/drawable/bg_page_dot_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">

    <solid android:color="@color/primary" />

</shape>
```

### 17. `app/src/main/res/drawable/bg_page_dot_inactive.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">

    <solid android:color="@color/page_dot_inactive" />

</shape>
```

### 18. `app/src/main/res/drawable/bg_switch_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_checked="true">
        <shape android:shape="rectangle">
            <size
                android:width="34dp"
                android:height="20dp" />
            <solid android:color="@color/primary" />
            <corners android:radius="10dp" />
        </shape>
    </item>

    <item>
        <shape android:shape="rectangle">
            <size
                android:width="34dp"
                android:height="20dp" />
            <solid android:color="@color/switch_track_off" />
            <stroke
                android:width="1dp"
                android:color="@color/switch_border_off" />
            <corners android:radius="10dp" />
        </shape>
    </item>

</selector>
```

### 19. `app/src/main/res/drawable/bg_switch_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_checked="true">
        <inset
            android:insetLeft="3dp"
            android:insetTop="3dp"
            android:insetRight="3dp"
            android:insetBottom="3dp">

            <shape android:shape="oval">
                <size
                    android:width="14dp"
                    android:height="14dp" />
                <solid android:color="@color/white" />
            </shape>

        </inset>
    </item>

    <item>
        <inset
            android:insetLeft="4dp"
            android:insetTop="4dp"
            android:insetRight="4dp"
            android:insetBottom="4dp">

            <shape android:shape="oval">
                <size
                    android:width="12dp"
                    android:height="12dp" />
                <solid android:color="@color/switch_thumb_off" />
            </shape>

        </inset>
    </item>

</selector>
```

### 20. `app/src/main/res/drawable/ic_back.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.6"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M14.5,6.5 L9,12 L14.5,17.5 M9,12 L20,12" />

</vector>
```

### 21. `app/src/main/res/drawable/ic_power.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/white"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:pathData="M12,4 L12,11 M7.2,6.8 A7,7 0,1 0,16.8 6.8" />

</vector>
```

### 22. `app/src/main/res/drawable/ic_audio.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.4"
        android:strokeLineCap="round"
        android:pathData="M4,10 L4,14 M8,7 L8,17 M12,4 L12,20 M16,8 L16,16 M20,10 L20,14" />

</vector>
```

### 23. `app/src/main/res/drawable/ic_band_handle.xml`

这是截图中频段滑块上的白色齿形标记。

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/white"
        android:pathData="M12,1.5 L14.1,4.0 L17.3,3.2 L18.2,6.4 L21.3,7.4 L20.4,10.6 L22.5,13 L19.9,15.1 L20.2,18.3 L17,18.9 L15.6,21.8 L12.6,20.5 L9.8,22 L8.2,19.1 L5,18.8 L5.1,15.5 L2.4,13.6 L4.3,10.9 L3.2,7.8 L6.2,6.5 L6.9,3.3 L10.1,3.8 Z" />

</vector>
```

### 24. `app/src/main/res/drawable/ic_bass_wave.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="64dp"
    android:viewportWidth="24"
    android:viewportHeight="64">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/primary"
        android:strokeWidth="3"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M17,3 C6,3 5,8 11,12 C17,16 5,18 6,23 C7,27 15,28 12,33 C10,37 5,38 8,43 C10,47 17,45 15,51 C13,57 18,59 21,59" />

</vector>
```

### 25. `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/screenRoot"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_screen"
    android:clipToOutline="true"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/toolbar"
        android:layout_width="0dp"
        android:layout_height="50dp"
        android:background="@color/toolbar_background"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.appcompat.widget.AppCompatImageButton
            android:id="@+id/backButton"
            android:layout_width="34dp"
            android:layout_height="34dp"
            android:layout_marginStart="12dp"
            android:background="@drawable/bg_circle_button"
            android:contentDescription="返回"
            android:padding="6dp"
            app:srcCompat="@drawable/ic_back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

        <TextView
            android:id="@+id/title"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="13dp"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:text="Equalizer"
            android:textColor="@color/text_primary"
            android:textSize="21sp"
            android:textStyle="bold"
            app:layout_constraintStart_toEndOf="@id/backButton"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

        <androidx.appcompat.widget.AppCompatImageButton
            android:id="@+id/audioButton"
            android:layout_width="34dp"
            android:layout_height="34dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_circle_button"
            android:contentDescription="恢复默认音效"
            android:padding="7dp"
            app:srcCompat="@drawable/ic_audio"
            app:layout_constraintEnd_toStartOf="@id/powerButton"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

        <androidx.appcompat.widget.AppCompatImageButton
            android:id="@+id/powerButton"
            android:layout_width="34dp"
            android:layout_height="34dp"
            android:layout_marginEnd="13dp"
            android:background="@drawable/bg_power"
            android:contentDescription="切换均衡器电源"
            android:padding="6dp"
            app:srcCompat="@drawable/ic_power"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent"
            tools:selected="true" />

    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView
        android:id="@+id/pageScroll"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/toolbar"
        app:layout_constraintBottom_toBottomOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingBottom="12dp">

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/presetRecycler"
                android:layout_width="0dp"
                android:layout_height="56dp"
                android:clipToPadding="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                android:paddingStart="4dp"
                android:paddingTop="8dp"
                android:paddingEnd="12dp"
                android:paddingBottom="8dp"
                android:scrollbars="none"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                tools:itemCount="5"
                tools:listitem="@layout/item_preset" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/equalizerPanel"
                android:layout_width="0dp"
                android:layout_height="322dp"
                android:layout_marginStart="16dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_panel"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/presetRecycler">

                <TextView
                    android:id="@+id/currentPreset"
                    android:layout_width="58dp"
                    android:layout_height="32dp"
                    android:layout_marginTop="17dp"
                    android:background="@drawable/bg_panel_title"
                    android:gravity="center"
                    android:includeFontPadding="false"
                    android:text="POP"
                    android:textColor="@color/text_primary"
                    android:textSize="14sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/bandRecycler"
                    android:layout_width="0dp"
                    android:layout_height="224dp"
                    android:layout_marginStart="9dp"
                    android:layout_marginTop="10dp"
                    android:layout_marginEnd="9dp"
                    android:nestedScrollingEnabled="false"
                    android:orientation="horizontal"
                    android:overScrollMode="never"
                    android:scrollbars="none"
                    app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/currentPreset"
                    tools:itemCount="5"
                    tools:listitem="@layout/item_band" />

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="8dp"
                    android:layout_marginBottom="17dp"
                    android:gravity="center"
                    android:orientation="horizontal"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintBottom_toBottomOf="parent">

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:background="@drawable/bg_page_dot_active" />

                    <View
                        android:layout_width="7dp"
                        android:layout_height="7dp"
                        android:layout_marginStart="6dp"
                        android:background="@drawable/bg_page_dot_inactive" />

                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/effectRecycler"
                android:layout_width="0dp"
                android:layout_height="174dp"
                android:layout_marginTop="12dp"
                android:clipToPadding="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                android:paddingStart="14dp"
                android:paddingEnd="14dp"
                android:scrollbars="none"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/equalizerPanel"
                app:layout_constraintBottom_toBottomOf="parent"
                tools:itemCount="3"
                tools:listitem="@layout/item_effect" />

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 26. `app/src/main/res/layout/item_preset.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<TextView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/presetLabel"
    android:layout_width="wrap_content"
    android:layout_height="40dp"
    android:layout_marginEnd="8dp"
    android:background="@drawable/bg_preset"
    android:gravity="center"
    android:includeFontPadding="false"
    android:minWidth="64dp"
    android:paddingStart="14dp"
    android:paddingEnd="14dp"
    android:textColor="@color/preset_text"
    android:textSize="14sp"
    tools:text="POP"
    tools:selected="true" />
```

### 27. `app/src/main/res/layout/item_band.xml`

滑轨宽 33dp、高 164dp，使用自定义 View 处理纵向拖动与齿形标记。初始滑块高度按截图设置，实际操作后映射到 `-12～+12 dB`。

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="62dp"
    android:layout_height="224dp">

    <TextView
        android:id="@+id/gainLabel"
        android:layout_width="32dp"
        android:layout_height="32dp"
        android:background="@drawable/bg_band_bubble"
        android:gravity="center"
        android:includeFontPadding="false"
        android:textColor="@color/text_primary"
        android:textSize="10sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="+4" />

    <com.example.equalizer.VerticalBandView
        android:id="@+id/bandSlider"
        android:layout_width="48dp"
        android:layout_height="164dp"
        android:layout_marginTop="6dp"
        android:contentDescription="频段增益"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/gainLabel" />

    <TextView
        android:id="@+id/frequencyLabel"
        android:layout_width="wrap_content"
        android:layout_height="18dp"
        android:layout_marginTop="4dp"
        android:gravity="center"
        android:includeFontPadding="false"
        android:textColor="@color/text_secondary"
        android:textSize="10sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/bandSlider"
        tools:text="125Hz" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 28. `app/src/main/res/layout/item_effect.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="122dp"
    android:layout_height="174dp"
    android:layout_marginEnd="10dp"
    android:background="@drawable/bg_panel">

    <com.example.equalizer.PercentKnobView
        android:id="@+id/knob"
        android:layout_width="104dp"
        android:layout_height="104dp"
        android:layout_marginTop="9dp"
        android:contentDescription="音效强度"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <androidx.appcompat.widget.AppCompatImageView
        android:id="@+id/bassWave"
        android:layout_width="24dp"
        android:layout_height="64dp"
        android:layout_marginStart="10dp"
        android:layout_marginTop="29dp"
        android:importantForAccessibility="no"
        app:srcCompat="@drawable/ic_bass_wave"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <androidx.appcompat.widget.SwitchCompat
        android:id="@+id/effectSwitch"
        android:layout_width="wrap_content"
        android:layout_height="36dp"
        android:layout_marginTop="0dp"
        android:background="@null"
        android:buttonTint="@null"
        android:minWidth="0dp"
        android:minHeight="0dp"
        android:padding="0dp"
        android:thumb="@drawable/bg_switch_thumb"
        app:showText="false"
        app:splitTrack="false"
        app:switchMinWidth="34dp"
        app:switchPadding="0dp"
        app:thumbTint="@null"
        app:track="@drawable/bg_switch_track"
        app:trackTint="@null"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/knob"
        tools:checked="true" />

    <TextView
        android:id="@+id/effectName"
        android:layout_width="0dp"
        android:layout_height="24dp"
        android:layout_marginStart="4dp"
        android:layout_marginEnd="4dp"
        android:layout_marginBottom="6dp"
        android:gravity="center"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        tools:text="Bass Boost" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 29. `app/src/main/java/com/example/equalizer/MainActivity.kt`

包含 Activity、完整 Mock 数据、三个 RecyclerView Adapter，以及两个交互控件。自定义控件同时支持 Android Studio XML 预览。

```kotlin
package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private fun Context.dp(value: Float): Float {
    return value * resources.displayMetrics.density
}

private fun Context.sp(value: Float): Float {
    return value * resources.displayMetrics.scaledDensity
}

private fun formatGain(value: Int): String {
    return if (value > 0) "+$value" else value.toString()
}

data class Preset(
    val name: String,
    val gains: List<Int>
)

data class Band(
    val frequency: String,
    var gain: Int
)

data class Effect(
    val name: String,
    var percent: Int,
    var enabled: Boolean,
    val showBassWave: Boolean = false
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val presets = listOf(
        Preset("FLAT", listOf(0, 0, 0, 0, 0)),
        Preset("ROCK", listOf(5, 3, -2, 3, 5)),
        Preset("POP", listOf(-1, 2, 4, 5, 5)),
        Preset("HIP HOP", listOf(6, 4, 1, 2, 3)),
        Preset("JAZZ", listOf(3, 1, 2, 4, 3)),
        Preset("CLASSICAL", listOf(4, 2, 0, 2, 4))
    )

    private val bands = mutableListOf(
        Band("31Hz", -1),
        Band("62Hz", 2),
        Band("125Hz", 4),
        Band("250Hz", 5),
        Band("500Hz", 5)
    )

    private val effects = mutableListOf(
        Effect("Bass Boost", 29, true, showBassWave = true),
        Effect("Virtualizer", 0, false),
        Effect("Loudness", 0, false)
    )

    private var selectedPreset = 2
    private var powerEnabled = true

    private lateinit var presetAdapter: PresetAdapter
    private lateinit var bandAdapter: BandAdapter
    private lateinit var effectAdapter: EffectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        restoreState(savedInstanceState)
        setupLists()
        setupActions()
        renderPower()
        renderPresetTitle()
    }

    private fun restoreState(state: Bundle?) {
        if (state == null) return

        selectedPreset = state.getInt("selected_preset", 2)
        powerEnabled = state.getBoolean("power_enabled", true)

        state.getIntArray("band_gains")?.let { values ->
            bands.forEachIndexed { index, band ->
                values.getOrNull(index)?.let {
                    band.gain = it.coerceIn(-12, 12)
                }
            }
        }

        state.getIntArray("effect_percentages")?.let { values ->
            effects.forEachIndexed { index, effect ->
                values.getOrNull(index)?.let {
                    effect.percent = it.coerceIn(0, 100)
                }
            }
        }

        state.getBooleanArray("effect_enabled")?.let { values ->
            effects.forEachIndexed { index, effect ->
                values.getOrNull(index)?.let {
                    effect.enabled = it
                }
            }
        }
    }

    private fun setupLists() {
        presetAdapter = PresetAdapter(
            items = presets,
            selectedIndex = selectedPreset,
            onSelect = ::selectPreset
        )

        binding.presetRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = presetAdapter
            itemAnimator = null
        }

        bandAdapter = BandAdapter(bands) {
            selectedPreset = -1
            presetAdapter.updateSelection(-1)
            renderPresetTitle()
        }

        binding.bandRecycler.apply {
            layoutManager = object : LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            ) {
                override fun canScrollHorizontally(): Boolean = false
            }

            adapter = bandAdapter
            itemAnimator = null

            addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
                if (right - left != oldRight - oldLeft) {
                    post {
                        bandAdapter.notifyDataSetChanged()
                    }
                }
            }
        }

        effectAdapter = EffectAdapter(effects)

        binding.effectRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = effectAdapter
            itemAnimator = null
        }
    }

    private fun setupActions() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.powerButton.setOnClickListener {
            powerEnabled = !powerEnabled
            renderPower()
        }

        binding.audioButton.setOnClickListener {
            selectPreset(2)

            effects[0].percent = 29
            effects[0].enabled = true
            effects[1].percent = 0
            effects[1].enabled = false
            effects[2].percent = 0
            effects[2].enabled = false

            effectAdapter.notifyDataSetChanged()
        }
    }

    private fun selectPreset(index: Int) {
        if (index !in presets.indices) return

        selectedPreset = index

        presets[index].gains.forEachIndexed { bandIndex, gain ->
            bands[bandIndex].gain = gain
        }

        presetAdapter.updateSelection(index)
        bandAdapter.notifyDataSetChanged()
        binding.presetRecycler.smoothScrollToPosition(index)
        renderPresetTitle()
    }

    private fun renderPresetTitle() {
        binding.currentPreset.text =
            presets.getOrNull(selectedPreset)?.name ?: "CUSTOM"
    }

    private fun renderPower() {
        binding.powerButton.isSelected = powerEnabled
        binding.powerButton.contentDescription =
            if (powerEnabled) "关闭均衡器" else "开启均衡器"

        binding.equalizerPanel.alpha = if (powerEnabled) 1f else 0.55f
        binding.effectRecycler.alpha = if (powerEnabled) 1f else 0.55f

        if (::bandAdapter.isInitialized) {
            bandAdapter.controlsEnabled = powerEnabled
            bandAdapter.notifyDataSetChanged()
        }

        if (::effectAdapter.isInitialized) {
            effectAdapter.controlsEnabled = powerEnabled
            effectAdapter.notifyDataSetChanged()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("selected_preset", selectedPreset)
        outState.putBoolean("power_enabled", powerEnabled)
        outState.putIntArray(
            "band_gains",
            bands.map { it.gain }.toIntArray()
        )
        outState.putIntArray(
            "effect_percentages",
            effects.map { it.percent }.toIntArray()
        )
        outState.putBooleanArray(
            "effect_enabled",
            effects.map { it.enabled }.toBooleanArray()
        )

        super.onSaveInstanceState(outState)
    }
}

private class PresetAdapter(
    private val items: List<Preset>,
    private var selectedIndex: Int,
    private val onSelect: (Int) -> Unit
) : RecyclerView.Adapter<PresetAdapter.Holder>() {

    class Holder(
        val binding: ItemPresetBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ItemPresetBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.binding.presetLabel.apply {
            text = items[position].name
            isSelected = position == selectedIndex
            typeface = Typeface.create(
                "sans-serif",
                if (isSelected) Typeface.BOLD else Typeface.NORMAL
            )

            setOnClickListener {
                val index = holder.bindingAdapterPosition
                if (index != RecyclerView.NO_POSITION) {
                    onSelect(index)
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateSelection(index: Int) {
        val oldIndex = selectedIndex
        selectedIndex = index

        if (oldIndex in items.indices) {
            notifyItemChanged(oldIndex)
        }

        if (index in items.indices && index != oldIndex) {
            notifyItemChanged(index)
        }
    }
}

private class BandAdapter(
    private val items: List<Band>,
    private val onManualChange: () -> Unit
) : RecyclerView.Adapter<BandAdapter.Holder>() {

    var controlsEnabled: Boolean = true

    class Holder(
        val binding: ItemBandBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ItemBandBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val parent = holder.itemView.parent as? RecyclerView

        if (parent != null) {
            val availableWidth =
                parent.width - parent.paddingLeft - parent.paddingRight

            if (availableWidth > 0) {
                val start = availableWidth * position / items.size
                val end = availableWidth * (position + 1) / items.size

                holder.itemView.layoutParams =
                    holder.itemView.layoutParams.apply {
                        width = end - start
                    }
            }
        }

        holder.binding.apply {
            frequencyLabel.text = item.frequency
            gainLabel.text = formatGain(item.gain)

            bandSlider.onGainChanged = null
            bandSlider.gain = item.gain
            bandSlider.isEnabled = controlsEnabled
            bandSlider.contentDescription =
                "${item.frequency}，${formatGain(item.gain)} dB"

            bandSlider.onGainChanged = { gain ->
                val index = holder.bindingAdapterPosition

                if (index != RecyclerView.NO_POSITION) {
                    items[index].gain = gain
                    gainLabel.text = formatGain(gain)
                    bandSlider.contentDescription =
                        "${items[index].frequency}，${formatGain(gain)} dB"
                    onManualChange()
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size
}

private class EffectAdapter(
    private val items: List<Effect>
) : RecyclerView.Adapter<EffectAdapter.Holder>() {

    var controlsEnabled: Boolean = true

    class Holder(
        val binding: ItemEffectBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ItemEffectBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]

        holder.binding.apply {
            effectName.text = item.name
            bassWave.isVisible = item.showBassWave

            knob.onPercentChanged = null
            knob.percent = item.percent
            knob.active = item.enabled
            knob.isEnabled = controlsEnabled
            knob.contentDescription = "${item.name} ${item.percent}%"

            knob.onPercentChanged = { value ->
                val index = holder.bindingAdapterPosition

                if (index != RecyclerView.NO_POSITION) {
                    items[index].percent = value
                    knob.contentDescription =
                        "${items[index].name} $value%"
                }
            }

            effectSwitch.setOnCheckedChangeListener(null)
            effectSwitch.isChecked = item.enabled
            effectSwitch.isEnabled = controlsEnabled
            effectSwitch.contentDescription = "${item.name} 开关"

            effectSwitch.setOnCheckedChangeListener { _, checked ->
                val index = holder.bindingAdapterPosition

                if (index != RecyclerView.NO_POSITION) {
                    items[index].enabled = checked
                    knob.active = checked
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size
}

/**
 * 纵向均衡器滑块。
 *
 * 使用独立触摸区域保持窄滑轨的外观，同时改善拖动命中率。
 * 填充部分的顶部就是当前滑块位置。
 */
class VerticalBandView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trackRect = RectF()
    private val fillRect = RectF()

    private val trackColor =
        ContextCompat.getColor(context, R.color.band_track)

    private val fillColor =
        ContextCompat.getColor(context, R.color.primary)

    private val handleDrawable =
        AppCompatResources.getDrawable(context, R.drawable.ic_band_handle)

    var onGainChanged: ((Int) -> Unit)? = null

    var gain: Int = if (isInEditMode) 4 else 0
        set(value) {
            val bounded = value.coerceIn(-12, 12)
            if (field != bounded) {
                field = bounded
                invalidate()
            }
        }

    init {
        isClickable = true
        isFocusable = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val trackWidth = min(context.dp(33f), width.toFloat())
        val left = (width - trackWidth) / 2f
        val radius = trackWidth / 2f

        trackRect.set(left, 0f, left + trackWidth, height.toFloat())

        paint.style = Paint.Style.FILL
        paint.color = trackColor
        canvas.drawRoundRect(trackRect, radius, radius, paint)

        val fillTop = calculateFillTop()

        fillRect.set(
            left,
            fillTop,
            left + trackWidth,
            height.toFloat()
        )

        paint.color = fillColor
        canvas.drawRoundRect(fillRect, radius, radius, paint)

        val iconSize = context.dp(17f)
        val iconCenterY = fillTop + radius
        val iconLeft = (width - iconSize) / 2f

        handleDrawable?.apply {
            setBounds(
                iconLeft.roundToInt(),
                (iconCenterY - iconSize / 2f).roundToInt(),
                (iconLeft + iconSize).roundToInt(),
                (iconCenterY + iconSize / 2f).roundToInt()
            )
            draw(canvas)
        }
    }

    private fun calculateFillTop(): Float {
        val travel = (height - context.dp(33f)).coerceAtLeast(0f)

        /*
         * 截图中的五个值分别为 -1、+2、+4、+5、+5。
         * 以这一可见区间标定填充位置，使初始状态接近原图。
         */
        val fraction = ((gain + 12f) / 24f).coerceIn(0f, 1f)
        return travel * (1f - fraction)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        return when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                isPressed = true
                updateFromTouch(event.y)
                true
            }

            MotionEvent.ACTION_MOVE -> {
                updateFromTouch(event.y)
                true
            }

            MotionEvent.ACTION_UP -> {
                updateFromTouch(event.y)
                isPressed = false
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                true
            }

            MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                parent?.requestDisallowInterceptTouchEvent(false)
                true
            }

            else -> super.onTouchEvent(event)
        }
    }

    private fun updateFromTouch(y: Float) {
        val radius = context.dp(16.5f)
        val travel = (height - radius * 2f).coerceAtLeast(1f)
        val fraction = 1f - ((y - radius) / travel).coerceIn(0f, 1f)
        val newGain = (fraction * 24f - 12f).roundToInt()

        if (newGain != gain) {
            gain = newGain
            onGainChanged?.invoke(newGain)
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

/**
 * 底部百分比旋钮。
 *
 * 圆弧从左下方开始，经顶部到右下方，总角度 270°。
 * 支持沿圆弧拖动，或在控件内上下拖动。
 */
class PercentKnobView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arcBounds = RectF()

    private val trackColor =
        ContextCompat.getColor(context, R.color.knob_track)

    private val activeColor =
        ContextCompat.getColor(context, R.color.primary)

    private val inactiveColor =
        ContextCompat.getColor(context, R.color.knob_inactive)

    private val textColor =
        ContextCompat.getColor(context, R.color.text_primary)

    private var downY = 0f
    private var downPercent = 0

    var onPercentChanged: ((Int) -> Unit)? = null

    var percent: Int = if (isInEditMode) 29 else 0
        set(value) {
            val bounded = value.coerceIn(0, 100)
            if (field != bounded) {
                field = bounded
                invalidate()
            }
        }

    var active: Boolean = true
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    init {
        isClickable = true
        isFocusable = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = min(width, height) / 2f - context.dp(6f)

        arcBounds.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = context.dp(3f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = trackColor

        canvas.drawArc(
            arcBounds,
            135f,
            270f,
            false,
            paint
        )

        val degrees = 135f + 270f * percent / 100f
        val radians = Math.toRadians(degrees.toDouble())

        val markerX = centerX + radius * cos(radians).toFloat()
        val markerY = centerY + radius * sin(radians).toFloat()

        paint.style = Paint.Style.FILL
        paint.color = if (active) activeColor else inactiveColor

        canvas.drawCircle(
            markerX,
            markerY,
            context.dp(6.5f),
            paint
        )

        paint.color = textColor
        paint.textSize = context.sp(16f)
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        paint.textAlign = Paint.Align.CENTER

        val baseline =
            centerY - (paint.fontMetrics.ascent + paint.fontMetrics.descent) / 2f

        canvas.drawText(
            "$percent%",
            centerX,
            baseline,
            paint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        return when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                isPressed = true
                downY = event.y
                downPercent = percent

                val centerX = width / 2f
                val centerY = height / 2f
                val deltaX = event.x - centerX
                val deltaY = event.y - centerY
                val touchDistanceSquared = deltaX * deltaX + deltaY * deltaY
                val innerRadius = min(width, height) * 0.28f

                if (touchDistanceSquared > innerRadius * innerRadius) {
                    updateFromAngle(event.x, event.y)
                    downPercent = percent
                }

                true
            }

            MotionEvent.ACTION_MOVE -> {
                val delta = (downY - event.y) / context.dp(1.3f)
                setFromUser((downPercent + delta).roundToInt())
                true
            }

            MotionEvent.ACTION_UP -> {
                isPressed = false
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                true
            }

            MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                parent?.requestDisallowInterceptTouchEvent(false)
                true
            }

            else -> super.onTouchEvent(event)
        }
    }

    private fun updateFromAngle(x: Float, y: Float) {
        val angle = Math.toDegrees(
            atan2(
                (y - height / 2f).toDouble(),
                (x - width / 2f).toDouble()
            )
        ).toFloat()

        val normalized = (angle - 135f + 360f) % 360f

        val value = when {
            normalized <= 270f -> normalized / 270f * 100f
            normalized < 315f -> 100f
            else -> 0f
        }

        setFromUser(value.roundToInt())
    }

    private fun setFromUser(value: Int) {
        val bounded = value.coerceIn(0, 100)

        if (bounded != percent) {
            percent = bounded
            onPercentChanged?.invoke(bounded)
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
```

将这些文件放入项目并同步 Gradle 后，可直接运行；Android Studio 打开 `activity_main.xml` 即可查看布局预览。运行时会隐藏状态栏以贴近截图，系统导航区域仍由设备管理。

这里实现的是完整 UI 和交互状态，音效数据为 Mock，尚未连接 `android.media.audiofx.Equalizer` 等实际音频处理接口。当前环境未执行 Gradle 构建或设备截图比对。