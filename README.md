# FinExchange — КП ПСП (БГУИР, кафедра ЭИ)

Каркас клиент-серверного программного комплекса поддержки банковских операций и биржевых сделок на фондовом рынке (Java 21, PostgreSQL 16, JDBC).

## Реализованные требования задания
- Многопоточный TCP-сервер с конфигурацией через `server.properties`
- Иерархия классов: `AbstractUser` (`ClientUser`, `BrokerUser`, `AdminUser`), `Security` (`Stock`, `Bond`)
- Паттерны проектирования: **Singleton** (`DatabaseConfig`), **Factory Method** (`OperationFactory`), **Strategy** (`CommissionStrategy`), **Observer** (`MarketObserver`)
- ООП-техники: инкапсуляция, перегрузка, переопределение, сериализация, абстрактные классы/интерфейсы, статические методы, обработка исключений
- Ядро сопоставления заявок (`MatchingEngine`, алгоритм Price-Time Priority)

## Быстрый запуск
1. Выполните `schema.sql` в PostgreSQL.
2. Настройте `server.properties`.
3. Соберите и запустите: `mvn test` и `by.bsuir.finexchange.network.FinExchangeServer`.
