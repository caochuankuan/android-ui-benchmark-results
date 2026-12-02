页面采用「暖白底色 + 深松绿强调色」，以低饱和环境卡片和统一的 24dp 圆角营造安静、舒适的客厅氛围。信息层级从环境概览、快捷场景到双列设备控制逐步展开，底部固定保留全屋快捷操作，方便单手触达。四种场景会同步切换灯光、空调、窗帘与净化器参数；用户手动调整设备后，页面自动切换为“自定义”状态。实现使用 XML、ConstraintLayout 与 ViewBinding，包含窗帘运动模拟、状态恢复及完整 Mock 数据，无需图片资源或网络服务。

以下为可独立运行的最小完整项目，包名为 `com.example.livingroom`，使用 JDK 17。若合入现有项目，请同步调整 `namespace`、Kotlin 包名和 ViewBinding 导入路径。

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

rootProject.name = "LivingRoom"
include(":app")
```

### 2. 根目录 `build.gradle.kts`

```kotlin
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}
```

### 3. `gradle.properties`

```properties
android.useAndroidX=true
kotlin.code.style=official
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
```

### 4. `gradle/wrapper/gradle-wrapper.properties`

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.9-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

### 5. `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.livingroom"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.livingroom"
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
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
}
```

### 6. `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="false"
        android:label="客厅控制中心"
        android:supportsRtl="true"
        android:theme="@style/Theme.LivingRoom">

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

### 7. `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page">#F5F6F2</color>
    <color name="surface">#FFFFFF</color>
    <color name="surface_soft">#EEF2ED</color>
    <color name="forest">#244E42</color>
    <color name="forest_dark">#193A31</color>
    <color name="mint">#D9E8D9</color>
    <color name="mint_text">#E3EEE4</color>
    <color name="text_primary">#202D27</color>
    <color name="text_secondary">#66746B</color>
    <color name="outline">#DCE3DA</color>
    <color name="disabled">#A5AFA7</color>
    <color name="ripple">#26244E42</color>
    <color name="transparent">#00000000</color>
</resources>
```

### 8. `app/src/main/res/values/styles.xml`

公共样式统一设备卡片、按钮和文本规格，减少布局重复。

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.LivingRoom" parent="android:style/Theme.Material.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:colorAccent">@color/forest</item>
        <item name="android:windowBackground">@color/page</item>
        <item name="android:statusBarColor">@color/page</item>
        <item name="android:navigationBarColor">@color/surface</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:windowActionModeOverlay">true</item>
    </style>

    <style name="DeviceCard">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:minHeight">286dp</item>
        <item name="android:orientation">vertical</item>
        <item name="android:padding">16dp</item>
        <item name="android:background">@drawable/bg_card</item>
    </style>

    <style name="DeviceTitle">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_marginTop">12dp</item>
        <item name="android:textSize">18sp</item>
        <item name="android:textStyle">bold</item>
        <item name="android:textColor">@color/text_primary</item>
    </style>

    <style name="SecondaryText">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:textSize">12sp</item>
        <item name="android:textColor">@color/text_secondary</item>
    </style>

    <style name="DeviceValue">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_marginTop">18dp</item>
        <item name="android:textSize">30sp</item>
        <item name="android:textStyle">bold</item>
        <item name="android:textColor">@color/forest</item>
    </style>

    <style name="DeviceIcon">
        <item name="android:layout_width">40dp</item>
        <item name="android:layout_height">40dp</item>
        <item name="android:background">@drawable/bg_icon</item>
        <item name="android:padding">9dp</item>
        <item name="android:importantForAccessibility">no</item>
    </style>

    <style name="ControlButton">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">48dp</item>
        <item name="android:background">@drawable/bg_control</item>
        <item name="android:textColor">@color/control_text</item>
        <item name="android:textSize">13sp</item>
        <item name="android:textAllCaps">false</item>
        <item name="android:gravity">center</item>
        <item name="android:minWidth">0dp</item>
        <item name="android:minHeight">48dp</item>
        <item name="android:paddingStart">4dp</item>
        <item name="android:paddingEnd">4dp</item>
        <item name="android:stateListAnimator">@null</item>
    </style>

    <style name="SceneButton" parent="ControlButton">
        <item name="android:layout_width">88dp</item>
        <item name="android:layout_height">52dp</item>
        <item name="android:layout_marginEnd">8dp</item>
        <item name="android:textSize">14sp</item>
    </style>

</resources>
```

