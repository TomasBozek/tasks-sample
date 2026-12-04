package com.sample.tasks.feature.auth.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppButton
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.core.presentation.theme.DotSize
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.auth.R
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(state: OnboardingState, onIntent: (OnboardingIntent) -> Unit) {
    // The current page is the pager's own position, like a scroll offset, so it is not part of State and the Next
    // button scrolls the pager directly.
    val pagerState = rememberPagerState { onboardingPages.size }
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Scaffold(snackbarHost = { SnackbarHost(LocalSnackbarHostState.current) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Spacing.large),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { index ->
                OnboardingPageContent(page = onboardingPages[index])
            }
            PageIndicator(pageCount = onboardingPages.size, currentPage = pagerState.currentPage)
            Row(
                modifier = Modifier
                    .widthIn(max = ContentWidth.max)
                    .fillMaxWidth()
                    .padding(top = Spacing.large),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { onIntent(OnboardingIntent.SkipClicked) },
                    enabled = !isLastPage && !state.isFinishing,
                ) {
                    Text(text = stringResource(R.string.auth_button_skip))
                }
                AppButton(
                    text = stringResource(
                        if (isLastPage) R.string.auth_button_get_started else R.string.auth_button_next,
                    ),
                    onClick = {
                        if (isLastPage) {
                            onIntent(OnboardingIntent.GetStartedClicked)
                        } else {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    isLoading = state.isFinishing,
                )
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(page.titleRes),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(page.textRes),
            modifier = Modifier.widthIn(max = ContentWidth.max),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
        repeat(pageCount) { index ->
            val color = if (index == currentPage) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
            Box(
                modifier = Modifier
                    .size(DotSize.small)
                    .background(color = color, shape = CircleShape),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun OnboardingScreenPreview() {
    AppTheme {
        OnboardingScreen(state = OnboardingState(), onIntent = {})
    }
}
