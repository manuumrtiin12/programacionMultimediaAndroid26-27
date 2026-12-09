
package com.example.meteolocal.network

object DescripcionTiempo {

    fun obtenerDescripcion(codigo: Int): String {

        return when (codigo) {

            0 -> "Despejado"

            1 -> "Principalmente despejado"
            2 -> "Parcialmente nublado"
            3 -> "Cubierto"

            45, 48 -> "Niebla"

            51, 53, 55 -> "Llovizna"
            56, 57 -> "Llovizna helada"

            61, 63, 65 -> "Lluvia"
            66, 67 -> "Lluvia helada"

            71, 73, 75 -> "Nevada"
            77 -> "Granizo pequeño"

            80, 81, 82 -> "Chubascos"

            85, 86 -> "Chubascos de nieve"

            95 -> "Tormenta"
            96, 99 -> "Tormenta con granizo"

            else -> "Estado meteorológico desconocido"
        }
    }
}
