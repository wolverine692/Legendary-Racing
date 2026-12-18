package com.racing;

public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 300, 120, 2.8);
    }

    @Override
    public String getVehicleType() {
        return "Sports Car";
    }
}