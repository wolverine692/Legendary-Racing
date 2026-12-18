package com.racing;

public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 240, 95, 3.5);
    }

    @Override
    public String getVehicleType() {
        return "Bike";
    }
}