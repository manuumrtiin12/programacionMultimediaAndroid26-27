
package com.example.meteolocal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ConfiguracionScreen(
    unidadTemperatura: String,
    onUnidadChange: (String) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Text(
            text = "Configuración",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Unidad de temperatura",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            verticalAlignment =
                androidx.compose.ui.Alignment.CenterVertically
        ) {

            RadioButton(
                selected = unidadTemperatura == "C",
                onClick = { onUnidadChange("C") }
            )

            Text("Celsius (°C)")
        }

        Row(
            verticalAlignment =
                androidx.compose.ui.Alignment.CenterVertically
        ) {

            RadioButton(
                selected = unidadTemperatura == "F",
                onClick = { onUnidadChange("F") }
            )

            Text("Fahrenheit (°F)")
        }

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Acerca de",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("MeteoLocal")

        Text("Versión 0.7")

        Text("Aplicación meteorológica desarrollada en Kotlin.")
    }
}
