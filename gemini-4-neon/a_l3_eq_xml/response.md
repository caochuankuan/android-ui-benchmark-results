以下严格按照设计图的布局结构、配色、圆角、间距及交互细节，使用 **Android XML + Kotlin (ViewBinding)** 完整还原 Equalizer 页面。

### 设计还原要点
- **色彩体系**：页面主背景 `#FAF7FC`、顶部栏 `#EFEAF2`、卡片表面 `#F3EEF6`、主色紫 `#7C4487`、数值胶囊浅粉紫 `#F2D2F7`、文字主色 `#1D1B20`。
- **交互与自定义控件**：
  - `VerticalEqSliderView`：还原竖向圆角均衡器滑块与顶部花瓣形白色指示徽标，支持上下拖拽调节（`-10` ~ `+10` dB）。
  - `WavyKnobView`：还原底部效应卡片中的 Material 3 Expressive **波浪形环形进度旋钮**（激活态紫色正弦波浪弧 + 紫色圆点，未激活态灰色圆环 + 深灰圆点），支持触摸旋转调节 `0% ~ 100%`。
  - 预设标签（`FLAT`、`ROCK`、`POP`、`HIP HOP`、`JAZZ` 等）、5 段均衡器频段（支持分页切换 31Hz–500Hz / 1kHz–16kHz）及底部音效卡片均使用 `RecyclerView` 实现，整页嵌套 `NestedScrollView` 支持滚动。

---

`app/src/main/res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_page">#FAF7FC</color>
    <color name="bg_top_bar">#EFEAF2</color>
    <color name="bg_card">#F3EEF6</color>
    <color name="bg_circle_btn">#F8F4FB</color>
    <color name="bg_chip_unselected">#FFFFFF</color>
    <color name="bg_preset_badge">#E5DCEB</color>
    <color name="bg_value_pill">#F2D2F7</color>

    <color name="purple_primary">#7C4487</color>
    <color name="purple_primary_disabled">#B89EC0</color>
    <color name="slider_track_inactive">#E6DFE9</color>
    <color name="knob_track_inactive">#DFD9E3</color>
    <color name="knob_thumb_inactive">#49454F</color>

    <color name="switch_track_off">#E6E0E9</color>
    <color name="switch_outline_off">#79747E</color>
    <color name="dot_inactive">#DDD6E1</color>

    <color name="text_primary">#1D1B20</color>
    <color name="text_secondary">#2B2330</color>
    <color name="white">#FFFFFF</color>
</resources>
```

---

`app/src/main/res/drawable/bg_circle_light.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_circle_btn" />
</shape>
```

---

`app/src/main/res/drawable/bg_circle_purple.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
</shape>
```

---

`app/src/main/res/drawable/bg_chip_unselected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_chip_unselected" />
    <corners android:radius="22dp" />
</shape>
```

---

`app/src/main/res/drawable/bg_chip_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_primary" />
    <corners android:radius="22dp" />
</shape>
```

---

`app/src/main/res/drawable/bg_card_surface.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="26dp" />
</shape>
```

---

`app/src/main/res/drawable/bg_preset_badge.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_preset_badge" />
    <corners android:radius="18dp" />
</shape>
```

---

`app/src/main/res/drawable/bg_value_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_value_pill" />
</shape>
```

---

`app/src/main/res/drawable/bg_dot_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
</shape>
```

---

`app/src/main/res/drawable/bg_dot_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dot_inactive" />
</shape>
```

---

`app/src/main/res/drawable/bg_switch_track_on.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_primary" />
    <corners android:radius="12dp" />
</shape>
```

---

`app/src/main/res/drawable/bg_switch_track_off.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/switch_track_off" />
    <stroke
        android:width="1.5dp"
        android:color="@color/switch_outline_off" />
    <corners android:radius="12dp" />
</shape>
```

---

`app/src/main/res/drawable/bg_switch_thumb_on.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white" />
</shape>
```

---

`app/src/main/res/drawable/bg_switch_thumb_off.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/switch_outline_off" />
</shape>
```

