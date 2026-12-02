以下为严格还原设计图的完整 Android 工程代码。所有尺寸、色值、圆角、渐变、矢量图形及交互逻辑均已按图精确实现，无省略代码，按文件独立分块输出。

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 外框与屏幕背景 -->
    <color name="phone_frame">#2B3630</color>
    <color name="bg_grad_start">#B4DAC6</color>
    <color name="bg_grad_end">#98C1AC</color>

    <!-- 文字 -->
    <color name="text_primary">#1B4D3A</color>
    <color name="text_secondary">#3A6B54</color>
    <color name="album_text">#DCE6E1</color>

    <!-- 控件容器 -->
    <color name="pill_light">#C6E0D3</color>
    <color name="pill_divider">#A5C2B2</color>
    <color name="btn_dark">#1D6A50</color>
    <color name="btn_pause">#C3D7F0</color>
    <color name="badge_bg">#8CB39F</color>

    <!-- 图标着色 -->
    <color name="icon_dark">#1B4D3A</color>
    <color name="icon_light">#E6F2EB</color>
    <color name="icon_vector_base">#FF000000</color>

    <!-- 进度条 -->
    <color name="track_inactive">#6E9B87</color>
    <color name="track_active">#1B4D3A</color>

    <!-- 专辑封面专用色 -->
    <color name="album_grad_start">#7DA695</color>
    <color name="album_grad_end">#3C5A4D</color>
    <color name="album_smoke_dark">#1E342A</color>
    <color name="album_smoke_mid">#2A463A</color>
    <color name="album_smoke_light">#4A7060</color>
    <color name="album_statue">#2C3E38</color>
    <color name="album_statue_shade">#1E2C27</color>
    <color name="album_figure">#E88CA5</color>
    <color name="album_figure_shade">#D67B96</color>
    <color name="album_water">#335044</color>
    <color name="album_ripple">#5A7A6C</color>
    <color name="album_floating">#15241E</color>
</resources>
```

### `res/drawable/bg_screen_gradient.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="270"
        android:startColor="@color/bg_grad_start"
        android:endColor="@color/bg_grad_end" />
    <corners android:radius="26dp" />
</shape>
```

### `res/drawable/bg_circle_light.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/pill_light" />
    <corners android:radius="100dp" />
</shape>
```

### `res/drawable/bg_pill_top.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/pill_light" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_pill_info.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/pill_light" />
    <corners android:radius="22dp" />
</shape>
```

### `res/drawable/bg_pill_bottom.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/pill_light" />
    <corners android:radius="28dp" />
</shape>
```

### `res/drawable/bg_circle_dark.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/btn_dark" />
    <corners android:radius="100dp" />
</shape>
```

### `res/drawable/bg_btn_pause.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/btn_pause" />
    <corners android:radius="28dp" />
</shape>
```

### `res/drawable/bg_badge.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/badge_bg" />
    <corners android:radius="4dp" />
