### 设计思路简述

1. **视觉风格与色彩体系**：采用现代轻拟物智能家居美学，以柔和冷灰白（`#F5F7FA`）为全局画布，搭配深邃蓝灰渐变（`#1B2234` → `#293552`）顶部环境概览大卡形成视觉锚点；为灯光（暖琥珀 `#F59E0B`）、空调（科技蓝 `#2563EB`）、窗帘（静谧靛蓝 `#6366F1`）与空气净化器（森系翠绿 `#10B981`）赋予专属语义强调色，兼顾品牌质感与状态辨识度。
2. **信息层级与空间韵律**：遵循 8dp 栅格系统与三级圆角规范（大容器 24dp、设备卡 20dp、内嵌控件 10~12dp），将页面自上而下划分为“标题状态栏 → 客厅环境四维概览 → 快捷场景横向胶囊栏 → 双列等高设备控制网格 → 底部悬浮全局总控栏”五大清晰层级。
3. **微交互与状态联动**：基于单向数据流（`LivingRoomUiState`）与 `ViewBinding` 统一驱动 UI 渲染；点击“回家 / 观影 / 会客 / 睡眠”任一场景即可联动切换下方四大设备的开关、亮度、目标温度、窗帘开合与净化档位，手动微调任一设备时自动切换为“自定义状态”，底部一键总控支持“一键全关”与“一键唤醒”双向智能切换。

---

### 1. `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 基础画布与卡片表面 -->
    <color name="bg_page">#F5F7FA</color>
    <color name="surface_card_active">#FFFFFF</color>
    <color name="surface_card_inactive">#EEF1F6</color>
    <color name="surface_segment_track">#F0F2F7</color>
    <color name="stroke_card_subtle">#E4E8F0</color>
    <color name="stroke_card_active">#D5DCE8</color>

    <!-- 顶部环境概览渐变 -->
    <color name="hero_grad_start">#1B2234</color>
    <color name="hero_grad_end">#2B3856</color>
    <color name="hero_glass_fill">#24FFFFFF</color>
    <color name="hero_glass_stroke">#33FFFFFF</color>
    <color name="hero_divider">#26FFFFFF</color>

    <!-- 文本层级 -->
    <color name="text_primary">#181C26</color>
    <color name="text_secondary">#687082</color>
    <color name="text_tertiary">#98A0B3</color>
    <color name="text_on_dark">#FFFFFF</color>
    <color name="text_on_dark_muted">#B8C2D9</color>

    <!-- 语义强调色：主品牌 / 场景 -->
    <color name="brand_primary">#2563EB</color>
    <color name="brand_primary_soft">#EAF1FF</color>

    <!-- 设备专属强调色 -->
    <color name="accent_light">#F59E0B</color>
    <color name="accent_light_soft">#FEF5E5</color>

    <color name="accent_ac">#2563EB</color>
    <color name="accent_ac_soft">#EBF2FF</color>

    <color name="accent_curtain">#6366F1</color>
    <color name="accent_curtain_soft">#EEF0FF</color>

    <color name="accent_purifier">#10B981</color>
    <color name="accent_purifier_soft">#E7F8F2</color>
    <color name="accent_air_good_pill">#2E10B981</color>
    <color name="accent_air_good_text">#6EE7B7</color>

    <!-- 控件通用与总控状态 -->
    <color name="icon_inactive_bg">#E2E6EF</color>
    <color name="icon_inactive_tint">#8C95A8</color>
    <color name="switch_track_off">#D5DAE5</color>
    <color name="switch_thumb_white">#FFFFFF</color>
    <color name="master_off_danger">#1E2538</color>
    <color name="master_wake_primary">#2563EB</color>
