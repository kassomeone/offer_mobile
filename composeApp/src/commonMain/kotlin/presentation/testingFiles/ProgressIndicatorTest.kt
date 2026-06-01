package presentation.testingFiles


// commonMain

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import expect_actual.PlatformOtpRetriever
import kotlinx.coroutines.delay
import presentation.components.CustomScaffold


@Composable
fun OtpScreen() {
    var otpValue by remember { mutableStateOf("") }

    // Android-only side effect
    PlatformOtpRetriever { otp ->
        otpValue = otp
    }

    TextField(
        value = otpValue,
        onValueChange = {},
        modifier = Modifier.semantics {
            contentType = ContentType.SmsOtpCode
                                      },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            autoCorrect = false
        )
    )
}


class ProgressIndicatorTest : Screen {


    @Composable
    override fun Content() {
        OtpScreen()
    }
}


@Composable
fun ProgressIndicatorScreen() {
    var progress by remember { mutableStateOf(0f) }
    var isRunning by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(200)
    )

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (progress < 1f) {
                delay(500) // 1 second delay
                progress = (progress + 0.1f).coerceAtMost(1f)
            }
            isRunning = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        DrawProgressTest()
        // Circular progress indicator
        CircularProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.size(100.dp),
            strokeWidth = 8.dp
        )


        RotationTest()
        Spacer(modifier = Modifier.height(24.dp))

        SquareProgressIndicator2(
            animatedProgress
        )
        Spacer(modifier = Modifier.height(24.dp))

        RoundedSquareProgressIndicator(
            animatedProgress
        )
        Spacer(modifier = Modifier.height(24.dp))

        SquareProgressIndicator(
            progress = animatedProgress
        )

        AnimatedSquareProgressIndicator(
            progress = animatedProgress,
            modifier = Modifier.size(100.dp),
            strokeWidth = 4.dp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Linear progress indicator
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.fillMaxWidth(0.8f).height(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Percentage text
        Text(
            text = "${(animatedProgress * 100).toInt()}%",
            style = MaterialTheme.typography.displayMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Start/Reset button
        Button(
            onClick = {
                progress = 0f
                isRunning = true
            },
            enabled = !isRunning
        ) {
            Text(if (isRunning) "Running..." else "Start Progress")
        }
    }
}

@Composable
fun RotationTest() {
    var rotated by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (rotated) 180f else 0f,
        animationSpec = tween(durationMillis = 500)
    )

    CustomScaffold(
        title = "",
        content = {
            Column(Modifier.padding(it.calculateTopPadding())) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Refresh",
                    modifier = Modifier
                        .size(48.dp)
                        .rotate(rotationAngle)
                        .clickable { rotated = !rotated }
                )
            }
        }
    )
}

@Composable
fun DrawProgressTest() {


    val pathMeasure by remember { mutableStateOf(PathMeasure()) }

    var progress by remember {
        mutableStateOf(0f)
    }

    val path = remember {
        Path()
    }

    val pathWithProgress by remember {
        mutableStateOf(Path())
    }


    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {

        Text("Progress: ${progress.toInt()}")
        Slider(
            value = progress,
            onValueChange = {
                progress = it
            },
            valueRange = 0f..100f
        )

        Icon(
            modifier = Modifier.size(64.dp).drawBehind {

                if (path.isEmpty) {
                    path.addRoundRect(
                        RoundRect(
                            Rect(offset = Offset.Zero, size),
                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                        )
                    )

                    pathMeasure.setPath(path, forceClosed = false)
                }

                pathWithProgress.reset()

                pathMeasure.setPath(path, forceClosed = false)
                pathMeasure.getSegment(
                    startDistance = 0f,
                    stopDistance = pathMeasure.length * progress / 100f,
                    pathWithProgress,
                    startWithMoveTo = true
                )

                drawPath(
                    path = path,
                    style = Stroke(
                        4.dp.toPx()
                    ),
                    color = Color.Black
                )

                drawPath(
                    path = pathWithProgress,
                    style = Stroke(
                        4.dp.toPx()
                    ),
                    color = Color.Blue
                )
            },
            tint = if (progress == 100f) Color.Blue else Color.Black,
            imageVector = Icons.Default.Person,
            contentDescription = null
        )
    }
}
