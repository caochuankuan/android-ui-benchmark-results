以下代码使用包名 `com.example.nowplaying`，封面通过 drawable 矢量绘制，不依赖外部图片资源。页面没有列表，因此无需 RecyclerView 和 Adapter；播放进度、暂停、切歌及底部按钮状态均由 Mock 数据驱动。

### app/src/main/res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="screen_top">#7ABAA5</color>
    <color name="screen_center">#7EBAA2</color>
    <color name="screen_bottom">#B4DDBF</color>

    <color name="text_primary">#103D2E</color>
    <color name="text_secondary">#315F4D</color>

    <color name="soft_surface">#B9DCCB</color>
    <color name="soft_surface_strong">#C8E5D5</color>

    <color name="control_green_top">#0E7052</color>
    <color name="control_green_bottom">#0A5F45</color>
    <color name="control_icon">#DDF3E6</color>

    <color name="pause_surface_top">#B4DDE0</color>
    <color name="pause_surface_bottom">#A1CCCF</color>

    <color name="bottom_pill_top">#E0EFE2</color>
    <color name="bottom_pill_bottom">#CDE5D3</color>
    <color name="bottom_pill_stroke">#EAF5EB</color>
    <color name="bottom_divider">#AACBB8</color>

    <color name="seek_track">#4B886F</color>
    <color name="seek_progress">#0E5B43</color>

    <color name="quality_background">#6B987F</color>
    <color name="quality_text">#D0E4D3</color>

    <color name="album_top">#1D3A31</color>
    <color name="album_center">#4E6E5E</color>
    <color name="album_bottom">#78917C</color>
    <color name="album_stroke">#557465</color>
    <color name="album_title">#C2D0C2</color>
    <color name="album_artist">#A8BCAD</color>
</resources>
```

### app/src/main/res/values/themes.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.NowPlaying" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="colorPrimary">@color/control_green_top</item>
        <item name="colorPrimaryDark">@color/control_green_bottom</item>
        <item name="colorAccent">@color/control_green_top</item>
        <item name="android:fontFamily">sans</item>
        <item name="android:windowBackground">@drawable/bg_screen</item>
        <item name="android:statusBarColor">@color/screen_top</item>
        <item name="android:navigationBarColor">@color/screen_bottom</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:windowActionModeOverlay">true</item>
    </style>
</resources>
```

### app/src/main/res/drawable/bg_screen.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/screen_top"
        android:centerColor="@color/screen_center"
        android:endColor="@color/screen_bottom"
        android:type="linear" />
</shape>
```

### app/src/main/res/drawable/bg_circle_soft.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/soft_surface_strong" />
</shape>
```

### app/src/main/res/drawable/bg_top_action.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/soft_surface" />
    <corners android:radius="8dp" />
</shape>
```

### app/src/main/res/drawable/bg_album_art.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/album_top"
        android:centerColor="@color/album_center"
        android:endColor="@color/album_bottom"
        android:type="linear" />
    <corners android:radius="12dp" />
    <stroke
        android:width="0.5dp"
        android:color="@color/album_stroke" />
</shape>
```

