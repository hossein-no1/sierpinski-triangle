package app.math.sierpinski

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.math.sierpinski.ui.theme.SierpinskiTheme
import kotlinx.coroutines.delay
import kotlin.math.abs

private val size = 300.dp

@Composable
fun Triangle(
    modifier: Modifier = Modifier,
    dotStart: Offset = Offset.Zero,
) {

    var topVertex by remember { mutableStateOf(Offset.Zero) }
    var rightVertex by remember { mutableStateOf(Offset.Zero) }
    var leftVertex by remember { mutableStateOf(Offset.Zero) }

    val dotList = remember { mutableStateListOf<Dot>() }

    LaunchedEffect(dotStart) {

        val isValidOffset = isPointInTriangle(
            p = dotStart,
            a = topVertex,
            b = rightVertex,
            c = leftVertex
        )

        while (isValidOffset) {

            val randomVertex = when ((1..3).random()) {
                1 -> topVertex
                2 -> leftVertex
                3 -> rightVertex
                else -> topVertex
            }

            val lastDot = dotList.lastOrNull() ?: Dot(offset = dotStart, vertex = randomVertex)
            val newDot = Offset(
                x = (lastDot.offset.x + lastDot.vertex.x) / 2f,
                y = (lastDot.offset.y + lastDot.vertex.y) / 2f
            )

            delay(100)
            dotList.add(Dot(offset = newDot, vertex = randomVertex))

        }

    }

    Canvas(modifier = modifier.size(size = size)) {

        topVertex = Offset(size.width / 2F, 0f)
        rightVertex = Offset(size.width, size.height)
        leftVertex = Offset(0f, size.height)

        drawPath(
            path = Path().apply {
                moveTo(x = topVertex.x, y = topVertex.y)
                lineTo(x = rightVertex.x, y = rightVertex.y)
                lineTo(x = leftVertex.x, y = leftVertex.y)
                close()
            }, color = Color.White, style = Stroke(width = 5f)
        )

        dotList.forEach {
            drawCircle(
                center = it.offset,
                radius = 3f,
                color = Color.White
            )
        }

        val lastDot = dotList.lastOrNull()
        lastDot?.let {
            drawLine(
                start = it.offset,
                end = it.vertex,
                color = Color.White,
                strokeWidth = 2f
            )
        }

    }
}

fun isPointInTriangle(p: Offset, a: Offset, b: Offset, c: Offset): Boolean {
    val areaOrig = triangleArea(a, b, c)
    val area1 = triangleArea(p, b, c)
    val area2 = triangleArea(a, p, c)
    val area3 = triangleArea(a, b, p)

    return abs(area1 + area2 + area3 - areaOrig) < 0.5f
}

fun triangleArea(p1: Offset, p2: Offset, p3: Offset): Float {
    return abs(
        (p1.x * (p2.y - p3.y) + p2.x * (p3.y - p1.y) + p3.x * (p1.y - p2.y)) / 2.0f
    )
}

@Preview
@Composable
fun TrianglePreview() {
    SierpinskiTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = Color(0xFF040426)),
            contentAlignment = Alignment.Center
        ) {
            Triangle()
        }
    }
}

data class Dot(
    val offset: Offset = Offset.Zero,
    val vertex: Offset = Offset.Zero,
)