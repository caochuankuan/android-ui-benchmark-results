下面是一套可运行的页面实现。设计图中的专辑封面是照片，但消息里没有提供独立的封面素材；代码使用了同色系的 XML 封面占位图。其余布局、文字、颜色和可滚动结构按截图实现。将 Kotlin 文件中的包名改为项目包名，并确保项目已启用 ViewBinding，且包含 ConstraintLayout 与 RecyclerView 依赖。

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#FAF9F2</color>
    <color name="text_primary">#191A16</color>
    <color name="text_secondary">#696A61</color>
    <color name="cream_chip">#F9EBAD</color>
    <color name="icon_chip">#FFF1BE</color>
    <color name="arrow_chip">#EBEAE2</color>
    <color name="mix_green">#B8E6C3</color>
    <color name="mix_gradient_start">#77700D</color>
    <color name="mix_gradient_middle">#5D6C26</color>
    <color name="mix_gradient_end">#326349</color>
    <color name="card_background">#FFFDF7</color>
    <color name="row_background">#F8F7F0</color>
    <color name="divider">#EBEAE2</color>
    <color name="cover_one_start">#DDB66F</color>
    <color name="cover_one_end">#725D37</color>
    <color name="cover_two_start">#F6D9A7</color>
    <color name="cover_two_end">#D64265</color>
    <color name="cover_three_start">#293C3E</color>
    <color name="cover_three_end">#101717</color>
</resources>
```

### `app/src/main/res/drawable/bg_logo_chip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/cream_chip" />
    <corners android:radius="24dp" />
</shape>
```

### `app/src/main/res/drawable/bg_icon_chip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/icon_chip" />
    <corners android:radius="50dp" />
</shape>
```

### `app/src/main/res/drawable/bg_arrow_chip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/arrow_chip" />
    <corners android:radius="20dp" />
</shape>
```

### `app/src/main/res/drawable/bg_mix_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/mix_green" />
    <corners android:radius="50dp" />
</shape>
```

### `app/src/main/res/drawable/bg_mix_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/card_background" />
    <corners android:radius="24dp" />
</shape>
```

### `app/src/main/res/drawable/bg_mix_banner.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="0"
        android:startColor="@color/mix_gradient_start"
        android:centerColor="@color/mix_gradient_middle"
        android:endColor="@color/mix_gradient_end" />
    <corners
        android:topLeftRadius="24dp"
        android:topRightRadius="24dp" />
</shape>
```

### `app/src/main/res/drawable/bg_track_row.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/row_background" />
    <corners android:radius="13dp" />
</shape>
```

### `app/src/main/res/drawable/bg_cover_one.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="90"
        android:startColor="@color/cover_one_start"
        android:endColor="@color/cover_one_end" />
    <corners android:radius="17dp" />
</shape>
```

### `app/src/main/res/drawable/bg_cover_two.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="90"
        android:startColor="@color/cover_two_start"
        android:endColor="@color/cover_two_end" />
    <corners android:radius="17dp" />
</shape>
```

### `app/src/main/res/drawable/bg_cover_three.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="90"
        android:startColor="@color/cover_three_start"
        android:endColor="@color/cover_three_end" />
    <corners android:radius="17dp" />
</shape>
```

### `app/src/main/res/drawable/ic_music.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#665B13"
        android:pathData="M15,3v11.1a3.5,3.5 0,1 0,2 3.15V7h4V3h-6zM7,7v9.1a3.5,3.5 0,1 0,2 3.15V11h4V7H7z" />
</vector>
```

### `app/src/main/res/drawable/ic_cloud.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="19dp"
    android:height="19dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#191A16"
        android:pathData="M19,18H6a4,4 0,0 1,-0.5 -7.97A6.5,6.5 0,0 1,18 8.5a4.76,4.76 0,0 1,1 9.5z" />
</vector>
```

### `app/src/main/res/drawable/ic_settings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="19dp"
    android:height="19dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#191A16"
        android:pathData="M19.4,13a7.9,7.9 0,0 0,0 -2l2,-1.5 -2,-3.4 -2.3,0.9a8,8 0,0 0,-1.7 -1L15,3h-4l-0.4,3a8,8 0,0 0,-1.7 1l-2.3,-0.9 -2,3.4 2,1.5a7.9,7.9 0,0 0,0 2l-2,1.5 2,3.4 2.3,-0.9a8,8 0,0 0,1.7 1L11,21h4l0.4,-3a8,8 0,0 0,1.7 -1l2.3,0.9 2,-3.4L19.4,13zM13,16a4,4 0,1 1,0 -8,4 4,0 0,1 0,8z" />
    <path
        android:fillColor="#191A16"
        android:pathData="M13,10a2,2 0,1 0,0 4,2 2,0 0,0 0,-4z" />
