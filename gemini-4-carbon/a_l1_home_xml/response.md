以下是严格还原设计图的完整 Android（XML + Kotlin ViewBinding）实现代码。页面采用 `NestedScrollView` + `ConstraintLayout` 控制主层级，横向推荐与底部歌单均采用 `RecyclerView` 实现，并内置了高还原度的矢量专辑封面与图标资源，放入项目即可直接预览与运行（建议在模块的 `build.gradle.kts` 中确保开启 `buildFeatures { viewBinding = true }`）。

### `app/src/main/res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面主背景与表面色 -->
    <color name="bg_page_cream">#FCF9F1</color>
    <color name="bg_header_pill">#F5E9BA</color>
    <color name="bg_quick_arrow_pill">#E7E5DC</color>
    <color name="bg_shuffle_mint">#B6E3C2</color>
    <color name="bg_daily_card_body">#EDEBE3</color>
    <color name="bg_daily_track_card">#F6F4EC</color>
    <color name="bg_track_more_btn">#E5E3DA</color>

    <!-- Daily Mix 顶部横幅渐变色 -->
    <color name="gradient_daily_start">#5E5B15</color>
    <color name="gradient_daily_center">#4A6228</color>
    <color name="gradient_daily_end">#3B6847</color>

    <!-- 文本与图标颜色 -->
    <color name="text_primary">#1A1A17</color>
    <color name="text_secondary">#6D6C65</color>
    <color name="text_on_daily_title">#FFFFFF</color>
    <color name="text_on_daily_subtitle">#DCE3CE</color>
    <color name="icon_logo_olive">#5F5114</color>
    <color name="icon_primary_dark">#1E1D18</color>
    <color name="icon_shuffle_dark">#12291A</color>
    <color name="white">#FFFFFF</color>
</resources>
```

### `app/src/main/res/drawable/bg_logo_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_header_pill" />
    <corners android:radius="24dp" />
</shape>
```

### `app/src/main/res/drawable/bg_top_icon_circle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#1F1A1A17">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/bg_header_pill" />
        </shape>
    </item>
</ripple>
```

### `app/src/main/res/drawable/bg_quick_picks_arrow.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#1F1A1A17">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_quick_arrow_pill" />
            <corners android:radius="20dp" />
        </shape>
    </item>
</ripple>
```

### `app/src/main/res/drawable/bg_shuffle_fab.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#2212291A">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/bg_shuffle_mint" />
        </shape>
    </item>
</ripple>
```

### `app/src/main/res/drawable/bg_daily_mix_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_daily_card_body" />
    <corners android:radius="28dp" />
</shape>
```

### `app/src/main/res/drawable/bg_daily_mix_header.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:centerColor="@color/gradient_daily_center"
        android:endColor="@color/gradient_daily_end"
        android:startColor="@color/gradient_daily_start"
        android:type="linear" />
    <corners
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp"
        android:topLeftRadius="28dp"
        android:topRightRadius="28dp" />
</shape>
```

### `app/src/main/res/drawable/bg_daily_track_item.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#181A1A17">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_daily_track_card" />
            <corners android:radius="20dp" />
        </shape>
    </item>
</ripple>
```

### `app/src/main/res/drawable/bg_more_circle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#221A1A17">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/bg_track_more_btn" />
        </shape>
    </item>
