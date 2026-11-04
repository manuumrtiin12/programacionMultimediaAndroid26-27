
package com.example.meteolocal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ConsultaScreen(
    localidad: String,
    mensaje: String,
    mensajeUbicacion: String,
    onLocalidadChange: (String) -> Unit,
    onConsultar: () -> Unit,
    onSolicitarLimpiar: () -> Unit,
    onUsarUbicacion: () -> Unit,

    // NUEVOS PARÁMETROS DE METEOLOCAL 0.5
    resultadoRed: String,
    onProbarConexion: () -> Unit
) {

    // Estados propios de esta pantalla
    var unidad by remember {
        mutableStateOf("°C")
    }

    var menuAbierto by remember {
        mutableStateOf(false)
    }

    var mostrarAcercaDe by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "MeteoLocal",
            style = MaterialTheme.typography.headlineMedium
        )

        // Menú Más
        Box {
            TextButton(
                onClick = {
                    menuAbierto = true
                }
            ) {
                Text("Más")
            }

            DropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = {
                    menuAbierto = false
                }
            ) {
                DropdownMenuItem(
                    text = {
                        Text("Acerca de MeteoLocal")
                    },
                    onClick = {
                        menuAbierto = false
                        mostrarAcercaDe = true
                    }
                )
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = "Consulta el tiempo de cualquier localidad"
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        // Campo de localidad
        OutlinedTextField(
            value = localidad,
            onValueChange = { nuevoValor: String ->
                onLocalidadChange(nuevoValor)
            },
            label = {
                Text("Localidad")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // Selección de unidad
        Text(
            text = "Unidad de temperatura"
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = unidad == "°C",
                onClick = {
                    unidad = "°C"
                }
            )

            Text("°C")

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            RadioButton(
                selected = unidad == "°F",
                onClick = {
                    unidad = "°F"
                }
            )

            Text("°F")
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // Botones anteriores: Consultar y Limpiar
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onConsultar
            ) {
                Text("Consultar")
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Button(
                onClick = onSolicitarLimpiar
            ) {
                Text("Limpiar")
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // Botón anterior: Usar mi ubicación
        Button(
            onClick = onUsarUbicacion
        ) {
            Text("Usar mi ubicación")
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // Mensaje del permiso de ubicación
        Text(
            text = mensajeUbicacion
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // NUEVO BOTÓN DE METEOLOCAL 0.5
        Button(
            onClick = onProbarConexion
        ) {
            Text("Probar conexión (Sevilla)")
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // NUEVO RESULTADO DE OPEN-METEO
        Text(
            text = resultadoRed
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        // Resultado de la consulta manual anterior
        Text(
            text = mensaje
        )
    }

    // Diálogo informativo
    if (mostrarAcercaDe) {
        AlertDialog(
            onDismissRequest = {
                mostrarAcercaDe = false
            },
            title = {
                Text("MeteoLocal")
            },
            text = {
                Text(
                    "Aplicación desarrollada durante " +
                            "la Unidad 2 de PMDM."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarAcercaDe = false
                    }
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
}
