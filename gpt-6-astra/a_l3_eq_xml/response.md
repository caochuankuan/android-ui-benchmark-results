下面给出可直接运行的完整示例，包名为 `com.example.equalizer`，使用 **ConstraintLayout + RecyclerView + ViewBinding**，支持纵向滚动、横向预设切换、横向音效卡片滚动、均衡器滑动调节及开关交互。

先说明还原边界：参考图宽度为 341 px，且右侧和底部内容有裁切。下面以 **341 dp 的逻辑宽度**还原可见区域的比例；颜色根据所提供图片估读，无法保证与设计源文件的原始色值完全一致。轨道、卡片、按钮和开关使用 drawable XML；可拖动的竖向均衡器使用 Kotlin 自定义 View 绘制。

默认数据与截图保持一致：选中 POP，五个频段分别为 `-1、+2、+4、+5、+5`，Bass Boost 为 `29%`，其他音效为 `0%`。状态栏和导航栏隐藏，以匹配截图中的完整页面展示。

以下文件放入一个 Android 项目后即可同步运行。Gradle 使用 JDK 17。

---

**文件路径：`settings.gradle.kts`**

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

**文件路径：`build.gradle.kts`**

```kotlin
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}
```

**文件路径：`gradle.properties`**

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

**文件路径：`app/build.gradle.kts`**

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
        targetSdk = 35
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
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
}
```

**文件路径：`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:label="@string/app_name"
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

**文件路径：`app/src/main/res/values/colors.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#FCF8FC</color>
    <color name="header_background">#EEE4EE</color>
    <color name="panel_background">#F6EFF7</color>
    <color name="preset_background">#FFFCFF</color>
    <color name="preset_badge_background">#E8DBED</color>

    <color name="purple">#794483</color>
    <color name="purple_dark">#704079</color>
    <color name="track_background">#E7DEE9</color>
    <color name="value_background">#F6D6FA</color>

    <color name="text_primary">#1D171F</color>
    <color name="text_secondary">#403844</color>
    <color name="white">#FFFFFF</color>

    <color name="gauge_track">#E8E0EB</color>
    <color name="gauge_marker_disabled">#4C4650</color>

    <color name="switch_off_track">#E9E1EC</color>
    <color name="switch_off_stroke">#807784</color>
    <color name="switch_off_thumb">#8B828E</color>

    <color name="transparent">#00000000</color>
</resources>
```

**文件路径：`app/src/main/res/values/strings.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Equalizer</string>
    <string name="equalizer_title">Equalizer</string>
    <string name="back">返回</string>
    <string name="reset_equalizer">重置均衡器</string>
    <string name="toggle_equalizer">均衡器电源</string>
    <string name="pop">POP</string>
    <string name="page_indicator">第 1 页，共 2 页</string>
    <string name="band_accessibility">%1$s，%2$s dB</string>
    <string name="effect_switch_accessibility">%1$s 开关</string>
</resources>
```

**文件路径：`app/src/main/res/values/themes.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.Equalizer" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:statusBarColor">@color/page_background</item>
        <item name="android:navigationBarColor">@color/page_background</item>
        <item name="android:windowActionModeOverlay">true</item>
        <item name="android:windowBackground">@color/page_background</item>
        <item name="colorPrimary">@color/purple</item>
        <item name="colorPrimaryDark">@color/purple_dark</item>
        <item name="colorAccent">@color/purple</item>
        <item name="android:windowNoTitle">true</item>
    </style>

</resources>
```

图中主体使用接近纯色的浅紫背景，没有足够证据确认存在渐变或投影，因此这里不额外添加明显渐变和阴影。

**文件路径：`app/src/main/res/drawable/bg_panel.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/panel_background" />
    <corners android:radius="22dp" />
</shape>
```

**文件路径：`app/src/main/res/drawable/bg_effect_card.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/panel_background" />
    <corners android:radius="21dp" />
</shape>
```

