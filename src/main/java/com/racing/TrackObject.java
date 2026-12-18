package com.racing;

import java.util.HashSet;
import java.util.Set;

public abstract class TrackObject {

    private final double x;
    private final double y;

    private final Set<Vehicle> affectedVehicles = new HashSet<>();

    public TrackObject(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean tryApplyEffect(Vehicle vehicle) {

        if (vehicle == null) {
            return false;
        }

        if (affectedVehicles.contains(vehicle)) {
            return false;
        }

        applyEffect(vehicle);

        affectedVehicles.add(vehicle);

        return true;
    }

    public boolean hasAffected(Vehicle vehicle) {
        return affectedVehicles.contains(vehicle);
    }

    public void resetEffects() {
        affectedVehicles.clear();
    }

    public abstract void applyEffect(Vehicle vehicle);
}