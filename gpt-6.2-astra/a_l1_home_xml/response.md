按参考图的 **341 × 581 px** 建立预览基准，取 `1 px = 1 dp`、字体缩放 `1.0`。这样第一张封面从 `x = 16dp` 开始，尺寸为 `116dp × 116dp`，`Your Mix` 从 `y = 322dp` 开始，Daily Mix 卡片从 `y = 442dp` 开始。截图没有携带设备 density 和字体文件，所以这些是复原尺寸，文字使用系统 Roboto 近似。

**封面使用你提供的截图本身。** 将原图保存到工程根目录为 `reference.png`，执行一次下面的素材脚本。它会裁出封面、品牌图标和 Daily Mix 封面组，同时从指定像素读取背景、按钮和渐变色并写回 `colors.xml`。页面离线运行，标题、列表、按钮、渐变和滚动都由原生 View 实现。第三张封面的右侧在原图中被截断，脚本用镜像补齐横滑后才会显示的部分。

工程配置使用 **JDK 17、Gradle 8.7、Android SDK 35**。以下路径均相对工程根目录。这里未执行 Android 编译或设备截图比对。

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
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
}
```

### `gradle.properties`

```properties
android.useAndroidX=true
android.suppressUnsupportedCompileSdk=35
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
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
        minSdk = 26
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
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
}
```

### `app/src/main/AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:label="PixelMusic"
        android:theme="@android:style/Theme.Material.Light.NoActionBar.Fullscreen">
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

### `tools/extract_artwork.py`

在工程根目录执行 `python -m pip install Pillow`，然后执行 `python tools/extract_artwork.py`。脚本输出的 PNG 放在 `drawable-nodpi`，由布局决定显示尺寸。

```python
from pathlib import Path
from statistics import median
import xml.etree.ElementTree as ET

from PIL import Image, ImageOps


ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
OUTPUT = RES / "drawable-nodpi"


def main():
    with Image.open(ROOT / "reference.png") as source:
        image = source.convert("RGB")

    if image.size != (341, 581):
        raise ValueError(f"需要 341 × 581 的参考图，当前尺寸为 {image.size}")

    OUTPUT.mkdir(parents=True, exist_ok=True)
    regions = {
        "cover_jind": (16, 138, 132, 254),
        "cover_zikar": (141, 138, 257, 254),
        "cover_attach": (32, 518, 72, 560),
        "mix_collage": (232, 452, 315, 491),
        "brand_mark": (31, 12, 54, 35),
        "cloud_mark": (260, 16, 279, 32),
        "settings_mark": (301, 15, 318, 32),
    }
    for name, bounds in regions.items():
        image.crop(bounds).save(OUTPUT / f"{name}.png")

    visible = image.crop((272, 143, 338, 248))
    cover = Image.new("RGB", (105, 105))
    cover.paste(visible, (0, 0))
    missing_width = cover.width - visible.width
    extension = ImageOps.mirror(visible).crop((0, 0, missing_width, 105))
    cover.paste(extension, (visible.width, 0))
    cover.save(OUTPUT / "cover_mangda.png")

    samples = {
        "page": (160, 90),
        "frame": (1, 300),
        "butter": (135, 22),
        "neutral": (289, 111),
        "mint": (260, 359),
        "daily_start": (18, 488),
        "daily_end": (323, 487),
        "daily_body": (170, 508),
        "track_surface": (185, 530),
    }
    colors_file = RES / "values/colors.xml"
    tree = ET.parse(colors_file)
    for color in tree.getroot().findall("color"):
        name = color.attrib["name"]
        if name in samples:
            x, y = samples[name]
            pixels = list(image.crop((x - 1, y - 1, x + 2, y + 2)).getdata())
            rgb = [int(median(channel)) for channel in zip(*pixels)]
            color.text = "#{:02X}{:02X}{:02X}".format(*rgb)
    ET.indent(tree, space="    ")
    tree.write(colors_file, encoding="utf-8", xml_declaration=True)


if __name__ == "__main__":
    main()
```

### `app/src/main/res/values/colors.xml`

以下是初始色值。脚本运行后，上述九个采样区域使用截图的实际 RGB 值，每个区域取 `3 × 3 px` 中位数，减小压缩噪点的影响。