</ripple>
```

### `app/src/main/res/drawable/ic_pixel_music_logo.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_logo_olive"
        android:pathData="M9.5,3C6.7,3 4.8,5.1 5.3,7.8C5.6,9.3 6.5,10.4 6.2,11.8C5.8,13.4 4.2,14.6 4.2,16.8C4.2,19.7 6.6,21.5 9.4,21C11.2,20.7 12.4,19.4 14.1,18.7C16.2,17.8 18.8,17.6 19.6,15.1C20.5,12.4 18.7,9.8 16.3,8.5C14.7,7.6 13.7,6.5 12.8,5C12.1,3.7 10.9,3 9.5,3ZM9.8,6.6L15.4,10.3C16.1,10.8 16.1,11.8 15.4,12.3L9.8,16C9,16.5 8,15.9 8,15V7.6C8,6.7 9,6.1 9.8,6.6Z" />
    <path
        android:fillColor="@color/bg_header_pill"
        android:pathData="M10.2,9.2V13.8M12.4,10.2V12.8"
        android:strokeWidth="1.4"
        android:strokeColor="@color/bg_header_pill"
        android:strokeLineCap="round" />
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
        android:fillColor="@color/icon_primary_dark"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4C9.11,4 6.6,5.64 5.35,8.04C2.34,8.36 0,10.91 0,14C0,17.31 2.69,20 6,20H19C21.76,20 24,17.76 24,15C24,12.36 21.95,10.22 19.35,10.04Z" />
</vector>
```

### `app/src/main/res/drawable/ic_settings.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M12,15.2C13.77,15.2 15.2,13.77 15.2,12C15.2,10.23 13.77,8.8 12,8.8C10.23,8.8 8.8,10.23 8.8,12C8.8,13.77 10.23,15.2 12,15.2Z"
        android:strokeWidth="1.8"
        android:strokeColor="@color/icon_primary_dark" />
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M19.4,15a1.65,1.65 0,0 0,0.33 1.82l0.06,0.06a2,2 0,0 1,-2.83 2.83l-0.06,-0.06a1.65,1.65 0,0 0,-1.82 -0.33,1.65 1.65,0 0,0 -1,1.51V21a2,2 0,0 1,-4 0v-0.09A1.65,1.65 0,0 0,9 19.4a1.65,1.65 0,0 0,-1.82 0.33l-0.06,0.06a2,2 0,0 1,-2.83 -2.83l0.06,-0.06a1.65,1.65 0,0 0,0.33 -1.82,1.65 1.65,0 0,0 -1.51,-1H3a2,2 0,0 1,0 -4h0.09A1.65,1.65 0,0 0,4.6 9a1.65,1.65 0,0 0,-0.33 -1.82l-0.06,-0.06a2,2 0,0 1,2.83 -2.83l0.06,0.06a1.65,1.65 0,0 0,1.82 0.33H9a1.65,1.65 0,0 0,1 -1.51V3a2,2 0,0 1,4 0v0.09a1.65,1.65 0,0 0,1 1.51,1.65 1.65,0 0,0 1.82,-0.33l0.06,-0.06a2,2 0,0 1,2.83 2.83l-0.06,0.06a1.65,1.65 0,0 0,-0.33 1.82V9a1.65,1.65 0,0 0,1.51 1H21a2,2 0,0 1,0 4h-0.09a1.65,1.65 0,0 0,-1.51 1z"
        android:strokeWidth="1.7"
        android:strokeColor="@color/icon_primary_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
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
        android:pathData="M5,12H19M13,6L19,12L13,18"
        android:strokeWidth="2"
        android:strokeColor="@color/icon_primary_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

### `app/src/main/res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M16,4H20V8M4,20L20,4M20,16V20H16M15,15L20,20M4,4L9,9"
        android:strokeWidth="2.2"
        android:strokeColor="@color/icon_shuffle_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

### `app/src/main/res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_primary_dark"
        android:pathData="M12,7a2,2 0,1 0,0 -4a2,2 0,0 0,0 4zM12,14a2,2 0,1 0,0 -4a2,2 0,0 0,0 4zM12,21a2,2 0,1 0,0 -4a2,2 0,0 0,0 4z" />
