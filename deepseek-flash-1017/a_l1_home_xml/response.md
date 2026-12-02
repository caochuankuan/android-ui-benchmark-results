`res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="screen_bg">#F8F5EA</color>
    <color name="text_primary">#12120F</color>
    <color name="text_secondary">#6E6D64</color>
    <color name="top_icon_bg">#E9E7DC</color>
    <color name="arrow_bg">#E6E4D9</color>
    <color name="logo_bg">#0F0F0C</color>
    <color name="mint">#BDF3D4</color>
    <color name="mint_icon">#21412D</color>
    <color name="daily_card_text">#F7F6EC</color>
    <color name="daily_card_subtext">#CED0B6</color>
    <color name="track_card_bg">#FFFFFF</color>
    <color name="more_bg">#ECEAE0</color>
    <color name="cover_placeholder">#D7D3C5</color>
    <color name="white">#FFFFFF</color>
    <color name="black">#FF000000</color>
</resources>
```

`res/drawable/bg_logo_badge.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/logo_bg" />
    <corners android:radius="11dp" />
</shape>
```

`res/drawable/bg_top_icon.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/top_icon_bg" />
</shape>
```

`res/drawable/bg_arrow_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/arrow_bg" />
    <corners android:radius="18dp" />
</shape>
```

`res/drawable/bg_shuffle_circle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint" />
</shape>
```

`res/drawable/bg_cover_round.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/cover_placeholder" />
    <corners android:radius="10dp" />
</shape>
```

`res/drawable/bg_cover_round_small.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/cover_placeholder" />
    <corners android:radius="10dp" />
</shape>
```

`res/drawable/bg_thumb_round.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/cover_placeholder" />
    <corners android:radius="7dp" />
</shape>
```

`res/drawable/bg_daily_mix.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:centerColor="#484D20"
        android:endColor="#23260F"
        android:startColor="#6B702D"
        android:type="linear" />
    <corners android:radius="22dp" />
</shape>
```

`res/drawable/bg_pill_white.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFDF6" />
    <corners android:radius="24dp" />
</shape>
```

`res/drawable/bg_more_circle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/more_bg" />
</shape>
```

`res/drawable/bg_track_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/track_card_bg" />
    <corners android:radius="16dp" />
</shape>
```

`res/drawable/ic_music_note.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,3v10.55c-0.59,-0.34 -1.27,-0.55 -2,-0.55 -2.21,0 -4,1.79 -4,4s1.79,4 4,4 4,-1.79 4,-4V7h4V3h-6z" />
</vector>
```

`res/drawable/ic_cloud.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#12120F"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4 9.11,4 6.6,5.64 5.35,8.04 2.34,8.36 0,10.91 0,14c0,3.31 2.69,6 6,6h13c2.76,0 5,-2.24 5,-5 0,-2.64 -2.05,-4.78 -4.65,-4.96z" />
</vector>
```

`res/drawable/ic_settings.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#12120F"
        android:pathData="M19.43,12.98c0.04,-0.32 0.07,-0.65 0.07,-0.98s-0.03,-0.66 -0.07,-0.98l2.11,-1.65c0.19,-0.15 0.24,-0.42 0.12,-0.64l-2,-3.46c-0.12,-0.22 -0.37,-0.31 -0.6,-0.22l-2.49,1c-0.52,-0.4 -1.08,-0.73 -1.69,-0.98L14.5,2.42c-0.04,-0.24 -0.24,-0.42 -0.49,-0.42h-4c-0.25,0 -0.45,0.18 -0.49,0.42L9.14,5.07c-0.61,0.25 -1.17,0.59 -1.69,0.98l-2.49,-1c-0.22,-0.08 -0.47,0 -0.6,0.22l-2,3.46c-0.13,0.22 -0.07,0.49 0.12,0.64l2.11,1.65c-0.04,0.32 -0.07,0.65 -0.07,0.98s0.03,0.66 0.07,0.98l-2.11,1.65c-0.19,0.15 -0.24,0.42 -0.12,0.64l2,3.46c0.12,0.22 0.37,0.31 0.6,0.22l2.49,-1c0.52,0.4 1.08,0.73 1.69,0.98l0.38,2.65c0.04,0.24 0.24,0.42 0.49,0.42h4c0.25,0 0.45,-0.18 0.49,-0.42l0.38,-2.65c0.61,-0.25 1.17,-0.59 1.69,-0.98l2.49,1c0.22,0.08 0.47,0 0.6,-0.22l2,-3.46c0.12,-0.22 0.07,-0.49 -0.12,-0.64l-2.11,-1.65zM12,15.5c-1.93,0 -3.5,-1.57 -3.5,-3.5s1.57,-3.5 3.5,-3.5 3.5,1.57 3.5,3.5 -1.57,3.5 -3.5,3.5z" />
</vector>
```

