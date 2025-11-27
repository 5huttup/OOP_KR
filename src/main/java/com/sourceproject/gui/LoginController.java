package com.sourceproject.gui;

import com.sourceproject.model.Role;
import com.sourceproject.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginBtn;

    @FXML
    private Button registerBtn;

    @FXML
    private void initialize() {
        loginBtn.setOnAction(e -> login());
        registerBtn.setOnAction(e -> registerClient());
    }

    private void login() {

        String phone = phoneField.getText().trim();
        String password = passwordField.getText().trim();

        if (!GUIApplication.userService.loginUser(phone, password)) {
            show("Ошибка", "Неверный телефон или пароль");
            return;
        }

        User user = GUIApplication.userService.getCurrentUser();

        switch (user.getRole()) {
            case CLIENT -> open("/com/sourceproject/gui/ClientView.fxml", "Клиент");
            case MASTER -> open("/com/sourceproject/gui/MasterView.fxml", "Мастер");
            case ADMIN -> open("/com/sourceproject/gui/AdminView.fxml", "Администратор");
        }

        getStage().close();
    }

    private void registerClient() {

        String name = input("Введите имя:");
        if (name == null) return;

        String phone = input("Введите телефон:");
        if (phone == null) return;

        String pass = input("Введите пароль:");
        if (pass == null) return;

        GUIApplication.userService.register(name, phone, pass, Role.CLIENT);

        show("Успех", "Регистрация выполнена");
    }

    // helper methods

    private Stage getStage() {
        return (Stage) phoneField.getScene().getWindow();
    }

    private void show(String t, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(t);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private String input(String msg) {
        TextInputDialog d = new TextInputDialog();
        d.setHeaderText(msg);
        d.setContentText(null);
        return d.showAndWait().orElse(null);
    }

    private void open(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Stage stage = new Stage();
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    getClass().getResource("/styles/light.css").toExternalForm()
            );
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
