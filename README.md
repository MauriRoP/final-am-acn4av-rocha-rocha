# TechQuote - Aplicación Móvil

Proyecto para el Final de **Aplicaciones Móviles** (Escuela Da Vinci) — `[26-2][ACN4AV]`.

* **Cátedra:** Sergio Medina
* **Equipo:** Mauricio Rocha & Miguel Rocha

---

## Entorno de Ejecución y Compatibilidad
* **Min SDK:** API 23 (Android 6.0 Marshmallow)
* **Target / Compile SDK:** API 34
* **Dispositivo de Prueba Recomendado:** Emulador Medium Phone (API 24 - Android 7.0 Nougat) o celular físico vía USB.
* **Lenguaje:** Java / XML nativo

---

## Funcionalidades y Tecnologías
* **Diseño e Interfaz:** `ScrollView`, `ConstraintLayout` y `LinearLayout` para organizar las tarjetas de servicios y formularios.
* **Inyección Dinámica de Vistas:** Modal informativo reutilizable (`mostrarPanelAzulInfo`) generado desde Java con `ScrollView`, botón de cierre ("✕") y texto específico para cada servicio.
* **Imágenes Remotas:** Librería **Glide** para la carga de imágenes con `placeholder` y manejo de error.
* **Firebase Authentication:** Inicio de sesión y control de usuarios autenticados.
* **Cloud Firestore (Colección `Solicitudes`):**
  * **Alta (`set`) y bloqueo de turnos:** Consulta previa de disponibilidad por fecha y hora en `SolicitudServiceActivity` y guardado con ID único (`fecha_hora`) en `ResumenOrderActivity` para evitar reservas duplicadas.
  * **Lectura, edición y baja:** Visualización de solicitudes filtradas por usuario, edición de dirección (`update`) mediante `AlertDialog` y cancelación (`delete`) en `PerfilActivity`.
  * **Reglas de Seguridad:** Lectura y escritura permitida únicamente a usuarios autenticados (`request.auth != null`).
* **Validaciones y UX:** Visibilidad dinámica de campos según método de pago, validación de tarjeta (16 dígitos, vencimiento `MM/AA` y CVV de 3 o 4 dígitos) y cuadro de diálogo (`AlertDialog`) informativo en el botón **Ayuda**.
* **Recursos y Control de Versiones:** Textos, colores y dimensiones centralizados en `res/values/`. Commits bajo el estándar Conventional Commits (`feat:`, `docs:`).

---

## Estructura del Proyecto
* `app/src/main/java/com/example/techquote/LoginActivity.java`: Inicio de sesión con Firebase Authentication.
* `app/src/main/java/com/example/techquote/MainActivity.java`: Catálogo de servicios, carga de imágenes con Glide y modal azul informativo.
* `app/src/main/java/com/example/techquote/PerfilActivity.java`: Consulta, edición de dirección y eliminación de solicitudes del usuario.
* `app/src/main/java/com/example/techquote/SolicitudServiceActivity.java`: Formulario de solicitud, métodos de pago dinámicos, validaciones y verificación de turnos disponibles en Firestore.
* `app/src/main/java/com/example/techquote/ResumenOrderActivity.java`: Resumen del pedido (incluye recargo del 15% para Tarjeta) y registro del turno en Firestore.
* `app/google-services.json`: Configuración de Firebase (`techquote-493a5`).
* `app/src/main/res/layout/`: Archivos XML de las pantallas.
* `app/src/main/res/drawable/`: Recursos gráficos (`img_servicio`, `bg_card.xml`, `bg_badge_disponible.xml`).
* `app/src/main/res/values/`: Colores, dimensiones y textos de la aplicación.
