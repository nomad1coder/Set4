package com.ims;

import java.util.Comparator;

public class VehicleComparator implements Comparator<Vehicle> {

    @Override
    public int compare(Vehicle v1, Vehicle v2) {
        int result;

        result = Integer.compare(getParkedSortKey(v1), getParkedSortKey(v2));
        if (result != 0) {
            return result;
        }

        result = Integer.compare(getTypeOrder(v1), getTypeOrder(v2));
        if (result != 0) {
            return result;
        }

        result = v1.getName().compareToIgnoreCase(v2.getName());
        if (result != 0) {
            return result;
        }

        result = Integer.compare(getFuelMask(v1), getFuelMask(v2));
        if (result != 0) {
            return result;
        }

        result = Double.compare(getFuelAmount(v1), getFuelAmount(v2));
        if (result != 0) {
            return result;
        }

        return Integer.compare(v1.getId(), v2.getId());
    }

    private int getParkedSortKey(Vehicle vehicle) {
        if (vehicle instanceof Parkable) {
            Parkable parkable = (Parkable) vehicle;

            if (parkable.isParked()) {
                return 0;
            }
        }

        return 1;
    }

    private int getTypeOrder(Vehicle vehicle) {
        if (vehicle instanceof Car) {
            return 0;
        }

        if (vehicle instanceof Motorboat) {
            return 1;
        }

        if (vehicle instanceof Bicycle) {
            return 2;
        }

        if (vehicle instanceof Scooter) {
            return 3;
        }

        return 4;
    }

    private int getFuelMask(Vehicle vehicle) {
        if (vehicle instanceof CombustionVehicle) {
            return ((CombustionVehicle) vehicle).getSupportedFuelMask();
        }

        return 0;
    }

    private double getFuelAmount(Vehicle vehicle) {
        if (vehicle instanceof CombustionVehicle) {
            return ((CombustionVehicle) vehicle).getFuelAmount();
        }

        return 0.0;
    }
}
