<div align="center">

<img src="docs/banner_v1_1.png" alt="TswanFine v1.1.0 — крупнейшее обновление клиента" width="100%" />

<br />
<br />

<a href="https://github.com/krukovr316-dot/TswanFine/releases/tag/v1.2.1"><img src="https://img.shields.io/badge/Версия-v1.2.1-E11D48?style=for-the-badge&labelColor=0B0D14" alt="Версия v1.2.1" /></a>
<a href="https://github.com/krukovr316-dot/TswanFine"><img src="https://img.shields.io/badge/Android-arm64--v8a-6366F1?style=for-the-badge&labelColor=0B0D14" alt="Android arm64-v8a" /></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/Open%20Source-GPL%20v2+-14B8A6?style=for-the-badge&labelColor=0B0D14" alt="Open Source GPL v2+" /></a>
<a href="https://www.virustotal.com/gui/file/4d897005d3bc97fe3c24ff9bedc80f3a319905234e77ac1bfb7a05cfff25df5b"><img src="https://img.shields.io/badge/VirusTotal-SHA--256-F59E0B?style=for-the-badge&labelColor=0B0D14" alt="VirusTotal" /></a>
<a href="https://t.me/TswanFine"><img src="https://img.shields.io/badge/Канал-@TswanFine-E11D48?style=for-the-badge&logo=telegram&logoColor=white&labelColor=0B0D14" alt="Канал @TswanFine" /></a>

<h3>
  <a href="https://github.com/krukovr316-dot/TswanFine/releases/download/v1.2.1/TswanFine.apk">⬇️ Скачать TswanFine v1.2.1 (APK)</a>
  &nbsp;&nbsp;•&nbsp;&nbsp;
  <a href="https://github.com/krukovr316-dot/TswanFine/releases/tag/v1.2.1">📦 Страница релиза</a>
  &nbsp;&nbsp;•&nbsp;&nbsp;
  <a href="SECURITY.md">🛡️ Безопасность</a>
  &nbsp;&nbsp;•&nbsp;&nbsp;
  <a href="https://t.me/TswanFine">📢 @TswanFine</a>
</h3>

<p>
  <strong>TswanFine</strong> — кастомный Telegram-клиент для Android с открытым исходным кодом на базе <strong>Finegram 2.3.0 / Telegram 13.4.6</strong> (пакет <code>com.tswan.fine</code>).<br />
  Устанавливается отдельно от официального Telegram. Приватность без компромиссов, до 50 закреплённых чатов без Premium, защита музыки и фирменный неоновый дизайн.
</p>

</div>

---

## Хотфикс v1.2.1 — фикс вылета `RuntimeShader` на Android 16

- Исправлен краш `IllegalArgumentException: Software rendering doesn't support RuntimeShader` на Android 16 (SDK 36), возникавший при программной отрисовке блюра (`BlurBehindDrawable.generateBlurredBitmaps` → `ChatInputViewsContainer.dispatchDraw` → `VoiceRimWaves.draw`).
- Добавлены проверки `canvas == null || !canvas.isHardwareAccelerated()` в `VoiceRimWaves.draw`, `ChatActivityEnterView` (`ensureRimDrawer` и `ensureAiGlow`), а также в аналогичном незащищённом месте `DictationGlow.draw`.
- Все функции и визуальное поведение на аппаратном Canvas сохранены без изменений.

---

## Что нового в крупном обновлении v1.2.0

<div align="center">
  <img src="docs/features_v1_1.png" alt="Главные фишки обновления TswanFine v1.2.0" width="100%" />
</div>

<br />

