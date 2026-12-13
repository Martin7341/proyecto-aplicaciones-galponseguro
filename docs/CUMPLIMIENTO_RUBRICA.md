# Checklist de la rúbrica (EFT DSY1105)

| Indicador | Dónde está | Estado |
|---|---|---|
| IE1.3.1 POO (clases, herencia, polimorfismo, excepciones) | `data/model/Rol.kt` (sellada + 4 subclases, `puede()` sobrescrito), `data/model/AppException.kt`; backend: `exception/UsuarioException` + subclases; pruebas `RolTest` | ✅ |
| IE2.3.1 Modularidad + persistencia local | MVVM (`data/ui`), Room (alertas), DataStore (sesión) | ✅ |
| IE2.3.2 GitHub + Trello | `docs/TRELLO.md`, `docs/COMMITS.md` | ⚠️ **Debes** hacer commits de ambos y capturas del tablero (`docs/img/trello-*.png`) |
| IE2.4.1 ≥ 2 recursos nativos | Cámara, galería (`AccionScreen`), ubicación (`util/Ubicacion.kt`, `HomeScreen`), vibración (`util/VibradorAlerta.kt`) | ✅ |
| IE3.1.1 App completa (pantallas, formularios, flujos) | Login, Registro, Recuperar, Home, GalponForm, Alertas, Accion, Usuarios, Perfil | ✅ |
| IE3.1.2 Microservicios | `galpones-service`, `alertas-service`, `usuarios-service` (H2 + endpoints + tests MockMvc) | ✅ |
| IE3.1.3 API externa | Open-Meteo con Retrofit (`ClimaApi`) | ✅ |
| IE3.2.1 Pruebas ≥ 80 % | `./gradlew jacocoCoverageVerification80` | ⚠️ **Ejecútalo** y guarda captura del reporte |
| IE3.3.1 APK firmado + `.jks` | `release/`, `keystore/`, `docs/APK_FIRMADO.md` | ⚠️ **Debes regenerar el APK** (el anterior no incluye login/roles) |
| Requisitos mínimos: 4 roles, login/registro/recuperar/perfil, animaciones, logo/colores propios, estado desacoplado | ver README | ✅ |

## Antes de entregar
1. Levanta los 3 microservicios y prueba cada rol en el emulador.
2. `./gradlew testDebugUnitTest jacocoCoverageVerification80` y `mvn test` en cada servicio.
3. `./gradlew assembleRelease` → copia el APK a `release/GalponSeguro-v1.0-firmado.apk` (reemplaza el anterior) y prueba el APK release.
4. Captura pantallas a `docs/img/` (`apk-firmado.png`, `jks.png`, `trello-*.png`).
5. Último push **antes** de la fecha límite; después no toques el repositorio.
