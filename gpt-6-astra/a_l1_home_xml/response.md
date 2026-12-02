下面提供一个可直接运行的 Android 示例，使用 **ConstraintLayout + NestedScrollView + RecyclerView + ViewBinding**，实现顶部品牌栏、横向 Quick Picks、Your Mix 和 Daily Mix 歌曲列表，并包含播放、切歌、随机播放及菜单交互。

先说明还原边界：你提供的是一张 **341 × 581 px 的截图**，无法从中恢复原始专辑封面、品牌字体和被截断的文字，也无法可靠推导设备的 dp 密度。以下按 **360dp 设计宽度**还原可见布局，颜色为截图视觉采样近似值；三个封面使用随项目提供的矢量插画，保证离线运行。**布局可以直接预览，但封面与特殊字体不属于像素级复刻**。拿到原始素材后，替换对应 drawable 即可，布局代码不需要修改。

项目包名为 `com.example.pixelmusic`。使用 Android Studio 创建空项目后，按以下路径放置文件；Gradle 使用 JDK 17。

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

rootProject.name = "PixelMusic"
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

**`gradle/wrapper/gradle-wrapper.properties`**

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.9-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

**`app/build.gradle.kts`**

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
        minSdk = 24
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
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.activity:activity-ktx:1.10.0")
}
```

**`app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:label="PixelMusic"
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

**`app/src/main/res/values/colors.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#FBF9EF</color>
    <color name="text_primary">#201F19</color>
    <color name="text_secondary">#6D6B63</color>

    <color name="brand_background">#FFF0B7</color>
    <color name="brand_foreground">#75600F</color>
    <color name="soft_button">#EBE8DF</color>

    <color name="shuffle_background">#BCE5C0</color>
    <color name="shuffle_foreground">#15482E</color>

    <color name="mix_gradient_start">#796609</color>
    <color name="mix_gradient_end">#386047</color>
    <color name="mix_header_text">#FFFEF5</color>
    <color name="mix_header_secondary">#E8E3CC</color>

    <color name="mix_body">#F1EFE6</color>
    <color name="track_background">#F8F5EC</color>
    <color name="track_selected">#E4EEDB</color>
    <color name="divider">#E8E4DA</color>
    <color name="transparent">#00000000</color>
    <color name="white">#FFFFFF</color>
</resources>
```

**`app/src/main/res/values/themes.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.PixelMusic" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="android:fontFamily">sans-serif</item>
        <item name="android:windowBackground">@color/page_background</item>
        <item name="android:colorAccent">@color/shuffle_foreground</item>
        <item name="android:statusBarColor">@color/page_background</item>
        <item name="android:navigationBarColor">@color/page_background</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:windowLightNavigationBar">true</item>
        <item name="android:windowActionModeOverlay">true</item>
    </style>
</resources>
```

**`app/src/main/res/drawable/bg_brand.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_background" />
    <corners android:radius="24dp" />
</shape>
```

**`app/src/main/res/drawable/bg_header_button.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#2475600F">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/brand_background" />
        </shape>
    </item>
</ripple>
```

**`app/src/main/res/drawable/bg_arrow_button.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#20201F19">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/soft_button" />
            <corners android:radius="22dp" />
        </shape>
    </item>
</ripple>
```

**`app/src/main/res/drawable/bg_album_clip.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/soft_button" />
    <corners android:radius="20dp" />
</shape>
```

**`app/src/main/res/drawable/bg_shuffle.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#2815482E">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/shuffle_background" />
        </shape>
    </item>
</ripple>
```

**`app/src/main/res/drawable/bg_mix_card.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/mix_body" />
    <corners android:radius="28dp" />
</shape>
```

**`app/src/main/res/drawable/bg_mix_header.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="@color/mix_gradient_start"
        android:endColor="@color/mix_gradient_end"
        android:type="linear" />
    <corners
        android:topLeftRadius="28dp"
        android:topRightRadius="28dp"
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp" />
</shape>
```

**`app/src/main/res/drawable/bg_track.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/track_selected" />
            <corners android:radius="10dp" />
        </shape>
    </item>

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/track_background" />
            <corners android:radius="10dp" />
        </shape>
    </item>

</selector>
```

**`app/src/main/res/drawable/bg_more.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#22201F19">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/soft_button" />
        </shape>
    </item>
</ripple>
```

