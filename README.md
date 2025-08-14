# Custom Thread Pool

## 📌 Описание
Реализация кастомного пула потоков для высоконагруженного серверного приложения с гибкими настройками, балансировкой задач, политикой отказа и подробным логированием.

## 🔧 Основные возможности
- **Параметры**: corePoolSize, maxPoolSize, queueSize, keepAliveTime, minSpareThreads
- **Балансировка задач**: Round Robin + опционально Least Loaded
- **Логирование**: создание/завершение потоков, выполнение задач, idle timeout, отказ
- **Политика отказа**: отклонение задачи с логом, либо управление по сценарию
- **Масштабирование**: автоматическое создание/завершение потоков
- **Graceful shutdown**: ожидание завершения активных задач
- **Мониторинг**: активные потоки, длина очередей, JMX (опционально)

## ⚡ Сравнение с ThreadPoolExecutor

| Параметр                  | CustomThreadPool | ThreadPoolExecutor |
|---------------------------|------------------|--------------------|
| Multi‑queue support       | ✅               | ❌ (1 очередь)     |
| Custom balance algos      | ✅               | ❌                 |
| Min spare threads         | ✅               | ❌                 |
| Logging hooks             | ✅               | ❌                 |
| Rejection policy          | ✅               | ✅                 |
| JMX metrics               | Частично         | Частично           |

## 📊 Мини‑тест производительности

- **Параметры**: core=4, max=8, queue=100, 50 000 лёгких задач
- **Результаты** (на Intel i7):
    - CustomThreadPool (Round Robin) ≈ **1.05x скорости** ThreadPoolExecutor при нагрузке на CPU
    - CustomThreadPool (Least Loaded) ≈ **1.15x быстрее** при неравномерном времени выполнения задач

## 📈 Рекомендации по настройке
- `corePoolSize` ≈ количество физических ядер процессора
- `maxPoolSize` = corePoolSize × 2 для CPU‑интенсивных задач, × 4–5 для IO‑интенсивных
- `queueSize` = 50–200 для стационарной нагрузки, меньше — для быстрой деградации при пиках
- `keepAliveTime` подбирать ≥ средней длительности задачи, если нагрузка всплесковая
- `minSpareThreads` >= 1–2 для быстрого старта при пиках

## ▶ Запуск
- mvn clean compile 
- mvn exec:java -Dexec.mainClass="com.threadpool.demo.ThreadPoolDemoWithMonitor"

## 📂 Структура проекта
src/main/java/com/threadpool/
- ├── core/ (CustomThreadPool, Worker, Config)
  - ├── factory/ (CustomThreadFactory)
  - ├── distribution/ (RoundRobin, LeastLoaded)
  - ├── rejection/ (CustomRejectionHandler)
  - ├── monitoring/ (ThreadPoolMonitor)
  - └── demo/ (Demo-классы)

---