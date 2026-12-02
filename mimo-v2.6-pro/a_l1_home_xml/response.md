以下是完整可运行的实现，包名按 `com.example.pixelmusic` 处理，可直接放入项目预览。

## res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?><
resources>
    <color name="bg_cream">#F8F4EA</color>
    <color name="logo_pill">#EEF2BE</color>
    <color name="logo_pill_stroke">#DDE39F</color>
    <color name="text_primary">#151515</color>
    <color name="text_secondary">#8A8878</color>
    <color name="icon_soft_bg">#F3E9B5</color>
    <color name="white">#FFFFFF</color>
    <color name="circle_light">#EDEDED</color>
    <color name="mint">#C9F2D6</color>
    <color name="mint_icon">#0E2B19</color>
    <color name="daily_start">#727E20</color>
    <color name="daily_end">#39410A</color>
    <color name="daily_sub">#D8DFB8</color>
    <color name="nav_bg">#141414</color>
    <color name="nav_icon_inactive">#939393</color>
</resources>
```

## res/drawable/bg_logo_pill.xml

```xml
<?xml version="1.0" encoding="utf-8"?><
shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/logo_pill" />
    <corners android:radius="22dp" />
    <stroke
        android:width="1dp"
        android:color="@color/logo_pill_stroke" />
</shape>
```

## res/drawable/bg_circle_soft.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/icon_soft_bg" />
</shape>
```

## res/drawable/bg_circle_white.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white" />
</shape>
```

## res/drawable/bg_circle_light.xml

```xml
<?xml version="1.0" encoding="utf-8"?><
shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/circle_light" />
</shape>
```

## res/drawable/bg_circle_mint.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint" />
</shape>
```

## res/drawable/bg_daily_mix.xml

```xml
<?xml version="1.0" encoding="utf-8"?><
shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:endColor="@color/daily_end"
        android:startColor="@color/daily_start"
        android:type="linear" />
    <corners android:radius="22dp" /></
shape>
```

## res/drawable/bg_bottom_nav.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/nav_bg" />
    <corners android:radius="30dp" />
</shape>
```

## res/drawable/bg_home_pill.xml

```xml
<?xml version="1.0" encoding="utf-8"?><
shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="22dp" /></
shape>
```

## res/drawable/bg_pick_1.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#B98134"
        android:startColor="#E9C87E" />
    <corners android:radius="20dp" />
</shape>
```

## res/drawable/bg_pick_2.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#7C1B18"
        android:startColor="#C93A32" />
    <corners android:radius="20dp" />
</shape>
```

## res/drawable/bg_pick_3.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#101010"
        android:startColor="#3A3A3A" />
    <corners android:radius="20dp" />
</shape>
```

## res/drawable/bg_pick_4.xml

```xml
<?xml version="1.0" encoding="utf-8"?><
shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#2E3654"
        android:startColor="#6C7BA8" />
    <corners android:radius="20dp" /></
shape>
```

## res/drawable/bg_cover_1.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#8F8F8F"
        android:startColor="#E4E4E4" />
    <corners android:radius="14dp" />
</shape>
```

## res/drawable/bg_cover_2.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#0C0C0C"
        android:startColor="#3A3A3A" />
    <corners android:radius="14dp" />
</shape>
```

## res/drawable/bg_cover_3.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#3A100A"
        android:startColor="#8C3A2A" />
    <corners android:radius="14dp" />
</shape>
```

## res/drawable/bg_cover_4.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#1B3A2C"
        android:startColor="#4F8F6B" />
    <corners android:radius="14dp" />
</shape>
```

## res/drawable/bg_photo_a.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#6E1610"
        android:startColor="#C0392B" />
    <corners android:radius="10dp" /></
shape>
```

## res/drawable/bg_photo_b.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="#17305A"
        android:startColor="#2E5FA3" />
    <corners android:radius="10dp" />
</shape>
```

## res/drawable/ic_vinyl.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1F1F1F"
        android:pathData="M3,12 a9,9 0 1,0 18,0 a9,9 0 1,0 -18,0 z" />
    <path
        android:fillColor="#B7EE8A"
        android:pathData="M8.8,12 a3.2,3.2 0 1,0 6.4,0 a3.2,3.2 0 1,0 -6.4,0 z" />
    <path
        android:fillColor="#1F1F1F"
        android:pathData="M11.2,12 a0.8,0.8 0 1,0 1.6,0 a0.8,0.8 0 1,0 -1.6,0 z" /></
vector>
```

## res/drawable/ic_lightbulb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1E1E1E"
        android:pathData="M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9v1zM12,2C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74C19,5.14 15.86,2 12,2z" />
</vector>
```

