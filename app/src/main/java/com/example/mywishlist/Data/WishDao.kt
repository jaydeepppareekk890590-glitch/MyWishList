package com.example.mywishlist.Data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class WishDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun addAWish(wish: Wish): Long

    @Query("SELECT * FROM wish_table ORDER BY id DESC")
    abstract fun getAllWishes(): Flow<List<Wish>>

    @Update
    abstract suspend fun updateAWish(wish: Wish): Int

    @Delete
    abstract suspend fun deleteAWish(wish: Wish): Int

    @Query("SELECT * FROM wish_table WHERE id = :id")
    abstract suspend fun getAWishById(id: Long): Wish?
}
