package tasks;

import concurrency.CintaTransportadora;

import java.util.concurrent.ThreadLocalRandom;

public class AGVTask implements Runnable {
    private final int bateriesAPortar;
    private final CintaTransportadora cinta;

    public AGVTask(int bateriesAPortar, CintaTransportadora cinta) {
        this.bateriesAPortar = bateriesAPortar;
        this.cinta = cinta;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < bateriesAPortar; i++) {
                Thread.sleep(ThreadLocalRandom.current().nextLong(200, 600));
                cinta.posarBateria();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
