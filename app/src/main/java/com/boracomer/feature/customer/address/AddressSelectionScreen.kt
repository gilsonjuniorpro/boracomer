package com.boracomer.feature.customer.address

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boracomer.R
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress

@Composable
fun AddressSelectionRoute(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddressSelectionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AddressSelectionScreen(
        uiState = uiState,
        onSelectAddress = viewModel::onSelectAddress,
        onDraftStreetChange = viewModel::onDraftStreetChange,
        onDraftNumberChange = viewModel::onDraftNumberChange,
        onDraftNeighborhoodChange = viewModel::onDraftNeighborhoodChange,
        onDraftPostalCodeChange = viewModel::onDraftPostalCodeChange,
        onSaveManualAddress = viewModel::onSaveManualAddress,
        onContinue = onContinue,
        modifier = modifier,
    )
}

@Composable
fun AddressSelectionScreen(
    uiState: AddressSelectionUiState,
    onSelectAddress: (String) -> Unit,
    onDraftStreetChange: (String) -> Unit,
    onDraftNumberChange: (String) -> Unit,
    onDraftNeighborhoodChange: (String) -> Unit,
    onDraftPostalCodeChange: (String) -> Unit,
    onSaveManualAddress: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.customer_address_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.customer_address_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        when (uiState) {
            AddressSelectionUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is AddressSelectionUiState.Ready -> {
                uiState.addresses.forEach { address ->
                    AddressOption(
                        address = address,
                        selected = address.id.value == uiState.selectedAddressId,
                        onClick = { onSelectAddress(address.id.value) },
                    )
                }

                Text(
                    text = stringResource(R.string.customer_address_manual_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = uiState.draftStreet,
                    onValueChange = onDraftStreetChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.customer_address_street)) },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.draftNumber,
                        onValueChange = onDraftNumberChange,
                        modifier = Modifier.weight(1f),
                        label = { Text(text = stringResource(R.string.customer_address_number)) },
                    )
                    OutlinedTextField(
                        value = uiState.draftPostalCode,
                        onValueChange = onDraftPostalCodeChange,
                        modifier = Modifier.weight(1f),
                        label = { Text(text = stringResource(R.string.customer_address_postal_code)) },
                    )
                }
                OutlinedTextField(
                    value = uiState.draftNeighborhood,
                    onValueChange = onDraftNeighborhoodChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.customer_address_neighborhood)) },
                )
                Button(onClick = onSaveManualAddress, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.customer_address_save_manual))
                }

                when {
                    uiState.isCheckingCoverage -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                    uiState.coverageStatus is CoverageStatus.InCoverage -> {
                        val coverage = uiState.coverageStatus
                        Text(
                            text = stringResource(
                                R.string.customer_address_in_coverage,
                                coverage.areaName,
                                coverage.etaMinutesMin,
                                coverage.etaMinutesMax,
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                            Text(text = stringResource(R.string.customer_address_continue))
                        }
                    }
                    uiState.coverageStatus is CoverageStatus.OutOfCoverage -> {
                        Text(
                            text = stringResource(R.string.customer_address_out_of_coverage),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                uiState.errorMessage?.let { message ->
                    Text(text = message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun AddressOption(
    address: DeliveryAddress,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        FilterChip(
            selected = selected,
            onClick = onClick,
            label = { Text(text = address.label) },
        )
        Text(
            text = address.shortLine,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
    }
}
