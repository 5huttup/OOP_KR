package com.sourceproject.gui;

import com.sourceproject.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class AdminAppointmentsController {

    @FXML private ListView<String> appointmentsList;

    @FXML private ComboBox<Master> masterBox;
    @FXML private ComboBox<User> clientBox;
    @FXML private ComboBox<Service> serviceBox;

    @FXML private DatePicker dateFrom;
    @FXML private DatePicker dateTo;

    @FXML private Button applyFilterBtn;
    @FXML private Button resetFilterBtn;
    @FXML private Button closeBtn;

    @FXML
    private void initialize() {

        // загрузка мастеров / клиентов / услуг
        masterBox.getItems().addAll(GUIApplication.masterService.getAllMasters());
        clientBox.getItems().addAll(GUIApplication.userService.getAllUsers()
                .stream()
                .filter(u -> u.getRole() == Role.CLIENT)
                .toList());
        serviceBox.getItems().addAll(GUIApplication.serviceCatalog.getAllServices());

        loadAllAppointments();

        applyFilterBtn.setOnAction(e -> applyFilters());
        resetFilterBtn.setOnAction(e -> resetFilters());
        closeBtn.setOnAction(e -> getStage().close());
    }

    private void loadAllAppointments() {
        List<Appointment> list = GUIApplication.appointmentService.getAllAppointments();

        appointmentsList.getItems().clear();
        for (Appointment a : list) {
            appointmentsList.getItems().add(a.getSummary());
        }
    }

    private void applyFilters() {

        Master master = masterBox.getValue();
        User client = clientBox.getValue();
        Service service = serviceBox.getValue();

        LocalDate from = dateFrom.getValue();
        LocalDate to = dateTo.getValue();

        List<Appointment> result =
                GUIApplication.appointmentService.filterAppointments(
                        client,     // клиент
                        master,     // мастер
                        service,    // услуга
                        from,       // дата от
                        to          // дата до
                );

        appointmentsList.getItems().clear();
        for (Appointment a : result) {
            appointmentsList.getItems().add(a.getSummary());
        }
    }

    private void resetFilters() {
        masterBox.setValue(null);
        clientBox.setValue(null);
        serviceBox.setValue(null);

        dateFrom.setValue(null);
        dateTo.setValue(null);

        loadAllAppointments();
    }

    private Stage getStage() {
        return (Stage) closeBtn.getScene().getWindow();
    }
}