**文件路径：`app/src/main/res/drawable/bg_preset.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/purple" />
            <corners android:radius="24dp" />
        </shape>
    </item>

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/preset_background" />
            <corners android:radius="24dp" />
        </shape>
    </item>

</selector>
```

**文件路径：`app/src/main/res/drawable/bg_badge.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/preset_badge_background" />
    <corners android:radius="18dp" />
</shape>
```

**文件路径：`app/src/main/res/drawable/bg_value.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/value_background" />
    <size
        android:width="30dp"
        android:height="30dp" />
</shape>
```

**文件路径：`app/src/main/res/drawable/bg_icon_button.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/track_background">

    <item>
        <shape android:shape="oval">
            <solid android:color="@color/panel_background" />
        </shape>
    </item>

</ripple>
```

**文件路径：`app/src/main/res/drawable/bg_power.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_selected="true">
        <shape android:shape="oval">
            <solid android:color="@color/purple" />
        </shape>
    </item>

    <item>
        <shape android:shape="oval">
            <solid android:color="@color/switch_off_stroke" />
        </shape>
    </item>

</selector>
```

**文件路径：`app/src/main/res/drawable/bg_track.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/track_background" />
    <corners android:radius="16dp" />
</shape>
```

**文件路径：`app/src/main/res/drawable/bg_track_fill.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple" />
    <corners android:radius="16dp" />
</shape>
```

**文件路径：`app/src/main/res/drawable/bg_dot_active.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

**文件路径：`app/src/main/res/drawable/bg_dot_inactive.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/track_background" />
    <size
        android:width="6dp"
        android:height="6dp" />
</shape>
```

**文件路径：`app/src/main/res/drawable/switch_track.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_checked="true">
        <shape android:shape="rectangle">
            <size
                android:width="32dp"
                android:height="19dp" />
            <solid android:color="@color/purple" />
            <corners android:radius="10dp" />
        </shape>
    </item>

    <item>
        <shape android:shape="rectangle">
            <size
                android:width="32dp"
                android:height="19dp" />
            <solid android:color="@color/switch_off_track" />
            <stroke
                android:width="1dp"
                android:color="@color/switch_off_stroke" />
            <corners android:radius="10dp" />
        </shape>
    </item>

</selector>
```

**文件路径：`app/src/main/res/drawable/switch_thumb.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_checked="true">
        <layer-list>
            <item
                android:left="3dp"
                android:top="3dp"
                android:right="3dp"
                android:bottom="3dp">
                <shape android:shape="oval">
                    <size
                        android:width="13dp"
                        android:height="13dp" />
                    <solid android:color="@color/white" />
                </shape>
            </item>
        </layer-list>
    </item>

    <item>
        <layer-list>
            <item
                android:left="4dp"
                android:top="4dp"
                android:right="4dp"
                android:bottom="4dp">
                <shape android:shape="oval">
                    <size
                        android:width="11dp"
                        android:height="11dp" />
                    <solid android:color="@color/switch_off_thumb" />
                </shape>
            </item>
        </layer-list>
    </item>

</selector>
```

**文件路径：`app/src/main/res/drawable/ic_back.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.6"
        android:pathData="M19,12H5M11,6L5,12L11,18" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_power.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/white"
        android:strokeLineCap="round"
        android:strokeWidth="1.7"
        android:pathData="M12,3V11M7.1,5.9A8,8 0,1 0,16.9 5.9" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_equalizer.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeWidth="1.5"
        android:pathData="M4,10V14M8,6V18M12,3V21M16,7V17M20,10V14" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_band_handle.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="17dp"
    android:height="17dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/white"
        android:pathData="M12,1L14.2,3.8L17.6,2.7L18.3,6.3L21.8,7.1L20.8,10.5L23,13.2L20,15.2L20.1,18.8L16.5,19L14.7,22.1L11.8,20L8.7,22L7.1,18.8L3.5,18.3L3.8,14.7L1,12.4L3.5,9.8L2.8,6.3L6.3,5.5L7.5,2.1L10.7,3.5Z" />

