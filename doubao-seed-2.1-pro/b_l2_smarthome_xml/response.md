---
### 设计思路
整体采用「雾感蓝紫渐变+浅灰页面底+纯白圆角卡片」的柔和智能家居设计语言，统一遵循8dp间距网格、16dp卡片圆角规范，通过阴影层级划分功能区域，兼顾美观与操作效率。顶部固定渐变标题栏整合四组核心环境数据，白色文字与渐变背景形成清晰对比，底部大圆角弱化边界感，底部固定操作栏适配全面屏手势，一键总控符合单手操作逻辑。快捷场景采用横向胶囊标签设计，选中态主色填充高亮，点击直接联动所有设备恢复场景预设值，手动调整设备后自动取消场景选中，交互符合真实产品逻辑。双列设备卡片为每个设备分配专属低饱和主题色，开启时彩色、关闭时灰化的视觉反馈清晰，不同设备根据功能定制控件（滑块/加减按钮/三态按钮/档位选择），保证操作直觉化。所有可交互元素均添加按压态反馈，数值修改实时更新，顶部在线设备数静态展示（设备关机不离线）、底部运行设备数实时统计，数据逻辑符合真实智能家居产品定义。

---
### 前置配置
模块`build.gradle`需开启ViewBinding并依赖Material组件库（新版Android Studio新建项目默认已配置）：
```gradle
android {
    buildFeatures {
        viewBinding true
    }
}
dependencies {
    implementation 'com.google.android.material:material:1.11.0'
}
```

---
## 完整代码文件
### 1. res/values/colors.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="primary">#5570F1</color>
    <color name="primary_light">#9164F4</color>
    <color name="page_bg">#F5F7FA</color>
    <color name="white">#FFFFFFFF</color>
    <color name="text_primary">#1E2026</color>
    <color name="text_secondary">#70757F</color>
    <color name="text_disable">#B4B9C2</color>
    <color name="input_bg">#EEF1F6</color>
    <color name="light_yellow">#FFB72E</color>
    <color name="ac_blue">#35B8F7</color>
    <color name="curtain_purple">#A47FF2</color>
    <color name="purifier_green">#2ECE92</color>
</resources>
```

### 2. res/color/scene_text_color.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_activated="true" android:color="@android:color/white"/>
    <item android:state_pressed="true" android:color="@color/text_secondary"/>
    <item android:color="@color/text_secondary"/>
</selector>
```

### 3. 背景类Drawable
#### res/drawable/bg_top_header.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:startColor="@color/primary"
        android:endColor="@color/primary_light"
        android:type="linear"/>
    <corners
        android:bottomLeftRadius="28dp"
        android:bottomRightRadius="28dp"/>
</shape>
```

#### res/drawable/bg_scene_item.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_activated="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/primary"/>
            <corners android:radius="20dp"/>
        </shape>
    </item>
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="#DDE2EF"/>
            <corners android:radius="20dp"/>
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/input_bg"/>
            <corners android:radius="20dp"/>
        </shape>
    </item>
</selector>
```

#### res/drawable/bg_circle_button.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="oval">
            <solid android:color="#E4E7ED"/>
        </shape>
    </item>
    <item android:state_enabled="false">
        <shape android:shape="oval">
            <solid android:color="#F0F1F5"/>
        </shape>
    </item>
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/input_bg"/>
        </shape>
    </item>
</selector>
```

#### res/drawable/bg_capsule_button.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="#E4E7ED"/>
            <corners android:radius="10dp"/>
        </shape>
    </item>
    <item android:state_enabled="false">
        <shape android:shape="rectangle">
            <solid android:color="#F0F1F5"/>
            <corners android:radius="10dp"/>
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/input_bg"/>
            <corners android:radius="10dp"/>
        </shape>
    </item>
</selector>
```

#### res/drawable/bg_master_button.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <gradient
                android:angle="0"
                android:startColor="#3D5BEE"
                android:endColor="#7A4BE5"/>
            <corners android:radius="28dp"/>
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="0"
                android:startColor="@color/primary"
                android:endColor="@color/primary_light"/>
            <corners android:radius="28dp"/>
        </shape>
    </item>
</selector>
```

#### res/drawable/bg_bottom_bar.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white"/>
    <corners
        android:topLeftRadius="20dp"
        android:topRightRadius="20dp"/>
</shape>
```

### 4. 图标类Vector Drawable
#### res/drawable/ic_temp.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M15,13V5c0,-1.66 -1.34,-3 -3,-3S9,3.34 9,5v8c-1.21,0.91 -2,2.37 -2,4 0,2.76 2.24,5 5,5s5,-2.24 5,-5c0,-1.63 -0.79,-3.09 -2,-4zM11,5c0,-0.55 0.45,-1 1,-1s1,0.45 1,1h-1v1h1v2h-1v1h1v2h-2V5z"/>
</vector>
```

#### res/drawable/ic_humidity.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,2c-5.33,4.55 -8,8.48 -8,11.8 0,4.98 3.8,8.2 8,8.2s8,-3.22 8,-8.2c0,-3.32 -2.67,-7.25 -8,-11.8z"/>
</vector>
```

#### res/drawable/ic_air.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M17,8C8,10 5.9,16.17 3.82,21.34l1.89,0.66L6.16,21h11.15c2.67,-0.03 5.09,-1.4 6.39,-3.55C23.12,17.46 20.51,7.87 17,8zM10,19c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2 2,0.9 2,2 -0.9,2 -2,2zM17,15c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2 2,0.9 2,2 -0.9,2 -2,2z"/>
</vector>
```

#### res/drawable/ic_device.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M17,1H7C5.9,1 5,1.9 5,3v18c0,1.1 0.9,2 2,2h10c1.1,0 2,-0.9 2,-2V3C19,1.9 18.1,1 17,1zM12,22c-0.83,0 -1.5,-0.67 -1.5,-1.5s0.67,-1.5 1.5,-1.5 1.5,0.67 1.5,1.5 -0.67,1.5 -1.5,1.5zM17,18H7V4h10V18z"/>
</vector>
```

