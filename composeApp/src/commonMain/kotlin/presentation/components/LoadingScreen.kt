package presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LoadingScreen(modifier : Modifier = Modifier.fillMaxSize()) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(all = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Centered content (spinner)
        Box(
            modifier = Modifier
                .wrapContentSize()
                .clip(shape = CircleShape)
                .background(
                    color = Color.White,
                    shape = MaterialTheme.shapes.medium
                ).padding(5.dp)
        ) {
            LogoIcon(
                Modifier.width(25.dp).align(Alignment.Center)
            )

            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center).size(45.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }

    }

}