package com.example.customers.controller;

import com.example.customers.dto.ClientDto;
import com.example.customers.service.ClientService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST controller for managing client operations.
 * Provides endpoints for CRUD operations on clients via /api/clients.
 *
 * @see ClientService
 * @see ClientDto
 */
@RestController
@RequestMapping("/api/clients")
public class ClientController {
    @SuppressFBWarnings("EI_EXPOSE_REP")
    private final ClientService service;

    /**
     * Constructs a new ClientController with the specified service.
     *
     * @param service the client service for handling business logic
     */
    public ClientController(ClientService service) {
        this.service = service;
    }

    /**
     * Retrieves all clients.
     *
     * @return list of all clients as DTOs
     */
    @GetMapping
    public List<ClientDto> all() {
        return service.all();
    }

    /**
     * Retrieves a client by its ID.
     *
     * @param id the client ID
     * @return the client DTO or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClientDto> ofId(@PathVariable final Long id) {
        final var client = service.ofId(id);
        return client != null ? ResponseEntity.ok(client) : ResponseEntity.notFound().build();
    }

    /**
     * Creates a new client.
     *
     * @param dto the client data
     * @return the created client DTO
     */
    @PostMapping
    public ResponseEntity<ClientDto> add(@Valid @RequestBody final ClientDto dto) {
        final var created = service.add(dto);
        return ResponseEntity.ok(created);
    }

    /**
     * Updates an existing client.
     *
     * @param id  the client ID
     * @param dto the updated client data
     * @return the updated client DTO or 404 if not found
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClientDto> modify(@PathVariable final Long id, @Valid @RequestBody final ClientDto dto) {
        if (service.ofId(id) == null) {
            return ResponseEntity.notFound().build();
        }
        final var updated = new ClientDto(id, dto.name(), dto.email(), dto.phone(), dto.address());
        return ResponseEntity.ok(service.add(updated));
    }

    /**
     * Deletes a client by its ID.
     *
     * @param id the client ID
     * @return 204 No Content or 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable final Long id) {
        if (service.ofId(id) == null) {
            return ResponseEntity.notFound().build();
        }
        service.remove(id);
        return ResponseEntity.noContent().build();
    }
}
