package com.sourceproject.gui;

import com.sourceproject.model.Appointment;
import com.sourceproject.model.Service;
import com.sourceproject.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class ClientAppointmentsController {

    @FXML private ListView<String> appointmentsList;
    @FXML private Button closeBtn;

    @FXML private DatePicker dateFrom;
    @FXML private DatePicker dateTo;
    @FXML private ComboBox<Service> serviceBox;

    @FXML private Button applyFilterBtn;
    @FXML private Button resetFilterBtn;

    @FXML
    private void initialize() {

        serviceBox.getItems().addAll(GUIApplication.serviceCatalog.getAllServices());
        loadAllAppointments();

        applyFilterBtn.setOnAction(e -> applyFilters());
        resetFilterBtn.setOnAction(e -> resetFilters());
        closeBtn.setOnAction(e -> getStage().close());
    }

    private void loadAllAppointments() {
        User current = GUIApplication.userService.getCurrentUser();

        var list = GUIApplication.appointmentService.findByUser(current);

        appointmentsList.getItems().clear();
        for (Appointment a : list) {
            appointmentsList.getItems().add(a.getSummary());
        }
    }

    private void applyFilters() {
        User current = GUIApplication.userService.getCurrentUser();

        LocalDate from = dateFrom.getValue();
        LocalDate to = dateTo.getValue();
        Service service = serviceBox.getValue();

        var result = GUIApplication.appointmentService.filterAppointments(
                current,
                null,
                service,
                from,
                to
        );

        appointmentsList.getItems().clear();
        for (Appointment a : result) {
            appointmentsList.getItems().add(a.getSummary());
        }
    }

    private void resetFilters() {
        dateFrom.setValue(null);
        dateTo.setValue(null);
        serviceBox.setValue(null);

        loadAllAppointments();
    }

    private Stage getStage() {
        return (Stage) closeBtn.getScene().getWindow();
    }
}

