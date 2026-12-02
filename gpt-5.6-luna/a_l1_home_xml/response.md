以下代码按截图还原了一个米白背景的音乐首页，包含顶部品牌区、问候语、Quick Picks 横向列表、Your Mix 区域以及 Daily Mix 卡片。图片封面使用本地 Vector Drawable 模拟，放入项目后即可直接运行。

> 需要在 `app/build.gradle` 中启用 ViewBinding，并确保已有 `androidx.appcompat`、`androidx.constraintlayout`、`androidx.recyclerview` 依赖。

---

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="background_cream">#FAF8EF</color>
    <color name="surface_white">#FFFDF7</color>
    <color name="surface_yellow">#FFF3C8</color>
    <color name="surface_yellow_dark">#F9E9A7</color>
    <color name="text_primary">#201F1B</color>
    <color name="text_secondary">#706E66</color>
    <color name="text_muted">#9D9A90</color>
    <color name="border_light">#E9E5D9</color>
    <color name="quick_arrow_bg">#E9E7E0</color>
    <color name="mint_green">#B9EBCF</color>
    <color name="mint_green_dark">#91D3AF</color>
    <color name="mix_green_start">#777C15</color>
    <color name="mix_green_end">#345F3F</color>
    <color name="mix_item_bg">#F8F5EB</color>
    <color name="black">#000000</color>
    <color name="white">#FFFFFF</color>
</resources>
```

---

### `app/src/main/res/drawable/bg_brand_pill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface_yellow" />
    <corners android:radius="24dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_icon_circle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface_yellow" />
    <corners android:radius="50dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_quick_arrow.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/quick_arrow_bg" />
    <corners android:radius="22dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_mix_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/mint_green" />
    <corners android:radius="50dp" />
    <padding
        android:left="14dp"
        android:top="14dp"
        android:right="14dp"
        android:bottom="14dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_mix_header.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="0"
        android:endColor="@color/mix_green_end"
        android:startColor="@color/mix_green_start" />
    <corners
        android:topLeftRadius="24dp"
        android:topRightRadius="24dp"
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_daily_mix.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface_white" />
    <corners android:radius="24dp" />
    <stroke
        android:width="1dp"
        android:color="@color/border_light" />
</shape>
```

---

### `app/src/main/res/drawable/bg_daily_item.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/mix_item_bg" />
    <corners android:radius="14dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_more_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#F0EEE6" />
    <corners android:radius="30dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_cover_1.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape>
            <gradient
                android:angle="90"
                android:endColor="#B97D36"
                android:startColor="#E5B85B" />
            <corners android:radius="17dp" />
        </shape>
    </item>
    <item android:top="48dp">
        <shape>
            <solid android:color="#C98E4D" />
            <corners android:radius="50dp" />
        </shape>
    </item>
</layer-list>
```

---

### `app/src/main/res/drawable/bg_cover_2.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="135"
        android:endColor="#D7A04A"
        android:startColor="#C71948" />
    <corners android:radius="17dp" />
    <stroke
        android:width="4dp"
        android:color="#F7D85B" />
</shape>
```

---

### `app/src/main/res/drawable/bg_cover_3.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="90"
        android:endColor="#171A1B"
        android:startColor="#9B896A" />
    <corners android:radius="17dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_daily_cover.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="45"
        android:endColor="#222222"
        android:startColor="#E8492F" />
    <corners android:radius="8dp" />