| Блок | Ключевые изменения v1.2.0 |
| :--- | :--- |
| **🌗 Фикс контраста всех тем + 28 поверхностей** | Исправлен баг кнопки мини-приложения «Открыть» (как у Ghost VPN) и бледных дат/закрепов/подзаголовков на светлой теме и белом акценте: добавлен строгий динамический расчёт контраста (`TswanAppearanceConfig.readableOn(...)`), заданы все недостающие цветовые ключи `Theme.key_*`, убраны «грязные» серые карточки закрепов. Коллекция **«Стиль поверхности»** расширена с 12 до **28** стилей (`+12` тёмных/AMOLED и `+4` светлых/пастельных). Акценты доведены до **37**, заливки пузырей — до **30** (`39` стилей всего), цвета профиля — до **26**, подсветка закрепов — до **20**, обои — до **21** паттерна. |
| **🙈 Полностью переписанные «Спрятанные»** | Старые `FGShadowbanStore` / `HiddenPeoplePreferencesEntry` **полностью удалены** без остатка. Написана новая чистая система с нуля (`TswanHiddenChatsManager` + `TswanHiddenChatsActivity`): поддержка **любых чатов** — личных, ботов, групп, супергрупп, каналов и секретных чатов, раздельно для каждого аккаунта. Прячьте в 1 тап через меню **⋮ → «Спрятать»** в чате или долгое нажатие в списке диалогов. Во вкладке **«Архив»** — новый экран со счётчиком, бейджами типа, кнопкой **«Вернуть»** и отдельным тумблером **«Биометрия для спрятанных»** (выкл. по умолчанию, безопасный фолбэк на PIN/графический ключ). |
| **🎨 +18 новых адаптивных иконок (всего 54)** | По 6 эталонным стилям (`Cyber`, `Eclipse`, `Double Neon`, `Molten`, `Glass Cube`, `Laser Grid`) созданы **18 новых сочных вариаций**: `Cyan/Lime/Gold Cyber`, `Sapphire/Emerald/Amethyst Eclipse`, `Double Cyan/Violet/Lime`, `Plasma Violet`, `Frost Core`, `Solar Gold`, `Glass Cube Cyan/Violet/Emerald`, `Synthwave Cyan/Violet`, `Laser Gold` — со всеми адаптивными слоями (`mipmap-anydpi-v26`) и 90 legacy-PNG (`mdpi..xxxhdpi`). |
| **👻 Режим Призрака 2.0 + оптимизация** | Проведена глубокая ревизия всех 6 правил и 14 перегрузок `ConnectionsManager.sendRequest*`: исправлены неверные TL-типы фейковых ответов для `stories.readStories` (`Vector<Vector.Int>`) и `messages.readSavedHistory` (`Bool`), потеря завершающего офлайн-статуса при серии сообщений (`trailing-edge` планировщик), ошибка троттлинга при старте, гонки потоков на `stageQueue`, добавлены проверки `TL_inputPeerEmpty` и гарантированный вызов callback даже при пустом ответе. Ускорены `TswanFonts`, `TswanLocalPinsManager`, `TswanMusicCacheGuard`, `TswanTrackSpeedManager`, `TswanViewOnceManager` (устранены утечки `Activity`/`Context` и лишние чтения `SharedPreferences`). |
| **✨ Единые гирлянды (2 стиля, 1/2 нити)** | Полностью упрощены настройки гирлянды: главный тумблер, **Одна / Две гирлянды**, ровно **2 единых стиля** (**«Неоновые огни»** и полностью переработанные **«Классические лампочки»** с цоколем, бликами и живым ореолом), яркость `25%–100%` и тумблер **«Снег / частицы»**. Жёстко запрещено смешивание двух разных стилей: обе верхние нити и полностью обновлённая гирлянда на **нижней панели навигации** всегда синхронизированы. Ноль аллокаций в `onDraw()` и пауза анимации при скрытии или выключении экрана. |

---

### История прошлых обновлений (v1.1.0 – v1.1.2)
- **v1.1.2** — исправлена бесконечная загрузка личных чатов с пользователями без `@username` и номера (`user.min` / `InputPeerUserFromMessage`, полностью сохранено в v1.2.0).
- **v1.1.1** — добавлен переключатель одинарной/двойной гирлянды.
- **v1.1.0** — Режим Призрака 2.0 (6 тумблеров), Антивыгорание AMOLED, расширение заливок и тем, умные гирлянды.

---

## Все возможности клиента

<details open>
<summary><b>🔒 Приватность и безопасность переписки</b></summary>

