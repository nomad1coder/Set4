package com.ims;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;

public class Rental {
    private ArrayList<Vehicle> vehicles;
    private ArrayList<Garage> garages;
    private ConsoleInput input;

    public Rental(int garageCount) {
        vehicles = new ArrayList<>();
        garages = new ArrayList<>();
        input = new ConsoleInput();

        for (int i = 1; i <= garageCount; i++) {
            garages.add(new Garage(i));
        }
    }

    public void start(String xmlFileName) {
        File xmlFile = new File(xmlFileName);

        try {
            if (!xmlFile.exists()) {
                XmlVehicleStorage.createSampleXml(xmlFile);
            }

            vehicles = XmlVehicleStorage.load(xmlFile);
            System.out.println("XML loaded successfully.");
        } catch (Exception e) {
            System.out.println("Failed to load XML: " + e.getMessage());
        }

        boolean running = true;

        while (running) {
            printMenu();
            int choice = input.readInt("Choose option: ");

            switch (choice) {
                case 1:
                    printAllVehicles();
                    break;

                case 2:
                    addVehicle();
                    break;

                case 3:
                    removeVehicleById();
                    break;

                case 4:
                    parkVehicle();
                    break;

                case 5:
                    unparkVehicle();
                    break;

                case 6:
                    refuelVehicle();
                    break;

                case 7:
                    sortAndPrintVehicles();
                    break;

                case 8:
                    printGarages();
                    break;

                case 0:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }

        try {
            XmlVehicleStorage.save(xmlFile, vehicles);
            System.out.println("XML saved successfully.");
        } catch (Exception e) {
            System.out.println("Failed to save XML: " + e.getMessage());
        }

        System.out.println("Program terminated.");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Vehicle Rental System =====");
        System.out.println("1. Print all vehicles");
        System.out.println("2. Add new vehicle");
        System.out.println("3. Remove vehicle by ID");
        System.out.println("4. Park vehicle in garage");
        System.out.println("5. Unpark vehicle");
        System.out.println("6. Refuel vehicle");
        System.out.println("7. Sort and print vehicles");
        System.out.println("8. Print garages");
        System.out.println("0. Save and exit");
    }

    private void printAllVehicles() {
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles available.");
            return;
        }

        for (Vehicle vehicle : vehicles) {
            System.out.println(vehicle);
        }
    }

    private void addVehicle() {
        System.out.println();
        System.out.println("Select vehicle type:");
        System.out.println("1. Car");
        System.out.println("2. Motorboat");
        System.out.println("3. Bicycle");
        System.out.println("4. Scooter");

        int type = input.readInt("Type: ");
        String name = input.readString("Name: ");

        switch (type) {
            case 1: {
                printFuelMapping();

                int fuelMask = XmlVehicleStorage.normalizeFuelMask(
                        input.readInt("Fuel type bitmask: ")
                );

                double initialFuel = input.readDouble("Initial fuel amount in liters: ");

                vehicles.add(new Car(name, fuelMask, initialFuel));
                System.out.println("Car added.");
                break;
            }

            case 2: {
                printFuelMapping();

                int fuelMask = XmlVehicleStorage.normalizeFuelMask(
                        input.readInt("Fuel type bitmask: ")
                );

                double initialFuel = input.readDouble("Initial fuel amount in liters: ");

                vehicles.add(new Motorboat(name, fuelMask, initialFuel));
                System.out.println("Motorboat added.");
                break;
            }

            case 3:
                vehicles.add(new Bicycle(name));
                System.out.println("Bicycle added.");
                break;

            case 4:
                vehicles.add(new Scooter(name));
                System.out.println("Scooter added.");
                break;

            default:
                System.out.println("Invalid vehicle type.");
        }
    }

    private void removeVehicleById() {
        int id = input.readInt("Vehicle ID to remove: ");
        Vehicle vehicle = findVehicleById(id);

        if (vehicle == null) {
            System.out.println("Vehicle not found.");
            return;
        }

        if (vehicle instanceof Parkable) {
            Parkable parkable = (Parkable) vehicle;

            if (parkable.isParked()) {
                parkable.unpark();
                System.out.println("Vehicle was parked and has been automatically unparked.");
            }
        }

        vehicles.remove(vehicle);
        System.out.println("Vehicle removed.");
    }

