# Koin resuelve por tipo con reflexión mínima; se conservan los ViewModels del juego.
-keep class dev.pgm.game.presentation.viewmodel.** { *; }
-keepattributes *Annotation*

# WorkManager (lo trae play-services-ads) crea su base de datos Room por reflexión.
# Sin esto R8 elimina WorkDatabase_Impl y la app se cierra al arrancar en release.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class androidx.work.** { *; }
-dontwarn androidx.work.**
