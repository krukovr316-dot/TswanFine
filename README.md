<div align="center">

<img src="assets/github/hero-banner.png" alt="TswanFine v1.3.0 — Быстрый. Приватный. Твой стиль." width="100%" />

<br />

<a href="https://github.com/krukovr316-dot/TswanFine/releases/tag/v1.3.0"><img src="https://img.shields.io/badge/Версия-v1.3.0-EF2D5B?style=for-the-badge&labelColor=090B12" alt="Версия v1.3.0" /></a>
<a href="https://github.com/krukovr316-dot/TswanFine"><img src="https://img.shields.io/badge/Telegram%20base-13.4.6-6366F1?style=for-the-badge&labelColor=090B12" alt="Telegram base 13.4.6" /></a>
<a href="https://github.com/krukovr316-dot/TswanFine"><img src="https://img.shields.io/badge/Android-arm64--v8a-14B8A6?style=for-the-badge&labelColor=090B12" alt="Android arm64-v8a" /></a>
<a href="https://github.com/krukovr316-dot/TswanFine/releases/download/v1.3.0/TswanFine.apk"><img src="https://img.shields.io/badge/APK-118.13%20MiB-F59E0B?style=for-the-badge&labelColor=090B12" alt="APK 118.13 MiB" /></a>
<a href="https://www.virustotal.com/gui/file/498e30fa23dac14f96ef7be86e49e685bb5d23580249cd9fe81c1008bdf5cbdf"><img src="https://img.shields.io/badge/VirusTotal-SHA--256-7C3AED?style=for-the-badge&labelColor=090B12" alt="VirusTotal" /></a>
<a href="https://t.me/TswanFine"><img src="https://img.shields.io/badge/Канал-@TswanFine-EF2D5B?style=for-the-badge&logo=telegram&logoColor=white&labelColor=090B12" alt="Канал @TswanFine" /></a>

<h3>
  <a href="https://github.com/krukovr316-dot/TswanFine/releases/download/v1.3.0/TswanFine.apk">⬇️ Скачать последний релиз v1.3.0</a>
  &nbsp;&nbsp;•&nbsp;&nbsp;
  <a href="https://github.com/krukovr316-dot/TswanFine/releases/tag/v1.3.0">📦 Release notes</a>
  &nbsp;&nbsp;•&nbsp;&nbsp;
  <a href="SECURITY.md">🛡️ Проверка APK</a>
</h3>

<p>
<strong>TswanFine</strong> — открытый кастомный Telegram-клиент для Android на базе <strong>Finegram 2.3.0 / Telegram 13.4.6</strong> с пакетом <code>com.tswan.fine</code>.<br />
Приватность, собственный визуальный стиль и плавный интерфейс без лишних компромиссов.
</p>

</div>

---

## Что нового в v1.3.0

- Убрана мешающая красная плашка «ДО НОВОГО ГОДА» вместе с её ежесекундным обновлением.
- Хаб «Твой TswanFine» оставлен строго трёхвкладочным. Нижняя панель получила скользящую активную капсулу, плавные переходы и свайпы между «Главная», «Дизайн» и «Архив».
- Исправлен рассинхрон папок в `DialogsActivity` и `FilterTabsView`. Заголовок, выбранная вкладка и фактически открытый список теперь используют один актуальный `selectedTabId` при тапе, свайпе и отмене свайпа.
- Удалены 14 устаревших иконок. Добавлена новая серия из 16 адаптивных иконок в стилях Liquid Metal, Crystal, Nebula и Matte Glass. В текущем APK доступно **55 выбираемых адаптивных иконок TswanFine**.
- Реализованы пять единых стилей гирлянд с синхронизацией верхней и нижней нити. В настройках доступны «Классические лампочки», «Неоновые огни», «Ледяные сосульки», «Звёздная россыпь» и «Кибер-волна RGB».
- В каталоге доступен **21 пресет обоев** с живым предпросмотром, затемнением фона, регулировкой яркости узора и фильтрами категорий.
- Предпросмотр обоев использует LRU-кэш и фоновый рендер, а горячие пути списка чатов получили кэширование настроек и снижение лишних перерисовок.
- Сохранены и проверены Режим Призрака 2.0, «Спрятанные» чаты с опциональной биометрией, анти-удаление и история правок, контраст светлой темы, папки на аккаунтах 1–3, исправления `user.min` и защита `RuntimeShader` на Android 16.

