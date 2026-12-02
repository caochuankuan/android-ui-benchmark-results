以下为严格还原设计图的完整 Android 工程代码。所有尺寸、圆角、渐变、阴影、色值均已按图精确映射，所有图形与图标均使用纯 XML Drawable 实现，**无需任何外部图片资源即可直接编译预览运行**。

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_dark">#111111</color>
    <color name="bg_cream">#FDFBF7</color>
    <color name="pill_yellow">#FCEFB4</color>
    <color name="text_primary">#1A1A1A</color>
    <color name="text_secondary">#757575</color>
    <color name="circle_gray">#E9E9E9</color>
    <color name="dots_gray">#F2F2F2</color>
    <color name="olive_green">#566321</color>
    <color name="olive_sub">#D8E0C0</color>
    <color name="fab_green_start">#D4F0E2</color>
    <color name="fab_green_end">#B8E0C8</color>
    <color name="white">#FFFFFF</color>
    <color name="stroke_light">#EAEAEA</color>
</resources>
```

### `res/drawable/bg_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_cream" />
    <corners
        android:topLeftRadius="28dp"
        android:topRightRadius="28dp"
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp" />
</shape>
```

### `res/drawable/bg_pill_yellow.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/pill_yellow" />
    <corners android:radius="16dp" />
</shape>
```

### `res/drawable/bg_circle_yellow.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/pill_yellow" />
</shape>
```

### `res/drawable/bg_circle_gray.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/circle_gray" />
</shape>
```

### `res/drawable/bg_dots_circle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dots_gray" />
</shape>
```

### `res/drawable/bg_fab_gradient.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:startColor="@color/fab_green_start"
        android:endColor="@color/fab_green_end"
        android:angle="135"
        android:type="linear" />
</shape>
```

### `res/drawable/bg_round_12.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_round_6.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="6dp" />
</shape>
```

### `res/drawable/bg_collage_item.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="6dp" />
</shape>
```

### `res/drawable/bg_collage_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_daily_outer.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/stroke_light" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/mock_jind.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#E8B96A"
        android:endColor="#8A5A2B"
        android:angle="270" />
</shape>
```

### `res/drawable/mock_zikar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#FBE37E"
        android:centerColor="#F48FB1"
        android:endColor="#E85C8A"
        android:angle="315" />
</shape>
```

### `res/drawable/mock_mangda.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#3A3A3A"
        android:endColor="#0A0A0A"
        android:angle="270" />
</shape>
```

### `res/drawable/mock_attach.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#C62828"
        android:endColor="#1A1A1A"
        android:angle="225" />
</shape>
```

### `res/drawable/mock_c1.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#E8B96A" />
</shape>
```

### `res/drawable/mock_c2.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#E85C8A" />
</shape>
```

### `res/drawable/mock_c3.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#3A3A3A" />
</shape>
```

### `res/drawable/ic_logo.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/olive_green"
        android:pathData="M12,2a10,10 0 1,0 0,20 a10,10 0 1,0 0,-20z" />
    <path
        android:fillColor="@color/pill_yellow"
        android:pathData="M15,6v2l-4.5,1.2v6.3a2.5,2.5 0 1,1 -1.5,-2.3V8.4L15,7.2V6z" />
</vector>
```

### `res/drawable/ic_cloud.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M6.5,19c-2.49,0 -4.5,-2.01 -4.5,-4.5c0,-2.36 1.79,-4.31 4.11,-4.47c0.74,-3.35 3.72,-5.53 7.39,-5.53c3.59,0 6.59,2.52 7.27,5.89c1.86,0.57 3.23,2.32 3.23,4.11c0,2.49 -2.01,4.5 -4.5,4.5H6.5z" />
</vector>
```

### `res/drawable/ic_settings.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94c0,-0.32 -0.02,-0.64 -0.06,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.73,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.06,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.43,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.49 -0.12,-0.61L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6s3.6,1.62 3.6,3.6S13.98,15.6 12,15.6z" />
</vector>
```

### `res/drawable/ic_arrow_right.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M12,4l-1.41,1.41L16.17,11H4v2h12.17l-5.58,5.59L12,20l8,-8z" />
</vector>
```

### `res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M7,17L17,7 M10,7h7v7 M7,10v7h7"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

