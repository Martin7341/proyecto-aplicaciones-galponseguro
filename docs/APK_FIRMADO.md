# Cómo generar el APK firmado (IE 3.3.1)

## 1. Crear la llave (.jks) — una sola vez
Desde la raíz del proyecto:

```bash
keytool -genkeypair -v -keystore keystore/galponseguro.jks \
  -alias galponseguro -keyalg RSA -keysize 2048 -validity 10000
```
Te pedirá una clave y tus datos (nombre, organización, país). Anota la clave.

## 2. Configurar la firma
Copia `keystore.properties.example` como `keystore.properties` y completa:

```properties
storeFile=keystore/galponseguro.jks
storePassword=TU_CLAVE
keyAlias=galponseguro
keyPassword=TU_CLAVE
```
`app/build.gradle.kts` ya lee este archivo y aplica el `signingConfig` al build **release**.

> Para esta evaluación la rúbrica pide dejar el `.jks` y su configuración en el repositorio.
> Usa una llave creada solo para el curso. En un proyecto real **nunca** se sube una llave de publicación.

## 3. Generar el APK

**Terminal**
```bash
./gradlew assembleRelease          # Windows: gradlew.bat assembleRelease
```
Resultado: `app/build/outputs/apk/release/app-release.apk`

**Android Studio:** *Build → Generate Signed App Bundle / APK → APK → elegir `keystore/galponseguro.jks` → release*.

Copia el APK a `release/GalponSeguro-v1.0-firmado.apk` (reemplazando el anterior, que no incluía login ni roles) y súbelo al repositorio.

## 4. Verificar la firma
```bash
# apksigner está en <Android SDK>/build-tools/<versión>/
apksigner verify --verbose release/GalponSeguro-v1.0-firmado.apk
```
Debe decir `Verified using v2 scheme (APK Signature Scheme v2): true`.
Guarda una captura en `docs/img/apk-firmado.png` y otra del `.jks` en `docs/img/jks.png` para el README.

## 5. Probar el APK release
El release usa R8 (minificación). Instálalo en el emulador y prueba **todo el CRUD**:
```bash
adb install -r release/GalponSeguro-v1.0-firmado.apk
```
Las reglas que protegen Gson/Retrofit están en `app/src/main/keepRules/rules.keep`.
Si algo funciona en debug pero no en release, el problema casi siempre está en esas reglas.
