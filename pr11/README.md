# Практическая работа № 11

Файлы, исключения и устойчивый пакетный импорт в Java. Вариант 18.

Доработан стартовый проект преподавателя в пакете `ru.edu.pr08`. `ClientCsvParser` читает поля строки в `ClientDraft`, `ClientValidator` проверяет черновик, а `ClientImporter` сохраняет готовые объекты `Client` в переданный `ClientRepository`.

## Как читать код

1. [ClientCsvParser.java](src/ru/edu/pr08/ClientCsvParser.java) превращает строку CSV в три поля. Параметр `-1` в `split` сохраняет пустое поле в конце строки.
2. [ClientValidator.java](src/ru/edu/pr08/ClientValidator.java) проверяет ИНН, имя и email. Проследите, как цикл `for` проверяет цифры ИНН по одной.
3. [ClientImporter.java](src/ru/edu/pr08/ClientImporter.java) читает файл в цикле `while`. В методе `importRow` обычные `if` отвечают за вариант 18 и проверку перед сохранением.
4. [SelfCheck.java](src/ru/edu/pr08/SelfCheck.java) содержит короткие примеры для парсера, валидатора и импортёра. За частичное обновление отвечает группа `checkVariant`.

Например, после строки `1234567890;Иван;ivan@example.com` строка `1234567890;Иван Соколов;` поменяет только имя. Email сохранится, а счётчик `mergedFields` увеличится на 1.

## Запуск

Нужен JDK 17 или новее. Из корня проекта в Windows выполните:

```powershell
.\run_selfcheck.bat
.\run_selfcheck.bat --import data\clients.csv
.\run_selfcheck.bat --interactive
```

Для Linux или macOS:

```bash
bash run_selfcheck.sh
bash run_selfcheck.sh --import data/clients.csv
bash run_selfcheck.sh --interactive
```

Без аргументов запускаются 26 проверок Java и 19 сценариев из контрольного CSV. Для отдельной сверки по колонке `expected` запустите `.\run_selfcheck.bat --data data\sample.csv`. Контрольный результат: 10 принятых строк, 9 отклонённых и 4 объединённых поля. В интерактивном режиме укажите путь к CSV или нажмите Enter и введите одну карточку вручную.

## Формат данных и результат

- `data/clients.csv` — исходный файл преподавателя. Обычный CSV записывается в UTF-8 и имеет заголовок `inn;name;email`.
- `data/sample.csv` содержит исходные строки, примеры из методички и сценарии варианта 18. Четвёртая колонка `expected` содержит `OK` или `ERR:причина`. Её читает SelfCheck.
- `accepted` считает успешно обработанные строки, включая дубликаты. `rejected` считает строки с ошибками. `mergedFields` считает заполненные поля имени и email, применённые в успешных обновлениях по ИНН.
- Ошибка отдельной строки возвращается как `ImportError` с номером и причиной. Если открыть или дочитать файл невозможно, импортёр выбрасывает `IOException`. Записи передаются в репозиторий после успешного чтения файла.

## Документы

- [Отчёт по практике в PDF](REPORT.pdf)
- [Решения по варианту 18 и ответы на контрольные вопросы](DECISIONS.md)
- [Диаграмма пакетного импорта](diagrams/activity.png) · [исходник DOT](diagrams/activity.dot)
- [Диаграмма классов](diagrams/class.png) · [исходник DOT](diagrams/class.dot)
