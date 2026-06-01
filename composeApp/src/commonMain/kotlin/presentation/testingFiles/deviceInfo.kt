package presentation.testingFiles

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import globalCoroutineScope
import kotlinx.coroutines.launch
import presentation.components.CustomScaffold


class deviceInfo : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {

        var visibility by remember { mutableStateOf(false) }


        CustomScaffold("some title") {
            Column(Modifier.padding(vertical = it.calculateTopPadding(), horizontal = 20.dp)) {

            }
        }


        //SimpleInteractiveBottomSheet()


        //BottomSheetScaffold()

    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun BottomSheetScaffold() {


        val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
            bottomSheetState = rememberStandardBottomSheetState(
                initialValue = SheetValue.Expanded,
                skipHiddenState = false
            )
        )



        BottomSheetScaffold(
            scaffoldState = bottomSheetScaffoldState,
            sheetContent = {
                // Your sheet content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Drag handle
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(vertical = 8.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .background(Color.Gray, RoundedCornerShape(2.dp))
                    )

                    Text("Bottom Sheet Content", fontSize = 20.sp)
                    Text("Background content is interactive!")
                }
            },
            sheetPeekHeight = 0.dp, // Fully hidden when collapsed
            sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            content = {
                // Main content that remains interactive
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            globalCoroutineScope.launch {
                                if (!bottomSheetScaffoldState.bottomSheetState.isVisible) {
                                    bottomSheetScaffoldState.bottomSheetState.expand()
                                } else {
                                    bottomSheetScaffoldState.bottomSheetState.hide()
                                }
                            }
                        }
                    ) {
                        Text("Toggle Bottom Sheet")
                    }

                    // This remains clickable even when sheet is open
                    Button(
                        onClick = { println("Background button clicked!") },
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Click Me (I work behind sheet)")
                    }
                }
            }
        )
    }
}

@Composable
fun mainContent() {
    CustomScaffold(
        title = "device info"
    ) {

        Column(Modifier.padding(top = it.calculateTopPadding(), start = 20.dp, end = 20.dp)) {
            Text("some text")
            Text("some text")
            Text("some text")
            Text("some text")
            Text("some text")
            Text("some text")
            Text("some text")
            Text("some text")
            Text("some text")
            Text("some text")
            Text("some text")
            Text("some text")
        }


    }
}

@Composable
fun SimpleInteractiveBottomSheet() {
    var isSheetVisible by remember { mutableStateOf(false) }
    var sheetOffset by remember { mutableStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background - ALWAYS interactive
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.LightGray)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(onClick = { isSheetVisible = true }) {
                Text("Open Sheet")
            }

            // This button works even with sheet open
            Button(
                onClick = { println("I work behind the sheet!") },
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Text("Test Background Interaction")
            }

            mainContent()
        }

        // Bottom Sheet - Slides up but doesn't block
        AnimatedVisibility(
            modifier = Modifier.fillMaxWidth()
                .align(Alignment.BottomCenter),
            visible = isSheetVisible,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            Column(
                modifier = Modifier
                    .wrapContentHeight()
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .shadow(8.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(Color.White, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { change, dragAmount ->
                            // Handle drag for dismiss
                            sheetOffset += dragAmount
                            if (sheetOffset > 100) {
                                isSheetVisible = false
                                sheetOffset = 0f
                            }
                        }
                    }
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 8.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .background(Color.Gray, RoundedCornerShape(2.dp))
                        .clickable { isSheetVisible = false }
                )

                Text("Bottom Sheet Content", fontSize = 20.sp)
                Text("Background content is interactive!")
            }
        }
    }
}