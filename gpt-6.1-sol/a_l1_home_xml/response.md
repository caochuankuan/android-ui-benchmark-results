下面按截图实现，使用 **ConstraintLayout + NestedScrollView + RecyclerView + ViewBinding**。页面包含顶部品牌区、快捷推荐横向列表、“Your Mix”区域，以及底部 Daily Mix 歌曲列表。

以截图 **341 × 581** 为布局参考，背景色使用 `#FAF8EF`，主文字使用 `#191A15`，Daily Mix 使用橄榄绿到深绿渐变。

需要说明：截图中的专辑封面、PixelMusic 标志和 “Your Mix” 字体属于独立素材，仅凭这张截图无法恢复其原始文件。以下提供可运行的矢量图标、系统字体近似排版，以及通过网络加载的 Mock 封面。**布局可以直接预览运行，封面和品牌字体需要替换为原始素材才能达到像素级一致。** 截图边缘的深色圆角边框也包含在实现中。

以下示例包名为 `com.example.pixelmusic`。使用 Android Studio 创建空项目后，按路径替换文件即可。Gradle 使用 JDK 17。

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

rootProject.name = "PixelMusic"
include(":app")
```

### `build.gradle.kts`

```kotlin
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}
```

### `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.pixelmusic"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.pixelmusic"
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
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("io.coil-kt:coil:2.7.0")
}
```

### `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:allowBackup="true"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.PixelMusic">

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

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#FAF8EF</color>
    <color name="device_frame">#252426</color>

    <color name="text_primary">#191A15</color>
    <color name="text_secondary">#64635B</color>

    <color name="brand_background">#FFF0B7</color>
    <color name="brand_icon">#82701D</color>
    <color name="toolbar_button_background">#FFF1BC</color>

    <color name="arrow_button_background">#EAE7DE</color>
    <color name="arrow_icon">#69695B</color>

    <color name="shuffle_background">#BDE5C2</color>
    <color name="shuffle_icon">#163D24</color>

    <color name="daily_gradient_start">#75640A</color>
    <color name="daily_gradient_center">#596426</color>
    <color name="daily_gradient_end">#365F46</color>
    <color name="daily_subtitle">#F1EED4</color>

    <color name="song_background">#F6F3EA</color>
    <color name="more_background">#ECE9E0</color>

    <color name="cover_placeholder">#E4DFCF</color>
    <color name="art_outline">#FFFFFF</color>
    <color name="art_red">#D84335</color>
    <color name="art_dark">#242923</color>
    <color name="transparent">#00000000</color>
    <color name="white">#FFFFFF</color>
</resources>
```

### `app/src/main/res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">PixelMusic</string>
    <string name="greeting">Glad to see you, Yo! ANSHU.</string>
    <string name="greeting_emoji">🍕</string>
    <string name="quick_picks">Quick Picks</string>
    <string name="your_mix">Your\nMix</string>
    <string name="your_mix_subtitle">Today\'s Mix for you</string>
    <string name="daily_mix">DAILY MIX</string>
    <string name="based_on_history">Based on History</string>
    <string name="open_library">打开音乐库</string>
    <string name="open_settings">打开设置</string>
    <string name="show_more_picks">查看更多推荐</string>
    <string name="shuffle_mix">随机播放今日推荐</string>
    <string name="song_options">歌曲选项</string>
</resources>
```

### `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.PixelMusic" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowBackground">@color/device_frame</item>
        <item name="android:colorAccent">@color/shuffle_icon</item>
        <item name="colorAccent">@color/shuffle_icon</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:statusBarColor">@color/page_background</item>
        <item name="android:navigationBarColor">@color/page_background</item>
        <item name="android:windowActionModeOverlay">true</item>
        <item name="android:forceDarkAllowed">false</item>
        <item name="android:windowLayoutInDisplayCutoutMode">shortEdges</item>
    </style>

</resources>
```

以下 drawable 包含页面圆角、按钮背景、渐变及全部本地图标。

### `app/src/main/res/drawable/bg_page.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/page_background" />

    <corners
        android:topLeftRadius="30dp"
        android:topRightRadius="30dp"
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp" />

