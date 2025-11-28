package com.sourceproject.gui;

import com.sourceproject.model.Appointment;
import com.sourceproject.model.Master;
import com.sourceproject.model.Service;
import com.sourceproject.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class MasterAppointmentsController {

    @FXML private ListView<String> appointmentsList;

    @FXML private DatePicker dateFrom;
    @FXML private DatePicker dateTo;

    @FXML private ComboBox<Service> serviceBox;
    @FXML private TextField clientField;

    @FXML private Button applyFilterBtn;
    @FXML private Button resetFilterBtn;

    @FXML private Button closeBtn;

    private Master master;

    @FXML
    private void initialize() {

        int id = GUIApplication.userService.getCurrentUser().getId();
        master = GUIApplication.masterService.getMasterById(id);

        // услуги текущего мастера
        if (master != null) {
            serviceBox.getItems().addAll(master.getServices());
        }

        // все записи мастера
        loadAllAppointments();

        // кнопки
        applyFilterBtn.setOnAction(e -> applyFilters());
        resetFilterBtn.setOnAction(e -> resetFilters());
        closeBtn.setOnAction(e -> getStage().close());
    }

    private void loadAllAppointments() {
        if (master == null) {
            appointmentsList.getItems().clear();
            return;
        }

        List<Appointment> list =
                GUIApplication.appointmentService.findByMaster(master);

        appointmentsList.getItems().clear();
        for (Appointment a : list) {
            appointmentsList.getItems().add(a.getSummary());
        }
    }

    private void applyFilters() {
        if (master == null) {
            appointmentsList.getItems().clear();
            return;
        }

        LocalDate from = dateFrom.getValue();
        LocalDate to = dateTo.getValue();
        Service service = serviceBox.getValue();

        // поиск клиента по имени (если введено)
        User client = null;
        String name = clientField.getText();
        if (name != null && !name.isBlank()) {
            client = GUIApplication.userService.findByName(name);
        }

        List<Appointment> result =
                GUIApplication.appointmentService.filterAppointments(
                        client,   // клиент (может быть null)
                        master,   // мастер — текущий
                        service,  // услуга
                        from,     // дата от
                        to        // дата до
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
        clientField.clear();

        loadAllAppointments();
    }

    private Stage getStage() {
        return (Stage) closeBtn.getScene().getWindow();
    }
}