**`app/src/main/res/drawable/bg_sticker.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white" />
    <stroke
        android:width="2dp"
        android:color="@color/white" />
</shape>
```

**`app/src/main/res/drawable/ic_brand.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="#75600F"
        android:pathData="M10,2 C7,1 4,3 4,6 C1,8 2,12 4,13 C2,17 5,21 9,20 C12,23 16,20 16,18 C21,18 23,14 21,11 C23,7 19,4 16,5 C15,2 12,1 10,2 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M10,4 C6,5 7,8 10,9 L13,11 C16,13 13,16 11,17 M15,6 C12,7 13,9 16,10 C20,12 17,16 16,17 M7,12 C10,14 6,16 7,18"
        android:strokeColor="#FFF0B7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.35" />
</vector>
```

**`app/src/main/res/drawable/ic_cloud.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#201F19"
        android:pathData="M7,18 C3,18 2,15 3,12 C3.6,10.3 5.1,9.1 7,9 C7.7,5.5 12,4 14.8,6 C16.2,6.9 17,8 17.1,9.4 C20.1,9.5 22,11.4 22,14 C22,16.3 20.1,18 18,18 Z" />
</vector>
```

**`app/src/main/res/drawable/ic_settings.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M10,3 L14,3 L14.7,5.5 L16.3,6.4 L18.8,5.8 L20.8,9.2 L19,11 L19,13 L20.8,14.8 L18.8,18.2 L16.3,17.6 L14.7,18.5 L14,21 L10,21 L9.3,18.5 L7.7,17.6 L5.2,18.2 L3.2,14.8 L5,13 L5,11 L3.2,9.2 L5.2,5.8 L7.7,6.4 L9.3,5.5 Z"
        android:strokeColor="#201F19"
        android:strokeLineJoin="round"
        android:strokeWidth="1.5" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M15,12 A3,3 0,1 1,9 12 A3,3 0,1 1,15 12"
        android:strokeColor="#201F19"
        android:strokeWidth="1.5" />
</vector>
```

**`app/src/main/res/drawable/ic_arrow_right.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6,12 L18,12 M13,7 L18,12 L13,17"
        android:strokeColor="#6D6B63"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.5" />
</vector>
```

**`app/src/main/res/drawable/ic_shuffle.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M4,5 L8,9 M4,19 L19,4 M14,4 L19,4 L19,9 M14,15 L19,20 M14,20 L19,20 L19,15"
        android:strokeColor="#15482E"
        android:strokeLineCap="square"
        android:strokeLineJoin="miter"
        android:strokeWidth="2.2" />
</vector>
```

**`app/src/main/res/drawable/ic_more.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#201F19"
        android:pathData="M14,5 A2,2 0,1 1,10 5 A2,2 0,1 1,14 5 M14,12 A2,2 0,1 1,10 12 A2,2 0,1 1,14 12 M14,19 A2,2 0,1 1,10 19 A2,2 0,1 1,14 19" />
</vector>
```

下面三个 drawable 是离线矢量封面，其色调和主体位置用于接近截图，不能替代原始专辑图片。

**`app/src/main/res/drawable/cover_jind.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="124dp"
    android:height="124dp"
    android:viewportWidth="124"
    android:viewportHeight="124">

    <path
        android:fillColor="#EBC8A4"
        android:pathData="M0,0 H124 V124 H0 Z" />
    <path
        android:fillColor="#A18E57"
        android:pathData="M0,31 L18,24 L35,34 L57,28 L86,34 L124,26 V67 H0 Z" />
    <path
        android:fillColor="#C89935"
        android:pathData="M0,44 L124,38 V124 H0 Z" />
    <path
        android:fillColor="#65723C"
        android:pathData="M0,77 L25,49 L28,65 L47,47 L52,70 L69,53 L77,73 L99,48 L107,72 L124,57 V124 H0 Z" />
    <path
        android:fillColor="#E5B640"
        android:pathData="M0,88 L20,69 L35,89 L51,65 L69,84 L87,62 L106,82 L124,70 V124 H0 Z" />
    <path
        android:fillColor="#654B2F"
        android:pathData="M0,0 H11 L17,15 L29,19 L20,28 L5,24 L0,36 Z M10,15 L14,58 L10,58 L7,15 Z" />
    <path
        android:fillColor="#C29A78"
        android:pathData="M16,107 L24,80 L35,64 C37,55 47,50 53,57 L58,77 L71,91 L89,101 L80,117 L35,124 Z" />
    <path
        android:fillColor="#D8B491"
        android:pathData="M23,104 L33,80 L40,62 L48,60 L48,85 L60,100 L80,112 L57,117 Z" />
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M39,66 L32,94 L49,113 M45,66 L41,92 L62,112 M27,101 L39,114 M54,90 L74,106"
        android:strokeColor="#987250"
        android:strokeWidth="1.5" />
    <path
        android:fillColor="#AE7830"
        android:pathData="M79,92 L108,92 L103,105 L84,105 Z" />
    <path
        android:fillColor="#6F6C31"
        android:pathData="M79,90 L85,84 L89,89 L95,82 L101,89 L107,86 L110,93 H78 Z" />
</vector>
```

