# Game Booster

App Android (Kotlin + Jetpack Compose) que optimiza la experiencia al jugar, usando solo APIs oficiales (sin root).

## Funciones actuales
- Lanzador de juegos instalados
- Modo No molestar automático al abrir un juego marcado
- Servicio en primer plano que detecta la app activa

## Hoja de ruta
- [ ] Monitor en pantalla (FPS, temperatura, batería)
- [ ] Aviso de throttling con la Thermal API
- [ ] Perfiles por juego (rendimiento / ahorro)
- [ ] Historial de temperatura y FPS

## Compilar
- **Android Studio:** File → Open → ejecutar en un móvil con Android 8+.
- **GitHub Actions:** cada push a `main` genera el APK. Descárgalo en *Actions → último run → Artifacts*.

## Permisos
- Acceso a No molestar (`NotificationManager`)
- Acceso de uso (`PACKAGE_USAGE_STATS`)

## Licencia
MIT
