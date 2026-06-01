package presentation.fragments.feed_back

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_neutral
import offer.composeapp.generated.resources.ic_very_bad
import offer.composeapp.generated.resources.ic_very_good
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import presentation.components.CustomButton
import presentation.components.ErrorScreen
import presentation.components.InActivityDetector
import presentation.components.LoadingScreen
import presentation.components.UiStates
import presentation.fragments.feed_back.model.FeedbackResponseItem
import utils.language.language_manager.LanguageManager

@Composable
fun FeedbackForm(
    modifier: Modifier = InActivityDetector.interactionModifier,
    refNo: String,
    onFeedbackSubmitted: () -> Unit
) {
    val viewModel = remember { FeedbackViewModel(refNo) }
    val state by viewModel.uiState.collectAsState()

    when (state.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> LoadingScreen()
        UiStates.Success -> {
            UserFeedbackForm(
                modifier = modifier,
                onFeedbackSubmitted = onFeedbackSubmitted,
                feedbackViewModel = viewModel
            )
        }
        UiStates.Error -> {
            ErrorScreen()
        }
    }
}

@Preview
@Composable
fun FeedbackFormPreview() {
    UserFeedbackForm(
        modifier = Modifier,
        onFeedbackSubmitted = {},
        feedbackViewModel = FeedbackViewModel("")
    )
}

@Composable
fun UserFeedbackForm(
    feedbackViewModel: FeedbackViewModel,
    modifier: Modifier,
    onFeedbackSubmitted: () -> Unit
) {

    var feedbackText by remember { mutableStateOf("") }
    val maxChars = 100

    Column(
        modifier = modifier
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text(
            text = LanguageManager.currentStrings.weValueYourFeedback,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        feedbackViewModel.feedBackData.forEachIndexed { index, item ->
            QuestionRow(
                item = item,
                onSelect = {
                    feedbackViewModel.feedBackData[index] = it
                }
            )
        }

/*

        Spacer(Modifier.height(10.dp))

        CustomOutlinedTextField(
            value = feedbackText,
            onValueChange =
                Utils.withMaxLength(maxChars) {
                    feedbackText = it
                },
            label = LanguageManager.currentStrings.additionalFeedbackOptional,
            maxLines = 4,
            modifier = Modifier,
            supportingText = {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    text = "${maxChars - feedbackText.length} / $maxChars"
                )
            }
        )
*/

        Spacer(Modifier.height(10.dp))

        val allQuestionSelected = feedbackViewModel.feedBackData.all { it.selectedValue.value > 0 }

        CustomButton(
            loading = feedbackViewModel.submitUiState.value == UiStates.Loading,
            text = LanguageManager.currentStrings.submit,
            onClick = {
                feedbackViewModel.submit(
                    feedbackText = feedbackText,
                    feedbackList = feedbackViewModel.feedBackData,
                    onSuccess = onFeedbackSubmitted
                )
            },
            modifier = Modifier.align(Alignment.End),
            enabled = allQuestionSelected
        )
    }
}

@Composable
fun QuestionRow(item: FeedbackResponseItem, onSelect: (FeedbackResponseItem) -> Unit) {

    //var quoteRating by remember { mutableStateOf(0) }

    val title = when (LanguageManager.currentLanguage) {
        "en" -> item.questionEn
        else -> item.questionAr
    }

    Text(
        text = title.toString(),
        style = MaterialTheme.typography.bodyLarge
    )

    RatingRow(
        selected = item.selectedValue.value,
        onSelect = {
            item.selectedValue.value = it
            onSelect(item)
        }
    )

}

@Composable
fun RatingRow(
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        (1..3).forEach { num ->
            val isSelected = num == selected

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                width = 2.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    else Color.Transparent
                                )
                        } else Modifier
                    ).clickable { onSelect(num) }
            ) {
                val icon = when (num) {
                    1 -> Res.drawable.ic_very_bad
                    2 -> Res.drawable.ic_neutral
                    else -> Res.drawable.ic_very_good
                }

                Image(
                    modifier = Modifier.size(35.dp),
                    painter = painterResource(icon),
                    contentDescription = null
                )

                /*Text(
                    text = num.toString(),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface
                )*/
            }
        }
    }
}



