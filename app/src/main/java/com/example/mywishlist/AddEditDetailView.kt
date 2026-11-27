package com.example.mywishlist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.mywishlist.Data.Wish
import kotlinx.coroutines.CancellationException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDetailView(id: Long, viewModel: WishViewModel, navController: NavHostController) {
    var title by rememberSaveable(id) { mutableStateOf("") }
    var description by rememberSaveable(id) { mutableStateOf("") }
    var originalTitle by rememberSaveable(id) { mutableStateOf("") }
    var originalDescription by rememberSaveable(id) { mutableStateOf("") }
    var loaded by rememberSaveable(id) { mutableStateOf(false) }
    var loadFailed by remember { mutableStateOf(false) }
    var missing by remember { mutableStateOf(false) }
    var attempt by remember { mutableStateOf(0) }
    var submitted by rememberSaveable(id) { mutableStateOf(false) }
    var discard by rememberSaveable(id) { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val dirty = title != originalTitle || description != originalDescription
    val busy = viewModel.saving || viewModel.wishSaved
    val titleInvalid = !WishRules.validTitle(title)
    val descriptionInvalid = !WishRules.validDescription(description)

    LaunchedEffect(id, attempt) {
        if (!loaded) {
            loadFailed = false
            missing = false
            try {
                val wish = if (id == 0L) Wish() else viewModel.getWishById(id)
                if (wish == null) missing = true else {
                    title = wish.title
                    description = wish.description
                    originalTitle = title
                    originalDescription = description
                    loaded = true
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { loadFailed = true }
        }
    }

    LaunchedEffect(viewModel.wishSaved) {
        if (viewModel.wishSaved) {
            viewModel.acknowledgeSave()
            navController.navigateUp()
        }
    }

    fun leave() {
        if (busy) return
        if (dirty) discard = true else { viewModel.clearError(); navController.navigateUp() }
    }
    BackHandler { leave() }

    Scaffold(topBar = {
        AppBarView(stringResource(if (id == 0L) R.string.add_wish else R.string.edit_wish), canGoBack = true, enabled = !busy) { leave() }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
            when {
                loadFailed -> {
                    Text(stringResource(R.string.load_error), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { attempt++ }) { Text(stringResource(R.string.retry)) }
                }
                missing -> Text(stringResource(R.string.not_found), color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("not_found"))
                !loaded -> CircularProgressIndicator()
                else -> {
                    OutlinedTextField(value = title, onValueChange = { if (it.length <= WishRules.MAX_TITLE || it.length < title.length) title = it },
                        label = { Text(stringResource(R.string.title)) }, singleLine = true, enabled = !busy,
                        isError = submitted && titleInvalid,
                        supportingText = { if (submitted && titleInvalid) Text(stringResource(R.string.title_error)) },
                        shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth().testTag("wish_title"))
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = description,
                        onValueChange = { if (it.length <= WishRules.MAX_DESCRIPTION || it.length < description.length) description = it },
                        label = { Text(stringResource(R.string.description)) }, minLines = 6, maxLines = 12, enabled = !busy,
                        isError = submitted && descriptionInvalid,
                        supportingText = { if (submitted && descriptionInvalid) Text(stringResource(R.string.description_error)) },
                        shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth().testTag("wish_description"))
                    if (viewModel.actionFailed) Text(stringResource(R.string.save_error), color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 12.dp).testTag("save_error"))
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = {
                        submitted = true
                        if (!titleInvalid && !descriptionInvalid) {
                            focus.clearFocus()
                            viewModel.saveWish(Wish(id = id, title = title, description = description))
                        }
                    }, enabled = !busy, modifier = Modifier.fillMaxWidth().height(56.dp).testTag("save_wish")) {
                        Text(stringResource(if (busy) R.string.saving else R.string.save_wish))
                    }
                }
            }
        }
    }
    if (discard) AlertDialog(onDismissRequest = { discard = false }, title = { Text(stringResource(R.string.discard_title)) },
        text = { Text(stringResource(R.string.discard_message)) },
        confirmButton = { TextButton(onClick = { discard = false; viewModel.clearError(); navController.navigateUp() }, modifier = Modifier.testTag("confirm_discard")) {
            Text(stringResource(R.string.discard))
        } }, dismissButton = { TextButton(onClick = { discard = false }) { Text(stringResource(R.string.keep_editing)) } })
}