- **Режим Призрака 2.0** — гибкая настройка по 6 независимым правилам + исключения для отдельных чатов + быстрый тумблер в боковой шторке.
- **Сохранение удалённых сообщений и истории правок** — хранится локально в SQLite прямо внутри соответствующих чатов (с пометкой об удалении, настройкой сроков хранения и исключений).
- **Скрытый просмотр историй без Premium** — блокирует отправку `readStories` и `incrementStoryViews`.
- **Секретные чаты (`TswanSecretChatHelper`)** — скриншоты и запись экрана без уведомления собеседнику, а также пересылка копией текста и расшифрованных медиа по порядку.
- **Одноразовые и исчезающие медиа (`TswanViewOnceManager`)** — автоматический локальный архив `TswanFine/SavedViewOnce` (формат `TVO2`), снятие запрета скриншотов и пересылка копией.
- **Обход `noforwards` и скрытие рекламы** — копирование/пересылка из защищённых каналов и отключение спонсорских постов Telegram Ads.
- **«Спрятанные» чаты и опциональная биометрия** — переписаны с нуля: люди, группы, супергруппы, каналы и боты, скрываются в 1 тап через меню **⋮** или долгое нажатие, защита биометрией (выкл. по умолчанию).

</details>

<details>
<summary><b>🎨 Дизайн, темы, иконки и эффекты</b></summary>

- **28 стилей поверхностей** (5 светлых/пастельных + 23 тёмных/AMOLED).
- **37 акцентных цветов** с живым обновлением палитры Material 3 и строгим контролем контраста.
- **39 стилей пузырей сообщений** (`Как акцент темы` + 8 чёрных с цветной обводкой + **30 сочных заливок/градиентов** + опциональные пузыри Liquid Glass, по умолчанию **выключены**).
- **20 вариантов подсветки закрепов** (`В цвет акцента темы` + 19 ярких цветов) и ползунок насыщенности.
- **54 адаптивные иконки приложения** (включая 18 новых по 6 эталонным стилям!) — переключение без переустановки клиента.
- **14 шрифтов с проверенной кириллицей** (`Roboto`, `Inter`, `Manrope`, `Nunito`, `Montserrat`, `Onest`, `Rubik`, `JetBrains Mono`, `Golos Text`, `Tektur`, `Exo 2`, `Wix Madefor Display`, `Geologica`, `Playfair Display`).
- **21 пресет неоновых обоев** с регулировкой яркости узора и затемнения фона.
- **26 локальных цветов профиля и ника** + ползунок яркости.
- **Единые гирлянды и атмосфера** (`TswanEffectsOverlay`) — 1 или 2 нити, 2 единых стиля («Неоновые огни» и обновлённые «Классические лампочки»), синхронизированная нижняя панель навигации, снег, ёлка, северное сияние, неоновые искры, иней и праздничные частицы.

</details>

<details>
<summary><b>📌 Удобство, папки, аккаунты и сеть</b></summary>

- **Папки с чатами на всех аккаунтах** — независимые папки и вкладки для каждого `currentAccount`, автоматическая подгрузка при переключении, рекомендуемые папки («Личные», «Новые», «Группы», «Каналы») и быстрый вход из «Настроек чатов».
- **До 50 закреплённых чатов без Premium** (`TswanLocalPinsManager`) — серверные слоты (`5` / `10`) заполняются автоматически, всё сверх лимита хранится локально и не слетает после перезапуска или реконнекта.
- **До 50 аккаунтов** (`TswanAccountsBottomSheet`) — панель быстрого переключения с бейджами непрочитанных.
- **Быстрый реконнект сети** (`TswanNetworkReconnectHelper`) — отслеживание смены `Wi-Fi ↔ LTE ↔ VPN ↔ Ethernet` (debounce 350 мс) для всех аккаунтов.
- **Поддержка прокси и плагинов** — расширенные подключения (включая прокси-протоколы базы Finegram `VLESS` / `Hysteria2`), каталог плагинов, экспорт и импорт бэкапов настроек.

</details>

<details>
<summary><b>🎵 Музыка и защита кэша</b></summary>

