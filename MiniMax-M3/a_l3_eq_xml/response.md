## `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="screen_background">#F8F5FA</color>
    <color name="surface">#F0EBF2</color>
    <color name="surface_soft">#F6F2F7</color>
    <color name="primary_purple">#884B91</color>
    <color name="primary_purple_dark">#783F80</color>
    <color name="primary_purple_light">#E5D7E9</color>
    <color name="text_primary">#202020</color>
    <color name="text_secondary">#FFFFFF</color>
    <color name="text_muted">#454545</color>
    <color name="white">#FFFFFF</color>
    <color name="black">#000000</color>
    <color name="divider">#D5CDD7</color>
    <color name="slider_track">#DED8E0</color>
    <color name="knob">#4C4C4C</color>
    <color name="knob_outline">#FFFFFF</color>
</resources>
```

## `res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Equalizer</string>
    <string name="equalizer_title">Equalizer</string>
    <string name="preset_flat">FLAT</string>
    <string name="preset_rock">ROCK</string>
    <string name="preset_pop">POP</string>
    <string name="preset_hip_hop">HIP HOP</string>
    <string name="preset_jazz">JAZZ</string>
    <string name="bass_boost">Bass Boost</string>
    <string name="virtualizer">Virtualizer</string>
    <string name="loudness">Loudness</string>
</resources>
```

## `res/drawable/bg_top_header.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="270"
        android:endColor="#FFFFFF"
        android:startColor="#E8DDEB" />
</shape>
```

## `res/drawable/bg_icon_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white" />
    <stroke
        android:width="1dp"
        android:color="#F0EDF1" />
</shape>
```

## `res/drawable/bg_power_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/primary_purple" />
</shape>
```

## `res/drawable/bg_preset_unselected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="14dp" />
    <solid android:color="@color/white" />
</shape>
```

## `res/drawable/bg_preset_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="14dp" />
    <solid android:color="@color/primary_purple" />
</shape>
```

## `res/drawable/bg_eq_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="16dp" />
    <solid android:color="@color/surface" />
</shape>
```

## `res/drawable/bg_eq_chip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="12dp" />
    <solid android:color="#E8DFEB" />
</shape>
```

## `res/drawable/bg_gain_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="#EADCEE" />
</shape>
```

## `res/drawable/bg_slider_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="12dp" />
    <solid android:color="@color/slider_track" />
</shape>
```

## `res/drawable/bg_slider_fill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="12dp" />
    <solid android:color="@color/primary_purple" />
</shape>
```

## `res/drawable/bg_slider_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/knob" />
</shape>
```

## `res/drawable/bg_effect_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="16dp" />
    <solid android:color="#F3EFF4" />
</shape>
```

## `res/drawable/bg_effect_toggle_off.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="14dp" />
    <solid android:color="#D9D2DA" />
    <stroke
        android:width="2dp"
        android:color="#8C858B" />
</shape>
```

## `res/drawable/bg_effect_toggle_on.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="14dp" />
    <solid android:color="@color/primary_purple" />
</shape>
```

## `res/drawable/bg_effect_knob.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white" />
</shape>
```

## `res/drawable/bg_waveform.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="1dp" />
    <solid android:color="@color/primary_purple" />
