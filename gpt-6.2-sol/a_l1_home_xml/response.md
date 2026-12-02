下面是一个可独立构建的 Android Views 页面。`Quick Picks` 横向滚动，整页纵向滚动；每日歌单支持打乱顺序，卡片和菜单提供本地 Mock 交互，不请求网络，也不假装播放音频。

**还原口径：**以参考图去掉外侧设备边框后的约 `334dp` 内容宽度为基准。色值是根据聊天中显示的截图估算的，不是对原始设计文件的精确取样；字体使用 Android 系统字体近似。工程不依赖额外图片即可运行。如果在 `app/src/main/assets/pixelmusic_reference.png` 提供与参考图同构图的 `341 × 581` 截图，运行时会裁取截图里可见的封面。第三张封面在图中只露出左侧，未展示的部分无法恢复，代码用镜像补齐。布局预览使用内置矢量封面。

构建环境：JDK 17、Android SDK 35、Gradle 8.9。当前对话中未运行 Gradle 或模拟器验证。

**`settings.gradle.kts`**
```kotlin
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "PixelMusic"
include(":app")
```

**`app/build.gradle.kts`**
```kotlin
plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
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
    buildFeatures { viewBinding = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
}
```

**`app/src/main/AndroidManifest.xml`**
```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:label="PixelMusic" android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity android:name=".MainActivity" android:exported="true">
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
<resources>
    <color name="page">#F9F7ED</color>
    <color name="ink">#1C1A13</color>
    <color name="secondary">#59574D</color>
    <color name="yellow">#F8EDBA</color>
    <color name="olive">#655510</color>
    <color name="soft">#EAE7DC</color>
    <color name="mint">#B8E4C0</color>
    <color name="mint_ink">#163A26</color>
    <color name="daily_left">#6D5E0C</color>
    <color name="daily_right">#355D43</color>
    <color name="daily_body">#F1EFE5</color>
    <color name="row">#F6F4EA</color>
    <color name="cream">#FFFBE9</color>
    <color name="cream_muted">#EFE4BD</color>
    <color name="cover_gold">#F5C47B</color>
    <color name="cover_rose">#EFACB5</color>
    <color name="cover_blue">#A5BEC9</color>
    <color name="cover_green">#BBD4AC</color>
</resources>
```

**`app/src/main/res/values/strings.xml`**
```xml
<resources>
    <string name="app_name">PixelMusic</string>
    <string name="greeting">Glad to see you, Yo! ANSHU.</string>
    <string name="pizza">&#x1F355;</string>
    <string name="quick_picks">Quick Picks</string>
    <string name="your_mix">Your\nMix</string>
    <string name="mix_caption">Today\'s Mix for you</string>
    <string name="daily_mix">DAILY MIX</string>
    <string name="based_on_history">Based on History</string>
    <string name="cloud">Cloud status</string>
    <string name="cloud_message">This demo is offline. No account is connected.</string>
    <string name="settings">Settings</string>
    <string name="shuffle_feedback">Show confirmation after shuffling</string>
    <string name="next_picks">Show more quick picks</string>
    <string name="shuffle">Shuffle daily mix</string>
    <string name="shuffled">Daily Mix shuffled</string>
    <string name="track_options">Options for %1$s</string>
    <string name="track_details">Track details</string>
</resources>
```

**`app/src/main/res/drawable/bg_brand.xml`**
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#22655510">
    <item>
        <shape><solid android:color="@color/yellow" /><corners android:radius="100dp" /></shape>
    </item>
</ripple>
```

**`app/src/main/res/drawable/bg_soft.xml`**
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#221C1A13">
    <item>
        <shape><solid android:color="@color/soft" /><corners android:radius="100dp" /></shape>
    </item>
</ripple>
```

**`app/src/main/res/drawable/bg_shuffle.xml`**
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#33163A26">
    <item><shape android:shape="oval"><solid android:color="@color/mint" /></shape></item>
</ripple>
```

**`app/src/main/res/drawable/bg_cover.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/cover_gold" />
    <corners android:radius="18dp" />
</shape>
```

**`app/src/main/res/drawable/bg_thumb.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/cream" />
    <corners android:radius="7dp" />
</shape>
```

**`app/src/main/res/drawable/bg_disc.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/cream" />
    <stroke android:width="1dp" android:color="@color/cream" />
</shape>
```

**`app/src/main/res/drawable/bg_daily.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/daily_body" />
    <corners android:radius="23dp" />
