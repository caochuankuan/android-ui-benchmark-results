页面采用「暖白背景 + 深海军蓝资产卡 + 薄荷绿交互强调色」，通过大字号金额、低对比辅助信息和统一的 20dp 圆角建立清晰层级。收益遵循国内金融产品常用的“红涨绿跌”语义，同时保留正负号，避免仅依赖颜色传递信息。折线图与资产分布环形图均使用 Canvas 绘制，支持周期切换、渐变填充与数据联动；金额隐私开关同时覆盖总览、持仓和图表金额刻度。下面提供可独立运行的最小 Android 工程，使用 XML、Kotlin、ConstraintLayout 与 ViewBinding，包含模拟转入转出、定投设置、收益账单和持仓排序。

工程包名为 `com.example.wealth`，最低支持 Android 23。使用 JDK 17、Gradle 8.9；在 Android Studio 创建项目后，按以下路径替换文件即可，无需图片素材或图表依赖。数据均为本地 Mock，转入转出不会发起真实交易。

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

rootProject.name = "WealthDashboard"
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
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
```

### 4. `gradle/wrapper/gradle-wrapper.properties`

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.9-bin.zip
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
    namespace = "com.example.wealth"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.wealth"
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
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
}
```

### 6. `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="false"
        android:label="知盈资产"
        android:supportsRtl="true"
        android:theme="@style/Theme.Wealth">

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
    <color name="page_background">#F5F6F8</color>
    <color name="surface">#FFFFFF</color>
    <color name="ink">#172B3A</color>
    <color name="text_secondary">#6E7D89</color>
    <color name="text_tertiary">#98A3AD</color>
    <color name="divider">#EEF1F4</color>

    <color name="navy_start">#213F51</color>
    <color name="navy_end">#122936</color>
    <color name="on_navy_secondary">#C0D0D9</color>
    <color name="navy_divider">#365362</color>

    <color name="accent">#168773</color>
    <color name="mint">#A5ECD7</color>
    <color name="mint_soft">#EAF6F1</color>
    <color name="chart_line">#209B83</color>

    <color name="gain">#D84F58</color>
    <color name="loss">#16836C</color>
    <color name="gain_on_dark">#FFA6AD</color>
    <color name="loss_on_dark">#9BE7CA</color>

    <color name="cash">#77C9B0</color>
    <color name="fixed_income">#537D98</color>
    <color name="equity">#D6AD69</color>

    <color name="risk_low_background">#EAF6F1</color>
    <color name="risk_low_text">#287C65</color>
    <color name="risk_medium_background">#FBF3E4</color>
    <color name="risk_medium_text">#986C29</color>

    <color name="ripple">#18213F51</color>
    <color name="ripple_light">#28FFFFFF</color>
    <color name="transparent">#00000000</color>
</resources>
```

### 8. `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.Wealth" parent="android:style/Theme.Material.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowBackground">@color/page_background</item>
        <item name="android:colorAccent">@color/accent</item>
        <item name="android:statusBarColor">@color/page_background</item>
        <item name="android:navigationBarColor">@color/page_background</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:windowActionModeOverlay">true</item>
    </style>

    <style name="Widget.Wealth.Action">
        <item name="android:layout_width">0dp</item>
        <item name="android:layout_height">88dp</item>
        <item name="android:layout_weight">1</item>
        <item name="android:gravity">center</item>
        <item name="android:orientation">vertical</item>
        <item name="android:background">@drawable/bg_action</item>
        <item name="android:clickable">true</item>
        <item name="android:focusable">true</item>
    </style>

    <style name="Widget.Wealth.ActionIcon">
        <item name="android:layout_width">40dp</item>
        <item name="android:layout_height">40dp</item>
        <item name="android:padding">10dp</item>
        <item name="android:background">@drawable/bg_icon_circle</item>
        <item name="android:importantForAccessibility">no</item>
    </style>

    <style name="Widget.Wealth.ActionLabel">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_marginTop">8dp</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">12sp</item>
    </style>

    <style name="Widget.Wealth.Tab">
        <item name="android:layout_width">72dp</item>
        <item name="android:layout_height">48dp</item>
        <item name="android:gravity">center</item>
        <item name="android:textSize">12sp</item>
        <item name="android:background">@drawable/bg_tab</item>
        <item name="android:clickable">true</item>
        <item name="android:focusable">true</item>
    </style>

</resources>
```

### 9. `app/src/main/res/drawable/bg_asset_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="315"
        android:startColor="@color/navy_start"
        android:endColor="@color/navy_end" />
    <corners android:radius="24dp" />
</shape>
```

### 10. `app/src/main/res/drawable/bg_surface.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <corners android:radius="20dp" />
</shape>
```

### 11. `app/src/main/res/drawable/bg_icon_circle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint_soft" />
</shape>
```

### 12. `app/src/main/res/drawable/bg_action.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple">
    <item android:id="@android:id/mask">
        <shape>
            <solid android:color="@color/surface" />
            <corners android:radius="16dp" />
        </shape>
    </item>
</ripple>
```

### 13. `app/src/main/res/drawable/bg_eye_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_light">
    <item android:id="@android:id/mask">
        <shape android:shape="oval">
            <solid android:color="@color/surface" />
        </shape>
    </item>
</ripple>
```

### 14. `app/src/main/res/drawable/bg_tab.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape>
            <solid android:color="@color/mint_soft" />
            <corners android:radius="12dp" />
        </shape>
    </item>

    <item>
        <shape>
            <solid android:color="@color/transparent" />
            <corners android:radius="12dp" />
        </shape>
    </item>
</selector>
```

### 15. `app/src/main/res/drawable/bg_risk_low.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/risk_low_background" />
    <corners android:radius="5dp" />
    <padding
        android:left="6dp"
        android:top="3dp"
        android:right="6dp"
        android:bottom="3dp" />
