package com.example.customers.service;

import com.example.customers.dto.AddressDto;
import com.example.customers.dto.ClientDto;
import com.example.customers.dto.ClientMapper;
import com.example.customers.entity.Address;
import com.example.customers.entity.Client;
import com.example.customers.repository.ClientRepository;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.*;

import java.util.List;
import java.util.Optional;

import static org.testng.Assert.*;
import static org.mockito.Mockito.*;

public class ClientServiceTest {

    @Mock
    private ClientRepository repository;

    @Mock
    private ClientMapper mapper;

    private ClientService service;

    @BeforeClass
    public void initClass() {
        System.out.println("\n========================================");
        System.out.println("=== ИНИЦИАЛИЗАЦИЯ КЛАССА ТЕСТОВ ===");
        System.out.println("========================================");
    }

    @BeforeMethod
    public void setUp() {
        System.out.println("\n--- [SETUP] Инициализация тестового метода ---");
        MockitoAnnotations.openMocks(this);
        service = new ClientService(repository, mapper);
        System.out.println("[SETUP] Создан ClientService с моками repository и mapper");
    }

    @AfterMethod
    public void tearDown() {
        System.out.println("[TEARDOWN] Моки очищены");
    }

    @Test(description = "Проверка получения всех клиентов в виде DTO")
    public void returnsAllClientsAsDtos() {
        System.out.println("\n>>> TEST: returnsAllClientsAsDtos");
        System.out.println("    Шаг 1: Создание тестовых данных");
        final var entity = new Client("John", "john@test.com", "+123");
        final var dto = new ClientDto(1L, "John", "john@test.com", "+123", null);
        System.out.println("    Создан Client entity: name=" + entity.getName() + ", email=" + entity.getEmail());
        System.out.println("    Создан ClientDto: id=" + dto.id() + ", name=" + dto.name());

        System.out.println("    Шаг 2: Настройка мока repository.findAll()");
        when(repository.findAll()).thenReturn(List.of(entity));
        System.out.println("    Мок настроен: repository.findAll() возвращает List с 1 элементом");

        System.out.println("    Шаг 3: Настройка мока mapper.toDto()");
        when(mapper.toDto(entity)).thenReturn(dto);
        System.out.println("    Мок настроен: mapper.toDto(entity) возвращает dto");

        System.out.println("    Шаг 4: Вызов service.all()");
        final var result = service.all();
        System.out.println("    Результат: получено " + result.size() + " клиентов");

        System.out.println("    Шаг 5: Проверки утверждений (assertions)");
        assertEquals(1, result.size(), "Ожидалось 1 клиент, получено: " + result.size());
        System.out.println("    [PASS] Проверка размера списка: OK");

        assertEquals("John", result.get(0).name(), "Имя клиента должно быть John");
        System.out.println("    [PASS] Проверка имени первого клиента: OK");

        System.out.println("    Шаг 6: Проверка вызовов моков");
        verify(mapper).toDto(entity);
        System.out.println("    [PASS] mapper.toDto(entity) был вызван ровно 1 раз");

        System.out.println("<<< TEST COMPLETED: returnsAllClientsAsDtos\n");
    }

    @Test(description = "Проверка получения клиента по ID")
    public void returnsClientDtoById() {
        System.out.println("\n>>> TEST: returnsClientDtoById");
        System.out.println("    Шаг 1: Создание тестовых данных");
        final var entity = new Client("Jane", "jane@test.com", "+456");
        final var dto = new ClientDto(2L, "Jane", "jane@test.com", "+456", null);
        System.out.println("    Создан Client entity: id=2, name=" + entity.getName());
        System.out.println("    Создан ClientDto: id=" + dto.id() + ", name=" + dto.name());

        System.out.println("    Шаг 2: Настройка мока repository.findById(2L)");
        when(repository.findById(2L)).thenReturn(Optional.of(entity));
        System.out.println("    Мок настроен: repository.findById(2L) возвращает Optional.of(entity)");

        System.out.println("    Шаг 3: Настройка мока mapper.toDto()");
        when(mapper.toDto(entity)).thenReturn(dto);
        System.out.println("    Мок настроен: mapper.toDto(entity) возвращает dto");

        System.out.println("    Шаг 4: Вызов service.ofId(2L)");
        final var result = service.ofId(2L);
        System.out.println("    Результат: получен клиент с именем " + result.name());

        System.out.println("    Шаг 5: Проверки утверждений");
        assertNotNull(result, "Результат не должен быть null");
        System.out.println("    [PASS] Результат не null: OK");

        assertEquals("Jane", result.name(), "Имя должно быть Jane");
        System.out.println("    [PASS] Имя клиента: OK");

        assertEquals("jane@test.com", result.email(), "Email должен быть jane@test.com");
        System.out.println("    [PASS] Email клиента: OK");

        System.out.println("<<< TEST COMPLETED: returnsClientDtoById\n");
    }

