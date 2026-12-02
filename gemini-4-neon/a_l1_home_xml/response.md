以下是严格还原设计图的完整 Android XML + Kotlin 实现方案，采用 `ConstraintLayout`、`NestedScrollView`、`RecyclerView` 及 `ViewBinding`，所有色值、圆角、渐变、图标及预览占位图均已完整提供。

---

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面与容器背景 -->
    <color name="bg_page">#FAF8F0</color>
    <color name="bg_yellow_pill">#F6EBBC</color>
    <color name="bg_gray_pill">#EAE8DF</color>
    <color name="bg_shuffle_fab">#BCE4BE</color>
    <color name="bg_daily_mix_container">#EEEDE5</color>
    <color name="bg_track_item">#FAF9F3</color>

    <!-- 渐变色（Daily Mix 顶部横幅） -->
    <color name="gradient_mix_start">#746716</color>
    <color name="gradient_mix_center">#556624</color>
    <color name="gradient_mix_end">#36663C</color>

    <!-- 文字与图标色 -->
    <color name="text_primary">#1C1B14</color>
    <color name="text_secondary">#636159</color>
    <color name="text_on_banner_title">#FFFFFF</color>
    <color name="text_on_banner_sub">#DCE2D1</color>
    <color name="icon_brand">#5A4D00</color>
    <color name="icon_dark">#1C1B14</color>
    <color name="icon_arrow">#47463F</color>
    <color name="icon_shuffle">#122314</color>
    <color name="white">#FFFFFF</color>
</resources>
```

---

### `res/drawable/bg_pill_yellow.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_yellow_pill" />
    <corners android:radius="24dp" />
</shape>
```

---

### `res/drawable/bg_circle_yellow.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_yellow_pill" />
</shape>
```

---

### `res/drawable/bg_pill_arrow.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_gray_pill" />
    <corners android:radius="18dp" />
</shape>
```

---

### `res/drawable/bg_fab_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_shuffle_fab" />
</shape>
```

---

### `res/drawable/bg_daily_mix_header.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="@color/gradient_mix_start"
        android:centerColor="@color/gradient_mix_center"
        android:endColor="@color/gradient_mix_end"
        android:type="linear" />
</shape>
```

---

### `res/drawable/bg_track_item.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_track_item" />
    <corners android:radius="18dp" />
</shape>
```

---

### `res/drawable/bg_circle_more.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_gray_pill" />
</shape>
```

---

### `res/drawable/bg_thumb_circle_border.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="#FFFFFF" />
    <stroke
        android:width="2dp"
        android:color="#FFFFFF" />
</shape>
```

---

### `res/drawable/bg_thumb_rounded_border.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <corners android:radius="12dp" />
    <stroke
        android:width="2dp"
        android:color="#FFFFFF" />
</shape>
```

---

### `res/drawable/ic_pixel_music.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_brand"
        android:pathData="M12,2C9.5,2 7.5,3.8 7.1,6.2C5.2,7.1 4,9 4,11.2C4,14.3 6.5,16.8 9.6,16.8C10.5,16.8 11.3,16.6 12,16.2C12.7,16.6 13.5,16.8 14.4,16.8C17.5,16.8 20,14.3 20,11.2C20,9 18.8,7.1 16.9,6.2C16.5,3.8 14.5,2 12,2ZM12,19.5C9.5,19.5 7.5,20.5 7.5,21.5H16.5C16.5,20.5 14.5,19.5 12,19.5Z" />
    <path
        android:fillColor="@color/bg_yellow_pill"
        android:pathData="M13,6.5V12.2C12.6,12 12.1,11.8 11.5,11.8C10.1,11.8 9,12.9 9,14.3C9,15.7 10.1,16.8 11.5,16.8C12.9,16.8 14,15.7 14,14.3V9H16.5V6.5H13Z" />
