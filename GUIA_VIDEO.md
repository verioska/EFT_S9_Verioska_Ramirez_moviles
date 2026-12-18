# Guion sugerido para el video (5–10 minutos)

Usa datos ficticios y graba tu propia demostración en Kaltura. Instala la app, habilita las notificaciones y ten preparado un emulador o teléfono.

1. **Presentación (30–45 s).** Explica el objetivo de Pizza Gestión y que es un prototipo local en Kotlin para administrar clientes, pedidos y entregas.
2. **Acceso (45–60 s).** Muestra un intento con contraseña incorrecta y luego ingresa con `admin` / `Pizza123`. Enseña el cambio de contraseña y aclara que la recuperación por correo requiere un servicio externo y aún no está implementada.
3. **Clientes (60–90 s).** Agrega un cliente ficticio con teléfono y dirección, búscalo, edítalo y explica cómo funciona la eliminación. Si eliminas un cliente, se borran también sus pedidos.
4. **Pedidos y actividad (90–120 s).** Crea un pedido con pizza, ingredientes, tamaño, preferencias de entrega y repartidor. Edita el pedido, cambia el estado, abre su historial y utiliza los filtros. Muestra la eliminación con un pedido de prueba.
5. **Notificaciones y consulta (60–90 s).** Cambia el estado a «En camino» y abre la notificación. Genera una promoción desde el panel. Cierra sesión y consulta los pedidos por el teléfono ficticio. Explica que los avisos aparecen solo en el dispositivo y que la consulta no verifica identidad; no se envían mensajes a clientes externos.
6. **Interfaz y errores (45–60 s).** Muestra la transición de aparición y los formularios; intenta guardar un campo obligatorio vacío para enseñar la validación.
7. **Arquitectura y cierre (45–60 s).** En Android Studio muestra `MainActivity`, `PizzaViewModel` y `Store`, explicando presentación, filtrado y almacenamiento SQLite. Menciona que para producción faltan autenticación y recuperación remotas, permisos por rol, sincronización y notificaciones push.

Antes de entregar, revisa que el archivo ZIP contenga el código y el APK, y que el enlace o archivo del video esté incluido o se envíe según indique el docente.
