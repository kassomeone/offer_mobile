package presentation.testingFiles

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.right
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField

@Composable
fun ClickableOutlinedTextField() {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        Image(
            modifier = Modifier.fillMaxSize().blur(radius = 50.dp),
            painter = painterResource(resource = Res.drawable.right),
            contentDescription = null
        )

        Login()
    }

}


@Composable
fun Login(){
    Column(
        modifier = Modifier
            .fillMaxWidth(0.9f) // Sets the container to 90% of screen width
            .padding(horizontal = 20.dp) // Adds space between the container and screen edges
            .background(Color.White, shape = RoundedCornerShape(12.dp)) // Added shape for better look
            .padding(16.dp), // Inner padding (space inside the white box)
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        CustomOutlinedTextField(
            value = "text",
            onValueChange = {},
            label = "username"
        )

        CustomOutlinedTextField(
            value = "",
            onValueChange = {},
            label = "password"
        )

        CustomButton(
            modifier = Modifier.fillMaxWidth(),
            textModifier = Modifier,
            text = "Login",
            fontSize = 12.sp,
            onClick = {},
            loading = false
        )
    }
}