</vector>
```

---

### `res/drawable/ic_cloud.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4C9.11,4 6.6,5.64 5.35,8.04C2.34,8.36 0,10.91 0,14C0,17.31 2.69,20 6,20H19C21.76,20 24,17.76 24,15C24,12.36 21.95,10.22 19.35,10.04Z" />
</vector>
```

---

### `res/drawable/ic_settings.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark"
        android:pathData="M19.14,12.94C19.18,12.64 19.2,12.33 19.2,12C19.2,11.68 19.18,11.36 19.13,11.06L21.16,9.48C21.34,9.34 21.39,9.07 21.28,8.87L19.36,5.55C19.24,5.33 18.99,5.26 18.77,5.33L16.38,6.29C15.88,5.91 15.35,5.59 14.76,5.35L14.4,2.81C14.36,2.57 14.16,2.4 13.92,2.4H10.08C9.84,2.4 9.65,2.57 9.61,2.81L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33C5.02,5.25 4.77,5.33 4.65,5.55L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48L4.89,11.06C4.84,11.36 4.8,11.69 4.8,12C4.8,12.31 4.82,12.64 4.87,12.94L2.84,14.52C2.66,14.66 2.61,14.93 2.72,15.13L4.64,18.45C4.76,18.67 5.01,18.74 5.23,18.67L7.62,17.71C8.12,18.09 8.65,18.41 9.24,18.65L9.6,21.19C9.65,21.43 9.84,21.6 10.08,21.6H13.92C14.16,21.6 14.36,21.43 14.39,21.19L14.75,18.65C15.34,18.41 15.88,18.09 16.37,17.71L18.76,18.67C18.98,18.75 19.23,18.67 19.35,18.45L21.27,15.13C21.39,14.91 21.34,14.66 21.15,14.52L19.14,12.94ZM12,15.6C10.02,15.6 8.4,13.98 8.4,12C8.4,10.02 10.02,8.4 12,8.4C13.98,8.4 15.6,10.02 15.6,12C15.6,13.98 13.98,15.6 12,15.6Z" />
</vector>
```

---

### `res/drawable/ic_arrow_right.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_arrow"
        android:pathData="M12,4L10.59,5.41L16.17,11H4V13H16.17L10.59,18.59L12,20L20,12L12,4Z" />
</vector>
```

---

### `res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_shuffle"
        android:pathData="M10.59,9.17L5.41,4L4,5.41L9.17,10.58L10.59,9.17ZM14.5,4L16.54,6.04L4,18.59L5.41,20L17.96,7.46L20,9.5V4H14.5ZM14.83,13.41L13.42,14.82L16.55,17.95L14.5,20H20V14.5L17.96,16.54L14.83,13.41Z" />
</vector>
```

---

### `res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark"
        android:pathData="M12,8C13.1,8 14,7.1 14,6C14,4.9 13.1,4 12,4C10.9,4 10,4.9 10,6C10,7.1 10.9,8 12,8ZM12,10C10.9,10 10,10.9 10,12C10,13.1 10.9,14 12,14C13.1,14 14,13.1 14,12C14,10.9 13.1,10 12,10ZM12,16C10.9,16 10,16.9 10,18C10,19.1 10.9,20 12,20C13.1,20 14,19.1 14,18C14,16.9 13.1,16 12,16Z" />
</vector>
```

---

### `res/drawable/cover_jind_mahi.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:startColor="#E8D2BE"
                android:centerColor="#D19A2A"
                android:endColor="#6D4424" />
        </shape>
    </item>
    <item android:top="52dp" android:left="14dp" android:right="44dp" android:bottom="16dp">
        <shape android:shape="oval">
            <solid android:color="#A76B45" />
        </shape>
    </item>
</layer-list>
```

---

### `res/drawable/cover_zikar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#A31C55" />
        </shape>
    </item>
    <item android:top="8dp" android:bottom="8dp" android:left="8dp" android:right="8dp">
        <shape android:shape="rectangle">
            <solid android:color="#F4F2B8" />
            <corners android:radius="14dp" />
        </shape>
    </item>
    <item android:top="52dp" android:bottom="8dp" android:left="28dp" android:right="14dp">
        <shape android:shape="oval">
            <solid android:color="#19291E" />
        </shape>
    </item>