```xml
<resources>
    <color name="page">#FBF9EF</color>
    <color name="frame">#1B191E</color>
    <color name="ink">#201C15</color>
    <color name="muted">#615D52</color>
    <color name="butter">#FAEDB6</color>
    <color name="neutral">#EBE8DE</color>
    <color name="mint">#BBE4C2</color>
    <color name="shuffle_ink">#102A16</color>
    <color name="daily_start">#706009</color>
    <color name="daily_end">#3C6244</color>
    <color name="daily_body">#F0EDE3</color>
    <color name="track_surface">#F7F4EB</color>
    <color name="on_daily">#FFFCED</color>
</resources>
```

### `app/src/main/res/values/styles.xml`

```xml
<resources>
    <style name="MusicText" parent="@android:style/Widget.TextView">
        <item name="android:fontFamily">sans-serif</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:includeFontPadding">false</item>
        <item name="android:gravity">center_vertical</item>
    </style>

    <style name="MusicTitle" parent="MusicText">
        <item name="android:textStyle">bold</item>
        <item name="android:letterSpacing">-0.02</item>
    </style>

    <style name="MusicCaption" parent="MusicText">
        <item name="android:textColor">@color/muted</item>
        <item name="android:textSize">13sp</item>
    </style>

    <style name="TopAction">
        <item name="android:layout_width">34dp</item>
        <item name="android:layout_height">34dp</item>
        <item name="android:background">@drawable/bg_butter</item>
        <item name="android:scaleType">fitCenter</item>
        <item name="android:padding">8dp</item>
        <item name="android:foreground">?android:attr/selectableItemBackgroundBorderless</item>
    </style>
</resources>
```

### `app/src/main/res/drawable/bg_page.xml`

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/page" />
    <corners android:topLeftRadius="30dp" android:topRightRadius="30dp" />
</shape>
```

### `app/src/main/res/drawable/bg_butter.xml`

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/butter" />
    <corners android:radius="24dp" />
</shape>
```

### `app/src/main/res/drawable/bg_neutral.xml`

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/neutral" />
    <corners android:radius="24dp" />
</shape>
```

### `app/src/main/res/drawable/bg_shuffle.xml`

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint" />
</shape>
```

### `app/src/main/res/drawable/bg_daily_header.xml`

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="0"
        android:startColor="@color/daily_start"
        android:endColor="@color/daily_end" />
    <corners android:topLeftRadius="23dp" android:topRightRadius="23dp" />
</shape>
```

### `app/src/main/res/drawable/bg_daily_body.xml`

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/daily_body" />
    <corners android:radius="23dp" />
</shape>
```

### `app/src/main/res/drawable/bg_track.xml`

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/track_surface" />
    <corners android:radius="10dp" />
</shape>
```

### `app/src/main/res/drawable/bg_cover.xml`

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/neutral" />
    <corners android:radius="17dp" />
</shape>
```

### `app/src/main/res/drawable/ic_arrow.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/muted"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M5,12H18M12,6L18,12L12,18" />
</vector>
```

### `app/src/main/res/drawable/ic_shuffle.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/shuffle_ink"
        android:strokeWidth="2.3"
        android:strokeLineCap="square"
        android:strokeLineJoin="miter"
        android:pathData="M4,4L9,9M4,20L20,4M15,4H20V9M15,15L20,20M15,20H20V15" />
</vector>
```

### `app/src/main/res/drawable/ic_more.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp"
    android:viewportWidth="16" android:viewportHeight="16">
    <path
        android:fillColor="@color/ink"
        android:pathData="M8,1.5a1.5,1.5 0,1 1,0 3a1.5,1.5 0,1 1,0 -3M8,6.5a1.5,1.5 0,1 1,0 3a1.5,1.5 0,1 1,0 -3M8,11.5a1.5,1.5 0,1 1,0 3a1.5,1.5 0,1 1,0 -3" />
