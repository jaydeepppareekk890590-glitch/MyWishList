package com.example.mywishlist

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mywishlist.Data.Wish
import com.example.mywishlist.Data.WishDao
import com.example.mywishlist.Data.WishDataBase
import com.example.mywishlist.Data.WishRepository
import com.example.mywishlist.ui.theme.MyWishListTheme
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class WishFlowTest {
    @get:Rule val compose = createComposeRule()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private lateinit var database: WishDataBase
    private lateinit var repository: WishRepository
    private val store = ViewModelStore()
    private val dark = mutableStateOf(false)
    private lateinit var restoration: StateRestorationTester

    @Before fun prepare() {
        database = Room.inMemoryDatabaseBuilder(instrumentation.targetContext, WishDataBase::class.java).build()
        repository = WishRepository(database.WishDao())
    }

    @After fun close() {
        store.clear()
        database.close()
    }

    private fun launch(repository: WishRepository = this.repository): WishViewModel {
        val model = WishViewModel(repository)
        store.put("wish", model)
        restoration = StateRestorationTester(compose)
        restoration.setContent { MyWishListTheme(darkTheme = dark.value) { Navigation(viewModel = model) } }
        ready()
        return model
    }

    private fun ready() = compose.waitUntil(10_000) { compose.onAllNodesWithTag("add_wish").fetchSemanticsNodes().isNotEmpty() }
    private fun editor() = compose.waitUntil(10_000) { compose.onAllNodesWithTag("wish_title").fetchSemanticsNodes().isNotEmpty() }
    private fun title(value: String) = compose.onNodeWithTag("wish_title").performTextReplacement(value)
    private fun notes(value: String) = compose.onNodeWithTag("wish_description").performTextReplacement(value)
    private fun save() {
        hideKeyboard()
        compose.onNodeWithTag("save_wish").performScrollTo().performClick()
    }
    private fun hideKeyboard() { closeSoftKeyboard(); compose.waitForIdle(); SystemClock.sleep(250) }

    @Test fun wishlistFlowAndScreenshots() {
        launch()
        capture("empty")
        compose.onNodeWithTag("add_wish").performClick()
        editor()
        capture("add-wish")
        save()
        compose.onNodeWithText(instrumentation.targetContext.getString(R.string.title_error)).assertExists()
        capture("validation")
        title("Learn guitar")
        notes("Practice a new song each weekend.")
        save()
        ready()
        compose.onNodeWithTag("wish_Learn guitar").assertExists()
        val firstId = runBlocking { repository.getWishes().first().single().id }
        compose.onNodeWithTag("add_wish").performClick()
        editor()
        compose.onNodeWithTag("wish_title").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("")))
        compose.onNodeWithTag("wish_description").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("")))
        title("Visit the mountains")
        notes("Plan a weekend with family.")
        save()
        ready()
        capture("wishlist")
        compose.onNodeWithTag("wish_Learn guitar").performClick()
        editor()
        compose.onNodeWithTag("wish_title").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("Learn guitar")))
        compose.onNodeWithTag("wish_description").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("Practice a new song each weekend.")))
        title("Learn acoustic guitar")
        capture("edit-wish")
        restoration.emulateSavedInstanceStateRestore()
        editor()
        compose.onNodeWithTag("wish_title").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("Learn acoustic guitar")))
        compose.onNodeWithTag("wish_description").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("Practice a new song each weekend.")))
        save()
        ready()
        val edited = runBlocking { repository.getWishById(firstId) }
        assertEquals("Learn acoustic guitar", edited?.title)
        assertEquals(2, runBlocking { repository.getWishes().first().size })
        compose.onNodeWithTag("search").performTextReplacement("ACOUSTIC")
        hideKeyboard()
        capture("search")
        compose.onNodeWithTag("search").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("ACOUSTIC")))
        compose.onNodeWithTag("wish_Visit the mountains").assertIsNotDisplayed()
        compose.onNodeWithTag("search").performTextReplacement("no such wish")
        hideKeyboard()
        compose.onNodeWithText(instrumentation.targetContext.getString(R.string.no_results)).assertExists()
        capture("no-results")
        compose.onNodeWithTag("search").performTextClearance()
        hideKeyboard()
        compose.onNodeWithTag("delete_Visit the mountains").performClick()
        capture("delete-confirmation")
        compose.onNodeWithText(instrumentation.targetContext.getString(R.string.cancel)).performClick()
        compose.onNodeWithTag("wish_Visit the mountains").assertExists()
        compose.onNodeWithTag("delete_Visit the mountains").performClick()
        compose.onNodeWithTag("confirm_delete").performClick()
        compose.waitUntil(10_000) { runBlocking { repository.getWishes().first().size } == 1 }
        compose.onNodeWithTag("add_wish").performClick()
        editor()
        title("Unsaved draft")
        compose.onNodeWithContentDescription(instrumentation.targetContext.getString(R.string.back)).performClick()
        capture("discard-confirmation")
        compose.onNodeWithText(instrumentation.targetContext.getString(R.string.keep_editing)).performClick()
        compose.onNodeWithTag("wish_title").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("Unsaved draft")))
        compose.onNodeWithContentDescription(instrumentation.targetContext.getString(R.string.back)).performClick()
        compose.onNodeWithTag("confirm_discard").performClick()
        ready()
        assertEquals(1, runBlocking { repository.getWishes().first().size })
        compose.runOnIdle { dark.value = true }
        capture("dark-mode")
    }

    @Test fun failedSaveKeepsDraftAndStaysInEditor() {
        val failing = object : WishDao() {
            override suspend fun addAWish(wish: Wish): Long = throw IOException("Test write failure")
            override fun getAllWishes() = flowOf(emptyList<Wish>())
            override suspend fun updateAWish(wish: Wish): Int = throw IOException("Test write failure")
            override suspend fun deleteAWish(wish: Wish): Int = throw IOException("Test write failure")
            override suspend fun getAWishById(id: Long): Wish? = null
        }
        launch(WishRepository(failing))
        compose.onNodeWithTag("add_wish").performClick()
        editor()
        title("Keep this draft")
        save()
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("save_error").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("wish_title").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("Keep this draft")))
        compose.onNodeWithTag("save_wish").assertIsEnabled()
        capture("save-error")
    }

    private fun capture(name: String) {
        hideKeyboard()
        SystemClock.sleep(250)
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        assertNotNull(bitmap)
        val directory = File(instrumentation.targetContext.filesDir, "screenshots").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}