### 9. `app/src/main/res/color/control_text.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_enabled="false" android:color="@color/disabled" />
    <item android:state_selected="true" android:color="@color/surface" />
    <item android:color="@color/forest" />
</selector>
```

### 10. `app/src/main/res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <corners android:radius="24dp" />
    <stroke android:width="1dp" android:color="@color/outline" />
</shape>
```

### 11. `app/src/main/res/drawable/bg_environment.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="0"
        android:startColor="@color/forest_dark"
        android:endColor="@color/forest" />
    <corners android:radius="24dp" />
</shape>
```

### 12. `app/src/main/res/drawable/bg_icon.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface_soft" />
    <corners android:radius="14dp" />
</shape>
```

### 13. `app/src/main/res/drawable/bg_control.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple">
    <item>
        <selector>
            <item android:state_selected="true">
                <shape>
                    <solid android:color="@color/forest" />
                    <corners android:radius="16dp" />
                </shape>
            </item>
            <item>
                <shape>
                    <solid android:color="@color/surface_soft" />
                    <corners android:radius="16dp" />
                </shape>
            </item>
        </selector>
    </item>
</ripple>
```

### 14. `app/src/main/res/drawable/bg_bottom.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <corners
        android:topLeftRadius="24dp"
        android:topRightRadius="24dp" />
</shape>
```

### 15. `app/src/main/res/drawable/ic_light.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/transparent"
        android:strokeColor="@color/forest"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M9,17 L9,15 C5,12 6,5 12,5 C18,5 19,12 15,15 L15,17 Z M9,20 L15,20 M12,1 L12,2 M3,5 L4,6 M20,6 L21,5 M2,11 L3,11 M21,11 L22,11" />
</vector>
```

### 16. `app/src/main/res/drawable/ic_ac.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/transparent"
        android:strokeColor="@color/forest"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M4,4 L20,4 Q22,4 22,6 L22,12 Q22,14 20,14 L4,14 Q2,14 2,12 L2,6 Q2,4 4,4 Z M5,10 L19,10 M6,17 L6,20 M12,17 L12,22 M18,17 L18,20 M17,7 L19,7" />
</vector>
```

### 17. `app/src/main/res/drawable/ic_curtain.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/transparent"
        android:strokeColor="@color/forest"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M2,4 L22,4 M4,4 L4,21 L9,21 L9,4 M15,4 L15,21 L20,21 L20,4 M6.5,5 L6.5,18 M17.5,5 L17.5,18 M9,4 Q9,12 4,14 M15,4 Q15,12 20,14" />
</vector>
```

### 18. `app/src/main/res/drawable/ic_purifier.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/transparent"
        android:strokeColor="@color/forest"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M7,3 L17,3 Q19,3 19,5 L19,20 Q19,22 17,22 L7,22 Q5,22 5,20 L5,5 Q5,3 7,3 Z M8,8 L16,8 M8,11 L16,11 M8,14 L16,14 M11,18 L13,18" />
