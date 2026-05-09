# Requerimientos y plan de desarrollo
## Aplicación móvil de reclutamiento con Firebase Auth, SQLite y Retrofit

## Estado del Proyecto: 85% (Fase 7 completada)

---

## 1. Propósito del proyecto

Desarrollar una aplicación móvil en Android Studio orientada a la gestión básica de un proceso de reclutamiento. La aplicación permitirá registrar usuarios con roles diferentes, mostrar ofertas laborales obtenidas desde una API REST externa y gestionar solicitudes de aplicación a dichas ofertas.

El enfoque principal del desarrollo será el **filtrado de información por roles**, diferenciando claramente la experiencia del **Candidato** y del **Entrevistador**. Además, se integrarán cuatro componentes clave:

- **Firebase Authentication** para registro, inicio de sesión, persistencia de sesión y cierre de sesión.
- **SQLite** para almacenamiento local de perfiles de usuario y solicitudes de trabajo.
- **Retrofit** para consumo de ofertas laborales desde una API REST externa.
- **UI/UX intuitivo** para facilitar la navegación, comprensión de estados y acciones del usuario.

---

## 2. Objetivo general

Implementar una aplicación Android funcional, intuitiva y organizada que permita a candidatos explorar ofertas laborales y aplicar a ellas, mientras que los entrevistadores puedan consultar, aprobar o rechazar las solicitudes recibidas.

---

## 3. Requerimientos principales

### 3.1 Autenticación con Firebase

La autenticación debe gestionarse mediante **Firebase Authentication**, utilizando correo electrónico y contraseña.

#### Requerimientos

- Registro de usuarios con correo y contraseña.
- Inicio de sesión con credenciales válidas.
- Validación de campos antes de enviar datos a Firebase.
- Manejo de errores de autenticación.
- Persistencia de sesión al cerrar y volver a abrir la aplicación.
- Cierre de sesión.
- Asociación del usuario autenticado con un perfil local almacenado en SQLite.

#### Consideración importante

Firebase Authentication almacena y valida las credenciales del usuario. SQLite no debe guardar contraseñas. SQLite únicamente debe almacenar datos propios del perfil, asociados al `uid` generado por Firebase.

---

### 3.2 Manejo de datos con SQLite

SQLite será utilizado para almacenar información local relacionada con los usuarios y sus solicitudes de trabajo.

#### Datos sugeridos para Usuario

- `uid`: identificador generado por Firebase.
- `nombre`.
- `apellido`.
- `correo`.
- `rol`: Candidato o Entrevistador.
- `aniosExperiencia`.
- `tituloAcademico`.

#### Datos sugeridos para Solicitud de trabajo

- `id`.
- `candidatoId`.
- `ofertaId`.
- `resultado`: Pendiente, Aprobada o Rechazada.
- `fechaAplicacion`.
- `observaciones`.

#### Requerimientos

- Crear una base de datos local para perfiles y solicitudes.
- Guardar el perfil del usuario después del registro exitoso en Firebase.
- Consultar el perfil local después del inicio de sesión.
- Registrar solicitudes de candidatos a ofertas laborales.
- Actualizar el resultado de las solicitudes desde el rol Entrevistador.
- Mostrar al candidato el estado de sus aplicaciones.

---

### 3.3 Consumo de API REST con Retrofit

La aplicación debe consumir una API REST externa para obtener las ofertas laborales disponibles.

#### API base

```text
https://68163b7232debfe95dbdd500.mockapi.io/academic/v1/jobs
```

#### Requerimientos

- Configurar Retrofit en el proyecto.
- Crear el modelo de datos correspondiente a las ofertas laborales.
- Crear una interfaz de servicio para consumir el endpoint.
- Mostrar la información obtenida en una lista clara e intuitiva.
- Manejar estados de carga, error y datos vacíos.
- Permitir que el candidato seleccione una oferta y aplique a ella.

---

### 3.4 Filtrado de información por roles

El filtrado por roles será el eje principal de la aplicación. Después del inicio de sesión, la app debe identificar el rol del usuario y mostrar únicamente las opciones correspondientes.

#### Rol Candidato

El candidato podrá:

- Ver ofertas laborales disponibles.
- Aplicar a una oferta.
- Consultar sus aplicaciones.
- Ver el resultado de sus solicitudes.
- Cerrar sesión.

#### Rol Entrevistador

El entrevistador podrá:

- Ver solicitudes enviadas por candidatos.
- Aprobar solicitudes.
- Rechazar solicitudes.
- Agregar observaciones.
- Cerrar sesión.

#### Regla principal

El usuario no debe ver opciones que no correspondan a su rol. Por ejemplo, un candidato no debe poder aprobar solicitudes, y un entrevistador no necesita aplicar a ofertas.

---

## 4. Fases de desarrollo

## Fase 1: Configuración inicial del proyecto [COMPLETADA]

### Objetivo

Preparar el entorno base de la aplicación Android y definir la estructura inicial del proyecto.

### Tareas a realizar

