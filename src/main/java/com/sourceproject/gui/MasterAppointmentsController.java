package com.sourceproject.gui;

import com.sourceproject.model.Appointment;
import com.sourceproject.model.Master;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.List;

public class MasterAppointmentsController {

    @FXML
    private ListView<String> appointmentsList;

    @FXML
    private Button closeBtn;

    @FXML
    private void initialize() {

        int id = GUIApplication.userService.getCurrentUser().getId();
        Master master = GUIApplication.masterService.getMasterById(id);

        List<Appointment> list =
                GUIApplication.appointmentService.findByMaster(master);

        for (Appointment a : list) {
            appointmentsList.getItems().add(a.getSummary());
        }

        closeBtn.setOnAction(e -> getStage().close());
    }

    private Stage getStage() {
        return (Stage) closeBtn.getScene().getWindow();
    }
}
