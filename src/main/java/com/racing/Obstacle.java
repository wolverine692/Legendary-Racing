package com.racing;

public class Obstacle extends TrackObject {

    private static final double SLOWDOWN_AMOUNT = 80;

    public Obstacle(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyEffect(Vehicle vehicle) {

        vehicle.slowDown(SLOWDOWN_AMOUNT);

        System.out.println(
                vehicle.getName() + " hit an obstacle!"
        );
    }
}