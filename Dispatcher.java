package com.lift.core;

import com.lift.model.Request;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Dispatcher implements Runnable {
    private final List<Elevator> elevators;
    private final BlockingQueue<Request> requestQueue = new LinkedBlockingQueue<>();
    private final Statistics statistics;
    private volatile boolean running = true;

    public Dispatcher(List<Elevator> elevators, Statistics statistics) {
        this.elevators = elevators;
        this.statistics = statistics;
    }

    // Вызывается генератором
    public void submitRequest(Request request) {
        try {
            requestQueue.put(request);
            statistics.incrementTotalPassengers();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void run() {
        System.out.println("Диспетчер запущен.");
        while (running) {
            try {
                // Ждем новый запрос
                Request request = requestQueue.take();
                // TODO: Реализовать оптимальный алгоритм выбора лифта
                // Пока заглушка: берем первый лифт по кругу
                assignToNearestElevator(request);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Диспетчер остановлен.");
    }

    private void assignToNearestElevator(Request request) {
        // TODO: Заменить на реальный алгоритм (например, выбор лифта,
        // который ближе всего к этажу вызова и едет в ту же сторону)
        if (elevators.isEmpty()) return;
        Elevator elevator = elevators.get(0); // Пока просто первому
        elevator.addRequest(request);
        System.out.println("Диспетчер назначил запрос лифту #" + elevator.getId());
    }

    public void stop() {
        running = false;
        // interrupt() потока диспетчера вызовет InterruptedException на take()
    }
}