</shape>
```

**`app/src/main/res/drawable/bg_daily_header.xml`**
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient android:angle="0" android:startColor="@color/daily_left" android:endColor="@color/daily_right" />
    <corners android:topLeftRadius="23dp" android:topRightRadius="23dp" />
</shape>
```

**`app/src/main/res/drawable/bg_track.xml`**
```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#151C1A13">
    <item><shape><solid android:color="@color/row" /><corners android:radius="14dp" /></shape></item>
</ripple>
```

**`app/src/main/res/drawable/ic_brand.xml`**
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp" android:height="22dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="@color/olive" android:strokeWidth="1.8"
        android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M3.3,9.3 L5.3,4.6 Q6.5,2.4 9,3 L14,4.5 Q16,5.1 16,7.2 L20,9.2 Q22,10.4 21,12.7 L19,17.4 Q18,19.5 15.6,19.5 L11.8,21 Q9.6,22 8.1,20 L4.8,18 Q2,17 2.8,14 L3.6,11.8 Q2.6,10.6 3.3,9.3 Z M5,17 L8,9 L13,7 M8,20 L11,12 L16,9 M13,18 L15,14 L18,12" />
</vector>
```

**`app/src/main/res/drawable/ic_cloud.xml`**
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/ink"
        android:pathData="M7,19C3.7,19 1.5,16.9 1.5,14C1.5,11.2 3.5,9 6.2,8.7C7.2,6 9.5,4.5 12.2,4.5C15.5,4.5 18,6.8 18.5,10C20.8,10.3 22.5,12.2 22.5,14.5C22.5,17 20.5,19 18,19Z" />
</vector>
```

**`app/src/main/res/drawable/ic_settings.xml`**
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="@color/ink" android:strokeWidth="1.7"
        android:strokeLineJoin="round"
        android:pathData="M10,3L14,3L14.6,5.8L16.3,6.8L19,5.9L21,9.4L19,11.3L19,12.7L21,14.6L19,18.1L16.3,17.2L14.6,18.2L14,21L10,21L9.4,18.2L7.7,17.2L5,18.1L3,14.6L5,12.7L5,11.3L3,9.4L5,5.9L7.7,6.8L9.4,5.8Z M15,12A3,3 0,1 0,9 12A3,3 0,1 0,15 12Z" />
</vector>
```

**`app/src/main/res/drawable/ic_arrow.xml`**
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="15dp" android:height="15dp" android:viewportWidth="24" android:viewportHeight="24"
    android:autoMirrored="true">
    <path android:fillColor="#00000000" android:strokeColor="@color/secondary" android:strokeWidth="1.7"
        android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M5,12H18M12,6L18,12L12,18" />
</vector>
```

**`app/src/main/res/drawable/ic_shuffle.xml`**
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="27dp" android:height="27dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="@color/mint_ink" android:strokeWidth="2"
        android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M4,19L19,4M14.5,4H19V8.5M4,4L8.5,8.5M15,15L19,19M14.5,19H19V14.5" />
</vector>
```

**`app/src/main/res/drawable/ic_more.xml`**
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="@color/ink" android:strokeWidth="3.5"
        android:strokeLineCap="round" android:pathData="M12,5H12.1M12,12H12.1M12,19H12.1" />
</vector>
```

**`app/src/main/res/drawable/art_fallback.xml`**
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="116dp" android:height="116dp" android:viewportWidth="116" android:viewportHeight="116">
    <path android:fillColor="#55724132" android:pathData="M0,76L31,41L49,63L79,35L116,74V116H0Z" />
    <path android:fillColor="#992B2924" android:pathData="M0,93L21,75L40,89L69,59L116,97V116H0Z" />
    <path android:fillColor="#BAFFFBE9" android:pathData="M88,18A12,12 0,1 0,88 42A12,12 0,1 0,88 18Z" />
    <path android:fillColor="#FFFBE9"
        android:pathData="M53,30V56A7,5 0,1 1,49 51.5V34L66,30V51A7,5 0,1 1,62 46.5V34Z" />
