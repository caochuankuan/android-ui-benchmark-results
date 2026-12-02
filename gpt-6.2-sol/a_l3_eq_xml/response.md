以截图中手机边框内约 **334 px** 的内容区为基准，按 **334 dp** 还原。黑色外框属于截图中的设备边框，不绘制到页面里。下方色值是根据聊天中的位图估算的近似值；原始设计文件未提供，因此不能把 dp、字体和色值标为设计稿原值。截图中的卡片没有明显阴影或渐变，代码保留平涂效果。

页面默认显示 `POP`，支持切换预设、横滑两组频段、拖动增益、调节效果旋钮和开关，以及纵向滚动。交互全部使用 Mock 状态，不接入系统音频处理。以下是独立 Android 工程的文本文件，使用 JDK 17、Gradle 8.9 和 Android SDK 35。当前无法运行 Android 构建或模拟器做截图比对。

**`settings.gradle.kts`**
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

**`gradle.properties`**
```properties
android.useAndroidX=true
```

**`app/build.gradle.kts`**
```kotlin
plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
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
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
}
```

**`app/src/main/AndroidManifest.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:label="@string/app_name"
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

**`app/src/main/res/values/colors.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="eq_background">#FCF8FC</color>
    <color name="eq_toolbar">#EDE4EE</color>
    <color name="eq_surface">#F4EEF6</color>
    <color name="eq_button">#FFFDFF</color>
    <color name="eq_toolbar_button">#FAF4FA</color>
    <color name="eq_accent">#75447F</color>
    <color name="eq_badge">#E9D9ED</color>
    <color name="eq_gain_badge">#F6D6F8</color>
    <color name="eq_track">#E6DCE5</color>
    <color name="eq_text">#211923</color>
    <color name="eq_secondary">#463F48</color>
    <color name="eq_outline">#817582</color>
    <color name="eq_white">#FFFFFF</color>
</resources>
```

**`app/src/main/res/values/strings.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Equalizer</string>
    <string name="eq_back">Back</string>
    <string name="eq_reset">Reset gain for selected preset</string>
    <string name="eq_power_on">Turn equalizer off</string>
    <string name="eq_power_off">Turn equalizer on</string>
    <string name="eq_first_bank">Frequency bands 1 through 5</string>
    <string name="eq_second_bank">Frequency bands 6 through 10</string>
    <string name="eq_band_description">%1$s, %2$s dB</string>
    <string name="eq_effect_description">%1$s, %2$s</string>
    <string name="eq_toggle_effect">Toggle %1$s</string>
</resources>
```

**`app/src/main/res/values/themes.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Equalizer" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="android:fontFamily">sans-serif</item>
        <item name="android:windowBackground">@color/eq_background</item>
        <item name="android:statusBarColor">@color/eq_toolbar</item>
        <item name="android:navigationBarColor">@color/eq_background</item>
        <item name="colorAccent">@color/eq_accent</item>
    </style>
</resources>
```

**`app/src/main/res/drawable/bg_eq_surface.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/eq_surface" />
    <corners android:radius="20dp" />
</shape>
```

**`app/src/main/res/drawable/bg_eq_chip.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape>
            <solid android:color="@color/eq_accent" />
            <corners android:radius="24dp" />
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="@color/eq_button" />
            <corners android:radius="24dp" />
        </shape>
    </item>
</selector>
```

**`app/src/main/res/drawable/bg_eq_icon.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="oval">
            <solid android:color="@color/eq_accent" />
        </shape>
    </item>
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/eq_toolbar_button" />
        </shape>
    </item>
</selector>
```

**`app/src/main/res/drawable/bg_eq_badge.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/eq_badge" />
    <corners android:radius="18dp" />
</shape>
```

**`app/src/main/res/drawable/bg_eq_gain.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/eq_gain_badge" />
</shape>
```

**`app/src/main/res/drawable/bg_eq_dot.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="oval">
            <solid android:color="@color/eq_accent" />
        </shape>
    </item>
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/eq_track" />
        </shape>
    </item>
</selector>
```

**`app/src/main/res/drawable/bg_eq_slider_track.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/eq_track" />
    <corners android:radius="16dp" />
</shape>
```

**`app/src/main/res/drawable/bg_eq_slider_fill.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/eq_accent" />
    <corners android:radius="16dp" />
