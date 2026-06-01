package presentation.screen.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import layoutDirection
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import presentation.components.IconType
import utils.Utils.passwordIcon
import utils.language.language_manager.LanguageManager

@Preview
@Composable
fun ChangePasswordPreview() {
    // Fixed render issue by ensuring the preview function is correctly named and recognized by the IDE.
    // Also resolved parameter warnings in the onSaveClick lambda by using '_' for unused parameters.
    ChangePasswordDialog(
        onDismissRequest = {},
        onSaveClick = { _, _, _ -> }
    )
}

@Composable
fun ChangePasswordDialog(
    onDismissRequest: () -> Unit,
    onSaveClick: (oldPassword: String, newPassword: String, confirmPassword: String) -> Unit
) {
    var oldPassword by remember { mutableStateOf("") }
    var oldPasswordVisibility by remember { mutableStateOf(false) }
    var oldPasswordError by remember { mutableStateOf<String?>(null) }

    var newPassword by remember { mutableStateOf("") }
    var newPasswordVisibility by remember { mutableStateOf(false) }
    var newPasswordError by remember { mutableStateOf<String?>(null) }

    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordVisibility by remember { mutableStateOf(false) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val isSaveEnabled = oldPassword.isNotEmpty() &&
            newPassword.isNotEmpty() &&
            confirmPassword.isNotEmpty() &&
            newPassword == confirmPassword

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).widthIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Title
                Text(
                    text = LanguageManager.currentStrings.changePassword,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                    fontWeight = FontWeight.Bold
                )

                // Old Password Field
                CustomOutlinedTextField(
                    passwordVisibility = oldPasswordVisibility,
                    trailingIcon = IconType.Resource(
                        res = oldPasswordVisibility.passwordIcon(),
                        click = { oldPasswordVisibility = !oldPasswordVisibility }
                    ), value = oldPassword,
                    onValueChange = {
                        oldPassword = it
                        oldPasswordError =
                            if (oldPassword.isEmpty()) LanguageManager.currentStrings.passwordIsRequired else null
                    },
                    errorText = oldPasswordError,
                    label = LanguageManager.currentStrings.oldPassword,
                    placeholder = LanguageManager.currentStrings.oldPassword,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    outlinedBoxModifier = Modifier.fillMaxWidth()
                )

                // New Password Field
                CustomOutlinedTextField(
                    value = newPassword,
                    passwordVisibility = newPasswordVisibility,
                    trailingIcon = IconType.Resource(
                        res = newPasswordVisibility.passwordIcon(),
                        click = { newPasswordVisibility = !newPasswordVisibility }
                    ),
                    errorText = newPasswordError,
                    onValueChange = {
                        newPassword = it

                        newPasswordError =
                            if (newPassword.isEmpty()) LanguageManager.currentStrings.passwordIsRequired else null
                    },
                    label = LanguageManager.currentStrings.newPassword,
                    placeholder = LanguageManager.currentStrings.newPassword,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    outlinedBoxModifier = Modifier.fillMaxWidth()
                )

                // Confirm Password Field
                CustomOutlinedTextField(
                    value = confirmPassword,
                    passwordVisibility = confirmPasswordVisibility,
                    trailingIcon = IconType.Resource(
                        res = confirmPasswordVisibility.passwordIcon(),
                        click = { confirmPasswordVisibility = !confirmPasswordVisibility }
                    ),
                    errorText = confirmPasswordError,
                    onValueChange = {
                        confirmPassword = it
                        confirmPasswordError =
                            if (confirmPassword.isEmpty()) LanguageManager.currentStrings.passwordIsRequired
                            else if (newPassword != confirmPassword)
                                LanguageManager.currentStrings.passwordsDoNotMatch
                            else
                                null
                    },
                    label = LanguageManager.currentStrings.confirmPassword,
                    placeholder = LanguageManager.currentStrings.confirmPassword,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    outlinedBoxModifier = Modifier.fillMaxWidth()
                )

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { onDismissRequest() }) {
                        Text(
                            text = LanguageManager.currentStrings.cancel,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    CustomButton(
                        onClick = { onSaveClick(oldPassword, newPassword, confirmPassword) },
                        enabled = isSaveEnabled,
                        text = LanguageManager.currentStrings.save
                    )
                }
            }
        }
    }
}


@Preview
@Composable
fun ChangePasswordPreviewNew() {
    // Fixed render issue by ensuring the preview function is correctly named and recognized by the IDE.
    // Also resolved parameter warnings in the onSaveClick lambda by using '_' for unused parameters.
    ChangePasswordDialogUI(
        onDismiss = {},
        onUpdateClick = { _, _, _ -> }
    )
}


