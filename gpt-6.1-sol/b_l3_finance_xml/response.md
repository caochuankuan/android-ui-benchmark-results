页面采用「暖白背景 + 深海蓝资产卡片 + 翡翠绿图表」的配色，让资产总览、收益分析和持仓列表形成清晰的阅读层级；涨跌遵循国内理财场景的“红涨绿跌”语义。总资产卡片使用渐变、柔和装饰和大字号金额，图表通过原生 Canvas 绘制平滑曲线、渐变填充与资产分布圆环。交互包含金额脱敏、7 日/月度切换、持仓排序、转入转出、定投设置与收益账单，并通过同一份 Mock 数据联动更新。以下提供完整的最小 Android 工程，包名为 `com.example.wealthdashboard`，使用 JDK 17、ViewBinding 与 XML 布局，无需图表库或网络权限。

将文件按以下路径放置；如果集成到已有项目，可保留现有 Gradle 配置，并确保开启 ViewBinding、添加 ConstraintLayout 依赖及调整包名。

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

rootProject.name = "WealthDashboard"
include(":app")
```

**`build.gradle.kts`**

```kotlin
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}
```

**`gradle.properties`**

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
```

**`app/build.gradle.kts`**

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.wealthdashboard"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.wealthdashboard"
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

**`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="false"
        android:label="知盈"
        android:supportsRtl="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">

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
    <color name="page_background">#F5F6F3</color>
    <color name="surface">#FFFFFF</color>
    <color name="text_primary">#192E34</color>
    <color name="text_secondary">#7D8B8E</color>
    <color name="text_tertiary">#A5AFB0</color>

    <color name="hero_start">#173F46</color>
    <color name="hero_end">#0C2932</color>
    <color name="hero_muted">#ABC1C3</color>
    <color name="hero_decoration">#154C56</color>
    <color name="hero_divider">#315159</color>

    <color name="accent">#288777</color>
    <color name="accent_soft">#EAF4EF</color>
    <color name="accent_dark">#246C60</color>

    <color name="profit_up">#D75A51</color>
    <color name="profit_up_on_dark">#FFB2A4</color>
    <color name="profit_down">#26836B</color>
    <color name="profit_down_on_dark">#8DD9BB</color>

    <color name="divider">#EEF1EE</color>
    <color name="tab_track">#F2F4F1</color>
    <color name="chip_background">#F0F3F0</color>

    <color name="cash">#70BCA2</color>
    <color name="fixed_income">#2D716E</color>
    <color name="equity">#D8B578</color>

    <color name="risk_low_text">#387965</color>
    <color name="risk_low_background">#EAF3EC</color>
    <color name="risk_medium_text">#9B783D</color>
    <color name="risk_medium_background">#F7F0E3</color>
    <color name="risk_high_text">#B76853</color>
    <color name="risk_high_background">#FAEDE7</color>
</resources>
```

**`app/src/main/res/drawable/bg_card.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="24dp" />
</shape>
```

**`app/src/main/res/drawable/bg_hero.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="0"
                android:endColor="@color/hero_end"
                android:startColor="@color/hero_start" />
            <corners android:radius="26dp" />
        </shape>
    </item>

    <item
        android:width="150dp"
        android:height="150dp"
        android:top="16dp"
        android:right="16dp"
        android:gravity="top|right">
        <shape android:shape="oval">
            <stroke
                android:width="24dp"
                android:color="@color/hero_decoration" />
        </shape>
    </item>

    <item
        android:width="82dp"
        android:height="82dp"
        android:top="50dp"
        android:right="50dp"
        android:gravity="top|right">
        <shape android:shape="oval">
            <stroke
                android:width="1dp"
                android:color="@color/hero_divider" />
        </shape>
    </item>
</layer-list>
```

**`app/src/main/res/drawable/bg_chip.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/chip_background" />
    <corners android:radius="12dp" />
</shape>
```

**`app/src/main/res/drawable/bg_tab.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_activated="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/surface" />
            <corners android:radius="9dp" />
        </shape>
    </item>

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@android:color/transparent" />
            <corners android:radius="9dp" />
        </shape>
    </item>
</selector>
```

**`app/src/main/res/drawable/ic_eye.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M2,12C4.7,7.8 7.7,6 12,6C16.3,6 19.3,7.8 22,12C19.3,16.2 16.3,18 12,18C7.7,18 4.7,16.2 2,12Z"
        android:strokeColor="#FFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.6" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M15,12A3,3 0,1 1,9 12A3,3 0,1 1,15 12"
        android:strokeColor="#FFFFFF"
        android:strokeWidth="1.6" />
</vector>
```

**`app/src/main/res/drawable/ic_eye_off.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M3,3L21,21M9.8,6.2C10.5,6.1 11.2,6 12,6C16.3,6 19.3,7.8 22,12C21.1,13.4 20.1,14.6 19,15.5M6.1,7.5C4.6,8.5 3.2,10 2,12C4.7,16.2 7.7,18 12,18C13.7,18 15.1,17.7 16.5,17.1M10,10C8.9,11.1 8.9,12.9 10,14C11.1,15.1 12.9,15.1 14,14"
        android:strokeColor="#FFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.6" />
</vector>
```

**`app/src/main/res/drawable/ic_transfer_in.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M12,3L12,14M8,10L12,14L16,10M4,14L4,19C4,20.1 4.9,21 6,21L18,21C19.1,21 20,20.1 20,19L20,14"
        android:strokeColor="#288777"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
</vector>
```

**`app/src/main/res/drawable/ic_transfer_out.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M12,15L12,4M8,8L12,4L16,8M4,14L4,19C4,20.1 4.9,21 6,21L18,21C19.1,21 20,20.1 20,19L20,14"
        android:strokeColor="#288777"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
</vector>
```

**`app/src/main/res/drawable/ic_plan.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M5,5L19,5C20.1,5 21,5.9 21,7L21,19C21,20.1 20.1,21 19,21L5,21C3.9,21 3,20.1 3,19L3,7C3,5.9 3.9,5 5,5ZM7,3L7,7M17,3L17,7M3,10L21,10M8,16L11,18L16,13"
        android:strokeColor="#288777"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.7" />
</vector>
```