**`app/src/main/res/drawable/cover_zikar.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="124dp"
    android:height="124dp"
    android:viewportWidth="124"
    android:viewportHeight="124">

    <path
        android:fillColor="#D52562"
        android:pathData="M0,0 H124 V124 H0 Z" />
    <path
        android:fillColor="#F4E9A0"
        android:pathData="M7,3 H117 V121 H7 Z" />
    <path
        android:fillColor="#C4CC7E"
        android:pathData="M8,12 L31,3 L42,17 L65,6 L88,20 L117,9 L117,16 L88,27 L64,13 L42,24 L30,10 L8,20 Z" />
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M23,25 L42,25 L32,46 L47,46 M55,24 L55,46 M66,24 L66,46 M81,24 L68,35 L83,46 M92,46 L101,24 L111,46 M96,37 L107,37"
        android:strokeColor="#BE1647"
        android:strokeLineCap="square"
        android:strokeWidth="4" />
    <path
        android:fillColor="#3B3D30"
        android:pathData="M11,73 H49 V108 H11 Z M16,59 H42 V72 H16 Z" />
    <path
        android:fillColor="#111E1B"
        android:pathData="M38,110 L60,91 L70,61 L89,52 L105,70 L101,109 L76,122 L58,121 L79,99 L65,105 L49,120 L28,120 Z" />
    <path
        android:fillColor="#B98258"
        android:pathData="M88,47 C88,34 106,33 109,46 L103,61 L93,64 L86,56 Z M67,73 L83,66 L86,71 L72,81 Z" />
    <path
        android:fillColor="#1B211D"
        android:pathData="M87,47 C84,36 97,27 107,35 L113,44 L105,47 L101,39 L95,44 Z" />
    <path
        android:fillColor="#F2D9A2"
        android:pathData="M90,62 L96,69 L84,93 L80,84 Z" />
</vector>
```

**`app/src/main/res/drawable/cover_mangda.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="124dp"
    android:height="124dp"
    android:viewportWidth="124"
    android:viewportHeight="124">

    <path
        android:fillColor="#121B19"
        android:pathData="M0,0 H124 V124 H0 Z" />
    <path
        android:fillColor="#29312A"
        android:pathData="M0,91 L29,73 L90,70 L124,100 V124 H0 Z" />
    <path
        android:fillColor="#AEAA8B"
        android:pathData="M33,36 C39,18 79,16 92,36 L88,72 L69,93 L49,85 L33,63 Z" />
    <path
        android:fillColor="#111715"
        android:pathData="M26,43 C20,13 43,7 65,10 C87,8 103,24 97,49 L87,35 L69,27 L45,33 L37,50 Z" />
    <path
        android:fillColor="#DED7B7"
        android:pathData="M35,46 L54,41 L60,52 L78,42 L88,47 L81,64 L65,68 L48,61 Z" />
    <path
        android:fillColor="#222A26"
        android:pathData="M38,47 L54,45 L54,52 L40,53 Z M67,46 L83,44 L81,51 L67,53 Z M60,51 L66,65 L57,65 Z M43,69 L60,73 L80,66 L77,76 L61,82 L48,78 Z" />
    <path
        android:fillColor="#866C45"
        android:pathData="M27,82 L45,82 L60,104 L77,85 L98,84 L112,124 H15 Z" />
    <path
        android:fillColor="#252B25"
        android:pathData="M35,85 L60,112 L83,85 L89,124 H32 Z" />
</vector>
```

