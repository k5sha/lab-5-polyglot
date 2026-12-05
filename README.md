# Лабораторна робота №5 (Java 25 & Kotlin Polyglot Interop)

## Опис проєкту

Загалом реалізовано сервіс розрахунку вартості каталогу товарів, який поєднує код на Java 25 та Kotlin
Основний функціонал розділено між Java-репозиторієм та Kotlin-сервісом:
- **`ProductBatchQuery` та `PricingSummary`** - незмінні Java `record`-моделі з валідацією вхідних даних
- **`JavaProductRepository`** - репозиторій на Java, що імітує затримку запиту до БД (150–250 мс) і позначає можливу відсутність ціни через `@Nullable` (JSpecify)
- **`ProductCatalogOptimizer`** - сервіс на Kotlin, який паралельно опитує репозиторій за допомогою корутин на Virtual Threads, підставляє ціну за замовчуванням замість `null` та надає зручний API для виклику з Java (`@JvmStatic`, `@JvmOverloads`, `@Throws`)
- **`ProductRepositoryExtensionsKt`** - extension-функція `storeHeader()` для `JavaProductRepository`, яка викликається з Java як статичний метод

Залежностями в проєкті керує `Gradle`, а коректність взаємодії між Java та Kotlin підтверджено тестами на `JUnit 5`. Також написано клієнт `HybridApp`, який демонструє роботу всього функціоналу

## Розрахунок варіанта

$$V = 5 \bmod 3 = 2$$

**Варіант $V = 2$:** Оптимізатор динамічного каталогу та цінових стратегій

## Інструкція із запуску та тестування

> Для збірки проєкту та виконання тестів потрібна встановлена JDK 25+

Запуск повної збірки проєкту:

```bash
./gradlew build
```

Запуск юніт-тестів:

```bash
./gradlew test
```

Запуск клієнтського додатка `HybridApp`:

```bash
./gradlew run
```

Верифікація версії згенерованого байткоду:

```bash
javap -v build/classes/kotlin/main/ua/kpi/comsys/polyglot/kotlin/ProductCatalogOptimizer.class | grep "major version"
```

## Результати запуску та верифікація байткоду

Вивід демонстраційного клієнта `./gradlew run`:

```text
> Task :run
=== Java 25 <-> Kotlin Polyglot Interop Application ===
Extension Result: << STORE: KPI-COMSYS-MAIN >>
Processed result: PricingSummary[processedCount=4, totalCatalogValue=1959.49, categories=[GENERAL]]
```

Перевірка версії байткоду згенерованих Kotlin-класів:

```text
  major version: 69
```

## Покриття тестами
<img width="1161" height="158" alt="image" src="https://github.com/user-attachments/assets/c8911a1f-6e94-4972-82d8-0e4cc1cb5b8f" />

Покриття коду тестами (за звітом [JaCoCo](https://www.eclemma.org/jacoco/)):
- **Instructions:** 93% (100% для Java-модуля, 90% для Kotlin-модуля)
- **Branches:** 80%
- **Lines:** 97%
- **Methods:** 91%

> **Примітка:** Непокритими залишаються лише 2 рядки та 2 гілки у Kotlin-модулі - це згенеровані компілятором Kotlin синтетичні bridge-методи `$default` для підтримки анотації `@JvmOverloads`.

Запуск JaCoCo для генерації звіту (запускається автоматично разом із тестами):
```bash
./gradlew test
```
Після генерації звіту відкрийте файл `build/reports/jacoco/test/html/index.html` у браузері.