</shape>
```

### `app/src/main/res/drawable/bg_brand.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/brand_background" />
    <corners android:radius="22dp" />

</shape>
```

### `app/src/main/res/drawable/bg_toolbar_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">

    <solid android:color="@color/toolbar_button_background" />

</shape>
```

### `app/src/main/res/drawable/bg_arrow_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/arrow_button_background" />
    <corners android:radius="20dp" />

</shape>
```

### `app/src/main/res/drawable/bg_shuffle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">

    <solid android:color="@color/shuffle_background" />

</shape>
```

### `app/src/main/res/drawable/bg_cover.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/cover_placeholder" />
    <corners android:radius="18dp" />

</shape>
```

### `app/src/main/res/drawable/bg_daily_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/song_background" />
    <corners android:radius="27dp" />

</shape>
```

### `app/src/main/res/drawable/bg_daily_header.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <gradient
        android:angle="0"
        android:startColor="@color/daily_gradient_start"
        android:centerColor="@color/daily_gradient_center"
        android:endColor="@color/daily_gradient_end"
        android:type="linear" />

    <corners
        android:topLeftRadius="27dp"
        android:topRightRadius="27dp"
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp" />

</shape>
```

### `app/src/main/res/drawable/bg_song.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/song_background" />
    <corners android:radius="10dp" />

</shape>
```

### `app/src/main/res/drawable/bg_more.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">

    <solid android:color="@color/more_background" />

</shape>
```

### `app/src/main/res/drawable/ic_pixel_music.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="25dp"
    android:height="25dp"
    android:viewportWidth="28"
    android:viewportHeight="28">

    <path
        android:fillColor="@color/brand_icon"
        android:pathData="M12,2.5C9.6,2.2 7.8,3.8 7.3,5.8C4.8,6.1 3.3,8.2 3.8,10.6C1.9,12.4 2.2,15.2 4.1,16.7C3.6,19.5 5.2,21.5 7.7,21.7C8.6,24.3 11.6,25.3 13.8,23.8C16.2,24.7 18.8,23.3 19.3,20.8C22.1,20.6 23.8,18.3 23,15.7C25.2,13.8 24.7,10.6 22.2,9.3C21.7,6.8 19.9,5.7 17.8,6.1C16.8,3.9 14.9,2.8 12,2.5Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M12,6L8.7,10.1L13.5,13L10.3,18L13.5,21M17,7.5L13.6,11.3L18.6,14.4L15.3,19.2"
        android:strokeColor="@color/brand_background"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.6" />

</vector>
```

### `app/src/main/res/drawable/ic_cloud.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/text_primary"
        android:pathData="M18.5,10.1C18,7.2 15.5,5 12.5,5C10.1,5 8,6.4 7,8.5C4.2,8.8 2,11.1 2,14C2,17 4.5,19 7.5,19H18C20.8,19 23,17 23,14.5C23,12.1 21,10.2 18.5,10.1Z" />

</vector>
```

### `app/src/main/res/drawable/ic_settings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="19dp"
    android:height="19dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M9.8,3L14.2,3L14.8,5.4L16.3,6.3L18.7,5.6L20.9,9.4L19.1,11.1L19.1,12.9L20.9,14.6L18.7,18.4L16.3,17.7L14.8,18.6L14.2,21L9.8,21L9.2,18.6L7.7,17.7L5.3,18.4L3.1,14.6L4.9,12.9L4.9,11.1L3.1,9.4L5.3,5.6L7.7,6.3L9.2,5.4Z"
        android:strokeColor="@color/text_primary"
        android:strokeLineJoin="round"
        android:strokeWidth="1.5" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M15.2,12A3.2,3.2 0,1 1,8.8 12A3.2,3.2 0,1 1,15.2 12"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.5" />

</vector>
```

### `app/src/main/res/drawable/ic_arrow_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6,12H18M13,7L18,12L13,17"
        android:strokeColor="@color/arrow_icon"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.4" />

