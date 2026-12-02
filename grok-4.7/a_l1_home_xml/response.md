**res/values/colors.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="yellow">#FFCC00</color>
    <color name="background_color">#FFFFFF</color>
    <color name="text_primary">#1A1A1A</color>
    <color name="text_secondary">#666666</color>
    <color name="green">#34C759</color>
</resources>
```

**res/drawable/header_background.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/yellow" />
    <corners android:radius="20dp" />
</shape>
```

**res/drawable/green_circle.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/green" />
</shape>
```

**res/drawable/rounded_card.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <corners android:radius="12dp" />
    <stroke android:width="1dp" android:color="#E0E0E0" />
</shape>
```

**res/layout/quick_pick_item.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="140dp"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="8dp">
    <ImageView
        android:id="@+id/cardImage"
        android:layout_width="match_parent"
        android:layout_height="180dp"
        android:scaleType="centerCrop"
        android:background="@drawable/rounded_card" />
    <TextView
        android:id="@+id/songTitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Jind Mahi (Rem...)"
        android:textSize="14sp"
        android:textColor="@color/text_primary"
        android:layout_marginTop="8dp"
        android:maxLines="1"
        android:ellipsize="end"
        tools:text="Jind Mahi (Rem...)" />
    <TextView
        android:id="@+id/songSubtitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Mastane, Raaginder,..."
        android:textSize="12sp"
        android:textColor="@color/text_secondary"
        tools:text="Mastane, Raaginder,..." />
</LinearLayout>
```

**res/layout/daily_mix_item.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:padding="12dp">
    <ImageView
        android:id="@+id/albumCover"
        android:layout_width="60dp"
        android:layout_height="60dp"
        android:scaleType="centerCrop"
        android:background="@drawable/rounded_card" />
    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:layout_marginStart="12dp"
        android:orientation="vertical">
        <TextView
            android:id="@+id/songTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Attach"
            android:textSize="16sp"
            android:textColor="@color/text_primary"
            android:textStyle="bold"
            tools:text="Attach" />
        <TextView
            android:id="@+id/songSubtitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Sidu Moose Wala, Steel Bang..."
            android:textSize="14sp"
            android:textColor="@color/text_secondary"
            tools:text="Sidu Moose Wala, Steel Bang..." />
    </LinearLayout>
    <TextView
        android:id="@+id/durationText"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="3:45"
        android:textSize="14sp"
        android:textColor="@color/text_secondary"
        tools:text="3:45" />
</LinearLayout>
```