</vector>
```

### `app/src/main/res/layout/activity_main.xml`

```xml
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/frame"
    android:paddingLeft="4dp"
    android:paddingTop="2dp"
    android:paddingRight="3dp"
    tools:context=".MainActivity"
    tools:layout_width="341dp"
    tools:layout_height="581dp">

    <ScrollView
        android:id="@+id/page"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@drawable/bg_page"
        android:fillViewport="true"
        android:scrollbars="none">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingBottom="16dp">

            <LinearLayout
                android:id="@+id/brand"
                android:layout_width="140dp"
                android:layout_height="37dp"
                android:layout_marginStart="12dp"
                android:layout_marginTop="3dp"
                android:background="@drawable/bg_butter"
                android:gravity="center"
                android:orientation="horizontal"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:layout_width="23dp"
                    android:layout_height="23dp"
                    android:importantForAccessibility="no"
                    android:src="@drawable/brand_mark" />

                <TextView
                    style="@style/MusicTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:text="PixelMusic"
                    android:textSize="16sp" />
            </LinearLayout>

            <ImageButton
                android:id="@+id/settings"
                style="@style/TopAction"
                android:layout_marginEnd="12dp"
                android:contentDescription="Settings"
                android:src="@drawable/settings_mark"
                app:layout_constraintBottom_toBottomOf="@id/brand"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/brand" />

            <ImageButton
                android:id="@+id/cloud"
                style="@style/TopAction"
                android:layout_marginEnd="6dp"
                android:contentDescription="Cloud library"
                android:src="@drawable/cloud_mark"
                app:layout_constraintBottom_toBottomOf="@id/settings"
                app:layout_constraintEnd_toStartOf="@id/settings"
                app:layout_constraintTop_toTopOf="@id/settings" />

            <TextView
                android:id="@+id/greeting"
                style="@style/MusicTitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="15dp"
                android:layout_marginTop="11dp"
                android:layout_marginEnd="8dp"
                android:minHeight="27dp"
                android:text="Glad to see you, Yo! ANSHU. 🍕"
                android:textSize="20sp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/brand" />

            <ImageButton
                android:id="@+id/nextPick"
                android:layout_width="49dp"
                android:layout_height="31dp"
                android:layout_marginTop="17dp"
                android:layout_marginEnd="10dp"
                android:background="@drawable/bg_neutral"
                android:contentDescription="Next quick pick"
                android:padding="8dp"
                android:scaleType="fitCenter"
                android:src="@drawable/ic_arrow"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/greeting" />

            <TextView
                style="@style/MusicTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Quick Picks"
                android:textSize="18sp"
                app:layout_constraintBottom_toBottomOf="@id/nextPick"
                app:layout_constraintStart_toStartOf="@id/greeting"
                app:layout_constraintTop_toTopOf="@id/nextPick" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/picks"
                android:layout_width="0dp"
                android:layout_height="157dp"
                android:layout_marginTop="10dp"
                android:clipToPadding="false"
                android:orientation="horizontal"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:scrollbars="none"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/nextPick"
                tools:itemCount="3"
                tools:listitem="@layout/item_pick" />

            <LinearLayout
                android:id="@+id/mixLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="22dp"
                android:layout_marginTop="27dp"
                android:orientation="vertical"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/picks">

                <TextView
                    style="@style/MusicTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:lineSpacingExtra="-5sp"
                    android:text="Your\nMix"
                    android:textScaleX="1.48"
                    android:textSize="31sp" />

                <TextView
                    style="@style/MusicCaption"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="5dp"
                    android:layout_marginTop="5dp"
                    android:text="Today's Mix for you" />
            </LinearLayout>

            <ImageButton
                android:id="@+id/shuffle"
                android:layout_width="74dp"
                android:layout_height="74dp"
                android:layout_marginEnd="21dp"
                android:background="@drawable/bg_shuffle"
                android:contentDescription="Shuffle daily mix"
                android:elevation="5dp"
                android:padding="25dp"
                android:scaleType="fitCenter"
                android:src="@drawable/ic_shuffle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/mixLabel" />

            <androidx.constraintlayout.widget.Barrier
                android:id="@+id/mixBottom"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                app:barrierDirection="bottom"
                app:constraint_referenced_ids="shuffle,mixLabel" />

            <LinearLayout
                android:id="@+id/dailyCard"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_marginTop="36dp"
                android:layout_marginEnd="12dp"
                android:background="@drawable/bg_daily_body"
                android:orientation="vertical"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/mixBottom">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="62dp"
                    android:background="@drawable/bg_daily_header">

                    <TextView
                        android:id="@+id/dailyTitle"
                        style="@style/MusicTitle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="17dp"
                        android:layout_marginTop="10dp"
                        android:text="DAILY MIX"
                        android:textColor="@color/on_daily"
                        android:textScaleX="1.36"
                        android:textSize="19sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        style="@style/MusicText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="1dp"
                        android:text="Based on History"
                        android:textColor="@color/on_daily"
                        android:textSize="13sp"
                        app:layout_constraintStart_toStartOf="@id/dailyTitle"
                        app:layout_constraintTop_toBottomOf="@id/dailyTitle" />

                    <ImageView
                        android:layout_width="83dp"
                        android:layout_height="39dp"
                        android:layout_marginEnd="11dp"
                        android:importantForAccessibility="no"
                        android:src="@drawable/mix_collage"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />
                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/tracks"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:nestedScrollingEnabled="false"
                    android:orientation="vertical"
                    android:paddingStart="6dp"
                    android:paddingTop="8dp"
                    android:paddingEnd="6dp"
                    android:paddingBottom="6dp"
                    app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                    tools:itemCount="3"
                    tools:listitem="@layout/item_track" />
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>
    </ScrollView>
