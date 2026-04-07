package com.example.customers.controller;

import com.example.customers.dto.ClientDto;
import com.example.customers.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.*;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

public class ClientControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private ClientService service;

    @InjectMocks
    private ClientController controller;

    @BeforeClass
    public void initClass() {
        System.out.println("\n========================================");
        System.out.println("=== ИНИЦИАЛИЗАЦИЯ КЛАССА ТЕСТОВ ===");
        System.out.println("========================================");
        objectMapper = new ObjectMapper();
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        System.out.println("[OK] MockMvc настроен в standalone режиме");
        System.out.println("[OK] Моки инициализированы");
    }

    @BeforeMethod
    public void setUp() {
        System.out.println("\n--- [SETUP] Подготовка к тесту ---");
        reset(service);
        System.out.println("[OK] Моки сброшены");
    }

    @Test
    @WithMockUser
    public void returnsAllClients() throws Exception {
        System.out.println("\n>>> TEST: returnsAllClients");

        final var dto1 = new ClientDto(1L, "John", "john@test.com", "+123", null);
        final var dto2 = new ClientDto(2L, "Jane", "jane@test.com", "+456", null);
        final var dto3 = new ClientDto(3L, "Bob", "bob@otherdomain.com", "+789", null);

        when(service.all()).thenReturn(List.of(dto1, dto2, dto3));

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John"))
                .andExpect(jsonPath("$[0].email").value("john@test.com"))
                .andExpect(jsonPath("$[1].name").value("Jane"))
                .andExpect(jsonPath("$[1].email").value("jane@test.com"))
                .andExpect(jsonPath("$[2].name").value("Bob"))
                .andExpect(jsonPath("$[2].email").value("bob@otherdomain.com"));

        verify(service, times(1)).all();
        System.out.println("<<< TEST COMPLETED: returnsAllClients\n");
    }

    @Test
    @WithMockUser
    public void returnsClientById() throws Exception {
        System.out.println("\n>>> TEST: returnsClientById");

        final var dto = new ClientDto(1L, "John", "john@test.com", "+123", null);

        when(service.ofId(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/clients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"));

        verify(service, times(1)).ofId(1L);
        System.out.println("<<< TEST COMPLETED: returnsClientById\n");
    }

    @Test
    @WithMockUser
    public void returns404WhenClientNotFound() throws Exception {
        System.out.println("\n>>> TEST: returns404WhenClientNotFound");

        when(service.ofId(99L)).thenReturn(null);

        mockMvc.perform(get("/api/clients/99"))
                .andExpect(status().isNotFound());

        System.out.println("<<< TEST COMPLETED: returns404WhenClientNotFound\n");
    }

    @Test
    @WithMockUser
    public void createsNewClient() throws Exception {
        System.out.println("\n>>> TEST: createsNewClient");

        final var input = new ClientDto(null, "Jane", "jane@test.com", "+456", null);
        final var output = new ClientDto(2L, "Jane", "jane@test.com", "+456", null);

        when(service.add(any())).thenReturn(output);

        final var jsonInput = objectMapper.writeValueAsString(input);

        mockMvc.perform(post("/api/clients")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Jane"));

        System.out.println("<<< TEST COMPLETED: createsNewClient\n");
    }

    @Test
    @WithMockUser
    public void updatesExistingClient() throws Exception {
        System.out.println("\n>>> TEST: updatesExistingClient");

        final var input = new ClientDto(1L, "John Updated", "updated@test.com", "+999", null);
        final var existing = new ClientDto(1L, "John", "old@test.com", "+111", null);

        when(service.ofId(1L)).thenReturn(existing);
        when(service.add(any())).thenReturn(input);

        final var jsonInput = objectMapper.writeValueAsString(input);
        mockMvc.perform(put("/api/clients/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInput))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"));

        System.out.println("<<< TEST COMPLETED: updatesExistingClient\n");
    }

    @Test
    @WithMockUser
    public void returns404WhenUpdatingNonExistentClient() throws Exception {
        System.out.println("\n>>> TEST: returns404WhenUpdatingNonExistentClient");

        when(service.ofId(99L)).thenReturn(null);

        mockMvc.perform(put("/api/clients/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Test\"}"))
                .andExpect(status().isNotFound());

        System.out.println("<<< TEST COMPLETED: returns404WhenUpdatingNonExistentClient\n");
    }

    @Test
    @WithMockUser
    public void deletesClient() throws Exception {
        System.out.println("\n>>> TEST: deletesClient");

        final var dto = new ClientDto(1L, "John", "john@test.com", "+123", null);

        when(service.ofId(1L)).thenReturn(dto);

        mockMvc.perform(delete("/api/clients/1").with(csrf()))
                .andExpect(status().isNoContent());

        verify(service, times(1)).remove(1L);
        System.out.println("<<< TEST COMPLETED: deletesClient\n");
    }

    @Test
    @WithMockUser
    public void returns404WhenDeletingNonExistentClient() throws Exception {
        System.out.println("\n>>> TEST: returns404WhenDeletingNonExistentClient");

        when(service.ofId(99L)).thenReturn(null);

        mockMvc.perform(delete("/api/clients/99").with(csrf()))
                .andExpect(status().isNotFound());

        System.out.println("<<< TEST COMPLETED: returns404WhenDeletingNonExistentClient\n");
    }

    @AfterClass
    public void tearDownClass() {
        System.out.println("\n========================================");
        System.out.println("=== ЗАВЕРШЕНИЕ ТЕСТОВ КЛАССА ===");
        System.out.println("========================================");
    }
}
