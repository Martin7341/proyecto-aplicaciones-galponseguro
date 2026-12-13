# GalponSeguro

App móvil Android (Kotlin + Jetpack Compose) para monitorear temperatura y humedad de galpones avícolas,
generar alertas automáticas y registrar acciones correctivas. Se conecta a **3 microservicios Spring Boot**
(galpones, alertas y usuarios/autenticación) y consume la **API externa Open-Meteo** para mostrar el clima exterior.

> Asignatura DSY1105 – Desarrollo de Aplicaciones Móviles · Evaluación Parcial 4

## 1. Nombre del proyecto
**GalponSeguro** – monitoreo y alertas para galpones.

## 2. Integrantes
| Integrante       | GitHub        | Responsabilidades principales |
|------------------|---------------|---|
| _Martin Mariñan_ | _@Martin7341_ | alertas-service, AlertaViewModel, AlertasScreen, API externa, firma del APK |
| _Isai Sepulveda_ | _@Isai683_    | galpones-service, GalponViewModel, HomeScreen, navegación, README |

Tablero Trello: _https://trello.com/invite/b/6ad95d95aec7a963dbed801f/ATTI1578ecaaf193675c13a35bb64a5f5b43CBA45FB9/galponseguro_.

## 3. Funcionalidades
- **Autenticación (usuarios-service):** inicio de sesión, registro de cuenta, recuperación de contraseña (código de 6 dígitos de 15 min, simulado porque no se envían correos) y modificación de perfil (nombre, correo y contraseña). La sesión se guarda localmente (DataStore) y se cierra desde el menú o el perfil.
- **4 roles con privilegios distintos** (ver sección *Roles y permisos*): Administrador, Supervisor, Operario y Veterinario. Menú, botones y pantallas cambian según el rol.
- **Administración de usuarios** (solo Administrador): lista usuarios, cambia su rol y los elimina.
- **Recursos nativos (4):** cámara, galería, **ubicación** (permiso en tiempo de ejecución; el clima se consulta en «Mi ubicación») y **vibración** cuando un galpón pasa a Crítico.
- **Animaciones:** transiciones entre pantallas (fade + slide), Crossfade login/app, entrada animada del logo, cambio animado de color de estado, `animateItem`/`animateContentSize` en listas y tarjetas, mensajes con `AnimatedVisibility`.
- **Identidad visual propia:** logo, ícono de la app, paleta verde/ámbar y nombre propios (sin color dinámico del sistema).
- **Galpones (CRUD completo):** listar, crear, editar y eliminar galpones contra `galpones-service`.
- **Mediciones:** botones Temp ±1 °C y Hum ±5 % que actualizan el galpón en el servidor; el estado (Normal / Advertencia / Crítico) cambia de color.
- **Alertas automáticas:** al pasar un galpón a *Crítico* la app registra una alerta en `alertas-service`.
- **Alertas (CRUD):** listar, registrar/editar la acción correctiva (responsable, descripción, foto de cámara o galería) y eliminar.
- **Caché offline:** las alertas se guardan en Room; sin conexión se muestran los últimos datos sincronizados.
- **Clima exterior (API externa):** tarjeta con temperatura, humedad y viento de Santiago desde Open-Meteo, independiente de los datos propios.
- Estados de carga, mensajes de error con reintento, validación visual en formularios y diseño adaptable (1 o 2 columnas).

## Roles y permisos
| Permiso | Administrador | Supervisor | Operario | Veterinario |
|---|:-:|:-:|:-:|:-:|
| Ver galpones y alertas | ✅ | ✅ | ✅ | ✅ |
| Ajustar mediciones (Temp/Hum) | ✅ | ✅ | ✅ | ❌ |
| Registrar acción correctiva (foto) | ✅ | ✅ | ✅ | ✅ |
| Crear / editar / eliminar galpones | ✅ | ✅ | ❌ | ❌ |
| Eliminar alertas | ✅ | ✅ | ❌ | ❌ |
| Gestionar usuarios y roles | ✅ | ❌ | ❌ | ❌ |

