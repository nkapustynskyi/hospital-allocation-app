package pl.lodz.p.edu.hospital.service;

import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class WriteLock {

    public synchronized <T> T call(Supplier<T> action) {
        return action.get();
    }

    public synchronized void run(Runnable action) {
        action.run();
    }
}