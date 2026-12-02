设计采用“深色石墨 + 薄荷青”配色，以低饱和背景和高对比状态色营造安静的智能家居氛围。顶部环境卡片集中呈现温湿度、空气质量与在线设备，四个场景入口通过填充色、描边和图标色形成明确选中反馈。设备区采用等宽双列卡片，主灯、空调、窗帘和净化器分别使用暖黄、冰蓝、紫色与青绿色作为识别色。底部固定全屋总控栏，并通过 ViewBinding 统一管理场景预设、设备状态和全局联动。

示例包名使用 `com.example.smarthomeliving`；工程需启用 ViewBinding，并包含 `androidx.appcompat`、`androidx.constraintlayout` 与 `androidx.core`。场景栏为固定快捷入口，不使用列表，因此无需额外的 `item_xxx.xml`。

---

## `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.smarthomeliving"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.smarthomeliving"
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
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
}
```

---

## `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:label="智家客厅"
        android:supportsRtl="true"
        android:theme="@style/Theme.SmartLiving">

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

---

# `res/values`

## `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="background">#0B1118</color>
    <color name="surface">#161F29</color>
    <color name="surface_high">#202B36</color>
    <color name="surface_soft">#24313D</color>
    <color name="stroke">#2B3946</color>

    <color name="primary">#61D7C4</color>
    <color name="primary_dark">#102A27</color>
    <color name="primary_soft">#24413F</color>
    <color name="text_on_primary">#102521</color>

    <color name="accent_warm">#F4C66E</color>
    <color name="accent_blue">#86AAFF</color>
    <color name="accent_violet">#B99BFF</color>

    <color name="text_primary">#F4F7FA</color>
    <color name="text_secondary">#9BAAB9</color>
    <color name="text_tertiary">#68798A</color>

    <color name="switch_thumb_checked">#102521</color>
    <color name="switch_thumb_unchecked">#B5C0CC</color>
    <color name="switch_track_checked">#4BC8B6</color>
    <color name="switch_track_unchecked">#394754</color>
</resources>
```

## `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.SmartLiving" parent="Theme.AppCompat.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowBackground">@color/background</item>
        <item name="android:colorAccent">@color/primary</item>
        <item name="colorAccent">@color/primary</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
        <item name="android:windowLightStatusBar">false</item>
        <item name="android:windowLightNavigationBar">false</item>
        <item name="android:windowNoTitle">true</item>
    </style>
</resources>
```

---

# `res/color`

## `app/src/main/res/color/switch_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:color="@color/switch_thumb_checked"
        android:state_checked="true" />
    <item android:color="@color/switch_thumb_unchecked" />
</selector>
```

## `app/src/main/res/color/switch_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:color="@color/switch_track_checked"
        android:state_checked="true" />
    <item android:color="@color/switch_track_unchecked" />
</selector>
```

---

# `res/drawable`

## `app/src/main/res/drawable/bg_screen.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:centerColor="#111A24"
        android:endColor="#0C141C"
        android:startColor="#090F16" />
</shape>
```

## `app/src/main/res/drawable/bg_overview_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:endColor="#18232D"
        android:startColor="#20343A" />
    <corners android:radius="28dp" />
    <stroke
        android:width="1dp"
        android:color="#30434C" />
</shape>
```

## `app/src/main/res/drawable/bg_device_card.xml`

```xml
<?xml version="1.