#### res/drawable/ic_notification.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,22c1.1,0 2,-0.9 2,-2h-4c0,1.1 0.89,2 2,2zM18,16v-5c0,-3.07 -1.64,-5.64 -4.5,-6.32V4c0,-0.83 -0.67,-1.5 -1.5,-1.5s-1.5,0.67 -1.5,1.5v0.68C7.63,5.36 6,7.92 6,11v5l-2,2v1h16v-1l-2,-2z"/>
</vector>
```

#### res/drawable/ic_setting.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M19.43,12.98c0.04,-0.32 0.07,-0.64 0.07,-0.98s-0.03,-0.66 -0.07,-0.98l2.11,-1.65c0.19,-0.15 0.24,-0.42 0.12,-0.64l-2,-3.46c-0.12,-0.22 -0.39,-0.3 -0.61,-0.22l-2.49,1c-0.52,-0.4 -1.08,-0.73 -1.69,-0.98l-0.38,-2.65C14.46,1.18 14.25,1 14,1h-4c-0.25,0 -0.46,0.18 -0.49,0.42l-0.38,2.65c-0.61,0.25 -1.17,0.59 -1.69,0.98l-2.49,-1c-0.23,-0.09 -0.49,0 -0.61,0.22l-2,3.46c-0.13,0.22 -0.07,0.49 0.12,0.64l2.11,1.65c-0.04,0.32 -0.07,0.65 -0.07,0.98s0.03,0.66 0.07,0.98l-2.11,1.65c-0.19,0.15 -0.24,0.42 -0.12,0.64l2,3.46c0.12,0.22 0.39,0.3 0.61,0.22l2.49,-1c0.52,0.4 1.08,0.73 1.69,0.98l0.38,2.65c0.03,0.24 0.24,0.42 0.49,0.42h4c0.25,0 0.46,-0.18 0.49,-0.42l0.38,-2.65c0.61,-0.25 1.17,-0.59 1.69,-0.98l2.49,1c0.23,0.09 0.49,0 0.61,-0.22l2,-3.46c0.12,-0.22 0.07,-0.49 -0.12,-0.64l-2.11,-1.65zM12,15.5c-1.93,0 -3.5,-1.57 -3.5,-3.5s1.57,-3.5 3.5,-3.5 3.5,1.57 3.5,3.5 -1.57,3.5 -3.5,3.5z"/>
</vector>
```

#### res/drawable/ic_home.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z"/>
</vector>
```

#### res/drawable/ic_movie.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M18,4l2,4h-3l-2,-4h-2l2,4h-3l-2,-4H8l2,4H7L5,4H4c-1.1,0 -1.99,0.9 -1.99,2L2,18c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V4h-4z"/>
</vector>
```

#### res/drawable/ic_guest.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M16,11c1.66,0 2.99,-1.34 2.99,-3S17.66,5 16,5c-1.66,0 -3,1.34 -3,3s1.34,3 3,3zM8,11c1.66,0 2.99,-1.34 2.99,-3S9.66,5 8,5C6.34,5 5,6.34 5,8s1.34,3 3,3zm0,2c-2.33,0 -7,1.17 -7,3.5V19h14v-2.5c0,-2.33 -4.67,-3.5 -7,-3.5zm8,0c-0.29,0 -0.62,0.02 -0.97,0.05 1.16,0.84 1.97,1.97 1.97,3.45V19h6v-2.5c0,-2.33 -4.67,-3.5 -7,-3.5z"/>
</vector>
```

#### res/drawable/ic_sleep.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,3c-4.97,0 -9,4.03 -9,9s4.03,9 9,9 9,-4.03 9,-9c0,-0.46 -0.04,-0.92 -0.1,-1.36 -0.98,1.37 -2.58,2.26 -4.4,2.26 -2.98,0 -5.4,-2.42 -5.4,-5.4 0,-1.81 0.89,-3.42 2.26,-4.4 -0.44,-0.06 -0.9,-0.1 -1.36,-0.1z"/>
</vector>
```

#### res/drawable/ic_light.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9V21zM12,2c-3.86,0 -7,3.14 -7,7 0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74 0,-3.86 -3.14,-7 -7,-7z"/>
</vector>
```

#### res/drawable/ic_ac.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M22,11h-4.17l3.24,-3.24c0.39,-0.39 0.39,-1.02 0,-1.41 -0.39,-0.39 -1.02,-0.39 -1.41,0L13,10.17V6c0,-0.55 -0.45,-1 -1,-1s-1,0.45 -1,1v4.17L4.34,6.34c-0.39,-0.39 -1.02,-0.39 -1.41,0 -0.39,0.39 -0.39,1.02 0,1.41L6.17,11H2c-0.55,0 -1,0.45 -1,1s0.45,1 1,1h4.17l-3.24,3.24c-0.39,0.39 -0.39,1.02 0,1.41 0.2,0.2 0.45,0.29 0.71,0.29s0.51,-0.1 0.71,-0.29L10,13.83V18c0,0.55 0.45,1 1,1s1,-0.45 1,-1v-4.17l6.66,6.66c0.2,0.2 0.45,0.29 0.71,0.29s0.51,-0.1 0.71,-0.29c0.39,-0.39 0.39,-1.02 0,-1.41L17.83,13H22c0.55,0 1,-0.45 1,-1s-0.45,-1 -1,-1z"/>
</vector>
```

