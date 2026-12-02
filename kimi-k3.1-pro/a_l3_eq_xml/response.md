### app/src/main/res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="screen_top">#F1E5EF</color>
    <color name="screen_middle">#F7F1F7</color>
    <color name="screen_bottom">#FFFFFF</color>

    <color name="title_black">#1D181D</color>
    <color name="icon_dark">#2B242B</color>
    <color name="sound_icon">#6E5B70</color>
    <color name="preset_text">#3C333C</color>

    <color name="purple_start">#95539A</color>
    <color name="purple_end">#703577</color>
    <color name="power_start">#87478C</color>
    <color name="power_end">#6F3477</color>

    <color name="main_card_top">#F8F2F8</color>
    <color name="main_card_bottom">#FBF8FB</color>
    <color name="pop_badge_bg">#ECE2ED</color>
    <color name="pop_badge_text">#5A2A60</color>

    <color name="eq_value_bg">#F5E8F7</color>
    <color name="eq_value_text">#6A476D</color>
    <color name="eq_track_top">#E8E1E8</color>
    <color name="eq_track_bottom">#E2DBE3</color>
    <color name="eq_fill_start">#8F4D94</color>
    <color name="eq_fill_center">#814087</color>
    <color name="eq_fill_end">#6E3277</color>
    <color name="eq_thumb_stroke">#E7D8E8</color>
    <color name="frequency_text">#766B72</color>

    <color name="carousel_dot_active">#7D497F</color>
    <color name="carousel_dot_inactive">#DCD4DC</color>

    <color name="effect_card">#FEFDFE</color>
    <color name="effect_card_border">#F5F0F5</color>
    <color name="effect_text">#241E25</color>
    <color name="arc_track">#EDE7ED</color>
    <color name="effect_dot_active">#8E478F</color>
    <color name="effect_dot_idle">#4A434B</color>
    <color name="wave_purple">#925196</color>

    <color name="toggle_on">#95539B</color>
    <color name="toggle_off_track">#F7F4F7</color>
    <color name="toggle_off_stroke">#CFC7CF</color>
    <color name="toggle_off_thumb">#989298</color>

    <color name="white">#FFFFFF</color>
</resources>
```

### app/src/main/res/drawable/bg_screen_gradient.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/screen_top"
        android:centerColor="@color/screen_middle"
        android:endColor="@color/screen_bottom" />
</shape>
```

### app/src/main/res/drawable/bg_power_button.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="135"
        android:startColor="@color/power_start"
        android:endColor="@color/power_end" />
</shape>
```

### app/src/main/res/drawable/bg_preset_selected.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="20dp" />
    <gradient
        android:angle="0"
        android:startColor="@color/purple_start"
        android:endColor="@color/purple_end" />
</shape>
```

### app/src/main/res/drawable/bg_main_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="22dp" />
    <gradient
        android:angle="270"
        android:startColor="@color/main_card_top"
        android:endColor="@color/main_card_bottom" />
</shape>
```

### app/src/main/res/drawable/bg_pop_badge.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/pop_badge_bg" />
    <corners android:radius="15dp" />
</shape>
```

### app/src/main/res/drawable/bg_eq_value.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/eq_value_bg" />
    <corners android:radius="14dp" />
</shape>
```

### app/src/main/res/drawable/bg_eq_track.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="16dp" />
    <gradient
        android:angle="270"
        android:startColor="@color/eq_track_top"
        android:endColor="@color/eq_track_bottom" />
</shape>
```

### app/src/main/res/drawable/bg_eq_fill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="16dp" />
    <gradient
        android:angle="270"
        android:startColor="@color/eq_fill_start"
        android:centerColor="@color/eq_fill_center"
        android:endColor="@color/eq_fill_end" />
</shape>
```

### app/src/main/res/drawable/bg_effect_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/effect_card" />
    <stroke
        android:width="1dp"
        android:color="@color/effect_card_border" />
    <corners android:radius="18dp" />
</shape>
```

### app/src/main/res/drawable/dot_carousel_active.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="6dp"
        android:height="6dp" />
    <solid android:color="@color/carousel_dot_active" />
</shape>
```

### app/src/main/res/drawable/dot_carousel_inactive.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="4dp"
        android:height="4dp" />
    <solid android:color="@color/carousel_dot_inactive" />
</shape>
```