</vector>
```

### 19. `app/src/main/res/layout/activity_main.xml`

底部操作区固定，主体可纵向滚动，场景栏可横向滚动；设备采用两列排布，窄屏也不会挤压场景按钮。

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page"
    tools:context=".MainActivity">

    <ScrollView
        android:id="@+id/contentScroll"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:scrollbars="none"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toTopOf="@id/bottomBar"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="20dp"
            android:paddingTop="24dp"
            android:paddingEnd="20dp"
            android:paddingBottom="24dp">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="MY HOME / 我的家"
                android:textSize="11sp"
                android:letterSpacing="0.14"
                android:textColor="@color/text_secondary" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:text="客厅"
                android:textSize="32sp"
                android:textStyle="bold"
                android:textColor="@color/text_primary" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="让舒适，恰到好处"
                android:textSize="14sp"
                android:textColor="@color/text_secondary" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:background="@drawable/bg_environment"
                android:orientation="vertical"
                android:padding="22dp">

                <TextView
                    android:id="@+id/tvOnline"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:textColor="@color/mint_text"
                    android:textSize="12sp"
                    tools:text="舒适环境 · 4 台设备在线" />

                <TextView
                    android:id="@+id/tvTemperature"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:fontFamily="sans-serif-light"
                    android:textColor="@color/surface"
                    android:textSize="52sp"
                    tools:text="24°C" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="相对湿度"
                            android:textColor="@color/mint_text"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tvHumidity"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:textColor="@color/surface"
                            android:textSize="20sp"
                            android:textStyle="bold"
                            tools:text="52%" />
                    </LinearLayout>

                    <View
                        android:layout_width="1dp"
                        android:layout_height="42dp"
                        android:layout_marginHorizontal="20dp"
                        android:alpha="0.25"
                        android:background="@color/mint" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="空气质量"
                            android:textColor="@color/mint_text"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tvAirQuality"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:textColor="@color/surface"
                            android:textSize="18sp"
                            android:textStyle="bold"
                            tools:text="PM2.5 优" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="26dp"
                android:text="此刻，想怎样生活"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold" />

            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:scrollbars="none">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <Button
                        android:id="@+id/sceneHome"
                        style="@style/SceneButton"
                        android:text="回家" />

                    <Button
                        android:id="@+id/sceneMovie"
                        style="@style/SceneButton"
                        android:text="观影" />

                    <Button
                        android:id="@+id/sceneGuest"
                        style="@style/SceneButton"
                        android:text="会客" />

                    <Button
                        android:id="@+id/sceneSleep"
                        style="@style/SceneButton"
                        android:text="睡眠" />
                </LinearLayout>
            </HorizontalScrollView>

            <TextView
                android:id="@+id/tvSceneDescription"
                style="@style/SecondaryText"
                android:layout_marginTop="10dp"
                android:accessibilityLiveRegion="polite"
                tools:text="回家 · 暖光亮起，清新空气迎接你" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="26dp"
                android:text="设备控制"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical">

                    <include
                        android:id="@+id/cardLight"
                        layout="@layout/item_light" />

                    <include
                        android:id="@+id/cardCurtain"
                        layout="@layout/item_curtain"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical">

                    <include
                        android:id="@+id/cardAc"
                        layout="@layout/item_ac" />

                    <include
                        android:id="@+id/cardPurifier"
                        layout="@layout/item_purifier"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp" />
                </LinearLayout>
            </LinearLayout>

            <TextView
                style="@style/SecondaryText"
                android:layout_marginTop="18dp"
                android:gravity="center"
                android:text="演示模式 · 设备状态为本地模拟数据" />
        </LinearLayout>
    </ScrollView>

    <LinearLayout
        android:id="@+id/bottomBar"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_bottom"
        android:elevation="8dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:padding="20dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginEnd="12dp"
            android:orientation="vertical">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="全屋快捷控制"
                android:textSize="15sp"
                android:textStyle="bold"
                android:textColor="@color/text_primary" />

            <TextView
                android:id="@+id/tvGlobalStatus"
                style="@style/SecondaryText"
                android:layout_marginTop="4dp"
                tools:text="3 台开启 · 窗帘已暂停" />
        </LinearLayout>

        <Button
            android:id="@+id/btnMaster"
            style="@style/ControlButton"
            android:layout_width="112dp"
            tools:text="一键关闭" />
    </LinearLayout>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 20. `app/src/main/res/layout/item_light.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    style="@style/DeviceCard">

    <ImageView
        style="@style/DeviceIcon"
        android:src="@drawable/ic_light" />

    <TextView
        style="@style/DeviceTitle"
        android:text="主灯" />

    <Switch
        android:id="@+id/switchPower"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:contentDescription="主灯电源"
        android:showText="false"
        android:text="已开启"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        tools:checked="true" />

    <TextView
        android:id="@+id/tvBrightness"
        style="@style/DeviceValue"
        android:layout_marginTop="0dp"
        tools:text="75%" />

    <TextView
        style="@style/SecondaryText"
        android:text="灯光亮度" />

    <SeekBar
        android:id="@+id/seekBrightness"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:contentDescription="主灯亮度，百分比"
        android:max="100"
        android:paddingStart="10dp"
        android:paddingEnd="10dp"
        android:progressTint="@color/forest"
        android:thumbTint="@color/forest"
        tools:progress="75" />

