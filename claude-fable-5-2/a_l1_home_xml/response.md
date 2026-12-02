下面是完整的、可直接编译运行的实现。设计稿拆解要点（尺寸按 360dp 基准换算）：

- 页面底色 `#F6F3EC`，左右边距 20dp；顶部胶囊按钮 40dp 高、圆角 20dp；圆形图标按钮 40dp。
- 问候语 21sp Bold；分区标题 20sp Bold；箭头胶囊 56×36dp、圆角 18dp。
- Quick Picks 横向列表：卡片 142dp、封面 142dp（16dp 圆角）、标题 14sp Bold、副标题 12sp。
- "Your Mix" 50sp Bold、行距乘数 0.88，右侧薄荷绿圆形按钮 84dp（`#C6E7C8`）。
- DAILY MIX 卡片 92dp 高、20dp 圆角、`#6E6D22 → #3E2C1E` 渐变。
- 歌曲行：封面 48dp（10dp 圆角）、标题 15sp Bold、副标题 14sp、右侧 36dp 菜单按钮。

依赖（build.gradle 已启用 ViewBinding）：`androidx.appcompat`、`com.google.android.material`、`androidx.constraintlayout`、`androidx.recyclerview`。

---

**app/src/main/res/values/colors.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Page & surfaces -->
    <color name="bg_screen">#F6F3EC</color>
    <color name="ink">#111111</color>
    <color name="ink_pill">#141414</color>
    <color name="white">#FFFFFF</color>
    <color name="chip_bg">#E9E5D9</color>
    <color name="menu_bg">#EFEBE0</color>

    <!-- Text -->
    <color name="text_secondary">#8B8B84</color>
    <color name="daily_sub">#DCDCC6</color>

    <!-- Accents -->
    <color name="lime">#D6E96B</color>
    <color name="mint">#C6E7C8</color>
    <color name="accent_red">#C63A2E</color>

    <!-- Daily mix gradient -->
    <color name="mix_start">#6E6D22</color>
    <color name="mix_mid">#544520</color>
    <color name="mix_end">#3E2C1E</color>

    <!-- Cover placeholders -->
    <color name="cover_one_a">#D9C173</color>
    <color name="cover_one_b">#7C8A4C</color>
    <color name="cover_two_a">#E8A5B8</color>
    <color name="cover_two_b">#A9526F</color>
    <color name="cover_three_a">#454B52</color>
    <color name="cover_three_b">#0E1114</color>
    <color name="cover_four_a">#C9A85E</color>
    <color name="cover_four_b">#5E6B33</color>
    <color name="cover_five_a">#8CA9C4</color>
    <color name="cover_five_b">#2E4763</color>
    <color name="cover_six_a">#B33A2E</color>
    <color name="cover_six_b">#4E1A16</color>
    <color name="cover_daily_a">#EDE7D8</color>
    <color name="cover_daily_b">#BEB6A0</color>
</resources>
```

---

**app/src/main/res/drawable/bg_logo_pill.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/ink_pill" />
    <corners android:radius="20dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_logo_mark.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/lime" />
    <corners android:radius="8dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_icon_circle_dark.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/ink_pill" />
</shape>
```

---

**app/src/main/res/drawable/bg_icon_circle_light.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/chip_bg" />
</shape>
```

---

**app/src/main/res/drawable/bg_arrow_pill.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/chip_bg" />
    <corners android:radius="18dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_mix_shuffle.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint" />
</shape>
```

---

**app/src/main/res/drawable/bg_menu_circle.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/menu_bg" />
</shape>
```

---

**app/src/main/res/drawable/bg_daily_mix.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="@color/mix_start"
        android:centerColor="@color/mix_mid"
        android:endColor="@color/mix_end"
        android:type="linear" />
    <corners android:radius="20dp" />
    <stroke
        android:width="1dp"
        android:color="#26FFFFFF" />
</shape>
```

---