### app/src/main/res/drawable/dot_effect_active.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="9dp"
        android:height="9dp" />
    <solid android:color="@color/effect_dot_active" />
</shape>
```

### app/src/main/res/drawable/dot_effect_idle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="9dp"
        android:height="9dp" />
    <solid android:color="@color/effect_dot_idle" />
</shape>
```

### app/src/main/res/drawable/ic_arrow_back.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z" />
</vector>
```

### app/src/main/res/drawable/ic_sound.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/sound_icon"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:pathData="M4,9 L4,15 M8,6 L8,18 M12,3 L12,21 M16,7 L16,17 M20,10 L20,14" />
</vector>
```

### app/src/main/res/drawable/ic_power.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M13,3h-2v10h2V3z M17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
```

### app/src/main/res/drawable/ic_eq_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="48"
    android:viewportHeight="48">
    <path
        android:fillColor="@color/white"
        android:strokeColor="@color/eq_thumb_stroke"
        android:strokeWidth="0.5"
        android:pathData="M24,2 L28.66,6.61 L35,4.95 L36.73,11.27 L43.05,13 L41.39,19.34 L46,24 L41.39,28.66 L43.05,35 L36.73,36.73 L35,43.05 L28.66,41.39 L24,46 L19.34,41.39 L13,43.05 L11.27,36.73 L4.95,35 L6.61,28.66 L2,24 L6.61,19.34 L4.95,13 L11.27,11.27 L13,4.95 L19.34,6.61 Z" />
</vector>
```

### app/src/main/res/drawable/ic_effect_arc.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="96dp"
    android:height="96dp"
    android:viewportWidth="100"
    android:viewportHeight="100">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/arc_track"
        android:strokeWidth="3.2"
        android:strokeLineCap="round"
        android:pathData="M18.18,81.82 A45,45 0 1 1 81.82,81.82" />
</vector>
```

### app/src/main/res/drawable/ic_wave.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="62dp"
    android:viewportWidth="16"
    android:viewportHeight="62">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/wave_purple"
        android:strokeWidth="2.2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M8,1 C2,5 2,8 8,12 C14,16 14,19 8,23 C2,27 2,30 8,34 C14,38 14,41 8,45 C2,49 2,52 8,56 C12,59 12,60 10,61" />
</vector>
```

### app/src/main/res/drawable/toggle_on.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/toggle_on" />
            <corners android:radius="10dp" />
        </shape>
    </item>
    <item
        android:left="18dp"
        android:top="2dp"
        android:right="2dp"
        android:bottom="2dp">
        <shape android:shape="oval">
            <solid android:color="@color/white" />
        </shape>
    </item>
</layer-list>
```

### app/src/main/res/drawable/toggle_off.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/toggle_off_track" />
            <stroke
                android:width="1dp"
                android:color="@color/toggle_off_stroke" />
            <corners android:radius="10dp" />
        </shape>
    </item>
    <item
        android:left="2dp"
        android:top="2dp"
        android:right="18dp"
        android:bottom="2dp">
        <shape android:shape="oval">
            <solid android:color="@color/toggle_off_thumb" />
        </shape>
    </item>
</layer-list>
```

