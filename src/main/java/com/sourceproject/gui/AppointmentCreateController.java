package com.sourceproject.gui;

import com.sourceproject.model.Master;
import com.sourceproject.model.Service;
import com.sourceproject.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class AppointmentCreateController {

    @FXML
    private ComboBox<Master> masterBox;

    @FXML
    private ComboBox<Service> serviceBox;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Button loadSlotsBtn;

    @FXML
    private ListView<String> slotsList;

    @FXML
    private Button closeBtn;

    @FXML
    private void initialize() {

        // Загружаем мастеров
        masterBox.getItems().addAll(GUIApplication.masterService.getAllMasters());

        // При выборе мастера загружаем его услуги
        masterBox.setOnAction(e -> {
            Master m = masterBox.getValue();
            if (m != null) {
                serviceBox.getItems().clear();
                serviceBox.getItems().addAll(m.getServices());
            }
        });

        // Загрузить слоты
        loadSlotsBtn.setOnAction(e -> loadSlots());

        // Клик по слоту — создаёт запись
        slotsList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) { // двойной клик
                createAppointment();
            }
        });

        closeBtn.setOnAction(e -> getStage().close());
    }

    private void loadSlots() {
        slotsList.getItems().clear();

        Master master = masterBox.getValue();
        Service service = serviceBox.getValue();
        LocalDate date = datePicker.getValue();

        if (master == null || service == null || date == null) {
            show("Заполните все поля!");
            return;
        }

        List<LocalDateTime> slots =
                GUIApplication.scheduleService.getFreeSlotsForMaster(master, date);

        for (LocalDateTime t : slots) {
            slotsList.getItems().add(t.toString());
        }
    }

    private void createAppointment() {
        String slotStr = slotsList.getSelectionModel().getSelectedItem();
        if (slotStr == null) return;

        LocalDateTime dateTime = LocalDateTime.parse(slotStr);

        Master master = masterBox.getValue();
        Service service = serviceBox.getValue();
        User client = GUIApplication.userService.getCurrentUser();

        if (client == null) {
            show("Ошибка: клиент не авторизован");
            return;
        }

        GUIApplication.appointmentService.createAppointment(client, master, service, dateTime);
        GUIApplication.appointmentService.save();

        show("Запись создана!");

        getStage().close();
    }

    private void show(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
    }

    private Stage getStage() {
        return (Stage) closeBtn.getScene().getWindow();
    }
}