**app/src/main/res/drawable/bg_cover_one.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/cover_one_a"
        android:endColor="@color/cover_one_b"
        android:type="linear" />
    <corners android:radius="16dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_cover_two.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:startColor="@color/cover_two_a"
        android:endColor="@color/cover_two_b"
        android:type="linear" />
    <corners android:radius="16dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_cover_three.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/cover_three_a"
        android:endColor="@color/cover_three_b"
        android:type="linear" />
    <corners android:radius="16dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_cover_four.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:startColor="@color/cover_four_a"
        android:endColor="@color/cover_four_b"
        android:type="linear" />
    <corners android:radius="16dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_cover_five.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:startColor="@color/cover_five_a"
        android:endColor="@color/cover_five_b"
        android:type="linear" />
    <corners android:radius="16dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_cover_six.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/cover_six_a"
        android:endColor="@color/cover_six_b"
        android:type="linear" />
    <corners android:radius="10dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_cover_daily_a.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:startColor="@color/cover_daily_a"
        android:endColor="@color/cover_daily_b"
        android:type="linear" />
    <corners android:radius="8dp" />
</shape>
```

---

**app/src/main/res/drawable/bg_cover_daily_b.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="135"
        android:startColor="@color/cover_six_a"
        android:endColor="@color/cover_three_b"
        android:type="linear" />
    <corners android:radius="8dp" />
</shape>
```

---

**app/src/main/res/drawable/ic_logo.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/ink"
        android:pathData="M12,3v10.55c-0.59,-0.34 -1.27,-0.55 -2,-0.55c-2.21,0 -4,1.79 -4,4s1.79,4 4,4s4,-1.79 4,-4V7h4V3H12z" />
</vector>
```

---

**app/src/main/res/drawable/ic_cloud.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4C9.11,4 6.6,5.64 5.35,8.04C2.34,8.36 0,10.91 0,14c0,3.31 2.69,6 6,6h13c2.76,0 5,-2.24 5,-5C24,12.36 21.95,10.22 19.35,10.04z" />
</vector>
```

---

**app/src/main/res/drawable/ic_gear.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/ink"
        android:pathData="M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94c0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6s3.6,1.62 3.6,3.6S13.98,15.6 12,15.6z" />
</vector>
```

---

**app/src/main/res/drawable/ic_arrow_right.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/ink"
        android:pathData="M4,11h12.17l-5.59,-5.59L12,4l8,8l-8,8l-1.41,-1.41L16.17,13H4V11z" />
</vector>
```

---

**app/src/main/res/drawable/ic_shuffle.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/ink"
        android:pathData="M10.59,9.17L5.41,4L4,5.41l5.17,5.17L10.59,9.17zM14.5,4l2.04,2.04L4,18.59L5.41,20L17.96,7.46L20,9.5V4H14.5zM14.83,13.41l-1.41,1.41l3.13,3.13L14.5,20H20v-5.5l-2.04,2.04L14.83,13.41z" />
</vector>
```

---

**app/src/main/res/drawable/ic_more_vert.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/ink"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2s-2,0.9 -2,2S10.9,8 12,8zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,10 12,10zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,16 12,16z" />
</vector>
```

---

