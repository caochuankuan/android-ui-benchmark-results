页面采用「奶油白底色 + 深松绿主色 + 橙色时间强调」的配色，让配送状态与预计送达时间成为视觉中心。顶部地图通过 Canvas 绘制街区、公园、水系和配送曲线，骑手位置会随倒计时缓慢推进，并用动态光晕表达实时配送感。下方使用统一圆角卡片组织订单进度、骑手信息和餐品费用，餐品缩略图采用本地矢量占位图，不依赖网络图片。交互包含费用展开收起、联系骑手、模拟打赏、倒计时及送达状态联动，并保存页面状态以支持屏幕旋转。

以下使用包名 `com.example.delivery`，基于 **Android XML + Kotlin + ViewBinding**，最低支持 Android 23。使用 Android Studio 创建普通 Android 工程后，按以下路径替换文件；需要 **JDK 17、Gradle 8.9、Android SDK 35**。

## 一、工程配置

### `settings.gradle.kts`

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

rootProject.name = "DeliveryTracking"
include(":app")
```

### 根目录 `build.gradle.kts`

```kotlin
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}
```

### `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

### `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.delivery"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.delivery"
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
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
}
```

### `app/src/main/AndroidManifest.xml`

无需定位、网络或电话权限；联系功能仅打开拨号界面。

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="false"
        android:label="食刻配送"
        android:supportsRtl="true"
        android:theme="@style/Theme.DeliveryTracking">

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

## 二、颜色与主题

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#F5F5EF</color>
    <color name="surface">#FFFFFF</color>
    <color name="surface_soft">#F7F8F3</color>

    <color name="primary">#24594B</color>
    <color name="primary_dark">#193E35</color>
    <color name="primary_light">#EAF2EB</color>

    <color name="accent">#D56D36</color>
    <color name="accent_light">#FFF0E3</color>

    <color name="text_primary">#24372F</color>
    <color name="text_secondary">#6E7C73</color>
    <color name="text_muted">#929C94</color>

    <color name="divider">#EEF0EA</color>
    <color name="progress_inactive">#E7EBE3</color>
    <color name="ripple">#2424594B</color>

    <color name="map_background">#E9EEE2</color>
    <color name="map_park">#D3E2C8</color>
    <color name="map_water">#C8DFDC</color>
    <color name="map_building">#DEE4D7</color>
    <color name="map_road">#FFFDF5</color>

    <color name="transparent">#00000000</color>
</resources>
```

### `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.DeliveryTracking" parent="android:style/Theme.Material.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowActionModeOverlay">true</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:statusBarColor">@color/page_background</item>
        <item name="android:navigationBarColor">@color/page_background</item>
        <item name="android:windowLightNavigationBar">true</item>
        <item name="android:windowBackground">@color/page_background</item>
        <item name="android:colorAccent">@color/primary</item>
        <item name="android:windowSoftInputMode">adjustResize</item>
    </style>

</resources>
```

## 三、Drawable 资源

### `app/src/main/res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/surface" />
    <corners android:radius="24dp" />

</shape>
```

### `app/src/main/res/drawable/bg_soft.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/surface_soft" />
    <corners android:radius="16dp" />

</shape>
```

### `app/src/main/res/drawable/bg_green_pill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/primary_light" />
    <corners android:radius="50dp" />

</shape>
```

### `app/src/main/res/drawable/bg_orange_pill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/accent_light" />
    <corners android:radius="50dp" />

</shape>
```

### `app/src/main/res/drawable/bg_button_primary.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#40FFFFFF">

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/primary" />
            <corners android:radius="14dp" />
        </shape>
    </item>

</ripple>
```

### `app/src/main/res/drawable/bg_button_secondary.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple">

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/primary_light" />
            <corners android:radius="14dp" />
        </shape>
    </item>

</ripple>
```

### `app/src/main/res/drawable/bg_circle_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple">

    <item>
        <shape android:shape="oval">
            <solid android:color="@color/surface" />
        </shape>
    </item>

</ripple>
```

### `app/src/main/res/drawable/bg_progress.xml`

通过 Kotlin 设置 `backgroundTintList`，复用同一形状显示不同进度状态。

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/progress_inactive" />
    <corners android:radius="4dp" />

</shape>
```

### `app/src/main/res/drawable/bg_avatar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">

    <gradient
        android:angle="270"
        android:startColor="#E6EECF"
        android:endColor="#C6D9AB" />

    <stroke
        android:width="2dp"
        android:color="#FFFFFF" />

</shape>
```

### `app/src/main/res/drawable/ic_back.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M14.5,5 L7.5,12 L14.5,19"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />

</vector>
```

### `app/src/main/res/drawable/ic_rider.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="56dp"
    android:height="56dp"
    android:viewportWidth="56"
    android:viewportHeight="56">

    <path
        android:fillColor="#24594B"
        android:pathData="M10,56 C11,40 18,34 28,34 C38,34 45,40 46,56 Z" />

    <path
        android:fillColor="#F4C9A7"
        android:pathData="M17,19 C17,10 39,10 39,19 L38,28 C37,35 32,38 28,38 C24,38 19,35 18,28 Z" />

    <path
        android:fillColor="#F0B84B"
        android:pathData="M13,21 C13,9 20,5 28,5 C36,5 43,9 43,21 Z" />

    <path
        android:fillColor="#24594B"
        android:pathData="M12,20 L44,20 L44,24 L12,24 Z" />

    <path
        android:fillColor="#24372F"
        android:pathData="M22,26 L24,26 L24,28 L22,28 Z M32,26 L34,26 L34,28 L32,28 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M25,32 Q28,34 31,32"
        android:strokeColor="#A76A4D"
        android:strokeLineCap="round"
        android:strokeWidth="1.5" />

    <path
        android:fillColor="#FFFFFF"
        android:pathData="M25,42 L31,42 L31,49 L25,49 Z" />

