package com.sourceproject.service;

import com.sourceproject.model.Appointment;
import com.sourceproject.model.Master;
import com.sourceproject.model.Service;
import com.sourceproject.model.User;
import com.sourceproject.storage.FileStorage;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AppointmentService implements Serializable {
    private static final String FILE_NAME = "appointments.dat";

    private List<Appointment> appointments = new ArrayList<>();

    public AppointmentService() {
        appointments = (List<Appointment>) FileStorage.loadListRaw(FILE_NAME);
    }


    public Appointment createAppointment(User user, Master master,
                                         Service service, LocalDateTime dateTime) {
        Appointment appointment = new Appointment(user, master, service, dateTime);
        appointments.add(appointment);
        return appointment;
    }

    public List<Appointment> getAllAppointments() {
        return appointments;
    }

    public List<Appointment> filterAppointments(
            User user,          // клиент (может быть null)
            Master master,      // мастер (может быть null)
            Service service,    // услуга (может быть null)
            LocalDate dateFrom, // начало периода (может быть null)
            LocalDate dateTo    // конец периода (может быть null)
    ) {
        return appointments.stream()
                // фильтр по клиенту
                .filter(a -> user == null || a.getUser().equals(user))
                // фильтр по мастеру
                .filter(a -> master == null || a.getMaster().equals(master))
                // фильтр по услуге
                .filter(a -> service == null || a.getService().equals(service))
                // фильтр по дате "от"
                .filter(a -> {
                    if (dateFrom == null) return true;
                    LocalDate d = a.getDateTime().toLocalDate();
                    return !d.isBefore(dateFrom);
                })
                // фильтр по дате "до"
                .filter(a -> {
                    if (dateTo == null) return true;
                    LocalDate d = a.getDateTime().toLocalDate();
                    return !d.isAfter(dateTo);
                })
                .collect(Collectors.toList());
    }

    public List<Appointment> findByUser(User user) {
        return appointments.stream()
                .filter(a -> a.getUser().getId() == user.getId())
                .collect(Collectors.toList());
    }

    public List<Appointment> findByMaster(Master master) {
        return appointments.stream()
                .filter(a -> a.getMaster().getId() == master.getId())
                .collect(Collectors.toList());
    }

    public List<Appointment> findByDateRange(LocalDateTime from, LocalDateTime to) {
        return appointments.stream()
                .filter(a -> !a.getDateTime().isBefore(from) && !a.getDateTime().isAfter(to))
                .collect(Collectors.toList());
    }

    public List<String> getFreeSlotsForMaster(Master master, String dateStr) {
        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (Exception e) {
            return List.of();
        }

        // рабочий день 9:00—18:00
        List<String> slots = new ArrayList<>();
        for (int hour = 9; hour <= 17; hour++) {
            slots.add(String.format("%sT%02d:00", date, hour));
        }

        // убираем занятые
        List<Appointment> taken = appointments.stream()
                .filter(a -> a.getMaster().getId() == master.getId())
                .filter(a -> a.getDateTime().toLocalDate().equals(date))
                .toList();

        for (Appointment ap : taken) {
            slots.remove(ap.getDateTime().toString());
        }

        return slots;
    }

    public Appointment createFromSlot(User user, Master master, Service service, String slot) {
        LocalDateTime dateTime = LocalDateTime.parse(slot);
        Appointment appointment = new Appointment(user, master, service, dateTime);

        appointments.add(appointment);
        return appointment;
    }

    public void save() {
        FileStorage.saveList(appointments, FILE_NAME);
    }
}
