package com.example.customers.entity;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Entity class representing an address.
 * Contains address information such as street, city, state, zip code, and country.
 */
@Entity
@Table(name = "addresses")
@SuppressFBWarnings(value = "EI_EXPOSE_REP", justification = "Entity class requires mutable fields for JPA")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Street is required")
    private String street;

    @NotBlank(message = "City is required")
    private String city;

    private String state;

    @NotBlank(message = "ZipCode is required")
    @Column(name = "zip_code")
    private String zipCode;

    private String country;

    @OneToOne(mappedBy = "address")
    private Client client;

    /**
     * Default constructor required by JPA.
     */
    public Address() {
    }

    /**
     * Constructs a new Address with all fields.
     *
     * @param street  the street address
     * @param city    the city
     * @param state   the state
     * @param zipCode the zip/postal code
     * @param country the country
     */
    public Address(final String street, final String city, final String state,
                   final String zipCode, final String country) {
        this.street = street;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.country = country;
    }

    /**
     * Gets the address ID.
     *
     * @return the address ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the address ID.
     *
     * @param id the address ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * Gets the street address.
     *
     * @return the street address
     */
    public String getStreet() {
        return street;
    }

    /**
     * Sets the street address.
     *
     * @param street the street address
     */
    public void setStreet(final String street) {
        this.street = street;
    }

    /**
     * Gets the city.
     *
     * @return the city
     */
    public String getCity() {
        return city;
    }

    /**
     * Sets the city.
     *
     * @param city the city
     */
    public void setCity(final String city) {
        this.city = city;
    }

    /**
     * Gets the state.
     *
     * @return the state
     */
    public String getState() {
        return state;
    }

    /**
     * Sets the state.
     *
     * @param state the state
     */
    public void setState(final String state) {
        this.state = state;
    }

    /**
     * Gets the zip code.
     *
     * @return the zip code
     */
    public String getZipCode() {
        return zipCode;
    }

    /**
     * Sets the zip code.
     *
     * @param zipCode the zip code
     */
    public void setZipCode(final String zipCode) {
        this.zipCode = zipCode;
    }

    /**
     * Gets the country.
     *
     * @return the country
     */
    public String getCountry() {
        return country;
    }

    /**
     * Sets the country.
     *
     * @param country the country
     */
    public void setCountry(final String country) {
        this.country = country;
    }

    /**
     * Gets the client associated with this address.
     *
     * @return the associated client
     */
    public Client getClient() {
        return client;
    }

    /**
     * Sets the client associated with this address.
     *
     * @param client the associated client
     */
    public void setClient(final Client client) {
        this.client = client;
    }
}
