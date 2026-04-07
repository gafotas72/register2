package com.example.customers.dto;

import com.example.customers.entity.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ClientMapper {
    /**
     * Converts a Client entity to a ClientDto.
     *
     * @param client the client entity
     * @return the client DTO
     */
    @Mapping(target = "address", qualifiedByName = "addressToDto")
    ClientDto toDto(Client client);
    
    /**
     * Converts a ClientDto to a Client entity.
     *
     * @param dto the client DTO
     * @return the client entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "address", qualifiedByName = "addressToEntity")
    Client toEntity(ClientDto dto);

    /**
     * Converts an Address entity to an AddressDto.
     *
     * @param address the address entity
     * @return the address DTO
     */
    @Named("addressToDto")
    default AddressDto addressToDto(com.example.customers.entity.Address address) {
        if (address == null) {
            return null;
        }
        return new AddressDto(
            address.getId(),
            address.getStreet(),
            address.getCity(),
            address.getState(),
            address.getZipCode(),
            address.getCountry()
        );
    }

    /**
     * Converts an AddressDto to an Address entity.
     *
     * @param dto the address DTO
     * @return the address entity
     */
    @Named("addressToEntity")
    default com.example.customers.entity.Address addressToEntity(AddressDto dto) {
        if (dto == null) {
            return null;
        }
        return new com.example.customers.entity.Address(
            dto.street(),
            dto.city(),
            dto.state(),
            dto.zipCode(),
            dto.country()
        );
    }
}
