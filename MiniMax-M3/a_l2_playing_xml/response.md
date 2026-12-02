下面给出完整可运行实现。界面按设计稿比例使用固定基准宽度 `306dp`，并通过 `ConstraintLayout`、自定义圆角背景及封面占位图还原整体结构。

> 项目需启用 ViewBinding，并在 `build.gradle.kts` 中添加：
> ```kotlin
> buildFeatures {
>     viewBinding = true
> }
> ```

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="screen_background">#75A08E</color>
    <color name="panel_background">#9CC0AD</color>
    <color name="cover_background">#557166</color>
    <color name="cover_deep">#294E42</color>
    <color name="cover_mid">#789386</color>
    <color name="cover_light">#A0B8A7</color>
    <color name="dark_green">#075C43</color>
    <color name="dark_green_pressed">#064D39</color>
    <color name="light_blue">#B4D2ED</color>
    <color name="light_blue_pressed">#A5C7E6</color>
    <color name="button_fill">#F1F5F3</color>
    <color name="button_fill_pressed">#E2EBE7</color>
    <color name="button_stroke">#F7FBF9</color>
    <color name="black">#050A08</color>
    <color name="white">#FFFFFF</color>
    <color name="transparent">#00000000</color>
</resources>
```

### `res/drawable/bg_screen.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/screen_background" />
    <corners android:radius="30dp" />
</shape>
```

### `res/drawable/bg_top_control.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/button_fill" />
    <corners android:radius="14dp" />
</shape>
```

### `res/drawable/bg_pill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/button_fill" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_round_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/button_fill" />
</shape>
```

### `res/drawable/bg_previous_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/dark_green" />
    <corners android:radius="28dp" />
</shape>
```

### `res/drawable/bg_play_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/light_blue" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_next_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/dark_green" />
    <corners android:radius="28dp" />
</shape>
```

### `res/drawable/bg_bottom_bar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/button_fill" />
    <corners android:radius="28dp" />
    <stroke
        android:width="1dp"
        android:color="@color/button_stroke" />
</shape>
```

### `res/drawable/bg_bottom_action.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/button_fill" />
    <corners android:radius="1dp" />
</shape>
```

### `res/drawable/bg_lossless_chip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#7EAA94" />
    <corners android:radius="10dp" />
</shape>
```

### `res/drawable/bg_progress_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#467A68" />
    <corners android:radius="2dp" />
</shape>
```

### `res/drawable/cover_art.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:startColor="@color/cover_deep"
                android:centerColor="@color/cover_background"
                android:endColor="@color/cover_mid" />
        </shape>
    </item>

    <item
        android:top="54dp"
        android:bottom="24dp">
        <shape android:shape="rectangle">
            <gradient
                android:angle="90"
                android:startColor="@color/cover_deep"
                android:centerColor="@color/cover_mid"
                android:endColor="@color/cover_light" />
        </shape>
    </item>

    <item
        android:left="42dp"
        android:top="104dp"
        android:right="42dp"
        android:bottom="36dp">
        <shape android:shape="rectangle">
            <solid android:color="#607F70" />
            <corners android:radius="40dp" />
        </shape>
    </item>

    <item
        android:left="132dp"
        android:top="112dp"
        android:right="162dp"
        android:bottom="34dp">
        <shape android:shape="rectangle">
            <solid android:color="#D37F8B" />
            <corners android:radius="15dp" />
        </shape>
    </item>
</layer-list>
```

### `res/drawable/cover_art_mask.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/transparent" />
    <corners android:radius="16dp" />
</shape>
```

### `res/drawable/ic_chevron_down.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/dark_green"
        android:pathData="M4.5,7.25L10,12.5L15.5,7.25L14.05,5.9L10,9.75L5.95,5.9Z" />
