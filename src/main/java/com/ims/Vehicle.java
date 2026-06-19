package com.ims;

public abstract class Vehicle {
    private final int id;
    private String name;
    private static int nextId = 1;

    public Vehicle(String name) {
        this.id = nextId++;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            this.name = "Unnamed Vehicle";
        } else {
            this.name = name.trim();
        }
    }

    @Override
    public abstract String toString();
}