</vector>
```

### `app/src/main/res/drawable/art_cover_jind_mahi.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="140dp"
    android:height="140dp"
    android:viewportWidth="140"
    android:viewportHeight="140">
    <!-- 暖雾天空 -->
    <path
        android:fillColor="#EAD3B8"
        android:pathData="M0,0H140V56H0Z" />
    <!-- 远景树木与田野地平线 -->
    <path
        android:fillColor="#9E7E53"
        android:pathData="M0,42Q38,36 78,44T140,40V62H0Z" />
    <!-- 金黄色油菜花海 -->
    <path
        android:fillColor="#DF9B1B"
        android:pathData="M0,52H140V140H0Z" />
    <path
        android:fillColor="#F0B92B"
        android:pathData="M0,58Q35,50 75,60T140,56V110Q95,118 45,106T0,114Z" />
    <!-- 田间小径 -->
    <path
        android:fillColor="#D9AD7C"
        android:pathData="M95,62Q118,86 140,95V140H65Q88,110 95,62Z" />
    <!-- 人物剪影与披肩细节 -->
    <path
        android:fillColor="#B86B43"
        android:pathData="M48,65C56,65 62,74 65,86L76,118C56,128 32,128 24,116L34,82C37,71 42,65 48,65Z" />
    <path
        android:fillColor="#D18E68"
        android:pathData="M46,66C52,66 56,74 58,88L50,122C36,122 28,116 28,106L36,78C39,70 42,66 46,66Z" />
    <!-- 竹篮 -->
    <path
        android:fillColor="#8C4A20"
        android:pathData="M72,108H110C108,123 98,128 89,128C79,128 74,121 72,108Z" />
    <path
        android:fillColor="#6D7A24"
        android:pathData="M74,104Q91,94 108,105Z" />
</vector>
```

### `app/src/main/res/drawable/art_cover_zikar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="140dp"
    android:height="140dp"
    android:viewportWidth="140"
    android:viewportHeight="140">
    <!-- 复古紫红描边外框与奶油黄底色 -->
    <path
        android:fillColor="#B92A58"
        android:pathData="M0,0H140V140H0Z" />
    <path
        android:fillColor="#FBF6C8"
        android:pathData="M8,8H132V132H8Z" />
    <!-- 顶部霓虹桃红艺术字色块 -->
    <path
        android:fillColor="#E91E63"
        android:pathData="M40,22H58V48H40ZM64,18H72V50H64ZM78,24H98V46H78Z" />
    <!-- 复古电视机柜 -->
    <path
        android:fillColor="#3A2318"
        android:pathData="M24,78H68V112H24Z" />
    <path
        android:fillColor="#232323"
        android:pathData="M28,58H64V80H28Z" />
    <path
        android:fillColor="#CFCFCF"
        android:pathData="M32,62H56V76H32Z" />
    <!-- 墨绿西装人物坐姿 -->
    <path
        android:fillColor="#172A1C"
        android:pathData="M98,58C112,60 124,72 126,98L114,98L108,82L104,108L118,122L94,126L72,110L34,118L36,104L74,94L80,68Z" />
    <!-- 头部与浅色衬衫 -->
    <path
        android:fillColor="#F2DFCE"
        android:pathData="M92,64L104,68L98,96L86,92Z" />
    <path
        android:fillColor="#D99B78"
        android:pathData="M98,52m-11,0a11,11 0,1 1,22 0a11,11 0,1 1,-22 0" />
    <path
        android:fillColor="#1B1918"
        android:pathData="M87,50C88,40 106,38 110,50C106,46 94,46 87,50Z" />
