package com.sourceproject.gui;

import com.sourceproject.model.Master;
import com.sourceproject.model.Service;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class MasterServicesController {

    @FXML
    private ListView<String> servicesList;

    @FXML
    private Button closeBtn;

    private Master master;

    @FXML
    private void initialize() {

        // Подгружаем мастера из masterService, а не из userService!
        int id = GUIApplication.userService.getCurrentUser().getId();
        master = GUIApplication.masterService.getMasterById(id);

        for (Service s : master.getServices()) {
            servicesList.getItems().add(s.toString());
        }

        closeBtn.setOnAction(e -> getStage().close());
    }

    private Stage getStage() {
        return (Stage) closeBtn.getScene().getWindow();
    }
}
