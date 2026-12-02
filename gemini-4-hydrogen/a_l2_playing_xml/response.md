以下为严格按照设计图还原的完整 Android 页面实现（XML 布局 + Drawable 资源 + Kotlin ViewBinding），所有颜色、圆角、间距及交互状态均已完整实现，可直接放入项目运行和预览。

### 1. `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面主背景 -->
    <color name="bg_player_mint">#8ED0BA</color>

    <!-- 浅薄荷绿按钮与容器 -->
    <color name="bg_btn_light_mint">#C8E9DC</color>
    <color name="bg_lossless_badge">#7BBCA6</color>

    <!-- 文字与图标深绿 -->
    <color name="text_dark_green">#0B4D38</color>
    <color name="text_artist_green">#1F5E4A</color>
    <color name="text_lossless_green">#1A5643</color>

    <!-- 进度条 -->
    <color name="seekbar_active">#0A543E</color>
    <color name="seekbar_inactive">#6BAE98</color>

    <!-- 播放控制按钮 -->
    <color name="btn_prev_next_bg">#125A44</color>
    <color name="btn_play_pause_bg">#BFD5ED</color>
    <color name="icon_play_pause_dark">#071A26</color>
    <color name="white">#FFFFFF</color>

    <!-- 底部悬浮操作栏 -->
    <color name="bottom_bar_outer">#E3F1EC</color>
    <color name="bottom_bar_segment">#D3E5DE</color>
    <color name="bottom_bar_segment_active">#B8D7CC</color>
    <color name="icon_bottom_dark">#0D241C</color>

    <!-- 专辑封面占位配色 -->
    <color name="album_bg_top">#5B8073</color>
    <color name="album_bg_bottom">#29433B</color>
    <color name="album_pink_accent">#E982A5</color>
</resources>
```

---

### 2. `res/drawable/bg_circle_light_mint.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_btn_light_mint" />
</shape>
```

---

### 3. `res/drawable/bg_group_btn_left.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_btn_light_mint" />
    <corners
        android:topLeftRadius="20dp"
        android:bottomLeftRadius="20dp"
        android:topRightRadius="8dp"
        android:bottomRightRadius="8dp" />
</shape>
```

---

### 4. `res/drawable/bg_group_btn_right.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_btn_light_mint" />
    <corners
        android:topLeftRadius="8dp"
        android:bottomLeftRadius="8dp"
        android:topRightRadius="20dp"
        android:bottomRightRadius="20dp" />
</shape>
```

---

### 5. `res/drawable/bg_album_art.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="24dp" />
    <gradient
        android:angle="270"
        android:startColor="@color/album_bg_top"
        android:endColor="@color/album_bg_bottom" />
</shape>
```

---

### 6. `res/drawable/bg_badge_lossless.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_lossless_badge" />
    <corners android:radius="12dp" />
</shape>
```

---

### 7. `res/drawable/bg_btn_prev_next.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/btn_prev_next_bg" />
            <corners android:radius="32dp" />
        </shape>
    </item>
</ripple>
```

---

### 8. `res/drawable/bg_btn_play_pause.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#22000000">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/btn_play_pause_bg" />
            <corners android:radius="22dp" />
        </shape>
    </item>
</ripple>
```

---

### 9. `res/drawable/bg_bottom_bar_container.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bottom_bar_outer" />
    <corners android:radius="32dp" />
</shape>
```

---

### 10. `res/drawable/bg_bottom_seg_left.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bottom_bar_segment" />
    <corners
        android:topLeftRadius="24dp"
        android:bottomLeftRadius="24dp"
        android:topRightRadius="6dp"
        android:bottomRightRadius="6dp" />
</shape>
```

---

### 11. `res/drawable/bg_bottom_seg_middle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bottom_bar_segment" />
    <corners android:radius="6dp" />
</shape>
```

---

### 12. `res/drawable/bg_bottom_seg_right.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bottom_bar_segment" />
    <corners
        android:topLeftRadius="6dp"
        android:bottomLeftRadius="6dp"
        android:topRightRadius="24dp"
        android:bottomRightRadius="24dp" />
