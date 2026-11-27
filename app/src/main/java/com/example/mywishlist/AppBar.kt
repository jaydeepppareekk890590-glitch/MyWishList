package com.example.mywishlist

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarView(title: String, canGoBack: Boolean = false, enabled: Boolean = true, onBackNavClicked: () -> Unit = {}) {
    TopAppBar(title = { Text(title) }, navigationIcon = {
        if (canGoBack) IconButton(onClick = onBackNavClicked, enabled = enabled) {
            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
        }
    })
}
