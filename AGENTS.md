# TswanFine project instructions

- Проект: Android-клиент TswanFine в `C:\TswanFine`.
- Строго запрещено запускать `gradle clean`, `cleanBuildCache`, `--rerun-tasks`, `--refresh-dependencies`, `--no-build-cache`, удалять/очищать `.cxx/`, `build/`, `.gradle/`, NDK-кэш, изменять/пересобирать C++/NDK код (`jni/`, `CMakeLists.txt`), делать `git clean` / `git reset --hard`, а также запускать сборку под все архитектуры сразу.
- Всегда выполнять только инкрементальную сборку `arm64-v8a` и обновлять `C:\TswanFine\dist\TswanFine.apk`.
- Точная безопасная инкрементальная команда сборки `arm64-v8a` (разрешено и нужно запускать автоматически сразу после завершения правок, БЕЗ запроса подтверждения «да»/«ок» у пользователя):
  ```powershell
  Set-Location C:\TswanFine
  $env:JAVA_HOME = 'C:\Users\ASUS\AppData\Local\Java\jdk-17'
  $env:ANDROID_HOME = 'C:\Users\ASUS\AppData\Local\Android\Sdk'
  $env:PATH = "$env:JAVA_HOME\bin;C:\Python311;$env:PATH"
  $env:GRADLE_OPTS = '-Xmx512m'
  & 'C:\Users\ASUS\.gradle\wrapper\dists\gradle-9.9.2-bin\97064c5p4ehinw82kldqczj5t\gradle-9.9.2\bin\gradle.bat' :TMessagesProj_AppStandalone:assembleAfatStandalone -x ':TMessagesProj:configureCMakeRelWithDebInfo[arm64-v8a]' -x ':TMessagesProj:buildCMakeRelWithDebInfo[arm64-v8a][tmessages.49,twidget]' '-Dorg.gradle.jvmargs=-Xmx5g -XX:MaxMetaspaceSize=1g -Dfile.encoding=UTF-8' --max-workers=2 --no-parallel --console=plain
  ```
- Для экономии лимитов искать код только внутри `TMessagesProj\src\main\java` и `TMessagesProj\src\main\res` через `rg`/`grep`. Не сканировать `jni/`, `build/`, `.gradle/`, `.cxx/`.
- Большие файлы (`ProfileActivity`, `ChatActivity`, `DialogCell`) читать строго по диапазонам строк, не целиком.

## Актуальное состояние и ветки
- База: Telegram 13.5.0 (API Layer 239), релизная линейка v2.0+.
- Основная ветка: `public-main` (синхронизирована с `tswanfine/main`). Новые правки и фиксы вести прямо в текущем рабочем дереве `C:\TswanFine` (не создавать лишние worktree без явного запроса).
- Неприкосновенно: ветка `backup/before-tg-13.5.0-20270101` и соседние проекты (`C:\TswanFinePC`, `C:\TswanBoost`, `C:\TswanFineIOS`).
- Режим работы: работать строго одному, без субагентов (если пользователь прямо не попросил обратное).

## Защита ПК (16 ГБ ОЗУ, без UAC) и правила сборки
- **Риск BSOD 0x133 при перегрузке:** никогда не запускать многопоточные сборки без ограничений.
- Штатная сборка Java/ресурсов (без NDK): если `jni/` не менялась, использовать ТОЛЬКО `assembleAfatStandalone` (жёстко ограничена `arm64-v8a`) с отключёнными задачами NDK и флагами `--max-workers=2 --no-parallel --console=plain` + `-Xmx5g`.
- Запрещено без разрешения: `gradle clean`, пересборка NDK/C++ без необходимости, запуск тяжёлых проверок во время этапа R8.
- Обязательная очистка ОЗУ: сразу после завершения сборки останавливать запущенный фоновый процесс Gradle (`--stop`), чтобы вернуть 3–5 ГБ памяти системе.
- Проверка артефакта: копировать итог в `dist\TswanFine.apk`, обновлять `dist\TswanFine.apk.sha256` и проверять подпись через `apksigner verify --print-certs` (в отчёт выводить только публичный SHA-256 отпечаток).

## Git, секреты и GitHub Releases
- 0 секретов: не читать, не выводить и не коммитить `*.jks`, `private.properties`, `local.properties`, пароли, токены и `API_HASH`.
- Лимит 100 МБ в Git: НИКОГДА не добавлять `dist\TswanFine.apk` и любые файлы >100 МБ в историю Git — APK прикрепляется исключительно к GitHub Releases.
- Чистота репозитория: перед коммитом обязательно удалять временные файлы (коллажи превью иконок/обоев, одноразовые `.py`-скрипты генерации, логи сборки).
- Релизы: перед публикацией или перевыпуском сверять формат тегов и имя APK-ассета через `gh release list --limit 5` (или GitHub API, если `gh` не установлен), чтобы не сломать встроенное автообновление.

## Защита от регрессий (НЕ ЛОМАТЬ)
- **Кружочки (`InstantCameraView2`):** сохранять живое превью камеры, фикс чёрного экрана в отправленных видеосообщениях, выбор форм (круг, сердечко, квадрат и др.), корректный отступ `1x` / `2x` от кнопки эффектов и привязку фокуса.
- **Камера вложений (`ChatAttachAlertPhotoLayout`):** оставлять строго ОДНУ панель зума (`FGLensSwitcher` / штатный ползунок), без дублирующей шкалы `-` / `+`. В полноэкранной камере декоративные эффекты (`TswanEffectsOverlay`) и лишнее частое размытие должны ставиться на паузу, чтобы не перегревать CPU.
- **Нижняя панель вложений (`ChatAttachAlert`):** не трогать без прямого запроса.

## Стандарты дизайна (раздел «Дизайн»)
- Иконки приложения: стиль уровня Chrome Cobalt / Obsidian Glass — объёмный 3D-самолётик с гранями, сгибом и бликами (~2/3 площади иконки), без плоских контуров и ретро-сеток; обязательно проверять читаемость на 48px. При удалении старых иконок всегда сохранять безопасный fallback на стандартную.
- Обои чатов: сохранять ID и позиции всех старых обоев (чтобы у пользователей не сбрасывался выбранный фон после обновления). Сложные градиенты, стекло и свечение пререндерить в компактный WebP (1080×1920), чтобы не грузить CPU/GPU в чатах и не раздувать APK.