</shape>
```

---

### `app/src/main/res/drawable/ic_music_logo.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#77721A"
        android:pathData="M12,2C6.48,2 2,5.58 2,10C2,12.5 3.5,14.7 5.88,16.1C5.2,18 5.5,20.2 7.3,21.5C7.7,18.8 9.1,17.4 11.1,16.7C11.4,16.8 11.7,16.8 12,16.8C17.52,16.8 22,13.22 22,8.8C22,5.04 17.52,2 12,2ZM9.1,12.9C7.55,12.9 6.3,11.95 6.3,10.78C6.3,9.62 7.55,8.67 9.1,8.67C10.65,8.67 11.9,9.62 11.9,10.78C11.9,11.95 10.65,12.9 9.1,12.9ZM14.9,10.5C13.35,10.5 12.1,9.55 12.1,8.38C12.1,7.22 13.35,6.27 14.9,6.27C16.45,6.27 17.7,7.22 17.7,8.38C17.7,9.55 16.45,10.5 14.9,10.5Z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_cloud.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#22221E"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4C9.11,4 6.6,5.64 5.35,8.04C2.34,8.36 0,10.9 0,14C0,17.31 2.69,20 6,20H19C21.76,20 24,17.76 24,15C24,12.36 21.95,10.22 19.35,10.04Z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_settings.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#22221E"
        android:pathData="M19.43,12.98C19.47,12.66 19.5,12.34 19.5,12C19.5,11.66 19.47,11.34 19.43,11.02L21.54,9.37L19.54,5.91L17.06,6.91C16.54,6.52 15.97,6.2 15.35,5.98L15,3.3H11L10.65,5.98C10.03,6.2 9.46,6.52 8.94,6.91L6.46,5.91L4.46,9.37L6.57,11.02C6.53,11.34 6.5,11.66 6.5,12C6.5,12.34 6.53,12.66 6.57,12.98L4.46,14.63L6.46,18.09L8.94,17.09C9.46,17.48 10.03,17.8 10.65,18.02L11,20.7H15L15.35,18.02C15.97,17.8 16.54,17.48 17.06,17.09L19.54,18.09L21.54,14.63L19.43,12.98ZM13,15.5A3.5,3.5 0,1 1,13 8.5A3.5,3.5 0,0 1,13 15.5Z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_shuffle.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="30dp"
    android:height="30dp"
    android:viewportWidth="30"
    android:viewportHeight="30">
    <path
        android:fillColor="#111D17"
        android:pathData="M20,7H23L20,4L21.4,2.6L27,8L21.4,13.4L20,12L23,9H20C17,9 16,11 14.8,13.1L13.8,14.8L12.5,12.5L13.5,10.8C15,8.3 16.8,7 20,7ZM10.6,16.8C9.4,18.9 8.3,21 5,21H3V23H5C9.2,23 10.9,20.2 12.3,17.7L13.1,16.3L11.8,14L10.6,16.8ZM20,21C17,21 16,19 14.8,16.9L9.5,7.6C8.6,6 7.1,5 5,5H3V7H5C6.3,7 7,7.6 7.8,9L13.1,18.3C14.5,20.8 16.3,23 20,23H23L20,26L21.4,27.4L27,22L21.4,16.6L20,18L23,21H20Z" />
