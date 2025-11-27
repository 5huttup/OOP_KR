package com.sourceproject.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Master extends User implements Serializable {
    private String specialization;
    private int experience; // years
    private double rating;  // average clients score
    private List<Service> services = new ArrayList<>();

    public Master(String name, String phone, String password,
                  String specialization, int experience, double rating) {
        super(name, phone, password, Role.MASTER);
        this.specialization = specialization;
        this.experience = experience;
        this.rating = rating;
    }

    public String getSpecialization() { return specialization; }
    public int getExperience() { return experience; }
    public double getRating() { return rating; }
    public List<Service> getServices() { return services; }

    public void addService(Service service) {
        services.add(service);
    }

    public void calculateRating(double experienceWeight, double reviewWeight, double priceWeight) {
        double normalizedExperience = Math.min(1.0, experience / 10.0);
        double normalizedPrice = services.isEmpty() ? 0.5 : 1.0 - (services.get(0).getPrice() / 100.0);
        rating = normalizedExperience * experienceWeight + reviewWeight * rating + normalizedPrice * priceWeight;
    }

    @Override
    public String getInfo() {
        return super.getInfo() + String.format(" | Спец: %s | Опыт: %d лет | Рейтинг: %.2f", specialization,
                experience, rating);
    }
}