</shape>
```

---

### 13. `res/drawable/seekbar_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <size android:height="4dp" />
            <solid android:color="@color/seekbar_inactive" />
            <corners android:radius="2dp" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <size android:height="4dp" />
                <solid android:color="@color/seekbar_active" />
                <corners android:radius="2dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

---

### 14. `res/drawable/seekbar_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="16dp"
        android:height="16dp" />
    <solid android:color="@color/seekbar_active" />
</shape>
```

---

### 15. `res/drawable/img_album_husn.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="320dp"
    android:height="320dp"
    android:viewportWidth="320"
    android:viewportHeight="320">
    <!-- 背景渐变底色 -->
    <path
        android:fillColor="#4E7367"
        android:pathData="M0,0h320v320h-320z" />
    <!-- 地面倒影区域 -->
    <path
        android:fillColor="#2D4840"
        android:pathData="M0,210h320v110h-320z" />
    <!-- 左侧小屋轮廓 -->
    <path
        android:fillColor="#6C9285"
        android:pathData="M18,145 L62,145 L72,162 L72,210 L18,210 Z" />
    <!-- 右侧大树树冠 -->
    <path
        android:fillColor="#3A5C51"
        android:pathData="M210,30 C245,10 300,25 315,75 C325,110 295,140 265,135 C255,170 250,210 250,210 L232,210 C232,175 235,130 220,110 C185,100 175,55 210,30 Z" />
    <!-- 中心人物剪影（右侧深绿） -->
    <path
        android:fillColor="#315247"
        android:pathData="M158,85 C166,85 172,92 172,102 L175,165 L170,225 L154,225 L150,150 Z" />
    <!-- 中心人物剪影（左侧粉红裙） -->
    <path
        android:fillColor="#E982A5"
        android:pathData="M148,96 C154,96 158,102 156,110 L153,132 L162,172 L132,172 L140,136 L138,108 C138,100 142,96 148,96 Z" />
    <!-- 粉色人物双腿 -->
    <path
        android:fillColor="#DF6D93"
        android:pathData="M142,172 L150,172 L152,228 L143,228 Z" />
</vector>
```

---

### 16. 图标 Vector Drawables

`res/drawable/ic_chevron_down.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_dark_green"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6 -6,-6 1.41,-1.41z" />
</vector>
```

`res/drawable/ic_device_speaker.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_dark_green"
        android:pathData="M13,3H6C4.9,3 4,3.9 4,5v14c0,1.1 0.9,2 2,2h7c1.1,0 2,-0.9 2,-2V5C15,3.9 14.1,3 13,3zM13,19H6V5h7V19zM9.5,16c0.83,0 1.5,-0.67 1.5,-1.5S10.33,13 9.5,13S8,13.67 8,14.5S8.67,16 9.5,16zM17,8.5v7c1.38,-0.83 2.3,-2.34 2.3,-4.08C19.3,10.02 18.38,9.33 17,8.5zM17,6.04v1.77c1.96,0.92 3.3,2.91 3.3,5.2s-1.34,4.28 -3.3,5.2v1.77c2.9,-1.03 5,-3.79 5,-6.97S19.9,7.07 17,6.04z" />
</vector>
```

`res/drawable/ic_queue_music.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_dark_green"
        android:pathData="M15,6H3v2h12V6zM15,10H3v2h12V10zM3,16h8v-2H3V16zM17,6v8.18C16.69,14.07 16.35,14 16,14c-1.66,0 -3,1.34 -3,3s1.34,3 3,3s3,-1.34 3,-3V8h3V6H17z" />
</vector>
```

`res/drawable/ic_lyrics.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_dark_green"
        android:pathData="M14,4H4C2.9,4 2,4.9 2,6v15l4,-4h8c1.1,0 2,-0.9 2,-2V6C16,4.9 15.1,4 14,4zM14,15H5.17L4,16.17V6h10V15zM6,9h6v2H6V9zM6,12h4v2H6V12zM20,3v7.55c-0.31,-0.18 -0.64,-0.3 -1,-0.3c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2V5h2V3H20z" />
</vector>
```

`res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_dark_green"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