### app/src/main/res/drawable/img_album_husn.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="246dp"
    android:height="246dp"
    android:viewportWidth="246"
    android:viewportHeight="246">

    <path
        android:fillColor="#102920"
        android:pathData="M145,0L246,0L246,69C234,66 229,56 218,58C207,60 204,48 193,51C182,54 176,43 166,44C154,45 151,34 158,28C145,25 141,15 145,0Z" />

    <path
        android:fillColor="#173128"
        android:pathData="M0,67C8,61 16,66 20,72C27,65 38,69 39,78C50,75 58,82 55,91C65,96 58,107 48,106C45,117 30,119 24,109C15,116 4,110 5,101C-3,96 -4,77 0,67Z" />

    <path
        android:fillColor="#203B30"
        android:pathData="M48,105C53,99 62,102 64,108C72,105 79,112 75,119C82,124 76,132 68,130C63,137 53,132 54,125C45,124 42,112 48,105Z" />

    <path
        android:fillColor="#819482"
        android:pathData="M0,126L18,116L40,126L40,184L0,184Z" />

    <path
        android:fillColor="#223B31"
        android:pathData="M0,126L18,116L40,126L32,133L18,125L0,135Z" />

    <path
        android:fillColor="#314C3E"
        android:pathData="M25,140L34,137L34,151L27,154Z" />

    <path
        android:fillColor="#18352A"
        android:pathData="M213,58C220,64 218,79 215,91C212,105 216,118 212,133C209,145 211,166 207,184L198,184C201,163 199,146 202,129C205,114 200,102 205,87C208,76 206,64 213,58Z" />

    <path
        android:fillColor="#18352A"
        android:pathData="M208,88C197,84 190,77 184,67L188,65C195,75 202,78 211,80ZM210,112C221,102 229,99 240,99L240,103C229,104 221,109 211,120Z" />

    <path
        android:fillColor="#27483A"
        android:pathData="M225,102C233,97 242,102 246,109L246,184L234,184C237,165 229,153 232,139C234,126 222,117 225,102Z" />

    <path
        android:fillColor="#486552"
        android:fillAlpha="0.55"
        android:pathData="M0,184L246,184L246,246L0,246Z" />

    <path
        android:strokeColor="#91A18C"
        android:strokeWidth="1"
        android:strokeAlpha="0.35"
        android:fillColor="@android:color/transparent"
        android:pathData="M0,192L78,192M151,193L246,193M0,207L91,207M157,210L246,210M8,229L83,229M146,232L236,232" />

    <path
        android:fillColor="#2B4237"
        android:pathData="M127,85C133,83 137,88 136,94C135,100 129,102 125,98C121,94 122,87 127,85Z" />

    <path
        android:fillColor="#52675A"
        android:pathData="M124,101C130,98 136,102 138,110L141,139L137,158L124,158L121,132L120,112C120,107 121,103 124,101Z" />

    <path
        android:fillColor="#344C3F"
        android:pathData="M126,156L132,156L132,184L128,199L124,199L126,181ZM134,156L139,156L142,183L148,195L144,198L137,186Z" />

    <path
        android:fillColor="#263C32"
        android:pathData="M114,86C120,83 124,89 122,96C121,102 114,102 112,97C109,93 110,88 114,86Z" />

    <path
        android:fillColor="#D78B8E"
        android:pathData="M112,102C118,99 124,104 124,111L127,133L121,139L128,160C121,166 110,165 104,159L109,138L106,119C105,111 107,105 112,102Z" />

    <path
        android:fillColor="#E09A9B"
        android:pathData="M109,108C111,105 114,104 116,105L113,137L108,153L105,157L109,135Z" />

    <path
        android:fillColor="#C67E83"
        android:pathData="M109,161L115,162L113,188L109,204L105,204L108,187ZM119,162L124,160L126,187L132,198L129,201L122,191Z" />

    <path
        android:fillColor="#B9757B"
        android:fillAlpha="0.38"
        android:pathData="M105,207L110,207L116,231L108,231ZM125,204L130,203L139,224L132,225Z" />

    <path
        android:fillColor="#142D24"
        android:pathData="M35,174C43,169 50,174 48,181L43,184L35,184Z" />
</vector>
```

### app/src/main/res/drawable/bg_quality_badge.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/quality_background" />
    <corners android:radius="10dp" />
</shape>
```

### app/src/main/res/drawable/bg_control_primary.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/control_green_top"
        android:endColor="@color/control_green_bottom" />
    <corners android:radius="28dp" />
</shape>
```

### app/src/main/res/drawable/bg_control_pause.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/pause_surface_top"
        android:endColor="@color/pause_surface_bottom" />
    <corners android:radius="22dp" />
</shape>
```

### app/src/main/res/drawable/bg_bottom_pill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/bottom_pill_top"
        android:endColor="@color/bottom_pill_bottom" />
    <corners android:radius="25dp" />
    <stroke
        android:width="1dp"
        android:color="@color/bottom_pill_stroke" />
