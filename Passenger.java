package com.lift.model;

public class Passenger {
    private final int id;
    private final int startFloor;
    private final int targetFloor;
    private final int weight;
    private final Direction direction;

    public Passenger(int id, int startFloor, int targetFloor, int weight) {
        this.id = id;
        this.startFloor = startFloor;
        this.targetFloor = targetFloor;
        this.weight = weight;
        this.direction = targetFloor > startFloor ? Direction.UP : Direction.DOWN;
    }
    // Геттеры...
}
