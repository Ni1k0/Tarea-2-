package concurrency;

public class SupervisorCentral {
    private boolean alerta = false;
    private int totalAlertes = 0;

    public synchronized void activarAlerta() {
        alerta = true;
        totalAlertes++;
    }

    public synchronized void resoldreAlerta() {
        alerta = false;
        notifyAll();
    }

    public synchronized void esperarSiAlerta() throws InterruptedException {
        while (alerta) {
            wait();
        }
    }

    public synchronized boolean isAlerta() {
        return alerta;
    }

    public synchronized int getTotalAlertes() {
        return totalAlertes;
    }
}
