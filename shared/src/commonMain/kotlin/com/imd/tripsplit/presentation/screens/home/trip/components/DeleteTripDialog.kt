package com.imd.tripsplit.presentation.screens.home.trip.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun DeleteTripDialog(
    tripTitle: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val cores = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Excluir viagem?",
                color = cores.onSurface,
            )
        },
        text = {
            Text(
                text = "Deseja excluir a viagem “$tripTitle”? Essa ação não pode ser desfeita.",
                color = cores.onSurfaceVariant,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = cores.errorContainer,
                        contentColor = cores.onErrorContainer,
                    ),
            ) {
                Text("Excluir viagem", color = cores.onErrorContainer)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = cores.onSurface)
            }
        },
        containerColor = cores.surface,
    )
}
