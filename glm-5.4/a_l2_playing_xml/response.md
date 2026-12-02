以下是完整实现代码，按文件分块输出。

---

**res/values/colors.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 外层手机边框粉色 -->
    <color name="frame_pink">#F0A8BC</color>

    <!-- 页面主背景绿 -->
    <color name="bg_green">#8FBF9F</color>

    <!-- 相册封面渐变 -->
    <color name="album_green_top">#86B896</color>
    <color name="album_green_bottom">#6FA98A</color>
    <color name="album_text">#2E6B50</color>

    <!-- 顶部薄荷绿圆形按钮 -->
    <color name="mint_button">#CFE8D5</color>

    <!-- 深绿色（按钮 / 文本 / 进度） -->
    <color name="dark_green">#14503C</color>
    <color name="dark_green_icon">#0F4433</color>

    <!-- 半透明白（顶部按钮组背景、Hi-Res 描边） -->
    <color name="translucent_white">#8CFFFFFF</color>
    <color name="translucent_white_border">#66FFFFFF</color>

    <!-- 暂停按钮淡蓝 -->
    <color name="light_blue">#C6D6F4</color>

    <!-- 白色底栏 -->
    <color name="white">#FFFFFF</color>
    <color name="white_button">#FDFDFD</color>
    <color name="white_button_stroke">#14000000</color>

    <!-- 时间文本 -->
    <color name="text_time">#0F4433</color>

    <!-- 进度条 -->
    <color name="progress_track">#66FFFFFF</color>
</resources>
```

---

**res/drawable/bg_root_frame.xml**（外层粉色圆角背景）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/frame_pink" />
    <corners android:radius="24dp" />
</shape>
```

---

**res/drawable/bg_screen_green.xml**（内层绿色圆角卡片）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_green" />
    <corners android:radius="22dp" />
</shape>
```

---

**res/drawable/bg_circle_mint.xml**（顶部返回圆形按钮）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint_button" />
</shape>
```

---

**res/drawable/bg_top_button_group.xml**（右上角按钮组胶囊背景）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/translucent_white" />
    <corners android:radius="20dp" />
</shape>
```

---

**res/drawable/bg_playlist_button.xml**（右上角绿色列表按钮）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/dark_green" />
    <corners android:radius="14dp" />
</shape>
```

---

**res/drawable/bg_album_card.xml**（专辑封面渐变圆角）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:startColor="@color/album_green_top"
        android:endColor="@color/album_green_bottom"
        android:type="linear" />
    <corners android:radius="20dp" />
</shape>
```

---

**res/drawable/bg_circle_light_mint.xml**（队列/更多 小圆形按钮）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint_button" />
</shape>
```

---

**res/drawable/bg_circle_dark_green.xml**（上一首/下一首 深绿圆形按钮）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dark_green" />
</shape>
```

---

**res/drawable/bg_pause_button.xml**（中央暂停淡蓝圆角方形）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/light_blue" />
    <corners android:radius="28dp" />
</shape>
```

---

**res/drawable/bg_hi_res_pill.xml**（HI-RES LOSSLESS 描边胶囊）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@android:color/transparent" />
    <stroke
        android:width="1dp"
        android:color="@color/translucent_white_border" />
    <corners android:radius="20dp" />
</shape>
```

---

**res/drawable/seekbar_progress.xml**（进度条 layer-list）

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <!-- 轨道 -->
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <solid android:color="@color/progress_track" />
            <corners android:radius="2dp" />
        </shape>
    </item>
    <!-- 已播放进度 -->
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <solid android:color="@color/dark_green" />
                <corners android:radius="2dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

---

**res/drawable/seekbar_thumb.xml**（进度条圆点）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dark_green" />
    <size
        android:width="12dp"
        android:height="12dp" />
</shape>
```

---

**res/drawable/bg_bottom_bar.xml**（底部白色胶囊栏）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="26dp" />
</shape>
```

---

**res/drawable/bg_bottom_button.xml**（底部栏内三个小按钮）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white_button" />
    <stroke
        android:width="1dp"
        android:color="@color/white_button_stroke" />
    <corners android:radius="20dp" />
</shape>
```

---

**res/drawable/ic_back.xml**（向下箭头）

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M6,9 L12,15 L18,9"
        android:strokeColor="@color/dark_green_icon"
        android:strokeWidth="2.4"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="@android:color/transparent" />
</vector>
```

---

**res/drawable/ic_cast.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/dark_green_icon"
        android:pathData="M1,18v3h3c0,-1.66 -1.34,-3 -3,-3zM1,16v2c2.76,0 5,-2.24 5,-5L4,13c0,1.66 -1.34,3 -3,3zM1,11v2c3.87,0 7,-3.13 7,-7L6,6c0,2.76 -2.24,5 -5,5zM21,3L3,3v6h2L5,5h14v14h-7v2h7c1.1,0 2,-0.9 2,-2L23,5c0,-1.1 -0.9,-2 -2,-2z" />
</vector>
```

---

**res/drawable/ic_playlist.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/mint_button"
        android:pathData="M15,6L3,6v2h12L15,6zM15,10L3,10v2h12v-2zM3,16h8v-2L3,14v2zM20,6v8.18c-0.31,-0.11 -0.65,-0.18 -1,-0.18 -1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3L22,8h1L23,6h-3z" />