## res/drawable/ic_settings.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1E1E1E"
        android:pathData="M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94 0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.49,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6s3.6,1.62 3.6,3.6S13.98,15.6 12,15.6z" />
</vector>
```

## res/drawable/ic_arrow_forward.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1E1E1E"
        android:pathData="M12,4l-1.41,1.41L16.17,11H4v2h12.17l-5.58,5.59L12,20l8,-8z" />
</vector>
```

## res/drawable/ic_more_vert.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1E1E1E"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" /></
vector>
```

## res/drawable/ic_shuffle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#0E2B19"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

## res/drawable/ic_pizza.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#F5B942"
        android:pathData="M12,3 L21,20 L3,20 Z" />
    <path
        android:fillColor="#DE9B2F"
        android:pathData="M3,20 L21,20 L19.6,17.4 L4.4,17.4 Z" />
    <path
        android:fillColor="#D9694C"
        android:pathData="M10.5,10 a1.5,1.5 0 1,0 3,0 a1.5,1.5 0 1,0 -3,0 z" />
    <path
        android:fillColor="#D9694C"
        android:pathData="M7.8,15 a1.5,1.5 0 1,0 3,0 a1.5,1.5 0 1,0 -3,0 z" />
    <path
        android:fillColor="#D9694C"
        android:pathData="M13.2,15 a1.5,1.5 0 1,0 3,0 a1.5,1.5 0 1,0 -3,0 z" />
</vector>
```

## res/drawable/ic_cassette.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="80dp"
    android:height="54dp"
    android:viewportWidth="76"
    android:viewportHeight="50">
    <path
        android:fillColor="#F1EBD7"
        android:pathData="M8,4 h60 a5,5 0 0 1 5,5 v32 a5,5 0 0 1 -5,5 h-60 a5,5 0 0 1 -5,-5 v-32 a5,5 0 0 1 5,-5 z"
        android:strokeColor="#1E1E1E"
        android:strokeWidth="2" />
    <path
        android:fillColor="#1E1E1E"
        android:pathData="M20,20 a6,6 0 1,0 12,0 a6,6 0 1,0 -12,0 z" />
    <path
        android:fillColor="#1E1E1E"
        android:pathData="M44,20 a6,6 0 1,0 12,0 a6,6 0 1,0 -12,0 z" />
    <path
        android:fillColor="#F1EBD7"
        android:pathData="M24,20 a2,2 0 1,0 4,0 a2,2 0 1,0 -4,0 z" />
    <path
        android:fillColor="#F1EBD7"
        android:pathData="M48,20 a2,2 0 1,0 4,0 a2,2 0 1,0 -4,0 z" />
    <path
        android:fillColor="#1E1E1E"
        android:pathData="M14,36 h48 v3 h-48 z" />
</vector>
```

## res/drawable/ic_home.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#111111"
        android:pathData="M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z" /></
vector>
```

## res/drawable/ic_search.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#939393"
        android:pathData="M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5zM9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z" />
</vector>
```

## res/drawable/ic_library.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#939393"
        android:pathData="M4,6H2v14c0,1.1 0.9,2 2,2h14v-2H4V6zM20,2H8C6.9,2 6,2.9 6,4v12c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V4C22,2.9 21.1,2 20,2zM18,7h-3v5.5c0,1.38 -1.12,2.5 -2.5,2.5S10,13.88 10,12.5s1.12,-2.5 2.5,-2.5c0.57,0 1.08,0.19 1.5,0.51V5h4V7z" />
</vector>
```