</layer-list>
```

---

### `res/drawable/cover_mangda.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:startColor="#171C21"
                android:centerColor="#2D3236"
                android:endColor="#120E0B" />
        </shape>
    </item>
    <item android:top="26dp" android:bottom="42dp" android:left="36dp" android:right="36dp">
        <shape android:shape="oval">
            <solid android:color="#C8C4BA" />
        </shape>
    </item>
</layer-list>
```

---

### `res/drawable/cover_attach.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#F5F5F5" />
        </shape>
    </item>
    <item android:top="6dp" android:bottom="34dp" android:left="6dp" android:right="6dp">
        <shape android:shape="rectangle">
            <solid android:color="#D93829" />
            <corners android:radius="2dp" />
        </shape>
    </item>
    <item android:top="18dp" android:bottom="0dp" android:left="10dp" android:right="10dp">
        <shape android:shape="rectangle">
            <solid android:color="#222222" />
            <corners android:topLeftRadius="10dp" android:topRightRadius="10dp" />
        </shape>
    </item>
</layer-list>
```

---

### `res/drawable/cover_street_dreams.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:startColor="#FFFFFF"
                android:endColor="#D7D9DC" />
        </shape>
    </item>
    <item android:top="14dp" android:bottom="0dp" android:left="14dp" android:right="14dp">
        <shape android:shape="rectangle">
            <solid android:color="#1F1F1F" />
        </shape>
    </item>