</vector>
```

### `app/src/main/res/drawable/ic_shuffle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="29dp"
    android:height="29dp"
    android:viewportWidth="28"
    android:viewportHeight="28">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6,6L10,10M6,22L22,6M16.5,6H22V11.5M16,16L22,22M16.5,22H22V16.5"
        android:strokeColor="@color/shuffle_icon"
        android:strokeLineCap="square"
        android:strokeLineJoin="miter"
        android:strokeWidth="2.3" />

</vector>
```

### `app/src/main/res/drawable/ic_more.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/text_primary"
        android:pathData="M14,5A2,2 0,1 1,10 5A2,2 0,1 1,14 5M14,12A2,2 0,1 1,10 12A2,2 0,1 1,14 12M14,19A2,2 0,1 1,10 19A2,2 0,1 1,14 19" />

</vector>
```

### `app/src/main/res/drawable/ic_cover_placeholder.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="116dp"
    android:height="116dp"
    android:viewportWidth="116"
    android:viewportHeight="116">

    <path
        android:fillColor="@color/cover_placeholder"
        android:pathData="M0,0H116V116H0Z" />

    <path
        android:fillColor="@color/brand_icon"
        android:fillAlpha="0.45"
        android:pathData="M48,31V70C45.5,68.6 42,68.8 39.5,70.2C35.7,72.3 34.2,76.4 36.1,79.7C38,83 42.6,83.8 46.4,81.7C49.5,80 51,77.5 51,74V43L73,38V64C70.5,62.6 67,62.8 64.5,64.2C60.7,66.3 59.2,70.4 61.1,73.7C63,77 67.6,77.8 71.4,75.7C74.5,74 76,71.5 76,68V25Z" />

</vector>
```

Daily Mix 右侧的贴纸使用本地矢量近似，避免预览依赖网络。

### `app/src/main/res/drawable/ic_daily_collage.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="88dp"
    android:height="46dp"
    android:viewportWidth="88"
    android:viewportHeight="46">

    <path
        android:fillColor="@color/white"
        android:pathData="M7,17L22,12L34,16L37,33L25,38L10,34L4,25Z"
        android:strokeColor="@color/art_outline"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />

    <path
        android:fillColor="@color/art_red"
        android:pathData="M10,17L13,16L15,23L12,24ZM16,15L19,14L21,22L18,23ZM22,15L25,16L26,23L23,23Z" />

    <path
        android:fillColor="@color/art_dark"
        android:pathData="M12,27L16,25L19,29L22,25L26,27L28,34L12,34Z" />

    <path
        android:fillColor="@color/white"
        android:pathData="M57,21A17,17 0,1 1,23 21A17,17 0,1 1,57 21"
        android:strokeColor="@color/art_outline"
        android:strokeWidth="2" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M53,21A13,13 0,1 1,27 21A13,13 0,1 1,53 21M29,21H51M32,16H48M32,26H48"
        android:strokeColor="@color/text_secondary"
        android:strokeWidth="0.5" />

    <path
        android:fillColor="@color/white"
        android:pathData="M51,8C58,2 73,3 81,10L83,32C75,40 60,41 51,34Z"
        android:strokeColor="@color/art_outline"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />

    <path
        android:fillColor="@color/art_red"
        android:pathData="M56,9H58V14H56ZM60,8H62V14H60ZM64,9H66V14H64ZM68,8H70V14H68ZM72,9H74V14H72ZM76,10H78V15H76Z" />

    <path
        android:fillColor="@color/art_dark"
        android:pathData="M58,19A2.5,2.5 0,1 0,63 19A2.5,2.5 0,1 0,58 19M59,22L56,33H60L61,27L62,35H65L64,22ZM70,18A2.5,2.5 0,1 0,75 18A2.5,2.5 0,1 0,70 18M71,21L68,35H72L73,27L74,35H78L76,21Z" />