## Визуальная витрина

<div align="center">
  <img src="assets/github/showcase-icons.png" alt="16 новых премиальных адаптивных иконок TswanFine" width="100%" />
  <br /><br />
  <img src="assets/github/showcase-design.png" alt="Три вкладки хаба, дизайн и пять стилей гирлянд" width="100%" />
  <br /><br />
  <img src="assets/github/showcase-features.png" alt="Ключевые функции TswanFine" width="100%" />
</div>

## Ключевые возможности

| Раздел | Возможности |
| :--- | :--- |
| **Хаб** | Ровно три вкладки — «Главная», «Дизайн», «Архив» — со свайпами и живой нижней капсулой |
| **Приватность** | Режим Призрака 2.0 с 6 тумблерами, скрытый просмотр историй, секретные чаты |
| **Спрятанные** | Люди, боты, группы, супергруппы, каналы и секретные чаты, отдельно на каждом аккаунте, опциональная биометрия |
| **История сообщений** | Анти-удаление, история правок и локальное хранение удалённых сообщений |
| **Кастомизация** | 55 адаптивных иконок, 21 обои, 5 стилей гирлянд, 14 шрифтов, акценты, поверхности и пузыри сообщений |
| **Папки и аккаунты** | Папки на аккаунтах 1–3, исправленная загрузка личных чатов без `@username`, быстрый реконнект сети |
| **Плавность** | Кэширование настроек и превью, точечные аппаратные слои во время анимаций, защита от краша `RuntimeShader` на Android 16 |

### Пять стилей гирлянд

1. Классические лампочки
2. Неоновые огни
3. Ледяные сосульки
4. Звёздная россыпь
5. Кибер-волна RGB

## Проверка файла

| Параметр | Значение |
| :--- | :--- |
| Пакет | `com.tswan.fine` |
| Архитектура | `arm64-v8a` |
| Версия базы | Finegram `2.3.0` / Telegram `13.4.6` |
| Размер APK | **123 865 231 байт (118.13 MiB)** |
| SHA-256 APK | `498e30fa23dac14f96ef7be86e49e685bb5d23580249cd9fe81c1008bdf5cbdf` |
| SHA-256 сертификата подписи | `f5:60:33:06:23:ce:c7:be:7c:df:13:32:b4:bf:09:81:ec:67:48:2f:26:ae:40:ff:8a:5f:bd:9f:c3:a6:63:36` |
| VirusTotal | [Открыть отчёт по SHA-256](https://www.virustotal.com/gui/file/498e30fa23dac14f96ef7be86e49e685bb5d23580249cd9fe81c1008bdf5cbdf) |
| Контрольная сумма | [TswanFine.apk.sha256](https://github.com/krukovr316-dot/TswanFine/releases/download/v1.3.0/TswanFine.apk.sha256) |

Проверка локально выполняется командами `certutil -hashfile TswanFine.apk SHA256` или `sha256sum TswanFine.apk`.

## Установка

1. Скачайте APK и файл `.sha256` со страницы [релиза v1.3.0](https://github.com/krukovr316-dot/TswanFine/releases/tag/v1.3.0).
2. Сверьте SHA-256 перед установкой.
3. Установите APK на устройство `arm64-v8a`.

## Исходный код и лицензия

- Кастомные модули находятся в [`TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/`](TMessagesProj/src/main/java/com/th3nekit/finegram/tswan/).
- Проект распространяется под [GNU GPL v2.0+](LICENSE).
- Политика безопасности находится в [SECURITY.md](SECURITY.md).
- Официальный канал проекта — [https://t.me/TswanFine](https://t.me/TswanFine).

> TswanFine — неофициальный открытый клиент Telegram и не связан с Telegram FZ-LLC.