</shape>
```

**`app/src/main/res/drawable/ic_eq_thumb.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp"
    android:viewportWidth="16" android:viewportHeight="16">
    <path
        android:fillColor="@color/eq_white"
        android:pathData="M8,0.5 L10,2.1 L12.6,2.2 L13.2,4.7 L15.2,6.3 L14.5,8.7 L14.8,11.1 L12.4,12.2 L11.1,14.4 L8.6,14 L6.3,15 L4.6,13.2 L2,12.8 L1.8,10.3 L0.5,8.1 L1.9,6 L2.1,3.4 L4.7,3 L6.3,1 Z" />
</vector>
```

**`app/src/main/res/drawable/ic_eq_back.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp" android:height="18dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:pathData="M19,12 H5 M12,19 L5,12 L12,5"
        android:strokeColor="@color/eq_text"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

**`app/src/main/res/drawable/ic_eq_wave.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp" android:height="18dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:pathData="M3,11 V13 M7.5,7 V17 M12,3 V21 M16.5,7 V17 M21,11 V13"
        android:strokeColor="@color/eq_text"
        android:strokeWidth="2"
        android:strokeLineCap="round" />
</vector>
```

**`app/src/main/res/drawable/ic_eq_power.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp" android:height="18dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:pathData="M12,3 V11 M6.3,6.4 A8,8 0,1 0,17.7 6.4"
        android:strokeColor="@color/eq_white"
        android:strokeWidth="2"
        android:strokeLineCap="round" />
</vector>
```

**`app/src/main/res/drawable/ic_eq_switch.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true" android:drawable="@drawable/ic_eq_switch_on" />
    <item android:drawable="@drawable/ic_eq_switch_off" />
</selector>
```

**`app/src/main/res/drawable/ic_eq_switch_on.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp" android:height="20dp"
    android:viewportWidth="32" android:viewportHeight="20">
    <path android:fillColor="@color/eq_accent"
        android:pathData="M10,0 H22 A10,10 0,0 1,22 20 H10 A10,10 0,0 1,10 0 Z" />
    <path android:fillColor="@color/eq_white"
        android:pathData="M22,3 A7,7 0,1 1,22 17 A7,7 0,1 1,22 3 Z" />
</vector>
```

**`app/src/main/res/drawable/ic_eq_switch_off.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp" android:height="20dp"
    android:viewportWidth="32" android:viewportHeight="20">
    <path android:fillColor="@color/eq_track"
        android:strokeColor="@color/eq_outline" android:strokeWidth="1.2"
        android:pathData="M10,0.8 H22 A9.2,9.2 0,0 1,22 19.2 H10 A9.2,9.2 0,0 1,10 0.8 Z" />
    <path android:fillColor="@color/eq_outline"
        android:pathData="M10,5 A5,5 0,1 1,10 15 A5,5 0,1 1,10 5 Z" />
</vector>
```

