package br.edu.ifpe.agroplay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.ifpe.agroplay.R
import br.edu.ifpe.agroplay.ui.InventoryViewModel
import br.edu.ifpe.agroplay.ui.FazendaUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: InventoryViewModel,
    onNavigateToFarmList: () -> Unit,
    onLoginSuccess: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val uiState = viewModel.fazendaUiState

    LaunchedEffect(Unit) {
        viewModel.resetFazendaUiState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_brand)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.enter_farm),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = uiState.proprietario,
                onValueChange = { viewModel.updateFazendaUiState(uiState.copy(proprietario = it)) },
                label = { Text(stringResource(R.string.label_owner)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving,
                isError = uiState.proprietarioErro != null,
                supportingText = { uiState.proprietarioErro?.let { Text(it) } }
            )

            OutlinedTextField(
                value = uiState.fazenda,
                onValueChange = { viewModel.updateFazendaUiState(uiState.copy(fazenda = it)) },
                label = { Text(stringResource(R.string.label_farm_name)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving,
                isError = uiState.fazendaErro != null,
                supportingText = { uiState.fazendaErro?.let { Text(it) } }
            )

            OutlinedTextField(
                value = uiState.localidade,
                onValueChange = { viewModel.updateFazendaUiState(uiState.copy(localidade = it)) },
                label = { Text(stringResource(R.string.label_location)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving,
                isError = uiState.localidadeErro != null,
                supportingText = { uiState.localidadeErro?.let { Text(it) } }
            )

            Button(
                onClick = {
                    coroutineScope.launch {
                        if (viewModel.saveFazenda()) {
                            onShowSnackbar(context.getString(R.string.farm_saved))
                            onLoginSuccess()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving,
                shape = MaterialTheme.shapes.small
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.enter))
                }
            }

            TextButton(
                onClick = onNavigateToFarmList,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving
            ) {
                Text(stringResource(R.string.see_logins))
            }
        }
    }
}