</shape>
```

### 16. `app/src/main/res/drawable/bg_risk_medium.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/risk_medium_background" />
    <corners android:radius="5dp" />
    <padding
        android:left="6dp"
        android:top="3dp"
        android:right="6dp"
        android:bottom="3dp" />
</shape>
```

### 17. `app/src/main/res/drawable/ic_eye_open.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/on_navy_secondary"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M2,12C4.5,7.8 7.7,5.7 12,5.7C16.3,5.7 19.5,7.8 22,12C19.5,16.2 16.3,18.3 12,18.3C7.7,18.3 4.5,16.2 2,12Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/on_navy_secondary"
        android:strokeWidth="1.7"
        android:pathData="M15,12A3,3 0,1 1,9 12A3,3 0,1 1,15 12" />
</vector>
```

### 18. `app/src/main/res/drawable/ic_eye_closed.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/on_navy_secondary"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M3,12C5.5,16 8.5,18 12,18C15.5,18 18.5,16 21,12M5,15L3,18M9,17.5L8,21M15,17.5L16,21M19,15L21,18M4,4L20,20" />
</vector>
```

### 19. `app/src/main/res/drawable/ic_transfer_in.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/accent"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M12,3L12,14M8,10L12,14L16,10M4,14L4,20L20,20L20,14" />
</vector>
```

### 20. `app/src/main/res/drawable/ic_transfer_out.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/accent"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M12,14L12,3M8,7L12,3L16,7M4,14L4,20L20,20L20,14" />
</vector>
```

### 21. `app/src/main/res/drawable/ic_plan.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/accent"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M5,5L19,5Q21,5 21,7L21,19Q21,21 19,21L5,21Q3,21 3,19L3,7Q3,5 5,5M7,3L7,7M17,3L17,7M3,10L21,10M8,15L11,18L16,13" />
</vector>
```

### 22. `app/src/main/res/drawable/ic_bill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/accent"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M6,3L18,3Q20,3 20,5L20,21L16,19L12,21L8,19L4,21L4,5Q4,3 6,3M8,8L16,8M8,12L16,12M8,16L12,16" />
</vector>
```

### 23. `app/src/main/res/layout/activity_main.xml`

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

    <ScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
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

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="24dp">

                <TextView
                    android:id="@+id/pageTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="我的资产"
                    android:textColor="@color/ink"
                    android:textSize="28sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/updateText"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/pageTitle"
                    app:layout_constraintBottom_toBottomOf="parent"
                    tools:text="每一份积累，都在向未来生长 · 06/18 更新" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_icon_circle"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="8dp"
                    android:text="知盈"
                    android:textColor="@color/accent"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/pageTitle"
                    app:layout_constraintBottom_toBottomOf="@id/pageTitle" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_asset_card"
                android:orientation="vertical"
                android:padding="22dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="48dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="总资产（元）"
                        android:textColor="@color/on_navy_secondary"
                        android:textSize="13sp" />

                    <ImageButton
                        android:id="@+id/privacyButton"
                        android:layout_width="48dp"
                        android:layout_height="48dp"
                        android:background="@drawable/bg_eye_button"
                        android:contentDescription="隐藏金额"
                        android:padding="13dp"
                        android:src="@drawable/ic_eye_open" />
                </LinearLayout>

                <TextView
                    android:id="@+id/totalAssets"
                    android:layout_width="match_parent"
                    android:layout_height="56dp"
                    android:autoSizeMaxTextSize="36sp"
                    android:autoSizeMinTextSize="20sp"
                    android:autoSizeTextType="uniform"
                    android:fontFamily="sans-serif-medium"
                    android:gravity="center_vertical"
                    android:maxLines="1"
                    android:textColor="@color/surface"
                    android:textSize="36sp"
                    tools:text="286,580.68" />

                <TextView
                    android:id="@+id/availableCash"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:textColor="@color/on_navy_secondary"
                    android:textSize="12sp"
                    tools:text="可转出现金  ¥ 26,580.68" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="22dp"
                    android:layout_marginBottom="20dp"
                    android:background="@color/navy_divider" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:baselineAligned="false"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="昨日收益（元）"
                            android:textColor="@color/on_navy_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/yesterdayProfit"
                            android:layout_width="match_parent"
                            android:layout_height="36dp"
                            android:autoSizeMaxTextSize="23sp"
                            android:autoSizeMinTextSize="14sp"
                            android:autoSizeTextType="uniform"
                            android:fontFamily="sans-serif-medium"
                            android:gravity="center_vertical"
                            android:maxLines="1"
                            android:textColor="@color/gain_on_dark"
                            tools:text="+128.36" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="累计收益率"
                            android:textColor="@color/on_navy_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/totalReturn"
                            android:layout_width="match_parent"
                            android:layout_height="36dp"
                            android:autoSizeMaxTextSize="23sp"
                            android:autoSizeMinTextSize="14sp"
                            android:autoSizeTextType="uniform"
                            android:fontFamily="sans-serif-medium"
                            android:gravity="center_vertical"
                            android:maxLines="1"
                            android:textColor="@color/gain_on_dark"
                            tools:text="+4.82%" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:background="@drawable/bg_surface"
                android:baselineAligned="false"
                android:orientation="horizontal"
                android:padding="4dp">

                <LinearLayout
                    android:id="@+id/actionIn"
                    style="@style/Widget.Wealth.Action"
                    android:contentDescription="转入资金">

                    <ImageView
                        style="@style/Widget.Wealth.ActionIcon"
                        android:src="@drawable/ic_transfer_in" />

                    <TextView
                        style="@style/Widget.Wealth.ActionLabel"
                        android:text="转入" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionOut"
                    style="@style/Widget.Wealth.Action"
                    android:contentDescription="转出资金">

                    <ImageView
                        style="@style/Widget.Wealth.ActionIcon"
                        android:src="@drawable/ic_transfer_out" />

                    <TextView
                        style="@style/Widget.Wealth.ActionLabel"
                        android:text="转出" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionPlan"
                    style="@style/Widget.Wealth.Action"
                    android:contentDescription="设置定投计划">

                    <ImageView
                        style="@style/Widget.Wealth.ActionIcon"
                        android:src="@drawable/ic_plan" />

                    <TextView
                        android:id="@+id/planLabel"
                        style="@style/Widget.Wealth.ActionLabel"
                        android:text="定投计划" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionBill"
                    style="@style/Widget.Wealth.Action"
                    android:contentDescription="查看收益账单">

                    <ImageView
                        style="@style/Widget.Wealth.ActionIcon"
                        android:src="@drawable/ic_bill" />

                    <TextView
                        style="@style/Widget.Wealth.ActionLabel"
                        android:text="收益账单" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                android:background="@drawable/bg_surface"
                android:orientation="vertical"
                android:padding="20dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="收益走势"
                        android:textColor="@color/ink"
                        android:textSize="17sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tabWeek"
                        style="@style/Widget.Wealth.Tab"
                        android:text="近 7 日"
                        android:textColor="@color/accent"
                        tools:background="@drawable/bg_icon_circle" />

                    <TextView
                        android:id="@+id/tabMonth"
                        style="@style/Widget.Wealth.Tab"
                        android:text="近 1 月"
                        android:textColor="@color/text_secondary" />
                </LinearLayout>

                <TextView
                    android:id="@+id/periodCaption"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="近 7 日累计收益（元）"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />

                <TextView
                    android:id="@+id/periodProfit"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:fontFamily="sans-serif-medium"
                    android:textColor="@color/gain"
                    android:textSize="27sp"
                    tools:text="+602.73" />

                <com.example.wealth.view.ProfitChartView
                    android:id="@+id/profitChart"
                    android:layout_width="match_parent"
                    android:layout_height="200dp"
                    android:layout_marginTop="12dp"
                    android:importantForAccessibility="yes"
                    tools:contentDescription="近七日累计收益折线图" />

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:text="按所选周期逐日累计 · 截至昨日"
                    android:textColor="@color/text_tertiary"
                    android:textSize="10sp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                android:background="@drawable/bg_surface"
                android:orientation="vertical"
                android:padding="20dp">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="资产分布"
                    android:textColor="@color/ink"
                    android:textSize="17sp"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:text="让配置更清晰，让投资更从容"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />

                <com.example.wealth.view.AllocationView
                    android:id="@+id/allocationChart"
                    android:layout_width="match_parent"
                    android:layout_height="178dp"
                    android:layout_marginTop="12dp"
                    android:importantForAccessibility="yes" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:layout_marginBottom="10dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="我的持仓"
                    android:textColor="@color/ink"
                    android:textSize="19sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/sortAmount"
                    style="@style/Widget.Wealth.Tab"
                    android:text="金额 ↓"
                    android:textColor="@color/accent" />

                <TextView
                    android:id="@+id/sortProfit"
                    style="@style/Widget.Wealth.Tab"
                    android:text="收益 ↓"
                    android:textColor="@color/text_secondary" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/holdingsContainer"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_surface"
                android:orientation="vertical"
                tools:layout_height="640dp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                android:gravity="center"
                android:text="本地模拟数据 · 收益不代表未来表现"
                android:textColor="@color/text_tertiary"
                android:textSize="11sp" />

        </LinearLayout>
    </ScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 24. `app/src/main/res/layout/item_holding.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="20dp">

        <TextView
            android:id="@+id/productName"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textColor="@color/ink"
            android:textSize="15sp"
            android:textStyle="bold"
            tools:text="稳享季季盈 · 90 天" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/riskTag"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_risk_low"
                android:textColor="@color/risk_low_text"
                android:textSize="10sp"
                tools:text="R2 中低风险" />

            <TextView
                android:id="@+id/productType"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:textColor="@color/text_secondary"
                android:textSize="11sp"
                tools:text="固收理财" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="18dp"
            android:baselineAligned="false"
            android:orientation="horizontal">

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1.1"
                android:orientation="vertical">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="持有金额（元）"
                    android:textColor="@color/text_tertiary"
                    android:textSize="10sp" />

                <TextView
                    android:id="@+id/holdingAmount"
                    android:layout_width="match_parent"
                    android:layout_height="32dp"
                    android:autoSizeMaxTextSize="18sp"
                    android:autoSizeMinTextSize="12sp"
                    android:autoSizeTextType="uniform"
                    android:fontFamily="sans-serif-medium"
                    android:gravity="center_vertical"
                    android:maxLines="1"
                    android:textColor="@color/ink"
                    tools:text="120,000.00" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="0.9"
                android:orientation="vertical">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="end"
                    android:text="最新日收益"
                    android:textColor="@color/text_tertiary"
                    android:textSize="10sp" />

                <TextView
                    android:id="@+id/dailyProfit"
                    android:layout_width="match_parent"
                    android:layout_height="32dp"
                    android:autoSizeMaxTextSize="17sp"
                    android:autoSizeMinTextSize="12sp"
                    android:autoSizeTextType="uniform"
                    android:fontFamily="sans-serif-medium"
                    android:gravity="end|center_vertical"
                    android:maxLines="1"
                    android:textColor="@color/gain"
                    tools:text="+35.62" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="0.9"
                android:orientation="vertical">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="end"
                    android:text="持有收益率"
                    android:textColor="@color/text_tertiary"
                    android:textSize="10sp" />

                <TextView
                    android:id="@+id/holdingReturn"
                    android:layout_width="match_parent"
                    android:layout_height="32dp"
                    android:autoSizeMaxTextSize="17sp"
                    android:autoSizeMinTextSize="12sp"
                    android:autoSizeTextType="uniform"
                    android:fontFamily="sans-serif-medium"
                    android:gravity="end|center_vertical"
                    android:maxLines="1"
                    android:textColor="@color/gain"
                    tools:text="+3.80%" />
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>

    <View
        android:id="@+id/divider"
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:layout_marginHorizontal="20dp"
        android:background="@color/divider" />