    private void parkVehicle() {
        int vehicleId = input.readInt("Vehicle ID: ");
        int garageNumber = input.readInt("Garage number: ");

        Vehicle vehicle = findVehicleById(vehicleId);

        if (vehicle == null) {
            System.out.println("Failure: vehicle not found.");
            return;
        }

        if (!(vehicle instanceof Parkable)) {
            System.out.println("Failure: vehicle is not parkable.");
            return;
        }

        Garage garage = findGarageByNumber(garageNumber);

        if (garage == null) {
            System.out.println("Failure: garage not found.");
            return;
        }

        Parkable parkable = (Parkable) vehicle;

        if (parkable.isParked()) {
            System.out.println("Failure: vehicle is already parked.");
            return;
        }

        if (!garage.isEmpty()) {
            System.out.println("Failure: garage is occupied.");
            return;
        }

        boolean success = parkable.park(garage);

        if (success) {
            System.out.println("Success: vehicle parked in garage " + garage.getNumber() + ".");
        } else {
            System.out.println("Failure: vehicle could not be parked.");
        }
    }

    private void unparkVehicle() {
        int vehicleId = input.readInt("Vehicle ID: ");
        Vehicle vehicle = findVehicleById(vehicleId);

        if (vehicle == null) {
            System.out.println("Failure: vehicle not found.");
            return;
        }

        if (!(vehicle instanceof Parkable)) {
            System.out.println("Failure: vehicle is not parkable.");
            return;
        }

        Parkable parkable = (Parkable) vehicle;

        if (!parkable.isParked()) {
            System.out.println("Failure: vehicle is not parked.");
            return;
        }

        boolean success = parkable.unpark();

        if (success) {
            System.out.println("Success: vehicle unparked.");
        } else {
            System.out.println("Failure: vehicle could not be unparked.");
        }
    }

    private void refuelVehicle() {
        int vehicleId = input.readInt("Vehicle ID: ");
        Vehicle vehicle = findVehicleById(vehicleId);

        if (vehicle == null) {
            System.out.println("Failure: vehicle not found.");
            return;
        }

        if (!(vehicle instanceof CombustionVehicle)) {
            System.out.println("Failure: vehicle is not a combustion vehicle.");
            return;
        }

        CombustionVehicle combustionVehicle = (CombustionVehicle) vehicle;

        System.out.println("Supported fuels: "
                + CombustionVehicle.fuelMaskToString(combustionVehicle.getSupportedFuelMask()));

        printFuelMapping();

        int fuelMask = input.readInt("Fuel type bitmask to use: ");
        double liters = input.readDouble("Liters: ");

        boolean success = combustionVehicle.refuel(fuelMask, liters);

        if (success) {
            System.out.println("Success: refueled. Current fuel amount: "
                    + combustionVehicle.getFuelAmount() + " L");
        } else {
            System.out.println("Failure: unsupported fuel type or invalid liters.");
        }
    }

    private void sortAndPrintVehicles() {
        Collections.sort(vehicles, new VehicleComparator());
        System.out.println("Vehicles sorted.");
        printAllVehicles();
    }

    private void printGarages() {
        for (Garage garage : garages) {
            System.out.println(garage);
        }
    }

    private Vehicle findVehicleById(int id) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getId() == id) {
                return vehicle;
            }
        }

        return null;
    }

    private Garage findGarageByNumber(int number) {
        for (Garage garage : garages) {
            if (garage.getNumber() == number) {
                return garage;
            }
        }

        return null;
    }

    private void printFuelMapping() {
        System.out.println("Fuel type mapping:");
        System.out.println("DIESEL = 1");
        System.out.println("PETROL = 2");
        System.out.println("LPG    = 4");
        System.out.println("CNG    = 8");
        System.out.println("Multiple fuels: add them using bitwise logic, e.g. DIESEL + PETROL = 3");
    }
}