## res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_cream"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:paddingBottom="96dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingTop="12dp"
            android:paddingBottom="24dp">

            <LinearLayout
                android:id="@+id/topBar"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="8dp"
                android:layout_marginEnd="20dp"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_logo_pill"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingStart="12dp"
                    android:paddingEnd="16dp">

                    <ImageView
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:contentDescription="PixelMusic"
                        android:src="@drawable/ic_vinyl" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:text="PixelMusic"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <Space
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:layout_weight="1" />

                <ImageView
                    android:id="@+id/btnIdeas"
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_circle_soft"
                    android:contentDescription="Ideas"
                    android:padding="10dp"
                    android:src="@drawable/ic_lightbulb" />

                <ImageView
                    android:id="@+id/btnSettings"
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:layout_marginStart="8dp"
                    android:background="@drawable/bg_circle_white"
                    android:contentDescription="Settings"
                    android:elevation="2dp"
                    android:padding="10dp"
                    android:src="@drawable/ic_settings" />
            </LinearLayout>

            <TextView
                android:id="@+id/tvGreeting"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="26dp"
                android:drawableEnd="@drawable/ic_pizza"
                android:drawablePadding="6dp"
                android:text="Glad to see you, Yo! ANSHU."
                android:textColor="@color/text_primary"
                android:textSize="22sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/topBar" />

            <TextView
                android:id="@+id/tvQuickPicks"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="28dp"
                android:layout_marginEnd="12dp"
                android:text="Quick Picks"
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toStartOf="@id/btnQuickArrow"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvGreeting" />

            <ImageView
                android:id="@+id/btnQuickArrow"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:layout_marginEnd="20dp"
                android:background="@drawable/bg_circle_light"
                android:contentDescription="See all"
                android:padding="10dp"
                android:src="@drawable/ic_arrow_forward"
                app:layout_constraintBottom_toBottomOf="@id/tvQuickPicks"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvQuickPicks" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvQuickPicks"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:clipToPadding="false"
                android:orientation="horizontal"
                android:paddingStart="20dp"
                android:paddingEnd="20dp"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvQuickPicks"
                tools:itemCount="3"
                tools:listitem="@layout/item_quick_pick" />

            <TextView
                android:id="@+id/tvYourMix"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="34dp"
                android:fontFamily="sans-serif-condensed"
                android:includeFontPadding="false"
                android:lineSpacingMultiplier="0.92"
                android:text="Your\nMix"
                android:textColor="@color/text_primary"
                android:textSize="44sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toStartOf="@id/fabShuffle"
                app:layout_constraintHorizontal_bias="0"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rvQuickPicks" />

            <ImageView
                android:id="@+id/fabShuffle"
                android:layout_width="92dp"
                android:layout_height="92dp"
                android:layout_marginEnd="20dp"
                android:background="@drawable/bg_circle_mint"
                android:contentDescription="Shuffle mix"
                android:elevation="8dp"
                android:padding="28dp"
                android:src="@drawable/ic_shuffle"
                app:layout_constraintBottom_toBottomOf="@id/tvYourMix"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvYourMix" />

            <TextView
                android:id="@+id/tvMixSubtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="12dp"
                android:text="Today's Mix for you"
                android:textColor="@color/text_secondary"
                android:textSize="15sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvYourMix" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/dailyMixBanner"
                android:layout_width="0dp"
                android:layout_height="108dp"
                android:layout_marginStart="20dp"
                android:layout_marginTop="26dp"
                android:layout_marginEnd="20dp"
                android:background="@drawable/bg_daily_mix"
                android:paddingStart="20dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvMixSubtitle">

                <TextView
                    android:id="@+id/tvDailyMix"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="22dp"
                    android:letterSpacing="0.08"
                    android:text="DAILY MIX"
                    android:textColor="@color/white"
                    android:textSize="19sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvDailyMixSub"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:text="Based on History"
                    android:textColor="@color/daily_sub"
                    android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvDailyMix" />

                <FrameLayout
                    android:layout_width="126dp"
                    android:layout_height="96dp"
                    android:layout_marginEnd="10dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:layout_width="52dp"
                        android:layout_height="64dp"
                        android:layout_gravity="bottom|start"
                        android:layout_marginStart="4dp"
                        android:layout_marginBottom="4dp"
                        android:background="@drawable/bg_photo_a"
                        android:contentDescription="Sticker" />

                    <ImageView
                        android:layout_width="44dp"
                        android:layout_height="56dp"
                        android:layout_gravity="bottom|center_horizontal"
                        android:layout_marginStart="28dp"
                        android:background="@drawable/bg_photo_b"
                        android:contentDescription="Sticker" />

                    <ImageView
                        android:layout_width="80dp"
                        android:layout_height="54dp"
                        android:layout_gravity="top|end"
                        android:contentDescription="Cassette"
                        android:src="@drawable/ic_cassette" />
                </FrameLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvSongs"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:nestedScrollingEnabled="false"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/dailyMixBanner"
                tools:itemCount="3"
                tools:listitem="@layout/item_song" />
        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>

    <LinearLayout
        android:id="@+id/bottomNav"
        android:layout_width="0dp"
        android:layout_height="64dp"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="12dp"
        android:layout_marginBottom="10dp"
        android:background="@drawable/bg_bottom_nav"
        android:elevation="12dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="10dp"
        android:paddingEnd="20dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent">

        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="44dp"
            android:background="@drawable/bg_home_pill"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingStart="16dp"
            android:paddingEnd="16dp">

            <ImageView
                android:layout_width="20dp"
                android:layout_height="20dp"
                android:contentDescription="Home"
                android:src="@drawable/ic_home" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="6dp"
                android:text="Home"
                android:textColor="@color/text_primary"
                android:textSize="14sp"
                android:textStyle="bold" />
        </LinearLayout>

        <Space
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:layout_weight="1" />

        <ImageView
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:layout_marginEnd="22dp"
            android:contentDescription="Search"
            android:src="@drawable/ic_search" />

        <ImageView
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:contentDescription="Library"
            android:src="@drawable/ic_library" />
    </LinearLayout>
