package com.sourceproject.model;

import java.io.Serializable;
import  java.util.concurrent.atomic.AtomicInteger;

public class User implements Serializable {
    private static final AtomicInteger counter = new AtomicInteger(0);

    private final int id;
    private String name;
    private String phone;
    private Role role;
    private String password;

    public User(String name, String phone, String password, Role role) {
        this.id = counter.incrementAndGet();
        this.name = name;
        this.phone = phone;
        this.password = password;
        this.role = role;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }

    public static void setCounter(int value) {
        counter.set(value);
    }


    public String getInfo() {
        return String.format("ID: %d | Имя: %s | Телефон: %s", id, name, phone);
    }

    @Override
    public String toString() {
        return getInfo();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User other = (User) o;
        return this.id == other.id;  // сравниваем по ID
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