**app/src/main/res/layout/activity_main.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_screen"
    android:clipToPadding="false"
    android:fillViewport="true"
    android:overScrollMode="never"
    android:scrollbars="none"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingStart="20dp"
        android:paddingEnd="20dp"
        android:paddingBottom="28dp">

        <!-- ============================ TOP BAR ============================ -->
        <LinearLayout
            android:id="@+id/topBar"
            android:layout_width="0dp"
            android:layout_height="44dp"
            android:layout_marginTop="16dp"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <LinearLayout
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:background="@drawable/bg_logo_pill"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="7dp"
                android:paddingEnd="16dp">

                <ImageView
                    android:layout_width="26dp"
                    android:layout_height="26dp"
                    android:background="@drawable/bg_logo_mark"
                    android:contentDescription="@string/app_name"
                    android:padding="4dp"
                    android:src="@drawable/ic_logo" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:fontFamily="sans-serif-medium"
                    android:letterSpacing="0.01"
                    android:text="PixelMusic"
                    android:textColor="@color/white"
                    android:textSize="14sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <Space
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_weight="1" />

            <ImageView
                android:id="@+id/btnCloud"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:background="@drawable/bg_icon_circle_dark"
                android:contentDescription="Sync"
                android:padding="10dp"
                android:src="@drawable/ic_cloud" />

            <ImageView
                android:id="@+id/btnSettings"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_icon_circle_light"
                android:contentDescription="Settings"
                android:padding="10dp"
                android:src="@drawable/ic_gear" />
        </LinearLayout>

        <!-- ============================ GREETING ============================ -->
        <TextView
            android:id="@+id/tvGreeting"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="22dp"
            android:fontFamily="sans-serif-medium"
            android:letterSpacing="-0.01"
            android:lineSpacingMultiplier="1.1"
            android:text="Glad to see you, Yo! ANSHU. 🍕"
            android:textColor="@color/ink"
            android:textSize="21sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/topBar"
            tools:text="Glad to see you, Yo! ANSHU. 🍕" />

        <!-- ============================ QUICK PICKS HEADER ============================ -->
        <LinearLayout
            android:id="@+id/quickPicksHeader"
            android:layout_width="0dp"
            android:layout_height="36dp"
            android:layout_marginTop="22dp"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvGreeting">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="sans-serif-medium"
                android:letterSpacing="-0.01"
                android:text="Quick Picks"
                android:textColor="@color/ink"
                android:textSize="20sp"
                android:textStyle="bold" />

            <Space
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_weight="1" />

            <FrameLayout
                android:id="@+id/btnQuickPicksMore"
                android:layout_width="56dp"
                android:layout_height="36dp"
                android:background="@drawable/bg_arrow_pill"
                android:clickable="true"
                android:focusable="true">

                <ImageView
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:layout_gravity="center"
                    android:contentDescription="See all quick picks"
                    android:src="@drawable/ic_arrow_right" />
            </FrameLayout>
        </LinearLayout>

        <!-- ============================ QUICK PICKS LIST ============================ -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvQuickPicks"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:layout_marginEnd="-20dp"
            android:clipToPadding="false"
            android:orientation="horizontal"
            android:overScrollMode="never"
            android:scrollbars="none"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/quickPicksHeader"
            tools:itemCount="3"
            tools:listitem="@layout/item_quick_pick" />

        <!-- ============================ YOUR MIX ============================ -->
        <TextView
            android:id="@+id/tvYourMix"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="30dp"
            android:fontFamily="sans-serif-medium"
            android:letterSpacing="-0.03"
            android:lineSpacingMultiplier="0.88"
            android:text="Your&#10;Mix"
            android:textColor="@color/ink"
            android:textSize="50sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/rvQuickPicks"
            tools:text="Your\nMix" />

        <ImageView
            android:id="@+id/btnShuffleMix"
            android:layout_width="84dp"
            android:layout_height="84dp"
            android:background="@drawable/bg_mix_shuffle"
            android:contentDescription="Shuffle your mix"
            android:padding="28dp"
            android:src="@drawable/ic_shuffle"
            app:layout_constraintBottom_toBottomOf="@id/tvYourMix"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvYourMix" />

        <TextView
            android:id="@+id/tvMixSubtitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:text="Today&#8217;s Mix for you"
            android:textColor="@color/text_secondary"
            android:textSize="15sp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvYourMix" />

        <!-- ============================ DAILY MIX CARD ============================ -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/dailyMixCard"
            android:layout_width="0dp"
            android:layout_height="92dp"
            android:layout_marginTop="26dp"
            android:background="@drawable/bg_daily_mix"
            android:paddingStart="18dp"
            android:paddingEnd="14dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvMixSubtitle">

            <TextView
                android:id="@+id/tvDailyTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="sans-serif-medium"
                android:letterSpacing="0.06"
                android:text="DAILY MIX"
                android:textColor="@color/white"
                android:textSize="22sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toTopOf="@id/tvDailySubtitle"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                app:layout_constraintVertical_chainStyle="packed" />

            <TextView
                android:id="@+id/tvDailySubtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="Based on History"
                android:textColor="@color/daily_sub"
                android:textSize="13sp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvDailyTitle" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="112dp"
                android:layout_height="56dp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <com.google.android.material.card.MaterialCardView
                    android:layout_width="54dp"
                    android:layout_height="54dp"
                    android:rotation="-8"
                    app:cardBackgroundColor="@android:color/transparent"
                    app:cardCornerRadius="8dp"
                    app:cardElevation="0dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:strokeWidth="0dp">

                    <ImageView
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:background="@drawable/bg_cover_daily_a"
                        android:contentDescription="Daily mix cover"
                        android:scaleType="centerCrop" />
                </com.google.android.material.card.MaterialCardView>

                <com.google.android.material.card.MaterialCardView
                    android:layout_width="54dp"
                    android:layout_height="54dp"
                    android:rotation="8"
                    app:cardBackgroundColor="@android:color/transparent"
                    app:cardCornerRadius="8dp"
                    app:cardElevation="0dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:strokeWidth="0dp">

                    <ImageView
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:background="@drawable/bg_cover_daily_b"
                        android:contentDescription="Daily mix cover"
                        android:scaleType="centerCrop" />
                </com.google.android.material.card.MaterialCardView>
            </androidx.constraintlayout.widget.ConstraintLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- ============================ TRACK LIST ============================ -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvTracks"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="18dp"
            android:nestedScrollingEnabled="false"
            android:overScrollMode="never"
            android:scrollbars="none"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/dailyMixCard"
            tools:itemCount="3"
            tools:listitem="@layout/item_track" />

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

