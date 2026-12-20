# BenchRemote — control Android desde PC/movil por web
- Pantalla con app cerrada: `CaptureService` foreground service + MediaProjection (obligatorio en Android 14).
- Control tactil/musica: `RemoteAccessibilityService` (dispatchGesture) + `MediaCtl` (AudioManager dispatchMediaKeyEvent).
- Cifrado: video DTLS-SRTP de WebRTC (E2E movil<->navegador); signaling WSS/TLS; comandos `Crypto.kt` AES-256-GCM con clave PBKDF2(sala) para cifrar el canal de control `cmd` si lo activas en ambos extremos.
## Uso
1. `cd server && npm i && openssl req -x509 -newkey rsa:2048 -keyout key.pem -out cert.pem -days 365 -nodes -subj "/CN=192.168.1.10" && node signaling.mjs`
2. Abre `https://192.168.1.10:8443` en PC/movil (acepta el cert autofirmado).
3. Android: abre la app en Android Studio, Build APK, instala, activa Accesibilidad, acepta grabacion, pon mismo WSS y sala.
Build: `./gradlew assembleDebug` (requiere Android SDK 34 + JDK17).

## GitHub Actions
- `.github/workflows/build-apk.yml`: en cada push/PR que toque `android-app/` compila Debug+Release, sube los APK como artifact y, si es un tag `v*`, los adjunta a una GitHub Release.
- `.github/workflows/web-and-server.yml`: en push a `main` publica `public/` en GitHub Pages y construye/pushes el server como imagen Docker a GHCR (`ghcr.io/<owner>/benchremote-server:latest`). Para desplegarlo: `docker pull ghcr.io/<owner>/benchremote-server:latest && docker run -p 8443:8443 -v $PWD/certs:/app/certs ghcr.io/<owner>/benchremote-server:latest` (sin volumen genera cert autofirmado).
- Requiere en el repo: Settings > Pages > Source: GitHub Actions.