**`app/src/main/res/drawable/ic_bill.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6,3L18,3C19.1,3 20,3.9 20,5L20,21L16,19L12,21L8,19L4,21L4,5C4,3.9 4.9,3 6,3ZM8,8L16,8M8,12L16,12M8,16L12,16"
        android:strokeColor="#288777"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.7" />
</vector>
```

**`app/src/main/res/layout/activity_main.xml`**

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
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="20dp"
            android:paddingTop="18dp"
            android:paddingEnd="20dp"
            android:paddingBottom="28dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="64dp">

                <TextView
                    android:id="@+id/pageTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:fontFamily="sans-serif-medium"
                    android:text="我的资产"
                    android:textColor="@color/text_primary"
                    android:textSize="26sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:letterSpacing="0.08"
                    android:text="让每一份积累，都有回响"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/pageTitle" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="30dp"
                    android:background="@drawable/bg_chip"
                    android:backgroundTint="@color/accent_soft"
                    android:gravity="center"
                    android:paddingHorizontal="12dp"
                    android:text="●  稳步积累中"
                    android:textColor="@color/accent_dark"
                    android:textSize="10sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:background="@drawable/bg_hero"
                android:orientation="vertical"
                android:padding="22dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="44dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="总资产（元）"
                        android:textColor="@color/hero_muted"
                        android:textSize="13sp" />

                    <ImageButton
                        android:id="@+id/privacyButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:layout_marginStart="2dp"
                        android:background="?android:attr/selectableItemBackgroundBorderless"
                        android:contentDescription="隐藏资产金额"
                        android:padding="12dp"
                        android:src="@drawable/ic_eye" />

                    <Space
                        android:layout_width="0dp"
                        android:layout_height="1dp"
                        android:layout_weight="1" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:letterSpacing="0.16"
                        android:text="ZHIYING"
                        android:textColor="@color/hero_muted"
                        android:textSize="10sp" />
                </LinearLayout>

                <TextView
                    android:id="@+id/totalAssets"
                    android:layout_width="match_parent"
                    android:layout_height="52dp"
                    android:autoSizeMaxTextSize="38sp"
                    android:autoSizeMinTextSize="24sp"
                    android:autoSizeTextType="uniform"
                    android:fontFamily="sans-serif-medium"
                    android:gravity="center_vertical"
                    android:maxLines="1"
                    android:textColor="@color/surface"
                    tools:text="286,580.68" />

                <TextView
                    android:id="@+id/assetUpdate"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:text="资产已更新 · 演示数据"
                    android:textColor="@color/hero_muted"
                    android:textSize="10sp" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="20dp"
                    android:layout_marginBottom="18dp"
                    android:background="@color/hero_divider" />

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
                            android:textColor="@color/hero_muted"
                            android:textSize="11sp" />

                        <TextView
                            android:id="@+id/yesterdayProfit"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:fontFamily="sans-serif-medium"
                            android:textColor="@color/profit_up_on_dark"
                            android:textSize="22sp"
                            tools:text="+186.42" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical"
                        android:paddingStart="16dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="累计收益率"
                            android:textColor="@color/hero_muted"
                            android:textSize="11sp" />

                        <TextView
                            android:id="@+id/totalReturn"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:fontFamily="sans-serif-medium"
                            android:textColor="@color/profit_up_on_dark"
                            android:textSize="22sp"
                            tools:text="+5.12%" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <LinearLayout
                    android:id="@+id/actionTransferIn"
                    android:layout_width="0dp"
                    android:layout_height="88dp"
                    android:layout_weight="1"
                    android:background="?android:attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="48dp"
                        android:layout_height="48dp"
                        android:background="@drawable/bg_chip"
                        android:backgroundTint="@color/accent_soft"
                        android:importantForAccessibility="no"
                        android:padding="12dp"
                        android:src="@drawable/ic_transfer_in" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="9dp"
                        android:text="转入"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionTransferOut"
                    android:layout_width="0dp"
                    android:layout_height="88dp"
                    android:layout_weight="1"
                    android:background="?android:attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="48dp"
                        android:layout_height="48dp"
                        android:background="@drawable/bg_chip"
                        android:backgroundTint="@color/accent_soft"
                        android:importantForAccessibility="no"
                        android:padding="12dp"
                        android:src="@drawable/ic_transfer_out" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="9dp"
                        android:text="转出"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionPlan"
                    android:layout_width="0dp"
                    android:layout_height="88dp"
                    android:layout_weight="1"
                    android:background="?android:attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="48dp"
                        android:layout_height="48dp"
                        android:background="@drawable/bg_chip"
                        android:backgroundTint="@color/accent_soft"
                        android:importantForAccessibility="no"
                        android:padding="12dp"
                        android:src="@drawable/ic_plan" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="9dp"
                        android:text="定投计划"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionBill"
                    android:layout_width="0dp"
                    android:layout_height="88dp"
                    android:layout_weight="1"
                    android:background="?android:attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="48dp"
                        android:layout_height="48dp"
                        android:background="@drawable/bg_chip"
                        android:backgroundTint="@color/accent_soft"
                        android:importantForAccessibility="no"
                        android:padding="12dp"
                        android:src="@drawable/ic_bill" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="9dp"
                        android:text="收益账单"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="20dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="48dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:fontFamily="sans-serif-medium"
                        android:text="收益走势"
                        android:textColor="@color/text_primary"
                        android:textSize="17sp" />

                    <LinearLayout
                        android:layout_width="126dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_chip"
                        android:backgroundTint="@color/tab_track"
                        android:orientation="horizontal"
                        android:padding="4dp">

                        <TextView
                            android:id="@+id/tabWeek"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_tab"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="近7日"
                            android:textColor="@color/accent"
                            android:textSize="11sp" />

                        <TextView
                            android:id="@+id/tabMonth"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_tab"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="近1月"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp" />
                    </LinearLayout>
                </LinearLayout>

                <TextView
                    android:id="@+id/periodCaption"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp"
                    tools:text="近7日收益（元）" />

                <TextView
                    android:id="@+id/periodProfit"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:fontFamily="sans-serif-medium"
                    android:textColor="@color/profit_up"
                    android:textSize="27sp"
                    tools:text="+1,047.36" />

                <com.example.wealthdashboard.ProfitChartView
                    android:id="@+id/profitChart"
                    android:layout_width="match_parent"
                    android:layout_height="190dp"
                    android:layout_marginTop="8dp" />

                <TextView
                    android:id="@+id/chartHint"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="每日收益 · 点击曲线查看当日数值"
                    android:textColor="@color/text_tertiary"
                    android:textSize="10sp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="20dp">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:fontFamily="sans-serif-medium"
                    android:text="资产分布"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="170dp"
                    android:layout_marginTop="12dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <com.example.wealthdashboard.AssetDonutView
                        android:id="@+id/assetDonut"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="16dp"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/cashLegend"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:paddingVertical="10dp"
                            android:textColor="@color/cash"
                            android:textSize="12sp"
                            tools:text="●  现金    20.0%" />

                        <TextView
                            android:id="@+id/fixedLegend"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:paddingVertical="10dp"
                            android:textColor="@color/fixed_income"
                            android:textSize="12sp"
                            tools:text="●  固收    55.0%" />

                        <TextView
                            android:id="@+id/equityLegend"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:paddingVertical="10dp"
                            android:textColor="@color/equity"
                            android:textSize="12sp"
                            tools:text="●  权益    25.0%" />
                    </LinearLayout>
                </LinearLayout>

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="分散配置，让长期积累更从容"
                    android:textColor="@color/text_tertiary"
                    android:textSize="10sp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/holdingsTitle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:fontFamily="sans-serif-medium"
                    android:text="我的持仓"
                    android:textColor="@color/text_primary"
                    android:textSize="19sp" />

                <TextView
                    android:id="@+id/sortProfit"
                    android:layout_width="66dp"
                    android:layout_height="48dp"
                    android:background="?android:attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:text="收益 ↓"
                    android:textColor="@color/accent"
                    android:textSize="12sp" />

                <TextView
                    android:id="@+id/sortAmount"
                    android:layout_width="66dp"
                    android:layout_height="48dp"
                    android:background="?android:attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:text="金额"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/holdingsContainer"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                tools:listitem="@layout/item_holding" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:gravity="center"
                android:lineSpacingExtra="4dp"
                android:text="以上均为模拟数据，仅用于界面与交互演示\n投资有风险，选择需谨慎"
                android:textColor="@color/text_tertiary"
                android:textSize="10sp" />
        </LinearLayout>
    </ScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/res/layout/item_holding.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginTop="10dp"
    android:background="@drawable/bg_card"
    android:orientation="vertical"
    android:padding="18dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <View
            android:id="@+id/categoryMark"
            android:layout_width="4dp"
            android:layout_height="20dp"
            android:background="@drawable/bg_chip"
            android:backgroundTint="@color/fixed_income" />

        <TextView
            android:id="@+id/productName"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="9dp"
            android:layout_weight="1"
            android:fontFamily="sans-serif-medium"
            android:textColor="@color/text_primary"
            android:textSize="15sp"
            tools:text="稳盈 · 纯债优选" />

        <TextView
            android:id="@+id/riskTag"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:background="@drawable/bg_chip"
            android:backgroundTint="@color/risk_low_background"
            android:paddingHorizontal="7dp"
            android:paddingVertical="4dp"
            android:textColor="@color/risk_low_text"
            android:textSize="10sp"
            tools:text="R2 中低风险" />
    </LinearLayout>

    <TextView
        android:id="@+id/productSubtitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="7dp"
        android:layout_marginStart="13dp"
        android:textColor="@color/text_secondary"
        android:textSize="10sp"
        tools:text="债券基金 · 持有180天" />

    <View
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:layout_marginTop="16dp"
        android:layout_marginBottom="14dp"
        android:background="@color/divider" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:baselineAligned="false"
        android:orientation="horizontal">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1.2"
            android:orientation="vertical">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="持有金额（元）"
                android:textColor="@color/text_secondary"
                android:textSize="10sp" />

            <TextView
                android:id="@+id/holdingAmount"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="7dp"
                android:fontFamily="sans-serif-medium"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                tools:text="86,420.00" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="end"
            android:orientation="vertical">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="最新日收益 / 日收益率"
                android:textColor="@color/text_secondary"
                android:textSize="10sp" />

            <TextView
                android:id="@+id/dailyProfit"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="7dp"
                android:fontFamily="sans-serif-medium"
                android:textColor="@color/profit_up"
                android:textSize="18sp"
                tools:text="+48.62" />

            <TextView
                android:id="@+id/dailyRate"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="3dp"
                android:textColor="@color/profit_up"
                android:textSize="10sp"
                tools:text="+0.056%" />
        </LinearLayout>
    </LinearLayout>