- **Индивидуальная скорость для каждого трека** (`TswanTrackSpeedManager`) — `0.2x–10.0x` (LRU до 1000 треков), отдельно от скорости голосовых сообщений.
- **Защита скачанной музыки от очистки кэша** (`TswanMusicCacheGuard`) — включена по умолчанию: исключает треки `.mp3`, `.flac`, `.m4a`, `.aac`, `.wav`, `.alac` и директорию `MEDIA_DIR_AUDIO` как при ручной, так и при автоматической очистке кэша.

</details>

---

## Сравнение: обычный Telegram vs TswanFine v1.2.0

| Функция | Обычный Telegram | TswanFine v1.2.0 |
| :--- | :---: | :---: |
| Режим Призрака (6 раздельных тумблеров) | ❌ | ✅ Мгновенно, на всех аккаунтах |
| Скрытие любых чатов («Спрятанные» + биометрия) | ❌ | ✅ Люди, группы, каналы, боты |
| Антивыгорание AMOLED (скрытие статус-бара) | ❌ | ✅ + защита выреза камеры |
| Закреплённые чаты (без Premium / с Premium) | 5 / 10 | **До 50 локальных закрепов** |
| Сохранение удалённых сообщений и правок | ❌ | ✅ Внутри чатов (SQLite) |
| Скрытый просмотр историй | Только Premium | ✅ Без Premium |
| Скриншоты и пересылка в секретных чатах | ❌ | ✅ Без уведомления |
| Одноразовые медиа (архив + пересылка) | ❌ | ✅ Локальный архив `TVO2` |
| Защита скачанной музыки от очистки кэша | ❌ | ✅ Ручная и автоочистка |
| Своя скорость для каждого трека | ❌ | ✅ `0.2x–10.0x` (LRU 1000) |
| Папки на всех аккаунтах | Ограниченно | ✅ + рекомендуемые папки |
| Поверхности / акценты / заливки / закрепы | Базовые | **28 / 37 / 30 / 20** |
| Единые гирлянды (верх + низ, 2 стиля, 1/2 нити) | ❌ | ✅ Без аллокаций в `onDraw()` |
| Иконки приложения / шрифты / обои | Базовые | **54 иконки / 14 шрифтов / 21 обои** |
| Переключение аккаунтов | 3 (до 4) | **До 50** |

---

## Витрина интерфейса и 36 иконок

<div align="center">
<table>
  <tr>
    <td align="center" width="33%"><img src="assets/github/screens/showcase_01.png" width="280" alt="Главный экран чатов" /><br /><sub><b>Главный экран чатов</b></sub></td>
    <td align="center" width="33%"><img src="assets/github/screens/showcase_03.png" width="280" alt="Хаб настроек TswanFine" /><br /><sub><b>Хаб «Твой TswanFine»</b></sub></td>
    <td align="center" width="33%"><img src="assets/github/screens/showcase_04.png" width="280" alt="Приватность и секретные чаты" /><br /><sub><b>Приватность и секретные чаты</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="assets/github/screens/showcase_06.png" width="280" alt="Музыка, кэш и до 50 закрепов" /><br /><sub><b>Музыка, кэш и 50 закрепов</b></sub></td>
    <td align="center" width="33%"><img src="assets/github/screens/showcase_07.png" width="280" alt="Темы и акценты интерфейса" /><br /><sub><b>Темы и акценты</b></sub></td>
    <td align="center" width="33%"><img src="assets/github/screens/showcase_09.png" width="280" alt="Встроенные шрифты с кириллицей" /><br /><sub><b>14 шрифтов с кириллицей</b></sub></td>
  </tr>
</table>
<br />
<img src="assets/github/icons_showcase.png" alt="36 фирменных иконок TswanFine" width="100%" />
<sub><b>36 бесплатных адаптивных иконок TswanFine — переключаются в «Дизайн → Иконка приложения» без переустановки.</b></sub>
</div>

---

## 🛡️ Безопасность, прозрачность и проверка APK

**TswanFine — на 100% открытый проект.** В клиенте нет стиллеров сессий, скрытой телеметрии, майнеров, трекеров и сторонних серверов: соединение идёт напрямую к официальным дата-центрам Telegram (MTProto).

