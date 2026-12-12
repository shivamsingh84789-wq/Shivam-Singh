package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

data class ShopItem(
    val id: String,
    val title: String,
    val category: String, // GOOGLE_PLAY, STEAM, AMAZON
    val coinCost: Int,
    val displayValue: String,
    val description: String,
    val isPopular: Boolean = false
)

class RewardsRepository(private val db: AppDatabase) {
    val userStats: Flow<UserStats?> = db.userStatsDao().getUserStats()
    val transactions: Flow<List<TransactionRecord>> = db.transactionDao().getAllTransactions()
    val vouchers: Flow<List<RedeemedVoucher>> = db.voucherDao().getAllVouchers()

    val availableShopItems = listOf(
        ShopItem("gp_5", "₹5 Google Play Code", "GOOGLE_PLAY", 500, "₹5", "Instant digital recharge code for ₹5 Google Play balance.", isPopular = true),
        ShopItem("gp_10", "₹10 Google Play Code", "GOOGLE_PLAY", 1000, "₹10", "Redeem for games, apps, movies, and in-app purchases.", isPopular = true),
        ShopItem("gp_25", "₹25 Google Play Code", "GOOGLE_PLAY", 2500, "₹25", "Higher value ₹25 Google Play gift card code."),
        ShopItem("gp_50", "₹50 Google Play Code", "GOOGLE_PLAY", 5000, "₹50", "₹50 Google Play balance top-up voucher."),
        ShopItem("gp_100", "₹100 Google Play Code", "GOOGLE_PLAY", 10000, "₹100", "Ultimate ₹100 Google Play balance top-up voucher."),
        ShopItem("st_50", "₹50 Steam Wallet Card", "STEAM", 5000, "₹50", "Top-up Steam Wallet balance for PC games."),
        ShopItem("amz_50", "₹50 Amazon Gift Card", "AMAZON", 5000, "₹50", "Redeemable on Amazon for online shopping.")
    )

    suspend fun ensureUserStatsInitialized(): UserStats {
        val current = db.userStatsDao().getUserStats().first()
        if (current == null) {
            val initial = UserStats()
            db.userStatsDao().insertUserStats(initial)
            db.transactionDao().insertTransaction(
                TransactionRecord(
                    title = "Welcome Bonus",
                    coinsChange = 250,
                    type = "EARNED",
                    source = "Starter Reward"
                )
            )
            return initial
        }
        return current
    }

    suspend fun addCoins(amount: Int, sourceTitle: String): Boolean {
        val current = ensureUserStatsInitialized()
        val updated = current.copy(
            coinBalance = current.coinBalance + amount,
            totalCoinsEarned = current.totalCoinsEarned + amount
        )
        db.userStatsDao().updateUserStats(updated)
        db.transactionDao().insertTransaction(
            TransactionRecord(
                title = sourceTitle,
                coinsChange = amount,
                type = "EARNED",
                source = sourceTitle
            )
        )
        return true
    }

    suspend fun claimDailyStreak(): Pair<Boolean, Int> {
        val current = ensureUserStatsInitialized()
        val bonus = when (current.currentStreak % 7) {
            1 -> 50
            2 -> 70
            3 -> 100
            4 -> 120
            5 -> 150
            6 -> 200
            0 -> 300
            else -> 50
        }
        val nextStreak = if (current.currentStreak >= 7) 1 else current.currentStreak + 1
        val updated = current.copy(
            coinBalance = current.coinBalance + bonus,
            totalCoinsEarned = current.totalCoinsEarned + bonus,
            currentStreak = nextStreak,
            lastCheckInTimestamp = System.currentTimeMillis()
        )
        db.userStatsDao().updateUserStats(updated)
        db.transactionDao().insertTransaction(
            TransactionRecord(
                title = "Daily Streak Check-in (Day ${current.currentStreak})",
                coinsChange = bonus,
                type = "EARNED",
                source = "Daily Bonus"
            )
        )
        return Pair(true, bonus)
    }