</LinearLayout>
```

**`app/src/main/java/com/example/wealthdashboard/ProfitChartView.kt`**

```kotlin
package com.example.wealthdashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class ProfitChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Point(
        val label: String,
        val value: Double
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePath = Path()
    private val fillPath = Path()
    private val plot = RectF()

    private val accent = context.getColor(R.color.accent)
    private val muted = context.getColor(R.color.text_tertiary)
    private val grid = context.getColor(R.color.divider)
    private val amountFormat = DecimalFormat("#,##0.00")
    private val axisFormat = DecimalFormat("0")

    private var points: List<Point> = emptyList()
    private var selectedIndex = -1
    private var privateMode = false

    private var minimum = 0.0
    private var maximum = 1.0

    var onPointSelected: ((Point) -> Unit)? = null

    init {
        isClickable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES

        if (isInEditMode) {
            points = listOf(
                Point("06/12", 86.0),
                Point("06/13", 138.0),
                Point("06/14", 112.0),
                Point("06/15", 162.0),
                Point("06/16", 149.0),
                Point("06/17", 213.0),
                Point("06/18", 186.42)
            )
        }

        updateDescription()
    }

    fun setData(data: List<Point>) {
        points = data.toList()
        selectedIndex = -1
        updateDescription()
        invalidate()
    }

    fun setPrivateMode(enabled: Boolean) {
        privateMode = enabled
        updateDescription()
        invalidate()
    }

    private fun updateDescription() {
        contentDescription = if (privateMode) {
            "每日收益走势图，金额已隐藏"
        } else {
            "每日收益走势图，共${points.size}个数据点，点击查看对应日期收益"
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (width <= 0 || height <= 0) return

        plot.set(
            dp(3f),
            dp(18f),
            width.toFloat() - dp(45f),
            height.toFloat() - dp(30f)
        )

        if (plot.width() <= 0f || plot.height() <= 0f) return

        if (points.isEmpty()) {
            paint.style = Paint.Style.FILL
            paint.color = muted
            paint.textSize = sp(12f)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("暂无收益数据", width / 2f, height / 2f, paint)
            return
        }

        val rawMin = min(0.0, points.minOf { it.value })
        val rawMax = max(0.0, points.maxOf { it.value })
        val range = max(rawMax - rawMin, 1.0)
        minimum = rawMin - range * 0.12
        maximum = rawMax + range * 0.16

        drawGrid(canvas)
        drawCurve(canvas)
        drawDateLabels(canvas)

        val active = if (selectedIndex in points.indices) {
            selectedIndex
        } else {
            points.lastIndex
        }

        drawMarker(canvas, active, selectedIndex in points.indices)
    }

    private fun drawGrid(canvas: Canvas) {
        paint.shader = null
        paint.strokeWidth = dp(1f)
        paint.style = Paint.Style.STROKE
        paint.color = grid

        for (index in 0..3) {
            val y = plot.top + plot.height() * index / 3f
            canvas.drawLine(plot.left, y, plot.right, y, paint)

            val value = maximum - (maximum - minimum) * index / 3.0
            paint.style = Paint.Style.FILL
            paint.color = muted
            paint.textSize = sp(9f)
            paint.textAlign = Paint.Align.LEFT

            canvas.drawText(
                if (privateMode) "**" else axisFormat.format(value),
                plot.right + dp(8f),
                y + dp(3f),
                paint
            )

            paint.style = Paint.Style.STROKE
            paint.color = grid
        }
    }

    private fun drawCurve(canvas: Canvas) {
        linePath.reset()
        linePath.moveTo(xAt(0), yAt(points.first().value))

        for (index in 1 until points.size) {
            val previousX = xAt(index - 1)
            val previousY = yAt(points[index - 1].value)
            val currentX = xAt(index)
            val currentY = yAt(points[index].value)
            val middleX = (previousX + currentX) / 2f

            linePath.cubicTo(
                middleX,
                previousY,
                middleX,
                currentY,
                currentX,
                currentY
            )
        }

        fillPath.set(linePath)
        fillPath.lineTo(xAt(points.lastIndex), plot.bottom)
        fillPath.lineTo(xAt(0), plot.bottom)
        fillPath.close()

        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f,
            plot.top,
            0f,
            plot.bottom,
            Color.argb(65, 40, 135, 119),
            Color.argb(0, 40, 135, 119),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(fillPath, paint)

        paint.shader = null
        paint.color = accent
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(2.4f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(linePath, paint)
        paint.style = Paint.Style.FILL
    }

    private fun drawDateLabels(canvas: Canvas) {
        val indices = listOf(
            0,
            points.lastIndex / 2,
            points.lastIndex
        ).distinct()

        paint.color = muted
        paint.textSize = sp(9f)
        paint.style = Paint.Style.FILL

        indices.forEach { index ->
            paint.textAlign = when (index) {
                0 -> Paint.Align.LEFT
                points.lastIndex -> Paint.Align.RIGHT
                else -> Paint.Align.CENTER
            }

            canvas.drawText(
                points[index].label,
                xAt(index),
                height - dp(8f),
                paint
            )
        }
    }

    private fun drawMarker(
        canvas: Canvas,
        index: Int,
        showTooltip: Boolean
    ) {
        val x = xAt(index)
        val y = yAt(points[index].value)

        if (showTooltip) {
            paint.color = Color.argb(70, 40, 135, 119)
            paint.strokeWidth = dp(1f)
            canvas.drawLine(x, plot.top, x, plot.bottom, paint)
        }

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(5f), paint)
        paint.color = accent
        canvas.drawCircle(x, y, dp(3f), paint)

        if (!showTooltip) return

        val point = points[index]
        val value = if (privateMode) {
            "****"
        } else {
            val sign = if (point.value > 0) "+" else ""
            sign + amountFormat.format(point.value)
        }

        val text = "${point.label}  $value"
        paint.textSize = sp(10f)
        paint.textAlign = Paint.Align.LEFT

        val bubbleWidth = paint.measureText(text) + dp(18f)
        val bubbleHeight = dp(27f)
        val left = (x - bubbleWidth / 2f).coerceIn(
            0f,
            max(0f, width.toFloat() - bubbleWidth)
        )
        val top = max(dp(1f), y - bubbleHeight - dp(12f))

        paint.color = context.getColor(R.color.hero_start)
        canvas.drawRoundRect(
            left,
            top,
            left + bubbleWidth,
            top + bubbleHeight,
            dp(7f),
            dp(7f),
            paint
        )

        paint.color = Color.WHITE
        val baseline = top + bubbleHeight / 2f -
            (paint.ascent() + paint.descent()) / 2f

        canvas.drawText(text, left + dp(9f), baseline, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (points.isEmpty() || plot.width() <= 0f) return false

        return when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> true

            MotionEvent.ACTION_UP -> {
                if (event.x >= plot.left - dp(12f) &&
                    event.x <= plot.right + dp(12f) &&
                    event.y >= 0f &&
                    event.y <= height.toFloat()
                ) {
                    val fraction = (
                        (event.x - plot.left) / plot.width()
                    ).coerceIn(0f, 1f)

                    selectedIndex = (
                        fraction * points.lastIndex
                    ).roundToInt()

                    onPointSelected?.invoke(points[selectedIndex])
                    invalidate()
                    performClick()
                }
                true
            }

            MotionEvent.ACTION_CANCEL -> true
            else -> true
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun xAt(index: Int): Float {
        return if (points.size <= 1) {
            plot.centerX()
        } else {
            plot.left + plot.width() * index / points.lastIndex
        }
    }

    private fun yAt(value: Double): Float {
        val range = maximum - minimum
        if (abs(range) < 0.000001) return plot.centerY()

        return plot.bottom -
            ((value - minimum) / range * plot.height()).toFloat()
    }

    private fun dp(value: Float): Float =
        value * resources.displayMetrics.density

    private fun sp(value: Float): Float =
        value * resources.displayMetrics.scaledDensity
}
```

**`app/src/main/java/com/example/wealthdashboard/AssetDonutView.kt`**

```kotlin
package com.example.wealthdashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import java.util.Locale
import kotlin.math.min

class AssetDonutView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arcBounds = RectF()

    private val colors = intArrayOf(
        context.getColor(R.color.cash),
        context.getColor(R.color.fixed_income),
        context.getColor(R.color.equity)
    )

    private var values = doubleArrayOf(0.0, 0.0, 0.0)

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES

        if (isInEditMode) {
            values = doubleArrayOf(20.0, 55.0, 25.0)
        }

        updateDescription()
    }

    fun setValues(cash: Double, fixedIncome: Double, equity: Double) {
        values = doubleArrayOf(
            cash.coerceAtLeast(0.0),
            fixedIncome.coerceAtLeast(0.0),
            equity.coerceAtLeast(0.0)
        )
        updateDescription()
        invalidate()
    }

    private fun updateDescription() {
        val total = values.sum()

        contentDescription = if (total <= 0.0) {
            "资产分布，暂无资产"
        } else {
            String.format(
                Locale.CHINA,
                "资产分布，现金百分之%.1f，固收百分之%.1f，权益百分之%.1f",
                values[0] / total * 100.0,
                values[1] / total * 100.0,
                values[2] / total * 100.0
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val contentWidth = width - paddingLeft - paddingRight
        val contentHeight = height - paddingTop - paddingBottom
        val size = min(contentWidth, contentHeight).toFloat()

        if (size <= 0f) return

        val centerX = paddingLeft + contentWidth / 2f
        val centerY = paddingTop + contentHeight / 2f
        val strokeWidth = dp(16f).coerceAtMost(size / 5f)
        val radius = size / 2f - strokeWidth / 2f - dp(5f)

        if (radius <= 0f) return

        arcBounds.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidth
        paint.strokeCap = Paint.Cap.BUTT
        paint.color = context.getColor(R.color.tab_track)
        canvas.drawOval(arcBounds, paint)

        val total = values.sum()

        if (total > 0.0) {
            var startAngle = -90f
            val nonZeroCount = values.count { it > 0.0 }

            values.forEachIndexed { index, value ->
                if (value > 0.0) {
                    val sweep = (value / total * 360.0).toFloat()
                    val gap = if (nonZeroCount > 1) {
                        min(3.5f, sweep * 0.18f)
                    } else {
                        0f
                    }

                    paint.color = colors[index]

                    canvas.drawArc(
                        arcBounds,
                        startAngle + gap / 2f,
                        sweep - gap,
                        false,
                        paint
                    )

                    startAngle += sweep
                }
            }
        }

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.color = context.getColor(R.color.text_primary)
        paint.textSize = sp(23f)
        paint.isFakeBoldText = true

        canvas.drawText(
            if (total > 0.0) "100%" else "0%",
            centerX,
            centerY + dp(2f),
            paint
        )

        paint.isFakeBoldText = false
        paint.textSize = sp(10f)
        paint.color = context.getColor(R.color.text_secondary)

        canvas.drawText(
            "资产配置",
            centerX,
            centerY + dp(23f),
            paint
        )
    }

    private fun dp(value: Float): Float =
        value * resources.displayMetrics.density

    private fun sp(value: Float): Float =
        value * resources.displayMetrics.scaledDensity
}
```

**`app/src/main/java/com/example/wealthdashboard/MainActivity.kt`**

```kotlin
package com.example.wealthdashboard

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.example.wealthdashboard.databinding.ActivityMainBinding
import com.example.wealthdashboard.databinding.ItemHoldingBinding
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private enum class Category {
        CASH,
        FIXED_INCOME,
        EQUITY
    }

    private enum class SortField {
        PROFIT,
        AMOUNT
    }

    private data class Holding(
        val id: String,
        val name: String,
        val subtitle: String,
        val category: Category,
        val riskLevel: Int,
        var principalCents: Long,
        val cumulativeProfitCents: Long,
        val yesterdayProfitCents: Long
    ) {
        val amountCents: Long
            get() = principalCents + cumulativeProfitCents

        val previousAmountCents: Long
            get() = amountCents - yesterdayProfitCents

        val dailyRate: Double
            get() = if (previousAmountCents > 0L) {
                yesterdayProfitCents.toDouble() /
                    previousAmountCents.toDouble() * 100.0
            } else {
                0.0
            }
    }

    private val holdings = mutableListOf(
        Holding(
            id = "cash",
            name = "零钱宝 · 灵活现金",
            subtitle = "货币基金 · 灵活申赎",
            category = Category.CASH,
            riskLevel = 1,
            principalCents = 5_200_000L,
            cumulativeProfitCents = 68_068L,
            yesterdayProfitCents = 812L
        ),
        Holding(
            id = "bond",
            name = "稳盈 · 纯债优选",
            subtitle = "纯债基金 · 持有180天",
            category = Category.FIXED_INCOME,
            riskLevel = 2,
            principalCents = 8_300_000L,
            cumulativeProfitCents = 342_000L,
            yesterdayProfitCents = 4_862L
        ),
        Holding(
            id = "deposit",
            name = "安享 · 90天固收",
            subtitle = "固定收益 · 90天持有期",
            category = Category.FIXED_INCOME,
            riskLevel = 2,
            principalCents = 7_000_000L,
            cumulativeProfitCents = 218_000L,
            yesterdayProfitCents = 3_260L
        ),
        Holding(
            id = "equity",
            name = "远见 · 沪深300",
            subtitle = "指数基金 · 长期配置",
            category = Category.EQUITY,
            riskLevel = 4,
            principalCents = 6_800_000L,
            cumulativeProfitCents = 730_000L,
            yesterdayProfitCents = 9_708L
        )
    )

    private val moneyFormat = DecimalFormat("#,##0.00")
    private val percentFormat = DecimalFormat("0.00")
    private val dailyRateFormat = DecimalFormat("0.000")
    private val allocationFormat = DecimalFormat("0.0")

    private var hidden = false
    private var monthSelected = false
    private var sortField = SortField.PROFIT
    private var descending = true
    private var planAmountCents = 50_000L

    private var fullHistory: List<ProfitChartView.Point> = emptyList()

    private val totalAssetsCents: Long
        get() = holdings.sumOf { it.amountCents }

    private val totalPrincipalCents: Long
        get() = holdings.sumOf { it.principalCents }

    private val cumulativeProfitCents: Long
        get() = holdings.sumOf { it.cumulativeProfitCents }

    private val yesterdayProfitCents: Long
        get() = holdings.sumOf { it.yesterdayProfitCents }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureWindow()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        installInsets()

        restoreState(savedInstanceState)
        fullHistory = createMockHistory()
        bindActions()
        renderAll()
    }

    @Suppress("DEPRECATION")
    private fun configureWindow() {
        window.statusBarColor = getColor(R.color.page_background)
        window.navigationBarColor = getColor(R.color.page_background)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        if (android.os.Build.VERSION.SDK_INT >= 26) {
            window.decorView.systemUiVisibility =
                window.decorView.systemUiVisibility or
                    View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
    }

    private fun installInsets() {
        val initialLeft = binding.root.paddingLeft
        val initialTop = binding.root.paddingTop
        val initialRight = binding.root.paddingRight
        val initialBottom = binding.root.paddingBottom

        binding.root.setOnApplyWindowInsetsListener { view, insets ->
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                val bars = insets.getInsets(
                    android.view.WindowInsets.Type.systemBars() or
                        android.view.WindowInsets.Type.displayCutout()
                )
                view.setPadding(
                    initialLeft + bars.left,
                    initialTop + bars.top,
                    initialRight + bars.right,
                    initialBottom + bars.bottom
                )
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(
                    initialLeft + insets.systemWindowInsetLeft,
                    initialTop + insets.systemWindowInsetTop,
                    initialRight + insets.systemWindowInsetRight,
                    initialBottom + insets.systemWindowInsetBottom
                )
            }

            insets
        }

        binding.root.requestApplyInsets()
    }

    private fun restoreState(state: Bundle?) {
        if (state == null) return

        hidden = state.getBoolean("hidden", false)
        monthSelected = state.getBoolean("monthSelected", false)
        descending = state.getBoolean("descending", true)
        planAmountCents = state.getLong("planAmountCents", 50_000L)

        sortField = if (state.getString("sortField") == SortField.AMOUNT.name) {
            SortField.AMOUNT
        } else {
            SortField.PROFIT
        }

        state.getLongArray("principals")?.let { principals ->
            holdings.forEachIndexed { index, holding ->
                if (index < principals.size) {
                    holding.principalCents = principals[index]
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("hidden", hidden)
        outState.putBoolean("monthSelected", monthSelected)
        outState.putBoolean("descending", descending)
        outState.putString("sortField", sortField.name)
        outState.putLong("planAmountCents", planAmountCents)
        outState.putLongArray(
            "principals",
            holdings.map { it.principalCents }.toLongArray()
        )
        super.onSaveInstanceState(outState)
    }

    private fun bindActions() {
        binding.privacyButton.setOnClickListener {
            hidden = !hidden
            renderAll()
        }

        binding.tabWeek.setOnClickListener {
            monthSelected = false
            renderTrend()
        }

        binding.tabMonth.setOnClickListener {
            monthSelected = true
            renderTrend()
        }

        binding.sortProfit.setOnClickListener {
            selectSort(SortField.PROFIT)
        }

        binding.sortAmount.setOnClickListener {
            selectSort(SortField.AMOUNT)
        }

        binding.actionTransferIn.setOnClickListener {
            showTransferDialog(isTransferIn = true)
        }

        binding.actionTransferOut.setOnClickListener {
            showTransferDialog(isTransferIn = false)
        }

        binding.actionPlan.setOnClickListener {
            showPlanDialog()
        }

        binding.actionBill.setOnClickListener {
            showBillDialog()
        }

        binding.profitChart.onPointSelected = { point ->
            binding.chartHint.text = if (hidden) {
                "${point.label} · 当日收益已隐藏"
            } else {
                "${point.label} · 当日收益 ${signedMoney(point.value)} 元"
            }
        }
    }

    private fun renderAll() {
        renderSummary()
        renderTrend()
        renderAllocation()
        renderHoldings()
    }

    private fun renderSummary() {
        binding.totalAssets.text = maskedMoney(totalAssetsCents)
        binding.yesterdayProfit.text = if (hidden) {
            "****"
        } else {
            signedMoney(yesterdayProfitCents / 100.0)
        }

        val totalReturn = if (totalPrincipalCents > 0L) {
            cumulativeProfitCents.toDouble() /
                totalPrincipalCents.toDouble() * 100.0
        } else {
            0.0
        }

        binding.totalReturn.text = if (hidden) {
            "****"
        } else {
            signedPercent(totalReturn)
        }

        binding.yesterdayProfit.setTextColor(
            if (hidden) {
                getColor(R.color.hero_muted)
            } else {
                semanticColor(yesterdayProfitCents.toDouble(), onDark = true)
            }
        )

        binding.totalReturn.setTextColor(
            if (hidden) {
                getColor(R.color.hero_muted)
            } else {
                semanticColor(totalReturn, onDark = true)
            }
        )

        binding.privacyButton.setImageResource(
            if (hidden) R.drawable.ic_eye_off else R.drawable.ic_eye
        )

        binding.privacyButton.contentDescription =
            if (hidden) "显示资产金额" else "隐藏资产金额"

        binding.assetUpdate.text = "截至昨日 · 模拟持仓，转账即时更新"
    }

    private fun renderTrend() {
        binding.tabWeek.isActivated = !monthSelected
        binding.tabMonth.isActivated = monthSelected

        binding.tabWeek.setTextColor(
            getColor(
                if (!monthSelected) R.color.accent else R.color.text_secondary
            )
        )
        binding.tabMonth.setTextColor(
            getColor(
                if (monthSelected) R.color.accent else R.color.text_secondary
            )
        )

        val selected = if (monthSelected) {
            fullHistory
        } else {
            fullHistory.takeLast(7)
        }

        val periodProfit = selected.sumOf { it.value }

        binding.periodCaption.text =
            if (monthSelected) "近1月收益（元）" else "近7日收益（元）"

        binding.periodProfit.text =
            if (hidden) "****" else signedMoney(periodProfit)

        binding.periodProfit.setTextColor(
            if (hidden) {
                getColor(R.color.text_secondary)
            } else {
                semanticColor(periodProfit)
            }
        )

        binding.profitChart.setPrivateMode(hidden)
        binding.profitChart.setData(selected)

        binding.chartHint.text = if (hidden) {
            "每日收益 · 金额已隐藏"
        } else {
            "每日收益 · 点击曲线查看当日数值"
        }
    }

    private fun renderAllocation() {
        fun amount(category: Category): Double {
            return holdings
                .filter { it.category == category }
                .sumOf { it.amountCents }
                .toDouble()
        }

        val cash = amount(Category.CASH)
        val fixedIncome = amount(Category.FIXED_INCOME)
        val equity = amount(Category.EQUITY)
        val total = cash + fixedIncome + equity

        binding.assetDonut.setValues(cash, fixedIncome, equity)

        fun legend(name: String, value: Double): String {
            val percent = if (total > 0.0) value / total * 100.0 else 0.0
            return "●  $name   ${allocationFormat.format(percent)}%"
        }

        binding.cashLegend.text = legend("现金", cash)
        binding.fixedLegend.text = legend("固收", fixedIncome)
        binding.equityLegend.text = legend("权益", equity)
    }

    private fun selectSort(field: SortField) {
        if (sortField == field) {
            descending = !descending
        } else {
            sortField = field
            descending = true
        }

        renderHoldings()
    }

    private fun renderHoldings() {
        val arrow = if (descending) "↓" else "↑"

        binding.sortProfit.text =
            if (sortField == SortField.PROFIT) "收益 $arrow" else "收益"

        binding.sortAmount.text =
            if (sortField == SortField.AMOUNT) "金额 $arrow" else "金额"

        binding.sortProfit.setTextColor(
            getColor(
                if (sortField == SortField.PROFIT) {
                    R.color.accent
                } else {
                    R.color.text_secondary
                }
            )
        )

        binding.sortAmount.setTextColor(
            getColor(
                if (sortField == SortField.AMOUNT) {
                    R.color.accent
                } else {
                    R.color.text_secondary
                }
            )
        )

        binding.sortProfit.contentDescription =
            "按最新日收益金额排序，当前" +
                if (sortField == SortField.PROFIT) {
                    if (descending) "降序" else "升序"
                } else {
                    "未选中"
                }

        binding.sortAmount.contentDescription =
            "按持有金额排序，当前" +
                if (sortField == SortField.AMOUNT) {
                    if (descending) "降序" else "升序"
                } else {
                    "未选中"
                }

        binding.holdingsTitle.text = "我的持仓 · ${holdings.size}"
        binding.holdingsContainer.removeAllViews()

        val ordered = holdings.sortedBy {
            when (sortField) {
                SortField.PROFIT -> it.yesterdayProfitCents
                SortField.AMOUNT -> it.amountCents
            }
        }.let {
            if (descending) it.reversed() else it
        }

        ordered.forEach { holding ->
            val item = ItemHoldingBinding.inflate(
                layoutInflater,
                binding.holdingsContainer,
                false
            )

            item.productName.text = holding.name
            item.productSubtitle.text = holding.subtitle
            item.holdingAmount.text = maskedMoney(holding.amountCents)

            item.dailyProfit.text = if (hidden) {
                "****"
            } else {
                signedMoney(holding.yesterdayProfitCents / 100.0)
            }

            item.dailyRate.text = if (hidden) {
                "****"
            } else {
                signedPercent(holding.dailyRate, dailyRateFormat)
            }

            val profitColor = if (hidden) {
                getColor(R.color.text_secondary)
            } else {
                semanticColor(holding.yesterdayProfitCents.toDouble())
            }

            item.dailyProfit.setTextColor(profitColor)
            item.dailyRate.setTextColor(profitColor)

            val categoryColor = when (holding.category) {
                Category.CASH -> R.color.cash
                Category.FIXED_INCOME -> R.color.fixed_income
                Category.EQUITY -> R.color.equity
            }

            item.categoryMark.backgroundTintList =
                ColorStateList.valueOf(getColor(categoryColor))

            applyRiskTag(item.riskTag, holding.riskLevel)
            binding.holdingsContainer.addView(item.root)
        }
    }

    private fun applyRiskTag(view: TextView, level: Int) {
        val textColor: Int
        val backgroundColor: Int

        when (level) {
            1 -> {
                view.text = "R1 低风险"
                textColor = R.color.risk_low_text
                backgroundColor = R.color.risk_low_background
            }

            2 -> {
                view.text = "R2 中低风险"
                textColor = R.color.risk_low_text
                backgroundColor = R.color.risk_low_background
            }

            3 -> {
                view.text = "R3 中风险"
                textColor = R.color.risk_medium_text
                backgroundColor = R.color.risk_medium_background
            }

            else -> {
                view.text = "R4 中高风险"
                textColor = R.color.risk_high_text
                backgroundColor = R.color.risk_high_background
            }
        }

        view.setTextColor(getColor(textColor))
        view.backgroundTintList =
            ColorStateList.valueOf(getColor(backgroundColor))
    }

    private fun showTransferDialog(isTransferIn: Boolean) {
        if (hidden) {
            toast("请先点击眼睛图标显示资产，再进行模拟转账")
            return
        }

        val cash = holdings.first { it.category == Category.CASH }
        val input = createAmountInput("输入金额，最多两位小数")

        val available = cash.principalCents

        val description = if (isTransferIn) {
            "模拟转入零钱宝，增加现金本金与总资产。\n单次最多转入 1,000,000.00 元。"
        } else {
            "模拟转出零钱宝本金。\n可转出本金：${money(available)} 元。"
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (isTransferIn) "转入资产" else "转出资产")
            .setMessage(description)
            .setView(wrapInput(input))
            .setNegativeButton("取消", null)
            .setPositiveButton("确认", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val amount = parseAmountCents(input.text.toString())

                when {
                    amount == null || amount <= 0L -> {
                        input.error = "请输入大于 0 的有效金额，最多两位小数"
                    }

                    amount > 100_000_000L -> {
                        input.error = "单次操作金额不能超过 1,000,000.00 元"
                    }

                    !isTransferIn && amount > available -> {
                        input.error = "超过可转出本金"
                    }

                    else -> {
                        cash.principalCents +=
                            if (isTransferIn) amount else -amount

                        renderAll()
                        dialog.dismiss()

                        toast(
                            if (isTransferIn) {
                                "已模拟转入 ${money(amount)} 元"
                            } else {
                                "已模拟转出 ${money(amount)} 元"
                            }
                        )
                    }
                }
            }

            input.requestFocus()
            dialog.window?.setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
            )
        }

        dialog.show()
    }

    private fun showPlanDialog() {
        if (hidden) {
            toast("请先显示资产，再查看或修改定投金额")
            return
        }

        val input = createAmountInput("每周定投金额")
        input.setText(
            BigDecimal.valueOf(planAmountCents, 2).toPlainString()
        )

        val dialog = AlertDialog.Builder(this)
            .setTitle("定投计划")
            .setMessage(
                "产品：远见 · 沪深300\n" +
                    "频率：每周一\n" +
                    "当前每期金额：${money(planAmountCents)} 元\n\n" +
                    "保存后更新演示计划，本次不会扣减资产。"
            )
            .setView(wrapInput(input))
            .setNegativeButton("取消", null)
            .setPositiveButton("保存计划", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val amount = parseAmountCents(input.text.toString())

                if (amount == null ||
                    amount < 10_000L ||
                    amount > 1_000_000L
                ) {
                    input.error = "请输入 100.00 至 10,000.00 元"
                } else {
                    planAmountCents = amount
                    dialog.dismiss()
                    toast("已保存：每周一定投 ${money(amount)} 元")
                }
            }
        }

        dialog.show()
    }

    private fun showBillDialog() {
        if (hidden) {
            toast("请先显示资产，再查看收益账单")
            return
        }

        val yesterday = fullHistory.last().label

        val detail = buildString {
            append("昨日 $yesterday\n\n")

            holdings.sortedByDescending {
                it.yesterdayProfitCents
            }.forEach { holding ->
                append(holding.name)
                append("\n")
                append(signedMoney(holding.yesterdayProfitCents / 100.0))
                append(" 元 · ")
                append(signedPercent(holding.dailyRate, dailyRateFormat))
                append("\n\n")
            }

            append("昨日合计：")
            append(signedMoney(yesterdayProfitCents / 100.0))
            append(" 元\n")

            append("近7日合计：")
            append(signedMoney(fullHistory.takeLast(7).sumOf { it.value }))
            append(" 元\n")

            append("近1月合计：")
            append(signedMoney(fullHistory.sumOf { it.value }))
            append(" 元\n")

            append("持仓累计收益：")
            append(signedMoney(cumulativeProfitCents / 100.0))
            append(" 元\n\n")

            append("日收益率 = 当日收益 ÷ 前一日持有金额。\n")
            append("累计收益率 = 持仓累计收益 ÷ 当前投入本金。\n")
            append("今日模拟转账只调整本金，历史收益保持不变。")
        }

        AlertDialog.Builder(this)
            .setTitle("收益账单 · 演示")
            .setMessage(detail)
            .setPositiveButton("完成", null)
            .show()
    }

    private fun createMockHistory(): List<ProfitChartView.Point> {
        val dailyValues = doubleArrayOf(
            68.32,
            92.15,
            -38.46,
            116.20,
            83.64,
            145.72,
            98.36,
            124.55,
            -62.18,
            152.80,
            135.42,
            174.30,
            108.56,
            86.24,
            -45.60,
            132.76,
            165.84,
            119.35,
            188.62,
            143.90,
            156.48,
            -28.35,
            167.22,
            86.40,
            138.56,
            112.82,
            162.18,
            148.65,
            212.33,
            yesterdayProfitCents / 100.0
        )

        val formatter = SimpleDateFormat("MM/dd", Locale.CHINA)
        val date = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -dailyValues.size)
        }

        return dailyValues.map { value ->
            val point = ProfitChartView.Point(
                label = formatter.format(date.time),
                value = value
            )

            date.add(Calendar.DAY_OF_YEAR, 1)
            point
        }
    }

    private fun createAmountInput(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            inputType =
                InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
            textSize = 20f
            setTextColor(getColor(R.color.text_primary))
            setHintTextColor(getColor(R.color.text_tertiary))
            backgroundTintList =
                ColorStateList.valueOf(getColor(R.color.accent))
            setPadding(dp(4), dp(12), dp(4), dp(12))
        }
    }

    private fun wrapInput(input: EditText): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), dp(4))
            addView(
                input,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }

    private fun parseAmountCents(raw: String): Long? {
        val trimmed = raw.trim()

        if (!trimmed.matches(Regex("""\d{1,9}(\.\d{1,2})?"""))) {
            return null
        }

        return try {
            BigDecimal(trimmed)
                .setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2)
                .longValueExact()
        } catch (_: ArithmeticException) {
            null
        } catch (_: NumberFormatException) {
            null
        }
    }

    private fun money(cents: Long): String {
        return moneyFormat.format(BigDecimal.valueOf(cents, 2))
    }

    private fun maskedMoney(cents: Long): String {
        return if (hidden) "****" else money(cents)
    }

    private fun signedMoney(value: Double): String {
        return when {
            value > 0.0 -> "+${moneyFormat.format(value)}"
            value < 0.0 -> moneyFormat.format(value)
            else -> moneyFormat.format(0.0)
        }
    }

    private fun signedPercent(
        value: Double,
        formatter: DecimalFormat = percentFormat
    ): String {
        return when {
            value > 0.0 -> "+${formatter.format(value)}%"
            value < 0.0 -> "${formatter.format(value)}%"
            else -> "${formatter.format(0.0)}%"
        }
    }

    private fun semanticColor(
        value: Double,
        onDark: Boolean = false
    ): Int {
        return when {
            value > 0.0 -> getColor(
                if (onDark) {
                    R.color.profit_up_on_dark
                } else {
                    R.color.profit_up
                }
            )

            value < 0.0 -> getColor(
                if (onDark) {
                    R.color.profit_down_on_dark
                } else {
                    R.color.profit_down
                }
            )

            else -> getColor(
                if (onDark) {
                    R.color.hero_muted
                } else {
                    R.color.text_secondary
                }
            )
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density + 0.5f).toInt()
    }
}
```

这份实现使用整数“分”维护持仓与转账金额，避免金额累加时的浮点误差；转入转出后会同步刷新总资产、累计收益率、分布圆环和持仓排序。隐藏资产时，卡片、图表金额刻度、图表提示和持仓数值会一起脱敏；页面旋转后保留脱敏状态、周期、排序、模拟本金及定投金额。当前对话环境未实际运行 Gradle 构建，代码已提供完整工程配置与全部引用资源。