---

`app/src/main/res/drawable/ic_arrow_back.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z" />
</vector>
```

---

`app/src/main/res/drawable/ic_waveform.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M4,10.5C4.55,10.5 5,10.95 5,11.5V12.5C5,13.05 4.55,13.5 4,13.5C3.45,13.5 3,13.05 3,12.5V11.5C3,10.95 3.45,10.5 4,10.5Z" />
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M8,7.5C8.55,7.5 9,7.95 9,8.5V15.5C9,16.05 8.55,16.5 8,16.5C7.45,16.5 7,16.05 7,15.5V8.5C7,7.95 7.45,7.5 8,7.5Z" />
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M12,4.5C12.55,4.5 13,4.95 13,5.5V18.5C13,19.05 12.55,19.5 12,19.5C11.45,19.5 11,19.05 11,18.5V5.5C11,4.95 11.45,4.5 12,4.5Z" />
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M16,7.5C16.55,7.5 17,7.95 17,8.5V15.5C17,16.05 16.55,16.5 16,16.5C15.45,16.5 15,16.05 15,15.5V8.5C15,7.95 15.45,7.5 16,7.5Z" />
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M20,10.5C20.55,10.5 21,10.95 21,11.5V12.5C21,13.05 20.55,13.5 20,13.5C19.45,13.5 19,13.05 19,12.5V11.5C19,10.95 19.45,10.5 20,10.5Z" />
</vector>
```

---

`app/src/main/res/drawable/ic_power.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M13,3h-2v10h2V3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9C21,9.26 19.77,6.82 17.83,5.17z" />
</vector>
```

---

`app/src/main/res/drawable/ic_thumb_scallop.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M12,1.8C13.3,1.8 14.3,2.7 14.8,3.8C16,3.4 17.4,3.7 18.4,4.7C19.4,5.7 19.7,7.1 19.3,8.3C20.4,8.8 21.3,9.8 21.3,11.1C21.3,12.4 20.4,13.4 19.3,13.9C19.7,15.1 19.4,16.5 18.4,17.5C17.4,18.5 16,18.8 14.8,18.4C14.3,19.5 13.3,20.4 12,20.4C10.7,20.4 9.7,19.5 9.2,18.4C8,18.8 6.6,18.5 5.6,17.5C4.6,16.5 4.3,15.1 4.7,13.9C3.6,13.4 2.7,12.4 2.7,11.1C2.7,9.8 3.6,8.8 4.7,8.3C4.3,7.1 4.6,5.7 5.6,4.7C6.6,3.7 8,3.4 9.2,3.8C9.7,2.7 10.7,1.8 12,1.8Z" />
</vector>
```

---

