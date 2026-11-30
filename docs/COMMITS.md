# Plan de commits y ramas (IE 3.3.2)

La rúbrica pide ver **commits técnicos de cada integrante**, tanto en la app como en los microservicios.

## Configuración (cada integrante, en su PC)
```bash
git config user.name  "Nombre Apellido"
git config user.email "correo-asociado-a-tu-github@..."
```
El correo debe coincidir con el de tu cuenta de GitHub, o los commits no aparecerán a tu nombre.

## Ramas
`main` (estable) · `feature/backend-galpones` · `feature/backend-alertas` · `feature/app-retrofit` ·
`feature/app-ui` · `feature/tests` · `feature/release-apk`

Trabaja en ramas y une con Pull Request a `main`; la revisión del compañero queda como evidencia.

## Formato de mensajes
`tipo(alcance): descripción` — por ejemplo:
```
feat(backend): agrega CRUD de galpones con validaciones
feat(app): conecta HomeScreen con galpones-service via Retrofit
feat(app): consume Open-Meteo y muestra ClimaCard
test(viewmodel): prueba generación de alerta al pasar a crítico
fix(nav): corrige parámetro onIrAlertas en HomeScreen
build(release): configura signingConfig con keystore.properties
docs(readme): agrega endpoints y pasos de ejecución
```

## Reparto sugerido (mismo orden que el tablero Trello)
| Integrante A | Integrante B |
|---|---|
| alertas-service | galpones-service |
| AlertaRepository + AlertaViewModel | GalponRepository + GalponViewModel |
| AlertasScreen + AccionScreen | HomeScreen + GalponFormScreen + navegación |
| API externa (Clima) | Tests de repositorios y validaciones |
| Tests de ViewModels | README y verificación del APK release |
| keystore + APK firmado | Reporte de cobertura |

## ⚠️ Fecha límite
Si se detectan cambios en el repositorio **después de la fecha límite**, la nota es 1.0 grupal e individual.
Haz el último commit antes del plazo y **no vuelvas a hacer push**.
