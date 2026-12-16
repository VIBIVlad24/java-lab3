package com.lift.core;

import com.lift.model.Passenger;
import com.lift.model.Request;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class RequestGenerator implements Runnable {
    private final Dispatcher dispatcher;
    private final SimulationConfig config;
    private final Random random = new Random();
    private final AtomicInteger passengerIdCounter = new AtomicInteger(1);
    private volatile boolean running = true;

    public RequestGenerator(Dispatcher dispatcher, SimulationConfig config) {
        this.dispatcher = dispatcher;
        this.config = config;
    }

    @Override
    public void run() {
        System.out.println("Генератор пассажиров запущен.");
        while (running) {
            try {
                // Случайная задержка между запросами
                int delay = config.getMinRequestInterval() +
                        random.nextInt(config.getMaxRequestInterval() - config.getMinRequestInterval() + 1);
                Thread.sleep(delay);

                // Генерируем случайного пассажира
                int startFloor = random.nextInt(config.getFloorsCount()) + 1;
                int targetFloor;
                do {
                    targetFloor = random.nextInt(config.getFloorsCount()) + 1;
                } while (targetFloor == startFloor);

                int weight = 50 + random.nextInt(101 - 50); // 50-100 кг

                Passenger passenger = new Passenger(
                        passengerIdCounter.getAndIncrement(),
                        startFloor,
                        targetFloor,
                        weight
                );
                Request request = new Request(passenger);
                dispatcher.submitRequest(request);

                System.out.println("Сгенерирован: " + passenger);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Генератор пассажиров остановлен.");
    }

    public void stop() {
        running = false;
    }
}