</shape>
```

## `res/drawable/ic_arrow_back.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z" />
</vector>
```

## `res/drawable/ic_equalizer.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M4,10h2v10H4zM9,4h2v16H9zM14,8h2v12h-2zM19,12h2v8h-2z" />
</vector>
```

## `res/drawable/ic_power.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M13,3h-2v10h2V3zM17.83,5.17l-1.42,1.42C17.99,8.22 19,10.12 19,12.2c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.08 1.01,-3.98 2.59,-5.61L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
```

## `res/drawable/ic_settings.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M19.43,12.98c0.04,-0.32 0.07,-0.65 0.07,-0.98s-0.02,-0.66 -0.07,-0.98l2.11,-1.65c0.19,-0.15 0.24,-0.42 0.12,-0.64l-2,-3.46c-0.12,-0.22 -0.37,-0.31 -0.6,-0.22l-2.49,1c-0.52,-0.4 -1.08,-0.73 -1.69,-0.98L14.5,2.42C14.47,2.18 14.25,2 14,2h-4c-0.25,0 -0.46,0.18 -0.5,0.42L9.12,5.07c-0.61,0.25 -1.17,0.59 -1.69,0.98l-2.49,-1c-0.23,-0.08 -0.48,0 -0.6,0.22l-2,3.46c-0.13,0.22 -0.07,0.49 0.12,0.64l2.11,1.65c-0.04,0.32 -0.08,0.65 -0.08,0.98s0.03,0.66 0.08,0.98l-2.11,1.65c-0.19,0.15 -0.24,0.42 -0.12,0.64l2,3.46c0.12,0.22 0.37,0.31 0.6,0.22l2.49,-1c0.52,0.4 1.08,0.73 1.69,0.98l0.38,2.65c0.04,0.24 0.25,0.42 0.5,0.42h4c0.25,0 0.46,-0.18 0.5,-0.42l0.38,-2.65c0.61,-0.25 1.17,-0.58 1.69,-0.98l2.49,1c0.23,0.08 0.48,0 0.6,-0.22l2,-3.46c0.12,-0.22 0.07,-0.49 -0.12,-0.64l-2.11,-1.65zM12,15.5A3.5,3.5 0,1 1,12,8a3.5,3.5 0,0 1,0,7.5z" />
</vector>
```

## `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/screen_background"
    tools:context=".MainActivity">

    <View
        android:id="@+id/headerBackground"
        android:layout_width="0dp"
        android:layout_height="82dp"
        android:background="@drawable/bg_top_header"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <ImageButton
        android:id="@+id/backButton"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginStart="15dp"
        android:layout_marginTop="10dp"
        android:background="@android:color/transparent"
        android:contentDescription="@string/app_name"
        android:padding="8dp"
        android:src="@drawable/ic_arrow_back"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/titleText"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:fontFamily="sans"
        android:text="@string/equalizer_title"
        android:textColor="@color/text_primary"
        android:textSize="20sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/backButton"
        app:layout_constraintStart_toEndOf="@id/backButton"
        app:layout_constraintTop_toTopOf="@id/backButton" />

    <ImageButton
        android:id="@+id/equalizerButton"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginTop="10dp"
        android:layout_marginEnd="18dp"
        android:background="@android:color/transparent"
        android:contentDescription="@string/equalizer_title"
        android:padding="8dp"
        android:src="@drawable/ic_equalizer"
        app:layout_constraintEnd_toStartOf="@id/powerButton"
        app:layout_constraintTop_toTopOf="parent" />

    <ImageButton
        android:id="@+id/powerButton"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginTop="10dp"
        android:layout_marginEnd="14dp"
        android:background="@drawable/bg_power_button"
        android:contentDescription="@string/app_name"
        android:padding="8dp"
        android:src="@drawable/ic_power"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <HorizontalScrollView
        android:id="@+id/presetScroll"
        android:layout_width="0dp"
        android:layout_height="48dp"
        android:layout_marginTop="8dp"
        android:clipToPadding="false"
        android:fillViewport="false"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/headerBackground">

        <LinearLayout
            android:id="@+id/presetContainer"
            android:layout_width="wrap_content"
            android:layout_height="match_parent"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingStart="15dp"
            android:paddingEnd="15dp">

            <TextView
                android:id="@+id/presetFlat"
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:background="@drawable/bg_preset_unselected"
                android:gravity="center"
                android:minWidth="49dp"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:text="@string/preset_flat"
                android:textColor="@color/text_primary"
                android:textSize="14sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/presetRock"
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:layout_marginStart="10dp"
                android:background="@drawable/bg_preset_unselected"
                android:gravity="center"
                android:minWidth="55dp"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:text="@string/preset_rock"
                android:textColor="@color/text_primary"
                android:textSize="14sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/presetPop"
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:layout_marginStart="10dp"
                android:background="@drawable/bg_preset_selected"
                android:gravity="center"
                android:minWidth="48dp"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:text="@string/preset_pop"
                android:textColor="@color/text_secondary"
                android:textSize="14sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/presetHipHop"
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:layout_marginStart="10dp"
                android:background="@drawable/bg_preset_unselected"
                android:gravity="center"
                android:minWidth="83dp"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:text="@string/preset_hip_hop"
                android:textColor="@color/text_primary"
                android:textSize="14sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/presetJazz"
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:layout_marginStart="10dp"
                android:background="@drawable/bg_preset_unselected"
                android:gravity="center"
                android:minWidth="47dp"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:text="@string/preset_jazz"
                android:textColor="@color/text_primary"
                android:textSize="14sp"
                android:textStyle="bold" />
        </LinearLayout>
    </HorizontalScrollView>

    <ScrollView
        android:id="@+id/contentScroll"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:paddingBottom="18dp"
        android:scrollbars="none"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/presetScroll">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingStart="15dp"
            android:paddingTop="5dp"
            android:paddingEnd="15dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/equalizerCard"
                android:layout_width="0dp"
                android:layout_height="290dp"
                android:background="@drawable/bg_eq_card"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <TextView
                    android:id="@+id/equalizerPresetText"
                    android:layout_width="58dp"
                    android:layout_height="31dp"
                    android:layout_marginTop="10dp"
                    android:background="@drawable/bg_eq_chip"
                    android:gravity="center"
                    android:text="@string/preset_pop"
                    android:textColor="@color/text_primary"
                    android:textSize="14sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/band1"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/band2"
                    app:layout_constraintHorizontal_chainStyle="spread"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/equalizerPresetText">

                    <TextView
                        android:id="@+id/gain1"
                        android:layout_width="32dp"
                        android:layout_height="32dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_gain_badge"
                        android:gravity="center"
                        android:text="-1"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <View
                        android:id="@+id/track1"
                        android:layout_width="32dp"
                        android:layout_height="125dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_slider_track"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/gain1" />

                    <View
                        android:id="@+id/fill1"
                        android:layout_width="32dp"
                        android:layout_height="62dp"
                        android:background="@drawable/bg_slider_fill"
                        app:layout_constraintBottom_toBottomOf="@id/track1"
                        app:layout_constraintEnd_toEndOf="@id/track1"
                        app:layout_constraintStart_toStartOf="@id/track1" />

                    <View
                        android:id="@+id/thumb1"
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:background="@drawable/bg_effect_knob"
                        android:elevation="1dp"
                        app:layout_constraintBottom_toBottomOf="@id/fill1"
                        app:layout_constraintEnd_toEndOf="@id/fill1"
                        app:layout_constraintStart_toStartOf="@id/fill1"
                        app:layout_constraintTop_toTopOf="@id/fill1" />

                    <TextView
                        android:id="@+id/frequency1"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="9dp"
                        android:text="31Hz"
                        android:textColor="@color/text_primary"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/track1" />
                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/band2"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/band3"
                    app:layout_constraintStart_toEndOf="@id/band1"
                    app:layout_constraintTop_toBottomOf="@id/equalizerPresetText">

                    <TextView
                        android:id="@+id/gain2"
                        android:layout_width="32dp"
                        android:layout_height="32dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_gain_badge"
                        android:gravity="center"
                        android:text="+2"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <View
                        android:id="@+id/track2"
                        android:layout_width="32dp"
                        android:layout_height="125dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_slider_track"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/gain2" />

                    <View
                        android:id="@+id/fill2"
                        android:layout_width="32dp"
                        android:layout_height="69dp"
                        android:background="@drawable/bg_slider_fill"
                        app:layout_constraintBottom_toBottomOf="@id/track2"
                        app:layout_constraintEnd_toEndOf="@id/track2"
                        app:layout_constraintStart_toStartOf="@id/track2" />

                    <View
                        android:id="@+id/thumb2"
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:background="@drawable/bg_effect_knob"
                        android:elevation="1dp"
                        app:layout_constraintBottom_toBottomOf="@id/fill2"
                        app:layout_constraintEnd_toEndOf="@id/fill2"
                        app:layout_constraintStart_toStartOf="@id/fill2"
                        app:layout_constraintTop_toTopOf="@id/fill2" />

                    <TextView
                        android:id="@+id/frequency2"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="9dp"
                        android:text="62Hz"
                        android:textColor="@color/text_primary"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/track2" />
                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/band3"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/band4"
                    app:layout_constraintStart_toEndOf="@id/band2"
                    app:layout_constraintTop_toBottomOf="@id/equalizerPresetText">

                    <TextView
                        android:id="@+id/gain3"
                        android:layout_width="32dp"
                        android:layout_height="32dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_gain_badge"
                        android:gravity="center"
                        android:text="+4"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <View
                        android:id="@+id/track3"
                        android:layout_width="32dp"
                        android:layout_height="125dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_slider_track"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/gain3" />

                    <View
                        android:id="@+id/fill3"
                        android:layout_width="32dp"
                        android:layout_height="77dp"
                        android:background="@drawable/bg_slider_fill"
                        app:layout_constraintBottom_toBottomOf="@id/track3"
                        app:layout_constraintEnd_toEndOf="@id/track3"
                        app:layout_constraintStart_toStartOf="@id/track3" />

                    <View
                        android:id="@+id/thumb3"
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:background="@drawable/bg_effect_knob"
                        android:elevation="1dp"
                        app:layout_constraintBottom_toBottomOf="@id/fill3"
                        app:layout_constraintEnd_toEndOf="@id/fill3"
                        app:layout_constraintStart_toStartOf="@id/fill3"
                        app:layout_constraintTop_toTopOf="@id/fill3" />

                    <TextView
                        android:id="@+id/frequency3"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="9dp"
                        android:text="125Hz"
                        android:textColor="@color/text_primary"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/track3" />
                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/band4"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/band5"
                    app:layout_constraintStart_toEndOf="@id/band3"
                    app:layout_constraintTop_toBottomOf="@id/equalizerPresetText">

                    <TextView
                        android:id="@+id/gain4"
                        android:layout_width="32dp"
                        android:layout_height="32dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_gain_badge"
                        android:gravity="center"
                        android:text="+5"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <View
                        android:id="@+id/track4"
                        android:layout_width="32dp"
                        android:layout_height="125dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_slider_track"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/gain4" />

                    <View
                        android:id="@+id/fill4"
                        android:layout_width="32dp"
                        android:layout_height="80dp"
                        android:background="@drawable/bg_slider_fill"
                        app:layout_constraintBottom_toBottomOf="@id/track4"
                        app:layout_constraintEnd_toEndOf="@id/track4"
                        app:layout_constraintStart_toStartOf="@id/track4" />

                    <View
                        android:id="@+id/thumb4"
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:background="@drawable/bg_effect_knob"
                        android:elevation="1dp"
                        app:layout_constraintBottom_toBottomOf="@id/fill4"
                        app:layout_constraintEnd_toEndOf="@id/fill4"
                        app:layout_constraintStart_toStartOf="@id/fill4"
                        app:layout_constraintTop_toTopOf="@id/fill4" />

                    <TextView
                        android:id="@+id/frequency4"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="9dp"
                        android:text="250Hz"
                        android:textColor="@color/text_primary"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/track4" />
                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/band5"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/band4"
                    app:layout_constraintTop_toBottomOf="@id/equalizerPresetText">

                    <TextView
                        android:id="@+id/gain5"
                        android:layout_width="32dp"
                        android:layout_height="32dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_gain_badge"
                        android:gravity="center"
                        android:text="+5"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <View
                        android:id="@+id/track5"
                        android:layout_width="32dp"
                        android:layout_height="125dp"
                        android:layout_marginTop="8dp"
                        android:background="@drawable/bg_slider_track"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/gain5" />

                    <View
                        android:id="@+id/fill5"
                        android:layout_width="32dp"
                        android:layout_height="80dp"
                        android:background="@drawable/bg_slider_fill"
                        app:layout_constraintBottom_toBottomOf="@id/track5"
                        app:layout_constraintEnd_toEndOf="@id/track5"
                        app:layout_constraintStart_toStartOf="@id/track5" />

                    <View
                        android:id="@+id/thumb5"
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:background="@drawable/bg_effect_knob"
                        android:elevation="1dp"
                        app:layout_constraintBottom_toBottomOf="@id/fill5"
                        app:layout_constraintEnd_toEndOf="@id/fill5"
                        app:layout_constraintStart_toStartOf="@id/fill5"
                        app:layout_constraintTop_toTopOf="@id/fill5" />

                    <TextView
                        android:id="@+id/frequency5"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="9dp"
                        android:text="500Hz"
                        android:textColor="@color/text_primary"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/track5" />
                </androidx.constraintlayout.widget.ConstraintLayout>

                <View
                    android:id="@+id/pageIndicatorActive"
                    android:layout_width="8dp"
                    android:layout_height="8dp"
                    android:layout_marginTop="8dp"
                    android:background="@drawable/bg_gain_badge"
                    app:layout_constraintEnd_toStartOf="@id/pageIndicatorInactive"
                    app:layout_constraintHorizontal_chainStyle="packed"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/band1" />

                <View
                    android:id="@+id/pageIndicatorInactive"
                    android:layout_width="8dp"
                    android:layout_height="8dp"
                    android:layout_marginStart="5dp"
                    android:layout_marginTop="8dp"
                    android:background="@drawable/bg_slider_thumb"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/pageIndicatorActive"
                    app:layout_constraintTop_toBottomOf="@id/band1" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/bassBoostCard"
                android:layout_width="0dp"
                android:layout_height="190dp"
                android:layout_marginTop="16dp"
                android:background="@drawable/bg_effect_card"
                app:layout_constraintEnd_toStartOf="@id/virtualizerCard"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/equalizerCard">

                <View
                    android:id="@+id/bassArc"
                    android:layout_width="90dp"
                    android:layout_height="90dp