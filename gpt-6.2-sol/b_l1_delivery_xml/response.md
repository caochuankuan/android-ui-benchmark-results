页面以薄荷绿地图和莓橙色倒计时区分两种关键信息：骑手在哪里、还要等多久。地图由 Canvas 绘制，包含街道、商家、收货点和配送路线；骑手位置、倒计时和四段进度由同一套 Mock 状态驱动。费用卡默认展示配送费和实付总价，展开后可查看餐品小计、优惠与打赏；联系和打赏只在本地模拟，不发送消息、不扣款。右上角「配送节点」可直接切换四个状态，便于预览每种页面表现。

以下是一个独立的 `app` 模块，使用 JDK 17、Gradle 8.9、Android SDK 35，最低支持 API 23。Android Studio 同步后可预览 `activity_main.xml`；运行应用可体验 Canvas 地图与交互。当前未运行 Gradle 或模拟器验证。

**`settings.gradle.kts`**
```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "DeliveryTrack"
include(":app")
```

**`app/build.gradle.kts`**
```kotlin
plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}

android {
    namespace = "com.example.deliverytrack"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.deliverytrack"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
}
```

**`gradle.properties`**
```properties
android.useAndroidX=true
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
```

**`app/src/main/AndroidManifest.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:label="订单追踪"
        android:theme="@style/Theme.DeliveryTrack">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**`app/src/main/res/values/colors.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page">#F5F7F6</color>
    <color name="surface">#FFFFFF</color>
    <color name="ink">#182721</color>
    <color name="secondary">#50635A</color>
    <color name="line">#DCE5DF</color>
    <color name="track">#CAD8D0</color>
    <color name="brand">#08725A</color>
    <color name="brand_dark">#075845</color>
    <color name="mint">#E3F4EC</color>
    <color name="eta">#AF402F</color>
    <color name="peach">#FBEDE7</color>
    <color name="lavender">#EEEDF8</color>
    <color name="lavender_ink">#595484</color>
    <color name="yellow">#FBF0D8</color>
    <color name="yellow_ink">#795617</color>
    <color name="ripple">#2608725A</color>
    <color name="map_base">#EFF3EB</color>
    <color name="map_end">#DEEAE3</color>
    <color name="map_block">#D9E5DC</color>
    <color name="map_park">#CBE4D1</color>
    <color name="map_water">#C2DDE2</color>
    <color name="map_road_edge">#D5E1DA</color>
    <color name="map_route_pending">#6FAF98</color>
</resources>
```

**`app/src/main/res/values/styles.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.DeliveryTrack" parent="android:style/Theme.Material.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:colorAccent">@color/brand</item>
        <item name="android:windowBackground">@color/page</item>
        <item name="android:statusBarColor">@color/page</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:navigationBarColor">@color/ink</item>
    </style>

    <style name="TrackCard">
        <item name="android:background">@drawable/bg_card</item>
        <item name="android:orientation">vertical</item>
        <item name="android:padding">16dp</item>
    </style>

    <style name="TrackHeading">
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">18sp</item>
        <item name="android:textStyle">bold</item>
    </style>

    <style name="TrackCaption">
        <item name="android:textColor">@color/secondary</item>
        <item name="android:textSize">13sp</item>
    </style>

    <style name="TrackButton" parent="android:style/Widget.Material.Button">
        <item name="android:background">@drawable/bg_action</item>
        <item name="android:backgroundTint">@null</item>
        <item name="android:stateListAnimator">@null</item>
        <item name="android:minWidth">0dp</item>
        <item name="android:minHeight">48dp</item>
        <item name="android:paddingStart">10dp</item>
        <item name="android:paddingEnd">10dp</item>
        <item name="android:drawablePadding">6dp</item>
        <item name="android:gravity">center</item>
        <item name="android:textAllCaps">false</item>
        <item name="android:letterSpacing">0</item>
        <item name="android:textColor">@color/brand_dark</item>
        <item name="android:textSize">14sp</item>
    </style>

    <style name="TrackStep">
        <item name="android:layout_width">0dp</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_weight">1</item>
        <item name="android:gravity">top|center_horizontal</item>
        <item name="android:drawablePadding">7dp</item>
        <item name="android:textSize">12sp</item>
        <item name="android:textColor">@color/secondary</item>
    </style>

    <style name="FeeLabel" parent="TrackCaption">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:paddingBottom">8dp</item>
    </style>

    <style name="FeeValue" parent="FeeLabel">
        <item name="android:gravity">end</item>
        <item name="android:paddingStart">12dp</item>
        <item name="android:textColor">@color/ink</item>
    </style>