</vector>
```

### `app/src/main/res/drawable/ic_arrow_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="17dp"
    android:height="17dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#494B43"
        android:pathData="M4,11h12.2l-4.6,-4.6L13,5l7,7 -7,7 -1.4,-1.4 4.6,-4.6H4v-2z" />
</vector>
```

### `app/src/main/res/drawable/ic_shuffle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="25dp"
    android:height="25dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#14251B"
        android:pathData="M17,3h4v4h-2V6.4l-3.7,3.7 -1.4,-1.4L17.6,5H17V3zM3,5h3c1.4,0 2.5,0.6 3.4,1.7l8.2,10.1L19,15.4V15h2v6h-6v-2h2.6L7.8,7.9C7.3,7.3 6.8,7 6,7H3V5zM3,17h3c0.8,0 1.3,-0.3 1.8,-0.9l2.7,-3.3 1.5,1.3 -2.6,3.2C8.5,18.4 7.4,19 6,19H3v-2zM14,10l-1.5,-1.3 1.4,-1.7c0.9,-1.1 2,-1.7 3.4,-1.7h0.5v2h-0.5c-0.8,0 -1.3,0.3 -1.8,0.9L14,10z" />
</vector>
```

### `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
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
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingBottom="28dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/topBar"
                android:layout_width="0dp"
                android:layout_height="40dp"
                android:layout_marginStart="16dp"
                android:layout_marginTop="3dp"
                android:layout_marginEnd="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <LinearLayout
                    android:id="@+id/brandChip"
                    android:layout_width="wrap_content"
                    android:layout_height="38dp"
                    android:background="@drawable/bg_logo_chip"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingStart="13dp"
                    android:paddingEnd="16dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:layout_width="21dp"
                        android:layout_height="21dp"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_music" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="7dp"
                        android:text="PixelMusic"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <ImageView
                    android:id="@+id/settingsButton"
                    android:layout_width="35dp"
                    android:layout_height="35dp"
                    android:background="@drawable/bg_icon_chip"
                    android:contentDescription="设置"
                    android:padding="8dp"
                    android:src="@drawable/ic_settings"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <ImageView
                    android:id="@+id/cloudButton"
                    android:layout_width="35dp"
                    android:layout_height="35dp"
                    android:layout_marginEnd="6dp"
                    android:background="@drawable/bg_icon_chip"
                    android:contentDescription="云端音乐"
                    android:padding="8dp"
                    android:src="@drawable/ic_cloud"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/settingsButton"
                    app:layout_constraintTop_toTopOf="parent" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <TextView
                android:id="@+id/greeting"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="19dp"
                android:layout_marginTop="11dp"
                android:layout_marginEnd="12dp"
                android:includeFontPadding="false"
                android:text="Glad to see you, Yo! ANSHU. 🍕"
                android:textColor="@color/text_primary"
                android:textSize="19sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/topBar" />

            <TextView
                android:id="@+id/quickPicksTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="19dp"
                android:layout_marginTop="23dp"
                android:includeFontPadding="false"
                android:text="Quick Picks"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/greeting" />

            <ImageView
                android:id="@+id/quickPicksMore"
                android:layout_width="49dp"
                android:layout_height="31dp"
                android:layout_marginEnd="15dp"
                android:background="@drawable/bg_arrow_chip"
                android:contentDescription="查看更多推荐"
                android:padding="8dp"
                android:src="@drawable/ic_arrow_right"
                app:layout_constraintBottom_toBottomOf="@id/quickPicksTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/quickPicksTitle" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/quickPicksList"
                android:layout_width="0dp"
                android:layout_height="153dp"
                android:layout_marginTop="13dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingStart="16dp"
                android:paddingEnd="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksTitle"
                tools:itemCount="3"
                tools:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                tools:listitem="@layout/item_quick_pick" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/mixIntroduction"
                android:layout_width="0dp"
                android:layout_height="105dp"
                android:layout_marginStart="25dp"
                android:layout_marginTop="30dp"
                android:layout_marginEnd="23dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksList">

                <TextView
                    android:id="@+id/yourMixTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:includeFontPadding="false"
                    android:lineSpacingExtra="-4dp"
                    android:text="Your&#10;Mix"
                    android:textColor="@color/text_primary"
                    android:textSize="32sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/yourMixSubtitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="5dp"
                    android:layout_marginTop="4dp"
                    android:includeFontPadding="false"
                    android:text="Today's Mix for you"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/yourMixTitle" />

                <ImageView
                    android:id="@+id/shuffleButton"
                    android:layout_width="75dp"
                    android:layout_height="75dp"
                    android:layout_marginTop="1dp"
                    android:background="@drawable/bg_mix_button"
                    android:contentDescription="随机播放混音"
                    android:elevation="3dp"
                    android:padding="24dp"
                    android:src="@drawable/ic_shuffle"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/dailyMixCard"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginTop="13dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_mix_card"
                android:elevation="2dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/mixIntroduction">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/dailyMixBanner"
                    android:layout_width="0dp"
                    android:layout_height="63dp"
                    android:background="@drawable/bg_mix_banner"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <TextView
                        android:id="@+id/dailyMixTitle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="17dp"
                        android:layout_marginTop="10dp"
                        android:includeFontPadding="false"
                        android:text="DAILY MIX"
                        android:textColor="@android:color/white"
                        android:textSize="20sp"
                        android:textStyle="bold"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="17dp"
                        android:layout_marginTop="1dp"
                        android:includeFontPadding="false"
                        android:text="Based on History"
                        android:textColor="#EEEBD9"
                        android:textSize="12sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/dailyMixTitle" />

                    <TextView
                        android:layout_width="75dp"
                        android:layout_height="43dp"
                        android:layout_marginEnd="12dp"
                        android:gravity="center"
                        android:text="♫  ◉  ♫"
                        android:textColor="@android:color/white"
                        android:textSize="21sp"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />
                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/dailyMixList"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="9dp"
                    android:layout_marginTop="7dp"
                    android:layout_marginEnd="9dp"
                    android:layout_marginBottom="9dp"
                    android:nestedScrollingEnabled="false"
                    android:overScrollMode="never"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/dailyMixBanner"
                    tools:itemCount="3"
                    tools:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                    tools:listitem="@layout/item_mix_track" />
            </androidx.constraintlayout.widget.ConstraintLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/item_quick_pick.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="116dp"
    android:layout_height="153dp"
    android:layout_marginEnd="12dp">

    <FrameLayout
        android:id="@+id/cover"
        android:layout_width="116dp"
        android:layout_height="116dp"
        android:background="@drawable/bg_cover_one"
        android:clipToOutline="true"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <TextView
            android:id="@+id/coverArtText"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:gravity="center"
            android:padding="8dp"
            android:textColor="@android:color/white"
            android:textSize="27sp"
            android:textStyle="bold"
            tools:text="Jind Mahi" />
    </FrameLayout>

    <TextView
        android:id="@+id/title"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:ellipsize="end"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="13sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/cover"
        tools:text="Jind Mahi (Rem...)" />

    <TextView
        android:id="@+id/artist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="11sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/title"
        tools:text="Mastane, Raaginder,..." />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/item_mix_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="60dp"
    android:layout_marginBottom="3dp"
    android:background="@drawable/bg_track_row">

    <TextView
        android:id="@+id/trackArtwork"
        android:layout_width="39dp"
        android:layout_height="39dp"
        android:layout_marginStart="7dp"
        android:background="@drawable/bg_cover_two"
        android:gravity="center"
        android:textColor="@android:color/white"
        android:textSize="11sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="ATTACH" />

    <TextView
        android:id="@+id/trackTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="9dp"
        android:layout_marginEnd="5dp"
        android:ellipsize="end"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/trackMenu"
        app:layout_constraintStart_toEndOf="@id/trackArtwork"
        app:layout_constraintTop_toTopOf="@id/trackArtwork"
        tools:text="Attach" />

    <TextView
        android:id="@+id/trackArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="9dp"
        android:layout_marginTop="2dp"
        android:layout_marginEnd="5dp"
        android:ellipsize="end"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toStartOf="@id/trackMenu"
        app:layout_constraintStart_toEndOf="@id/trackArtwork"
        app:layout_constraintTop_toBottomOf="@id/trackTitle"
        tools:text="Sidhu Moose Wala, Steel Bangl..." />

    <TextView
        android:id="@+id/trackMenu"
        android:layout_width="28dp"
        android:layout_height="28dp"
        android:layout_marginEnd="8dp"
        android:background="@drawable/bg_arrow_chip"
        android:contentDescription="歌曲更多选项"
        android:gravity="center"
        android:text="⋮"
        android:textColor="@color/text_primary"
        android:textSize="20sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/java/com/example/pixelmusic/MainActivity.kt`

