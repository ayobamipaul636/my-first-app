package com.example.myfirstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapp.ui.theme.MyFirstAppTheme
import kotlin.math.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFirstAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var expression by remember { mutableStateOf("0") }
    var history by remember { mutableStateOf("") }
    var historyList by remember { mutableStateOf(listOf<String>()) }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var shouldResetExpression by remember { mutableStateOf(false) }
    var isScientificMode by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }

    fun formatResult(result: Double): String {
        if (result.isInfinite() || result.isNaN()) return "Error"
        val formatted = if (result % 1 == 0.0 && result <= Long.MAX_VALUE && result >= Long.MIN_VALUE) {
            result.toLong().toString()
        } else {
            // Limit to 8 decimal places for readability
            String.format(Locale.US, "%.8f", result).trimEnd('0').trimEnd('.')
        }
        return if (formatted.length > 15) String.format(Locale.US, "%.4e", result) else formatted
    }

    fun onNumberClick(number: String) {
        if (expression == "0" || shouldResetExpression || expression == "Error") {
            expression = number
            shouldResetExpression = false
        } else {
            if (expression.length < 15) {
                expression += number
            }
        }
    }

    fun onOperatorClick(op: String) {
        if (expression == "Error") return
        val currentVal = expression.toDoubleOrNull() ?: 0.0
        
        if (pendingOperator != null && !shouldResetExpression && operand1 != null) {
            val result = when (pendingOperator) {
                "+" -> operand1!! + currentVal
                "-" -> operand1!! - currentVal
                "*" -> operand1!! * currentVal
                "/" -> if (currentVal != 0.0) operand1!! / currentVal else Double.NaN
                "^" -> operand1!!.pow(currentVal)
                else -> currentVal
            }
            expression = formatResult(result)
            operand1 = result
        } else {
            operand1 = currentVal
        }
        
        pendingOperator = op
        history = "${formatResult(operand1!!)} $op"
        shouldResetExpression = true
    }

    fun onScientificClick(func: String) {
        val currentVal = expression.toDoubleOrNull() ?: return
        val result = when (func) {
            "sin" -> {
                val r = sin(Math.toRadians(currentVal))
                if (abs(r) < 1e-10) 0.0 else r
            }
            "cos" -> {
                val r = cos(Math.toRadians(currentVal))
                if (abs(r) < 1e-10) 0.0 else r
            }
            "tan" -> {
                // tan(90), tan(270), etc. are undefined
                val modVal = abs(currentVal % 180)
                if (abs(modVal - 90.0) < 1e-10) Double.NaN
                else {
                    val r = tan(Math.toRadians(currentVal))
                    if (abs(r) < 1e-10) 0.0 else r
                }
            }
            "sqrt" -> if (currentVal >= 0) sqrt(currentVal) else Double.NaN
            "log" -> if (currentVal > 0) log10(currentVal) else Double.NaN
            "π" -> PI
            else -> currentVal
        }
        val oldExpr = expression
        expression = formatResult(result)
        history = if (func == "π") "π" else "$func($oldExpr)"
        shouldResetExpression = true
    }

    fun onEqualClick() {
        val operand2 = expression.toDoubleOrNull()
        if (operand1 != null && operand2 != null && pendingOperator != null) {
            val result = when (pendingOperator) {
                "+" -> operand1!! + operand2
                "-" -> operand1!! - operand2
                "*" -> operand1!! * operand2
                "/" -> if (operand2 != 0.0) operand1!! / operand2 else Double.NaN
                "^" -> operand1!!.pow(operand2)
                else -> 0.0
            }
            val calculation = "${formatResult(operand1!!)} $pendingOperator ${formatResult(operand2)} = ${formatResult(result)}"
            historyList = (listOf(calculation) + historyList).take(20)
            
            history = "${formatResult(operand1!!)} $pendingOperator ${formatResult(operand2)} ="
            expression = formatResult(result)
            operand1 = null
            pendingOperator = null
            shouldResetExpression = true
        }
    }

    fun onClearClick() {
        expression = "0"
        history = ""
        operand1 = null
        pendingOperator = null
        shouldResetExpression = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2C3E50), Color(0xFF000000))
                )
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Modern Display
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 24.dp)
        ) {
            Text(
                text = history,
                style = MaterialTheme.typography.titleMedium.copy(
                    textAlign = TextAlign.End,
                    color = Color.White.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Light
                ),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )

            val displayFontSize = when {
                expression.length > 12 -> 40.sp
                expression.length > 9 -> 52.sp
                else -> 72.sp
            }

            Text(
                text = expression,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = displayFontSize,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                    color = Color.White,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.3f),
                        offset = Offset(2f, 4f),
                        blurRadius = 8f
                    )
                ),
                maxLines = 1
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { isScientificMode = !isScientificMode },
                color = if (isScientificMode) Color(0xFF9B59B6).copy(alpha = 0.2f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = if (isScientificMode) "SCIENTIFIC" else "BASIC",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (isScientificMode) Color(0xFF9B59B6) else Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            TextButton(onClick = { showHistorySheet = true }) {
                Text(
                    text = "HISTORY",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        if (isScientificMode) {
            val sciButtons = listOf(
                listOf("sin", "cos", "tan", "sqrt"),
                listOf("log", "π", "^")
            )
            sciButtons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { symbol ->
                        CalculatorButton(
                            symbol = symbol,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(2f), // Wider aspect ratio for scientific rows
                            onClick = {
                                if (symbol == "^") onOperatorClick("^") else onScientificClick(symbol)
                            }
                        )
                    }
                    // Fill empty space in the second row to keep buttons same width
                    if (row.size < 4) {
                        Spacer(modifier = Modifier.weight((4 - row.size).toFloat()))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        val buttons = listOf(
            listOf("C", "Del", "%", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("+/-", "0", ".", "=")
        )

        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    CalculatorButton(
                        symbol = symbol,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(if (isScientificMode) 1.2f else 1f),
                        onClick = {
                            when {
                                symbol.all { it.isDigit() } -> onNumberClick(symbol)
                                symbol == "C" -> onClearClick()
                                symbol == "Del" -> {
                                    if (shouldResetExpression || expression == "Error") {
                                        expression = "0"
                                    } else {
                                        expression = if (expression.length > 1) expression.dropLast(1) else "0"
                                    }
                                }
                                symbol == "=" -> onEqualClick()
                                symbol == "." -> if (!expression.contains(".") && !shouldResetExpression) expression += "."
                                symbol == "+/-" -> {
                                    val current = expression.toDoubleOrNull() ?: 0.0
                                    expression = formatResult(current * -1)
                                }
                                symbol == "%" -> {
                                    val current = expression.toDoubleOrNull() ?: 0.0
                                    expression = formatResult(current / 100.0)
                                }
                                listOf("+", "-", "*", "/", "^").contains(symbol) -> onOperatorClick(symbol)
                            }
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showHistorySheet) {
        HistoryBottomSheet(
            history = historyList,
            onDismiss = { showHistorySheet = false },
            onClearHistory = { historyList = emptyList() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryBottomSheet(
    history: List<String>,
    onDismiss: () -> Unit,
    onClearHistory: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .heightIn(max = 400.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Calculation History", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onClearHistory) {
                    Text("Clear")
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            if (history.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No history yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn {
                    items(history) { item ->
                        Text(
                            text = item,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun CalculatorButton(
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val containerColor = when {
        symbol == "C" || symbol == "Del" -> Color(0xFFE74C3C) // Vibrant Red
        symbol == "=" -> Color(0xFF9B59B6) // Amethyst Purple
        listOf("+", "-", "*", "/", "^").contains(symbol) -> Color(0xFF34495E) // Midnight Blue
        listOf("sin", "cos", "tan", "sqrt", "log", "π").contains(symbol) -> Color(0xFF2C3E50) // Darker Grey
        else -> Color.White.copy(alpha = 0.1f) // Translucent for numbers
    }

    val contentColor = when {
        symbol == "C" || symbol == "Del" || symbol == "=" || listOf("+", "-", "*", "/", "^", "sin", "cos", "tan", "sqrt", "log", "π").contains(symbol) -> Color.White
        else -> Color.White
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
            .clickable { onClick() }
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Medium,
                color = contentColor
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    MyFirstAppTheme {
        CalculatorScreen()
    }
}
