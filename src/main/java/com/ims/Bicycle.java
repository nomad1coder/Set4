package com.ims;

public class Bicycle extends Vehicle implements Parkable {
    private Garage garage;

    public Bicycle(String name) {
        super(name);
        this.garage = null;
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

        return "[" + getId() + "] Bicycle - " + getName()
                + " | parked: " + parkedText;
    }
}
