下面实现以设计图的 **286 × 581** 为参考坐标，使用 **ConstraintLayout + NestedScrollView + ViewBinding**，包含播放/暂停、进度拖动、上一首/下一首、随机播放、循环模式和收藏交互。

需要先说明两点，避免把近似实现当作像素级还原：

- 当前提供的是整张截图，无法从对话中直接导出其中的原始专辑封面。下面提供可运行的矢量封面，保留其构图和配色，但**不能精确还原截图中的人物和三维场景**。获得封面原图后，用同名 `album_cover.webp` 替换 `album_cover.xml` 即可。
- 页面色值根据截图采样观感估算；压缩、抗锯齿及色彩空间会影响精确取色。下面明确给出所有使用的色值，不将估算值表述为原始设计参数。

截图中没有列表，因此不额外添加 RecyclerView。页面在小屏和横屏下可以滚动；大屏下内容限制在合理宽度。以下以包名 `com.example.husnplayer` 为例，提供一个完整的最小 Android 项目。

### 1. 项目配置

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

rootProject.name = "HusnPlayer"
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
android.useAndroidX=true
kotlin.code.style=official
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
```

**文件路径：`app/build.gradle.kts`**

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.husnplayer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.husnplayer"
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
    implementation("androidx.activity:activity-ktx:1.10.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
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
        android:theme="@style/Theme.HusnPlayer">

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

### 2. 颜色、文字和主题

关键尺寸采用截图参考值：外框圆角 `30dp`、封面圆角 `13dp`、左右内容间距 `18dp`、播放按钮高度 `58dp`、底部操作栏圆角 `26dp`。截图没有明显的独立投影，因此不人为增加卡片阴影。

**文件路径：`app/src/main/res/values/colors.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="frame">#202A29</color>

    <color name="page_gradient_start">#8ACAB9</color>
    <color name="page_gradient_center">#91C6B3</color>
    <color name="page_gradient_end">#71BDA9</color>

    <color name="text_primary">#075E50</color>
    <color name="text_secondary">#286E60</color>
    <color name="text_small">#165F53</color>

    <color name="button_green">#0E705E</color>
    <color name="button_blue">#A7CFDE</color>
    <color name="button_blue_pressed">#91BFCE</color>
    <color name="icon_dark">#092F40</color>
    <color name="icon_light">#F1FFF8</color>

    <color name="surface_soft">#BFE3D6</color>
    <color name="surface_pressed">#D9EFE6</color>

    <color name="track">#589F8D</color>
    <color name="quality_background">#82BCA9</color>

    <color name="dock_start">#C9E6DA</color>
    <color name="dock_end">#B7D9CC</color>
    <color name="dock_stroke">#D8EEE4</color>
    <color name="dock_cell">#26FFFFFF</color>
    <color name="dock_cell_active">#7AFFFFFF</color>

    <color name="transparent">#00000000</color>
</resources>
```

**文件路径：`app/src/main/res/values/strings.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Husn Player</string>
    <string name="now_playing">Now Playing</string>
    <string name="collapse">收起播放器</string>
    <string name="audio_output">音频输出</string>
    <string name="play_queue">播放队列</string>
    <string name="album_cover_description">Husn 专辑封面</string>
    <string name="lyrics">歌词</string>
    <string name="more_options">更多选项</string>
    <string name="previous_track">上一首</string>
    <string name="next_track">下一首</string>
    <string name="play">播放</string>
    <string name="pause">暂停</string>
    <string name="shuffle">随机播放</string>
    <string name="repeat">循环播放</string>
    <string name="favorite">收藏</string>
    <string name="seek_position">播放进度</string>
    <string name="lossless">HI-RES LOSSLESS</string>
</resources>
```

**文件路径：`app/src/main/res/values/themes.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.HusnPlayer" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowBackground">@color/frame</item>
        <item name="android:colorAccent">@color/button_green</item>
        <item name="android:statusBarColor">@color/transparent</item>
        <item name="android:navigationBarColor">@color/transparent</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:windowLightNavigationBar">true</item>
        <item name="android:windowActionModeOverlay">true</item>
    </style>

    <style name="PlayerIconButton">
        <item name="android:padding">8dp</item>
        <item name="android:scaleType">fitCenter</item>
        <item name="android:background">@drawable/bg_soft_button</item>
        <item name="android:tint">@color/text_primary</item>
    </style>

    <style name="DockIconButton">
        <item name="android:layout_width">0dp</item>
        <item name="android:layout_height">40dp</item>
        <item name="android:padding">12dp</item>
        <item name="android:scaleType">fitCenter</item>
        <item name="android:background">@drawable/bg_dock_cell</item>
        <item name="android:tint">@color/icon_dark</item>
    </style>

</resources>
```

### 3. 背景 drawable

**文件路径：`app/src/main/res/drawable/bg_screen.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <gradient
        android:angle="0"
        android:startColor="@color/page_gradient_start"
        android:centerColor="@color/page_gradient_center"
        android:endColor="@color/page_gradient_end" />

    <corners android:radius="30dp" />

    <stroke
        android:width="3dp"
        android:color="@color/frame" />