#### res/drawable/ic_curtain.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M6,2h12v2h-1v16h1v2H6v-2h1V4H6V2zM8,4v16h3V4H8zM13,4v16h3V4h-3z"/>
</vector>
```

#### res/drawable/ic_purifier.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,11c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zm7,-1.74c-0.53,-0.28 -1.11,-0.46 -1.7,-0.55 0.43,-1.21 0.25,-2.61 -0.62,-3.48 -0.99,-0.99 -2.63,-1.08 -3.76,-0.29 0.25,-0.59 0.28,-1.27 0,-1.9C12.65,2.41 12,0 12,0S11.35,2.41 11.08,3.04c-0.28,0.63 -0.25,1.31 0,1.9 -1.13,-0.79 -2.77,-0.7 -3.76,0.29 -0.87,0.87 -1.05,2.27 -0.62,3.48 -0.59,0.09 -1.17,0.27 -1.7,0.55C4.39,9.62 3,10.73 3,12s1.39,2.38 2,2.74c0.53,0.28 1.11,0.46 1.7,0.55 -0.43,1.21 -0.25,2.61 0.62,3.48 0.51,0.51 1.19,0.77 1.87,0.77 0.67,0 1.33,-0.25 1.89,-0.48 -0.25,0.59 -0.28,1.27 0,1.9C11.35,21.59 12,24 12,24s0.65,-2.41 0.92,-3.04c0.28,-0.63 0.25,-1.31 0,-1.9 0.56,0.23 1.22,0.48 1.89,0.48 0.68,0 1.36,-0.26 1.87,-0.77 0.87,-0.87 1.05,-2.27 0.62,-3.48 0.59,-0.09 1.17,-0.27 1.7,-0.55 0.61,-0.36 2,-1.47 2,-2.74s-1.39,-2.38 -2,-2.74z"/>
</vector>
```

#### res/drawable/ic_minus.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M19,13H5v-2h14v2z"/>
</vector>
```

#### res/drawable/ic_plus.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/>
</vector>
```

#### res/drawable/ic_power.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M13,3h-2v10h2V3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.41L6.17,5.17C4.23,6.83 3,9.24 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.76 -1.23,-5.17 -3.17,-6.83z"/>
</vector>
```

### 5. 列表Item布局
#### res/layout/item_scene.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:gravity="center"
    android:paddingHorizontal="18dp"
    android:paddingVertical="10dp"
    android:background="@drawable/bg_scene_item"
    android:clickable="true"
    android:focusable="true">

    <ImageView
        android:id="@+id/iv_scene_icon"
        android:layout_width="20dp"
        android:layout_height="20dp"
        android:layout_marginEnd="6dp"
        android:src="@drawable/ic_home"
        android:imageTintList="@color/scene_text_color"
        tools:ignore="UseAppTint"/>

    <TextView
        android:id="@+id/tv_scene_name"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="回家"
        android:textSize="14sp"
        android:textStyle="500"
        android:textColor="@color/scene_text_color"
        tools:text="场景名称"/>

</LinearLayout>
```

