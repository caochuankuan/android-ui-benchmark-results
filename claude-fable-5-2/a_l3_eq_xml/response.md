我会严格还原这个音乐均衡器页面的 UI。让我分析设计图后逐个文件输出完整代码。

## res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_primary">#F5F3F7</color>
    <color name="purple_primary">#7B4FA0</color>
    <color name="purple_dark">#6B3F90</color>
    <color name="purple_light">#9B6FB0</color>
    <color name="text_primary">#2D2D2D</color>
    <color name="text_secondary">#666666</color>
    <color name="slider_bg">#E8E4EC</color>
    <color name="white">#FFFFFF</color>
    <color name="gray_switch">#C4C4C4</color>
    <color name="circle_bg">#F0EDF3</color>
</resources>
```

## res/drawable/bg_genre_selected.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_primary" />
    <corners android:radius="20dp" />
</shape>
```

## res/drawable/bg_genre_normal.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@android:color/transparent" />
    <corners android:radius="20dp" />
</shape>
```

## res/drawable/bg_preset_label.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/circle_bg" />
    <corners android:radius="16dp" />
</shape>
```

## res/drawable/bg_slider_track.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/slider_bg" />
    <corners android:radius="40dp" />
</shape>
```

## res/drawable/bg_slider_progress.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/purple_light"
        android:endColor="@color/purple_primary" />
    <corners android:radius="40dp" />
</shape>
```

## res/drawable/bg_slider_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/white" />
            <size
                android:width="24dp"
                android:height="24dp" />
        </shape>
    </item>
</layer-list>
```

## res/drawable/bg_power_button.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
</shape>
```

## res/drawable/bg_circle_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/circle_bg" />
</shape>
```

## res/drawable/ic_back.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M15.41,7.41L14,6l-6,6 6,6 1.41,-1.41L10.83,12z" />
</vector>
```

## res/drawable/ic_waveform.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M4,12 L4,18 M8,8 L8,16 M12,4 L12,20 M16,8 L16,16 M20,12 L20,18"
        android:strokeWidth="2"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round" />
</vector>
```

## res/drawable/ic_power.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/white"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:pathData="M12,2 L12,12 M9,5 Q6,8 6,12 Q6,16 9,19 Q12,22 15,19 Q18,16 18,12 Q18,8 15,5" />
</vector>
```

## res/drawable/selector_switch_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white" />
    <size
        android:width="20dp"
        android:height="20dp" />
