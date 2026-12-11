# Ventas Móvil – Gestión y Validación de Ventas

Proyecto de la asignatura **Desarrollo de Aplicaciones Móviles (DSY1105)**.  
**Evaluación Parcial 5** · Caso: Gestión móvil del registro, auditoría y validación de ventas.

## Integrantes
* Matías Muñoz
* Melissa Vergara

## Contexto
Una empresa de marketing directo y comercialización de convenios (dental, automotriz, veterinario, entre otros) registraba sus ventas mediante fotos enviadas por mensajería y planillas manuales. Esta aplicación móvil permite que los vendedores registren sus operaciones desde el celular con respaldo fotográfico y lectura QR, que los encargados auditen y validen cada venta con trazabilidad completa, y que el equipo consulte el catálogo de convenios desde un servicio externo.

*No se utilizan datos reales, no se procesan pagos financieros reales y los servicios externos se consumen con fines académicos.*

## Funcionalidades implementadas
* **Autenticación y roles:** Login con cuentas ficticias (contraseñas almacenadas con sal + hash SHA-256, nunca en texto plano) diferenciando permisos de **Vendedor** y **Encargado (Admin)**.
* **Menú principal:** Acceso directo a los módulos de ventas y convenios, junto con un resumen de métricas y contadores animados.
* **Gestión de ventas (`ListaVentasScreen`):** Listado reactivo persistido en **Room** (`Flow`) con código de autorización, tipo de servicio, monto, filtros y estados (`Borrador`, `Recibida`, `Observada`, `Validada`, `Rechazada`). La interfaz se actualiza automáticamente ante cualquier cambio.
* **Registro, edición y auditoría (`VentaFormScreen`):**
  * **Rol Vendedor:** Permite crear borradores, registrar ventas enviándolas a revisión (`Recibida`, exigiendo respaldo fotográfico) y corregir ventas marcadas como `Observada`.
  * **Rol Encargado:** Permite auditar las ventas recibidas para aprobarlas (`Validada`), observarlas (`Observada`) o rechazarlas (`Rechazada`) ingresando observaciones obligatorias.
  * **Trazabilidad y bloqueo:** Cada acción queda registrada con fecha, hora, usuario y detalle en `historialCambios`. Una vez que una venta pasa a `Validada` o `Rechazada`, queda bloqueada contra modificaciones o re-validaciones.
* **Consumo de API externa (Retrofit):** Consulta asíncrona mediante corrutinas (`suspend`) al catálogo externo de convenios utilizando `RetrofitInstance` (Singleton con `by lazy` y `GsonConverterFactory`) y `ApiService`.
* **Validaciones de dominio:** Reglas desacopladas en `VentaValidator` con retroalimentación visual en tiempo real (tipo de servicio, fecha, cliente, monto numérico mayor a 0, código obligatorio y control de código duplicado).
* **Recursos nativos:** Captura desde cámara, selección desde galería y escaneo de códigos QR de autorización (**CameraX + ML Kit**). Los comprobantes se restringen a JPG/PNG/WEBP (máx. 10 MB) y se comprimen antes de almacenarse.
* **Animaciones:** Transiciones en login, mensajes de error dinámicos, indicadores de estado, contadores en menú y línea de escaneo en el lector QR.

## Arquitectura (MVVM + Repository)

```text
View (Compose) ──▶ ViewModel (UiState + StateFlow) ──▶ Repository ──▶ DAO (Room) / ApiService (Retrofit)
```

```text
app/src/main/java/com/example/dsy1105_004v2026/
├── MainActivity.kt, App.kt, AppContainer.kt     Inicio de la app e inyección manual de dependencias
├── data/
│   ├── local/        UserEntity, VentaEntity, UserDao, VentaDao, AppDatabase, DatabaseSeeder
│   ├── model/        DTOs para mapeo de respuestas JSON (PostDto)
│   ├── remote/       ApiService, RetrofitInstance (cliente HTTP con Retrofit + Gson)
│   ├── repository/   VentaRepository, AuthRepository
│   └── session/      Gestión de sesión activa y mensajes (Snackbar)
├── domain/           Estados, catálogos y reglas de validación en Kotlin puro (VentaValidator)
├── ui/
│   ├── login/        LoginScreen, LoginViewModel
│   ├── menu/         MenuScreen, MenuViewModel
│   ├── venta/        ListaVentasScreen, VentaFormScreen, ListaVentasViewModel, VentaViewModel
│   ├── navigation/   AppNavigation (flujo completo entre pantallas)
│   ├── components/   Campos validados, chips de estado, lector QR y permisos de cámara
│   └── theme/        Material Design 3
└── util/             Compresión de imágenes, formateo de fechas y hash SHA-256
```

## Cuentas de prueba (ficticias)

| Usuario | Contraseña | Rol |
| :--- | :--- | :--- |
| `vendedor1` | `Vend123!` | Vendedor (visualiza y gestiona sus propias ventas) |
| `vendedor2` | `Vend456!` | Vendedor (visualiza y gestiona sus propias ventas) |

*(Las credenciales del usuario **Encargado** precargado para validación de operaciones se encuentran definidas en `DatabaseSeeder.kt`).*  
La carpeta `demo_assets/` incluye códigos QR y comprobantes de ejemplo para probar el escáner y la galería.

## Cómo ejecutar y probar

1. **Ejecución de la app:**
  * Abrir la carpeta del proyecto en **Android Studio** (JDK 11+ y SDK 36) y esperar a que finalice el *Gradle Sync*.
  * Ejecutar en un dispositivo físico o emulador Android (`minSdk 24`). Para probar cámara y lectura QR se recomienda dispositivo físico.
2. **Pruebas unitarias (14 tests aprobados):**
  * Clic derecho sobre `app/src/test` → **Run 'Tests in ...'** (valida reglas de negocio, `VentaValidator` y lógica de `VentaRepository`).
3. **Pruebas instrumentadas de interfaz (2 tests aprobados):**
  * Con un dispositivo o emulador conectado, clic derecho sobre `app/src/androidTest` → **Run 'Tests in ...'** (valida renderizado de pantallas en Jetpack Compose, incluyendo `ConveniosScreenTest`).

## Flujo de demostración

1. Iniciar sesión como `vendedor1` y acceder a **Registrar nueva venta**.
2. Validar el control de errores enviando el formulario vacío, ingresando monto `0` o usando un código existente (`AUT100001`).
3. Completar los campos, escanear un QR de `demo_assets/qr/` y adjuntar una foto desde cámara o galería.
4. Guardar como **Recibida** y verificar que aparece en `ListaVentasScreen` con su entrada inicial en el historial.
5. Ingresar con la cuenta de **Encargado**, revisar la venta recibida, aprobarla (**Validada**) u observarla (**Observada**) y comprobar el registro en el historial de cambios.
6. Abrir una venta en estado **Validada** o **Rechazada** y verificar que el sistema impide editarla o volver a validarla.
7. Consultar el catálogo externo de convenios cargado vía Retrofit.
8. Cerrar la aplicación por completo y volver a abrirla para comprobar la persistencia real en Room.

Trello :
https://trello.com/invite/b/6b1716456c89be67f75b9a82/ATTIa82e7a02f4328dd7dbd029e53fa3f9002067E738/examen-ventas-movil