</shape>
```

**文件路径：`app/src/main/res/drawable/bg_soft_button.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/surface_pressed">

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_soft" />
            <corners android:radius="6dp" />
        </shape>
    </item>

</ripple>
```

**文件路径：`app/src/main/res/drawable/bg_circle_button.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/surface_pressed">

    <item>
        <shape android:shape="oval">
            <solid android:color="@color/surface_soft" />
        </shape>
    </item>

</ripple>
```

**文件路径：`app/src/main/res/drawable/bg_green_button.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#339ED4BD">

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/button_green" />
            <corners android:radius="32dp" />
        </shape>
    </item>

</ripple>
```

**文件路径：`app/src/main/res/drawable/bg_play_button.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/button_blue_pressed">

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/button_blue" />
            <corners android:radius="19dp" />
        </shape>
    </item>

</ripple>
```

**文件路径：`app/src/main/res/drawable/bg_cover_clip.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="#355E50" />
    <corners android:radius="13dp" />

</shape>
```

**文件路径：`app/src/main/res/drawable/bg_quality.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/quality_background" />
    <corners android:radius="8dp" />

</shape>
```

**文件路径：`app/src/main/res/drawable/bg_dock.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <gradient
        android:angle="270"
        android:startColor="@color/dock_start"
        android:endColor="@color/dock_end" />

    <corners android:radius="26dp" />

    <stroke
        android:width="3dp"
        android:color="@color/dock_stroke" />

</shape>
```

**文件路径：`app/src/main/res/drawable/bg_dock_cell.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/dock_cell_active" />
            <corners android:radius="7dp" />
        </shape>
    </item>

    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/dock_cell_active" />
            <corners android:radius="7dp" />
        </shape>
    </item>

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/dock_cell" />
            <corners android:radius="7dp" />
        </shape>
    </item>

</selector>
```

**文件路径：`app/src/main/res/drawable/bg_seek_progress.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <solid android:color="@color/track" />
            <corners android:radius="2dp" />
        </shape>
    </item>

    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <solid android:color="@color/button_green" />
                <corners android:radius="2dp" />
            </shape>
        </clip>
    </item>

</layer-list>
```

**文件路径：`app/src/main/res/drawable/bg_seek_thumb.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">

    <size
        android:width="12dp"
        android:height="12dp" />

    <solid android:color="@color/button_green" />

</shape>
```

### 4. 图标 drawable

**文件路径：`app/src/main/res/drawable/ic_chevron_down.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M7,10 L12,15 L17,10"
        android:strokeColor="#075E50"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_output.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M11,20 H5 V4 H14 V8 M8,6 H11 M8,17 H9 M14,10 L11,12 H9 V16 H11 L14,18 Z M17,11 C19,13 19,15 17,17 M19,8 C23,12 23,16 19,20"
        android:strokeColor="#075E50"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.5" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_queue.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M4,7 H14 M4,11 H14 M4,15 H10 M18,6 V15"
        android:strokeColor="#075E50"
        android:strokeLineCap="round"
        android:strokeWidth="1.8" />

    <path
        android:fillColor="#075E50"
        android:pathData="M18,13 A3,2.5 0,1 0,18,18 A3,2.5 0,1 0,18,13 M18,6 L22,5 V8 L18,9 Z" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_lyrics.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M13,5 H4 V19 L8,16 H16 V11 M7,8 H12 M7,11 H10 M17,3 V11 M17,4 L21,3 V6 L17,7"
        android:strokeColor="#075E50"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.6" />

    <path
        android:fillColor="#075E50"
        android:pathData="M15,10 A2.5,2 0,1 0,15,14 A2.5,2 0,1 0,15,10" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_more.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="#075E50"
        android:pathData="M12,4 A1.5,1.5 0,1 0,12,7 A1.5,1.5 0,1 0,12,4 M12,10.5 A1.5,1.5 0,1 0,12,13.5 A1.5,1.5 0,1 0,12,10.5 M12,17 A1.5,1.5 0,1 0,12,20 A1.5,1.5 0,1 0,12,17" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_previous.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="#F1FFF8"
        android:pathData="M6,6 H9 V18 H6 Z M18,6 L10,12 L18,18 Z" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_next.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="#F1FFF8"
        android:pathData="M15,6 H18 V18 H15 Z M6,6 L14,12 L6,18 Z" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_pause.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M7.5,5 V19 M16.5,5 V19"
        android:strokeColor="#092F40"
        android:strokeLineCap="round"
        android:strokeWidth="4.5" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_play.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="#092F40"
        android:pathData="M7,4 L20,12 L7,20 Z" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_shuffle.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M4,6 H6 L18,18 H21 M17,14 L21,18 L17,22 M4,18 H6 L10,14 M14,10 L18,6 H21 M17,2 L21,6 L17,10"
        android:strokeColor="#092F40"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_repeat.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M5,10 V6 H20 M17,3 L20,6 L17,9 M19,14 V18 H4 M7,15 L4,18 L7,21"
        android:strokeColor="#092F40"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_heart.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M12,20 L4.2,12.4 C-1,7.2 6.2,0.8 12,7 C17.8,0.8 25,7.2 19.8,12.4 Z"
        android:strokeColor="#092F40"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />

