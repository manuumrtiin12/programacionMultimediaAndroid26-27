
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
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.*
import com.example.meteolocal.data.local.LocalidadFavorita
import com.example.meteolocal.data.local.MeteoLocalDatabase
import com.example.meteolocal.network.OpenMeteoClient
import com.example.meteolocal.network.ResultadoMeteo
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

    val context = LocalContext.current

    val preferencias = remember {
        PreferenciasMeteo(context)
    }

    val unidadTemperatura by
    preferencias.unidadTemperatura.collectAsState(
        initial = "C"
    )

    val database = remember {
        MeteoLocalDatabase.getDatabase(context)
    }

    val localidadDao = remember(database) {
        database.localidadFavoritaDao()
    }

    val favoritosFlow = remember(localidadDao) {
        localidadDao.obtenerTodas()
    }

    val favoritos by favoritosFlow.collectAsState(
        initial = emptyList()
    )

    var localidad by remember {
        mutableStateOf("")
    }

    var mensaje by remember {
        mutableStateOf("Introduce una localidad")
    }

    var mensajeUbicacion by remember {
        mutableStateOf("No se ha solicitado autorización todavía.")
    }

    var cargando by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var resultado by remember {
        mutableStateOf<ResultadoMeteo?>(null)
    }

    var mostrarDialogoLimpiar by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    // Función común: pide la meteorología a partir de unas coordenadas
    // (la usan la consulta por nombre y la consulta desde Favoritos)
    suspend fun obtenerResultadoPorCoordenadas(
        latitud: Double,
        longitud: Double,
        nombre: String,
        pais: String?
    ): ResultadoMeteo {
        val meteo = OpenMeteoClient.meteoApi
            .obtenerTiempoActual(
                latitud = latitud,
                longitud = longitud
            )

        return ResultadoMeteo(
            localidad = nombre,
            pais = pais,
            temperatura = meteo.current.temperature_2m,
            sensacion = meteo.current.apparent_temperature,
            humedad = meteo.current.relative_humidity_2m,
            codigo = meteo.current.weather_code,
            viento = meteo.current.wind_speed_10m,
            latitud = latitud,
            longitud = longitud
        )
    }

    // Consulta meteorológica por localidad
    val onConsultar: () -> Unit = {

        val texto = localidad.trim()

        if (texto.isBlank()) {

            error = "Introduce una localidad."
            resultado = null

        } else {

            scope.launch {

                cargando = true
                error = null
                resultado = null

                try {

                    val geo = OpenMeteoClient.geocodingApi
                        .buscarLocalidad(texto)

                    val lugar = geo.results?.firstOrNull()

                    if (lugar == null) {

                        error = "No se ha encontrado esa localidad."

                    } else {

                        resultado = obtenerResultadoPorCoordenadas(
                            latitud = lugar.latitude,
                            longitud = lugar.longitude,
                            nombre = lugar.name,
                            pais = lugar.country
                        )
                    }

                } catch (e: java.io.IOException) {

                    error = "No se ha podido conectar con Internet."

                } catch (e: retrofit2.HttpException) {

                    error = "El servidor ha devuelto un error HTTP."

                } catch (e: Exception) {

                    error = "Se ha producido un error inesperado."

                } finally {
                    cargando = false
                }
            }
        }
    }

    // Guardar la localidad consultada en favoritos (Room)
    val onAgregarFavorito: () -> Unit = {
        val actual = resultado

        if (actual != null) {
            scope.launch {
                localidadDao.insertar(
                    LocalidadFavorita(
                        nombre = actual.localidad,
                        latitud = actual.latitud,
                        longitud = actual.longitud
                    )
                )
            }
        }
    }

    // Permisos de ubicación
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { concedido ->

            mensajeUbicacion = if (concedido) {
                "Permiso de ubicación concedido."
            } else {
                "No se ha autorizado la ubicación. Puedes introducir una localidad manualmente."
            }
        }

    val onUsarUbicacion: () -> Unit = {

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

    val rutaActual = backStackEntry?.destination?.route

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
                    icon = { Text("C") },
                    label = { Text("Consulta") }
                )

                NavigationBarItem(
                    selected = rutaActual == "favoritos",
                    onClick = {
                        navController.navigate("favoritos") {
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("F") },
                    label = { Text("Favoritos") }
                )

                NavigationBarItem(
                    selected = rutaActual == "configuracion",
                    onClick = {
                        navController.navigate("configuracion") {
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("A") },
                    label = { Text("Ajustes") }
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
                    onLocalidadChange = { localidad = it },
                    onConsultar = onConsultar,
                    onSolicitarLimpiar = {
                        mostrarDialogoLimpiar = true
                    },
                    onUsarUbicacion = onUsarUbicacion,
                    cargando = cargando,
                    error = error,
                    resultado = resultado,
                    unidadTemperatura = unidadTemperatura,
                    onAgregarFavorito = onAgregarFavorito
                )
            }

            composable("favoritos") {
                FavoritosScreen(
                    favoritos = favoritos,
                    onActualizarFavorito = { favorito ->
                        scope.launch {
                            localidadDao.actualizar(favorito)
                        }
                    },
                    onEliminarFavorito = { favorito ->
                        scope.launch {
                            localidadDao.eliminar(favorito)
                        }
                    },
                    onConsultarFavorito = { favorito ->
                        localidad = favorito.nombre
                        cargando = true
                        error = null
                        resultado = null
                        navController.navigate("consulta")

                        scope.launch {
                            try {
                                resultado = obtenerResultadoPorCoordenadas(
                                    latitud = favorito.latitud,
                                    longitud = favorito.longitud,
                                    nombre = favorito.nombre,
                                    pais = null
                                )
                            } catch (e: java.io.IOException) {
                                error = "No se ha podido conectar con Internet."
                            } catch (e: retrofit2.HttpException) {
                                error = "El servidor ha devuelto un error HTTP."
                            } catch (e: Exception) {
                                error = "Se ha producido un error inesperado."
                            } finally {
                                cargando = false
                            }
                        }
                    }
                )
            }

            composable("configuracion") {
                ConfiguracionScreen(
                    unidadTemperatura = unidadTemperatura,
                    onUnidadChange = { nuevaUnidad ->
                        scope.launch {
                            preferencias.guardarUnidadTemperatura(
                                nuevaUnidad
                            )
                        }
                    }
                )
            }
        }
    }

    // Diálogo de limpieza
    if (mostrarDialogoLimpiar) {

        AlertDialog(
            onDismissRequest = {
                mostrarDialogoLimpiar = false
            },
            title = {
                Text("Limpiar consulta")
            },
            text = {
                Text("¿Deseas borrar la localidad introducida?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        localidad = ""
                        mensaje = "Introduce una localidad"
                        resultado = null
                        error = null
                        cargando = false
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
