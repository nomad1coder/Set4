package com.ims;

public class Motorboat extends Vehicle implements CombustionVehicle {
    private int supportedFuelMask;
    private double fuelAmount;

    public Motorboat(String name, int supportedFuelMask, double initialFuelAmount) {
        super(name);
        this.supportedFuelMask = supportedFuelMask;
        this.fuelAmount = Math.max(0, initialFuelAmount);
    }

    @Override
    public boolean refuel(int fuelMask, double liters) {
        if (liters <= 0) {
            return false;
        }

        if ((supportedFuelMask & fuelMask) != 0) {
            fuelAmount += liters;
            return true;
        }

        return false;
    }

    @Override
    public int getSupportedFuelMask() {
        return supportedFuelMask;
    }

    @Override
    public double getFuelAmount() {
        return fuelAmount;
    }

    @Override
    public String toString() {
        return "[" + getId() + "] Motorboat - " + getName()
                + " | fuel mask: " + supportedFuelMask
                + " | fuels: " + CombustionVehicle.fuelMaskToString(supportedFuelMask)
                + " | fuel amount: " + fuelAmount + " L";
    }
}