### app/src/main/res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_screen_gradient"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/topBar"
        android:layout_width="0dp"
        android:layout_height="52dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/ivBack"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:layout_marginStart="12dp"
            android:contentDescription="Back"
            android:padding="8dp"
            android:src="@drawable/ic_arrow_back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="60dp"
            android:layout_marginTop="9dp"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:text="Equalizer"
            android:textColor="@color/title_black"
            android:textSize="20sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/ivPower"
            android:layout_width="34dp"
            android:layout_height="34dp"
            android:layout_marginTop="4dp"
            android:layout_marginEnd="12dp"
            android:background="@drawable/bg_power_button"
            android:contentDescription="Power"
            android:padding="8dp"
            android:src="@drawable/ic_power"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/ivSound"
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:layout_marginTop="9dp"
            android:layout_marginEnd="24dp"
            android:contentDescription="Sound"
            android:src="@drawable/ic_sound"
            app:layout_constraintEnd_toStartOf="@id/ivPower"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollContent"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/topBar">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingBottom="24dp">

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvPresets"
                android:layout_width="match_parent"
                android:layout_height="48dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingStart="4dp"
                android:paddingEnd="12dp"
                android:scrollbars="none"
                tools:itemCount="5"
                tools:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                tools:orientation="horizontal"
                tools:listitem="@layout/item_preset" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/equalizerCard"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_marginTop="8dp"
                android:layout_marginEnd="12dp"
                android:background="@drawable/bg_main_card">

                <TextView
                    android:id="@+id/tvPopBadge"
                    android:layout_width="wrap_content"
                    android:layout_height="30dp"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_pop_badge"
                    android:fontFamily="sans-serif"
                    android:gravity="center"
                    android:includeFontPadding="false"
                    android:minWidth="56dp"
                    android:paddingStart="14dp"
                    android:paddingEnd="14dp"
                    android:text="POP"
                    android:textColor="@color/pop_badge_text"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <LinearLayout
                    android:id="@+id/bandContainer"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:layout_marginTop="16dp"
                    android:layout_marginEnd="8dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvPopBadge">

                    <include
                        layout="@layout/item_eq_band"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1" />

                    <include
                        layout="@layout/item_eq_band"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1" />

                    <include
                        layout="@layout/item_eq_band"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1" />

                    <include
                        layout="@layout/item_eq_band"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1" />

                    <include
                        layout="@layout/item_eq_band"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/pageIndicator"
                    android:layout_width="wrap_content"
                    android:layout_height="6dp"
                    android:layout_marginTop="16dp"
                    android:layout_marginBottom="14dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/bandContainer">

                    <View
                        android:layout_width="6dp"
                        android:layout_height="6dp"
                        android:background="@drawable/dot_carousel_active" />

                    <View
                        android:layout_width="4dp"
                        android:layout_height="4dp"
                        android:layout_marginStart="4dp"
                        android:background="@drawable/dot_carousel_inactive" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvEffects"
                android:layout_width="match_parent"
                android:layout_height="180dp"
                android:layout_marginTop="16dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:scrollbars="none"
                tools:itemCount="3"
                tools:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                tools:orientation="horizontal"
                tools:listitem="@layout/item_effect" />
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### app/src/main/res/layout/item_preset.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<TextView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/tvPreset"
    android:layout_width="wrap_content"
    android:layout_height="36dp"
    android:layout_marginTop="12dp"
    android:layout_marginEnd="8dp"
    android:fontFamily="sans-serif"
    android:gravity="start|center_vertical"
    android:includeFontPadding="false"
    android:minWidth="64dp"
    android:paddingStart="8dp"
    android:paddingEnd="8dp"
    android:singleLine="true"
    android:textColor="@color/preset_text"
    android:textSize="14sp"
    tools:background="@drawable/bg_preset_selected"
    tools:gravity="center"
    tools:text="POP"
    tools:textColor="@color/white"
    tools:textStyle="bold" />
```

### app/src/main/res/layout/item_eq_band.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:gravity="center_horizontal"
    android:orientation="vertical">

    <TextView
        android:id="@+id/tvValue"
        android:layout_width="32dp"
        android:layout_height="28dp"
        android:background="@drawable/bg_eq_value"
        android:fontFamily="sans-serif"
        android:gravity="center"
        android:includeFontPadding="false"
        android:textColor="@color/eq_value_text"
        android:textSize="11sp"
        tools:text="+4" />

    <FrameLayout
        android:id="@+id/sliderContainer"
        android:layout_width="32dp"
        android:layout_height="162dp"
        android:layout_marginTop="10dp">

        <View
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:background="@drawable/bg_eq_track" />

        <View
            android:id="@+id/viewFill"
            android:layout_width="match_parent"
            android:layout_height="116dp"
            android:layout_gravity="bottom"
            android:background="@drawable/bg_eq_fill" />

        <ImageView
            android:id="@+id/ivThumb"
            android:layout_width="26dp"
            android:layout_height="26dp"
            android:layout_gravity="top|center_horizontal"
            android:layout_marginTop="46dp"
            android:contentDescription="Equalizer level"
            android:src="@drawable/ic_eq_thumb" />
    </FrameLayout>

    <TextView
        android:id="@+id/tvFrequency"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:textColor="@color/frequency_text"
        android:textSize="11sp"
        tools:text="125Hz" />
</LinearLayout>
```

