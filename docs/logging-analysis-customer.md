# Анализ логгирования для Spring Boot Customer API

## Общая информация о проекте

- **Проект**: Spring Boot 3.2.0 REST API
- **Модель**: Customer (сущность клиента)
- **Стек**: Spring Data JPA, Spring Security, Thymeleaf, PostgreSQL
- **Текущее состояние**: Логгирование отсутствует

## Анализ текущего состояния

### Выявленные проблемы
- Нет логов в `CustomerService` (CRUD операции не отслеживаются)
- Нет логов в `CustomerController` (запросы не логируются)
- Нет логов в `GlobalExceptionHandler` (ошибки не фиксируются)
- Нет логов аутентификации в `SecurityConfig`
- Не настроен `logback-spring.xml`

### Точки для добавления логов

| Компонент | Операция | Уровень | Данные для логирования |
|-----------|----------|---------|------------------------|
| CustomerService | all() | DEBUG | Список клиентов |
| CustomerService | ofId() | DEBUG | ID клиента |
| CustomerService | add() | INFO | Созданный клиент |
| CustomerService | remove() | INFO | ID удалённого клиента |
| CustomerController | Все методы | DEBUG/INFO | Параметры запроса |
| GlobalExceptionHandler | Обработка ошибок | ERROR | Детали исключения |
| SecurityConfig | Аутентификация | INFO/WARN | Пользователь, результат |

## Варианты реализации

### Вариант 1: SLF4J + Logback (базовый) — Рекомендуется

**Преимущества:**
- Встроен в Spring Boot
- Минимальная настройка
- Хорошая производительность
- Конфигурация через `logback-spring.xml`

**Недостатки:**
- Синхронное логгирование (по умолчанию)

**Файлы для создания:**
- `src/main/resources/logback-spring.xml`

**Пример конфигурации:**
```xml
<configuration>
    <include resource="org/springframework/boot/logging/logback/defaults.xml"/>
    <include resource="org/springframework/boot/logging/logback/console-appender.xml"/>
    
    <springProfile name="default">
        <root level="INFO">
            <appender-ref ref="CONSOLE"/>
        </root>
        <logger name="com.example.customers" level="DEBUG"/>
    </springProfile>
</configuration>
```

### Вариант 2: SLF4J + Log4j2 (продвинутый)

**Преимущества:**
- Асинхронное логгирование
- Высокая производительность
- Более гибкая фильтрация

**Недостатки:**
- Требует замены starter
- Дополнительная конфигурация

### Вариант 3: Micrometer + структурное логгирование (ELK)

**Преимущества:**
- JSON-формат для ELK стека
- Метрики и трейсинг
- Корреляция логов

**Недостатки:**
- Сложность настройки
- Дополнительные зависимости

## План реализации (Вариант 1)

1. **Добавить зависимость** (уже есть в spring-boot-starter-web)

2. **Создать конфигурацию** `src/main/resources/logback-spring.xml`:
   - Консольный appender
   - Файловый appender с ротацией
   - Профили для dev/prod

3. **Добавить логи в CustomerService**:
   ```java
   @Slf4j
   public class CustomerService {
       public List<CustomerDto> all() {
           log.debug("Fetching all customers");
           return repository.findAll().stream().map(mapper::toDto).toList();
       }
       public CustomerDto add(CustomerDto dto) {
           log.info("Adding new customer: {}", dto.email());
           // ...
       }
   }
   ```

4. **Добавить логи в CustomerController**:
   - Логирование входящих запросов
   - Результаты операций

5. **Добавить логи в GlobalExceptionHandler**:
   ```java
   @Slf4j
   @RestControllerAdvice
   public class GlobalExceptionHandler {
       @ExceptionHandler(MethodArgumentNotValidException.class)
       public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException ex) {
           log.error("Validation error: {}", ex.getMessage());
           // ...
       }
   }
   ```

6. **Настроить уровни логирования** в `application.properties`:
   ```properties
   logging.level.com.example.customers=DEBUG
   logging.level.org.springframework.security=INFO
   ```

## Рекомендации

1. **Уровни логов:**
   - ERROR: критические ошибки, исключения
   - WARN: подозрительные ситуации (failed login)
   - INFO: бизнес-операции (create, update, delete)
   - DEBUG: отладочная информация

2. **Чувствительные данные:** не логировать пароли, токены, email клиентов без необходимости

3. **Формат логов:** добавить request ID для трассировки

4. **Ротация файлов:** настроить для продакшена
