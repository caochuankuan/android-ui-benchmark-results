整体采用暖白底色、深林绿主色与橙棕强调色，地图、状态、骑手和费用信息依次形成清晰的视觉层级。配送地图完全通过 Canvas 绘制街道、圆角街区、贝塞尔路线、动态骑手位置与脉冲光圈，不依赖第三方地图 SDK。倒计时、骑手距离、地图进度、四段订单状态和费用金额均由同一份 Mock 数据联动，并提供位置刷新、联系骑手、打赏切换及费用展开反馈。以下以 `com.example.deliverytracker` 为包名，项目启用 ViewBinding 后即可使用。

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="white">#FFFFFF</color>
    <color name="page_background">#F5F7F4</color>

    <color name="primary">#173F35</color>
    <color name="primary_variant">#245B4A</color>
    <color name="accent">#F27A4B</color>
    <color name="accent_pressed">#D96136</color>

    <color name="text_primary">#17241F</color>
    <color name="text_secondary">#748079</color>
    <color name="text_tertiary">#9AA49E</color>

    <color name="card_stroke">#E9EEE9</color>
    <color name="divider">#EBEFEB</color>
    <color name="map_pill">#EFFFFFFF</color>

    <color name="status_soft">#E5F2EA</color>
    <color name="countdown_soft">#FFF0E7</color>
    <color name="rating_soft">#FFF3E8</color>
    <color name="rating_text">#C96335</color>

    <color name="step_pending">#E7ECE8</color>
    <color name="avatar_bg">#DDEEE4</color>
    <color name="contact_bg">#F3F6F3</color>
    <color name="contact_pressed">#E5ECE7</color>
    <color name="contact_stroke">#DCE5DE</color>
    <color name="store_bg">#FFF0E8</color>

    <color name="dish_rice_bg">#F3E9D8</color>
    <color name="dish_egg_bg">#FFF1D5</color>
    <color name="dish_tea_bg">#E2F0E5</color>
    <color name="dish_fries_bg">#F8E7D3</color>

    <color name="map_background_start">#EAF2EC</color>
    <color name="map_background_end">#DDE9E2</color>
    <color name="map_block">#DCE7DE</color>
    <color name="map_block_alt">#E4EDE5</color>
    <color name="map_park">#D4E6D5</color>
    <color name="map_road_border">#D6E0D8</color>
    <color name="map_road">#FBFCFA</color>
    <color name="map_lane">#E9EEEA</color>

    <color name="route_completed">#2F7D60</color>
    <color name="route_pending">#8BA99A</color>
</resources>
```

### `res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <stroke
        android:width="1dp"
        android:color="@color/card_stroke" />
    <corners android:radius="24dp" />
</shape>
```

### `res/drawable/bg_header_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/map_pill" />
    <corners android:radius="14dp" />
</shape>
```

### `res/drawable/bg_map_live_pill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/map_pill" />
    <corners android:radius="16dp" />
</shape>
```

### `res/drawable/bg_status_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/status_soft" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_countdown_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/countdown_soft" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_step_completed.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/route_completed" />
</shape>
```

### `res/drawable/bg_step_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/accent" />
</shape>
```

### `res/drawable/bg_step_pending.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/step_pending" />
</shape>
```

### `res/drawable/bg_avatar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/avatar_bg" />
</shape>
```

### `res/drawable/bg_rating_pill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/rating_soft" />
    <corners android:radius="10dp" />
</shape>
```

### `res/drawable/bg_contact_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/contact_pressed" />
            <stroke
                android:width="1dp"
                android:color="@color/contact_stroke" />
            <corners android:radius="14dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/contact_bg" />
            <stroke
                android:width="1dp"
                android:color="@color/contact_stroke" />
            <corners android:radius="14dp" />
        </shape>
    </item>
</selector>
```

### `res/drawable/bg_tip_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/accent_pressed" />
            <corners android:radius="14dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/accent" />
            <corners android:radius="14dp" />
        </shape>
    </item>
</selector>
```

### `res/drawable/bg_store_icon.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/store_bg" />
    <corners android:radius="13dp" />
