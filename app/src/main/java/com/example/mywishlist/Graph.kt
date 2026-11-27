package com.example.mywishlist

import android.content.Context
import androidx.room.Room
import com.example.mywishlist.Data.WishDataBase
import com.example.mywishlist.Data.WishRepository

object Graph {
    private lateinit var database: WishDataBase
    val wishRepository: WishRepository by lazy { WishRepository(database.WishDao()) }

    fun provide(context: Context) {
        if (::database.isInitialized) return
        database = Room.databaseBuilder(context.applicationContext, WishDataBase::class.java, "wishlist.db").build()
    }
}