</shape>
```

### app/src/main/res/drawable/seekbar_progress.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@android:id/background"
        android:gravity="center_vertical">
        <shape android:shape="rectangle">
            <size android:height="2dp" />
            <corners android:radius="1dp" />
            <solid android:color="@color/seek_track" />
        </shape>
    </item>

    <item
        android:id="@android:id/secondaryProgress"
        android:gravity="center_vertical">
        <clip>
            <shape android:shape="rectangle">
                <size android:height="2dp" />
                <corners android:radius="1dp" />
                <solid android:color="@color/seek_track" />
            </shape>
        </clip>
    </item>

    <item
        android:id="@android:id/progress"
        android:gravity="center_vertical">
        <clip>
            <shape android:shape="rectangle">
                <size android:height="2dp" />
                <corners android:radius="1dp" />
                <solid android:color="@color/seek_progress" />
            </shape>
        </clip>
    </item>
</layer-list>
```

### app/src/main/res/drawable/seekbar_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="8dp"
        android:height="8dp" />
    <solid android:color="@color/seek_progress" />
    <stroke
        android:width="0.5dp"
        android:color="@color/screen_center" />
</shape>
```

### app/src/main/res/drawable/ic_chevron_down.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M7,9.5L12,14.5L17,9.5"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

### app/src/main/res/drawable/ic_pip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M6,5H18C19.1,5 20,5.9 20,7V17C20,18.1 19.1,19 18,19H6C4.9,19 4,18.1 4,17V7C4,5.9 4.9,5 6,5Z"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.5"
        android:strokeLineJoin="round" />
    <path
        android:pathData="M12,11H18V17H12Z"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.4" />
    <path
        android:pathData="M7,9L10,12M10,9V12H7"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.4"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

### app/src/main/res/drawable/ic_queue.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M4,6.5H15M4,11.5H12M4,16.5H10"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.7"
        android:strokeLineCap="round" />
    <path
        android:pathData="M16,9L20,12L16,15Z"
        android:fillColor="@color/text_primary" />
    <path
        android:pathData="M15,18H20"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.7"
        android:strokeLineCap="round" />
</vector>
```

### app/src/main/res/drawable/ic_lyrics.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M5,4H19V20H5Z"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.4"
        android:strokeLineJoin="round" />
    <path
        android:pathData="M8,8H16M8,12H13M8,16H11"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.4"
        android:strokeLineCap="round" />
    <path
        android:pathData="M15,14V18M15,14L18,13"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.3"
        android:strokeLineCap="round" />
</vector>
```

### app/src/main/res/drawable/ic_more_vert.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M12,8C13.1,8 14,7.1 14,6C14,4.9 13.1,4 12,4C10.9,4 10,4.9 10,6C10,7.1 10.9,8 12,8ZM12,10C10.9,10 10,10.9 10,12C10,13.1 10.9,14 12,14C13.1,14 14,13.1 14,12C14,10.9 13.1,10 12,10ZM12,16C10.9,16 10,16.9 10,18C10,19.1 10.9,20 12,20C13.1,20 14,19.1 14,18C14,16.9 13.1,16 12,16Z" />
</vector>
```

### app/src/main/res/drawable/ic_skip_previous.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/control_icon"
        android:pathData="M6,6H8.2V18H6ZM18.5,6L9.8,12L18.5,18Z" />
</vector>
```

### app/src/main/res/drawable/ic_skip_next.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/control_icon"
        android:pathData="M15.8,6H18V18H15.8ZM5.5,6L14.2,12L5.5,18Z" />
</vector>
```

### app/src/main/res/drawable/ic_pause.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M7,5H10.3V19H7ZM13.7,5H17V19H13.7Z" />
</vector>
```

### app/src/main/res/drawable/ic_play.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M8,5L19,12L8,19Z" />
</vector>
```

### app/src/main/res/drawable/ic_shuffle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M3,6H5.2C7.4,6 9.1,7.2 10.7,9.2L14.1,13.7C15.1,15 16.2,15.7 17.7,15.7H20M17,12.8L20,15.7L17,18.6M3,18H5.2C6.8,18 8.1,17.3 9.3,16M13.2,10.5C14.7,7.9 15.9,6 17.8,6H20M17,3.2L20,6L17,8.8"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