### 6. 主页面布局
#### res/layout/activity_main.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_bg"
    android:fitsSystemWindows="false"
    tools:context=".MainActivity">

    <!-- 顶部渐变区域 -->
    <LinearLayout
        android:id="@+id/ll_header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:background="@drawable/bg_top_header"
        android:paddingStart="20dp"
        android:paddingEnd="20dp"
        android:paddingBottom="28dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center_vertical"
            android:layout_marginTop="24dp">

            <TextView
                android:id="@+id/tv_room_name"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:text="客厅"
                android:textColor="@color/white"
                android:textSize="26sp"
                android:textStyle="bold"/>

            <ImageView
                android:id="@+id/iv_notification"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:layout_marginEnd="20dp"
                android:src="@drawable/ic_notification"
                android:imageTint="@color/white"
                android:background="?selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="通知"/>

            <ImageView
                android:id="@+id/iv_setting"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:src="@drawable/ic_setting"
                android:imageTint="@color/white"
                android:background="?selectableItemBackgroundBorderless"
                android:clickable="true"
                android:contentDescription="设置"/>

        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:layout_marginTop="32dp"
            android:weightSum="4">

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical"
                android:gravity="center">

                <ImageView
                    android:id="@+id/iv_env_temp"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:src="@drawable/ic_temp"
                    android:imageTint="@color/white"
                    android:contentDescription="温度"/>

                <TextView
                    android:id="@+id/tv_env_temp"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="24°"
                    android:textColor="@color/white"
                    android:textSize="18sp"
                    android:textStyle="bold"/>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="温度"
                    android:textColor="#CCFFFFFF"
                    android:textSize="12sp"/>

            </LinearLayout>

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical"
                android:gravity="center">

                <ImageView
                    android:id="@+id/iv_env_humidity"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:src="@drawable/ic_humidity"
                    android:imageTint="@color/white"
                    android:contentDescription="湿度"/>

                <TextView
                    android:id="@+id/tv_env_humidity"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="52%"
                    android:textColor="@color/white"
                    android:textSize="18sp"
                    android:textStyle="bold"/>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="湿度"
                    android:textColor="#CCFFFFFF"
                    android:textSize="12sp"/>

            </LinearLayout>

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical"
                android:gravity="center">

                <ImageView
                    android:id="@+id/iv_env_air"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:src="@drawable/ic_air"
                    android:imageTint="@color/white"
                    android:contentDescription="空气质量"/>

                <TextView
                    android:id="@+id/tv_env_pm"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="优"
                    android:textColor="@color/white"
                    android:textSize="18sp"
                    android:textStyle="bold"/>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="PM2.5"
                    android:textColor="#CCFFFFFF"
                    android:textSize="12sp"/>

            </LinearLayout>

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical"
                android:gravity="center">

                <ImageView
                    android:id="@+id/iv_env_online"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:src="@drawable/ic_device"
                    android:imageTint="@color/white"
                    android:contentDescription="在线设备"/>

                <TextView
                    android:id="@+id/tv_online_count"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="4"
                    android:textColor="@color/white"
                    android:textSize="18sp"
                    android:textStyle="bold"/>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="在线设备"
                    android:textColor="#CCFFFFFF"
                    android:textSize="12sp"/>

            </LinearLayout>

        </LinearLayout>

    </LinearLayout>

    <!-- 底部操作栏 -->
    <LinearLayout
        android:id="@+id/ll_bottom_bar"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:background="@drawable/bg_bottom_bar"
        android:padding="20dp"
        android:elevation="12dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="全屋设备"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="500"/>

            <TextView
                android:id="@+id/tv_running_count"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="4 台设备运行中"
                android:textColor="@color/text_secondary"
                android:textSize="12sp"/>

        </LinearLayout>

        <LinearLayout
            android:id="@+id/btn_master"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center"
            android:paddingStart="24dp"
            android:paddingEnd="24dp"
            android:paddingTop="14dp"
            android:paddingBottom="14dp"
            android:background="@drawable/bg_master_button"
            android:clickable="true"
            android:focusable="true">

            <ImageView
                android:layout_width="20dp"
                android:layout_height="20dp"
                android:layout_marginEnd="8dp"
                android:src="@drawable/ic_power"
                android:imageTint="@color/white"
                android:contentDescription="总开关"/>

            <TextView
                android:id="@+id/tv_master_text"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="一键总关"
                android:textColor="@color/white"
                android:textSize="15sp"
                android:textStyle="500"/>

        </LinearLayout>

    </LinearLayout>

    <!-- 中间可滚动内容 -->
    <androidx.core.widget.NestedScrollView
        android:id="@+id/nsv_content"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintTop_toBottomOf="@id/ll_header"
        app:layout_constraintBottom_toTopOf="@id/ll_bottom_bar"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingTop="20dp"
            android:paddingBottom="16dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center_vertical"
                android:paddingStart="20dp"
                android:paddingEnd="20dp">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="快捷场景"
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold"/>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="更多"
                    android:textColor="@color/text_secondary"
                    android:textSize="14sp"
                    android:padding="4dp"
                    android:background="?selectableItemBackgroundBorderless"
                    android:clickable="true"/>

            </LinearLayout>

            <HorizontalScrollView
                android:id="@+id/hsv_scene"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:overScrollMode="never"
                android:scrollbars="none">

                <LinearLayout
                    android:id="@+id/ll_scene_container"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal"
                    android:paddingStart="20dp"
                    android:paddingEnd="20dp">

                    <include
                        android:id="@+id/scene_home"
                        layout="@layout/item_scene"
                        android:layout_marginEnd="12dp"/>

                    <include
                        android:id="@+id/scene_movie"
                        layout="@layout/item_scene"
                        android:layout_marginEnd="12dp"/>

                    <include
                        android:id="@+id/scene_guest"
                        layout="@layout/item_scene"
                        android:layout_marginEnd="12dp"/>

                    <include
                        android:id="@+id/scene_sleep"
                        layout="@layout/item_scene"/>

                </LinearLayout>

            </HorizontalScrollView>

            <TextView
                android:id="@+id/tv_device_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:layout_marginStart="20dp"
                android:text="我的设备"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold"/>

            <GridLayout
                android:id="@+id/gl_devices"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:columnCount="2"
                android:layout_marginTop="8dp"
                android:padding="12dp">

                <!-- 主灯卡片 -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_light"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_columnWeight="1"
                    android:layout_margin="8dp"
                    app:cardCornerRadius="16dp"
                    app:cardElevation="2dp"
                    app:cardBackgroundColor="@color/white">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:padding="16dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal"
                            android:gravity="center_vertical">

                            <ImageView
                                android:id="@+id/iv_light_icon"
                                android:layout_width="28dp"
                                android:layout_height="28dp"
                                android:src="@drawable/ic_light"
                                android:imageTint="@color/light_yellow"
                                android:contentDescription="主灯"/>

                            <LinearLayout
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:layout_marginStart="12dp"
                                android:orientation="vertical">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="主灯"
                                    android:textColor="@color/text_primary"
                                    android:textSize="16sp"
                                    android:textStyle="500"/>

                                <TextView
                                    android:id="@+id/tv_light_status"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:layout_marginTop="2dp"
                                    android:text="已开启"
                                    android:textColor="@color/text_secondary"
                                    android:textSize="12sp"/>

                            </LinearLayout>

                            <com.google.android.material.materialswitch.MaterialSwitch
                                android:id="@+id/sw_light"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"/>

                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal"
                            android:layout_marginTop="16dp"
                            android:gravity="center_vertical">

                            <TextView
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:text="亮度"
                                android:textColor="@color/text_secondary"
                                android:textSize="12sp"/>

                            <TextView
                                android:id="@+id/tv_light_brightness"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="80%"
                                android:textColor="@color/text_secondary"
                                android:textSize="12sp"/>

                        </LinearLayout>

                        <com.google.android.material.slider.Slider
                            android:id="@+id/slider_light"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:valueFrom="0"
                            android:valueTo="100"
                            android:stepSize="1"
                            android:value="80"
                            app:tickVisible="false"
                            app:labelBehavior="gone"
                            app:trackHeight="4dp"
                            app:thumbRadius="8dp"/>

                    </LinearLayout>

                </com.google.android.material.card.MaterialCardView>

                <!-- 空调卡片 -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_ac"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_columnWeight="1"
                    android:layout_margin="8dp"
                    app:cardCornerRadius="16dp"
                    app:cardElevation="2dp"
                    app:cardBackgroundColor="@color/white">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:padding="16dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal"
                            android:gravity="center_vertical">

                            <ImageView
                                android:id="@+id/iv_ac_icon"
                                android:layout_width="28dp"
                                android:layout_height="28dp"
                                android:src="@drawable/ic_ac"
                                android:imageTint="@color/ac_blue"
                                android:contentDescription="空调"/>

                            <LinearLayout
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:layout_marginStart="12dp"
                                android:orientation="vertical">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="空调"
                                    android:textColor="@color/text_primary"
                                    android:textSize="16sp"
                                    android:textStyle="500"/>

                                <TextView
                                    android:id="@+id/tv_ac_status"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:layout_marginTop="2dp"
                                    android:text="已开启 · 制冷"
                                    android:textColor="@color/text_secondary"
                                    android:textSize="12sp"/>

                            </LinearLayout>

                            <com.google.android.material.materialswitch.MaterialSwitch
                                android:id="@+id/sw_ac"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"/>

                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal"
                            android:layout_marginTop="16dp"
                            android:gravity="center_vertical">

                            <LinearLayout
                                android:id="@+id/btn_ac_minus"
                                android:layout_width="40dp"
                                android:layout_height="40dp"
                                android:gravity="center"
                                android:background="@drawable/bg_circle_button"
                                android:clickable="true"
                                android:focusable="true">

                                <ImageView
                                    android:id="@+id/iv_minus"
                                    android:layout_width="20dp"
                                    android:layout_height="20dp"
                                    android:src="@drawable/ic_minus"
                                    android:contentDescription="降温"/>

                            </LinearLayout>

                            <TextView
                                android:id="@+id/tv_ac_temp"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:gravity="center"
                                android:text="26°"
                                android:textColor="@color/text_primary"
                                android:textSize="28sp"
                                android:textStyle="bold"/>

                            <LinearLayout
                                android:id="@+id/btn_ac_plus"
                                android:layout_width="40dp"
                                android:layout_height="40dp"
                                android:gravity="center"
                                android:background="@drawable/bg_circle_button"
                                android:clickable="true"
                                android:focusable="true">

                                <ImageView
                                    android:id="@+id/iv_plus"
                                    android:layout_width="20dp"
                                    android:layout_height="20dp"
                                    android:src="@drawable/ic_plus"
                                    android:contentDescription="升温"/>

                            </LinearLayout>

                        </LinearLayout>

                    </LinearLayout>

                </com.google.android.material.card.MaterialCardView>

                <!-- 窗帘卡片 -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_curtain"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_columnWeight="1"
                    android:layout_margin="8dp"
                    app:cardCornerRadius="16dp"
                    app:cardElevation="2dp"
                    app:cardBackgroundColor="@color/white">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:padding="16dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal"
                            android:gravity="center_vertical">

                            <ImageView
                                android:id="@+id/iv_curtain_icon"
                                android:layout_width="28dp"
                                android:layout_height="28dp"
                                android:src="@drawable/ic_curtain"
                                android:imageTint="@color/curtain_purple"
                                android:contentDescription="窗帘"/>

                            <LinearLayout
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:layout_marginStart="12dp"
                                android:orientation="vertical">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="电动窗帘"
                                    android:textColor="@color/text_primary"
                                    android:textSize="16sp"
                                    android:textStyle="500"/>

                                <TextView
                                    android:id="@+id/tv_curtain_status"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:layout_marginTop="2dp"
                                    android:text="已打开"
                                    android:textColor="@color/text_secondary"
                                    android:textSize="12sp"/>

                            </LinearLayout>

                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal"
                            android:layout_marginTop="20dp"
                            android:weightSum="3">

                            <LinearLayout
                                android:id="@+id/btn_curtain_open"
                                android:layout_width="0dp"
                                android:layout_height="40dp"
                                android:layout_weight="1"
                                android:layout_marginHorizontal="4dp"
                                android:gravity="center"
                                android:background="@drawable/bg_capsule_button"
                                android:clickable="true"
                                android:focusable="true">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="打开"
                                    android:textColor="@color/text_secondary"
                                    android:textSize="13sp"/>

                            </LinearLayout>

                            <LinearLayout
                                android:id="@+id/btn_curtain_pause"
                                android:layout_width="0dp"
                                android:layout_height="40dp"
                                android:layout_weight="1"
                                android:layout_marginHorizontal="4dp"
                                android:gravity="center"
                                android:background="@drawable/bg_capsule_button"
                                android:clickable="true"
                                android:focusable="true">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="暂停"
                                    android:textColor="@color/text_secondary"
                                    android:textSize="13sp"/>

                            </LinearLayout>

                            <LinearLayout
                                android:id="@+id/btn_curtain_close"
                                android:layout_width="0dp"
                                android:layout_height="40dp"
                                android:layout_weight="1"
                                android:layout_marginHorizontal="4dp"
                                android:gravity="center"
                                android:background="@drawable/bg_capsule_button"
                                android:clickable="true"
                                android:focusable="true">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="关闭"
                                    android:textColor="@color/text_secondary"
                                    android:textSize="13sp"/>

                            </LinearLayout>

                        </LinearLayout>

                    </LinearLayout>

                </com.google.android.material.card.MaterialCardView>

                <!-- 净化器卡片 -->
                <com.google.android.material.card.MaterialCardView
                    android:id="@+id/card_purifier"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_columnWeight="1"
                    android:layout_margin="8dp"
                    app:cardCornerRadius="16dp"
                    app:cardElevation="2dp"
                    app:cardBackgroundColor="@color/white">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:padding="16dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal"
                            android:gravity="center_vertical">

                            <ImageView
                                android:id="@+id/iv_purifier_icon"
                                android:layout_width="28dp"
                                android:layout_height="28dp"
                                android:src="@drawable/ic_purifier"
                                android:imageTint="@color/purifier_green"
                                android:contentDescription="净化器"/>

                            <LinearLayout
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:layout_marginStart="12dp"
                                android:orientation="vertical">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="空气净化器"
                                    android:textColor="@color/text_primary"
                                    android:textSize="16sp"
                                    android:textStyle="500"/>

                                <TextView
                                    android:id="@+id/tv_purifier_status"
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:layout_marginTop="2dp"
                                    android:text="2档 · 净化中"
                                    android:textColor="@color/text_secondary"
                                    android:textSize="12sp"/>

                            </LinearLayout>

                            <com.google.android.material.materialswitch.MaterialSwitch
                                android:id="@+id/sw_purifier"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"/>

                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal"
                            android:layout_marginTop="16dp"
                            android:gravity="center_vertical">

                            <TextView
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:text="档位"
                                android:textColor="@color/text_secondary"
                                android:textSize="12sp"/>

                            <LinearLayout
                                android:id="@+id/btn_purifier_1"
                                android:layout_width="36dp"
                                android:layout_height="32dp"
                                android:layout_marginHorizontal="4dp"
                                android:gravity="center"
                                android:background="@drawable/bg_capsule_button"
                                android:clickable="true"
                                android:focusable="true">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="1"
                                    android:textColor="@color/text_secondary"
                                    android:textSize="12sp"/>

                            </LinearLayout>

                            <LinearLayout
                                android:id="@+id/btn_purifier_2"
                                android:layout_width="36dp"
                                android:layout_height="32dp"
                                android:layout_marginHorizontal="4dp"
                                android:gravity="center"
                                android:background="@drawable/bg_capsule_button"
                                android:clickable="true"
                                android:focusable="true"
                                android:activated="true">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="2"
                                    android:textColor="@color/white"
                                    android:textSize="12sp"/>

                            </LinearLayout>

                            <LinearLayout
                                android:id="@+id/btn_purifier_3"
                                android:layout_width="36dp"
                                android:layout_height="32dp"
                                android:layout_marginHorizontal="4dp"
                                android:gravity="center"
                                android:background="@drawable/bg_capsule_button"
                                android:clickable="true"
                                android:focusable="true">

                                <TextView
                                    android:layout_width="wrap_content"
                                    android:layout_height="wrap_content"
                                    android:text="3"
                                    android:textColor="@color/text_secondary"
                                    android:textSize="12sp"/>

                            </LinearLayout>

                        </LinearLayout>

                    </LinearLayout>

                </com.google.android.material.card.MaterialCardView>

            </GridLayout>

        </LinearLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 7. MainActivity.kt