Implementación POO: `Rol` es una **clase sellada** con 4 subclases (`Administrador`, `Supervisor`, `Operario`, `Veterinario`) → **herencia**; cada una implementa `descripcion` y `bienvenida()` y `Administrador` sobrescribe `puede()` → **polimorfismo**. Los errores usan la jerarquía `AppException` (manejo de excepciones). Archivos: `data/model/Rol.kt`, `data/model/AppException.kt`. En el backend, las excepciones heredan de `UsuarioException` y el `GlobalExceptionHandler` las trata de forma polimórfica.

**Cuentas de prueba** (se crean al iniciar `usuarios-service` con la base vacía):
| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@galponseguro.cl | Admin1234 |
| Supervisor | supervisor@galponseguro.cl | Super1234 |
| Operario | operario@galponseguro.cl | Opera1234 |
| Veterinario | vet@galponseguro.cl | Vet12345 |

## Almacenamiento local vs. externo
| Dato | Dónde | Por qué |
|---|---|---|
| Usuarios, contraseñas (hash BCrypt), roles | H2 de `usuarios-service` (externo) | Fuente de verdad y seguridad: nunca se guardan contraseñas en el teléfono |
| Galpones | H2 de `galpones-service` (externo) | Datos compartidos entre todos los usuarios |
| Alertas | H2 de `alertas-service` (externo) + **Room** (caché local) | Permite ver el historial sin conexión |
| Sesión (token, nombre, correo, rol) | **DataStore** (local) | Mantener la sesión iniciada al cerrar la app |

## 4. Endpoints utilizados

### Microservicio `galpones-service` — `http://localhost:8081` (emulador: `10.0.2.2:8081`)
| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| GET | `/api/galpones` | Lista galpones | 200 |
| GET | `/api/galpones/{id}` | Obtiene un galpón | 200 / 404 |
| POST | `/api/galpones` | Crea (`nombre`, `temperatura`, `humedad`) | 201 / 400 |
| PUT | `/api/galpones/{id}` | Actualiza | 200 / 400 / 404 |
| DELETE | `/api/galpones/{id}` | Elimina | 204 / 404 |

### Microservicio `alertas-service` — `http://localhost:8082` (emulador: `10.0.2.2:8082`)
| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| GET | `/api/alertas` | Lista alertas (más nuevas primero) | 200 |
| GET | `/api/alertas/{id}` | Obtiene una alerta | 200 / 404 |
| POST | `/api/alertas` | Crea alerta | 201 / 400 |
| PUT | `/api/alertas/{id}` | Actualiza (marcar atendida, responsable, acción) | 200 / 400 / 404 |
| DELETE | `/api/alertas/{id}` | Elimina | 204 / 404 |

Cada microservicio tiene su propia base de datos **H2 en archivo** (`backend/<servicio>/data/`), consola en `/h2-console`.

### Microservicio `usuarios-service` — `http://localhost:8083` (emulador: `10.0.2.2:8083`)
Las rutas protegidas reciben `Authorization: Bearer <token>` (el token lo entrega el login).
| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| POST | `/api/auth/registro` | Crea cuenta (siempre OPERARIO; solo un admin puede indicar otro rol) | 201 / 400 / 409 |
| POST | `/api/auth/login` | Inicia sesión → `{token, usuario}` | 200 / 401 |
| POST | `/api/auth/logout` | Invalida el token | 204 / 401 |
| POST | `/api/auth/recuperar` | Genera código de recuperación (simulado) | 200 / 404 |
| POST | `/api/auth/restablecer` | Cambia la contraseña con el código | 200 / 400 |
| GET | `/api/usuarios/me` | Perfil del usuario autenticado | 200 / 401 |
| PUT | `/api/usuarios/me` | Edita nombre, correo y contraseña | 200 / 400 / 409 |
| GET | `/api/usuarios` | Lista usuarios (**solo Administrador**) | 200 / 401 / 403 |
| PUT | `/api/usuarios/{id}/rol` | Cambia el rol (**solo Administrador**) | 200 / 403 / 404 |
| DELETE | `/api/usuarios/{id}` | Elimina usuario (**solo Administrador**) | 204 / 403 / 404 |

