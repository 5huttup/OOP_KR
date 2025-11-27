package com.sourceproject.gui;

import com.sourceproject.service.*;

public class GUIApplication {

    public static UserService userService;
    public static MasterService masterService;
    public static ServiceCatalog serviceCatalog;
    public static AppointmentService appointmentService;
    public static ScheduleService scheduleService; // ← ВОТ ЭТО ДОБАВЛЯЕМ

    public static void start() {

        userService = new UserService();
        masterService = new MasterService();
        serviceCatalog = new ServiceCatalog();
        appointmentService = new AppointmentService();

        scheduleService = new ScheduleService(appointmentService);  // ← ВОТ ЭТО
    }
}
