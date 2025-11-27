package com.sourceproject.gui;

import com.sourceproject.model.Service;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class ClientServicesController {

    @FXML
    private ListView<String> servicesList;

    @FXML
    private Button closeBtn;

    @FXML
    private void initialize() {

        for (Service s : GUIApplication.serviceCatalog.getAllServices()) {
            servicesList.getItems().add(s.toString());
        }

        closeBtn.setOnAction(e -> getStage().close());
    }

    private Stage getStage() {
        return (Stage) closeBtn.getScene().getWindow();
    }
}