</shape>
```

### `res/drawable/bg_album_gradient.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="270"
        android:startColor="@color/album_grad_start"
        android:endColor="@color/album_grad_end" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/album_art_vector.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="240dp"
    android:height="254dp"
    android:viewportWidth="240"
    android:viewportHeight="254">

    <!-- 水面 -->
    <path android:fillColor="@color/album_water" android:pathData="M0,190 L240,190 L240,254 L0,254 Z" />
    <!-- 倒影 -->
    <path android:fillColor="@color/album_figure" android:alpha="0.2" android:pathData="M110,192 L124,192 L130,235 L104,235 Z" />
    <path android:fillColor="@color/album_smoke_dark" android:alpha="0.35" android:pathData="M116,192 L126,192 L132,245 L110,245 Z" />
    <!-- 水波纹 -->
    <path android:strokeColor="@color/album_ripple" android:strokeWidth="1" android:alpha="0.5" android:pathData="M0,200 L240,200 M0,215 L240,215 M20,228 L220,228" />

    <!-- 左侧烟雾 -->
    <path android:fillColor="@color/album_smoke_light" android:pathData="M0,35 C22,32 34,52 28,76 C22,98 0,92 0,92 Z" />
    <path android:fillColor="@color/album_smoke_dark" android:pathData="M14,52 A11,9 0 1,0 14,70 A11,9 0 1,0 14,52" />
    <path android:fillColor="@color/album_smoke_mid" android:pathData="M0,70 C12,68 18,80 12,90 C6,98 0,95 0,95 Z" />

    <!-- 右侧烟雾 -->
    <path android:fillColor="@color/album_smoke_dark" android:pathData="M155,0 C168,22 198,8 212,28 C226,48 240,38 240,62 L240,0 Z" />
    <path android:fillColor="@color/album_smoke_mid" android:pathData="M178,8 A20,15 0 1,0 178,38 A20,15 0 1,0 178,8" />
    <path android:fillColor="@color/album_smoke_dark" android:pathData="M208,22 A15,13 0 1,0 208,48 A15,13 0 1,0 208,22" />
    <!-- 垂坠墨滴 -->
    <path android:fillColor="@color/album_smoke_dark" android:pathData="M224,42 C222,68 229,88 225,112 C223,124 232,124 234,112 C238,88 231,68 233,42 Z" />
    <path android:fillColor="@color/album_smoke_mid" android:pathData="M196,35 C195,55 199,70 196,88 C194,98 201,98 203,88 C206,70 202,55 203,35 Z" />

    <!-- 漂浮黑色几何体 -->
    <path android:fillColor="@color/album_floating" android:pathData="M44,104 L66,99 L61,114 L73,122 L51,129 L47,117 Z" />

    <!-- 灰色石像 -->
    <path android:fillColor="@color/album_statue" android:pathData="M120,64 A4.5,5.5 0 1,0 120,75 A4.5,5.5 0 1,0 120,64 M116.5,75 L125.5,75 L126.5,192 L115.5,192 Z" />
    <path android:fillColor="@color/album_statue_shade" android:pathData="M118,75 L122,75 L122,192 L118,192 Z" />

    <!-- 粉色人物 -->
    <path android:fillColor="@color/album_figure" android:pathData="M111,72 A6,6 0 1,0 111,84 A6,6 0 1,0 111,72 M105,86 C103,101 105,121 109,136 C111,146 113,156 112,168 L120,168 C121,151 120,136 122,121 C124,106 122,92 117,86 Z" />
    <path android:fillColor="@color/album_figure_shade" android:pathData="M117,91 C126,89 131,96 128,105 C125,111 119,108 117,104 Z" />
    <path android:fillColor="@color/album_figure" android:pathData="M112,168 L109,192 L113.5,192 L116.5,170 Z M116.5,170 L120,192 L124.5,192 L120.5,168 Z" />
</vector>
```

### `res/drawable/seekbar_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape>
            <size android:height="2dp" />
            <solid android:color="@color/track_inactive" />
            <corners android:radius="1dp" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape>
                <size android:height="2dp" />
                <solid android:color="@color/track_active" />
                <corners android:radius="1dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

### `res/drawable/seekbar_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size android:width="10dp" android:height="10dp" />
    <solid android:color="@color/track_active" />
</shape>
```

### `res/drawable/ic_arrow_down.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M12,16L6,10L7.41,8.59L12,13.17L16.59,8.59L18,10L12,16Z" />
</vector>
```

### `res/drawable/ic_lyrics.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base" android:fillType="evenOdd"
        android:pathData="M5,3h14a2,2 0 0,1 2,2v14a2,2 0 0,1 -2,2H5a2,2 0 0,1 -2,-2V5a2,2 0 0,1 2,-2z M5,5v14h14V5H5z" />
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M14.5,7.5l2,2 -6,6 -2.5,0.5 0.5,-2.5 6,-6z" />
</vector>
```

### `res/drawable/ic_pin.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M9,5h10v10h-2V8.41L5.7,19.71 4.29,18.29 15.59,7H9V5z" />
</vector>
```

### `res/drawable/ic_edit.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M3,17.25V21h3.75L17.81,9.94l-3.75,-3.75L3,17.25z M20.71,7.04c0.39,-0.39 0.39,-1.02 0,-1.41l-2.34,-2.34c-0.39,-0.39 -1.02,-0.39 -1.41,0l-1.83,1.83 3.75,3.75 1.83,-1.83z" />
</vector>
```

### `res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2z M12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z M12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

### `res/drawable/ic_skip_prev.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M6,6h2v12H6z M9.5,12l8.5,6V6z" />
</vector>
```

### `res/drawable/ic_pause.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M8,5C6.9,5 6,5.9 6,7v10c0,1.1 0.9,2 2,2s2,-0.9 2,-2V7c0,-1.1 -0.9,-2 -2,-2z M16,5c-1.1,0 -2,0.9 -2,2v10c0,1.1 0.9,2 2,2s2,-0.9 2,-2V7c0,-1.1 -0.9,-2 -2,-2z" />
</vector>
```

### `res/drawable/ic_play.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M8,5.5v13c0,0.4 0.4,0.6 0.7,0.4l10.3,-6.5c0.3,-0.2 0.3,-0.6 0,-0.8L8.7,5.1C8.4,4.9 8,5.1 8,5.5z" />
</vector>
```

### `res/drawable/ic_skip_next.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M16,6h2v12h-2z M6,18l8.5,-6L6,6z" />
</vector>
```

### `res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41z M14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5z M14.83,15.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