</vector>
```

音效仪表的轮廓使用 VectorDrawable。进度和圆点由自定义 View 根据百分比绘制。

**文件路径：`app/src/main/res/drawable/ic_gauge_track.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="106dp"
    android:height="100dp"
    android:viewportWidth="106"
    android:viewportHeight="100">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/gauge_track"
        android:strokeLineCap="round"
        android:strokeWidth="2.8"
        android:pathData="M21.89,83.11A44,44 0,1 1,84.11 83.11" />

</vector>
```

**文件路径：`app/src/main/res/layout/activity_main.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_background"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/toolbar"
        android:layout_width="0dp"
        android:layout_height="48dp"
        android:background="@color/header_background"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.appcompat.widget.AppCompatImageButton
            android:id="@+id/backButton"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:layout_marginStart="15dp"
            android:layout_marginTop="4dp"
            android:background="@drawable/bg_icon_button"
            android:contentDescription="@string/back"
            android:padding="7dp"
            app:srcCompat="@drawable/ic_back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/title"
            android:layout_width="wrap_content"
            android:layout_height="32dp"
            android:layout_marginStart="12dp"
            android:fontFamily="sans-serif"
            android:gravity="center_vertical"
            android:includeFontPadding="false"
            android:text="@string/equalizer_title"
            android:textColor="@color/text_primary"
            android:textSize="20sp"
            android:textStyle="bold"
            app:layout_constraintStart_toEndOf="@id/backButton"
            app:layout_constraintTop_toTopOf="@id/backButton" />

        <androidx.appcompat.widget.AppCompatImageButton
            android:id="@+id/resetButton"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:layout_marginEnd="14dp"
            android:background="@drawable/bg_icon_button"
            android:contentDescription="@string/reset_equalizer"
            android:padding="7dp"
            app:srcCompat="@drawable/ic_equalizer"
            app:layout_constraintEnd_toStartOf="@id/powerButton"
            app:layout_constraintTop_toTopOf="@id/backButton" />

        <androidx.appcompat.widget.AppCompatImageButton
            android:id="@+id/powerButton"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:layout_marginEnd="14dp"
            android:background="@drawable/bg_power"
            android:contentDescription="@string/toggle_equalizer"
            android:padding="6dp"
            app:srcCompat="@drawable/ic_power"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/backButton"
            tools:background="@color/purple" />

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
            android:paddingBottom="2dp">

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/presetList"
                android:layout_width="0dp"
                android:layout_height="52dp"
                android:clipToPadding="false"
                android:nestedScrollingEnabled="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                android:paddingStart="4dp"
                android:paddingEnd="14dp"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                tools:itemCount="5"
                tools:listitem="@layout/item_preset" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/equalizerPanel"
                android:layout_width="0dp"
                android:layout_height="304dp"
                android:layout_marginStart="15dp"
                android:layout_marginEnd="15dp"
                android:background="@drawable/bg_panel"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/presetList">

                <TextView
                    android:id="@+id/presetBadge"
                    android:layout_width="wrap_content"
                    android:layout_height="31dp"
                    android:layout_marginTop="16dp"
                    android:minWidth="54dp"
                    android:background="@drawable/bg_badge"
                    android:gravity="center"
                    android:includeFontPadding="false"
                    android:paddingStart="13dp"
                    android:paddingEnd="13dp"
                    android:text="@string/pop"
                    android:textColor="@color/text_primary"
                    android:textSize="14sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/bandList"
                    android:layout_width="0dp"
                    android:layout_height="212dp"
                    android:layout_marginStart="8dp"
                    android:layout_marginEnd="8dp"
                    android:layout_marginTop="10dp"
                    android:nestedScrollingEnabled="false"
                    android:overScrollMode="never"
                    app:layoutManager="androidx.recyclerview.widget.GridLayoutManager"
                    app:spanCount="5"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/presetBadge"
                    tools:itemCount="5"
                    tools:listitem="@layout/item_band" />

                <LinearLayout
                    android:id="@+id/pageIndicator"
                    android:layout_width="wrap_content"
                    android:layout_height="8dp"
                    android:layout_marginBottom="15dp"
                    android:contentDescription="@string/page_indicator"
                    android:gravity="center"
                    android:orientation="horizontal"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintBottom_toBottomOf="parent">

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:background="@drawable/bg_dot_active" />

                    <View
                        android:layout_width="6dp"
                        android:layout_height="6dp"
                        android:layout_marginStart="6dp"
                        android:background="@drawable/bg_dot_inactive" />

                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/effectList"
                android:layout_width="0dp"
                android:layout_height="164dp"
                android:layout_marginTop="12dp"
                android:clipToPadding="false"
                android:nestedScrollingEnabled="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                android:paddingStart="14dp"
                android:paddingEnd="14dp"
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