</resources>
```

**`app/src/main/res/drawable/bg_card.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <stroke android:width="1dp" android:color="@color/line" />
    <corners android:radius="8dp" />
</shape>
```

**`app/src/main/res/drawable/bg_mint.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/mint" />
    <corners android:radius="8dp" />
</shape>
```

**`app/src/main/res/drawable/bg_action.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple">
    <item android:drawable="@drawable/bg_mint" />
</ripple>
```

**`app/src/main/res/drawable/ic_avatar.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="30dp" android:height="30dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="@color/brand"
        android:pathData="M12,12a3.75,3.75 0,1 0,0 -7.5a3.75,3.75 0,1 0,0 7.5zM5,19v-1c0,-2.8 3.1,-4.5 7,-4.5s7,1.7 7,4.5v1z" />
</vector>
```

**`app/src/main/res/drawable/ic_meal.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp" android:height="26dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:pathData="M3,12h18c0,4 -3,7 -7,7h-4c-4,0 -7,-3 -7,-7zM8,21h8M8,5c-1,1 -1,2.4 0,3.4M12,4c-1,1 -1,2.4 0,3.4M16,5c-1,1 -1,2.4 0,3.4"
        android:strokeColor="@color/brand"
        android:strokeWidth="1.6"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

**`app/src/main/res/drawable/ic_message.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp" android:height="18dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:pathData="M5,4h14a2,2 0,0 1,2 2v10a2,2 0,0 1,-2 2h-9l-5,3v-3a2,2 0,0 1,-2 -2V6a2,2 0,0 1,2 -2zM7,9h10M7,13h6"
        android:strokeColor="@color/brand_dark"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

**`app/src/main/res/drawable/ic_tip.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp" android:height="18dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:pathData="M20.8,5.6a5.1,5.1 0,0 0,-7.2 0L12,7.2l-1.6,-1.6a5.1,5.1 0,0 0,-7.2 7.2L12,21l8.8,-8.2a5.1,5.1 0,0 0,0 -7.2z"
        android:strokeColor="@color/brand_dark"
        android:strokeWidth="1.7"
        android:strokeLineJoin="round" />
</vector>
```

**`app/src/main/res/drawable/ic_expand.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:pathData="M6,9l6,6 6,-6"
        android:strokeColor="@color/brand_dark" android:strokeWidth="2"
        android:strokeLineCap="round" android:strokeLineJoin="round" />
</vector>
```

**`app/src/main/res/drawable/ic_collapse.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:pathData="M6,15l6,-6 6,6"
        android:strokeColor="@color/brand_dark" android:strokeWidth="2"
        android:strokeLineCap="round" android:strokeLineJoin="round" />
