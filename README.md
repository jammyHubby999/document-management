# Document Management System

## Запуск основного сервиса

### 1. Запуск базы данных
```bash
docker-compose up
```
### 2. Сборка проекта
```bash
mvn clean install
```
### 3. Применение миграций
```bash
mvn liquibase:update
```
### 4. Запуск приложения
```bash
cd document_management
mvn spring-boot:run
```
## Запуск утилиты генерации

### 1. Убедитесь, что основной сервис запущен
### 2. Перейдите в директорию утилиты
```bash
cd document-generator
```
### 3. Сборка утилиты
```bash
mvn clean install
```
### 4. Запуск утилиты
```bash
mvn spring-boot:run
```
### 5. После создания документов утилита завершит работу

### 6. Настройка количества документов
```text
Измените параметр documents-count в файле:
document-generator/src/main/resources/application.yaml
```

## API основного сервиса

### 1. Создание документа:
```text
localhost:8080/document/create - Создаёт документ в статусе DRAFT. Номер генерируется автоматически.
```
### 2. Получить документы:
```text
localhost:8080/document/{id} - Вернуть один документ вместе с историей.
localhost:8080/document/list - Вернуть список документов (без истории) по списку id. 
Пагинация задается параметрами page и size.
Сортировка - параметрами sortField и sortDirection.
```
### 3. Отправить на согласование:
```text
localhost:8080/document/submit - Принимает список id (от 1 до 1000) и пытается перевести каждый документ DRAFT -> SUBMITTED.
Возвращает Map<Long, ProcessingResult> (по каждому id - результат) SUCCESS, CONFLICT, NOT_FOUND, ERROR.
```
### 4. Утвердить
```text
localhost:8080/document/approve - Принимает список id (от 1 до 1000) и пытается перевести каждый документ SUBMITTED -> APPROVED.
Возвращает Map<Long, ProcessingResult> (по каждому id - результат) SUCCESS, CONFLICT, NOT_FOUND, ERROR.
```
### 5. Поиск документов
```text
localhost:8080/document/all - Вернуть список найденных документов.
Пагинация задается параметрами page и size.
Фильтры задаются параметрами: status, author, createdDateFrom и createdDateTo (статус, автор, период дат ПО ДАТЕ СОЗДАНИЯ).
```
### 6. Проверка конкурентного утверждения
```text
localhost:8080/document/{id}/concurrent-approve - запускает несколько параллельных попыток утвердить один и тот же документ.
Параметры threads и attempts.
```

## Фоновые процессы в сервисе
```text
В классе ScheduledTaskService методы submitWorker() и approveWorker(). SUBMIT-worker проверяет БД каждые 20 минут и отправляет документы со статусом DRAFT на
согласование пачками по batchSize. APPROVE-worker проверяет БД каждые 30 минут и отправляет документы со статусом SUBMITTED на утверждение пачками по batchSize. 
Параметры document.batch, document.submit.worker.rate, document.approve.worker.rate в application.yaml
```