
package com.example.meteolocal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.meteolocal.network.ResultadoMeteo

// Convierte de Celsius a la unidad elegida ("C" o "F")
fun convertirTemperatura(
    celsius: Double,
    unidad: String
): Double {
    return if (unidad == "F") {
        celsius * 9.0 / 5.0 + 32.0
    } else {
        celsius
    }
}

@Composable
fun ConsultaScreen(
    localidad: String,
    mensaje: String,
    mensajeUbicacion: String,
    onLocalidadChange: (String) -> Unit,
    onConsultar: () -> Unit,
    onSolicitarLimpiar: () -> Unit,
    onUsarUbicacion: () -> Unit,
    cargando: Boolean,
    error: String?,
    resultado: ResultadoMeteo?,
    unidadTemperatura: String,
    onAgregarFavorito: () -> Unit
) {

    var menuAbierto by remember {
        mutableStateOf(false)
    }

    var mostrarAcercaDe by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "MeteoLocal",
            style = MaterialTheme.typography.headlineMedium
        )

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

        Spacer(modifier = Modifier.height(16.dp))

        Text("Consulta el tiempo de cualquier localidad")

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = localidad,
            onValueChange = onLocalidadChange,
            label = {
                Text("Localidad")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Button(
                onClick = onConsultar,
                enabled = !cargando
            ) {
                Text("Consultar")
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onSolicitarLimpiar
            ) {
                Text("Limpiar")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onUsarUbicacion
        ) {
            Text("Usar mi ubicación")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = mensajeUbicacion,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (cargando) {

            CircularProgressIndicator()

            Spacer(modifier = Modifier.height(12.dp))

            Text("Consultando datos meteorológicos...")
        }

        if (error != null) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (resultado != null) {

            val simbolo =
                if (unidadTemperatura == "F") "°F" else "°C"

            val temperaturaMostrada =
                convertirTemperatura(
                    resultado.temperatura,
                    unidadTemperatura
                )

            val sensacionMostrada =
                convertirTemperatura(
                    resultado.sensacion,
                    unidadTemperatura
                )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = resultado.localidad,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        text = resultado.pais ?: "País no disponible"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "%.1f %s".format(
                            temperaturaMostrada,
                            simbolo
                        ),
                        style = MaterialTheme.typography.displayMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = descripcionTiempo(resultado.codigo),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Sensación térmica: " +
                                "%.1f %s".format(
                                    sensacionMostrada,
                                    simbolo
                                )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Humedad relativa: ${resultado.humedad}%")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Velocidad del viento: ${resultado.viento} km/h")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Código meteorológico: ${resultado.codigo}")

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(onClick = onAgregarFavorito) {
                        Text("★ Añadir a favoritos")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium
        )
    }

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
                    "Aplicación desarrollada durante la Unidad 2 de PMDM."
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

// Traducción de códigos meteorológicos WMO
fun descripcionTiempo(codigo: Int): String {

    return when (codigo) {
        0 -> "Cielo despejado"
        1 -> "Principalmente despejado"
        2 -> "Parcialmente nublado"
        3 -> "Cielo cubierto"
        45, 48 -> "Niebla"
        51, 53, 55 -> "Llovizna"
        56, 57 -> "Llovizna helada"
        61, 63, 65 -> "Lluvia"
        66, 67 -> "Lluvia helada"
        71, 73, 75 -> "Nevada"
        77 -> "Granos de nieve"
        80, 81, 82 -> "Chubascos"
        85, 86 -> "Chubascos de nieve"
        95 -> "Tormenta"
        96, 99 -> "Tormenta con granizo"
        else -> "Estado meteorológico desconocido"
    }
}
