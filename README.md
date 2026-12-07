# DishMatch

**DishMatch** es una aplicación multiplataforma para decidir **con quién comes** y **dónde**. Te propone personas con tus mismos gustos gastronómicos, restaurantes que encajan con tu dieta y tus preferencias, el plato que mejor te conviene de la carta y te ayuda a agendar la quedada con recordatorio incluido.

Proyecto de la asignatura *Programación de Aplicaciones para Dispositivos Móviles* (Facultad de Informática, UCM, curso 2026-2027), desarrollado con **Kotlin Multiplatform** y **Compose Multiplatform**.

---

## Funcionalidades

| Módulo | Qué hace |
|---|---|
| **Autenticación** | Registro e inicio de sesión con correo y contraseña. La sesión se recuerda entre ejecuciones. En el registro hay un consentimiento **explícito y opcional** para guardar datos de dieta y alergias (RGPD, art. 9.2.a): sin él, la dieta no se almacena. |
| **Mi perfil** | Nombre, biografía, dieta y alergias, personalidad, tipo de persona que buscas y estilos de restaurante favoritos. |
| **Conocer gente** | Tarjetas de personas candidatas. Se pueden filtrar por dieta y personalidad, o activar «usar los gustos de mi perfil». Muestra cuántos gustos de dieta coincidís. Permite *pasar* o *quedar*. |
| **Restaurantes** | Buscador por nombre, rango de precio, estilos de comida y opción «solo los que encajan con mi perfil» (teniendo en cuenta la dieta de los dos si ya hay acompañante). Carta digital de cada local y alta de locales nuevos con su carta. |
| **Plato recomendado** | Elige de la carta el plato con más etiquetas en común con tu dieta y explica por qué. |
| **Calendario** | Calendario mensual para elegir día y hora (comida 14:00 / cena 21:00), con validación de fechas pasadas y planes duplicados. Lista las citas y permite cancelarlas. |
| **Mapa** | Vista de restaurantes y citas cercanas con filtro de distancia (< 400 m, < 700 m, < 2 km). Es una representación ilustrativa dibujada con `Canvas`, no un mapa real. |
| **Ajustes** | Tema claro/oscuro, idioma (es / en / it), notificaciones y recordatorios de citas, y restablecer valores. Todo se guarda en el dispositivo. |

## Plataformas

| Prioridad | Plataforma | Módulo | Notas |
|:-:|---|---|---|
| 1 | **Android** | `androidApp` | Incluye notificaciones. |
| 2 | **Escritorio (JVM)** | `desktopApp` | |
| 3 | **Web** | `webApp` | Dos targets: Wasm (moderno, más rápido) y JS (navegadores antiguos). |

> Las notificaciones locales solo existen en Android (WorkManager). En escritorio y web la app funciona igual, pero sin avisos.

---

## Arquitectura

La lógica y la interfaz viven en el módulo `shared`. Cada funcionalidad es una *feature* dividida en capas:

```
features/<feature>/
├── domain/         Modelos, interfaces de repositorio y casos de uso (reglas de negocio)
├── data/           Implementaciones de los repositorios
├── presentation/   ViewModel + State + Action
└── ui/             Pantallas Compose (ScreenRoot + vista pura)
```

### Estructura del repositorio

```
DishMatch/
├── androidApp/     Aplicación Android (MainActivity, notificaciones, manifest, iconos)
├── desktopApp/     Aplicación de escritorio (JVM)
├── webApp/         Aplicación web (JS + Wasm)
├── shared/         Código compartido
│   └── src/
│       ├── commonMain/    UI, features, core, modelo y recursos (composeResources)
│       ├── androidMain/   Implementaciones Android (idioma, dispatcher)
│       ├── jvmMain/       Implementaciones escritorio
│       ├── jsMain/        Implementaciones web JS
│       ├── wasmJsMain/    Implementaciones web Wasm
│       └── *Test/         Tests por plataforma
└── gradle/         Catálogo de versiones (libs.versions.toml) y wrapper
```

---

## Idiomas y tema

- Idiomas disponibles: **español** (por defecto), **inglés** e **italiano**, mediante `composeResources/values*/strings.xml`.
- El idioma y el tema (claro/oscuro) se cambian desde *Ajustes* y se aplican al instante, sin reiniciar. Se guardan en el dispositivo.
- La paleta de marca es turquesa y coral, con esquemas de color propios para claro y oscuro (`ui/theme/Tema.kt`).

---

## Datos, privacidad y seguridad

| Dato | Dónde se guarda |
|---|---|
| Cuentas y sesión abierta | Almacenamiento local del dispositivo (`multiplatform-settings`), como JSON |
| Ajustes (tema, idioma, avisos) | Almacenamiento local del dispositivo |
| Restaurantes, citas, personas y puntos del mapa | **En memoria** con datos de ejemplo (ver *Estado actual*) |

- La contraseña **nunca se guarda en claro**: se almacena una sal aleatoria por cuenta y el resumen SHA-256 de `sal + contraseña`.
- El mensaje de error al iniciar sesión es el mismo si falla el correo o la contraseña, para no revelar qué correos están registrados.
- Los datos de salud (dieta y alergias) solo se guardan si el usuario da su consentimiento, tanto al registrarse como al editar el perfil.

### Permisos (Android)

| Permiso | Para qué | Si se deniega |
|---|---|---|
| `POST_NOTIFICATIONS` (se solicita en tiempo de ejecución desde Android 13) | Confirmación del plan y recordatorio 30 minutos antes de la cita | La app sigue funcionando; solo se pierden los avisos |

### Notificaciones

- **Confirmación inmediata** al guardar un plan.
- **Recordatorio 30 minutos antes** de la cita (si la cita es inminente, se lanza a los pocos segundos).
- Se pueden desactivar desde *Ajustes*.
- Al pulsar una notificación se abre la pantalla correspondiente.

---

## Estado actual y limitaciones

- **Sin servidor:** personas, restaurantes, citas y puntos del mapa son datos de ejemplo en memoria. Las citas y los locales creados por el usuario se pierden al cerrar la app. Solo cuentas, sesión y ajustes persisten.
- **Mapa ilustrativo:** los pines se colocan sobre un dibujo, no sobre un mapa real ni con GPS.
- **Cuentas locales:** el login funciona contra el almacenamiento del propio dispositivo, por lo que no hay sincronización entre dispositivos ni recuperación de contraseña.
- **Hash de contraseñas:** se usa SHA-256 con sal. Para un entorno de producción con servidor se recomienda un algoritmo de derivación de claves específico (Argon2, bcrypt o PBKDF2).
- **Recordatorio de regreso (Android):** al salir de la app se programa un aviso de «vuelve a entrar» con un retraso corto de pruebas.
- **Pendiente de traducir:** algunos textos (por ejemplo, validaciones del formulario de registro y alta de restaurantes) aún están escritos directamente en español.

## Posibles mejoras futuras

- Backend con base de datos y sincronización offline-first entre dispositivos.
- Autenticación con Google/Apple y recuperación de contraseña.
- Mapa real con ubicación GPS y distancias reales.
- Fotos de perfil y de los platos.
- Sistema de *match* y chat entre usuarios, con notificaciones push.
- Tests automatizados de casos de uso y de interfaz.
- Versión iOS (Kotlin Multiplatform ya lo permite).

---