`res/drawable/ic_arrow_right.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#12120F"
        android:pathData="M8,5L16,12L8,19L6.6,17.6L13.2,12L6.6,6.4Z" />
</vector>
```

`res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#21412D"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

`res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#12120F"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

`res/drawable/cover_jind_mahi.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="112dp"
    android:height="112dp"
    android:viewportWidth="112"
    android:viewportHeight="112">
    <path
        android:fillColor="#D9AD68"
        android:pathData="M0,0h112v112h-112z" />
    <path
        android:fillColor="#E7C98F"
        android:pathData="M0,0h112v54c-18,8 -39,5 -58,-2c-21,-8 -37,-7 -54,-1z" />
    <path
        android:fillColor="#A56B2E"
        android:pathData="M0,63c19,-9 38,-8 57,0c22,9 39,9 55,2v47h-112z" />
    <path
        android:fillColor="#6D4721"
        android:pathData="M0,93c21,-8 42,-6 64,3c19,8 35,8 48,2v14h-112z" />
    <path
        android:fillColor="#EBCF92"
        android:pathData="M0,78c16,-6 32,-5 49,1c21,8 42,10 63,1v7c-20,6 -38,5 -56,-1c-19,-7 -38,-9 -56,-2z" />
    <path
        android:fillColor="#5A3A1C"
        android:pathData="M58,112C61,92 66,78 78,66C73,82 74,98 80,112Z" />
    <path
        android:fillColor="#7D4D26"
        android:pathData="M66,112C68,98 72,88 82,76L85,80C77,93 74,102 73,112Z" />
    <path
        android:fillColor="#3E2B17"
        android:pathData="M78,50C82.42,50 86,53.58 86,58C86,62.42 82.42,66 78,66C73.58,66 70,62.42 70,58C70,53.58 73.58,50 78,50Z" />
    <path
        android:fillColor="#B77A31"
        android:pathData="M76,54C80,54 83,57 83,61C83,65 80,68 76,68C72,68 69,65 69,61C69,57 72,54 76,54Z" />
    <path
        android:fillColor="#5C391A"
        android:pathData="M78,52C81,52 84,55 84,58L83,60C80,58 77,58 74,60L73,58C73,55 75,52 78,52Z" />
</vector>
```

`res/drawable/cover_zikar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="112dp"
    android:height="112dp"
    android:viewportWidth="112"
    android:viewportHeight="112">
    <path
        android:fillColor="#171313"
        android:pathData="M0,0h112v112h-112z" />
    <path
        android:fillColor="#E7B4C7"
        android:pathData="M5,5h102v102h-102z" />
    <path
        android:fillColor="#171313"
        android:pathData="M13,13h86v4h-86zM13,95h86v4h-86zM13,13h4v86h-4zM95,13h4v86h-4z" />
    <path
        android:fillColor="#B78E56"
        android:pathData="M22,28h68v64h-68z" />
    <path
        android:fillColor="#D9B77C"
        android:pathData="M25,31h62v58h-62z" />
    <path
        android:fillColor="#171313"
        android:pathData="M34,31h2v58h-2zM55,31h1.5v58h-1.5zM76,31h2v58h-2z" />
    <path
        android:fillColor="#D8D0C3"
        android:pathData="M27,42h58v31h-58z" />
    <path
        android:fillColor="#171313"
        android:pathData="M50,93L50,67C50,61 54,57 61,57L78,57C85,57 88,61 88,67L88,93Z" />
    <path
        android:fillColor="#C39172"
        android:pathData="M66,51C66,43 71,38 78,38C85,38 90,43 90,51C90,58 85,63 78,63C71,63 66,58 66,51Z" />
    <path
        android:fillColor="#171313"
        android:pathData="M68,45C72,41 83,40 89,45L89,49C85,46 73,46 68,49Z" />
    <path
        android:fillColor="#171313"
        android:pathData="M72,54C74,52 76,52 78,54C80,52 82,52 84,54C84,57 82,59 80,59L79,63L77,63L76,59C74,59 72,57 72,54Z" />
    <path
        android:fillColor="#00000000"
        android:pathData="M24,20Q32,13 40,20Q48,27 56,20Q64,13 72,20Q80,27 88,20M24,92Q32,85 40,92Q48,99 56,92Q64,85 72,92Q80,99 88,92"
        android:strokeColor="#171313"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

`res/drawable/cover_mangda.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="112dp"
    android:height="112dp"
    android:viewportWidth="112"
    android:viewportHeight="112">
    <path
        android:fillColor="#0D0E0D"
        android:pathData="M0,0h112v112h-112z" />
    <path
        android:fillColor="#1D1F1C"
        android:pathData="M15,112C18,80 28,48 51,34L60,31L70,35C91,49 99,79 101,112Z" />
    <path
        android:fillColor="#30322E"
        android:pathData="M22,112C26,85 33,61 48,47L57,42L67,46C82,59 90,84 94,112Z" />
    <path
        android:fillColor="#B7B8B0"
        android:pathData="M40,58C40,42 50,29 63,29C76,29 86,42 86,58C86,78 77,96 63,96C49,96 40,78 40,58Z" />
    <path
        android:fillColor="#8E8F87"
        android:pathData="M44,68C47,82 54,91 63,91C72,91 79,82 82,68C77,78 70,83 63,83C56,83 49,78 44,68Z" />
    <path
        android:fillColor="#0D0E0D"
        android:pathData="M46,55C50,51 55,51 59,55C55,60 50,60 46,55ZM68,55C72,51 77,51 81,55C77,60 72,60 68,55Z" />
    <path
        android:fillColor="#0D0E0D"
        android:pathData="M59,70C60,66 66,66 67,70C67,74 65,77 63,77C61,77 59,74 59,70Z" />
    <path
        android:fillColor="#0D0E0D"
        android:pathData="M49,82C54,85 59,86 63,86C68,86 73,85 78,82C73,88 68,91 63,91C58,91 53,88 49,82Z" />
    <path
        android:fillColor="#4C4E48"
        android:pathData="M39,51C42,35 51,26 63,26C75,26 84,35 87,51L83,51C80,39 73,32 63,32C53,32 46,39 43,51Z" />
