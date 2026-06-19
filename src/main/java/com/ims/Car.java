package com.ims;

public class Car extends Vehicle implements CombustionVehicle, Parkable {
    private int supportedFuelMask;
    private double fuelAmount;
    private Garage garage;

    public Car(String name, int supportedFuelMask, double initialFuelAmount) {
        super(name);
        this.supportedFuelMask = supportedFuelMask;
        this.fuelAmount = Math.max(0, initialFuelAmount);
        this.garage = null;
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
    public boolean park(Garage garage) {
        if (garage == null) {
            return false;
        }

        if (this.garage != null) {
            return false;
        }

        if (!garage.isEmpty()) {
            return false;
        }

        boolean parked = garage.occupy(this);

        if (parked) {
            this.garage = garage;
            return true;
        }

        return false;
    }

    @Override
    public boolean unpark() {
        if (garage == null) {
            return false;
        }

        boolean released = garage.release(this);

        if (released) {
            garage = null;
            return true;
        }

        return false;
    }

    @Override
    public boolean isParked() {
        return garage != null;
    }

    @Override
    public Garage getGarage() {
        return garage;
    }

    @Override
    public String toString() {
        String parkedText = isParked() ? "yes, garage " + garage.getNumber() : "no";

        return "[" + getId() + "] Car - " + getName()
                + " | fuel mask: " + supportedFuelMask
                + " | fuels: " + CombustionVehicle.fuelMaskToString(supportedFuelMask)
                + " | fuel amount: " + fuelAmount + " L"
                + " | parked: " + parkedText;
    }
}
