下面代码以包名 `com.example.husnplayer` 为例，使用 ViewBinding、ConstraintLayout 和 RecyclerView。设计图中的专辑封面是照片级合成图，单靠 XML 无法精确复原；这里提供了可直接运行的矢量占位封面。若有原始封面图片，将其作为 `res/drawable/cover_husn.webp` 放入项目，并把布局中的 `@drawable/cover_scene` 改为 `@drawable/cover_husn`，即可获得更接近设计图的效果。其余色值和尺寸按所给截图估算。

项目需要启用 ViewBinding，并包含 `androidx.constraintlayout:constraintlayout`、`androidx.recyclerview:recyclerview` 和 `androidx.appcompat:appcompat` 依赖。

**`app/src/main/res/values/colors.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_top">#8ACAB9</color>
    <color name="page_middle">#A5D5C5</color>
    <color name="page_bottom">#75BEA8</color>
    <color name="ink">#134F46</color>
    <color name="muted_ink">#35796B</color>
    <color name="primary_button">#11715E</color>
    <color name="play_button">#A8CBDF</color>
    <color name="toolbar_button">#CAE7DE</color>
    <color name="segment">#D2E6DF</color>
    <color name="segment_selected">#E1EEE9</color>
    <color name="track">#70B09E</color>
    <color name="cover_dark">#25483F</color>
</resources>
```

**`app/src/main/res/drawable/bg_page.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="270"
        android:startColor="@color/page_top"
        android:centerColor="@color/page_middle"
        android:endColor="@color/page_bottom" />
</shape>
```

**`app/src/main/res/drawable/bg_toolbar_button.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/toolbar_button" />
    <corners android:radius="12dp" />
</shape>
```

**`app/src/main/res/drawable/bg_toolbar_circle.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/toolbar_button" />
    <corners android:radius="50dp" />
</shape>
```

**`app/src/main/res/drawable/bg_control_primary.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/primary_button" />
    <corners android:radius="50dp" />
</shape>
```

**`app/src/main/res/drawable/bg_control_play.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/play_button" />
    <corners android:radius="19dp" />
</shape>
```

**`app/src/main/res/drawable/bg_segments.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/segment" />
    <stroke android:width="3dp" android:color="#E9F3EF" />
    <corners android:radius="28dp" />
</shape>
```

**`app/src/main/res/drawable/bg_segment_selected.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/segment_selected" />
    <corners android:radius="20dp" />
</shape>
```

**`app/src/main/res/drawable/bg_seek_track.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background" android:gravity="center_vertical">
        <shape>
            <solid android:color="@color/track" />
            <size android:height="2dp" />
        </shape>
    </item>
    <item android:id="@android:id/progress" android:gravity="center_vertical">
        <clip>
            <shape>
                <solid android:color="@color/ink" />
                <size android:height="2dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

**`app/src/main/res/drawable/bg_seek_thumb.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/ink" />
    <size android:width="12dp" android:height="12dp" />
    <corners android:radius="6dp" />
</shape>
```

**`app/src/main/res/drawable/bg_cover.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="270"
        android:startColor="#355C50"
        android:centerColor="#638F79"
        android:endColor="#234B42" />
    <corners android:radius="11dp" />
