# CD сайтов: деплой web и landing на Amvera

Автоматический деплой обоих сайтов (`web` — приложение заказов, `landing` —
лендинг GoatFood) из GitHub Actions.

## Что запускает CD

- **Push в `master`** — после merge release PR `develop → master`. Перед merge
  `release-agent` (по скиллу `site-build`) пересобирает `amvera/site/` и
  `landingamvera/site/` и коммитит бандлы в release-ветку, поэтому в `master`
  попадают уже готовые бандлы.
- **Ручной запуск** `workflow_dispatch` (`Actions → Publish sites workflow →
  Run workflow`) с выбором `site = all | web | landing`. Запускать нужно на
  ветке `master`: при запуске с другой ветки job `Guard` падает с ошибкой
  (workflow красный), а deploy-job'ы с guard `github.ref == 'refs/heads/master'`
  не выполняются.

Сам workflow **не пересобирает** бандлы: он проверяет и деплоит то, что
закоммичено в `master`.

## Механизм

1. Workflow `Publish sites workflow` (`.github/workflows/publish-sites-workflow.yml`)
   проверяет пакет:
   - web: наличие `amvera/Dockerfile`, `amvera/nginx.conf`,
     `amvera/site/index.html`, `amvera/site/papakarlo-web.js`,
     `amvera/site/sql-wasm.wasm`, `amvera/site/skiko.wasm`,
     `amvera/site/skiko.mjs`; отсутствие `*.map` и `netlify.toml`
     в `amvera/site/`;
   - landing: наличие `landingamvera/Dockerfile`, `landingamvera/nginx.conf`,
     `landingamvera/site/index.html`, непустого каталога
     `landingamvera/site/assets`; отсутствие `*.map` и `netlify.toml`
     в `landingamvera/site/`.
2. Composite action `.github/actions/deploy-amvera` пушит текущий коммит
   `master` в git-репозиторий соответствующего приложения Amvera:
   `git push <AMVERA_REPO> HEAD:master` с HTTP Basic-авторизацией через
   заголовок `Authorization` (учётные данные не попадают в URL и логи; repo
   URL также не печатается). Перед пушем сравнивает `HEAD` с
   `refs/heads/master` удалённого репозитория.
3. Если Amvera уже настроена на GitHub-интеграцию (webhook) и её репозиторий
   уже на этом коммите (webhook отработал на исходный push в GitHub), push
   пропускается как up-to-date. Повторный запуск workflow webhook не
   перезапускает — см. «Нюансы».
4. Amvera собирает Docker-образ nginx из корня монорепо:
   - web — `amvera/Dockerfile` (задан в корневом `amvera.yml`,
     `build.dockerfile: amvera/Dockerfile`);
   - landing — `landingamvera/Dockerfile` (задан в панели Amvera,
     приложение `goatfood-landing`).

## GitHub Secrets

Задать в `Settings → Secrets and variables → Actions` репозитория PapaKarlo:

| Secret | Значение |
|--------|----------|
| `AMVERA_USERNAME` | Логин аккаунта Amvera с доступом к обоим приложениям |
| `AMVERA_PASSWORD` | Пароль аккаунта Amvera или account token. По документации Amvera 2FA может ломать git-аутентификацию: используйте токен, отключите 2FA или уточните у поддержки Amvera |
| `AMVERA_WEB_REPO` | `https://git.msk0.amvera.ru/<login>/<project>` — HTTPS git URL приложения заказов (web) |
| `AMVERA_LANDING_REPO` | `https://git.msk0.amvera.ru/<login>/goatfood-landing` — HTTPS git URL приложения лендинга |

Секреты не коммитить в репозиторий и не печатать в логах. Repo URL должен быть
`https://` (или без схемы — action добавит `https://`); `http://`, другие схемы
и SCP/SSH-формы вида `git@host:path` отклоняются. Сам URL репозитория не
выводится в логах и summary — он считается секретом.

## Как проверить

1. GitHub Actions → run `Publish sites workflow`:
   - оба job'а `Deploy web to Amvera` / `Deploy landing to Amvera` зелёные
     (job `Guard` зелёный на `master` и красный при запуске с другой ветки);
   - в логе шага `Push to Amvera` виден SHA и статус `pushed` либо строка
     `Remote master is already at <sha>; push skipped.`;
   - в Summary run'а — таблица с сайтом, коммитом и статусом
     (`pushed` / `already up to date (push skipped)` / `failed`);
     repo URL в summary не выводится (только «configured via secret»).
2. В панели Amvera — логи сборки/деплоя соответствующего приложения
   (билд начался после push или после GitHub webhook).
3. Открыть сайт и убедиться, что отдаётся новая версия.

Важно: `amvera/site/` и `landingamvera/site/` должны быть обновлены **до**
merge в `master` (это делает `release-agent` на release-ветке).

## Откат

- Откатить проблемный коммит в `master` (revert) — это новый коммит, workflow
  fast-forward'ом запушит его в Amvera и задеплоит предыдущее содержимое.
  Перезапуск workflow для старого коммита не является путём отката:
  `workflow_dispatch` запускается для ветки/тега, а пуш старого коммита был бы
  отклонён как non-fast-forward.
- Альтернатива — вручную пересобрать/откатить версию в панели Amvera.
  Переписывание git-истории в Amvera-репозитории (если делать вручную) —
  с оговоркой: обычный push после этого не пройдёт, нужна ручная синхронизация.
- **Never force push** — в том числе в Amvera-репозиторий.

## Нюансы

- Workflow деплоит закоммиченные бандлы и сам их не пересобирает; при
  изменении исходников сайтов сначала пересоберите бандлы (`site-build`).
- Non-fast-forward при `git push` означает, что в Amvera-репозитории есть
  коммиты, недостижимые из `HEAD` (история разошлась или была переписана);
  просто отставший remote fast-forward'ится чисто. В этом случае используйте
  pull/конфигурацию в панели Amvera либо сведите историю вручную, не делая
  force push.
- Если push прошёл, а сборка в Amvera упала, повторный запуск workflow для того
  же коммита увидит, что `ls-remote` совпадает с `HEAD`, и пропустит push —
  нового push для запуска сборки не будет. Повторите сборку через кнопку
  «Пересобрать» в панели Amvera либо сделайте новый коммит. GitHub-webhook
  пересборка срабатывает только на исходный push в GitHub, не на повторный
  запуск workflow.
- В логах и summary не должно быть секретов и repo URL; заголовок
  `Authorization` вычисляется локально и не выводится.
