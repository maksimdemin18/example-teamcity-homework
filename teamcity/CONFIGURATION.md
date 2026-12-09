# Настройки TeamCity и внешние зависимости

Документ относится к домашней работе Дёмина Максима и репозиторию [example-teamcity-homework](https://github.com/maksimdemin18/example-teamcity-homework).

## Конфигурация сборки в Git

Проверенная версия настроек: [коммит 64205bc](https://github.com/maksimdemin18/example-teamcity-homework/commit/64205bc5cfa533c35c0be82ece66aeb211414af0).

В каталоге `.teamcity` находятся `settings.kts` и `pom.xml`. Kotlin DSL описывает конфигурацию **Build and deploy**:

| Настройка | Значение |
| --- | --- |
| Ветка по умолчанию | `master`, определена подключённым VCS root |
| Maven для остальных веток | `clean test`, условие `teamcity.build.branch.is_default=false` |
| Maven для основной ветки | `clean deploy`, условие `teamcity.build.branch.is_default=true` |
| Дополнительные аргументы Maven | `-B -Dmaven.test.failure.ignore=false` |
| Maven settings | `nexus-settings.xml` |
| Запуск по изменениям | VCS trigger |
| Публикация JAR | Из `target` в папку `jars`, с исключением `original-*.jar` |
| Условие публикации | Только успешная сборка |

Правила сохранены в следующем виде:

```kotlin
artifactRules = """
    +:target/*.jar => jars
    -:target/original-*.jar => jars
""".trimIndent()
publishArtifacts = PublishMode.SUCCESSFUL
```

После настройки сборка **№5 ветки master** завершилась успешно и опубликовала `jars/plaindoll-0.0.3-SNAPSHOT.jar`. Результат и исходные снимки приведены в [HOMEWORK.md](../HOMEWORK.md).

## VCS root

Экспорт использует:

```kotlin
vcs {
    root(DslContext.settingsRoot)
}
```

Это ссылка на VCS root, выбранный для хранения настроек проекта. Его подключение требуется уже при первоначальном импорте конфигурации.

В материалах работы указан следующий источник:

| Поле | Значение |
| --- | --- |
| Репозиторий | `https://github.com/maksimdemin18/example-teamcity-homework.git` |
| Основная ветка | `refs/heads/master` |
| Каталог настроек | `.teamcity` |
| Формат | Kotlin DSL |

Самостоятельного объекта VCS root с URL и Branch specification в проверенном `settings.kts` нет. Точное значение Branch specification на представленных скриншотах не показано. Для воспроизведения проверки всех обычных Git-веток используется `+:refs/heads/*`; фильтры конфигурации и триггера должны пропускать нужную ветку, например через `+:*`.

**Граница подтверждения:** автоматический запуск сборки master после merge зафиксирован строкой `Triggered: Git`. Отдельная автоматическая сборка `feature/add_reply` до merge в сохранённых материалах не зафиксирована. Эта проверка отдельно отмечена в пункте 13 отчёта.

## Maven settings и параметры Nexus

Оба Maven-шага ссылаются на загруженный файл `nexus-settings.xml`. Он должен быть доступен проекту в **Project Settings → Maven Settings**, непосредственно либо через родительский проект.

В репозиторий включён [settings.xml](settings.xml) с ссылками на переменные окружения. При восстановлении окружения его загружают в TeamCity под именем `nexus-settings.xml`.

| Параметр TeamCity | Назначение |
| --- | --- |
| `env.NEXUS_URL` | Базовый URL Nexus. Адрес использованного стенда: `http://153.51.179.33:8081` |
| `env.NEXUS_USERNAME` | Пользователь Nexus с правами публикации |
| `env.NEXUS_PASSWORD` | Пароль пользователя, параметр типа Password |

POM использует `${env.NEXUS_URL}`. Maven settings использует `${env.NEXUS_USERNAME}` и `${env.NEXUS_PASSWORD}`. ID серверов совпадают с ID в `distributionManagement`: `nexus-releases` и `nexus-snapshots`.

В дочернем экспорте не определены сами параметры окружения и содержимое загруженного Maven settings. Их требуется предоставить на сервере отдельно. Уровень определения или наследования этих параметров на скриншотах отдельно не зафиксирован; успешный deploy и наличие пакета в Nexus подтверждают работу доступа на использованном стенде.

## Доступ к GitHub

TeamCity читает исходники и записывает изменения Versioned Settings в пользовательский fork. Права и секреты для этого соединения задаются в TeamCity. Они не входят в шаблон Maven settings: доступ к GitHub и доступ Maven к Nexus настраиваются отдельно.

## Файлы стенда

- [Compose сервера](../deploy/server/compose.yaml).
- [Compose агента](../deploy/agent/compose.yaml).
- [Playbook Nexus](../infrastructure/site.yml).
- [Локальный inventory для запуска внутри ВМ Nexus](../infrastructure/inventory/cicd/local.yml).
- [Inventory для подключения к Nexus по SSH](../infrastructure/inventory/cicd/hosts.yml).
- [Параметры контейнера Nexus](../infrastructure/inventory/cicd/group_vars/nexus.yml).

Это файлы из использованного комплекта стенда. Виртуальное окружение Python и локальные кэши не являются частью решения в Git.

Документация: [Versioned Settings](https://www.jetbrains.com/help/teamcity/storing-project-settings-in-version-control.html), [Artifact paths](https://www.jetbrains.com/help/teamcity/configuring-general-settings.html#Artifact+Paths), [PublishMode](https://teamcity.jetbrains.com/app/dsl-documentation/root/publish-mode/index.html).