`app/src/main/res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/rootContainer"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    tools:context=".MainActivity">

    <!-- 顶部导航栏 -->
    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/topBar"
        android:layout_width="0dp"
        android:layout_height="64dp"
        android:background="@color/bg_top_bar"
        android:paddingHorizontal="16dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageButton
            android:id="@+id/btnBack"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="@drawable/bg_circle_light"
            android:contentDescription="Back"
            android:padding="9dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_arrow_back"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:fontFamily="sans-serif-medium"
            android:text="Equalizer"
            android:textColor="@color/text_primary"
            android:textSize="22sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toEndOf="@id/btnBack"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageButton
            android:id="@+id/btnWaveform"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:layout_marginEnd="14dp"
            android:background="@drawable/bg_circle_light"
            android:contentDescription="Audio Visualizer"
            android:padding="9dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_waveform"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/btnPower"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageButton
            android:id="@+id/btnPower"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="@drawable/bg_circle_purple"
            android:contentDescription="Power Toggle"
            android:padding="9dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_power"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

    <!-- 可滚动主体内容 -->
    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:paddingBottom="20dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/topBar">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content">

            <!-- 预设标签横向列表 -->
            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvPresets"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:clipToPadding="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                android:paddingHorizontal="12dp"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                tools:itemCount="5"
                tools:listitem="@layout/item_preset_chip" />

            <!-- 均衡器主卡片 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardEqualizer"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="16dp"
                android:layout_marginTop="14dp"
                android:background="@drawable/bg_card_surface"
                android:paddingHorizontal="12dp"
                android:paddingTop="18dp"
                android:paddingBottom="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rvPresets">

                <!-- 当前预设徽标 -->
                <TextView
                    android:id="@+id/tvCurrentPreset"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_preset_badge"
                    android:fontFamily="sans-serif-medium"
                    android:paddingHorizontal="18dp"
                    android:paddingVertical="7dp"
                    android:text="POP"
                    android:textAllCaps="true"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <!-- 5段均衡器滑块列表 -->
                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/rvEqBands"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="18dp"
                    android:nestedScrollingEnabled="false"
                    android:overScrollMode="never"
                    app:layoutManager="androidx.recyclerview.widget.GridLayoutManager"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvCurrentPreset"
                    app:spanCount="5"
                    tools:itemCount="5"
                    tools:listitem="@layout/item_eq_band" />

                <!-- 分页指示器 -->
                <LinearLayout
                    android:id="@+id/pageIndicatorContainer"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:gravity="center"
                    android:orientation="horizontal"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="4dp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/rvEqBands">

                    <View
                        android:id="@+id/dotPage1"
                        android:layout_width="9dp"
                        android:layout_height="9dp"
                        android:background="@drawable/bg_dot_active" />

                    <View
                        android:id="@+id/dotPage2"
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:layout_marginStart="8dp"
                        android:background="@drawable/bg_dot_inactive" />
                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 底部音效调节卡片列表 -->
            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvEffects"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:clipToPadding="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                android:paddingHorizontal="16dp"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/cardEqualizer"
                tools:itemCount="3"
                tools:listitem="@layout/item_effect_card" />

        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

`app/src/main/res/layout/item_preset_chip.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:paddingHorizontal="4dp">

    <TextView
        android:id="@+id/tvPresetName"
        android:layout_width="wrap_content"
        android:layout_height="44dp"
        android:background="@drawable/bg_chip_unselected"
        android:fontFamily="sans-serif-medium"
        android:gravity="center"
        android:minWidth="64dp"
        android:paddingHorizontal="18dp"
        android:textAllCaps="true"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="POP" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

`app/src/main/res/layout/item_eq_band.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:paddingHorizontal="2dp">

    <TextView
        android:id="@+id/tvDbValue"
        android:layout_width="36dp"
        android:layout_height="36dp"
        android:background="@drawable/bg_value_pill"
        android:fontFamily="sans-serif-medium"
        android:gravity="center"
        android:textColor="@color/text_secondary"
        android:textSize="13sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="+4" />

    <com.example.equalizer.ui.VerticalEqSliderView
        android:id="@+id/eqSlider"
        android:layout_width="36dp"
        android:layout_height="192dp"
        android:layout_marginTop="10dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvDbValue" />

    <TextView
        android:id="@+id/tvFrequency"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:fontFamily="sans-serif"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/eqSlider"
        tools:text="125Hz" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

`app/src/main/res/layout/item_effect_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/effectCardRoot"
    android:layout_width="134dp"
    android:layout_height="206dp"
    android:layout_marginEnd="12dp"
    android:background="@drawable/bg_card_surface"
    android:paddingHorizontal="12dp"
    android:paddingTop="14dp"
    android:paddingBottom="14dp">

    <com.example.equalizer.ui.WavyKnobView
        android:id="@+id/wavyKnob"
        android:layout_width="106dp"
        android:layout_height="106dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <!-- 自定义 Material 3 风格开关，确保全机型精准还原 -->
    <FrameLayout
        android:id="@+id/switchContainer"
        android:layout_width="40dp"
        android:layout_height="24dp"
        android:layout_marginTop="12dp"
        android:background="@drawable/bg_switch_track_off"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/wavyKnob">

        <View
            android:id="@+id/switchThumb"
            android:layout_width="12dp"
            android:layout_height="12dp"
            android:layout_gravity="center_vertical|start"
            android:layout_marginStart="6dp"
            android:background="@drawable/bg_switch_thumb_off" />
    </FrameLayout>

    <TextView
        android:id="@+id/tvEffectTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="16sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/switchContainer"
        tools:text="Bass Boost" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

