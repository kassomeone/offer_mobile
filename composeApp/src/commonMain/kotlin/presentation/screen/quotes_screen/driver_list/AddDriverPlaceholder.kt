package presentation.screen.quotes_screen.driver_list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import presentation.components.DashedBorderCard
import utils.GlobalDeviceInfo.isMobile

@Composable
fun AddDriverPlaceholder(
    plusIconSize : Dp = if (isMobile) 60.dp else 40.dp,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    //Spacer(modifier = Modifier.height(spaceBwFields * 4))

    DashedBorderCard(
        dashedBorderColor = Color.Black,
        modifier = modifier
            .background(
                Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            ).clickable { onAddClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(if (isMobile) 0.dp else 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Driver",
                modifier = Modifier.size(plusIconSize),
                tint = Color.Gray
            )
        }
    }
}