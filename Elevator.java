package com.lift.core;

import com.lift.model.Direction;
import com.lift.model.Passenger;
import com.lift.model.Request;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Elevator implements Runnable {
    private final int id;
    private final int maxWeight;
    private final int floorsCount;

    private volatile int currentFloor = 1;
    private volatile int currentWeight = 0;
    private volatile Direction state = Direction.IDLE;
    private volatile boolean running = true;

    // Список запросов, назначенных этому лифту
    private final List<Request> assignedRequests = new CopyOnWriteArrayList<>();
    // Список пассажиров внутри
    private final List<Passenger> passengersInside = new CopyOnWriteArrayList<>();

    public Elevator(int id, int maxWeight, int floorsCount) {
        this.id = id;
        this.maxWeight = maxWeight;
        this.floorsCount = floorsCount;
    }

    // Метод для диспетчера: назначить запрос
    public void addRequest(Request request) {
        assignedRequests.add(request);
        // TODO: Уведомить лифт (например, через wait/notify), что есть работа
    }

    @Override
    public void run() {
        System.out.println("Лифт #" + id + " запущен (грузоподъемность " + maxWeight + " кг).");
        while (running) {
            try {
                // TODO: Логика движения, открытия дверей, посадки/высадки
                // Пока просто спим, чтобы поток не жрал CPU
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Лифт #" + id + " остановлен.");
    }

    public void stop() {
        running = false;
        // Если лифт спит в wait, его нужно разбудить:
        // synchronized(this) { notifyAll(); }
    }

    // Геттеры для состояния (нужны диспетчеру для алгоритма распределения)
    public int getId() { return id; }
    public int getCurrentFloor() { return currentFloor; }
    public int getCurrentWeight() { return currentWeight; }
    public Direction getState() { return state; }
    public int getMaxWeight() { return maxWeight; }
    public int getFloorsCount() { return floorsCount; }
}
