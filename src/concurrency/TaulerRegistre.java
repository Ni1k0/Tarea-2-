package concurrency;

import java.util.concurrent.Semaphore;

public class TaulerRegistre {
    private final Semaphore mutex = new Semaphore(1, true);
    private int certificats = 0;

    public void ocuparTauler() throws InterruptedException {
        mutex.acquire();
    }

    public void registrarCertificat() {
        certificats++;
    }

    public void alliberarTauler() {
        mutex.release();
    }

    public int getCertificats() {
        mutex.acquireUninterruptibly();
        try {
            return certificats;
        } finally {
            mutex.release();
        }
    }
}