</vector>
```

### `app/src/main/res/drawable/art_cover_mangda.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="140dp"
    android:height="140dp"
    android:viewportWidth="140"
    android:viewportHeight="140">
    <!-- 暗黑青蓝背景 -->
    <path
        android:fillColor="#0E1518"
        android:pathData="M0,0H140V140H0Z" />
    <path
        android:fillColor="#18272C"
        android:pathData="M12,16Q70,4 128,22V140H12Z" />
    <!-- 黑色皮夹克肩部 -->
    <path
        android:fillColor="#241B16"
        android:pathData="M16,140L28,96L62,86L78,86L116,98L128,140Z" />
    <path
        android:fillColor="#473529"
        android:pathData="M34,102L58,92L64,128L30,136Z" />
    <!-- 哥特骷髅彩绘面部与动态模糊残影 -->
    <path
        android:fillColor="#C9B39B"
        android:pathData="M50,36H94V86C94,94 84,98 72,98C60,98 50,94 50,86Z" />
    <path
        android:fillColor="#9A8874"
        android:pathData="M82,46H136V80H82Z" />
    <path
        android:fillColor="#111111"
        android:pathData="M56,52H68V62H56ZM78,52H90V62H78ZM58,76H88V82H58Z" />
    <!-- 顶部黑发 -->
    <path
        android:fillColor="#0B0C0E"
        android:pathData="M46,44C46,20 98,20 98,44C84,36 60,36 46,44Z" />
</vector>
```

### `app/src/main/res/drawable/art_cover_attach.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="64dp"
    android:height="64dp"
    android:viewportWidth="64"
    android:viewportHeight="64">
    <path
        android:fillColor="#F7F7F5"
        android:pathData="M0,0H64V64H0Z" />
    <!-- 顶部红色标题条纹 -->
    <path
        android:fillColor="#D93223"
        android:pathData="M8,8H14V22H8ZM17,8H23V22H17ZM26,8H32V22H26ZM35,8H41V22H35ZM44,8H50V22H44ZM52,8H56V22H52Z" />
    <!-- 三人黑白剪影 -->
    <path
        android:fillColor="#1A1A1A"
        android:pathData="M14,34C18,34 22,38 22,46V64H6V46C6,38 10,34 14,34ZM32,32C37,32 40,37 40,45V64H24V45C24,37 27,32 32,32ZM50,35C54,35 58,39 58,47V64H42V47C42,39 46,35 50,35Z" />
    <path
        android:fillColor="#D6A98A"
        android:pathData="M14,28m-4,0a4,4 0,1 1,8 0a4,4 0,1 1,-8 0M32,26m-4.5,0a4.5,4.5 0,1 1,9 0a4.5,4.5 0,1 1,-9 0M50,29m-4,0a4,4 0,1 1,8 0a4,4 0,1 1,-8 0" />
    <path
        android:fillColor="#EFEFEF"
        android:pathData="M27,36H37V52H27Z" />
</vector>
```

### `app/src/main/res/drawable/art_cover_street_dreams.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="64dp"
    android:height="64dp"
    android:viewportWidth="64"
    android:viewportHeight="64">
    <path
        android:fillColor="#F2F2F0"
        android:pathData="M0,0H64V64H0Z" />
    <path
        android:fillColor="#C62828"
        android:pathData="M10,8H54V14H10ZM6,16H58V22H6Z" />
    <path
        android:fillColor="#161616"
        android:pathData="M18,26H28L30,58H16ZM36,24H46L50,58H34Z" />
</vector>
```

### `app/src/main/res/drawable/art_cover_mono_car.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="64dp"
    android:height="64dp"
    android:viewportWidth="64"
    android:viewportHeight="64">
    <path
        android:fillColor="#DCE0E3"
        android:pathData="M0,0H64V64H0Z" />
    <path
        android:fillColor="#262A2E"
        android:pathData="M0,8Q32,18 64,8V22H0Z" />
    <path
        android:fillColor="#4A5056"
        android:pathData="M8,36H56L52,48H12Z" />
    <path
        android:fillColor="#1A1C1E"
        android:pathData="M0,48H64V56H0Z" />
