package com.sourceproject.gui;

import com.sourceproject.model.Master;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class ClientMastersController {

    @FXML
    private ListView<String> mastersList;

    @FXML
    private Button closeBtn;

    @FXML
    private void initialize() {

        for (Master m : GUIApplication.masterService.getAllMasters()) {
            mastersList.getItems().add(m.getInfo());
        }

        closeBtn.setOnAction(e -> getStage().close());
    }

    private Stage getStage() {
        return (Stage) closeBtn.getScene().getWindow();
    }
}