`app/src/main/java/com/example/equalizer/ui/VerticalEqSliderView.kt`
```kotlin
package com.example.equalizer.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.equalizer.R
import kotlin.math.roundToInt

class VerticalEqSliderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var minValue: Int = -10
    var maxValue: Int = 10

    var value: Int = 3
        set(newValue) {
            val clamped = newValue.coerceIn(minValue, maxValue)
            if (field != clamped) {
                field = clamped
                invalidate()
            }
        }

    var onValueChangedListener: ((Int) -> Unit)? = null

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.slider_track_inactive)
        style = Paint.Style.FILL
    }

    private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.FILL
    }

    private val trackRect = RectF()
    private val activeRect = RectF()
    private val thumbDrawable: Drawable? =
        ContextCompat.getDrawable(context, R.drawable.ic_thumb_scallop)

    private val thumbSizePx = (20f * resources.displayMetrics.density).roundToInt()

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        activePaint.color = ContextCompat.getColor(
            context,
            if (enabled) R.color.purple_primary else R.color.purple_primary_disabled
        )
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cornerRadius = w / 2f

        // 1. 绘制底层圆角轨道
        trackRect.set(0f, 0f, w, h)
        canvas.drawRoundRect(trackRect, cornerRadius, cornerRadius, trackPaint)

        // 2. 计算激活条高度（保留顶部胶囊最小高度以容纳白色徽标）
        val fraction = (value - minValue).toFloat() / (maxValue - minValue).toFloat()
        val minFillHeight = w
        val usableRange = (h - minFillHeight).coerceAtLeast(0f)
        val activeHeight = minFillHeight + usableRange * fraction
        val activeTop = h - activeHeight

        // 3. 绘制紫色激活填充条
        activeRect.set(0f, activeTop, w, h)
        canvas.drawRoundRect(activeRect, cornerRadius, cornerRadius, activePaint)

        // 4. 在激活条顶部圆帽内绘制白色花瓣徽标
        thumbDrawable?.let { drawable ->
            val centerX = (w / 2f).roundToInt()
            val centerY = (activeTop + cornerRadius).roundToInt()
            val half = thumbSizePx / 2
            drawable.setBounds(centerX - half, centerY - half, centerX + half, centerY + half)
            drawable.draw(canvas)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateValueFromTouch(event.y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                updateValueFromTouch(event.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    private fun updateValueFromTouch(touchY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (h <= w) return
        val topLimit = w / 2f
        val bottomLimit = h - w / 2f
        val clampedY = touchY.coerceIn(topLimit, bottomLimit)
        val fraction = 1f - ((clampedY - topLimit) / (bottomLimit - topLimit))
        val newValue = (minValue + fraction * (maxValue - minValue)).roundToInt()
        if (newValue != value) {
            value = newValue
            onValueChangedListener?.invoke(value)
        }
    }
}
```

---