</layer-list>
```

---

### `res/layout/item_quick_pick.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="138dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="12dp"
    android:clickable="true"
    android:focusable="true">

    <androidx.cardview.widget.CardView
        android:id="@+id/cardCover"
        android:layout_width="138dp"
        android:layout_height="138dp"
        app:cardBackgroundColor="#E6E4DC"
        app:cardCornerRadius="22dp"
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
            tools:src="@drawable/cover_jind_mahi" />
    </androidx.cardview.widget.CardView>

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/cardCover"
        tools:text="Jind Mahi (Rem..." />

    <TextView
        android:id="@+id/tvArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        tools:text="Mastane, Raaginder,..." />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `res/layout/item_daily_mix_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="8dp"
    android:background="@drawable/bg_track_item"
    android:clickable="true"
    android:focusable="true"
    android:paddingHorizontal="12dp"
    android:paddingVertical="10dp">

    <androidx.cardview.widget.CardView
        android:id="@+id/cardTrackCover"
        android:layout_width="48dp"
        android:layout_height="48dp"
        app:cardBackgroundColor="#E6E4DC"
        app:cardCornerRadius="10dp"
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
            tools:src="@drawable/cover_attach" />
    </androidx.cardview.widget.CardView>

    <TextView
        android:id="@+id/tvTrackTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="14dp"
        android:layout_marginEnd="10dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="16sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toTopOf="@id/tvTrackArtist"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toEndOf="@id/cardTrackCover"
        app:layout_constraintTop_toTopOf="@id/cardTrackCover"
        app:layout_constraintVertical_chainStyle="packed"
        tools:text="Attach" />

    <TextView
        android:id="@+id/tvTrackArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="13sp"
        app:layout_constraintBottom_toBottomOf="@id/cardTrackCover"
        app:layout_constraintEnd_toEndOf="@id/tvTrackTitle"
        app:layout_constraintStart_toStartOf="@id/tvTrackTitle"
        app:layout_constraintTop_toBottomOf="@id/tvTrackTitle"
        tools:text="Sidhu Moose Wala, Steel Bangl..." />

    <ImageButton
        android:id="@+id/btnMore"
        android:layout_width="36dp"
        android:layout_height="36dp"
        android:background="@drawable/bg_circle_more"
        android:contentDescription="More options"
        android:padding="9dp"
        android:scaleType="centerInside"
        android:src="@drawable/ic_more_vert"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/scrollView"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:fillViewport="true"
    android:overScrollMode="never"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingBottom="28dp">

        <!-- 顶部品牌胶囊 -->
        <LinearLayout
            android:id="@+id/pillBrand"
            android:layout_width="wrap_content"
            android:layout_height="44dp"
            android:layout_marginStart="16dp"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_pill_yellow"
            android:clickable="true"
            android:focusable="true"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingStart="14dp"
            android:paddingEnd="18dp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <ImageView
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:contentDescription="PixelMusic Logo"
                android:src="@drawable/ic_pixel_music" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:letterSpacing="0.01"
                android:text="PixelMusic"
                android:textColor="@color/text_primary"
                android:textSize="17sp"
                android:textStyle="bold" />
        </LinearLayout>

        <!-- 顶部右侧：设置按钮 -->
        <ImageButton
            android:id="@+id/btnSettings"
            android:layout_width="42dp"
            android:layout_height="42dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_circle_yellow"
            android:contentDescription="Settings"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_settings"
            app:layout_constraintBottom_toBottomOf="@id/pillBrand"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/pillBrand" />

        <!-- 顶部右侧：云端按钮 -->
        <ImageButton
            android:id="@+id/btnCloud"
            android:layout_width="42dp"
            android:layout_height="42dp"
            android:layout_marginEnd="8dp"
            android:background="@drawable/bg_circle_yellow"
            android:contentDescription="Cloud Library"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_cloud"
            app:layout_constraintBottom_toBottomOf="@id/pillBrand"
            app:layout_constraintEnd_toStartOf="@id/btnSettings"
            app:layout_constraintTop_toTopOf="@id/pillBrand" />

        <!-- 欢迎语 -->
        <TextView
            android:id="@+id/tvGreeting"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="22dp"
            android:text="Glad to see you, Yo! ANSHU. 🍕"
            android:textColor="@color/text_primary"
            android:textSize="22sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/pillBrand" />

        <!-- Quick Picks 标题栏 -->
        <TextView
            android:id="@+id/tvQuickPicksTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="24dp"
            android:text="Quick Picks"
            android:textColor="@color/text_primary"
            android:textSize="20sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvGreeting" />

        <ImageButton
            android:id="@+id/btnQuickPicksMore"
            android:layout_width="54dp"
            android:layout_height="34dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_pill_arrow"
            android:contentDescription="See all Quick Picks"
            android:padding="8dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_arrow_right"
            app:layout_constraintBottom_toBottomOf="@id/tvQuickPicksTitle"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvQuickPicksTitle" />

        <!-- Quick Picks 横向列表 -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvQuickPicks"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:clipToPadding="false"
            android:orientation="horizontal"
            android:overScrollMode="never"
            android:paddingStart="16dp"
            android:paddingEnd="4dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvQuickPicksTitle"
            tools:itemCount="3"
            tools:listitem="@layout/item_quick_pick" />

        <!-- Your Mix 展示区 -->
        <TextView
            android:id="@+id/tvYourMixTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="24dp"
            android:layout_marginTop="30dp"
            android:includeFontPadding="false"
            android:letterSpacing="0.06"
            android:lineSpacingMultiplier="0.88"
            android:text="Your\nMix"
            android:textColor="@color/text_primary"
            android:textSize="40sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/rvQuickPicks" />

        <TextView
            android:id="@+id/tvYourMixSubtitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="4dp"
            android:layout_marginTop="8dp"
            android:text="Today's Mix for you"
            android:textColor="@color/text_secondary"
            android:textSize="14sp"
            app:layout_constraintStart_toStartOf="@id/tvYourMixTitle"
            app:layout_constraintTop_toBottomOf="@id/tvYourMixTitle" />

        <ImageButton
            android:id="@+id/btnShuffleMix"
            android:layout_width="86dp"
            android:layout_height="86dp"
            android:layout_marginEnd="24dp"
            android:background="@drawable/bg_fab_shuffle"
            android:contentDescription="Shuffle Your Mix"
            android:elevation="4dp"
            android:padding="28dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_shuffle"
            app:layout_constraintBottom_toBottomOf="@id/tvYourMixSubtitle"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvYourMixTitle" />

        <!-- Daily Mix 卡片容器 -->
        <androidx.cardview.widget.CardView
            android:id="@+id/cardDailyMix"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="28dp"
            app:cardBackgroundColor="@color/bg_daily_mix_container"
            app:cardCornerRadius="26dp"
            app:cardElevation="0dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvYourMixSubtitle">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical">

                <!-- 渐变色横幅头部 -->
                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="88dp"
                    android:background="@drawable/bg_daily_mix_header"
                    android:paddingHorizontal="20dp">

                    <TextView
                        android:id="@+id/tvDailyMixTitle"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="12dp"
                        android:letterSpacing="0.08"
                        android:text="DAILY MIX"
                        android:textColor="@color/text_on_banner_title"
                        android:textSize="20sp"
                        android:textStyle="bold"
                        app:layout_constraintBottom_toTopOf="@id/tvDailyMixSub"
                        app:layout_constraintEnd_toStartOf="@id/thumbGroup"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent"
                        app:layout_constraintVertical_chainStyle="packed" />

                    <TextView
                        android:id="@+id/tvDailyMixSub"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:text="Based on History"
                        android:textColor="@color/text_on_banner_sub"
                        android:textSize="14sp"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="@id/tvDailyMixTitle"
                        app:layout_constraintStart_toStartOf="@id/tvDailyMixTitle"
                        app:layout_constraintTop_toBottomOf="@id/tvDailyMixTitle" />

                    <!-- 右侧三张层叠专辑缩略图 -->
                    <FrameLayout
                        android:id="@+id/thumbGroup"
                        android:layout_width="102dp"
                        android:layout_height="52dp"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent">

                        <!-- 左侧倾斜圆角图 -->
                        <androidx.cardview.widget.CardView
                            android:layout_width="36dp"
                            android:layout_height="36dp"
                            android:layout_gravity="start|center_vertical"
                            android:rotation="-10"
                            app:cardBackgroundColor="@color/white"
                            app:cardCornerRadius="10dp"
                            app:cardElevation="1dp">

                            <ImageView
                                android:layout_width="match_parent"
                                android:layout_height="match_parent"
                                android:layout_margin="2dp"
                                android:contentDescription="@null"
                                android:scaleType="centerCrop"
                                android:src="@drawable/cover_attach" />
                        </androidx.cardview.widget.CardView>

                        <!-- 中间圆形图 -->
                        <androidx.cardview.widget.CardView
                            android:layout_width="42dp"
                            android:layout_height="42dp"
                            android:layout_gravity="center"
                            android:layout_marginEnd="6dp"
                            app:cardBackgroundColor="@color/white"
                            app:cardCornerRadius="21dp"
                            app:cardElevation="2dp">

                            <ImageView
                                android:layout_width="match_parent"
                                android:layout_height="match_parent"
                                android:layout_margin="2dp"
                                android:contentDescription="@null"
                                android:scaleType="centerCrop"
                                android:src="@drawable/cover_mangda" />
                        </androidx.cardview.widget.CardView>

                        <!-- 右侧圆角方形图 -->
                        <androidx.cardview.widget.CardView
                            android:layout_width="46dp"
                            android:layout_height="46dp"
                            android:layout_gravity="end|center_vertical"
                            app:cardBackgroundColor="@color/white"
                            app:cardCornerRadius="12dp"
                            app:cardElevation="3dp">

                            <ImageView
                                android:layout_width="match_parent"
                                android:layout_height="match_parent"
                                android:layout_margin="2dp"
                                android:contentDescription="@null"
                                android:scaleType="centerCrop"
                                android:src="@drawable/cover_street_dreams" />
                        </androidx.cardview.widget.CardView>
                    </FrameLayout>

                </androidx.constraintlayout.widget.ConstraintLayout>

                <!-- Daily Mix 歌曲列表 -->
                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/rvDailyMix"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:nestedScrollingEnabled="false"
                    android:overScrollMode="never"
                    android:paddingHorizontal="10dp"
                    android:paddingTop="10dp"
                    android:paddingBottom="2dp"
                    app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                    tools:itemCount="3"
                    tools:listitem="@layout/item_daily_mix_track" />

            </LinearLayout>
        </androidx.cardview.widget.CardView>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