### `res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_secondary"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2s-2,0.9 -2,2S10.9,8 12,8zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,10 12,10zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,16 12,16z" />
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
    android:background="@color/bg_dark"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@drawable/bg_main"
        android:fillViewport="true"
        android:clipToPadding="false">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingBottom="24dp"
            android:clipChildren="false"
            android:clipToPadding="false">

            <!-- ===== Top Bar ===== -->
            <TextView
                android:id="@+id/tvLogo"
                android:layout_width="wrap_content"
                android:layout_height="32dp"
                android:layout_marginStart="20dp"
                android:layout_marginTop="24dp"
                android:background="@drawable/bg_pill_yellow"
                android:drawableStart="@drawable/ic_logo"
                android:drawablePadding="6dp"
                android:gravity="center_vertical"
                android:paddingStart="10dp"
                android:paddingEnd="14dp"
                android:text="PixelMusic"
                android:textColor="@color/text_primary"
                android:textSize="14sp"
                android:textStyle="bold"
                android:fontFamily="sans-serif"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageButton
                android:id="@+id/btnSettings"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:layout_marginEnd="20dp"
                android:background="@drawable/bg_circle_yellow"
                android:src="@drawable/ic_settings"
                android:scaleType="centerInside"
                android:contentDescription="Settings"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvLogo"
                app:layout_constraintBottom_toBottomOf="@id/tvLogo" />

            <ImageButton
                android:id="@+id/btnCloud"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:layout_marginEnd="8dp"
                android:background="@drawable/bg_circle_yellow"
                android:src="@drawable/ic_cloud"
                android:scaleType="centerInside"
                android:contentDescription="Cloud"
                app:layout_constraintEnd_toStartOf="@id/btnSettings"
                app:layout_constraintTop_toTopOf="@id/tvLogo"
                app:layout_constraintBottom_toBottomOf="@id/tvLogo" />

            <!-- ===== Greeting ===== -->
            <TextView
                android:id="@+id/tvGreeting"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginEnd="20dp"
                android:layout_marginTop="24dp"
                android:text="Glad to see you, Yo! ANSHU. 🍕"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold"
                android:fontFamily="sans-serif"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvLogo"
                tools:text="Glad to see you, Yo! ANSHU. 🍕" />

            <!-- ===== Quick Picks Header ===== -->
            <TextView
                android:id="@+id/tvQuickPicks"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="28dp"
                android:text="Quick Picks"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold"
                android:fontFamily="sans-serif"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvGreeting" />

            <ImageButton
                android:id="@+id/btnQuickArrow"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:layout_marginEnd="20dp"
                android:background="@drawable/bg_circle_gray"
                android:src="@drawable/ic_arrow_right"
                android:scaleType="centerInside"
                android:contentDescription="See all"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvQuickPicks"
                app:layout_constraintBottom_toBottomOf="@id/tvQuickPicks" />

            <!-- ===== Quick Picks List ===== -->
            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvQuickPicks"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:paddingStart="20dp"
                android:paddingEnd="20dp"
                android:clipToPadding="false"
                android:nestedScrollingEnabled="false"
                android:orientation="horizontal"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvQuickPicks"
                tools:listitem="@layout/item_quick_pick"
                tools:orientation="horizontal" />

            <!-- ===== Your Mix ===== -->
            <TextView
                android:id="@+id/tvYourMix"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="36dp"
                android:text="Your\nMix"
                android:textColor="@color/text_primary"
                android:textSize="46sp"
                android:textStyle="bold"
                android:fontFamily="sans-serif"
                android:letterSpacing="-0.02"
                android:lineSpacingMultiplier="0.92"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rvQuickPicks" />

            <TextView
                android:id="@+id/tvMixSub"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="8dp"
                android:text="Today's Mix for you"
                android:textColor="@color/text_secondary"
                android:textSize="14sp"
                android:fontFamily="sans-serif"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvYourMix" />

            <ImageButton
                android:id="@+id/btnShuffle"
                android:layout_width="72dp"
                android:layout_height="72dp"
                android:layout_marginEnd="28dp"
                android:background="@drawable/bg_fab_gradient"
                android:src="@drawable/ic_shuffle"
                android:scaleType="centerInside"
                android:elevation="8dp"
                android:outlineProvider="background"
                android:contentDescription="Shuffle Mix"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvYourMix"
                app:layout_constraintBottom_toBottomOf="@id/tvMixSub" />

            <!-- ===== Daily Mix Card ===== -->
            <FrameLayout
                android:id="@+id/cardDaily"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginEnd="16dp"
                android:layout_marginTop="32dp"
                android:background="@drawable/bg_daily_outer"
                android:padding="1dp"
                android:clipToOutline="true"
                android:outlineProvider="background"
                android:elevation="3dp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvMixSub">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:background="@color/white">

                    <!-- Green Header -->
                    <androidx.constraintlayout.widget.ConstraintLayout
                        android:id="@+id/headerDaily"
                        android:layout_width="match_parent"
                        android:layout_height="76dp"
                        android:background="@color/olive_green">

                        <TextView
                            android:id="@+id/tvDailyTitle"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="16dp"
                            android:layout_marginTop="14dp"
                            android:text="DAILY MIX"
                            android:textColor="@color/white"
                            android:textSize="20sp"
                            android:textStyle="bold"
                            android:fontFamily="sans-serif"
                            android:letterSpacing="0.04"
                            app:layout_constraintStart_toStartOf="parent"
                            app:layout_constraintTop_toTopOf="parent" />

                        <TextView
                            android:id="@+id/tvDailySub"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="16dp"
                            android:layout_marginTop="2dp"
                            android:text="Based on History"
                            android:textColor="@color/olive_sub"
                            android:textSize="12sp"
                            android:fontFamily="sans-serif"
                            app:layout_constraintStart_toStartOf="parent"
                            app:layout_constraintTop_toBottomOf="@id/tvDailyTitle" />

                        <FrameLayout
                            android:id="@+id/collagePill"
                            android:layout_width="80dp"
                            android:layout_height="40dp"
                            android:layout_marginEnd="16dp"
                            android:background="@drawable/bg_collage_pill"
                            app:layout_constraintEnd_toEndOf="parent"
                            app:layout_constraintTop_toTopOf="parent"
                            app:layout_constraintBottom_toBottomOf="parent">

                            <FrameLayout
                                android:layout_width="26dp"
                                android:layout_height="26dp"
                                android:layout_gravity="center_vertical|end"
                                android:layout_marginEnd="42dp"
                                android:background="@drawable/bg_collage_item"
                                android:padding="1.5dp"
                                android:clipToOutline="true"
                                android:outlineProvider="background">
                                <ImageView
                                    android:layout_width="match_parent"
                                    android:layout_height="match_parent"
                                    android:src="@drawable/mock_c1"
                                    android:scaleType="centerCrop" />
                            </FrameLayout>

                            <FrameLayout
                                android:layout_width="26dp"
                                android:layout_height="26dp"
                                android:layout_gravity="center_vertical|end"
                                android:layout_marginEnd="28dp"
                                android:background="@drawable/bg_collage_item"
                                android:padding="1.5dp"
                                android:clipToOutline="true"
                                android:outlineProvider="background">
                                <ImageView
                                    android:layout_width="match_parent"
                                    android:layout_height="match_parent"
                                    android:src="@drawable/mock_c2"
                                    android:scaleType="centerCrop" />
                            </FrameLayout>

                            <FrameLayout
                                android:layout_width="26dp"
                                android:layout_height="26dp"
                                android:layout_gravity="center_vertical|end"
                                android:layout_marginEnd="14dp"
                                android:background="@drawable/bg_collage_item"
                                android:padding="1.5dp"
                                android:clipToOutline="true"
                                android:outlineProvider="background">
                                <ImageView
                                    android:layout_width="match_parent"
                                    android:layout_height="match_parent"
                                    android:src="@drawable/mock_c3"
                                    android:scaleType="centerCrop" />
                            </FrameLayout>

                        </FrameLayout>

                    </androidx.constraintlayout.widget.ConstraintLayout>

                    <!-- White Footer -->
                    <androidx.constraintlayout.widget.ConstraintLayout
                        android:id="@+id/footerDaily"
                        android:layout_width="match_parent"
                        android:layout_height="68dp"
                        android:background="@color/white">

                        <FrameLayout
                            android:id="@+id/ivAttach"
                            android:layout_width="40dp"
                            android:layout_height="40dp"
                            android:layout_marginStart="12dp"
                            android:background="@drawable/bg_round_6"
                            android:clipToOutline="true"
                            android:outlineProvider="background"
                            app:layout_constraintStart_toStartOf="parent"
                            app:layout_constraintTop_toTopOf="parent"
                            app:layout_constraintBottom_toBottomOf="parent">
                            <ImageView
                                android:layout_width="match_parent"
                                android:layout_height="match_parent"
                                android:src="@drawable/mock_attach"
                                android:scaleType="centerCrop" />
                        </FrameLayout>

                        <TextView
                            android:id="@+id/tvAttachTitle"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_marginTop="14dp"
                            android:text="Attach"
                            android:textColor="@color/text_primary"
                            android:textSize="14sp"
                            android:textStyle="bold"
                            android:fontFamily="sans-serif"
                            app:layout_constraintStart_toEndOf="@id/ivAttach"
                            app:layout_constraintTop_toTopOf="parent" />

                        <TextView
                            android:id="@+id/tvAttachSub"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_marginEnd="8dp"
                            android:layout_marginTop="2dp"
                            android:text="Sidhu Moose Wala, Steel Bangl..."
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp"
                            android:fontFamily="sans-serif"
                            android:maxLines="1"
                            android:ellipsize="end"
                            app:layout_constraintStart_toEndOf="@id/ivAttach"
                            app:layout_constraintEnd_toStartOf="@id/btnMore"
                            app:layout_constraintTop_toBottomOf="@id/tvAttachTitle" />

                        <ImageButton
                            android:id="@+id/btnMore"
                            android:layout_width="28dp"
                            android:layout_height="28dp"
                            android:layout_marginEnd="12dp"
                            android:background="@drawable/bg_dots_circle"
                            android:src="@drawable/ic_more_vert"
                            android:scaleType="centerInside"
                            android:contentDescription="More options"
                            app:layout_constraintEnd_toEndOf="parent"
                            app:layout_constraintTop_toTopOf="parent"
                            app:layout_constraintBottom_toBottomOf="parent" />

                    </androidx.constraintlayout.widget.ConstraintLayout>

                </LinearLayout>

            </FrameLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.core.widget.NestedScrollView>

