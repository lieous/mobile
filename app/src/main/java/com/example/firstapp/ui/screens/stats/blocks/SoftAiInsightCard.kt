package com.example.firstapp.ui.screens.stats.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SoftAiInsightCard(text: String) {
    
    val tertiaryColor = Color(0xFF72537E) 
    val tertiaryFixed = Color(0xFFF7D8FF) 
    val tertiaryFixedDim = Color(0xFFDFB9EB) 

    
    val cardGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFCF8FF), 
            tertiaryFixed,
            tertiaryFixedDim.copy(alpha = 0.4f),
            Color(0xFFFFFFFF)
        ),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(24.dp),
                
                spotColor = tertiaryColor.copy(alpha = 0.15f),
                ambientColor = tertiaryColor.copy(alpha = 0.05f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(cardGradient)
            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
    ) {
        
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 32.dp, y = (-32).dp)
                .size(120.dp)
                .background(tertiaryFixedDim.copy(alpha = 0.6f), CircleShape)
                .blur(32.dp)
        )

        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Insight",
                        tint = tertiaryColor, 
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Анализ нейросети",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1A1D)
                    )
                }
                Box(
                    modifier = Modifier
                        .background(tertiaryColor.copy(alpha = 0.1f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "GigaChat 2.0",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tertiaryColor, 
                        letterSpacing = 0.5.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = text,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                
                color = Color(0xFF4A3D4D),
                fontWeight = FontWeight.Medium
            )
        }
    }
}