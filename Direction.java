package com.lift.model;

public enum Direction {
    UP,
    DOWN,
    IDLE;

    @Override
    public String toString() {
        return switch (this) {
            case UP -> "ВВЕРХ";
            case DOWN -> "ВНИЗ";
            case IDLE -> "ОЖИДАНИЕ";
        };
    }
}