</androidx.constraintlayout.widget.ConstraintLayout>
```

## res/layout/item_quick_pick.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_marginEnd="14dp"
    android:orientation="vertical">

    <ImageView
        android:id="@+id/ivCover"
        android:layout_width="148dp"
        android:layout_height="148dp"
        android:background="@drawable/bg_pick_1"
        android:contentDescription="Cover" />

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="148dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        tools:text="Jind Mahi (Remix)" />

    <TextView
        android:id="@+id/tvArtist"
        android:layout_width="148dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="13sp"
        tools:text="Mastane, Raaginder" /></
LinearLayout>
```

## res/layout/item_song.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:paddingStart="20dp"
    android:paddingTop="8dp"
    android:paddingEnd="20dp"
    android:paddingBottom="8dp">

    <ImageView
        android:id="@+id/ivCover"
        android:layout_width="56dp"
        android:layout_height="56dp"
        android:background="@drawable/bg_cover_1"
        android:contentDescription="Cover"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="14dp"
        android:layout_marginTop="6dp"
        android:layout_marginEnd="12dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="16sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toEndOf="@id/ivCover"
        app:layout_constraintTop_toTopOf="@id/ivCover"
        tools:text="Attach" />

    <TextView
        android:id="@+id/tvArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="13sp"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toStartOf="@id/tvTitle"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        tools:text="Sidhu Moose Wala, Steel Banglez" />

    <ImageView
        android:id="@+id/btnMore"
        android:layout_width="36dp"
        android:layout_height="36dp"
        android:background="@drawable/bg_circle_light"
        android:contentDescription="More"
        android:padding="9dp"
        android:src="@drawable/ic_more_vert"
        app:layout_constraintBottom_toBottomOf="@id/ivCover"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/ivCover" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

## MainActivity.kt

```kotlin
package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemSongBinding

data class QuickPick(val coverRes: Int, val title: String, val artist: String)

data class Song(val coverRes: Int, val title: String, val artist: String)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvQuickPicks.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvQuickPicks.adapter = QuickPickAdapter(mockQuickPicks())

        binding.rvSongs.layoutManager = LinearLayoutManager(this)
        binding.rvSongs.adapter = SongAdapter(mockSongs())
        binding.rvSongs.isNestedScrollingEnabled = false
    }

    private fun mockQuickPicks(): List<QuickPick> = listOf(
        QuickPick(R.drawable.bg_pick_1, "Jind Mahi (Remix)", "Mastane, Raaginder, A..."),
        QuickPick(R.drawable.bg_pick_2, "Zikar", "Rito Riba, Saahael"),
        QuickPick(R.drawable.bg_pick_3, "Mangda Written", "Talwinder, Kida"),
        QuickPick(R.drawable.bg_pick_4, "Sheesha", "Harnoor, Saga")
    )

    private fun mockSongs(): List<Song> = listOf(
        Song(R.drawable.bg_cover_1, "Attach", "Sidhu Moose Wala, Steel Banglez"),
        Song(R.drawable.bg_cover_2, "295", "Sidhu Moose Wala"),
        Song(R.drawable.bg_cover_3, "G-Shit", "Sidhu Moose Wala"),
        Song(R.drawable.bg_cover_4, "Love Sick", "Talwinder, Kida")
    )

    private inner class QuickPickAdapter(
        private val items: List<QuickPick>
    ) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

        inner class QuickPickViewHolder(
            val itemBinding: ItemQuickPickBinding
        ) : RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
            val itemBinding = ItemQuickPickBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return QuickPickViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
            val item = items[position]
            holder.itemBinding.ivCover.setBackgroundResource(item.coverRes)
            holder.itemBinding.tvTitle.text = item.title
            holder.itemBinding.tvArtist.text = item.artist
        }

        override fun getItemCount(): Int = items.size
    }

    private inner class SongAdapter(
        private val items: List<Song>
    ) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

        inner class SongViewHolder(
            val itemBinding: ItemSongBinding
        ) : RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
            val itemBinding = ItemSongBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return SongViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
            val item = items[position]
            holder.itemBinding.ivCover.setBackgroundResource(item.coverRes)
            holder.itemBinding.tvTitle.text = item.title
            holder.itemBinding.tvArtist.text = item.artist
        }

        override fun getItemCount(): Int = items.size
    }
}
```

说明：种子数据覆盖了请求的全部文件；封面使用渐变 drawable 代替真实图片，接入真实数据时把 `ImageView` 换成 Glide 加载即可。