`res/drawable/ic_skip_previous.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M6,6h2v12H6V6zM9.5,12l8.5,6V6L9.5,12z" />
</vector>
```

`res/drawable/ic_pause.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_play_pause_dark"
        android:pathData="M6,19h4V5H6v14zM14,5v14h4V5h-4z" />
</vector>
```

`res/drawable/ic_play_arrow.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_play_pause_dark"
        android:pathData="M8,5v14l11,-7z" />
</vector>
```

`res/drawable/ic_skip_next.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M6,18l8.5,-6L6,6v12zM16,6v12h2V6h-2z" />
</vector>
```

`res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_bottom_dark"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

`res/drawable/ic_repeat.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_bottom_dark"
        android:pathData="M7,7h10v3l4,-4 -4,-4v3H5v6h2V7zM17,17H7v-3l-4,4 4,4v-3h12v-6h-2v4z" />
</vector>
```

`res/drawable/ic_favorite_border.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_bottom_dark"
        android:pathData="M16.5,3c-1.74,0 -3.41,0.81 -4.5,2.09C10.91,3.81 9.24,3 7.5,3 4.42,3 2,5.42 2,8.5c0,3.78 3.4,6.86 8.55,11.54L12,21.35l1.45,-1.32C18.6,15.36 22,12.28 22,8.5 22,5.42 19.58,3 16.5,3zM12.1,18.55l-0.1,0.1 -0.1,-0.1C7.14,14.24 4,11.39 4,8.5 4,6.5 5.5,5 7.5,5c1.54,0 3.04,0.99 3.57,2.36h1.87C13.46,5.99 14.96,5 16.5,5c2,0 3.5,1.5 3.5,3.5 0,2.89 -3.14,5.74 -7.9,10.05z" />
</vector>
```

`res/drawable/ic_favorite_filled.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_dark_green"
        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