**`app/src/main/res/layout/activity_main.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/eq_background"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/toolbar"
        android:layout_width="0dp"
        android:layout_height="46dp"
        android:background="@color/eq_toolbar"
        android:paddingStart="4dp"
        android:paddingEnd="4dp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageButton
            android:id="@+id/back"
            android:layout_width="46dp"
            android:layout_height="0dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/eq_back"
            android:scaleType="center"
            android:src="@drawable/ic_eq_back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

        <View
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_eq_icon"
            android:elevation="0dp"
            android:importantForAccessibility="no"
            app:layout_constraintStart_toStartOf="@id/back"
            app:layout_constraintEnd_toEndOf="@id/back"
            app:layout_constraintTop_toTopOf="@id/back"
            app:layout_constraintBottom_toBottomOf="@id/back" />

        <TextView
            android:id="@+id/title"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="5dp"
            android:layout_marginEnd="4dp"
            android:ellipsize="end"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:maxLines="1"
            android:text="@string/app_name"
            android:textColor="@color/eq_text"
            android:textSize="19sp"
            android:textStyle="bold"
            app:layout_constraintStart_toEndOf="@id/back"
            app:layout_constraintEnd_toStartOf="@id/reset"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

        <ImageButton
            android:id="@+id/reset"
            android:layout_width="46dp"
            android:layout_height="46dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/eq_reset"
            android:scaleType="center"
            android:src="@drawable/ic_eq_wave"
            app:layout_constraintEnd_toStartOf="@id/power"
            app:layout_constraintTop_toTopOf="parent" />

        <View
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_eq_icon"
            android:importantForAccessibility="no"
            app:layout_constraintStart_toStartOf="@id/reset"
            app:layout_constraintEnd_toEndOf="@id/reset"
            app:layout_constraintTop_toTopOf="@id/reset"
            app:layout_constraintBottom_toBottomOf="@id/reset" />

        <ImageButton
            android:id="@+id/power"
            android:layout_width="46dp"
            android:layout_height="46dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/eq_power_on"
            android:scaleType="center"
            android:src="@drawable/ic_eq_power"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <View
            android:id="@+id/powerDisc"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_eq_icon"
            android:importantForAccessibility="no"
            app:layout_constraintStart_toStartOf="@id/power"
            app:layout_constraintEnd_toEndOf="@id/power"
            app:layout_constraintTop_toTopOf="@id/power"
            app:layout_constraintBottom_toBottomOf="@id/power"
            tools:backgroundTint="@color/eq_accent" />

    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView
        android:id="@+id/contentScroll"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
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
                android:id="@+id/presets"
                android:layout_width="0dp"
                android:layout_height="38dp"
                android:layout_marginTop="8dp"
                android:clipToPadding="false"
                android:orientation="horizontal"
                android:paddingEnd="8dp"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                tools:itemCount="5"
                tools:listitem="@layout/item_preset" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/bandPanel"
                android:layout_width="0dp"
                android:layout_height="304dp"
                android:layout_marginHorizontal="12dp"
                android:layout_marginTop="8dp"
                android:background="@drawable/bg_eq_surface"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/presets">

                <TextView
                    android:id="@+id/presetName"
                    android:layout_width="wrap_content"
                    android:layout_height="30dp"
                    android:layout_marginTop="16dp"
                    android:background="@drawable/bg_eq_badge"
                    android:gravity="center"
                    android:includeFontPadding="false"
                    android:paddingHorizontal="13dp"
                    android:textColor="@color/eq_text"
                    android:textSize="14sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    tools:text="POP" />

                <androidx.viewpager2.widget.ViewPager2
                    android:id="@+id/bandPager"
                    android:layout_width="0dp"
                    android:layout_height="210dp"
                    android:layout_marginTop="11dp"
                    android:saveEnabled="false"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/presetName"
                    tools:visibility="gone" />

                <include
                    layout="@layout/item_band_page"
                    android:layout_width="0dp"
                    android:layout_height="210dp"
                    android:layout_marginTop="11dp"
                    android:visibility="gone"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/presetName"
                    tools:visibility="visible" />

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="24dp"
                    android:layout_marginBottom="7dp"
                    android:gravity="center"
                    android:orientation="horizontal"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintBottom_toBottomOf="parent">

                    <FrameLayout
                        android:id="@+id/firstBank"
                        android:layout_width="13dp"
                        android:layout_height="match_parent"
                        android:background="?attr/selectableItemBackgroundBorderless"
                        android:contentDescription="@string/eq_first_bank"
                        android:focusable="true">

                        <View
                            android:id="@+id/firstDot"
                            android:layout_width="7dp"
                            android:layout_height="7dp"
                            android:layout_gravity="center"
                            android:background="@drawable/bg_eq_dot"
                            android:importantForAccessibility="no"
                            tools:backgroundTint="@color/eq_accent" />
                    </FrameLayout>

                    <FrameLayout
                        android:id="@+id/secondBank"
                        android:layout_width="13dp"
                        android:layout_height="match_parent"
                        android:background="?attr/selectableItemBackgroundBorderless"
                        android:contentDescription="@string/eq_second_bank"
                        android:focusable="true">

                        <View
                            android:id="@+id/secondDot"
                            android:layout_width="7dp"
                            android:layout_height="7dp"
                            android:layout_gravity="center"
                            android:background="@drawable/bg_eq_dot"
                            android:importantForAccessibility="no" />
                    </FrameLayout>

                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/effects"
                android:layout_width="0dp"
                android:layout_height="164dp"
                android:layout_marginTop="11dp"
                android:clipToPadding="false"
                android:orientation="horizontal"
                android:paddingStart="10dp"
                android:paddingEnd="10dp"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/bandPanel"
                tools:itemCount="3"
                tools:listitem="@layout/item_effect" />

        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/res/layout/item_preset.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="wrap_content"
    android:layout_height="match_parent"
    android:paddingEnd="8dp">

    <TextView
        android:id="@+id/chip"
        android:layout_width="wrap_content"
        android:layout_height="match_parent"
        android:background="@drawable/bg_eq_chip"
        android:focusable="true"
        android:foreground="?attr/selectableItemBackground"
        android:gravity="center"
        android:includeFontPadding="false"
        android:paddingHorizontal="12dp"
        android:singleLine="true"
        android:textColor="@color/eq_text"
        android:textSize="14sp"
        tools:text="POP" />
</FrameLayout>
```

