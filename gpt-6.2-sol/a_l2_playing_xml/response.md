我会按参考图的比例搭建播放器，并把播放队列放在右上角按钮打开的弹窗里，保持首屏与设计图一致。截图中的封面是独立的位图素材，代码会提供可运行的占位资源，并说明原图的裁切范围。下面是一个可运行的 Android XML + Kotlin 播放器页面。首屏布局以参考图的可见区域为基准：封面保持 1:1，播放器整体支持滚动，播放队列通过右上角按钮打开，使用 `RecyclerView`。

**还原边界：**参考图未标注 dp、字体或原始色值。以下色值是根据聊天图估算的固定值，不是原设计稿的取样值。封面位图不包含在代码里，项目自带可预览的渐变占位图。若有参考图原文件，可按当前 286 × 581 预览图的坐标裁切 `x=18, y=64, w=246, h=246`，用裁切后的 `husn_cover.png` 替换同名 XML drawable；无需修改布局或 Kotlin。播放、进度、切歌、队列和收藏均为本地 Mock，不输出音频。

**构建配置**

`settings.gradle.kts`
```kotlin
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "HusnPlayer"
include(":app")
```

`gradle.properties`
```properties
android.useAndroidX=true
```

`app/build.gradle.kts`
```kotlin
plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}
android {
    namespace = "com.example.husnplayer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.husnplayer"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures { viewBinding = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
}
```

`app/src/main/AndroidManifest.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:label="@string/app_name" android:theme="@style/Theme.HusnPlayer" android:supportsRtl="true">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**基础资源**

`app/src/main/res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="frame">#162B26</color>
    <color name="surface_top">#83BFAE</color>
    <color name="surface_center">#9DC6B9</color>
    <color name="surface_bottom">#85BFAE</color>
    <color name="ink">#064E41</color>
    <color name="ink_secondary">#2D645A</color>
    <color name="ink_segment">#142E2A</color>
    <color name="ink_play">#102B37</color>
    <color name="mint_key">#C2E5DA</color>
    <color name="blue_key">#A5C9DF</color>
    <color name="green_key">#106651</color>
    <color name="on_green">#F1FFF9</color>
    <color name="track">#629F90</color>
    <color name="chip">#82B5A7</color>
    <color name="group">#DAEEE8</color>
    <color name="segment">#C6DCD6</color>
    <color name="cover_light">#537B71</color>
    <color name="cover_dark">#193C35</color>
    <color name="ripple_dark">#24064E41</color>
    <color name="ripple_light">#33F1FFF9</color>
</resources>
```

`app/src/main/res/values/strings.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Husn Player</string>
    <string name="now_playing">Now Playing</string>
    <string name="close_player">Close player</string>
    <string name="audio_output">Audio output</string>
    <string name="queue">Play queue</string>
    <string name="track_info">Track information</string>
    <string name="more_options">More options</string>
    <string name="seek">Playback position</string>
    <string name="previous">Previous track</string>
    <string name="next">Next track</string>
    <string name="pause">Pause</string>
    <string name="play">Play</string>
    <string name="shuffle">Shuffle</string>
    <string name="repeat">Repeat track</string>
    <string name="favorite">Favorite</string>
    <string name="quality">HI-RES LOSSLESS</string>
    <string name="close">Close</string>
    <string name="restart">Restart track</string>
    <string name="output_phone">This device</string>
    <string name="output_headphones">Headphones (demo)</string>
    <string name="track_details">%1$s\n%2$s · %3$s</string>
</resources>
```

`app/src/main/res/values/styles.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.HusnPlayer" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="android:fontFamily">sans-serif</item>
        <item name="android:windowBackground">@color/frame</item>
        <item name="android:statusBarColor">@color/frame</item>
        <item name="android:navigationBarColor">@color/frame</item>
        <item name="android:windowLightStatusBar">false</item>
        <item name="colorAccent">@color/green_key</item>
    </style>
    <style name="PlayerIcon">
        <item name="android:padding">0dp</item>
        <item name="android:scaleType">centerInside</item>
        <item name="android:stateListAnimator">@null</item>
    </style>
    <style name="PlayerTime">
        <item name="android:includeFontPadding">false</item>
        <item name="android:fontFamily">sans-serif-medium</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">11sp</item>
    </style>
