package br.edu.ifpe.agroplay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import br.edu.ifpe.agroplay.R
import br.edu.ifpe.agroplay.ui.InventoryViewModel
import br.edu.ifpe.agroplay.ui.UiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemEditScreen(
    itemId: Int,
    viewModel: InventoryViewModel,
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val uiState by viewModel.inventoryUiState.collectAsState()
    val item = (uiState as? UiState.Sucesso<List<br.edu.ifpe.agroplay.data.local.ItemEstoque>>)?.data?.find { it.id == itemId }
    
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Carrega o item no ViewModel ao abrir a tela
    LaunchedEffect(item) {
        item?.let { viewModel.loadItem(it) }
    }

    if (uiState is UiState.Carregando) {
        LoadingState()
    } else if (item == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.item_not_found)) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateUp) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.item_not_found))
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = navigateBack) {
                        Text(stringResource(R.string.back))
                    }
                }
            }
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(item.nome) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateUp) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    },
                    actions = {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )
            }
            ) { innerPadding ->
                val itemUiState = viewModel.itemUiState
                Column(
                    modifier = modifier
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ItemInputForm(
                        itemUiState = itemUiState,
                        onValueChange = viewModel::updateUiState,
                        enabled = !itemUiState.isSaving,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                if (viewModel.updateItem()) {
                                    onShowSnackbar(context.getString(R.string.item_updated))
                                    navigateBack()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !itemUiState.isSaving,
                        shape = MaterialTheme.shapes.small
                    ) {
                        if (itemUiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(stringResource(R.string.save))
                        }
                    }
                    
                    OutlinedButton(
                        onClick = navigateBack,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !itemUiState.isSaving,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            }
    }

    if (showDeleteDialog && item != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_confirm_title, item.nome)) },
            text = { Text(stringResource(R.string.delete_confirm_text)) },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        coroutineScope.launch {
                            if (viewModel.deleteItem()) {
                                onShowSnackbar(context.getString(R.string.item_deleted))
                                navigateBack()
                            } else {
                                onShowSnackbar(context.getString(R.string.error_deleting_item))
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.delete))
                }
            }
        )
    }
}