</vector>
```

主布局中，横向推荐列表允许封面从右侧自然裁切；歌曲列表关闭自身纵向滚动，由外层 `NestedScrollView` 统一滚动。按钮的可点击区域为至少 `48dp`，内部可见圆形尺寸按截图设置。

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
    android:background="@color/device_frame"
    tools:context=".MainActivity"
    tools:layout_width="341dp"
    tools:layout_height="581dp">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/pageScroll"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginStart="4dp"
        android:layout_marginTop="2dp"
        android:layout_marginEnd="4dp"
        android:background="@drawable/bg_page"
        android:clipToOutline="true"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingBottom="20dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/brand"
                android:layout_width="140dp"
                android:layout_height="37dp"
                android:layout_marginStart="12dp"
                android:layout_marginTop="3dp"
                android:background="@drawable/bg_brand"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:id="@+id/brandIcon"
                    android:layout_width="25dp"
                    android:layout_height="25dp"
                    android:layout_marginStart="13dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_pixel_music"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:fontFamily="sans-serif"
                    android:includeFontPadding="false"
                    android:text="@string/app_name"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toEndOf="@id/brandIcon"
                    app:layout_constraintTop_toTopOf="parent" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <FrameLayout
                android:id="@+id/settingsButton"
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:layout_marginEnd="3dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/open_settings"
                android:focusable="true"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:layout_width="34dp"
                    android:layout_height="34dp"
                    android:layout_gravity="center"
                    android:background="@drawable/bg_toolbar_button"
                    android:contentDescription="@null"
                    android:padding="9dp"
                    android:src="@drawable/ic_settings" />

            </FrameLayout>

            <FrameLayout
                android:id="@+id/cloudButton"
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:layout_marginEnd="-8dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/open_library"
                android:focusable="true"
                app:layout_constraintEnd_toStartOf="@id/settingsButton"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:layout_width="34dp"
                    android:layout_height="34dp"
                    android:layout_gravity="center"
                    android:background="@drawable/bg_toolbar_button"
                    android:contentDescription="@null"
                    android:padding="9dp"
                    android:src="@drawable/ic_cloud" />

            </FrameLayout>

            <TextView
                android:id="@+id/greeting"
                android:layout_width="wrap_content"
                android:layout_height="28dp"
                android:layout_marginStart="15dp"
                android:layout_marginTop="10dp"
                android:fontFamily="sans-serif"
                android:gravity="center_vertical"
                android:includeFontPadding="false"
                android:letterSpacing="-0.035"
                android:maxLines="1"
                android:text="@string/greeting"
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:textStyle="bold"
                app:layout_constrainedWidth="true"
                app:layout_constraintEnd_toStartOf="@id/greetingEmoji"
                app:layout_constraintHorizontal_bias="0"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/brand" />

            <TextView
                android:id="@+id/greetingEmoji"
                android:layout_width="28dp"
                android:layout_height="28dp"
                android:layout_marginEnd="29dp"
                android:gravity="center"
                android:includeFontPadding="false"
                android:text="@string/greeting_emoji"
                android:textSize="21sp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/greeting" />

            <TextView
                android:id="@+id/quickPicksTitle"
                android:layout_width="wrap_content"
                android:layout_height="30dp"
                android:layout_marginStart="15dp"
                android:layout_marginTop="17dp"
                android:fontFamily="sans-serif-medium"
                android:gravity="center_vertical"
                android:includeFontPadding="false"
                android:text="@string/quick_picks"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/greeting" />

            <FrameLayout
                android:id="@+id/morePicksButton"
                android:layout_width="60dp"
                android:layout_height="48dp"
                android:layout_marginEnd="3dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="@string/show_more_picks"
                android:focusable="true"
                app:layout_constraintBottom_toBottomOf="@id/quickPicksTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/quickPicksTitle">

                <ImageView
                    android:layout_width="49dp"
                    android:layout_height="32dp"
                    android:layout_gravity="center"
                    android:background="@drawable/bg_arrow_button"
                    android:contentDescription="@null"
                    android:paddingHorizontal="16dp"
                    android:paddingVertical="7dp"
                    android:src="@drawable/ic_arrow_right" />

            </FrameLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/quickPicksRecycler"
                android:layout_width="0dp"
                android:layout_height="157dp"
                android:layout_marginTop="10dp"
                android:clipToPadding="false"
                android:nestedScrollingEnabled="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:scrollbars="none"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksTitle"
                tools:itemCount="4"
                tools:listitem="@layout/item_quick_pick" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/mixSection"
                android:layout_width="0dp"
                android:layout_height="94dp"
                android:layout_marginStart="21dp"
                android:layout_marginTop="25dp"
                android:layout_marginEnd="19dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksRecycler">

                <TextView
                    android:id="@+id/mixTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="64dp"
                    android:fontFamily="sans-serif-medium"
                    android:includeFontPadding="false"
                    android:letterSpacing="-0.045"
                    android:lineSpacingExtra="-5dp"
                    android:text="@string/your_mix"
                    android:textColor="@color/text_primary"
                    android:textSize="33sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/mixSubtitle"
                    android:layout_width="wrap_content"
                    android:layout_height="20dp"
                    android:layout_marginStart="6dp"
                    android:layout_marginTop="3dp"
                    android:gravity="center_vertical"
                    android:includeFontPadding="false"
                    android:text="@string/your_mix_subtitle"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/mixTitle" />

                <ImageButton
                    android:id="@+id/shuffleButton"
                    android:layout_width="75dp"
                    android:layout_height="75dp"
                    android:layout_marginTop="1dp"
                    android:background="@drawable/bg_shuffle"
                    android:contentDescription="@string/shuffle_mix"
                    android:elevation="5dp"
                    android:padding="24dp"
                    android:src="@drawable/ic_shuffle"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/dailyMixCard"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_marginTop="26dp"
                android:layout_marginEnd="11dp"
                android:background="@drawable/bg_daily_card"
                android:clipToOutline="true"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/mixSection">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/dailyHeader"
                    android:layout_width="0dp"
                    android:layout_height="62dp"
                    android:background="@drawable/bg_daily_header"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <TextView
                        android:id="@+id/dailyTitle"
                        android:layout_width="wrap_content"
                        android:layout_height="24dp"
                        android:layout_marginStart="17dp"
                        android:layout_marginTop="10dp"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center_vertical"
                        android:includeFontPadding="false"
                        android:letterSpacing="0.015"
                        android:text="@string/daily_mix"
                        android:textColor="@color/white"
                        android:textSize="20sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="19dp"
                        android:layout_marginTop="0dp"
                        android:gravity="center_vertical"
                        android:includeFontPadding="false"
                        android:text="@string/based_on_history"
                        android:textColor="@color/daily_subtitle"
                        android:textSize="13sp"
                        app:layout_constraintStart_toStartOf="@id/dailyTitle"
                        app:layout_constraintTop_toBottomOf="@id/dailyTitle" />

                    <ImageView
                        android:layout_width="88dp"
                        android:layout_height="46dp"
                        android:layout_marginEnd="9dp"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_daily_collage"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/songsRecycler"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="7dp"
                    android:nestedScrollingEnabled="false"
                    android:overScrollMode="never"
                    android:paddingStart="6dp"
                    android:paddingEnd="6dp"
                    android:paddingBottom="6dp"
                    app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/dailyHeader"
                    tools:itemCount="4"
                    tools:listitem="@layout/item_song" />

            </androidx.constraintlayout.widget.ConstraintLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/item_quick_pick.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="126dp"
    android:layout_height="157dp"
    android:background="?attr/selectableItemBackground"
    android:clickable="true"
    android:focusable="true"
    android:paddingEnd="10dp">

    <ImageView
        android:id="@+id/cover"
        android:layout_width="116dp"
        android:layout_height="116dp"
        android:background="@drawable/bg_cover"
        android:clipToOutline="true"
        android:contentDescription="@null"
        android:scaleType="centerCrop"
        android:src="@drawable/ic_cover_placeholder"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:src="@drawable/ic_cover_placeholder" />

    <TextView
        android:id="@+id/title"
        android:layout_width="0dp"
        android:layout_height="18dp"
        android:layout_marginTop="5dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif"
        android:gravity="center_vertical"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="13sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="@id/cover"
        app:layout_constraintStart_toStartOf="@id/cover"
        app:layout_constraintTop_toBottomOf="@id/cover"
        tools:text="Jind Mahi (Remix)" />

    <TextView
        android:id="@+id/subtitle"
        android:layout_width="0dp"
        android:layout_height="16dp"
        android:ellipsize="end"
        android:gravity="center_vertical"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="11sp"
        app:layout_constraintEnd_toEndOf="@id/cover"
        app:layout_constraintStart_toStartOf="@id/cover"
        app:layout_constraintTop_toBottomOf="@id/title"
        tools:text="Mastane, Raaginder, Music" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/item_song.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="58dp"
    android:layout_marginBottom="3dp"
    android:background="@drawable/bg_song"
    android:clickable="true"
    android:focusable="true"
    android:foreground="?attr/selectableItemBackground">

    <ImageView
        android:id="@+id/cover"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginStart="10dp"
        android:contentDescription="@null"
        android:scaleType="centerCrop"
        android:src="@drawable/ic_cover_placeholder"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:src="@drawable/ic_cover_placeholder" />

    <TextView
        android:id="@+id/title"
        android:layout_width="0dp"
        android:layout_height="19dp"
        android:layout_marginStart="10dp"
        android:layout_marginTop="10dp"
        android:layout_marginEnd="2dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:gravity="center_vertical"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        app:layout_constraintEnd_toStartOf="@id/moreButton"
        app:layout_constraintStart_toEndOf="@id/cover"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="Attach" />

    <TextView
        android:id="@+id/subtitle"
        android:layout_width="0dp"
        android:layout_height="18dp"
        android:ellipsize="end"
        android:gravity="center_vertical"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="13sp"
        app:layout_constraintEnd_toEndOf="@id/title"
        app:layout_constraintStart_toStartOf="@id/title"
        app:layout_constraintTop_toBottomOf="@id/title"
        tools:text="Sidhu Moose Wala, Steel Banglez" />

    <FrameLayout
        android:id="@+id/moreButton"
        android:layout_width="48dp"
        android:layout_height="48dp"
        android:layout_marginEnd="2dp"
        android:background="?attr/selectableItemBackgroundBorderless"
        android:clickable="true"
        android:contentDescription="@string/song_options"
        android:focusable="true"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:layout_width="26dp"
            android:layout_height="28dp"
            android:layout_gravity="center"
            android:background="@drawable/bg_more"
            android:contentDescription="@null"
            android:padding="6dp"
            android:src="@drawable/ic_more" />

    </FrameLayout>

</androidx.constraintlayout.widget.ConstraintLayout>
```