**文件路径：`app/src/main/res/layout/item_preset.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="wrap_content"
    android:layout_height="match_parent"
    android:paddingEnd="8dp">

    <TextView
        android:id="@+id/presetText"
        android:layout_width="wrap_content"
        android:layout_height="37dp"
        android:layout_gravity="center_vertical"
        android:minWidth="57dp"
        android:background="@drawable/bg_preset"
        android:gravity="center"
        android:includeFontPadding="false"
        android:paddingStart="13dp"
        android:paddingEnd="13dp"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        tools:text="POP" />

</FrameLayout>
```

**文件路径：`app/src/main/res/layout/item_band.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="212dp">

    <TextView
        android:id="@+id/valueText"
        android:layout_width="30dp"
        android:layout_height="30dp"
        android:background="@drawable/bg_value"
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
        android:layout_height="154dp"
        android:layout_marginTop="6dp"
        android:focusable="true"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/valueText" />

    <TextView
        android:id="@+id/frequencyText"
        android:layout_width="wrap_content"
        android:layout_height="17dp"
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

**文件路径：`app/src/main/res/layout/item_effect.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="114dp"
    android:layout_height="164dp"
    android:layout_marginEnd="11dp"
    android:background="@drawable/bg_effect_card">

    <com.example.equalizer.EffectGaugeView
        android:id="@+id/effectGauge"
        android:layout_width="106dp"
        android:layout_height="100dp"
        android:layout_marginTop="8dp"
        android:importantForAccessibility="no"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/percentText"
        android:layout_width="wrap_content"
        android:layout_height="24dp"
        android:layout_marginTop="43dp"
        android:gravity="center"
        android:includeFontPadding="false"
        android:textColor="@color/text_primary"
        android:textSize="16sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="29%" />

    <androidx.appcompat.widget.SwitchCompat
        android:id="@+id/effectSwitch"
        android:layout_width="48dp"
        android:layout_height="36dp"
        android:layout_marginTop="98dp"
        android:background="@android:color/transparent"
        android:button="@null"
        android:gravity="center"
        android:minWidth="0dp"
        android:minHeight="0dp"
        android:padding="0dp"
        android:thumb="@drawable/switch_thumb"
        app:showText="false"
        app:splitTrack="false"
        app:switchMinWidth="32dp"
        app:thumbTint="@null"
        app:track="@drawable/switch_track"
        app:trackTint="@null"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:checked="true" />

    <TextView
        android:id="@+id/effectName"
        android:layout_width="0dp"
        android:layout_height="22dp"
        android:layout_marginStart="4dp"
        android:layout_marginEnd="4dp"
        android:layout_marginBottom="7dp"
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

`MainActivity.kt` 包含完整 Mock 数据、三个 Adapter、页面状态保存，以及两个自定义 View。音效卡片点击仪表区域可循环调整百分比；这里展示的是 UI 交互，没有绑定 Android 音频处理引擎。

**文件路径：`app/src/main/java/com/example/equalizer/MainActivity.kt`**

