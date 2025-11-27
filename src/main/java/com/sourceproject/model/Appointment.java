package com.sourceproject.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Appointment implements Serializable {
    private int id;
    private User user;
    private Master master;
    private Service service;
    private LocalDateTime dateTime;

    private static int counter = 0;

    public Appointment(User user, Master master, Service service, LocalDateTime dateTime) {
        this.id = ++counter;
        this.user = user;
        this.master = master;
        this.service = service;
        this.dateTime = dateTime;
    }

    public int getId() { return id; }
    public User getUser() { return user; }
    public Master getMaster() { return master; }
    public Service getService() { return service; }
    public LocalDateTime getDateTime() { return dateTime; }

    public String getSummary() {
        return String.format("Запись #%d: %s -> %s (%s) в %s",
                id, user.getName(), master.getName(), service.getName(), dateTime);
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
