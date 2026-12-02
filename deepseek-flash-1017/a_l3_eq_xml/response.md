以下代码使用包名 `com.example.equalizer`，请确认 `app/build.gradle` 已启用 ViewBinding，并包含 `appcompat`、`constraintlayout`、`recyclerview` 依赖。

## `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="app_background">#F8F5F8</color>
    <color name="header_text">#1D101D</color>
    <color name="button_circle">#F2E8F3</color>
    <color name="power_gradient_start">#9650A1</color>
    <color name="power_gradient_end">#6C2F78</color>

    <color name="chip_selected_bg">#7A3D87</color>
    <color name="chip_unselected_bg">#FFFFFF</color>
    <color name="chip_text">#241526</color>
    <color name="chip_text_selected">#FFFFFF</color>

    <color name="equalizer_card_bg">#F3EBF4</color>
    <color name="pop_pill_bg">#E9D7EB</color>
    <color name="pop_text">#2B142C</color>
    <color name="value_badge_bg">#F2DAF1</color>
    <color name="value_text_negative">#321731</color>
    <color name="value_text_positive">#7A3D87</color>
    <color name="track_color">#E9E3EA</color>
    <color name="bar_fill">#7C3E88</color>
    <color name="dot_active">#7B3F87</color>
    <color name="dot_inactive">#D9CFD9</color>

    <color name="effect_card_bg">#F4EEF5</color>
    <color name="ring_track">#E3DDE4</color>
    <color name="ring_progress">#7C3E88</color>
    <color name="effect_primary_text">#2C182E</color>
    <color name="effect_title_text">#211324</color>
    <color name="effect_dot">#5E3C61</color>

    <color name="switch_off_track">#D8D0D9</color>
    <color name="switch_on_track">#7A3D87</color>
    <color name="switch_off_thumb">#C7BCC8</color>
    <color name="switch_on_thumb">#FFFFFF</color>
</resources>
```

## `res/drawable/bg_circle_lavender.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/button_circle" />
    <corners android:radius="100dp" />
</shape>
```

## `res/drawable/bg_power_button.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="315"
        android:endColor="@color/power_gradient_end"
        android:startColor="@color/power_gradient_start" />
</shape>
```

## `res/drawable/ic_back.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1D101D"
        android:pathData="M20,11H7.83l4.58,-4.59L11,5l-7,7l7,7l1.41,-1.41L7.83,13H20V11z" />
</vector>
```

## `res/drawable/ic_volume.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1D101D"
        android:pathData="M3,9v6h4l5,5V4L7,9H3zM16.5,12c0,-1.77 -1.02,-3.29 -2.5,-4.03v8.05c1.48,-0.73 2.5,-2.25 2.5,-4.02zM14,3.23v2.06c2.89,0.86 5,3.54 5,6.71s-2.11,5.85 -5,6.71v2.06c4.01,-0.91 7,-4.49 7,-8.77s-2.99,-7.86 -7,-8.77z" />
</vector>
```

## `res/drawable/ic_power.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M13,3h-2v10h2V3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
```

## `res/drawable/bg_chip_selector.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/chip_selected_bg" />
            <corners android:radius="20dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/chip_unselected_bg" />
            <corners android:radius="20dp" />
        </shape>
    </item>
</selector>
```

## `res/drawable/bg_equalizer_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/equalizer_card_bg" />
    <corners android:radius="26dp" />
</shape>
```

## `res/drawable/bg_pop_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/pop_pill_bg" />
    <corners android:radius="14dp" />
</shape>
```

## `res/drawable/bg_value_badge.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/value_badge_bg" />
    <corners android:radius="12dp" />
</shape>
```

## `res/drawable/bg_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/track_color" />
    <corners android:radius="14dp" />
</shape>
```

## `res/drawable/bg_bar_fill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bar_fill" />
    <corners android:radius="14dp" />
</shape>
```

## `res/drawable/ic_knob_gear.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="28"
    android:viewportHeight="28">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M14,2C16,2 17,4 18,5C20,4 22,5 22,8C24,9 24,12 22,13C24,15 23,18 20,19C20,22 17,22 15,21C14,23 11,23 9,22C7,24 4,23 4,20C1,19 1,16 3,14C1,12 2,9 5,8C5,5 8,4 10,5C11,3 12,2 14,2Z" />
    <path
        android:fillColor="#F2DAF1"
        android:pathData="M14,10.2a3.8,3.8 0,1 0,0,7.6a3.8,3.8 0,1 0,0,-7.6Z" />
