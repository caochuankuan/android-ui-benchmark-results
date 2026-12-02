## 设计思路

页面采用「深空藏蓝 + 香槟金」的私行级暗色理财视觉：以 `#0C111D` 为底、`#151C2C` 为卡片面，金色作为品牌与收益曲线主色，涨跌遵循国内「红涨绿跌」语义（`#F6465D` / `#2EBD85`）。信息层级自上而下为「总资产核心卡 → 收益走势折线（渐变填充 + 周期 Tab + 触摸取值气泡）→ 资产分布环形图 → 快捷入口 → 可排序持仓列表」，统一 20dp 卡片圆角、16dp 页边距、10dp 列表间距。折线图与环形图均为纯 Canvas 自定义 View，带入场动画；眼睛脱敏开关全局联动（总额、收益、图例、列表、图表气泡同步打码）。

> 工程前提：`build.gradle` 中开启 `buildFeatures { viewBinding true }`，依赖 `appcompat`、`constraintlayout`、`recyclerview`。以下文件统一包名 `com.example.wealth`。

---

### res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_page">#0C111D</color>
    <color name="bg_card">#151C2C</color>
    <color name="bg_card_elevated">#1B2336</color>
    <color name="stroke_card">#232D45</color>

    <color name="text_primary">#F4F7FC</color>
    <color name="text_label">#C3CBDC</color>
    <color name="text_secondary">#98A2B8</color>
    <color name="text_tertiary">#5C6780</color>

    <color name="gold">#EAC57E</color>
    <color name="gold_deep">#C89B4B</color>
    <color name="gold_on">#1A1408</color>
    <color name="teal">#4FD1C5</color>
    <color name="blue">#6C8CFF</color>
    <color name="purple">#B48CFF</color>

    <color name="gain">#F6465D</color>
    <color name="loss">#2EBD85</color>
    <color name="gain_bg">#26F6465D</color>
    <color name="loss_bg">#262EBD85</color>

    <color name="teal_bg">#264FD1C5</color>
    <color name="blue_bg">#266C8CFF</color>
    <color name="gold_bg">#26EAC57E</color>
    <color name="purple_bg">#26B48CFF</color>

    <color name="grid_line">#223049</color>
    <color name="donut_track">#1E2740</color>
    <color name="bubble_bg">#2A3550</color>
</resources>
```

---

### res/drawable/bg_asset_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="135"
        android:startColor="#343E63"
        android:centerColor="#232B47"
        android:endColor="#161D31"
        android:type="linear" />
    <corners android:radius="22dp" />
    <stroke android:width="1dp" android:color="#3DEAC57E" />
</shape>
```

### res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="20dp" />
    <stroke android:width="1dp" android:color="@color/stroke_card" />
</shape>
```

### res/drawable/bg_tab_container.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#0F1524" />
    <corners android:radius="12dp" />
    <stroke android:width="1dp" android:color="@color/stroke_card" />
</shape>
```

### res/drawable/bg_tab_selected.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="90"
        android:startColor="@color/gold"
        android:endColor="@color/gold_deep" />
    <corners android:radius="10dp" />
</shape>
```

### res/drawable/bg_chip_gain.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/gain_bg" />
    <corners android:radius="8dp" />
</shape>
```

### res/drawable/bg_chip_loss.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/loss_bg" />
    <corners android:radius="8dp" />
</shape>
```

### res/drawable/bg_sort.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/gold_bg" />
    <corners android:radius="100dp" />
    <stroke android:width="1dp" android:color="#4DEAC57E" />
</shape>
```

### res/drawable/bg_badge.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <corners android:radius="12dp" />
</shape>
```

### res/drawable/bg_risk.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <corners android:radius="6dp" />
</shape>
```

### res/drawable/bg_avatar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <gradient
        android:angle="135"
        android:startColor="@color/gold"
        android:endColor="@color/gold_deep" />
</shape>
```

### res/drawable/bg_dot.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#FFFFFF" />
</shape>
```

### res/drawable/bg_quick_teal.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/teal_bg" />
    <stroke android:width="1dp" android:color="#404FD1C5" />
</shape>
```

### res/drawable/bg_quick_blue.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/blue_bg" />
    <stroke android:width="1dp" android:color="#406C8CFF" />
</shape>
```

### res/drawable/bg_quick_gold.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/gold_bg" />
    <stroke android:width="1dp" android:color="#40EAC57E" />
</shape>
```

### res/drawable/bg_quick_purple.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/purple_bg" />
    <stroke android:width="1dp" android:color="#40B48CFF" />
</shape>
```