### app/src/main/res/layout/item_effect.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="122dp"
    android:layout_height="180dp"
    android:layout_marginEnd="14dp"
    android:background="@drawable/bg_effect_card"
    android:gravity="center_horizontal"
    android:orientation="vertical"
    android:paddingTop="4dp"
    android:paddingBottom="12dp">

    <FrameLayout
        android:id="@+id/effectArcContainer"
        android:layout_width="104dp"
        android:layout_height="104dp">

        <ImageView
            android:id="@+id/ivArc"
            android:layout_width="96dp"
            android:layout_height="96dp"
            android:layout_gravity="top|center_horizontal"
            android:layout_marginTop="4dp"
            android:contentDescription="Effect progress"
            android:src="@drawable/ic_effect_arc" />

        <TextView
            android:id="@+id/tvPercent"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="center"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:textColor="@color/effect_text"
            android:textSize="16sp"
            android:textStyle="bold"
            tools:text="29%" />

        <View
            android:id="@+id/viewDot"
            android:layout_width="9dp"
            android:layout_height="9dp"
            android:layout_gravity="top|start"
            android:layout_marginStart="11dp"
            android:layout_marginTop="24dp"
            android:background="@drawable/dot_effect_active" />

        <ImageView
            android:id="@+id/ivWave"
            android:layout_width="16dp"
            android:layout_height="62dp"
            android:layout_gravity="top|start"
            android:layout_marginStart="8dp"
            android:layout_marginTop="24dp"
            android:contentDescription="Bass waveform"
            android:src="@drawable/ic_wave" />
    </FrameLayout>

    <ImageView
        android:id="@+id/ivToggle"
        android:layout_width="36dp"
        android:layout_height="20dp"
        android:layout_marginTop="4dp"
        android:contentDescription="Effect switch"
        android:scaleType="fitXY"
        tools:src="@drawable/toggle_on" />

    <TextView
        android:id="@+id/tvEffectName"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/effect_text"
        android:textSize="14sp"
        android:textStyle="bold"
        tools:text="Bass Boost" />
</LinearLayout>
```

### app/src/main/java/com/example/equalizer/MainActivity.kt

```kotlin
package com.example.equalizer

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemEqBandBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val bands = listOf(
        EqBand("31Hz", -1),
        EqBand("62Hz", 2),
        EqBand("125Hz", 4),
        EqBand("250Hz", 5),
        EqBand("500Hz", 5)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        window.statusBarColor = ContextCompat.getColor(this, R.color.screen_top)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupPresets()
        setupBands()
        setupEffects()

        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupPresets() {
        val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSIC")
        val presetAdapter = PresetAdapter(
            items = presets,
            selectedPosition = 2,
            onPresetClick = { preset ->
                binding.tvPopBadge.text = preset
            }
        )

        binding.rvPresets.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = presetAdapter
            itemAnimator = null
            setHasFixedSize(true)
        }
    }

    private fun setupBands() {
        val bandBindings = mutableListOf<ItemEqBandBinding>()
        for (index in 0 until binding.bandContainer.childCount) {
            bandBindings.add(
                ItemEqBandBinding.bind(binding.bandContainer.getChildAt(index))
            )
        }

        val density = resources.displayMetrics.density
        val thumbSize = 26f * density

        bands.forEachIndexed { index, band ->
            val bandBinding = bandBindings[index]
            bandBinding.tvFrequency.text = band.frequency
            bandBinding.tvValue.text = if (band.value > 0) {
                "+${band.value}"
            } else {
                band.value.toString()
            }

            bandBinding.sliderContainer.post {
                val trackHeight = bandBinding.sliderContainer.height
                if (trackHeight == 0) {
                    return@post
                }

                val fraction = ((band.value + 12f) / 24f).coerceIn(0f, 1f)
                val thumbTravel = (trackHeight - thumbSize).coerceAtLeast(0f)
                val thumbTop = ((1f - fraction) * thumbTravel).roundToInt()

                bandBinding.ivThumb.updateLayoutParams<FrameLayout.LayoutParams> {
                    topMargin = thumbTop
                }

                bandBinding.viewFill.updateLayoutParams<FrameLayout.LayoutParams> {
                    height = trackHeight - thumbTop
                }
            }
        }
    }

    private fun setupEffects() {
        val effects = mutableListOf(
            EffectState(
                title = "Bass Boost",
                percent = 29,
                enabled = true,
                showWave = true
            ),
            EffectState(
                title = "Virtualizer",
                percent = 0,
                enabled = false,
                showWave = false
            ),
            EffectState(
                title = "Loudness",
                percent = 0,
                enabled = false,
                showWave = false
            )
        )

        binding.rvEffects.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = EffectAdapter(effects)
            itemAnimator = null
            setHasFixedSize(true)
        }
    }
}