</vector>
```

---

**res/drawable/ic_queue.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/dark_green_icon"
        android:pathData="M15,6L3,6v2h12L15,6zM15,10L3,10v2h12v-2zM3,16h8v-2L3,14v2zM19,6v8.18c-0.31,-0.11 -0.65,-0.18 -1,-0.18 -1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3L21,8h2L23,6h-4z" />
</vector>
```

---

**res/drawable/ic_more.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/dark_green_icon"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

---

**res/drawable/ic_previous.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/mint_button"
        android:pathData="M6,6h2v12L6,18zM9.5,12l8.5,6L18,6z" />
</vector>
```

---

**res/drawable/ic_next.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/mint_button"
        android:pathData="M6,18l8.5,-6L6,6v12zM16,6v12h2L18,6z" />
</vector>
```

---

**res/drawable/ic_pause.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/dark_green_icon"
        android:pathData="M6,19h4L10,5L6,5v14zM14,19h4L18,5h-4v14z" />
</vector>
```

---

**res/drawable/ic_play.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/dark_green_icon"
        android:pathData="M8,5v14l11,-7z" />
</vector>
```

---

**res/drawable/ic_shuffle.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/dark_green_icon"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5L20,4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20L20,20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

---

**res/drawable/ic_repeat.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/dark_green_icon"
        android:pathData="M7,7h10v3l4,-4 -4,-4v3L5,5v6h2L7,7zM17,17L7,17v-3l-4,4 4,4v-3h12v-6h-2v4z" />
</vector>
```

---

**res/drawable/ic_heart.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/dark_green_icon"
        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
</vector>
```

---

**res/layout/activity_main.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_root_frame"
    android:padding="8dp"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scroll_content"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:fillViewport="true"
        android:overScrollMode="never"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_screen_green"
            android:paddingHorizontal="16dp"
            android:paddingTop="16dp"
            android:paddingBottom="16dp">

            <!-- ===== 顶部栏 ===== -->
            <ImageButton
                android:id="@+id/btn_back"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:background="@drawable/bg_circle_mint"
                android:contentDescription="Back"
                android:padding="10dp"
                android:src="@drawable/ic_back"
                app:layout_constraintBottom_toBottomOf="@id/tv_header_title"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="@id/tv_header_title" />

            <TextView
                android:id="@+id/tv_header_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:fontFamily="sans-serif-medium"
                android:text="Now Playing"
                android:textColor="@color/dark_green"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toEndOf="@id/btn_back"
                app:layout_constraintTop_toTopOf="parent" />

            <LinearLayout
                android:id="@+id/top_button_group"
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:background="@drawable/bg_top_button_group"
                android:gravity="center"
                android:orientation="horizontal"
                android:padding="3dp"
                app:layout_constraintBottom_toBottomOf="@id/tv_header_title"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tv_header_title">

                <ImageButton
                    android:id="@+id/btn_cast"
                    android:layout_width="34dp"
                    android:layout_height="34dp"
                    android:background="@android:color/transparent"
                    android:contentDescription="Cast"
                    android:padding="8dp"
                    android:src="@drawable/ic_cast" />

                <ImageButton
                    android:id="@+id/btn_playlist"
                    android:layout_width="34dp"
                    android:layout_height="34dp"
                    android:background="@drawable/bg_playlist_button"
                    android:contentDescription="Playlist"
                    android:padding="9dp"
                    android:src="@drawable/ic_playlist" />
            </LinearLayout>

            <!-- ===== 专辑封面 ===== -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/album_card"
                android:layout_width="match_parent"
                android:layout_height="0dp"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_album_card"
                app:layout_constraintDimensionRatio="1:1.12"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tv_header_title">

                <TextView
                    android:id="@+id/tv_album_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="32dp"
                    android:letterSpacing="0.5"
                    android:text="HUSN"
                    android:textColor="@color/album_text"
                    android:textSize="22sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <!-- 装饰性粉色人形剪影区域（用简单图形模拟封面主视觉） -->
                <View
                    android:id="@+id/album_art_decoration"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:layout_marginHorizontal="56dp"
                    android:background="@drawable/bg_album_art_figure"
                    app:layout_constraintBottom_toTopOf="@id/tv_album_artist"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintHeight_percent="0.55"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_album_title" />

                <TextView
                    android:id="@+id/tv_album_artist"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="24dp"
                    android:letterSpacing="0.4"
                    android:text="A N U V   J A I N"
                    android:textColor="@color/album_text"
                    android:textSize="11sp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- ===== 歌曲信息区 ===== -->
            <TextView
                android:id="@+id/tv_song_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                android:text="Husn"
                android:textColor="@color/dark_green"
                android:textSize="22sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/album_card" />

            <TextView
                android:id="@+id/tv_song_artist"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="Anuv Jain"
                android:textColor="@color/dark_green"
                android:textSize="15sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tv_song_title" />

            <ImageButton
                android:id="@+id/btn_queue"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:background="@drawable/bg_circle_light_mint"
                android:contentDescription="Queue"
                android:padding="9dp"
                android:src="@drawable/ic_queue"
                app:layout_constraintBottom_toBottomOf="@id/tv_song_artist"
                app:layout_constraintEnd_toStartOf="@id/btn_more"
                app:layout_constraintTop_toTopOf="@id/tv_song_title" />

            <ImageButton
                android:id="@+id/btn_more"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:layout_marginStart="10dp"
                android: