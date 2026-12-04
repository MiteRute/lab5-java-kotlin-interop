# Лабораторна робота №5: Двосторонній інтероп між Java 25 LTS та Kotlin

## Варіант
Розрахунок: `22 mod 3 = 1` = **Аналітика розподілених логів та телеметрії вузлів**.

## Опис проєкту
Реалізовано мультимовний модуль Java/Kotlin у пакеті `ua.kpi.comsys.polyglot`:
- `ua.kpi.comsys.polyglot.java` - Java records (`LogChunkRequest`, `LogAnalysisReport`), контракт null-safety JSpecify (`@NullMarked`, `@Nullable`) та репозиторій `JavaServerLogRepository`.
- `ua.kpi.comsys.polyglot.kotlin` - extension-функція `clusterBadge()` та сервіс `ServerTelemetryProcessor` на корутинах поверх віртуальних потоків Java 25 з Java-friendly фасадом `analyzeLogsAsync` (`@JvmOverloads`, `@Throws`).
- `ua.kpi.comsys.java.HybridApp` - клієнт на Java 25, який викликає Kotlin extension-функцію та асинхронний фасад із параметрами за замовчуванням.

## Запуск тестів та програми
./gradlew test
./gradlew run
