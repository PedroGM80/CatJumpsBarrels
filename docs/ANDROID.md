# Versión Android

App nativa en `androidApp/`, gratis y con anuncios intersticiales de AdMob.

## Estructura
- Todos los módulos KMP tienen objetivo `android` (plugin `com.android.kotlin.multiplatform.library`).
- `gameShell/`: interfaz común a web y Android (menú, partida, controles táctiles). Lo que cambia por plataforma va en `GamePlatform`.
- `androidApp/`: `MainActivity`, `AndroidPlatform` y `AdManager` (UMP + intersticial al acabar la partida).
- Actuals de Android: `DataStorage` (SharedPreferences), audio con `AudioTrack`, imágenes con `BitmapFactory`.

## Anuncios
- Depuración: IDs de prueba de Google y un intervalo de 20 s entre anuncios.
- Versión: como mucho un anuncio cada 3 minutos, con los IDs reales de `androidApp/build.gradle.kts`.
- AdMob: app `ca-app-pub-5136674103545496~3820819644`, bloque intersticial «Fin de partida» `ca-app-pub-5136674103545496/3411745204`.

## Firma
La clave de subida no va en el repo. En `~/.gradle/gradle.properties`:

```
catjump.keystore.file=/ruta/a/catjump-upload.jks
catjump.keystore.alias=upload
catjump.keystore.password=...
catjump.keystore.keyPassword=...
```

## Compilar y probar
```
./gradlew :androidApp:assembleDebug     # APK de prueba
./gradlew :androidApp:bundleRelease     # AAB para Google Play
```

Política de privacidad: https://pedrogm80.github.io/policies/catjump/
