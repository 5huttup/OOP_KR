package com.sourceproject.gui;

import com.sourceproject.model.Appointment;
import com.sourceproject.model.Master;
import com.sourceproject.model.Service;
import com.sourceproject.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.List;

public class ClientController {

    @FXML
    private Button mastersBtn;

    @FXML
    private Button servicesBtn;

    @FXML
    private Button bookBtn;

    @FXML
    private Button myAppointmentsBtn;

    @FXML
    private Button logoutBtn;

    private User client;

    @FXML
    private void initialize() {

        client = GUIApplication.userService.getCurrentUser();

        mastersBtn.setOnAction(e -> showMasters());
        servicesBtn.setOnAction(e -> showServices());
        bookBtn.setOnAction(e -> book());
        myAppointmentsBtn.setOnAction(e -> showMyAppointments());
        logoutBtn.setOnAction(e -> logout());
    }

    private void showMasters() {
        open("/com/sourceproject/gui/ClientMastersView.fxml", "Список мастеров");
    }

    private void showServices() {
        open("/com/sourceproject/gui/ClientServicesView.fxml", "Список услуг");
    }

    private void book() {

        // список мастеров
        List<Master> masters = GUIApplication.masterService.getAllMasters();
        if (masters.isEmpty()) {
            show("Нет мастеров");
            return;
        }

        ChoiceDialog<Master> dlg = new ChoiceDialog<>(masters.get(0), masters);
        dlg.setTitle("Выбор мастера");
        dlg.setHeaderText("Выберите мастера:");
        Master master = dlg.showAndWait().orElse(null);
        if (master == null) return;

        // выбор услуги
        List<Service> services = master.getServices();
        if (services.isEmpty()) {
            show("У мастера нет услуг");
            return;
        }

        ChoiceDialog<Service> dlg2 = new ChoiceDialog<>(services.get(0), services);
        dlg2.setTitle("Выбор услуги");
        dlg2.setHeaderText("Выберите услугу:");
        Service service = dlg2.showAndWait().orElse(null);
        if (service == null) return;

        // дата
        TextInputDialog dateDlg = new TextInputDialog();
        dateDlg.setHeaderText("Введите дату (ГГГГ-ММ-ДД):");
        String strDate = dateDlg.showAndWait().orElse(null);
        if (strDate == null) return;

        // слоты
        var slots = GUIApplication.appointmentService
                .getFreeSlotsForMaster(master, strDate);

        if (slots.isEmpty()) {
            show("Свободных слотов нет");
            return;
        }

        ChoiceDialog<String> slotDlg = new ChoiceDialog<>(slots.get(0), slots);
        slotDlg.setHeaderText("Выберите время:");
        String slot = slotDlg.showAndWait().orElse(null);
        if (slot == null) return;

        Appointment a = GUIApplication.appointmentService
                .createFromSlot(client, master, service, slot);

        GUIApplication.appointmentService.save();

        show("Запись создана:\n" + a);
    }

    private void createAppointment() {
        open("/com/sourceproject/gui/AppointmentCreateView.fxml", "Создание записи");
    }

    private void showMyAppointments() {
        open("/com/sourceproject/gui/ClientAppointmentsView.fxml", "Мои записи");
    }

    private void logout() {
        open("/com/sourceproject/gui/LoginView.fxml", "Вход");
        getStage().close();
    }

    // helpers

    private void show(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private Stage getStage() {
        return (Stage) mastersBtn.getScene().getWindow();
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