**`app/src/main/res/layout/item_band_page.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="horizontal"
    android:paddingHorizontal="8dp">

    <include android:id="@+id/band0" layout="@layout/item_band"
        android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />
    <include android:id="@+id/band1" layout="@layout/item_band"
        android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />
    <include android:id="@+id/band2" layout="@layout/item_band"
        android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />
    <include android:id="@+id/band3" layout="@layout/item_band"
        android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />
    <include android:id="@+id/band4" layout="@layout/item_band"
        android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />
</LinearLayout>
```

**`app/src/main/res/layout/item_band.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:gravity="center_horizontal"
    android:orientation="vertical">

    <TextView
        android:id="@+id/gain"
        android:layout_width="30dp"
        android:layout_height="30dp"
        android:background="@drawable/bg_eq_gain"
        android:gravity="center"
        android:importantForAccessibility="no"
        android:includeFontPadding="false"
        android:textColor="@color/eq_text"
        android:textSize="10sp"
        tools:text="+4" />

    <com.example.equalizer.BandSlider
        android:id="@+id/slider"
        android:layout_width="46dp"
        android:layout_height="155dp"
        android:layout_marginTop="5dp" />

    <TextView
        android:id="@+id/frequency"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:ellipsize="end"
        android:gravity="center"
        android:importantForAccessibility="no"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/eq_secondary"
        android:textSize="10sp"
        tools:text="125Hz" />
</LinearLayout>
```

**`app/src/main/res/layout/item_effect.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="125dp"
    android:layout_height="match_parent"
    android:paddingEnd="10dp">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@drawable/bg_eq_surface">

        <com.example.equalizer.EffectDial
            android:id="@+id/dial"
            android:layout_width="96dp"
            android:layout_height="96dp"
            android:layout_marginTop="7dp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/percent"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:importantForAccessibility="no"
            android:includeFontPadding="false"
            android:textColor="@color/eq_text"
            android:textSize="16sp"
            app:layout_constraintStart_toStartOf="@id/dial"
            app:layout_constraintEnd_toEndOf="@id/dial"
            app:layout_constraintTop_toTopOf="@id/dial"
            app:layout_constraintBottom_toBottomOf="@id/dial"
            tools:text="29%" />

        <androidx.appcompat.widget.AppCompatCheckBox
            android:id="@+id/toggle"
            android:layout_width="48dp"
            android:layout_height="36dp"
            android:layout_marginTop="97dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:button="@null"
            android:gravity="center"
            android:minWidth="0dp"
            android:minHeight="0dp"
            android:padding="0dp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            tools:checked="true">

        </androidx.appcompat.widget.AppCompatCheckBox>

        <ImageView
            android:id="@+id/switchIcon"
            android:layout_width="32dp"
            android:layout_height="20dp"
            android:importantForAccessibility="no"
            android:src="@drawable/ic_eq_switch"
            app:layout_constraintStart_toStartOf="@id/toggle"
            app:layout_constraintEnd_toEndOf="@id/toggle"
            app:layout_constraintTop_toTopOf="@id/toggle"
            app:layout_constraintBottom_toBottomOf="@id/toggle"
            tools:src="@drawable/ic_eq_switch_on" />

        <TextView
            android:id="@+id/name"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="4dp"
            android:layout_marginTop="5dp"
            android:ellipsize="end"
            android:gravity="center"
            android:includeFontPadding="false"
            android:maxLines="1"
            android:textColor="@color/eq_text"
            android:textSize="14sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/toggle"
            tools:text="Bass Boost" />

    </androidx.constraintlayout.widget.ConstraintLayout>
</FrameLayout>
```