</LinearLayout>
```

### 21. `app/src/main/res/layout/item_ac.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    style="@style/DeviceCard">

    <ImageView
        style="@style/DeviceIcon"
        android:src="@drawable/ic_ac" />

    <TextView
        style="@style/DeviceTitle"
        android:text="空调" />

    <Switch
        android:id="@+id/switchPower"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:contentDescription="空调电源"
        android:showText="false"
        android:text="已开启"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        tools:checked="true" />

    <TextView
        android:id="@+id/tvTarget"
        style="@style/DeviceValue"
        android:layout_marginTop="0dp"
        tools:text="24°C" />

    <TextView
        style="@style/SecondaryText"
        android:text="制冷 · 目标温度" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:layout_marginTop="8dp"
        android:orientation="horizontal">

        <Button
            android:id="@+id/btnMinus"
            style="@style/ControlButton"
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_marginEnd="4dp"
            android:contentDescription="降低目标温度"
            android:text="−"
            android:textSize="22sp" />

        <Button
            android:id="@+id/btnPlus"
            style="@style/ControlButton"
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_marginStart="4dp"
            android:contentDescription="提高目标温度"
            android:text="+"
            android:textSize="22sp" />
    </LinearLayout>

</LinearLayout>
```

### 22. `app/src/main/res/layout/item_curtain.xml`

开、合按钮同排，暂停按钮独占一排，确保小屏幕上的触控面积。

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    style="@style/DeviceCard">

    <ImageView
        style="@style/DeviceIcon"
        android:src="@drawable/ic_curtain" />

    <TextView
        style="@style/DeviceTitle"
        android:text="电动窗帘" />

    <TextView
        android:id="@+id/tvStatus"
        style="@style/SecondaryText"
        android:layout_marginTop="8dp"
        tools:text="已暂停" />

    <TextView
        android:id="@+id/tvPosition"
        style="@style/DeviceValue"
        tools:text="开启 65%" />

    <ProgressBar
        android:id="@+id/progressPosition"
        style="?android:attr/progressBarStyleHorizontal"
        android:layout_width="match_parent"
        android:layout_height="6dp"
        android:layout_marginTop="10dp"
        android:max="100"
        android:progressTint="@color/forest"
        android:progressBackgroundTint="@color/surface_soft"
        android:importantForAccessibility="no"
        tools:progress="65" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:layout_marginTop="18dp"
        android:orientation="horizontal">

        <Button
            android:id="@+id/btnOpen"
            style="@style/ControlButton"
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_marginEnd="4dp"
            android:contentDescription="打开窗帘"
            android:text="开" />

        <Button
            android:id="@+id/btnClose"
            style="@style/ControlButton"
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_marginStart="4dp"
            android:contentDescription="关闭窗帘"
            android:text="合" />
    </LinearLayout>

    <Button
        android:id="@+id/btnPause"
        style="@style/ControlButton"
        android:layout_marginTop="8dp"
        android:contentDescription="暂停窗帘"
        android:text="暂停" />

</LinearLayout>
```

