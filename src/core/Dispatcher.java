package core;

import model.Direction;
import model.Passenger;
import model.Request;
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
                Request request = requestQueue.take();
                assignToNearestElevator(request);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Диспетчер остановлен.");
    }

    private void assignToNearestElevator(Request request) {
        if (elevators.isEmpty()) return;

        Passenger p = request.getPassenger();
        Elevator best = null;
        int bestScore = Integer.MAX_VALUE;

        for (Elevator el : elevators) {
            int score = calculateScore(el, p);
            if (score < bestScore) {
                bestScore = score;
                best = el;
            }
        }

        if (best != null) {
            best.addRequest(request);
            System.out.println("Диспетчер назначил пассажира #" + p.getId()
                    + " (с " + p.getStartFloor() + " на " + p.getTargetFloor()
                    + ", " + p.getDirection() + ") лифту #" + best.getId()
                    + " [score=" + bestScore + "]");
        }
    }

    private int calculateScore(Elevator el, Passenger p) {
        int distance = Math.abs(el.getCurrentFloor() - p.getStartFloor());
        int score = distance * 10;

        Direction elDir = el.getState();
        Direction pDir = p.getDirection();

        if (elDir == Direction.IDLE) {
            score -= 5;
        } else if (elDir == pDir) {
            boolean approaching =
                    (elDir == Direction.UP && el.getCurrentFloor() <= p.getStartFloor()) ||
                    (elDir == Direction.DOWN && el.getCurrentFloor() >= p.getStartFloor());
            score += approaching ? -8 : 20;
        } else {
            score += 30;
        }

        return Math.max(score, 0);
    }

    public void stop() {
        running = false;
    }
}