**`app/src/main/java/com/example/equalizer/MainActivity.kt`**
```kotlin
package com.example.equalizer

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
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
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemBandPageBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import java.text.NumberFormat
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private data class Preset(val name: String, val values: IntArray)
private data class Effect(val name: String, var level: Int, var active: Boolean)

private val presets = listOf(
    Preset("FLAT", intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
    Preset("ROCK", intArrayOf(5, 4, 2, -2, -3, 0, 2, 4, 5, 5)),
    Preset("POP", intArrayOf(-1, 2, 4, 5, 5, 3, 0, -1, -2, -2)),
    Preset("HIP HOP", intArrayOf(6, 5, 3, 0, -2, -1, 1, 3, 4, 4)),
    Preset("JAZZ", intArrayOf(3, 2, 1, 2, -1, -1, 0, 2, 3, 4)),
    Preset("CLASSICAL", intArrayOf(4, 3, 2, 1, -1, -1, 0, 2, 3, 4)),
    Preset("CUSTOM", IntArray(10))
)

private val frequencies = listOf(
    "31Hz", "62Hz", "125Hz", "250Hz", "500Hz",
    "1kHz", "2kHz", "4kHz", "8kHz", "16kHz"
)

private const val POP_INDEX = 2
private val customIndex = presets.lastIndex

private fun signed(value: Int): String = if (value > 0) "+$value" else value.toString()
private fun View.color(id: Int): Int = ContextCompat.getColor(context, id)
private fun View.dp(value: Float): Float = value * resources.displayMetrics.density

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var presetAdapter: PresetAdapter
    private lateinit var bandAdapter: BandAdapter
    private lateinit var effectAdapter: EffectAdapter

    private var selectedPreset = POP_INDEX
    private var powerOn = true
    private var gains = presets[POP_INDEX].values.copyOf()
    private var customGains = IntArray(frequencies.size)
    private val effects = listOf(
        Effect("Bass Boost", 29, true),
        Effect("Virtualizer", 0, false),
        Effect("Loudness", 0, false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoreMockState(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowCompat.getInsetsController(window, binding.root).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        // The circular backgrounds are 32dp; the clickable icon views are 46dp.
        binding.back.bringToFront()
        binding.reset.bringToFront()
        binding.power.bringToFront()

        presetAdapter = PresetAdapter { index ->
            selectPreset(index)
        }
        bandAdapter = BandAdapter()
        effectAdapter = EffectAdapter()
        binding.presets.adapter = presetAdapter
        binding.effects.adapter = effectAdapter
        binding.bandPager.adapter = bandAdapter
        binding.bandPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = renderBank(position)
        })

        val bank = savedInstanceState?.getInt("bank", 0)?.coerceIn(0, 1) ?: 0
        binding.bandPager.setCurrentItem(bank, false)
        renderBank(bank)
        renderPreset()
        renderPower()

        binding.back.setOnClickListener { finish() }
        binding.firstBank.setOnClickListener { binding.bandPager.setCurrentItem(0, true) }
        binding.secondBank.setOnClickListener { binding.bandPager.setCurrentItem(1, true) }
        binding.power.setOnClickListener {
            powerOn = !powerOn
            renderPower()
            bandAdapter.notifyItemRangeChanged(0, bandAdapter.itemCount)
            effectAdapter.notifyItemRangeChanged(0, effectAdapter.itemCount)
        }
        binding.reset.setOnClickListener {
            if (selectedPreset == customIndex) {
                customGains.fill(0)
            }
            selectPreset(selectedPreset)
        }
    }

    private fun selectPreset(index: Int) {
        val previous = selectedPreset
        selectedPreset = index
        gains = if (index == customIndex) customGains.copyOf() else presets[index].values.copyOf()
        renderPreset(previous)
        bandAdapter.notifyItemRangeChanged(0, bandAdapter.itemCount)
    }

    private fun changeBand(index: Int, value: Int) {
        gains[index] = value
        customGains = gains.copyOf()
        if (selectedPreset != customIndex) {
            val previous = selectedPreset
            selectedPreset = customIndex
            renderPreset(previous)
        }
    }

    private fun renderPreset(previous: Int? = null) {
        binding.presetName.text = presets[selectedPreset].name
        if (previous != null) {
            presetAdapter.notifyItemChanged(previous)
            if (previous != selectedPreset) presetAdapter.notifyItemChanged(selectedPreset)
        }
    }

    private fun renderBank(index: Int) {
        binding.firstBank.isSelected = index == 0
        binding.firstDot.isSelected = index == 0
        binding.secondBank.isSelected = index == 1
        binding.secondDot.isSelected = index == 1
    }

    private fun renderPower() {
        binding.power.isSelected = powerOn
        binding.powerDisc.isSelected = powerOn
        binding.power.imageTintList = ColorStateList.valueOf(
            binding.power.color(if (powerOn) R.color.eq_white else R.color.eq_text)
        )
        binding.power.contentDescription = getString(
            if (powerOn) R.string.eq_power_on else R.string.eq_power_off
        )
        binding.reset.isEnabled = powerOn
        binding.reset.alpha = if (powerOn) 1f else 0.45f
        binding.bandPanel.alpha = if (powerOn) 1f else 0.55f
        binding.effects.alpha = if (powerOn) 1f else 0.55f
    }

    private fun restoreMockState(state: Bundle?) {
        if (state == null) return
        selectedPreset = state.getInt("preset", POP_INDEX).coerceIn(presets.indices)
        powerOn = state.getBoolean("power", true)
        state.getIntArray("gains")?.takeIf { it.size == gains.size }?.let { gains = it }
        state.getIntArray("custom")?.takeIf { it.size == gains.size }?.let { customGains = it }
        val levels = state.getIntArray("effectLevels")
        val enabled = state.getBooleanArray("effectStates")
        effects.forEachIndexed { index, effect ->
            levels?.getOrNull(index)?.let { effect.level = it }
            enabled?.getOrNull(index)?.let { effect.active = it }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("preset", selectedPreset)
        outState.putBoolean("power", powerOn)
        outState.putIntArray("gains", gains.copyOf())
        outState.putIntArray("custom", customGains.copyOf())
        outState.putInt("bank", binding.bandPager.currentItem)
        outState.putIntArray("effectLevels", effects.map { it.level }.toIntArray())
        outState.putBooleanArray("effectStates", effects.map { it.active }.toBooleanArray())
    }

    private class PresetHolder(val ui: ItemPresetBinding) : RecyclerView.ViewHolder(ui.root)

    private inner class PresetAdapter(private val onClick: (Int) -> Unit) :
        RecyclerView.Adapter<PresetHolder>() {

        override fun getItemCount() = presets.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            PresetHolder(ItemPresetBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: PresetHolder, position: Int) {
            holder.ui.chip.apply {
                val picked = position == selectedPreset
                text = presets[position].name
                isSelected = picked
                typeface = Typeface.create("sans-serif", if (picked) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(color(if (picked) R.color.eq_white else R.color.eq_text))
                setOnClickListener {
                    val current = holder.bindingAdapterPosition
                    if (current != RecyclerView.NO_POSITION) onClick(current)
                }
            }
        }
    }

    private class BandHolder(ui: ItemBandPageBinding) : RecyclerView.ViewHolder(ui.root) {
        val bands = listOf(ui.band0, ui.band1, ui.band2, ui.band3, ui.band4)
    }

    private inner class BandAdapter : RecyclerView.Adapter<BandHolder>() {
        override fun getItemCount() = 2

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            BandHolder(ItemBandPageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: BandHolder, position: Int) {
            holder.bands.forEachIndexed { column, cell ->
                val index = position * holder.bands.size + column
                val frequency = frequencies[index]
                cell.frequency.text = frequency
                cell.slider.isEnabled = powerOn
                cell.slider.setProgress(gains[index])
                renderGain(cell, frequency, gains[index])
                cell.slider.onUserChange = { value ->
                    changeBand(index, value)
                    renderGain(cell, frequency, value)
                }
            }
        }

        private fun renderGain(cell: ItemBandBinding, frequency: String, gain: Int) {
            val value = signed(gain)
            cell.gain.text = value
            cell.slider.contentDescription = getString(R.string.eq_band_description, frequency, value)
        }
    }

    private class EffectHolder(val ui: ItemEffectBinding) : RecyclerView.ViewHolder(ui.root)

    private inner class EffectAdapter : RecyclerView.Adapter<EffectHolder>() {
        override fun getItemCount() = effects.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            EffectHolder(ItemEffectBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: EffectHolder, position: Int) {
            val ui = holder.ui
            val effect = effects[position]
            ui.name.text = effect.name
            ui.toggle.setOnCheckedChangeListener(null)
            ui.toggle.isChecked = effect.active
            ui.toggle.isEnabled = powerOn
            ui.toggle.contentDescription = getString(R.string.eq_toggle_effect, effect.name)
            ui.dial.isEnabled = powerOn
            renderEffect(ui, effect)

            ui.toggle.setOnCheckedChangeListener { _, checked ->
                effect.active = checked
                renderEffect(ui, effect)
            }
            ui.dial.onUserChange = { level ->
                effect.level = level
                if (!effect.active) ui.toggle.isChecked = true
                renderEffect(ui, effect)
            }
        }

        private fun renderEffect(ui: ItemEffectBinding, effect: Effect) {
            val displayLevel = if (effect.active) effect.level else 0
            val percent = NumberFormat.getPercentInstance().format(displayLevel / 100.0)
            ui.percent.text = percent
            ui.dial.active = effect.active
            ui.dial.setProgress(displayLevel)
            ui.dial.contentDescription = getString(R.string.eq_effect_description, effect.name, percent)
            ui.switchIcon.setImageState(
                if (effect.active) intArrayOf(android.R.attr.state_checked) else intArrayOf(),
                false
            )
        }
    }
}

abstract class LevelControl(
    context: Context,
    attrs: AttributeSet?,
    private val minimum: Int,
    private val maximum: Int,
    initial: Int,
    private val vertical: Boolean
) : View(context, attrs) {

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var startX = 0f
    private var startY = 0f
    private var tracking = false
    private var dragging = false

    protected var progress = initial
        private set

    var onUserChange: ((Int) -> Unit)? = null

    init {
        isFocusable = true
        isClickable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    fun setProgress(value: Int) {
        val clamped = value.coerceIn(minimum, maximum)
        if (clamped == progress) return
        progress = clamped
        invalidate()
    }

    protected abstract fun valueAt(x: Float, y: Float): Int

    private fun changeFromUser(value: Int): Boolean {
        val next = value.coerceIn(minimum, maximum)
        if (next == progress) return false
        setProgress(next)
        onUserChange?.invoke(next)
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.x
                startY = event.y
                tracking = true
                dragging = false
                if (vertical) parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!tracking) return false
                val dx = event.x - startX
                val dy = event.y - startY
                if (!dragging && hypot(dx, dy) > touchSlop) {
                    if (vertical && kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                        tracking = false
                        parent?.requestDisallowInterceptTouchEvent(false)
                        return true
                    }
                    dragging = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                }
                if (dragging) changeFromUser(valueAt(event.x, event.y))
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (tracking) {
                    val changed = changeFromUser(valueAt(event.x, event.y))
                    if (!dragging) performClick()
                    if (changed || dragging) sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED)
                }
                endGesture()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                endGesture()
                return true
            }
            else -> return super.onTouchEvent(event)
        }
    }

    private fun endGesture() {
        tracking = false
        dragging = false
        parent?.requestDisallowInterceptTouchEvent(false)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (isEnabled) {
            val step = when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_PLUS -> 1
                KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_MINUS -> -1
                else -> 0
            }
            if (step != 0 && changeFromUser(progress + step)) {
                sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun getAccessibilityClassName(): CharSequence = SeekBar::class.java.name

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(
            AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,
            minimum.toFloat(),
            maximum.toFloat(),
            progress.toFloat()
        )
        if (isEnabled) {
            if (progress < maximum) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
            if (progress > minimum) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
            if (android.os.Build.VERSION.SDK_INT >= 24) {
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS)
            }
        }
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean {
        if (isEnabled) {
            val step = if (vertical) 1 else 5
            val requested = when {
                action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> progress + step
                action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> progress - step
                android.os.Build.VERSION.SDK_INT >= 24 &&
                    action == AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id ->
                    arguments?.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)?.roundToInt()
                else -> null
            }
            if (requested != null && changeFromUser(requested)) {
                sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED)
                return true
            }
        }
        return super.performAccessibilityAction(action, arguments)
    }
}

class BandSlider @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LevelControl(context, attrs, -12, 12, 4, vertical = true) {

    private val track = requireNotNull(AppCompatResources.getDrawable(context, R.drawable.bg_eq_slider_track))
    private val fill = requireNotNull(AppCompatResources.getDrawable(context, R.drawable.bg_eq_slider_fill))
    private val thumb = requireNotNull(AppCompatResources.getDrawable(context, R.drawable.ic_eq_thumb))

    private fun neutralY() = height / 2f + dp(0.5f)
    private fun unitsToPixels() = dp(4.5f)

    override fun valueAt(x: Float, y: Float): Int =
        ((neutralY() - y) / unitsToPixels()).roundToInt()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val trackWidth = min(width, dp(31f).roundToInt())
        val left = (width - trackWidth) / 2
        val right = left + trackWidth
        val center = (left + right) / 2f
        val thumbY = neutralY() - progress * unitsToPixels()
        val radius = trackWidth / 2f
        track.setBounds(left, 0, right, height)
        track.draw(canvas)
        fill.setBounds(left, (thumbY - radius).roundToInt().coerceIn(0, height), right, height)
        fill.draw(canvas)

        val halfThumb = dp(8f)
        thumb.setBounds(
            (center - halfThumb).roundToInt(), (thumbY - halfThumb).roundToInt(),
            (center + halfThumb).roundToInt(), (thumbY + halfThumb).roundToInt()
        )
        thumb.draw(canvas)
    }
}

class EffectDial @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LevelControl(context, attrs, 0, 100, 29, vertical = false) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bounds = RectF()
    private val wave = Path()
    private val trackColor = color(R.color.eq_track)
    private val accentColor = color(R.color.eq_accent)
    private val idleColor = color(R.color.eq_secondary)

    var active = true
        set(value) {
            field = value
            invalidate()
        }

    override fun valueAt(x: Float, y: Float): Int {
        val dx = x - width / 2f
        val dy = y - height / 2f
        if (hypot(dx, dy) < dp(14f)) return progress
        val angle = Math.toDegrees(atan2(dy, dx).toDouble())
        val distance = (angle - 135.0 + 720.0) % 360.0
        return when {
            distance <= 270.0 -> (distance / 270.0 * 100.0).roundToInt()
            distance < 315.0 -> 100
            else -> 0
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = (min(cx, cy) - dp(5f)).coerceAtLeast(0f)
        if (radius == 0f) return

        bounds.set(cx - radius, cy - radius, cx + radius, cy + radius)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(3f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = trackColor
        canvas.drawArc(bounds, 135f, 270f, false, paint)

        val sweep = if (active) 270f * progress / 100f else 0f
        if (sweep > 0f) {
            // Taper the oscillation at both ends so the wave meets the thumb cleanly.
            wave.reset()
            val steps = (sweep * 1.5f).roundToInt().coerceAtLeast(2)
            for (step in 0..steps) {
                val fraction = step.toFloat() / steps
                val degrees = fraction * sweep
                val angle = Math.toRadians((135f + degrees).toDouble())
                val taper = min(1f, min(degrees, sweep - degrees) / 9f)
                val wiggle = sin(Math.toRadians(degrees.toDouble() * 18.0)).toFloat()
                val r = radius + dp(2.6f) * wiggle * taper
                val x = cx + cos(angle).toFloat() * r
                val y = cy + sin(angle).toFloat() * r
                if (step == 0) wave.moveTo(x, y) else wave.lineTo(x, y)
            }
            paint.color = accentColor
            canvas.drawPath(wave, paint)
        }

        val angle = Math.toRadians((135f + sweep).toDouble())
        paint.style = Paint.Style.FILL
        paint.color = if (active) accentColor else idleColor
        canvas.drawCircle(
            cx + cos(angle).toFloat() * radius,
            cy + sin(angle).toFloat() * radius,
            dp(6f),
            paint
        )
    }
}
```

在 Android Studio 中打开工程根目录，Gradle 同步后运行 `app`。要对比截图，使用 **334 dp 宽、字体缩放 1.0** 的模拟器；布局编辑器中的列表和频段使用占位预览，实际预设、数值和开关状态以运行结果为准。