package tasks;

import concurrency.SupervisorCentral;

import java.util.concurrent.ThreadLocalRandom;

public class SupervisorTask implements Runnable {
    private final SupervisorCentral supervisor;

    public SupervisorTask(SupervisorCentral supervisor) {
        this.supervisor = supervisor;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(ThreadLocalRandom.current().nextLong(5000, 8000));
                supervisor.activarAlerta();
                Thread.sleep(2500);
                supervisor.resoldreAlerta();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            supervisor.resoldreAlerta();
        }
    }
}
