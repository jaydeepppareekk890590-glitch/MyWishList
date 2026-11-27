package com.example.mywishlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mywishlist.Data.Wish

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView(navController: NavController, viewModel: WishViewModel) {
    val state by viewModel.state.collectAsState()
    var search by rememberSaveable { mutableStateOf("") }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val deleting = state.wishes.firstOrNull { it.id == deletingId }
    val filtered = state.wishes.filter { it.title.contains(search.trim(), true) || it.description.contains(search.trim(), true) }

    Scaffold(floatingActionButton = {
        if (!state.loading && !state.failed) ExtendedFloatingActionButton(
            onClick = { viewModel.clearError(); navController.navigate(Screen.addScreen.route + "/0") },
            icon = { Icon(Icons.Default.Add, null) }, text = { Text(stringResource(R.string.add_wish)) },
            modifier = Modifier.testTag("add_wish"))
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp).widthIn(max = 720.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Icon(Icons.Default.FavoriteBorder, null, tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(16.dp).size(28.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    if (!state.loading && !state.failed) Text(pluralStringResource(R.plurals.wish_count, state.wishes.size, state.wishes.size),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (state.loading) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else if (state.failed) {
                Text(stringResource(R.string.load_error), color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("list_error"))
                TextButton(onClick = viewModel::reload) { Text(stringResource(R.string.retry)) }
            } else {
                if (state.wishes.isNotEmpty() || search.isNotEmpty()) OutlinedTextField(value = search,
                    onValueChange = { if (it.length <= 100) search = it }, label = { Text(stringResource(R.string.search)) },
                    leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp).testTag("search"))
                if (viewModel.actionFailed) Text(stringResource(R.string.save_error), color = MaterialTheme.colorScheme.error)
                if (filtered.isEmpty()) Box(Modifier.fillMaxSize().padding(bottom = 100.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.testTag("empty_state")) {
                        Icon(Icons.Default.FavoriteBorder, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(52.dp))
                        Spacer(Modifier.height(16.dp))
                        Text(stringResource(if (search.isBlank()) R.string.empty_title else R.string.no_results), style = MaterialTheme.typography.titleLarge)
                    }
                } else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 104.dp), modifier = Modifier.testTag("wish_list")) {
                    items(filtered, key = { it.id }) { wish ->
                        WishItem(wish, enabled = !viewModel.saving,
                            onDelete = { viewModel.clearError(); deletingId = wish.id },
                            onClick = { viewModel.clearError(); navController.navigate(Screen.addScreen.route + "/${wish.id}") })
                    }
                }
            }
        }
    }
    if (deleting != null) AlertDialog(onDismissRequest = { if (!viewModel.saving) { deletingId = null; viewModel.clearError() } },
        title = { Text(stringResource(R.string.delete_title)) },
        text = { Column { Text(stringResource(R.string.delete_message, deleting.title)); if (viewModel.actionFailed) Text(stringResource(R.string.save_error), color = MaterialTheme.colorScheme.error) } },
        confirmButton = { TextButton(onClick = { viewModel.deleteWish(deleting) { deletingId = null } }, enabled = !viewModel.saving,
            modifier = Modifier.testTag("confirm_delete")) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = { deletingId = null; viewModel.clearError() }, enabled = !viewModel.saving) { Text(stringResource(R.string.cancel)) } })
}

@Composable
fun WishItem(wish: Wish, enabled: Boolean, onDelete: () -> Unit, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).testTag("wish_${wish.title}")) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(wish.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (wish.description.isNotBlank()) Text(wish.description, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp))
            }
            IconButton(onClick = onDelete, enabled = enabled, modifier = Modifier.testTag("delete_${wish.title}")) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_named, wish.title), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