    suspend fun recordSpinResult(coinsWon: Int): UserStats {
        val current = ensureUserStatsInitialized()
        val updated = current.copy(
            coinBalance = current.coinBalance + coinsWon,
            totalCoinsEarned = current.totalCoinsEarned + coinsWon,
            spinsCount = current.spinsCount + 1
        )
        db.userStatsDao().updateUserStats(updated)
        db.transactionDao().insertTransaction(
            TransactionRecord(
                title = "Lucky Wheel Spin",
                coinsChange = coinsWon,
                type = "EARNED",
                source = "Spin Wheel"
            )
        )
        return updated
    }

    suspend fun recordQuizCompletion(coinsWon: Int, correctAnswersCount: Int): UserStats {
        val current = ensureUserStatsInitialized()
        val updated = current.copy(
            coinBalance = current.coinBalance + coinsWon,
            totalCoinsEarned = current.totalCoinsEarned + coinsWon,
            quizesCompleted = current.quizesCompleted + 1
        )
        db.userStatsDao().updateUserStats(updated)
        db.transactionDao().insertTransaction(
            TransactionRecord(
                title = "Quiz Challenge ($correctAnswersCount Correct)",
                coinsChange = coinsWon,
                type = "EARNED",
                source = "Trivia Quiz"
            )
        )
        return updated
    }

    suspend fun recordScratchResult(coinsWon: Int): UserStats {
        val current = ensureUserStatsInitialized()
        val updated = current.copy(
            coinBalance = current.coinBalance + coinsWon,
            totalCoinsEarned = current.totalCoinsEarned + coinsWon,
            cardsScratchedCount = current.cardsScratchedCount + 1
        )
        db.userStatsDao().updateUserStats(updated)
        db.transactionDao().insertTransaction(
            TransactionRecord(
                title = "Scratch Card Prize",
                coinsChange = coinsWon,
                type = "EARNED",
                source = "Scratch Card"
            )
        )
        return updated
    }

    suspend fun redeemShopItem(item: ShopItem): Result<RedeemedVoucher> {
        val current = ensureUserStatsInitialized()
        if (current.coinBalance < item.coinCost) {
            return Result.failure(Exception("Not enough coins! You need ${item.coinCost - current.coinBalance} more coins."))
        }

        val code = generateCodeForCategory(item.category)

        val updatedStats = current.copy(
            coinBalance = current.coinBalance - item.coinCost,
            totalCoinsSpent = current.totalCoinsSpent + item.coinCost
        )
        db.userStatsDao().updateUserStats(updatedStats)

        db.transactionDao().insertTransaction(
            TransactionRecord(
                title = "Redeemed: ${item.title}",
                coinsChange = -item.coinCost,
                type = "REDEEMED",
                source = "Shop Redemption"
            )
        )

        val voucher = RedeemedVoucher(
            title = item.title,
            category = item.category,
            code = code,
            coinsSpent = item.coinCost,
            status = "ACTIVE"
        )
        db.voucherDao().insertVoucher(voucher)

        return Result.success(voucher)
    }

    suspend fun markVoucherStatus(voucher: RedeemedVoucher, newStatus: String) {
        db.voucherDao().updateVoucher(voucher.copy(status = newStatus))
    }

    private fun generateCodeForCategory(category: String): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        fun randomSegment(length: Int) = (1..length)
            .map { chars[Random.nextInt(chars.length)] }
            .joinToString("")

        return when (category) {
            "GOOGLE_PLAY" -> "GPLAY-${randomSegment(4)}-${randomSegment(4)}-${randomSegment(4)}"
            "STEAM" -> "STEAM-${randomSegment(5)}-${randomSegment(5)}"
            "AMAZON" -> "AMZN-${randomSegment(4)}-${randomSegment(6)}"
            else -> "CODE-${randomSegment(4)}-${randomSegment(4)}"
        }
    }
}