### 23. `app/src/main/res/layout/item_purifier.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    style="@style/DeviceCard">

    <ImageView
        style="@style/DeviceIcon"
        android:src="@drawable/ic_purifier" />

    <TextView
        style="@style/DeviceTitle"
        android:text="空气净化器" />

    <Switch
        android:id="@+id/switchPower"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:contentDescription="空气净化器电源"
        android:showText="false"
        android:text="已开启"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        tools:checked="true" />

    <TextView
        android:id="@+id/tvGear"
        style="@style/DeviceValue"
        android:layout_marginTop="0dp"
        tools:text="自动" />

    <TextView
        android:id="@+id/tvGearDescription"
        style="@style/SecondaryText"
        tools:text="随空气质量调节" />

    <Button
        android:id="@+id/btnGear"
        style="@style/ControlButton"
        android:layout_marginTop="16dp"
        android:contentDescription="切换空气净化器档位"
        android:text="切换档位" />

    <TextView
        style="@style/SecondaryText"
        android:layout_marginTop="12dp"
        android:text="自动 / 低速 / 高速 / 睡眠" />

</LinearLayout>
```

### 24. `app/src/main/java/com/example/livingroom/MainActivity.kt`

场景参数集中在 `presets` 中；在线数量和设备电源状态分别处理，关闭设备不会让在线数量减少。窗帘每 300ms 移动 5%，支持中途暂停、反向运动及自动停止；页面进入后台时暂停模拟计时，返回后继续。

```kotlin
package com.example.livingroom

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.SeekBar
import android.widget.Switch
import com.example.livingroom.databinding.ActivityMainBinding

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private val handler = Handler(Looper.getMainLooper())
    private var rendering = false

    private enum class Scene(val title: String, val description: String) {
        HOME("回家", "暖光亮起，清新空气迎接你"),
        MOVIE("观影", "调暗灯光，把客厅留给电影"),
        GUEST("会客", "明亮通透，让相聚更自在"),
        SLEEP("睡眠", "收起光线，进入安静时刻")
    }

    private enum class CurtainMotion {
        OPENING,
        CLOSING,
        PAUSED
    }

    private enum class Gear(val title: String, val description: String) {
        AUTO("自动", "随空气质量调节"),
        LOW("低速", "轻柔送风，持续清新"),
        HIGH("高速", "强劲净化，快速换新"),
        SLEEP("睡眠", "低噪运行，安心休息")
    }

    private data class Environment(
        val temperature: Int = 24,
        val humidity: Int = 52,
        val airQuality: String = "优",
        val onlineDevices: Int = 4
    )

    private data class DeviceState(
        var lightOn: Boolean = true,
        var brightness: Int = 75,
        var acOn: Boolean = true,
        var targetTemperature: Int = 24,
        var curtainPosition: Int = 65,
        var curtainTarget: Int = 65,
        var curtainMotion: CurtainMotion = CurtainMotion.PAUSED,
        var purifierOn: Boolean = true,
        var gear: Gear = Gear.AUTO,
        var scene: Scene? = Scene.HOME
    )

    private data class Preset(
        val lightOn: Boolean,
        val brightness: Int,
        val acOn: Boolean,
        val temperature: Int,
        val curtainPosition: Int,
        val purifierOn: Boolean,
        val gear: Gear
    )

    private val environment = Environment()
    private val state = DeviceState()

    private val presets = mapOf(
        Scene.HOME to Preset(
            lightOn = true,
            brightness = 75,
            acOn = true,
            temperature = 24,
            curtainPosition = 65,
            purifierOn = true,
            gear = Gear.AUTO
        ),
        Scene.MOVIE to Preset(
            lightOn = true,
            brightness = 15,
            acOn = true,
            temperature = 24,
            curtainPosition = 0,
            purifierOn = true,
            gear = Gear.LOW
        ),
        Scene.GUEST to Preset(
            lightOn = true,
            brightness = 100,
            acOn = true,
            temperature = 23,
            curtainPosition = 100,
            purifierOn = true,
            gear = Gear.HIGH
        ),
        Scene.SLEEP to Preset(
            lightOn = false,
            brightness = 10,
            acOn = true,
            temperature = 26,
            curtainPosition = 0,
            purifierOn = true,
            gear = Gear.SLEEP
        )
    )

    private lateinit var sceneButtons: Map<Scene, Button>

    private val curtainTick = object : Runnable {
        override fun run() {
            if (state.curtainMotion != CurtainMotion.PAUSED) {
                val difference = state.curtainTarget - state.curtainPosition

                state.curtainPosition += difference.coerceIn(-5, 5)

                if (state.curtainPosition == state.curtainTarget) {
                    state.curtainMotion = CurtainMotion.PAUSED
                }

                render()
            }

            handler.postDelayed(this, 300L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sceneButtons = mapOf(
            Scene.HOME to binding.sceneHome,
            Scene.MOVIE to binding.sceneMovie,
            Scene.GUEST to binding.sceneGuest,
            Scene.SLEEP to binding.sceneSleep
        )

        savedInstanceState?.let(::restoreState)

        bindListeners()
        render()
    }

    override fun onStart() {
        super.onStart()
        handler.removeCallbacks(curtainTick)
        handler.postDelayed(curtainTick, 300L)
    }

    override fun onStop() {
        handler.removeCallbacks(curtainTick)
        super.onStop()
    }

    override fun onDestroy() {
        handler.removeCallbacks(curtainTick)
        super.onDestroy()
    }

    private fun bindListeners() {
        sceneButtons.forEach { (scene, button) ->
            button.setOnClickListener {
                applyScene(scene)
            }
        }

        binding.cardLight.switchPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                manualChange {
                    state.lightOn = checked
                    if (checked && state.brightness == 0) {
                        state.brightness = 75
                    }
                }
            }
        }

        binding.cardLight.seekBrightness.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser && !rendering) {
                        manualChange {
                            state.brightness = progress
                            state.lightOn = progress > 0
                        }
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            }
        )

        binding.cardAc.switchPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                manualChange {
                    state.acOn = checked
                }
            }
        }

        binding.cardAc.btnMinus.setOnClickListener {
            if (state.acOn) {
                manualChange {
                    state.targetTemperature =
                        (state.targetTemperature - 1).coerceIn(16, 30)
                }
            }
        }

        binding.cardAc.btnPlus.setOnClickListener {
            if (state.acOn) {
                manualChange {
                    state.targetTemperature =
                        (state.targetTemperature + 1).coerceIn(16, 30)
                }
            }
        }

        binding.cardCurtain.btnOpen.setOnClickListener {
            manualChange {
                moveCurtainTo(100)
            }
        }

        binding.cardCurtain.btnClose.setOnClickListener {
            manualChange {
                moveCurtainTo(0)
            }
        }

        binding.cardCurtain.btnPause.setOnClickListener {
            manualChange {
                state.curtainTarget = state.curtainPosition
                state.curtainMotion = CurtainMotion.PAUSED
            }
        }

        binding.cardPurifier.switchPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                manualChange {
                    state.purifierOn = checked
                }
            }
        }

        binding.cardPurifier.btnGear.setOnClickListener {
            if (state.purifierOn) {
                manualChange {
                    val gears = Gear.values()
                    state.gear = gears[(state.gear.ordinal + 1) % gears.size]
                }
            }
        }

        binding.btnMaster.setOnClickListener {
            val shouldTurnOff = hasActiveDevice()

            manualChange {
                if (shouldTurnOff) {
                    state.lightOn = false
                    state.acOn = false
                    state.purifierOn = false
                    state.curtainTarget = state.curtainPosition
                    state.curtainMotion = CurtainMotion.PAUSED
                } else {
                    state.lightOn = true
                    if (state.brightness == 0) {
                        state.brightness = 75
                    }
                    state.acOn = true
                    state.purifierOn = true
                    moveCurtainTo(100)
                }
            }

            binding.root.announceForAccessibility(
                if (shouldTurnOff) {
                    "灯光、空调和净化器已关闭，窗帘已停止"
                } else {
                    "灯光、空调和净化器已开启，窗帘正在打开"
                }
            )
        }
    }

    private fun manualChange(change: () -> Unit) {
        change()
        state.scene = null
        render()
    }

    private fun applyScene(scene: Scene) {
        val preset = presets.getValue(scene)

        state.scene = scene
        state.lightOn = preset.lightOn
        state.brightness = preset.brightness
        state.acOn = preset.acOn
        state.targetTemperature = preset.temperature
        state.purifierOn = preset.purifierOn
        state.gear = preset.gear

        moveCurtainTo(preset.curtainPosition)
        render()
    }

    private fun moveCurtainTo(position: Int) {
        state.curtainTarget = position.coerceIn(0, 100)
        state.curtainMotion = when {
            state.curtainTarget > state.curtainPosition -> CurtainMotion.OPENING
            state.curtainTarget < state.curtainPosition -> CurtainMotion.CLOSING
            else -> CurtainMotion.PAUSED
        }
    }

    private fun hasActiveDevice(): Boolean {
        return state.lightOn ||
            state.acOn ||
            state.purifierOn ||
            state.curtainMotion != CurtainMotion.PAUSED
    }

    private fun renderPower(view: Switch, isOn: Boolean) {
        view.isChecked = isOn
        view.text = if (isOn) "已开启" else "已关闭"
    }

    private fun render() {
        rendering = true

        try {
            binding.tvOnline.text =
                "舒适环境 · ${environment.onlineDevices} 台设备在线"
            binding.tvTemperature.text = "${environment.temperature}°C"
            binding.tvHumidity.text = "${environment.humidity}%"
            binding.tvAirQuality.text = "PM2.5 ${environment.airQuality}"

            sceneButtons.forEach { (scene, button) ->
                button.isSelected = state.scene == scene
                button.contentDescription =
                    "${scene.title}场景，${if (button.isSelected) "已选中" else "未选中"}"
            }

            binding.tvSceneDescription.text = state.scene?.let {
                "${it.title} · ${it.description}"
            } ?: "自定义 · 舒适，由你决定"

            with(binding.cardLight) {
                renderPower(switchPower, state.lightOn)

                tvBrightness.text =
                    if (state.lightOn) "${state.brightness}%" else "0%"

                seekBrightness.progress = state.brightness
                seekBrightness.contentDescription =
                    "主灯亮度，预设${state.brightness}%，滑动可开启灯光"

                tvBrightness.alpha = if (state.lightOn) 1f else 0.45f
            }

            with(binding.cardAc) {
                renderPower(switchPower, state.acOn)
                tvTarget.text = "${state.targetTemperature}°C"
                tvTarget.alpha = if (state.acOn) 1f else 0.45f

                btnMinus.isEnabled =
                    state.acOn && state.targetTemperature > 16
                btnPlus.isEnabled =
                    state.acOn && state.targetTemperature < 30
            }

            with(binding.cardCurtain) {
                tvPosition.text = "开启 ${state.curtainPosition}%"
                tvPosition.textSize = 22f
                progressPosition.progress = state.curtainPosition

                tvStatus.text = when (state.curtainMotion) {
                    CurtainMotion.OPENING -> "正在打开 · 目标 ${state.curtainTarget}%"
                    CurtainMotion.CLOSING -> "正在关闭 · 目标 ${state.curtainTarget}%"
                    CurtainMotion.PAUSED -> when (state.curtainPosition) {
                        0 -> "已完全关闭"
                        100 -> "已完全打开"
                        else -> "已暂停"
                    }
                }

                btnOpen.isSelected =
                    state.curtainMotion == CurtainMotion.OPENING ||
                    (
                        state.curtainMotion == CurtainMotion.PAUSED &&
                            state.curtainPosition == 100
                        )

                btnClose.isSelected =
                    state.curtainMotion == CurtainMotion.CLOSING ||
                    (
                        state.curtainMotion == CurtainMotion.PAUSED &&
                            state.curtainPosition == 0
                        )

                btnPause.isSelected =
                    state.curtainMotion == CurtainMotion.PAUSED &&
                    state.curtainPosition in 1..99
            }

            with(binding.cardPurifier) {
                renderPower(switchPower, state.purifierOn)
                tvGear.text = state.gear.title
                tvGear.alpha = if (state.purifierOn) 1f else 0.45f
                tvGearDescription.text =
                    if (state.purifierOn) state.gear.description else "已待机 · 保留当前档位"
                btnGear.isEnabled = state.purifierOn
                btnGear.contentDescription =
                    "当前${state.gear.title}档，点击切换下一档"
            }

            val poweredCount = listOf(
                state.lightOn,
                state.acOn,
                state.purifierOn
            ).count { it }

            val curtainSummary =
                if (state.curtainMotion == CurtainMotion.PAUSED) {
                    "窗帘已停止"
                } else {
                    "窗帘运行中"
                }

            binding.tvGlobalStatus.text =
                "$poweredCount 台开启 · $curtainSummary"

            binding.btnMaster.isSelected = true
            binding.btnMaster.text =
                if (hasActiveDevice()) "一键关闭" else "一键开启"

            binding.btnMaster.contentDescription =
                if (hasActiveDevice()) {
                    "关闭灯光、空调和净化器，并停止窗帘"
                } else {
                    "开启灯光、空调和净化器，并打开窗帘"
                }
        } finally {
            rendering = false
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("lightOn", state.lightOn)
        outState.putInt("brightness", state.brightness)
        outState.putBoolean("acOn", state.acOn)
        outState.putInt("targetTemperature", state.targetTemperature)
        outState.putInt("curtainPosition", state.curtainPosition)
        outState.putInt("curtainTarget", state.curtainTarget)
        outState.putString("curtainMotion", state.curtainMotion.name)
        outState.putBoolean("purifierOn", state.purifierOn)
        outState.putString("gear", state.gear.name)
        outState.putString("scene", state.scene?.name)
        super.onSaveInstanceState(outState)
    }

    private fun restoreState(savedState: Bundle) {
        state.lightOn = savedState.getBoolean("lightOn", true)
        state.brightness = savedState.getInt("brightness", 75).coerceIn(0, 100)
        state.acOn = savedState.getBoolean("acOn", true)
        state.targetTemperature =
            savedState.getInt("targetTemperature", 24).coerceIn(16, 30)

        state.curtainPosition =
            savedState.getInt("curtainPosition", 65).coerceIn(0, 100)
        state.curtainTarget =
            savedState.getInt("curtainTarget", 65).coerceIn(0, 100)

        state.curtainMotion = CurtainMotion.values().firstOrNull {
            it.name == savedState.getString("curtainMotion")
        } ?: CurtainMotion.PAUSED

        state.purifierOn = savedState.getBoolean("purifierOn", true)

        state.gear = Gear.values().firstOrNull {
            it.name == savedState.getString("gear")
        } ?: Gear.AUTO

        state.scene = Scene.values().firstOrNull {
            it.name == savedState.getString("scene")
        }
    }
}
```

将文件放入项目并完成 Gradle Sync 后，可在 `activity_main.xml` 的 Design / Split 模式查看静态预览，运行应用体验完整交互。此处未实际执行 Android 构建或模拟器验证；环境指标固定为 Mock 值，空调目标温度调整不会改变顶部实时室温。