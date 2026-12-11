package com.example.madicare.UI.Onbordingscreen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.madicare.util.safePainterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madicare.R
import com.example.madicare.ui.theme.*
import kotlinx.coroutines.launch

// ==========================================
// COLORS (same palette as the rest of the app)
// ==========================================
private val ObMist = HomeMist
private val ObTint = HomeTint
private val ObTintDeep = HomeTintDeep
private val ObDeep = HomeDeep
private val ObTeal = HomeTeal
private val ObSoft = ObDeep.copy(alpha = 0.62f)

// Soft arched shape for the illustration card (rounder on top, as in the mockup)
private val IllustrationShape = RoundedCornerShape(
    topStart = 100.dp,
    topEnd = 100.dp,
    bottomStart = 48.dp,
    bottomEnd = 48.dp
)

// ==========================================
// PAGE DATA
// ==========================================
private data class OnboardPage(
    val title: String,
    val body: String,
    val imageRes: Int,
    val illustrationLabel: String
)

private val pages = listOf(
    OnboardPage(
        title = "Get Medicine\nReminders",
        body = "Never forget to take your medicines again.",
        imageRes = R.drawable.digitalconnectionwithahelpinghand, // Replace with your page 1 drawable
        illustrationLabel = "Woman holding a phone with a reminder bell"
    ),
    OnboardPage(
        title = "Track Your\nMedicine Stock",
        body = "See how many tablets are remaining with a visual bottle.",
        imageRes = R.drawable.glossymedicinebottleandcalendaricon, // Replace with your page 2 drawable
        illustrationLabel = "Medicine bottle with pills and a calendar"
    ),
    OnboardPage(
        title = "Keep Your\nFamily Informed",
        body = "Your trusted family members get notified when you take or miss a medicine.",
        imageRes = R.drawable.smilingwomanwithphoneandplant, // Replace with your page 3 drawable
        illustrationLabel = "Grandfather and granddaughter looking at a phone"
    )
)

// ==========================================
// SCREEN
// ==========================================
@Composable
fun OnboardingScreen(onFinish: () -> Unit = {}) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex

    Column(
        Modifier
            .fillMaxSize()
            .background(ObMist)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Pager content (illustration + text, left aligned)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            PageContent(pages[page])
        }

        // Bottom bar: dots + round arrow button, or full-width "Get Started" on the last page
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp, bottom = 32.dp)
                .height(56.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (isLast) {
                Button(
                    onClick = onFinish,
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObTeal,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Get Started",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DotsIndicator(count = pages.size, selected = pagerState.currentPage)

                    Button(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ObTeal,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// PAGE CONTENT
// ==========================================
@Composable
private fun PageContent(page: OnboardPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Illustration card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.15f)
                .clip(IllustrationShape)
                //.background(ObTint)
        ) {
            Image(
                painter = safePainterResource(page.imageRes, R.drawable.digitalconnectionwithahelpinghand),
                contentDescription = page.illustrationLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Text section (left aligned)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.75f)
        ) {
            Text(
                text = page.title,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = ObDeep,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = page.body,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = ObSoft,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ==========================================
// DOTS INDICATOR
// ==========================================
@Composable
private fun DotsIndicator(count: Int, selected: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { i ->
            val on = i == selected
            val w by animateDpAsState(
                targetValue = if (on) 24.dp else 8.dp,
                animationSpec = spring(Spring.DampingRatioMediumBouncy),
                label = "dotW"
            )
            val c by animateColorAsState(
                targetValue = if (on) ObTeal else ObTintDeep,
                animationSpec = tween(250),
                label = "dotC"
            )
            Box(
                Modifier
                    .height(8.dp)
                    .width(w)
                    .clip(CircleShape)
                    .background(c)
            )
        }
    }
}

// ==========================================
// PREVIEW
// ==========================================
@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun PreviewOnboarding() {
    MaterialTheme { OnboardingScreen() }
}