</LinearLayout>
```

### 25. `app/src/main/java/com/example/wealth/view/ProfitChartView.kt`

折线图展示“所选周期内累计收益”，纵轴范围包含零点，并兼容全部为零、负收益和单个数据点。

```kotlin
package com.example.wealth.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import com.example.wealth.R
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class ProfitChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePath = Path()
    private val fillPath = Path()
    private val numberFormat = DecimalFormat("#,##0.##")

    private var values = emptyList<Double>()
    private var labels = emptyList<String>()
    private var amountsVisible = true

    init {
        if (isInEditMode) {
            setData(
                listOf(68.0, 153.0, 122.0, 237.0, 378.0, 474.0, 603.0),
                listOf("06/12", "06/13", "06/14", "06/15", "06/16", "06/17", "06/18"),
                true
            )
        }
    }

    fun setData(
        cumulativeValues: List<Double>,
        dateLabels: List<String>,
        showAmounts: Boolean
    ) {
        require(cumulativeValues.size == dateLabels.size)
        require(cumulativeValues.all { it.isFinite() })

        values = cumulativeValues.toList()
        labels = dateLabels.toList()
        amountsVisible = showAmounts

        contentDescription = if (values.isEmpty()) {
            "暂无收益数据"
        } else if (showAmounts) {
            "${labels.first()}至${labels.last()}累计收益走势，" +
                "期末累计收益${numberFormat.format(values.last())}元"
        } else {
            "累计收益走势图，金额已隐藏"
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (values.isEmpty()) {
            paint.reset()
            paint.isAntiAlias = true
            paint.color = context.getColor(R.color.text_secondary)
            paint.textSize = 12f * scaledDensity
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("暂无收益数据", width / 2f, height / 2f, paint)
            return
        }

        paint.reset()
        paint.isAntiAlias = true
        paint.textSize = 10f * scaledDensity

        val minimum = min(0.0, values.minOrNull() ?: 0.0)
        val maximum = max(0.0, values.maxOrNull() ?: 0.0)
        val rawRange = maximum - minimum
        val extra = if (rawRange < 0.01) 1.0 else rawRange * 0.14
        val lower = minimum - extra
        val upper = maximum + extra

        val tickValues = (0..3).map { upper - (upper - lower) * it / 3.0 }
        val tickLabels = tickValues.map {
            if (amountsVisible) numberFormat.format(it) else "****"
        }

        val left = tickLabels.maxOf { paint.measureText(it) } + dp(9f)
        val right = width - dp(9f)
        val top = dp(12f)
        val bottom = height - dp(32f)

        if (right <= left || bottom <= top) return

        fun x(index: Int): Float {
            return if (values.size == 1) {
                (left + right) / 2f
            } else {
                left + (right - left) * index / (values.size - 1)
            }
        }

        fun y(value: Double): Float {
            return bottom - ((value - lower) / (upper - lower)).toFloat() *
                (bottom - top)
        }

        tickValues.forEachIndexed { index, tick ->
            val gridY = y(tick)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(1f)
            paint.color = context.getColor(R.color.divider)
            paint.pathEffect = DashPathEffect(floatArrayOf(dp(3f), dp(4f)), 0f)
            canvas.drawLine(left, gridY, right, gridY, paint)

            paint.pathEffect = null
            paint.style = Paint.Style.FILL
            paint.color = context.getColor(R.color.text_tertiary)
            paint.textAlign = Paint.Align.RIGHT

            val baseline = gridY - (paint.ascent() + paint.descent()) / 2f
            canvas.drawText(tickLabels[index], left - dp(8f), baseline, paint)
        }

        val zeroY = y(0.0)
        linePath.reset()

        values.forEachIndexed { index, value ->
            if (index == 0) {
                linePath.moveTo(x(index), y(value))
            } else {
                linePath.lineTo(x(index), y(value))
            }
        }

        fillPath.set(linePath)
        fillPath.lineTo(x(values.lastIndex), zeroY)
        fillPath.lineTo(x(0), zeroY)
        fillPath.close()

        val lineColor = context.getColor(R.color.chart_line)
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            intArrayOf(withAlpha(lineColor, 68), withAlpha(lineColor, 4)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(fillPath, paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(2.5f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = lineColor
        canvas.drawPath(linePath, paint)

        val lastX = x(values.lastIndex)
        val lastY = y(values.last())
        paint.style = Paint.Style.FILL
        paint.color = context.getColor(R.color.surface)
        canvas.drawCircle(lastX, lastY, dp(5f), paint)
        paint.color = lineColor
        canvas.drawCircle(lastX, lastY, dp(3f), paint)

        paint.color = context.getColor(R.color.text_tertiary)
        paint.textSize = 10f * scaledDensity
        val dateBaseline = height - dp(7f)

        val dateIndices = listOf(0, values.lastIndex / 2, values.lastIndex).distinct()
        dateIndices.forEach { index ->
            paint.textAlign = when {
                values.size == 1 -> Paint.Align.CENTER
                index == 0 -> Paint.Align.LEFT
                index == values.lastIndex -> Paint.Align.RIGHT
                else -> Paint.Align.CENTER
            }
            canvas.drawText(labels[index], x(index), dateBaseline, paint)
        }
    }

    private fun dp(value: Float): Float = value * density

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }
}
```

### 26. `app/src/main/java/com/example/wealth/view/AllocationView.kt`

环形图直接使用实际金额计算比例，转入和转出后同步更新。图例保留分类名称和百分比，金额隐私开启后不暴露绝对金额。

```kotlin
package com.example.wealth.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import com.example.wealth.R
import java.util.Locale
import kotlin.math.min

class AllocationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arcBounds = RectF()

    private val names = listOf("现金", "固收", "权益")
    private val colors = listOf(
        context.getColor(R.color.cash),
        context.getColor(R.color.fixed_income),
        context.getColor(R.color.equity)
    )

    private var amounts = listOf(0.0, 0.0, 0.0)

    init {
        if (isInEditMode) {
            setAmounts(56580.68, 120000.0, 110000.0)
        }
    }

    fun setAmounts(cash: Double, fixedIncome: Double, equity: Double) {
        val newValues = listOf(cash, fixedIncome, equity)
        require(newValues.all { it.isFinite() && it >= 0.0 })

        amounts = newValues
        val total = amounts.sum()

        contentDescription = if (total == 0.0) {
            "暂无资产"
        } else {
            names.indices.joinToString("，") { index ->
                "${names[index]}占比${percentage(amounts[index], total)}"
            }
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val total = amounts.sum()
        val centerX = width * 0.235f
        val centerY = height / 2f
        val radius = min(width * 0.19f, height * 0.36f)
        val strokeWidth = dp(15f)
        val arcRadius = radius - strokeWidth / 2f

        if (arcRadius <= 0f) return

        arcBounds.set(
            centerX - arcRadius,
            centerY - arcRadius,
            centerX + arcRadius,
            centerY + arcRadius
        )

        paint.reset()
        paint.isAntiAlias = true
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidth
        paint.strokeCap = Paint.Cap.BUTT
        paint.color = context.getColor(R.color.divider)
        canvas.drawOval(arcBounds, paint)

        if (total > 0.0) {
            var startAngle = -90f
            amounts.forEachIndexed { index, amount ->
                val sweep = (amount / total * 360.0).toFloat()
                if (sweep > 0f) {
                    val gap = min(4f, sweep * 0.18f)
                    paint.color = colors[index]
                    canvas.drawArc(
                        arcBounds,
                        startAngle + gap / 2f,
                        sweep - gap,
                        false,
                        paint
                    )
                }
                startAngle += sweep
            }
        }

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        paint.textSize = 23f * scaledDensity
        paint.color = context.getColor(R.color.ink)
        val count = amounts.count { it > 0.0 }
        canvas.drawText(count.toString(), centerX, centerY + dp(1f), paint)

        paint.typeface = Typeface.DEFAULT
        paint.textSize = 10f * scaledDensity
        paint.color = context.getColor(R.color.text_secondary)
        canvas.drawText("资产类别", centerX, centerY + dp(22f), paint)

        val legendLeft = width * 0.51f
        val legendRight = width - dp(2f)
        val rowHeight = dp(43f)
        val startY = centerY - rowHeight

        names.forEachIndexed { index, name ->
            val rowY = startY + index * rowHeight

            paint.color = colors[index]
            canvas.drawCircle(legendLeft + dp(4f), rowY, dp(4f), paint)

            paint.textSize = 12f * scaledDensity
            paint.color = context.getColor(R.color.text_secondary)
            paint.textAlign = Paint.Align.LEFT
            val baseline = rowY - (paint.ascent() + paint.descent()) / 2f
            canvas.drawText(name, legendLeft + dp(16f), baseline, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.color = context.getColor(R.color.ink)
            paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            canvas.drawText(
                percentage(amounts[index], total),
                legendRight,
                baseline,
                paint
            )
            paint.typeface = Typeface.DEFAULT
        }
    }

    private fun percentage(amount: Double, total: Double): String {
        val value = if (total > 0.0) amount / total * 100.0 else 0.0
        return String.format(Locale.US, "%.1f%%", value)
    }

    private fun dp(value: Float): Float = value * density
}
```

### 27. `app/src/main/java/com/example/wealth/MainActivity.kt`

金额以“分”为整数单位保存，避免转账运算中的浮点误差。累计收益率采用“持仓累计收益 ÷ 持仓投入成本”，现金转入转出不会改变投资收益率；排序中的“收益”明确使用最新日收益。

```kotlin
package com.example.wealth

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.example.wealth.databinding.ActivityMainBinding
import com.example.wealth.databinding.ItemHoldingBinding
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private enum class AssetCategory {
        CASH,
        FIXED_INCOME,
        EQUITY
    }

    private enum class SortKey {
        AMOUNT,
        DAILY_PROFIT
    }

    private data class Holding(
        val id: String,
        val name: String,
        val type: String,
        val riskLevel: Int,
        val riskLabel: String,
        val category: AssetCategory,
        val amountCents: Long,
        val costCents: Long,
        val dailyProfitCents: Long
    ) {
        val accumulatedProfitCents: Long
            get() = amountCents - costCents

        val returnPercent: Double
            get() = if (costCents == 0L) {
                0.0
            } else {
                accumulatedProfitCents.toDouble() / costCents * 100.0
            }
    }

    private data class ProfitDay(
        val date: String,
        val profitCents: Long
    )

    private val holdings = listOf(
        Holding(
            id = "fixed_90",
            name = "稳享季季盈 · 90 天",
            type = "固收理财",
            riskLevel = 2,
            riskLabel = "R2 中低风险",
            category = AssetCategory.FIXED_INCOME,
            amountCents = 12_000_000L,
            costCents = 11_560_694L,
            dailyProfitCents = 3_562L
        ),
        Holding(
            id = "index_300",
            name = "沪深 300 指数精选",
            type = "指数基金",
            riskLevel = 3,
            riskLabel = "R3 中风险",
            category = AssetCategory.EQUITY,
            amountCents = 8_000_000L,
            costCents = 7_200_000L,
            dailyProfitCents = 10_482L
        ),
        Holding(
            id = "cash_fund",
            name = "安心活钱宝",
            type = "货币基金",
            riskLevel = 1,
            riskLabel = "R1 低风险",
            category = AssetCategory.CASH,
            amountCents = 3_000_000L,
            costCents = 2_950_000L,
            dailyProfitCents = 186L
        ),
        Holding(
            id = "balanced_fund",
            name = "均衡成长混合",
            type = "偏股混合基金",
            riskLevel = 3,
            riskLabel = "R3 中风险",
            category = AssetCategory.EQUITY,
            amountCents = 3_000_000L,
            costCents = 3_095_975L,
            dailyProfitCents = -1_394L
        )
    )

    private var availableCashCents = 2_658_068L
    private var amountsVisible = true
    private var selectedPeriodDays = 7
    private var sortKey = SortKey.AMOUNT
    private var sortDescending = true
    private var weeklyPlanCents = 0L

    private val moneyFormat = DecimalFormat("#,##0.00")
    private val percentFormat = DecimalFormat("0.00")
    private val dateFormat = SimpleDateFormat("MM/dd", Locale.CHINA)

    private val monthlyHistory: List<ProfitDay> by lazy {
        createMockHistory()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        restoreState(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configureSystemBars()
        bindActions()
        renderAll()
    }

    @Suppress("DEPRECATION")
    private fun configureSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.statusBarColor = Color.TRANSPARENT
            window.navigationBarColor = Color.TRANSPARENT

            window.insetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )

            binding.root.setOnApplyWindowInsetsListener { view, insets ->
                val safeInsets = insets.getInsets(
                    WindowInsets.Type.systemBars() or
                        WindowInsets.Type.displayCutout()
                )
                view.setPadding(
                    safeInsets.left,
                    safeInsets.top,
                    safeInsets.right,
                    safeInsets.bottom
                )
                insets
            }
            binding.root.requestApplyInsets()
        } else {
            var flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
            window.decorView.systemUiVisibility = flags
        }
    }

    private fun bindActions() {
        binding.privacyButton.setOnClickListener {
            amountsVisible = !amountsVisible
            getPreferences(MODE_PRIVATE)
                .edit()
                .putBoolean("amounts_visible", amountsVisible)
                .apply()

            renderAll()
            binding.privacyButton.announceForAccessibility(
                if (amountsVisible) "金额已显示" else "金额已隐藏"
            )
        }

        binding.tabWeek.setOnClickListener {
            selectedPeriodDays = 7
            renderTrend()
        }

        binding.tabMonth.setOnClickListener {
            selectedPeriodDays = 30
            renderTrend()
        }

        binding.sortAmount.setOnClickListener {
            changeSort(SortKey.AMOUNT)
        }

        binding.sortProfit.setOnClickListener {
            changeSort(SortKey.DAILY_PROFIT)
        }

        binding.actionIn.setOnClickListener {
            showTransferDialog(isDeposit = true)
        }

        binding.actionOut.setOnClickListener {
            showTransferDialog(isDeposit = false)
        }

        binding.actionPlan.setOnClickListener {
            showPlanDialog()
        }

        binding.actionBill.setOnClickListener {
            showBillDialog()
        }
    }

    private fun renderAll() {
        val now = Calendar.getInstance()
        binding.updateText.text =
            "每一份积累，都在向未来生长 · ${dateFormat.format(now.time)} 更新"

        renderOverview()
        renderTrend()
        renderAllocation()
        renderHoldings()
        renderPlan()
    }

    private fun renderOverview() {
        val totalAssets = availableCashCents + holdings.sumOf { it.amountCents }
        val yesterdayProfit = holdings.sumOf { it.dailyProfitCents }
        val cost = holdings.sumOf { it.costCents }
        val accumulatedProfit = holdings.sumOf { it.accumulatedProfitCents }
        val returnPercent = if (cost == 0L) {
            0.0
        } else {
            accumulatedProfit.toDouble() / cost * 100.0
        }

        binding.totalAssets.text = money(totalAssets)
        binding.availableCash.text = "可转出现金  ¥ ${money(availableCashCents)}"

        binding.yesterdayProfit.text = signedMoney(yesterdayProfit)
        binding.yesterdayProfit.setTextColor(
            semanticColor(yesterdayProfit.toDouble(), onDark = true)
        )

        binding.totalReturn.text = signedPercent(returnPercent)
        binding.totalReturn.setTextColor(
            semanticColor(returnPercent, onDark = true)
        )

        binding.privacyButton.setImageResource(
            if (amountsVisible) {
                R.drawable.ic_eye_open
            } else {
                R.drawable.ic_eye_closed
            }
        )
        binding.privacyButton.contentDescription =
            if (amountsVisible) "隐藏金额" else "显示金额"
    }

    private fun renderTrend() {
        setTabState(binding.tabWeek, selectedPeriodDays == 7)
        setTabState(binding.tabMonth, selectedPeriodDays == 30)

        val days = monthlyHistory.takeLast(selectedPeriodDays)
        val periodTotal = days.sumOf { it.profitCents }
        val periodName = if (selectedPeriodDays == 7) "近 7 日" else "近 1 月"

        binding.periodCaption.text = "$periodName累计收益（元）"
        binding.periodProfit.text = signedMoney(periodTotal)
        binding.periodProfit.setTextColor(
            semanticColor(periodTotal.toDouble())
        )

        var accumulatedCents = 0L
        val cumulativeValues = days.map { day ->
            accumulatedCents += day.profitCents
            accumulatedCents / 100.0
        }

        binding.profitChart.setData(
            cumulativeValues = cumulativeValues,
            dateLabels = days.map { it.date },
            showAmounts = amountsVisible
        )
    }

    private fun renderAllocation() {
        fun categoryAmount(category: AssetCategory): Long {
            return holdings
                .filter { it.category == category }
                .sumOf { it.amountCents }
        }

        binding.allocationChart.setAmounts(
            cash = (availableCashCents + categoryAmount(AssetCategory.CASH)) / 100.0,
            fixedIncome = categoryAmount(AssetCategory.FIXED_INCOME) / 100.0,
            equity = categoryAmount(AssetCategory.EQUITY) / 100.0
        )
    }

    private fun changeSort(newKey: SortKey) {
        if (sortKey == newKey) {
            sortDescending = !sortDescending
        } else {
            sortKey = newKey
            sortDescending = true
        }

        renderHoldings()

        val field = if (sortKey == SortKey.AMOUNT) "持有金额" else "最新日收益"
        val direction = if (sortDescending) "从高到低" else "从低到高"
        binding.holdingsContainer.announceForAccessibility(
            "已按${field}${direction}排序"
        )
    }

    private fun renderHoldings() {
        setTabState(binding.sortAmount, sortKey == SortKey.AMOUNT)
        setTabState(binding.sortProfit, sortKey == SortKey.DAILY_PROFIT)

        val arrow = if (sortDescending) "↓" else "↑"
        binding.sortAmount.text =
            if (sortKey == SortKey.AMOUNT) "金额 $arrow" else "金额"
        binding.sortProfit.text =
            if (sortKey == SortKey.DAILY_PROFIT) "收益 $arrow" else "收益"

        binding.sortAmount.contentDescription =
            "按持有金额排序，再次点击切换升降序"
        binding.sortProfit.contentDescription =
            "按最新日收益排序，再次点击切换升降序"

        val ascending = when (sortKey) {
            SortKey.AMOUNT -> holdings.sortedWith(
                compareBy<Holding> { it.amountCents }.thenBy { it.id }
            )
            SortKey.DAILY_PROFIT -> holdings.sortedWith(
                compareBy<Holding> { it.dailyProfitCents }.thenBy { it.id }
            )
        }

        val sorted = if (sortDescending) ascending.reversed() else ascending
        binding.holdingsContainer.removeAllViews()

        sorted.forEachIndexed { index, holding ->
            val item = ItemHoldingBinding.inflate(
                layoutInflater,
                binding.holdingsContainer,
                false
            )

            item.productName.text = holding.name
            item.productType.text = holding.type
            item.riskTag.text = holding.riskLabel

            val mediumRisk = holding.riskLevel >= 3
            item.riskTag.setBackgroundResource(
                if (mediumRisk) {
                    R.drawable.bg_risk_medium
                } else {
                    R.drawable.bg_risk_low
                }
            )
            item.riskTag.setTextColor(
                getColor(
                    if (mediumRisk) {
                        R.color.risk_medium_text
                    } else {
                        R.color.risk_low_text
                    }
                )
            )

            item.holdingAmount.text = money(holding.amountCents)
            item.dailyProfit.text = signedMoney(holding.dailyProfitCents)
            item.dailyProfit.setTextColor(
                semanticColor(holding.dailyProfitCents.toDouble())
            )

            item.holdingReturn.text = signedPercent(holding.returnPercent)
            item.holdingReturn.setTextColor(
                semanticColor(holding.returnPercent)
            )

            item.divider.visibility =
                if (index == sorted.lastIndex) View.GONE else View.VISIBLE

            binding.holdingsContainer.addView(item.root)
        }
    }

    private fun setTabState(view: TextView, selected: Boolean) {
        view.isSelected = selected
        view.setTextColor(
            getColor(if (selected) R.color.accent else R.color.text_secondary)
        )
    }

    private fun showTransferDialog(isDeposit: Boolean) {
        val title = if (isDeposit) "模拟转入" else "模拟转出"
        val hint = if (isDeposit) {
            "转入现金账户，单次最高 1,000,000 元"
        } else {
            "仅从可转出现金扣款，当前 ¥ ${money(availableCashCents)}"
        }

        val (container, input) = createAmountInput(hint)
        val dialog = AlertDialog.Builder(this)
            .setTitle(title)
            .setView(container)
            .setNegativeButton("取消", null)
            .setPositiveButton("确认", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val cents = parseCents(input.text.toString())
                if (cents == null || cents <= 0L) {
                    input.error = "请输入大于 0 且最多两位小数的金额"
                    return@setOnClickListener
                }

                if (cents > 100_000_000L) {
                    input.error = "单次金额不能超过 1,000,000 元"
                    return@setOnClickListener
                }

                if (!isDeposit && cents > availableCashCents) {
                    input.error = "可转出现金不足"
                    return@setOnClickListener
                }

                if (isDeposit && availableCashCents + cents > 10_000_000_000L) {
                    input.error = "模拟现金余额不能超过 100,000,000 元"
                    return@setOnClickListener
                }

                availableCashCents += if (isDeposit) cents else -cents
                persistMockState()
                renderOverview()
                renderAllocation()
                dialog.dismiss()

                Toast.makeText(
                    this,
                    if (isDeposit) "模拟转入成功，资产已更新" else "模拟转出成功，资产已更新",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        dialog.show()
    }

    private fun showPlanDialog() {
        val current = if (weeklyPlanCents > 0L) {
            "当前每周一投入 ¥ ${money(weeklyPlanCents)}"
        } else {
            "为沪深 300 指数精选设置每周一定投"
        }

        val (container, input) = createAmountInput(
            "$current\n本地保存计划，不自动扣款；单期最高 100,000 元"
        )

        if (weeklyPlanCents > 0L && amountsVisible) {
            input.setText(BigDecimal.valueOf(weeklyPlanCents, 2).toPlainString())
            input.setSelection(input.text.length)
        }

        val builder = AlertDialog.Builder(this)
            .setTitle("定投计划")
            .setView(container)
            .setNegativeButton("取消", null)
            .setPositiveButton("保存计划", null)

        if (weeklyPlanCents > 0L) {
            builder.setNeutralButton("停止计划") { _, _ ->
                weeklyPlanCents = 0L
                persistMockState()
                renderPlan()
                Toast.makeText(this, "定投计划已停止", Toast.LENGTH_SHORT).show()
            }
        }

        val dialog = builder.create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val cents = parseCents(input.text.toString())

                if (cents == null || cents <= 0L || cents > 10_000_000L) {
                    input.error = "请输入 0.01 至 100,000 元，最多两位小数"
                    return@setOnClickListener
                }

                weeklyPlanCents = cents
                persistMockState()
                renderPlan()
                dialog.dismiss()
                Toast.makeText(this, "每周一定投计划已保存", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }

    private fun renderPlan() {
        binding.planLabel.text =
            if (weeklyPlanCents > 0L) "定投已开启" else "定投计划"

        binding.actionPlan.contentDescription =
            if (weeklyPlanCents > 0L) {
                "管理定投计划，每周一投入${money(weeklyPlanCents)}元"
            } else {
                "设置定投计划"
            }
    }

    private fun showBillDialog() {
        val days = monthlyHistory.takeLast(selectedPeriodDays)
        val total = days.sumOf { it.profitCents }
        val rows = days.asReversed().map { day ->
            "${day.date}                 ${signedMoney(day.profitCents)} 元"
        }

        AlertDialog.Builder(this)
            .setTitle("近 ${days.size} 日收益账单 · ${signedMoney(total)}")
            .setItems(rows.toTypedArray(), null)
            .setPositiveButton("完成", null)
            .show()
    }

    private fun createAmountInput(description: String): Pair<LinearLayout, EditText> {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(12), dp(24), dp(4))
        }

        val descriptionView = TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(getColor(R.color.text_secondary))
            setPadding(0, 0, 0, dp(12))
        }

        val input = EditText(this).apply {
            hint = "请输入金额（元）"
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            filters = arrayOf(InputFilter.LengthFilter(12))
            setSingleLine(true)
            textSize = 20f
            contentDescription = "金额，单位元"
        }

        container.addView(descriptionView)
        container.addView(
            input,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        return container to input
    }

    private fun parseCents(text: String): Long? {
        val normalized = text.trim()
        if (!Regex("""\d+(\.\d{1,2})?""").matches(normalized)) {
            return null
        }

        return try {
            BigDecimal(normalized)
                .movePointRight(2)
                .setScale(0, RoundingMode.UNNECESSARY)
                .longValueExact()
        } catch (_: NumberFormatException) {
            null
        } catch (_: ArithmeticException) {
            null
        }
    }

    private fun createMockHistory(): List<ProfitDay> {
        val profits = longArrayOf(
            4320L,
            5826L,
            -1860L,
            7234L,
            8466L,
            3180L,
            -2750L,
            9668L,
            10824L,
            6120L,
            -4286L,
            8350L,
            9425L,
            4872L,
            12036L,
            -3650L,
            5628L,
            8916L,
            10382L,
            -2240L,
            7520L,
            11146L,
            6824L,
            6842L,
            8520L,
            -3126L,
            11485L,
            14092L,
            9624L,
            holdings.sumOf { it.dailyProfitCents }
        )

        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -profits.size)
        }

        return profits.map { profit ->
            val day = ProfitDay(
                date = dateFormat.format(calendar.time),
                profitCents = profit
            )
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            day
        }
    }

    private fun money(cents: Long): String {
        return if (amountsVisible) {
            moneyFormat.format(BigDecimal.valueOf(cents, 2))
        } else {
            "****"
        }
    }

    private fun signedMoney(cents: Long): String {
        if (!amountsVisible) return "****"

        val sign = when {
            cents > 0L -> "+"
            cents < 0L -> "−"
            else -> ""
        }
        return sign + moneyFormat.format(BigDecimal.valueOf(abs(cents), 2))
    }

    private fun signedPercent(value: Double): String {
        if (!amountsVisible) return "****"

        val sign = when {
            value > 0.0 -> "+"
            value < 0.0 -> "−"
            else -> ""
        }
        return sign + percentFormat.format(abs(value)) + "%"
    }

    private fun semanticColor(value: Double, onDark: Boolean = false): Int {
        if (!amountsVisible) {
            return getColor(
                if (onDark) R.color.on_navy_secondary else R.color.text_secondary
            )
        }

        return getColor(
            when {
                value > 0.0 && onDark -> R.color.gain_on_dark
                value < 0.0 && onDark -> R.color.loss_on_dark
                value > 0.0 -> R.color.gain
                value < 0.0 -> R.color.loss
                onDark -> R.color.on_navy_secondary
                else -> R.color.text_secondary
            }
        )
    }

    private fun restoreState(savedInstanceState: Bundle?) {
        val preferences = getPreferences(MODE_PRIVATE)

        availableCashCents = savedInstanceState?.getLong("cash")
            ?: preferences.getLong("cash", 2_658_068L)

        weeklyPlanCents = savedInstanceState?.getLong("plan")
            ?: preferences.getLong("plan", 0L)

        amountsVisible = savedInstanceState?.getBoolean("visible")
            ?: preferences.getBoolean("amounts_visible", true)

        selectedPeriodDays = savedInstanceState?.getInt("period", 7) ?: 7
        sortDescending = savedInstanceState?.getBoolean("descending", true) ?: true

        sortKey = when (savedInstanceState?.getString("sort")) {
            SortKey.DAILY_PROFIT.name -> SortKey.DAILY_PROFIT
            else -> SortKey.AMOUNT
        }
    }

    private fun persistMockState() {
        getPreferences(MODE_PRIVATE)
            .edit()
            .putLong("cash", availableCashCents)
            .putLong("plan", weeklyPlanCents)
            .apply()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong("cash", availableCashCents)
        outState.putLong("plan", weeklyPlanCents)
        outState.putBoolean("visible", amountsVisible)
        outState.putInt("period", selectedPeriodDays)
        outState.putString("sort", sortKey.name)
        outState.putBoolean("descending", sortDescending)
        super.onSaveInstanceState(outState)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density + 0.5f).toInt()
    }
}
```

默认总资产为 **286,580.68 元**，昨日收益为 **+128.36 元**，近 7 日累计收益为 **+602.73 元**。点击已选中的排序项可反转顺序；转入转出会更新总资产、可转出余额和资产分布，定投计划与模拟现金余额在重启后保留。XML 预览可显示主要布局与两张图表的预置数据，四条持仓由 ViewBinding 在运行时生成。

当前对话环境未实际执行 Gradle 构建或模拟器验证，以上代码未声明为已通过运行测试。