</vector>
```

**文件路径：`app/src/main/res/drawable/ic_heart_filled.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="#075E50"
        android:pathData="M12,20 L4.2,12.4 C-1,7.2 6.2,0.8 12,7 C17.8,0.8 25,7.2 19.8,12.4 Z" />

</vector>
```

### 5. 可运行的矢量封面

此文件仅解决没有原始封面资源时的预览和运行问题。替换为真实封面后，还应移除布局中的 `coverTitle`、`coverArtist` 两个叠加文字，避免与原图文字重复。

**文件路径：`app/src/main/res/drawable/album_cover.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="248dp"
    android:height="248dp"
    android:viewportWidth="248"
    android:viewportHeight="248">

    <path android:pathData="M0,0 H248 V248 H0 Z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:startX="0"
                android:startY="0"
                android:endX="248"
                android:endY="248"
                android:type="linear">
                <item android:offset="0" android:color="#4B7563" />
                <item android:offset="0.6" android:color="#315B4D" />
                <item android:offset="1" android:color="#173F35" />
            </gradient>
        </aapt:attr>
    </path>

    <path
        android:fillColor="#234B3F"
        android:pathData="M0,174 C40,161 71,177 109,169 C146,160 194,177 248,164 V248 H0 Z" />

    <path
        android:fillColor="#507565"
        android:pathData="M0,184 H248 V187 H0 Z M0,207 H248 V209 H0 Z M0,224 H248 V226 H0 Z" />

    <path
        android:fillColor="#729381"
        android:fillAlpha="0.4"
        android:pathData="M0,192 H82 V194 H0 Z M150,180 H248 V182 H150 Z M83,218 H231 V220 H83 Z" />

    <path
        android:fillColor="#193B30"
        android:pathData="M212,178 C215,138 215,101 203,65 L222,47 C235,83 226,124 232,178 Z M20,181 L23,87 L33,87 L30,181 Z" />

    <path
        android:fillColor="#285443"
        android:pathData="M0,63 C4,39 28,35 37,51 C53,47 59,67 47,78 C57,94 37,110 24,99 C8,112 -4,91 0,79 Z M151,0 C142,13 150,31 167,32 C160,49 179,64 193,56 C196,79 225,83 236,62 C258,69 263,36 245,27 L248,0 Z" />

    <path
        android:fillColor="#638F70"
        android:pathData="M3,48 C5,37 18,36 21,47 C19,58 8,61 3,48 Z M23,58 C22,47 36,44 41,53 C44,64 30,69 23,58 Z M151,18 C150,8 163,8 168,15 C173,26 156,30 151,18 Z M175,7 C177,-4 191,-2 193,8 C193,19 177,22 175,7 Z M223,9 C224,-2 237,-1 240,9 C240,20 226,22 223,9 Z" />

    <path
        android:fillColor="#0E2E26"
        android:pathData="M187,27 C182,13 197,9 205,16 C216,11 226,23 219,33 C225,47 212,54 201,45 C188,46 180,36 187,27 Z M16,66 C10,56 21,50 28,56 C37,52 44,62 37,69 C40,82 26,85 22,76 C12,78 8,72 16,66 Z" />

    <path
        android:fillColor="#315B4B"
        android:pathData="M0,132 H28 V181 H0 Z M35,124 H57 V182 H35 Z" />

    <path
        android:fillColor="#112F27"
        android:pathData="M0,132 L14,117 L29,132 Z M29,126 L44,109 L62,130 L55,139 L44,128 Z" />

    <path
        android:fillColor="#809180"
        android:pathData="M126,88 C132,84 139,86 141,94 L141,128 L136,155 L137,187 L130,188 L127,156 L125,127 Z" />

    <path
        android:fillColor="#273C33"
        android:pathData="M126,76 C126,68 135,65 139,72 L137,84 L129,86 Z M130,86 L140,91 L136,124 L130,119 Z" />

    <path
        android:fillColor="#D87598"
        android:pathData="M111,89 C106,85 108,76 114,75 C121,74 125,82 122,87 L118,94 Z" />

    <path
        android:fillColor="#AA496D"
        android:pathData="M108,80 C108,71 121,70 124,79 L122,85 L119,79 L114,80 L112,88 Z" />

    <path android:pathData="M111,93 C116,88 122,91 124,99 L120,125 L130,153 C119,160 108,158 99,153 L109,126 L107,106 Z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:startX="100"
                android:startY="110"
                android:endX="128"
                android:endY="130"
                android:type="linear">
                <item android:offset="0" android:color="#F09AB5" />
                <item android:offset="0.5" android:color="#D7658F" />
                <item android:offset="1" android:color="#8F3D5A" />
            </gradient>
        </aapt:attr>
    </path>

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M114,99 L124,111 L130,96 M120,101 L129,108 L134,94"
        android:strokeColor="#D77B98"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="4" />

    <path
        android:fillColor="#D17394"
        android:pathData="M109,155 L115,156 L114,184 L120,198 L113,201 L107,184 Z M120,156 L125,154 L123,180 L125,195 L134,199 L133,202 L122,201 L118,181 Z" />

    <path
        android:fillColor="#D880A0"
        android:fillAlpha="0.16"
        android:pathData="M108,207 L127,205 L124,229 L117,241 L109,225 Z" />

    <path
        android:fillColor="#102D25"
        android:fillAlpha="0.45"
        android:pathData="M85,201 C94,196 133,195 144,201 C134,207 97,208 85,201 Z" />

