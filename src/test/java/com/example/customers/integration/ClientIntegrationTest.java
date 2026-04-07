package com.example.customers.integration;

import com.example.customers.dto.ClientDto;
import com.example.customers.entity.Client;
import com.example.customers.repository.ClientRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.web.servlet.MockMvc;
import org.testng.annotations.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ClientIntegrationTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClientRepository repository;

    @Autowired
    private MockMvc mockMvc;

    @BeforeClass
    public void initClass() {
        System.out.println("\n========================================");
        System.out.println("=== ИНИЦИАЛИЗАЦИЯ INTEGRATION ТЕСТОВ ===");
        System.out.println("========================================");
        System.out.println("[OK] Spring Context загружен");
        System.out.println("[OK] MockMvc настроен через @AutoConfigureMockMvc");
        System.out.println("[OK] ObjectMapper инициализирован");
        System.out.println("[OK] ClientRepository доступен");
    }

    @BeforeMethod
    public void cleanDatabase() {
        System.out.println("\n--- [SETUP] Подготовка к интеграционному тесту ---");
        repository.deleteAll();
        System.out.println("[OK] Таблица clients очищена");
    }

    @AfterMethod
    public void afterEach() {
        System.out.println("[TEARDOWN] Тест завершен");
    }

    @Test
    @WithMockUser
    public void createsAndRetrievesClient() throws Exception {
        System.out.println("\n>>> INTEGRATION TEST: createsAndRetrievesClient");

        final var input = new ClientDto(null, "Integration Test", "test@integration.com", "+999", null);
        final var jsonInput = objectMapper.writeValueAsString(input);

        mockMvc.perform(post("/api/clients")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Integration Test"))
                .andExpect(jsonPath("$.id").exists());

        final var id = repository.findAll().get(0).getId();

        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Integration Test"))
                .andExpect(jsonPath("$.email").value("test@integration.com"));

        System.out.println("<<< TEST COMPLETED: createsAndRetrievesClient\n");
    }

    @Test
    @WithMockUser
    public void listsAllClients() throws Exception {
        System.out.println("\n>>> INTEGRATION TEST: listsAllClients");

        repository.save(new Client("First", "first@test.com", "+111"));
        repository.save(new Client("Second", "second@test.com", "+222"));

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("First"))
                .andExpect(jsonPath("$[1].name").value("Second"));

        System.out.println("<<< TEST COMPLETED: listsAllClients\n");
    }

    @Test
    @WithMockUser
    public void updatesClient() throws Exception {
        System.out.println("\n>>> INTEGRATION TEST: updatesClient");

        final var saved = repository.save(new Client("Original", "original@test.com", "+111"));
        final var id = saved.getId();

        final var update = new ClientDto(id, "Updated", "updated@test.com", "+999", null);
        final var jsonUpdate = objectMapper.writeValueAsString(update);

        mockMvc.perform(put("/api/clients/" + id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"))
                .andExpect(jsonPath("$.email").value("updated@test.com"));

        System.out.println("<<< TEST COMPLETED: updatesClient\n");
    }

    @Test
    @WithMockUser
    public void deletesClient() throws Exception {
        System.out.println("\n>>> INTEGRATION TEST: deletesClient");

        final var saved = repository.save(new Client("ToDelete", "delete@test.com", "+111"));
        final var id = saved.getId();

        mockMvc.perform(delete("/api/clients/" + id).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isNotFound());

        System.out.println("<<< TEST COMPLETED: deletesClient\n");
    }

    @Test
    @WithMockUser
    public void returns404ForNonExistentClient() throws Exception {
        System.out.println("\n>>> INTEGRATION TEST: returns404ForNonExistentClient");

        mockMvc.perform(get("/api/clients/99999"))
                .andExpect(status().isNotFound());

        System.out.println("<<< TEST COMPLETED: returns404ForNonExistentClient\n");
    }

    @Test
    public void deniesAccessWithoutAuthentication() throws Exception {
        System.out.println("\n>>> INTEGRATION TEST: deniesAccessWithoutAuthentication");

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isUnauthorized());

        System.out.println("<<< TEST COMPLETED: deniesAccessWithoutAuthentication\n");
    }

    @Test
    @WithMockUser
    public void validatesRequiredFields() throws Exception {
        System.out.println("\n>>> INTEGRATION TEST: validatesRequiredFields");

        final var invalid = new ClientDto(null, "", null, null, null);
        final var jsonInvalid = objectMapper.writeValueAsString(invalid);

        mockMvc.perform(post("/api/clients")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalid))
                .andExpect(status().isBadRequest());

        System.out.println("<<< TEST COMPLETED: validatesRequiredFields\n");
    }

    @Test
    @WithMockUser
    public void handlesMultipleClientsOperations() throws Exception {
        System.out.println("\n>>> INTEGRATION TEST: handlesMultipleClientsOperations");

        final var alice = new ClientDto(null, "Alice", "alice@test.com", "+100", null);
        mockMvc.perform(post("/api/clients")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"));

        final var bob = new ClientDto(null, "Bob", "bob@test.com", "+200", null);
        mockMvc.perform(post("/api/clients")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bob)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bob"));

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        final var aliceId = repository.findAll().stream()
                .filter(c -> c.getName().equals("Alice"))
                .findFirst()
                .map(Client::getId)
                .orElseThrow();

        final var aliceUpdated = new ClientDto(aliceId, "Alice Updated", "alice.updated@test.com", "+100", null);
        mockMvc.perform(put("/api/clients/" + aliceId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aliceUpdated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Updated"));

        System.out.println("<<< TEST COMPLETED: handlesMultipleClientsOperations\n");
    }

    @AfterClass
    public void tearDownClass() {
        System.out.println("\n========================================");
        System.out.println("=== ЗАВЕРШЕНИЕ INTEGRATION ТЕСТОВ ===");
        System.out.println("========================================");
    }
}
