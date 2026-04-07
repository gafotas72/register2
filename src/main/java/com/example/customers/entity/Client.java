package com.example.customers.entity;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Entity class representing a client in the system.
 * Contains information about the client including name, email, phone, and address.
 */
@Entity
@Table(name = "clients")
@SuppressFBWarnings(value = "EI_EXPOSE_REP", justification = "Entity class requires mutable fields for JPA")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid email format")
    private String email;

    private String phone;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private Address address;

    /**
     * Default constructor required by JPA.
     */
    public Client() {
    }

    /**
     * Constructs a new Client with the specified name, email, and phone.
     *
     * @param name  the client's name
     * @param email the client's email
     * @param phone the client's phone number
     */
    public Client(final String name, final String email, final String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    /**
     * Constructs a new Client with all fields including address.
     *
     * @param name    the client's name
     * @param email   the client's email
     * @param phone   the client's phone number
     * @param address the client's address
     */
    public Client(final String name, final String email, final String phone, final Address address) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }

    /**
     * Gets the client's ID.
     *
     * @return the client's ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the client's ID.
     *
     * @param id the client's ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * Gets the client's name.
     *
     * @return the client's name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the client's name.
     *
     * @param name the client's name
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * Gets the client's email.
     *
     * @return the client's email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the client's email.
     *
     * @param email the client's email
     */
    public void setEmail(final String email) {
        this.email = email;
    }

    /**
     * Gets the client's phone number.
     *
     * @return the client's phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the client's phone number.
     *
     * @param phone the client's phone number
     */
    public void setPhone(final String phone) {
        this.phone = phone;
    }

    /**
     * Gets the client's address.
     *
     * @return the client's address
     */
    public Address getAddress() {
        return address;
    }

    /**
     * Sets the client's address.
     *
     * @param address the client's address
     */
    public void setAddress(final Address address) {
        this.address = address;
    }
}