</resources>
```

**背景与进度条**

`app/src/main/res/drawable/bg_screen.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="26dp" />
    <gradient android:type="linear" android:angle="315" android:startColor="@color/surface_top"
        android:centerColor="@color/surface_center" android:endColor="@color/surface_bottom" />
</shape>
```

`app/src/main/res/drawable/bg_frame.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="26dp" />
    <stroke android:width="2dp" android:color="@color/frame" />
    <solid android:color="@android:color/transparent" />
</shape>
```

`app/src/main/res/drawable/husn_cover.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient android:angle="270" android:startColor="@color/cover_light" android:endColor="@color/cover_dark" />
</shape>
```

`app/src/main/res/drawable/bg_cover_clip.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/cover_dark" />
    <corners android:radius="12dp" />
</shape>
```

`app/src/main/res/drawable/bg_mint_round.xml`
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="@color/ripple_dark">
    <item><shape><solid android:color="@color/mint_key" /><corners android:radius="50dp" /></shape></item>
</ripple>
```

`app/src/main/res/drawable/bg_mint_start.xml`
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="@color/ripple_dark">
    <item><shape><solid android:color="@color/mint_key" /><corners android:radius="15dp" android:topRightRadius="5dp" android:bottomRightRadius="5dp" /></shape></item>
</ripple>
```

`app/src/main/res/drawable/bg_mint_end.xml`
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="@color/ripple_dark">
    <item><shape><solid android:color="@color/mint_key" /><corners android:radius="15dp" android:topLeftRadius="5dp" android:bottomLeftRadius="5dp" /></shape></item>
</ripple>
```

`app/src/main/res/drawable/bg_skip.xml`
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="@color/ripple_light">
    <item><shape><solid android:color="@color/green_key" /><corners android:radius="32dp" /></shape></item>
</ripple>
```

`app/src/main/res/drawable/bg_play.xml`
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="@color/ripple_dark">
    <item><shape><solid android:color="@color/blue_key" /><corners android:radius="19dp" /></shape></item>
</ripple>
```

`app/src/main/res/drawable/bg_chip.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/chip" />
    <corners android:radius="8dp" />
</shape>
```

`app/src/main/res/drawable/bg_segments.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/group" />
    <corners android:radius="24dp" />
</shape>
```

`app/src/main/res/drawable/bg_segment.xml`
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="@color/ripple_dark">
    <item>
        <selector>
            <item android:state_selected="true"><shape><solid android:color="@color/mint_key" /><corners android:radius="6dp" /></shape></item>
            <item><shape><solid android:color="@color/segment" /><corners android:radius="6dp" /></shape></item>
        </selector>
    </item>
</ripple>
```

`app/src/main/res/drawable/seek_track.xml`
```xml
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape><solid android:color="@color/track" /><corners android:radius="2dp" /></shape>
    </item>
    <item android:id="@android:id/progress">
        <clip android:clipOrientation="horizontal" android:gravity="start">
            <shape><solid android:color="@color/green_key" /><corners android:radius="2dp" /></shape>
        </clip>
    </item>
</layer-list>
```

`app/src/main/res/drawable/seek_thumb.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <size android:width="12dp" android:height="12dp" />
    <solid android:color="@color/ink" />
</shape>
```

**图标**

`app/src/main/res/drawable/ic_down.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="14dp" android:height="14dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink" android:strokeWidth="2.4" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M6,9L12,15L18,9" />
</vector>
```

`app/src/main/res/drawable/ic_output.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="18dp" android:height="18dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M9,21H6C4.9,21 4,20.1 4,19V5C4,3.9 4.9,3 6,3H12C13.1,3 14,3.9 14,5V7M8,18H9M11,13H13L16,10V21L13,18H11ZM19,12C21.5,14 21.5,17 19,19" />
</vector>
```

`app/src/main/res/drawable/ic_queue.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="18dp" android:height="18dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink" android:strokeWidth="2" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M4,6H15M4,10H13M4,14H9M18,15V7L21,6" />
    <path android:fillColor="@color/ink" android:pathData="M18,16A3,2.4 0,1 1,12 16A3,2.4 0,1 1,18 16Z" />