### res/drawable/ic_eye_open.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5c-1.73,-4.39 -6,-7.5 -11,-7.5zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z" />
</vector>
```

### res/drawable/ic_eye_closed.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,7c2.76,0 5,2.24 5,5 0,0.65 -0.13,1.26 -0.36,1.83l2.92,2.92c1.51,-1.26 2.7,-2.89 3.43,-4.75 -1.73,-4.39 -6,-7.5 -11,-7.5 -1.4,0 -2.74,0.25 -3.98,0.7l2.16,2.16C10.74,7.13 11.35,7 12,7zM2,4.27l2.28,2.28 0.46,0.46C3.08,8.3 1.78,10.02 1,12c1.73,4.39 6,7.5 11,7.5 1.55,0 3.03,-0.3 4.38,-0.84l0.42,0.42L19.73,22 21,20.73 3.27,3 2,4.27zM7.53,9.8l1.55,1.55c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.66 1.34,3 3,3 0.22,0 0.44,-0.03 0.65,-0.08l1.55,1.55c-0.67,0.33 -1.41,0.53 -2.2,0.53 -2.76,0 -5,-2.24 -5,-5 0,-0.79 0.2,-1.53 0.53,-2.2zM11.84,9.02l3.15,3.15 0.02,-0.16c0,-1.66 -1.34,-3 -3,-3l-0.17,0.01z" />
</vector>
```

### res/drawable/ic_bell.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,22c1.1,0 2,-0.9 2,-2h-4c0,1.1 0.9,2 2,2zM18,16v-5c0,-3.07 -1.63,-5.64 -4.5,-6.32V4c0,-0.83 -0.67,-1.5 -1.5,-1.5s-1.5,0.67 -1.5,1.5v0.68C7.64,5.36 6,7.92 6,11v5l-2,2v1h16v-1l-2,-2z" />
</vector>
```

### res/drawable/ic_sort.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M3,18h6v-2H3v2zM3,6v2h18V6H3zM3,13h12v-2H3v2z" />
</vector>
```

### res/drawable/ic_transfer_in.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M11,3h2v10.17l3.59,-3.58L18,11l-6,6 -6,-6 1.41,-1.41L11,13.17z" />
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M5,19h14v2H5z" />
</vector>
```

### res/drawable/ic_transfer_out.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M13,21h-2V10.83L7.41,14.41 6,13l6,-6 6,6 -1.41,1.41L13,10.83z" />
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M5,3h14v2H5z" />
</vector>
```

### res/drawable/ic_plan.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M19,4h-1V2h-2v2H8V2H6v2H5C3.9,4 3,4.9 3,6v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V6C21,4.9 20.1,4 19,4zM19,20H5V10h14V20zM19,8H5V6h14V8z" />
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M7,12h4v4H7z" />
</vector>
```

### res/drawable/ic_bill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M18,17H6v-2h12v2zM18,13H6v-2h12v2zM18,9H6V7h12v2zM3,22l1.5,-1.5L6,22l1.5,-1.5L9,22l1.5,-1.5L12,22l1.5,-1.5L15,22l1.5,-1.5L18,22l1.5,-1.5L21,22V2l-1.5,1.5L18,2l-1.5,1.5L15,2l-1.5,1.5L12,2l-1.5,1.5L9,2L7.5,3.5L6,2L4.5,3.5L3,2v20z" />
</vector>
```

---

