package com.sourceproject.gui;

import com.sourceproject.model.Appointment;
import com.sourceproject.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.List;

public class ClientAppointmentsController {

    @FXML
    private ListView<String> appointmentsList;

    @FXML
    private Button closeBtn;

    @FXML
    private void initialize() {

        User current = GUIApplication.userService.getCurrentUser();

        List<Appointment> list =
                GUIApplication.appointmentService.findByUser(current);

        for (Appointment a : list) {
            appointmentsList.getItems().add(a.getSummary());
        }

        closeBtn.setOnAction(e -> getStage().close());
    }

    private Stage getStage() {
        return (Stage) closeBtn.getScene().getWindow();
    }
}
