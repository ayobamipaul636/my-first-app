package com.example.myfirstapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun DesignableCalculatorIcon(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFF6650a4),
    calculatorColor: Color = Color.White,
    screenColor: Color = Color(0xFF6650a4),
    buttonColor: Color = Color(0xFF6650a4)
) {
    Canvas(modifier = modifier.size(108.dp)) {
        val width = size.width
        val height = size.height
        
        // Draw Background
        drawRect(color = backgroundColor, size = size)
        
        // Draw Calculator Body
        val bodyWidth = width * 0.45f
        val bodyHeight = height * 0.55f
        val bodyX = (width - bodyWidth) / 2f
        val bodyY = (height - bodyHeight) / 2f
        
        drawRoundRect(
            color = calculatorColor,
            topLeft = Offset(bodyX, bodyY),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(8f, 8f)
        )
        
        // Draw Screen
        val screenWidth = bodyWidth * 0.8f
        val screenHeight = bodyHeight * 0.2f
        drawRect(
            color = screenColor,
            topLeft = Offset(bodyX + (bodyWidth - screenWidth) / 2f, bodyY + bodyHeight * 0.1f),
            size = Size(screenWidth, screenHeight)
        )
        
        // Draw Buttons grid
        val btnPadding = bodyWidth * 0.1f
        val btnSize = (bodyWidth - btnPadding * 4) / 3f
        
        for (row in 0..2) {
            for (col in 0..2) {
                drawRect(
                    color = buttonColor,
                    topLeft = Offset(
                        bodyX + btnPadding + col * (btnSize + btnPadding),
                        bodyY + bodyHeight * 0.4f + row * (btnSize + btnPadding)
                    ),
                    size = Size(btnSize, btnSize)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorIconPreview() {
    DesignableCalculatorIcon(modifier = Modifier.size(200.dp))
}