</vector>
```

**`app/src/main/res/layout/activity_main.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/page_scroll" android:layout_width="match_parent"
    android:layout_height="match_parent" android:background="@color/page"
    android:fillViewport="true" android:scrollbars="none"
    tools:context=".MainActivity" tools:theme="@android:style/Theme.Material.Light.NoActionBar">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent" android:layout_height="wrap_content">

        <TextView
            android:id="@+id/brand" android:layout_width="wrap_content" android:layout_height="37dp"
            android:layout_marginStart="12dp" android:layout_marginTop="3dp"
            android:background="@drawable/bg_brand" android:drawableStart="@drawable/ic_brand"
            android:drawablePadding="6dp" android:paddingStart="15dp" android:paddingEnd="14dp"
            android:gravity="center_vertical" android:includeFontPadding="false"
            android:fontFamily="sans-serif" android:textStyle="bold"
            android:text="@string/app_name" android:textColor="@color/ink" android:textSize="16sp"
            app:layout_constraintStart_toStartOf="parent" app:layout_constraintTop_toTopOf="parent" />

        <ImageButton
            android:id="@+id/settings_button" android:layout_width="33dp" android:layout_height="33dp"
            android:layout_marginEnd="12dp" android:background="@drawable/bg_brand"
            android:contentDescription="@string/settings" android:scaleType="center"
            android:src="@drawable/ic_settings"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/brand" app:layout_constraintBottom_toBottomOf="@id/brand" />

        <ImageButton
            android:id="@+id/cloud_button" android:layout_width="33dp" android:layout_height="33dp"
            android:layout_marginEnd="7dp" android:background="@drawable/bg_brand"
            android:contentDescription="@string/cloud" android:scaleType="center"
            android:src="@drawable/ic_cloud"
            app:layout_constraintEnd_toStartOf="@id/settings_button"
            app:layout_constraintTop_toTopOf="@id/brand" app:layout_constraintBottom_toBottomOf="@id/brand" />

        <TextView
            android:id="@+id/greeting" android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:layout_marginStart="15dp" android:layout_marginTop="12dp"
            android:fontFamily="sans-serif" android:includeFontPadding="false" android:minHeight="24dp"
            android:gravity="center_vertical" android:text="@string/greeting"
            android:textColor="@color/ink" android:textSize="20sp" android:textStyle="bold"
            app:layout_constrainedWidth="true" app:layout_constraintHorizontal_chainStyle="packed"
            app:layout_constraintHorizontal_bias="0" app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toStartOf="@+id/pizza" app:layout_constraintTop_toBottomOf="@id/brand" />

        <TextView
            android:id="@id/pizza" android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:layout_marginStart="5dp" android:layout_marginEnd="12dp"
            android:includeFontPadding="false" android:importantForAccessibility="no"
            android:text="@string/pizza" android:textSize="19sp"
            app:layout_constraintStart_toEndOf="@id/greeting" app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintBaseline_toBaselineOf="@id/greeting" />

        <ImageButton
            android:id="@+id/next_button" android:layout_width="49dp" android:layout_height="32dp"
            android:layout_marginTop="19dp" android:layout_marginEnd="11dp"
            android:background="@drawable/bg_soft" android:src="@drawable/ic_arrow"
            android:contentDescription="@string/next_picks" android:scaleType="center"
            app:layout_constraintTop_toBottomOf="@id/greeting" app:layout_constraintEnd_toEndOf="parent" />

        <TextView
            android:id="@+id/quick_title" android:layout_width="0dp" android:layout_height="wrap_content"
            android:layout_marginStart="15dp" android:layout_marginEnd="8dp"
            android:includeFontPadding="false" android:fontFamily="sans-serif-medium"
            android:text="@string/quick_picks" android:textColor="@color/ink" android:textSize="19sp"
            app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toStartOf="@id/next_button"
            app:layout_constraintTop_toTopOf="@id/next_button" app:layout_constraintBottom_toBottomOf="@id/next_button" />

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/quick_list" android:layout_width="0dp" android:layout_height="wrap_content"
            android:layout_marginTop="9dp" android:clipToPadding="false"
            android:paddingStart="12dp" android:paddingEnd="3dp" android:orientation="horizontal"
            android:overScrollMode="never" app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/next_button"
            tools:itemCount="4" tools:listitem="@layout/item_quick_pick" />

        <TextView
            android:id="@+id/mix_title" android:layout_width="0dp" android:layout_height="wrap_content"
            android:layout_marginStart="22dp" android:layout_marginTop="32dp" android:layout_marginEnd="12dp"
            android:fontFamily="sans-serif-black" android:includeFontPadding="false"
            android:lineSpacingExtra="-5dp" android:textScaleX="1.22"
            android:text="@string/your_mix" android:textColor="@color/ink" android:textSize="32sp"
            app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toStartOf="@+id/shuffle_button"
            app:layout_constraintTop_toBottomOf="@id/quick_list" />

        <ImageButton
            android:id="@id/shuffle_button" android:layout_width="74dp" android:layout_height="74dp"
            android:layout_marginEnd="21dp" android:background="@drawable/bg_shuffle"
            android:elevation="5dp" android:contentDescription="@string/shuffle"
            android:scaleType="center" android:src="@drawable/ic_shuffle"
            app:layout_constraintTop_toTopOf="@id/mix_title" app:layout_constraintEnd_toEndOf="parent" />

        <TextView
            android:id="@+id/mix_caption" android:layout_width="0dp" android:layout_height="wrap_content"
            android:layout_marginStart="27dp" android:layout_marginTop="7dp" android:layout_marginEnd="8dp"
            android:includeFontPadding="false" android:text="@string/mix_caption"
            android:textColor="@color/secondary" android:textSize="13sp"
            app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toStartOf="@id/shuffle_button"
            app:layout_constraintTop_toBottomOf="@id/mix_title" />

        <androidx.constraintlayout.widget.Barrier
            android:id="@+id/mix_bottom" android:layout_width="wrap_content" android:layout_height="wrap_content"
            app:barrierDirection="bottom" app:constraint_referenced_ids="mix_caption,shuffle_button" />

        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/daily_panel" android:layout_width="0dp" android:layout_height="wrap_content"
            android:layout_marginStart="12dp" android:layout_marginEnd="12dp"
            android:layout_marginTop="38dp" android:layout_marginBottom="16dp"
            android:background="@drawable/bg_daily"
            app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/mix_bottom" app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintVertical_bias="0">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/daily_header" android:layout_width="0dp" android:layout_height="wrap_content"
                android:minHeight="62dp" android:background="@drawable/bg_daily_header"
                app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <TextView
                    android:id="@+id/daily_title" android:layout_width="0dp" android:layout_height="wrap_content"
                    android:layout_marginStart="17dp" android:layout_marginTop="10dp" android:layout_marginEnd="8dp"
                    android:fontFamily="sans-serif-black" android:includeFontPadding="false"
                    android:textScaleX="1.12" android:text="@string/daily_mix"
                    android:textColor="@color/cream" android:textSize="19sp"
                    app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toStartOf="@+id/cover_back"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/daily_caption" android:layout_width="0dp" android:layout_height="wrap_content"
                    android:layout_marginTop="2dp" android:layout_marginEnd="8dp" android:layout_marginBottom="9dp"
                    android:includeFontPadding="false" android:text="@string/based_on_history"
                    android:textColor="@color/cream_muted" android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="@id/daily_title"
                    app:layout_constraintEnd_toStartOf="@id/cover_back"
                    app:layout_constraintTop_toBottomOf="@id/daily_title"
                    app:layout_constraintBottom_toBottomOf="parent" app:layout_constraintVertical_bias="0" />

                <ImageView
                    android:id="@id/cover_back" android:layout_width="27dp" android:layout_height="27dp"
                    android:layout_marginEnd="20dp" android:rotation="-12" android:padding="1dp"
                    android:background="@drawable/bg_disc" android:clipToOutline="true"
                    android:importantForAccessibility="no" android:scaleType="centerCrop" android:src="@drawable/art_fallback"
                    app:layout_constraintEnd_toStartOf="@+id/cover_front"
                    app:layout_constraintTop_toTopOf="parent" app:layout_constraintBottom_toBottomOf="parent" />

                <ImageView
                    android:id="@+id/cover_middle" android:layout_width="31dp" android:layout_height="31dp"
                    android:layout_marginEnd="29dp" android:translationY="-3dp" android:padding="1dp"
                    android:background="@drawable/bg_disc" android:clipToOutline="true"
                    android:importantForAccessibility="no" android:scaleType="centerCrop" android:src="@drawable/art_fallback"
                    app:layout_constraintEnd_toEndOf="@id/cover_front"
                    app:layout_constraintTop_toTopOf="parent" app:layout_constraintBottom_toBottomOf="parent" />

                <ImageView
                    android:id="@id/cover_front" android:layout_width="38dp" android:layout_height="38dp"
                    android:layout_marginEnd="12dp" android:padding="1dp"
                    android:background="@drawable/bg_disc" android:clipToOutline="true"
                    android:importantForAccessibility="no" android:scaleType="centerCrop" android:src="@drawable/art_fallback"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" app:layout_constraintBottom_toBottomOf="parent" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/daily_list" android:layout_width="0dp" android:layout_height="wrap_content"
                android:paddingStart="7dp" android:paddingEnd="7dp" android:paddingTop="7dp" android:paddingBottom="2dp"
                android:nestedScrollingEnabled="false" android:orientation="vertical"
                android:overScrollMode="never" app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/daily_header" app:layout_constraintBottom_toBottomOf="parent"
                tools:itemCount="3" tools:listitem="@layout/item_daily_track" />

        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