@Composable
fun ChangePasswordDialogUI(
    onDismiss: () -> Unit,
    onUpdateClick: (current: String, new: String, confirm: String) -> Unit
) {

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var oldPasswordError by remember(currentPassword) {
        mutableStateOf(
            value = if (currentPassword.isEmpty())
                LanguageManager.currentStrings.passwordIsRequired
            else null
        )
    }

    var newPasswordError by remember(newPassword) {
        mutableStateOf(
            value = if (newPassword.isEmpty())
                LanguageManager.currentStrings.passwordIsRequired
            else null
        )
    }

    var confirmPasswordError by remember(newPassword , confirmPassword) {
        mutableStateOf(
            value = if (confirmPassword.isEmpty()) LanguageManager.currentStrings.passwordIsRequired
            else if (newPassword != confirmPassword)
                LanguageManager.currentStrings.passwordsDoNotMatch
            else
                null
        )
    }

    var currentVisible by remember { mutableStateOf(false) }
    var newVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    val isSaveEnabled by remember {
        derivedStateOf {
            currentPassword.isNotEmpty() &&
                    newPassword.isNotEmpty() &&
                    confirmPassword.isNotEmpty() &&
                    newPassword == confirmPassword
        }
    }


    CompositionLocalProvider(value = LocalLayoutDirection provides layoutDirection) {

        Dialog(onDismissRequest = onDismiss) {

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFFF4F6F8),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 0.dp)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
            ) {

                Column(
                    modifier = Modifier
                        .padding(15.dp)
                ) {

                    // Top Bar
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close"
                            )
                        }

                        Text(
                            text = LanguageManager.currentStrings.changePassword,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    // Title
                    Text(
                        text = LanguageManager.currentStrings.secureYourAccount,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = LanguageManager.currentStrings.passwordGuide,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(28.dp))



                    PasswordField(
                        label = LanguageManager.currentStrings.oldPassword,
                        error = oldPasswordError,
                        placeholder = LanguageManager.currentStrings.enterOldPassword,
                        value = currentPassword,
                        visible = currentVisible,
                        onToggleVisibility = { currentVisible = !currentVisible },
                        onValueChange = { currentPassword = it }
                    )




                    Spacer(Modifier.height(18.dp))

                    PasswordField(
                        label = LanguageManager.currentStrings.newPassword,
                        error = newPasswordError,
                        placeholder = LanguageManager.currentStrings.enterNewPassword,
                        value = newPassword,
                        visible = newVisible,
                        onToggleVisibility = { newVisible = !newVisible },
                        onValueChange = { newPassword = it }
                    )

                    Spacer(Modifier.height(18.dp))

                    PasswordField(
                        label = LanguageManager.currentStrings.confirmPassword,
                        error = confirmPasswordError,
                        placeholder = LanguageManager.currentStrings.repeatNewPassword,
                        value = confirmPassword,
                        visible = confirmVisible,
                        onToggleVisibility = { confirmVisible = !confirmVisible },
                        onValueChange = { confirmPassword = it }
                    )

                    Spacer(Modifier.height(32.dp))

                    CustomButton(
                        modifier = Modifier
                            .fillMaxWidth(),
                        onClick = {
                            onUpdateClick(currentPassword, newPassword, confirmPassword)
                        },
                        enabled = isSaveEnabled,
                        text = LanguageManager.currentStrings.save
                    )

                    Spacer(Modifier.height(16.dp))

                    // Cancel
                    Text(
                        text = LanguageManager.currentStrings.cancel,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clickable { onDismiss() },
                        color = Color.Gray
                    )
                }
            }
        }

    }

}

@Composable
fun PasswordField(
    label: String,
    error: String? = null,
    placeholder: String,
    value: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    onValueChange: (String) -> Unit
) {

    Column {

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            color = Color.Gray
        )

        Spacer(Modifier.height(6.dp))

        CustomOutlinedTextField(
            value = value,
            errorText = error,
            onValueChange = onValueChange,
            placeholder = placeholder,
            singleLine = true,
            passwordVisibility = visible,
            trailingIcon = IconType.Resource(
                res = visible.passwordIcon(),
                click = onToggleVisibility
            ),
            shape = RoundedCornerShape(10.dp),
            outlinedBoxModifier = Modifier.fillMaxWidth()
        )
    }
}
