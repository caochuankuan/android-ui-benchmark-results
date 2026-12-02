// 1) 删除 OrderDetailCard 上方的 @ComllibrarySuppress 这一行，并补充 import：
import androidx.compose.foundation.interaction.collectIsPressedAsState

// 2) ActionButton 中的按压状态改为直接使用官方 API：
@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    filled: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(120),
        label = "btnScale"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (filled) BrandOrange else BrandOrangeLight,
        interactionSource = interaction,
        modifier = Modifier.scale(scale)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (filled) Color.White else BrandOrange,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (filled) Color.White else BrandOrange
            )
        }
    }
}

// 3) 删除 collectIsPressedAsStateCompat 扩展函数整个定义