    @Test(description = "Проверка возврата null когда клиент не найден")
    public void returnsNullWhenClientNotFound() {
        System.out.println("\n>>> TEST: returnsNullWhenClientNotFound");

        System.out.println("    Шаг 1: Настройка мока repository.findById(99L)");
        when(repository.findById(99L)).thenReturn(Optional.empty());
        System.out.println("    Мок настроен: repository.findById(99L) возвращает Optional.empty()");

        System.out.println("    Шаг 2: Вызов service.ofId(99L)");
        final var result = service.ofId(99L);
        System.out.println("    Результат: " + result);

        System.out.println("    Шаг 3: Проверка утверждения");
        assertNull(result, "Результат должен быть null для несуществующего клиента");
        System.out.println("    [PASS] Результат равен null: OK");

        System.out.println("<<< TEST COMPLETED: returnsNullWhenClientNotFound\n");
    }

    @Test(description = "Проверка добавления нового клиента")
    public void addsNewClientAndReturnsDto() {
        System.out.println("\n>>> TEST: addsNewClientAndReturnsDto");

        System.out.println("    Шаг 1: Создание тестовых данных");
        final var inputDto = new ClientDto(null, "Bob", "bob@test.com", "+789", null);
        final var entity = new Client("Bob", "bob@test.com", "+789");
        final var savedEntity = new Client("Bob", "bob@test.com", "+789");
        savedEntity.setId(3L);
        final var outputDto = new ClientDto(3L, "Bob", "bob@test.com", "+789", null);
        System.out.println("    inputDto: id=null, name=Bob");
        System.out.println("    savedEntity: id=3, name=Bob");
        System.out.println("    outputDto: id=3, name=Bob");

        System.out.println("    Шаг 2: Настройка моков");
        when(mapper.toEntity(inputDto)).thenReturn(entity);
        System.out.println("    mapper.toEntity(inputDto) -> entity");

        when(repository.save(entity)).thenReturn(savedEntity);
        System.out.println("    repository.save(entity) -> savedEntity (с id=3)");

        when(mapper.toDto(savedEntity)).thenReturn(outputDto);
        System.out.println("    mapper.toDto(savedEntity) -> outputDto");

        System.out.println("    Шаг 3: Вызов service.add(inputDto)");
        final var result = service.add(inputDto);
        System.out.println("    Результат: id=" + result.id() + ", name=" + result.name());

        System.out.println("    Шаг 4: Проверки утверждений");
        assertNotNull(result, "Результат не должен быть null");
        System.out.println("    [PASS] Результат не null: OK");

        assertEquals(Long.valueOf(3L), result.id(), "ID должен быть 3");
        System.out.println("    [PASS] ID клиента = 3: OK");

        assertEquals("Bob", result.name(), "Имя должно быть Bob");
        System.out.println("    [PASS] Имя клиента = Bob: OK");

        System.out.println("    Шаг 5: Проверка вызовов моков");
        verify(mapper).toEntity(inputDto);
        System.out.println("    [PASS] mapper.toEntity(inputDto) вызван");

        verify(mapper).toDto(savedEntity);
        System.out.println("    [PASS] mapper.toDto(savedEntity) вызван");

        System.out.println("<<< TEST COMPLETED: addsNewClientAndReturnsDto\n");
    }

    @Test(description = "Проверка удаления клиента по ID")
    public void removesClientById() {
        System.out.println("\n>>> TEST: removesClientById");

        System.out.println("    Шаг 1: Вызов service.remove(1L)");
        service.remove(1L);
        System.out.println("    service.remove(1L) выполнен");

        System.out.println("    Шаг 2: Проверка вызова мока");
        verify(repository).deleteById(1L);
        System.out.println("    [PASS] repository.deleteById(1L) был вызван ровно 1 раз");

        System.out.println("<<< TEST COMPLETED: removesClientById\n");
    }

    @Test(description = "Проверка возврата пустого списка")
    public void returnsEmptyListWhenNoClients() {
        System.out.println("\n>>> TEST: returnsEmptyListWhenNoClients");

        System.out.println("    Шаг 1: Настройка мока repository.findAll()");
        when(repository.findAll()).thenReturn(List.of());
        System.out.println("    Мок настроен: repository.findAll() возвращает пустой список");

        System.out.println("    Шаг 2: Вызов service.all()");
        final var result = service.all();
        System.out.println("    Результат: получен список размером " + result.size());

        System.out.println("    Шаг 3: Проверка утверждения");
        assertTrue(result.isEmpty(), "Список должен быть пустым");
        System.out.println("    [PASS] Список пустой: OK");

        System.out.println("<<< TEST COMPLETED: returnsEmptyListWhenNoClients\n");
    }