</vector>
```

### 6. 页面 XML

封面使用 `1:1` 约束比例；顶部、歌曲信息、播放区及底部操作栏均通过 ConstraintLayout 定位。封面之后的纵向间距保持固定，小屏由 NestedScrollView 承担滚动。

**文件路径：`app/src/main/res/layout/activity_main.xml`**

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
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_margin="3dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/playerContent"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:paddingBottom="7dp"
                app:layout_constraintWidth_max="420dp"
                app:layout_constraintTop_toTopOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent">

                <ImageButton
                    android:id="@+id/collapseButton"
                    style="@style/PlayerIconButton"
                    android:layout_width="31dp"
                    android:layout_height="31dp"
                    android:layout_marginStart="10dp"
                    android:layout_marginTop="10dp"
                    android:background="@drawable/bg_circle_button"
                    android:contentDescription="@string/collapse"
                    android:src="@drawable/ic_chevron_down"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/toolbarTitle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="16dp"
                    android:layout_marginEnd="8dp"
                    android:ellipsize="end"
                    android:fontFamily="sans-serif-medium"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:text="@string/now_playing"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp"
                    app:layout_constraintStart_toEndOf="@id/collapseButton"
                    app:layout_constraintEnd_toStartOf="@id/outputButton"
                    app:layout_constraintTop_toTopOf="@id/collapseButton"
                    app:layout_constraintBottom_toBottomOf="@id/collapseButton" />

                <ImageButton
                    android:id="@+id/outputButton"
                    style="@style/PlayerIconButton"
                    android:layout_width="36dp"
                    android:layout_height="31dp"
                    android:layout_marginEnd="5dp"
                    android:contentDescription="@string/audio_output"
                    android:src="@drawable/ic_output"
                    app:layout_constraintEnd_toStartOf="@id/queueButton"
                    app:layout_constraintTop_toTopOf="@id/collapseButton" />

                <ImageButton
                    android:id="@+id/queueButton"
                    style="@style/PlayerIconButton"
                    android:layout_width="36dp"
                    android:layout_height="31dp"
                    android:layout_marginEnd="15dp"
                    android:contentDescription="@string/play_queue"
                    android:src="@drawable/ic_queue"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/collapseButton" />

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/coverContainer"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:layout_marginStart="15dp"
                    android:layout_marginTop="20dp"
                    android:layout_marginEnd="15dp"
                    android:background="@drawable/bg_cover_clip"
                    android:clipToOutline="true"
                    app:layout_constraintDimensionRatio="1:1"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/collapseButton">

                    <ImageView
                        android:id="@+id/coverImage"
                        android:layout_width="0dp"
                        android:layout_height="0dp"
                        android:contentDescription="@string/album_cover_description"
                        android:scaleType="centerCrop"
                        android:src="@drawable/album_cover"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent"
                        app:layout_constraintBottom_toBottomOf="parent"
                        tools:src="@drawable/album_cover" />

                    <TextView
                        android:id="@+id/coverTitle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="29dp"
                        android:fontFamily="serif"
                        android:includeFontPadding="false"
                        android:letterSpacing="0.65"
                        android:textColor="#D0DBCF"
                        android:textSize="13sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent"
                        tools:text="HUSN" />

                    <TextView
                        android:id="@+id/coverArtist"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="14dp"
                        android:fontFamily="serif"
                        android:includeFontPadding="false"
                        android:letterSpacing="0.35"
                        android:textColor="#B6C7B6"
                        android:textSize="7sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintBottom_toBottomOf="parent"
                        tools:text="ANUV JAIN" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <TextView
                    android:id="@+id/songTitle"
                    android:layout_width="0dp"
                    android:layout_height="24dp"
                    android:layout_marginStart="15dp"
                    android:layout_marginTop="23dp"
                    android:layout_marginEnd="8dp"
                    android:ellipsize="end"
                    android:fontFamily="sans-serif-medium"
                    android:gravity="center_vertical"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:textColor="@color/text_primary"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/lyricsButton"
                    app:layout_constraintTop_toBottomOf="@id/coverContainer"
                    tools:text="Husn" />

                <TextView
                    android:id="@+id/songArtist"
                    android:layout_width="0dp"
                    android:layout_height="20dp"
                    android:layout_marginTop="1dp"
                    android:ellipsize="end"
                    android:gravity="center_vertical"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:textColor="@color/text_secondary"
                    android:textSize="14sp"
                    app:layout_constraintStart_toStartOf="@id/songTitle"
                    app:layout_constraintEnd_toEndOf="@id/songTitle"
                    app:layout_constraintTop_toBottomOf="@id/songTitle"
                    tools:text="Anuv Jain" />

                <ImageButton
                    android:id="@+id/lyricsButton"
                    style="@style/PlayerIconButton"
                    android:layout_width="35dp"
                    android:layout_height="35dp"
                    android:layout_marginTop="4dp"
                    android:layout_marginEnd="3dp"
                    android:background="@drawable/bg_circle_button"
                    android:contentDescription="@string/lyrics"
                    android:src="@drawable/ic_lyrics"
                    app:layout_constraintEnd_toStartOf="@id/moreButton"
                    app:layout_constraintTop_toTopOf="@id/songTitle" />

                <ImageButton
                    android:id="@+id/moreButton"
                    style="@style/PlayerIconButton"
                    android:layout_width="35dp"
                    android:layout_height="35dp"
                    android:layout_marginEnd="15dp"
                    android:contentDescription="@string/more_options"
                    android:src="@drawable/ic_more"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/lyricsButton" />

                <androidx.appcompat.widget.AppCompatSeekBar
                    android:id="@+id/progressSeekBar"
                    android:layout_width="0dp"
                    android:layout_height="30dp"
                    android:layout_marginTop="6dp"
                    android:layout_marginStart="15dp"
                    android:layout_marginEnd="15dp"
                    android:background="@null"
                    android:contentDescription="@string/seek_position"
                    android:max="217"
                    android:maxHeight="3dp"
                    android:minHeight="3dp"
                    android:paddingStart="6dp"
                    android:paddingEnd="2dp"
                    android:progress="4"
                    android:progressDrawable="@drawable/bg_seek_progress"
                    android:splitTrack="false"
                    android:thumb="@drawable/bg_seek_thumb"
                    android:thumbOffset="6dp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/songArtist" />

                <TextView
                    android:id="@+id/currentTime"
                    android:layout_width="wrap_content"
                    android:layout_height="16dp"
                    android:layout_marginTop="2dp"
                    android:fontFamily="sans-serif-medium"
                    android:gravity="center_vertical"
                    android:includeFontPadding="false"
                    android:textColor="@color/text_small"
                    android:textSize="10sp"
                    app:layout_constraintStart_toStartOf="@id/songTitle"
                    app:layout_constraintTop_toBottomOf="@id/progressSeekBar"
                    tools:text="00:04" />

                <TextView
                    android:id="@+id/qualityLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="16dp"
                    android:background="@drawable/bg_quality"
                    android:gravity="center"
                    android:includeFontPadding="false"
                    android:letterSpacing="0.03"
                    android:paddingStart="7dp"
                    android:paddingEnd="7dp"
                    android:text="@string/lossless"
                    android:textColor="@color/text_secondary"
                    android:textSize="8sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/currentTime" />

                <TextView
                    android:id="@+id/totalTime"
                    android:layout_width="wrap_content"
                    android:layout_height="16dp"
                    android:fontFamily="sans-serif-medium"
                    android:gravity="center_vertical"
                    android:includeFontPadding="false"
                    android:textColor="@color/text_small"
                    android:textSize="10sp"
                    app:layout_constraintEnd_toEndOf="@id/progressSeekBar"
                    app:layout_constraintTop_toTopOf="@id/currentTime"
                    tools:text="03:37" />

                <ImageButton
                    android:id="@+id/previousButton"
                    android:layout_width="0dp"
                    android:layout_height="58dp"
                    android:layout_marginStart="24dp"
                    android:layout_marginTop="23dp"
                    android:layout_marginEnd="4dp"
                    android:background="@drawable/bg_green_button"
                    android:contentDescription="@string/previous_track"
                    android:padding="20dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/ic_previous"
                    app:layout_constraintHorizontal_chainStyle="spread"
                    app:layout_constraintHorizontal_weight="1"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/playPauseButton"
                    app:layout_constraintTop_toBottomOf="@id/currentTime" />

                <ImageButton
                    android:id="@+id/playPauseButton"
                    android:layout_width="0dp"
                    android:layout_height="58dp"
                    android:layout_marginEnd="4dp"
                    android:background="@drawable/bg_play_button"
                    android:contentDescription="@string/pause"
                    android:padding="20dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/ic_pause"
                    app:layout_constraintHorizontal_weight="1"
                    app:layout_constraintStart_toEndOf="@id/previousButton"
                    app:layout_constraintEnd_toStartOf="@id/nextButton"
                    app:layout_constraintTop_toTopOf="@id/previousButton" />

                <ImageButton
                    android:id="@+id/nextButton"
                    android:layout_width="0dp"
                    android:layout_height="58dp"
                    android:layout_marginEnd="27dp"
                    android:background="@drawable/bg_green_button"
                    android:contentDescription="@string/next_track"
                    android:padding="20dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/ic_next"
                    app:layout_constraintHorizontal_weight="1"
                    app:layout_constraintStart_toEndOf="@id/playPauseButton"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/previousButton" />

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/bottomDock"
                    android:layout_width="0dp"
                    android:layout_height="48dp"
                    android:layout_marginStart="34dp"
                    android:layout_marginTop="16dp"
                    android:layout_marginEnd="37dp"
                    android:background="@drawable/bg_dock"
                    android:clipToOutline="true"
                    android:padding="4dp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/previousButton"
                    app:layout_constraintBottom_toBottomOf="parent">

                    <ImageButton
                        android:id="@+id/shuffleButton"
                        style="@style/DockIconButton"
                        android:layout_marginEnd="3dp"
                        android:contentDescription="@string/shuffle"
                        android:src="@drawable/ic_shuffle"
                        app:layout_constraintHorizontal_chainStyle="spread"
                        app:layout_constraintHorizontal_weight="1"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintEnd_toStartOf="@id/repeatButton"
                        app:layout_constraintTop_toTopOf="parent" />

                    <ImageButton
                        android:id="@+id/repeatButton"
                        style="@style/DockIconButton"
                        android:layout_marginEnd="3dp"
                        android:contentDescription="@string/repeat"
                        android:src="@drawable/ic_repeat"
                        app:layout_constraintHorizontal_weight="1"
                        app:layout_constraintStart_toEndOf="@id/shuffleButton"
                        app:layout_constraintEnd_toStartOf="@id/favoriteButton"
                        app:layout_constraintTop_toTopOf="parent" />

                    <ImageButton
                        android:id="@+id/favoriteButton"
                        style="@style/DockIconButton"
                        android:contentDescription="@string/favorite"
                        android:src="@drawable/ic_heart"
                        app:layout_constraintHorizontal_weight="1"
                        app:layout_constraintStart_toEndOf="@id/repeatButton"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                </androidx.constraintlayout.widget.ConstraintLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 7. Kotlin：ViewBinding、Mock 数据与完整交互

这里是 UI Mock 播放器：进度按真实经过时间推进，不包含音频文件和音频解码。默认歌曲、进度及播放状态对应截图的 `Husn / Anuv Jain / 00:04 / 03:37 / 暂停图标`。

**文件路径：`app/src/main/java/com/example/husnplayer/MainActivity.kt`**

```kotlin
package com.example.husnplayer

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.husnplayer.databinding.ActivityMainBinding
import java.util.Locale
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private data class Track(
        val id: String,
        val title: String,
        val artist: String,
        val durationSeconds: Int,
        val coverResource: Int
    )

    private enum class RepeatMode {
        OFF,
        ALL,
        ONE
    }

    private val tracks = listOf(
        Track(
            id = "husn",
            title = "Husn",
            artist = "Anuv Jain",
            durationSeconds = 217,
            coverResource = R.drawable.album_cover
        ),
        Track(
            id = "baarishein_demo",
            title = "Baarishein",
            artist = "Anuv Jain",
            durationSeconds = 207,
            coverResource = R.drawable.album_cover
        ),
        Track(
            id = "alag_aasmaan_demo",
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            durationSeconds = 212,
            coverResource = R.drawable.album_cover
        )
    )

    private val handler = Handler(Looper.getMainLooper())
    private val favorites = mutableSetOf<String>()

    private var currentTrackIndex = 0
    private var positionMs = 4_000L
    private var isPlaying = true
    private var shuffleEnabled = false
    private var repeatMode = RepeatMode.OFF
    private var isTracking = false
    private var lastTickTime = 0L

    private val currentTrack: Track
        get() = tracks[currentTrackIndex]

    private val ticker = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtime()
            val elapsed = (now - lastTickTime).coerceAtLeast(0L)
            lastTickTime = now

            if (isPlaying && !isTracking) {
                val durationMs = currentTrack.durationSeconds * 1_000L
                positionMs = (positionMs + elapsed).coerceAtMost(durationMs)

                if (positionMs >= durationMs) {
                    handleTrackCompletion()
                } else {
                    renderProgress()
                }
            }

            handler.postDelayed(this, 200L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        restoreState(savedInstanceState)
        bindActions()
        renderTrack()
    }

    override fun onStart() {
        super.onStart()
        lastTickTime = SystemClock.elapsedRealtime()
        handler.removeCallbacks(ticker)
        handler.postDelayed(ticker, 200L)
    }

    override fun onStop() {
        handler.removeCallbacks(ticker)
        super.onStop()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus && ::binding.isInitialized) {
            configureSystemBars()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_TRACK_INDEX, currentTrackIndex)
        outState.putLong(KEY_POSITION, positionMs)
        outState.putBoolean(KEY_PLAYING, isPlaying)
        outState.putBoolean(KEY_SHUFFLE, shuffleEnabled)
        outState.putString(KEY_REPEAT, repeatMode.name)
        outState.putStringArrayList(KEY_FAVORITES, ArrayList(favorites))
        super.onSaveInstanceState(outState)
    }

    private fun configureSystemBars() {
        WindowInsetsControllerCompat(window, binding.root).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun restoreState(state: Bundle?) {
        if (state == null) return

        currentTrackIndex = state.getInt(KEY_TRACK_INDEX, 0)
            .coerceIn(tracks.indices)

        positionMs = state.getLong(KEY_POSITION, 4_000L)
            .coerceIn(0L, currentTrack.durationSeconds * 1_000L)

        isPlaying = state.getBoolean(KEY_PLAYING, true)
        shuffleEnabled = state.getBoolean(KEY_SHUFFLE, false)

        repeatMode = RepeatMode.entries.firstOrNull {
            it.name == state.getString(KEY_REPEAT)
        } ?: RepeatMode.OFF

        favorites.clear()
        favorites.addAll(state.getStringArrayList(KEY_FAVORITES).orEmpty())
    }

    private fun bindActions() {
        binding.collapseButton.setOnClickListener {
            finish()
        }

        binding.playPauseButton.setOnClickListener {
            if (!isPlaying &&
                positionMs >= currentTrack.durationSeconds * 1_000L
            ) {
                positionMs = 0L
            }

            isPlaying = !isPlaying
            lastTickTime = SystemClock.elapsedRealtime()
            renderPlaybackState()
            renderProgress()
        }

        binding.previousButton.setOnClickListener {
            if (positionMs > 3_000L) {
                positionMs = 0L
                lastTickTime = SystemClock.elapsedRealtime()
                renderProgress()
            } else {
                val previousIndex =
                    (currentTrackIndex - 1 + tracks.size) % tracks.size
                selectTrack(previousIndex)
            }
        }

        binding.nextButton.setOnClickListener {
            selectTrack(nextTrackIndex())
        }

        binding.shuffleButton.setOnClickListener {
            shuffleEnabled = !shuffleEnabled
            renderModeButtons()

            showMessage(
                if (shuffleEnabled) {
                    "随机播放已开启"
                } else {
                    "随机播放已关闭"
                }
            )
        }

        binding.repeatButton.setOnClickListener {
            repeatMode = when (repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }

            renderModeButtons()
            showMessage(repeatDescription())
        }

        binding.favoriteButton.setOnClickListener {
            toggleFavorite()
        }

        binding.outputButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("音频输出")
                .setMessage("当前为 UI 演示模式，未连接音频播放引擎。")
                .setPositiveButton("知道了", null)
                .show()
        }

        binding.queueButton.setOnClickListener {
            showQueue()
        }

        binding.lyricsButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("${currentTrack.title} · 歌词")
                .setMessage("当前 Mock 数据未包含歌词资源。")
                .setPositiveButton("关闭", null)
                .show()
        }

        binding.moreButton.setOnClickListener {
            showMoreMenu()
        }

        binding.progressSeekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        positionMs = progress * 1_000L
                        binding.currentTime.text = formatTime(progress)
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {
                    isTracking = true
                }

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    isTracking = false
                    lastTickTime = SystemClock.elapsedRealtime()

                    if (isPlaying &&
                        positionMs >= currentTrack.durationSeconds * 1_000L
                    ) {
                        handleTrackCompletion()
                    } else {
                        renderProgress()
                    }
                }
            }
        )
    }

    private fun selectTrack(index: Int) {
        currentTrackIndex = index.coerceIn(tracks.indices)
        positionMs = 0L
        isPlaying = true
        lastTickTime = SystemClock.elapsedRealtime()
        renderTrack()
    }

    private fun nextTrackIndex(): Int {
        if (!shuffleEnabled || tracks.size < 2) {
            return (currentTrackIndex + 1) % tracks.size
        }

        val offset = Random.nextInt(1, tracks.size)
        return (currentTrackIndex + offset) % tracks.size
    }

    private fun handleTrackCompletion() {
        when {
            repeatMode == RepeatMode.ONE -> {
                positionMs = 0L
                lastTickTime = SystemClock.elapsedRealtime()
                renderProgress()
            }

            shuffleEnabled -> {
                selectTrack(nextTrackIndex())
            }

            currentTrackIndex < tracks.lastIndex -> {
                selectTrack(currentTrackIndex + 1)
            }

            repeatMode == RepeatMode.ALL -> {
                selectTrack(0)
            }

            else -> {
                positionMs = currentTrack.durationSeconds * 1_000L
                isPlaying = false
                renderProgress()
                renderPlaybackState()
            }
        }
    }

    private fun renderTrack() {
        binding.songTitle.text = currentTrack.title
        binding.songArtist.text = currentTrack.artist
        binding.coverImage.setImageResource(currentTrack.coverResource)
        binding.coverImage.contentDescription =
            "${currentTrack.title} 专辑封面"

        binding.coverTitle.text = currentTrack.title.uppercase(Locale.ROOT)
        binding.coverArtist.text = currentTrack.artist.uppercase(Locale.ROOT)

        binding.progressSeekBar.max = currentTrack.durationSeconds
        binding.totalTime.text = formatTime(currentTrack.durationSeconds)

        renderProgress()
        renderPlaybackState()
        renderModeButtons()
        renderFavorite()
    }

    private fun renderProgress() {
        val seconds = (positionMs / 1_000L).toInt()
            .coerceIn(0, currentTrack.durationSeconds)

        binding.progressSeekBar.progress = seconds
        binding.currentTime.text = formatTime(seconds)
    }

    private fun renderPlaybackState() {
        binding.playPauseButton.setImageResource(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )

        binding.playPauseButton.contentDescription = getString(
            if (isPlaying) R.string.pause else R.string.play
        )
    }

    private fun renderModeButtons() {
        binding.shuffleButton.isSelected = shuffleEnabled
        binding.shuffleButton.contentDescription =
            if (shuffleEnabled) "关闭随机播放" else "开启随机播放"

        binding.repeatButton.isSelected = repeatMode != RepeatMode.OFF
        binding.repeatButton.contentDescription = repeatDescription()
    }

    private fun repeatDescription(): String {
        return when (repeatMode) {
            RepeatMode.OFF -> "循环播放已关闭"
            RepeatMode.ALL -> "列表循环"
            RepeatMode.ONE -> "单曲循环"
        }
    }

    private fun toggleFavorite() {
        val id = currentTrack.id

        if (!favorites.add(id)) {
            favorites.remove(id)
        }

        renderFavorite()
    }

    private fun renderFavorite() {
        val isFavorite = currentTrack.id in favorites

        binding.favoriteButton.isSelected = isFavorite
        binding.favoriteButton.setImageResource(
            if (isFavorite) {
                R.drawable.ic_heart_filled
            } else {
                R.drawable.ic_heart
            }
        )

        binding.favoriteButton.contentDescription =
            if (isFavorite) "取消收藏" else "收藏歌曲"
    }

    private fun showQueue() {
        val labels = tracks.map { track ->
            "${track.title} — ${track.artist}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("播放队列")
            .setSingleChoiceItems(labels, currentTrackIndex) { dialog, index ->
                selectTrack(index)
                dialog.dismiss()
            }
            .setNegativeButton("关闭", null)
            .show()
    }

    private fun showMoreMenu() {
        PopupMenu(this, binding.moreButton).apply {
            menu.add(0, MENU_FAVORITE, 0, "收藏 / 取消收藏")
            menu.add(0, MENU_RESTART, 1, "从头播放")
            menu.add(0, MENU_DETAILS, 2, "歌曲信息")

            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_FAVORITE -> {
                        toggleFavorite()
                        true
                    }

                    MENU_RESTART -> {
                        positionMs = 0L
                        isPlaying = true
                        lastTickTime = SystemClock.elapsedRealtime()
                        renderProgress()
                        renderPlaybackState()
                        true
                    }

                    MENU_DETAILS -> {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle(currentTrack.title)
                            .setMessage(
                                "歌手：${currentTrack.artist}\n" +
                                    "时长：${formatTime(currentTrack.durationSeconds)}\n" +
                                    "音质标签：HI-RES LOSSLESS\n" +
                                    "数据来源：本地 Mock"
                            )
                            .setPositiveButton("关闭", null)
                            .show()
                        true
                    }

                    else -> false
                }
            }

            show()
        }
    }

    private fun formatTime(seconds: Int): String {
        return String.format(
            Locale.US,
            "%02d:%02d",
            seconds / 60,
            seconds % 60
        )
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val KEY_TRACK_INDEX = "track_index"
        private const val KEY_POSITION = "position_ms"
        private const val KEY_PLAYING = "playing"
        private const val KEY_SHUFFLE = "shuffle"
        private const val KEY_REPEAT = "repeat_mode"
        private const val KEY_FAVORITES = "favorites"

        private const val MENU_FAVORITE = 1
        private const val MENU_RESTART = 2
        private const val MENU_DETAILS = 3
    }
}
```

使用 **JDK 17、Gradle 8.9** 配合上述 Android Gradle Plugin。XML 预览可直接打开 `activity_main.xml`；将预览设备宽度设置为 `286dp` 时最接近截图的参考比例。

以上代码未在当前会话中执行 Android 构建或截图比对。要达到要求中的严格视觉还原，仍需原始封面资源，以及实际设备截图上的尺寸、字体和色值校准。