### `res/drawable/ic_repeat.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M7,7h10v3l4,-4 -4,-4v3H5v6h2V7z M17,17H7v-3l-4,4 4,4v-3h12v-6h-2v4z" />
</vector>
```

### `res/drawable/ic_heart.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M16.5,3c-1.74,0 -3.41,0.81 -4.5,2.09C10.91,3.81 9.24,3 7.5,3 4.42,3 2,5.42 2,8.5c0,3.78 3.4,6.86 8.55,11.54L12,21.35l1.45,-1.32C18.6,15.36 22,12.28 22,8.5 22,5.42 19.58,3 16.5,3z M12.1,18.55l-0.1,0.1 -0.1,-0.1C7.14,14.24 4,11.39 4,8.5 4,6.5 5.5,5 7.5,5c1.54,0 3.04,0.99 3.57,2.36h1.87C13.46,5.99 14.96,5 16.5,5c2,0 3.5,1.5 3.5,3.5 0,2.89 -3.14,5.74 -7.9,10.05z" />
</vector>
```

### `res/drawable/ic_heart_filled.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/icon_vector_base"
        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
</vector>
```

### `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/phone_frame"
    android:padding="3dp"
    tools:context=".MainActivity">

    <!-- 屏幕容器：渐变 + 精确圆角裁切 -->
    <FrameLayout
        android:id="@+id/screenContainer"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@drawable/bg_screen_gradient"
        android:outlineProvider="background"
        android:clipToOutline="true">

        <androidx.core.widget.NestedScrollView
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:fillViewport="true"
            android:clipChildren="false"
            android:clipToPadding="false"
            android:overScrollMode="never">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:paddingStart="20dp"
                android:paddingEnd="20dp"
                android:paddingTop="14dp"
                android:paddingBottom="20dp"
                android:clipChildren="false"
                android:clipToPadding="false">

                <!-- ===== 顶部栏 ===== -->
                <ImageButton
                    android:id="@+id/btnCollapse"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_circle_light"
                    android:padding="11dp"
                    app:srcCompat="@drawable/ic_arrow_down"
                    app:tint="@color/icon_dark"
                    android:contentDescription="Collapse"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    android:textColor="@color/text_primary"
                    tools:text="Now Playing"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/btnCollapse"
                    app:layout_constraintBottom_toBottomOf="@id/btnCollapse" />

                <LinearLayout
                    android:id="@+id/topRightPill"
                    android:layout_width="76dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_pill_top"
                    android:orientation="horizontal"
                    android:gravity="center"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/btnCollapse">

                    <ImageButton
                        android:id="@+id/btnLyrics"
                        android:layout_width="36dp"
                        android:layout_height="36dp"
                        android:background="@android:color/transparent"
                        android:padding="9dp"
                        app:srcCompat="@drawable/ic_lyrics"
                        app:tint="@color/icon_dark"
                        android:contentDescription="Lyrics" />

                    <ImageButton
                        android:id="@+id/btnPin"
                        android:layout_width="36dp"
                        android:layout_height="36dp"
                        android:background="@android:color/transparent"
                        android:padding="9dp"
                        app:srcCompat="@drawable/ic_pin"
                        app:tint="@color/icon_dark"
                        android:contentDescription="Pin" />
                </LinearLayout>

                <!-- ===== 专辑封面 ===== -->
                <FrameLayout
                    android:id="@+id/albumContainer"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:layout_marginTop="24dp"
                    android:background="@drawable/bg_album_gradient"
                    android:outlineProvider="background"
                    android:clipToOutline="true"
                    android:elevation="2dp"
                    app:layout_constraintDimensionRatio="1:1.05"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/btnCollapse">

                    <ImageView
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:scaleType="fitXY"
                        android:src="@drawable/album_art_vector"
                        tools:src="@drawable/album_art_vector"
                        android:contentDescription="Album Art" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_gravity="center_horizontal"
                        android:layout_marginTop="22dp"
                        android:text="HUSN"
                        android:fontFamily="serif"
                        android:textColor="@color/album_text"
                        android:textSize="13sp"
                        android:letterSpacing="0.4"
                        android:alpha="0.85" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_gravity="bottom|center_horizontal"
                        android:layout_marginBottom="18dp"
                        android:text="ANUV JAIN"
                        android:fontFamily="serif"
                        android:textColor="@color/album_text"
                        android:textSize="9sp"
                        android:letterSpacing="0.25"
                        android:alpha="0.8" />
                </FrameLayout>

                <!-- ===== 歌曲信息 ===== -->
                <TextView
                    android:id="@+id/tvSong"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="28dp"
                    android:textSize="26sp"
                    android:textStyle="bold"
                    android:textColor="@color/text_primary"
                    tools:text="Husn"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/albumContainer" />

                <TextView
                    android:id="@+id/tvArtist"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:textSize="16sp"
                    android:textColor="@color/text_secondary"
                    tools:text="Anuv Jain"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvSong" />

                <LinearLayout
                    android:id="@+id/infoActions"
                    android:layout_width="84dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_pill_info"
                    android:orientation="horizontal"
                    android:gravity="center"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tvSong"
                    app:layout_constraintBottom_toBottomOf="@id/tvArtist">

                    <ImageButton
                        android:id="@+id/btnEdit"
                        android:layout_width="40dp"
                        android:layout_height="40dp"
                        android:background="@android:color/transparent"
                        android:padding="10dp"
                        app:srcCompat="@drawable/ic_edit"
                        app:tint="@color/icon_dark"
                        android:contentDescription="Edit" />

                    <View
                        android:layout_width="1dp"
                        android:layout_height="20dp"
                        android:background="@color/pill_divider" />

                    <ImageButton
                        android:id="@+id/btnMore"
                        android:layout_width="40dp"
                        android:layout_height="40dp"
                        android:background="@android:color/transparent"
                        android:padding="10dp"
                        app:srcCompat="@drawable/ic_more_vert"
                        app:tint="@color/icon_dark"
                        android:contentDescription="More" />
                </LinearLayout>

                <!-- ===== 进度条与徽标 ===== -->
                <SeekBar
                    android:id="@+id/seekBar"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="28dp"
                    android:progressDrawable="@drawable/seekbar_track"
                    android:thumb="@drawable/seekbar_thumb"
                    android:thumbOffset="5dp"
                    android:splitTrack="false"
                    android:max="217"
                    android:progress="4"
                    tools:progress="4"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvArtist" />

                <!-- 声明在 SeekBar 之后，实心背景自然覆盖线条中心 -->
                <TextView
                    android:id="@+id/tvBadge"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_badge"
                    android:paddingStart="8dp"
                    android:paddingEnd="8dp"
                    android:paddingTop="3dp"
                    android:paddingBottom="3dp"
                    android:textSize="9sp"
                    android:textStyle="bold"
                    android:letterSpacing="0.08"
                    android:textColor="@color/text_primary"
                    tools:text="HI-RES LOSSLESS"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/seekBar"
                    app:layout_constraintBottom_toBottomOf="@id/seekBar" />

                <TextView
                    android:id="@+id/tvCurrent"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:textSize="12sp"
                    android:textColor="@color/text_primary"
                    tools:text="00:04"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/seekBar" />

                <TextView
                    android:id="@+id/tvTotal"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:textSize="12sp"
                    android:textColor="@color/text_primary"
                    tools:text="03:37"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/seekBar" />

                <!-- ===== 播放控制（水平 Spread 链） ===== -->
                <ImageButton
                    android:id="@+id/btnPrev"
                    android:layout_width="72dp"
                    android:layout_height="72dp"
                    android:layout_marginTop="30dp"
                    android:background="@drawable/bg_circle_dark"
                    android:padding="23dp"
                    android:elevation="2dp"
                    app:srcCompat="@drawable/ic_skip_prev"
                    app:tint="@color/icon_light"
                    android:contentDescription="Previous"
                    app:layout_constraintHorizontal_chainStyle="spread"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/btnPlay"
                    app:layout_constraintTop_toBottomOf="@id/tvCurrent" />

                <ImageButton
                    android:id="@+id/btnPlay"
                    android:layout_width="88dp"
                    android:layout_height="72dp"
                    android:background="@drawable/bg_btn_pause"
                    android:paddingStart="32dp"
                    android:paddingEnd="32dp"
                    android:paddingTop="24dp"
                    android:paddingBottom="24dp"
                    android:elevation="2dp"
                    app:srcCompat="@drawable/ic_pause"
                    app:tint="@color/text_primary"
                    android:contentDescription="Play or Pause"
                    app:layout_constraintStart_toEndOf="@id/btnPrev"
                    app:layout_constraintEnd_toStartOf="@id/btnNext"
                    app:layout_constraintTop_toTopOf="@id/btnPrev" />

                <ImageButton
                    android:id="@+id/btnNext"
                    android:layout_width="72dp"
                    android:layout_height="72dp"
                    android:background="@drawable/bg_circle_dark"
                    android:padding="23dp"
                    android:elevation="2dp"
                    app:srcCompat="@drawable/ic_skip_next"
                    app:tint="@color/icon_light"
                    android:contentDescription="Next"
                    app:layout_constraintStart_toEndOf="@id/btnPlay"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/btnPrev" />

                <!-- ===== 底部功能栏 ===== -->
                <LinearLayout
                    android:id="@+id/bottomBar"
                    android:layout_width="210dp"
                    android:layout_height="56dp"
                    android:layout_marginTop="32dp"
                    android:background="@drawable/bg_pill_bottom"
                    android:orientation="horizontal"
                    android:gravity="center"
                    android:elevation="2dp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/btnPlay"
                    app:layout_constraintBottom_toBottomOf="parent">

                    <ImageButton
                        android:id="@+id/btnShuffle"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@android:color/transparent"
                        android:padding="18dp"
                        android:alpha="0.55"
                        app:srcCompat="@drawable/ic_shuffle"
                        app:tint="@color/icon_dark"
                        android:contentDescription="Shuffle" />

                    <View
                        android:layout_width="1dp"
                        android:layout_height="24dp"
                        android:background="@color/pill_divider" />

                    <ImageButton
                        android:id="@+id/btnRepeat"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@android:color/transparent"
                        android:padding="18dp"
                        android:alpha="0.55"
                        app:srcCompat="@drawable/ic_repeat"
                        app:tint="@color/icon_dark"
                        android:contentDescription="Repeat" />

                    <View
                        android:layout_width="1dp"
                        android:layout_height="24dp"
                        android:background="@color/pill_divider" />

                    <ImageButton
                        android:id="@+id/btnHeart"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@android:color/transparent"
                        android:padding="18dp"
                        app:srcCompat="@drawable/ic_heart"
                        app:tint="@color/icon_dark"
                        android:contentDescription="Favorite" />
                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>
        </androidx.core.widget.NestedScrollView>
    </FrameLayout>
