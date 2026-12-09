# MeteoLocal 0.8 · Preguntas de comprobación

1. **¿Por qué Room para la lista de localidades y DataStore para °C/°F?**
   DataStore guarda datos sencillos clave-valor, como una preferencia (una cadena "C"/"F"). Una colección de localidades con varios campos (nombre, latitud, longitud) que crece con el tiempo y se consulta y ordena necesita una base de datos relacional: Room sobre SQLite.

2. **¿Qué relación existe entre `LocalidadFavorita` y la tabla `localidades_favoritas`?**
   `@Entity(tableName = "localidades_favoritas")` indica que cada objeto `LocalidadFavorita` es una fila de esa tabla y cada propiedad (`id`, `nombre`, `latitud`, `longitud`, `alias`) una columna. `id` es la clave primaria autogenerada.

3. **¿Qué tarea cumple el DAO? Explica INSERT y SELECT.**
   El DAO (Data Access Object) define las operaciones con la base de datos; Room genera su implementación. `insertar()` ejecuta un INSERT que añade una fila nueva. `obtenerTodas()` ejecuta `SELECT * FROM localidades_favoritas ORDER BY nombre ASC` y devuelve las filas ordenadas por nombre.

4. **¿Por qué `insertar()` es `suspend` y `obtenerTodas()` devuelve un `Flow`?**
   Escribir en disco puede tardar, así que `insertar()` es suspendible y se llama desde una corrutina sin bloquear el hilo principal. `obtenerTodas()` devuelve un `Flow` porque emite la lista actual y una nueva cada vez que la tabla cambia, así que se puede observar.

5. **¿Qué cambia en la pantalla cuando Room emite una lista nueva?**
   `collectAsState()` convierte el Flow en estado de Compose. Al llegar una lista nueva el estado cambia, `FavoritosScreen` se recompone y el `LazyColumn` muestra la lista actualizada sin consultar manualmente.

6. **¿Por qué ampliamos `ResultadoMeteo` con latitud y longitud?**
   Para conservar en el mismo objeto de la consulta las coordenadas de la localidad encontrada. Así, al pulsar "Añadir a favoritos", se guardan el nombre y las coordenadas de la consulta actual sin variables de estado independientes (que podrían quedar de una consulta anterior).

7. **¿Qué demuestra cerrar y abrir la app sin perder los favoritos?**
   Que los datos están realmente guardados en SQLite, en el almacenamiento interno, y no en memoria (`remember`). Al reiniciar, Room vuelve a leer la base y la lista reaparece.

8. **¿Cuáles son las operaciones CRUD implementadas y cuáles siguen pendientes?**
   Implementadas: Create (insertar) y Read (listar). Pendientes para la 0.9: Update (editar el alias) y Delete (eliminar), además de consultar el tiempo desde un favorito.

## Reto opcional (solo explicación)
Un duplicado se identificaría mejor por **nombre + coordenadas** (el nombre solo puede coincidir en ciudades distintas; el país no está en la entidad). Habría que añadir un índice `UNIQUE` sobre esas columnas en `@Entity(indices = [Index(value = ["nombre","latitud","longitud"], unique = true)])`; con `OnConflictStrategy.IGNORE` el INSERT repetido se ignoraría. Como cambia el esquema, habría que subir `version` a 2 y definir una migración (o usar `fallbackToDestructiveMigration` en desarrollo).