</vector>
```

## `res/drawable/bg_dot_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dot_active" />
</shape>
```

## `res/drawable/bg_dot_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dot_inactive" />
</shape>
```

## `res/drawable/bg_effect_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/effect_card_bg" />
    <corners android:radius="22dp" />
</shape>
```

## `res/drawable/switch_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/switch_on_track" />
            <corners android:radius="20dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/switch_off_track" />
            <corners android:radius="20dp" />
        </shape>
    </item>
</selector>
```

## `res/drawable/switch_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="oval">
            <solid android:color="@color/switch_on_thumb" />
            <size
                android:width="20dp"
                android:height="20dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/switch_off_thumb" />
            <size
                android:width="20dp"
                android:height="20dp" />
        </shape>
    </item>
</selector>
```

## `res/drawable/bg_effect_dot.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/effect_dot" />
</shape>
```

## `res/drawable/ic_bass_wave.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="44dp"
    android:viewportWidth="18"
    android:viewportHeight="44">
    <path
        android:fillColor="#00000000"
        android:pathData="M8,2C2.5,5.5 14,10 7,14C1,17.5 14.5,23 7.5,27C2.5,30 13,35 7.5,42"
        android:strokeColor="#7C3E88"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

## `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/app_background"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="0dp"
        android:layout_height="64dp"
        android:background="@color/app_background"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/backButton"
            android:layout_width="36dp"
            android:layout_height="36dp"
            android:layout_marginStart="8dp"
            android:background="@drawable/bg_circle_lavender"
            android:contentDescription="Back"
            android:padding="10dp"
            android:src="@drawable/ic_back"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/titleText"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:fontFamily="sans-serif"
            android:includeFontPadding="false"
            android:text="Equalizer"
            android:textColor="@color/header_text"
            android:textSize="22sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toEndOf="@id/backButton"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/powerButton"
            android:layout_width="36dp"
            android:layout_height="36dp"
            android:layout_marginEnd="8dp"
            android:background="@drawable/bg_power_button"
            android:contentDescription="Power"
            android:padding="9dp"
            android:src="@drawable/ic_power"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/volumeButton"
            android:layout_width="36dp"
            android:layout_height="36dp"
            android:layout_marginEnd="7dp"
            android:background="@drawable/bg_circle_lavender"
            android:contentDescription="Volume"
            android:padding="8dp"
            android:src="@drawable/ic_volume"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/powerButton"
            app:layout_constraintTop_toTopOf="parent" />

    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingBottom="20dp">

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/presetRecyclerView"
                android:layout_width="0dp"
                android:layout_height="40dp"
                android:layout_marginTop="10dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingStart="10dp"
                android:paddingEnd="10dp"
                android:scrollbars="none"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                tools:listitem="@layout/item_preset_chip" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/equalizerCard"
                android:layout_width="0dp"
                android:layout_height="246dp"
                android:layout_marginStart="10dp"
                android:layout_marginTop="12dp"
                android:layout_marginEnd="10dp"
                android:background="@drawable/bg_equalizer_card"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/presetRecyclerView">

                <TextView
                    android:id="@+id/popLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="26dp"
                    android:layout_marginTop="10dp"
                    android:background="@drawable/bg_pop_pill"
                    android:fontFamily="sans-serif-medium"
                    android:gravity="center"
                    android:includeFontPadding="false"
                    android:paddingStart="18dp"
                    android:paddingEnd="18dp"
                    android:text="POP"
                    android:textColor="@color/pop_text"
                    android:textSize="14sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <LinearLayout
                    android:id="@+id/bandsContainer"
                    android:layout_width="0dp"
                    android:layout_height="188dp"
                    android:layout_marginStart="8dp"
                    android:layout_marginTop="4dp"
                    android:layout_marginEnd="8dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/popLabel" />

                <LinearLayout
                    android:id="@+id/dotsContainer"
                    android:layout_width="wrap_content"
                    android:layout_height="8dp"
                    android:layout_marginTop="2dp"
                    android:layout_marginBottom="7dp"
                    android:gravity="center"
                    android:orientation="horizontal"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/bandsContainer"
                    app:layout_constraintVertical_bias="1.0">

                    <View
                        android:layout_width="5dp"
                        android:layout_height="5dp"
                        android:layout_marginEnd="4dp"
                        android:background="@drawable/bg_dot_active" />

                    <View
                        android:layout_width="5dp"
                        android:layout_height="5dp"
                        android:background="@drawable/bg_dot_inactive" />

                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/effectsRecyclerView"
                android:layout_width="0dp"
                android:layout_height="192dp"
                android:layout_marginTop="24dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingStart="9dp"
                android:paddingEnd="9dp"
                android:scrollbars="none"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/equalizerCard"
                tools:listitem="@layout/item_effect" />

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