**res/layout/activity_main.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background_color"
    tools:context=".MainActivity">
    <!-- Yellow Header -->
    <View
        android:id="@+id/headerView"
        android:layout_width="match_parent"
        android:layout_height="80dp"
        android:background="@drawable/header_background"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent" />
    <!-- PixelMusic Logo -->
    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="PixelMusic"
        android:textColor="#000000"
        android:textSize="18sp"
        android:textStyle="bold"
        app:layout_constraintTop_toTopOf="@id/headerView"
        app:layout_constraintStart_toStartOf="@id/headerView"
        app:layout_constraintBottom_toBottomOf="@id/headerView"
        android:layout_marginStart="16dp"
        android:layout_marginBottom="20dp" />
    <!-- Cloud icon -->
    <TextView
        android:layout_width="24dp"
        android:layout_height="24dp"
        android:text="☁️"
        app:layout_constraintTop_toTopOf="@id/headerView"
        app:layout_constraintEnd_toStartOf="@id/gearIcon"
        app:layout_constraintBottom_toBottomOf="@id/headerView"
        android:layout_marginEnd="16dp"
        android:textSize="20sp" />
    <!-- Gear icon -->
    <TextView
        android:id="@+id/gearIcon"
        android:layout_width="24dp"
        android:layout_height="24dp"
        android:text="⚙️"
        app:layout_constraintTop_toTopOf="@id/headerView"
        app:layout_constraintEnd_toEndOf="@id/headerView"
        app:layout_constraintBottom_toBottomOf="@id/headerView"
        android:layout_marginEnd="16dp"
        android:textSize="20sp" />
    <!-- Greeting Text -->
    <TextView
        android:id="@+id/greetingText"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Glad to see you, Yo! ANSHU 🍕"
        android:textSize="16sp"
        android:textColor="@color/text_primary"
        app:layout_constraintTop_toBottomOf="@id/headerView"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginStart="16dp"
        android:layout_marginEnd="16dp"
        android:layout_marginTop="20dp" />
    <!-- Quick Picks Title -->
    <TextView
        android:id="@+id/quickPicksTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Quick Picks"
        android:textSize="18sp"
        android:textColor="@color/text_primary"
        android:textStyle="bold"
        app:layout_constraintTop_toBottomOf="@id/greetingText"
        app:layout_constraintStart_toStartOf="parent"
        android:layout_marginTop="20dp"
        android:layout_marginStart="16dp" />
    <!-- Quick Picks Arrow -->
    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="→"
        android:textSize="18sp"
        android:textColor="@color/text_secondary"
        app:layout_constraintTop_toBottomOf="@id/greetingText"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginEnd="16dp" />
    <!-- Quick Picks RecyclerView -->
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/quickPicksRv"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
        app:layout_constraintTop_toBottomOf="@id/quickPicksTitle"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="12dp"
        android:layout_marginStart="16dp"
        android:layout_marginEnd="16dp" />
    <!-- Your Mix Title -->
    <TextView
        android:id="@+id/yourMixTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Your Mix"
        android:textSize="18sp"
        android:textColor="@color/text_primary"
        android:textStyle="bold"
        app:layout_constraintTop_toBottomOf="@id/quickPicksRv"
        app:layout_constraintStart_toStartOf="parent"
        android:layout_marginTop="24dp"
        android:layout_marginStart="16dp" />
    <!-- Refresh Button -->
    <View
        android:id="@+id/refreshButton"
        android:layout_width="36dp"
        android:layout_height="36dp"
        android:background="@drawable/green_circle"
        app:layout_constraintTop_toBottomOf="@id/yourMixTitle"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginEnd="16dp"
        android:layout_marginTop="20dp" />
    <!-- Your Mix Card -->
    <View
        android:id="@+id/yourMixCardView"
        android:layout_width="match_parent"
        android:layout_height="180dp"
        android:background="@drawable/rounded_card"
        app:layout_constraintTop_toBottomOf="@id/yourMixTitle"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="12dp"
        android:layout_marginStart="16dp"
        android:layout_marginEnd="16dp" />
    <!-- DAILY MIX Title -->
    <TextView
        android:id="@+id/dailyMixTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="DAILY MIX"
        android:textSize="18sp"
        android:textColor="@color/text_primary"
        android:textStyle="bold"
        app:layout_constraintTop_toBottomOf="@id/yourMixCardView"
        app:layout_constraintStart_toStartOf="parent"
        android:layout_marginTop="24dp"
        android:layout_marginStart="16dp" />
    <!-- DAILY MIX Subtitle -->
    <TextView
        android:id="@+id/dailyMixSubtitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Based on History"
        android:textSize="14sp"
        android:textColor="@color/text_secondary"
        app:layout_constraintTop_toBottomOf="@id/dailyMixTitle"
        app:layout_constraintStart_toStartOf="parent"
        android:layout_marginStart="16dp" />
    <!-- DAILY MIX RecyclerView -->
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/dailyMixRv"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
        app:layout_constraintTop_toBottomOf="@id/dailyMixSubtitle"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="12dp"
        android:layout_marginStart="16dp"
        android:layout_marginEnd="16dp" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

**MainActivity.kt**
```kotlin
package com.example.pixel music

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixel music.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val quickPicks = listOf(
            QuickPick("Jind Mahi (Rem...)", "Mastane, Raaginder,..."),
            QuickPick("Zikar", "Rito Riba, Saaheal"),
            QuickPick("Mangda W...", "Talwinder, Kid...")
        )

        val dailyMixSongs = listOf(
            DailyMixSong("Attach", "Sidu Moose Wala, Steel Bang...", "3:45"),
            DailyMixSong("Song 2", "Artist 2", "4:12"),
            DailyMixSong("Song 3", "Artist 3", "2:58")
        )

        binding.quickPicksRv.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.quickPicksRv.adapter = QuickPicksAdapter(quickPicks)

        binding.dailyMixRv.layoutManager = LinearLayoutManager(this)
        binding.dailyMixRv.adapter = DailyMixAdapter(dailyMixSongs)
    }

    data class QuickPick(val title: String, val subtitle: String)
    data class DailyMixSong(val title: String, val subtitle: String, val duration: String)

    inner class QuickPicksAdapter(private val items: List<QuickPick>) : RecyclerView.Adapter<QuickPicksAdapter.ViewHolder>() {
        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val imageView: ImageView = itemView.findViewById(R.id.cardImage)
            val titleView: TextView = itemView.findViewById(R.id.songTitle)
            val subtitleView: TextView = itemView.findViewById(R.id.songSubtitle)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.quick_pick_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.titleView.text = item.title
            holder.subtitleView.text = item.subtitle
            holder.imageView.setBackgroundResource(R.drawable.rounded_card)
        }

        override fun getItemCount(): Int = items.size
    }

    inner class DailyMixAdapter(private val items: List<DailyMixSong>) : RecyclerView.Adapter<DailyMixAdapter.ViewHolder>() {
        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val albumCover: ImageView = itemView.findViewById(R.id.albumCover)
            val titleView: TextView = itemView.findViewById(R.id.songTitle)
            val subtitleView: TextView = itemView.findViewById(R.id.songSubtitle)
            val durationView: TextView = itemView.findViewById(R.id.durationText)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.daily_mix_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.titleView.text = item.title
            holder.subtitleView.text = item.subtitle
            holder.albumCover.setBackgroundResource(R.drawable.rounded_card)
            holder.durationView.text = item.duration
        }

        override fun getItemCount(): Int = items.size
    }
}
```