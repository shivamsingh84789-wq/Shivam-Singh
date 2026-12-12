package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.RedeemedVoucher
import com.example.data.RewardsRepository
import com.example.data.ShopItem
import com.example.data.TransactionRecord
import com.example.data.UserStats
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

enum class GameType {
    NONE, SPIN_WHEEL, QUIZ, SCRATCH_CARD
}

class RewardsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    val repository = RewardsRepository(db)

    val userStats: StateFlow<UserStats?> = repository.userStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val transactions: StateFlow<List<TransactionRecord>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vouchers: StateFlow<List<RedeemedVoucher>> = repository.vouchers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _activeGame = MutableStateFlow(GameType.NONE)
    val activeGame: StateFlow<GameType> = _activeGame.asStateFlow()

    private val _selectedShopItem = MutableStateFlow<ShopItem?>(null)
    val selectedShopItem: StateFlow<ShopItem?> = _selectedShopItem.asStateFlow()

    private val _newlyRedeemedVoucher = MutableStateFlow<RedeemedVoucher?>(null)
    val newlyRedeemedVoucher: StateFlow<RedeemedVoucher?> = _newlyRedeemedVoucher.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Quiz Game State
    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _currentQuizIndex = MutableStateFlow(0)
    val currentQuizIndex: StateFlow<Int> = _currentQuizIndex.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    // Scratch Card State
    private val _scratchValue = MutableStateFlow(50)
    val scratchValue: StateFlow<Int> = _scratchValue.asStateFlow()

    private val _scratchRevealed = MutableStateFlow(false)
    val scratchRevealed: StateFlow<Boolean> = _scratchRevealed.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserStatsInitialized()
        }
    }

    fun setTab(index: Int) {
        _selectedTab.value = index
    }

    fun openGame(type: GameType) {
        _activeGame.value = type
        if (type == GameType.QUIZ) {
            startNewQuiz()
        } else if (type == GameType.SCRATCH_CARD) {
            prepareNewScratchCard()
        }
    }

    fun closeGame() {
        _activeGame.value = GameType.NONE
    }

    fun claimDailyCheckIn() {
        viewModelScope.launch {
            val (success, bonus) = repository.claimDailyStreak()
            if (success) {
                showToast("🎉 Claimed $bonus Coins Daily Streak Bonus!")
            }
        }
    }

    fun recordWheelSpinResult(coinsWon: Int) {
        viewModelScope.launch {
            repository.recordSpinResult(coinsWon)
            showToast("🎁 Won $coinsWon Coins on Lucky Wheel!")
        }
    }

    private fun startNewQuiz() {
        val questions = listOf(
            QuizQuestion(1, "Which company developed the Android Operating System?", listOf("Apple", "Google", "Microsoft", "Samsung"), 1),
            QuizQuestion(2, "What are Google Play Points used for?", listOf("Paying rent", "Discounts & In-game items", "Buying pizza", "Streaming music only"), 1),
            QuizQuestion(3, "How many digits are typically in a Google Play Gift Card code?", listOf("12", "16", "20", "24"), 1),
            QuizQuestion(4, "Which currency can you redeem on Google Play Store?", listOf("Google Play Balance", "V-Bucks only", "Gold Bars", "Robux only"), 0),
            QuizQuestion(5, "What is the official app store for Android devices?", listOf("App Store", "Google Play Store", "Galaxy Store", "Microsoft Store"), 1)
        ).shuffled()
        _quizQuestions.value = questions
        _currentQuizIndex.value = 0
        _quizScore.value = 0
        _quizFinished.value = false
    }

    fun answerQuizQuestion(selectedIndex: Int) {
        val currentQ = _quizQuestions.value.getOrNull(_currentQuizIndex.value) ?: return
        if (selectedIndex == currentQ.correctIndex) {
            _quizScore.value += 1
        }

        if (_currentQuizIndex.value + 1 < _quizQuestions.value.size) {
            _currentQuizIndex.value += 1
        } else {
            _quizFinished.value = true
            val coinsEarned = _quizScore.value * 25 + 25
            viewModelScope.launch {
                repository.recordQuizCompletion(coinsEarned, _quizScore.value)
                showToast("🏆 Quiz Completed! Earned $coinsEarned Coins!")
            }
        }
    }

    private fun prepareNewScratchCard() {
        _scratchValue.value = listOf(30, 50, 75, 100, 150, 200, 300).random()
        _scratchRevealed.value = false
    }

    fun revealScratchCard() {
        if (_scratchRevealed.value) return
        _scratchRevealed.value = true
        val coins = _scratchValue.value
        viewModelScope.launch {
            repository.recordScratchResult(coins)
            showToast("✨ Scratched & Won $coins Coins!")
        }
    }

    fun selectShopItem(item: ShopItem?) {
        _selectedShopItem.value = item
    }

    fun confirmRedeemShopItem(item: ShopItem) {
        viewModelScope.launch {
            val result = repository.redeemShopItem(item)
            if (result.isSuccess) {
                val voucher = result.getOrThrow()
                _selectedShopItem.value = null
                _newlyRedeemedVoucher.value = voucher
                showToast("🎉 Voucher Redeemed Successfully!")
            } else {
                showToast(result.exceptionOrNull()?.message ?: "Failed to redeem")
            }
        }
    }

    fun clearNewlyRedeemedVoucher() {
        _newlyRedeemedVoucher.value = null
    }

    fun toggleVoucherUsedStatus(voucher: RedeemedVoucher) {
        viewModelScope.launch {
            val newStatus = if (voucher.status == "ACTIVE") "USED" else "ACTIVE"
            repository.markVoucherStatus(voucher, newStatus)
            showToast(if (newStatus == "USED") "Marked voucher as USED" else "Marked voucher as ACTIVE")
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