</shape>
```

## res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_primary"
    android:fillViewport="true"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingBottom="24dp">

        <ImageView
            android:id="@+id/ivBack"
            android:layout_width="48dp"
            android:layout_height="48dp"
            android:padding="12dp"
            android:src="@drawable/ic_back"
            android:contentDescription="Back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            android:layout_marginStart="8dp"
            android:layout_marginTop="8dp" />

        <TextView
            android:id="@+id/tvTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Equalizer"
            android:textSize="20sp"
            android:textColor="@color/text_primary"
            android:textStyle="bold"
            app:layout_constraintStart_toEndOf="@id/ivBack"
            app:layout_constraintTop_toTopOf="@id/ivBack"
            app:layout_constraintBottom_toBottomOf="@id/ivBack"
            android:layout_marginStart="8dp" />

        <ImageView
            android:id="@+id/ivWaveform"
            android:layout_width="48dp"
            android:layout_height="48dp"
            android:padding="12dp"
            android:src="@drawable/ic_waveform"
            android:contentDescription="Waveform"
            app:layout_constraintEnd_toStartOf="@id/ivPower"
            app:layout_constraintTop_toTopOf="@id/ivBack"
            app:layout_constraintBottom_toBottomOf="@id/ivBack"
            android:layout_marginEnd="8dp" />

        <FrameLayout
            android:id="@+id/ivPower"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="@drawable/bg_power_button"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/ivBack"
            app:layout_constraintBottom_toBottomOf="@id/ivBack"
            android:layout_marginEnd="16dp">

            <ImageView
                android:layout_width="20dp"
                android:layout_height="20dp"
                android:layout_gravity="center"
                android:src="@drawable/ic_power"
                android:contentDescription="Power" />
        </FrameLayout>

        <HorizontalScrollView
            android:id="@+id/hsvGenres"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:scrollbars="none"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/ivBack"
            android:layout_marginTop="16dp"
            android:paddingStart="16dp"
            android:paddingEnd="16dp">

            <LinearLayout
                android:id="@+id/llGenres"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/tvFlat"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="FLAT"
                    android:textSize="14sp"
                    android:textColor="@color/text_secondary"
                    android:paddingStart="20dp"
                    android:paddingEnd="20dp"
                    android:paddingTop="10dp"
                    android:paddingBottom="10dp"
                    android:background="@drawable/bg_genre_normal"
                    android:layout_marginEnd="12dp" />

                <TextView
                    android:id="@+id/tvRock"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="ROCK"
                    android:textSize="14sp"
                    android:textColor="@color/text_secondary"
                    android:paddingStart="20dp"
                    android:paddingEnd="20dp"
                    android:paddingTop="10dp"
                    android:paddingBottom="10dp"
                    android:background="@drawable/bg_genre_normal"
                    android:layout_marginEnd="12dp" />

                <TextView
                    android:id="@+id/tvPop"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="POP"
                    android:textSize="14sp"
                    android:textColor="@color/white"
                    android:paddingStart="20dp"
                    android:paddingEnd="20dp"
                    android:paddingTop="10dp"
                    android:paddingBottom="10dp"
                    android:background="@drawable/bg_genre_selected"
                    android:layout_marginEnd="12dp" />

                <TextView
                    android:id="@+id/tvHipHop"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="HIP HOP"
                    android:textSize="14sp"
                    android:textColor="@color/text_secondary"
                    android:paddingStart="20dp"
                    android:paddingEnd="20dp"
                    android:paddingTop="10dp"
                    android:paddingBottom="10dp"
                    android:background="@drawable/bg_genre_normal"
                    android:layout_marginEnd="12dp" />

                <TextView
                    android:id="@+id/tvJazz"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="JAZZ"
                    android:textSize="14sp"
                    android:textColor="@color/text_secondary"
                    android:paddingStart="20dp"
                    android:paddingEnd="20dp"
                    android:paddingTop="10dp"
                    android:paddingBottom="10dp"
                    android:background="@drawable/bg_genre_normal" />

            </LinearLayout>
        </HorizontalScrollView>

        <TextView
            android:id="@+id/tvPresetLabel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="POP"
            android:textSize="13sp"
            android:textColor="@color/text_primary"
            android:paddingStart="16dp"
            android:paddingEnd="16dp"
            android:paddingTop="6dp"
            android:paddingBottom="6dp"
            android:background="@drawable/bg_preset_label"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/hsvGenres"
            android:layout_marginTop="20dp" />

        <LinearLayout
            android:id="@+id/llSliders"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center"
            android:paddingStart="24dp"
            android:paddingEnd="24dp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvPresetLabel"
            android:layout_marginTop="24dp">

            <include
                layout="@layout/item_slider"
                android:id="@+id/slider1"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />

            <include
                layout="@layout/item_slider"
                android:id="@+id/slider2"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />

            <include
                layout="@layout/item_slider"
                android:id="@+id/slider3"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />

            <include
                layout="@layout/item_slider"
                android:id="@+id/slider4"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />

            <include
                layout="@layout/item_slider"
                android:id="@+id/slider5"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />

        </LinearLayout>

        <View
            android:id="@+id/vDot"
            android:layout_width="6dp"
            android:layout_height="6dp"
            android:background="@drawable/bg_power_button"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/llSliders"
            android:layout_marginTop="20dp" />

        <LinearLayout
            android:id="@+id/llEffects"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center"
            android:paddingStart="16dp"
            android:paddingEnd="16dp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/vDot"
            android:layout_marginTop="24dp">

            <include
                layout="@layout/item_effect"
                android:id="@+id/effectBass"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:layout_marginEnd="8dp" />

            <include
                layout="@layout/item_effect"
                android:id="@+id/effectVirtualizer"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:layout_marginStart="4dp"
                android:layout_marginEnd="4dp" />

            <include
                layout="@layout/item_effect"
                android:id="@+id/effectLoudness"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:layout_marginStart="8dp" />

        </LinearLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>

</ScrollView>
```

## res/layout/item_slider.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content">

    <TextView
        android:id="@+id/tvGain"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="+2"
        android:textSize="12sp"
        android:textColor="@color/text_secondary"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <FrameLayout
        android:id="@+id/flSliderContainer"
        android:layout_width="40dp"
        android:layout_height="200dp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvGain"
        android:layout_marginTop="8dp">

        <View
            android:id="@+id/vTrack"
            android:layout_width="20dp"
            android:layout_height="match_parent"
            android:layout_gravity="center_horizontal"
            android:background="@drawable/bg_slider_track" />

        <View
            android:id="@+id/vProgress"
            android:layout_width="20dp"
            android:layout_height="120dp"
            android:layout_gravity="center_horizontal|bottom"
            android:background="@drawable/bg_slider_progress" />

        <View
            android:id="@+id/vThumb"
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:layout_gravity="center_horizontal"
            android:layout_marginTop="80dp"
            android:background="@drawable/bg_slider_thumb" />

    </FrameLayout>

    <TextView
        android:id="@+id/tvFrequency"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="62Hz"
        android:textSize="11sp"
        android:textColor="@color/text_secondary"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/flSliderContainer"
        android:layout_marginTop="8dp" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

## res/layout/item_effect.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content">

    <FrameLayout
        android:id="@+id/flCircle"
        andr