## `res/layout/item_preset_chip.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<TextView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="wrap_content"
    android:layout_height="40dp"
    android:layout_marginEnd="8dp"
    android:background="@drawable/bg_chip_selector"
    android:fontFamily="sans-serif-medium"
    android:gravity="center"
    android:includeFontPadding="false"
    android:minWidth="56dp"
    android:paddingStart="16dp"
    android:paddingEnd="16dp"
    android:textColor="@color/chip_text"
    android:textSize="14sp" />
```

## `res/layout/item_eq_band.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="188dp">

    <TextView
        android:id="@+id/valueText"
        android:layout_width="34dp"
        android:layout_height="24dp"
        android:background="@drawable/bg_value_badge"
        android:fontFamily="sans-serif-medium"
        android:gravity="center"
        android:includeFontPadding="false"
        android:text="+0"
        android:textColor="@color/value_text_positive"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <FrameLayout
        android:id="@+id/trackContainer"
        android:layout_width="28dp"
        android:layout_height="138dp"
        android:layout_marginTop="8dp"
        android:background="@drawable/bg_track"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/valueText">

        <View
            android:id="@+id/fillBar"
            android:layout_width="28dp"
            android:layout_height="60dp"
            android:layout_gravity="bottom"
            android:background="@drawable/bg_bar_fill" />

        <ImageView
            android:id="@+id/knob"
            android:layout_width="28dp"
            android:layout_height="28dp"
            android:layout_gravity="bottom|center_horizontal"
            android:layout_marginBottom="40dp"
            android:contentDescription="Equalizer knob"
            android:src="@drawable/ic_knob_gear" />

    </FrameLayout>

    <TextView
        android:id="@+id/freqText"
        android:layout_width="wrap_content"
        android:layout_height="18dp"
        android:layout_marginTop="6dp"
        android:fontFamily="sans-serif"
        android:gravity="center"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:text="31Hz"
        android:textColor="@color/effect_title_text"
        android:textSize="11sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/trackContainer" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

## `res/layout/item_effect.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="112dp"
    android:layout_height="192dp"
    android:layout_marginEnd="12dp"
    android:background="@drawable/bg_effect_card">

    <com.example.equalizer.RingProgressView
        android:id="@+id/ringProgress"
        android:layout_width="82dp"
        android:layout_height="82dp"
        android:layout_marginTop="16dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/percentText"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFamily="sans-serif-medium"
        android:includeFontPadding="false"
        android:text="0%"
        android:textColor="@color/effect_primary_text"
        android:textSize="16sp"
        app:layout_constraintBottom_toBottomOf="@id/ringProgress"
        app:layout_constraintEnd_toEndOf="@id/ringProgress"
        app:layout_constraintStart_toStartOf="@id/ringProgress"
        app:layout_constraintTop_toTopOf="@id/ringProgress" />

    <ImageView
        android:id="@+id/waveIcon"
        android:layout_width="18dp"
        android:layout_height="44dp"
        android:layout_marginStart="2dp"
        android:layout_marginTop="28dp"
        android:contentDescription="Bass wave"
        android:src="@drawable/ic_bass_wave"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <View
        android:id="@+id/effectDot"
        android:layout_width="8dp"
        android:layout_height="8dp"
        android:layout_marginStart="7dp"
        android:layout_marginTop="54dp"
        android:background="@drawable/bg_effect_dot"
        android:visibility="gone"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <androidx.appcompat.widget.SwitchCompat
        android:id="@+id/effectSwitch"
        android:layout_width="42dp"
        android:layout_height="26dp"
        android:layout_marginTop="6