</vector>
```

`res/drawable/cover_attach.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="112dp"
    android:height="112dp"
    android:viewportWidth="112"
    android:viewportHeight="112">
    <path
        android:fillColor="#0A0A09"
        android:pathData="M0,0h112v112h-112z" />
    <path
        android:fillColor="#D9D7CB"
        android:pathData="M8,17h96v78h-96z" />
    <path
        android:fillColor="#B5B2A7"
        android:pathData="M8,17h96v10h-96z" />
    <path
        android:fillColor="#1A1B18"
        android:pathData="M18,95L22,58C23,51 28,47 35,47C42,47 47,51 48,58L52,95Z" />
    <path
        android:fillColor="#0A0A09"
        android:pathData="M25,51C25,44 29,39 36,39C43,39 47,44 47,51C47,58 43,63 36,63C29,63 25,58 25,51Z" />
    <path
        android:fillColor="#1A1B18"
        android:pathData="M55,95L57,62C58,54 63,50 70,50C77,50 82,54 83,62L85,95Z" />
    <path
        android:fillColor="#0A0A09"
        android:pathData="M61,54C61,47 65,42 71,42C77,42 81,47 81,54C81,61 77,66 71,66C65,66 61,61 61,54Z" />
    <path
        android:fillColor="#1A1B18"
        android:pathData="M83,95L84,67C85,61 89,58 94,58L102,58L104,95Z" />
    <path
        android:fillColor="#0A0A09"
        android:pathData="M87,61C87,55 90,51 95,51C100,51 103,55 103,61C103,67 100,71 95,71C90,71 87,67 87,61Z" />
    <path
        android:fillColor="#F4F3EB"
        android:pathData="M17,78h77v5h-77z" />
    <path
        android:fillColor="#0A0A09"
        android:pathData="M17,83h77v5h-77z" />