`app/src/main/java/com/example/equalizer/ui/WavyKnobView.kt`
```kotlin
package com.example.equalizer.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.equalizer.R
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

class WavyKnobView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var progress: Int = 29
        set(value) {
            val clamped = value.coerceIn(0, 100)
            if (field != clamped) {
                field = clamped
                invalidate()
            }
        }

    var isActive: Boolean = true
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    var onProgressChangedListener: ((Int) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity

    private val startAngleDeg = 135f
    private val totalSweepDeg = 270f

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.knob_track_inactive)
        style = Paint.Style.STROKE
        strokeWidth = 3f * density
        strokeCap = Paint.Cap.ROUND
    }

    private val wavyArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.STROKE
        strokeWidth = 3.2f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = 19f * scaledDensity
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private val arcRect = RectF()
    private val wavyPath = Path()

    private val activeColor = ContextCompat.getColor(context, R.color.purple_primary)
    private val inactiveThumbColor = ContextCompat.getColor(context, R.color.knob_thumb_inactive)

    private val thumbRadius = 6f * density
    private val waveAmplitude = 3.2f * density
    private val waveFrequency = 16.5f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val inset = thumbRadius + waveAmplitude + 2f * density
        val radius = (min(width, height) / 2f - inset).coerceAtLeast(10f)

        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius)

        // 1. 绘制底层灰色未激活轨道弧
        val activeSweep = if (isActive) (progress / 100f) * totalSweepDeg else 0f
        canvas.drawArc(
            arcRect,
            startAngleDeg + activeSweep,
            totalSweepDeg - activeSweep,
            false,
            trackPaint
        )

        // 2. 激活且进度 > 0 时绘制 Material 3 Expressive 正弦波浪弧
        if (isActive && progress > 0) {
            wavyPath.reset()
            val steps = (activeSweep * 2f).roundToInt().coerceAtLeast(16)
            for (i in 0..steps) {
                val t = i.toFloat() / steps.toFloat()
                val angleDeg = startAngleDeg + activeSweep * t
                val angleRad = Math.toRadians(angleDeg.toDouble())
                val deltaRad = Math.toRadians((activeSweep * t).toDouble())

                // 端点处衰减振幅，使波浪平滑衔接圆点与起点
                val endFade = when {
                    t > 0.88f -> (1f - t) / 0.12f
                    t < 0.06f -> t / 0.06f
                    else -> 1f
                }
                val r = radius + waveAmplitude * endFade * sin(deltaRad * waveFrequency).toFloat()
                val x = cx + r * cos(angleRad).toFloat()
                val y = cy + r * sin(angleRad).toFloat()
                if (i == 0) {
                    wavyPath.moveTo(x, y)
                } else {
                    wavyPath.lineTo(x, y)
                }
            }
            canvas.drawPath(wavyPath, wavyArcPaint)
        }

        // 3. 绘制指示圆点
        val thumbAngleDeg = startAngleDeg + activeSweep
        val thumbAngleRad = Math.toRadians(thumbAngleDeg.toDouble())
        val thumbX = cx + radius * cos(thumbAngleRad).toFloat()
        val thumbY = cy + radius * sin(thumbAngleRad).toFloat()
        thumbPaint.color = if (isActive) activeColor else inactiveThumbColor
        canvas.drawCircle(thumbX, thumbY, thumbRadius, thumbPaint)

        // 4. 绘制中心百分比文字
        val label = "${if (isActive) progress else 0}%"
        val fontMetrics = textPaint.fontMetrics
        val textBaselineY = cy - (fontMetrics.ascent + fontMetrics.descent) / 2f
        canvas.drawText(label, cx, textBaselineY, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isActive) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateProgressFromTouch(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                updateProgressFromTouch(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    private fun updateProgressFromTouch(x: Float, y: Float) {
        val cx = width / 2f
        val cy = height / 2f
        var angleDeg = (atan2((y - cy).toDouble(), (x - cx).toDouble()) * 180.0 / PI).toFloat()
        if (angleDeg < 0f) angleDeg += 360f

        var relativeAngle = angleDeg - startAngleDeg
        if (relativeAngle < 0f) relativeAngle += 360f

        // 忽略底部 90° 缺口区域的误触，吸附至 0% 或 100%
        val clampedAngle = if (relativeAngle > totalSweepDeg) {
            if (relativeAngle > totalSweepDeg + 45f) 0f else totalSweepDeg
        } else {
            relativeAngle
        }

        val newProgress = ((clampedAngle / totalSweepDeg) * 100f).roundToInt()
        if (newProgress != progress) {
            progress = newProgress
            onProgressChangedListener?.invoke(progress)
        }
    }
}
```

---

