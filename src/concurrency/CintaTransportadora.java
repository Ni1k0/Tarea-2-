package concurrency;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class CintaTransportadora {
    private final int capacitat;
    private final Queue<Integer> bateries = new LinkedList<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition cintaNoPlena = lock.newCondition();
    private final Condition cintaNoBuida = lock.newCondition();
    private int produides = 0;
    private int consumides = 0;

    public CintaTransportadora(int capacitat) {
        this.capacitat = capacitat;
    }

    public void posarBateria() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (bateries.size() == capacitat) {
                cintaNoPlena.await();
            }
            produides++;
            bateries.add(produides);
            cintaNoBuida.signal();
        } finally {
            lock.unlock();
        }
    }

    public int agafarBateria() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (bateries.isEmpty()) {
                cintaNoBuida.await();
            }
            int bateria = bateries.remove();
            consumides++;
            cintaNoPlena.signal();
            return bateria;
        } finally {
            lock.unlock();
        }
    }

    public int getOcupacio() {
        lock.lock();
        try {
            return bateries.size();
        } finally {
            lock.unlock();
        }
    }

    public int getProduides() {
        lock.lock();
        try {
            return produides;
        } finally {
            lock.unlock();
        }
    }

    public int getConsumides() {
        lock.lock();
        try {
            return consumides;
        } finally {
            lock.unlock();
        }
    }

    public int getCapacitat() {
        return capacitat;
    }
}
