package com.sourceproject.service;

import com.sourceproject.model.Appointment;
import com.sourceproject.model.Master;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ScheduleService {

    private final AppointmentService appointmentService;

    public ScheduleService(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    /**
     * Возвращает свободные слоты для мастера на выбранную дату.
     * Рабочее время: 09:00 — 18:00 (каждый час)
     */
    public List<LocalDateTime> getFreeSlotsForMaster(Master master, LocalDate date) {

        List<LocalDateTime> freeSlots = new ArrayList<>();

        // рабочие часы (можно будет расширить)
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(18, 0);

        // все записи мастера на эту дату
        List<Appointment> taken = appointmentService.findByMaster(master);

        // генерируем слоты
        for (LocalTime time = start; time.isBefore(end); time = time.plusHours(1)) {

            LocalDateTime slot = LocalDateTime.of(date, time);

            boolean isTaken = taken.stream()
                    .anyMatch(a -> a.getDateTime().equals(slot));

            if (!isTaken) {
                freeSlots.add(slot);
            }
        }

        return freeSlots;
    }
}

