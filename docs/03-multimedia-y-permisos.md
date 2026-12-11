# Desarrollo de la aplicación: multimedia y permisos — Miembro 3

La pantalla `CreateMemeScreen` permite introducir un título, seleccionar una categoría y visualizar una imagen antes de publicarla. El botón de publicación solo está habilitado cuando se han completado los campos y se ha seleccionado una imagen.

## Captura de fotografías

Siguiendo el tema 3.3, páginas 23-25, se utiliza `rememberLauncherForActivityResult` con `ActivityResultContracts.TakePicturePreview()`. La cámara devuelve un `Bitmap?`; si no es nulo, el ViewModel lo conserva en un `StateFlow`. Se muestra con `Image(bitmap = bitmap.asImageBitmap())`. El permiso `CAMERA` se declara en `AndroidManifest.xml` y se comprueba y solicita en tiempo de ejecución con `RequestPermission`. Si el usuario lo rechaza, puede seguir utilizando la galería. Este método devuelve una miniatura, no una fotografía a resolución completa: se ha elegido por su correspondencia con los apuntes. No necesita FileProvider.

## Selección desde la galería

Se utiliza `PickVisualMedia` con el filtro `ImageOnly`. El selector del sistema concede acceso a la imagen elegida sin solicitar acceso general a la biblioteca de fotos. En dispositivos compatibles utiliza el Photo Picker y, si no está disponible, el contrato de AndroidX ofrece una alternativa del sistema. El ViewModel conserva la URI seleccionada y se intenta persistir el permiso de lectura cuando el proveedor lo permite. No se guarda el borrador si el proceso se termina. No se declaran permisos de almacenamiento innecesarios.

## Publicación

La aplicación obtiene el UID y el nombre del usuario desde Firebase Authentication y Firestore. Se genera un identificador de documento y la imagen se sube mediante `putFile` (galería) o `putBytes` (Bitmap de cámara comprimido a JPEG) a `memes/{uid}/{memeId}` en Cloud Storage. Una vez terminada la transferencia, se obtiene la URL de descarga y se crea el documento del meme en Firestore, incluyendo título, categoría, autor, URL, fecha y likes inicializados a cero. Si falla la escritura del documento tras subir la imagen, se intenta eliminar el archivo para evitar imágenes huérfanas. La interfaz muestra el estado de publicación y los errores, impidiendo pulsaciones repetidas durante la operación.

La vista previa de cámara usa `Image` y `asImageBitmap`, como en clase. Para las URI de galería y las imágenes remotas se utiliza Coil. El ViewModel conserva el estado de publicación durante la recreación de la actividad. Si la publicación finaliza correctamente, se vuelve al feed, cuyo listener refleja el nuevo documento. También se reutiliza el gestor de notificaciones locales existente si el permiso está concedido; no se envían notificaciones push a otros usuarios.

## Permisos

| Permiso | Motivo |
|---|---|
| `CAMERA` | Captura de fotografías; solicitado en tiempo de ejecución. |
| `INTERNET` | Comunicación con los servicios de Firebase. |
| `POST_NOTIFICATIONS` | Avisos locales en Android 13 y posteriores, gestionados por Ajustes. |

La galería no requiere permisos generales de almacenamiento al usar el selector del sistema. La edición de texto implementada corresponde al título del meme; no se incrusta texto sobre los píxeles de la imagen.

## Fuentes técnicas

- Android Photo Picker: https://developer.android.com/training/data-storage/shared/photo-picker
- Permisos de Android: https://developer.android.com/training/permissions/requesting
- Firebase Storage: https://firebase.google.com/docs/storage/android/upload-files
- Coil: https://coil-kt.github.io/coil/compose/
