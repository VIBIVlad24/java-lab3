import core.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        // Параметры симуляции (можно вынести в константы)
        SimulationConfig config = new SimulationConfig(
                10,     // этажей
                3,      // лифтов
                500,    // грузоподъемность (кг)
                10,     // время симуляции (сек)
                1000,   // мин. интервал (мс)
                3000    // макс. интервал (мс)
        );

        Statistics statistics = new Statistics();
        List<Elevator> elevators = new ArrayList<>();

        for (int i = 1; i <= config.getElevatorsCount(); i++) {
            elevators.add(new Elevator(i, config.getElevatorCapacity(), config.getFloorsCount(), statistics));
        }

        Dispatcher dispatcher = new Dispatcher(elevators, statistics);
        RequestGenerator generator = new RequestGenerator(dispatcher, config);

        // Запускаем потоки
        List<Thread> threads = new ArrayList<>();
        for (Elevator el : elevators) {
            Thread t = new Thread(el, "Elevator-" + el.getId());
            threads.add(t);
            t.start();
        }
        Thread dispatcherThread = new Thread(dispatcher, "Dispatcher");
        dispatcher.setDispatcherThread(dispatcherThread);
        Thread generatorThread = new Thread(generator, "Generator");
        threads.add(dispatcherThread);
        threads.add(generatorThread);
        dispatcherThread.start();
        generatorThread.start();

        // Ждем время симуляции
        System.out.println("Симуляция запущена на " + config.getSimulationTimeSec() + " секунд...");
        Thread.sleep(config.getSimulationTimeSec() * 1000L);

        // Останавливаем
        System.out.println("Остановка симуляции...");
        generator.stop();
        dispatcher.stop();
        elevators.forEach(Elevator::stop);

        // Прерываем потоки, чтобы разбудить их, если они ждут
        generator.stop();
        dispatcher.stop();
        elevators.forEach(Elevator::stop);
        
        for (Thread t : threads) {
            t.interrupt();
        }
        
        // Ждем завершения всех потоков (опционально, с таймаутом)
        for (Thread t : threads) {
            t.join(2000);
        }

        statistics.printReport();
    }
}
