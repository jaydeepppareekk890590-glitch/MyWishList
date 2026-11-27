package com.example.mywishlist.Data

import com.example.mywishlist.WishRules

class WishRepository(private val wishDao: WishDao) {
    fun getWishes() = wishDao.getAllWishes()
    suspend fun getWishById(id: Long) = wishDao.getAWishById(id)

    suspend fun saveWish(wish: Wish) {
        require(wish.id >= 0 && WishRules.validTitle(wish.title) && WishRules.validDescription(wish.description))
        val clean = wish.copy(title = WishRules.cleanTitle(wish.title), description = wish.description.trim())
        if (clean.id == 0L) wishDao.addAWish(clean) else check(wishDao.updateAWish(clean) == 1)
    }

    suspend fun deleteWish(wish: Wish) {
        require(wish.id > 0)
        check(wishDao.deleteAWish(wish) == 1)
    }
}