</vector>
```

`app/src/main/res/drawable/ic_info.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="18dp" android:height="18dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink" android:strokeWidth="1.9" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M13,5H4V20L8,17H14L18,13M7,9H12M7,12H10M12,13L13,9L19,3L22,6L16,12Z" />
</vector>
```

`app/src/main/res/drawable/ic_more.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="16dp" android:height="16dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink" android:strokeWidth="3.6" android:strokeLineCap="round" android:pathData="M12,5L12,5.1M12,12L12,12.1M12,19L12,19.1" />
</vector>
```

`app/src/main/res/drawable/ic_previous.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="18dp" android:height="18dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/on_green" android:pathData="M5,5H8V19H5ZM19,5L9,12L19,19Z" />
</vector>
```

`app/src/main/res/drawable/ic_next.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="18dp" android:height="18dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/on_green" android:pathData="M19,5H16V19H19ZM5,5L15,12L5,19Z" />
</vector>
```

`app/src/main/res/drawable/ic_pause.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="22dp" android:height="22dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink_play" android:strokeWidth="4.6" android:strokeLineCap="round" android:pathData="M8,6V18M16,6V18" />
</vector>
```

`app/src/main/res/drawable/ic_play.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="22dp" android:height="22dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/ink_play" android:pathData="M8,4L21,12L8,20Z" />
</vector>
```

`app/src/main/res/drawable/ic_shuffle.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="17dp" android:height="17dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink_segment" android:strokeWidth="2" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M4,5C6,5 8,6 10,9M4,19C10,19 12,5 20,5M16,3L20,5L17,8M14,15C16,18 18,19 20,19M17,16L20,19L17,21" />
</vector>
```

`app/src/main/res/drawable/ic_repeat.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="17dp" android:height="17dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink_segment" android:strokeWidth="2" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M4,10V7C4,6 5,5 6,5H20M17,2L20,5L17,8M20,14V17C20,18 19,19 18,19H4M7,16L4,19L7,22" />
</vector>
```

`app/src/main/res/drawable/ic_heart.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="17dp" android:height="17dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:strokeColor="@color/ink_segment" android:strokeWidth="2" android:strokeLineJoin="round" android:pathData="M12,20L4.1,12.1C-0.4,7.6 6.1,1.1 10.6,5.6L12,7L13.4,5.6C17.9,1.1 24.4,7.6 19.9,12.1Z" />
</vector>
```

`app/src/main/res/drawable/ic_heart_filled.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="17dp" android:height="17dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/ink_segment" android:strokeColor="@color/ink_segment" android:strokeWidth="2" android:strokeLineJoin="round" android:pathData="M12,20L4.1,12.1C-0.4,7.6 6.1,1.1 10.6,5.6L12,7L13.4,5.6C17.9,1.1 24.4,7.6 19.9,12.1Z" />
</vector>
```

**页面布局**

`app/src/main/res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_screen"
    android:clipToOutline="true"
    android:fillViewport="true"
    android:foreground="@drawable/bg_frame"
    android:scrollbars="none"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:paddingBottom="8dp"
            app:layout_constraintWidth_max="400dp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <ImageButton
                android:id="@+id/closeButton"
                style="@style/PlayerIcon"
                android:layout_width="30dp"
                android:layout_height="30dp"
                android:layout_marginStart="14dp"
                android:layout_marginTop="13dp"
                android:background="@drawable/bg_mint_round"
                android:contentDescription="@string/close_player"
                android:src="@drawable/ic_down"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/header"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginEnd="8dp"
                android:ellipsize="end"
                android:fontFamily="sans-serif-medium"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="@string/now_playing"
                android:textColor="@color/ink"
                android:textSize="14sp"
                app:layout_constraintStart_toEndOf="@id/closeButton"
                app:layout_constraintEnd_toStartOf="@id/outputButton"
                app:layout_constraintTop_toTopOf="@id/closeButton"
                app:layout_constraintBottom_toBottomOf="@id/closeButton" />

            <ImageButton
                android:id="@+id/outputButton"
                style="@style/PlayerIcon"
                android:layout_width="36dp"
                android:layout_height="30dp"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_mint_start"
                android:contentDescription="@string/audio_output"
                android:src="@drawable/ic_output"
                app:layout_constraintEnd_toStartOf="@id/queueButton"
                app:layout_constraintTop_toTopOf="@id/closeButton" />

            <ImageButton
                android:id="@+id/queueButton"
                style="@style/PlayerIcon"
                android:layout_width="36dp"
                android:layout_height="30dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_mint_end"
                android:contentDescription="@string/queue"
                android:src="@drawable/ic_queue"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/closeButton" />

            <ImageView
                android:id="@+id/cover"
                android:layout_width="0dp"
                android:layout_height="0dp"
                android:layout_marginStart="18dp"
                android:layout_marginTop="21dp"
                android:layout_marginEnd="22dp"
                android:background="@drawable/bg_cover_clip"
                android:clipToOutline="true"
                android:importantForAccessibility="no"
                android:scaleType="centerCrop"
                android:src="@drawable/husn_cover"
                app:layout_constraintDimensionRatio="H,1:1"
                app:layout_constraintTop_toBottomOf="@id/closeButton"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent" />

            <LinearLayout
                android:id="@+id/metadata"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:layout_marginEnd="12dp"
                android:orientation="vertical"
                app:layout_constraintStart_toStartOf="@id/cover"
                app:layout_constraintEnd_toStartOf="@id/trackActions"
                app:layout_constraintTop_toBottomOf="@id/cover">

                <TextView
                    android:id="@+id/songTitle"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:textColor="@color/ink"
                    android:textSize="19sp"
                    android:textStyle="bold"
                    tools:text="Husn" />

                <TextView
                    android:id="@+id/songArtist"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:ellipsize="end"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:textColor="@color/ink_secondary"
                    android:textSize="14sp"
                    tools:text="Anuv Jain" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/trackActions"
                android:layout_width="wrap_content"
                android:layout_height="36dp"
                android:layout_marginEnd="20dp"
                android:orientation="horizontal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/metadata"
                app:layout_constraintBottom_toBottomOf="@id/metadata">

                <ImageButton
                    android:id="@+id/infoButton"
                    style="@style/PlayerIcon"
                    android:layout_width="34dp"
                    android:layout_height="match_parent"
                    android:background="@drawable/bg_mint_start"
                    android:contentDescription="@string/track_info"
                    android:src="@drawable/ic_info" />

                <ImageButton
                    android:id="@+id/moreButton"
                    style="@style/PlayerIcon"
                    android:layout_width="34dp"
                    android:layout_height="match_parent"
                    android:layout_marginStart="2dp"
                    android:background="@drawable/bg_mint_end"
                    android:contentDescription="@string/more_options"
                    android:src="@drawable/ic_more" />
            </LinearLayout>

            <SeekBar
                android:id="@+id/seekBar"
                android:layout_width="0dp"
                android:layout_height="24dp"
                android:layout_marginTop="11dp"
                android:background="@null"
                android:contentDescription="@string/seek"
                android:max="217"
                android:maxHeight="4dp"
                android:minHeight="4dp"
                android:paddingStart="6dp"
                android:paddingEnd="1dp"
                android:progress="4"
                android:progressDrawable="@drawable/seek_track"
                android:saveEnabled="false"
                android:splitTrack="false"
                android:thumb="@drawable/seek_thumb"
                android:thumbOffset="6dp"
                app:layout_constraintStart_toStartOf="@id/cover"
                app:layout_constraintEnd_toEndOf="@id/cover"
                app:layout_constraintTop_toBottomOf="@id/metadata" />

            <TextView
                android:id="@+id/quality"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="5dp"
                android:background="@drawable/bg_chip"
                android:gravity="center"
                android:includeFontPadding="false"
                android:minHeight="16dp"
                android:paddingStart="8dp"
                android:paddingEnd="8dp"
                android:text="@string/quality"
                android:textColor="@color/ink"
                android:textSize="9sp"
                app:layout_constraintStart_toStartOf="@id/cover"
                app:layout_constraintEnd_toEndOf="@id/cover"
                app:layout_constraintTop_toBottomOf="@id/seekBar" />

            <TextView
                android:id="@+id/elapsed"
                style="@style/PlayerTime"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="4dp"
                android:ellipsize="end"
                android:maxLines="1"
                app:layout_constraintStart_toStartOf="@id/cover"
                app:layout_constraintEnd_toStartOf="@id/quality"
                app:layout_constraintTop_toTopOf="@id/quality"
                app:layout_constraintBottom_toBottomOf="@id/quality"
                tools:text="00:04" />

            <TextView
                android:id="@+id/duration"
                style="@style/PlayerTime"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:ellipsize="end"
                android:gravity="end"
                android:maxLines="1"
                app:layout_constraintStart_toEndOf="@id/quality"
                app:layout_constraintEnd_toEndOf="@id/cover"
                app:layout_constraintTop_toTopOf="@id/quality"
                app:layout_constraintBottom_toBottomOf="@id/quality"
                tools:text="03:37" />

            <LinearLayout
                android:id="@+id/transport"
                android:layout_width="0dp"
                android:layout_height="58dp"
                android:layout_marginStart="8dp"
                android:layout_marginTop="23dp"
                android:layout_marginEnd="8dp"
                android:orientation="horizontal"
                app:layout_constraintStart_toStartOf="@id/cover"
                app:layout_constraintEnd_toEndOf="@id/cover"
                app:layout_constraintTop_toBottomOf="@id/quality">

                <ImageButton
                    android:id="@+id/previousButton"
                    style="@style/PlayerIcon"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="@drawable/bg_skip"
                    android:contentDescription="@string/previous"
                    android:src="@drawable/ic_previous" />

                <ImageButton
                    android:id="@+id/playButton"
                    style="@style/PlayerIcon"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_marginStart="4dp"
                    android:layout_marginEnd="4dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_play"
                    android:contentDescription="@string/pause"
                    android:src="@drawable/ic_pause" />

                <ImageButton
                    android:id="@+id/nextButton"
                    style="@style/PlayerIcon"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="@drawable/bg_skip"
                    android:contentDescription="@string/next"
                    android:src="@drawable/ic_next" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/modes"
                android:layout_width="0dp"
                android:layout_height="47dp"
                android:layout_marginStart="18dp"
                android:layout_marginTop="16dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_segments"
                android:clipToOutline="true"
                android:orientation="horizontal"
                android:padding="4dp"
                app:layout_constraintStart_toStartOf="@id/cover"
                app:layout_constraintEnd_toEndOf="@id/cover"
                app:layout_constraintWidth_max="240dp"
                app:layout_constraintTop_toBottomOf="@id/transport">

                <ImageButton
                    android:id="@+id/shuffleButton"
                    style="@style/PlayerIcon"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="@drawable/bg_segment"
                    android:contentDescription="@string/shuffle"
                    android:src="@drawable/ic_shuffle" />

                <ImageButton
                    android:id="@+id/repeatButton"
                    style="@style/PlayerIcon"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_marginStart="4dp"
                    android:layout_marginEnd="4dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_segment"
                    android:contentDescription="@string/repeat"
                    android:src="@drawable/ic_repeat" />

                <ImageButton
                    android:id="@+id/favoriteButton"
                    style="@style/PlayerIcon"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="@drawable/bg_segment"
                    android:contentDescription="@string/favorite"
                    android:src="@drawable/ic_heart" />
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

