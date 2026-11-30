# Tablero Trello — GalponSeguro (IE 3.3.2)

Crea un tablero **GalponSeguro – DSY1105** con estas 5 listas y agrega al docente como miembro.

`Backlog` → `En progreso` → `En revisión` → `Hecho` → `Entrega final`

**Etiquetas:** 🟦 App móvil · 🟩 Backend · 🟨 Pruebas · 🟪 Documentación · 🟥 Entrega
**Miembros:** Integrante A (A) e Integrante B (B). Cada tarjeta lleva un responsable, fecha límite y checklist.

| # | Tarjeta | Resp. | Etiqueta | Indicador |
|---|---------|:----:|----------|-----------|
| 1 | Configurar repositorio GitHub, ramas y `.gitignore` | A | 🟪 | 3.3.2 |
| 2 | Configurar Gradle (Retrofit, JUnit 5, MockK, Kotest) y Manifest | A | 🟦 | 3.1.1 |
| 3 | Microservicio **galpones-service**: entidad, repositorio, service, controller | B | 🟩 | 3.1.2 |
| 4 | Microservicio **alertas-service**: entidad, repositorio, service, controller | A | 🟩 | 3.1.2 |
| 5 | Validaciones Bean Validation y manejo de errores 404/400 en ambos servicios | B | 🟩 | 3.1.2 |
| 6 | Tests MockMvc de ambos microservicios | A | 🟨 | 3.1.2 |
| 7 | Capa `data/remote`: `GalponApi`, `AlertaApi`, `RetrofitClient` | B | 🟦 | 3.1.3 |
| 8 | Capa `data/repository`: Galpon / Alerta (con caché Room) | A | 🟦 | 3.1.3 |
| 9 | `GalponViewModel` + CRUD de galpones | B | 🟦 | 3.1.3 |
| 10 | `AlertaViewModel` + acción correctiva (UPDATE/DELETE) | A | 🟦 | 3.1.3 |
| 11 | Pantalla Home + formulario de galpón | B | 🟦 | 3.1.1 |
| 12 | Pantalla Alertas + formulario de acción + cámara/galería | A | 🟦 | 3.1.1 |
| 13 | Navegación (Drawer + BottomBar) sin errores | B | 🟦 | 3.1.1 |
| 14 | API externa Open-Meteo: `ClimaApi`, `ClimaRepository`, `ClimaViewModel`, `ClimaCard` | A | 🟦 | 3.1.4 |
| 15 | Pruebas unitarias de Repositories | B | 🟨 | 3.2.1 |
| 16 | Pruebas unitarias de ViewModels | A | 🟨 | 3.2.1 |
| 17 | Pruebas de validaciones y mappers + reporte JaCoCo ≥ 80 % | B | 🟨 | 3.2.1 |
| 18 | Generar `.jks`, configurar `signingConfig` y APK release firmado | A | 🟥 | 3.3.1 |
| 19 | Probar APK release (R8) con los microservicios activos | B | 🟥 | 3.3.1 |
| 20 | README con las 6 secciones + capturas (APK firmado y .jks) | B | 🟪 | 3.3.2 |
| 21 | Subir código a AVA (un integrante) y activar enlace individual (ambos) | A + B | 🟥 | — |

## Cómo usarlo para que cuente como evidencia
- Mueve cada tarjeta entre listas **a medida que trabajas** (no todas el último día).
- Cada tarjeta enlaza su Pull Request o commit de GitHub.
- Reparte el trabajo de forma equilibrada: la rúbrica penaliza la "participación desigual".
- Antes de entregar, toma capturas del tablero (con fechas de actividad) y guárdalas en `docs/img/trello-*.png`.