</vector>
```

---

### `app/src/layout/item_quick_pick.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="112dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="14dp">

    <ImageView
        android:id="@+id/coverImage"
        android:layout_width="112dp"
        android:layout_height="114dp"
        android:scaleType="centerCrop"
        android:contentDescription="@null"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/titleText"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/coverImage" />

    <TextView
        android:id="@+id/subtitleText"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="11sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/titleText" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `app/src/main/res/layout/item_daily_mix.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="72dp"
    android:layout_marginStart="14dp"
    android:layout_marginTop="7dp"
    android:layout_marginEnd="14dp"
    android:background="@drawable/bg_daily_item"
    android:paddingStart="10dp"
    android:paddingEnd="8dp">

    <ImageView
        android:id="@+id/songImage"
        android:layout_width="52dp"
        android:layout_height="52dp"
        android:layout_marginStart="2dp"
        android:contentDescription="@null"
        android:scaleType="centerCrop"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/songTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        app:layout_constraintEnd_toStartOf="@id/moreButton"
        app:layout_constraintStart_toEndOf="@id/songImage"
        app:layout_constraintTop_toTopOf="@id/songImage" />

    <TextView
        android:id="@+id/songSubtitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toStartOf="@id/moreButton"
        app:layout_constraintStart_toStartOf="@id/songTitle"
        app:layout_constraintTop_toBottomOf="@id/songTitle" />

    <TextView
        android:id="@+id/moreButton"
        android:layout_width="34dp"
        android:layout_height="34dp"
        android:background="@drawable/bg_more_button"
        android:gravity="center"
        android:text="⋮"
        android:textColor="@color/text_primary"
        android:textSize="20sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background_cream"
    tools:context=".MainActivity">

    <ScrollView
        android:id="@+id/mainScrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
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
            android:paddingBottom="30dp">

            <LinearLayout
                android:id="@+id/brandPill"
                android:layout_width="wrap_content"
                android:layout_height="44dp"
                android:layout_marginStart="16dp"
                android:layout_marginTop="3dp"
                android:background="@drawable/bg_brand_pill"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="12dp"
                android:paddingEnd="16dp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:layout_width="23dp"
                    android:layout_height="23dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_music_logo" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="7dp"
                    android:fontFamily="sans-serif-medium"
                    android:text="PixelMusic"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp" />
            </LinearLayout>

            <ImageView
                android:id="@+id/cloudButton"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:layout_marginTop="3dp"
                android:background="@drawable/bg_icon_circle"
                android:contentDescription="云端音乐"
                android:padding="11dp"
                android:src="@drawable/ic_cloud"
                app:layout_constraintEnd_toStartOf="@id/settingsButton"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageView
                android:id="@+id/settingsButton"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:layout_marginTop="3dp"
                android:layout_marginEnd="12dp"
                android:background="@drawable/bg_icon_circle"
                android:contentDescription="设置"
                android:padding="11dp"
                android:src="@drawable/ic_settings"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/greetingText"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="19dp"
                android:layout_marginTop="10dp"
                android:fontFamily="sans-serif"
                android:text="Glad to see you, Yo! ANSHU. 🍕"
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/brandPill" />

            <TextView
                android:id="@+id/quickPicksTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="19dp"
                android:layout_marginTop="23dp"
                android:fontFamily="sans-serif"
                android:text="Quick Picks"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/greetingText" />

            <TextView
                android:id="@+id/quickArrow"
                android:layout_width="50dp"
                android:layout_height="34dp"
                android:layout_marginEnd="13dp"
                android:background="@drawable/bg_quick_arrow"
                android:gravity="center"
                android:text="→"
                android:textColor="@color/text_secondary"
                android:textSize="20sp"
                app:layout_constraintBottom_toBottomOf="@id/quickPicksTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/quickPicksTitle" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/quickPicksRecycler"
                android:layout_width="match_parent"
                android:layout_height="166dp"
                android:layout_marginTop="9dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingStart="16dp"
                android:paddingEnd="16dp"
                android:scrollbars="none"
                app:layout_constraintTop_toBottomOf="@id/quickPicksTitle"
                tools:itemCount="3"
                tools:listitem="@layout/item_quick_pick" />

            <TextView
                android:id="@+id/yourMixText"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="25dp"
                android:layout_marginTop="27dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:lineSpacingExtra="-5dp"
                android:text="Your\nMix"
                android:textColor="@color/text_primary"
                android:textSize="34sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksRecycler" />

            <TextView
                android:id="@+id/mixDescription"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="31dp"
                android:layout_marginTop="5dp"
                android:text="Today's Mix for you"
                android:textColor="@color/text_secondary"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/yourMixText" />

            <ImageView
                android:id="@+id/shuffleButton"
                android:layout_width="76dp"
                android:layout_height="76dp"
                android:layout_marginTop="21dp"
                android:layout_marginEnd="22dp"
                android:background="@drawable/bg_mix_button"
                android:contentDescription="随机播放"
                android:elevation="5dp"
                android:padding="22dp"
                android:src="@drawable/ic_shuffle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksRecycler" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/dailyMixCard"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginTop="35dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_daily_mix"
                android:clipChildren="false"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/mixDescription">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/dailyHeader"
                    android:layout_width="match_parent"
                    android:layout_height="62dp"
                    android:background="@drawable/bg_mix_header"
                    android:paddingStart="17dp"
                    app:layout_constraintTop_toTopOf="parent">

                    <TextView
                        android:id="@+id/dailyTitle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif"
                        android:text="DAILY MIX"
                        android:textColor="@color/white"
                        android:textSize="21sp"
                        android:textStyle="bold"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:id="@+id/dailySubtitle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="1dp"
                        android:text="Based on History"
                        android:textColor="#D9D9B9"
                        android:textSize="12sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/dailyTitle" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="13dp"
                        android:text="🎧  🎤"
                        android:textSize="23sp"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/dailyMixRecycler"
                    android:layout_width="match_parent"
                    android:layout_height="158dp"
                    android:clipToPadding="false"
                    android:overScrollMode="never"
                    android:paddingTop="5dp"
                    android:paddingBottom="6dp"
                    android:scrollbars="none"
                    app:layout_constraintTop_toBottomOf="@id/dailyHeader"
                    tools:itemCount="2"
                    tools:listitem="@layout/item_daily_mix" />

            </androidx.constraintlayout.widget.ConstraintLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>
    </ScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `app/src/main/java/com/example/pixelmusic/MainActivity.kt`

```kotlin
package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemDailyMixBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = getColor(R.color.background_cream)
        window.navigationBarColor = getColor(R.color.background_cream)
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        setupQuickPicks()
        setupDailyMix()
    }

    private fun setupQuickPicks() {
        val quickPicks = listOf(
            QuickPick(
                title = "Jind Mahi (Remix)",
                subtitle = "Mastane, Raaginder,...",
                imageRes = R.drawable.bg_cover_1
            ),
            QuickPick(
                title = "Zikar",
                subtitle = "Rito Riba, Saaheal",
                imageRes = R.drawable.bg_cover_2
            ),
            QuickPick(
                title = "Mangda Wa",
                subtitle = "Talwiinder, K...",
                imageRes = R.drawable.bg_cover_3
            ),
            QuickPick(
                title = "Midnight Ride",
                subtitle = "Various Artists",
                imageRes = R.drawable.bg_cover_1
            )
        )

        binding.quickPicksRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks)
            setHasFixedSize(true)
        }
    }

    private fun setupDailyMix() {
        val dailyMixSongs = listOf(
            DailyMixSong(
                title = "Attach",
                subtitle = "Sidhu Moose Wala, Steel Bangl...",
                imageRes = R.drawable.bg_daily_cover
            ),
            DailyMixSong(
                title = "295",
                subtitle = "Sidhu Moose Wala",
                imageRes = R.drawable.bg_cover_2
            )
        )

        binding.dailyMixRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
            adapter = DailyMixAdapter(dailyMixSongs)
            setHasFixedSize(true)
        }
    }

    data class QuickPick(
        val title: String,
        val subtitle: String,
        val imageRes: Int
    )

    data class DailyMixSong(
        val title: String,
        val subtitle: String,
        val imageRes: Int
    )

    private class QuickPickAdapter(
        private val items: List<QuickPick>
    ) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): QuickPickViewHolder {
            val binding = ItemQuickPickBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return QuickPickViewHolder(binding)
        }

        override fun onBindViewHolder(
            holder: QuickPickViewHolder,
            position: Int
        ) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        class QuickPickViewHolder(
            private val binding: ItemQuickPickBinding
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(item: QuickPick) {
                binding.coverImage.setImageResource(item.imageRes)
                binding.titleText.text = item.title
                binding.subtitleText.text = item.subtitle
            }
        }
    }

    private class DailyMixAdapter(
        private val items: List<DailyMixSong>
    ) : RecyclerView.Adapter<DailyMixAdapter.DailyMixViewHolder>() {

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): DailyMixViewHolder {
            val binding = ItemDailyMixBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return DailyMixViewHolder(binding)
        }

        override fun onBindViewHolder(
            holder: DailyMixViewHolder,
            position: Int
        ) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        class DailyMixViewHolder(
            private val binding: ItemDailyMixBinding
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(item: DailyMixSong) {
                binding.songImage.setImageResource(item.imageRes)
                binding.songTitle.text = item.title
                binding.songSubtitle.text = item.subtitle
            }
        }
    }
}
```

---

### `app/build.gradle`

```gradle
plugins {
    id 'com.android.application'
    id 'org.jetbrains.kotlin.android'
}

android {
    namespace 'com.example.pixelmusic'
    compileSdk 34

    defaultConfig {
        applicationId "com.example.pixelmusic"
        minSdk 23
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }

    buildFeatures {
        viewBinding true
    }

    kotlinOptions {
        jvmTarget = '17'
    }
}

dependencies {
    implementation 'androidx.core:core-ktx:1.13.1'
    implementation 'androidx.appcompat:appcompat:1.7.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
}
```

---

### `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:icon="@drawable/ic_music_logo"
        android:label="PixelMusic"
        android:supportsRtl="true"
        android:theme="@style/Theme.PixelMusic">

        <activity