### res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:fillViewport="true"
    android:overScrollMode="never"
    android:scrollbars="none"
    tools:context=".MainActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        android:paddingTop="14dp"
        android:paddingBottom="28dp">

        <!-- 顶栏 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginBottom="16dp">

            <TextView
                android:id="@+id/tvAvatar"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:background="@drawable/bg_avatar"
                android:gravity="center"
                android:text="A"
                android:textColor="@color/gold_on"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvGreeting"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:text="晚上好，Alex"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toEndOf="@id/tvAvatar"
                app:layout_constraintTop_toTopOf="@id/tvAvatar" />

            <TextView
                android:id="@+id/tvDate"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="3dp"
                android:text="6月10日 星期二 · 资产已同步"
                android:textColor="@color/text_tertiary"
                android:textSize="11sp"
                app:layout_constraintStart_toStartOf="@id/tvGreeting"
                app:layout_constraintTop_toBottomOf="@id/tvGreeting" />

            <FrameLayout
                android:layout_width="34dp"
                android:layout_height="34dp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:id="@+id/ivBell"
                    android:layout_width="22dp"
                    android:layout_height="22dp"
                    android:layout_gravity="center"
                    android:contentDescription="消息通知"
                    android:src="@drawable/ic_bell"
                    app:tint="@color/text_secondary" />

                <View
                    android:id="@+id/dotNotify"
                    android:layout_width="6dp"
                    android:layout_height="6dp"
                    android:layout_gravity="top|end"
                    android:layout_marginTop="5dp"
                    android:layout_marginEnd="5dp"
                    android:background="@drawable/bg_dot"
                    android:backgroundTint="@color/gain" />
            </FrameLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 总资产核心卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_asset_card"
            android:padding="22dp">

            <TextView
                android:id="@+id/tvAssetLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="总资产 (元)"
                android:textColor="@color/text_secondary"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageView
                android:id="@+id/ivEye"
                android:layout_width="26dp"
                android:layout_height="26dp"
                android:layout_marginStart="6dp"
                android:contentDescription="切换金额显示"
                android:padding="3dp"
                android:src="@drawable/ic_eye_open"
                app:layout_constraintBottom_toBottomOf="@id/tvAssetLabel"
                app:layout_constraintStart_toEndOf="@id/tvAssetLabel"
                app:layout_constraintTop_toTopOf="@id/tvAssetLabel"
                app:tint="@color/text_secondary" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="实时估值"
                android:textColor="@color/text_tertiary"
                android:textSize="11sp"
                app:layout_constraintBottom_toBottomOf="@id/tvAssetLabel"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvAssetLabel" />

            <TextView
                android:id="@+id/tvCurrency"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:text="¥"
                android:textColor="@color/gold"
                android:textSize="20sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvAssetLabel" />

            <TextView
                android:id="@+id/tvTotalAmount"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="6dp"
                android:fontFamily="sans-serif-medium"
                android:letterSpacing="0.01"
                android:textColor="@color/text_primary"
                android:textSize="34sp"
                android:textStyle="bold"
                app:layout_constraintBaseline_toBaselineOf="@id/tvCurrency"
                app:layout_constraintStart_toEndOf="@id/tvCurrency"
                tools:text="1,286,450.80" />

            <LinearLayout
                android:id="@+id/llYesterday"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:orientation="vertical"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAmount">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="昨日收益"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp" />

                <TextView
                    android:id="@+id/tvYesterdayGain"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:textColor="@color/gain"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    tools:text="+1,268.42" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/llTotalRate"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="36dp"
                android:orientation="vertical"
                app:layout_constraintStart_toEndOf="@id/llYesterday"
                app:layout_constraintTop_toTopOf="@id/llYesterday">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="累计收益率"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp" />

                <TextView
                    android:id="@+id/tvTotalRate"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:background="@drawable/bg_chip_gain"
                    android:paddingStart="8dp"
                    android:paddingTop="3dp"
                    android:paddingEnd="8dp"
                    android:paddingBottom="3dp"
                    android:textColor="@color/gain"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    tools:text="+12.68%" />
            </LinearLayout>

            <TextView
                android:id="@+id/tvUpdateTime"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:text="数据更新于 今日 09:41 · 收益每日结转"
                android:textColor="@color/text_tertiary"
                android:textSize="11sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/llYesterday" />
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 收益走势 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_card"
            android:orientation="vertical"
            android:padding="18dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="收益走势"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_tab_container"
                    android:orientation="horizontal"
                    android:padding="3dp">

                    <TextView
                        android:id="@+id/tvTab7"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_tab_selected"
                        android:paddingStart="14dp"
                        android:paddingTop="6dp"
                        android:paddingEnd="14dp"
                        android:paddingBottom="6dp"
                        android:text="近7日"
                        android:textColor="@color/gold_on"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tvTab30"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:paddingStart="14dp"
                        android:paddingTop="6dp"
                        android:paddingEnd="14dp"
                        android:paddingBottom="6dp"
                        android:text="近1月"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>
            </LinearLayout>

            <TextView
                android:id="@+id/tvChartSumLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:text="近7日累计收益 (元)"
                android:textColor="@color/text_secondary"
                android:textSize="11sp" />

            <TextView
                android:id="@+id/tvChartSum"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textColor="@color/gain"
                android:textSize="22sp"
                android:textStyle="bold"
                tools:text="+4,399.02" />

            <com.example.wealth.LineChartView
                android:id="@+id/lineChart"
                android:layout_width="match_parent"
                android:layout_height="170dp"
                android:layout_marginTop="8dp" />
        </LinearLayout>

        <!-- 资产分布 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_card"
            android:orientation="vertical"
            android:padding="18dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="资产分布"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="共 3 类资产"
                    android:textColor="@color/text_tertiary"
                    android:textSize="11sp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <com.example.wealth.DonutChartView
                    android:id="@+id/donutChart"
                    android:layout_width="118dp"
                    android:layout_height="118dp" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="18dp"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingTop="5dp"
                        android:paddingBottom="5dp">

                        <View
                            android:layout_width="8dp"
                            android:layout_height="8dp"
                            android:background="@drawable/bg_dot"
                            android:backgroundTint="@color/teal" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="现金管理"
                                android:textColor="@color/text_secondary"
                                android:textSize="11sp" />

                            <TextView
                                android:id="@+id/tvCashAmount"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="2dp"
                                android:textColor="@color/text_primary"
                                android:textSize="13sp"
                                android:textStyle="bold"
                                tools:text="192,967.62" />
                        </LinearLayout>

                        <TextView
                            android:id="@+id/tvCashPercent"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:textColor="@color/teal"
                            android:textSize="13sp"
                            android:textStyle="bold"
                            tools:text="15%" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingTop="5dp"
                        android:paddingBottom="5dp">

                        <View
                            android:layout_width="8dp"
                            android:layout_height="8dp"
                            android:background="@drawable/bg_dot"
                            android:backgroundTint="@color/blue" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="稳健固收"
                                android:textColor="@color/text_secondary"
                                android:textSize="11sp" />

                            <TextView
                                android:id="@+id/tvFixedAmount"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="2dp"
                                android:textColor="@color/text_primary"
                                android:textSize="13sp"
                                android:textStyle="bold"
                                tools:text="578,902.86" />
                        </LinearLayout>

                        <TextView
                            android:id="@+id/tvFixedPercent"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:textColor="@color/blue"
                            android:textSize="13sp"
                            android:textStyle="bold"
                            tools:text="45%" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingTop="5dp"
                        android:paddingBottom="5dp">

                        <View
                            android:layout_width="8dp"
                            android:layout_height="8dp"
                            android:background="@drawable/bg_dot"
                            android:backgroundTint="@color/gold" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="权益投资"
                                android:textColor="@color/text_secondary"
                                android:textSize="11sp" />

                            <TextView
                                android:id="@+id/tvEquityAmount"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="2dp"
                                android:textColor="@color/text_primary"
                                android:textSize="13sp"
                                android:textStyle="bold"
                                tools:text="514,580.32" />
                        </LinearLayout>

                        <TextView
                            android:id="@+id/tvEquityPercent"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:textColor="@color/gold"
                            android:textSize="13sp"
                            android:textStyle="bold"
                            tools:text="40%" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>

        <!-- 快捷功能入口 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_card"
            android:orientation="horizontal"
            android:paddingStart="8dp"
            android:paddingTop="18dp"
            android:paddingEnd="8dp"
            android:paddingBottom="16dp">

            <LinearLayout
                android:id="@+id/qaTransferIn"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackground"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center_horizontal"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:background="@drawable/bg_quick_teal">

                    <ImageView
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="转入"
                        android:src="@drawable/ic_transfer_in"
                        app:tint="@color/teal" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转入"
                    android:textColor="@color/text_label"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/qaTransferOut"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackground"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center_horizontal"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:background="@drawable/bg_quick_blue">

                    <ImageView
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="转出"
                        android:src="@drawable/ic_transfer_out"
                        app:tint="@color/blue" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转出"
                    android:textColor="@color/text_label"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/qaPlan"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackground"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center_horizontal"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:background="@drawable/bg_quick_gold">

                    <ImageView
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="定投计划"
                        android:src="@drawable/ic_plan"
                        app:tint="@color/gold" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="定投计划"
                    android:textColor="@color/text_label"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/qaBill"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackground"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center_horizontal"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:background="@drawable/bg_quick_purple">

                    <ImageView
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="收益账单"
                        android:src="@drawable/ic_bill"
                        app:tint="@color/purple" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="收益账单"
                    android:textColor="@color/text_label"
                    android:textSize="12sp" />
            </LinearLayout>
        </LinearLayout>

        <!-- 持仓列表 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="22dp"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="我的持仓"
                android:textColor="@color/text_primary"
                android:textSize="17sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/tvProductCount"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:layout_weight="1"
                android:text="4 只产品"
                android:textColor="@color/text_tertiary"
                android:textSize="12sp" />

            <TextView
                android:id="@+id/tvSort"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_sort"
                android:drawablePadding="6dp"
                android:gravity="center_vertical"
                android:paddingStart="12dp"
                android:paddingTop="6dp"
                android:paddingEnd="12dp"
                android:paddingBottom="6dp"
                android:text="收益优先"
                android:textColor="@color/gold"
                android:textSize="12sp"
                app:drawableStartCompat="@drawable/ic_sort"
                app:drawableTint="@color/gold" />
        </LinearLayout>

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvProducts"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:nestedScrollingEnabled="false"
            android:overScrollMode="never"
            tools:itemCount="4"
            tools:listitem="@layout/item_product" />

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="18dp"
            android:gravity="center"
            android:text="理财非存款 · 产品有风险 · 投资需谨慎"
            android:textColor="@color/text_tertiary"
            android:textSize="11sp" />
    </LinearLayout>
