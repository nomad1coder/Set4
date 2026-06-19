package com.ims;

public class Garage {
    private final int number;
    private Parkable parkedVehicle;

    public Garage(int number) {
        this.number = number;
        this.parkedVehicle = null;
    }

    public int getNumber() {
        return number;
    }

    public boolean isEmpty() {
        return parkedVehicle == null;
    }

    public Parkable getParkedVehicle() {
        return parkedVehicle;
    }

    boolean occupy(Parkable vehicle) {
        if (vehicle == null || !isEmpty()) {
            return false;
        }

        parkedVehicle = vehicle;
        return true;
    }

    boolean release(Parkable vehicle) {
        if (parkedVehicle != vehicle) {
            return false;
        }

        parkedVehicle = null;
        return true;
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "Garage " + number + ": empty";
        }

        return "Garage " + number + ": occupied";
    }
}