</shape>
```

### `res/drawable/bg_dish_rice.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/dish_rice_bg" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_dish_egg.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/dish_egg_bg" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_dish_tea.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/dish_tea_bg" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_dish_fries.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/dish_fries_bg" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_online_dot.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/route_completed" />
</shape>
```

### `res/drawable/ic_arrow_back.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z" />
</vector>
```

### `res/drawable/ic_phone.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary"
        android:pathData="M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1C10.61,21 3,13.39 3,4c0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z" />
</vector>
```

### `res/drawable/ic_gift.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M20,7h-2.6c0.4,-0.5 0.6,-1.1 0.6,-1.8C18,3.6 16.4,2 14.8,2c-1.2,0 -2.2,0.6 -2.8,1.6C11.4,2.6 10.4,2 9.2,2 7.6,2 6,3.6 6,5.2c0,0.7 0.2,1.3 0.6,1.8H4c-1.1,0 -2,0.9 -2,2v2h9V7h2v4h9V9c0,-1.1 -0.9,-2 -2,-2zM14.8,4c0.7,0 1.2,0.5 1.2,1.2s-0.5,1.2 -1.2,1.2 -1.2,-0.5 -1.2,-1.2S14.1,4 14.8,4zM9.2,4c0.7,0 1.2,0.5 1.2,1.2S9.9,6.4 9.2,6.4 8,5.9 8,5.2 8.5,4 9.2,4zM4,20v-7h7v7H4zM13,20v-7h7v7H13z" />
</vector>
```

### `res/drawable/ic_store.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/accent"
        android:pathData="M20,4H4v2h16V4zM21,14v-2l-1,-5H4l-1,5v2h1v6h10v-6h4v6h2v-6h1zM12,18H6v-4h6v4z" />
