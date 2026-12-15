package com.lift.core;

import com.lift.model.Request;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Elevator implements Runnable {
    private final int id;
    private final int maxWeight;
    private int currentFloor = 1;
    private int currentWeight = 0;
    private Direction state = Direction.IDLE;
    private final List<Request> requests = new CopyOnWriteArrayList<>();
    private volatile boolean running = true;

    public Elevator(int id, int maxWeight) {
        this.id = id;
        this.maxWeight = maxWeight;
    }

    public synchronized void addRequest(Request request) {
        requests.add(request);
        System.out.println("Лифт " + id + " получил запрос с этажа " + request.getStartFloor());
    }

    @Override
    public void run() {
        System.out.println("Лифт " + id + " запущен.");
        while (running) {
            try {
                // TODO: Здесь будет логика движения и обработки запросов
                Thread.sleep(1000); 
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stop() {
        running = false;
    }
    
    // Геттеры для состояния...
}
