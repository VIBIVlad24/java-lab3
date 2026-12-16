package com.lift.core;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class Statistics {
    private final AtomicInteger totalPassengers = new AtomicInteger(0);
    private final AtomicInteger deliveredPassengers = new AtomicInteger(0);
    private final AtomicLong totalWaitTime = new AtomicLong(0); // в мс

    // Вызывается, когда пассажир создал запрос
    public void incrementTotalPassengers() {
        totalPassengers.incrementAndGet();
    }

    // Вызывается, когда лифт высадил пассажира
    public void recordDelivery(long waitTimeMs) {
        deliveredPassengers.incrementAndGet();
        totalWaitTime.addAndGet(waitTimeMs);
    }

    // Вывод итогового отчета
    public void printReport() {
        int delivered = deliveredPassengers.get();
        long totalWait = totalWaitTime.get();
        double avgWaitSec = delivered == 0 ? 0 : (double) totalWait / delivered / 1000.0;

        System.out.println("\n========== ИТОГОВЫЙ ОТЧЕТ ==========");
        System.out.println("Всего сгенерировано пассажиров: " + totalPassengers.get());
        System.out.println("Доставлено пассажиров: " + delivered);
        System.out.println("Среднее время ожидания: " + String.format("%.2f", avgWaitSec) + " сек");
        System.out.println("=====================================");
    }
}