</vector>
```

**`app/src/main/res/layout/activity_main.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page"
    tools:context=".MainActivity">

    <ScrollView
        android:id="@+id/order_scroll"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        android:scrollbars="none"
        app:layout_constraintWidth_max="600dp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingTop="16dp"
            android:paddingBottom="24dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        style="@style/TrackHeading"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="订单追踪"
                        android:textSize="24sp" />

                    <TextView
                        android:id="@+id/order_number"
                        style="@style/TrackCaption"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        tools:text="订单 #0528" />
                </LinearLayout>

                <Button
                    android:id="@+id/stage_button"
                    style="@style/TrackButton"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="配送节点" />
            </LinearLayout>

            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="216dp"
                android:layout_marginTop="14dp"
                android:background="@drawable/bg_mint"
                android:clipToOutline="true">

                <com.example.deliverytrack.DeliveryMapView
                    android:id="@+id/delivery_map"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:importantForAccessibility="yes" />

                <TextView
                    style="@style/TrackCaption"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_gravity="top|start"
                    android:layout_margin="10dp"
                    android:background="@drawable/bg_card"
                    android:paddingStart="8dp"
                    android:paddingTop="4dp"
                    android:paddingEnd="8dp"
                    android:paddingBottom="4dp"
                    android:text="模拟定位"
                    android:textColor="@color/brand_dark" />
            </FrameLayout>

            <LinearLayout
                style="@style/TrackCard"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:baselineAligned="false"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical"
                        android:paddingEnd="8dp">

                        <TextView
                            android:id="@+id/status_title"
                            style="@style/TrackHeading"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:accessibilityLiveRegion="polite"
                            android:textSize="22sp"
                            tools:text="骑手配送中" />

                        <TextView
                            android:id="@+id/status_detail"
                            style="@style/TrackCaption"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            tools:text="骑手已取餐，正在前往收货点" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_mint"
                        android:backgroundTint="@color/peach"
                        android:gravity="center_horizontal"
                        android:orientation="vertical"
                        android:paddingStart="10dp"
                        android:paddingTop="6dp"
                        android:paddingEnd="10dp"
                        android:paddingBottom="6dp">

                        <TextView
                            android:id="@+id/countdown"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="monospace"
                            android:textColor="@color/eta"
                            android:textSize="25sp"
                            android:textStyle="bold"
                            tools:text="18:00" />

                        <TextView
                            android:id="@+id/eta_label"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:gravity="center"
                            android:textColor="@color/eta"
                            android:textSize="12sp"
                            tools:text="预计 12:48 送达" />
                    </LinearLayout>
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="17dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal">

                    <TextView android:id="@+id/step_placed" style="@style/TrackStep" android:text="已下单" />
                    <TextView android:id="@+id/step_preparing" style="@style/TrackStep" android:text="商家备餐" />
                    <TextView android:id="@+id/step_delivering" style="@style/TrackStep" android:text="配送中" />
                    <TextView android:id="@+id/step_delivered" style="@style/TrackStep" android:text="已送达" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                style="@style/TrackCard"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <ImageView
                        android:layout_width="48dp"
                        android:layout_height="48dp"
                        android:background="@drawable/bg_mint"
                        android:importantForAccessibility="no"
                        android:scaleType="center"
                        android:src="@drawable/ic_avatar" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="12dp"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/rider_name"
                            style="@style/TrackHeading"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            tools:text="周师傅" />

                        <TextView
                            style="@style/TrackCaption"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="本单配送骑手" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/rider_rating"
                        style="@style/TrackCaption"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_mint"
                        android:backgroundTint="@color/yellow"
                        android:paddingStart="8dp"
                        android:paddingTop="4dp"
                        android:paddingEnd="8dp"
                        android:paddingBottom="4dp"
                        android:textColor="@color/yellow_ink"
                        tools:text="评分 4.9" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal">

                    <Button
                        android:id="@+id/contact_button"
                        style="@style/TrackButton"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="8dp"
                        android:layout_weight="1"
                        android:drawableStart="@drawable/ic_message"
                        android:text="联系骑手" />

                    <Button
                        android:id="@+id/tip_button"
                        style="@style/TrackButton"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:drawableStart="@drawable/ic_tip"
                        android:text="打赏" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                style="@style/TrackCard"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp">

                <TextView
                    android:id="@+id/store_name"
                    style="@style/TrackHeading"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    tools:text="禾日小馆 · 梧桐路店" />

                <TextView
                    android:id="@+id/order_summary"
                    style="@style/TrackCaption"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:layout_marginBottom="6dp"
                    tools:text="4 种餐品 · 共 5 件" />

                <include android:id="@+id/food_one" layout="@layout/item_food" />
                <include android:id="@+id/food_two" layout="@layout/item_food" />
                <include android:id="@+id/food_three" layout="@layout/item_food" />
                <include android:id="@+id/food_four" layout="@layout/item_food" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="9dp"
                    android:layout_marginBottom="12dp"
                    android:background="@color/line"
                    android:importantForAccessibility="no" />

                <TableLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:shrinkColumns="0"
                    android:stretchColumns="0">

                    <TableRow>
                        <TextView style="@style/FeeLabel" android:text="配送费" />
                        <TextView
                            android:id="@+id/delivery_fee"
                            style="@style/FeeValue"
                            tools:text="¥4.00" />
                    </TableRow>

                    <TableRow android:id="@+id/subtotal_row" android:visibility="gone" tools:visibility="visible">
                        <TextView style="@style/FeeLabel" android:text="餐品小计" />
                        <TextView android:id="@+id/subtotal" style="@style/FeeValue" tools:text="¥66.00" />
                    </TableRow>

                    <TableRow android:id="@+id/discount_row" android:visibility="gone" tools:visibility="visible">
                        <TextView style="@style/FeeLabel" android:text="店铺优惠" />
                        <TextView android:id="@+id/discount" style="@style/FeeValue" tools:text="−¥8.00" />
                    </TableRow>

                    <TableRow android:id="@+id/tip_row" android:visibility="gone">
                        <TextView style="@style/FeeLabel" android:text="骑手打赏" />
                        <TextView android:id="@+id/tip_fee" style="@style/FeeValue" tools:text="¥5.00" />
                    </TableRow>
                </TableLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical"
                        android:paddingEnd="8dp">

                        <TextView
                            android:id="@+id/paid_label"
                            style="@style/TrackCaption"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="实付总价" />

                        <TextView
                            android:id="@+id/paid_total"
                            style="@style/TrackHeading"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:accessibilityLiveRegion="polite"
                            android:textColor="@color/brand_dark"
                            android:textSize="22sp"
                            tools:text="¥62.00" />
                    </LinearLayout>

                    <Button
                        android:id="@+id/fee_toggle"
                        style="@style/TrackButton"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:drawableEnd="@drawable/ic_expand"
                        android:text="费用明细"
                        tools:text="收起明细" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </ScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/res/layout/item_food.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:gravity="center_vertical"
    android:minHeight="60dp"
    android:orientation="horizontal"
    android:paddingTop="7dp"
    android:paddingBottom="7dp">

    <ImageView
        android:id="@+id/food_thumb"
        android:layout_width="44dp"
        android:layout_height="44dp"
        android:background="@drawable/bg_mint"
        android:importantForAccessibility="no"
        android:scaleType="center"
        android:src="@drawable/ic_meal" />

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:layout_weight="1"
        android:orientation="vertical"
        android:paddingEnd="8dp">

        <TextView
            android:id="@+id/food_name"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textColor="@color/ink"
            android:textSize="15sp"
            android:textStyle="bold"
            tools:text="酱香鸡腿饭" />

        <TextView
            android:id="@+id/food_spec"
            style="@style/TrackCaption"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            tools:text="标准份 · 少酱" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:gravity="end"
        android:orientation="vertical">

        <TextView
            android:id="@+id/food_price"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textColor="@color/ink"
            android:textSize="14sp"
            android:textStyle="bold"
            tools:text="¥28.00" />

        <TextView
            android:id="@+id/food_quantity"
            style="@style/TrackCaption"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            tools:text="×1" />
    </LinearLayout>