</androidx.core.widget.NestedScrollView>
```

---

### res/layout/item_product.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    android:background="@drawable/bg_card"
    android:foreground="?attr/selectableItemBackground"
    android:padding="16dp">

    <TextView
        android:id="@+id/tvBadge"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:background="@drawable/bg_badge"
        android:gravity="center"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:backgroundTint="@color/teal_bg"
        tools:text="货"
        tools:textColor="@color/teal" />

    <TextView
        android:id="@+id/tvProductName"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constrainedWidth="true"
        app:layout_constraintEnd_toStartOf="@id/tvAmount"
        app:layout_constraintHorizontal_bias="0"
        app:layout_constraintStart_toEndOf="@id/tvBadge"
        app:layout_constraintTop_toTopOf="@id/tvBadge"
        tools:text="沪深300指数增强" />

    <TextView
        android:id="@+id/tvRiskTag"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="7dp"
        android:background="@drawable/bg_risk"
        android:paddingStart="6dp"
        android:paddingTop="2dp"
        android:paddingEnd="6dp"
        android:paddingBottom="2dp"
        android:textSize="10sp"
        app:layout_constraintStart_toStartOf="@id/tvProductName"
        app:layout_constraintTop_toBottomOf="@id/tvProductName"
        tools:backgroundTint="@color/gold_bg"
        tools:text="中高风险"
        tools:textColor="@color/gold" />

    <TextView
        android:id="@+id/tvProductType"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="8dp"
        android:textColor="@color/text_tertiary"
        android:textSize="11sp"
        app:layout_constraintBottom_toBottomOf="@id/tvRiskTag"
        app:layout_constraintStart_toEndOf="@id/tvRiskTag"
        app:layout_constraintTop_toTopOf="@id/tvRiskTag"
        tools:text="指数型 · 持有 128 天" />

    <TextView
        android:id="@+id/tvAmount"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvBadge"
        tools:text="385,940.32" />

    <TextView
        android:id="@+id/tvDailyGain"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="7dp"
        android:textSize="13sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvAmount"
        tools:text="+1,024.60"
        tools:textColor="@color/gain" />

    <TextView
        android:id="@+id/tvDailyRate"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginEnd="6dp"
        android:textSize="11sp"
        app:layout_constraintBaseline_toBaselineOf="@id/tvDailyGain"
        app:layout_constraintEnd_toStartOf="@id/tvDailyGain"
        tools:text="+0.27%"
        tools:textColor="@color/gain" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### LineChartView.kt

```kotlin
package com.example.wealth

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class LineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val d = resources.displayMetrics.density
    private val sp = resources.displayMetrics.scaledDensity

    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var animProgress = 0f
    private var selectedIndex = -1
    private var animator: ValueAnimator? = null

    /** 脱敏开关：为 true 时触摸气泡中的金额显示为 **** */
    var maskValues = false
        set(value) {
            field = value
            invalidate()
        }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * d
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.parseColor("#EAC57E")
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * d
        color = Color.parseColor("#223049")
        pathEffect = DashPathEffect(floatArrayOf(4f * d, 4f * d), 0f)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 10f * sp
        color = Color.parseColor("#5C6780")
        textAlign = Paint.Align.CENTER
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#EAC57E")
    }

    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#33EAC57E")
    }

    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * d
        color = Color.parseColor("#80EAC57E")
        pathEffect = DashPathEffect(floatArrayOf(3f * d, 3f * d), 0f)
    }

    private val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#2A3550")
    }

    private val bubbleStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * d
        color = Color.parseColor("#4DEAC57E")
    }

    private val bubbleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 10f * sp
        color = Color.parseColor("#F4F7FC")
        textAlign = Paint.Align.CENTER
    }

    private val linePath = Path()
    private val fillPath = Path()
    private val bubbleRect = RectF()

    private val padL = 10f * d
    private val padR = 10f * d
    private val padT = 30f * d
    private val padB = 22f * d

    fun setData(newValues: List<Float>, newLabels: List<String>) {
        values = newValues
        labels = newLabels
        selectedIndex = -1
        animator?.cancel()
        animProgress = 0f
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 650L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.size < 2 || width == 0 || height == 0) return

        val plotLeft = padL
        val plotRight = width - padR
        val plotTop = padT
        val plotBottom = height - padB
        val plotW = plotRight - plotLeft
        val plotH = plotBottom - plotTop

        var minV = values.min()
        var maxV = values.max()
        if (abs(maxV - minV) < 0.0001f) {
            maxV += 1f
            minV -= 1f
        }
        val rangePad = (maxV - minV) * 0.18f
        minV -= rangePad
        maxV += rangePad

        val stepX = plotW / (values.size - 1)
        val xs = FloatArray(values.size) { plotLeft + it * stepX }
        val ys = FloatArray(values.size) {
            plotBottom - (values[it] - minV) / (maxV - minV) * plotH
        }

        // 网格
        canvas.drawLine(plotLeft, plotTop, plotRight, plotTop, gridPaint)
        canvas.drawLine(plotLeft, (plotTop + plotBottom) / 2f, plotRight, (plotTop + plotBottom) / 2f, gridPaint)
        canvas.drawLine(plotLeft, plotBottom, plotRight, plotBottom, gridPaint)

        // 平滑曲线
        linePath.reset()
        linePath.moveTo(xs[0], ys[0])
        for (i in 1 until values.size) {
            val midX = (xs[i - 1] + xs[i]) / 2f
            linePath.cubicTo(midX, ys[i - 1], midX, ys[i], xs[i], ys[i])
        }
        fillPath.set(linePath)
        fillPath.lineTo(xs.last(), plotBottom)
        fillPath.lineTo(xs.first(), plotBottom)
        fillPath.close()

        fillPaint.shader = LinearGradient(
            0f, plotTop, 0f, plotBottom,
            Color.parseColor("#59EAC57E"), Color.parseColor("#00EAC57E"),
            Shader.TileMode.CLAMP
        )

        // 入场动画：横向裁剪揭示
        canvas.save()
        canvas.clipRect(0f, 0f, width * animProgress, height.toFloat())
        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)
        if (animProgress > 0.98f && selectedIndex == -1) {
            canvas.drawCircle(xs.last(), ys.last(), 7f * d, haloPaint)
            canvas.drawCircle(xs.last(), ys.last(), 3.2f * d, dotPaint)
        }
        canvas.restore()

        // 横轴标签
        val labelIndices: List<Int> = if (values.size <= 7) {
            values.indices.toList()
        } else {
            val n = values.size - 1
            listOf(0, n / 4, n / 2, n * 3 / 4, n)
        }
        for (i in labelIndices) {
            if (i >= labels.size) continue
            labelPaint.textAlign = when (i) {
                0 -> Paint.Align.LEFT
                values.size - 1 -> Paint.Align.RIGHT
                else -> Paint.Align.CENTER
            }
            canvas.drawText(labels[i], xs[i], height - 6f * d, labelPaint)
        }
        labelPaint.textAlign = Paint.Align.CENTER

        // 触摸选中：辅助线 + 高亮点 + 气泡
        if (selectedIndex in values.indices && animProgress > 0.98f) {
            val sx = xs[selectedIndex]
            val sy = ys[selectedIndex]
            canvas.drawLine(sx, plotTop, sx, plotBottom, guidePaint)
            canvas.drawCircle(sx, sy, 8f * d, haloPaint)
            canvas.drawCircle(sx, sy, 3.6f * d, dotPaint)

            val v = values[selectedIndex]
            val valueText = if (maskValues) "****"
            else (if (v >= 0) "+" else "") + String.format(Locale.CHINA, "%.2f", v)
            val text = "${labels.getOrElse(selectedIndex) { "" }}  $valueText"
            val tw = bubbleTextPaint.measureText(text)
            val bw = tw + 16f * d
            val bh = 22f * d
            var bx = sx - bw / 2f
            bx = bx.coerceIn(2f * d, width - bw - 2f * d)
            val by = (sy - bh - 10f * d).coerceAtLeast(2f * d)
            bubbleRect.set(bx, by, bx + bw, by + bh)
            canvas.drawRoundRect(bubbleRect, 7f * d, 7f * d, bubblePaint)
            canvas.drawRoundRect(bubbleRect, 7f * d, 7f * d, bubbleStrokePaint)
            val fm = bubbleTextPaint.fontMetrics
            canvas.drawText(text, bx + bw / 2f, by + bh / 2f - (fm.ascent + fm.descent) / 2f, bubbleTextPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (values.size < 2) return super.onTouchEvent(event)
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val plotW = width - padL - padR
                val stepX = plotW / (values.size - 1)
                val idx = ((event.x - padL) / stepX).roundToInt().coerceIn(0, values.size - 1)
                if (idx != selectedIndex) {
                    selectedIndex = idx
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
```

---

### DonutChartView.kt

```kotlin
package com.example.wealth

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Segment(val value: Float, val color: Int)

    private val d = resources.displayMetrics.density
    private val sp = resources.displayMetrics.scaledDensity

    private var segments: List<Segment> = emptyList()
    private var progress = 0f
    private var animator: ValueAnimator? = null

    private var centerTitle = "总资产"
    private var centerValue = ""

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 13f * d
        strokeCap = Paint.Cap.BUTT
    }

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 13f * d
        color = Color.parseColor("#1E2740")
    }

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 10f * sp
        color = Color.parseColor("#98A2B8")
        textAlign = Paint.Align.CENTER
    }

    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 15f * sp
        color = Color.parseColor("#F4F7FC")
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val arcRect = RectF()

    fun setData(newSegments: List<Segment>, newCenterValue: String) {
        segments = newSegments
        centerValue = newCenterValue
        animator?.cancel()
        progress = 0f
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 800L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun setCenterValue(text: String) {
        centerValue = text
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        val stroke = 13f * d
        val inset = stroke / 2f + 2f * d
        arcRect.set(inset, inset, width - inset, height - inset)
        canvas.drawArc(arcRect, 0f, 360f, false, trackPaint)

        val total = segments.sumOf { it.value.toDouble() }.toFloat()
        if (total > 0f && segments.isNotEmpty()) {
            val gap = if (segments.size > 1) 5f else 0f
            var start = -90f
            for (s in segments) {
                val fullSweep = s.value / total * 360f * progress
                val sweep = (fullSweep - gap).coerceAtLeast(0f)
                arcPaint.color = s.color
                canvas.drawArc(arcRect, start + gap / 2f, sweep, false, arcPaint)
                start += fullSweep
            }
        }

        val cx = width / 2f
        val cy = height / 2f
        canvas.drawText(centerTitle, cx, cy - 5f * d, titlePaint)
        canvas.drawText(centerValue, cx, cy + 14f * d, valuePaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
```

---

### MainActivity.kt

```kotlin
package com.example.wealth

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wealth.databinding.ActivityMainBinding
import com.example.wealth.databinding.ItemProductBinding
import java.text.DecimalFormat
import java.util.Locale
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // ---------- 状态 ----------
    private var masked = false
    private var sortByGain = true
    private var periodDays = 7

    // ---------- Mock 数据 ----------
    data class Product(
        val name: String,
        val badge: String,
        val typeDesc: String,
        val riskLabel: String,
        val accentColor: Int,
        val amount: Double,
        val dailyGain: Double,
        val dailyRate: Double
    )

    private val totalAsset = 1286450.80
    private val yesterdayGain = 1268.42
    private val totalRate = 12.68

    private val cashAmount = 192967.62
    private val fixedAmount = 578902.86
    private val equityAmount = 514580.32

    private val products = listOf(
        Product(
            name = "活期宝·货币A", badge = "货", typeDesc = "货币型 · 随存随取",
            riskLabel = "低风险", accentColor = R.color.teal,
            amount = 192967.62, dailyGain = 12.86, dailyRate = 0.01
        ),
        Product(
            name = "安鑫固收90天", badge = "债", typeDesc = "债券型 · 持有 62 天",
            riskLabel = "中低风险", accentColor = R.color.blue,
            amount = 578902.86, dailyGain = 263.45, dailyRate = 0.05
        ),
        Product(
            name = "沪深300指数增强", badge = "指", typeDesc = "指数型 · 持有 128 天",
            riskLabel = "中高风险", accentColor = R.color.gold,
            amount = 385940.32, dailyGain = 1024.60, dailyRate = 0.27
        ),
        Product(
            name = "全球科技先锋混合", badge = "混", typeDesc = "混合型 · 持有 45 天",
            riskLabel = "高风险", accentColor = R.color.purple,
            amount = 128640.00, dailyGain = -32.49, dailyRate = -0.03
        )
    )

    private val weekValues = listOf(860.2f, -320.5f, 1120.8f, 640.3f, -150.6f, 980.4f, 1268.42f)
    private val weekLabels = (4..10).map { String.format(Locale.CHINA, "06/%02d", it) }

    private val monthValues = listOf(
        210.5f, -180.2f, 420.8f, 350.6f, -90.4f, 510.2f, 620.8f, -240.6f,
        380.5f, 450.2f, 120.6f, -310.8f, 560.4f, 720.6f, 340.2f, -120.5f,
        480.6f, 610.3f, 290.8f, -200.4f, 530.6f, 680.2f, 410.5f,
        860.2f, -320.5f, 1120.8f, 640.3f, -150.6f, 980.4f, 1268.42f
    )
    private val monthLabels =
        (12..31).map { String.format(Locale.CHINA, "05/%02d", it) } +
        (1..10).map { String.format(Locale.CHINA, "06/%02d", it) }

    private val moneyFmt = DecimalFormat("#,##0.00")
    private lateinit var adapter: ProductAdapter

    // ---------- 生命周期 ----------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_page)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.bg_page)

        setupList()
        setupListeners()
        applyPeriod(7, animateTabs = false)
        setupDonut()
        renderMoney()
    }

    // ---------- 列表 ----------
    private fun setupList() {
        adapter = ProductAdapter { product ->
            Toast.makeText(this, "「${product.name}」产品详情（演示）", Toast.LENGTH_SHORT).show()
        }
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter
        binding.tvProductCount.text = "${products.size} 只产品"
        submitProducts()
    }

    private fun submitProducts() {
        val sorted = if (sortByGain) {
            products.sortedByDescending { it.dailyGain }
        } else {
            products.sortedByDescending { it.amount }
        }
        adapter.submit(sorted)
    }

    // ---------- 交互 ----------
    private fun setupListeners() {
        binding.ivEye.setOnClickListener {
            masked = !masked
            binding.ivEye.setImageResource(
                if (masked) R.drawable.ic_eye_closed else R.drawable.ic_eye_open
            )
            binding.lineChart.maskValues = masked
            binding.donutChart.setCenterValue(if (masked) "****" else "128.6万")
            renderMoney()
            adapter.notifyDataSetChanged()
        }

        binding.tvTab7.setOnClickListener { applyPeriod(7, animateTabs = true) }
        binding.tvTab30.setOnClickListener { applyPeriod(30, animateTabs = true) }

        binding.tvSort.setOnClickListener {
            sortByGain = !sortByGain
            binding.tvSort.text = if (sortByGain) "收益优先" else "金额优先"
            submitProducts()
            Toast.makeText(
                this,
                if (sortByGain) "已按昨日收益从高到低排序" else "已按持有金额从高到低排序",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.qaTransferIn.setOnClickListener { quickToast("转入") }
        binding.qaTransferOut.setOnClickListener { quickToast("转出") }
        binding.qaPlan.setOnClickListener { quickToast("定投计划") }
        binding.qaBill.setOnClickListener { quickToast("收益账单") }
        binding.ivBell.setOnClickListener { quickToast("消息中心") }
    }

    private fun quickToast(name: String) {
        Toast.makeText(this, "$name 功能入口（演示）", Toast.LENGTH_SHORT).show()
    }

    // ---------- 周期 Tab ----------
    private fun applyPeriod(days: Int, animateTabs: Boolean) {
        periodDays = days
        val isWeek = days == 7

        styleTab(binding.tvTab7, isWeek)
        styleTab(binding.tvTab30, !isWeek)

        if (isWeek) {
            binding.lineChart.setData(weekValues, weekLabels)
        } else {
            binding.lineChart.setData(monthValues, monthLabels)
        }
        binding.lineChart.maskValues = masked

        binding.tvChartSumLabel.text = if (isWeek) "近7日累计收益 (元)" else "近1月累计收益 (元)"
        renderChartSum()

        if (animateTabs) {
            val target = if (isWeek) binding.tvTab7 else binding.tvTab30
            target.animate().scaleX(1.06f).scaleY(1.06f).setDuration(90L)
                .withEndAction {
                    target.animate().scaleX(1f).scaleY(1f).setDuration(90L).start()
                }.start()
        }
    }

    private fun styleTab(tab: TextView, selected: Boolean) {
        if (selected) {
            tab.setBackgroundResource(R.drawable.bg_tab_selected)
            tab.setTextColor(ContextCompat.getColor(this, R.color.gold_on))
            tab.paint.isFakeBoldText = true
        } else {
            tab.background = null
            tab.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            tab.paint.isFakeBoldText = false
        }
        tab.invalidate()
    }

    // ---------- 环形图 ----------
    private fun setupDonut() {
        binding.donutChart.setData(
            listOf(
                DonutChartView.Segment(cashAmount.toFloat(), ContextCompat.getColor(this, R.color.teal)),
                DonutChartView.Segment(fixedAmount.toFloat(), ContextCompat.getColor(this, R.color.blue)),
                DonutChartView.Segment(equityAmount.toFloat(), ContextCompat.getColor(this, R.color.gold))
            ),
            if (masked) "****" else "128.6万"
        )
        binding.tvCashPercent.text = percentText(cashAmount)
        binding.tvFixedPercent.text = percentText(fixedAmount)
        binding.tvEquityPercent.text = percentText(equityAmount)
    }

    private fun percentText(part: Double): String =
        String.format(Locale.CHINA, "%.0f%%", part / totalAsset * 100)

    // ---------- 金额渲染（脱敏联动） ----------
    private fun renderMoney() {
        binding.tvTotalAmount.text = if (masked) "****" else moneyFmt.format(totalAsset)

        binding.tvYesterdayGain.text =
            if (masked) "****" else signedMoney(yesterdayGain)
        binding.tvYesterdayGain.setTextColor(
            ContextCompat.getColor(this, if (masked) R.color.text_secondary else semanticColor(yesterdayGain))
        )

        binding.tvTotalRate.text = String.format(Locale.CHINA, "%+.2f%%", totalRate)
        binding.tvTotalRate.setBackgroundResource(
            if (totalRate >= 0) R.drawable.bg_chip_gain else R.drawable.bg_chip_loss
        )
        binding.tvTotalRate.setTextColor(
            ContextCompat.getColor(this, semanticColor(totalRate))
        )

        binding.tvCashAmount.text = if (masked) "****" else moneyFmt.format(cashAmount)
        binding.tvFixedAmount.text = if (masked) "****" else moneyFmt.format(fixedAmount)
        binding.tvEquityAmount.text = if (masked) "****" else moneyFmt.format(equityAmount)

        renderChartSum()
    }

    private fun renderChartSum() {
        val sum = if (periodDays == 7) weekValues.sum() else monthValues.sum()
        binding.tvChartSum.text = if (masked) "****" else signedMoney(sum.toDouble())
        binding.tvChartSum.setTextColor(
            ContextCompat.getColor(this, if (masked) R.color.text_secondary else semanticColor(sum.toDouble()))
        )
    }

    private fun signedMoney(v: Double): String =
        (if (v >= 0) "+" else "-") + moneyFmt.format(abs(v))

    private fun semanticColor(v: Double): Int = if (v >= 0) R.color.gain else R.color.loss

    private fun alphaColor(colorRes: Int, alpha: Int): Int {
        val c = ContextCompat.getColor(this, colorRes)
        return (alpha shl 24) or (c and 0x00FFFFFF)
    }

    // ---------- 持仓适配器 ----------
    inner class ProductAdapter(
        private val onClick: (Product) -> Unit
    ) : RecyclerView.Adapter<ProductAdapter.VH>() {

        private val items = mutableListOf<Product>()

        fun submit(list: List<Product>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        inner class VH(val itemBinding: ItemProductBinding) :
            RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val p = items[position]
            val b = holder.itemBinding
            val accent = ContextCompat.getColor(this@MainActivity, p.accentColor)
            val accentBg = alphaColor(p.accentColor, 0x26)

            b.tvBadge.text = p.badge
            b.tvBadge.setTextColor(accent)
            b.tvBadge.backgroundTintList = ColorStateList.valueOf(accentBg)

            b.tvProductName.text = p.name
            b.tvProductType.text = p.typeDesc

            b.tvRiskTag.text = p.riskLabel
            b.tvRiskTag.setTextColor(accent)
            b.tvRiskTag.backgroundTintList = ColorStateList.valueOf(accentBg)

            b.tvAmount.text = if (masked) "****" else moneyFmt.format(p.amount)

            val gainColor = ContextCompat.getColor(
                this@MainActivity,
                if (masked) R.color.text_secondary else semanticColor(p.dailyGain)
            )
            b.tvDailyGain.text = if (masked) "****" else signedMoney(p.dailyGain)
            b.tvDailyGain.setTextColor(gainColor)

            b.tvDailyRate.text = String.format(Locale.CHINA, "%+.2f%%", p.dailyRate)
            b.tvDailyRate.setTextColor(
                if (masked) ContextCompat.getColor(this@MainActivity, R.color.text_tertiary)
                else gainColor
            )

            b.root.setOnClickListener { onClick(p) }
        }
    }
}
```

---

**实现要点说明**：折线图支持手指滑动取点（虚线辅助线 + 金额气泡，且气泡随脱敏开关打码）、650ms 揭示动画与 7/30 日数据切换；环形图 800ms 扫入动画、分段留缝、中心总额随眼睛开关同步；持仓列表「收益优先 / 金额优先」一键重排，风险标签与类型徽标按产品主色自动着色（`backgroundTintList`），红涨绿跌语义贯穿卡片、图表与列表，所有金额格式化统一走 `DecimalFormat`，Mock 数据中各分项金额与收益均与总额严格对账。