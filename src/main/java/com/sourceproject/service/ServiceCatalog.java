package com.sourceproject.service;

import com.sourceproject.model.Service;
import com.sourceproject.storage.FileStorage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ServiceCatalog implements Serializable {
    private static final String FILE_NAME = "services.dat";

    private List<Service> services = new ArrayList<>();

    public ServiceCatalog() {
        services = (List<Service>) FileStorage.loadListRaw(FILE_NAME);
    }


    public Service addService(String name, double price, int duration) {
        Service service = new Service(name, price, duration);
        services.add(service);
        save();  // ← ВОТ ЭТО нужно добавить
        return service;
    }

    public List<Service> getAllServices() {
        return services;
    }

    public List<Service> findByPriceRange(double min, double max) {
        return services.stream()
                .filter(s -> s.getPrice() >= min && s.getPrice() <= max)
                .collect(Collectors.toList());
    }

    public List<Service> findByDuration(int maxMinutes) {
        return services.stream()
                .filter(s -> s.getDuration() <= maxMinutes)
                .collect(Collectors.toList());
    }

    public void save() {
        FileStorage.saveList(services, FILE_NAME);
    }
}

