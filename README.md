# GalponSeguro

App móvil Android (Kotlin + Jetpack Compose) para monitorear temperatura y humedad de galpones avícolas,
generar alertas automáticas y registrar acciones correctivas. Se conecta a **2 microservicios Spring Boot**
y consume la **API externa Open-Meteo** para mostrar el clima exterior.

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
- **Galpones (CRUD completo):** listar, crear, editar y eliminar galpones contra `galpones-service`.
- **Mediciones:** botones Temp ±1 °C y Hum ±5 % que actualizan el galpón en el servidor; el estado (Normal / Advertencia / Crítico) cambia de color.
- **Alertas automáticas:** al pasar un galpón a *Crítico* la app registra una alerta en `alertas-service`.
- **Alertas (CRUD):** listar, registrar/editar la acción correctiva (responsable, descripción, foto de cámara o galería) y eliminar.
- **Caché offline:** las alertas se guardan en Room; sin conexión se muestran los últimos datos sincronizados.
- **Clima exterior (API externa):** tarjeta con temperatura, humedad y viento de Santiago desde Open-Meteo, independiente de los datos propios.
- **Perfil:** nombre y correo validados, guardados con DataStore.
- Estados de carga, mensajes de error con reintento, validación visual en formularios y diseño adaptable (1 o 2 columnas).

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

### API externa — Open-Meteo (sin API key)
`GET https://api.open-meteo.com/v1/forecast?latitude=-33.4489&longitude=-70.6693&current=temperature_2m,relative_humidity_2m,wind_speed_10m`

## 5. Pasos para ejecutar

**Requisitos:** JDK 17, Maven 3.9+ (o IntelliJ), Android Studio (versión que soporte AGP 9.4), emulador con API 24+.

1. **Levantar los microservicios** (2 terminales):
   ```bash
   cd backend/galpones-service && mvn spring-boot:run     # puerto 8081
   cd backend/alertas-service  && mvn spring-boot:run     # puerto 8082
   ```
   Verifica en el navegador: <http://localhost:8081/api/galpones> (trae 3 galpones de ejemplo).
2. **Abrir el proyecto** en Android Studio, esperar *Gradle Sync* y ejecutar en un emulador (`app`).
   - Teléfono físico: cambia las URLs en `data/remote/RetrofitClient.kt` por la IP de tu PC y agrégala en `res/xml/network_security_config.xml`.
3. **Pruebas unitarias y cobertura:**
   ```bash
   ./gradlew testDebugUnitTest                 # ejecuta las pruebas (JUnit 5)
   ./gradlew jacocoUnitTestReport              # reporte HTML en app/build/reports/jacoco/jacocoUnitTestReport/html/index.html
   ./gradlew jacocoCoverageVerification80      # falla si la cobertura de la lógica es < 80 %
   cd backend/galpones-service && mvn test     # pruebas de los microservicios
   ```
4. **APK firmado:** ver [`docs/APK_FIRMADO.md`](docs/APK_FIRMADO.md). APK final en `release/GalponSeguro-v1.0-firmado.apk`.

### Arquitectura (MVVM)
```
app/src/main/java/com/example/galponseguro/
├── data/
│   ├── model/        Galpon, Alerta (Room), DTOs, Mappers
│   ├── local/        AlertaDao, AppDatabase (Room)
│   ├── remote/       GalponApi, AlertaApi, ClimaApi, RetrofitClient
│   └── repository/   Galpon / Alerta / Clima / Preferencias
├── ui/
│   ├── screen/       Home, GalponForm, Alertas, Accion, Perfil
│   ├── viewmodel/    ViewModels con StateFlow (uiState) + Validaciones
│   └── navigation/   AppNavigation, AppRoutes
├── AppContainer.kt   inyección manual de dependencias
└── MainActivity.kt   AppViewModelFactory (ViewModelProvider.Factory)
backend/
├── galpones-service/ Spring Boot + JPA + H2
└── alertas-service/  Spring Boot + JPA + H2
```

## 6. Captura del APK firmado y `.jks`
| APK firmado (`apksigner verify`) | Llave `keystore/galponseguro.jks` |
|---|---|
| ![APK firmado](docs/img/apk-firmado.png) | ![jks](docs/img/jks.png) |

> Llave creada solo para fines académicos. Archivos: `keystore/galponseguro.jks`, `keystore.properties`.

## Evidencia de trabajo en equipo
- Tablero Trello: [`docs/TRELLO.md`](docs/TRELLO.md) (plantilla) + capturas en `docs/img/trello-*.png`.
- Convención de commits y ramas: [`docs/COMMITS.md`](docs/COMMITS.md).
