package com.racing;

public class SpeedBoost extends TrackObject {

    public SpeedBoost(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyEffect(Vehicle vehicle) {

        vehicle.applyBoost(100, 3);

        System.out.println(
                vehicle.getName() + " received a speed boost!"
        );
    }
}