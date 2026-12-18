package com.racing;

public class OilSpill extends TrackObject {

    private static final double OIL_DURATION = 1.0;

    public OilSpill(double x, double y) {
        super(x, y);
    }

    @Override
    public void applyEffect(Vehicle vehicle) {

        vehicle.applyOil(OIL_DURATION);

        System.out.println(
                vehicle.getName() + " slipped on oil!"
        );
    }
}