**app/src/main/res/layout/item_quick_pick.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="142dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="14dp"
    android:paddingBottom="4dp">

    <com.google.android.material.card.MaterialCardView
        android:id="@+id/cardArt"
        android:layout_width="142dp"
        android:layout_height="142dp"
        android:clickable="true"
        android:focusable="true"
        app:cardBackgroundColor="@color/chip_bg"
        app:cardCornerRadius="16dp"
        app:cardElevation="0dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:strokeWidth="0dp">

        <ImageView
            android:id="@+id/ivArt"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:contentDescription="Quick pick cover"
            android:scaleType="centerCrop"
            tools:background="@drawable/bg_cover_one" />
    </com.google.android.material.card.MaterialCardView>

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:textColor="@color/ink"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/cardArt"
        tools:text="Jind Mahi (Remix)" />

    <TextView
        android:id="@+id/tvSubtitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        tools:text="Mastane, Raaginder, Momina" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

**app/src/main/res/layout/item_track.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="?android:attr/selectableItemBackground"
    android:paddingTop="8dp"
    android:paddingBottom="8dp">

    <com.google.android.material.card.MaterialCardView
        android:id="@+id/cardArt"
        android:layout_width="48dp"
        android:layout_height="48dp"
        app:cardBackgroundColor="@color/chip_bg"
        app:cardCornerRadius="10dp"
        app:cardElevation="0dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:strokeWidth="0dp">

        <ImageView
            android:id="@+id/ivArt"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:contentDescription="Track cover"
            android:scaleType="centerCrop"
            tools:background="@drawable/bg_cover_six" />
    </com.google.android.material.card.MaterialCardView>

    <ImageView
        android:id="@+id/btnMore"
        android:layout_width="36dp"
        android:layout_height="36dp"
        android:background="@drawable/bg_menu_circle"
        android:clickable="true"
        android:contentDescription="More options"
        android:focusable="true"
        android:padding="9dp"
        android:src="@drawable/ic_more_vert"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvBadge"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:letterSpacing="0.06"
        android:maxLines="1"
        android:textColor="@color/accent_red"
        android:textSize="10sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toEndOf="@id/cardArt"
        app:layout_constraintTop_toTopOf="@id/cardArt"
        tools:text="ATTACH" />

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="12dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:textColor="@color/ink"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toEndOf="@id/cardArt"
        app:layout_constraintTop_toBottomOf="@id/tvBadge"
        tools:text="Attach" />

    <TextView
        android:id="@+id/tvSubtitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginTop="2dp"
        android:layout_marginEnd="12dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="14sp"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toEndOf="@id/cardArt"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        tools:text="Sidhu Moose Wala, Steel Banglez" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

