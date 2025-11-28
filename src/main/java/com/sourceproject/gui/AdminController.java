package com.sourceproject.gui;

import com.sourceproject.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

import java.util.List;

public class AdminController {

    @FXML private Button usersBtn;
    @FXML private Button mastersBtn;
    @FXML private Button servicesBtn;
    @FXML private Button addMasterBtn;
    @FXML private Button addServiceBtn;
    @FXML private Button assignBtn;
    @FXML private Button appointBtn;
    @FXML private Button logoutBtn;
    @FXML private Button appointmentsFilterBtn;

    @FXML
    private void initialize() {

        usersBtn.setOnAction(e -> showUsers());
        mastersBtn.setOnAction(e -> showMasters());
        servicesBtn.setOnAction(e -> showServices());
        addMasterBtn.setOnAction(e -> addMaster());
        addServiceBtn.setOnAction(e -> addService());
        assignBtn.setOnAction(e -> assignService());
        appointBtn.setOnAction(e -> showAppointments());
        logoutBtn.setOnAction(e -> logout());
        appointmentsFilterBtn.setOnAction(e ->
                open("/com/sourceproject/gui/AdminAppointmentsView.fxml", "Фильтр всех записей")
        );
    }

    private void showUsers() {
        List<User> list = GUIApplication.userService.getAllUsers();

        if (list.isEmpty()) show("Пользователей нет");
        else show(join(list));
    }

    private void showMasters() {
        List<Master> list = GUIApplication.masterService.getAllMasters();

        if (list.isEmpty()) show("Мастеров нет");
        else show(joinMasters(list));
    }

    private void showServices() {
        List<Service> list = GUIApplication.serviceCatalog.getAllServices();

        if (list.isEmpty()) show("Услуг нет");
        else show(joinServices(list));
    }

    private void addMaster() {
        String name = input("Имя мастера:");
        if (name == null) return;

        String phone = input("Телефон:");
        if (phone == null) return;

        String pass = input("Пароль:");
        if (pass == null) return;

        String spec = input("Специализация:");
        if (spec == null) return;

        int exp = Integer.parseInt(input("Опыт (лет):"));
        double rating = Double.parseDouble(input("Начальный рейтинг:"));

        Master m = GUIApplication.masterService.addMaster(
                name,
                phone,
                pass,
                spec,
                exp,
                rating,
                GUIApplication.userService
        );

        show("Мастер добавлен:\n" + m.getInfo());
    }

    private void addService() {
        String name = input("Название услуги:");
        if (name == null) return;

        double price = Double.parseDouble(input("Цена:"));
        int dur = Integer.parseInt(input("Длительность (мин):"));

        Service s = GUIApplication.serviceCatalog.addService(name, price, dur);
        show("Услуга добавлена: " + s);
    }

    private void assignService() {
        String masterIdStr = input("ID мастера:");
        if (masterIdStr == null) return;

        Master m = GUIApplication.masterService.getMasterById(Integer.parseInt(masterIdStr));
        if (m == null) {
            show("Мастер не найден");
            return;
        }

        String serviceName = input("Название услуги:");
        if (serviceName == null) return;

        Service s = GUIApplication.serviceCatalog.getAllServices().stream()
                .filter(x -> x.getName().equalsIgnoreCase(serviceName))
                .findFirst().orElse(null);

        if (s == null) {
            show("Услуга не найдена");
            return;
        }

        // ВАЖНО: прикрепляем услугу мастеру
        m.addService(s);

        // ВАЖНО: сохраняем изменения
        GUIApplication.masterService.save();

        show("Услуга назначена мастеру");
    }

    private void showAppointments() {
        List<Appointment> list = GUIApplication.appointmentService.getAllAppointments();

        if (list.isEmpty()) show("Записей нет");
        else show(joinAppointments(list));
    }

    private void logout() {
        open("/com/sourceproject/gui/LoginView.fxml", "Вход");
        getStage().close();
    }

    // helpers -------------------------------------------------------

    private Stage getStage() {
        return (Stage) logoutBtn.getScene().getWindow();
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

    private void show(String text) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(text);
        a.showAndWait();
    }

    private String input(String msg) {
        TextInputDialog d = new TextInputDialog();
        d.setHeaderText(msg);
        return d.showAndWait().orElse(null);
    }

    private String join(List<?> list) {
        StringBuilder sb = new StringBuilder();
        list.forEach(x -> sb.append(x).append("\n"));
        return sb.toString();
    }

    private String joinMasters(List<Master> list) {
        StringBuilder sb = new StringBuilder();
        list.forEach(m -> sb.append(m.getInfo()).append("\n"));
        return sb.toString();
    }

    private String joinServices(List<Service> list) {
        StringBuilder sb = new StringBuilder();
        list.forEach(s -> sb.append(s.toString()).append("\n"));
        return sb.toString();
    }

    private String joinAppointments(List<Appointment> list) {
        StringBuilder sb = new StringBuilder();
        list.forEach(a -> sb.append(a.getSummary()).append("\n"));
        return sb.toString();
    }
}