</vector>
```

### `app/src/main/res/drawable/ic_food_bowl.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="64dp"
    android:height="64dp"
    android:viewportWidth="64"
    android:viewportHeight="64">

    <path
        android:fillColor="#E8DDC6"
        android:pathData="M9,48 C9,44 55,44 55,48 C55,55 9,55 9,48 Z" />

    <path
        android:fillColor="#FDFBF1"
        android:pathData="M8,29 C10,17 54,17 56,29 L51,44 C47,54 17,54 13,44 Z" />

    <path
        android:fillColor="#A8BB70"
        android:pathData="M11,29 C12,16 25,12 32,19 C39,11 52,17 53,29 Z" />

    <path
        android:fillColor="#D38A48"
        android:pathData="M21,20 L39,18 Q46,20 44,27 L40,35 L23,34 Q17,27 21,20 Z" />

    <path
        android:fillColor="#EAA85D"
        android:pathData="M23,21 L37,20 L40,24 L25,26 Z M24,29 L40,27 L38,31 L26,33 Z" />

    <path
        android:fillColor="#D65E43"
        android:pathData="M13,26 C13,21 22,21 22,26 C22,32 13,32 13,26 Z M43,31 C43,26 52,26 52,31 C52,36 43,36 43,31 Z" />

    <path
        android:fillColor="#FFFFFF"
        android:pathData="M9,32 Q32,42 55,32 L51,44 C47,54 17,54 13,44 Z" />

    <path
        android:fillColor="#24594B"
        android:pathData="M26,41 Q32,45 38,41 L37,45 Q32,48 27,45 Z" />

</vector>
```

### `app/src/main/res/drawable/ic_food_salad.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="64dp"
    android:height="64dp"
    android:viewportWidth="64"
    android:viewportHeight="64">

    <path
        android:fillColor="#D9E5CD"
        android:pathData="M5,33 C5,7 59,7 59,33 C59,59 5,59 5,33 Z" />

    <path
        android:fillColor="#FFFFFF"
        android:pathData="M9,32 C9,11 55,11 55,32 C55,53 9,53 9,32 Z" />

    <path
        android:fillColor="#81A65E"
        android:pathData="M15,27 Q10,15 24,19 Q31,9 35,21 Q49,12 48,28 Q59,35 44,40 Q37,53 29,43 Q12,49 17,35 Q8,33 15,27 Z" />

    <path
        android:fillColor="#B8CB72"
        android:pathData="M24,20 Q41,20 42,31 Q31,29 25,41 Q17,29 24,20 Z" />

    <path
        android:fillColor="#DE7051"
        android:pathData="M15,29 C15,22 26,22 26,29 C26,36 15,36 15,29 Z M36,38 C36,31 47,31 47,38 C47,45 36,45 36,38 Z" />

    <path
        android:fillColor="#F6D579"
        android:pathData="M34,19 L42,23 L38,30 L30,26 Z M24,35 L30,38 L27,44 L21,41 Z" />

</vector>
```

### `app/src/main/res/drawable/ic_food_soup.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="64dp"
    android:height="64dp"
    android:viewportWidth="64"
    android:viewportHeight="64">

    <path
        android:fillColor="#E5D6BC"
        android:pathData="M8,47 C8,41 56,41 56,47 C56,56 8,56 8,47 Z" />

    <path
        android:fillColor="#FFFFFF"
        android:pathData="M9,27 L55,27 L51,44 Q32,59 13,44 Z" />

    <path
        android:fillColor="#E7BE65"
        android:pathData="M9,27 C9,13 55,13 55,27 C55,41 9,41 9,27 Z" />

    <path
        android:fillColor="#F7DC91"
        android:pathData="M14,26 C14,17 50,17 50,26 C50,35 14,35 14,26 Z" />

    <path
        android:fillColor="#71934F"
        android:pathData="M20,23 L26,25 L24,28 L18,26 Z M36,28 L42,25 L44,28 L38,31 Z M31,20 L35,21 L34,24 L30,23 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M24,13 Q20,9 24,5 M35,12 Q31,8 35,4"
        android:strokeColor="#B9B7A6"
        android:strokeLineCap="round"
        android:strokeWidth="2" />

</vector>
```

### `app/src/main/res/drawable/ic_food_drink.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="64dp"
    android:height="64dp"
    android:viewportWidth="64"
    android:viewportHeight="64">

    <path
        android:fillColor="#DBE3D0"
        android:pathData="M15,53 C15,48 49,48 49,53 C49,59 15,59 15,53 Z" />

    <path
        android:fillColor="#FFFFFF"
        android:pathData="M18,15 L46,15 L42,52 Q32,57 22,52 Z" />

    <path
        android:fillColor="#E7C875"
        android:pathData="M21,25 L43,25 L40,49 Q32,53 24,49 Z" />

    <path
        android:fillColor="#C2D47B"
        android:pathData="M25,36 C25,25 41,25 41,36 C41,47 25,47 25,36 Z" />

    <path
        android:fillColor="#F5E9A0"
        android:pathData="M28,36 C28,29 38,29 38,36 C38,43 28,43 28,36 Z" />

    <path
        android:fillColor="#24594B"
        android:pathData="M34,6 L38,6 L34,34 L31,34 Z" />

    <path
        android:fillColor="#EDF0E6"
        android:pathData="M17,14 L47,14 L47,19 L17,19 Z" />