**`app/src/main/res/layout/item_quick_pick.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="116dp" android:layout_height="wrap_content"
    android:layout_marginEnd="9dp" android:paddingBottom="2dp"
    android:focusable="true" android:clickable="true"
    android:foreground="?android:attr/selectableItemBackground">

    <ImageView
        android:id="@+id/art" android:layout_width="0dp" android:layout_height="116dp"
        android:background="@drawable/bg_cover" android:clipToOutline="true"
        android:importantForAccessibility="no" android:scaleType="centerCrop"
        android:src="@drawable/art_fallback"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent" />

    <TextView
        android:id="@+id/title" android:layout_width="0dp" android:layout_height="wrap_content"
        android:layout_marginStart="3dp" android:layout_marginEnd="2dp" android:layout_marginTop="5dp"
        android:maxLines="1" android:ellipsize="end" android:includeFontPadding="false"
        android:textStyle="bold" android:textColor="@color/ink" android:textSize="13sp"
        app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/art" tools:text="Jind Mahi (Remix)" />

    <TextView
        android:id="@+id/artist" android:layout_width="0dp" android:layout_height="wrap_content"
        android:layout_marginTop="2dp" android:maxLines="1" android:ellipsize="end"
        android:includeFontPadding="false" android:textColor="@color/secondary" android:textSize="11sp"
        app:layout_constraintStart_toStartOf="@id/title" app:layout_constraintEnd_toEndOf="@id/title"
        app:layout_constraintTop_toBottomOf="@id/title" app:layout_constraintBottom_toBottomOf="parent"
        tools:text="Mastane, Raaginder, PAV4N" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/res/layout/item_daily_track.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent" android:layout_height="wrap_content"
    android:layout_marginBottom="5dp" android:minHeight="56dp"
    android:background="@drawable/bg_track" android:clickable="true" android:focusable="true">

    <ImageView
        android:id="@+id/art" android:layout_width="39dp" android:layout_height="39dp"
        android:layout_marginStart="9dp" android:background="@drawable/bg_thumb" android:clipToOutline="true"
        android:importantForAccessibility="no" android:scaleType="centerCrop" android:src="@drawable/art_fallback"
        app:layout_constraintStart_toStartOf="parent" app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent" />

    <LinearLayout
        android:layout_width="0dp" android:layout_height="wrap_content"
        android:layout_marginStart="10dp" android:layout_marginEnd="8dp"
        android:orientation="vertical" android:paddingTop="6dp" android:paddingBottom="6dp"
        app:layout_constraintStart_toEndOf="@id/art" app:layout_constraintEnd_toStartOf="@+id/more"
        app:layout_constraintTop_toTopOf="parent" app:layout_constraintBottom_toBottomOf="parent">

        <TextView
            android:id="@+id/title" android:layout_width="match_parent" android:layout_height="wrap_content"
            android:maxLines="1" android:ellipsize="end" android:includeFontPadding="false"
            android:textColor="@color/ink" android:textSize="14sp" android:textStyle="bold"
            tools:text="Attach" />

        <TextView
            android:id="@+id/artist" android:layout_width="match_parent" android:layout_height="wrap_content"
            android:layout_marginTop="2dp" android:maxLines="1" android:ellipsize="end"
            android:includeFontPadding="false" android:textColor="@color/secondary" android:textSize="13sp"
            tools:text="Sidhu Moose Wala, Steel Banglez, Fredo" />

    </LinearLayout>

    <ImageButton
        android:id="@id/more" android:layout_width="27dp" android:layout_height="27dp"
        android:layout_marginEnd="12dp" android:background="@drawable/bg_soft"
        android:contentDescription="@string/track_details" android:scaleType="center" android:src="@drawable/ic_more"
        app:layout_constraintEnd_toEndOf="parent" app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/java/com/example/pixelmusic/MainActivity.kt`**
