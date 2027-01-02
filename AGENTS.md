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
  & 'C:\Users\ASUS\.gradle\wrapper\dists\gradle-9.9.2-bin\97064c5p4ehinw82kldqczj5t\gradle-9.9.2\bin\gradle.bat' :TMessagesProj_AppStandalone:assembleAfatStandalone --console=plain
  ```
- Для экономии лимитов искать код только внутри `TMessagesProj\src\main\java` и `TMessagesProj\src\main\res` через `rg`/`grep`. Не сканировать `jni/`, `build/`, `.gradle/`, `.cxx/`.
- Большие файлы (`ProfileActivity`, `ChatActivity`, `DialogCell`) читать строго по диапазонам строк, не целиком.