</vector>
```

### `app/src/main/res/layout/item_quick_pick.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="142dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="12dp">

    <androidx.cardview.widget.CardView
        android:id="@+id/cardCover"
        android:layout_width="142dp"
        android:layout_height="142dp"
        app:cardBackgroundColor="@android:color/transparent"
        app:cardCornerRadius="24dp"
        app:cardElevation="0dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/ivCover"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:contentDescription="@null"
            android:scaleType="centerCrop"
            tools:src="@drawable/art_cover_jind_mahi" />
    </androidx.cardview.widget.CardView>

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/cardCover"
        tools:text="Jind Mahi (Remix)" />

    <TextView
        android:id="@+id/tvArtists"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="13sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        tools:text="Mastane, Raaginder, Intense" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/item_daily_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="8dp"
    android:background="@drawable/bg_daily_track_item"
    android:paddingHorizontal="12dp"
    android:paddingVertical="12dp">

    <androidx.cardview.widget.CardView
        android:id="@+id/cardTrackCover"
        android:layout_width="52dp"
        android:layout_height="52dp"
        app:cardBackgroundColor="@color/white"
        app:cardCornerRadius="12dp"
        app:cardElevation="0dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/ivTrackCover"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:contentDescription="@null"
            android:scaleType="centerCrop"
            tools:src="@drawable/art_cover_attach" />
    </androidx.cardview.widget.CardView>

    <TextView
        android:id="@+id/tvTrackTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="14dp"
        android:layout_marginEnd="12dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="16sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toTopOf="@id/tvTrackArtists"
        app:layout_constraintEnd_toStartOf="@id/btnTrackMore"
        app:layout_constraintStart_toEndOf="@id/cardTrackCover"
        app:layout_constraintTop_toTopOf="@id/cardTrackCover"
        app:layout_constraintVertical_chainStyle="packed"
        tools:text="Attach" />

    <TextView
        android:id="@+id/tvTrackArtists"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="14sp"
        app:layout_constraintBottom_toBottomOf="@id/cardTrackCover"
        app:layout_constraintEnd_toEndOf="@id/tvTrackTitle"
        app:layout_constraintStart_toStartOf="@id/tvTrackTitle"
        app:layout_constraintTop_toBottomOf="@id/tvTrackTitle"
        tools:text="Sidhu Moose Wala, Steel Banglez, Fredo" />

    <ImageButton
        android:id="@+id/btnTrackMore"
        android:layout_width="34dp"
        android:layout_height="34dp"
        android:background="@drawable/bg_more_circle"
        android:contentDescription="@null"
        android:padding="8dp"
        android:scaleType="centerInside"
        android:src="@drawable/ic_more_vert"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/scrollRoot"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page_cream"
    android:clipToPadding="false"
    android:fillViewport="true"
    android:overScrollMode="never"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingTop="14dp"
        android:paddingBottom="28dp">

        <!-- 顶部左侧品牌胶囊 -->
        <LinearLayout
            android:id="@+id/layoutLogoPill"
            android:layout_width="wrap_content"
            android:layout_height="46dp"
            android:layout_marginStart="16dp"
            android:background="@drawable/bg_logo_pill"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingStart="16dp"
            android:paddingEnd="20dp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <ImageView
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:contentDescription="@null"
                android:src="@drawable/ic_pixel_music_logo" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="10dp"
                android:fontFamily="sans-serif-medium"
                android:includeFontPadding="false"
                android:text="PixelMusic"
                android:textColor="@color/text_primary"
                android:textSize="17sp"
                android:textStyle="bold" />
        </LinearLayout>

        <!-- 顶部右侧设置按钮 -->
        <ImageButton
            android:id="@+id/btnSettings"
            android:layout_width="46dp"
            android:layout_height="46dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_top_icon_circle"
            android:contentDescription="@null"
            android:padding="12dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_settings"
            app:layout_constraintBottom_toBottomOf="@id/layoutLogoPill"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/layoutLogoPill" />

        <!-- 顶部右侧云同步按钮 -->
        <ImageButton
            android:id="@+id/btnCloud"
            android:layout_width="46dp"
            android:layout_height="46dp"
            android:layout_marginEnd="8dp"
            android:background="@drawable/bg_top_icon_circle"
            android:contentDescription="@null"
            android:padding="12dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_cloud"
            app:layout_constraintBottom_toBottomOf="@id/layoutLogoPill"
            app:layout_constraintEnd_toStartOf="@id/btnSettings"
            app:layout_constraintTop_toTopOf="@id/layoutLogoPill" />

        <!-- 问候语 -->
        <TextView
            android:id="@+id/tvGreeting"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="18dp"
            android:layout_marginTop="22dp"
            android:fontFamily="sans-serif-medium"
            android:includeFontPadding="false"
            android:letterSpacing="-0.01"
            android:text="Glad to see you, Yo! ANSHU. 🍕"
            android:textColor="@color/text_primary"
            android:textSize="22sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/layoutLogoPill" />

        <!-- Quick Picks 标题栏 -->
        <TextView
            android:id="@+id/tvQuickPicksHeader"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="18dp"
            android:layout_marginTop="26dp"
            android:fontFamily="sans-serif-medium"
            android:includeFontPadding="false"
            android:text="Quick Picks"
            android:textColor="@color/text_primary"
            android:textSize="20sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvGreeting" />

        <ImageButton
            android:id="@+id/btnQuickPicksMore"
            android:layout_width="56dp"
            android:layout_height="36dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_quick_picks_arrow"
            android:contentDescription="@null"
            android:scaleType="centerInside"
            android:src="@drawable/ic_arrow_right"
            app:layout_constraintBottom_toBottomOf="@id/tvQuickPicksHeader"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvQuickPicksHeader" />

        <!-- 横向推荐列表 -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvQuickPicks"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:clipToPadding="false"
            android:orientation="horizontal"
            android:overScrollMode="never"
            android:paddingStart="16dp"
            android:paddingEnd="8dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnQuickPicksMore"
            tools:itemCount="3"
            tools:listitem="@layout/item_quick_pick" />

        <!-- Your Mix 区域 -->
        <TextView
            android:id="@+id/tvYourMixTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="26dp"
            android:layout_marginTop="34dp"
            android:fontFamily="sans-serif-black"
            android:includeFontPadding="false"
            android:letterSpacing="0.03"
            android:lineSpacingMultiplier="0.92"
            android:text="Your\nMix"
            android:textColor="@color/text_primary"
            android:textScaleX="1.18"
            android:textSize="36sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/rvQuickPicks" />

        <TextView
            android:id="@+id/tvYourMixSubtitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="32dp"
            android:layout_marginTop="8dp"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:text="Today's Mix for you"
            android:textColor="@color/text_secondary"
            android:textSize="15sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvYourMixTitle" />

        <!-- 右侧薄荷绿随机播放大圆按钮 -->
        <ImageButton
            android:id="@+id/btnShuffleMix"
            android:layout_width="88dp"
            android:layout_height="88dp"
            android:layout_marginEnd="26dp"
            android:background="@drawable/bg_shuffle_fab"
            android:contentDescription="@null"
            android:elevation="6dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_shuffle"
            app:layout_constraintBottom_toBottomOf="@id/tvYourMixSubtitle"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvYourMixTitle" />

        <!-- 底部 DAILY MIX 卡片容器 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/layoutDailyMixCard"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="30dp"
            android:background="@drawable/bg_daily_mix_card"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvYourMixSubtitle">

            <!-- DAILY MIX 渐变头部横幅 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/layoutDailyHeader"
                android:layout_width="0dp"
                android:layout_height="86dp"
                android:background="@drawable/bg_daily_mix_header"
                android:paddingHorizontal="20dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <TextView
                    android:id="@+id/tvDailyMixBannerTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:fontFamily="sans-serif-black"
                    android:includeFontPadding="false"
                    android:letterSpacing="0.04"
                    android:text="DAILY MIX"
                    android:textColor="@color/text_on_daily_title"
                    android:textScaleX="1.15"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toTopOf="@id/tvDailyMixBannerSub"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintVertical_chainStyle="packed" />

                <TextView
                    android:id="@+id/tvDailyMixBannerSub"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:fontFamily="sans-serif"
                    android:includeFontPadding="false"
                    android:text="Based on History"
                    android:textColor="@color/text_on_daily_subtitle"
                    android:textSize="14sp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="@id/tvDailyMixBannerTitle"
                    app:layout_constraintTop_toBottomOf="@id/tvDailyMixBannerTitle" />

                <!-- 右侧三张层叠专辑徽章：左1（微倾贴纸感） -->
                <androidx.cardview.widget.CardView
                    android:id="@+id/badgeCollageLeft"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_marginEnd="60dp"
                    android:rotation="-10"
                    app:cardBackgroundColor="@color/white"
                    app:cardCornerRadius="10dp"
                    app:cardElevation="1dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <androidx.cardview.widget.CardView
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:layout_margin="1.5dp"
                        app:cardCornerRadius="8.5dp"
                        app:cardElevation="0dp">

                        <ImageView
                            android:layout_width="match_parent"
                            android:layout_height="match_parent"
                            android:contentDescription="@null"
                            android:scaleType="centerCrop"
                            android:src="@drawable/art_cover_attach" />
                    </androidx.cardview.widget.CardView>
                </androidx.cardview.widget.CardView>

                <!-- 右侧三张层叠专辑徽章：中2（圆形白描边） -->
                <androidx.cardview.widget.CardView
                    android:id="@+id/badgeCollageCenter"
                    android:layout_width="42dp"
                    android:layout_height="42dp"
                    android:layout_marginEnd="30dp"
                    app:cardBackgroundColor="@color/white"
                    app:cardCornerRadius="21dp"
                    app:cardElevation="2dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <androidx.cardview.widget.CardView
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:layout_margin="1.5dp"
                        app:cardCornerRadius="19.5dp"
                        app:cardElevation="0dp">

                        <ImageView
                            android:layout_width="match_parent"
                            android:layout_height="match_parent"
                            android:contentDescription="@null"
                            android:scaleType="centerCrop"
                            android:src="@drawable/art_cover_mono_car" />
                    </androidx.cardview.widget.CardView>
                </androidx.cardview.widget.CardView>

                <!-- 右侧三张层叠专辑徽章：右3（圆角方形白描边） -->
                <androidx.cardview.widget.CardView
                    android:id="@+id/badgeCollageRight"
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    app:cardBackgroundColor="@color/white"
                    app:cardCornerRadius="12dp"
                    app:cardElevation="3dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <androidx.cardview.widget.CardView
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:layout_margin="1.5dp"
                        app:cardCornerRadius="10.5dp"
                        app:cardElevation="0dp">

                        <ImageView
                            android:layout_width="match_parent"
                            android:layout_height="match_parent"
                            android:contentDescription="@null"
                            android:scaleType="centerCrop"
                            android:src="@drawable/art_cover_street_dreams" />
                    </androidx.cardview.widget.CardView>
                </androidx.cardview.widget.CardView>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- DAILY MIX 歌曲列表 -->
            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvDailyMix"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:clipToPadding="false"
                android:nestedScrollingEnabled="false"
                android:overScrollMode="never"
                android:paddingHorizontal="10dp"
                android:paddingTop="10dp"
                android:paddingBottom="4dp"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/layoutDailyHeader"
                tools:itemCount="3"
                tools:listitem="@layout/item_daily_track" />

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