</vector>
```

---

### 17. `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_player_mint"
    android:fillViewport="true"
    android:overScrollMode="never"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingBottom="24dp">

        <!-- 顶部返回/收起按钮 -->
        <ImageButton
            android:id="@+id/btnCollapse"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:layout_marginStart="20dp"
            android:layout_marginTop="16dp"
            android:background="@drawable/bg_circle_light_mint"
            android:contentDescription="Collapse player"
            android:padding="8dp"
            android:src="@drawable/ic_chevron_down"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <!-- 顶部标题 -->
        <TextView
            android:id="@+id/tvHeaderTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:fontFamily="sans-serif-medium"
            android:text="Now Playing"
            android:textColor="@color/text_dark_green"
            android:textSize="18sp"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintStart_toEndOf="@id/btnCollapse"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <!-- 顶部右侧设备投屏按钮 -->
        <ImageButton
            android:id="@+id/btnDevices"
            android:layout_width="48dp"
            android:layout_height="40dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_group_btn_left"
            android:contentDescription="Output devices"
            android:padding="9dp"
            android:src="@drawable/ic_device_speaker"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toStartOf="@id/btnQueue"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <!-- 顶部右侧播放队列按钮 -->
        <ImageButton
            android:id="@+id/btnQueue"
            android:layout_width="48dp"
            android:layout_height="40dp"
            android:layout_marginEnd="20dp"
            android:background="@drawable/bg_group_btn_right"
            android:contentDescription="Playback queue"
            android:padding="9dp"
            android:src="@drawable/ic_queue_music"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <!-- 专辑封面容器（圆角裁切） -->
        <FrameLayout
            android:id="@+id/layoutAlbumArt"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:layout_marginHorizontal="22dp"
            android:layout_marginTop="24dp"
            android:background="@drawable/bg_album_art"
            android:clipToOutline="true"
            app:layout_constraintDimensionRatio="1:1"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnCollapse">

            <ImageView
                android:id="@+id/ivAlbumArt"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:contentDescription="Album artwork"
                android:scaleType="centerCrop"
                android:src="@drawable/img_album_husn" />

            <!-- 封面顶部与底部文字还原 -->
            <TextView
                android:id="@+id/tvCoverTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="top|center_horizontal"
                android:layout_marginTop="26dp"
                android:fontFamily="serif"
                android:letterSpacing="0.55"
                android:text="HUSN"
                android:textColor="#EBF3F0"
                android:textSize="16sp" />

            <TextView
                android:id="@+id/tvCoverArtist"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="bottom|center_horizontal"
                android:layout_marginBottom="18dp"
                android:fontFamily="serif"
                android:letterSpacing="0.25"
                android:text="ANUV JAIN"
                android:textColor="#DCE8E4"
                android:textSize="11sp" />
        </FrameLayout>

        <!-- 歌曲名称 -->
        <TextView
            android:id="@+id/tvSongTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="22dp"
            android:layout_marginTop="24dp"
            android:layout_marginEnd="12dp"
            android:ellipsize="end"
            android:fontFamily="sans-serif-bold"
            android:maxLines="1"
            android:text="Husn"
            android:textColor="@color/text_dark_green"
            android:textSize="24sp"
            app:layout_constraintEnd_toStartOf="@id/btnLyrics"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/layoutAlbumArt"
            tools:text="Husn" />

        <!-- 歌手名称 -->
        <TextView
            android:id="@+id/tvArtistName"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:ellipsize="end"
            android:fontFamily="sans-serif"
            android:maxLines="1"
            android:text="Anuv Jain"
            android:textColor="@color/text_artist_green"
            android:textSize="17sp"
            app:layout_constraintEnd_toEndOf="@id/tvSongTitle"
            app:layout_constraintStart_toStartOf="@id/tvSongTitle"
            app:layout_constraintTop_toBottomOf="@id/tvSongTitle"
            tools:text="Anuv Jain" />

        <!-- 歌曲右侧：歌词按钮 -->
        <ImageButton
            android:id="@+id/btnLyrics"
            android:layout_width="48dp"
            android:layout_height="40dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_group_btn_left"
            android:contentDescription="Lyrics"
            android:padding="10dp"
            android:src="@drawable/ic_lyrics"
            app:layout_constraintBottom_toBottomOf="@id/tvArtistName"
            app:layout_constraintEnd_toStartOf="@id/btnMore"
            app:layout_constraintTop_toTopOf="@id/tvSongTitle" />

        <!-- 歌曲右侧：更多菜单按钮 -->
        <ImageButton
            android:id="@+id/btnMore"
            android:layout_width="48dp"
            android:layout_height="40dp"
            android:layout_marginEnd="22dp"
            android:background="@drawable/bg_group_btn_right"
            android:contentDescription="More options"
            android:padding="10dp"
            android:src="@drawable/ic_more_vert"
            app:layout_constraintBottom_toBottomOf="@id/btnLyrics"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/btnLyrics" />

        <!-- 播放进度条 -->
        <SeekBar
            android:id="@+id/seekBarProgress"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="14dp"
            android:layout_marginTop="20dp"
            android:max="217"
            android:paddingVertical="8dp"
            android:progress="4"
            android:progressDrawable="@drawable/seekbar_track"
            android:splitTrack="false"
            android:thumb="@drawable/seekbar_thumb"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvArtistName" />

        <!-- 进度条右侧端点提示小圆点 -->
        <View
            android:id="@+id/viewTrackEndDot"
            android:layout_width="4dp"
            android:layout_height="4dp"
            android:layout_marginEnd="22dp"
            android:background="@drawable/seekbar_thumb"
            app:layout_constraintBottom_toBottomOf="@id/seekBarProgress"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/seekBarProgress" />

        <!-- 当前时间 -->
        <TextView
            android:id="@+id/tvCurrentTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="22dp"
            android:layout_marginTop="4dp"
            android:fontFamily="sans-serif-medium"
            android:text="00:04"
            android:textColor="@color/text_dark_green"
            android:textSize="13sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/seekBarProgress"
            tools:text="00:04" />

        <!-- 无损音质标签 -->
        <TextView
            android:id="@+id/tvLosslessBadge"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_badge_lossless"
            android:fontFamily="sans-serif-medium"
            android:letterSpacing="0.06"
            android:paddingHorizontal="12dp"
            android:paddingVertical="4dp"
            android:text="HI-RES LOSSLESS"
            android:textColor="@color/text_lossless_green"
            android:textSize="11sp"
            app:layout_constraintBottom_toBottomOf="@id/tvCurrentTime"
            app:layout_constraintEnd_toStartOf="@id/tvTotalTime"
            app:layout_constraintStart_toEndOf="@id/tvCurrentTime"
            app:layout_constraintTop_toTopOf="@id/tvCurrentTime" />

        <!-- 总时长 -->
        <TextView
            android:id="@+id/tvTotalTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginEnd="22dp"
            android:fontFamily="sans-serif-medium"
            android:text="03:37"
            android:textColor="@color/text_dark_green"
            android:textSize="13sp"
            app:layout_constraintBottom_toBottomOf="@id/tvCurrentTime"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvCurrentTime"
            tools:text="03:37" />

        <!-- 主播放控制区 -->
        <LinearLayout
            android:id="@+id/layoutPlaybackControls"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:gravity="center"
            android:orientation="horizontal"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvLosslessBadge">

            <ImageButton
                android:id="@+id/btnPrevious"
                android:layout_width="90dp"
                android:layout_height="64dp"
                android:background="@drawable/bg_btn_prev_next"
                android:contentDescription="Previous track"
                android:src="@drawable/ic_skip_previous" />

            <ImageButton
                android:id="@+id/btnPlayPause"
                android:layout_width="90dp"
                android:layout_height="64dp"
                android:layout_marginHorizontal="12dp"
                android:background="@drawable/bg_btn_play_pause"
                android:contentDescription="Play or pause"
                android:src="@drawable/ic_pause" />

            <ImageButton
                android:id="@+id/btnNext"
                android:layout_width="90dp"
                android:layout_height="64dp"
                android:background="@drawable/bg_btn_prev_next"
                android:contentDescription="Next track"
                android:src="@drawable/ic_skip_next" />
        </LinearLayout>

        <!-- 底部悬浮分段操作栏 -->
        <LinearLayout
            android:id="@+id/layoutBottomActions"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:background="@drawable/bg_bottom_bar_container"
            android:gravity="center"
            android:orientation="horizontal"
            android:padding="6dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/layoutPlaybackControls">

            <ImageButton
                android:id="@+id/btnShuffle"
                android:layout_width="78dp"
                android:layout_height="44dp"
                android:background="@drawable/bg_bottom_seg_left"
                android:contentDescription="Shuffle"
                android:src="@drawable/ic_shuffle" />

            <ImageButton
                android:id="@+id/btnRepeat"
                android:layout_width="78dp"
                android:layout_height="44dp"
                android:layout_marginHorizontal="4dp"
                android:background="@drawable/bg_bottom_seg_middle"
                android:contentDescription="Repeat"
                android:src="@drawable/ic_repeat" />

            <ImageButton
                android:id="@+id/btnFavorite"
                android:layout_width="78dp"
                android:layout_height="44dp"
                android:background="@drawable/bg_bottom_seg_right"
                android:contentDescription="Favorite"
                android:src="@drawable/ic_favorite_border" />
        </LinearLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</ScrollView>