- [x] Crear proyecto en Android Studio.
- [x] Definir si se usará Jetpack Compose o XML para la interfaz (Se usará XML).
- [x] Configurar dependencias principales (Room, Retrofit, Navigation, ViewBinding).
- [x] Agregar Firebase al proyecto Android.
- [x] Crear estructura de carpetas para separar autenticación, datos locales, consumo remoto, pantallas y lógica de negocio.

### Resultado esperado

Proyecto Android inicial configurado, con dependencias base listas para implementar Firebase Auth, SQLite y Retrofit.

---

## Fase 2: Implementación de Firebase Authentication [COMPLETADA]

### Objetivo

Permitir el registro, inicio de sesión, persistencia de sesión y cierre de sesión de usuarios.

### Tareas a realizar

- [x] Configurar Firebase en Android Studio.
- [x] Habilitar autenticación por correo y contraseña en Firebase Console.
- [x] Crear pantalla de Login (Diseño Claude).
- [x] Crear pantalla de Registro (Diseño Claude con Dropdown de roles).
- [x] Validar correo, contraseña y campos obligatorios.
- [x] Crear usuario en Firebase usando correo y contraseña.
- [x] Obtener el `uid` del usuario autenticado.
- [x] Implementar validación de sesión activa con `FirebaseAuth.getInstance().currentUser`.
- [x] Implementar cierre de sesión.

### Resultado esperado

El usuario puede registrarse, iniciar sesión, mantener la sesión activa al cerrar la app y cerrar sesión correctamente.

---

## Fase 3: Registro de perfil local con SQLite [COMPLETADA]

### Objetivo

Guardar la información del perfil del usuario en una base de datos local, asociándola al usuario autenticado en Firebase.

### Tareas a realizar

- [x] Crear tabla local de usuarios (UserEntity).
- [x] Definir modelo o entidad de usuario.
- [x] Guardar datos del perfil después del registro exitoso en Firebase.
- [x] Asociar el perfil al `uid` de Firebase.
- [x] Consultar el perfil local al iniciar sesión.
- [x] Obtener el rol del usuario desde SQLite.

### Resultado esperado

Cada usuario autenticado tendrá un perfil local con su rol correspondiente, permitiendo redirigirlo a la pantalla adecuada.

---

## Fase 4: Navegación y filtrado por roles [COMPLETADA]

### Objetivo

Redirigir al usuario a la experiencia correspondiente según su rol.

### Tareas a realizar

- [x] Crear pantalla principal o Home.
- [x] Consultar el rol del usuario autenticado.
- [x] Si el usuario es Candidato, mostrar opciones de ofertas laborales.
- [x] Si el usuario es Entrevistador, mostrar opciones de solicitudes recibidas.
- [x] Ocultar acciones no permitidas según el rol.
- [ ] Agregar navegación hacia “Mis aplicaciones” para candidatos.

### Resultado esperado

La aplicación presenta una experiencia diferenciada por rol, evitando que el usuario acceda a funciones que no le corresponden.

---

## Fase 5: Consumo de ofertas laborales con Retrofit [COMPLETADA]

### Objetivo

Obtener y mostrar las ofertas laborales disponibles desde la API REST externa.

### Tareas a realizar

- [x] Agregar dependencias de Retrofit.
- [x] Crear modelo de oferta laboral (`JobResponse`).
- [x] Crear interfaz del servicio API (`JobApiService`).
- [x] Configurar instancia de Retrofit (`RetrofitClient`).
- [x] Consumir el endpoint de ofertas laborales.
- [x] Mostrar las ofertas en una lista (`JobListFragment`).
- [x] Manejar errores de conexión.
- [x] Mostrar indicadores de carga.

### Resultado esperado

El candidato puede visualizar ofertas laborales actualizadas desde la API externa de forma clara y ordenada.

---

## Fase 6: Aplicación a ofertas laborales [COMPLETADA]

### Objetivo

Permitir que el candidato aplique a una oferta laboral y que dicha solicitud se guarde localmente.

### Tareas a realizar

- [x] Crear tabla local de solicitudes (`ApplicationEntity`).
- [x] Definir modelo o entidad de solicitud de trabajo.
- [x] Agregar botón “Aplicar” en cada oferta laboral.
- [x] Validar que el candidato no aplique duplicadamente a la misma oferta.
- [x] Guardar la solicitud con estado inicial “Pendiente”.
- [x] Registrar fecha de aplicación.
- [x] Asociar la solicitud al `uid` del candidato y al `id` de la oferta.

### Resultado esperado

El candidato puede aplicar a ofertas laborales y sus solicitudes quedan registradas en SQLite con estado inicial pendiente.

---

## Fase 7: Gestión de solicitudes por entrevistador [COMPLETADA]

### Objetivo

Permitir que el entrevistador revise solicitudes y defina su resultado.

### Tareas a realizar

- [x] Crear pantalla de solicitudes para entrevistador (`ReviewApplicationsFragment`).
- [x] Listar solicitudes registradas por candidatos.
- [x] Mostrar datos relevantes de la oferta aplicada.
- [x] Agregar acciones para aprobar o rechazar.
- [x] Permitir agregar observaciones.
- [x] Actualizar el estado de la solicitud en SQLite.