</vector>
```

## 四、布局

### `app/src/main/res/layout/activity_main.xml`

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

    <ImageButton
        android:id="@+id/btnBack"
        android:layout_width="44dp"
        android:layout_height="44dp"
        android:layout_marginStart="20dp"
        android:layout_marginTop="8dp"
        android:background="@drawable/bg_circle_button"
        android:contentDescription="返回"
        android:padding="11dp"
        android:src="@drawable/ic_back"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvPageTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="订单追踪"
        android:textColor="@color/text_primary"
        android:textSize="18sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/btnBack"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="@id/btnBack" />

    <TextView
        android:id="@+id/btnHelp"
        android:layout_width="48dp"
        android:layout_height="44dp"
        android:layout_marginEnd="16dp"
        android:background="@drawable/bg_circle_button"
        android:clickable="true"
        android:focusable="true"
        android:gravity="center"
        android:text="帮助"
        android:textColor="@color/primary"
        android:textSize="13sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/btnBack" />

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="12dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:paddingBottom="24dp"
        android:scrollbars="none"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/btnBack">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="20dp"
            android:paddingEnd="20dp">

            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="280dp"
                android:background="@drawable/bg_card"
                android:clipToOutline="true">

                <com.example.delivery.DeliveryMapView
                    android:id="@+id/deliveryMap"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:contentDescription="配送地图，骑手正从青禾食堂前往你的收货地址"
                    tools:ignore="MissingClass" />

                <TextView
                    android:id="@+id/tvMapBadge"
                    android:layout_width="wrap_content"
                    android:layout_height="32dp"
                    android:layout_gravity="top|start"
                    android:layout_margin="16dp"
                    android:background="@drawable/bg_card"
                    android:gravity="center"
                    android:paddingStart="12dp"
                    android:paddingEnd="12dp"
                    android:text="●  实时配送"
                    android:textColor="@color/primary"
                    android:textSize="11sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tvMapDistance"
                    android:layout_width="wrap_content"
                    android:layout_height="32dp"
                    android:layout_gravity="bottom|start"
                    android:layout_margin="16dp"
                    android:background="@drawable/bg_card"
                    android:gravity="center"
                    android:paddingStart="12dp"
                    android:paddingEnd="12dp"
                    android:textColor="@color/text_primary"
                    android:textSize="11sp"
                    tools:text="距你 1.2 km · 正在赶来" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_gravity="bottom|end"
                    android:layout_margin="16dp"
                    android:text="配送示意地图"
                    android:textColor="@color/text_secondary"
                    android:textSize="10sp" />

            </FrameLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="20dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/tvStatus"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="骑手配送中"
                        android:textColor="@color/text_primary"
                        android:textSize="23sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tvStatusBadge"
                        android:layout_width="wrap_content"
                        android:layout_height="28dp"
                        android:background="@drawable/bg_green_pill"
                        android:gravity="center"
                        android:paddingStart="10dp"
                        android:paddingEnd="10dp"
                        android:text="准时送达保障"
                        android:textColor="@color/primary"
                        android:textSize="10sp" />

                </LinearLayout>

                <TextView
                    android:id="@+id/tvStatusDescription"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="你的美味正在路上，请留意骑手来电"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="20dp"
                    android:background="@drawable/bg_soft"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:padding="16dp">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/tvEtaLabel"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="预计送达"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp" />

                        <TextView
                            android:id="@+id/tvEta"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:fontFamily="sans-serif-medium"
                            android:textColor="@color/text_primary"
                            android:textSize="27sp"
                            tools:text="12:42" />

                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:gravity="end"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/tvCountdownLabel"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="距离美味到达还有"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp" />

                        <TextView
                            android:id="@+id/tvCountdown"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:fontFamily="sans-serif-medium"
                            android:textColor="@color/accent"
                            android:textSize="30sp"
                            tools:text="12:00" />

                    </LinearLayout>

                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="6dp"
                    android:layout_marginTop="22dp"
                    android:orientation="horizontal">

                    <View
                        android:id="@+id/progressOrder"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_marginEnd="5dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress"
                        android:backgroundTint="@color/primary" />

                    <View
                        android:id="@+id/progressPrepare"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_marginEnd="5dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress"
                        android:backgroundTint="@color/primary" />

                    <View
                        android:id="@+id/progressDeliver"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_marginEnd="5dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress"
                        android:backgroundTint="@color/accent" />

                    <View
                        android:id="@+id/progressComplete"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress" />

                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/labelOrder"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:text="已下单"
                        android:textColor="@color/primary"
                        android:textSize="11sp" />

                    <TextView
                        android:id="@+id/labelPrepare"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:text="商家备餐"
                        android:textColor="@color/primary"
                        android:textSize="11sp" />

                    <TextView
                        android:id="@+id/labelDeliver"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:text="配送中"
                        android:textColor="@color/accent"
                        android:textSize="11sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/labelComplete"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:text="已送达"
                        android:textColor="@color/text_muted"
                        android:textSize="11sp" />

                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="20dp"
                    android:background="@color/divider" />

                <TextView
                    android:id="@+id/tvAddress"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:lineSpacingExtra="4dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    tools:text="送至 · 云栖花园 3 栋 1202\n林女士 · 138****8026" />

            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="20dp">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content">

                    <ImageView
                        android:id="@+id/ivRider"
                        android:layout_width="56dp"
                        android:layout_height="56dp"
                        android:background="@drawable/bg_avatar"
                        android:contentDescription="骑手头像"
                        android:padding="3dp"
                        android:src="@drawable/ic_rider"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:id="@+id/tvRiderName"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="12dp"
                        android:layout_marginTop="3dp"
                        android:textColor="@color/text_primary"
                        android:textSize="17sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toEndOf="@id/ivRider"
                        app:layout_constraintTop_toTopOf="@id/ivRider"
                        tools:text="陈师傅" />

                    <TextView
                        android:id="@+id/tvRiderRating"
                        android:layout_width="wrap_content"
                        android:layout_height="23dp"
                        android:layout_marginTop="6dp"
                        android:background="@drawable/bg_orange_pill"
                        android:gravity="center"
                        android:paddingStart="8dp"
                        android:paddingEnd="8dp"
                        android:textColor="@color/accent"
                        android:textSize="10sp"
                        app:layout_constraintStart_toStartOf="@id/tvRiderName"
                        app:layout_constraintTop_toBottomOf="@id/tvRiderName"
                        tools:text="★ 4.9 · 优质骑手" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <TextView
                    android:id="@+id/tvRiderMessage"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:background="@drawable/bg_soft"
                    android:lineSpacingExtra="3dp"
                    android:padding="12dp"
                    android:text="“已取到你的餐品，我会尽快送达。”"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="48dp"
                    android:layout_marginTop="16dp"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/btnContact"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_marginEnd="12dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_button_primary"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="联系骑手"
                        android:textColor="@color/surface"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/btnTip"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_button_secondary"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="打赏骑手"
                        android:textColor="@color/primary"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                </LinearLayout>

            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="20dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="这单的美味"
                    android:textColor="@color/text_muted"
                    android:textSize="11sp" />

                <TextView
                    android:id="@+id/tvStoreName"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    tools:text="青禾食堂 · 西湖店" />

                <TextView
                    android:id="@+id/tvItemCount"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp"
                    tools:text="4 道餐品 · 共 5 件" />

                <LinearLayout
                    android:id="@+id/foodContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:orientation="vertical"
                    tools:layout_height="304dp" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="12dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="配送费"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvDeliveryFee"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        tools:text="¥4.00" />

                </LinearLayout>

                <LinearLayout
                    android:id="@+id/feeDetails"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:orientation="vertical"
                    android:visibility="gone"
                    tools:visibility="visible">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="餐品小计"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tvFoodSubtotal"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/text_primary"
                            android:textSize="12sp"
                            tools:text="¥82.00" />

                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="包装费"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tvPackingFee"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/text_primary"
                            android:textSize="12sp"
                            tools:text="¥3.00" />

                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="店铺优惠"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tvDiscount"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/accent"
                            android:textSize="12sp"
                            tools:text="−¥9.00" />

                    </LinearLayout>

                </LinearLayout>

                <TextView
                    android:id="@+id/btnFeeToggle"
                    android:layout_width="match_parent"
                    android:layout_height="48dp"
                    android:layout_marginTop="8dp"
                    android:background="@drawable/bg_button_secondary"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:text="展开费用明细  ⌄"
                    android:textColor="@color/primary"
                    android:textSize="12sp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="18dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/tvSavings"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:textColor="@color/accent"
                        android:textSize="11sp"
                        tools:text="本单已优惠 ¥9.00" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="8dp"
                        android:text="实付"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvTotal"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif-medium"
                        android:textColor="@color/text_primary"
                        android:textSize="26sp"
                        tools:text="¥80.00" />

                </LinearLayout>

                <TextView
                    android:id="@+id/tvTipSummary"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:gravity="end"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp"
                    android:visibility="gone"
                    tools:text="另已打赏骑手 ¥5.00"
                    tools:visibility="visible" />

            </LinearLayout>

            <TextView
                android:id="@+id/tvOrderNumber"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                android:gravity="center"
                android:textColor="@color/text_muted"
                android:textSize="10sp"
                tools:text="订单编号 QH202506180028" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:gravity="center"
                android:text="认真做好每一餐，温暖你的每一天"
                android:textColor="@color/text_muted"
                android:textSize="10sp" />

        </LinearLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/item_food.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:minHeight="76dp"
    android:paddingTop="8dp"
    android:paddingBottom="8dp">

    <ImageView
        android:id="@+id/ivFood"
        android:layout_width="60dp"
        android:layout_height="60dp"
        android:background="@drawable/bg_soft"
        android:importantForAccessibility="no"
        android:padding="3dp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:src="@drawable/ic_food_bowl" />

    <TextView
        android:id="@+id/tvFoodName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="8dp"
        android:layout_marginTop="3dp"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvFoodPrice"
        app:layout_constraintStart_toEndOf="@id/ivFood"
        app:layout_constraintTop_toTopOf="@id/ivFood"
        tools:text="照烧鸡腿饭" />

    <TextView
        android:id="@+id/tvFoodSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:layout_marginEnd="8dp"
        android:textColor="@color/text_secondary"
        android:textSize="11sp"
        app:layout_constraintEnd_toStartOf="@id/tvFoodPrice"
        app:layout_constraintStart_toStartOf="@id/tvFoodName"
        app:layout_constraintTop_toBottomOf="@id/tvFoodName"
        tools:text="标准份 · 少酱" />

    <TextView
        android:id="@+id/tvFoodPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/ivFood"
        tools:text="¥32.00" />

    <TextView
        android:id="@+id/tvFoodQuantity"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:textColor="@color/text_muted"
        android:textSize="11sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvFoodPrice"
        tools:text="×1" />

    <View
        android:layout_width="0dp"
        android:layout_height="1dp"
        android:layout_marginTop="10dp"
        android:background="@android:color/transparent"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvFoodSpec" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

## 五、Canvas 配送地图

地图采用固定设计坐标并适配容器尺寸；配送路径由两段三次贝塞尔曲线构成。已走路径为浅绿色虚线，剩余路径为松绿色实线，骑手标记通过 `PathMeasure` 获取曲线上的当前位置。

### `app/src/main/java/com/example/delivery/DeliveryMapView.kt`

```kotlin
package com.example.delivery

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import kotlin.math.min

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val routePath = Path()
    private val traveledPath = Path()
    private val remainingPath = Path()
    private val routeMeasure = PathMeasure()
    private val riderPosition = FloatArray(2)

    private val primary = ContextCompat.getColor(context, R.color.primary)
    private val secondary = ContextCompat.getColor(context, R.color.text_secondary)
    private val park = ContextCompat.getColor(context, R.color.map_park)
    private val water = ContextCompat.getColor(context, R.color.map_water)
    private val building = ContextCompat.getColor(context, R.color.map_building)
    private val road = ContextCompat.getColor(context, R.color.map_road)

    private val mapGradient = LinearGradient(
        0f,
        0f,
        360f,
        280f,
        intArrayOf(
            Color.rgb(238, 241, 229),
            Color.rgb(225, 233, 217)
        ),
        null,
        Shader.TileMode.CLAMP
    )

    private val riderDrawable =
        ContextCompat.getDrawable(context, R.drawable.ic_rider)?.mutate()

    private val blocks = arrayOf(
        RectF(15f, 62f, 66f, 93f),
        RectF(88f, 60f, 143f, 91f),
        RectF(164f, 58f, 210f, 91f),
        RectF(17f, 119f, 66f, 149f),
        RectF(91f, 117f, 141f, 149f),
        RectF(16f, 174f, 66f, 208f),
        RectF(89f, 174f, 143f, 208f),
        RectF(166f, 177f, 210f, 208f),
        RectF(232f, 174f, 272f, 207f),
        RectF(294f, 174f, 342f, 208f),
        RectF(91f, 232f, 143f, 271f),
        RectF(164f, 232f, 210f, 271f),
        RectF(232f, 231f, 273f, 270f)
    )

    private val riverPath = Path().apply {
        moveTo(321f, -20f)
        cubicTo(277f, 41f, 342f, 68f, 319f, 116f)
        cubicTo(293f, 170f, 334f, 212f, 381f, 254f)
    }

    private val diagonalRoad = Path().apply {
        moveTo(-20f, 269f)
        cubicTo(88f, 200f, 150f, 183f, 203f, 115f)
        cubicTo(229f, 81f, 241f, 38f, 255f, -20f)
    }

    private var routeProgress = 0.46f
    private var delivered = false
    private var pulse = 0f

    private val pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1800L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            pulse = it.animatedValue as Float
            invalidate()
        }
    }

    init {
        routePath.moveTo(76f, 109f)
        routePath.cubicTo(111f, 107f, 111f, 160f, 157f, 159f)
        routePath.cubicTo(213f, 159f, 225f, 111f, 278f, 111f)
        routeMeasure.setPath(routePath, false)
        updateRouteSegments()
    }

    fun setDeliveryProgress(progress: Float, isDelivered: Boolean) {
        routeProgress = progress.coerceIn(0f, 1f)
        delivered = isDelivered
        updateRouteSegments()
        updateAnimator()
        invalidate()
    }

    private fun updateRouteSegments() {
        val distance = routeMeasure.length * routeProgress

        traveledPath.reset()
        remainingPath.reset()

        routeMeasure.getSegment(0f, distance, traveledPath, true)
        routeMeasure.getSegment(
            distance,
            routeMeasure.length,
            remainingPath,
            true
        )
        routeMeasure.getPosTan(distance, riderPosition, null)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        updateAnimator()
    }

    override fun onDetachedFromWindow() {
        pulseAnimator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        updateAnimator()
    }

    private fun updateAnimator() {
        if (isInEditMode) return

        val shouldAnimate =
            isAttachedToWindow && windowVisibility == VISIBLE && !delivered

        if (shouldAnimate && !pulseAnimator.isStarted) {
            pulseAnimator.start()
        } else if (!shouldAnimate && pulseAnimator.isStarted) {
            pulseAnimator.cancel()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (width == 0 || height == 0) return

        resetPaint()
        paint.shader = mapGradient
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        val scale = min(width / 360f, height / 280f)
        val offsetX = (width - 360f * scale) / 2f
        val offsetY = (height - 280f * scale) / 2f

        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        drawNeighborhood(canvas)
        drawRoads(canvas)
        drawMapLabels(canvas)
        drawRoute(canvas)

        drawPlaceMarker(canvas, 76f, 109f, "商", "青禾食堂", false)
        drawPlaceMarker(canvas, 278f, 111f, "家", "你的地址", true)

        if (!delivered) {
            drawRider(canvas)
        } else {
            drawDeliveredHalo(canvas)
        }

        canvas.restore()
    }

    private fun drawNeighborhood(canvas: Canvas) {
        resetPaint()
        paint.color = building
        blocks.forEach {
            canvas.drawRoundRect(it, 6f, 6f, paint)
        }

        paint.color = park
        canvas.drawRoundRect(230f, 18f, 289f, 83f, 18f, 18f, paint)
        canvas.drawRoundRect(16f, 231f, 66f, 282f, 12f, 12f, paint)

        paint.color = Color.rgb(190, 211, 176)
        canvas.drawCircle(245f, 38f, 9f, paint)
        canvas.drawCircle(270f, 37f, 11f, paint)
        canvas.drawCircle(260f, 61f, 10f, paint)
        canvas.drawCircle(36f, 252f, 10f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 28f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = water
        canvas.drawPath(riverPath, paint)

        paint.strokeWidth = 1f
        paint.color = Color.rgb(179, 209, 204)
        canvas.drawPath(riverPath, paint)
    }

    private fun drawRoads(canvas: Canvas) {
        resetPaint()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 14f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = road

        floatArrayOf(105f, 161f, 220f).forEach { y ->
            canvas.drawLine(-10f, y, 370f, y, paint)
        }

        floatArrayOf(77f, 154f, 221f, 283f).forEach { x ->
            canvas.drawLine(x, -10f, x, 290f, paint)
        }

        paint.strokeWidth = 20f
        canvas.drawPath(diagonalRoad, paint)

        paint.strokeWidth = 1f
        paint.color = Color.rgb(226, 228, 213)
        paint.pathEffect = DashPathEffect(floatArrayOf(5f, 6f), 0f)
        canvas.drawPath(diagonalRoad, paint)
        paint.pathEffect = null
    }

    private fun drawMapLabels(canvas: Canvas) {
        text(canvas, "桂 花 路", 150f, 102f, 9f, secondary)
        text(canvas, "云 栖 路", 229f, 217f, 9f, secondary)
        text(canvas, "湖畔公园", 259f, 76f, 8f, secondary)
        text(canvas, "青禾街区", 42f, 195f, 8f, secondary)

        canvas.save()
        canvas.rotate(-61f, 187f, 143f)
        text(canvas, "文 三 路", 187f, 143f, 8f, secondary)
        canvas.restore()
    }

    private fun drawRoute(canvas: Canvas) {
        resetPaint()
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND

        paint.color = Color.WHITE
        paint.strokeWidth = 9f
        canvas.drawPath(routePath, paint)

        paint.color = Color.rgb(138, 171, 141)
        paint.strokeWidth = 4f
        paint.pathEffect = DashPathEffect(floatArrayOf(5f, 6f), 0f)
        canvas.drawPath(traveledPath, paint)

        paint.pathEffect = null
        paint.color = primary
        paint.strokeWidth = 5f
        canvas.drawPath(remainingPath, paint)
    }

    private fun drawPlaceMarker(
        canvas: Canvas,
        x: Float,
        y: Float,
        symbol: String,
        label: String,
        isHome: Boolean
    ) {
        resetPaint()
        paint.color = Color.argb(20, 36, 89, 75)
        canvas.drawOval(x - 15f, y + 9f, x + 15f, y + 17f, paint)

        val pin = Path().apply {
            moveTo(x - 6f, y + 4f)
            lineTo(x, y + 17f)
            lineTo(x + 6f, y + 4f)
            close()
        }

        paint.color = if (isHome) primary else Color.WHITE
        canvas.drawPath(pin, paint)
        canvas.drawCircle(x, y, 14f, paint)

        if (isHome) {
            text(canvas, symbol, x, y + 4f, 12f, Color.WHITE, true)
        } else {
            paint.style = Paint.Style.STROKE
            paint.color = primary
            paint.strokeWidth = 2f
            canvas.drawCircle(x, y, 13f, paint)
            text(canvas, symbol, x, y + 4f, 12f, primary, true)
        }

        resetPaint()
        paint.color = Color.WHITE
        val halfWidth = if (isHome) 31f else 33f
        canvas.drawRoundRect(
            x - halfWidth,
            y - 43f,
            x + halfWidth,
            y - 22f,
            7f,
            7f,
            paint
        )
        text(canvas, label, x, y - 29f, 10f, primary, true)
    }

    private fun drawRider(canvas: Canvas) {
        val x = riderPosition[0]
        val y = riderPosition[1]

        resetPaint()
        paint.color = primary
        paint.alpha = ((1f - pulse) * 38).toInt()
        canvas.drawCircle(x, y, 23f + pulse * 17f, paint)

        paint.alpha = 255
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, 21f, paint)

        paint.color = primary
        canvas.drawCircle(x, y, 18f, paint)

        paint.color = Color.rgb(233, 236, 201)
        canvas.drawCircle(x, y, 15f, paint)

        canvas.save()
        val clip = Path().apply {
            addCircle(x, y, 15f, Path.Direction.CW)
        }
        canvas.clipPath(clip)

        riderDrawable?.setBounds(
            (x - 16f).toInt(),
            (y - 16f).toInt(),
            (x + 16f).toInt(),
            (y + 16f).toInt()
        )
        riderDrawable?.draw(canvas)
        canvas.restore()

        resetPaint()
        paint.color = primary
        canvas.drawRoundRect(
            x - 30f,
            y + 25f,
            x + 30f,
            y + 45f,
            10f,
            10f,
            paint
        )
        text(canvas, "正在配送", x, y + 39f, 9f, Color.WHITE, true)
    }

    private fun drawDeliveredHalo(canvas: Canvas) {
        resetPaint()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.argb(80, 36, 89, 75)
        canvas.drawCircle(278f, 111f, 23f, paint)
    }

    private fun text(
        canvas: Canvas,
        value: String,
        x: Float,
        baseline: Float,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) {
        resetPaint()
        paint.color = color
        paint.textSize = size
        paint.textAlign = Paint.Align.CENTER
        paint.isFakeBoldText = bold
        canvas.drawText(value, x, baseline, paint)
    }

    private fun resetPaint() {
        paint.reset()
        paint.isAntiAlias = true
        paint.style = Paint.Style.FILL
    }
}
```

## 六、MainActivity 与完整 Mock 数据

金额全部使用“分”计算，避免浮点误差。订单实付为 `82 + 4 + 3 − 9 = 80 元`；打赏单独统计，不改变已支付的餐品订单金额。

### `app/src/main/java/com/example/delivery/MainActivity.kt`

```kotlin
package com.example.delivery

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.View
import android.view.Window
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.delivery.databinding.ActivityMainBinding
import com.example.delivery.databinding.ItemFoodBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private val handler = Handler(Looper.getMainLooper())
    private val order = createMockOrder()

    private var deadlineElapsedMs = 0L
    private var estimatedArrivalWallMs = 0L
    private var feeExpanded = false
    private var totalTipCents = 0
    private var arrivalAnnounced = false
    private var lastRenderedStage = -1
    private var activeDialog: AlertDialog? = null

    private val ticker = object : Runnable {
        override fun run() {
            val remainingMs =
                (deadlineElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)

            renderTracking(remainingMs)

            if (remainingMs > 0L) {
                handler.postDelayed(this, 1000L)
            } else if (!arrivalAnnounced) {
                arrivalAnnounced = true
                binding.tvStatus.announceForAccessibility("订单已送达，祝你用餐愉快")
                toast("订单已送达，祝你用餐愉快")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestWindowFeature(Window.FEATURE_NO_TITLE)
        configureWindow()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        restoreState(savedInstanceState)
        bindOrder()
        bindActions()
        renderFees()
        renderTip()
        renderTracking(
            (deadlineElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        )
    }

    @Suppress("DEPRECATION")
    private fun configureWindow() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor =
            ContextCompat.getColor(this, R.color.page_background)

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun restoreState(savedInstanceState: Bundle?) {
        val nowWall = System.currentTimeMillis()
        val nowElapsed = SystemClock.elapsedRealtime()

        estimatedArrivalWallMs =
            savedInstanceState?.getLong(KEY_ETA_WALL)
                ?: (nowWall + DELIVERY_DURATION_MS)

        val restoredDeadline =
            savedInstanceState?.getLong(KEY_DEADLINE_ELAPSED)

        val savedElapsed =
            savedInstanceState?.getLong(KEY_SAVED_ELAPSED)

        deadlineElapsedMs =
            if (
                restoredDeadline != null &&
                savedElapsed != null &&
                nowElapsed >= savedElapsed
            ) {
                restoredDeadline
            } else {
                val remaining =
                    (estimatedArrivalWallMs - nowWall)
                        .coerceIn(0L, DELIVERY_DURATION_MS)

                nowElapsed + remaining
            }

        feeExpanded =
            savedInstanceState?.getBoolean(KEY_FEE_EXPANDED) ?: false

        totalTipCents =
            savedInstanceState?.getInt(KEY_TIP_CENTS) ?: 0

        arrivalAnnounced =
            savedInstanceState?.getBoolean(KEY_ARRIVAL_ANNOUNCED) ?: false
    }

    private fun bindOrder() {
        binding.tvStoreName.text = order.storeName
        binding.tvRiderName.text = order.rider.name

        binding.tvRiderRating.text = String.format(
            Locale.CHINA,
            "★ %.1f · 优质骑手",
            order.rider.rating
        )

        binding.tvAddress.text =
            "送至 · ${order.address}\n${order.customerName} · ${order.maskedPhone}"

        binding.tvOrderNumber.text = "订单编号 ${order.orderNumber}"

        val quantity = order.foods.sumOf { it.quantity }
        binding.tvItemCount.text = "${order.foods.size} 道餐品 · 共 $quantity 件"

        binding.foodContainer.removeAllViews()

        order.foods.forEach { food ->
            val itemBinding = ItemFoodBinding.inflate(
                layoutInflater,
                binding.foodContainer,
                false
            )

            itemBinding.ivFood.setImageResource(food.imageRes)
            itemBinding.tvFoodName.text = food.name
            itemBinding.tvFoodSpec.text = food.specification
            itemBinding.tvFoodPrice.text = money(food.unitPriceCents)
            itemBinding.tvFoodQuantity.text = "×${food.quantity}"

            itemBinding.root.contentDescription =
                "${food.name}，${food.specification}，" +
                    "单价${money(food.unitPriceCents)}，${food.quantity}件"

            binding.foodContainer.addView(itemBinding.root)
        }
    }

    private fun bindActions() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnHelp.setOnClickListener {
            showDialog(
                AlertDialog.Builder(this)
                    .setTitle("订单帮助")
                    .setMessage(
                        "骑手正在按预计时间配送。\n\n" +
                            "如需补充门牌、调整交付方式或查询配送情况，" +
                            "可以通过「联系骑手」打开拨号界面。\n\n" +
                            "当前页面为本地演示订单，配送位置与预计时间均为模拟数据。"
                    )
                    .setPositiveButton("知道了", null)
                    .create()
            )
        }

        binding.btnContact.setOnClickListener {
            showContactDialog()
        }

        binding.btnTip.setOnClickListener {
            showTipDialog()
        }

        binding.btnFeeToggle.setOnClickListener {
            TransitionManager.beginDelayedTransition(
                binding.root,
                AutoTransition().apply {
                    duration = 220L
                }
            )

            feeExpanded = !feeExpanded
            renderFeeVisibility()
        }
    }

    private fun renderFees() {
        binding.tvDeliveryFee.text = money(order.deliveryFeeCents)
        binding.tvFoodSubtotal.text = money(order.foodSubtotalCents)
        binding.tvPackingFee.text = money(order.packingFeeCents)
        binding.tvDiscount.text = "−${money(order.discountCents)}"
        binding.tvSavings.text = "本单已优惠 ${money(order.discountCents)}"
        binding.tvTotal.text = money(order.paidTotalCents)

        renderFeeVisibility()
    }

    private fun renderFeeVisibility() {
        binding.feeDetails.visibility =
            if (feeExpanded) View.VISIBLE else View.GONE

        binding.btnFeeToggle.text =
            if (feeExpanded) "收起费用明细  ⌃" else "展开费用明细  ⌄"

        ViewCompat.setStateDescription(
            binding.btnFeeToggle,
            if (feeExpanded) "费用明细已展开" else "费用明细已收起"
        )
    }

    private fun renderTracking(remainingMs: Long) {
        val remainingSeconds =
            ceil(remainingMs / 1000.0).toLong().coerceAtLeast(0L)

        val delivered = remainingSeconds == 0L

        val fractionRemaining =
            (remainingMs.toFloat() / DELIVERY_DURATION_MS)
                .coerceIn(0f, 1f)

        val routeProgress =
            INITIAL_ROUTE_PROGRESS +
                (1f - fractionRemaining) * (1f - INITIAL_ROUTE_PROGRESS)

        binding.deliveryMap.setDeliveryProgress(
            progress = routeProgress,
            isDelivered = delivered
        )

        binding.tvEta.text = SimpleDateFormat(
            "HH:mm",
            Locale.CHINA
        ).format(Date(estimatedArrivalWallMs))

        binding.tvCountdown.text =
            if (delivered) {
                "已送达"
            } else {
                String.format(
                    Locale.CHINA,
                    "%02d:%02d",
                    remainingSeconds / 60,
                    remainingSeconds % 60
                )
            }

        binding.tvCountdown.contentDescription =
            if (delivered) {
                "订单已送达"
            } else {
                "预计剩余${remainingSeconds / 60}分${remainingSeconds % 60}秒"
            }

        binding.tvMapDistance.text =
            if (delivered) {
                "已到达 · 祝你用餐愉快"
            } else {
                val distanceKm = 1.2f * fractionRemaining

                if (distanceKm >= 0.1f) {
                    String.format(
                        Locale.CHINA,
                        "距你 %.1f km · 正在赶来",
                        distanceKm
                    )
                } else {
                    "即将到达 · 请留意来电"
                }
            }

        val stage = if (delivered) 3 else 2
        if (stage != lastRenderedStage) {
            renderStage(stage)
            lastRenderedStage = stage
        }
    }

    private fun renderStage(stage: Int) {
        val delivered = stage == 3

        binding.tvStatus.text =
            if (delivered) "订单已送达" else "骑手配送中"

        binding.tvStatusDescription.text =
            if (delivered) {
                "美味已经送达，愿这一餐带给你好心情"
            } else {
                "你的美味正在路上，请留意骑手来电"
            }

        binding.tvStatusBadge.text =
            if (delivered) "配送已完成" else "准时送达保障"

        binding.tvEtaLabel.text =
            if (delivered) "送达时间" else "预计送达"

        binding.tvCountdownLabel.text =
            if (delivered) "配送状态" else "距离美味到达还有"

        binding.tvMapBadge.text =
            if (delivered) "●  配送完成" else "●  实时配送"

        binding.tvRiderMessage.text =
            if (delivered) {
                "“餐品已送达，感谢你的耐心等待，祝用餐愉快。”"
            } else {
                "“已取到你的餐品，我会尽快送达。”"
            }

        val bars = listOf(
            binding.progressOrder,
            binding.progressPrepare,
            binding.progressDeliver,
            binding.progressComplete
        )

        val labels = listOf(
            binding.labelOrder,
            binding.labelPrepare,
            binding.labelDeliver,
            binding.labelComplete
        )

        bars.forEachIndexed { index, view ->
            val barColorRes = when {
                delivered || index < stage -> R.color.primary
                index == stage -> R.color.accent
                else -> R.color.progress_inactive
            }

            val textColorRes = when {
                delivered || index < stage -> R.color.primary
                index == stage -> R.color.accent
                else -> R.color.text_muted
            }

            view.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, barColorRes)
            )

            labels[index].setTextColor(
                ContextCompat.getColor(this, textColorRes)
            )
        }

        binding.deliveryMap.contentDescription =
            if (delivered) {
                "配送地图，骑手已到达云栖花园"
            } else {
                "配送地图，骑手正从青禾食堂前往云栖花园"
            }
    }

    private fun showContactDialog() {
        showDialog(
            AlertDialog.Builder(this)
                .setTitle("联系${order.rider.name}")
                .setMessage(
                    "骑手配送途中可能暂时不便接听，请耐心等待。\n\n" +
                        "演示号码：${order.rider.phone}\n" +
                        "点击后仅打开系统拨号界面，不会自动拨出。"
                )
                .setNegativeButton("取消", null)
                .setPositiveButton("打开拨号") { _, _ ->
                    val intent = Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:${order.rider.phone}")
                    )

                    try {
                        startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        toast("当前设备未安装拨号应用")
                    }
                }
                .create()
        )
    }

    private fun showTipDialog() {
        val tipOptions = intArrayOf(200, 500, 800)
        val labels = arrayOf(
            "¥2 · 谢谢你的辛苦",
            "¥5 · 为这份服务点赞",
            "¥8 · 送你一份好心情"
        )

        var selectedIndex = 1

        showDialog(
            AlertDialog.Builder(this)
                .setTitle("给骑手一点鼓励")
                .setSingleChoiceItems(labels, selectedIndex) { _, which ->
                    selectedIndex = which
                }
                .setNegativeButton("取消", null)
                .setPositiveButton("下一步") { _, _ ->
                    confirmTip(tipOptions[selectedIndex])
                }
                .create()
        )
    }

    private fun confirmTip(amountCents: Int) {
        showDialog(
            AlertDialog.Builder(this)
                .setTitle("确认打赏 ${money(amountCents)}")
                .setMessage(
                    "感谢你对${order.rider.name}的认可。\n\n" +
                        "这是本地模拟操作，不会实际扣款。" +
                        "打赏金额将单独记录，不改变订单实付金额。"
                )
                .setNegativeButton("再想想", null)
                .setPositiveButton("确认模拟打赏") { _, _ ->
                    totalTipCents += amountCents
                    renderTip()
                    toast("已模拟打赏 ${money(amountCents)}，感谢你的鼓励")
                }
                .create()
        )
    }

    private fun renderTip() {
        val hasTip = totalTipCents > 0

        binding.btnTip.text =
            if (hasTip) "再赏一份心意" else "打赏骑手"

        binding.tvTipSummary.visibility =
            if (hasTip) View.VISIBLE else View.GONE

        binding.tvTipSummary.text =
            "另已打赏骑手 ${money(totalTipCents)}（模拟）"

        binding.btnTip.contentDescription =
            if (hasTip) {
                "已模拟打赏${money(totalTipCents)}，点击继续打赏"
            } else {
                "打赏骑手"
            }
    }

    private fun showDialog(dialog: AlertDialog) {
        activeDialog?.dismiss()
        activeDialog = dialog

        dialog.setOnDismissListener {
            if (activeDialog === dialog) {
                activeDialog = null
            }
        }

        dialog.show()

        val color = ContextCompat.getColor(this, R.color.primary)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(color)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(color)
    }

    private fun money(cents: Int): String {
        return String.format(
            Locale.CHINA,
            "¥%d.%02d",
            cents / 100,
            cents % 100
        )
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onStart() {
        super.onStart()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    override fun onStop() {
        handler.removeCallbacks(ticker)
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong(KEY_ETA_WALL, estimatedArrivalWallMs)
        outState.putLong(KEY_DEADLINE_ELAPSED, deadlineElapsedMs)
        outState.putLong(KEY_SAVED_ELAPSED, SystemClock.elapsedRealtime())
        outState.putBoolean(KEY_FEE_EXPANDED, feeExpanded)
        outState.putInt(KEY_TIP_CENTS, totalTipCents)
        outState.putBoolean(KEY_ARRIVAL_ANNOUNCED, arrivalAnnounced)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        activeDialog?.dismiss()
        activeDialog = null
        super.onDestroy()
    }

    private data class Food(
        val id: String,
        val name: String,
        val specification: String,
        val quantity: Int,
        val unitPriceCents: Int,
        val imageRes: Int
    )

    private data class Rider(
        val name: String,
        val rating: Double,
        val phone: String
    )

    private data class Order(
        val orderNumber: String,
        val storeName: String,
        val address: String,
        val customerName: String,
        val maskedPhone: String,
        val rider: Rider,
        val foods: List<Food>,
        val deliveryFeeCents: Int,
        val packingFeeCents: Int,
        val discountCents: Int
    ) {
        val foodSubtotalCents: Int
            get() = foods.sumOf { it.unitPriceCents * it.quantity }

        val paidTotalCents: Int
            get() = foodSubtotalCents +
                deliveryFeeCents +
                packingFeeCents -
                discountCents
    }

    private fun createMockOrder(): Order {
        return Order(
            orderNumber = "QH202506180028",
            storeName = "青禾食堂 · 西湖店",
            address = "云栖花园 3 栋 1202",
            customerName = "林女士",
            maskedPhone = "138****8026",
            rider = Rider(
                name = "陈师傅",
                rating = 4.9,
                phone = "13800138000"
            ),
            foods = listOf(
                Food(
                    id = "food_001",
                    name = "照烧鸡腿饭",
                    specification = "标准份 · 少酱",
                    quantity = 1,
                    unitPriceCents = 3200,
                    imageRes = R.drawable.ic_food_bowl
                ),
                Food(
                    id = "food_002",
                    name = "田园鲜蔬沙拉",
                    specification = "油醋汁 · 常温",
                    quantity = 1,
                    unitPriceCents = 1800,
                    imageRes = R.drawable.ic_food_salad
                ),
                Food(
                    id = "food_003",
                    name = "南瓜玉米浓汤",
                    specification = "小份 · 热饮",
                    quantity = 2,
                    unitPriceCents = 1200,
                    imageRes = R.drawable.ic_food_soup
                ),
                Food(
                    id = "food_004",
                    name = "青柠茉莉茶",
                    specification = "中杯 · 少冰",
                    quantity = 1,
                    unitPriceCents = 800,
                    imageRes = R.drawable.ic_food_drink
                )
            ),
            deliveryFeeCents = 400,
            packingFeeCents = 300,
            discountCents = 900
        )
    }

    companion object {
        private const val DELIVERY_DURATION_MS = 12L * 60L * 1000L
        private const val INITIAL_ROUTE_PROGRESS = 0.46f

        private const val KEY_ETA_WALL = "eta_wall"
        private const val KEY_DEADLINE_ELAPSED = "deadline_elapsed"
        private const val KEY_SAVED_ELAPSED = "saved_elapsed"
        private const val KEY_FEE_EXPANDED = "fee_expanded"
        private const val KEY_TIP_CENTS = "tip_cents"
        private const val KEY_ARRIVAL_ANNOUNCED = "arrival_announced"
    }
}
```

运行后从 **12 分钟倒计时**开始，骑手沿路线逐步前进；倒计时结束时，地图、状态标题、四段进度条、骑手留言与时间区域同步切换为送达状态。若要快速检查送达联动，可将 `DELIVERY_DURATION_MS` 改为 `30L * 1000L`。

以上提供了完整实现代码，但当前对话环境没有 Android 构建工具，未执行 Gradle 编译或设备预览。