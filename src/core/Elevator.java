package core;

import model.Direction;
import model.Passenger;
import model.Request;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Elevator implements Runnable {
    private final int id;
    private final int maxWeight;
    private final int floorsCount;
    private final Statistics statistics;

    private volatile int currentFloor = 1;
    private volatile int currentWeight = 0;
    private volatile Direction state = Direction.IDLE;
    private volatile boolean running = true;

    // Список запросов, назначенных этому лифту
    private final List<Request> assignedRequests = new CopyOnWriteArrayList<>();
    // Список пассажиров внутри
    private final List<Request> passengersInside = new CopyOnWriteArrayList<>();

    public Elevator(int id, int maxWeight, int floorsCount, Statistics statistics) {
        this.id = id;
        this.maxWeight = maxWeight;
        this.floorsCount = floorsCount;
        this.statistics = statistics;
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
                alightPassengers();
                boardPassengers();

                int target = currentFloor;
                if (!passengersInside.isEmpty()) {
                    target = passengersInside.get(0).getPassenger().getTargetFloor();
                } else if (!assignedRequests.isEmpty()) {
                    target = assignedRequests.get(0).getPassenger().getStartFloor();
                }

                if (target != currentFloor) {
                    moveToward(target);
                    Thread.sleep(500);
                } else {
                    state = Direction.IDLE;
                    Thread.sleep(200);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Лифт #" + id + " остановлен.");
    }

    private void boardPassengers() {
        List<Request> toRemove = new ArrayList<>();
        for (Request r : assignedRequests) {
            Passenger p = r.getPassenger();
            if (p.getStartFloor() == currentFloor) {
                if (currentWeight + p.getWeight() <= maxWeight) {
                    passengersInside.add(r);
                    currentWeight += p.getWeight();
                    toRemove.add(r);
                    System.out.println("Лифт #" + id + ": пассажир #" + p.getId()
                            + " вошёл на этаже " + currentFloor
                            + " (" + currentWeight + "/" + maxWeight + " кг)");
                }
            }
        }
        assignedRequests.removeAll(toRemove);
    }

    private void alightPassengers() {
        List<Request> toRemove = new ArrayList<>();
        for (Request r : passengersInside) {
            Passenger p = r.getPassenger();
            if (p.getTargetFloor() == currentFloor) {
                toRemove.add(r);
                currentWeight -= p.getWeight();
                long waitTime = System.currentTimeMillis() - r.getCreationTime();
                statistics.recordDelivery(waitTime);
                System.out.println("Лифт #" + id + ": пассажир #" + p.getId()
                        + " вышел на этаже " + currentFloor
                        + " (ожидание: " + waitTime + " мс)");
            }
        }
        passengersInside.removeAll(toRemove);
    }

    private void moveToward(int targetFloor) {
        if (targetFloor > currentFloor && currentFloor < floorsCount) {
            state = Direction.UP;
            currentFloor++;
        } else if (targetFloor < currentFloor && currentFloor > 1) {
            state = Direction.DOWN;
            currentFloor--;
        }
        System.out.println("Лифт #" + id + " -> этаж " + currentFloor + " (" + state + ")");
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
