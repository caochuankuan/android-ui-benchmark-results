# 文件路径： res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_cream">#FAF6E8</color>
    <color name="card_white">#FFFFFF</color>
    <color name="ink_black">#1A1A1A</color>
    <color name="gray_text">#8A8578</color>
    <color name="olive_dark">#5A6B2F</color>
    <color name="olive_mid">#6E7F3A</color>
    <color name="mint_green">#CDEBD3</color>
    <color name="header_pill">#F3EEDC</color>
    <color name="white">#FFFFFF</color>
</resources>
```

# 文件路径： res/drawable/bg_header_pill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/header_pill" />
    <corners android:radius="28dp" />
</shape>
```

# 文件路径： res/drawable/bg_circle_chip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/card_white" />
    <corners android:radius="20dp" />
</shape>
```

# 文件路径： res/drawable/bg_arrow_chip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/header_pill" />
    <corners android:radius="16dp" />
</shape>
```

# 文件路径： res/drawable/bg_album_cover.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#E8E2D2" />
    <corners android:radius="16dp" />
</shape>
```

# 文件路径： res/drawable/bg_shuffle_fab.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint_green" />
</shape>
```

# 文件路径： res/drawable/bg_daily_mix.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="0"
        android:startColor="@color/olive_dark"
        android:endColor="@color/olive_mid" />
    <corners android:radius="20dp" />
</shape>
```

# 文件路径： res/drawable/bg_attach_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape>
            <solid android:color="#2B2B2B" />
            <corners android:radius="8dp" />
        </shape>
    </item>
    <item android:bottom="26dp" android:left="6dp" android:right="6dp" android:top="8dp">
        <shape>
            <solid android:color="#F04E4E" />
            <corners android:radius="4dp" />
        </shape>
    </item>
</layer-list>
```

# 文件路径： res/drawable/ic_shuffle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/ink_black"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

# 文件路径： res/drawable/ic_arrow_right.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp" android:height="20dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/ink_black"
        android:pathData="M8.59,16.59L13.17,12 8.59,7.41 10,6l6,6 -6,6 -1.41,-1.41z" />
</vector>
```

# 文件路径： res/drawable/ic_cloud.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp" android:height="20dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/ink_black"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4 9.11,4 6.6,5.64 5.35,8.04 2.34,8.36 0,10.91 0,14c0,3.31 2.69,6 6,6h13c2.76,0 5,-2.24 5,-5 0,-2.64 -2.05,-4.78 -4.65,-4.96z" />
</vector>
```

# 文件路径： res/drawable/ic_settings.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp" android:height="20dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/ink_black"
        android:pathData="M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94 0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6 3.6,1.62 3.6,3.6 -1.62,3.6 -3.6,3.6z" />
</vector>
```

# 文件路径： res/drawable/ic_music_note.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/ink_black"
        android:pathData="M12,3v10.55c-0.59,-0.34 -1.27,-0.55 -2,-0.55 -2.21,0 -4,1.79 -4,4s1.79,4 4,4 4,-1.79 4,-4V7h4V3h-6z" />
</vector>
```

# 文件路径： res/drawable/ic_more_vert.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp" android:height="20dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@color/gray_text"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

# 文件路径： res/drawable/ic_pizza.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#F5A623"
        android:pathData="M12,2C7.58,2 4,5.58 4,10v10c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V10c0,-4.42 -3.58,-8 -8,-8zM9,15a1.5,1.5 0 1,1 0,-3 1.5,1.5 0 0,1 0,3zM15,13a1.5,1.5 0 1,1 0,-3 1.5,1.5 0 0,1 0,3zM12,19a1.5,1.5 0 1,1 0,-3 1.5,1.5 0 0,1 0,3z" />