</vector>
```

### `res/drawable/ic_chevron_down.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_secondary"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6 -6,-6z" />
</vector>
```

### `java/com/example/deliverytracker/DeliveryMapView.kt`

```kotlin
package com.example.deliverytracker

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import kotlin.math.atan2

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val routePath = Path()
    private val completedRoutePath = Path()
    private val routeMeasure = PathMeasure()
    private val startPoint = PointF()
    private val endPoint = PointF()

    private var routeLength = 0f
    private var currentProgress = 0.58f
    private var pulsePhase = 0f
    private var riderLabel = "李师傅 · 配送中"
    private var riderAnimator: ValueAnimator? = null
    private var pulseAnimator: ValueAnimator? = null

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
    }
    private val riderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pulsePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val bubbleBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val roadBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(20f)
        color = color(R.color.map_road_border)
    }

    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(15f)
        color = color(R.color.map_road)
    }

    private val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = dp(1f)
        color = color(R.color.map_lane)
        pathEffect = DashPathEffect(floatArrayOf(dp(5f), dp(6f)), 0f)
    }

    private val routeCasingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(10f)
        color = Color.WHITE
    }

    private val routePendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(4f)
        color = color(R.color.route_pending)
        pathEffect = DashPathEffect(floatArrayOf(dp(8f), dp(7f)), 0f)
    }

    private val routeCompletedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(4.5f)
        color = color(R.color.route_completed)
    }

    private val mapTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = color(R.color.text_secondary)
        alpha = 175
        textSize = sp(11f)
        textAlign = Paint.Align.LEFT
    }

    private val markerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val bubbleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(10.5f)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        if (width == 0 || height == 0) return

        backgroundPaint.shader = LinearGradient(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            color(R.color.map_background_start),
            color(R.color.map_background_end),
            Shader.TileMode.CLAMP
        )

        routePath.reset()
        routePath.moveTo(width * 0.16f, height * 0.70f)
        routePath.cubicTo(
            width * 0.30f,
            height * 0.42f,
            width * 0.57f,
            height * 0.80f,
            width * 0.82f,
            height * 0.43f
        )

        routeMeasure.setPath(routePath, false)
        routeLength = routeMeasure.length

        val position = FloatArray(2)
        if (routeLength > 0f) {
            routeMeasure.getPosTan(0f, position, null)
            startPoint.set(position[0], position[1])
            routeMeasure.getPosTan(routeLength, position, null)
            endPoint.set(position[0], position[1])
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)
        drawBlocks(canvas)
        drawRoads(canvas)
        drawMapLabels(canvas)
        drawRoute(canvas)

        drawPlaceMarker(
            canvas = canvas,
            point = startPoint,
            markerText = "商",
            markerColor = color(R.color.primary),
            label = "山野厨房"
        )
        drawPlaceMarker(
            canvas = canvas,
            point = endPoint,
            markerText = "家",
            markerColor = color(R.color.primary_variant),
            label = "我的位置"
        )
        drawRider(canvas)
    }

    private fun drawBlocks(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val radius = dp(16f)

        blockPaint.color = color(R.color.map_block_alt)
        canvas.drawRoundRect(RectF(-w * 0.05f, h * 0.10f, w * 0.29f, h * 0.28f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.33f, h * 0.06f, w * 0.55f, h * 0.23f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.06f, h * 0.48f, w * 0.29f, h * 0.62f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.76f, h * 0.59f, w * 1.05f, h * 0.79f), radius, radius, blockPaint)

        blockPaint.color = color(R.color.map_block)
        canvas.drawRoundRect(RectF(w * 0.34f, h * 0.51f, w * 0.53f, h * 0.67f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.68f, h * 0.29f, w * 0.91f, h * 0.36f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.27f, h * 0.83f, w * 0.57f, h * 1.05f), radius, radius, blockPaint)

        blockPaint.color = color(R.color.map_park)
        canvas.drawRoundRect(RectF(w * 0.61f, h * 0.07f, w * 0.96f, h * 0.23f), dp(22f), dp(22f), blockPaint)

        blockPaint.color = color(R.color.map_block_alt)
        canvas.drawCircle(w * 0.69f, h * 0.15f, dp(10f), blockPaint)
        canvas.drawCircle(w * 0.86f, h * 0.12f, dp(8f), blockPaint)
    }

    private fun drawRoads(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()

        val firstRoad = Path().apply {
            moveTo(-w * 0.05f, h * 0.35f)
            cubicTo(w * 0.24f, h * 0.27f, w * 0.58f, h * 0.40f, w * 1.05f, h * 0.27f)
        }
        val secondRoad = Path().apply {
            moveTo(w * 0.18f, -h * 0.05f)
            cubicTo(w * 0.24f, h * 0.24f, w * 0.29f, h * 0.63f, w * 0.20f, h * 1.05f)
        }
        val thirdRoad = Path().apply {
            moveTo(w * 0.63f, -h * 0.05f)
            cubicTo(w * 0.59f, h * 0.26f, w * 0.75f, h * 0.61f, w * 0.69f, h * 1.05f)
        }
        val fourthRoad = Path().apply {
            moveTo(-w * 0.05f, h * 0.79f)
            cubicTo(w * 0.27f, h * 0.72f, w * 0.62f, h * 0.90f, w * 1.05f, h * 0.75f)
        }

        drawRoad(canvas, firstRoad)
        drawRoad(canvas, secondRoad)
        drawRoad(canvas, thirdRoad)
        drawRoad(canvas, fourthRoad)
        canvas.drawPath(firstRoad, lanePaint)
        canvas.drawPath(fourthRoad, lanePaint)
    }

    private fun drawRoad(canvas: Canvas, path: Path) {
        canvas.drawPath(path, roadBorderPaint)
        canvas.drawPath(path, roadPaint)
    }

    private fun drawMapLabels(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawText("中央公园", w * 0.69f, h * 0.16f, mapTextPaint)
        canvas.drawText("梧桐路", w * 0.33f, h * 0.33f, mapTextPaint)
        canvas.drawText("万象城", w * 0.05f, h * 0.56f, mapTextPaint)
        canvas.drawText("清风街", w * 0.77f, h * 0.70f, mapTextPaint)
    }

    private fun drawRoute(canvas: Canvas) {
        if (routeLength <= 0f) return

        canvas.drawPath(routePath, routeCasingPaint)
        canvas.drawPath(routePath, routePendingPaint)

        completedRoutePath.reset()
        routeMeasure.getSegment(
            0f,
            routeLength * currentProgress,
            completedRoutePath,
            true
        )
        canvas.drawPath(completedRoutePath, routeCompletedPaint)
    }

    private fun drawPlaceMarker(
        canvas: Canvas,
        point: PointF,
        markerText: String,
        markerColor: Int,
        label: String
    ) {
        canvas.drawCircle(point.x, point.y, dp(18f), haloPaint)
        markerPaint.color = markerColor
        canvas.drawCircle(point.x, point.y, dp(12.5f), markerPaint)

        val baseline = point.y - (markerTextPaint.descent() + markerTextPaint.ascent()) / 2f
        canvas.drawText(markerText, point.x, baseline, markerTextPaint)

        drawBubble(
            canvas = canvas,
            text = label,
            centerX = point.x,
            centerY = point.y - dp(31f),
            backgroundColor = Color.WHITE,
            textColor = color(R.color.primary)
        )
    }

    private fun drawRider(canvas: Canvas) {
        if (routeLength <= 0f) return

        val position = FloatArray(2)
        val tangent = FloatArray(2)
        val foundPosition = routeMeasure.getPosTan(
            routeLength * currentProgress,
            position,
            tangent
        )
        if (!foundPosition) return

        val x = position[0]
        val y = position[1]

        pulsePaint.color = color(R.color.accent)
        pulsePaint.alpha = ((1f - pulsePhase) * 70f).toInt()
        canvas.drawCircle(x, y, dp(18f + 15f * pulsePhase), pulsePaint)

        canvas.drawCircle(x, y, dp(20f), haloPaint)
        riderPaint.color = color(R.color.accent)
        canvas.drawCircle(x, y, dp(15.5f), riderPaint)

        val angle = Math.toDegrees(atan2(tangent[1], tangent[0]).toDouble()).toFloat()
        canvas.save()
        canvas.rotate(angle, x, y)
        val arrow = Path().apply {
            moveTo(x + dp(8f), y)
            lineTo(x - dp(5f), y - dp(5f))
            lineTo(x - dp(2f), y)
            lineTo(x - dp(5f), y + dp(5f))
            close()
        }
        canvas.drawPath(arrow, arrowPaint)
        canvas.restore()

        bubbleTextPaint.textSize = sp(11f)
        val textWidth = bubbleTextPaint.measureText(riderLabel)
        val bubbleWidth = textWidth + dp(22f)
        val halfWidth = bubbleWidth / 2f
        val minimumX = halfWidth + dp(8f)
        val maximumX = width - halfWidth - dp(8f)
        val labelX = if (minimumX <= maximumX) {
            x.coerceIn(minimumX, maximumX)
        } else {
            width / 2f
        }

        drawBubble(
            canvas = canvas,
            text = riderLabel,
            centerX = labelX,
            centerY = (y - dp(39f)).coerceAtLeast(dp(22f)),
            backgroundColor = color(R.color.primary),
            textColor = Color.WHITE
        )
    }

    private fun drawBubble(
        canvas: Canvas,
        text: String,
        centerX: Float,
        centerY: Float,
        backgroundColor: Int,
        textColor: Int
    ) {
        val horizontalPadding = dp(11f)
        val bubbleHeight = dp(25f)
        val textWidth = bubbleTextPaint.measureText(text)
        val bubbleWidth = textWidth + horizontalPadding * 2f
        val bounds = RectF(
            centerX - bubbleWidth / 2f,
            centerY - bubbleHeight / 2f,
            centerX + bubbleWidth / 2f,
            centerY + bubbleHeight / 2f
        )

        bubbleBackgroundPaint.color = backgroundColor
        canvas.drawRoundRect(bounds, dp(12.5f), dp(12.5f), bubbleBackgroundPaint)

        bubbleTextPaint.color = textColor
        val baseline = centerY - (bubbleTextPaint.descent() + bubbleTextPaint.ascent()) / 2f
        canvas.drawText(text, centerX, baseline, bubbleTextPaint)
    }

    fun setRiderProgress(progress: Float, animate: Boolean = true) {
        riderAnimator?.cancel()
        val target = progress.coerceIn(0f, 1f)

        if (!animate || width == 0) {
            currentProgress = target
            invalidate()
            return
        }

        val animator = ValueAnimator.ofFloat(currentProgress, target).apply {
            duration = 650L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                currentProgress = it.animatedValue as Float
                invalidate()
            }
        }
        riderAnimator = animator
        animator.start()
    }

    fun setRiderLabel(label: String) {
        riderLabel = label
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (isInEditMode || pulseAnimator != null) return

        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1800L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                pulsePhase = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        riderAnimator?.cancel()
        riderAnimator = null
        pulseAnimator?.cancel()
        pulseAnimator = null
        super.onDetachedFromWindow()
    }

    private fun color(colorRes: Int): Int = ContextCompat.getColor(context, colorRes)

    private fun dp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)
}
```

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_background"
    android:fitsSystemWindows="true"
    tools:context=".MainActivity">

    <com.example.deliverytracker.DeliveryMapView
        android:id="@+id/deliveryMapView"
        android:layout_width="0dp"
        android:layout_height="300dp"
        android:contentDescription="商家、收货地址与骑手实时位置配送路线示意图"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <ImageButton
        android:id="@+id/backButton"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginStart="16dp"
        android:layout_marginTop="16dp"
        android:background="@drawable/bg_header_button"
        android:contentDescription="返回"
        android:padding="10dp"
        android:src="@drawable/ic_arrow_back"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/pageTitleText"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:text="订单追踪"
        android:textColor="@color/text_primary"
        android:textSize="18sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/backButton"
        app:layout_constraintStart_toEndOf="@id/backButton"
        app:layout_constraintTop_toTopOf="@id/backButton"
        tools:text="订单追踪" />

    <TextView
        android:id="@+id/helpButton"
        android:layout_width="wrap_content"
        android:layout_height="36dp"
        android:layout_marginTop="18dp"
        android:layout_marginEnd="16dp"
        android:background="@drawable/bg_map_live_pill"
        android:clickable="true"
        android:focusable="true"
        android:gravity="center"
        android:paddingStart="13dp"
        android:paddingEnd="13dp"
        android:text="订单帮助"
        android:textColor="@color/primary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="订单帮助" />

    <LinearLayout
        android:id="@+id/liveStatusPill"
        android:layout_width="wrap_content"
        android:layout_height="32dp"
        android:layout_marginStart="16dp"
        android:layout_marginTop="72dp"
        android:background="@drawable/bg_map_live_pill"
        android:clickable="true"
        android:focusable="true"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="12dp"
        android:paddingEnd="12dp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <View
            android:layout_width="6dp"
            android:layout_height="6dp"
            android:layout_marginEnd="7dp"
            android:background="@drawable/bg_online_dot" />

        <TextView
            android:id="@+id/mapUpdateText"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="实时位置 · 刚刚"
            android:textColor="@color/primary"
            android:textSize="11sp"
            tools:text="实时位置 · 刚刚" />
    </LinearLayout>

    <androidx.core.widget.NestedScrollView
        android:id="@+id/contentScrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="230dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:scrollbars="none"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingBottom="28dp">

            <LinearLayout
                android:id="@+id/statusCard"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_card"
                android:elevation="5dp"
                android:orientation="vertical"
                android:padding="20dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/orderStatusText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_status_badge"
                        android:paddingStart="11dp"
                        android:paddingTop="6dp"
                        android:paddingEnd="11dp"
                        android:paddingBottom="6dp"
                        android:text="骑手配送中"
                        android:textColor="@color/primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="骑手配送中" />

                    <Space
                        android:layout_width="0dp"
                        android:layout_height="1dp"
                        android:layout_weight="1" />

                    <TextView
                        android:id="@+id/refreshDeliveryButton"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="?attr/selectableItemBackgroundBorderless"
                        android:clickable="true"
                        android:focusable="true"
                        android:padding="7dp"
                        android:text="刷新"
                        android:textColor="@color/primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="刷新" />
                </LinearLayout>

                <TextView
                    android:id="@+id/etaCaptionText"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="17dp"
                    android:text="预计今天送达"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    tools:text="预计今天送达" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:gravity="bottom"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/etaTimeText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:includeFontPadding="false"
                        android:text="18:42"
                        android:textColor="@color/text_primary"
                        android:textSize="36sp"
                        android:textStyle="bold"
                        tools:text="18:42" />

                    <TextView
                        android:id="@+id/countdownText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="12dp"
                        android:layout_marginBottom="4dp"
                        android:background="@drawable/bg_countdown_badge"
                        android:paddingStart="10dp"
                        android:paddingTop="6dp"
                        android:paddingEnd="10dp"
                        android:paddingBottom="6dp"
                        android:text="18分 36秒"
                        android:textColor="@color/accent"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        tools:text="18分 36秒" />
                </LinearLayout>

                <TextView
                    android:id="@+id/deliveryHintText"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:lineSpacingExtra="2dp"
                    android:text="骑手距你约 1.8 km，餐品正在保温配送中"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    tools:text="骑手距你约 1.8 km，餐品正在保温配送中" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="23dp"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center_horizontal"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/stepOrderedCircle"
                            android:layout_width="28dp"
                            android:layout_height="28dp"
                            android:background="@drawable/bg_step_completed"
                            android:gravity="center"
                            android:text="✓"
                            android:textColor="@color/white"
                            android:textSize="12sp"
                            android:textStyle="bold"
                            tools:text="✓" />

                        <TextView
                            android:id="@+id/stepOrderedLabel"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:text="已下单"
                            android:textColor="@color/primary"
                            android:textSize="11sp"
                            tools:text="已下单" />
                    </LinearLayout>

                    <View
                        android:id="@+id/progressConnectorOne"
                        android:layout_width="0dp"
                        android:layout_height="2dp"
                        android:layout_gravity="top"
                        android:layout_marginTop="13dp"
                        android:layout_weight="0.45"
                        android:background="@color/route_completed" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center_horizontal"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/stepPreparingCircle"
                            android:layout_width="28dp"
                            android:layout_height="28dp"
                            android:background="@drawable/bg_step_completed"
                            android:gravity="center"
                            android:text="✓"
                            android:textColor="@color/white"
                            android:textSize="12sp"
                            android:textStyle="bold"
                            tools:text="✓" />

                        <TextView
                            android:id="@+id/stepPreparingLabel"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:text="商家备餐"
                            android:textColor="@color/primary"
                            android:textSize="11sp"
                            tools:text="商家备餐" />
                    </LinearLayout>

                    <View
                        android:id="@+id/progressConnectorTwo"
                        android:layout_width="0dp"
                        android:layout_height="2dp"
                        android:layout_gravity="top"
                        android:layout_marginTop="13dp"
                        android:layout_weight="0.45"
                        android:background="@color/route_completed" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center_horizontal"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/stepDeliveringCircle"
                            android:layout_width="28dp"
                            android:layout_height="28dp"
                            android:background="@drawable/bg_step_active"
                            android:gravity="center"
                            android:text="3"
                            android:textColor="@color/white"
                            android:textSize="12sp"
                            android:textStyle="bold"
                            tools:text="3" />

                        <TextView
                            android:id="@+id/stepDeliveringLabel"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:text="配送中"
                            android:textColor="@color/primary"
                            android:textSize="11sp"
                            android:textStyle="bold"
                            tools:text="配送中" />
                    </LinearLayout>

                    <View
                        android:id="@+id/progressConnectorThree"
                        android:layout_width="0dp"
                        android:layout_height="2dp"
                        android:layout_gravity="top"
                        android:layout_marginTop="13dp"
                        android:layout_weight="0.45"
                        android:background="@color/step_pending" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center_horizontal"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/stepArrivedCircle"
                            android:layout_width="28dp"
                            android:layout_height="28dp"
                            android:background="@drawable/bg_step_pending"
                            android:gravity="center"
                            android:text="4"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp"
                            android:textStyle="bold"
                            tools:text="4" />

                        <TextView
                            android:id="@+id/stepArrivedLabel"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:text="已送达"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp"
                            tools:text="已送达" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginTop="12dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="18dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/riderAvatar"
                        android:layout_width="56dp"
                        android:layout_height="56dp"
                        android:background="@drawable/bg_avatar"
                        android:gravity="center"
                        android:text="李"
                        android:textColor="@color/primary"
                        android:textSize="22sp"
                        android:textStyle="bold"
                        tools:text="李" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="12dp"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/riderNameText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="李建国"
                            android:textColor="@color/text_primary"
                            android:textSize="17sp"
                            android:textStyle="bold"
                            tools:text="李建国" />

                        <TextView
                            android:id="@+id/riderMetaText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="5dp"
                            android:text="星闪骑士 · 已配送 2,486 单"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp"
                            tools:text="星闪骑士 · 已配送 2,486 单" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/riderRatingText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="6dp"
                        android:background="@drawable/bg_rating_pill"
                        android:paddingStart="9dp"
                        android:paddingTop="6dp"
                        android:paddingEnd="9dp"
                        android:paddingBottom="6dp"
                        android:text="★ 4.9"
                        android:textColor="@color/rating_text"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        tools:text="★ 4.9" />
                </LinearLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:text="准时率 98%  ·  好评率 99%  ·  隐私号码保护中"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    tools:text="准时率 98%  ·  好评率 99%  ·  隐私号码保护中" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/contactRiderButton"
                        android:layout_width="0dp"
                        android:layout_height="46dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_contact_button"
                        android:clickable="true"
                        android:drawableStart="@drawable/ic_phone"
                        android:drawablePadding="7dp"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="联系骑手"
                        android:textColor="@color/primary"
                        android:textSize="14sp"
                        android:textStyle="bold"
                        tools:text="联系骑手" />

                    <TextView
                        android:id="@+id/tipRiderButton"
                        android:layout_width="0dp"
                        android:layout_height="46dp"
                        android:layout_marginStart="12dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_tip_button"
                        android:clickable="true"
                        android:drawableStart="@drawable/ic_gift"
                        android:drawablePadding="7dp"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="打赏骑手"
                        android:textColor="@color/white"
                        android:textSize="14sp"
                        android:textStyle="bold"
                        tools:text="打赏骑手" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginTop="12dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="18dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <ImageView
                        android:layout_width="42dp"
                        android:layout_height="42dp"
                        android:background="@drawable/bg_store_icon"
                        android:contentDescription="店铺"
                        android:padding="10dp"
                        android:src="@drawable/ic_store" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="11dp"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/shopNameText"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:ellipsize="end"
                            android:maxLines="1"
                            android:text="山野厨房·轻食"
                            android:textColor="@color/text_primary"
                            android:textSize="16sp"
                            android:textStyle="bold"
                            tools:text="山野厨房·轻食" />

                        <TextView
                            android:id="@+id/shopMetaText"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:ellipsize="end"
                            android:maxLines="1"
                            android:text="万象城店 · 食安封签已启用"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp"
                            tools:text="万象城店 · 食安封签已启用" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/dishCountText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:text="共 5 件"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        tools:text="共 5 件" />
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="16dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:id="@+id/dishListContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:id="@+id/feeDetailContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:visibility="gone"
                    tools:visibility="visible">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="商品小计"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/productSubtotalText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥55.60"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            tools:text="¥55.60" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="餐盒费"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/packingFeeText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥4.00"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            tools:text="¥4.00" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="商家满减优惠"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/discountText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="-¥8.00"
                            android:textColor="@color/accent"
                            android:textSize="13sp"
                            tools:text="-¥8.00" />
                    </LinearLayout>
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="配送费"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/deliveryFeeText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="¥3.00"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        tools:text="¥3.00" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/feeExpandRow"
                    android:layout_width="match_parent"
                    android:layout_height="42dp"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/feeExpandText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="费用明细"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        tools:text="费用明细" />

                    <ImageView
                        android:id="@+id/feeExpandArrow"
                        android:layout_width="16dp"
                        android:layout_height="16dp"
                        android:layout_marginStart="4dp"
                        android:contentDescription="展开或收起费用明细"
                        android:src="@drawable/ic_chevron_down" />
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="实付"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="3dp"
                            android:text="已优惠 ¥8.00"
                            android:textColor="@color/accent"
                            android:textSize="11sp" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/paidAmountText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="¥54.60"
                        android:textColor="@color/text_primary"
                        android:textSize="25sp"
                        android:textStyle="bold"
                        tools:text="¥54.60" />
                </LinearLayout>
            </LinearLayout>

            <TextView
                android:id="@+id/orderFooterText"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="20dp"
                android:layout_marginEnd="20dp"
                android:gravity="center"
                android:lineSpacingExtra="5dp"
                android:text="订单号 202503080021\n星闪即配 · 隐私号码保护中"
                android:textColor="@color/text_tertiary"
                android:textSize="11sp"
                tools:text="订单号 202503080021\n星闪即配 · 隐私号码保护中" />
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `res/layout/item_dish.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="@color/white"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingTop="11dp"
        android:paddingBottom="11dp">

        <FrameLayout
            android:layout_width="64dp"
            android:layout_height="64dp"
            android:background="@drawable/bg_dish_rice">

            <TextView
                android:id="@+id/dishThumbnailText"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:gravity="center"
                android:text="饭"
                android:textColor="@color/primary"
                android:textSize="21sp"
                android:textStyle="bold"
                tools:text="饭" />
        </FrameLayout>

        <Linear