private class PresetAdapter(
    private val items: List<String>,
    private var selectedPosition: Int,
    private val onPresetClick: (String) -> Unit
) : RecyclerView.Adapter<PresetAdapter.PresetViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
        val itemBinding = ItemPresetBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PresetViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
        val isSelected = position == selectedPosition
        val density = holder.itemView.resources.displayMetrics.density
        val horizontalPadding = ((if (isSelected) 16 else 8) * density).roundToInt()

        holder.binding.tvPreset.apply {
            text = items[position]
            setPadding(horizontalPadding, 0, horizontalPadding, 0)
            gravity = if (isSelected) {
                Gravity.CENTER
            } else {
                Gravity.START or Gravity.CENTER_VERTICAL
            }
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (isSelected) R.color.white else R.color.preset_text
                )
            )
            setTypeface(
                Typeface.DEFAULT,
                if (isSelected) Typeface.BOLD else Typeface.NORMAL
            )
            background = if (isSelected) {
                ContextCompat.getDrawable(context, R.drawable.bg_preset_selected)
            } else {
                null
            }
            setOnClickListener {
                val adapterPosition = holder.bindingAdapterPosition
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    val previousPosition = selectedPosition
                    selectedPosition = adapterPosition
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                    onPresetClick(items[adapterPosition])
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    private class PresetViewHolder(
        val binding: ItemPresetBinding
    ) : RecyclerView.ViewHolder(binding.root)
}

private class EffectAdapter(
    private val items: MutableList<EffectState>
) : RecyclerView.Adapter<EffectAdapter.EffectViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectViewHolder {
        val itemBinding = ItemEffectBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EffectViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: EffectViewHolder, position: Int) {
        val effect = items[position]
        val density = holder.itemView.resources.displayMetrics.density

        holder.binding.tvEffectName.text = effect.title
        holder.binding.tvPercent.text = "${effect.percent}%"
        holder.binding.ivWave.isVisible = effect.showWave

        holder.binding.ivToggle.setImageResource(
            if (effect.enabled) R.drawable.toggle_on else R.drawable.toggle_off
        )
        holder.binding.ivToggle.contentDescription = "${effect.title} switch"

        holder.binding.viewDot.background = ContextCompat.getDrawable(
            holder.itemView.context,
            if (effect.percent > 0) {
                R.drawable.dot_effect_active
            } else {
                R.drawable.dot_effect_idle
            }
        )

        val clampedPercent = effect.percent.coerceIn(0, 100)
        val angle = Math.toRadians(135.0 + 270.0 * clampedPercent / 100.0)
        val center = 52f * density
        val radius = 43.2f * density
        val dotRadius = 4.5f * density
        val dotCenterX = center + radius * cos(angle).toFloat()
        val dotCenterY = center + radius * sin(angle).toFloat()

        holder.binding.viewDot.updateLayoutParams<FrameLayout.LayoutParams> {
            leftMargin = (dotCenterX - dotRadius).roundToInt()
            topMargin = (dotCenterY - dotRadius).roundToInt()
        }

        holder.binding.ivToggle.setOnClickListener {
            val adapterPosition = holder.bindingAdapterPosition
            if (adapterPosition != RecyclerView.NO_POSITION) {
                val currentEffect = items[adapterPosition]
                currentEffect.enabled = !currentEffect.enabled
                notifyItemChanged(adapterPosition)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    private class EffectViewHolder(
        val binding: ItemEffectBinding
    ) : RecyclerView.ViewHolder(binding.root)
}

private data class EqBand(
    val frequency: String,
    val value: Int
)

private data class EffectState(
    val title: String,
    val percent: Int,
    var enabled: Boolean,
    val showWave: Boolean