</vector>
```

### `res/drawable/ic_cast.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/dark_green"
        android:pathData="M4,2.5H9V4.5H4ZM4,6H7V8H4ZM11.5,4.5C13.71,4.5 15.5,6.29 15.5,8.5H13.5C13.5,7.4 12.6,6.5 11.5,6.5ZM11.5,2.5C15.09,2.5 18,5.41 18,9H16C16,6.52 13.98,4.5 11.5,4.5Z" />
    <path
        android:fillColor="@color/dark_green"
        android:pathData="M4,10H7C7,11.66 8.34,13 10,13V15C6.69,15 4,12.31 4,9ZM4,17H3C3,17.55 3.45,18 4,18H4Z" />
</vector>
```

### `res/drawable/ic_queue.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/dark_green"
        android:pathData="M2,4H13V5.5H2ZM2,8H13V9.5H2ZM2,12H9V13.5H2Z" />
    <path
        android:fillColor="@color/dark_green"
        android:pathData="M15,8L18,10.5L15,13ZM12.5,8L15.5,10.5L12.5,13Z" />
</vector>
```

### `res/drawable/ic_lyrics.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/dark_green"
        android:pathData="M3,3H17V17H3ZM5,5V15H15V5ZM7,7H13V9H7ZM7,11H13V13H7Z" />
</vector>
```

### `res/drawable/ic_more.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/dark_green"
        android:pathData="M10,4A1.25,1.25 0,1 0,10 6.5A1.25,1.25 0,1 0,10 4M10,8.75A1.25,1.25 0,1 0,10 11.25A1.25,1.25 0,1 0,10 8.75M10,13.5A1.25,1.25 0,1 0,10 16A1.25,1.25 0,1 0,10 13.5" />
</vector>
```

### `res/drawable/ic_previous.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/white"
        android:pathData="M5,4H7V16H5ZM16,4L8,10L16,16Z" />
</vector>
```

### `res/drawable/ic_pause.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/black"
        android:pathData="M5,4H8.5V16H5ZM11.5,4H15V16H11.5Z" />
</vector>
```

### `res/drawable/ic_next.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/white"
        android:pathData="M13,4H15V16H13ZM4,4L12,10L4,16Z" />
</vector>
```

### `res/drawable/ic_shuffle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/black"
        android:pathData="M2,4H5L15,16H18V18H14L4,6H2ZM2,14H4L8,10L10,12L8.5,13.5L10,15L11.5,13.5L7,9L2,14ZM15,4L13,6L14.5,7.5L16,6H18V4Z" />
</vector>
```

### `res/drawable/ic_repeat.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/black"
        android:pathData="M6,4H14V2L18,5.5L14,9V7H7V10H5V6C5,4.9 5.9,4 7,4ZM14,16H6V18L2,14.5L6,11V13H13V10H15V14C15,15.1 14.1,16 13,16Z" />
</vector>
```

### `res/drawable/ic_favorite.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="@color/black"
        android:pathData="M10,17.2L8.65,15.95C4.85,12.35 2.5,10.1 2.5,7.45C2.5,5.35 4.15,3.7 6.25,3.7C7.55,3.7 8.85,4.35 9.7,5.4C10.55,4.35 11.85,3.7 13.15,3.7C15.25,3.7 16.9,5.35 16.9,7.45C16.9,10.1 14.55,12.35 10.75,15.94ZM6.25,5.2C5.02,5.2 4,6.22 4,7.45C4,9.05 5.45,10.66 10,14.55C14.55,10.66 16,9.05 16,7.45C16,6.22 14.98,5.2 13.75,5.2C12.55,5.2 11.55,6.02 10.9,7.25H9.1C8.45,6.02 7.45,5.2 6.25,5.2Z" />
</vector>
```

### `res/drawable/ic_cover_smoke_left.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="90dp"
    android:height="100dp"
    android:viewportWidth="90"
    android:viewportHeight="100">
    <path
        android:fillColor="#294E42"
        android:pathData="M0,0H90V25C78,32 72,45 70,57C68,72 58,82 48,88C39,93 27,96 19,100H0Z" />
    <path
        android:fillColor="#A0B8A7"
        android:pathData="M0,24C12,18 24,23 30,33C36,43 30,51 22,55C13,60 5,55 0,49Z" />
