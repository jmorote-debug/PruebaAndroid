# Base de datos empleada — Miembro 2

MemeZone utiliza Cloud Firestore, una base de datos NoSQL orientada a documentos, integrada con Firebase Authentication. Las imágenes se almacenan en Cloud Storage y Firestore guarda sus URLs; de esta forma se evita guardar archivos binarios en los documentos.

## Estructura de colecciones

| Ruta | Campos y tipos |
|---|---|
| `users/{uid}` | `uid`, `username`, `email`, `photoUrl`, `bio` (String); `createdAt` (Long, milisegundos desde época Unix). |
| `memes/{memeId}` | `id`, `userId`, `username`, `imageUrl`, `description`, `title`, `category` (String); `likes` (Int); `likedBy` (lista de UID); `createdAt` (Long). |
| `memes/{memeId}/comments/{commentId}` | `id`, `userId`, `username`, `text` (String); `createdAt` (Long). |

Cada meme pertenece a un usuario por medio de `userId`. Los comentarios se guardan en una subcolección del meme para poder consultarlos de forma independiente. `description` se conserva por compatibilidad con el modelo inicial; el nuevo campo `title` contiene el título y se utiliza `description` como alternativa si no existe.

## Operaciones de lectura y escritura

El repositorio `MemeRepository` concentra las operaciones de Firebase. El feed realiza una consulta ordenada por `createdAt` de forma descendente y utiliza `addSnapshotListener` para reflejar los cambios sin recargar manualmente. La pantalla de detalle consulta el documento mediante el identificador de navegación y observa sus comentarios ordenados de forma ascendente. Siguiendo el tema 3.2 (págs. 58-60), los listeners se convierten en `Flow` mediante `callbackFlow`, `trySend` y `awaitClose { listener.remove() }`. Los ViewModels convierten los flujos en `StateFlow` con `stateIn`, `viewModelScope` y `SharingStarted.WhileSubscribed(5000)`; las pantallas observan el estado con `collectAsState`. Las escrituras son funciones `suspend` que utilizan `await()`. `AppModule` proporciona el repositorio mediante inyección manual, manteniendo la configuración original del grupo.

Para dar o quitar un like se ejecuta una transacción de Firestore que lee `likedBy`, añade o elimina el UID autenticado y actualiza `likes` con el tamaño resultante de la lista. Esta operación evita pérdidas de actualizaciones concurrentes y duplicados por usuario. El envío de comentarios crea un documento en la subcolección correspondiente con el UID autenticado, el nombre de usuario y el texto (máximo 500 caracteres).

## Seguridad y limitaciones

Las reglas de Firestore deben permitir las lecturas a usuarios autenticados, limitar la creación al autor y restringir las actualizaciones de likes a los campos correspondientes. Las reglas reales del proyecto deben acordarse con el miembro 1; el cliente no sustituye las comprobaciones del servidor. El diseño con una lista de UID por meme es adecuado para una práctica pequeña, pero en una aplicación de gran escala convendría una subcolección de reacciones y paginación del feed. Las fechas se generan en el cliente, por compatibilidad con el modelo original; no son una fuente de tiempo confiable del servidor.