</resources>
```

---

### 2. `res/drawable/*.xml`

#### `res/drawable/bg_hero_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:endColor="@color/hero_grad_end"
        android:startColor="@color/hero_grad_start"
        android:type="linear" />
    <corners android:radius="24dp" />
</shape>
```

#### `res/drawable/bg_hero_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/hero_glass_fill" />
    <stroke
        android:width="1dp"
        android:color="@color/hero_glass_stroke" />
    <corners android:radius="999dp" />
</shape>
```

#### `res/drawable/bg_scene_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_primary" />
    <corners android:radius="16dp" />
</shape>
```

#### `res/drawable/bg_scene_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card_active" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_card_subtle" />
    <corners android:radius="16dp" />
</shape>
```

#### `res/drawable/bg_device_card_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card_active" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_card_active" />
    <corners android:radius="20dp" />
</shape>
```

#### `res/drawable/bg_device_card_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card_inactive" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_card_subtle" />
    <corners android:radius="20dp" />
</shape>
```

#### `res/drawable/bg_icon_container.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card_active" />
    <corners android:radius="12dp" />
</shape>
```

#### `res/drawable/bg_segment_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_segment_track" />
    <corners android:radius="10dp" />
</shape>
```

#### `res/drawable/bg_segment_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card_active" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_card_subtle" />
    <corners android:radius="8dp" />
</shape>
```

#### `res/drawable/bg_step_button.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#1F2563EB">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/surface_segment_track" />
        </shape>
    </item>
</ripple>
```

#### `res/drawable/bg_seekbar_progress.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@android:id/background"
        android:gravity="center_vertical"
        android:height="8dp">
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_segment_track" />
            <corners android:radius="4dp" />
        </shape>
    </item>
    <item
        android:id="@android:id/progress"
        android:gravity="center_vertical"
        android:height="8dp">
        <clip>
            <shape android:shape="rectangle">
                <solid android:color="@color/accent_light" />
                <corners android:radius="4dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

#### `res/drawable/bg_seekbar_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="20dp"
        android:height="20dp" />
    <solid android:color="@color/surface_card_active" />
    <stroke
        android:width="3dp"
        android:color="@color/accent_light" />
</shape>
```

#### `res/drawable/bg_bottom_bar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card_active" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_card_subtle" />
    <corners android:radius="22dp" />
</shape>
```

#### `res/drawable/bg_master_button.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/master_off_danger" />
            <corners android:radius="14dp" />
        </shape>
    </item>
</ripple>
```

#### `res/drawable/bg_status_dot.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="8dp"
        android:height="8dp" />
    <solid android:color="@color/accent_purifier" />
</shape>
```

#### `res/drawable/ic_light.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9v1zM12,2C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74 0,-3.86 -3.14,-7 -7,-7z" />
</vector>
```

#### `res/drawable/ic_ac.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M22,11h-4.17l3.24,-3.24 -1.41,-1.42L15,11h-2V9l4.66,-4.66 -1.42,-1.41L13,6.17V2h-2v4.17L7.76,2.93 6.34,4.34 11,9v2H9L4.34,6.34 2.93,7.76 6.17,11H2v2h4.17l-3.24,3.24 1.41,1.42L9,13h2v2l-4.66,4.66 1.42,1.41L11,17.83V22h2v-4.17l3.24,3.24 1.42,-1.41L13,15v-2h2l4.66,4.66 1.41,-1.42L17.83,13H22v-2z" />
</vector>
```

#### `res/drawable/ic_curtain.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M20,19V5c0,-1.1 -0.9,-2 -2,-2H6C4.9,3 4,3.9 4,5v14H2v2h20v-2H20zM8.5,19H6V5h5v6.5C11,15.64 9.88,19 8.5,19zM18,19h-2.5c-1.38,0 -2.5,-3.36 -2.5,-7.5V5h5V19z" />
</vector>
```

#### `res/drawable/ic_purifier.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M14.5,17c0,1.65 -1.35,3 -3,3s-3,-1.35 -3,-3h2c0,0.55 0.45,1 1,1s1,-0.45 1,-1 -0.45,-1 -1,-1H2v-2h9.5c1.65,0 3,1.35 3,3zM19,6.5C19,4.57 17.43,3 15.5,3S12,4.57 12,6.5h2C14,5.67 14.67,5 15.5,5S17,5.67 17,6.5 16.33,8 15.5,8H2v2h13.5C17.43,10 19,8.43 19,6.5zM18.5,11H2v2h16.5c0.83,0 1.5,0.67 1.5,1.5S19.33,16 18.5,16v2c1.93,0 3.5,-1.57 3.5,-3.5S20.43,11 18.5,11z" />
</vector>
```

#### `res/drawable/ic_power.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M13,3h-2v10h2V3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
```

---

### 3. `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    tools:context=".MainActivity">

    <!-- 主体滚动区域 -->
    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollContent"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:overScrollMode="never"
        android:paddingBottom="108dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingHorizontal="20dp"
            android:paddingTop="20dp">

            <!-- 顶部标题栏 -->
            <TextView
                android:id="@+id/tvHeaderTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="客厅控制中心"
                android:textColor="@color/text_primary"
                android:textSize="24sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvHeaderSubtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="全屋网关连接正常 · 恒温舒适"
                android:textColor="@color/text_secondary"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvHeaderTitle" />

            <TextView
                android:id="@+id/tvSceneIndicator"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_scene_inactive"
                android:paddingHorizontal="12dp"
                android:paddingVertical="6dp"
                android:text="回家模式"
                android:textColor="@color/brand_primary"
                android:textSize="12sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/tvHeaderSubtitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvHeaderTitle"
                tools:text="回家模式" />

            <!-- 1. 顶部环境概览区域 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardHeroEnv"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_hero_card"
                android:padding="20dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvHeaderSubtitle">

                <TextView
                    android:id="@+id/tvHeroLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="当前室内温度"
                    android:textColor="@color/text_on_dark_muted"
                    android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvEnvTemp"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:includeFontPadding="false"
                    android:text="24°C"
                    android:textColor="@color/text_on_dark"
                    android:textSize="40sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvHeroLabel"
                    tools:text="24°C" />

                <!-- 空气质量状态胶囊 -->
                <LinearLayout
                    android:id="@+id/llAirPill"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_hero_pill"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="6dp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <View
                        android:layout_width="7dp"
                        android:layout_height="7dp"
                        android:background="@drawable/bg_status_dot" />

                    <TextView
                        android:id="@+id/tvEnvAirBadge"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="6dp"
                        android:text="空气质量 · PM2.5 优"
                        android:textColor="@color/accent_air_good_text"
                        android:textSize="12sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <TextView
                    android:id="@+id/tvEnvComfortHint"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:text="体感温和 · 适宜居家休闲"
                    android:textColor="@color/text_on_dark_muted"
                    android:textSize="12sp"
                    app:layout_constraintBottom_toBottomOf="@id/tvEnvTemp"
                    app:layout_constraintEnd_toEndOf="parent" />

                <View
                    android:id="@+id/dividerHero"
                    android:layout_width="0dp"
                    android:layout_height="1dp"
                    android:layout_marginTop="18dp"
                    android:background="@color/hero_divider"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvEnvTemp" />

                <!-- 底部三栏详细指标：相对湿度 / 空气质量数值 / 在线设备总数 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:orientation="horizontal"
                    android:weightSum="3"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/dividerHero">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="相对湿度"
                            android:textColor="@color/text_on_dark_muted"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tvEnvHumidity"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="52%"
                            android:textColor="@color/text_on_dark"
                            android:textSize="17sp"
                            android:textStyle="bold"
                            tools:text="52%" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center_horizontal"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="空气质量"
                            android:textColor="@color/text_on_dark_muted"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tvEnvPmDetail"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="PM2.5 优"
                            android:textColor="@color/text_on_dark"
                            android:textSize="17sp"
                            android:textStyle="bold"
                            tools:text="PM2.5 优" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="end"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="在线设备总数"
                            android:textColor="@color/text_on_dark_muted"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tvEnvOnlineCount"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="4 台在线"
                            android:textColor="@color/text_on_dark"
                            android:textSize="17sp"
                            android:textStyle="bold"
                            tools:text="4 台在线" />
                    </LinearLayout>
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 2. 快捷场景模式横向切换栏 -->
            <TextView
                android:id="@+id/tvSectionScenes"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:text="快捷场景"
                android:textColor="@color/text_primary"
                android:textSize="17sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/cardHeroEnv" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="点击一键切换设备组合"
                android:textColor="@color/text_tertiary"
                android:textSize="12sp"
                app:layout_constraintBaseline_toBaselineOf="@id/tvSectionScenes"
                app:layout_constraintEnd_toEndOf="parent" />

            <HorizontalScrollView
                android:id="@+id/hsvScenes"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:scrollbars="none"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvSectionScenes">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <!-- 回家场景 -->
                    <LinearLayout
                        android:id="@+id/btnSceneHome"
                        android:layout_width="112dp"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="10dp"
                        android:background="@drawable/bg_scene_active"
                        android:clickable="true"
                        android:focusable="true"
                        android:orientation="vertical"
                        android:paddingHorizontal="14dp"
                        android:paddingVertical="12dp">

                        <TextView
                            android:id="@+id/tvSceneHomeTitle"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="回家"
                            android:textColor="@color/text_on_dark"
                            android:textSize="15sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/tvSceneHomeDesc"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="暖光 · 24°C"
                            android:textColor="@color/text_on_dark_muted"
                            android:textSize="11sp" />
                    </LinearLayout>

                    <!-- 观影场景 -->
                    <LinearLayout
                        android:id="@+id/btnSceneMovie"
                        android:layout_width="112dp"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="10dp"
                        android:background="@drawable/bg_scene_inactive"
                        android:clickable="true"
                        android:focusable="true"
                        android:orientation="vertical"
                        android:paddingHorizontal="14dp"
                        android:paddingVertical="12dp">

                        <TextView
                            android:id="@+id/tvSceneMovieTitle"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="观影"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/tvSceneMovieDesc"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="微光 · 闭帘"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp" />
                    </LinearLayout>

                    <!-- 会客场景 -->
                    <LinearLayout
                        android:id="@+id/btnSceneGuest"
                        android:layout_width="112dp"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="10dp"
                        android:background="@drawable/bg_scene_inactive"
                        android:clickable="true"
                        android:focusable="true"
                        android:orientation="vertical"
                        android:paddingHorizontal="14dp"
                        android:paddingVertical="12dp">

                        <TextView
                            android:id="@+id/tvSceneGuestTitle"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="会客"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/tvSceneGuestDesc"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="全亮 · 劲净"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp" />
                    </LinearLayout>

                    <!-- 睡眠场景 -->
                    <LinearLayout
                        android:id="@+id/btnSceneSleep"
                        android:layout_width="112dp"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_scene_inactive"
                        android:clickable="true"
                        android:focusable="true"
                        android:orientation="vertical"
                        android:paddingHorizontal="14dp"
                        android:paddingVertical="12dp">

                        <TextView
                            android:id="@+id/tvSceneSleepTitle"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="睡眠"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/tvSceneSleepDesc"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="熄灯 · 静音"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp" />
                    </LinearLayout>
                </LinearLayout>
            </HorizontalScrollView>

            <!-- 3. 核心设备控制双列网格标题 -->
            <TextView
                android:id="@+id/tvSectionDevices"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:text="核心设备"
                android:textColor="@color/text_primary"
                android:textSize="17sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/hsvScenes" />

            <TextView
                android:id="@+id/tvRunningDevicesHint"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="4 台运行中"
                android:textColor="@color/brand_primary"
                android:textSize="12sp"
                android:textStyle="bold"
                app:layout_constraintBaseline_toBaselineOf="@id/tvSectionDevices"
                app:layout_constraintEnd_toEndOf="parent"
                tools:text="4 台运行中" />

            <!-- 设备卡 1：客厅主灯（左上） -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardLight"
                android:layout_width="0dp"
                android:layout_height="208dp"
                android:layout_marginTop="12dp"
                android:layout_marginEnd="6dp"
                android:background="@drawable/bg_device_card_active"
                android:padding="16dp"
                app:layout_constraintEnd_toStartOf="@id/cardAc"
                app:layout_constraintHorizontal_chainStyle="spread"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvSectionDevices">

                <FrameLayout
                    android:id="@+id/flLightIcon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_container"
                    android:backgroundTint="@color/accent_light_soft"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:id="@+id/ivLightIcon"
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="主灯图标"
                        android:src="@drawable/ic_light"
                        app:tint="@color/accent_light" />
                </FrameLayout>

                <androidx.appcompat.widget.SwitchCompat
                    android:id="@+id/switchLight"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:checked="true"
                    app:layout_constraintBottom_toBottomOf="@id/flLightIcon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/flLightIcon" />

                <TextView
                    android:id="@+id/tvLightTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="客厅主灯"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/flLightIcon" />

                <TextView
                    android:id="@+id/tvLightStatus"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="已开启 · 暖白光"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvLightTitle"
                    tools:text="已开启 · 暖白光" />

                <TextView
                    android:id="@+id/tvLightPercentLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="4dp"
                    android:text="亮度"
                    android:textColor="@color/text_tertiary"
                    android:textSize="11sp"
                    app:layout_constraintBottom_toTopOf="@id/seekBarLight"
                    app:layout_constraintStart_toStartOf="parent" />

                <TextView
                    android:id="@+id/tvLightPercent"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="4dp"
                    android:text="80%"
                    android:textColor="@color/accent_light"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toTopOf="@id/seekBarLight"
                    app:layout_constraintEnd_toEndOf="parent"
                    tools:text="80%" />

                <SeekBar
                    android:id="@+id/seekBarLight"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:max="100"
                    android:maxHeight="8dp"
                    android:minHeight="8dp"
                    android:paddingStart="0dp"
                    android:paddingEnd="0dp"
                    android:progress="80"
                    android:progressDrawable="@drawable/bg_seekbar_progress"
                    android:splitTrack="false"
                    android:thumb="@drawable/bg_seekbar_thumb"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 设备卡 2：中央空调（右上） -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardAc"
                android:layout_width="0dp"
                android:layout_height="208dp"
                android:layout_marginStart="6dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_device_card_active"
                android:padding="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/cardLight"
                app:layout_constraintTop_toBottomOf="@id/tvSectionDevices">

                <FrameLayout
                    android:id="@+id/flAcIcon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_container"
                    android:backgroundTint="@color/accent_ac_soft"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:id="@+id/ivAcIcon"
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="空调图标"
                        android:src="@drawable/ic_ac"
                        app:tint="@color/accent_ac" />
                </FrameLayout>

                <androidx.appcompat.widget.SwitchCompat
                    android:id="@+id/switchAc"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:checked="true"
                    app:layout_constraintBottom_toBottomOf="@id/flAcIcon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/flAcIcon" />

                <TextView
                    android:id="@+id/tvAcTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="客厅空调"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/flAcIcon" />

                <TextView
                    android:id="@+id/tvAcStatus"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="智能恒温运行中"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvAcTitle"
                    tools:text="智能恒温运行中" />

                <!-- 温度加减与目标温度区 -->
                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="0dp"
                    android:layout_height="40dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent">

                    <TextView
                        android:id="@+id/btnAcMinus"
                        android:layout_width="36dp"
                        android:layout_height="36dp"
                        android:background="@drawable/bg_step_button"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="−"
                        android:textColor="@color/text_primary"
                        android:textSize="20sp"
                        android:textStyle="bold"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:id="@+id/tvAcTargetTemp"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="24°C"
                        android:textColor="@color/accent_ac"
                        android:textSize="20sp"
                        android:textStyle="bold"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toStartOf="@id/btnAcPlus"
                        app:layout_constraintStart_toEndOf="@id/btnAcMinus"
                        app:layout_constraintTop_toTopOf="parent"
                        tools:text="24°C" />

                    <TextView
                        android:id="@+id/btnAcPlus"
                        android:layout_width="36dp"
                        android:layout_height="36dp"
                        android:background="@drawable/bg_step_button"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="+"
                        android:textColor="@color/text_primary"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />
                </androidx.constraintlayout.widget.ConstraintLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 设备卡 3：电动窗帘（左下） -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardCurtain"
                android:layout_width="0dp"
                android:layout_height="208dp"
                android:layout_marginTop="12dp"
                android:layout_marginEnd="6dp"
                android:background="@drawable/bg_device_card_active"
                android:padding="16dp"
                app:layout_constraintEnd_toStartOf="@id/cardPurifier"
                app:layout_constraintHorizontal_chainStyle="spread"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/cardLight">

                <FrameLayout
                    android:id="@+id/flCurtainIcon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_container"
                    android:backgroundTint="@color/accent_curtain_soft"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:id="@+id/ivCurtainIcon"
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="电动窗帘图标"
                        android:src="@drawable/ic_curtain"
                        app:tint="@color/accent_curtain" />
                </FrameLayout>

                <TextView
                    android:id="@+id/tvCurtainBadge"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_segment_track"
                    android:paddingHorizontal="10dp"
                    android:paddingVertical="4dp"
                    android:text="全开"
                    android:textColor="@color/accent_curtain"
                    android:textSize="11sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/flCurtainIcon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/flCurtainIcon"
                    tools:text="全开" />

                <TextView
                    android:id="@+id/tvCurtainTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="电动窗帘"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/flCurtainIcon" />

                <TextView
                    android:id="@+id/tvCurtainStatus"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="已完全展开 · 自然采光"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvCurtainTitle"
                    tools:text="已完全展开 · 自然采光" />

                <!-- 开 / 暂停 / 合 三态切换分段栏 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="36dp"
                    android:background="@drawable/bg_segment_track"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:padding="3dp"
                    android:weightSum="3"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent">

                    <TextView
                        android:id="@+id/btnCurtainOpen"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_segment_selected"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="开"
                        android:textColor="@color/accent_curtain"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/btnCurtainPause"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="暂停"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/btnCurtainClose"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="合"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 设备卡 4：空气净化器（右下） -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardPurifier"
                android:layout_width="0dp"
                android:layout_height="208dp"
                android:layout_marginStart="6dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_device_card_active"
                android:padding="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/cardCurtain"
                app:layout_constraintTop_toBottomOf="@id/cardAc">

                <FrameLayout
                    android:id="@+id/flPurifierIcon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_container"
                    android:backgroundTint="@color/accent_purifier_soft"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:id="@+id/ivPurifierIcon"
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="空气净化器图标"
                        android:src="@drawable/ic_purifier"
                        app:tint="@color/accent_purifier" />
                </FrameLayout>

                <androidx.appcompat.widget.SwitchCompat
                    android:id="@+id/switchPurifier"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:checked="true"
                    app:layout_constraintBottom_toBottomOf="@id/flPurifierIcon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/flPurifierIcon" />

                <TextView
                    android:id="@+id/tvPurifierTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="空气净化器"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/flPurifierIcon" />

                <TextView
                    android:id="@+id/tvPurifierStatus"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="自动巡航 · 滤芯 92%"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvPurifierTitle"
                    tools:text="自动巡航 · 滤芯 92%" />

                <!-- 自动 / 静音 / 强劲 三档位切换栏 -->
                <LinearLayout
                    android:id="@+id/llPurifierModes"
                    android:layout_width="0dp"
                    android:layout_height="36dp"
                    android:background="@drawable/bg_segment_track"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:padding="3dp"
                    android:weightSum="3"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent">

                    <TextView
                        android:id="@+id/btnPurifierAuto"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_segment_selected"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="自动"
                        android:textColor="@color/accent_purifier"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/btnPurifierSilent"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="静音"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/btnPurifierTurbo"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="强劲"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>

    <!-- 4. 底部悬浮全局一键总开关区域 -->
    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/bottomControlBar"
        android:layout_width="0dp"
        android:layout_height="72dp"
        android:layout_marginHorizontal="16dp"
        android:layout_marginBottom="16dp"
        android:background="@drawable/bg_bottom_bar"
        android:elevation="8dp"
        android:paddingHorizontal="18dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent">

        <View
            android:id="@+id/viewStatusDot"
            android:layout_width="8dp"
            android:layout_height="8dp"
            android:background="@drawable/bg_status_dot"
            app:layout_constraintBottom_toBottomOf="@id/tvBottomSummaryTitle"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvBottomSummaryTitle" />

        <TextView
            android:id="@+id/tvBottomSummaryTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:text="客厅设备运行中"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toTopOf="@id/tvBottomSummarySubtitle"
            app:layout_constraintStart_toEndOf="@id/viewStatusDot"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintVertical_chainStyle="packed"
            tools:text="客厅设备运行中" />

        <TextView
            android:id="@+id/tvBottomSummarySubtitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:text="4 台核心设备开启 · 实时总功率 1.1 kW"
            android:textColor="@color/text_secondary"
            android:textSize="11sp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="@id/tvBottomSummaryTitle"
            app:layout_constraintTop_toBottomOf="@id/tvBottomSummaryTitle"
            tools:text="4 台核心设备开启 · 实时总功率 1.1 kW" />

        <!-- 全局一键总开关按钮 -->
        <LinearLayout
            android:id="@+id/btnMasterToggle"
            android:layout_width="wrap_content"
            android:layout_height="42dp"
            android:background="@drawable/bg_master_button"
            android:clickable="true"
            android:focusable="true"
            android:gravity="center"
            android:orientation="horizontal"
            android:paddingHorizontal="16dp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <ImageView
                android:id="@+id/ivMasterIcon"
                android:layout_width="16dp"
                android:layout_height="16dp"
                android:contentDescription="总开关图标"
                android:src="@drawable/ic_power"
                app:tint="@color/text_on_dark" />

            <TextView
                android:id="@+id/tvMasterBtnText"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="6dp"
                android:text="一键全关"
                android:textColor="@color/text_on_dark"
                android:textSize="13sp"
                android:textStyle="bold"
                tools:text="一键全关" />
        </LinearLayout>
    </androidx.constraintlayout.widget.ConstraintLayout>

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### 4. `MainActivity.kt`

> 请确保模块级 `build.gradle` / `build.gradle.kts` 中已开启 `buildFeatures { viewBinding = true }`，并将下方 `package` 名称与实际项目包名保持一致。

```kotlin
package com.example.smarthome

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.example.smarthome.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    /** 防止代码更新控件属性时触发无意义的回调死循环 */
    private var isRenderingUi = false

    /** 记忆主灯关闭前的非零亮度，便于重新开灯时恢复 */
    private var lastNonZeroBrightness = 80

    /** 环境基础 Mock 数据与设备状态 */
    private var uiState = LivingRoomUiState(
        indoorTemp = 24,
        humidity = 52,
        airQualityBadge = "空气质量 · PM2.5 优",
        airQualityShort = "PM2.5 优",
        onlineDeviceTotal = 4,
        selectedScene = SceneMode.HOME,
        isLightOn = true,
        lightBrightness = 80,
        isAcOn = true,
        acTargetTemp = 24,
        curtainState = CurtainState.OPEN,
        isPurifierOn = true,
        purifierMode = PurifierMode.AUTO
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSwitchColors()
        setupSceneListeners()
        setupLightListeners()
        setupAcListeners()
        setupCurtainListeners()
        setupPurifierListeners()
        setupMasterControlListener()

        renderUi()
    }

    /**
     * 为不同设备开关赋予语义化配色
     */
    private fun setupSwitchColors() {
        applySwitchTint(binding.switchLight, R.color.accent_light)
        applySwitchTint(binding.switchAc, R.color.accent_ac)
        applySwitchTint(binding.switchPurifier, R.color.accent_purifier)
    }

    private fun applySwitchTint(switchView: SwitchCompat, @ColorRes activeTrackColorRes: Int) {
        val activeColor = ContextCompat.getColor(this, activeTrackColorRes)
        val inactiveTrackColor = ContextCompat.getColor(this, R.color.switch_track_off)
        val thumbWhite = ContextCompat.getColor(this, R.color.switch_thumb_white)

        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )
        switchView.trackTintList = ColorStateList(states, intArrayOf(activeColor, inactiveTrackColor))
        switchView.thumbTintList = ColorStateList(states, intArrayOf(thumbWhite, thumbWhite))
    }

    /**
     * 快捷场景切换：回家 / 观影 / 会客 / 睡眠
     */
    private fun setupSceneListeners() {
        binding.btnSceneHome.setOnClickListener { applyScene(SceneMode.HOME) }
        binding.btnSceneMovie.setOnClickListener { applyScene(SceneMode.MOVIE) }
        binding.btnSceneGuest.setOnClickListener { applyScene(SceneMode.GUEST) }
        binding.btnSceneSleep.setOnClickListener { applyScene(SceneMode.SLEEP) }
    }

    private fun applyScene(scene: SceneMode) {
        uiState = when (scene) {
            SceneMode.HOME -> uiState.copy(
                selectedScene = SceneMode.HOME,
                isLightOn = true,
                lightBrightness = 80,
                isAcOn = true,
                acTargetTemp = 24,
                curtainState = CurtainState.OPEN,
                isPurifierOn = true,
                purifierMode = PurifierMode.AUTO
            )

            SceneMode.MOVIE -> uiState.copy(
                selectedScene = SceneMode.MOVIE,
                isLightOn = true,
                lightBrightness = 18,
                isAcOn = true,
                acTargetTemp = 23,
                curtainState = CurtainState.CLOSED,
                isPurifierOn = true,
                purifierMode = PurifierMode.SILENT
            )

            SceneMode.GUEST -> uiState.copy(
                selectedScene = SceneMode.GUEST,
                isLightOn = true,
                lightBrightness = 100,
                isAcOn = true,
                acTargetTemp = 22,
                curtainState = CurtainState.OPEN,
                isPurifierOn = true,
                purifierMode = PurifierMode.TURBO
            )

            SceneMode.SLEEP -> uiState.copy(
                selectedScene = SceneMode.SLEEP,
                isLightOn = false,
                lightBrightness = 0,
                isAcOn = true,
                acTargetTemp = 26,
                curtainState = CurtainState.CLOSED,
                isPurifierOn = true,
                purifierMode = PurifierMode.SILENT
            )
        }
        if (uiState.lightBrightness > 0) {
            lastNonZeroBrightness = uiState.lightBrightness
        }
        renderUi()
    }

    /**
     * 客厅主灯交互：开关切换 + 亮度百分比实时滑块
     */
    private fun setupLightListeners() {
        binding.switchLight.setOnCheckedChangeListener { _, isChecked ->
            if (isRenderingUi) return@setOnCheckedChangeListener
            val targetBrightness = if (isChecked) {
                if (uiState.lightBrightness > 0) uiState.lightBrightness else lastNonZeroBrightness
            } else {
                0
            }
            uiState = uiState.copy(
                selectedScene = null,
                isLightOn = isChecked,
                lightBrightness = targetBrightness
            )
            renderUi()
        }

        binding.seekBarLight.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser || isRenderingUi) return
                if (progress > 0) {
                    lastNonZeroBrightness = progress
                }
                uiState = uiState.copy(
                    selectedScene = null,
                    isLightOn = progress > 0,
                    lightBrightness = progress
                )
                renderUi()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
    }

    /**
     * 客厅空调交互：开关切换 + 16°C~30°C 加减调节
     */
    private fun setupAcListeners() {
        binding.switchAc.setOnCheckedChangeListener { _, isChecked ->
            if (isRenderingUi) return@setOnCheckedChangeListener
            uiState = uiState.copy(
                selectedScene = null,
                isAcOn = isChecked
            )
            renderUi()
        }

        binding.btnAcMinus.setOnClickListener {
            if (!uiState.isAcOn) {
                uiState = uiState.copy(selectedScene = null, isAcOn = true)
            }
            val nextTemp = (uiState.acTargetTemp - 1).coerceAtLeast(MIN_AC_TEMP)
            uiState = uiState.copy(selectedScene = null, acTargetTemp = nextTemp)
            renderUi()
        }

        binding.btnAcPlus.setOnClickListener {
            if (!uiState.isAcOn) {
                uiState = uiState.copy(selectedScene = null, isAcOn = true)
            }
            val nextTemp = (uiState.acTargetTemp + 1).coerceAtMost(MAX_AC_TEMP)
            uiState = uiState.copy(selectedScene = null, acTargetTemp = nextTemp)
            renderUi()
        }
    }

    /**
     * 电动窗帘交互：开 / 暂停 / 合 三态切换
     */
    private fun setupCurtainListeners() {
        binding.btnCurtainOpen.setOnClickListener {
            updateCurtainState(CurtainState.OPEN)
        }
        binding.btnCurtainPause.setOnClickListener {
            updateCurtainState(CurtainState.PAUSED)
        }
        binding.btnCurtainClose.setOnClickListener {
            updateCurtainState(CurtainState.CLOSED)
        }
    }

    private fun updateCurtainState(target: CurtainState) {
        if (uiState.curtainState == target) return
        uiState = uiState.copy(
            selectedScene = null,
            curtainState = target
        )
        renderUi()
    }

    /**
     * 空气净化器交互：开关切换 + 自动/静音/强劲档位切换
     */
    private fun setupPurifierListeners() {
        binding.switchPurifier.setOnCheckedChangeListener { _, isChecked ->
            if (isRenderingUi) return@setOnCheckedChangeListener
            uiState = uiState.copy(
                selectedScene = null,
                isPurifierOn = isChecked
            )
            renderUi()
        }

        binding.btnPurifierAuto.setOnClickListener {
            updatePurifierMode(PurifierMode.AUTO)
        }
        binding.btnPurifierSilent.setOnClickListener {
            updatePurifierMode(PurifierMode.SILENT)
        }
        binding.btnPurifierTurbo.setOnClickListener {
            updatePurifierMode(PurifierMode.TURBO)
        }
    }

    private fun updatePurifierMode(mode: PurifierMode) {
        uiState = uiState.copy(
            selectedScene = null,
            isPurifierOn = true,
            purifierMode = mode
        )
        renderUi()
    }

    /**
     * 底部全局总控：有设备开启时执行“一键全关”，全关状态时执行“一键唤醒”恢复回家场景
     */
    private fun setupMasterControlListener() {
        binding.btnMasterToggle.setOnClickListener {
            if (hasAnyActiveDevice()) {
                uiState = uiState.copy(
                    selectedScene = null,
                    isLightOn = false,
                    lightBrightness = 0,
                    isAcOn = false,
                    curtainState = CurtainState.CLOSED,
                    isPurifierOn = false
                )
                renderUi()
            } else {
                applyScene(SceneMode.HOME)
            }
        }
    }

    private fun hasAnyActiveDevice(): Boolean {
        return uiState.isLightOn ||
            uiState.isAcOn ||
            uiState.isPurifierOn ||
            uiState.curtainState != CurtainState.CLOSED
    }

    private fun countRunningDevices(): Int {
        var count = 0
        if (uiState.isLightOn) count++
        if (uiState.isAcOn) count++
        if (uiState.curtainState != CurtainState.CLOSED) count++
        if (uiState.isPurifierOn) count++
        return count
    }

    /**
     * 统一渲染整页视图状态
     */
    private fun renderUi() {
        isRenderingUi = true

        renderHeaderAndHero()
        renderSceneBar()
        renderLightCard()
        renderAcCard()
        renderCurtainCard()
        renderPurifierCard()
        renderBottomMasterBar()

        isRenderingUi = false
    }

    private fun renderHeaderAndHero() {
        val runningCount = countRunningDevices()

        binding.tvSceneIndicator.text = uiState.selectedScene?.label ?: "自定义状态"
        binding.tvEnvTemp.text = "${uiState.indoorTemp}°C"
        binding.tvEnvHumidity.text = "${uiState.humidity}%"
        binding.tvEnvAirBadge.text = uiState.airQualityBadge
        binding.tvEnvPmDetail.text = uiState.airQualityShort
        binding.tvEnvOnlineCount.text = "${uiState.onlineDeviceTotal} 台在线"

        binding.tvEnvComfortHint.text = when {
            !hasAnyActiveDevice() -> "全屋离家节能待机中"
            uiState.isAcOn && uiState.acTargetTemp <= 23 -> "清凉舒爽 · 空调制冷调温中"
            else -> "体感温和 · 适宜居家休闲"
        }

        binding.tvRunningDevicesHint.text = if (runningCount > 0) {
            "$runningCount 台运行中"
        } else {
            "全部待机"
        }
        binding.tvRunningDevicesHint.setTextColor(
            ContextCompat.getColor(
                this,
                if (runningCount > 0) R.color.brand_primary else R.color.text_tertiary
            )
        )
    }

    private fun renderSceneBar() {
        styleSceneCard(
            container = binding.btnSceneHome,
            titleView = binding.tvSceneHomeTitle,
            descView = binding.tvSceneHomeDesc,
            isSelected = uiState.selectedScene == SceneMode.HOME
        )
        styleSceneCard(
            container = binding.btnSceneMovie,
            titleView = binding.tvSceneMovieTitle,
            descView = binding.tvSceneMovieDesc,
            isSelected = uiState.selectedScene == SceneMode.MOVIE
        )
        styleSceneCard(
            container = binding.btnSceneGuest,
            titleView = binding.tvSceneGuestTitle,
            descView = binding.tvSceneGuestDesc,
            isSelected = uiState.selectedScene == SceneMode.GUEST
        )
        styleSceneCard(
            container = binding.btnSceneSleep,
            titleView = binding.tvSceneSleepTitle,
            descView = binding.tvSceneSleepDesc,
            isSelected = uiState.selectedScene == SceneMode.SLEEP
        )
    }

    private fun styleSceneCard(
        container: LinearLayout,
        titleView: TextView,
        descView: TextView,
        isSelected: Boolean
    ) {
        container.setBackgroundResource(
            if (isSelected) R.drawable.bg_scene_active else R.drawable.bg_scene_inactive
        )
        titleView.setTextColor(
            ContextCompat.getColor(
                this,
                if (isSelected) R.color.text_on_dark else R.color.text_primary
            )
        )
        descView.setTextColor(
            ContextCompat.getColor(
                this,
                if (isSelected) R.color.text_on_dark_muted else R.color.text_secondary
            )
        )
    }

    private fun renderLightCard() {
        val active = uiState.isLightOn && uiState.lightBrightness > 0
        binding.cardLight.setBackgroundResource(
            if (active) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.flLightIcon.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_light_soft else R.color.icon_inactive_bg
            )
        )
        ImageViewCompat.setImageTintList(
            binding.ivLightIcon,
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this,
                    if (active) R.color.accent_light else R.color.icon_inactive_tint
                )
            )
        )

        binding.switchLight.isChecked = active
        binding.seekBarLight.progress = if (active) uiState.lightBrightness else 0
        binding.seekBarLight.alpha = if (active) 1.0f else 0.55f

        binding.tvLightPercent.text = if (active) "${uiState.lightBrightness}%" else "0%"
        binding.tvLightPercent.setTextColor(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_light else R.color.text_tertiary
            )
        )
        binding.tvLightStatus.text = when {
            !active -> "已关闭 · 轻滑亮度条可唤醒"
            uiState.lightBrightness <= 25 -> "已开启 · 柔和夜灯氛围"
            uiState.lightBrightness <= 75 -> "已开启 · 舒适日常照明"
            else -> "已开启 · 明亮通透全光"
        }
    }

    private fun renderAcCard() {
        val active = uiState.isAcOn
        binding.cardAc.setBackgroundResource(
            if (active) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.flAcIcon.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_ac_soft else R.color.icon_inactive_bg
            )
        )
        ImageViewCompat.setImageTintList(
            binding.ivAcIcon,
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this,
                    if (active) R.color.accent_ac else R.color.icon_inactive_tint
                )
            )
        )

        binding.switchAc.isChecked = active
        binding.tvAcTargetTemp.text = "${uiState.acTargetTemp}°C"
        binding.tvAcTargetTemp.setTextColor(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_ac else R.color.text_tertiary
            )
        )

        val canDecrease = uiState.acTargetTemp > MIN_AC_TEMP
        val canIncrease = uiState.acTargetTemp < MAX_AC_TEMP
        binding.btnAcMinus.alpha = if (active && canDecrease) 1.0f else 0.45f
        binding.btnAcPlus.alpha = if (active && canIncrease) 1.0f else 0.45f

        binding.tvAcStatus.text = when {
            !active -> "已待机 · 点击加减键快速开启"
            uiState.acTargetTemp < uiState.indoorTemp -> "制冷运行中 · 柔风防直吹"
            uiState.acTargetTemp > uiState.indoorTemp -> "节能微风 · 轻柔恒温"
            else -> "智能恒温运行中"
        }
    }

    private fun renderCurtainCard() {
        val isClosed = uiState.curtainState == CurtainState.CLOSED
        binding.cardCurtain.setBackgroundResource(
            if (!isClosed) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.flCurtainIcon.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (!isClosed) R.color.accent_curtain_soft else R.color.icon_inactive_bg
            )
        )
        ImageViewCompat.setImageTintList(
            binding.ivCurtainIcon,
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this,
                    if (!isClosed) R.color.accent_curtain else R.color.icon_inactive_tint
                )
            )
        )

        when (uiState.curtainState) {
            CurtainState.OPEN -> {
                binding.tvCurtainBadge.text = "全开"
                binding.tvCurtainBadge.setTextColor(ContextCompat.getColor(this, R.color.accent_curtain))
                binding.tvCurtainStatus.text = "已完全展开 · 自然采光"
            }

            CurtainState.PAUSED -> {
                binding.tvCurtainBadge.text = "已暂停"
                binding.tvCurtainBadge.setTextColor(ContextCompat.getColor(this, R.color.accent_curtain))
                binding.tvCurtainStatus.text = "暂停于半开位置 · 柔化光线"
            }

            CurtainState.CLOSED -> {
                binding.tvCurtainBadge.text = "全合"
                binding.tvCurtainBadge.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
                binding.tvCurtainStatus.text = "已完全闭合 · 隐私遮光"
            }
        }

        styleSegmentTab(
            tab = binding.btnCurtainOpen,
            isSelected = uiState.curtainState == CurtainState.OPEN,
            activeColorRes = R.color.accent_curtain
        )
        styleSegmentTab(
            tab = binding.btnCurtainPause,
            isSelected = uiState.curtainState == CurtainState.PAUSED,
            activeColorRes = R.color.accent_curtain
        )
        styleSegmentTab(
            tab = binding.btnCurtainClose,
            isSelected = uiState.curtainState == CurtainState.CLOSED,
            activeColorRes = R.color.accent_curtain
        )
    }

    private fun renderPurifierCard() {
        val active = uiState.isPurifierOn
        binding.cardPurifier.setBackgroundResource(
            if (active) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.flPurifierIcon.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_purifier_soft else R.color.icon_inactive_bg
            )
        )
        ImageViewCompat.setImageTintList(
            binding.ivPurifierIcon,
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this,
                    if (active) R.color.accent_purifier else R.color.icon_inactive_tint
                )
            )
        )

        binding.switchPurifier.isChecked = active
        binding.llPurifierModes.alpha = if (active) 1.0f else 0.6f

        binding.tvPurifierStatus.text = if (!active) {
            "已待机 · 点击档位可直接唤醒"
        } else {
            when (uiState.purifierMode) {
                PurifierMode.AUTO -> "自动巡航 · 滤芯寿命 92%"
                PurifierMode.SILENT -> "静音运行 22dB · 滤芯 92%"
                PurifierMode.TURBO -> "强劲速净循环中 · 滤芯 92%"
            }
        }

        styleSegmentTab(
            tab = binding.btnPurifierAuto,
            isSelected = active && uiState.purifierMode == PurifierMode.AUTO,
            activeColorRes = R.color.accent_purifier
        )
        styleSegmentTab(
            tab = binding.btnPurifierSilent,
            isSelected = active && uiState.purifierMode == PurifierMode.SILENT,
            activeColorRes = R.color.accent_purifier
        )
        styleSegmentTab(
            tab = binding.btnPurifierTurbo,
            isSelected = active && uiState.purifierMode == PurifierMode.TURBO,
            activeColorRes = R.color.accent_purifier
        )
    }

    private fun styleSegmentTab(
        tab: TextView,
        isSelected: Boolean,
        @ColorRes activeColorRes: Int
    ) {
        if (isSelected) {
            tab.setBackgroundResource(R.drawable.bg_segment_selected)
            tab.setTextColor(ContextCompat.getColor(this, activeColorRes))
            tab.setTypeface(null, Typeface.BOLD)
        } else {
            tab.background = null
            tab.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            tab.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun renderBottomMasterBar() {
        val anyActive = hasAnyActiveDevice()
        val runningCount = countRunningDevices()
        val estimatedPowerKw = calculateEstimatedPowerKw()

        binding.viewStatusDot.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (anyActive) R.color.accent_purifier else R.color.icon_inactive_tint
            )
        )

        if (anyActive) {
            binding.tvBottomSummaryTitle.text = "客厅设备运行中"
            binding.tvBottomSummarySubtitle.text = String.format(
                Locale.CHINA,
                "%d 台核心设备活动 · 预计功率 %.2f kW",
                runningCount,
                estimatedPowerKw
            )
            binding.tvMasterBtnText.text = "一键全关"
            binding.btnMasterToggle.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.master_off_danger)
            )
        } else {
            binding.tvBottomSummaryTitle.text = "全屋设备已休眠"
            binding.tvBottomSummarySubtitle.text = "灯光、空调、净化器已关 · 窗帘已闭合"
            binding.tvMasterBtnText.text = "一键唤醒"
            binding.btnMasterToggle.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.master_wake_primary)
            )
        }
    }

    private fun calculateEstimatedPowerKw(): Double {
        var power = 0.0
        if (uiState.isLightOn) {
            power += 0.05 * (uiState.lightBrightness / 100.0)
        }
        if (uiState.isAcOn) {
            power += 0.95
        }
        if (uiState.curtainState != CurtainState.CLOSED) {
            power += 0.01
        }
        if (uiState.isPurifierOn) {
            power += when (uiState.purifierMode) {
                PurifierMode.AUTO -> 0.04
                PurifierMode.SILENT -> 0.02
                PurifierMode.TURBO -> 0.08
            }
        }
        return power
    }

    companion object {
        private const val MIN_AC_TEMP = 16
        private const val MAX_AC_TEMP = 30
    }
}

enum class SceneMode(val label: String) {
    HOME("回家模式"),
    MOVIE("观影模式"),
    GUEST("会客模式"),
    SLEEP("睡眠模式")
}

enum class CurtainState {
    OPEN,
    PAUSED,
    CLOSED
}

enum class PurifierMode {
    AUTO,
    SILENT,
    TURBO
}

data class LivingRoomUiState(
    val indoorTemp: Int,
    val humidity: Int,
    val airQualityBadge: String,
    val airQualityShort: String,
    val onlineDeviceTotal: Int,
    val selectedScene: SceneMode?,
    val isLightOn: Boolean,
    val lightBrightness: Int,
    val isAcOn: Boolean,
    val acTargetTemp: Int,
    val curtainState: CurtainState,
    val isPurifierOn: Boolean,
    val purifierMode: PurifierMode
)
```