</vector>
```

### `res/drawable/ic_cover_smoke_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="110dp"
    android:height="100dp"
    android:viewportWidth="110"
    android:viewportHeight="100">
    <path
        android:fillColor="#294E42"
        android:pathData="M110,0H0V28C15,34 23,47 23,61C23,77 37,87 55,92C72,97 88,100 110,100Z" />
    <path
        android:fillColor="#8EA797"
        android:pathData="M110,20C94,17 83,25 81,37C79,47 89,53 100,49C108,46 112,39 116,33Z" />
</vector>
```

### `res/drawable/ic_cover_person.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="70dp"
    android:height="150dp"
    android:viewportWidth="70"
    android:viewportHeight="150">
    <path
        android:fillColor="#1C4038"
        android:pathData="M29,15C29,7 34,2 41,2C49,2 52,9 49,17L46,30H32Z" />
    <path
        android:fillColor="#D88996"
        android:pathData="M28,37C35,30 45,30 51,38L54,68L48,103L43,142H30L27,101L23,66Z" />
    <path
        android:fillColor="#B75D73"
        android:pathData="M24,57C18,64 17,80 23,91C28,99 38,97 41,89L38,58Z" />
    <path
        android:fillColor="#D88996"
        android:pathData="M42,38C48,42 49,51 46,60L42,73L37,69L39,48Z" />
    <path
        android:fillColor="#789386"
        android:pathData="M30,34L40,33L43,46L36,58L28,48Z" />