```kotlin
package com.example.smarthome

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.content.ContextCompat
import com.example.smarthome.databinding.ActivityMainBinding
import com.google.android.material.slider.Slider

class MainActivity : AppCompatActivity() {

    companion object {
        private const val CURTAIN_OPEN = 0
        private const val CURTAIN_PAUSE = 1
        private const val CURTAIN_CLOSE = 2
    }

    private data class DeviceState(
        var lightOn: Boolean = true,
        var lightBrightness: Int = 80,
        var acOn: Boolean = true,
        var acTargetTemp: Int = 26,
        var curtainState: Int = CURTAIN_OPEN,
        var purifierOn: Boolean = true,
        var purifierLevel: Int = 2
    )

    private lateinit var binding: ActivityMainBinding
    private var isUpdating = false
    private val state = DeviceState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 系统栏适配
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = ContextCompat.getColor(this, R.color.white)
        val windowController = WindowCompat.getInsetsController(window, window.decorView)
        windowController.isAppearanceLightStatusBars = false
        windowController.isAppearanceLightNavigationBars = true

        initScenes()
        initViewTint()
        initListeners()

        // 边距适配全面屏
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBarInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.llHeader.updatePadding(top = systemBarInsets.top + dp2px(24f))
            binding.llBottomBar.updatePadding(bottom = systemBarInsets.bottom + dp2px(8f))
            insets
        }

        // 默认加载回家场景
        selectHomeScene(false)
    }

    private fun initScenes() {
        binding.sceneHome.ivSceneIcon.setImageResource(R.drawable.ic_home)
        binding.sceneHome.tvSceneName.text = "回家"

        binding.sceneMovie.ivSceneIcon.setImageResource(R.drawable.ic_movie)
        binding.sceneMovie.tvSceneName.text = "观影"

        binding.sceneGuest.ivSceneIcon.setImageResource(R.drawable.ic_guest)
        binding.sceneGuest.tvSceneName.text = "会客"

        binding.sceneSleep.ivSceneIcon.setImageResource(R.drawable.ic_sleep)
        binding.sceneSleep.tvSceneName.text = "睡眠"
    }

    private fun initViewTint() {
        val trackUnchecked = ContextCompat.getColor(this, R.color.input_bg)
        val secondaryText = ContextCompat.getColor(this, R.color.text_secondary)

        // 主灯控件着色
        val lightColor = ContextCompat.getColor(this, R.color.light_yellow)
        binding.swLight.trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(adjustAlpha(lightColor, 0.4f), trackUnchecked)
        )
        binding.swLight.thumbTintList = ColorStateList.valueOf(lightColor)
        binding.sliderLight.trackColorActive = lightColor
        binding.sliderLight.trackColorInactive = trackUnchecked
        binding.sliderLight.thumbColor = lightColor

        // 空调控件着色
        val acColor = ContextCompat.getColor(this, R.color.ac_blue)
        binding.swAc.trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(adjustAlpha(acColor, 0.4f), trackUnchecked)
        )
        binding.swAc.thumbTintList = ColorStateList.valueOf(acColor)
        binding.ivMinus.imageTintList = ColorStateList.valueOf(secondaryText)
        binding.ivPlus.imageTintList = ColorStateList.valueOf(secondaryText)

        // 窗帘按钮着色
        val curtainColor = ContextCompat.getColor(this, R.color.curtain_purple)
        val curtainBgTint = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_activated), intArrayOf()),
            intArrayOf(curtainColor, trackUnchecked)
        )
        val curtainTextTint = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_activated), intArrayOf()),
            intArrayOf(Color.WHITE, secondaryText)
        )
        listOf(binding.btnCurtainOpen, binding.btnCurtainPause, binding.btnCurtainClose).forEach { btn ->
            btn.backgroundTintList = curtainBgTint
            (btn.getChildAt(0) as? TextView)?.setTextColor(curtainTextTint)
        }

        // 净化器控件着色
        val purifierColor = ContextCompat.getColor(this, R.color.purifier_green)
        binding.swPurifier.trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(adjustAlpha(purifierColor, 0.4f), trackUnchecked)
        )
        binding.swPurifier.thumbTintList = ColorStateList.valueOf(purifierColor)
        val levelBgTint = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_activated), intArrayOf()),
            intArrayOf(purifierColor, trackUnchecked)
        )
        val levelTextTint = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_activated), intArrayOf()),
            intArrayOf(Color.WHITE, secondaryText)
        )
        listOf(binding.btnPurifier1, binding.btnPurifier2, binding.btnPurifier3).forEach { btn ->
            btn.backgroundTintList = levelBgTint
            (btn.getChildAt(0) as? TextView)?.setTextColor(levelTextTint)
        }
    }

    private fun initListeners() {
        // 场景切换
        binding.sceneHome.root.setOnClickListener { selectHomeScene(true) }
        binding.sceneMovie.root.setOnClickListener {
            state.lightOn = true
            state.lightBrightness = 20
            state.acOn = true
            state.acTargetTemp = 25
            state.curtainState = CURTAIN_CLOSE
            state.purifierOn = true
            state.purifierLevel = 1
            selectSingleScene(binding.sceneMovie.root)
            updateAllUI()
        }
        binding.sceneGuest.root.setOnClickListener {
            state.lightOn = true
            state.lightBrightness = 100
            state.acOn = true
            state.acTargetTemp = 24
            state.curtainState = CURTAIN_OPEN
            state.purifierOn = true
            state.purifierLevel = 3
            selectSingleScene(binding.sceneGuest.root)
            updateAllUI()
        }
        binding.sceneSleep.root.setOnClickListener {
            state.lightOn = false
            state.lightBrightness = 0
            state.acOn = true
            state.acTargetTemp = 27
            state.curtainState = CURTAIN_CLOSE
            state.purifierOn = true
            state.purifierLevel = 1
            selectSingleScene(binding.sceneSleep.root)
            updateAllUI()
        }

        // 主灯控制
        binding.swLight.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdating) return@setOnCheckedChangeListener
            state.lightOn = isChecked
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.sliderLight.addOnChangeListener(Slider.OnChangeListener { _, value, fromUser ->
            if (isUpdating || !fromUser) return@OnChangeListener
            state.lightBrightness = value.toInt()
            binding.tvLightBrightness.text = "${value.toInt()}%"
            clearAllSceneSelection()
        })

        // 空调控制
        binding.swAc.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdating) return@setOnCheckedChangeListener
            state.acOn = isChecked
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnAcMinus.setOnClickListener {
            if (!state.acOn) return@setOnClickListener
            state.acTargetTemp = (state.acTargetTemp - 1).coerceAtLeast(16)
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnAcPlus.setOnClickListener {
            if (!state.acOn) return@setOnClickListener
            state.acTargetTemp = (state.acTargetTemp + 1).coerceAtMost(30)
            clearAllSceneSelection()
            updateAllUI()
        }

        // 窗帘控制
        binding.btnCurtainOpen.setOnClickListener {
            state.curtainState = CURTAIN_OPEN
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnCurtainPause.setOnClickListener {
            state.curtainState = CURTAIN_PAUSE
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnCurtainClose.setOnClickListener {
            state.curtainState = CURTAIN_CLOSE
            clearAllSceneSelection()
            updateAllUI()
        }

        // 净化器控制
        binding.swPurifier.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdating) return@setOnCheckedChangeListener
            state.purifierOn = isChecked
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnPurifier1.setOnClickListener {
            if (!state.purifierOn) return@setOnClickListener
            state.purifierLevel = 1
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnPurifier2.setOnClickListener {
            if (!state.purifierOn) return@setOnClickListener
            state.purifierLevel = 2
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnPurifier3.setOnClickListener {
            if (!state.purifierOn) return@setOnClickListener
            state.purifierLevel = 3
            clearAllSceneSelection()
            updateAllUI()
        }

        // 总开关
        binding.btnMaster.setOnClickListener {
            if (getRunningCount() > 0) {
                state.lightOn = false
                state.lightBrightness = 0
                state.acOn = false
                state.curtainState = CURTAIN_CLOSE
                state.purifierOn = false
                clearAllSceneSelection()
            } else {
                selectHomeScene(true)
                return@setOnClickListener
            }
            updateAllUI()
        }
    }

    private fun selectHomeScene(manual: Boolean) {
        state.lightOn = true
        state.lightBrightness = 80
        state.acOn = true
        state.acTargetTemp = 26
        state.curtainState = CURTAIN_OPEN
        state.purifierOn = true
        state.purifierLevel = 2
        if (manual) selectSingleScene(binding.sceneHome.root)
        else binding.sceneHome.root.isActivated = true
        updateAllUI()
    }

    private fun selectSingleScene(selected: View) {
        binding.sceneHome.root.isActivated = selected == binding.sceneHome.root
        binding.sceneMovie.root.isActivated = selected == binding.sceneMovie.root
        binding.sceneGuest.root.isActivated = selected == binding.sceneGuest.root
        binding.sceneSleep.root.isActivated = selected == binding.sceneSleep.root
    }

    private fun clearAllSceneSelection() {
        binding.sceneHome.root.isActivated = false
        binding.sceneMovie.root.isActivated = false
        binding.sceneGuest.root.isActivated = false
        binding.sceneSleep.root.isActivated = false
    }

    private fun getRunningCount(): Int {
        var count = 0
        if (state.lightOn) count++
        if (state.acOn) count++
        if (state.curtainState != CURTAIN_CLOSE) count++
        if (state.purifierOn) count++
        return count
    }

    private fun updateAllUI() {
        isUpdating = true
        val disableColor = ContextCompat.getColor(this, R.color.text_disable)
        val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)
        val primaryTextColor = ContextCompat.getColor(this, R.color.text_primary)

        // 更新主灯
        val lightColor = ContextCompat.getColor(this, R.color.light_yellow)
        binding.swLight.isChecked = state.lightOn
        binding.ivLightIcon.imageTintList = ColorStateList.valueOf(
            if (state.lightOn) lightColor else disableColor
        )
        binding.tvLightStatus.text = if (state.lightOn) "已开启" else "已关闭"
        binding.tvLightStatus.setTextColor(if (state.lightOn) secondaryColor else disableColor)
        binding.sliderLight.value = state.lightBrightness.toFloat()
        binding.sliderLight.isEnabled = state.lightOn
        binding.tvLightBrightness.text = "${state.lightBrightness}%"
        binding.tvLightBrightness.setTextColor(if (state.lightOn) secondaryColor else disableColor)

        // 更新空调
        val acColor = ContextCompat.getColor(this, R.color.ac_blue)
        binding.swAc.isChecked = state.acOn
        binding.ivAcIcon.imageTintList = ColorStateList.valueOf(
            if (state.acOn) acColor else disableColor
        )
        binding.tvAcStatus.text = if (state.acOn) "已开启 · 制冷" else "已关闭"
        binding.tvAcStatus.setTextColor(if (state.acOn) secondaryColor else disableColor)
        binding.tvAcTemp.text = "${state.acTargetTemp}°"
        binding.tvAcTemp.setTextColor(if (state.acOn) primaryTextColor else disableColor)
        binding.btnAcMinus.isEnabled = state.acOn
        binding.btnAcPlus.isEnabled = state.acOn
        binding.btnAcMinus.alpha = if (state.acOn) 1f else 0.4f
        binding.btnAcPlus.alpha = if (state.acOn) 1f else 0.4f

        // 更新窗帘
        val curtainColor = ContextCompat.getColor(this, R.color.curtain_purple)
        binding.ivCurtainIcon.imageTintList = ColorStateList.valueOf(
            if (state.curtainState != CURTAIN_CLOSE) curtainColor else disableColor
        )
        binding.tvCurtainStatus.text = when (state.curtainState) {
            CURTAIN_OPEN -> "已打开"
            CURTAIN_PAUSE -> "已暂停"
            else -> "已关闭"
        }
        binding.tvCurtainStatus.setTextColor(
            if (state.curtainState != CURTAIN_CLOSE) secondaryColor else disableColor
        )
        binding.btnCurtainOpen.isActivated = state.curtainState == CURTAIN_OPEN
        binding.btnCurtainPause.isActivated = state.curtainState == CURTAIN_PAUSE
        binding.btnCurtainClose.isActivated = state.curtainState == CURTAIN_CLOSE

        // 更新净化器
        val purifierColor = ContextCompat.getColor(this, R.color.purifier_green)
        binding.swPurifier.isChecked = state.purifierOn
        binding.ivPurifierIcon.imageTintList = ColorStateList.valueOf(
            if (state.purifierOn) purifierColor else disableColor
        )
        binding.tvPurifierStatus.text =
            if (state.purifierOn) "${state.purifierLevel}档 · 净化中" else "已关闭"
        binding.tvPurifierStatus.setTextColor(if (state.purifierOn) secondaryColor else disableColor)
        binding.btnPurifier1.isActivated = state.purifierLevel == 1
        binding.btnPurifier2.isActivated = state.purifierLevel == 2
        binding.btnPurifier3.isActivated = state.purifierLevel == 3
        listOf(binding.btnPurifier1, binding.btnPurifier2, binding.btnPurifier3).forEach {
            it.isEnabled = state.purifierOn
            it.alpha = if (state.purifierOn) 1f else 0.4f
        }

        // 更新底部状态
        val runningCount = getRunningCount()
        binding.tvRunningCount.text =
            if (runningCount == 0) "所有设备已关闭" else "$runningCount 台设备运行中"
        binding.tvMasterText.text = if (runningCount > 0) "一键总关" else "一键全开"
        binding.tvOnlineCount.text = "4"

        isUpdating = false
    }

    private fun adjustAlpha(color: Int, factor: Float): Int {
        val alpha = (Color.alpha(color) * factor).toInt()
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun dp2px(dp: Float): Int =
        (dp * resources.displayMetrics.density + 0.5f).toInt()
}
```