`app/src/main/java/com/example/equalizer/MainActivity.kt`
```kotlin
package com.example.equalizer

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemEffectCardBinding
import com.example.equalizer.databinding.ItemEqBandBinding
import com.example.equalizer.databinding.ItemPresetChipBinding
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var isPowerOn: Boolean = true
    private var currentPresetIndex: Int = 2 // 默认选中 POP
    private var currentBandPage: Int = 0    // 0: 31Hz-500Hz, 1: 1kHz-16kHz

    private val presets = listOf(
        EqPreset("FLAT", intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
        EqPreset("ROCK", intArrayOf(4, 3, -1, -2, 1, 3, 4, 4, 3, 2)),
        EqPreset("POP", intArrayOf(-1, 2, 4, 5, 5, 3, 1, -1, 0, 2)),
        EqPreset("HIP HOP", intArrayOf(5, 4, 2, 0, -1, -1, 1, 2, 3, 4)),
        EqPreset("JAZZ", intArrayOf(2, 1, 2, 3, -1, -1, 0, 2, 3, 2)),
        EqPreset("CLASSICAL", intArrayOf(3, 2, 1, 0, 0, 0, -1, -2, -2, -3))
    )

    private val allFrequencies = listOf(
        "31Hz", "62Hz", "125Hz", "250Hz", "500Hz",
        "1kHz", "2kHz", "4kHz", "8kHz", "16kHz"
    )

    private val currentBands: MutableList<EqBandItem> = mutableListOf()

    private val effects = mutableListOf(
        AudioEffectItem("Bass Boost", progress = 29, isEnabled = true),
        AudioEffectItem("Virtualizer", progress = 0, isEnabled = false),
        AudioEffectItem("Loudness", progress = 0, isEnabled = false),
        AudioEffectItem("Reverb", progress = 15, isEnabled = false)
    )

    private lateinit var presetAdapter: PresetAdapter
    private lateinit var eqBandAdapter: EqBandAdapter
    private lateinit var effectAdapter: EffectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBar()
        loadPresetBands(currentPresetIndex)
        setupTopBar()
        setupPresetsRecycler()
        setupEqBandsRecycler()
        setupPageIndicator()
        setupEffectsRecycler()
    }

    private fun setupStatusBar() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_top_bar)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
    }

    private fun setupTopBar() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnWaveform.setOnClickListener {
            Toast.makeText(this, "Visualizer mode toggled", Toast.LENGTH_SHORT).show()
        }

        binding.btnPower.setOnClickListener {
            isPowerOn = !isPowerOn
            updatePowerState()
        }
    }

    private fun updatePowerState() {
        binding.btnPower.setBackgroundResource(
            if (isPowerOn) R.drawable.bg_circle_purple else R.drawable.bg_circle_light
        )
        binding.btnPower.setColorFilter(
            ContextCompat.getColor(this, if (isPowerOn) R.color.white else R.color.text_primary)
        )
        binding.cardEqualizer.alpha = if (isPowerOn) 1f else 0.55f
        eqBandAdapter.setControlsEnabled(isPowerOn)
    }

    private fun setupPresetsRecycler() {
        presetAdapter = PresetAdapter(
            items = presets,
            selectedPosition = currentPresetIndex
        ) { position ->
            if (currentPresetIndex != position) {
                val previous = currentPresetIndex
                currentPresetIndex = position
                presetAdapter.updateSelected(previous, currentPresetIndex)
                loadPresetBands(currentPresetIndex)
                binding.tvCurrentPreset.text = presets[currentPresetIndex].name
                eqBandAdapter.submitBands(getVisiblePageBands())
            }
        }
        binding.rvPresets.adapter = presetAdapter
        binding.tvCurrentPreset.text = presets[currentPresetIndex].name
    }

    private fun setupEqBandsRecycler() {
        eqBandAdapter = EqBandAdapter(
            bands = getVisiblePageBands(),
            controlsEnabled = isPowerOn
        ) { localIndex, newValue ->
            val globalIndex = currentBandPage * 5 + localIndex
            if (globalIndex in currentBands.indices) {
                currentBands[globalIndex] = currentBands[globalIndex].copy(gainDb = newValue)
            }
        }
        binding.rvEqBands.adapter = eqBandAdapter
    }

    private fun setupPageIndicator() {
        binding.pageIndicatorContainer.setOnClickListener {
            currentBandPage = if (currentBandPage == 0) 1 else 0
            updatePageDots()
            eqBandAdapter.submitBands(getVisiblePageBands())
        }
        updatePageDots()
    }

    private fun updatePageDots() {
        val density = resources.displayMetrics.density
        val activeSize = (9f * density).roundToInt()
        val inactiveSize = (8f * density).roundToInt()

        binding.dotPage1.setBackgroundResource(
            if (currentBandPage == 0) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
        )
        binding.dotPage1.layoutParams = binding.dotPage1.layoutParams.apply {
            width = if (currentBandPage == 0) activeSize else inactiveSize
            height = if (currentBandPage == 0) activeSize else inactiveSize
        }

        binding.dotPage2.setBackgroundResource(
            if (currentBandPage == 1) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
        )
        binding.dotPage2.layoutParams = binding.dotPage2.layoutParams.apply {
            width = if (currentBandPage == 1) activeSize else inactiveSize
            height = if (currentBandPage == 1) activeSize else inactiveSize
        }
    }

    private fun setupEffectsRecycler() {
        effectAdapter = EffectAdapter(
            items = effects,
            onToggle = { position ->
                val item = effects[position]
                val nextEnabled = !item.isEnabled
                val nextProgress = if (nextEnabled && item.progress == 0) 30 else item.progress
                effects[position] = item.copy(isEnabled = nextEnabled, progress = nextProgress)
                effectAdapter.notifyItemChanged(position)
            },
            onProgressChanged = { position, newProgress ->
                effects[position] = effects[position].copy(progress = newProgress)
            }
        )
        binding.rvEffects.adapter = effectAdapter
    }

    private fun loadPresetBands(presetIndex: Int) {
        val gains = presets[presetIndex].gains
        currentBands.clear()
        for (i in allFrequencies.indices) {
            currentBands.add(EqBandItem(allFrequencies[i], gains[i]))
        }
    }

    private fun getVisiblePageBands(): List<EqBandItem> {
        val start = currentBandPage * 5
        return currentBands.subList(start, start + 5).toList()
    }

    data class EqPreset(
        val name: String,
        val gains: IntArray
    )

    data class EqBandItem(
        val frequency: String,
        val gainDb: Int
    )

    data class AudioEffectItem(
        val title: String,
        val progress: Int,
        val isEnabled: Boolean
    )

    private class PresetAdapter(
        private val items: List<EqPreset>,
        private var selectedPosition: Int,
        private val onClick: (Int) -> Unit
    ) : RecyclerView.Adapter<PresetAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemPresetChipBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemPresetChipBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val preset = items[position]
            val isSelected = position == selectedPosition
            val context = holder.itemView.context

            holder.binding.tvPresetName.apply {
                text = preset.name
                setBackgroundResource(
                    if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
                )
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (isSelected) R.color.white else R.color.text_primary
                    )
                )
                setTypeface(
                    Typeface.create("sans-serif-medium", Typeface.NORMAL),
                    if (isSelected) Typeface.BOLD else Typeface.NORMAL
                )
                setOnClickListener {
                    val adapterPos = holder.bindingAdapterPosition
                    if (adapterPos != RecyclerView.NO_POSITION) {
                        onClick(adapterPos)
                    }
                }
            }
        }

        override fun getItemCount(): Int = items.size

        fun updateSelected(oldPos: Int, newPos: Int) {
            selectedPosition = newPos
            notifyItemChanged(oldPos)
            notifyItemChanged(newPos)
        }
    }

    private class EqBandAdapter(
        bands: List<EqBandItem>,
        private var controlsEnabled: Boolean,
        private val onBandChanged: (Int, Int) -> Unit
    ) : RecyclerView.Adapter<EqBandAdapter.ViewHolder>() {

        private val data = bands.toMutableList()

        inner class ViewHolder(val binding: ItemEqBandBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemEqBandBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val band = data[position]
            holder.binding.tvFrequency.text = band.frequency
            holder.binding.tvDbValue.text = formatDb(band.gainDb)
            holder.binding.eqSlider.apply {
                isEnabled = controlsEnabled
                minValue = -10
                maxValue = 10
                value = band.gainDb
                onValueChangedListener = { newValue ->
                    val adapterPos = holder.bindingAdapterPosition
                    if (adapterPos != RecyclerView.NO_POSITION) {
                        data[adapterPos] = data[adapterPos].copy(gainDb = newValue)
                        holder.binding.tvDbValue.text = formatDb(newValue)
                        onBandChanged(adapterPos, newValue)
                    }
                }
            }
        }

        override fun getItemCount(): Int = data.size

        fun submitBands(newBands: List<EqBandItem>) {
            data.clear()
            data.addAll(newBands)
            notifyDataSetChanged()
        }

        fun setControlsEnabled(enabled: Boolean) {
            controlsEnabled = enabled
            notifyDataSetChanged()
        }

        private fun formatDb(value: Int): String = if (value > 0) "+$value" else value.toString()
    }

    private class EffectAdapter(
        private val items: List<AudioEffectItem>,
        private val onToggle: (Int) -> Unit,
        private val onProgressChanged: (Int, Int) -> Unit
    ) : RecyclerView.Adapter<EffectAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemEffectCardBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemEffectCardBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            val density = holder.itemView.resources.displayMetrics.density

            holder.binding.tvEffectTitle.text = item.title
            holder.binding.wavyKnob.apply {
                isActive = item.isEnabled
                progress = item.progress
                onProgressChangedListener = { newProgress ->
                    val adapterPos = holder.bindingAdapterPosition
                    if (adapterPos != RecyclerView.NO_POSITION) {
                        onProgressChanged(adapterPos, newProgress)
                    }
                }
            }

            // 更新自定义开关外观
            holder.binding.switchContainer.setBackgroundResource(
                if (item.isEnabled) R.drawable.bg_switch_track_on else R.drawable.bg_switch_track_off
            )
            holder.binding.switchThumb.setBackgroundResource(
                if (item.isEnabled) R.drawable.bg_switch_thumb_on else R.drawable.bg_switch_thumb_off
            )

            val thumbParams = holder.binding.switchThumb.layoutParams as FrameLayout.LayoutParams
            if (item.isEnabled) {
                val size = (18f * density).roundToInt()
                thumbParams.width = size
                thumbParams.height = size
                thumbParams.gravity = Gravity.CENTER_VERTICAL or Gravity.END
                thumbParams.marginStart = 0
                thumbParams.marginEnd = (3f * density).roundToInt()
            } else {
                val size = (12f * density).roundToInt()
                thumbParams.width = size
                thumbParams.height = size
                thumbParams.gravity = Gravity.CENTER_VERTICAL or Gravity.START
                thumbParams.marginStart = (6f * density).roundToInt()
                thumbParams.marginEnd = 0
            }
            holder.binding.switchThumb.layoutParams = thumbParams

            holder.binding.switchContainer.setOnClickListener {
                val adapterPos = holder.bindingAdapterPosition
                if (adapterPos != RecyclerView.NO_POSITION) {
                    onToggle(adapterPos)
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
```

### 使用说明
1. 请确认 `app/build.gradle.kts`（或 `build.gradle`）中已开启 ViewBinding：
   ```kotlin
   buildFeatures {
       viewBinding = true
   }
   ```
2. 依赖库只需标准 AndroidX：`androidx.appcompat:appcompat`、`androidx.constraintlayout:constraintlayout`、`androidx.recyclerview:recyclerview`、`androidx.core:core-ktx`。
3. 放入项目后即可直接在 Android Studio 中预览 `activity_main.xml` 并运行交互。