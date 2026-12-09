package com.example.meteolocal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.meteolocal.data.local.LocalidadFavorita

@Composable
fun FavoritosScreen(
    favoritos: List<LocalidadFavorita>,
    onActualizarFavorito: (LocalidadFavorita) -> Unit,
    onEliminarFavorito: (LocalidadFavorita) -> Unit,
    onConsultarFavorito: (LocalidadFavorita) -> Unit
) {
    // Estados temporales de la interfaz (edición y eliminación)
    var favoritoEnEdicion by remember {
        mutableStateOf<LocalidadFavorita?>(null)
    }

    var aliasEditado by remember {
        mutableStateOf("")
    }

    var favoritoPendienteBorrar by remember {
        mutableStateOf<LocalidadFavorita?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Favoritos",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        if (favoritos.isEmpty()) {
            Text("Todavía no tienes localidades favoritas.")
        } else {
            LazyColumn {
                items(favoritos) { localidad ->
                    FavoritoItem(
                        localidad = localidad,
                        onConsultarFavorito = onConsultarFavorito,
                        onEditar = { seleccionado ->
                            favoritoEnEdicion = seleccionado
                            aliasEditado = seleccionado.alias
                        },
                        onEliminar = { seleccionado ->
                            favoritoPendienteBorrar = seleccionado
                        }
                    )
                }
            }
        }
    }

    // Diálogo para editar el alias
    favoritoEnEdicion?.let { favorito ->
        AlertDialog(
            onDismissRequest = {
                favoritoEnEdicion = null
            },
            title = { Text("Editar favorito") },
            text = {
                OutlinedTextField(
                    value = aliasEditado,
                    onValueChange = { aliasEditado = it },
                    label = { Text("Alias") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onActualizarFavorito(
                        favorito.copy(alias = aliasEditado.trim())
                    )
                    favoritoEnEdicion = null
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    favoritoEnEdicion = null
                }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de confirmación antes de eliminar
    favoritoPendienteBorrar?.let { favorito ->
        AlertDialog(
            onDismissRequest = {
                favoritoPendienteBorrar = null
            },
            title = { Text("Eliminar favorito") },
            text = {
                Text(
                    "¿Deseas eliminar ${favorito.nombre} " +
                            "de tus favoritos?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onEliminarFavorito(favorito)
                    favoritoPendienteBorrar = null
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    favoritoPendienteBorrar = null
                }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun FavoritoItem(
    localidad: LocalidadFavorita,
    onConsultarFavorito: (LocalidadFavorita) -> Unit,
    onEditar: (LocalidadFavorita) -> Unit,
    onEliminar: (LocalidadFavorita) -> Unit
) {
    val titulo = if (localidad.alias.isBlank()) {
        localidad.nombre
    } else {
        localidad.alias
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "★ $titulo",
                style = MaterialTheme.typography.titleMedium
            )
            if (localidad.alias.isNotBlank()) {
                Text(text = localidad.nombre)
            }
            Text(
                text = "%.2f, %.2f".format(
                    localidad.latitud,
                    localidad.longitud
                )
            )
            Row {
                TextButton(onClick = {
                    onConsultarFavorito(localidad)
                }) { Text("Consultar") }
                TextButton(onClick = {
                    onEditar(localidad)
                }) { Text("Editar") }
                TextButton(onClick = {
                    onEliminar(localidad)
                }) { Text("Eliminar") }
            }
        }
    }
}
