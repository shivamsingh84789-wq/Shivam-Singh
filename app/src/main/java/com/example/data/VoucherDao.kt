package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VoucherDao {
    @Query("SELECT * FROM redeemed_vouchers ORDER BY timestamp DESC")
    fun getAllVouchers(): Flow<List<RedeemedVoucher>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucher(voucher: RedeemedVoucher)

    @Update
    suspend fun updateVoucher(voucher: RedeemedVoucher)

    @Query("DELETE FROM redeemed_vouchers WHERE id = :id")
    suspend fun deleteVoucher(id: Int)
}