</shape>
```

**`app/src/main/res/drawable/cover_scene.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="250dp"
    android:height="250dp"
    android:viewportWidth="250"
    android:viewportHeight="250">

    <path android:fillColor="#334F46"
        android:pathData="M0,132 L32,127 L65,138 L84,143 L130,144 L172,137 L250,128 L250,250 L0,250 Z" />
    <path android:fillColor="#487466"
        android:pathData="M0,150 Q64,141 119,150 Q188,143 250,150 L250,250 L0,250 Z" />
    <path android:fillColor="#2B554C"
        android:pathData="M0,190 Q52,184 96,190 Q164,180 250,187 L250,250 L0,250 Z" />

    <path android:fillColor="#183A34"
        android:pathData="M187,0 L250,0 L250,21 Q230,20 225,40 Q219,58 237,71 L250,83 L250,146 L239,144 L230,107 Q218,89 209,74 Q193,63 176,54 Q162,46 163,27 Q161,8 187,0 Z" />
    <path android:fillColor="#25473B"
        android:pathData="M205,0 Q187,10 195,25 Q174,12 164,22 Q149,35 162,47 Q146,48 150,61 Q167,72 182,62 Q197,80 211,62 Q226,65 227,49 Q247,48 250,31 L250,0 Z" />
    <path android:fillColor="#12352F"
        android:pathData="M0,62 Q13,43 29,55 Q45,45 53,65 Q65,65 64,79 Q54,92 40,83 Q29,99 15,90 L0,96 Z" />
    <path android:fillColor="#173C32"
        android:pathData="M0,85 Q12,80 17,98 Q31,91 42,106 Q34,119 20,116 L11,137 L0,132 Z" />

    <path android:fillColor="#203F39"
        android:pathData="M0,127 L35,127 L36,181 L0,183 Z" />
    <path android:fillColor="#102D29"
        android:pathData="M0,126 L14,115 L38,127 Z" />
    <path android:fillColor="#18362F"
        android:pathData="M34,122 L52,108 L67,126 L61,130 L53,121 L43,134 Z" />

    <path android:fillColor="#203E35"
        android:pathData="M125,89 Q132,83 137,91 L141,112 L138,150 L145,198 L138,202 L130,164 L126,202 L119,201 L120,148 L116,111 Z" />
    <path android:fillColor="#17352E"
        android:pathData="M125,79 Q132,75 137,81 L139,91 L132,98 L125,91 Z" />
    <path android:fillColor="#141F1E"
        android:pathData="M124,81 Q121,74 129,72 Q137,72 139,80 L136,84 L133,78 Z" />

    <path android:fillColor="#DE718A"
        android:pathData="M113,106 Q120,99 127,105 L133,125 L129,144 L139,161 L124,165 L108,156 L114,132 Z" />
    <path android:fillColor="#D85C78"
        android:pathData="M113,135 L129,138 L139,161 Q125,169 102,157 Z" />
    <path android:fillColor="#B9536C"
        android:pathData="M118,161 L125,162 L125,197 L119,198 Z M128,160 L134,158 L139,197 L133,199 Z" />
    <path android:fillColor="#DA7790"
        android:pathData="M118,196 L126,196 L129,201 L115,202 Z M133,196 L140,196 L144,201 L132,202 Z" />
    <path android:fillColor="#BF7380"
        android:pathData="M116,104 Q119,96 123,93 L130,94 L132,103 L127,110 Z" />
    <path android:fillColor="#28362F"
        android:pathData="M116,100 Q113,90 119,85 Q124,82 128,88 L129,96 L122,96 Z" />
    <path android:fillColor="#E18198"
        android:pathData="M126,109 L134,121 L131,126 L121,116 Z" />

    <path android:fillColor="#9FC0A6" android:fillAlpha="0.28"
        android:pathData="M0,190 Q60,186 108,190 Q174,186 250,191 L250,193 Q173,189 107,193 Q58,189 0,193 Z" />
    <path android:fillColor="#AECDB3" android:fillAlpha="0.20"
        android:pathData="M25,209 L105,209 L105,210 L25,210 Z M133,220 L230,220 L230,221 L133,221 Z M0,233 L151,233 L151,234 L0,234 Z" />
    <path android:fillColor="#D16F81" android:fillAlpha="0.28"
        android:pathData="M115,204 L139,204 L146,237 L108,237 Z" />
</vector>
```

**`app/src/main/res/drawable/ic_down.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp" android:height="20dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@android:color/transparent"
        android:strokeColor="@color/ink" android:strokeWidth="2"
        android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M6,9 L12,15 L18,9" />
</vector>
```

**`app/src/main/res/drawable/ic_previous.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp" android:height="22dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF"
        android:pathData="M6,6 L8,6 L8,18 L6,18 Z M18,6 L18,18 L9,12 Z" />
</vector>
```

**`app/src/main/res/drawable/ic_play.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="25dp" android:height="25dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#10212B"
        android:pathData="M8,5.5 Q8,4.5 9,5 L19,11 Q20,12 19,13 L9,19 Q8,19.5 8,18.5 Z" />
