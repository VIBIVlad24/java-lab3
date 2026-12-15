package com.lift;

import com.lift.core.Elevator;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Elevator> elevators = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Elevator el = new Elevator(i, 500);
            elevators.add(el);
            new Thread(el).start();
        }
        
        System.out.println("Симуляция запущена. Ждем 5 секунд...");
        try { Thread.sleep(5000); } catch (InterruptedException e) {}
        
        elevators.forEach(Elevator::stop);
        System.out.println("Симуляция завершена.");
    }
}
