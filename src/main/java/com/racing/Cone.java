package com.racing;

public class Cone extends TrackObject {

    private static final double SLOWDOWN_AMOUNT = 45;
    private static final double SPINOUT_DURATION = 0.8;

    public Cone(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyEffect(Vehicle vehicle) {

        vehicle.slowDown(SLOWDOWN_AMOUNT);
        vehicle.applyOil(SPINOUT_DURATION);

        System.out.println(
                vehicle.getName() + " hit a traffic cone and lost control!"
        );
    }
}