</vector>
```

**`app/src/main/res/drawable/ic_pause.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="25dp" android:height="25dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#10212B"
        android:pathData="M7,5 L10,5 Q11,5 11,6 L11,18 Q11,19 10,19 L7,19 Q6,19 6,18 L6,6 Q6,5 7,5 Z M15,5 L18,5 Q19,5 19,6 L19,18 Q19,19 18,19 L15,19 Q14,19 14,18 L14,6 Q14,5 15,5 Z" />
</vector>
```

**`app/src/main/res/drawable/ic_shuffle.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="19dp" android:height="19dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@android:color/transparent"
        android:strokeColor="@color/ink" android:strokeWidth="1.8"
        android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M4,7 L6,7 Q9,7 12,12 Q15,17 18,17 L20,17 M17,14 L20,17 L17,20 M4,17 L6,17 Q8,17 10,14 M14,10 Q16,7 18,7 L20,7 M17,4 L20,7 L17,10" />
</vector>
```

**`app/src/main/res/drawable/ic_repeat.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="19dp" android:height="19dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@android:color/transparent"
        android:strokeColor="@color/ink" android:strokeWidth="1.8"
        android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M5,9 L5,7 Q5,5 7,5 L19,5 M16,2 L19,5 L16,8 M19,15 L19,17 Q19,19 17,19 L5,19 M8,16 L5,19 L8,22" />
</vector>
```

**`app/src/main/res/drawable/ic_heart.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp" android:height="20dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@android:color/transparent"
        android:strokeColor="@color/ink" android:strokeWidth="1.8"
        android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M20.5,8.5 C20.5,5.2 16.4,3.8 13.9,6.1 L12,7.9 L10.1,6.1 C7.6,3.8 3.5,5.2 3.5,8.5 C3.5,12 7,15.2 12,19 C17,15.2 20.5,12 20.5,8.5 Z" />
</vector>
```

**`app/src/main/res/drawable/ic_library.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="19dp" android:height="19dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@android:color/transparent"
        android:strokeColor="@color/ink" android:strokeWidth="1.8"
        android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M14,4 L7,4 Q5,4 5,6 L5,18 Q5,20 7,20 L17,20 Q19,20 19,18 L19,12 M14,4 L14,9 L19,9 M14,4 L19,9" />
    <path android:fillColor="@color/ink"
        android:pathData="M12,10 L17,9 L17,15.5 C17,17 15,17.8 13.8,17.4 C12.8,17 12.8,15.8 13.8,15.2 C14.2,15 14.8,14.9 15.3,15 L15.3,11.3 L12,12 Z" />
</vector>
```

**`app/src/main/res/drawable/ic_queue.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="19dp" android:height="19dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@android:color/transparent"
        android:strokeColor="@color/ink" android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:pathData="M4,6 L18,6 M4,10 L15,10 M4,14 L12,14" />
    <path android:fillColor="@color/ink"
        android:pathData="M17,11 L21,10 L21,17 C21,18.4 19.7,19.2 18.5,18.8 C17.4,18.4 17.4,17.1 18.5,16.6 C18.8,16.4 19.2,16.4 19.5,16.4 L19.5,12.2 L17,12.8 Z" />
