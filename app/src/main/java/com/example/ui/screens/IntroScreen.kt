package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.EarthColor
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.RarityModi
import com.example.ui.theme.SolarGold
import kotlinx.coroutines.launch

object IntroPrefs {
    private const val PREFS_NAME = "apex_intro_prefs"
    private const val KEY_SEEN = "has_seen_intro"

    fun hasSeenIntro(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SEEN, false)

    fun markSeen(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SEEN, true)
            .apply()
    }
}

private data class IntroSlideData(
    val imageRes: Int,
    val icon: ImageVector,
    val accent: Color,
    val title: String,
    val body: String,
    val badge: String
)

@Composable
fun IntroScreen(
    currentLanguage: AppLanguage,
    onChangeLanguage: (AppLanguage) -> Unit,
    onFinish: () -> Unit
) {
    val s = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val slides = listOf(
        IntroSlideData(
            imageRes = R.drawable.img_monster_dragon,
            icon = Icons.Rounded.AutoAwesome,
            accent = SolarGold,
            title = s.introSlide1Title,
            body = s.introSlide1Body,
            badge = "36 CARTES · 5 COLLECTIONS"
        ),
        IntroSlideData(
            imageRes = R.drawable.img_monster_phoenix,
            icon = Icons.Rounded.Upgrade,
            accent = ArcaneCyan,
            title = s.introSlide2Title,
            body = s.introSlide2Body,
            badge = "★ Nv.10 · ★★ Nv.20 · ★★★ Nv.30"
        ),
        IntroSlideData(
            imageRes = R.drawable.img_monster_golem,
            icon = Icons.Rounded.Shield,
            accent = EarthColor,
            title = s.introSlide3Title,
            body = s.introSlide3Body,
            badge = "3× Nv.10 → Nv.5 · 3× Nv.40 → Nv.20"
        ),
        IntroSlideData(
            imageRes = R.drawable.img_monster_valkyrie,
            icon = Icons.Rounded.Groups,
            accent = RarityModi,
            title = s.introSlide4Title,
            body = s.introSlide4Body,
            badge = "FCM · GUIDES & GUILDES NV.20"
        )
    )
    val pagerState = rememberPagerState(pageCount = { slides.size })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianAbyss)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .widthIn(max = 860.dp)
                .align(Alignment.Center)
        ) {
            val isLandscape = maxWidth > maxHeight
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Language Chips & Skip button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = lang == currentLanguage
                            Surface(
                                onClick = { onChangeLanguage(lang) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) SolarGold else ObsidianElevated,
                                border = BorderStroke(1.dp, if (selected) SolarGold else ObsidianBorder)
                            ) {
                                Text(
                                    text = lang.shortCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) ObsidianAbyss else FrostWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier.testTag("intro_skip_button")
                    ) {
                        Text(s.introSkip, color = MistSlate, style = MaterialTheme.typography.labelLarge)
                    }
                }

                // Center Pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    val slide = slides[page]
                    if (isLandscape) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(20.dp))
                                    .border(2.dp, slide.accent.copy(alpha = 0.75f), RoundedCornerShape(20.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = slide.imageRes),
                                    contentDescription = slide.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianAbyss.copy(alpha = 0.88f))))
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ObsidianAbyss.copy(alpha = 0.86f),
                                    border = BorderStroke(1.dp, slide.accent),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(slide.icon, contentDescription = null, tint = slide.accent, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(slide.badge, style = MaterialTheme.typography.labelSmall, color = slide.accent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1.1f),
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = slide.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = slide.accent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ObsidianCard,
                                    border = BorderStroke(1.dp, ObsidianBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = slide.body,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = FrostWhite,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(2.dp, slide.accent.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = slide.imageRes),
                                    contentDescription = slide.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, ObsidianAbyss.copy(alpha = 0.88f))
                                            )
                                        )
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ObsidianAbyss.copy(alpha = 0.86f),
                                    border = BorderStroke(1.dp, slide.accent),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(slide.icon, contentDescription = null, tint = slide.accent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = slide.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = slide.accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(22.dp))
                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = slide.accent,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ObsidianCard,
                                border = BorderStroke(1.dp, ObsidianBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = slide.body,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = FrostWhite,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }

            // Bottom Dots & Next/Enter Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(slides.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .size(if (active) 12.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) SolarGold else MistSlate.copy(alpha = 0.4f))
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                val isLast = pagerState.currentPage == slides.lastIndex
                Button(
                    onClick = {
                        if (isLast) {
                            onFinish()
                        } else {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SolarGold,
                        contentColor = ObsidianAbyss
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("intro_next_button")
                ) {
                    Text(
                        text = if (isLast) s.introStart else s.introNext,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            }
        }
    }
}