</vector>
```

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/screen_background"
    tools:context=".MainActivity"
    tools:ignore="HardcodedText">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollContainer"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:paddingBottom="12dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_screen"
            android:paddingStart="14dp"
            android:paddingEnd="14dp">

            <androidx.constraintlayout.widget.Guideline
                android:id="@+id/contentStart"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                app:layout_constraintGuide_percent="0.045" />

            <androidx.constraintlayout.widget.Guideline
                android:id="@+id/contentEnd"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                app:layout_constraintGuide_percent="0.955" />

            <ImageButton
                android:id="@+id/buttonCollapse"
                android:layout_width="38dp"
                android:layout_height="32dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_top_control"
                android:contentDescription="@string/collapse"
                android:padding="9dp"
                android:src="@drawable/ic_chevron_down"
                app:layout_constraintStart_toStartOf="@id/contentStart"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/textNowPlaying"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="13dp"
                android:fontFamily="sans-serif-medium"
                android:includeFontPadding="false"
                android:text="Now Playing"
                android:textColor="@color/dark_green"
                android:textSize="14sp"
                app:layout_constraintBottom_toBottomOf="@id/buttonCollapse"
                app:layout_constraintStart_toEndOf="@id/buttonCollapse"
                app:layout_constraintTop_toTopOf="@id/buttonCollapse" />

            <ImageButton
                android:id="@+id/buttonCast"
                android:layout_width="38dp"
                android:layout_height="32dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_top_control"
                android:contentDescription="@string/cast"
                android:padding="8dp"
                android:src="@drawable/ic_cast"
                app:layout_constraintEnd_toStartOf="@id/buttonQueue"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageButton
                android:id="@+id/buttonQueue"
                android:layout_width="38dp"
                android:layout_height="32dp"
                android:layout_marginStart="8dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_top_control"
                android:contentDescription="@string/queue"
                android:padding="8dp"
                android:src="@drawable/ic_queue"
                app:layout_constraintEnd_toEndOf="@id/contentEnd"
                app:layout_constraintTop_toTopOf="parent" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/coverContainer"
                android:layout_width="0dp"
                android:layout_height="244dp"
                android:layout_marginTop="17dp"
                android:background="@drawable/cover_art"
                android:clipToOutline="true"
                android:elevation="0dp"
                android:outlineProvider="background"
                app:layout_constraintEnd_toEndOf="@id/contentEnd"
                app:layout_constraintStart_toStartOf="@id/contentStart"
                app:layout_constraintTop_toBottomOf="@id/buttonCollapse">

                <ImageView
                    android:id="@+id/coverSmokeLeft"
                    android:layout_width="90dp"
                    android:layout_height="100dp"
                    android:layout_marginStart="0dp"
                    android:layout_marginTop="35dp"
                    android:contentDescription="@null"
                    android:scaleType="fitXY"
                    android:src="@drawable/ic_cover_smoke_left"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <ImageView
                    android:id="@+id/coverSmokeRight"
                    android:layout_width="110dp"
                    android:layout_height="100dp"
                    android:layout_marginTop="0dp"
                    android:layout_marginEnd="0dp"
                    android:contentDescription="@null"
                    android:scaleType="fitXY"
                    android:src="@drawable/ic_cover_smoke_right"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <ImageView
                    android:id="@+id/coverPerson"
                    android:layout_width="70dp"
                    android:layout_height="150dp"
                    android:contentDescription="@null"
                    android:scaleType="fitXY"
                    android:src="@drawable/ic_cover_person"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/coverTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="31dp"
                    android:fontFamily="serif"
                    android:includeFontPadding="false"
                    android:letterSpacing="0.25"
                    android:text="HUSN"
                    android:textColor="@color/white"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/coverArtist"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="17dp"
                    android:fontFamily="serif"
                    android:includeFontPadding="false"
                    android:letterSpacing="0.12"
                    android:text="ANUV JAIN"
                    android:textColor="@color/white"
                    android:textSize="8sp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent" />

                <View
                    android:layout_width="0dp"
                    android:layout_height="1dp"
                    android:alpha="0.15"
                    android:background="@color/white"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintVertical_bias="0.66" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <TextView
                android:id="@+id/textSongTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="23dp"
                android:fontFamily="sans-serif-medium"
                android:includeFontPadding="false"
                android:text="Husn"
                android:textColor="@color/dark_green"
                android:textSize="18sp"
                app:layout_constraintStart_toStartOf="@id/contentStart"
                app:layout_constraintTop_toBottomOf="@id/coverContainer" />

            <TextView
                android:id="@+id/textArtist"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="5dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:text="Anuv Jain"
                android:textColor="@color/dark_green"
                android:textSize="14sp"
                app:layout_constraintStart_toStartOf="@id/contentStart"
                app:layout_constraintTop_toBottomOf="@id/textSongTitle" />

            <ImageButton
                android:id="@+id/buttonLyrics"
                android:layout_width="39dp"
                android:layout_height="31dp"
                android:background="@drawable/bg_pill"
                android:contentDescription="@string/lyrics"
                android:padding="9dp"
                android:src="@drawable/ic_lyrics"
                app:layout_constraintBottom_toBottomOf="@id/textArtist"
                app:layout_constraintEnd_toStartOf="@id/buttonMore"
                app:layout_constraintTop_toTopOf="@id/textSongTitle" />

            <ImageButton
                android:id="@+id/buttonMore"
                android:layout_width="38dp"
                android:layout_height="31dp"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_pill"
                android:contentDescription="@string/more"
                android:padding="8dp"
                android:src="@drawable/ic_more"
                app:layout_constraintBottom_toBottomOf="@id/textArtist"
                app:layout_constraintEnd_toEndOf="@id/contentEnd"
                app:layout_constraintTop_toTopOf="@id/textSongTitle" />

            <View
                android:id="@+id/progressTrack"
                android:layout_width="0dp"
                android:layout_height="4dp"
                android:layout_marginTop="19dp"
                android:background="@drawable/bg_progress_track"
                app:layout_constraintEnd_toEndOf="@id/contentEnd"
                app:layout_constraintStart_toStartOf="@id/contentStart"
                app:layout_constraintTop_toBottomOf="@id/textArtist" />

            <View
                android:id="@+id/progressThumb"
                android:layout_width="12dp"
                android:layout_height="12dp"
                android:background="@drawable/bg_round_button"
                android:backgroundTint="@color/dark_green"
                app:layout_constraintBottom_toBottomOf="@id/progressTrack"
                app:layout_constraintStart_toStartOf="@id/progressTrack"
                app:layout_constraintTop_toTopOf="@id/progressTrack" />

            <TextView
                android:id="@+id/textElapsed"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:fontFamily="sans-serif-medium"
                android:includeFontPadding="false"
                android:text="00:04"
                android:textColor="@color/dark_green"
                android:textSize="11sp"
                app:layout_constraintStart_toStartOf="@id/contentStart"
                app:layout_constraintTop_toBottomOf="@id/progressTrack" />

            <TextView
                android:id="@+id/textLossless"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="7dp"
                android:background="@drawable/bg_lossless_chip"
                android:fontFamily="sans-serif-medium"
                android:gravity="center"
                android:includeFontPadding="false"
                android:paddingStart="9dp"
                android:paddingTop="4dp"
                android:paddingEnd="9dp"
                android:paddingBottom="4dp"
                android:text="Hi-RES LOSSLESS"
                android:textColor="@color/dark_green"
                android:textSize="9sp"
                app:layout_constraintBottom_toBottomOf="@id/textElapsed"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="@id/textElapsed" />

            <TextView
                android:id="@+id/textDuration"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:fontFamily="sans-serif-medium"
                android:includeFontPadding="false"
                android:text="03:37"
                android:textColor="@color/dark_green"
                android:textSize="11sp"
                app:layout_constraintEnd_toEndOf="@id/contentEnd"
                app:layout_constraintTop_toBottomOf="@id/progressTrack" />

            <ImageButton
                android:id="@+id/buttonPrevious"
                android:layout_width="79dp"
                android:layout_height="56dp"
                android:layout_marginTop="19dp"
                android:background="@drawable/bg_previous_button"
                android:contentDescription="@string/previous"
                android:padding="18dp"
                android:src="@drawable/ic_previous"
                app:layout_constraintStart_toStartOf="@id/contentStart"
                app:layout_constraintTop_toBottomOf="@id/textElapsed" />

            <ImageButton
                android:id="@+id/buttonPlayPause"
                android:layout_width="79dp"
                android:layout_height="56dp"
                android:layout_marginStart="14dp"
                android:background="@drawable/bg_play_button"
                android:contentDescription="@string/play_pause"
                android:padding="18dp"
                android:src="@drawable/ic_pause"
                app:layout_constraintStart_toEndOf="@id/buttonPrevious"
                app:layout_constraintTop_toTopOf="@id/buttonPrevious" />

            <ImageButton
                android:id="@+id/buttonNext"
                android:layout_width="79dp"
                android:layout_height="56dp"
                android:layout_marginStart="14dp"
                android:background="@drawable/bg_next_button"
                android:contentDescription="@string/next"
                android:padding="18dp"
                android:src="@drawable/ic_next"
                app:layout_constraintEnd_toEndOf="@id/contentEnd"
                app:layout_constraintStart_toEndOf="@id/buttonPlayPause"
                app:layout_constraintTop_toTopOf="@id/buttonPrevious" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/bottomBar"
                android:layout_width="0dp"
                android:layout_height="46dp"
                android:layout_marginTop="14dp"
                android:layout_marginBottom="0dp"
                android:background="@drawable/bg_bottom_bar"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="@id/contentEnd"
                app:layout_constraintStart_toStartOf="@id/contentStart"
                app:layout_constraintTop_toBottomOf="@id/buttonPrevious">

                <ImageButton
                    android:id="@+id/buttonShuffle"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:background="@drawable/bg_bottom_action"
                    android:contentDescription="@string/shuffle"
                    android:padding="12dp"
                    android:src="@drawable/ic_shuffle"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/buttonRepeat"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintWidth_percent="0.333" />

                <View
                    android:id="@+id/separatorOne"
                    android:layout_width="1dp"
                    android:layout_height="0dp"
                    android:background="@color/screen_background"
                    android:alpha="0.65"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/buttonRepeat"
                    app:layout_constraintTop_toTopOf="parent" />

                <ImageButton
                    android:id="@+id/buttonRepeat"
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:background="@drawable/bg_bottom_action"
                    android:content