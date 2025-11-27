package com.sourceproject.gui;

import com.sourceproject.model.Appointment;
import com.sourceproject.model.Master;
import com.sourceproject.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MasterController {

    @FXML
    private Button myServicesBtn;

    @FXML
    private Button todayBtn;

    @FXML
    private Button myClientsBtn;

    @FXML
    private Button logoutBtn;

    @FXML
    private Button appointmentsBtn;

    private Master master;

    @FXML
    private void initialize() {

        User u = GUIApplication.userService.getCurrentUser();
        master = GUIApplication.masterService.getMasterById(u.getId());

        myServicesBtn.setOnAction(e -> showServices());
        todayBtn.setOnAction(e -> showAppointmentsOnDate());
        myClientsBtn.setOnAction(e -> showClients());
        logoutBtn.setOnAction(e -> logout());
        appointmentsBtn.setOnAction(e -> showAppointments());
    }

    private void showServices() {
        open("/com/sourceproject/gui/MasterServicesView.fxml", "Мои услуги");
    }

    private void showAppointments() {
        open("/com/sourceproject/gui/MasterAppointmentsView.fxml", "Записи мастера");
    }

    private void showAppointmentsOnDate() {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setHeaderText("Введите дату (ГГГГ-ММ-ДД):");
        String input = dlg.showAndWait().orElse(null);
        if (input == null) return;

        LocalDate date;
        try {
            date = LocalDate.parse(input);
        } catch (Exception e) {
            show("Неверный формат даты");
            return;
        }

        List<Appointment> list = GUIApplication.appointmentService
                .findByMaster(master)
                .stream()
                .filter(a -> a.getDateTime().toLocalDate().equals(date))
                .toList();

        if (list.isEmpty()) {
            show("Записей нет");
            return;
        }

        StringBuilder sb = new StringBuilder("Ваши записи на " + date + ":\n\n");
        list.forEach(a -> sb.append(a.getSummary()).append("\n"));

        show(sb.toString());
    }

    private void showClients() {
        List<Appointment> list = GUIApplication.appointmentService.findByMaster(master);

        if (list.isEmpty()) {
            show("Пока клиентов нет");
            return;
        }

        Set<User> clients = list.stream()
                .map(Appointment::getUser)
                .collect(Collectors.toSet());

        StringBuilder sb = new StringBuilder("Мои клиенты:\n\n");
        clients.forEach(c -> sb.append(c.getInfo()).append("\n"));

        show(sb.toString());
    }

    private void logout() {
        open("/com/sourceproject/gui/LoginView.fxml", "Вход");
        getStage().close();
    }

    // helper methods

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

    private void show(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
