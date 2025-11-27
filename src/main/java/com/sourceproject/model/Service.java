package com.sourceproject.model;

import java.io.Serializable;

public class Service implements Serializable {
    private String name;
    private double price;
    private int duration; //mins

    public Service(String name, double price, int duration) {
        this.name = name;
        this.price = price;
        this.duration = duration;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getDuration() { return duration; }

    @Override
    public String toString() {
        return String.format("%s (%.2f₽, %d мин)", name, price, duration);
    }
}
