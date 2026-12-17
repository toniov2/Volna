# Волна Audio Client (v1.0 Beta)

**Волна** — нативный Android-аудиоплеер в эстетике Material 3 Expressive на базе Media3 ExoPlayer, 64-битного DSP-движка и локальной Hi-Res медиатеки с поддержкой Spotify OAuth 2.0 PKCE.

🌐 **GitHub Pages витрина:** откройте **Settings → Pages** в репозитории GitHub и выберите ветку `main` (каталог `/ (root)` или `/docs`) — в корне и в папке `docs/` уже лежит готовый сайт приложения `index.html`.

---

## Основные возможности

- **Hi-Res аудиодвижок (Media3 ExoPlayer):** поддержка `FLAC`, `WAV`, `OPUS`, `OGG`, `MP3`, прямая маршрутизация USB DAC, gapless-переходы и повтор фрагмента `A–B`.
- **10-полосный 64-bit DSP:** пресеты эквалайзера, Bass Boost, Virtualizer и профили под Bluetooth-гарнитуры.
- **Локальный сканер и тексты `.lrc`:** глубокий обход папок (SAF), быстрая батч-индексация в Room, компактные значки офлайн-треков и синхронизированные тексты.
- **Плавный интерфейс и живой блюр:** оптимизированный `RenderEffect` с троттлингом кадров, плавные переходы между экранами и вкладками, анимация обложки плейлиста при паузе.
- **Spotify OAuth 2.0 PKCE:** подключение без собственного бэкенда (`volna://spotify-callback`) с возможностью указать Client ID прямо в настройках приложения.
- **4 виджета Glance:** `4×1`, `4×2`, квадратный `2×2` и быстрые миксы.

---

## Настройка Spotify PKCE

1. Создайте приложение на [Spotify Developer Dashboard](https://developer.spotify.com/dashboard).
2. Добавьте Redirect URI:
   ```text
   volna://spotify-callback
   ```
3. Введите ваш `Client ID` прямо в **Настройки → Аккаунты → Войти в Spotify** в приложении (или добавьте в `.env` перед сборкой):
   ```env
   SPOTIFY_CLIENT_ID=your_spotify_client_id
   ```

---

## Локальная сборка и тесты

```bash
# Запустить модульные и Robolectric тесты
./gradlew :app:testDebugUnitTest

# Собрать Debug APK
./gradlew assembleDebug
```

Готовый APK появится по пути `app/build/outputs/apk/debug/app-debug.apk`.
