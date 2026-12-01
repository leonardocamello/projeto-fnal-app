package br.edu.ifpe.agroplay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.edu.ifpe.agroplay.R
import br.edu.ifpe.agroplay.ui.InventoryViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmEntryScreen(
    viewModel: InventoryViewModel,
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val uiState = viewModel.fazendaUiState

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_farm)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.fazenda,
                onValueChange = { viewModel.updateFazendaUiState(uiState.copy(fazenda = it)) },
                label = { Text(stringResource(R.string.farm_name)) },
                isError = uiState.fazendaErro != null,
                supportingText = { uiState.fazendaErro?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.proprietario,
                onValueChange = { viewModel.updateFazendaUiState(uiState.copy(proprietario = it)) },
                label = { Text(stringResource(R.string.owner_name)) },
                isError = uiState.proprietarioErro != null,
                supportingText = { uiState.proprietarioErro?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.localidade,
                onValueChange = { viewModel.updateFazendaUiState(uiState.copy(localidade = it)) },
                label = { Text(stringResource(R.string.location)) },
                isError = uiState.localidadeErro != null,
                supportingText = { uiState.localidadeErro?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    coroutineScope.launch {
                        if (viewModel.saveFazenda()) {
                            onShowSnackbar("Fazenda cadastrada com sucesso!")
                            navigateBack()
                        }
                    }
                },
                enabled = !uiState.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isSaving) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                else Text(stringResource(R.string.save))
            }
        }
    }
}
