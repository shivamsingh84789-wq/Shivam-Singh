package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GameType
import com.example.ui.RewardsViewModel
import com.example.ui.components.QuizDialog
import com.example.ui.components.RedemptionDialog
import com.example.ui.components.ScratchCardDialog
import com.example.ui.components.SpinWheelDialog
import com.example.ui.components.VoucherDetailDialog
import com.example.ui.screens.EarnHomeScreen
import com.example.ui.screens.HistoryProfileScreen
import com.example.ui.screens.MyVouchersScreen
import com.example.ui.screens.RedeemStoreScreen
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PlayRewardsTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    private val viewModel: RewardsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PlayRewardsTheme {
                RewardsApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun RewardsApp(viewModel: RewardsViewModel) {
    val context = LocalContext.current

    val userStats by viewModel.userStats.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val vouchers by viewModel.vouchers.collectAsStateWithLifecycle()

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeGame by viewModel.activeGame.collectAsStateWithLifecycle()
    val selectedShopItem by viewModel.selectedShopItem.collectAsStateWithLifecycle()
    val newlyRedeemedVoucher by viewModel.newlyRedeemedVoucher.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val quizQuestions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val currentQuizIndex by viewModel.currentQuizIndex.collectAsStateWithLifecycle()
    val quizScore by viewModel.quizScore.collectAsStateWithLifecycle()
    val quizFinished by viewModel.quizFinished.collectAsStateWithLifecycle()

    val scratchValue by viewModel.scratchValue.collectAsStateWithLifecycle()
    val scratchRevealed by viewModel.scratchRevealed.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = DarkSurface,
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = GoldPrimary,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = Color(0xFF381E72),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Text(
                            text = "PlayRewards",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.5).sp
                            ),
                            color = TextPrimary
                        )
                    }

                    Surface(
                        color = DarkCardBorder,
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                contentColor = TextPrimary,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("bottom_nav_bar")
            ) {
                val navItems = listOf(
                    Triple(0, "Earn", Icons.Default.MonetizationOn),
                    Triple(1, "Redeem", Icons.Default.CardGiftcard),
                    Triple(2, "My Codes", Icons.Default.ConfirmationNumber),
                    Triple(3, "Ledger", Icons.Default.History)
                )

                navItems.forEach { (index, label, icon) ->
                    val isSelected = selectedTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.setTab(index) },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(text = label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = GoldPrimary,
                            indicatorColor = GoldPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_$index")
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> EarnHomeScreen(viewModel = viewModel, userStats = userStats)
                1 -> RedeemStoreScreen(viewModel = viewModel, userStats = userStats)
                2 -> MyVouchersScreen(viewModel = viewModel, vouchers = vouchers)
                3 -> HistoryProfileScreen(viewModel = viewModel, userStats = userStats, transactions = transactions)
            }

            // Dialogs Overlay
            when (activeGame) {
                GameType.SPIN_WHEEL -> {
                    SpinWheelDialog(
                        onDismiss = { viewModel.closeGame() },
                        onSpinComplete = { coinsWon -> viewModel.recordWheelSpinResult(coinsWon) }
                    )
                }
                GameType.QUIZ -> {
                    QuizDialog(
                        questions = quizQuestions,
                        currentIndex = currentQuizIndex,
                        score = quizScore,
                        isFinished = quizFinished,
                        onAnswer = { idx -> viewModel.answerQuizQuestion(idx) },
                        onDismiss = { viewModel.closeGame() }
                    )
                }
                GameType.SCRATCH_CARD -> {
                    ScratchCardDialog(
                        prizeValue = scratchValue,
                        isRevealed = scratchRevealed,
                        onScratchComplete = { viewModel.revealScratchCard() },
                        onDismiss = { viewModel.closeGame() }
                    )
                }
                GameType.NONE -> {}
            }

            selectedShopItem?.let { item ->
                RedemptionDialog(
                    item = item,
                    userCoins = userStats?.coinBalance ?: 0,
                    onConfirm = { viewModel.confirmRedeemShopItem(item) },
                    onDismiss = { viewModel.selectShopItem(null) }
                )
            }

            newlyRedeemedVoucher?.let { voucher ->
                VoucherDetailDialog(
                    voucher = voucher,
                    onDismiss = { viewModel.clearNewlyRedeemedVoucher() }
                )
            }
        }
    }
}