**app/src/main/java/com/example/pixelmusic/MainActivity.kt**

```kotlin
package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemTrackBinding

data class QuickPick(
    val title: String,
    val subtitle: String,
    @DrawableRes val art: Int
)

data class Track(
    val title: String,
    val subtitle: String,
    @DrawableRes val art: Int,
    val badge: String? = null
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val quickPicks = listOf(
        QuickPick("Jind Mahi (Rem...)", "Mastane, Raaginder, Momina", R.drawable.bg_cover_one),
        QuickPick("Zikar", "Rito Riba, Saaheal", R.drawable.bg_cover_two),
        QuickPick("Mangda Way", "Talwiinder, Kidd", R.drawable.bg_cover_three),
        QuickPick("Aura", "G Sidhu, Jay Trak", R.drawable.bg_cover_four),
        QuickPick("Sapphire", "Ed Sheeran, Arijit Singh", R.drawable.bg_cover_five)
    )

    private val tracks = listOf(
        Track("Attach", "Sidhu Moose Wala, Steel Banglez", R.drawable.bg_cover_six, "ATTACH"),
        Track("Aura", "G Sidhu, Jay Trak", R.drawable.bg_cover_four, "AURA"),
        Track("Winning Speech", "Karan Aujla", R.drawable.bg_cover_three, null),
        Track("Zikar", "Rito Riba, Saaheal", R.drawable.bg_cover_two, null),
        Track("Sapphire", "Ed Sheeran, Arijit Singh", R.drawable.bg_cover_five, null),
        Track("Jind Mahi (Remix)", "Mastane, Raaginder, Momina", R.drawable.bg_cover_one, null)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bindHeader()
        bindQuickPicks()
        bindTracks()
    }

    private fun bindHeader() {
        binding.btnCloud.setOnClickListener {
            toast("Library sync started")
        }
        binding.btnSettings.setOnClickListener {
            toast("Settings")
        }
        binding.btnQuickPicksMore.setOnClickListener {
            toast("Showing all quick picks")
        }
        binding.btnShuffleMix.setOnClickListener {
            toast("Shuffling your mix")
        }
        binding.dailyMixCard.setOnClickListener {
            toast("Playing Daily Mix")
        }
    }

    private fun bindQuickPicks() {
        binding.rvQuickPicks.apply {
            setHasFixedSize(true)
            adapter = QuickPickAdapter(quickPicks) { item ->
                toast("Playing ${item.title}")
            }
        }
    }

    private fun bindTracks() {
        binding.rvTracks.apply {
            setHasFixedSize(true)
            adapter = TrackAdapter(tracks) { item ->
                toast("Playing ${item.title}")
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

class QuickPickAdapter(
    private val items: List<QuickPick>,
    private val onClick: (QuickPick) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    class QuickPickViewHolder(val binding: ItemQuickPickBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
        val binding = ItemQuickPickBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return QuickPickViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            ivArt.setBackgroundResource(item.art)
            tvTitle.text = item.title
            tvSubtitle.text = item.subtitle
            root.setOnClickListener { onClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size
}

class TrackAdapter(
    private val items: List<Track>,
    private val onClick: (Track) -> Unit
) : RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {

    class TrackViewHolder(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            ivArt.setBackgroundResource(item.art)
            tvTitle.text = item.title
            tvSubtitle.text = item.subtitle
            tvBadge.text = item.badge ?: ""
            tvBadge.visibility = if (item.badge.isNullOrEmpty()) View.GONE else View.VISIBLE
            root.setOnClickListener { onClick(item) }
            btnMore.setOnClickListener {
                Toast.makeText(
                    root.context,
                    "Options for ${item.title}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
```

---

补充两点实现说明：封面图用 `bg_cover_*.xml` 渐变占位（接口上换成 Glide/Coil 加载真实 `ImageView` 即可，尺寸与圆角已固定）；`item_quick_pick` 的 `layout_marginEnd="14dp"` 与 RecyclerView 的 `layout_marginEnd="-20dp"` 配合，实现了设计稿中第三张卡片被右边缘裁切的效果。