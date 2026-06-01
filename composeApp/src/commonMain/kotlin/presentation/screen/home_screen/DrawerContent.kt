package presentation.screen.home_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.account
import org.jetbrains.compose.resources.painterResource
import presentation.screen.profile.ProfileNew
import utils.LogInManager
import utils.Utils.launch
import utils.language.language_manager.LanguageManager

@Composable
fun DrawerContent(onItemSelected: (HomeNavScreens) -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(15.dp))
        Image(
            modifier = Modifier
                .clip(CircleShape)
                .then(
                    other = if (LogInManager.loggedIn){
                        Modifier.clickable { ProfileNew().launch() }
                    } else { Modifier }
                )
                .align(Alignment.CenterHorizontally)
                .size(70.dp),
            painter = painterResource(Res.drawable.account),
            contentDescription = null
        )

        Spacer(modifier = Modifier.height(5.dp))

        if (LogInManager.loggedIn)
            LogInManager.getLoggedInUser()?.user?.let {
                val fullName = if (LanguageManager.isEnglishLanguage())
                    it.name.toString() else it.name.toString()

                val firstName = fullName.trim().split(" ").firstOrNull().orEmpty()

                Text(
                    text = firstName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

        Spacer(modifier = Modifier.height(16.dp))

        // Filter screens based on user login status
        val screensToShow = if (!LogInManager.loggedIn) {
            listOf(
                HomeNavScreens.SERVICES,
                HomeNavScreens.CHANGE_LANGUAGE,
                HomeNavScreens.CONTACT_US,
                //HomeNavScreens.REFERRAL, Mr.Fahad ask to hide it.
                HomeNavScreens.PRIVACY,
                HomeNavScreens.TERMS_AND_CONDITIONS,
                HomeNavScreens.ABOUT,
            )
        } else {
            HomeNavScreens.entries
        }

        screensToShow.forEach { screen ->
            DrawerItem(
                navItem = screen.getItem(),
                onClick = { onItemSelected(screen) }
            )
        }
    }
}

@Composable
fun DrawerItem(navItem: SingleNavItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painterResource(navItem.icon),
            contentDescription = navItem.title,
            tint = Color.White
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = navItem.title,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
    }
}