</FrameLayout>
```

### `res/layout/item_quick_pick.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="140dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="12dp"
    android:orientation="vertical">

    <FrameLayout
        android:id="@+id/flAlbum"
        android:layout_width="140dp"
        android:layout_height="140dp"
        android:background="@drawable/bg_round_12"
        android:clipToOutline="true"
        android:outlineProvider="background">

        <ImageView
            android:id="@+id/ivAlbum"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:scaleType="centerCrop"
            tools:src="@drawable/mock_zikar" />

    </FrameLayout>

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        android:fontFamily="sans-serif"
        android:maxLines="1"
        android:ellipsize="end"
        tools:text="Zikar" />

    <TextView
        android:id="@+id/tvArtist"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        android:fontFamily="sans-serif"
        android:maxLines="1"
        android:ellipsize="end"
        tools:text="Rito Riba, Saaheal" />

</LinearLayout>
```

### `MainActivity.kt`
```kotlin
package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

data class QuickPick(
    val title: String,
    val artist: String,
    val coverRes: Int
)

class QuickPickAdapter(private val items: List<QuickPick>) :
    RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    inner class QuickPickViewHolder(val binding: ItemQuickPickBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemQuickPickBinding.inflate(inflater, parent, false)
        return QuickPickViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            ivAlbum.setImageResource(item.coverRes)
            tvTitle.text = item.title
            tvArtist.text = item.artist
        }
    }

    override fun getItemCount(): Int = items.size
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_dark)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupQuickPicks()
    }

    private fun setupQuickPicks() {
        val mockData = listOf(
            QuickPick(
                title = "Jind Mahi (Rem...",
                artist = "Mastane, Raagin...",
                coverRes = R.drawable.mock_jind
            ),
            QuickPick(
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                coverRes = R.drawable.mock_zikar
            ),
            QuickPick(
                title = "Mangda W...",
                artist = "Talwiinder, Ki...",
                coverRes = R.drawable.mock_mangda
            ),
            QuickPick(
                title = "Dil Nu",
                artist = "AP Dhillon, Gur...",
                coverRes = R.drawable.mock_attach
            )
        )

        binding.rvQuickPicks.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(mockData)
            isNestedScrollingEnabled = false
            setHasFixedSize(true)
        }
    }
}
```