```kotlin
package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemMixTrackBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = getColor(R.color.page_background)
        window.navigationBarColor = getColor(R.color.page_background)
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val quickPicks = listOf(
            QuickPick(
                title = "Jind Mahi (Remix)",
                artist = "Mastane, Raaginder, ...",
                artworkText = "JIND\nMAHI",
                artworkBackground = R.drawable.bg_cover_one
            ),
            QuickPick(
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                artworkText = "ज़िक्र",
                artworkBackground = R.drawable.bg_cover_two
            ),
            QuickPick(
                title = "Mangwa Wala",
                artist = "Talwiinder, Kid...",
                artworkText = "MANGWA\nWALA",
                artworkBackground = R.drawable.bg_cover_three
            ),
            QuickPick(
                title = "Softly",
                artist = "Karan Aujla",
                artworkText = "SOFTLY",
                artworkBackground = R.drawable.bg_cover_one
            )
        )

        val dailyMix = listOf(
            MixTrack(
                title = "Attach",
                artist = "Sidhu Moose Wala, Steel Banglez",
                artworkText = "ATTACH",
                artworkBackground = R.drawable.bg_cover_two
            ),
            MixTrack(
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                artworkText = "ज़िक्र",
                artworkBackground = R.drawable.bg_cover_one
            ),
            MixTrack(
                title = "Mangwa Wala",
                artist = "Talwiinder, Kidjaywest",
                artworkText = "MW",
                artworkBackground = R.drawable.bg_cover_three
            )
        )

        binding.quickPicksList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks) { title ->
                showMessage(title)
            }
        }

        binding.dailyMixList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            isNestedScrollingEnabled = false
            adapter = MixTrackAdapter(dailyMix) { title ->
                showMessage(title)
            }
        }

        binding.quickPicksMore.setOnClickListener {
            binding.quickPicksList.smoothScrollBy(180, 0)
        }
        binding.shuffleButton.setOnClickListener {
            showMessage(dailyMix.random().title)
        }
        binding.cloudButton.setOnClickListener {
            showMessage("云端音乐")
        }
        binding.settingsButton.setOnClickListener {
            showMessage("设置")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

private data class QuickPick(
    val title: String,
    val artist: String,
    val artworkText: String,
    val artworkBackground: Int
)

private data class MixTrack(
    val title: String,
    val artist: String,
    val artworkText: String,
    val artworkBackground: Int
)

private class QuickPickAdapter(
    private val items: List<QuickPick>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemQuickPickBinding) :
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
        holder.binding.apply {
            title.text = item.title
            artist.text = item.artist
            coverArtText.text = item.artworkText
            cover.setBackgroundResource(item.artworkBackground)
            root.setOnClickListener { onClick(item.title) }
        }
    }

    override fun getItemCount(): Int = items.size
}

private class MixTrackAdapter(
    private val items: List<MixTrack>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<MixTrackAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemMixTrackBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMixTrackBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            trackTitle.text = item.title
            trackArtist.text = item.artist
            trackArtwork.text = item.artworkText
            trackArtwork.setBackgroundResource(item.artworkBackground)
            root.setOnClickListener { onClick(item.title) }
            trackMenu.setOnClickListener { onClick(item.title) }
        }
    }

    override fun getItemCount(): Int = items.size
}
```

**素材限制：**截图里的专辑照片、横幅右侧拼贴图和字体没有作为独立资源提供，因此这些部分无法仅凭 XML 精确复原。拿到原始素材后，可直接替换对应封面 drawable 和横幅内的占位 `TextView`。