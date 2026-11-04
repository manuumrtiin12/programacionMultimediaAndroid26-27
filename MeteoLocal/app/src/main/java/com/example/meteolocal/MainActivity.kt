
package com.example.meteolocal

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.meteolocal.network.OpenMeteoClient
import com.example.meteolocal.ui.theme.MeteoLocalTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MeteoLocalTheme {
                MeteoLocalApp()
            }
        }
    }
}

@Composable
fun MeteoLocalApp() {

    // Estado compartido de la aplicación
    var localidad by remember {
        mutableStateOf("")
    }

    var mensaje by remember {
        mutableStateOf("Introduce una localidad")
    }

    var mostrarDialogoLimpiar by remember {
        mutableStateOf(false)
    }

    // Mensaje del permiso de ubicación
    var mensajeUbicacion by remember {
        mutableStateOf(
            "No se ha solicitado autorización todavía."
        )
    }

    // NUEVO: estado para guardar el resultado de Open-Meteo
    var resultadoRed by remember {
        mutableStateOf(
            "Aún no se ha realizado ninguna consulta real."
        )
    }

    // NUEVO: ámbito para ejecutar corrutinas
    val scope = rememberCoroutineScope()

    // NUEVO: acción para consultar Open-Meteo
    val onProbarConexion: () -> Unit = {

        resultadoRed = "Consultando Open-Meteo..."

        scope.launch {
            try {

                val respuesta = OpenMeteoClient.meteoApi
                    .obtenerTiempoActual(
                        latitud = 37.39,
                        longitud = -5.99
                    )

                resultadoRed =
                    "Temperatura actual en Sevilla: " +
                            "${respuesta.current.temperature_2m} °C"

            } catch (e: Exception) {

                resultadoRed =
                    "No se ha podido realizar la consulta."
            }
        }
    }

    // Contexto de Android
    val context = LocalContext.current

    // Solicitud del permiso y recepción del resultado
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { concedido: Boolean ->

            if (concedido) {
                mensajeUbicacion =
                    "Permiso de ubicación concedido."
            } else {
                mensajeUbicacion =
                    "No se ha autorizado la ubicación. " +
                            "Puedes introducir una localidad manualmente."
            }
        }

    // Comprueba el permiso antes de solicitarlo
    val onUsarUbicacion = {
        val permisoConcedido =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (permisoConcedido) {
            mensajeUbicacion =
                "Permiso de ubicación ya concedido."
        } else {
            permissionLauncher.launch(
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    // Navegación
    val navController = rememberNavController()

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val rutaActual =
        backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = rutaActual == "consulta",
                    onClick = {
                        navController.navigate("consulta") {
                            launchSingleTop = true
                        }
                    },
                    icon = {
                        Text("C")
                    },
                    label = {
                        Text("Consulta")
                    }
                )

                NavigationBarItem(
                    selected = rutaActual == "favoritos",
                    onClick = {
                        navController.navigate("favoritos") {
                            launchSingleTop = true
                        }
                    },
                    icon = {
                        Text("F")
                    },
                    label = {
                        Text("Favoritos")
                    }
                )

                NavigationBarItem(
                    selected = rutaActual == "configuracion",
                    onClick = {
                        navController.navigate("configuracion") {
                            launchSingleTop = true
                        }
                    },
                    icon = {
                        Text("A")
                    },
                    label = {
                        Text("Ajustes")
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "consulta",
            modifier = Modifier.padding(innerPadding)
        ) {

            composable("consulta") {

                ConsultaScreen(
                    localidad = localidad,
                    mensaje = mensaje,
                    mensajeUbicacion = mensajeUbicacion,

                    onLocalidadChange = { nuevoValor ->
                        localidad = nuevoValor
                    },

                    onConsultar = {
                        mensaje =
                            if (localidad.isBlank()) {
                                "Introduce una localidad"
                            } else {
                                "Consulta preparada para: $localidad"
                            }
                    },

                    onSolicitarLimpiar = {
                        mostrarDialogoLimpiar = true
                    },

                    onUsarUbicacion = onUsarUbicacion,

                    // NUEVOS PARÁMETROS DE METEOLOCAL 0.5
                    resultadoRed = resultadoRed,
                    onProbarConexion = onProbarConexion
                )
            }

            composable("favoritos") {
                FavoritosScreen()
            }

            composable("configuracion") {
                ConfiguracionScreen()
            }
        }
    }

    // Diálogo de confirmación para Limpiar
    if (mostrarDialogoLimpiar) {

        AlertDialog(
            onDismissRequest = {
                mostrarDialogoLimpiar = false
            },

            title = {
                Text("Limpiar consulta")
            },

            text = {
                Text(
                    "¿Deseas borrar la localidad introducida?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        localidad = ""
                        mensaje = "Introduce una localidad"
                        mostrarDialogoLimpiar = false
                    }
                ) {
                    Text("Sí, limpiar")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarDialogoLimpiar = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