</LinearLayout>
```

**`app/src/main/java/com/example/deliverytrack/MainActivity.kt`**
```kotlin
package com.example.deliverytrack

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.format.DateFormat
import android.view.View
import android.widget.Toast
import com.example.deliverytrack.databinding.ActivityMainBinding
import com.example.deliverytrack.databinding.ItemFoodBinding
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : Activity() {

    private enum class Stage(
        val label: String,
        val title: String,
        val detail: String,
        val durationMs: Long
    ) {
        PLACED("已下单", "订单已提交", "正在等待商家确认订单", 8_000L),
        PREPARING("商家备餐", "商家备餐中", "商家正在准备餐品", 12_000L),
        DELIVERING("配送中", "骑手配送中", "骑手已取餐，正在前往收货点", 1_080_000L),
        DELIVERED("已送达", "订单已送达", "餐品已送达收货点，祝您用餐愉快", 0L)
    }

    private data class Food(
        val name: String,
        val spec: String,
        val quantity: Int,
        val unitFen: Int,
        val background: Int,
        val foreground: Int
    )

    private data class Order(
        val number: String,
        val store: String,
        val rider: String,
        val rating: String,
        val foods: List<Food>,
        val deliveryFen: Int,
        val discountFen: Int
    ) {
        val subtotalFen: Int get() = foods.sumOf { it.quantity * it.unitFen }
        val quantity: Int get() = foods.sumOf { it.quantity }
        fun totalFen(tipFen: Int): Int = subtotalFen + deliveryFen - discountFen + tipFen
    }

    private val order = Order(
        number = "0528",
        store = "禾日小馆 · 梧桐路店",
        rider = "周师傅",
        rating = "4.9",
        foods = listOf(
            Food("酱香鸡腿饭", "标准份 · 少酱", 1, 2800, R.color.peach, R.color.eta),
            Food("番茄牛肉轻汤", "300 mL · 热", 1, 1600, R.color.lavender, R.color.lavender_ink),
            Food("桂花乌龙", "350 mL · 去冰", 2, 800, R.color.yellow, R.color.yellow_ink),
            Food("海盐毛豆", "小份 · 微咸", 1, 600, R.color.mint, R.color.brand_dark)
        ),
        deliveryFen = 400,
        discountFen = 800
    )

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())
    private var stage = Stage.DELIVERING
    private var stageStartedAt = 0L
    private var etaWallTime = 0L
    private var tipFen = 0
    private var feesExpanded = false
    private var renderedStage: Stage? = null

    private val ticker = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtime()
            renderTracking(now)
            if (stage != Stage.DELIVERED) {
                val elapsed = (now - stageStartedAt).coerceAtLeast(0L)
                handler.postDelayed(this, 1000L - elapsed % 1000L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val now = SystemClock.elapsedRealtime()
        val restoredStage = savedInstanceState?.getInt("stage", Stage.DELIVERING.ordinal)
        stage = restoredStage?.let { Stage.entries.getOrNull(it) } ?: Stage.DELIVERING
        stageStartedAt = savedInstanceState?.getLong("stageStartedAt", now)
            ?.takeIf { it in 0L..now } ?: now
        etaWallTime = savedInstanceState?.getLong("etaWallTime")
            ?: (System.currentTimeMillis() + timeToDelivery(stage))
        tipFen = savedInstanceState?.getInt("tipFen") ?: 0
        feesExpanded = savedInstanceState?.getBoolean("feesExpanded") ?: false

        bindOrder()
        bindActions()
        renderFees()
        renderTracking(now)
    }

    override fun onStart() {
        super.onStart()
        restartTicker()
    }

    override fun onStop() {
        handler.removeCallbacks(ticker)
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("stage", stage.ordinal)
        outState.putLong("stageStartedAt", stageStartedAt)
        outState.putLong("etaWallTime", etaWallTime)
        outState.putInt("tipFen", tipFen)
        outState.putBoolean("feesExpanded", feesExpanded)
        super.onSaveInstanceState(outState)
    }

    private fun bindOrder() = with(binding) {
        orderNumber.text = "订单 #${order.number}"
        storeName.text = order.store
        orderSummary.text = "${order.foods.size} 种餐品 · 共 ${order.quantity} 件"
        riderName.text = order.rider
        riderRating.text = "评分 ${order.rating}"
        listOf(foodOne, foodTwo, foodThree, foodFour)
            .zip(order.foods).forEach { (row, food) -> bindFood(row, food) }
    }

    private fun bindFood(row: ItemFoodBinding, food: Food) = with(row) {
        foodName.text = food.name
        foodSpec.text = food.spec
        foodPrice.text = money(food.unitFen)
        foodPrice.contentDescription = "单价 ${money(food.unitFen)}"
        foodQuantity.text = "×${food.quantity}"
        foodQuantity.contentDescription = "数量 ${food.quantity} 件"
        foodThumb.backgroundTintList = ColorStateList.valueOf(getColor(food.background))
        foodThumb.imageTintList = ColorStateList.valueOf(getColor(food.foreground))
    }

    private fun bindActions() = with(binding) {
        stageButton.setOnClickListener {
            val labels = Stage.entries.map { it.label }.toTypedArray()
            AlertDialog.Builder(this@MainActivity)
                .setTitle("切换模拟配送节点")
                .setSingleChoiceItems(labels, stage.ordinal) { dialog, selected ->
                    stage = Stage.entries[selected]
                    stageStartedAt = SystemClock.elapsedRealtime()
                    etaWallTime = System.currentTimeMillis() + timeToDelivery(stage)
                    dialog.dismiss()
                    restartTicker()
                }
                .setNegativeButton("取消", null)
                .show()
        }

        contactButton.setOnClickListener {
            AlertDialog.Builder(this@MainActivity)
                .setTitle("联系${order.rider}")
                .setItems(arrayOf("到了请留言", "请放在门口", "请先联系我")) { _, selected ->
                    val messages = listOf("到了请留言", "请放在门口", "请先联系我")
                    feedback("模拟发送：${messages[selected]}")
                }
                .setNegativeButton("取消", null)
                .show()
        }

        tipButton.setOnClickListener { showTipDialog() }

        feeToggle.setOnClickListener {
            feesExpanded = !feesExpanded
            renderFees()
        }
    }

    private fun showTipDialog() {
        if (tipFen > 0) {
            AlertDialog.Builder(this)
                .setTitle("已打赏 ${money(tipFen)}")
                .setMessage("这是模拟记录，未发生实际扣款。")
                .setPositiveButton("知道了", null)
                .show()
            return
        }

        val amounts = intArrayOf(200, 500, 1000)
        var selected = 1
        AlertDialog.Builder(this)
            .setTitle("感谢${order.rider}")
            .setSingleChoiceItems(amounts.map { money(it) }.toTypedArray(), selected) { _, index ->
                selected = index
            }
            .setNegativeButton("取消", null)
            .setPositiveButton("确认模拟打赏") { _, _ ->
                tipFen = amounts[selected]
                feesExpanded = true
                renderFees()
                feedback("已记录打赏 ${money(tipFen)}，未扣款")
            }
            .show()
    }

    private fun renderFees() = with(binding) {
        deliveryFee.text = money(order.deliveryFen)
        subtotal.text = money(order.subtotalFen)
        discount.text = "−${money(order.discountFen)}"
        tipFee.text = money(tipFen)
        paidLabel.text = if (tipFen > 0) "实付总价（含打赏）" else "实付总价"
        paidTotal.text = money(order.totalFen(tipFen))
        paidTotal.contentDescription = "${paidLabel.text} ${paidTotal.text}"
        subtotalRow.visibility = visibleWhen(feesExpanded)
        discountRow.visibility = visibleWhen(feesExpanded)
        tipRow.visibility = visibleWhen(feesExpanded && tipFen > 0)
        feeToggle.text = if (feesExpanded) "收起明细" else "费用明细"
        feeToggle.setCompoundDrawablesRelativeWithIntrinsicBounds(
            0, 0, if (feesExpanded) R.drawable.ic_collapse else R.drawable.ic_expand, 0
        )
        tipButton.text = if (tipFen > 0) "已打赏" else "打赏"
    }

    private fun restartTicker() {
        handler.removeCallbacks(ticker)
        ticker.run()
    }

    private fun renderTracking(now: Long) = with(binding) {
        // 按节点截止时间推进，应用在后台停留时不会丢失已过去的节点。
        while (stage != Stage.DELIVERED && now - stageStartedAt >= stage.durationMs) {
            stageStartedAt += stage.durationMs
            stage = Stage.entries[stage.ordinal + 1]
        }

        if (renderedStage != stage) {
            renderedStage = stage
            statusTitle.text = stage.title
            statusDetail.text = stage.detail
            deliveryMap.contentDescription = "模拟配送地图，禾日小馆至梧桐里，${stage.title}"
            renderSteps()
        }

        val elapsed = (now - stageStartedAt).coerceAtLeast(0L)
        if (stage == Stage.DELIVERED) {
            countdown.text = "送达"
            etaLabel.text = "配送已完成"
            deliveryMap.update(1f, showRider = false)
        } else {
            val remaining = (timeToDelivery(stage) - elapsed).coerceAtLeast(0L)
            val seconds = (remaining + 999L) / 1000L
            countdown.text = String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
            countdown.contentDescription = "剩余 ${seconds / 60} 分 ${seconds % 60} 秒"
            val eta = DateFormat.getTimeFormat(this@MainActivity).format(Date(etaWallTime))
            etaLabel.text = "预计 $eta 送达"
            val delivering = stage == Stage.DELIVERING
            val progress = if (delivering) 0.52f + 0.48f * elapsed.toFloat() / stage.durationMs else 0f
            deliveryMap.update(progress, showRider = delivering)
        }
        if (stage == Stage.DELIVERED) countdown.contentDescription = null
    }

    private fun renderSteps() = with(binding) {
        val steps = listOf(stepPlaced, stepPreparing, stepDelivering, stepDelivered)
        val segmentWidth = dp(44)
        steps.forEachIndexed { index, text ->
            val current = index == stage.ordinal
            val complete = index < stage.ordinal || stage == Stage.DELIVERED
            val lineColor = when {
                current -> R.color.brand
                complete -> R.color.map_route_pending
                else -> R.color.track
            }
            val segment = GradientDrawable().apply {
                setColor(getColor(lineColor))
                cornerRadius = dp(3).toFloat()
                setBounds(0, 0, segmentWidth, dp(if (current) 5 else 4))
            }
            text.setCompoundDrawables(null, segment, null, null)
            text.setTextColor(getColor(if (current || complete) R.color.brand_dark else R.color.secondary))
            text.setTypeface(null, if (current) Typeface.BOLD else Typeface.NORMAL)
            val nodeState = when {
                stage == Stage.DELIVERED -> "已完成"
                current -> "当前节点"
                complete -> "已完成"
                else -> "未开始"
            }
            text.contentDescription = "${text.text}，$nodeState"
        }
    }

    private fun timeToDelivery(from: Stage): Long =
        Stage.entries.drop(from.ordinal).sumOf { it.durationMs }

    private fun money(fen: Int): String =
        String.format(Locale.ROOT, "¥%d.%02d", fen / 100, fen % 100)

    private fun visibleWhen(visible: Boolean): Int = if (visible) View.VISIBLE else View.GONE

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    private fun feedback(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
```

**`app/src/main/java/com/example/deliverytrack/DeliveryMapView.kt`**
```kotlin
package com.example.deliverytrack

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelTypeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val mapGradient = LinearGradient(
        0f, 0f, MAP_WIDTH, MAP_HEIGHT,
        context.getColor(R.color.map_base), context.getColor(R.color.map_end),
        Shader.TileMode.CLAMP
    )
    private val white = context.getColor(R.color.surface)
    private val brand = context.getColor(R.color.brand)
    private val pending = context.getColor(R.color.map_route_pending)
    private val ink = context.getColor(R.color.ink)
    private val muted = context.getColor(R.color.secondary)
    private val park = context.getColor(R.color.map_park)
    private val water = context.getColor(R.color.map_water)
    private val block = context.getColor(R.color.map_block)
    private val roadEdge = context.getColor(R.color.map_road_edge)
    private val destination = context.getColor(R.color.eta)

    private val river = Path().apply {
        moveTo(251f, -23f)
        cubicTo(245f, 39f, 213f, 58f, 226f, 108f)
        cubicTo(238f, 154f, 285f, 163f, 274f, 239f)
    }

    private val route = Path().apply {
        moveTo(44f, 151f)
        cubicTo(72f, 151f, 95f, 147f, 113f, 132f)
        cubicTo(138f, 111f, 138f, 85f, 169f, 83f)
        cubicTo(207f, 80f, 226f, 111f, 258f, 100f)
        cubicTo(280f, 92f, 282f, 62f, 311f, 61f)
    }

    private val sideRoads = Path().apply {
        moveTo(-15f, 87f)
        cubicTo(77f, 105f, 109f, 66f, 188f, 39f)
        cubicTo(240f, 21f, 292f, 29f, 373f, 42f)
        moveTo(-12f, 191f)
        cubicTo(74f, 185f, 113f, 193f, 171f, 170f)
        cubicTo(241f, 140f, 301f, 163f, 372f, 125f)
        moveTo(83f, -12f)
        cubicTo(75f, 36f, 96f, 64f, 96f, 93f)
        cubicTo(95f, 135f, 69f, 170f, 70f, 229f)
        moveTo(154f, -12f)
        cubicTo(163f, 23f, 164f, 47f, 153f, 72f)
        cubicTo(139f, 110f, 149f, 153f, 183f, 226f)
        moveTo(328f, -10f)
        cubicTo(320f, 35f, 297f, 77f, 314f, 110f)
        cubicTo(332f, 145f, 333f, 177f, 324f, 229f)
        moveTo(15f, 101f)
        cubicTo(37f, 125f, 22f, 169f, 26f, 221f)
        moveTo(187f, 123f)
        cubicTo(196f, 150f, 210f, 189f, 224f, 220f)
    }

    private val localRoad = Path().apply {
        moveTo(-14f, 156f)
        quadTo(18f, 153f, 44f, 151f)
        addPath(route)
        moveTo(311f, 61f)
        quadTo(335f, 64f, 373f, 78f)
    }

    private val buildings = arrayOf(
        floatArrayOf(108f, 17f, 136f, 31f),
        floatArrayOf(105f, 39f, 126f, 51f),
        floatArrayOf(166f, 51f, 196f, 64f),
        floatArrayOf(176f, 108f, 201f, 121f),
        floatArrayOf(158f, 126f, 174f, 145f),
        floatArrayOf(104f, 159f, 132f, 174f),
        floatArrayOf(91f, 193f, 120f, 207f),
        floatArrayOf(286f, 118f, 306f, 131f),
        floatArrayOf(298f, 165f, 317f, 181f),
        floatArrayOf(336f, 91f, 354f, 106f),
        floatArrayOf(336f, 176f, 357f, 193f)
    )

    private val routeMeasure = PathMeasure(route, false)
    private val coveredRoute = Path()
    private val riderPosition = FloatArray(2)
    private var travel = 0.52f
    private var drawRider = true

    fun update(progress: Float, showRider: Boolean) {
        val next = progress.coerceIn(0f, 1f)
        if (next == travel && showRider == drawRider) return
        travel = next
        drawRider = showRider
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        val sx = width / MAP_WIDTH
        val sy = height / MAP_HEIGHT
        // 街道填满容器，标记独立缩放，宽屏时仍保持圆形。
        val markerScale = minOf(sx, sy)
        canvas.save()
        canvas.scale(sx, sy)
        fill(white)
        paint.shader = mapGradient
        canvas.drawRect(0f, 0f, MAP_WIDTH, MAP_HEIGHT, paint)
        paint.shader = null

        fill(park)
        canvas.drawRoundRect(6f, 33f, 69f, 77f, 11f, 11f, paint)
        canvas.drawRoundRect(35f, 101f, 78f, 130f, 9f, 9f, paint)
        canvas.drawRoundRect(280f, 188f, 317f, 218f, 9f, 9f, paint)
        fill(block)
        buildings.forEach { rect ->
            canvas.drawRoundRect(rect[0], rect[1], rect[2], rect[3], 3f, 3f, paint)
        }

        stroke(canvas, river, water, 25f)
        stroke(canvas, sideRoads, roadEdge, 10f)
        stroke(canvas, sideRoads, white, 8f)
        stroke(canvas, localRoad, roadEdge, 14f)
        stroke(canvas, localRoad, white, 12f)
        label(canvas, "梧桐公园", 14f, 60f, muted, 10f)
        label(canvas, "春溪路", 111f, 202f, muted, 10f)

        stroke(canvas, route, pending, 5f)
        val distance = routeMeasure.length * travel
        coveredRoute.rewind()
        if (routeMeasure.getSegment(0f, distance, coveredRoute, true)) {
            stroke(canvas, coveredRoute, brand, 5f)
        }
        canvas.restore()

        marker(canvas, 44f * sx, 151f * sy, markerScale, brand, "店", "禾日小馆", false)
        marker(canvas, 311f * sx, 61f * sy, markerScale, destination, "家", "梧桐里", true)
        if (drawRider && routeMeasure.getPosTan(distance, riderPosition, null)) {
            rider(canvas, riderPosition[0] * sx, riderPosition[1] * sy, markerScale)
        }
    }

    private fun marker(
        canvas: Canvas,
        x: Float,
        y: Float,
        scale: Float,
        accent: Int,
        glyph: String,
        name: String,
        labelAbove: Boolean
    ) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(scale, scale)

        fill(white)
        canvas.drawCircle(0f, 0f, 12f, paint)
        fill(accent)
        canvas.drawCircle(0f, 0f, 9.5f, paint)
        label(canvas, glyph, -5f, 3.8f, white, 10f)

        paint.typeface = labelTypeface
        paint.textSize = 10f
        val nameWidth = paint.measureText(name)
        val top = if (labelAbove) -35f else 15f
        fill(white)
        canvas.drawRoundRect(-nameWidth / 2 - 7f, top, nameWidth / 2 + 7f, top + 18f, 5f, 5f, paint)
        label(canvas, name, -nameWidth / 2, top + 12.5f, ink, 10f)
        canvas.restore()
    }

    private fun rider(canvas: Canvas, x: Float, y: Float, scale: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(scale, scale)

        fill(Color.argb(48, 8, 114, 90))
        canvas.drawCircle(0f, 0f, 20f, paint)
        fill(white)
        canvas.drawCircle(0f, 0f, 15f, paint)
        fill(brand)
        canvas.drawCircle(0f, 0f, 12.5f, paint)

        paint.style = Paint.Style.STROKE
        paint.color = white
        paint.strokeWidth = 1.35f
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawCircle(-5.4f, 3f, 2.5f, paint)
        canvas.drawCircle(5.4f, 3f, 2.5f, paint)
        canvas.drawLine(-5.4f, 3f, -1.6f, -2f, paint)
        canvas.drawLine(-1.6f, -2f, 2f, 3f, paint)
        canvas.drawLine(2f, 3f, -5.4f, 3f, paint)
        canvas.drawLine(2f, 3f, 4f, -4f, paint)
        canvas.drawLine(4f, -4f, 6f, -4f, paint)
        canvas.drawLine(4f, -4f, 5.4f, 3f, paint)
        canvas.drawLine(-3.2f, -2f, -0.5f, -2f, paint)
        canvas.restore()
    }

    private fun fill(color: Int) {
        paint.style = Paint.Style.FILL
        paint.color = color
    }

    private fun stroke(canvas: Canvas, path: Path, color: Int, width: Float) {
        paint.style = Paint.Style.STROKE
        paint.color = color
        paint.strokeWidth = width
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(path, paint)
    }

    private fun label(canvas: Canvas, text: String, x: Float, y: Float, color: Int, size: Float) {
        fill(color)
        paint.typeface = labelTypeface
        paint.textSize = size
        canvas.drawText(text, x, y, paint)
    }

    private companion object {
        const val MAP_WIDTH = 360f
        const val MAP_HEIGHT = 216f
    }
}
```