`app/src/main/res/layout/dialog_queue.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.recyclerview.widget.RecyclerView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="216dp"
    android:clipToPadding="false"
    android:paddingTop="4dp"
    android:paddingBottom="4dp"
    tools:itemCount="4"
    tools:listitem="@layout/item_track" />
```

`app/src/main/res/layout/item_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:minHeight="56dp"
    android:background="@drawable/bg_segment"
    android:clickable="true"
    android:focusable="true"
    android:paddingStart="16dp"
    android:paddingEnd="16dp"
    android:paddingTop="8dp"
    android:paddingBottom="8dp">

    <TextView
        android:id="@+id/trackTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginEnd="10dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:textColor="@color/ink"
        android:textSize="15sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toStartOf="@id/trackDuration"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toTopOf="@id/trackArtist"
        app:layout_constraintVertical_chainStyle="packed"
        tools:text="Husn" />

    <TextView
        android:id="@+id/trackArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/ink_secondary"
        android:textSize="13sp"
        app:layout_constraintStart_toStartOf="@id/trackTitle"
        app:layout_constraintEnd_toEndOf="@id/trackTitle"
        app:layout_constraintTop_toBottomOf="@id/trackTitle"
        app:layout_constraintBottom_toBottomOf="parent"
        tools:text="Anuv Jain" />

    <TextView
        android:id="@+id/trackDuration"
        style="@style/PlayerTime"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        tools:text="03:37" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

**页面逻辑**

`app/src/main/java/com/example/husnplayer/MainActivity.kt`
```kotlin
package com.example.husnplayer

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.husnplayer.databinding.ActivityMainBinding
import com.example.husnplayer.databinding.DialogQueueBinding
import com.example.husnplayer.databinding.ItemTrackBinding
import java.util.Locale

