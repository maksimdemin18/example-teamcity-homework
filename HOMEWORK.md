## Домашнее задание к занятию "`TeamCity`" - `Дёмин Максим`

**Репозиторий:** [maksimdemin18/example-teamcity-homework](https://github.com/maksimdemin18/example-teamcity-homework).

**Условие задания:** [занятие 11 «TeamCity»](https://github.com/netology-code/mnt-homeworks/tree/MNT-video/09-ci-05-teamcity).

**Дата выполнения и проверки материалов:** 9 декабря 2026 года.

В отчёте приведены результаты настройки стенда, изменения приложения, merge и публикации артефактов. Автоматический запуск подтверждён для `master` после merge. Отдельная автоматическая сборка `feature/add_reply` до merge в сохранённых материалах не зафиксирована; это ограничение указано в разделе по пункту 13.

------

### Цель задания

Настроить сборку Java-приложения в TeamCity, проверить автоматический запуск тестов при изменении кода и публикацию результата сборки.

В результате выполнения задания необходимо:

1. Подготовить TeamCity Server, TeamCity Agent и Nexus.
2. Настроить разные Maven-команды для основной и остальных веток.
3. Сохранить конфигурацию TeamCity в Git.
4. Добавить метод и тест в отдельной ветке, проверить автоматическую сборку и выполнить merge.
5. Опубликовать JAR в Nexus и в артефактах сборки TeamCity.

------

### Инструкция к заданию

1. Подготовить учебный стенд и использовать собственный fork репозитория.
2. Выполнить пункты основной части, сохранив изменения приложения и конфигурацию сборки в Git.
3. Приложить результаты сборок, тестов и публикации артефактов к соответствующим решениям.
4. Отправить ссылку на репозиторий с оформленным отчётом в систему обучения.

------

### Инструменты и дополнительные материалы

1. Yandex Cloud — виртуальные машины стенда.
2. [TeamCity](https://www.jetbrains.com/help/teamcity/) — управление сборками и тестами.
3. [Apache Maven](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html) — сборка Java-приложения.
4. [Nexus Repository](https://help.sonatype.com/en/maven-repositories.html) — хранение Maven-пакетов.
5. [Ansible](https://docs.ansible.com/ansible/latest/index.html) — подготовка узла Nexus.
6. [Мой fork](https://github.com/maksimdemin18/example-teamcity-homework) исходного репозитория [aragastmatb/example-teamcity](https://github.com/aragastmatb/example-teamcity).

------

### Подготовка к выполнению

1. Создать ВМ для TeamCity Server с 4 vCPU и 4 ГБ RAM и выполнить первоначальную настройку.
2. Создать ВМ для TeamCity Agent с 2 vCPU и 4 ГБ RAM, указать `SERVER_URL` и авторизовать агент.
3. Сделать fork репозитория приложения.
4. Создать ВМ для Nexus с 2 vCPU и 4 ГБ RAM и выполнить Ansible playbook.

### Решение:

Для стенда использовал три виртуальные машины в Yandex Cloud:

| Назначение | vCPU | RAM | Публичный IP |
| --- | ---: | ---: | --- |
| TeamCity Server | 4 | 4 ГБ | `153.51.183.202` |
| TeamCity Agent | 2 | 4 ГБ | `153.51.168.34` |
| Nexus | 2 | 4 ГБ | `153.51.179.33` |

В таблице приведены выбранные параметры стенда. Скриншот SSH-сеансов ниже подтверждает доступ к трём узлам; сведения о количестве vCPU и объёме RAM на нём не отображаются.

![SSH-подключения к серверу TeamCity, агенту и Nexus](images/01-infrastructure.png)

TeamCity Server и Agent запустил в контейнерах на основе образов `jetbrains/teamcity-server` и `jetbrains/teamcity-agent`. Конфигурации запуска находятся в каталоге [deploy](deploy/).

При первом запуске TeamCity указал каталог данных `/data/teamcity_server/datadir`. Версия сервера на скриншоте — **2026.3, build 268273**.

![Первый запуск TeamCity](images/02-teamcity-first-start.png)

Создал учётную запись администратора и открыл интерфейс TeamCity.

![TeamCity после первоначальной настройки](images/03-teamcity-ready.png)

Для агента указал адрес сервера:

```text
SERVER_URL=http://153.51.183.202:8111
```

Агент `homework-agent` подключён, авторизован и включён. Он находится в пуле `Default` и используется в последующих сборках.

![Подключённый и авторизованный агент homework-agent](images/04-agent-authorized.png)

Nexus подготовил через [Ansible playbook](infrastructure/site.yml). На приложенном снимке показан успешный повторный запуск:

```text
nexus-01 : ok=10 changed=0 unreachable=0 failed=0 skipped=0 rescued=0 ignored=0
```

Ошибок и недоступных узлов нет. Значение `changed=0` означает, что при этом запуске изменения не потребовались. Контейнер `nexus` использует образ `sonatype/nexus3:3.90.8`; проверка состояния показала `status=running`, `oom=false`, `restarts=0`.

![Успешный запуск Ansible и работающий контейнер Nexus](images/05-nexus-ansible.png)

Адреса интерфейсов стенда:

- TeamCity — `http://153.51.183.202:8111`.
- Nexus — `http://153.51.179.33:8081`.

------

### Задание 1. Проект и первая сборка — пункты 1–3

1. Создать проект TeamCity на основе своего fork.
2. Выполнить автоматическое определение конфигурации.
3. Сохранить необходимые шаги и запустить первую сборку `master`.

### Решение:

Создал проект `example-teamcity` в разделе «Учебные работы». В качестве источника кода использовал свой репозиторий `maksimdemin18/example-teamcity-homework`.

После **Auto-detect** сохранил Maven-шаг в конфигурации **Build and deploy** и запустил первую сборку ветки `master`.

| Параметр | Результат |
| --- | --- |
| Сборка | **#1** |
| Ветка | `master` |
| Статус | **Success** |
| Тесты | **5 прошли успешно** |
| Продолжительность | **32 секунды** |
| Агент | `homework-agent` |
| Запуск | Ручной |

![Первая успешная сборка master](images/06-first-master-build.png)

------

### Задание 2. Условия сборки и публикация в Nexus — пункты 4–7

1. Для `master` выполнять `mvn clean deploy`, для остальных веток — `mvn clean test`.
2. Загрузить Maven settings с настройками доступа к Nexus.
3. Изменить ссылки в `pom.xml`.
4. Запустить сборку `master` и проверить пакет в Nexus.

### Решение:

Настроил два Maven-шага. В обоих шагах путь к POM — `pom.xml`.

| Шаг | Goals | Условие выполнения |
| --- | --- | --- |
| Tests for other branches | `clean test` | `teamcity.build.branch.is_default` equals `false` |
| Deploy master to Nexus | `clean deploy` | `teamcity.build.branch.is_default` equals `true` |

Основная ветка проекта — `master`. Поэтому первый шаг предназначен для других веток, а второй — для основной ветки.

![Maven-шаги и условия их выполнения](images/07-build-steps.png)

В [сохранённой конфигурации](https://github.com/maksimdemin18/example-teamcity-homework/blob/64205bc5cfa533c35c0be82ece66aeb211414af0/.teamcity/settings.kts) для обоих шагов указаны дополнительные аргументы:

```text
-B -Dmaven.test.failure.ignore=false
```

Выбран файл Maven settings **`nexus-settings.xml`**. В отчёт включён [шаблон settings.xml](teamcity/settings.xml) без значений паролей. ID серверов в нём соответствуют ID репозиториев в POM: `nexus-releases` и `nexus-snapshots`.

В [pom.xml](https://github.com/maksimdemin18/example-teamcity-homework/blob/4ec88e81ebe723359ac385bc11427f21ba3fe267/pom.xml) настроены:

| Параметр | Значение |
| --- | --- |
| Координаты приложения | `org.netology:plaindoll:0.0.3-SNAPSHOT` |
| URL проекта | Мой fork `maksimdemin18/example-teamcity-homework` |
| Адрес Nexus | Свойство `${env.NEXUS_URL}` |
| Release-репозиторий | `${nexus.url}/repository/maven-releases/` |
| SNAPSHOT-репозиторий | `${nexus.url}/repository/maven-snapshots/` |

После изменения настроек выполнил сборку **#2** ветки `master`. Она завершилась со статусом **Success**: прошли **5 тестов**, общая продолжительность составила **41 секунду**. В журнале виден шаг **Deploy master to Nexus**.

![Успешная сборка master с шагом deploy](images/08-master-deploy.png)

В Nexus через **Browse → maven-public** найден пакет `org/netology/plaindoll/0.0.3-SNAPSHOT`. На снимке виден файл:

```text
plaindoll-0.0.3-20261209.160032-1.jar
```

Рядом находятся POM, контрольные суммы и Maven metadata.

![Пакет plaindoll в Nexus](images/09-nexus-package.png)

На скриншоте открыта группа `maven-public`. Он подтверждает доступность пакета в Nexus. Адрес назначения для SNAPSHOT в POM — `maven-snapshots`; группа `maven-public` используется на снимке для просмотра пакета.

------

### Задание 3. Конфигурация TeamCity в Git — пункт 8

Сохранить build configuration в репозиторий.

### Решение:

Сохранил настройки проекта в формате Kotlin DSL в каталог `.teamcity` своего fork через **Versioned Settings**.

- [Первый экспорт конфигурации в рамках этой работы — коммит 7ce5951](https://github.com/maksimdemin18/example-teamcity-homework/commit/7ce5951b1b5094f94851741414835c3f6faf0a0f).
- [Каталог .teamcity в master](https://github.com/maksimdemin18/example-teamcity-homework/tree/master/.teamcity).
- [Окончательные настройки с правилами артефактов — коммит 64205bc](https://github.com/maksimdemin18/example-teamcity-homework/blob/64205bc5cfa533c35c0be82ece66aeb211414af0/.teamcity/settings.kts).

В конфигурации сохранены два Maven-шага, условия их выполнения, аргументы Maven и имя выбранного settings-файла. Позднее в неё добавлен VCS trigger.

Экспорт использует `root(DslContext.settingsRoot)`. Это ссылка на VCS root, выбранный для хранения настроек. URL репозитория, основная ветка и Branch specification отдельными значениями в этом файле не описаны. Загруженный Maven settings и параметры окружения также требуют настройки на сервере. Эти внешние зависимости перечислены в [описании конфигурации](teamcity/CONFIGURATION.md).

------

### Задание 4. Новый метод, тест и feature-сборка — пункты 9–13

1. Создать ветку `feature/add_reply`.
2. Добавить в `Welcomer` метод, возвращающий реплику со словом `hunter`.
3. Добавить тест на наличие этого слова.
4. Отправить изменения в новую ветку.
5. Убедиться, что сборка запустилась автоматически и тесты прошли.

### Решение:

Создал ветку `feature/add_reply`. В класс [Welcomer](https://github.com/maksimdemin18/example-teamcity-homework/blob/4ec88e81ebe723359ac385bc11427f21ba3fe267/src/main/java/plaindoll/Welcomer.java) добавил метод:

```java
public String sayReply() {
    return "I hear you, good hunter.";
}
```

В [WelcomerTest](https://github.com/maksimdemin18/example-teamcity-homework/blob/4ec88e81ebe723359ac385bc11427f21ba3fe267/src/test/java/plaindoll/WelcomerTest.java) добавил тест:

```java
@Test
public void welcomerSaysReply() {
    assertThat(welcomer.sayReply(), containsString("hunter"));
}
```

Изменения отправлены в GitHub: [коммит Add hunter reply and test — 4dcb87a](https://github.com/maksimdemin18/example-teamcity-homework/commit/4dcb87a7f28c551f564509366fbd4b8d90f76469).

Пять исходных тестов сохранены. Вместе с новым методом в классе стало **6 тестов**. VCS trigger добавлен отдельным [коммитом b5f2982](https://github.com/maksimdemin18/example-teamcity-homework/commit/b5f2982b8b4a7659a6da4dab1c47b128780981e3).

На имеющемся скриншоте сборки **#4** проверена ветка **master**: все **6 тестов** завершились успешно, включая `WelcomerTest.welcomerSaysReply`.

![Шесть успешных тестов в сборке master номер 4](images/10-master-six-tests.png)

**Результат по пункту 13:** VCS trigger настроен. Автоматический запуск зафиксирован у сборки **#4 ветки master после merge** — подтверждение приведено в следующем разделе. Отдельная автоматическая сборка `feature/add_reply` до merge в сохранённых материалах не зафиксирована, поэтому эта часть пункта 13 остаётся без отдельного подтверждения.

------

### Задание 5. Merge в master — пункт 14

Перенести изменения из `feature/add_reply` в `master` через Merge.

### Решение:

Создал и слил [Pull Request #1 — Add hunter reply and test](https://github.com/maksimdemin18/example-teamcity-homework/pull/1).

| Параметр | Значение |
| --- | --- |
| Репозиторий назначения | `maksimdemin18/example-teamcity-homework` |
| Основная ветка | `master` |
| Ветка изменений | `feature/add_reply` |
| Состояние PR | **Merged** |
| Merge-коммит | [4ec88e8](https://github.com/maksimdemin18/example-teamcity-homework/commit/4ec88e81ebe723359ac385bc11427f21ba3fe267) |

Метод `sayReply()` и его тест присутствуют в `master`. На странице изменения TeamCity указан merge-коммит `4ec88e81ebe723359ac385bc11427f21ba3fe267`, два его родителя и связанная сборка **#4 ветки master**.

Сборка запустилась автоматически: в строке **Triggered** указан источник **Git**. Она завершилась со статусом **Success**; прошли **6 тестов**, продолжительность составила **21 секунду**.

![Merge-коммит и автоматическая master-сборка номер 4](images/12-master-merge-trigger.png)

Этот снимок связывает PR №1 с последующей сборкой `master`. Он подтверждает автоматический запуск после merge; отдельная feature-сборка до merge на нём не показана.

------

### Задание 6. Проверка Artifacts до настройки — пункт 15

После merge убедиться, что JAR приложения ещё не опубликован в артефактах сборки TeamCity.

### Решение:

После merge открыл **Artifacts** у сборки **#4 ветки master**. Сборка завершилась успешно, но вкладка содержала сообщение:

```text
No user-defined artifacts in this build.
```

JAR приложения среди пользовательских артефактов отсутствовал. В конфигурации на [merge-коммите 4ec88e8](https://github.com/maksimdemin18/example-teamcity-homework/blob/4ec88e81ebe723359ac385bc11427f21ba3fe267/.teamcity/settings.kts) свойство `artifactRules` ещё не было задано.

![Сборка master номер 4: пользовательский JAR отсутствует](images/13-master-before-artifacts.png)

На снимке включено отображение скрытых артефактов. Каталог `.teamcity` содержит служебные журналы, параметры, данные Performance Monitor и `maven-build-info.xml.gz`. Эти файлы не являются JAR приложения и не противоречат отсутствию пользовательских артефактов.

Публикация Maven-пакета в Nexus и загрузка файлов в TeamCity Artifacts настраиваются отдельно. До добавления Artifact paths пакет был доступен в Nexus, а JAR приложения во вкладке TeamCity Artifacts сборки #4 отсутствовал.

------

### Задание 7. Публикация JAR в TeamCity — пункты 16–17

1. Настроить сбор JAR в артефакты TeamCity.
2. Повторно собрать `master` и проверить результат.

### Решение:

После проверки сборки #4 настроил **Build and deploy → Settings → General → Artifact paths**:

```text
+:target/*.jar => jars
-:target/original-*.jar => jars
```

Первое правило выбирает JAR из `target` и помещает его в папку `jars` артефактов сборки. Второе исключает резервный JAR с префиксом `original-`. Для обоих правил указано одинаковое назначение `jars`.

В **Publish artifacts** выбрал **Only if build status is successful**. Правила публикации сохранены [коммитом 39ca1c4](https://github.com/maksimdemin18/example-teamcity-homework/commit/39ca1c4eeaa58f30d9a5b21a0baddb9ae5e0dcd1), а режим публикации только при успешном статусе — [коммитом 64205bc](https://github.com/maksimdemin18/example-teamcity-homework/commit/64205bc5cfa533c35c0be82ece66aeb211414af0).

![Правила артефактов и PublishMode.SUCCESSFUL в Git](images/15-artifact-settings-commit.png)

После сохранения настроек выполнилась новая сборка **#5 ветки master**:

| Параметр | Результат |
| --- | --- |
| Статус | **Success** |
| Тесты | **6 прошли успешно** |
| Продолжительность | **21 секунда** |
| Агент | `homework-agent` |
| Размер JAR в интерфейсе | **3.16 KB** |

Во вкладке **Artifacts** появился файл:

```text
jars/plaindoll-0.0.3-SNAPSHOT.jar
```

![Сборка master номер 5: JAR опубликован в TeamCity Artifacts](images/16-master-with-artifacts.png)

В интерфейсе раскрыто содержимое JAR: видны `META-INF`, Maven metadata, `MANIFEST.MF`, а также `HelloPlayer.class` и `Welcomer.class`.

Получены два отдельных результата: **в сборке #4 пользовательского JAR нет**, а **в сборке #5 после изменения правил он опубликован**.

------

### Задание 8. Проверка итоговой конфигурации — пункт 18

Убедиться, что конфигурация в репозитории соответствует настройкам TeamCity.

### Решение:

Сверил [.teamcity/settings.kts на коммите 64205bc](https://github.com/maksimdemin18/example-teamcity-homework/blob/64205bc5cfa533c35c0be82ece66aeb211414af0/.teamcity/settings.kts) с сохранёнными настройками и результатами сборок.

| Что проверено | Состояние в Git |
| --- | --- |
| Maven-шаги | Есть `clean test` и `clean deploy` |
| Условия | Есть `is_default=false` и `is_default=true` |
| Аргументы Maven | В обоих шагах `-B -Dmaven.test.failure.ignore=false` |
| Выбор Maven settings | Есть ссылка на `nexus-settings.xml` |
| Автозапуск | Есть VCS trigger; автоматический запуск master после merge подтверждён сборкой #4 |
| VCS root | Используется `DslContext.settingsRoot`; URL и настройки веток явно не записаны |
| Публикация JAR | Есть оба правила `artifactRules` для `target/*.jar` и исключения `original-*.jar` |
| Режим публикации | `publishArtifacts = PublishMode.SUCCESSFUL` |
| Параметры окружения и содержимое Maven settings | В этом экспорте не определены; настраиваются на сервере отдельно |

Фрагмент итоговой конфигурации:

```kotlin
artifactRules = """
    +:target/*.jar => jars
    -:target/original-*.jar => jars
""".trimIndent()
publishArtifacts = PublishMode.SUCCESSFUL
```

В **Versioned Settings → Change Log** видны коммиты экспорта, добавления VCS trigger и изменения общих настроек. Последние записи `39ca1c4` и `64205bc` соответствуют изменениям артефактов в GitHub.

![История сохранения настроек TeamCity в VCS](images/14-versioned-settings-history.png)

Описание внешних настроек и шаблон аутентификации находятся в [teamcity/CONFIGURATION.md](teamcity/CONFIGURATION.md) и [teamcity/settings.xml](teamcity/settings.xml). Дочерний Kotlin-экспорт ссылается на выбранный VCS root и Maven settings, но не содержит их полного определения. Уровень наследования параметров от родительского проекта отдельно на снимках не зафиксирован. Значения паролей, токены GitHub и закрытые SSH-ключи в отчёт не включены.

Настройки шагов, условий, триггера и публикации JAR сохранены в Git; результат публикации подтверждён сборкой #5.

------

### Сводка результатов

| Этап | Подтверждение |
| --- | --- |
| Подготовка TeamCity и агента | Снимки первого запуска, интерфейса и авторизованного `homework-agent` |
| Подготовка Nexus | Успешный Ansible PLAY RECAP и работающий контейнер |
| Первая сборка `master` | **#1, Success, 5 тестов** |
| Deploy в Nexus | **#2, Success, 5 тестов** и пакет в Nexus |
| Конфигурация в Git | Каталог `.teamcity`, первый экспорт `7ce5951` |
| Метод и тест | Коммит `4dcb87a`, код присутствует в `master` |
| Автоматическая feature-сборка до merge | **Отдельное подтверждение не зафиксировано** |
| Merge | PR **#1**, merge-коммит `4ec88e8` |
| Автоматическая сборка после merge | **#4, master, Triggered: Git, Success, 6 тестов** |
| TeamCity Artifacts до настройки | **#4: No user-defined artifacts in this build**, JAR отсутствует |
| TeamCity Artifacts после настройки | **#5, Success, 6 тестов**, опубликован `jars/plaindoll-0.0.3-SNAPSHOT.jar` |
| Окончательная конфигурация в Git | Коммиты `39ca1c4` и `64205bc`, правила публикации сохранены |

Номера сборок в таблице взяты из интерфейса. Они не подставляются вместо неизвестных внутренних `buildId` при составлении ссылок.

------

### Ответ к заданию — пункт 19

**Репозиторий с решением:** [maksimdemin18/example-teamcity-homework](https://github.com/maksimdemin18/example-teamcity-homework).

В репозитории находятся исходный код приложения, тесты, конфигурация `.teamcity`, этот отчёт, скриншоты и файлы учебного стенда. Проверяемые результаты описаны по пунктам задания; ограничение подтверждения автоматической feature-сборки отражено в пункте 13 и сводке.

------

### Дополнительные материалы

- [Хранение настроек TeamCity в системе контроля версий](https://www.jetbrains.com/help/teamcity/storing-project-settings-in-version-control.html).
- [Настройка VCS trigger](https://www.jetbrains.com/help/teamcity/configuring-vcs-triggers.html).
- [Общие настройки сборки и Artifact paths](https://www.jetbrains.com/help/teamcity/configuring-general-settings.html).
- [Артефакты сборки и скрытые служебные артефакты](https://www.jetbrains.com/help/teamcity/build-artifact.html).