- **Исходный код кастомных модулей:** [`TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/`](https://github.com/krukovr316-dot/TswanFine/tree/main/TMessagesProj/src/main/java/com/th3nekit/finegram/tswan)
- **Политика безопасности и разбор модулей:** [SECURITY.md](SECURITY.md)

### Проверка актуального `TswanFine.apk` v1.2.1

| Параметр | Значение |
| :--- | :--- |
| **Пакет / архитектура** | `com.tswan.fine` / `arm64-v8a` |
| **Размер APK** | **122 932 449 байт (117.24 МБ)** |
| **SHA-256 файла** | `4D897005D3BC97FE3C24FF9BEDC80F3A319905234E77AC1BFB7A05CFFF25DF5B` |
| **Отпечаток подписи (SHA-256, публичный)** | `F5:60:33:06:23:CE:C7:BE:7C:DF:13:32:B4:BF:09:81:EC:67:48:2F:26:AE:40:FF:8A:5F:BD:9F:C3:A6:63:36` |
| **VirusTotal (отчёт по SHA-256)** | [Открыть проверку на VirusTotal →](https://www.virustotal.com/gui/file/4d897005d3bc97fe3c24ff9bedc80f3a319905234e77ac1bfb7a05cfff25df5b) |
| **Файл контрольной суммы** | [`TswanFine.apk.sha256` (релиз v1.2.1)](https://github.com/krukovr316-dot/TswanFine/releases/download/v1.2.1/TswanFine.apk.sha256) |

**Команды самостоятельной проверки хэша:**
- Windows: `certutil -hashfile TswanFine.apk SHA256`
- Linux / Termux: `sha256sum TswanFine.apk`

> Стандартное предупреждение Android / Google Play Protect при установке APK вне Google Play появляется для любого стороннего открытого клиента и **не означает наличие вирусов**. Вы всегда можете сверить SHA-256, публичный отпечаток подписи и код в этом репозитории.

---

## Установка и сборка из исходного кода

### Установка готового APK
1. Скачайте **`TswanFine.apk`** (и при желании `TswanFine.apk.sha256`) из [Releases v1.2.1](https://github.com/krukovr316-dot/TswanFine/releases/tag/v1.2.1).
2. Убедитесь, что устройство работает на **`arm64-v8a`**.
3. Установите поверх предыдущей версии `v1.0.x` / `v1.1.x` / `v1.2.0` (подпись совпадает, данные и чаты сохранятся!) или как отдельное приложение рядом с официальным Telegram.
   - Локальный краш-лог для баг-репортов (никуда не отправляется): `Android/data/com.tswan.fine/files/tswanfine_last_crash.txt`

### Сборка из исходного кода
1. Склонируйте репозиторий и подготовьте окружение (JDK 17, Android SDK/NDK).
2. Создайте локальный `private.properties` в корне (в `.gitignore`, не публикуется):
   ```properties
   TELEGRAM_API_ID=<ваш_api_id>
   TELEGRAM_API_HASH=<ваш_api_hash>
   KEYSTORE_PATH=<путь_к_keystore.jks>
   KEYSTORE_PASSWORD=<пароль_keystore>
   KEY_ALIAS=<alias>
   KEY_PASSWORD=<пароль_ключа>
   ```
3. Запустите сборку `arm64-v8a`:
   ```powershell
   .\gradlew.bat :TMessagesProj_AppStandalone:assembleAfatStandalone --console=plain
   ```
   Готовый APK сохраняется в `dist/TswanFine.apk`.

---

## База, лицензия и контакты

- **База клиента**: [Finegram](https://github.com/Th3Nekit/Finegram) `2.3.0` → Cherrygram → [Telegram for Android](https://github.com/DrKLO/Telegram) `13.4.6`
- **Лицензия**: GNU General Public License v2.0+ ([LICENSE](LICENSE), [LICENSE.telegram-gpl2](LICENSE.telegram-gpl2))
- **Официальный Telegram-канал**: [https://t.me/TswanFine](https://t.me/TswanFine)

> **Дисклеймер:** TswanFine — неофициальный открытый клиент Telegram и не связан с компанией Telegram FZ-LLC.
