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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Service)) return false;

        Service other = (Service) o;
        return this.name.equalsIgnoreCase(other.name)
                && this.duration == other.duration
                && Double.compare(this.price, other.price) == 0;
    }

    @Override
    public int hashCode() {
        return name.toLowerCase().hashCode()
                + duration * 31
                + Double.hashCode(price) * 17;
    }

}