    @DataProvider(name = "clientData")
    public Object[][] clientDataProvider() {
        System.out.println("    [DATAPROVIDER] Подготовка тестовых данных");
        return new Object[][] {
            { 1L, "Alice", "alice@test.com", "+111" },
            { 2L, "Bob", "bob@test.com", "+222" },
            { 3L, "Charlie", "charlie@test.com", "+333" }
        };
    }

    @Test(dataProvider = "clientData", description = "Параметризованный тест для проверки поиска разных клиентов")
    public void findsClientsByIdFromDataProvider(final Long id, final String name, final String email, final String phone) {
        System.out.println("\n>>> TEST: findsClientsByIdFromDataProvider");
        System.out.println("    Параметры: id=" + id + ", name=" + name + ", email=" + email);

        final var entity = new Client(name, email, phone);
        final var dto = new ClientDto(id, name, email, phone, null);

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        final var result = service.ofId(id);

        assertEquals(result.id(), id);
        assertEquals(result.name(), name);
        assertEquals(result.email(), email);

        System.out.println("    [PASS] Все проверки для клиента " + name + " прошли успешно");
        System.out.println("<<< TEST COMPLETED: findsClientsByIdFromDataProvider\n");
    }

    @Test(description = "Проверка получения клиента с адресом")
    public void returnsClientWithAddress() {
        System.out.println("\n>>> TEST: returnsClientWithAddress");

        final var address = new Address("123 Main St", "New York", "NY", "10001", "USA");
        address.setId(1L);
        final var entity = new Client("Alice", "alice@test.com", "+111", address);
        entity.setId(1L);

        final var addressDto = new AddressDto(1L, "123 Main St", "New York", "NY", "10001", "USA");
        final var dto = new ClientDto(1L, "Alice", "alice@test.com", "+111", addressDto);

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        final var result = service.ofId(1L);

        assertNotNull(result, "Результат не должен быть null");
        assertEquals(result.name(), "Alice");
        assertNotNull(result.address(), "Адрес не должен быть null");
        assertEquals(result.address().street(), "123 Main St");
        assertEquals(result.address().city(), "New York");

        System.out.println("    [PASS] Клиент с адресом найден");
        System.out.println("<<< TEST COMPLETED: returnsClientWithAddress\n");
    }

    @Test(description = "Проверка добавления клиента с адресом")
    public void addsNewClientWithAddress() {
        System.out.println("\n>>> TEST: addsNewClientWithAddress");

        final var addressDto = new AddressDto(null, "456 Oak Ave", "Boston", "MA", "02101", "USA");
        final var inputDto = new ClientDto(null, "Bob", "bob@test.com", "+789", addressDto);

        final var address = new Address("456 Oak Ave", "Boston", "MA", "02101", "USA");
        final var entity = new Client("Bob", "bob@test.com", "+789", address);

        final var savedAddress = new Address("456 Oak Ave", "Boston", "MA", "02101", "USA");
        savedAddress.setId(2L);
        final var savedEntity = new Client("Bob", "bob@test.com", "+789", savedAddress);
        savedEntity.setId(3L);

        final var outputAddressDto = new AddressDto(2L, "456 Oak Ave", "Boston", "MA", "02101", "USA");
        final var outputDto = new ClientDto(3L, "Bob", "bob@test.com", "+789", outputAddressDto);

        when(mapper.toEntity(inputDto)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(savedEntity);
        when(mapper.toDto(savedEntity)).thenReturn(outputDto);

        final var result = service.add(inputDto);

        assertNotNull(result, "Результат не должен быть null");
        assertEquals(result.name(), "Bob");
        assertNotNull(result.address(), "Адрес не должен быть null");
        assertEquals(result.address().city(), "Boston");
        assertEquals(result.address().zipCode(), "02101");

        verify(mapper).toEntity(inputDto);
        verify(repository).save(entity);
        verify(mapper).toDto(savedEntity);

        System.out.println("    [PASS] Клиент с адресом успешно добавлен");
        System.out.println("<<< TEST COMPLETED: addsNewClientWithAddress\n");
    }

    @Test(description = "Проверка клиента без адреса")
    public void returnsClientWithoutAddress() {
        System.out.println("\n>>> TEST: returnsClientWithoutAddress");

        final var entity = new Client("NoAddress", "noaddress@test.com", "+000");
        entity.setId(1L);

        final var dto = new ClientDto(1L, "NoAddress", "noaddress@test.com", "+000", null);

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        final var result = service.ofId(1L);

        assertNotNull(result, "Результат не должен быть null");
        assertEquals(result.name(), "NoAddress");
        assertNull(result.address(), "Адрес должен быть null");

        System.out.println("    [PASS] Клиент без адреса найден");
        System.out.println("<<< TEST COMPLETED: returnsClientWithoutAddress\n");
    }

    @AfterClass
    public void tearDownClass() {
        System.out.println("\n========================================");
        System.out.println("=== ЗАВЕРШЕНИЕ ТЕСТОВ КЛАССА ===");
        System.out.println("========================================");
    }
}
