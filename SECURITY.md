# Политика безопасности TswanFine

TswanFine (`com.tswan.fine`) — открытый неофициальный Telegram-клиент для Android на базе Finegram `2.3.0` и Telegram `13.4.6`.

## Прозрачность проекта

- Исходный код приложения и кастомных модулей публикуется в этом репозитории под GNU GPL v2.0+.
- Клиент не содержит скрытой телеметрии, майнеров, стиллеров сессий или стороннего бэкенда для переписки.
- Подключение к Telegram выполняется стандартным MTProto-клиентом.
- Настройки внешнего вида, локальные закрепы, история правок, удалённые сообщения и архив одноразовых медиа хранятся локально на устройстве.
- Краш-лог `tswanfine_last_crash.txt` создаётся локально и не отправляется автоматически.

## Кастомные модули

Основные модули TswanFine находятся в каталоге [`TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/`](https://github.com/krukovr316-dot/TswanFine/tree/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/).

| Модуль | Назначение |
| :--- | :--- |
| `TswanAppearanceConfig` | Локальные настройки внешнего вида и кэш параметров интерфейса |
| `TswanFineSettingsHubActivity` | Хаб «Главная / Дизайн / Архив» |
| `TswanHubPager` и `TswanHubTabBar` | Плавное переключение трёх вкладок и активная капсула |
| `TswanHiddenChatsManager` и `TswanHiddenChatsActivity` | Спрятанные чаты и опциональная биометрия |
| `TswanGarlandRenderer` и `TswanEffectsOverlay` | Пять стилей гирлянд и синхронизация верхней и нижней нити |
| `TswanLocalPinsManager` | Локальные закрепы сверх серверного лимита |
| `TswanMusicCacheGuard` | Защита скачанной музыки от очистки кэша |
| `TswanNetworkReconnectHelper` | Быстрый реконнект после смены сети |
| `TswanSecretChatHelper` | Локальные действия с секретными чатами |
| `TswanTrackSpeedManager` | Индивидуальная скорость воспроизведения треков |
| `TswanViewOnceManager` | Локальный архив одноразовых медиа |

## Проверка APK v1.3.0

Актуальный релиз опубликован на странице [v1.3.0](https://github.com/krukovr316-dot/TswanFine/releases/tag/v1.3.0).

| Поле | Значение |
| :--- | :--- |
| Файл | `TswanFine.apk` |
| Пакет | `com.tswan.fine` |
| Архитектура | `arm64-v8a` |
| Размер | **123 865 231 байт (118.13 MiB)** |
| SHA-256 APK | `498e30fa23dac14f96ef7be86e49e685bb5d23580249cd9fe81c1008bdf5cbdf` |
| SHA-256 сертификата подписи | `f5:60:33:06:23:ce:c7:be:7c:df:13:32:b4:bf:09:81:ec:67:48:2f:26:ae:40:ff:8a:5f:bd:9f:c3:a6:63:36` |
| VirusTotal | [https://www.virustotal.com/gui/file/498e30fa23dac14f96ef7be86e49e685bb5d23580249cd9fe81c1008bdf5cbdf](https://www.virustotal.com/gui/file/498e30fa23dac14f96ef7be86e49e685bb5d23580249cd9fe81c1008bdf5cbdf) |
| SHA-файл | [TswanFine.apk.sha256](https://github.com/krukovr316-dot/TswanFine/releases/download/v1.3.0/TswanFine.apk.sha256) |

### Самостоятельная проверка

```powershell
certutil -hashfile TswanFine.apk SHA256
```

```bash
sha256sum TswanFine.apk
```

Публичный отпечаток подписи проверяется через `apksigner verify --print-certs TswanFine.apk`.

## Сообщение об уязвимости

О проблемах безопасности можно сообщить через [Issues](https://github.com/krukovr316-dot/TswanFine/issues) или официальный канал [https://t.me/TswanFine](https://t.me/TswanFine).

Не прикладывайте к отчёту токены, приватные ключи, файлы сессий или персональные данные.
