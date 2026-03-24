package com.store.ecommerce.dto;

import com.store.ecommerce.entity.enums.UserRole;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class UserDto implements Serializable {
    private final String firstName;
    private final String lastName;
    private final String address;
    private final String phone;
    private final UserRole role;
    private final Integer id;
    private final LocalDate createdAt;
    private final String email;
    private List<OrderDto> orders;

    public UserDto(String firstName, String lastName, String address, String phone, UserRole role, Integer id, LocalDate createdAt, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.phone = phone;
        this.role = role;
        this.id = id;
        this.createdAt = createdAt;
        this.email = email;
    }

    public UserDto(Integer userId, String email) {
        this.id = userId;
        this.email = email;
        this.firstName = null;
        this.lastName = null;
        this.address = null;
        this.phone = null;
        this.role = null;
        this.createdAt = null;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public UserRole getRole() {
        return role;
    }

    public Integer getId() {
        return id;
    }

    public String getName(){return this.firstName + " " + this.lastName;}

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public String getEmail() {
        return email;
    }

    public List<OrderDto> getOrders() {
        return orders;
    }

    public void setOrders(List<OrderDto> orders) {
        this.orders = orders;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDto entity = (UserDto) o;
        return Objects.equals(this.id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "firstName = " + firstName + ", " +
                "lastName = " + lastName + ", " +
                "address = " + address + ", " +
                "phone = " + phone + ", " +
                "role = " + role + "," +
                "id = " + id + " )";
    }
}