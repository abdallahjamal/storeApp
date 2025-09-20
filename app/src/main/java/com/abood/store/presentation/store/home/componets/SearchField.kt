package com.abood.store.presentation.store.home.componets

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abood.store.R


@Composable
fun SearchField(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isClicked by interactionSource.collectIsPressedAsState()

    LaunchedEffect(isClicked) {
        if (isClicked) {
            onClick()
        }
    }

    OutlinedTextField(
        value = "",
        onValueChange = {},
        readOnly = true,
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        placeholder = { Text(stringResource(R.string.search)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        interactionSource = interactionSource,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedTextColor = MaterialTheme.colorScheme.onBackground,
            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onBackground
        )
    )
}


//@Composable
//fun SearchField(modifier: Modifier = Modifier) {
//    var query by remember { mutableStateOf("") }
//
//    OutlinedTextField(
//        value = query,
//        onValueChange = { query = it },
//        modifier = modifier
//            .fillMaxWidth()
//            .padding(16.dp),
//        placeholder = { Text("Search") },
//        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
//        shape = RoundedCornerShape(12.dp),
//        singleLine = true,
//        colors = OutlinedTextFieldDefaults.colors(
//            focusedBorderColor = MaterialTheme.colorScheme.primary,
//            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
//            cursorColor = MaterialTheme.colorScheme.primary,
//            focusedTextColor = MaterialTheme.colorScheme.onBackground,
//            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
//            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
//            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onBackground
//        )
//    )
//}
