```kotlin
package com.example.uireplica

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.*
import androidx.compose.material.icons.*
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun HusnPlayerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(top = 0.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {}) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "Now Playing",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            Row {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Cast, contentDescription = "Cast")
                }
            }
        }

        // Image area - gradient placeholder with scene elements
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .aspectRatio(1f)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A)),
                        start = Offset(0f, 0f),
                        end = Offset(0f, Float.POSITIVE_INFINITY)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .clip(RoundedCornerShape(24.dp))
        ) {
            // Left house
            Box(
                modifier = Modifier
                    .offset(x = 16.dp, y = 80.dp)
                    .size(100.dp)
                    .background(Color(0xFF475569), shape = RectangleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .offset(y = (-10).dp)
                        .background(Color(0xFF1E3A8A))
                )
            }
            // Couple - woman in pink, man in black with long hair
            Box(
                modifier = Modifier
                    .offset(x = 140.dp, y = 60.dp)
                    .size(140.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = 20.dp)
                        .background(Color(0xFFFF69B4), shape = CircleShape)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = (-10).dp)
                        .background(Color(0xFF334155), shape = CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .offset(y = (-20).dp)
                            .background(Color(0xFF334155))
                    )
                }
            }
            // Right tree
            Box(
                modifier = Modifier
                    .offset(x = 240.dp, y = 40.dp)
                    .size(100.dp)
                    .background(Color(0xFF475569), shape = RectangleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .offset(y = (-30).dp)
                        .background(Color(0xFF1E3A8A))
                )
            }
            // Water
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .offset(y = 160.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Song info
        Column(
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Text(
                "Husn",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 32.sp
                )
            )
            Text(
                "Anuv Jain",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFF94A3B8),
                    fontSize = 18.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress bar
        Column(
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "00:04",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontSize = 14.sp)
                )
                Spacer(modifier = Modifier.weight(1f))
                LinearProgressIndicator(
                    progress = 0.1f,
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp),
                    color = Color.White,
                    trackColor = Color(0xFF334155)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    "03:37",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontSize = 14.sp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    "Hi-Res Lossless",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Main player controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = Color(0xFF059669),
                        shape = CircleShape
                    ),
                onClick = {}
            ) {
                Icon(
                    Icons.Default.SkipPrevious,
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        color = Color(0xFF1E40AF),
                        shape = CircleShape
                    ),
                onClick = {}
            ) {
                Icon(
                    Icons.Default.Pause,
                    contentDescription = "Pause",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            IconButton(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = Color(0xFF059669),
                        shape = CircleShape
                    ),
                onClick = {}
            ) {
                Icon(
                    Icons.Default.SkipNext,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bottom controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(
                modifier = Modifier
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = "Share",
                    tint = Color(0xFF0F172A)
                )
            }
            IconButton(
                modifier = Modifier
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                Icon(
                    Icons.Default.Repeat,
                    contentDescription = "Repeat",
                    tint = Color(0xFF0F172A)
                )
            }
            IconButton(
                modifier = Modifier
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = "Like",
                    tint = Color(0xFF0F172A)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HusnPlayerScreenPreview() {
    HusnPlayerScreen()
}
```

**3 key restoration details:**
1. Exact teal gradient (#1E293B → #0F172A) for image area background + rounded 24dp shape matching original album art placeholder.
2. LinearProgressIndicator with white track color, 0.1f position (4s/3:37), and "Hi-Res Lossless" capsule label using precise hex colors and 12sp font.
3. Skip buttons use #059669 green circles with white icons, pause uses #1E40AF blue circle, bottom icons use white #FFFFFF rounded pills with Material Icons, all matching image's control colors and spacing.