</vector>
```

# 文件路径： res/layout/item_quick_pick.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="116dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="12dp">

    <ImageView
        android:id="@+id/ivCover"
        android:layout_width="116dp"
        android:layout_height="116dp"
        android:background="@drawable/bg_album_cover"
        android:scaleType="centerCrop"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/ink_black"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/ivCover"
        tools:text="Zikar"
        xmlns:tools="http://schemas.android.com/tools" />

    <TextView
        android:id="@+id/tvSubtitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/gray_text"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        tools:text="Rito Riba, Saheal" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

# 文件路径： res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_cream"
    android:fillViewport="true">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingStart="16dp"
        android:paddingTop="12dp"
        android:paddingEnd="16dp">

        <!-- 顶栏 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/header"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/logoPill"
                android:layout_width="wrap_content"
                android:layout_height="48dp"
                android:background="@drawable/bg_header_pill"
                android:paddingStart="14dp"
                android:paddingEnd="18dp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:id="@+id/ivLogo"
                    android:layout_width="22dp"
                    android:layout_height="22dp"
                    android:src="@drawable/ic_music_note"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/olive_dark" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:text="PixelMusic"
                    android:textColor="@color/ink_black"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toEndOf="@id/ivLogo"
                    app:layout_constraintTop_toTopOf="parent" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <ImageView
                android:id="@+id/ivCloud"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:background="@drawable/bg_circle_chip"
                android:padding="10dp"
                android:src="@drawable/ic_cloud"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toStartOf="@id/ivSettings"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageView
                android:id="@+id/ivSettings"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_circle_chip"
                android:padding="10dp"
                android:src="@drawable/ic_settings"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 问候语 -->
        <TextView
            android:id="@+id/tvGreeting"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:text="Glad to see you, Yo! ANSHU."
            android:textColor="@color/ink_black"
            android:textSize="22sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/header" />

        <ImageView
            android:id="@+id/ivPizza"
            android:layout_width="18dp"
            android:layout_height="18dp"
            android:layout_marginStart="6dp"
            android:src="@drawable/ic_pizza"
            app:layout_constraintBottom_toBottomOf="@id/tvGreeting"
            app:layout_constraintStart_toEndOf="@id/tvGreeting"
            app:layout_constraintTop_toTopOf="@id/tvGreeting" />

        <!-- Quick Picks 标题行 -->
        <TextView
            android:id="@+id/tvQuickPicks"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:text="Quick Picks"
            android:textColor="@color/ink_black"
            android:textSize="20sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvGreeting" />

        <ImageView
            android:id="@+id/ivQuickArrow"
            android:layout_width="56dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_arrow_chip"
            android:padding="6dp"
            android:src="@drawable/ic_arrow_right"
            app:layout_constraintBottom_toBottomOf="@id/tvQuickPicks"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvQuickPicks" />

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvQuickPicks"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:clipToPadding="false"
            android:orientation="horizontal"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvQuickPicks"
            tools:listitem="@layout/item_quick_pick" />

        <!-- Your Mix 区块 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/yourMixSection"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="28dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/rvQuickPicks">

            <TextView
                android:id="@+id/tvYourMix1"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Your"
                android:textColor="@color/ink_black"
                android:textSize="34sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvYourMix2"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Mix"
                android:textColor="@color/ink_black"
                android:textSize="34sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvYourMix1" />

            <TextView
                android:id="@+id/tvMixSubtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="Today's Mix for you"
                android:textColor="@color/gray_text"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvYourMix2" />

            <ImageView
                android:id="@+id/ivShuffle"
                android:layout_width="88dp"
                android:layout_height="88dp"
                android:background="@drawable/bg_shuffle_fab"
                android:padding="30dp"
                android:src="@drawable/ic_shuffle"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- Daily Mix 卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/dailyMixCard"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="28dp"
            android:background="@drawable/bg_daily_mix"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/yourMixSection">

            <TextView
                android:id="@+id/tvDailyMix"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="18dp"
                android:letterSpacing="0.08"
                android:text="DAILY MIX"
                android:textColor="@color/white"
                android:textSize="20sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvDailyMixSub"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="4dp"
                android:layout_marginBottom="18dp"
                android:text="Based on History"
                android:textColor="@color/white"
                android:textSize="13sp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvDailyMix" />

            <ImageView
                android:id="@+id/ivDailyMixArt"
                android:layout_width="72dp"
                android:layout_height="52dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_attach_thumb"
                android:scaleType="centerCrop"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 底部歌曲卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/nowPlayingCard"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:layout_marginBottom="24dp"
            android:background="@drawable/bg_circle_chip"
            android:padding="12dp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/dailyMixCard">

            <ImageView
                android:id="@+id/ivSongThumb"
                android:layout_width="56dp"
                android:layout_height="56dp"
                android:background="@drawable/bg_attach_thumb"
                android:scaleType="centerCrop"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvSongTitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="14dp"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="Attach"
                android:textColor="@color/ink_black"
                android:textSize="15sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toStartOf="@id/ivSongMore"
                app:layout_constraintStart_toEndOf="@id/ivSongThumb"
                app:layout_constraintTop_toTopOf="@id/ivSongThumb" />

            <TextView
                android:id="@+id/tvSongSubtitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="14dp"
                android:layout_marginTop="2dp"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="Sidhu Moose Wala, Steel Bangl..."
                android:textColor="@color/gray_text"
                android:textSize="12sp"
                app:layout_constraintEnd_toStartOf="@id/ivSongMore"
                app:layout_constraintStart_toEndOf="@id/ivSongThumb"
                app:layout_constraintTop_toBottomOf="@id/tvSongTitle" />

            <ImageView
                android:id="@+id/ivSongMore"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:padding="6dp"
                android:src="@drawable/ic_more_vert"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />
        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

# 文件路径： MainActivity.kt

```kotlin
package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

data class QuickPick(
    val title: String,
    val subtitle: String
)

class QuickPickAdapter(private val items: List<QuickPick>) :
    RecyclerView.Adapter<QuickPickAdapter.VH>() {

    class VH(val binding: ItemQuickPickBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemQuickPickBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvTitle.text = item.title
        holder.binding.tvSubtitle.text = item.subtitle
    }
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val picks = listOf(
            QuickPick("Jind Mahi (Rem...", "Mastane, Raaginder,..."),
            QuickPick("Zikar", "Rito Riba, Saheal"),
            QuickPick("Mangna Wa", "Talwinder, Kidd")
        )
        binding.rvQuickPicks.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity, RecyclerView.HORIZONTAL, false
            )
            adapter = QuickPickAdapter(picks)
        }
    }
}
```

## 说明

- **运行前提**：`build.gradle` 中启用 ViewBinding（`buildFeatures { viewBinding = true }`），主题建议使用 `Theme.MaterialComponents.DayNight.NoActionBar` 以匹配全屏浅色背景。
- **色值**：设计图主背景 `#FAF6E8`、橄榄绿渐变 `#5A6B2F → #6E7F3A`、薄荷绿 FAB `#CDEBD3`、灰字 `#8A8578` 均为从图提取的近似值，如需完全一致可微调。
- **封面占位**：设计图中的照片素材无法直接内嵌，`ivCover` 用圆角底色占位（`bg_album_cover`），接入真实图片时换成 Coil/Glide 加载即可，尺寸 116dp 圆角 16dp 已按图还原。
- **工具属性**：布局中的 `tools:` 均可在 Android Studio 预览中还原最终效果。