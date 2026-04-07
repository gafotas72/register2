package com.example.customers.service;

import com.example.customers.dto.ClientDto;
import com.example.customers.dto.ClientMapper;
import com.example.customers.entity.Client;
import com.example.customers.repository.ClientRepository;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@SuppressFBWarnings(value = "EI_EXPOSE_REP", justification = "Service requires injected mappers")
public class ClientService {
    private final ClientRepository repository;
    private final ClientMapper mapper;

    /**
     * Constructs a new ClientService with the specified repository and mapper.
     *
     * @param repository the client repository for data access
     * @param mapper     the mapper for converting between entities and DTOs
     */
    public ClientService(ClientRepository repository, ClientMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Retrieves all clients.
     *
     * @return list of all clients as DTOs
     */
    public List<ClientDto> all() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    /**
     * Retrieves a client by its ID.
     *
     * @param id the client ID
     * @return the client DTO or null if not found
     */
    public ClientDto ofId(final Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElse(null);
    }

    /**
     * Creates or updates a client.
     *
     * @param dto the client data
     * @return the saved client DTO
     */
    public ClientDto add(final ClientDto dto) {
        final var client = mapper.toEntity(dto);
        final var saved = repository.save(client);
        return mapper.toDto(saved);
    }

    /**
     * Deletes a client by its ID.
     *
     * @param id the client ID
     */
    public void remove(final Long id) {
        repository.deleteById(id);
    }
}
