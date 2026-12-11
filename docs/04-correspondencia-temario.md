# Correspondencia con el temario — miembros 2 y 3

Material docente: Daniel Valero Carreras, Aplicaciones para Dispositivos Móviles, UCAM.

| Tema y páginas | Aplicación en MemeZone |
|---|---|
| Tema 1, 14-18, 26-35 | Ejecución en Android Studio, Gradle, Manifest, composables y estados. |
| Tema 2, 7-21, 26-27 | val/var, listas y conjuntos, if/when, lambdas, data classes y copy. |
| Tema 3.1, 11, 14-24 | @Preview, @Composable, Modifier, Box, Column, Row, Scaffold. |
| Tema 3.2, 8-20 | Pantallas separadas, lambdas de navegación y paso de un String (memeId). Se conserva NavHost de Navigation Compose 2 del grupo en lugar de migrar a NavDisplay de Navigation 3. |
| Tema 3.2, 23-26, 46-48 | MVVM: View -> ViewModel -> Repository. StateFlow, stateIn, viewModelScope, WhileSubscribed(5000) y collectAsState. |
| Tema 3.2, 41-49, 61 | Provisión de dependencias centralizada en AppModule. Inyección manual existente, en lugar de introducir Hilt y KSP sin coordinarlo. |
| Tema 3.2, 58-60 | Firestore con callbackFlow, addSnapshotListener, trySend, awaitClose y operaciones suspend con await(). |
| Tema 3.3, 4-5 | LazyColumn e items en el feed y los comentarios. |
| Tema 3.3, 15-19 | Reutilización del gestor de notificaciones del grupo, previa comprobación de permiso. |
| Tema 3.3, 23-25 | Cámara con TakePicturePreview(), Bitmap, launcher.launch(null), Image y asImageBitmap(). |

## Extensiones necesarias para el reparto

La galería mediante Photo Picker, Firebase Storage, Coil y las transacciones de likes amplían los ejemplos de clase. Son necesarias para cubrir el reparto sin implementar infraestructura adicional. No se añaden Room, Hilt ni Navigation 3 porque el proyecto compartido ya usa Firestore, AppModule manual y Navigation Compose 2.

## Para ejecutar en Android Studio

1. Descomprimir el ZIP y abrir `Practica-Final-Android-main` (carpeta con `settings.gradle.kts`).
2. Esperar a Gradle Sync. Conservar el SDK y JDK que pide el proyecto original (compileSdk/targetSdk 37, Gradle 9.6.0, AGP 9.5.3). Instalar el SDK si Android Studio lo solicita.
3. Seleccionar configuración `app` y un emulador o dispositivo Android con cámara y conexión a internet.
4. Pulsar Run. Iniciar sesión o registrar una cuenta de prueba del grupo.
5. Probar galería, cámara, publicación, likes y comentarios. Verificar los documentos y las imágenes en Firebase Console.
6. Si Gradle da error, copiar el primer error de Build Output; no cambiar versiones al azar. Si Firebase da permiso denegado, revisar las reglas con el propietario del proyecto.

No se ha podido ejecutar Gradle ni el emulador en el entorno de revisión. No se ha modificado la configuración Firebase ni se han desplegado reglas.