**`app/src/main/res/drawable/cover_attach.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="48"
    android:viewportHeight="48">

    <path
        android:fillColor="#F4F2E9"
        android:pathData="M0,0 H48 V48 H0 Z" />
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M3,13 L6,3 L9,13 M4,9 L8,9 M11,3 L19,3 M15,3 L15,13 M20,3 L28,3 M24,3 L24,13 M29,13 L32,3 L35,13 M30,9 L34,9 M42,4 L38,3 L37,8 L38,13 L42,12 M44,3 L44,13"
        android:strokeColor="#CC4026"
        android:strokeWidth="1.5" />
    <path
        android:fillColor="#292D29"
        android:pathData="M6,25 L12,22 L18,26 L19,40 L16,40 L17,48 L8,48 L9,38 L5,38 Z M25,24 L32,21 L40,27 L43,40 L37,41 L39,48 L27,48 L28,39 L23,37 Z" />
    <path
        android:fillColor="#A89D86"
        android:pathData="M9,18 A4,4 0,1 0,17 18 A4,4 0,1 0,9 18 M29,17 A4,4 0,1 0,37 17 A4,4 0,1 0,29 17" />
    <path
        android:fillColor="#FAFAF4"
        android:pathData="M11,25 L14,25 L15,40 L11,39 Z M30,26 L33,24 L36,39 L31,39 Z" />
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

    <androidx.core.widget.NestedScrollView
        android:id="@+id/pageScroll"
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

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingTop="6dp"
            android:paddingBottom="24dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/brand"
                android:layout_width="150dp"
                android:layout_height="40dp"
                android:layout_marginStart="16dp"
                android:background="@drawable/bg_brand"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:id="@+id/brandIcon"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:layout_marginStart="16dp"
                    android:importantForAccessibility="no"
                    android:src="@drawable/ic_brand"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintBottom_toBottomOf="parent" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="9dp"
                    android:fontFamily="sans-serif-medium"
                    android:includeFontPadding="false"
                    android:text="PixelMusic"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toEndOf="@id/brandIcon"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintBottom_toBottomOf="parent" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <ImageButton
                android:id="@+id/cloudButton"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:layout_marginEnd="8dp"
                android:background="@drawable/bg_header_button"
                android:contentDescription="云端音乐"
                android:padding="9dp"
                android:src="@drawable/ic_cloud"
                app:layout_constraintEnd_toStartOf="@id/settingsButton"
                app:layout_constraintTop_toTopOf="@id/brand"
                app:layout_constraintBottom_toBottomOf="@id/brand" />

            <ImageButton
                android:id="@+id/settingsButton"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_header_button"
                android:contentDescription="设置"
                android:padding="10dp"
                android:src="@drawable/ic_settings"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/brand"
                app:layout_constraintBottom_toBottomOf="@id/brand" />

            <TextView
                android:id="@+id/greeting"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="16dp"
                android:layout_marginEnd="16dp"
                android:fontFamily="sans-serif-medium"
                android:includeFontPadding="false"
                android:text="Glad to see you, Yo! ANSHU. 🍕"
                android:textColor="@color/text_primary"
                android:textSize="21sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/brand" />

            <TextView
                android:id="@+id/quickTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:fontFamily="sans-serif-medium"
                android:includeFontPadding="false"
                android:text="Quick Picks"
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="@id/quickMoreButton"
                app:layout_constraintBottom_toBottomOf="@id/quickMoreButton" />

            <ImageButton
                android:id="@+id/quickMoreButton"
                android:layout_width="52dp"
                android:layout_height="34dp"
                android:layout_marginTop="22dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_arrow_button"
                android:contentDescription="查看更多推荐"
                android:padding="9dp"
                android:src="@drawable/ic_arrow_right"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/greeting" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/quickList"
                android:layout_width="0dp"
                android:layout_height="164dp"
                android:layout_marginTop="10dp"
                android:clipToPadding="false"
                android:nestedScrollingEnabled="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                android:paddingStart="16dp"
                android:paddingEnd="16dp"
                android:scrollbars="none"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickMoreButton"
                tools:itemCount="4"
                tools:listitem="@layout/item_quick_pick" />

            <TextView
                android:id="@+id/yourMixTitle"
                android:layout_width="wrap_content"
                android:layout_height="70dp"
                android:layout_marginStart="28dp"
                android:layout_marginTop="30dp"
                android:fontFamily="sans-serif-black"
                android:gravity="center_vertical"
                android:includeFontPadding="false"
                android:letterSpacing="-0.045"
                android:lineSpacingExtra="-8dp"
                android:text="Your\nMix"
                android:textColor="@color/text_primary"
                android:textSize="38sp"
                android:scaleX="1.1"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickList" />

            <TextView
                android:id="@+id/mixSubtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="33dp"
                android:layout_marginTop="4dp"
                android:includeFontPadding="false"
                android:text="Today's Mix for you"
                android:textColor="@color/text_secondary"
                android:textSize="14sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/yourMixTitle" />

            <ImageButton
                android:id="@+id/shuffleButton"
                android:layout_width="80dp"
                android:layout_height="80dp"
                android:layout_marginTop="32dp"
                android:layout_marginEnd="27dp"
                android:background="@drawable/bg_shuffle"
                android:contentDescription="随机播放今日推荐"
                android:elevation="5dp"
                android:outlineAmbientShadowColor="#4A594D"
                android:outlineSpotShadowColor="#4A594D"
                android:padding="26dp"
                android:src="@drawable/ic_shuffle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickList" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/dailyMixCard"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginTop="40dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_mix_card"
                android:clipToOutline="true"
                android:paddingBottom="8dp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/mixSubtitle"
                app:layout_constraintBottom_toBottomOf="parent">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/mixHeader"
                    android:layout_width="0dp"
                    android:layout_height="66dp"
                    android:background="@drawable/bg_mix_header"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <TextView
                        android:id="@+id/dailyTitle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="18dp"
                        android:layout_marginTop="13dp"
                        android:fontFamily="sans-serif-medium"
                        android:includeFontPadding="false"
                        android:letterSpacing="0.025"
                        android:text="DAILY MIX"
                        android:textColor="@color/mix_header_text"
                        android:textSize="21sp"
                        android:textStyle="bold"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="1dp"
                        android:includeFontPadding="false"
                        android:text="Based on History"
                        android:textColor="@color/mix_header_secondary"
                        android:textSize="14sp"
                        app:layout_constraintStart_toStartOf="@id/dailyTitle"
                        app:layout_constraintTop_toBottomOf="@id/dailyTitle" />

                    <ImageView
                        android:id="@+id/stickerLeft"
                        android:layout_width="31dp"
                        android:layout_height="31dp"
                        android:layout_marginEnd="-7dp"
                        android:background="@drawable/bg_sticker"
                        android:clipToOutline="true"
                        android:importantForAccessibility="no"
                        android:padding="2dp"
                        android:rotation="-14"
                        android:src="@drawable/cover_attach"
                        app:layout_constraintEnd_toStartOf="@id/stickerMiddle"
                        app:layout_constraintTop_toTopOf="parent"
                        app:layout_constraintBottom_toBottomOf="parent" />

                    <ImageView
                        android:id="@+id/stickerMiddle"
                        android:layout_width="36dp"
                        android:layout_height="36dp"
                        android:layout_marginEnd="-8dp"
                        android:background="@drawable/bg_sticker"
                        android:clipToOutline="true"
                        android:importantForAccessibility="no"
                        android:padding="3dp"
                        android:rotation="10"
                        android:src="@drawable/cover_jind"
                        app:layout_constraintEnd_toStartOf="@id/stickerRight"
                        app:layout_constraintTop_toTopOf="parent"
                        app:layout_constraintBottom_toBottomOf="parent" />

                    <ImageView
                        android:id="@+id/stickerRight"
                        android:layout_width="40dp"
                        android:layout_height="40dp"
                        android:layout_marginEnd="14dp"
                        android:background="@drawable/bg_sticker"
                        android:clipToOutline="true"
                        android:importantForAccessibility="no"
                        android:padding="3dp"
                        android:src="@drawable/cover_attach"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent"
                        app:layout_constraintBottom_toBottomOf="parent" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/tracksList"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:layout_marginTop="8dp"
                    android:layout_marginEnd="8dp"
                    android:nestedScrollingEnabled="false"
                    android:overScrollMode="never"
                    app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/mixHeader"
                    app:layout_constraintBottom_toBottomOf="parent"
                    tools:itemCount="5"
                    tools:listitem="@layout/item_track" />

            </androidx.constraintlayout.widget.ConstraintLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/res/layout/item_quick_pick.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="124dp"
    android:layout_height="164dp"
    android:layout_marginEnd="12dp"
    android:clickable="true"
    android:focusable="true"
    android:foreground="?attr/selectableItemBackground">

    <ImageView
        android:id="@+id/cover"
        android:layout_width="124dp"
        android:layout_height="124dp"
        android:background="@drawable/bg_album_clip"
        android:clipToOutline="true"
        android:importantForAccessibility="no"
        android:scaleType="centerCrop"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:src="@drawable/cover_jind" />

    <TextView
        android:id="@+id/title"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="3dp"
        android:layout_marginTop="6dp"
        android:layout_marginEnd="2dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/cover"
        tools:text="Jind Mahi (Remix)" />

    <TextView
        android:id="@+id/artist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="@id/title"
        app:layout_constraintEnd_toEndOf="@id/title"
        app:layout_constraintTop_toBottomOf="@id/title"
        tools:text="Mastane, Raaginder, Traditional" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/res/layout/item_track.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="58dp"
    android:layout_marginBottom="4dp"
    android:background="@drawable/bg_track"
    android:clickable="true"
    android:focusable="true"
    android:foreground="?attr/selectableItemBackground">

    <ImageView
        android:id="@+id/cover"
        android:layout_width="42dp"
        android:layout_height="42dp"
        android:layout_marginStart="9dp"
        android:importantForAccessibility="no"
        android:scaleType="centerCrop"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        tools:src="@drawable/cover_attach" />

    <TextView
        android:id="@+id/title"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:layout_marginEnd="5dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        app:layout_constraintStart_toEndOf="@id/cover"
        app:layout_constraintEnd_toStartOf="@id/moreButton"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toTopOf="@id/artist"
        app:layout_constraintVertical_chainStyle="packed"
        tools:text="Attach" />

    <TextView
        android:id="@+id/artist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="13sp"
        app:layout_constraintStart_toStartOf="@id/title"
        app:layout_constraintEnd_toEndOf="@id/title"
        app:layout_constraintTop_toBottomOf="@id/title"
        app:layout_constraintBottom_toBottomOf="parent"
        tools:text="Sidhu Moose Wala, Steel Banglez" />

    <ImageButton
        android:id="@+id/moreButton"
        android:layout_width="28dp"
        android:layout_height="32dp"
        android:layout_marginEnd="13dp"
        android:background="@drawable/bg_more"
        android:contentDescription="歌曲选项"
        android:padding="7dp"
        android:src="@drawable/ic_more"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/java/com/example/pixelmusic/MainActivity.kt`**