Kotlin 中提供完整 Mock 数据、两个 Adapter、封面加载、随机排序、推荐列表翻页和歌曲菜单。歌曲点击以 Toast 展示选择结果；此页面未接入音频播放服务。

### `app/src/main/java/com/example/pixelmusic/MainActivity.kt`

```kotlin
package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemSongBinding

data class MusicTrack(
    val id: Long,
    val title: String,
    val artists: String,
    val coverUrl: String
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var quickPickAdapter: QuickPickAdapter
    private lateinit var songAdapter: SongAdapter

    private val quickPicks: List<MusicTrack> = listOf(
        MusicTrack(
            id = 1L,
            title = "Jind Mahi (Remix)",
            artists = "Mastane, Raaginder, Music",
            coverUrl = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=360&h=360&fit=crop"
        ),
        MusicTrack(
            id = 2L,
            title = "Zikar",
            artists = "Rito Riba, Saaheal",
            coverUrl = "https://images.unsplash.com/photo-1516280440614-37939bbacd81?w=360&h=360&fit=crop"
        ),
        MusicTrack(
            id = 3L,
            title = "Mangda Wanga",
            artists = "Talwiinder, Kid",
            coverUrl = "https://images.unsplash.com/photo-1511379938547-c1f69419868d?w=360&h=360&fit=crop"
        ),
        MusicTrack(
            id = 4L,
            title = "Husn",
            artists = "Anuv Jain",
            coverUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=360&h=360&fit=crop"
        ),
        MusicTrack(
            id = 5L,
            title = "Ishq",
            artists = "Faheem Abdullah, Rauhan Malik",
            coverUrl = "https://images.unsplash.com/photo-1472396961693-142e6e269027?w=360&h=360&fit=crop"
        )
    )

    private val dailyMix: List<MusicTrack> = listOf(
        MusicTrack(
            id = 101L,
            title = "Attach",
            artists = "Sidhu Moose Wala, Steel Banglez",
            coverUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=160&h=160&fit=crop"
        ),
        MusicTrack(
            id = 102L,
            title = "Softly",
            artists = "Karan Aujla, Ikky",
            coverUrl = "https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?w=160&h=160&fit=crop"
        ),
        MusicTrack(
            id = 103L,
            title = "With You",
            artists = "AP Dhillon",
            coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=160&h=160&fit=crop"
        ),
        MusicTrack(
            id = 104L,
            title = "Winning Speech",
            artists = "Karan Aujla, Mxrci",
            coverUrl = "https://images.unsplash.com/photo-1506157786151-b8491531f063?w=160&h=160&fit=crop"
        ),
        MusicTrack(
            id = 105L,
            title = "Born To Shine",
            artists = "Diljit Dosanjh",
            coverUrl = "https://images.unsplash.com/photo-1507838153414-b4b713384a76?w=160&h=160&fit=crop"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        configureLists()
        configureActions()
    }

    private fun configureSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowInsetsControllerCompat(window, binding.root).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true

            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            hide(WindowInsetsCompat.Type.statusBars())
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val navigationBars = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars()
            )

            val displayCutout = insets.getInsets(
                WindowInsetsCompat.Type.displayCutout()
            )

            view.updatePadding(
                left = displayCutout.left,
                top = displayCutout.top,
                right = displayCutout.right,
                bottom = navigationBars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun configureLists() {
        quickPickAdapter = QuickPickAdapter(
            tracks = quickPicks,
            onTrackClick = ::onTrackSelected
        )

        binding.quickPicksRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )

            adapter = quickPickAdapter
            setHasFixedSize(true)
            itemAnimator = null
        }

        songAdapter = SongAdapter(
            initialTracks = dailyMix,
            onTrackClick = ::onTrackSelected,
            onMoreClick = ::showTrackMenu
        )

        binding.songsRecycler.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = songAdapter
            isNestedScrollingEnabled = false
            itemAnimator = null
        }
    }

    private fun configureActions() {
        binding.cloudButton.setOnClickListener {
            showMessage("音乐库：共 ${dailyMix.size} 首歌曲")
        }

        binding.settingsButton.setOnClickListener { anchor ->
            PopupMenu(this, anchor).apply {
                menu.add(0, 1, 0, "标准音质")
                menu.add(0, 2, 1, "高品质音质")
                menu.add(0, 3, 2, "关于 PixelMusic")

                setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        1 -> showMessage("已选择标准音质")
                        2 -> showMessage("已选择高品质音质")
                        3 -> showMessage("PixelMusic · 音乐推荐页面")
                    }

                    true
                }

                show()
            }
        }

        binding.morePicksButton.setOnClickListener {
            val layoutManager =
                binding.quickPicksRecycler.layoutManager as LinearLayoutManager

            val currentPosition =
                layoutManager.findFirstVisibleItemPosition().coerceAtLeast(0)

            val nextPosition = if (currentPosition + 2 < quickPickAdapter.itemCount) {
                currentPosition + 2
            } else {
                0
            }

            binding.quickPicksRecycler.smoothScrollToPosition(nextPosition)
        }

        binding.shuffleButton.setOnClickListener { view ->
            val shuffledTracks = dailyMix.shuffled()
            songAdapter.replaceTracks(shuffledTracks)

            view.animate()
                .rotationBy(180f)
                .setDuration(240L)
                .start()

            showMessage("已随机排序，第一首：${shuffledTracks.first().title}")
        }
    }

    private fun onTrackSelected(track: MusicTrack) {
        showMessage("已选择：${track.title} · ${track.artists}")
    }

    private fun showTrackMenu(anchor: View, track: MusicTrack) {
        PopupMenu(this, anchor).apply {
            menu.add(0, 1, 0, "下一首播放")
            menu.add(0, 2, 1, "收藏歌曲")
            menu.add(0, 3, 2, "查看歌手")

            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> showMessage("已加入待播队列：${track.title}")
                    2 -> showMessage("已收藏：${track.title}")
                    3 -> showMessage(track.artists)
                }

                true
            }

            show()
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

class QuickPickAdapter(
    private val tracks: List<MusicTrack>,
    private val onTrackClick: (MusicTrack) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long {
        return tracks[position].id
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): QuickPickViewHolder {
        val binding = ItemQuickPickBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return QuickPickViewHolder(binding, onTrackClick)
    }

    override fun onBindViewHolder(
        holder: QuickPickViewHolder,
        position: Int
    ) {
        holder.bind(tracks[position])
    }

    override fun getItemCount(): Int {
        return tracks.size
    }

    class QuickPickViewHolder(
        private val binding: ItemQuickPickBinding,
        private val onTrackClick: (MusicTrack) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(track: MusicTrack) {
            binding.title.text = track.title
            binding.subtitle.text = track.artists

            binding.root.contentDescription =
                "${track.title}, ${track.artists}"

            binding.cover.load(track.coverUrl) {
                crossfade(180)
                placeholder(R.drawable.ic_cover_placeholder)
                error(R.drawable.ic_cover_placeholder)

                val radiusPixels =
                    18f * binding.root.resources.displayMetrics.density

                transformations(
                    RoundedCornersTransformation(radiusPixels)
                )
            }

            binding.root.setOnClickListener {
                onTrackClick(track)
            }
        }
    }
}

class SongAdapter(
    initialTracks: List<MusicTrack>,
    private val onTrackClick: (MusicTrack) -> Unit,
    private val onMoreClick: (View, MusicTrack) -> Unit
) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    private val tracks = initialTracks.toMutableList()

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long {
        return tracks[position].id
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SongViewHolder {
        val binding = ItemSongBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return SongViewHolder(
            binding = binding,
            onTrackClick = onTrackClick,
            onMoreClick = onMoreClick
        )
    }

    override fun onBindViewHolder(
        holder: SongViewHolder,
        position: Int
    ) {
        holder.bind(tracks[position])
    }

    override fun getItemCount(): Int {
        return tracks.size
    }

    fun replaceTracks(newTracks: List<MusicTrack>) {
        val previousTracks = tracks.toList()

        val diffResult = androidx.recyclerview.widget.DiffUtil.calculateDiff(
            object : androidx.recyclerview.widget.DiffUtil.Callback() {

                override fun getOldListSize(): Int {
                    return previousTracks.size
                }

                override fun getNewListSize(): Int {
                    return newTracks.size
                }

                override fun areItemsTheSame(
                    oldItemPosition: Int,
                    newItemPosition: Int
                ): Boolean {
                    return previousTracks[oldItemPosition].id ==
                        newTracks[newItemPosition].id
                }

                override fun areContentsTheSame(
                    oldItemPosition: Int,
                    newItemPosition: Int
                ): Boolean {
                    return previousTracks[oldItemPosition] ==
                        newTracks[newItemPosition]
                }
            }
        )

        tracks.clear()
        tracks.addAll(newTracks)
        diffResult.dispatchUpdatesTo(this)
    }

    class SongViewHolder(
        private val binding: ItemSongBinding,
        private val onTrackClick: (MusicTrack) -> Unit,
        private val onMoreClick: (View, MusicTrack) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(track: MusicTrack) {
            binding.title.text = track.title
            binding.subtitle.text = track.artists

            binding.root.contentDescription =
                "${track.title}, ${track.artists}"

            binding.moreButton.contentDescription =
                "${track.title} 的歌曲选项"

            binding.cover.load(track.coverUrl) {
                crossfade(180)
                placeholder(R.drawable.ic_cover_placeholder)
                error(R.drawable.ic_cover_placeholder)

                val radiusPixels =
                    2f * binding.root.resources.displayMetrics.density

                transformations(
                    RoundedCornersTransformation(radiusPixels)
                )
            }

            binding.root.setOnClickListener {
                onTrackClick(track)
            }

            binding.moreButton.setOnClickListener { anchor ->
                onMoreClick(anchor, track)
            }
        }
    }
}
```

Android Studio 的 XML 预览会显示本地占位封面，运行时加载网络 Mock 图片。当前对话没有 Android 构建环境，因此以上代码未进行实际编译或截图比对；真实设备的字体、Emoji 和阴影渲染也可能与设计图存在差异。