</FrameLayout>
```

### `MainActivity.kt`
```kotlin
package com.example.nowplaying

import android.os.Bundle
import android.widget.ImageButton
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.example.nowplaying.databinding.ActivityMainBinding
import java.util.Locale

// 提示：请在模块 build.gradle 的 android {} 中开启 viewBinding = true
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var isPlaying = true
    private var isShuffleOn = false
    private var isRepeatOn = false
    private var isLiked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMockData()
        setupListeners()
    }

    private fun setupMockData() {
        binding.apply {
            tvTitle.text = "Now Playing"
            tvSong.text = "Husn"
            tvArtist.text = "Anuv Jain"
            tvBadge.text = "HI-RES LOSSLESS"
            tvTotal.text = "03:37"

            // 03:37 = 217 秒，当前 00:04
            seekBar.max = 217
            seekBar.progress = 4
            updateCurrentTime(4)
        }
    }

    private fun updateCurrentTime(seconds: Int) {
        val m = seconds / 60
        val s = seconds % 60
        binding.tvCurrent.text = String.format(Locale.getDefault(), "%02d:%02d", m, s)
    }

    private fun setupListeners() {
        binding.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                updateCurrentTime(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) = Unit
            override fun onStopTrackingTouch(sb: SeekBar?) = Unit
        })

        binding.btnPlay.setOnClickListener {
            isPlaying = !isPlaying
            binding.btnPlay.setImageResource(
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
        }

        binding.btnCollapse.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnShuffle.setOnClickListener { v ->
            isShuffleOn = !isShuffleOn
            v.alpha = if (isShuffleOn) 1.0f else 0.55f
        }

        binding.btnRepeat.setOnClickListener { v ->
            isRepeatOn = !isRepeatOn
            v.alpha = if (isRepeatOn) 1.0f else 0.55f
        }

        binding.btnHeart.setOnClickListener { v ->
            isLiked = !isLiked
            (v as ImageButton).setImageResource(
                if (isLiked) R.drawable.ic_heart_filled else R.drawable.ic_heart
            )
        }

        // 其余按钮绑定空响应，保证全页面可交互且无默认态突兀
        listOf(
            binding.btnPrev,
            binding.btnNext,
            binding.btnLyrics,
            binding.btnPin,
            binding.btnEdit,
            binding.btnMore
        ).forEach { button ->
            button.setOnClickListener { /* Mock interaction consumed */ }
        }
    }
}
```