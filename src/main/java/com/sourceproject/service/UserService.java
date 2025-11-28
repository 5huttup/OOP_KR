package com.sourceproject.service;

import com.sourceproject.model.Master;
import com.sourceproject.model.User;
import com.sourceproject.storage.FileStorage;
import com.sourceproject.model.Role;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UserService implements Serializable {
    private static final String FILE_NAME = "users.dat";

    private User currentUser;
    private List<User> users = new ArrayList<>();

    public UserService() {
        users = (List<User>) FileStorage.loadListRaw(FILE_NAME);

        // восстановление правильного счетчика iD
        int maxId = users.stream()
                .mapToInt(User::getId)
                .max()
                .orElse(0);

        User.setCounter(maxId);


        // проверка есть ли админ
        boolean adminExists = users.stream()
                .anyMatch(u -> u.getRole() == Role.ADMIN);

        if (!adminExists) {
            User admin = new User(
                    "Администратор",
                    "0000",
                    "admin",
                    Role.ADMIN
            );
            users.add(admin);
            save();
            System.out.println(">>> Создан встроенный администратор (телефон: 0000, пароль: admin)");
        }
    }

    public User addUser(String name, String phone, String password, Role role) {
        User user = new User(name, phone, password, role);
        users.add(user);
        return user;
    }
    public void addMasterUser(Master master) {
        users.add(master);
        save();
    }

    public User register(String name, String phone, String password, Role role) {
        User user = new User(name, phone, password, role);
        users.add(user);
        save();
        return user;
    }

    public User login(String phone, String password) {
        return users.stream()
                .filter(u -> u.getPhone().equals(phone) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    public List<User> getAllUsers() {
        return users;
    }

    public boolean loginUser(String phone, String password) {
        User u = login(phone, password);
        if (u != null) {
            currentUser = u;
            return true;
        }
        return false;
    }

    public User findByName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }

        return users.stream()
                .filter(u -> u.getName() != null)
                .filter(u -> u.getName().equalsIgnoreCase(name.trim()))
                .findFirst()
                .orElse(null);
    }

    public void addExistingUser(User user) {
        users.add(user);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public User findById(int id) {
        return users.stream()
                .filter(u -> u.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public void save() {
        FileStorage.saveList(users, FILE_NAME);
    }
}