</FrameLayout>
```

### `app/src/main/res/layout/item_pick.xml`

```xml
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="116dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="10dp"
    android:orientation="vertical">

    <ImageView
        android:id="@+id/art"
        android:layout_width="116dp"
        android:layout_height="116dp"
        android:background="@drawable/bg_cover"
        android:clipToOutline="true"
        android:importantForAccessibility="no"
        android:scaleType="centerCrop"
        tools:src="@drawable/cover_jind" />

    <TextView
        android:id="@+id/title"
        style="@style/MusicTitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginStart="3dp"
        android:layout_marginTop="5dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textSize="13.5sp"
        tools:text="Jind Mahi (Remix)" />

    <TextView
        android:id="@+id/artist"
        style="@style/MusicCaption"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginStart="3dp"
        android:layout_marginTop="1dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textSize="11.5sp"
        tools:text="Mastane, Raaginder" />
</LinearLayout>
```

### `app/src/main/res/layout/item_track.xml`

```xml
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="56dp"
    android:layout_marginBottom="3dp"
    android:background="@drawable/bg_track">

    <ImageView
        android:id="@+id/art"
        android:layout_width="40dp"
        android:layout_height="42dp"
        android:layout_marginStart="10dp"
        android:importantForAccessibility="no"
        android:scaleType="centerCrop"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:src="@drawable/cover_attach" />

    <ImageButton
        android:id="@+id/more"
        android:layout_width="26dp"
        android:layout_height="28dp"
        android:layout_marginEnd="12dp"
        android:background="@drawable/bg_neutral"
        android:contentDescription="Track options"
        android:padding="6dp"
        android:scaleType="fitCenter"
        android:src="@drawable/ic_more"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/title"
        style="@style/MusicTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:layout_marginEnd="7dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textSize="14sp"
        app:layout_constraintBottom_toTopOf="@id/artist"
        app:layout_constraintEnd_toStartOf="@id/more"
        app:layout_constraintStart_toEndOf="@id/art"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintVertical_chainStyle="packed"
        tools:text="Attach" />

    <TextView
        android:id="@+id/artist"
        style="@style/MusicCaption"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="1dp"
        android:ellipsize="end"
        android:maxLines="1"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="@id/title"
        app:layout_constraintStart_toStartOf="@id/title"
        app:layout_constraintTop_toBottomOf="@id/title"
        tools:text="Sidhu Moose Wala, Steel Banglez" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/java/com/example/pixelmusic/MainActivity.kt`

```kotlin
package com.example.pixelmusic

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Outline
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemPickBinding
import com.example.pixelmusic.databinding.ItemTrackBinding
import kotlin.math.roundToInt