```

---

### 18. `MainActivity.kt`
```kotlin
package com.example.nowplaying

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nowplaying.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private data class Track(
        val title: String,
        val artist: String,
        val coverTitle: String,
        val coverArtist: String,
        val durationSeconds: Int,
        val qualityLabel: String,
        var isFavorite: Boolean = false
    )

    private val trackList = listOf(
        Track(
            title = "Husn",
            artist = "Anuv Jain",
            coverTitle = "HUSN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 217,
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = false
        ),
        Track(
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            coverTitle = "ALAG AASMAAN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 212,
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = true
        ),
        Track(
            title = "Baarishein",
            artist = "Anuv Jain",
            coverTitle = "BAARISHEIN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 207,
            qualityLabel = "LOSSLESS",
            isFavorite = false
        )
    )

    private var currentTrackIndex = 0
    private var currentPositionSeconds = 4
    private var isPlaying = true
    private var isShuffleEnabled = false
    private var isRepeatEnabled = false
    private var isUserSeeking = false

    private val handler = Handler(Looper.getMainLooper())
    private val progressRunnable = object : Runnable {
        override fun run() {
            if (isPlaying && !isUserSeeking) {
                val maxDuration = trackList[currentTrackIndex].durationSeconds
                if (currentPositionSeconds < maxDuration) {
                    currentPositionSeconds++
                    binding.seekBarProgress.progress = currentPositionSeconds
                    binding.tvCurrentTime.text = formatTime(currentPositionSeconds)
                } else {
                    if (isRepeatEnabled) {
                        currentPositionSeconds = 0
                        binding.seekBarProgress.progress = 0
                        binding.tvCurrentTime.text = formatTime(0)
                    } else {
                        switchTrack(next = true)
                    }
                }
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bindTrack(trackList[currentTrackIndex], initialProgress = 4)
        setupClickListeners()
        setupSeekBar()
        handler.postDelayed(progressRunnable, 1000L)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(progressRunnable)
    }

    private fun bindTrack(track: Track, initialProgress: Int = 0) {
        currentPositionSeconds = initialProgress
        binding.tvSongTitle.text = track.title
        binding.tvArtistName.text = track.artist
        binding.tvCoverTitle.text = track.coverTitle
        binding.tvCoverArtist.text = track.coverArtist
        binding.tvLosslessBadge.text = track.qualityLabel

        binding.seekBarProgress.max = track.durationSeconds
        binding.seekBarProgress.progress = initialProgress
        binding.tvCurrentTime.text = formatTime(initialProgress)
        binding.tvTotalTime.text = formatTime(track.durationSeconds)

        updateFavoriteIcon(track.isFavorite)
        updatePlayPauseIcon()
    }

    private fun setupClickListeners() {
        binding.btnCollapse.setOnClickListener {
            showToast("Collapse player")
        }

        binding.btnDevices.setOnClickListener {
            showToast("Select audio output device")
        }

        binding.btnQueue.setOnClickListener {
            showToast("Open playback queue")
        }

        binding.btnLyrics.setOnClickListener {
            showToast("Show lyrics for ${trackList[currentTrackIndex].title}")
        }

        binding.btnMore.setOnClickListener {
            showToast("More options")
        }

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayPauseIcon()
        }

        binding.btnPrevious.setOnClickListener {
            switchTrack(next = false)
        }

        binding.btnNext.setOnClickListener {
            switchTrack(next = true)
        }

        binding.btnShuffle.setOnClickListener {
            isShuffleEnabled = !isShuffleEnabled
            binding.btnShuffle.alpha = if (isShuffleEnabled) 1.0f else 0.72f
            showToast(if (isShuffleEnabled) "Shuffle ON" else "Shuffle OFF")
        }

        binding.btnRepeat.setOnClickListener {
            isRepeatEnabled = !isRepeatEnabled
            binding.btnRepeat.alpha = if (isRepeatEnabled) 1.0f else 0.72f
            showToast(if (isRepeatEnabled) "Repeat ON" else "Repeat OFF")
        }

        binding.btnFavorite.setOnClickListener {
            val track = trackList[currentTrackIndex]
            track.isFavorite = !track.isFavorite
            updateFavoriteIcon(track.isFavorite)
        }
    }

    private fun setupSeekBar() {
        binding.seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentPositionSeconds = progress
                    binding.tvCurrentTime.text = formatTime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = false
            }
        })
    }

    private fun switchTrack(next: Boolean) {
        currentTrackIndex = if (next) {
            if (isShuffleEnabled) {
                (trackList.indices - currentTrackIndex).random()
            } else {
                (currentTrackIndex + 1) % trackList.size
            }
        } else {
            if (currentTrackIndex - 1 < 0) trackList.size - 1 else currentTrackIndex - 1
        }
        isPlaying = true
        bindTrack(trackList[currentTrackIndex], initialProgress = 0)
    }

    private fun updatePlayPauseIcon() {
        val iconRes = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow
        binding.btnPlayPause.setImageResource(iconRes)
    }

    private fun updateFavoriteIcon(isFavorite: Boolean) {
        val iconRes = if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
        binding.btnFavorite.setImageResource(iconRes)
    }

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
```