</vector>
```

`res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/screen_bg"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingTop="12dp">

            <ImageView
                android:id="@+id/ivLogo"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:layout_marginStart="18dp"
                android:background="@drawable/bg_logo_badge"
                android:contentDescription="@null"
                android:padding="7dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_music_note"
                android:tint="@color/screen_bg"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvBrand"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:text="PixelMusic"
                android:textColor="@color/text_primary"
                android:textSize="17sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/ivLogo"
                app:layout_constraintStart_toEndOf="@id/ivLogo"
                app:layout_constraintTop_toTopOf="@id/ivLogo" />

            <ImageView
                android:id="@+id/ivCloud"
                android:layout_width="30dp"
                android:layout_height="30dp"
                android:layout_marginEnd="8dp"
                android:background="@drawable/bg_top_icon"
                android:contentDescription="@null"
                android:padding="7dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_cloud"
                app:layout_constraintBottom_toBottomOf="@id/ivLogo"
                app:layout_constraintEnd_toStartOf="@id/ivSettings"
                app:layout_constraintTop_toTopOf="@id/ivLogo" />

            <ImageView
                android:id="@+id/ivSettings"
                android:layout_width="30dp"
                android:layout_height="30dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_top_icon"
                android:contentDescription="@null"
                android:padding="7dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_settings"
                app:layout_constraintBottom_toBottomOf="@id/ivLogo"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/ivLogo" />

            <TextView
                android:id="@+id/tvGreeting"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="16dp"
                android:layout_marginEnd="18dp"
                android:ellipsize="end"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="Glad to see you, Yo! ANSHU. &#127829;"
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/ivLogo" />

            <TextView
                android:id="@+id/tvQuickPicksHeader"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="22dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:text="Quick Picks"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvGreeting" />

            <ImageView
                android:id="@+id/ivArrow"
                android:layout_width="54dp"
                android:layout_height="34dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_arrow_pill"
                android:contentDescription="@null"
                android:scaleType="center"
                android:src="@drawable/ic_arrow_right"
                app:layout_constraintBottom_toBottomOf="@id/tvQuickPicksHeader"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvQuickPicksHeader" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvQuickPicks"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingStart="18dp"
                android:paddingEnd="18dp"
                android:scrollbars="none"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvQuickPicksHeader"
                tools:itemCount="4"
                tools:listitem="@layout/item_quick_pick" />

            <TextView
                android:id="@+id/tvYourMix"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="24dp"
                android:layout_marginEnd="12dp"
                android:fontFamily="sans-serif"
                android:gravity="start"
                android:includeFontPadding="false"
                android:letterSpacing="-0.03"
                android:lineSpacingMultiplier="0.86"
                android:maxLines="2"
                android:text="Your&#10;Mix"
                android:textColor="@color/text_primary"
                android:textSize="38sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toStartOf="@id/btnShuffle"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rvQuickPicks" />

            <ImageView
                android:id="@+id/btnShuffle"
                android:layout_width="76dp"
                android:layout_height="76dp"
                android:layout_marginTop="6dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_shuffle_circle"
                android:contentDescription="@null"
                android:padding="25dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_shuffle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvYourMix" />

            <TextView
                android:id="@+id/tvMixSubtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="8dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:text="Today's Mix for you"
                android:textColor="@color/text_secondary"
                android:textSize="14sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvYourMix" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/dailyMixCard"
                android:layout_width="0dp"
                android:layout_height="106dp"
                android:layout_marginStart="18dp"
                android:layout_marginTop="34dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_daily_mix"
                android:elevation="1dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvMixSubtitle">

                <TextView
                    android:id="@+id/tvDailyMixTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="18dp"
                    android:layout_marginTop="17dp"
                    android:fontFamily="sans-serif"
                    android:includeFontPadding="false"
                    android:letterSpacing="0.03"
                    android:text="DAILY MIX"
                    android:textColor="@color/daily_card_text"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvDailyMixSubtitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="18dp"
                    android:layout_marginTop="2dp"
                    android:fontFamily="sans-serif"
                    android:includeFontPadding="false"
                    android:text="Based on History"
                    android:textColor="@color/daily_card_subtext"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvDailyMixTitle" />

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/dailyThumbs"
                    android:layout_width="82dp"
                    android:layout_height="46dp"
                    android:layout_marginEnd="16dp"
                    android:background="@drawable/bg_pill_white"
                    android:clipToOutline="true"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:id="@+id/ivDailyThumbOne"
                        android:layout_width="34dp"
                        android:layout_height="38dp"
                        android:layout_marginStart="4dp"
                        android:background="@drawable/bg_thumb_round"
                        android:clipToOutline="true"
                        android:contentDescription="@null"
                        android:scaleType="centerCrop"
                        android:src="@drawable/cover_zikar"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <ImageView
                        android:id="@+id/ivDailyThumbTwo"
                        android:layout_width="34dp"
                        android:layout_height="38dp"
                        android:layout_marginEnd="4dp"
                        android:background="@drawable/bg_thumb_round"
                        android:clipToOutline="true"
                        android:contentDescription="@null"
                        android:scaleType="centerCrop"
                        android:src="@drawable/cover_mangda"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                </androidx.constraintlayout.widget.ConstraintLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvTracks"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="8dp"
                android:layout_marginEnd="18dp"
                android:clipToPadding="false"
                android:nestedScrollingEnabled="false"
                android:overScrollMode="never"
                android:scrollbars="none"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/dailyMixCard"
                tools:itemCount="4"
                tools:listitem="@layout/item_track" />

            <android.widget.Space
                android:id="@+id/bottomSpace"
                android:layout_width="1dp"
                android:layout_height="24dp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rvTracks" />

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

