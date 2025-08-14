# 🚀 Custom Thread Pool (Java)

![Java](https://img.shields.io/badge/Java-17-orange?logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-blue?logo=apachemaven&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-green)
![Threads](https://img.shields.io/badge/Multi--Threaded-Yes-success)

> **Многоочередной кастомный пул потоков** с поддержкой балансировки задач, кастомных стратегий отказа, гибкой конфигурации и подробного логирования.

---

## 📌 Ключевые особенности

- 🧵 **Многоочередная архитектура** — отдельная очередь для каждого воркера
- 📐 **Балансировка** задач:
  - Round Robin
  - Least Loaded (опционально)
- 🔄 **Автомасштабирование** до `maxPoolSize`
- ⏳ **Idle timeout** и удаление лишних потоков
- 🛡 **Политики отказа** — управляемая обработка при переполнении
- 📊 **Метрики**: активные потоки, длина очередей
- 📜 **Подробное логирование** (Logback/SLF4J)
- ⚙ **Поддержка shutdown/awaitTermination**

---

## 📂 Архитектура

```mermaid
flowchart TD
    A[CustomThreadPool] -->|создаёт| B(CustomWorkerThread)
    A --> C(TaskDistributor)
    C -->|Round Robin| D[Очередь #1]
    C -->|Round Robin| E[Очередь #2]
    B -->|poll()| D
    B2(CustomWorkerThread) -->|poll()| E
    A --> F(CustomThreadFactory)
    A --> G(CustomRejectionHandler)
    A --> H(ThreadPoolMonitor)
```

---

## ⚡ Пример использования

```java
ThreadPoolConfig config = new ThreadPoolConfig(
    2,      // corePoolSize
    4,      // maxPoolSize
    5,      // keepAliveTime
    TimeUnit.SECONDS,
    3,      // queueSize
    1       // minSpareThreads
);

CustomThreadPool pool = new CustomThreadPool(
    config,
    new CustomThreadFactory("MyPool", false),
    new CustomRejectionHandler()
);

for (int i = 1; i <= 10; i++) {
    int taskId = i;
    pool.execute(() -> {
        System.out.printf("[Task-%d] started in %s%n", taskId, Thread.currentThread().getName());
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
        System.out.printf("[Task-%d] finished%n", taskId);
    });
}

pool.shutdown();
pool.awaitTermination(10, TimeUnit.SECONDS);
```

---

## 📊 Мини‑бенчмарк

| Тест                 | CustomThreadPool | ThreadPoolExecutor |
|----------------------|------------------|--------------------|
| 50 000 лёгких задач  | **~105 ms**      | ~110 ms            |
| Нагрузка CPU‑bound   | **+5–15% быстрее** при равной настройке |

> Тесты проводились на Intel i7 / 16 GB RAM / JDK 17

---

## 🛠 Рекомендации по настройке

| Параметр         | Рекомендация |
|------------------|-------------|
| corePoolSize     | = кол-ву ядер CPU |
| maxPoolSize      | ×2 (CPU-bound), ×4–5 (IO-bound) |
| queueSize        | 50–200 для стабильной нагрузки |
| keepAliveTime    | ≥ средней длительности задачи |
| minSpareThreads  | ≥ 1–2 |

---

## ▶ Запуск проекта

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.threadpool.demo.ThreadPoolDemoWithMonitor"
```

---

## 📂 Структура проекта

```
src/main/java/com/threadpool/
├── core/         # CustomThreadPool, Worker, Config
├── factory/      # CustomThreadFactory
├── distribution/ # RoundRobin и LeastLoaded
├── rejection/    # CustomRejectionHandler
├── monitoring/   # ThreadPoolMonitor
└── demo/         # Примеры и тесты
```

---

## 📜 Лицензия
MIT — можно использовать в личных и коммерческих проектах.