### Resultado esperado

El entrevistador puede aprobar o rechazar solicitudes, y los resultados quedan guardados localmente para que el candidato pueda consultarlos.

---

## Fase 8: Pantalla “Mis aplicaciones de trabajo”

### Objetivo

Permitir que el candidato consulte el estado de sus aplicaciones laborales.

### Tareas a realizar

- Crear pantalla “Mis aplicaciones”.
- Consultar solicitudes asociadas al `uid` del candidato autenticado.
- Mostrar oferta aplicada, fecha, resultado y observaciones.
- Diferenciar visualmente los estados Pendiente, Aprobada y Rechazada.

### Resultado esperado

El candidato puede visualizar el resultado de sus solicitudes de forma clara y comprensible.

---

## Fase 9: Mejora de UI/UX

### Objetivo

Diseñar una aplicación intuitiva, ordenada y agradable para el usuario.

### Tareas a realizar

- Diseñar formularios limpios y fáciles de completar.
- Usar mensajes de error claros.
- Mostrar indicadores de carga al consumir la API.
- Usar cards para representar ofertas y solicitudes.
- Aplicar jerarquía visual en títulos, botones y estados.
- Evitar pantallas saturadas de información.
- Usar colores o etiquetas para identificar estados:
  - Pendiente.
  - Aprobada.
  - Rechazada.
- Confirmar acciones importantes, como cerrar sesión o rechazar una solicitud.

### Resultado esperado

La aplicación será fácil de usar, con navegación clara, estados comprensibles y acciones visibles según el rol del usuario.

---

## 5. Flujo de trabajo general

```text
Inicio de la aplicación
        |
        v
Validar sesión Firebase
        |
        |-- No hay sesión --> Login / Registro
        |
        |-- Hay sesión --> Buscar perfil en SQLite
                            |
                            v
                    Validar rol del usuario
                            |
        ---------------------------------------------
        |                                           |
        v                                           v
  Rol Candidato                              Rol Entrevistador
        |                                           |
        v                                           v
Ver ofertas desde API                  Ver solicitudes registradas
        |                                           |
        v                                           v
Aplicar a oferta                       Aprobar / Rechazar solicitud
        |                                           |
        v                                           v
Guardar solicitud SQLite               Actualizar solicitud SQLite
        |
        v
Ver Mis aplicaciones
```

---

## 6. Resultado esperado final

Al finalizar el desarrollo, se espera contar con una aplicación Android funcional que cumpla con lo siguiente:

- Registro e inicio de sesión con Firebase Authentication.
- Persistencia de sesión activa.
- Cierre de sesión funcional.
- Registro de perfil local en SQLite.
- Diferenciación de funcionalidades por rol.
- Consumo de ofertas laborales desde API REST usando Retrofit.
- Aplicación de candidatos a ofertas laborales.
- Gestión de solicitudes por entrevistadores.
- Visualización del estado de aplicaciones por parte del candidato.
- Interfaz intuitiva, ordenada y fácil de usar.

---

## 7. Prioridades de implementación

Para desarrollar el proyecto de forma ordenada, se recomienda seguir este orden:

1. Configurar Firebase Authentication.
2. Crear pantallas de Login y Registro.
3. Guardar perfil de usuario en SQLite.
4. Implementar validación de sesión y navegación por rol.
5. Configurar Retrofit y consumir la API de ofertas.
6. Crear aplicación a ofertas y guardar solicitudes en SQLite.
7. Crear pantalla de solicitudes para entrevistador.
8. Crear pantalla de “Mis aplicaciones” para candidato.
9. Mejorar diseño visual, mensajes, navegación y experiencia de usuario.

---

## 8. Enfoque técnico recomendado

Se recomienda separar el proyecto en capas para mantener el código organizado:

```text
app
├── data
│   ├── local
│   │   ├── database
│   │   ├── dao
│   │   └── entities
│   ├── remote
│   │   ├── api
│   │   └── models
│   └── repository
│
├── ui
│   ├── auth
│   ├── home
│   ├── jobs
│   ├── applications
│   └── components
│
├── viewmodel
│
└── MainActivity.kt
```

Esta organización facilita el mantenimiento del proyecto, separando la lógica de autenticación, datos locales, consumo remoto y pantallas de usuario.

---

## 9. Criterios básicos de éxito

La aplicación puede considerarse completa si cumple con los siguientes criterios:

- Un usuario puede registrarse correctamente con un rol.
- El usuario puede iniciar sesión con Firebase.
- La app recuerda la sesión activa.
- El usuario es redirigido según su rol.
- El candidato puede ver ofertas desde la API.
- El candidato puede aplicar a una oferta.
- La solicitud queda guardada en SQLite.
- El entrevistador puede ver las solicitudes.
- El entrevistador puede aprobar o rechazar solicitudes.
- El candidato puede ver el resultado de sus aplicaciones.
- La interfaz es clara, ordenada e intuitiva.