```kotlin
package com.example.pixelmusic

import android.graphics.Color
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemTrackBinding
import kotlin.math.PI
import kotlin.math.sin

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val coverRes: Int,
    val previewFrequency: Double
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var quickAdapter: QuickPickAdapter
    private lateinit var trackAdapter: TrackAdapter

    private var selectedSongId: Long? = null
    private var audioTrack: AudioTrack? = null
    private var toast: Toast? = null

    private val favorites = mutableSetOf<Long>()

    private val quickSongs = listOf(
        Song(
            id = 1L,
            title = "Jind Mahi (Remix)",
            artist = "Mastane, Raaginder, Traditional",
            coverRes = R.drawable.cover_jind,
            previewFrequency = 261.63
        ),
        Song(
            id = 2L,
            title = "Zikar",
            artist = "Rito Riba, Saaheal",
            coverRes = R.drawable.cover_zikar,
            previewFrequency = 293.66
        ),
        Song(
            id = 3L,
            title = "Mangda Waan",
            artist = "Talwiinder, Kidd",
            coverRes = R.drawable.cover_mangda,
            previewFrequency = 329.63
        ),
        Song(
            id = 4L,
            title = "Attach",
            artist = "Sidhu Moose Wala, Steel Banglez",
            coverRes = R.drawable.cover_attach,
            previewFrequency = 349.23
        )
    )

    private val dailySongs: List<Song>
        get() = listOf(
            quickSongs[3],
            quickSongs[1],
            quickSongs[0],
            quickSongs[2],
            Song(
                id = 5L,
                title = "Evening Fields",
                artist = "PixelMusic Sessions",
                coverRes = R.drawable.cover_jind,
                previewFrequency = 392.0
            ),
            Song(
                id = 6L,
                title = "After Hours",
                artist = "PixelMusic Sessions",
                coverRes = R.drawable.cover_mangda,
                previewFrequency = 440.0
            )
        )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.getInsetsController(window, binding.root).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true

            // 截图没有状态栏，隐藏状态栏以匹配页面顶部位置。
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior =
                androidx.core.view.WindowInsetsControllerCompat
                    .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        // 导航栏和刘海安全区仍然保留，避免内容被系统区域遮挡。
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val safeInsets = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars() or
                    WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(
                safeInsets.left,
                safeInsets.top,
                safeInsets.right,
                safeInsets.bottom
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)

        savedInstanceState?.getLongArray(KEY_FAVORITES)?.let {
            favorites.addAll(it.toList())
        }

        configureLists()
        configureActions()
        enlargeTouchTargets()
    }

    private fun configureLists() {
        quickAdapter = QuickPickAdapter(quickSongs, ::playSong)
        binding.quickList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = quickAdapter
            setHasFixedSize(true)
            itemAnimator = null
        }

        trackAdapter = TrackAdapter(
            songs = dailySongs,
            onSongClick = ::playSong,
            onMoreClick = ::showSongMenu
        )

        binding.tracksList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = trackAdapter
            isNestedScrollingEnabled = false
            itemAnimator = null
        }
    }

    private fun configureActions() {
        binding.quickMoreButton.setOnClickListener {
            val manager = binding.quickList.layoutManager as LinearLayoutManager
            val lastVisible = manager.findLastCompletelyVisibleItemPosition()
            val nextPosition = if (lastVisible >= quickSongs.lastIndex) {
                0
            } else {
                (lastVisible + 1).coerceAtLeast(0)
            }
            binding.quickList.smoothScrollToPosition(nextPosition)
        }

        binding.shuffleButton.setOnClickListener {
            val candidates = dailySongs.filter { it.id != selectedSongId }
            val song = candidates.random()
            playSong(song)

            binding.shuffleButton.animate()
                .rotationBy(180f)
                .setDuration(250L)
                .start()
        }

        binding.cloudButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("云端音乐")
                .setMessage("当前展示本地示例曲库，共 ${dailySongs.size} 首歌曲。")
                .setPositiveButton("知道了", null)
                .show()
        }

        binding.settingsButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("PixelMusic")
                .setMessage(
                    "今日推荐已为你准备好。\n\n" +
                        "点击封面或歌曲可以试听本地合成提示音；" +
                        "点击随机播放按钮可以切换推荐歌曲。"
                )
                .setPositiveButton("关闭", null)
                .setNeutralButton("停止试听") { _, _ ->
                    stopPlayback()
                }
                .show()
        }
    }

    private fun enlargeTouchTargets() {
        listOf(
            binding.cloudButton,
            binding.settingsButton,
            binding.quickMoreButton
        ).forEach { button ->
            ViewCompat.setAccessibilityDelegate(
                button,
                androidx.core.view.AccessibilityDelegateCompat()
            )
        }
    }

    private fun playSong(song: Song) {
        if (selectedSongId == song.id) {
            stopPlayback()
            showMessage("已停止试听")
            return
        }

        releaseAudio()

        try {
            val sampleRate = 22050
            val durationSeconds = 2
            val samples = ShortArray(sampleRate * durationSeconds)

            for (index in samples.indices) {
                val time = index.toDouble() / sampleRate
                val noteIndex = (time * 4).toInt() % 4
                val multiplier = when (noteIndex) {
                    0 -> 1.0
                    1 -> 1.25
                    2 -> 1.5
                    else -> 2.0
                }
                val noteProgress = (time * 4) % 1.0
                val envelope = sin(PI * noteProgress)
                val wave = sin(
                    2.0 * PI * song.previewFrequency * multiplier * time
                )
                samples[index] = (wave * envelope * 2800).toInt().toShort()
            }

            val player = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack = player

            check(player.state == AudioTrack.STATE_INITIALIZED)
            val written = player.write(samples, 0, samples.size)
            check(written == samples.size)

            player.setLoopPoints(0, samples.size, -1)
            player.play()

            selectedSongId = song.id
            trackAdapter.setPlayingSong(song.id)
            binding.shuffleButton.contentDescription =
                "正在试听 ${song.title}，点击随机切歌"

            showMessage("示例试听：${song.title}")
        } catch (_: Exception) {
            stopPlayback()
            showMessage("当前设备无法播放示例音频")
        }
    }

    private fun showSongMenu(anchor: View, song: Song) {
        PopupMenu(this, anchor).apply {
            menu.add(
                0,
                MENU_PLAY,
                0,
                if (selectedSongId == song.id) "停止试听" else "试听"
            )
            menu.add(
                0,
                MENU_FAVORITE,
                1,
                if (favorites.contains(song.id)) "取消收藏" else "收藏歌曲"
            )
            menu.add(0, MENU_INFO, 2, "歌曲信息")

            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_PLAY -> {
                        playSong(song)
                        true
                    }

                    MENU_FAVORITE -> {
                        if (favorites.add(song.id)) {
                            showMessage("已收藏 ${song.title}")
                        } else {
                            favorites.remove(song.id)
                            showMessage("已取消收藏 ${song.title}")
                        }
                        true
                    }

                    MENU_INFO -> {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle(song.title)
                            .setMessage(song.artist)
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

    private fun stopPlayback() {
        releaseAudio()
        selectedSongId = null

        if (::trackAdapter.isInitialized) {
            trackAdapter.setPlayingSong(null)
        }

        if (::binding.isInitialized) {
            binding.shuffleButton.contentDescription = "随机播放今日推荐"
        }
    }

    private fun releaseAudio() {
        audioTrack?.let { player ->
            runCatching { player.stop() }
            player.release()
        }
        audioTrack = null
    }

    private fun showMessage(message: String) {
        toast?.cancel()
        toast = Toast.makeText(this, message, Toast.LENGTH_SHORT)
        toast?.show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLongArray(KEY_FAVORITES, favorites.toLongArray())
        super.onSaveInstanceState(outState)
    }

    override fun onStop() {
        stopPlayback()
        super.onStop()
    }

    override fun onDestroy() {
        toast?.cancel()
        releaseAudio()
        super.onDestroy()
    }

    companion object {
        private const val KEY_FAVORITES = "favorites"
        private const val MENU_PLAY = 1
        private const val MENU_FAVORITE = 2
        private const val MENU_INFO = 3
    }
}

class QuickPickAdapter(
    private val songs: List<Song>,
    private val onSongClick: (Song) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.SongViewHolder>() {

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = songs[position].id

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SongViewHolder {
        val binding = ItemQuickPickBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SongViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        holder.bind(songs[position])
    }

    override fun getItemCount(): Int = songs.size

    inner class SongViewHolder(
        private val binding: ItemQuickPickBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(song: Song) {
            binding.cover.setImageResource(song.coverRes)
            binding.title.text = song.title
            binding.artist.text = song.artist
            binding.root.contentDescription =
                "${song.title}，${song.artist}，点击试听"
            binding.root.setOnClickListener {
                onSongClick(song)
            }
        }
    }
}

class TrackAdapter(
    private val songs: List<Song>,
    private val onSongClick: (Song) -> Unit,
    private val onMoreClick: (View, Song) -> Unit
) : RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {

    private var playingSongId: Long? = null

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = songs[position].id

    fun setPlayingSong(songId: Long?) {
        if (playingSongId == songId) return

        val previousPosition = songs.indexOfFirst { it.id == playingSongId }
        val nextPosition = songs.indexOfFirst { it.id == songId }
        playingSongId = songId

        if (previousPosition >= 0) {
            notifyItemChanged(previousPosition)
        }
        if (nextPosition >= 0) {
            notifyItemChanged(nextPosition)
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(songs[position])
    }

    override fun getItemCount(): Int = songs.size

    inner class TrackViewHolder(
        private val binding: ItemTrackBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(song: Song) {
            val isPlaying = song.id == playingSongId

            binding.cover.setImageResource(song.coverRes)
            binding.title.text = song.title
            binding.artist.text = song.artist
            binding.root.isSelected = isPlaying
            binding.root.contentDescription = if (isPlaying) {
                "${song.title}，正在试听，点击停止"
            } else {
                "${song.title}，${song.artist}，点击试听"
            }

            binding.root.setOnClickListener {
                onSongClick(song)
            }

            binding.moreButton.contentDescription = "${song.title}的选项"
            binding.moreButton.setOnClickListener { anchor ->
                onMoreClick(anchor, song)
            }
        }
    }
}
```

这里的“试听”播放的是本地生成的示例旋律，不是对应歌曲录音，因此不需要网络权限或音频素材。截图外侧的黑色圆角边缘按设备边框处理，没有绘制到页面中。

当前对话环境没有 Android 构建或模拟器工具，以上代码未经过实际编译、运行和截图差异验证；最终像素级验收还需要原始封面、字体文件，以及目标设备的屏幕密度和字体缩放参数。