```kotlin
package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.os.Bundle
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class Preset(
    val name: String,
    val gains: List<Int>
)

private data class Band(
    val frequency: String,
    var gain: Int
)

private data class Effect(
    val name: String,
    var percent: Int,
    var enabled: Boolean
)

private fun formatGain(value: Int): String {
    return if (value > 0) "+$value" else value.toString()
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var presetAdapter: PresetAdapter
    private lateinit var bandAdapter: BandAdapter
    private lateinit var effectAdapter: EffectAdapter

    private val presets = listOf(
        Preset("FLAT", listOf(0, 0, 0, 0, 0)),
        Preset("ROCK", listOf(5, 3, -1, 3, 5)),
        Preset("POP", listOf(-1, 2, 4, 5, 5)),
        Preset("HIP HOP", listOf(6, 5, 1, 2, 3)),
        Preset("JAZZ", listOf(3, 2, -2, 2, 4)),
        Preset("CLASSICAL", listOf(4, 2, -1, 2, 4))
    )

    private val bands = mutableListOf(
        Band("31Hz", -1),
        Band("62Hz", 2),
        Band("125Hz", 4),
        Band("250Hz", 5),
        Band("500Hz", 5)
    )

    private val effects = mutableListOf(
        Effect("Bass Boost", 29, true),
        Effect("Virtualizer", 0, false),
        Effect("Loudness", 0, false)
    )

    private var selectedPreset = "POP"
    private var equalizerEnabled = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        restoreState(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurePresets()
        configureBands()
        configureEffects()
        configureToolbar()
        renderPowerState()

        binding.presetBadge.text = selectedPreset
    }

    private fun configurePresets() {
        presetAdapter = PresetAdapter(presets, selectedPreset) { preset ->
            selectedPreset = preset.name
            bands.forEachIndexed { index, band ->
                band.gain = preset.gains[index]
            }

            binding.presetBadge.text = selectedPreset
            presetAdapter.select(selectedPreset)
            bandAdapter.notifyItemRangeChanged(0, bands.size)
        }

        binding.presetList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = presetAdapter
            itemAnimator = null
        }
    }

    private fun configureBands() {
        bandAdapter = BandAdapter(bands) {
            if (selectedPreset != "CUSTOM") {
                selectedPreset = "CUSTOM"
                binding.presetBadge.text = selectedPreset
                presetAdapter.select(selectedPreset)
            }
        }

        binding.bandList.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 5)
            adapter = bandAdapter
            itemAnimator = null
        }
    }

    private fun configureEffects() {
        effectAdapter = EffectAdapter(effects)

        binding.effectList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = effectAdapter
            itemAnimator = null
        }
    }

    private fun configureToolbar() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.resetButton.setOnClickListener {
            selectedPreset = "POP"
            val pop = presets.first { it.name == "POP" }

            bands.forEachIndexed { index, band ->
                band.gain = pop.gains[index]
            }

            effects[0].apply {
                percent = 29
                enabled = true
            }
            effects[1].apply {
                percent = 0
                enabled = false
            }
            effects[2].apply {
                percent = 0
                enabled = false
            }

            equalizerEnabled = true
            binding.presetBadge.text = selectedPreset
            presetAdapter.select(selectedPreset)
            bandAdapter.notifyItemRangeChanged(0, bands.size)
            effectAdapter.notifyItemRangeChanged(0, effects.size)
            renderPowerState()
        }

        binding.powerButton.setOnClickListener {
            equalizerEnabled = !equalizerEnabled
            renderPowerState()
        }
    }

    private fun renderPowerState() {
        binding.powerButton.isSelected = equalizerEnabled
        binding.powerButton.contentDescription =
            if (equalizerEnabled) "关闭均衡器" else "开启均衡器"

        binding.equalizerPanel.alpha = if (equalizerEnabled) 1f else 0.45f
        binding.effectList.alpha = if (equalizerEnabled) 1f else 0.45f
        binding.presetList.alpha = if (equalizerEnabled) 1f else 0.45f

        presetAdapter.setControlsEnabled(equalizerEnabled)
        bandAdapter.setControlsEnabled(equalizerEnabled)
        effectAdapter.setControlsEnabled(equalizerEnabled)
    }

    private fun restoreState(state: Bundle?) {
        if (state == null) return

        selectedPreset = state.getString("selected_preset", "POP")
        equalizerEnabled = state.getBoolean("equalizer_enabled", true)

        state.getIntArray("band_gains")?.let { values ->
            bands.forEachIndexed { index, band ->
                values.getOrNull(index)?.let {
                    band.gain = it.coerceIn(-12, 12)
                }
            }
        }

        val percentages = state.getIntArray("effect_percentages")
        val enabledStates = state.getBooleanArray("effect_enabled")

        effects.forEachIndexed { index, effect ->
            percentages?.getOrNull(index)?.let {
                effect.percent = it.coerceIn(0, 100)
            }
            enabledStates?.getOrNull(index)?.let {
                effect.enabled = it
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("selected_preset", selectedPreset)
        outState.putBoolean("equalizer_enabled", equalizerEnabled)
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
    private var selectedName: String,
    private val onSelected: (Preset) -> Unit
) : RecyclerView.Adapter<PresetAdapter.Holder>() {

    private var controlsEnabled = true

    class Holder(val binding: ItemPresetBinding) :
        RecyclerView.ViewHolder(binding.root)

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
        val item = items[position]
        val selected = item.name == selectedName

        holder.binding.presetText.apply {
            text = item.name
            isSelected = selected
            isEnabled = controlsEnabled
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (selected) R.color.white else R.color.text_primary
                )
            )
            setTypeface(
                Typeface.DEFAULT,
                if (selected) Typeface.BOLD else Typeface.NORMAL
            )
            setOnClickListener {
                if (controlsEnabled) {
                    onSelected(item)
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun select(name: String) {
        val previousIndex = items.indexOfFirst { it.name == selectedName }
        val nextIndex = items.indexOfFirst { it.name == name }

        selectedName = name

        if (previousIndex >= 0) notifyItemChanged(previousIndex)
        if (nextIndex >= 0 && nextIndex != previousIndex) {
            notifyItemChanged(nextIndex)
        }
    }

    fun setControlsEnabled(enabled: Boolean) {
        if (controlsEnabled == enabled) return
        controlsEnabled = enabled
        notifyItemRangeChanged(0, itemCount)
    }
}

private class BandAdapter(
    private val items: List<Band>,
    private val onGainChanged: () -> Unit
) : RecyclerView.Adapter<BandAdapter.Holder>() {

    private var controlsEnabled = true

    class Holder(val binding: ItemBandBinding) :
        RecyclerView.ViewHolder(binding.root)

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
        val band = items[position]
        val binding = holder.binding

        binding.valueText.text = formatGain(band.gain)
        binding.frequencyText.text = band.frequency

        binding.bandSlider.apply {
            onValueChanged = null
            value = band.gain
            isEnabled = controlsEnabled
            contentDescription = context.getString(
                R.string.band_accessibility,
                band.frequency,
                formatGain(band.gain)
            )

            onValueChanged = { newValue ->
                band.gain = newValue
                binding.valueText.text = formatGain(newValue)
                contentDescription = context.getString(
                    R.string.band_accessibility,
                    band.frequency,
                    formatGain(newValue)
                )
                onGainChanged()
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun setControlsEnabled(enabled: Boolean) {
        if (controlsEnabled == enabled) return
        controlsEnabled = enabled
        notifyItemRangeChanged(0, itemCount)
    }
}

private class EffectAdapter(
    private val items: List<Effect>
) : RecyclerView.Adapter<EffectAdapter.Holder>() {

    private var controlsEnabled = true

    class Holder(val binding: ItemEffectBinding) :
        RecyclerView.ViewHolder(binding.root)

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
        val effect = items[position]
        val binding = holder.binding

        fun render() {
            binding.percentText.text = "${effect.percent}%"
            binding.effectGauge.percent = effect.percent
            binding.effectGauge.active = effect.enabled
        }

        binding.effectName.text = effect.name
        render()

        binding.effectSwitch.apply {
            setOnCheckedChangeListener(null)
            isChecked = effect.enabled
            isEnabled = controlsEnabled
            contentDescription = context.getString(
                R.string.effect_switch_accessibility,
                effect.name
            )
            setOnCheckedChangeListener { _, checked ->
                effect.enabled = checked
                render()
            }
        }

        binding.effectGauge.apply {
            isEnabled = controlsEnabled
            setOnClickListener {
                if (controlsEnabled) {
                    effect.percent =
                        if (effect.percent >= 100) 0
                        else (effect.percent + 10).coerceAtMost(100)

                    effect.enabled = true
                    binding.effectSwitch.isChecked = true
                    render()
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun setControlsEnabled(enabled: Boolean) {
        if (controlsEnabled == enabled) return
        controlsEnabled = enabled
        notifyItemRangeChanged(0, itemCount)
    }
}

class VerticalBandView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density

    private val trackDrawable = requireNotNull(
        AppCompatResources.getDrawable(context, R.drawable.bg_track)
    ).mutate()

    private val fillDrawable = requireNotNull(
        AppCompatResources.getDrawable(context, R.drawable.bg_track_fill)
    ).mutate()

    private val handleDrawable = requireNotNull(
        AppCompatResources.getDrawable(context, R.drawable.ic_band_handle)
    ).mutate()

    var onValueChanged: ((Int) -> Unit)? = null

    var value: Int = 0
        set(newValue) {
            val boundedValue = newValue.coerceIn(-12, 12)
            if (field != boundedValue) {
                field = boundedValue
                invalidate()
            }
        }

    init {
        isClickable = true
        isFocusable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val trackWidth = (31f * density).coerceAtMost(width.toFloat())
        val left = (width - trackWidth) / 2f
        val right = left + trackWidth

        trackDrawable.setBounds(
            left.roundToInt(),
            0,
            right.roundToInt(),
            height
        )
        trackDrawable.draw(canvas)

        val thumbRadius = trackWidth / 2f
        val fraction = (value + 12f) / 24f
        val travel = (height - trackWidth).coerceAtLeast(1f)
        val centerY = thumbRadius + (1f - fraction) * travel

        fillDrawable.setBounds(
            left.roundToInt(),
            (centerY - thumbRadius).roundToInt(),
            right.roundToInt(),
            height
        )
        fillDrawable.draw(canvas)

        val iconHalf = 8.5f * density
        val centerX = width / 2f

        handleDrawable.setBounds(
            (centerX - iconHalf).roundToInt(),
            (centerY - iconHalf).roundToInt(),
            (centerX + iconHalf).roundToInt(),
            (centerY + iconHalf).roundToInt()
        )
        handleDrawable.draw(canvas)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent.requestDisallowInterceptTouchEvent(true)
                isPressed = true
                updateFromTouch(event.y)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                updateFromTouch(event.y)
                return true
            }

            MotionEvent.ACTION_UP -> {
                updateFromTouch(event.y)
                isPressed = false
                parent.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                parent.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }

        return super.onTouchEvent(event)
    }

    private fun updateFromTouch(y: Float) {
        val trackWidth = (31f * density).coerceAtMost(width.toFloat())
        val radius = trackWidth / 2f
        val travel = (height - trackWidth).coerceAtLeast(1f)
        val fraction = (1f - (y - radius) / travel).coerceIn(0f, 1f)
        setValueFromUser((fraction * 24f - 12f).roundToInt())
    }

    private fun setValueFromUser(newValue: Int) {
        val bounded = newValue.coerceIn(-12, 12)
        if (bounded == value) return
        value = bounded
        onValueChanged?.invoke(value)
        sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (!isEnabled) return super.onKeyDown(keyCode, event)

        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                setValueFromUser(value + 1)
                true
            }

            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                setValueFromUser(value - 1)
                true
            }

            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onInitializeAccessibilityNodeInfo(
        info: AccessibilityNodeInfo
    ) {
        super.onInitializeAccessibilityNodeInfo(info)

        info.className = SeekBar::class.java.name
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(
            AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,
            -12f,
            12f,
            value.toFloat()
        )

        if (isEnabled) {
            info.addAction(
                AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD
            )
            info.addAction(
                AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD
            )
            info.addAction(
                AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS
            )
        }
    }

    override fun performAccessibilityAction(
        action: Int,
        arguments: Bundle?
    ): Boolean {
        if (!isEnabled) {
            return super.performAccessibilityAction(action, arguments)
        }

        return when (action) {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> {
                setValueFromUser(value + 1)
                true
            }

            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> {
                setValueFromUser(value - 1)
                true
            }

            AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id -> {
                if (
                    arguments?.containsKey(
                        AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE
                    ) == true
                ) {
                    setValueFromUser(
                        arguments.getFloat(
                            AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE
                        ).roundToInt()
                    )
                    true
                } else {
                    false
                }
            }

            else -> super.performAccessibilityAction(action, arguments)
        }
    }
}

class EffectGaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val gaugeDrawable = requireNotNull(
        AppCompatResources.getDrawable(context, R.drawable.ic_gauge_track)
    ).mutate()

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple)
        style = Paint.Style.STROKE
        strokeWidth = 2.8f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val progressPath = Path()

    var percent: Int = 29
        set(value) {
            field = value.coerceIn(0, 100)
            invalidate()
        }

    var active: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (width <= 0 || height <= 0) return

        val scale = minOf(width / 106f, height / 100f)
        val offsetX = (width - 106f * scale) / 2f
        val offsetY = (height - 100f * scale) / 2f
        val saveCount = canvas.save()

        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        gaugeDrawable.setBounds(0, 0, 106, 100)
        gaugeDrawable.draw(canvas)

        val visiblePercent = if (active) percent else 0
        val sweepDegrees = 270f * visiblePercent / 100f

        if (visiblePercent > 0) {
            progressPath.reset()

            val steps = maxOf(24, (sweepDegrees * 1.5f).roundToInt())

            for (step in 0..steps) {
                val progress = step.toFloat() / steps
                val degrees = 135f + sweepDegrees * progress
                val angle = Math.toRadians(degrees.toDouble())

                val wave = sin(progress * Math.PI * 10.0).toFloat() *
                    sin(progress * Math.PI).toFloat() * 2.3f

                val radius = 44f + wave
                val x = 53f + radius * cos(angle).toFloat()
                val y = 52f + radius * sin(angle).toFloat()

                if (step == 0) {
                    progressPath.moveTo(x, y)
                } else {
                    progressPath.lineTo(x, y)
                }
            }

            canvas.drawPath(progressPath, progressPaint)
        }

        val markerAngle = Math.toRadians(
            (135f + sweepDegrees).toDouble()
        )
        val markerX = 53f + 44f * cos(markerAngle).toFloat()
        val markerY = 52f + 44f * sin(markerAngle).toFloat()

        markerPaint.color = ContextCompat.getColor(
            context,
            if (active) R.color.purple else R.color.gauge_marker_disabled
        )

        canvas.drawCircle(markerX, markerY, 6.3f, markerPaint)
        canvas.restoreToCount(saveCount)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
```

主要尺寸已经集中体现在布局中：顶部栏 `48dp`、预设区域 `52dp`、均衡器面板 `304dp`、左右边距 `15dp`、面板圆角 `22dp`、轨道 `31 × 154dp`、音效卡片 `114 × 164dp`、卡片间距 `11dp`。五条轨道通过五列 `GridLayoutManager` 等宽排列，屏幕变宽时保持均匀分布。

截图外围的黑色圆角边缘按设备边框处理，没有绘制进应用内容。底部两个分页圆点按参考图呈现为静态指示装饰。以上代码未在当前对话环境中执行 Gradle 构建或截图比对；如需达到逐像素验收标准，还需要原图文件、目标设备逻辑尺寸以及原设计字体。