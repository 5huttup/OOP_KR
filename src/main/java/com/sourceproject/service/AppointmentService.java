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

    public List<Appointment> searchAppointments(String keyword) {
        return appointments.stream()
                .filter(apt -> apt.getClientName().toLowerCase().contains(keyword.toLowerCase()) ||
                        apt.getMasterName().toLowerCase().contains(keyword.toLowerCase()) ||
                        apt.getServiceName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Appointment> filterAppointmentsByDate(LocalDate fromDate, LocalDate toDate) {
        return appointments.stream()
                .filter(apt -> !fromDate.isAfter(apt.getDate()) && !toDate.isBefore(apt.getDate()))
                .collect(Collectors.toList());
    }

    public List<Appointment> filterAppointmentsByMaster(String masterName) {
        return appointments.stream()
                .filter(apt -> apt.getMasterName().toLowerCase().contains(masterName.toLowerCase()))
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