```kotlin
package com.example.pixelmusic

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemDailyTrackBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import java.io.IOException
import kotlin.math.roundToInt

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding
    private val preferences by lazy { getSharedPreferences("pixelmusic", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configureInsets()

        val art = CoverArt(this)
        val quickPicks = QuickPickAdapter(art, ::showTrack)
        val dailyMix = DailyTrackAdapter(art, ::showTrack, ::showTrackMenu)
        binding.quickList.adapter = quickPicks
        binding.dailyList.adapter = dailyMix

        val byId = dailyTracks.associateBy(Track::id)
        var dailyOrder = savedInstanceState?.getStringArrayList(STATE_ORDER)
            ?.mapNotNull { byId[it] }
            ?.takeIf { it.size == dailyTracks.size }
            ?: dailyTracks

        quickPicks.submitList(quickTracks)
        dailyMix.submitList(dailyOrder)

        art.bind(binding.coverBack, "sticker_back", R.color.cover_rose, tintBackground = false)
        art.bind(binding.coverMiddle, "sticker_middle", R.color.cover_blue, tintBackground = false)
        art.bind(binding.coverFront, "sticker_front", R.color.cover_gold, tintBackground = false)

        binding.nextButton.setOnClickListener {
            val layout = binding.quickList.layoutManager as LinearLayoutManager
            val last = layout.findLastCompletelyVisibleItemPosition()
            val target = when {
                last == RecyclerView.NO_POSITION -> 0
                last >= quickPicks.itemCount - 1 -> 0
                else -> last + 1
            }
            if (quickPicks.itemCount > 0) binding.quickList.smoothScrollToPosition(target)
        }

        binding.shuffleButton.setOnClickListener {
            val shuffled = dailyOrder.shuffled()
            dailyOrder = if (shuffled == dailyOrder) shuffled.drop(1) + shuffled.first() else shuffled
            dailyMix.submitList(dailyOrder)
            if (preferences.getBoolean(PREF_SHUFFLE_FEEDBACK, true)) {
                Toast.makeText(this, R.string.shuffled, Toast.LENGTH_SHORT).show()
            }
        }

        binding.cloudButton.setOnClickListener {
            AlertDialog.Builder(this).setTitle(R.string.cloud).setMessage(R.string.cloud_message)
                .setPositiveButton(android.R.string.ok, null).show()
        }

        binding.settingsButton.setOnClickListener { showSettings() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        val adapter = binding.dailyList.adapter as DailyTrackAdapter
        outState.putStringArrayList(STATE_ORDER, ArrayList(adapter.currentList.map(Track::id)))
        super.onSaveInstanceState(outState)
    }

    private fun configureInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val safe = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(left = safe.left, top = safe.top, right = safe.right, bottom = safe.bottom)
            windowInsets
        }
        WindowCompat.getInsetsController(window, binding.root).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun showSettings() {
        val options = arrayOf(getString(R.string.shuffle_feedback))
        val checked = booleanArrayOf(preferences.getBoolean(PREF_SHUFFLE_FEEDBACK, true))
        AlertDialog.Builder(this).setTitle(R.string.settings)
            .setMultiChoiceItems(options, checked) { _, _, enabled ->
                preferences.edit().putBoolean(PREF_SHUFFLE_FEEDBACK, enabled).apply()
            }
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun showTrack(track: Track) {
        AlertDialog.Builder(this).setTitle(track.title).setMessage(track.artist)
            .setPositiveButton(android.R.string.ok, null).show()
    }

    private fun showTrackMenu(anchor: View, track: Track) {
        PopupMenu(this, anchor).apply {
            menu.add(R.string.track_details)
            setOnMenuItemClickListener {
                showTrack(track)
                true
            }
            show()
        }
    }

    private companion object {
        const val STATE_ORDER = "daily_order"
        const val PREF_SHUFFLE_FEEDBACK = "shuffle_feedback"
    }
}

private data class Track(val id: String, val title: String, val artist: String, val coverColor: Int)

private val quickTracks = listOf(
    Track("jind", "Jind Mahi (Remix)", "Mastane, Raaginder, PAV4N", R.color.cover_gold),
    Track("zikar", "Zikar", "Rito Riba, Saaheal", R.color.cover_rose),
    Track("mangda", "Mangda Wa", "Talwiinder, Kidjaywest", R.color.cover_blue),
    Track("khayaal", "Khayaal", "Talwiinder, NDS", R.color.cover_green),
    Track("afreen", "Afreen Afreen", "Rahat Fateh Ali Khan, Momina Mustehsan", R.color.cover_gold)
)

private val dailyTracks = listOf(
    Track("attach", "Attach", "Sidhu Moose Wala, Steel Banglez, Fredo", R.color.cover_rose),
    Track("levels", "Levels", "Sidhu Moose Wala, Sunny Malton", R.color.cover_blue),
    Track("same_beef", "Same Beef", "Bohemia, Sidhu Moose Wala", R.color.cover_green)
)

private object TrackDiff : DiffUtil.ItemCallback<Track>() {
    override fun areItemsTheSame(oldItem: Track, newItem: Track) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Track, newItem: Track) = oldItem == newItem
}

private class QuickPickAdapter(
    private val art: CoverArt,
    private val onClick: (Track) -> Unit
) : ListAdapter<Track, QuickPickAdapter.Holder>(TrackDiff) {

    class Holder(val binding: ItemQuickPickBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemQuickPickBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val track = getItem(position)
        with(holder.binding) {
            title.text = track.title
            artist.text = track.artist
            this@QuickPickAdapter.art.bind(art, track.id, track.coverColor)
            root.setOnClickListener { onClick(track) }
        }
    }
}

private class DailyTrackAdapter(
    private val art: CoverArt,
    private val onClick: (Track) -> Unit,
    private val onMore: (View, Track) -> Unit
) : ListAdapter<Track, DailyTrackAdapter.Holder>(TrackDiff) {

    class Holder(val binding: ItemDailyTrackBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemDailyTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val track = getItem(position)
        with(holder.binding) {
            title.text = track.title
            artist.text = track.artist
            this@DailyTrackAdapter.art.bind(art, track.id, track.coverColor)
            more.contentDescription = root.context.getString(R.string.track_options, track.title)
            more.setOnClickListener { onMore(it, track) }
            root.setOnClickListener { onClick(track) }
        }
    }
}

private class CoverArt(activity: Activity) {
    private val images: Map<String, Bitmap> = try {
        activity.assets.open("pixelmusic_reference.png").use { stream ->
            BitmapFactory.decodeStream(stream)?.let(::extractCovers).orEmpty()
        }
    } catch (_: IOException) {
        emptyMap()
    }

    fun bind(view: ImageView, key: String, fallbackColor: Int, tintBackground: Boolean = true) {
        val bitmap = images[key]
        view.backgroundTintList = if (bitmap == null && tintBackground) {
            ColorStateList.valueOf(ContextCompat.getColor(view.context, fallbackColor))
        } else {
            null
        }
        if (bitmap == null) view.setImageResource(R.drawable.art_fallback) else view.setImageBitmap(bitmap)
    }

    private fun extractCovers(source: Bitmap): Map<String, Bitmap> {
        fun crop(left: Int, top: Int, right: Int, bottom: Int): Bitmap {
            val x = (left * source.width / 341f).roundToInt().coerceIn(0, source.width - 1)
            val y = (top * source.height / 581f).roundToInt().coerceIn(0, source.height - 1)
            val r = (right * source.width / 341f).roundToInt().coerceIn(x + 1, source.width)
            val b = (bottom * source.height / 581f).roundToInt().coerceIn(y + 1, source.height)
            return Bitmap.createBitmap(source, x, y, r - x, b - y)
        }

        return mapOf(
            "jind" to crop(16, 138, 132, 254),
            "zikar" to crop(141, 138, 257, 254),
            "mangda" to fillPartialCover(crop(272, 143, 338, 248)),
            "attach" to crop(32, 519, 71, 558),
            "sticker_back" to crop(234, 460, 261, 487),
            "sticker_middle" to crop(252, 454, 283, 485),
            "sticker_front" to crop(275, 452, 313, 490)
        )
    }

    private fun fillPartialCover(partial: Bitmap): Bitmap {
        val side = partial.height.coerceAtLeast(partial.width)
        val output = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val destination = Rect(0, 0, partial.width, side)
        canvas.drawBitmap(partial, null, destination, null)
        canvas.save()
        canvas.translate(partial.width * 2f, 0f)
        canvas.scale(-1f, 1f)
        canvas.drawBitmap(partial, null, destination, null)
        canvas.restore()
        return output
    }
}
```