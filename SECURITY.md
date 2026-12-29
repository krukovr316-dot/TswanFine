# Политика безопасности и прозрачности TswanFine

**TswanFine** (`com.tswan.fine`) — открытый неофициальный клиент Telegram для Android на базе [Finegram](https://github.com/Th3Nekit/Finegram) `2.3.0` / [Telegram for Android](https://github.com/DrKLO/Telegram) `13.4.6`.

---

## Заявление о безопасности

- **100% открытый исходный код** — все изменения и дополнительные модули опубликованы в этом репозитории под лицензией GNU GPL v2.0+.
- **Без стиллеров и скрытой телеметрии** — в коде TswanFine нет кражи сессий (`auth_key`), отправки переписок, контактов или файлов третьим лицам, скрытой телеметрии, майнеров, трекеров и сторонних бэкенд-серверов.
- **Прямое подключение к официальным серверам Telegram** — авторизация, переписка, звонки и медиа работают через стандартный протокол MTProto напрямую к официальным дата-центрам Telegram.
- **Локальное хранение данных** — удалённые сообщения, история правок, локальные закрепы, сохранённые одноразовые медиа, индивидуальная скорость треков и настройки внешнего вида хранятся только локально на устройстве пользователя.
- **Локальный краш-лог без отправки в сеть** — при неперехваченном падении `TswanCrashLogger` сохраняет стектрейс и базовую информацию об устройстве/версии Android в `Android/data/com.tswan.fine/files/tswanfine_last_crash.txt` (без запроса лишних разрешений) и **никуда его не отправляет** — файл нужен только если пользователь сам решит приложить его к баг-репорту.

---

## Все кастомные модули `tswan/`

Любой разработчик может за пару минут проверить все добавленные файлы в каталоге [`TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/`](https://github.com/krukovr316-dot/TswanFine/tree/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan):

| Файл | Назначение |
| :--- | :--- |
| [`TswanAccountsBottomSheet.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanAccountsBottomSheet.java) | Панель быстрого переключения до 50 аккаунтов с бейджами непрочитанных |
| [`TswanAppearanceConfig.kt`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanAppearanceConfig.kt) | Хранение и применение акцентов, поверхностей, стилей пузырей, цветов профиля и параметров интерфейса в `SharedPreferences` |
| [`TswanCrashLogger.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanCrashLogger.java) | Лёгкий локальный обработчик падений, записывающий `tswanfine_last_crash.txt` в папку приложения без сетевых запросов и лишних разрешений |
| [`TswanEffectsOverlay.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanEffectsOverlay.java) | Необязательные визуальные эффекты (снег, гирлянда, ёлка, сияние, искры, иней, частицы); автоматически отключены на экранах входа |
| [`TswanFineSettingsHubActivity.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanFineSettingsHubActivity.java) | Центральный хаб настроек «Твой TswanFine» (Главная, Дизайн, Архив) |
| [`TswanHiddenChatsManager.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanHiddenChatsManager.java) | Локальное хранение скрытых чатов (люди, группы, каналы, боты) раздельно по аккаунтам и настройка опциональной биометрии |
| [`TswanHiddenChatsActivity.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanHiddenChatsActivity.java) | Экран управления спрятанными чатами с безопасным входом по биометрии/PIN |
| [`TswanFonts.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanFonts.java) | Загрузка и переключение встроенных шрифтов с проверенной кириллицей и безопасным откатом на системный шрифт |
| [`TswanLocalPinsManager.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanLocalPinsManager.java) | Локальное хранение до 50 закреплённых чатов сверх серверного лимита Telegram |
| [`TswanMusicCacheGuard.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanMusicCacheGuard.java) | Защита скачанных музыкальных треков от случайного удаления при ручной и автоматической очистке кэша |
| [`TswanNetworkReconnectHelper.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanNetworkReconnectHelper.java) | Отслеживание смены сети (`Wi-Fi ↔ мобильный интернет ↔ VPN ↔ Ethernet`) через `ConnectivityManager` для быстрого переподключения к Telegram |
| [`TswanSecretChatHelper.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanSecretChatHelper.java) | Локальное разрешение скриншотов и пересылки копией из секретных чатов по выбору пользователя |
| [`TswanTrackSpeedManager.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanTrackSpeedManager.java) | Локальная память индивидуальной скорости воспроизведения треков (`0.2x–10.0x`, LRU до 1000 записей) |
| [`TswanViewOnceManager.java`](https://github.com/krukovr316-dot/TswanFine/blob/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/TswanViewOnceManager.java) | Локальное архивирование и восстановление одноразовых/исчезающих медиа (`TswanFine/SavedViewOnce`, формат `TVO2`) |

---

## Проверка подлинности APK перед установкой

Актуальный релиз: **[v1.2.1](https://github.com/krukovr316-dot/TswanFine/releases/tag/v1.2.1)** (`arm64-v8a`, `com.tswan.fine`)

| Параметр | Значение |
| :--- | :--- |
| Файл | `TswanFine.apk` (также публикуется файл контрольной суммы `TswanFine.apk.sha256`) |
| Размер | **122 932 449 байт (117.24 МБ)** |
| SHA-256 файла | `4D897005D3BC97FE3C24FF9BEDC80F3A319905234E77AC1BFB7A05CFFF25DF5B` |
| SHA-256 отпечаток сертификата подписи (публичный) | `F5:60:33:06:23:CE:C7:BE:7C:DF:13:32:B4:BF:09:81:EC:67:48:2F:26:AE:40:FF:8A:5F:BD:9F:C3:A6:63:36` |
| Проверка в VirusTotal | [`virustotal.com/gui/file/4d897005...`](https://www.virustotal.com/gui/file/4d897005d3bc97fe3c24ff9bedc80f3a319905234e77ac1bfb7a05cfff25df5b) |

### Как сверить контрольную сумму файла

**Windows (PowerShell / CMD):**
```powershell
certutil -hashfile TswanFine.apk SHA256
```

**Linux / macOS / Termux:**
```bash
sha256sum TswanFine.apk
# или с файлом TswanFine.apk.sha256 из релиза:
sha256sum -c TswanFine.apk.sha256
```

### Как сверить отпечаток сертификата подписи APK

С помощью `apksigner` из Android SDK `build-tools`:
```bash
apksigner verify --print-certs TswanFine.apk
```
или через `keytool` из JDK:
```bash
keytool -printcert -jarfile TswanFine.apk
```
Сравните значение `SHA-256 digest` / `SHA256` с публичным отпечатком выше (`f560330623cec7be7cdf1332b4bf0981ec67482f26ae40ff8a5fbd9fc3a66336`). Подпись гарантирует, что APK не был подменён третьими лицами.

> Вы также можете самостоятельно собрать APK из исходного кода этого репозитория — инструкция приведена в [README.md](README.md#сборка-из-исходного-кода).

---

## Почему Google Play Protect может показывать предупреждение

При установке **любого** неофициального APK вне магазина Google Play система Android / Google Play Protect может показывать стандартное уведомление о «неизвестном разработчике» или «приложении из внешнего источника».

- **Это не означает наличие вируса.** Предупреждение появляется из-за того, что TswanFine не опубликован в Google Play и подписан собственной подписью разработчика.
- Клиент распространяется через **GitHub Releases**, потому что функции расширенной приватности (сохранение удалённых сообщений, архив одноразовых медиа, Режим Призрака) противоречат политике публикации модов Telegram в Google Play — как и у других известных открытых модов.
- Перед установкой вы всегда можете сверить SHA-256 файла, отпечаток сертификата и независимую проверку по ссылке на VirusTotal выше.

---

## Как сообщить о баге или уязвимости

Если вы обнаружили ошибку, краш или потенциальную проблему безопасности:
- Откройте Issue в репозитории: [github.com/krukovr316-dot/TswanFine/issues](https://github.com/krukovr316-dot/TswanFine/issues)
- Напишите через официальный Telegram-канал: [https://t.me/TswanFine](https://t.me/TswanFine)

Если приложение вылетело, приложите (по желанию, предварительно проверив отсутствие личных данных) файл:
```text
Android/data/com.tswan.fine/files/tswanfine_last_crash.txt
```
Он помогает быстро найти и исправить причину падения.