`res/layout/item_quick_pick.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="112dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="12dp">

    <ImageView
        android:id="@+id/ivCover"
        android:layout_width="112dp"
        android:layout_height="112dp"
        android:background="@drawable/bg_cover_round"
        android:clipToOutline="true"
        android:contentDescription="@null"
        android:scaleType="centerCrop"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:src="@drawable/cover_jind_mahi" />

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="12sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/ivCover"
        tools:text="Jind Mahi" />

    <TextView
        android:id="@+id/tvSubtitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="10sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        tools:text="Mastane, Raaginder" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

`res/layout/item_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="72dp"
    android:layout_marginBottom="10dp"
    android:background="@drawable/bg_track_card"
    android:elevation="1dp">

    <ImageView
        android:id="@+id/ivCover"
        android:layout_width="52dp"
        android:layout_height="52dp"
        android:layout_marginStart="8dp"
        android:background="@drawable/bg_cover_round_small"
        android:clipToOutline="true"
        android:contentDescription="@null"
        android:scaleType="centerCrop"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:src="@drawable/cover_attach" />

    <ImageView
        android:id="@+id/btnMore"
        android:layout_width="32dp"
        android:layout_height="32dp"
        android:layout_marginEnd="14dp"
        android:background="@drawable/bg_more_circle"
        android:contentDescription="@null"
        android:padding="7dp"
        android:scaleType="centerInside"
        android:src="@drawable/ic_more_vert"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginTop="13dp"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toEndOf="@id/ivCover"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="Attach" />

    <TextView
        android:id="@+id/tvSubtitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginTop="4dp"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="11sp"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toEndOf="@id/ivCover"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        tools:text="Sidhu Moose Wala, Steel Bangle" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

`MainActivity.kt`
```kotlin
package com.example.pixelmusic

import android.os.Bundle
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemTrackBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val quickPicks = listOf(
        QuickPick(
            coverRes = R.drawable.cover_jind_mahi,
            title = "Jind Mahi (Remix)",
            subtitle = "Mastane, Raaginder, Harnoor"
        ),
        QuickPick(
            coverRes = R.drawable.cover_zikar,
            title = "Zikar",
            subtitle = "Rito Riba, Saaheal"
        ),
        QuickPick(
            coverRes = R.drawable.cover_mangda,
            title = "Mangda W",
            subtitle = "Talwinder, Kidd"
        ),
        QuickPick(
            coverRes = R.drawable.cover_attach,
            title = "Attach",
            subtitle = "Sidhu Moose Wala, Steel Bangle"
        )
    )

    private val tracks = listOf(
        Track(
            coverRes = R.drawable.cover_attach,
            title = "Attach",
            subtitle = "Sidhu Moose Wala, Steel Bangle"
        ),
        Track(
            coverRes = R.drawable.cover_jind_mahi,
            title = "Jind Mahi (Remix)",
            subtitle = "Mastane, Raaginder, Harnoor"
        ),
        Track(
            coverRes = R.drawable.cover_zikar,
            title = "Zikar",
            subtitle = "Rito Riba, Saaheal"
        ),
        Track(
            coverRes = R.drawable.cover_mangda,
            title = "Mangda W",
            subtitle = "Talwinder, Kidd"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configureSystemBars()
        setupQuickPicks()
        setupTracks()
    }

    private fun configureSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = ContextCompat.getColor(this, R.color.screen_bg)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.screen_bg)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
    }

    private fun setupQuickPicks() {
        binding.rvQuickPicks.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks)
            setHasFixedSize(true)
            itemAnimator = null
        }
    }

    private fun setupTracks() {
        binding.rvTracks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = TrackAdapter(tracks)
            isNestedScrollingEnabled = false
            itemAnimator = null
        }
    }
}

private data class QuickPick(
    @DrawableRes val coverRes: Int,
    val title: String,
    val subtitle: String
)

private data class Track(
    @DrawableRes val coverRes: Int,
    val title: String,
    val subtitle: String
)

private class QuickPickAdapter(
    private val items: List<QuickPick>
) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): QuickPickViewHolder {
        val binding = ItemQuickPickBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuickPickViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class QuickPickViewHolder(
        private val binding: ItemQuickPickBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: QuickPick) {
            binding.ivCover.setImageResource(item.coverRes)
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = item.subtitle
        }
    }
}

private class TrackAdapter(
    private val items: List<Track>
) : RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class TrackViewHolder(
        private val binding: ItemTrackBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Track) {
            binding.ivCover.setImageResource(item.coverRes)
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = item.subtitle
        }
    }
}
```