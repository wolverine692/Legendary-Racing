package com.racing;

public abstract class Vehicle {

    private final String name;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;

    private double x;
    private double y;

    private double speed;
    private double angle;

    // Actual direction of movement
    private double movementAngle;

    private double steeringMultiplier = 1.0;

    private double oilTimer = 0;
    private double oilRecoveryTimer = 0;

    private double boostTimer = 0;

    private double oilSpinSpeed = 7.0;

    private static final double OIL_DURATION = 1.0;
    private static final double OIL_RECOVERY_DURATION = 0.7;

    public Vehicle(
            String name,
            double maxSpeed,
            double acceleration,
            double handling) {

        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
    }

    // ==========================================
    // ACCELERATION
    // ==========================================

    public void accelerate(double deltaTime) {

        double currentMaxSpeed = maxSpeed;

        if (boostTimer > 0) {
            currentMaxSpeed *= 1.3;
        }

        speed += acceleration * deltaTime;

        speed = Math.min(speed, currentMaxSpeed);
    }

    // ==========================================
    // BRAKING
    // ==========================================

    public void brake(double deltaTime) {

        speed -= acceleration * 1.8 * deltaTime;

        speed = Math.max(0, speed);
    }

    // ==========================================
    // STEERING
    // ==========================================

    public void steer(double direction, double deltaTime) {

        if (oilTimer > 0) {
            return;
        }

        movementAngle +=
                direction *
                handling *
                steeringMultiplier *
                deltaTime;

    }

    // ==========================================
    // UPDATE PHYSICS
    // ==========================================

    public void update(double deltaTime) {

        // Movement always follows the actual movement direction.
        x += Math.cos(movementAngle) * speed * deltaTime;
        y += Math.sin(movementAngle) * speed * deltaTime;

        updateOil(deltaTime);
        updateBoost(deltaTime);
    }

    // ==========================================
    // OIL EFFECT
    // ==========================================

    private void updateOil(double deltaTime) {

        if (oilTimer > 0) {

            oilTimer -= deltaTime;

            // Spin the vehicle visually without changing
            // its actual movement direction.
            angle += oilSpinSpeed * deltaTime;

            steeringMultiplier = 0;

            if (oilTimer <= 0) {

                oilTimer = 0;

                oilRecoveryTimer = OIL_RECOVERY_DURATION;
            }

            return;
        }

        if (oilRecoveryTimer > 0) {

            oilRecoveryTimer -= deltaTime;

            double progress =
                    1.0 - oilRecoveryTimer / OIL_RECOVERY_DURATION;

            steeringMultiplier = 0.25 + 0.75 * progress;

            // Gradually rotate the vehicle toward its
            // actual movement direction.
            double difference = normalizeAngle(
                    movementAngle - angle
            );

            angle += difference * Math.min(1, deltaTime * 5);

            if (oilRecoveryTimer <= 0) {

                oilRecoveryTimer = 0;

                steeringMultiplier = 1.0;

                angle = movementAngle;
            }

            return;
        }

        steeringMultiplier = 1.0;

        // Keep the visual orientation synchronized normally.
        double difference = normalizeAngle(
                movementAngle - angle
        );

        angle += difference * Math.min(1, deltaTime * 8);
    }

    private double normalizeAngle(double angle) {

        while (angle > Math.PI) {
            angle -= Math.PI * 2;
        }

        while (angle < -Math.PI) {
            angle += Math.PI * 2;
        }

        return angle;
    }

    public void applyOil(double duration) {

        oilTimer = Math.max(OIL_DURATION, duration);

        oilRecoveryTimer = 0;

        steeringMultiplier = 0;

        oilSpinSpeed = speed >= 0 ? 7.0 : -7.0;
    }

    // ==========================================
    // SPEED BOOST
    // ==========================================

    public void applyBoost(double boost, double duration) {

        speed += boost;

        boostTimer = Math.max(boostTimer, duration);
    }

    private void updateBoost(double deltaTime) {

        if (boostTimer > 0) {

            boostTimer -= deltaTime;

            if (boostTimer < 0) {
                boostTimer = 0;
            }
        }
    }

    // ==========================================
    // SLOW DOWN
    // ==========================================

    public void slowDown(double amount) {

        speed -= amount;

        speed = Math.max(0, speed);
    }

    // ==========================================
    // POSITION
    // ==========================================

    public void setPosition(double x, double y) {

        this.x = x;
        this.y = y;
    }

    public void setAngle(double angle) {

        this.angle = angle;
        this.movementAngle = angle;
    }

    // ==========================================
    // GETTERS
    // ==========================================

    public String getName() {
        return name;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getHandling() {
        return handling;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getSpeed() {
        return speed;
    }

    public double getAngle() {
        return angle;
    }

    public double getMovementAngle() {
        return movementAngle;
    }

    public double getSteeringMultiplier() {
        return steeringMultiplier;
    }

    public boolean isOnOil() {
        return oilTimer > 0 || oilRecoveryTimer > 0;
    }

    public boolean isBoosted() {
        return boostTimer > 0;
    }

    // ==========================================
    // VEHICLE TYPE
    // ==========================================

    public abstract String getVehicleType();
}