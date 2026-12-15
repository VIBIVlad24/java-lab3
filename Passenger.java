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
        // Если целевой этаж выше стартового — едем вверх, иначе вниз
        this.direction = targetFloor > startFloor ? Direction.UP : Direction.DOWN;
    }

    // Геттеры (сеттеров нет, объект неизменяемый)
    public int getId() { return id; }
    public int getStartFloor() { return startFloor; }
    public int getTargetFloor() { return targetFloor; }
    public int getWeight() { return weight; }
    public Direction getDirection() { return direction; }

    @Override
    public String toString() {
        return String.format("Пассажир #%d (с %d на %d, вес: %d кг, направление: %s)",
                id, startFloor, targetFloor, weight, direction);
    }
}