private data class Track(val title: String, val artist: String, val duration: Int)

private fun timestamp(seconds: Int): String =
    String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val tracks = listOf(
        Track("Husn", "Anuv Jain", 217),
        Track("Alag Aasmaan", "Anuv Jain", 212),
        Track("Baarishein", "Anuv Jain", 207),
        Track("Gul", "Anuv Jain", 217)
    )
    private val favorites = mutableSetOf<Int>()
    private val handler = Handler(Looper.getMainLooper())
    private var current = 0
    private var positionMs = 4_000L
    private var playing = true
    private var shuffle = false
    private var repeat = false
    private var scrubbing = false
    private var output = 0
    private var anchorMs = 0L
    private val track get() = tracks[current]

    private val ticker = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtime()
            val delta = now - anchorMs
            anchorMs = now
            if (playing && !scrubbing) {
                positionMs += delta
                if (positionMs >= track.duration * 1_000L) {
                    if (repeat) {
                        positionMs %= track.duration * 1_000L
                    } else {
                        current = nextIndex(1)
                        positionMs = 0L
                        renderTrack()
                    }
                }
                renderPosition()
            }
            handler.postDelayed(this, 200L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        savedInstanceState?.let { state ->
            current = state.getInt("current", 0).coerceIn(tracks.indices)
            positionMs = state.getLong("positionMs", 4_000L)
                .coerceIn(0L, track.duration * 1_000L)
            playing = state.getBoolean("playing", true)
            shuffle = state.getBoolean("shuffle", false)
            repeat = state.getBoolean("repeat", false)
            output = state.getInt("output", 0).coerceIn(0, 1)
            state.getIntArray("favorites")?.filter { it in tracks.indices }?.let(favorites::addAll)
        }

        wireControls()
        renderTrack()
        renderPlaying()
    }

    override fun onStart() {
        super.onStart()
        resetAnchor()
        handler.postDelayed(ticker, 200L)
    }

    override fun onStop() {
        handler.removeCallbacks(ticker)
        scrubbing = false
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("current", current)
        outState.putLong("positionMs", positionMs)
        outState.putBoolean("playing", playing)
        outState.putBoolean("shuffle", shuffle)
        outState.putBoolean("repeat", repeat)
        outState.putInt("output", output)
        outState.putIntArray("favorites", favorites.toIntArray())
        super.onSaveInstanceState(outState)
    }

    private fun wireControls() = with(binding) {
        closeButton.setOnClickListener { finish() }
        outputButton.setOnClickListener { showOutputs() }
        queueButton.setOnClickListener { showQueue() }
        infoButton.setOnClickListener { showTrackInfo() }
        moreButton.setOnClickListener { showOptions() }

        previousButton.setOnClickListener { selectTrack(nextIndex(-1), playing) }
        nextButton.setOnClickListener { selectTrack(nextIndex(1), playing) }
        playButton.setOnClickListener {
            playing = !playing
            resetAnchor()
            renderPlaying()
        }

        shuffleButton.setOnClickListener {
            shuffle = !shuffle
            renderModes()
        }
        repeatButton.setOnClickListener {
            repeat = !repeat
            renderModes()
        }
        favoriteButton.setOnClickListener {
            if (!favorites.add(current)) favorites.remove(current)
            renderModes()
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(bar: SeekBar) {
                scrubbing = true
            }

            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    positionMs = progress * 1_000L
                    resetAnchor()
                    elapsed.text = timestamp(progress)
                }
            }

            override fun onStopTrackingTouch(bar: SeekBar) {
                scrubbing = false
                resetAnchor()
            }
        })
    }

    private fun nextIndex(direction: Int): Int =
        if (shuffle && tracks.size > 1) tracks.indices.filter { it != current }.random()
        else (current + direction + tracks.size) % tracks.size

    private fun resetAnchor() {
        anchorMs = SystemClock.elapsedRealtime()
    }

    private fun selectTrack(index: Int, startPlaying: Boolean) {
        current = index
        positionMs = 0L
        playing = startPlaying
        resetAnchor()
        renderTrack()
        renderPlaying()
    }

    private fun renderTrack() = with(binding) {
        songTitle.text = track.title
        songArtist.text = track.artist
        duration.text = timestamp(track.duration)
        seekBar.max = track.duration
        renderPosition()
        renderModes()
    }

    private fun renderPosition() {
        val seconds = (positionMs / 1_000L).toInt().coerceIn(0, track.duration)
        binding.seekBar.progress = seconds
        binding.elapsed.text = timestamp(seconds)
    }

    private fun renderPlaying() = with(binding.playButton) {
        setImageResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play)
        contentDescription = getString(if (playing) R.string.pause else R.string.play)
    }

    private fun renderModes() = with(binding) {
        shuffleButton.isSelected = shuffle
        repeatButton.isSelected = repeat
        val liked = current in favorites
        favoriteButton.isSelected = liked
        favoriteButton.setImageResource(
            if (liked) R.drawable.ic_heart_filled else R.drawable.ic_heart
        )
    }

    private fun showQueue() {
        val queue = DialogQueueBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.queue)
            .setView(queue.root)
            .setNegativeButton(R.string.close, null)
            .create()

        queue.root.layoutManager = LinearLayoutManager(this)
        queue.root.adapter = QueueAdapter(tracks, current) { index ->
            selectTrack(index, startPlaying = true)
            dialog.dismiss()
        }
        queue.root.scrollToPosition(current)
        dialog.show()
    }

    private fun showOutputs() {
        val choices = arrayOf(getString(R.string.output_phone), getString(R.string.output_headphones))
        AlertDialog.Builder(this)
            .setTitle(R.string.audio_output)
            .setSingleChoiceItems(choices, output) { dialog, index ->
                output = index
                dialog.dismiss()
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun showTrackInfo() {
        AlertDialog.Builder(this)
            .setTitle(R.string.track_info)
            .setMessage(getString(R.string.track_details, track.title, track.artist, timestamp(track.duration)))
            .setPositiveButton(R.string.close, null)
            .show()
    }

    private fun showOptions() {
        PopupMenu(this, binding.moreButton).apply {
            menu.add(R.string.restart).setOnMenuItemClickListener {
                selectTrack(current, playing)
                true
            }
            menu.add(R.string.track_info).setOnMenuItemClickListener {
                showTrackInfo()
                true
            }
            show()
        }
    }
}

private class QueueAdapter(
    private val tracks: List<Track>,
    private val active: Int,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<QueueAdapter.Holder>() {
    class Holder(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = tracks.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = tracks[position]
        with(holder.binding) {
            trackTitle.text = item.title
            trackArtist.text = item.artist
            trackDuration.text = timestamp(item.duration)
            root.isSelected = position == active
            root.setOnClickListener {
                val index = holder.bindingAdapterPosition
                if (index != RecyclerView.NO_POSITION) onClick(index)
            }
        }
    }
}
```

构建环境为 JDK 17、Gradle 8.9 和 Android SDK 35。布局已配置 `tools:` 预览数据；当前未运行 Gradle 构建、模拟器或截图像素对比，因此没有把估算尺寸和颜色标为已验证的精确值。