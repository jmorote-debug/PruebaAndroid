# Integración de los miembros 2 y 3

Base: ZIP recibido, commit 2835c1b4119b337f3190b1477a456a10e73d9d7e. No se ha modificado la implementación de autenticación ni el gestor de notificaciones original.

## Integración

1. Crear una rama desde la versión actual del repositorio del grupo.
2. Aplicar el parche entregado (`git apply --check` antes de `git apply`). Si los compañeros han cambiado las rutas o modelos, resolver diferencias antes de aplicar.
3. Sincronizar Gradle en Android Studio y ejecutar la app. Se han conservado las versiones originales de AGP, Gradle, Kotlin y Navigation. Se han añadido Firebase Storage (versión controlada por el BOM), Coil 3.3.0, lifecycle-viewmodel-compose/ktx y coroutines-play-services 1.10.2. Las dependencias nuevas se declaran en `gradle/libs.versions.toml`.
4. Confirmar con el propietario del proyecto que Authentication, Firestore y Storage están activos y que las reglas permiten exclusivamente las operaciones necesarias. El JSON original contiene un bucket configurado, pero esto no confirma que esté activo. Desde febrero de 2026 Storage requiere el plan Blaze; no activar facturación sin permiso del propietario.
5. Mantener el esquema de datos y rutas documentado; coordinar `Meme.kt` y `appNavigation.kt` con el miembro 1 y las notificaciones con el miembro 4. No sobrescribir reglas de Firebase ya desplegadas sin revisarlas.

## Checklist de pruebas manuales (pendientes)

- Registrar o iniciar sesión con un usuario; abrir el feed vacío o con datos existentes.
- Publicar desde galería y verificar vista previa, título, categoría, documento e imagen en Storage.
- Denegar la cámara, comprobar que la galería sigue disponible; después conceder permiso y capturar una imagen.
- Abrir el detalle, dar y quitar like; comprobar el número desde otro usuario y el feed.
- Escribir un comentario; verificar que aparece en otra sesión y persiste tras volver al detalle.
- Comprobar errores cuando no hay red o las reglas deniegan permisos; verificar que el usuario puede reintentar.
- Abrir Ajustes y probar las notificaciones; publicar con y sin permiso de notificaciones.
- Verificar navegación hacia atrás, cierre de sesión y funcionamiento en un dispositivo real.

## Límites de la entrega

No se ha podido compilar en el entorno de trabajo: Gradle 9.6.0 no estaba instalado y su descarga falló por falta de conexión. No se han ejecutado pruebas contra Firebase ni emulador Android. El ViewModel conserva el estado al girar la pantalla, pero no ante la terminación del proceso. La cámara devuelve una miniatura, de acuerdo con el ejemplo docente. Se mantiene Navigation Compose 2 y la inyección manual del miembro 1; cambiar a Navigation 3 y Hilt requeriría coordinar una migración global. Los comentarios pertenecen a cada meme y no son un chat privado. El título se puede escribir antes de publicar; no hay editor gráfico de texto sobre la imagen ni modificación de memes ya publicados, fuera del reparto recibido.
