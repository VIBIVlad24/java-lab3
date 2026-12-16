package com.lift.core;

public class SimulationConfig {
    private final int floorsCount;         // N этажей
    private final int elevatorsCount;      // M лифтов
    private final int elevatorCapacity;    // Грузоподъемность (кг)
    private final int simulationTimeSec;   // Время симуляции (сек)
    private final int minRequestInterval;  // Мин. интервал между запросами (мс)
    private final int maxRequestInterval;  // Макс. интервал (мс)

    public SimulationConfig(int floorsCount, int elevatorsCount, int elevatorCapacity,
                            int simulationTimeSec, int minRequestInterval, int maxRequestInterval) {
        this.floorsCount = floorsCount;
        this.elevatorsCount = elevatorsCount;
        this.elevatorCapacity = elevatorCapacity;
        this.simulationTimeSec = simulationTimeSec;
        this.minRequestInterval = minRequestInterval;
        this.maxRequestInterval = maxRequestInterval;
    }

    // Геттеры для всех полей
    public int getFloorsCount() { return floorsCount; }
    public int getElevatorsCount() { return elevatorsCount; }
    public int getElevatorCapacity() { return elevatorCapacity; }
    public int getSimulationTimeSec() { return simulationTimeSec; }
    public int getMinRequestInterval() { return minRequestInterval; }
    public int getMaxRequestInterval() { return maxRequestInterval; }
}
