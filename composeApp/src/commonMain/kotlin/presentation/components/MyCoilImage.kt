package presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage

@Composable
fun MyCoilImage(
    modifier: Modifier = Modifier,
    imageUrl: String?,
    contentDescription: String? = null
) {
    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = "A picture of $contentDescription",
        contentScale = ContentScale.Fit,
        modifier = modifier.background(Color.White),
        loading = { CircularProgressIndicator(modifier = Modifier.size(20.dp)) },
        error = { it ->
            print("image failure $it")
            Icon(
                imageVector = Icons.Default.BrokenImage,
                contentDescription = "Image failed"
            )
        }
    )

   /* AsyncImage(
        modifier = modifier,
        model = imageUrl,
        placeholder = painterResource(Res.drawable.ic_image_placeholder),
        onLoading = {},
        error = painterResource(Res.drawable.ic_image_placeholder),
        onError = { print("image error $it") },
        contentDescription = contentDescription,
    )*/
}