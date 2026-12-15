package com.lift.model;

public class Request {
    private final Passenger passenger;
    private final long creationTime; // Время создания запроса (в миллисекундах)

    public Request(Passenger passenger) {
        this.passenger = passenger;
        this.creationTime = System.currentTimeMillis();
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public long getCreationTime() {
        return creationTime;
    }

    // Удобный метод: сколько миллисекунд запрос уже ждет
    public long getWaitTime() {
        return System.currentTimeMillis() - creationTime;
    }

    @Override
    public String toString() {
        return String.format("Запрос [%s, создан в %d]", passenger, creationTime);
    }
}