> Alcance de seguridad: `usuarios-service` valida token y rol; `galpones-service` y `alertas-service` no validan el token (los privilegios sobre galpones/alertas se aplican en la app). Es una simplificación académica.

### API externa — Open-Meteo (sin API key)
`GET https://api.open-meteo.com/v1/forecast?latitude=-33.4489&longitude=-70.6693&current=temperature_2m,relative_humidity_2m,wind_speed_10m`

## 5. Pasos para ejecutar

**Requisitos:** JDK 17, Maven 3.9+ (o IntelliJ), Android Studio (versión que soporte AGP 9.4), emulador con API 24+.

1. **Levantar los microservicios** (3 terminales):
   ```bash
   cd backend/galpones-service && mvn spring-boot:run     # puerto 8081
   cd backend/alertas-service  && mvn spring-boot:run     # puerto 8082
   cd backend/usuarios-service && mvn spring-boot:run     # puerto 8083
   ```
   Verifica en el navegador: <http://localhost:8081/api/galpones> (trae 3 galpones de ejemplo).
2. **Abrir el proyecto** en Android Studio, esperar *Gradle Sync* y ejecutar en un emulador (`app`).
   - Ubicación en emulador: *Extended controls → Location* para fijar un punto.
   - Teléfono físico: cambia las URLs en `data/remote/RetrofitClient.kt` por la IP de tu PC y agrégala en `res/xml/network_security_config.xml`.
3. **Pruebas unitarias y cobertura:**
   ```bash
   ./gradlew testDebugUnitTest                 # ejecuta las pruebas (JUnit 5)
   ./gradlew jacocoUnitTestReport              # reporte HTML en app/build/reports/jacoco/jacocoUnitTestReport/html/index.html
   ./gradlew jacocoCoverageVerification80      # falla si la cobertura de la lógica es < 80 %
   cd backend/galpones-service && mvn test     # pruebas de los microservicios (idem alertas-service y usuarios-service)
   ```
4. **APK firmado:** ver [`docs/APK_FIRMADO.md`](docs/APK_FIRMADO.md). APK final en `release/GalponSeguro-v1.0-firmado.apk`.

### Arquitectura (MVVM)
```
app/src/main/java/com/example/galponseguro/
├── data/
│   ├── model/        Galpon, Alerta (Room), Rol (sellada), Usuario/Sesion, AppException, DTOs, Mappers
│   ├── local/        AlertaDao, AppDatabase (Room)
│   ├── remote/       GalponApi, AlertaApi, UsuarioApi, ClimaApi, RetrofitClient
│   └── repository/   Galpon / Alerta / Clima / Usuario / Sesion (DataStore)
├── ui/
│   ├── screen/       Login, Registro, Recuperar, Home, GalponForm, Alertas, Accion, Usuarios, Perfil
│   ├── components/   CampoTexto, CampoPassword, LogoGalpon, RolChip
│   ├── viewmodel/    ViewModels con StateFlow (uiState) + Validaciones
│   └── navigation/   AppNavigation (auth / principal según sesión y rol), AppRoutes
├── AppContainer.kt   inyección manual de dependencias
└── MainActivity.kt   AppViewModelFactory (ViewModelProvider.Factory)
backend/
├── galpones-service/ Spring Boot + JPA + H2
├── alertas-service/  Spring Boot + JPA + H2
└── usuarios-service/ Spring Boot + JPA + H2 + BCrypt
```

## 6. Captura del APK firmado y `.jks`
| APK firmado (`apksigner verify`) | Llave `keystore/galponseguro.jks` |
|---|---|
| ![APK firmado](docs/img/apk-firmado.png) | ![jks](docs/img/jks.png) |

> Llave creada solo para fines académicos. Archivos: `keystore/galponseguro.jks`, `keystore.properties`.

## Evidencia de trabajo en equipo
- Tablero Trello: [`docs/TRELLO.md`](docs/TRELLO.md) (plantilla) + capturas en `docs/img/trello-*.png`.
- Convención de commits y ramas: [`docs/COMMITS.md`](docs/COMMITS.md).
