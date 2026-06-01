package presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomBottomSheetScaffold(
    modifier: Modifier = Modifier,
    mainContent : @Composable () -> Unit,
    sheetContent : @Composable () -> Unit,
    isVisible : Boolean = false,
) {

    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.Hidden,
            skipHiddenState = false
        )
    )

    LaunchedEffect(isVisible){
        if (isVisible){
            bottomSheetScaffoldState.bottomSheetState.expand()
        }else
            bottomSheetScaffoldState.bottomSheetState.hide()
    }

    BottomSheetScaffold(
        modifier = modifier.background(Color.White),
        scaffoldState = bottomSheetScaffoldState,
        sheetContent = { sheetContent() },
        sheetPeekHeight = 0.dp,
        sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        content = { mainContent() }
    )

}