package concurrency;

import model.EstatEstacio;

import java.util.Arrays;
import java.util.concurrent.Semaphore;

public class CentralSoldadura {
    private final Semaphore places;
    private final EstatEstacio[] estacions;

    public CentralSoldadura(int numEstacions) {
        places = new Semaphore(numEstacions, true);
        estacions = new EstatEstacio[numEstacions];
        Arrays.fill(estacions, EstatEstacio.LLIURE);
    }

    public int ocuparEstacio() throws InterruptedException {
        places.acquire();
        return reservarPosicio();
    }

    private synchronized int reservarPosicio() {
        for (int i = 0; i < estacions.length; i++) {
            if (estacions[i] == EstatEstacio.LLIURE) {
                estacions[i] = EstatEstacio.OCUPADA;
                return i;
            }
        }
        throw new IllegalStateException("Hi ha permis pero no hi ha cap estacio lliure");
    }

    public void alliberarEstacio(int id) {
        synchronized (this) {
            estacions[id] = EstatEstacio.LLIURE;
        }
        places.release();
    }

    public synchronized EstatEstacio[] getEstacions() {
        return estacions.clone();
    }
}