### app/src/main/res/drawable/ic_repeat.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M17,2L21,6L17,10V7H7V12H5V6C5,5.4 5.4,5 6,5H17ZM7,22L3,18L7,14V17H17V12H19V18C19,18.6 18.6,19 18,19H7Z"
        android:fillColor="@color/text_primary" />
</vector>
```

### app/src/main/res/drawable/ic_heart_outline.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M12,20.2L10.55,18.86C5.4,14.36 2,11.28 2,7.5C2,4.42 4.42,2 7.5,2C9.24,2 10.91,2.81 12,4.09C13.09,2.81 14.76,2 16.5,2C19.58,2 22,4.42 22,7.5C22,11.28 18.6,14.36 13.45,18.86L12,20.2Z"
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="1.6"
        android:strokeLineJoin="round" />
</vector>
```

### app/src/main/res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_screen"
    android:clipToPadding="false"
    android:fillViewport="true"
    android:overScrollMode="ifContentScrolls"
    tools:context=".MainActivity"
    tools:ignore="HardcodedText">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingBottom="14dp">

        <ImageView
            android:id="@+id/btnCollapse"
            android:layout_width="30dp"
            android:layout_height="30dp"
            android:layout_marginStart="14dp"
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_circle_soft"
            android:clickable="true"
            android:contentDescription="Collapse player"
            android:focusable="true"
            android:foreground="?attr/selectableItemBackgroundBorderless"
            android:padding="7dp"
            android:src="@drawable/ic_chevron_down"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/txtNowPlaying"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif-medium"
            android:includeFontPadding="false"
            android:text="Now Playing"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toStartOf="@id/btnPip"
            app:layout_constraintStart_toEndOf="@id/btnCollapse"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <ImageView
            android:id="@+id/btnQueue"
            android:layout_width="30dp"
            android:layout_height="28dp"
            android:layout_marginTop="12dp"
            android:layout_marginEnd="20dp"
            android:background="@drawable/bg_top_action"
            android:clickable="true"
            android:contentDescription="Open queue"
            android:focusable="true"
            android:foreground="?attr/selectableItemBackgroundBorderless"
            android:padding="6dp"
            android:src="@drawable/ic_queue"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/btnPip"
            android:layout_width="30dp"
            android:layout_height="28dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_top_action"
            android:clickable="true"
            android:contentDescription="Mini player"
            android:focusable="true"
            android:foreground="?attr/selectableItemBackgroundBorderless"
            android:padding="6dp"
            android:src="@drawable/ic_pip"
            app:layout_constraintBottom_toBottomOf="@id/btnQueue"
            app:layout_constraintEnd_toStartOf="@id/btnQueue"
            app:layout_constraintTop_toTopOf="@id/btnQueue" />

        <FrameLayout
            android:id="@+id/albumContainer"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:layout_marginStart="18dp"
            android:layout_marginTop="62dp"
            android:layout_marginEnd="18dp"
            android:background="@drawable/bg_album_art"
            android:clipChildren="true"
            android:clipToOutline="true"
            android:elevation="5dp"
            app:layout_constraintDimensionRatio="1:1"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <ImageView
                android:id="@+id/imgAlbumArt"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:contentDescription="Husn album artwork"
                android:scaleType="fitXY"
                android:src="@drawable/img_album_husn" />

            <TextView
                android:id="@+id/txtAlbumTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="top|center_horizontal"
                android:layout_marginTop="23dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:letterSpacing="0.42"
                android:textColor="@color/album_title"
                android:textSize="13sp"
                tools:text="HUSN" />

            <TextView
                android:id="@+id/txtAlbumArtist"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="bottom|center_horizontal"
                android:layout_marginBottom="13dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:letterSpacing="0.30"
                android:textColor="@color/album_artist"
                android:textSize="7sp"
                tools:text="ANUV JAIN" />
        </FrameLayout>

        <TextView
            android:id="@+id/txtSongTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="18dp"
            android:layout_marginTop="20dp"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:textColor="@color/text_primary"
            android:textSize="20sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/albumContainer"
            tools:text="Husn" />

        <TextView
            android:id="@+id/txtArtist"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="4dp"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:textColor="@color/text_secondary"
            android:textSize="13sp"
            app:layout_constraintStart_toStartOf="@id/txtSongTitle"
            app:layout_constraintTop_toBottomOf="@id/txtSongTitle"
            tools:text="Anuv Jain" />

        <ImageView
            android:id="@+id/btnMore"
            android:layout_width="30dp"
            android:layout_height="32dp"
            android:layout_marginEnd="2dp"
            android:background="@null"
            android:clickable="true"
            android:contentDescription="More options"
            android:focusable="true"
            android:foreground="?attr/selectableItemBackgroundBorderless"
            android:padding="4dp"
            android:src="@drawable/ic_more_vert"
            app:layout_constraintBottom_toBottomOf="@id/txtArtist"
            app:layout_constraintEnd_toEndOf="@id/albumContainer"
            app:layout_constraintTop_toTopOf="@id/txtSongTitle" />

        <ImageView
            android:id="@+id/btnLyrics"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:layout_marginEnd="2dp"
            android:background="@drawable/bg_top_action"
            android:clickable="true"
            android:contentDescription="Show lyrics"
            android:focusable="true"
            android:foreground="?attr/selectableItemBackgroundBorderless"
            android:padding="7dp"
            android:src="@drawable/ic_lyrics"
            app:layout_constraintBottom_toBottomOf="@id/btnMore"
            app:layout_constraintEnd_toStartOf="@id/btnMore"
            app:layout_constraintTop_toTopOf="@id/btnMore" />

        <SeekBar
            android:id="@+id/seekBar"
            android:layout_width="0dp"
            android:layout_height="14dp"
            android:layout_marginTop="16dp"
            android:max="217"
            android:paddingStart="0dp"
            android:paddingEnd="0dp"
            android:progress="4"
            android:progressDrawable="@drawable/seekbar_progress"
            android:splitTrack="false"
            android:thumb="@drawable/seekbar_thumb"
            android:thumbOffset="0dp"
            app:layout_constraintEnd_toEndOf="@id/albumContainer"
            app:layout_constraintStart_toStartOf="@id/albumContainer"
            app:layout_constraintTop_toBottomOf="@id/txtArtist" />

        <TextView
            android:id="@+id/txtElapsed"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:textColor="@color/text_secondary"
            android:textSize="9sp"
            app:layout_constraintStart_toStartOf="@id/albumContainer"
            app:layout_constraintTop_toBottomOf="@id/seekBar"
            tools:text="00:04" />

        <TextView
            android:id="@+id/txtQuality"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_quality_badge"
            android:fontFamily="sans-serif-medium"
            android:includeFontPadding="false"
            android:letterSpacing="0.04"
            android:paddingStart="8dp"
            android:paddingTop="3dp"
            android:paddingEnd="8dp"
            android:paddingBottom="3dp"
            android:text="HI-RES LOSSLESS"
            android:textColor="@color/quality_text"
            android:textSize="7sp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/seekBar" />

        <TextView
            android:id="@+id/txtDuration"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:textColor="@color/text_secondary"
            android:textSize="9sp"
            app:layout_constraintEnd_toEndOf="@id/albumContainer"
            app:layout_constraintTop_toBottomOf="@id/seekBar"
            tools:text="03:37" />

        <LinearLayout
            android:id="@+id/playbackControls"
            android:layout_width="wrap_content"
            android:layout_height="58dp"
            android:layout_marginTop="24dp"
            android:baselineAligned="false"
            android:gravity="center"
            android:orientation="horizontal"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/txtQuality">

            <ImageView
                android:id="@+id/btnPrevious"
                android:layout_width="74dp"
                android:layout_height="58dp"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_control_primary"
                android:clickable="true"
                android:contentDescription="Previous track"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="21dp"
                android:src="@drawable/ic_skip_previous" />

            <ImageView
                android:id="@+id/btnPlayPause"
                android:layout_width="76dp"
                android:layout_height="58dp"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_control_pause"
                android:clickable="true"
                android:contentDescription="Pause"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="19dp"
                android:src="@drawable/ic_pause" />

            <ImageView
                android:id="@+id/btnNext"
                android:layout_width="74dp"
                android:layout_height="58dp"
                android:background="@drawable/bg_control_primary"
                android:clickable="true"
                android:contentDescription="Next track"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="21dp"
                android:src="@drawable/ic_skip_next" />
        </LinearLayout>

        <LinearLayout
            android:id="@+id/bottomControls"
            android:layout_width="208dp"
            android:layout_height="44dp"
            android:layout_marginTop="18dp"
            android:layout_marginBottom="4dp"
            android:background="@drawable/bg_bottom_pill"
            android:elevation="4dp"
            android:gravity="center"
            android:orientation="horizontal"
            android:weightSum="3"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/playbackControls">

            <ImageView
                android:id="@+id/btnShuffle"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:clickable="true"
                android:contentDescription="Shuffle"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="12dp"
                android:src="@drawable/ic_shuffle" />

            <View
                android:layout_width="1dp"
                android:layout_height="18dp"
                android:layout_gravity="center_vertical"
                android:background="@color/bottom_divider" />

            <ImageView
                android:id="@+id/btnRepeat"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:clickable="true"
                android:contentDescription="Repeat"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="12dp"
                android:src="@drawable/ic_repeat" />

            <View
                android:layout_width="1dp"
                android:layout_height="18dp"
                android:layout_gravity="center_vertical"
                android:background="@color/bottom_divider" />

            <ImageView
                android:id="@+id/btnFavorite"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:clickable="true"
                android:contentDescription="Favorite"
                android:focusable="true"
                android:foreground="?attr/selectableItemBackgroundBorderless"
                android:padding="12dp"
                android:src="@drawable/ic_heart_outline" />
        </LinearLayout>
    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

