---
name: site-build
description: >-
  Сборка сайтов PapaKarlo: web-приложения заказов (Kotlin/JS webApp → amvera/site)
  и лендинга GoatFood (Vite/React landing → landingamvera/site). Используй, когда
  просят «собери сайт», «сборка сайта», «пересобери сайт», «обнови сайт», «собери
  web», «собери лендинг», "build site", "rebuild site", а также при сборке нового
  релиза — пересборка обоих сайтов входит в процедуру релиза.
---

# Сборка сайта

Скилл описывает сборку обоих сайтов монорепозитория PapaKarlo и обновление
задеплоенных бандлов в `amvera/site/` и `landingamvera/site/`.

## Что собираем

| Сайт | Исходники | Команда сборки | Куда кладётся бандл | Деплой-пакет |
|------|-----------|----------------|--------------------|--------------|
| Web-приложение заказов (KMP / Compose for Web) | `webApp/` (Kotlin/JS) | `./amvera/deploy.sh` | `amvera/site/` | `amvera/` |
| Лендинг GoatFood (Vite + React + TS) | `landing/` | `./landingamvera/deploy.sh` | `landingamvera/site/` | `landingamvera/` |

Оба `site/` — **генерируемые** бандлы: они лежат в git и обновляются только
через скрипты. Вручную их не редактировать.

## Алгоритм

Все команды запускаются из корня репозитория PapaKarlo.

### 1. Web-приложение заказов

```bash
./amvera/deploy.sh
```

Что делает скрипт:
- `./gradlew :webApp:jsBrowserDistribution`
- пересоздаёт `amvera/site/` из `webApp/build/dist/js/productionExecutable/`
- проверяет наличие `sql-wasm.wasm` (без него падает SQLDelight worker в проде — скрипт завершится с ошибкой)
- удаляет `netlify.toml` и `*.map`

### 2. Лендинг GoatFood

```bash
./landingamvera/deploy.sh
```

Что делает скрипт:
- `cd landing && npm ci && npm run build`
- пересоздаёт `landingamvera/site/` из `landing/dist/`
- удаляет `*.map`

### 3. Проверка

```bash
ls amvera/site/index.html amvera/site/papakarlo-web.js amvera/site/sql-wasm.wasm
ls landingamvera/site/index.html landingamvera/site/assets
find amvera/site landingamvera/site -name '*.map' -o -name 'netlify.toml'
git status --short amvera/site landingamvera/site
```

Ожидаемо:
- оба скрипта завершились с кодом 0;
- `amvera/site/sql-wasm.wasm` на месте, `papakarlo-web.js` и `skiko.wasm` обновлены;
- в `landingamvera/site/` есть `index.html` и `assets/`;
- `.map` и `netlify.toml` в site-папках отсутствуют;
- `git status` показывает изменения в `amvera/site/` и/или `landingamvera/site/`.

### 4. Отчёт

Верни пользователю:
- результат сборки каждого сайта (успех / ошибка + текст ошибки);
- список изменённых файлов в `amvera/site/` и `landingamvera/site/` (кратко);
- если сборка запускалась в рамках релиза — что изменения добавлены в release-ветку/PR.

## Коммит и пуш

- Не коммить и не пуш изменения без явной просьбы пользователя.
- При сборке релиза (`release-agent`) обновлённые `amvera/site/` и `landingamvera/site/`
  коммитятся в release-ветку вместе с версией и попадают в release PR.
- Merge release PR `develop → master` автоматически запускает workflow
  `Publish sites workflow`, который деплоит оба сайта в Amvera. Ручной деплой не нужен.

## Деплой

- Автоматический: push в `master` (или ручной запуск `Publish sites workflow` через
  `workflow_dispatch` с выбором `site = all | web | landing` на ветке `master`).
  Workflow проверяет закоммиченные бандлы и пушит `HEAD:master` в git-remote Amvera
  (пуш пропускается, если у Amvera уже этот коммит, например через GitHub-интеграцию).
  Подробности: `docs/sites-cd.md`.
- Ручной деплой — только через `workflow_dispatch` или по отдельной явной просьбе
  пользователя.
- Web-приложение: отдельное Docker-приложение Amvera; корневой `amvera.yml` задаёт
  сборку Docker-образа из `amvera/Dockerfile` (контекст — корень монорепо).
  Подробности: `docs/amvera-web-handoff.md`.
- Лендинг: приложение `goatfood-landing` на Amvera собирается из `landingamvera/Dockerfile`
  (задаётся в панели Amvera). Подробности: `docs/goatfood-landing-handoff.md`.

## Ограничения

- Не редактировать файлы в `amvera/site/` и `landingamvera/site/` вручную.
- Не удалять `sql-wasm.wasm` и не обходить его проверку.
- Не менять `amvera/nginx.conf` и `landingamvera/nginx.conf` в рамках сборки.
- Если сборка упала (Gradle, npm, отсутствует `sql-wasm.wasm`) — не подменять результат
  старого бандла и не пропускать шаг молча: покажи ошибку и остановись.
- Если Gradle ругается на устаревший yarn lock (`kotlin-js-store/yarn.lock`), актуализируй
  его штатной Gradle-задачей Kotlin/JS (например, `./gradlew kotlinUpgradeYarnLock`) и
  упомяни это в отчёте; `kotlin-js-store/yarn.lock` коммитится вместе с бандлом.
