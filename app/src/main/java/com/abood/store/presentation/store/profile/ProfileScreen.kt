package com.abood.store.presentation.store.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.abood.store.R
import com.abood.store.ui.theme.StoreTheme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.abood.store.presentation.store.profile.componts.ProfileInfoSection


import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.rememberImagePainter
import com.abood.store.data.model.auth.UserData
import com.abood.store.presentation.navigation.Screen
import com.abood.store.presentation.store.profile.componts.ProfileDetailRow
import com.abood.store.utils.UiState
import kotlinx.coroutines.launch


@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    rootNavController: NavController
) {
    val profileUiState by viewModel.profileUiState.collectAsState()
    val actionMessage by viewModel.actionMessage.collectAsState()
    val isSavingProfile by viewModel.isSavingProfile.collectAsState()
    val isLoggingOut by viewModel.isLoggingOut.collectAsState()
    val isEditing = viewModel.isEditing

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val imagePickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { viewModel.setImageUri(it) }
        }

    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearActionMessage()
        }
    }


    LaunchedEffect(isLoggingOut) {
        if (isLoggingOut) {
            rootNavController.navigate(Screen.AppAuthNavigation.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }




    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {

            when (val state = profileUiState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is UiState.Success -> {
                    val userData = state.data

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {


                        Box(modifier = Modifier.size(130.dp)) {
                            Card(
                                modifier = Modifier.fillMaxSize(),
                                shape = CircleShape,
                                elevation = CardDefaults.cardElevation(4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                if (isEditing) {
                                    viewModel.editableImageUrl.let {
                                        Image(
                                            painter = rememberImagePainter(it),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                } else {
                                    AsyncImage(
                                        model = userData.profilePictureUrl ?: R.drawable.profile_icon,
                                        contentDescription = "Profile Picture",
                                        contentScale = ContentScale.Crop,
                                        placeholder = painterResource(id = R.drawable.profile_icon),
                                        error = painterResource(id = R.drawable.profile_icon),
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            if (isEditing) {
                                IconButton(
                                    onClick = { imagePickerLauncher.launch("image/*") },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(36.dp)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                        .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Face,
                                        contentDescription = "Change Profile Image",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (!isEditing) {
                            Text(
                                text = userData.username ?: "اسم المستخدم",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = userData.name ?: "الاسم الكامل",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            OutlinedTextField(
                                value = viewModel.editableUserName,
                                onValueChange = viewModel::onUsernameChange,
                                label = { Text(stringResource(R.string.username)) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = viewModel.editableName,
                                onValueChange = viewModel::onNameChange,
                                label = { Text(stringResource(R.string.name)) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        ProfileInfoSection(title = stringResource(R.string.info_connect)) {
                            ProfileDetailRow(
                                icon = { Icon(Icons.Default.Email, contentDescription = null) },
                                label = stringResource(R.string.email),
                                value = if (isEditing) viewModel.editableEmail else userData.email ?: "",
                                isEditable = isEditing,
                                onValueChange = viewModel::onEmailChange
                            )
                            ProfileDetailRow(
                                icon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                label =  stringResource(R.string.phone),
                                value = if (isEditing) viewModel.editablePhone else userData.phone ?: "",
                                isEditable = isEditing,
                                onValueChange = viewModel::onPhoneChange
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        ProfileInfoSection(title = stringResource(R.string.address)) {
                            ProfileDetailRow(
                                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                label =  stringResource(R.string.address),
                                value = if (isEditing) viewModel.editableAddress else userData.address ?: "",
                                isEditable = isEditing,
                                onValueChange = viewModel::onAddressChange
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        if (isEditing) {
                            Button(
                                onClick = { viewModel.uploadAndSaveProfileImage(context) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                enabled = !isSavingProfile
                            ) {
                                if (isSavingProfile) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(stringResource(R.string.save_edite), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }


                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 16.dp)
                    ) {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier
                                .size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            if (isEditing) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.save_edite)) },
                                    onClick = {
                                        showMenu = false
                                        viewModel.uploadAndSaveProfileImage(context)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.cancel_edite)) },
                                    onClick = {
                                        showMenu = false
                                        viewModel.toggleEditMode()
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.edite)) },
                                    onClick = {
                                        showMenu = false
                                        viewModel.toggleEditMode()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.logout)) },
                                    onClick = {
                                        showMenu = false
                                        showLogoutDialog = true
                                    }
                                )
                            }
                        }
                    }

                    if (showLogoutDialog) {
                        AlertDialog(
                            onDismissRequest = { showLogoutDialog = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    showLogoutDialog = false
                                    viewModel.logoutUser()
                                }) {
                                    Text(stringResource(R.string.confirm))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showLogoutDialog = false }) {
                                    Text(stringResource(R.string.cancel))
                                }
                            },
                            title = { Text(stringResource(R.string.confirm_title)) },
                            text = { Text(stringResource(R.string.confirm_desc)) }
                        )
                    }
                }

                is UiState.Error -> {
                    Text(
                        text = state.exception.message ?: "حدث خطأ",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                }
            }
        }
    }
}


