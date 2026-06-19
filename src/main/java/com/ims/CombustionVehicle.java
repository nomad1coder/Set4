package com.ims;

public interface CombustionVehicle {

    int DIESEL = 1 << 0;
    int PETROL = 1 << 1;
    int LPG = 1 << 2;
    int CNG = 1 << 3;

    boolean refuel(int fuelMask, double liters);
    int getSupportedFuelMask();
    double getFuelAmount();

    static String fuelMaskToString(int mask) {
        if (mask == 0) {
            return "NONE";
        }

        StringBuilder builder = new StringBuilder();

        if ((mask & DIESEL) != 0) {
            builder.append("DIESEL | ");
        }

        if ((mask & PETROL) != 0) {
            builder.append("PETROL | ");
        }

        if ((mask & LPG) != 0) {
            builder.append("LPG | ");
        }

        if ((mask & CNG) != 0) {
            builder.append("CNG | ");
        }

        if (builder.length() >= 3) {
            builder.setLength(builder.length() - 3);
        }

        return builder.toString();
    }
}
