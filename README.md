# Pizza Gestión — EFT Semana 9

Prototipo Android nativo en Kotlin para gestionar clientes y pedidos de una pizzería. Proyecto para abrir en Android Studio; requiere Android 6.0 (API 23) o posterior, JDK 17 y SDK 33. Se construye con `./gradlew assembleDebug`. El APK de prueba se encuentra en `app/build/outputs/apk/debug/app-debug.apk` después de compilar.

## Uso

1. Abrir la carpeta del proyecto en Android Studio y esperar la sincronización de Gradle.
2. Ejecutar la app en un emulador o teléfono. En Android 13 o posterior, aceptar el permiso de notificaciones.
3. Ingresar con **admin** y **Pizza123**. La contraseña se puede cambiar desde el panel.
4. Crear un cliente, luego un pedido. En «Pedidos y entregas» se puede buscar, filtrar por estado, editar, asignar un repartidor, ver el historial o eliminar. En «Clientes» se pueden buscar, editar o eliminar registros. Eliminar un cliente elimina también sus pedidos e historial.
5. Cambiar un pedido a «En camino» genera un aviso local. La opción de promoción genera otro aviso local. En la pantalla inicial, «Consultar mi pedido» busca por teléfono en los datos de este dispositivo.

## Alcance y limitaciones

Este es un **prototipo local**, no un sistema conectado listo para producción. SQLite guarda los datos en el dispositivo. El historial registra la creación y cada edición de un pedido; al borrar el pedido se borra su historial. Los pedidos se ordenan del más reciente al más antiguo y los clientes por nombre. Las notificaciones aparecen en el mismo dispositivo al crear el pedido, cambiar su estado o generar una promoción. No son mensajes enviados al teléfono del cliente ni recordatorios programados. La asignación de repartidor es un campo de texto y los cambios no se sincronizan en tiempo real con otros dispositivos.

La clave se guarda como derivación PBKDF2 con sal, pero la cuenta inicial y su contraseña son conocidas para demostración. Se puede cambiar la clave actual; **no hay recuperación de contraseña por correo**. La consulta de pedidos por teléfono no autentica la identidad del cliente y solo sirve para la demostración con datos ficticios. Para cubrir los requisitos reales de seguridad y multiusuario se necesita un servicio de autenticación con recuperación, control de roles y sesiones; un servidor o base de datos sincronizada; y un proveedor de notificaciones push/SMS con consentimiento de los clientes. No ingresar datos reales sensibles en esta versión.

## Diseño

- `MainActivity.kt`: pantallas, formularios, validación y avisos.
- `PizzaViewModel.kt`: estado de presentación y filtrado de pedidos.
- `Store.kt`: persistencia SQLite, entidades, contraseñas e historial transaccional.
- Las pantallas usan layouts y controles Android nativos, con una transición de aparición. Se validan campos y se muestran mensajes ante errores.

## Entrega

La pauta también solicita un video de 5 a 10 minutos grabado mediante Kaltura. Consultar `GUIA_VIDEO.md` para preparar la grabación y explicar las limitaciones sin atribuir al prototipo funciones que no implementa.