</vector>
```

**`app/src/main/res/layout/activity_main.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_page"
    android:fillViewport="true"
    android:overScrollMode="never"
    tools:context="com.example.husnplayer.MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingStart="18dp"
        android:paddingTop="12dp"
        android:paddingEnd="18dp"
        android:paddingBottom="8dp">

        <ImageView
            android:id="@+id/collapseButton"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_toolbar_circle"
            android:contentDescription="收起播放器"
            android:padding="7dp"
            android:src="@drawable/ic_down"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/toolbarTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Now Playing"
            android:textColor="@color/ink"
            android:textSize="13sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="@id/collapseButton"
            app:layout_constraintStart_toEndOf="@id/collapseButton"
            app:layout_constraintTop_toTopOf="@id/collapseButton"
            android:layout_marginStart="16dp" />

        <ImageView
            android:id="@+id/libraryButton"
            android:layout_width="36dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_toolbar_button"
            android:contentDescription="音乐库"
            android:padding="8dp"
            android:src="@drawable/ic_library"
            android:layout_marginEnd="4dp"
            app:layout_constraintEnd_toStartOf="@id/queueButton"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/queueButton"
            android:layout_width="36dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_toolbar_button"
            android:contentDescription="播放队列"
            android:padding="8dp"
            android:src="@drawable/ic_queue"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <FrameLayout
            android:id="@+id/coverFrame"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:layout_marginTop="20dp"
            android:background="@drawable/bg_cover"
            android:clipToOutline="true"
            android:elevation="2dp"
            app:layout_constraintDimensionRatio="1:1"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/collapseButton">

            <ImageView
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:contentDescription="Husn 专辑封面"
                android:scaleType="fitXY"
                android:src="@drawable/cover_scene" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_gravity="top"
                android:layout_marginTop="29dp"
                android:gravity="center"
                android:letterSpacing="0.46"
                android:text="H U S N"
                android:textColor="#D6E4D7"
                android:textSize="12sp"
                android:typeface="serif" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_gravity="bottom"
                android:layout_marginBottom="14dp"
                android:gravity="center"
                android:letterSpacing="0.35"
                android:text="A N U V  J A I N"
                android:textColor="#CADCCF"
                android:textSize="6sp" />
        </FrameLayout>

        <TextView
            android:id="@+id/songTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="21dp"
            android:text="Husn"
            android:textColor="@color/ink"
            android:textSize="19sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toStartOf="@id/librarySongButton"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/coverFrame"
            tools:text="Husn" />

        <TextView
            android:id="@+id/artistName"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="1dp"
            android:text="Anuv Jain"
            android:textColor="@color/muted_ink"
            android:textSize="14sp"
            app:layout_constraintEnd_toStartOf="@id/librarySongButton"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/songTitle"
            tools:text="Anuv Jain" />

        <ImageView
            android:id="@+id/librarySongButton"
            android:layout_width="35dp"
            android:layout_height="35dp"
            android:layout_marginEnd="2dp"
            android:background="@drawable/bg_toolbar_button"
            android:contentDescription="查看音乐库"
            android:padding="8dp"
            android:src="@drawable/ic_library"
            app:layout_constraintBottom_toBottomOf="@id/artistName"
            app:layout_constraintEnd_toStartOf="@id/moreButton"
            app:layout_constraintTop_toTopOf="@id/songTitle" />

        <TextView
            android:id="@+id/moreButton"
            android:layout_width="35dp"
            android:layout_height="35dp"
            android:background="@drawable/bg_toolbar_button"
            android:contentDescription="更多选项"
            android:gravity="center"
            android:text="⋮"
            android:textColor="@color/ink"
            android:textSize="21sp"
            app:layout_constraintBottom_toBottomOf="@id/librarySongButton"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/librarySongButton" />

        <SeekBar
            android:id="@+id/progressBar"
            android:layout_width="0dp"
            android:layout_height="19dp"
            android:layout_marginStart="-6dp"
            android:layout_marginTop="12dp"
            android:layout_marginEnd="-6dp"
            android:max="217"
            android:paddingStart="6dp"
            android:paddingEnd="6dp"
            android:progress="4"
            android:progressDrawable="@drawable/bg_seek_track"
            android:splitTrack="false"
            android:thumb="@drawable/bg_seek_thumb"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/artistName" />

        <TextView
            android:id="@+id/currentTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="3dp"
            android:text="00:04"
            android:textColor="@color/ink"
            android:textSize="11sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/progressBar" />

        <TextView
            android:id="@+id/qualityLabel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:background="@drawable/bg_toolbar_button"
            android:paddingStart="8dp"
            android:paddingTop="2dp"
            android:paddingEnd="8dp"
            android:paddingBottom="2dp"
            android:text="HI-RES LOSSLESS"
            android:textColor="@color/muted_ink"
            android:textSize="9sp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/progressBar" />

        <TextView
            android:id="@+id/totalTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="3dp"
            android:text="03:37"
            android:textColor="@color/ink"
            android:textSize="11sp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/progressBar" />

        <LinearLayout
            android:id="@+id/playbackControls"
            android:layout_width="wrap_content"
            android:layout_height="58dp"
            android:layout_marginTop="22dp"
            android:gravity="center"
            android:orientation="horizontal"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/totalTime">

            <ImageView
                android:id="@+id/previousButton"
                android:layout_width="74dp"
                android:layout_height="58dp"
                android:background="@drawable/bg_control_primary"
                android:contentDescription="上一首"
                android:padding="25dp"
                android:src="@drawable/ic_previous" />

            <ImageView
                android:id="@+id/playPauseButton"
                android:layout_width="74dp"
                android:layout_height="58dp"
                android:layout_marginStart="4dp"
                android:background="@drawable/bg_control_play"
                android:contentDescription="暂停"
                android:padding="17dp"
                android:src="@drawable/ic_pause" />

            <ImageView
                android:id="@+id/nextButton"
                android:layout_width="74dp"
                android:layout_height="58dp"
                android:layout_marginStart="4dp"
                android:background="@drawable/bg_control_primary"
                android:contentDescription="下一首"
                android:padding="25dp"
                android:rotation="180"
                android:src="@drawable/ic_previous" />
        </LinearLayout>

        <LinearLayout
            android:id="@+id/secondaryControls"
            android:layout_width="208dp"
            android:layout_height="49dp"
            android:layout_marginTop="16dp"
            android:background="@drawable/bg_segments"
            android:gravity="center"
            android:orientation="horizontal"
            android:padding="4dp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/playbackControls">

            <ImageView
                android:id="@+id/shuffleButton"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:background="@drawable/bg_segment_selected"
                android:contentDescription="随机播放：关闭"
                android:padding="11dp"
                android:src="@drawable/ic_shuffle" />

            <ImageView
                android:id="@+id/repeatButton"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_marginStart="4dp"
                android:layout_weight="1"
                android:background="@drawable/bg_segment_selected"
                android:contentDescription="循环播放：关闭"
                android:padding="11dp"
                android:src="@drawable/ic_repeat" />

            <ImageView
                android:id="@+id/favoriteButton"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_marginStart="4dp"
                android:layout_weight="1"
                android:background="@drawable/bg_segment_selected"
                android:contentDescription="收藏歌曲"
                android:padding="10dp"
                android:src="@drawable/ic_heart" />
        </LinearLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</ScrollView>
