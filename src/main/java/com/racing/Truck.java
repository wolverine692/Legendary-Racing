package com.racing;

public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 180, 65, 1.4);
    }

    @Override
    public String getVehicleType() {
        return "Truck";
    }
}