package models

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi

data class OnboardingPage(
    val imageRes: DrawableResource,
    val title: String,
    val description: String
)
