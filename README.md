# TBankClone (Android / Kotlin / Jetpack Compose)

Полный проект Android-приложения с визуальным стилем Т-Банка.

## Сборка APK

### Вариант 1: Android Studio
1. Распакуйте архив `TBankClone-Android.zip`.
2. Откройте папку `TBankClone` в **Android Studio** (Ladybug / Meerkat или новее, JDK 17).
3. Дождитесь завершения Gradle Sync.
4. Нажмите **Run** для запуска на эмуляторе/смартфоне или **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.
   Готовый APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

### Вариант 2: Сборка в облаке через GitHub Actions (без Android Studio)
1. Загрузите содержимое папки `TBankClone` в новый репозиторий на GitHub.
2. Откройте вкладку **Actions -> Build Debug APK**.
3. Скачайте готовый файл `TBankClone-debug-apk` из секции **Artifacts**.

## Вход в приложение
* ПИН-код по умолчанию: `1234` (либо нажатие на иконку отпечатка пальца).