private data class Song(
    val title: String,
    val artist: String,
    val artwork: Int
)

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private val attach = Song(
        "Attach", "Sidhu Moose Wala, Steel Banglez", R.drawable.cover_attach
    )
    private val jind = Song(
        "Jind Mahi (Remix)", "Mastane, Raaginder, Traditional", R.drawable.cover_jind
    )
    private val zikar = Song(
        "Zikar", "Rito Riba, Saaheal", R.drawable.cover_zikar
    )
    private val mangda = Song(
        "Mangda Waan", "Talwiinder, Kidd", R.drawable.cover_mangda
    )

    private val picks = listOf(jind, zikar, mangda)
    private val daily = mutableListOf(attach, zikar, jind, mangda)

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 只裁切顶部两个圆角，滚动时封面不会盖住外框。
        val radius = 30f * resources.displayMetrics.density
        binding.page.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(
                    0, 0, view.width, view.height + radius.roundToInt(), radius
                )
            }
        }
        binding.page.clipToOutline = true

        savedInstanceState?.getStringArrayList("dailyOrder")?.let { order ->
            val songs = daily.associateBy(Song::title)
            val restored = order.mapNotNull(songs::get)
            if (restored.size == daily.size && restored.distinct().size == daily.size) {
                daily.clear()
                daily.addAll(restored)
            }
        }

        binding.picks.adapter = PickAdapter(picks, ::showSong)
        val trackAdapter = TrackAdapter(daily, ::showSong)
        binding.tracks.adapter = trackAdapter

        binding.nextPick.setOnClickListener {
            val manager = binding.picks.layoutManager as LinearLayoutManager
            val next = if (binding.picks.canScrollHorizontally(1)) {
                (manager.findFirstVisibleItemPosition() + 1)
                    .coerceIn(0, picks.lastIndex)
            } else {
                0
            }
            manager.scrollToPositionWithOffset(next, 0)
        }

        binding.shuffle.setOnClickListener {
            val first = daily.first()
            daily.shuffle()
            if (daily.first() == first) {
                daily.add(daily.removeAt(0))
            }
            trackAdapter.notifyItemRangeChanged(0, daily.size)
            Toast.makeText(this, "Daily Mix shuffled", Toast.LENGTH_SHORT).show()
        }

        binding.cloud.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Cloud library")
                .setItems(picks.map(Song::title).toTypedArray()) { _, index ->
                    showSong(picks[index])
                }
                .setNegativeButton("Close", null)
                .show()
        }

        binding.settings.setOnClickListener {
            val showArtists = trackAdapter.showArtists
            AlertDialog.Builder(this)
                .setTitle("Settings")
                .setMultiChoiceItems(
                    arrayOf("Show Daily Mix artists"),
                    booleanArrayOf(showArtists)
                ) { _, _, checked ->
                    trackAdapter.showArtists = checked
                }
                .setPositiveButton("Done", null)
                .show()
        }
        trackAdapter.showArtists = savedInstanceState?.getBoolean("showArtists", true) ?: true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList("dailyOrder", ArrayList(daily.map(Song::title)))
        outState.putBoolean("showArtists", (binding.tracks.adapter as TrackAdapter).showArtists)
    }

    private fun showSong(song: Song) {
        AlertDialog.Builder(this)
            .setIcon(song.artwork)
            .setTitle(song.title)
            .setMessage(song.artist)
            .setPositiveButton("Close", null)
            .show()
    }
}

private class PickAdapter(
    private val songs: List<Song>,
    private val onClick: (Song) -> Unit
) : RecyclerView.Adapter<PickAdapter.Holder>() {

    class Holder(val binding: ItemPickBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
        return Holder(ItemPickBinding.inflate(inflater, parent, false))
    }

    override fun getItemCount(): Int = songs.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val song = songs[position]
        with(holder.binding) {
            art.setImageResource(song.artwork)
            // 原图第三张比前两张小，约有 5dp 内缩。
            val inset = if (song.artwork == R.drawable.cover_mangda) {
                (5 * root.resources.displayMetrics.density).roundToInt()
            } else {
                0
            }
            art.scaleX = 1f - 2f * inset / (116f * root.resources.displayMetrics.density)
            art.scaleY = art.scaleX
            title.text = song.title
            artist.text = song.artist
            root.setOnClickListener { onClick(song) }
        }
    }
}

private class TrackAdapter(
    private val songs: List<Song>,
    private val onClick: (Song) -> Unit
) : RecyclerView.Adapter<TrackAdapter.Holder>() {

    var showArtists = true
        set(value) {
            if (field == value) return
            field = value
            notifyItemRangeChanged(0, songs.size)
        }

    class Holder(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
        return Holder(ItemTrackBinding.inflate(inflater, parent, false))
    }

    override fun getItemCount(): Int = songs.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val song = songs[position]
        with(holder.binding) {
            art.setImageResource(song.artwork)
            title.text = song.title
            artist.text = song.artist
            artist.visibility = if (showArtists) View.VISIBLE else View.GONE
            root.setOnClickListener { onClick(song) }
            more.contentDescription = "Options for ${song.title}"
            more.setOnClickListener { anchor ->
                PopupMenu(anchor.context, anchor).apply {
                    menu.add("Track details")
                    setOnMenuItemClickListener {
                        onClick(song)
                        true
                    }
                }.show()
            }
        }
    }
}
```

素材生成后，用 Android Studio 打开工程并同步 Gradle，即可在 `activity_main.xml` 的 Design 视图检查页面。对照截图时使用 **341dp 宽、581dp 高、字体缩放 100%** 的预览配置。运行后可纵向滚动 Daily Mix、横向滑动 Quick Picks，并用绿色随机按钮重排曲目。