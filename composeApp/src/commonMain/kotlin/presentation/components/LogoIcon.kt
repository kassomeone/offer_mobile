package presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.logo
import org.jetbrains.compose.resources.painterResource

@Composable
fun LogoIcon(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {

    Image(
        painter = painterResource(Res.drawable.logo),
        contentDescription = null,
        modifier = modifier
            .aspectRatio(2f)
            /*.then(
                other = onClick?.
                let { Modifier.clickable { onClick() } }
                    ?: Modifier
            )*/
    )

}