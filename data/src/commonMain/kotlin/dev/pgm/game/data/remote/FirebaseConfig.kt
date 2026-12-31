package dev.pgm.game.data.remote

/**
 * Proyecto de Firebase de CatJumpBarrels. La API key web de Firebase no es secreta: va dentro del
 * juego en todas las plataformas. Está restringida en Google Cloud a Identity Toolkit, Secure Token
 * y Firestore, y lo que protege los datos son las reglas de firebase/firestore.rules.
 */
object FirebaseConfig {
    const val API_KEY: String = "AIzaSyBAwfxkDrkTziTmq6rY6zVhQ4Nz8DciGt8"
    const val PROJECT_ID: String = "catjump-teckelsoft"
}
