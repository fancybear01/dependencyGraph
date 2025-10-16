# Dependency Graph Visualizer

Инструмент для визуализации графа зависимостей пакетов Alpine Linux.

## Возможности

- 📦 Анализ зависимостей пакетов Alpine Linux
- 🔄 Построение графа зависимостей методом BFS
- 🔍 Обнаружение циклических зависимостей
- 🎨 Визуализация через Graphviz (DOT + PNG)
- 🌲 Вывод зависимостей в виде ASCII-дерева
- 🧪 Режим тестирования с локальными файлами
- 🔧 Фильтрация пакетов по подстроке

## Требования

- Java 11+
- Gradle (включен wrapper)
- Graphviz (опционально, для генерации PNG изображений)

## Быстрый старт

### 1. Сборка проекта

```bash
.\gradlew.bat build
```

### 2. Запуск

#### Анализ реального пакета из репозитория Alpine Linux:

```bash
.\gradlew.bat run --args="-p busybox -u https://dl-cdn.alpinelinux.org/alpine/v3.20/main/x86_64 --graphviz --ascii"
```

#### Тестовый режим (локальный файл):

```bash
.\gradlew.bat run --args="-p A -t src/main/kotlin/test/test_complex.txt --graphviz --ascii"
```

## Параметры командной строки

| Параметр | Описание | Обязательный |
|----------|----------|--------------|
| `-p, --package` | Имя анализируемого пакета | ✅ Да |
| `-u, --url` | URL репозитория Alpine Linux | Для реального режима |
| `-t, --test` | Путь к файлу тестового репозитория | Для тестового режима |
| `--ascii` | Вывод зависимостей в виде ASCII-дерева | Нет |
| `--graphviz` | Генерация Graphviz диаграммы | Нет |
| `--open` | Открыть PNG изображение после генерации | Нет |
| `-f, --filter` | Исключить пакеты, содержащие подстроку | Нет |
| `-h, --help` | Показать справку | Нет |

## Примеры использования

### Пример 1: Простой пакет

```bash
.\gradlew.bat run --args="-p musl -u https://dl-cdn.alpinelinux.org/alpine/v3.20/main/x86_64 --graphviz"
```

### Пример 2: С ASCII-деревом

```bash
.\gradlew.bat run --args="-p alpine-base -u https://dl-cdn.alpinelinux.org/alpine/v3.20/main/x86_64 --ascii"
```

### Пример 3: С фильтром

```bash
.\gradlew.bat run --args="-p busybox -u https://dl-cdn.alpinelinux.org/alpine/v3.20/main/x86_64 -f doc --graphviz"
```

### Пример 4: Тестовый граф с циклами

```bash
.\gradlew.bat run --args="-p A -t src/main/kotlin/test/test_cycle.txt --graphviz --ascii"
```

## Формат тестового файла

Файл содержит описание графа, где пакеты - заглавные латинские буквы:

```
A -> B C
B -> D
C -> D E
D ->
E ->
```

## Выходные файлы

Все сгенерированные файлы сохраняются в папку `output/`:

- `output/dependency_graph_<пакет>.dot` - граф в формате DOT
- `output/dependency_graph_<пакет>.png` - изображение графа (если установлен Graphviz)

## Структура проекта

```
src/main/kotlin/
├── cli/           # Точка входа приложения
├── loader/        # Загрузка данных (APKINDEX, тестовые файлы)
├── logic/         # Основная логика (BFS, циклы, визуализация)
├── model/         # Модели данных
├── util/          # Утилиты (парсинг аргументов)
└── test/          # Тестовые графы
```