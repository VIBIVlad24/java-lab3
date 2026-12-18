package core;

import model.Direction;
import model.Passenger;
import model.Request;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Elevator implements Runnable {
    private static final int FLOOR_TRAVEL_TIME_MS = 500;

    private final int id;
    private final int maxWeight;
    private final int floorsCount;
    private final Statistics statistics;

    private volatile int currentFloor = 1;
    private volatile int currentWeight = 0;
    private volatile Direction state = Direction.IDLE;
    private volatile boolean running = true;

    private final List<Request> assignedRequests = new CopyOnWriteArrayList<>();
    private final List<Request> passengersInside = new CopyOnWriteArrayList<>();

    public Elevator(int id, int maxWeight, int floorsCount, Statistics statistics) {
        this.id = id;
        this.maxWeight = maxWeight;
        this.floorsCount = floorsCount;
        this.statistics = statistics;
    }

    public void addRequest(Request request) {
        assignedRequests.add(request);
        synchronized (this) {
            notifyAll();
        }
    }

    @Override
    public void run() {
        System.out.println("Лифт #" + id + " запущен (грузоподъемность " + maxWeight + " кг).");
        while (running) {
            try {
                alightPassengers();
                boardPassengers();

                int target = determineTargetFloor();

                if (target != currentFloor) {
                    moveToward(target);
                } else {
                    state = Direction.IDLE;
                    synchronized (this) {
                        while (running && assignedRequests.isEmpty() && passengersInside.isEmpty()) {
                            wait();
                        }
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Лифт #" + id + " остановлен.");
    }

    private int determineTargetFloor() {
        Integer best = null;
        int bestDist = Integer.MAX_VALUE;

        for (Request r : passengersInside) {
            int floor = r.getPassenger().getTargetFloor();
            if (isInDirection(floor)) {
                int dist = Math.abs(floor - currentFloor);
                if (dist < bestDist) { bestDist = dist; best = floor; }
            }
        }
        for (Request r : assignedRequests) {
            int floor = r.getPassenger().getStartFloor();
            if (isInDirection(floor)) {
                int dist = Math.abs(floor - currentFloor);
                if (dist < bestDist) { bestDist = dist; best = floor; }
            }
        }
        if (best != null) return best;

        for (Request r : passengersInside) {
            int floor = r.getPassenger().getTargetFloor();
            if (floor == currentFloor) continue;
            int dist = Math.abs(floor - currentFloor);
            if (dist < bestDist) { bestDist = dist; best = floor; }
        }
        for (Request r : assignedRequests) {
            int floor = r.getPassenger().getStartFloor();
            if (floor == currentFloor) continue;
            int dist = Math.abs(floor - currentFloor);
            if (dist < bestDist) { bestDist = dist; best = floor; }
        }
        return best != null ? best : currentFloor;
    }

    private boolean isInDirection(int floor) {
        if (state == Direction.UP) return floor > currentFloor;
        if (state == Direction.DOWN) return floor < currentFloor;
        return false;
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

    private void moveToward(int targetFloor) throws InterruptedException {
        if (targetFloor > currentFloor && currentFloor < floorsCount) {
            state = Direction.UP;
            Thread.sleep(FLOOR_TRAVEL_TIME_MS);
            currentFloor++;
        } else if (targetFloor < currentFloor && currentFloor > 1) {
            state = Direction.DOWN;
            Thread.sleep(FLOOR_TRAVEL_TIME_MS);
            currentFloor--;
        }
        System.out.println("Лифт #" + id + " -> этаж " + currentFloor + " (" + state + ")");
    }

    public void stop() {
        running = false;
        synchronized (this) {
            notifyAll();
        }
    }

    public int getId() { return id; }
    public int getCurrentFloor() { return currentFloor; }
    public int getCurrentWeight() { return currentWeight; }
    public Direction getState() { return state; }
    public int getMaxWeight() { return maxWeight; }
    public int getFloorsCount() { return floorsCount; }
}