```

**`app/src/main/res/layout/item_track.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="64dp"
    android:paddingStart="16dp"
    android:paddingEnd="16dp">

    <TextView
        android:id="@+id/trackTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/ink"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toTopOf="@id/trackArtist"
        app:layout_constraintEnd_toStartOf="@id/trackDuration"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintVertical_chainStyle="packed" />

    <TextView
        android:id="@+id/trackArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:textColor="@color/muted_ink"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toStartOf="@id/trackDuration"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/trackTitle" />

    <TextView
        android:id="@+id/trackDuration"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:textColor="@color/muted_ink"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/java/com/example/husnplayer/MainActivity.kt`**
```kotlin
package com.example.husnplayer

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.PopupMenu
import android.widget.SeekBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.husnplayer.databinding.ActivityMainBinding
import com.example.husnplayer.databinding.ItemTrackBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private data class Track(
        val title: String,
        val artist: String,
        val durationSeconds: Int
    )

    private val tracks = listOf(
        Track("Husn", "Anuv Jain", 217),
        Track("Baarishein", "Anuv Jain", 207),
        Track("Gul", "Anuv Jain", 226)
    )

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private var trackIndex = 0
    private var positionSeconds = 4
    private var isPlaying = true
    private var isShuffled = false
    private var isRepeating = false
    private var isFavorite = false

    private val playbackTick = object : Runnable {
        override fun run() {
            if (isPlaying) {
                positionSeconds++
                if (positionSeconds >= tracks[trackIndex].durationSeconds) {
                    if (isRepeating) {
                        positionSeconds = 0
                    } else {
                        selectTrack(nextIndex())
                    }
                }
                updateProgress()
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateTrack()
        updatePlayButton()
        updateModeButtons()
        bindActions()
        handler.postDelayed(playbackTick, 1000)
    }

    override fun onDestroy() {
        handler.removeCallbacks(playbackTick)
        super.onDestroy()
    }

    private fun bindActions() {
        binding.collapseButton.setOnClickListener { finish() }
        binding.libraryButton.setOnClickListener { showQueue("音乐库") }
        binding.librarySongButton.setOnClickListener { showQueue("音乐库") }
        binding.queueButton.setOnClickListener { showQueue("播放队列") }

        binding.previousButton.setOnClickListener {
            if (positionSeconds > 3) {
                positionSeconds = 0
                updateProgress()
            } else {
                selectTrack((trackIndex - 1 + tracks.size) % tracks.size)
            }
        }

        binding.nextButton.setOnClickListener { selectTrack(nextIndex()) }

        binding.playPauseButton.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayButton()
        }

        binding.shuffleButton.setOnClickListener {
            isShuffled = !isShuffled
            updateModeButtons()
        }

        binding.repeatButton.setOnClickListener {
            isRepeating = !isRepeating
            updateModeButtons()
        }

        binding.favoriteButton.setOnClickListener {
            isFavorite = !isFavorite
            updateModeButtons()
        }

        binding.progressBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        positionSeconds = progress
                        binding.currentTime.text = formatTime(progress)
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
            }
        )

        binding.moreButton.setOnClickListener { anchor ->
            PopupMenu(this, anchor).apply {
                menu.add("播放队列").setOnMenuItemClickListener {
                    showQueue("播放队列")
                    true
                }
                menu.add("从头播放").setOnMenuItemClickListener {
                    positionSeconds = 0
                    isPlaying = true
                    updateProgress()
                    updatePlayButton()
                    true
                }
                show()
            }
        }
    }

    private fun nextIndex(): Int {
        if (!isShuffled || tracks.size == 1) {
            return (trackIndex + 1) % tracks.size
        }
        return (tracks.indices.filter { it != trackIndex }).random()
    }

    private fun selectTrack(index: Int) {
        trackIndex = index
        positionSeconds = 0
        updateTrack()
    }

    private fun updateTrack() {
        val track = tracks[trackIndex]
        binding.songTitle.text = track.title
        binding.artistName.text = track.artist
        binding.totalTime.text = formatTime(track.durationSeconds)
        binding.progressBar.max = track.durationSeconds
        updateProgress()
    }

    private fun updateProgress() {
        binding.progressBar.progress = positionSeconds
        binding.currentTime.text = formatTime(positionSeconds)
    }

    private fun updatePlayButton() {
        binding.playPauseButton.setImageResource(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
        binding.playPauseButton.contentDescription =
            if (isPlaying) "暂停" else "播放"
    }

    private fun updateModeButtons() {
        binding.shuffleButton.alpha = if (isShuffled) 1f else 0.75f
        binding.repeatButton.alpha = if (isRepeating) 1f else 0.75f
        binding.favoriteButton.alpha = if (isFavorite) 1f else 0.75f

        binding.shuffleButton.contentDescription =
            if (isShuffled) "随机播放：开启" else "随机播放：关闭"
        binding.repeatButton.contentDescription =
            if (isRepeating) "循环播放：开启" else "循环播放：关闭"
        binding.favoriteButton.contentDescription =
            if (isFavorite) "取消收藏" else "收藏歌曲"
    }

    private fun showQueue(title: String) {
        val list = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = TrackAdapter(tracks) { index ->
                selectTrack(index)
                isPlaying = true
                updatePlayButton()
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(title)
            .setView(list)
            .setNegativeButton("关闭", null)
            .create()

        (list.adapter as TrackAdapter).onSelection = {
            selectTrack(it)
            isPlaying = true
            updatePlayButton()
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun formatTime(seconds: Int): String =
        String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)

    private class TrackAdapter(
        private val tracks: List<Track>,
        var onSelection: (Int) -> Unit
    ) : RecyclerView.Adapter<TrackAdapter.TrackHolder>() {

        class TrackHolder(val binding: ItemTrackBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackHolder {
            val binding = ItemTrackBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return TrackHolder(binding)
        }

        override fun getItemCount(): Int = tracks.size

        override fun onBindViewHolder(holder: TrackHolder, position: Int) {
            val track = tracks[position]
            holder.binding.trackTitle.text = track.title
            holder.binding.trackArtist.text = track.artist
            holder.binding.trackDuration.text = String.format(
                Locale.US,
                "%02d:%02d",
                track.durationSeconds / 60,
                track.durationSeconds % 60
            )
            holder.binding.root.setOnClickListener {
                val selected = holder.bindingAdapterPosition
                if (selected != RecyclerView.NO_POSITION) onSelection(selected)
            }
        }
    }
}
```

这里的播放进度由 Mock 定时器驱动，尚未接入实际音频播放；接入 Media3 后，应由播放器状态更新进度与播放按钮。