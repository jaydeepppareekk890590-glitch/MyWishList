package com.example.mywishlist

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mywishlist.Data.Wish
import com.example.mywishlist.Data.WishDataBase
import com.example.mywishlist.Data.WishRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class WishRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun crudValidationAndStableIds() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, WishDataBase::class.java).build()
        try {
            val repository = WishRepository(database.WishDao())
            repository.saveWish(Wish(title = "  Learn   guitar  ", description = " Weekend practice "))
            repository.saveWish(Wish(title = "Visit the mountains"))
            val first = repository.getWishes().first()
            assertEquals(2, first.size)
            assertTrue(first[0].id > first[1].id)
            val wish = first.first { it.title == "Learn guitar" }
            assertEquals("Weekend practice", wish.description)
            repository.saveWish(wish.copy(title = "Learn acoustic guitar"))
            assertEquals(wish.id, repository.getWishById(wish.id)?.id)
            assertEquals("Learn acoustic guitar", repository.getWishById(wish.id)?.title)
            repository.deleteWish(first[0])
            assertNull(repository.getWishById(first[0].id))
            repository.saveWish(Wish(title = "Read more"))
            val ids = repository.getWishes().first().map { it.id }
            assertEquals(ids.size, ids.distinct().size)
            assertFalse(first[0].id in ids)
            try { repository.saveWish(Wish(title = " ")); fail("Blank title must be rejected") } catch (_: IllegalArgumentException) { }
            try { repository.saveWish(Wish(title = "A".repeat(81))); fail("Long title must be rejected") } catch (_: IllegalArgumentException) { }
            try { repository.saveWish(Wish(title = "Title", description = "A".repeat(2001))); fail("Long notes must be rejected") } catch (_: IllegalArgumentException) { }
            try { repository.saveWish(Wish(id = 99999, title = "Missing")); fail("Missing edit must not insert") } catch (_: IllegalStateException) { }
            assertEquals(2, repository.getWishes().first().size)
        } finally { database.close() }
    }

    @Test fun opensOriginalVersionOneAndKeepsDataAfterReopen() = runBlocking {
        val name = "wishlist-compat-${UUID.randomUUID()}.db"
        val path = context.getDatabasePath(name)
        path.parentFile?.mkdirs()
        var database: WishDataBase? = null
        try {
            SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
                old.execSQL("CREATE TABLE wish_table (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, wish_title TEXT NOT NULL, wish_description TEXT NOT NULL)")
                old.execSQL("INSERT INTO wish_table (id, wish_title, wish_description) VALUES (?, ?, ?)", arrayOf(42, "Original wish", "Existing notes"))
                old.version = 1
            }
            database = Room.databaseBuilder(context, WishDataBase::class.java, name).build()
            var repository = WishRepository(database.WishDao())
            assertEquals("Original wish", repository.getWishById(42)?.title)
            repository.saveWish(repository.getWishById(42)!!.copy(title = "Updated original wish"))
            database.close()
            database = Room.databaseBuilder(context, WishDataBase::class.java, name).build()
            repository = WishRepository(database.WishDao())
            assertEquals("Updated original wish", repository.getWishById(42)?.title)
            assertEquals("Existing notes", repository.getWishById(42)?.description)
        } finally { database?.close(); context.deleteDatabase(name) }
    }
}
