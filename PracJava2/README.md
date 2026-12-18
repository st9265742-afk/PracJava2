# PracJava2 — Фінансовий аналізатор

Читає транзакції з CSV (`дата,сума,опис`), рахує баланс, знаходить найбільші витрати
та будує текстові діаграми (`*` = 1000 грн) по категоріях і місяцях.

## Структура
| Клас | Роль |
|------|------|
| `Transaction` | незмінна модель (`@Value` з Lombok) |
| `DateUtils` | розбір дат `yyyy-MM-dd` / `dd-MM-yyyy` (abstract, static) |
| `TransactionCSVReader` | читання CSV з URL, `file:` або локального шляху (abstract, static, `@Log`) |
| `TransactionAnalyzer` | розрахунки та агрегація (abstract, static) |
| `TransactionReportGenerator` | формування текстових звітів (abstract, static) |
| `Main` | точка входу |

## Запуск
```
mvn test
mvn compile exec:java                      # типовий URL
mvn compile exec:java -Dexec.args="data.csv"
```
Для коректного відображення кирилиці в консолі: `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8`.
