package com.nikigiri00058.stylevault.ui.screen

import android.graphics.Bitmap
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nikigiri00058.stylevault.BuildConfig
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.nikigiri00058.stylevault.model.Pakaian
import com.nikigiri00058.stylevault.model.User
import com.nikigiri00058.stylevault.network.PakaianApi
import com.nikigiri00058.stylevault.network.UserDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.nikigiri00058.stylevault.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context   = LocalContext.current
    val dataStore = UserDataStore(context)
    val user by dataStore.userFlow.collectAsState(User())
    val viewModel : MainViewModel = viewModel()
    val errorMessage by viewModel.errorMessage


    var showProfilDialog  by remember { mutableStateOf(false) }
    var showPakaianDialog by remember { mutableStateOf(false) }

    var bitmap: Bitmap? by remember { mutableStateOf(null) }

    val launcher = rememberLauncherForActivityResult(CropImageContract()) {
        bitmap = getCroppedImage(context.contentResolver, it)
        if (bitmap != null) showPakaianDialog = true
    }
    if (errorMessage != null) {
        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
        viewModel.clearMessage()
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = Color(0xFF518F8E),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = {
                        if (user.email.isEmpty()) {
                            CoroutineScope(Dispatchers.IO).launch {
                                signIn(context, dataStore)
                            }
                        } else {
                            showProfilDialog = true
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = stringResource(R.string.profil)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val options = CropImageContractOptions(
                    null, CropImageOptions(
                        imageSourceIncludeGallery = false,
                        imageSourceIncludeCamera = true,
                        fixAspectRatio = true
                    )
                )
                launcher.launch(options)
            }) {
                Icon(Icons.Default.Add, stringResource(R.string.tambah_pakaian))
            }
        }
    ) { innerPadding ->
        ScreenContent(
            viewModel = viewModel,
            userId    = user.email,
            modifier  = Modifier.padding(innerPadding)
        )
        if (showProfilDialog) {
            ProfilDialog(
                user             = user,
                onDismissRequest = { showProfilDialog = false },
                onConfirmation   = {
                    CoroutineScope(Dispatchers.IO).launch {
                        signOut(context, dataStore)
                    }
                    showProfilDialog = false
                }
            )
        }
        if (showPakaianDialog) {
            PakaianDialog(
                bitmap  = bitmap,
                onDismissRequest = { showPakaianDialog = false },
                onConfirmation   = { nama, kategori ->
                    viewModel.saveData(user.email, nama, kategori, bitmap!!)
                    showPakaianDialog = false
                }
            )
        }
    }
}
@Composable
fun ScreenContent(
    viewModel: MainViewModel,
    userId   : String,
    modifier : Modifier = Modifier
) {
    val data   by viewModel.data
    val status by viewModel.status.collectAsState()

    LaunchedEffect(userId) {
        viewModel.retrieveData(userId)
    }

    when (status) {
        PakaianApi.ApiStatus.LOADING -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment  = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        PakaianApi.ApiStatus.SUCCESS -> {
            if (data.isEmpty()) {
                Column(
                    modifier = modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.belum_ada_pakaian))
                }
            } else {
                LazyVerticalGrid(
                    modifier = modifier.fillMaxSize().padding(4.dp),
                    columns= GridCells.Fixed(2),
                    contentPadding  = PaddingValues(bottom = 80.dp)
                ) {
                    items(data) { pakaian ->
                        ListItem(
                            pakaian  = pakaian,
                            userId   = userId,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
        PakaianApi.ApiStatus.FAILED -> {
            Column(
                modifier = modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.error))
                Button(
                    onClick  = { viewModel.retrieveData(userId) },
                    modifier = Modifier.padding(top = 16.dp),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp)
                ) {
                    Text(stringResource(R.string.coba_lagi))
                }
            }
        }
    }
}
@Composable
fun ListItem(
    pakaian  : Pakaian,
    userId   : String,
    viewModel: MainViewModel
) {
    var showEditDialog   by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.padding(4.dp)) {
        Card(shape = RoundedCornerShape(8.dp)) {
            Box {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(PakaianApi.getImageUrl(pakaian.imageId))
                        .crossfade(true)
                        .build(),
                    contentDescription = pakaian.nama,
                    contentScale  = ContentScale.Crop,
                    placeholder  = painterResource(R.drawable.loading_img),
                    error  = painterResource(R.drawable.outline_broken_image_24),
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = pakaian.nama,     style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(text = pakaian.kategori, style = MaterialTheme.typography.bodySmall)
                }
                if (pakaian.userId == userId) {
                    Row(
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                    ) {
                        SmallFloatingActionButton(
                            onClick = { showEditDialog = true },
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Icon(Icons.Default.Edit, stringResource(R.string.edit))
                        }
                        Spacer(Modifier.width(4.dp))
                        SmallFloatingActionButton(
                            onClick = { showDeleteDialog = true },
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Icon(Icons.Default.Delete, stringResource(R.string.hapus))
                        }
                    }
                }
            }
        }
    }
    if (showEditDialog) {
        EditDialog(
            pakaian  = pakaian,
            onDismissRequest = { showEditDialog = false },
            onConfirmation = { namaBaru, kategoriBaru ->
                viewModel.updateData(userId, pakaian.id, namaBaru, kategoriBaru)
                showEditDialog = false
            }
        )
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title  = { Text(stringResource(R.string.hapus)) },
            text   = { Text(stringResource(R.string.konfirmasi_hapus, pakaian.nama)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteData(userId, pakaian.id)
                    showDeleteDialog = false
                }) { Text(stringResource(R.string.ya_hapus), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.batal))
                }
            }
        )
    }
}
private suspend fun signIn(context: android.content.Context, dataStore: UserDataStore) {
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(BuildConfig.API_KEY)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    try {
        val credentialManager = CredentialManager.create(context)
        val result  = credentialManager.getCredential(context, request)
        handleSignIn(result, dataStore)
    } catch (e: GetCredentialException) {
        android.util.Log.e("SIGN-IN", "Error: ${e.errorMessage}")
    }
}
private suspend fun handleSignIn(
    result : GetCredentialResponse,
    dataStore: UserDataStore
) {
    val credential = result.credential
    if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        try {
            val googleId = GoogleIdTokenCredential.createFrom(credential.data)
            val nama     = googleId.displayName ?: ""
            val email    = googleId.id
            val photoUrl = googleId.profilePictureUri.toString()
            dataStore.saveData(User(nama, email, photoUrl))
        } catch (e: GoogleIdTokenParsingException) {
            android.util.Log.e("SIGN-IN", "Error: ${e.message}")
        }
    }
}

private suspend fun signOut(context: android.content.Context, dataStore: UserDataStore) {
    try {
        val credentialManager = CredentialManager.create(context)
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
        dataStore.saveData(User())  // reset ke User kosong
    } catch (e: ClearCredentialException) {
        android.util.Log.e("SIGN-IN", "Error: ${e.errorMessage}")
    }
}
private fun getCroppedImage(
    resolver: android.content.ContentResolver,
    result  : CropImageView.CropResult
): Bitmap? {
    if (!result.isSuccessful) {
        android.util.Log.e("IMAGE", "Error: ${result.error}")
        return null
    }
    val uri = result.uriContent ?: return null
    return if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        @Suppress("DEPRECATION")
        android.provider.MediaStore.Images.Media.getBitmap(resolver, uri)
    } else {
        val source = android.graphics.ImageDecoder.createSource(resolver, uri)
        android.graphics.ImageDecoder.decodeBitmap(source)
    }
}




