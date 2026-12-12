package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserStats
import com.example.ui.GameType
import com.example.ui.RewardsViewModel
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroCardBg
import com.example.ui.theme.HeroCardText
import com.example.ui.theme.PlayGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun EarnHomeScreen(
    viewModel: RewardsViewModel,
    userStats: UserStats?
) {
    val coinBalance = userStats?.coinBalance ?: 250
    val targetCoins = 500 // ₹5 Google Play Code
    val progress = (coinBalance.toFloat() / targetCoins).coerceIn(0f, 1f)
    val rupeeBalanceText = String.format(Locale.getDefault(), "%.2f", coinBalance / 100.0)

    val liveActivities = listOf(
        "⚡ @Alex_92 redeemed ₹10 Google Play Code!",
        "🎰 @Sarah_M won 200 Coins on Spin Wheel!",
        "🧠 @David_K scored 100% on Trivia Quiz!",
        "⚡ @Rahul_77 redeemed ₹5 Google Play Code!",
        "🎫 @Emma_P scratched 150 Coins prize!"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("earn_home_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        // Hero Card
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = HeroCardBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Current Balance",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = HeroCardText.copy(alpha = 0.8f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = "Coins",
                                        tint = HeroCardText,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "$coinBalance",
                                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                        color = HeroCardText
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "coins",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                        color = HeroCardText.copy(alpha = 0.8f)
                                    )
                                }
                                Text(
                                    text = "≈ ₹$rupeeBalanceText  •  500 Coins = ₹5",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = HeroCardText.copy(alpha = 0.85f)
                                )
                            }

                            Button(
                                onClick = { viewModel.claimDailyCheckIn() },
                                colors = ButtonDefaults.buttonColors(containerColor = HeroCardText, contentColor = Color.White),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.testTag("claim_daily_streak_button")
                            ) {
                                Text(text = "STREAK", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Target Goal Bar
                        Surface(
                            color = HeroCardText.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Goal: ₹5 Google Play Code",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = HeroCardText
                                    )
                                    Text(
                                        text = if (coinBalance >= targetCoins) {
                                            "Ready to redeem ₹5!"
                                        } else {
                                            "${targetCoins - coinBalance} coins to go"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = HeroCardText
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = HeroCardText,
                                    trackColor = HeroCardText.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Feed Ticker
        item {
            Surface(
                color = DarkSurface,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                LazyRow(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(liveActivities) { activity ->
                        Text(
                            text = activity,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Daily Check-in Streak Row
        item {
            Column {
                Text(
                    text = "Daily Rewards Streak",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                val currentDay = userStats?.currentStreak ?: 1
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(7) { dayIdx ->
                        val dayNum = dayIdx + 1
                        val isCurrent = dayNum == currentDay
                        val isPassed = dayNum < currentDay
                        val rewardCoins = when (dayNum) {
                            1 -> 50; 2 -> 70; 3 -> 100; 4 -> 120; 5 -> 150; 6 -> 200; 7 -> 300; else -> 50
                        }

                        Surface(
                            color = when {
                                isCurrent -> GoldPrimary
                                isPassed -> PlayGreen.copy(alpha = 0.3f)
                                else -> DarkSurfaceVariant
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(64.dp)
                                .height(80.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Text(
                                    text = "Day $dayNum",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrent) Color.Black else TextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = if (isCurrent) Color.Black else GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "+$rewardCoins",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isCurrent) Color.Black else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mini Games Header
        item {
            Text(
                text = "Play & Earn Coins",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }

        // Game 1: Spin Wheel
        item {
            GameCardItem(
                title = "Lucky Wheel Spin",
                description = "Spin the wheel to win up to 300 Coins!",
                icon = Icons.Default.Casino,
                badgeText = "POPULAR",
                accentColor = GoldPrimary,
                onClick = { viewModel.openGame(GameType.SPIN_WHEEL) },
                testTag = "game_spin_wheel"
            )
        }

        // Game 2: Trivia Quiz
        item {
            GameCardItem(
                title = "Tech & Play Trivia Quiz",
                description = "Answer 5 trivia questions & earn bonus coins per answer!",
                icon = Icons.Default.Psychology,
                badgeText = "+150 COINS",
                accentColor = PlayGreen,
                onClick = { viewModel.openGame(GameType.QUIZ) },
                testTag = "game_quiz"
            )
        }

        // Game 3: Scratch Card
        item {
            GameCardItem(
                title = "Scratch & Win Card",
                description = "Swipe to reveal secret hidden coin prizes!",
                icon = Icons.Default.Extension,
                badgeText = "INSTANT",
                accentColor = Color(0xFFFF4081),
                onClick = { viewModel.openGame(GameType.SCRATCH_CARD) },
                testTag = "game_scratch_card"
            )
        }

        // Redeem Store Banner
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, PlayGreen.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.setTab(1) }
                    .testTag("go_to_redeem_store_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = PlayGreen.copy(alpha = 0.2f),
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Default.Redeem, contentDescription = null, tint = PlayGreen)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Ready to Redeem?",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Get Google Play recharge codes instantly!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = PlayGreen)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun GameCardItem(
    title: String,
    description: String,
    icon: ImageVector,
    badgeText: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.2f),
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = accentColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
        }
    }
}