### `app/src/main/java/com/example/pixelmusic/MainActivity.kt`
```kotlin
package com.example.pixelmusic

import android.graphics.Color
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
import com.example.pixelmusic.databinding.ItemDailyMixTrackBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

data class MusicItem(
    val id: String,
    val title: String,
    val artist: String,
    @DrawableRes val coverRes: Int
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupStatusBar()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopBarActions()
        setupQuickPicks()
        setupYourMixActions()
        setupDailyMixList()
    }

    private fun setupStatusBar() {
        window.statusBarColor = Color.parseColor("#FAF8F0")
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
    }

    private fun setupTopBarActions() {
        binding.pillBrand.setOnClickListener {
            showToast("PixelMusic")
        }
        binding.btnCloud.setOnClickListener {
            showToast("Cloud Library")
        }
        binding.btnSettings.setOnClickListener {
            showToast("Settings")
        }
    }

    private fun setupQuickPicks() {
        val quickPicksData = listOf(
            MusicItem(
                id = "qp_1",
                title = "Jind Mahi (Remix)",
                artist = "Mastane, Raaginder, Diljit",
                coverRes = R.drawable.cover_jind_mahi
            ),
            MusicItem(
                id = "qp_2",
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                coverRes = R.drawable.cover_zikar
            ),
            MusicItem(
                id = "qp_3",
                title = "Mangda Waqt",
                artist = "Talwiinder, Kiddaan",
                coverRes = R.drawable.cover_mangda
            ),
            MusicItem(
                id = "qp_4",
                title = "Street Dreams",
                artist = "DIVINE, Karan Aujla",
                coverRes = R.drawable.cover_street_dreams
            )
        )

        binding.rvQuickPicks.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvQuickPicks.adapter = QuickPickAdapter(quickPicksData) { item ->
            showToast("Playing ${item.title}")
        }

        binding.btnQuickPicksMore.setOnClickListener {
            showToast("All Quick Picks")
        }
    }

    private fun setupYourMixActions() {
        binding.btnShuffleMix.setOnClickListener {
            showToast("Shuffling Today's Mix")
        }
    }

    private fun setupDailyMixList() {
        val dailyMixData = listOf(
            MusicItem(
                id = "dm_1",
                title = "Attach",
                artist = "Sidhu Moose Wala, Steel Banglez, Fredo",
                coverRes = R.drawable.cover_attach
            ),
            MusicItem(
                id = "dm_2",
                title = "100 Million",
                artist = "DIVINE, Karan Aujla",
                coverRes = R.drawable.cover_street_dreams
            ),
            MusicItem(
                id = "dm_3",
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                coverRes = R.drawable.cover_zikar
            )
        )

        binding.rvDailyMix.layoutManager = LinearLayoutManager(this)
        binding.rvDailyMix.adapter = DailyMixAdapter(
            items = dailyMixData,
            onItemClick = { item -> showToast("Playing ${item.title}") },
            onMoreClick = { item -> showToast("Options for ${item.title}") }
        )
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private class QuickPickAdapter(
        private val items: List<MusicItem>,
        private val onItemClick: (MusicItem) -> Unit
    ) : RecyclerView.Adapter<QuickPickAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemQuickPickBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemQuickPickBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            with(holder.binding) {
                ivCover.setImageResource(item.coverRes)
                tvTitle.text = item.title
                tvArtist.text = item.artist
                root.setOnClickListener { onItemClick(item) }
            }
        }

        override fun getItemCount(): Int = items.size
    }

    private class DailyMixAdapter(
        private val items: List<MusicItem>,
        private val onItemClick: (MusicItem) -> Unit,
        private val onMoreClick: (MusicItem) -> Unit
    ) : RecyclerView.Adapter<DailyMixAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemDailyMixTrackBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemDailyMixTrackBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            with(holder.binding) {
                ivTrackCover.setImageResource(item.coverRes)
                tvTrackTitle.text = item.title
                tvTrackArtist.text = item.artist
                root.setOnClickListener { onItemClick(item) }
                btnMore.setOnClickListener { onMoreClick(item) }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
```