### app/src/main/java/com/example/nowplaying/MainActivity.kt

```kotlin
package com.example.nowplaying

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nowplaying.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private val mockQueue = listOf(
        Track(
            title = "Husn",
            artist = "Anuv Jain",
            albumTitle = "HUSN",
            durationSeconds = 217,
            initialElapsedSeconds = 4
        ),
        Track(
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            albumTitle = "ALAG AASMAAN",
            durationSeconds = 225,
            initialElapsedSeconds = 0
        ),
        Track(
            title = "Baarishein",
            artist = "Anuv Jain",
            albumTitle = "BAARISHEIN",
            durationSeconds = 201,
            initialElapsedSeconds = 0
        ),
        Track(
            title = "Gul",
            artist = "Anuv Jain",
            albumTitle = "GUL",
            durationSeconds = 190,
            initialElapsedSeconds = 0
        )
    )

    private var trackIndex = 0
    private var elapsedSeconds = mockQueue.first().initialElapsedSeconds
    private var isPlaying = true
    private var shuffleEnabled = false
    private var repeatEnabled = false
    private var favoriteEnabled = false

    private val progressTicker = object : Runnable {
        override fun run() {
            if (!isPlaying) return

            val duration = mockQueue[trackIndex].durationSeconds
            if (elapsedSeconds < duration) {
                elapsedSeconds += 1
                updateProgressViews()
                handler.postDelayed(this, PROGRESS_INTERVAL_MS)
            } else if (repeatEnabled) {
                elapsedSeconds = 0
                updateProgressViews()
                handler.postDelayed(this, PROGRESS_INTERVAL_MS)
            } else {
                changeTrack(1)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderTrack()
        setupListeners()
        restartProgressTicker()
    }

    private fun setupListeners() = with(binding) {
        btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            btnPlayPause.setImageResource(
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
            btnPlayPause.contentDescription = if (isPlaying) "Pause" else "Play"
            restartProgressTicker()
        }

        btnPrevious.setOnClickListener {
            changeTrack(-1)
        }

        btnNext.setOnClickListener {
            changeTrack(1)
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar,
                progress: Int,
                fromUser: Boolean
            ) {
                if (fromUser) {
                    elapsedSeconds = progress
                    updateProgressViews()
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
                handler.removeCallbacks(progressTicker)
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                restartProgressTicker()
            }
        })

        btnShuffle.setOnClickListener {
            shuffleEnabled = !shuffleEnabled
            updateToggleButton(btnShuffle, shuffleEnabled)
            showToast(if (shuffleEnabled) "Shuffle on" else "Shuffle off")
        }

        btnRepeat.setOnClickListener {
            repeatEnabled = !repeatEnabled
            updateToggleButton(btnRepeat, repeatEnabled)
            showToast(if (repeatEnabled) "Repeat on" else "Repeat off")
        }

        btnFavorite.setOnClickListener {
            favoriteEnabled = !favoriteEnabled
            updateToggleButton(btnFavorite, favoriteEnabled)
            showToast(
                if (favoriteEnabled) "Added to favorites" else "Removed from favorites"
            )
        }

        btnCollapse.setOnClickListener {
            showToast("Close player")
        }

        btnPip.setOnClickListener {
            showToast("Mini player")
        }

        btnQueue.setOnClickListener {
            showToast("Playing queue: ${mockQueue.size} tracks")
        }

        btnLyrics.setOnClickListener {
            showToast("Lyrics")
        }

        btnMore.setOnClickListener {
            showToast("More options")
        }
    }

    private fun changeTrack(offset: Int) {
        trackIndex = if (shuffleEnabled && offset > 0 && mockQueue.size > 1) {
            var candidate = trackIndex
            while (candidate == trackIndex) {
                candidate = mockQueue.indices.random()
            }
            candidate
        } else {
            (trackIndex + offset + mockQueue.size) % mockQueue.size
        }

        elapsedSeconds = mockQueue[trackIndex].initialElapsedSeconds
        renderTrack()
        restartProgressTicker()
    }

    private fun renderTrack() = with(binding) {
        val track = mockQueue[trackIndex]

        txtSongTitle.text = track.title
        txtArtist.text = track.artist
        txtAlbumTitle.text = track.albumTitle
        txtAlbumArtist.text = track.artist.uppercase(Locale.ROOT)
        imgAlbumArt.contentDescription = "${track.title} album artwork"

        seekBar.max = track.durationSeconds
        seekBar.progress = elapsedSeconds.coerceIn(0, track.durationSeconds)

        btnPlayPause.setImageResource(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
        btnPlayPause.contentDescription = if (isPlaying) "Pause" else "Play"

        updateProgressViews()
    }

    private fun updateProgressViews() = with(binding) {
        val track = mockQueue[trackIndex]
        seekBar.progress = elapsedSeconds.coerceIn(0, track.durationSeconds)
        txtElapsed.text = formatTime(elapsedSeconds)
        txtDuration.text = formatTime(track.durationSeconds)
    }

    private fun restartProgressTicker() {
        handler.removeCallbacks(progressTicker)
        if (isPlaying) {
            handler.postDelayed(progressTicker, PROGRESS_INTERVAL_MS)
        }
    }

    private fun updateToggleButton(view: ImageView, enabled: Boolean) {
        view.isActivated = enabled
        view.alpha = if (enabled) 0.58f else 1f
    }

    private fun formatTime(totalSeconds: Int): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0)
        return String.format(
            Locale.ROOT,
            "%02d:%02d",
            safeSeconds / 60,
            safeSeconds % 60
        )
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        handler.removeCallbacks(progressTicker)
        super.onDestroy()
    }

    private data class Track(
        val title: String,
        val artist: String,
        val albumTitle: String,
        val durationSeconds: Int,
        val initialElapsedSeconds: Int
    )

    private companion object {
        const val PROGRESS_INTERVAL_MS = 1_000L
    }
}
```

运行前需在模块的 Gradle 配置中启用 `viewBinding = true`，并引入 AppCompat、ConstraintLayout 和 AndroidX Core 依赖；同时将应用主题设为 `@style/Theme.NowPlaying`。