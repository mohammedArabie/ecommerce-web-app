package com.store.ecommerce.dto;

import com.store.ecommerce.entity.enums.UserRole;

import java.io.Serializable;
import java.util.Objects;

public class UserDto implements Serializable {
    private final String firstName;
    private final String lastName;
    private final String address;
    private final String phone;
    private final UserRole role;
    private final Integer id;

    public UserDto(String firstName, String lastName, String address, String phone, UserRole role, Integer id) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.phone = phone;
        this.role = role;
        this.id = id;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDto entity = (UserDto) o;
        return Objects.equals(this.id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, address, phone, role, id);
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