### `app/src/main/java/com/example/pixelmusic/MainActivity.kt`
```kotlin
package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemDailyTrackBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSystemBars()
        setupQuickPicksList()
        setupDailyMixList()
        setupClickActions()
    }

    private fun setupSystemBars() {
        window.statusBarColor = getColor(R.color.bg_page_cream)
        window.navigationBarColor = getColor(R.color.bg_page_cream)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
    }

    private fun setupQuickPicksList() {
        val quickPicks = listOf(
            MusicTrack(
                id = "qp_1",
                title = "Jind Mahi (Remix)",
                artists = "Mastane, Raaginder, Intense",
                coverRes = R.drawable.art_cover_jind_mahi
            ),
            MusicTrack(
                id = "qp_2",
                title = "Zikar",
                artists = "Rito Riba, Saaheal",
                coverRes = R.drawable.art_cover_zikar
            ),
            MusicTrack(
                id = "qp_3",
                title = "Mangda Wa",
                artists = "Talwiinder, Kidjaywest",
                coverRes = R.drawable.art_cover_mangda
            ),
            MusicTrack(
                id = "qp_4",
                title = "Street Dreams",
                artists = "DIVINE, Karan Aujla",
                coverRes = R.drawable.art_cover_street_dreams
            )
        )

        binding.rvQuickPicks.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks) { track ->
                showToast("Playing: ${track.title}")
            }
        }
    }

    private fun setupDailyMixList() {
        val dailyTracks = listOf(
            MusicTrack(
                id = "dm_1",
                title = "Attach",
                artists = "Sidhu Moose Wala, Steel Banglez, Fredo",
                coverRes = R.drawable.art_cover_attach
            ),
            MusicTrack(
                id = "dm_2",
                title = "100 Million",
                artists = "DIVINE, Karan Aujla",
                coverRes = R.drawable.art_cover_street_dreams
            ),
            MusicTrack(
                id = "dm_3",
                title = "Dhundhala",
                artists = "Yashraj, Dropped Out, Talwiinder",
                coverRes = R.drawable.art_cover_mono_car
            )
        )

        binding.rvDailyMix.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            isNestedScrollingEnabled = false
            adapter = DailyTrackAdapter(
                items = dailyTracks,
                onTrackClick = { track -> showToast("Playing: ${track.title}") },
                onMoreClick = { track -> showToast("Options for ${track.title}") }
            )
        }
    }

    private fun setupClickActions() {
        binding.btnCloud.setOnClickListener {
            showToast("Cloud Library Synced")
        }
        binding.btnSettings.setOnClickListener {
            showToast("Settings")
        }
        binding.btnQuickPicksMore.setOnClickListener {
            showToast("All Quick Picks")
        }
        binding.btnShuffleMix.setOnClickListener {
            showToast("Shuffling Today's Mix")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

data class MusicTrack(
    val id: String,
    val title: String,
    val artists: String,
    @DrawableRes val coverRes: Int
)

class QuickPickAdapter(
    private val items: List<MusicTrack>,
    private val onItemClick: (MusicTrack) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    inner class QuickPickViewHolder(
        private val binding: ItemQuickPickBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MusicTrack) {
            binding.ivCover.setImageResource(item.coverRes)
            binding.tvTitle.text = item.title
            binding.tvArtists.text = item.artists
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemQuickPickBinding.inflate(inflater, parent, false)
        return QuickPickViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}

class DailyTrackAdapter(
    private val items: List<MusicTrack>,
    private val onTrackClick: (MusicTrack) -> Unit,
    private val onMoreClick: (MusicTrack) -> Unit
) : RecyclerView.Adapter<DailyTrackAdapter.DailyTrackViewHolder>() {

    inner class DailyTrackViewHolder(
        private val binding: ItemDailyTrackBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MusicTrack) {
            binding.ivTrackCover.setImageResource(item.coverRes)
            binding.tvTrackTitle.text = item.title
            binding.tvTrackArtists.text = item.artists
            binding.root.setOnClickListener { onTrackClick(item) }
            binding.btnTrackMore.setOnClickListener { onMoreClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyTrackViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemDailyTrackBinding.inflate(inflater, parent, false)
        return DailyTrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DailyTrackViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
```