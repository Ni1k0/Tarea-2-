package tasks;

import concurrency.CentralSoldadura;
import concurrency.CintaTransportadora;
import concurrency.SupervisorCentral;
import concurrency.TaulerRegistre;
import model.EstatRobot;

import java.util.concurrent.ThreadLocalRandom;

public class RobotTask implements Runnable {
    private final int id;
    private final int cotxesAFer;
    private final CintaTransportadora cinta;
    private final CentralSoldadura central;
    private final TaulerRegistre tauler;
    private final SupervisorCentral supervisor;
    private volatile EstatRobot estat = EstatRobot.INICIANT;
    private volatile int cotxesFets = 0;

    public RobotTask(int id, int cotxesAFer, CintaTransportadora cinta, CentralSoldadura central,
                     TaulerRegistre tauler, SupervisorCentral supervisor) {
        this.id = id;
        this.cotxesAFer = cotxesAFer;
        this.cinta = cinta;
        this.central = central;
        this.tauler = tauler;
        this.supervisor = supervisor;
    }

    @Override
    public void run() {
        try {
            while (cotxesFets < cotxesAFer) {
                comprovarAlerta();
                estat = EstatRobot.ESPERANT_BATERIA;
                cinta.agafarBateria();

                soldar();
                signar();

                cotxesFets++;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            estat = EstatRobot.FINALITZAT;
        }
    }

    private void comprovarAlerta() throws InterruptedException {
        if (supervisor.isAlerta()) {
            estat = EstatRobot.PAUSAT;
        }
        supervisor.esperarSiAlerta();
    }

    private void treballar(long temps, EstatRobot estatActiu) throws InterruptedException {
        long restant = temps;
        while (restant > 0) {
            comprovarAlerta();
            estat = estatActiu;
            long tros = Math.min(100, restant);
            Thread.sleep(tros);
            restant -= tros;
        }
    }

    private void soldar() throws InterruptedException {
        estat = EstatRobot.ESPERANT_ESTACIO;
        int estacio = central.ocuparEstacio();
        try {
            treballar(ThreadLocalRandom.current().nextLong(1200, 2200), EstatRobot.SOLDANT);
        } finally {
            central.alliberarEstacio(estacio);
        }
    }

    private void signar() throws InterruptedException {
        estat = EstatRobot.ESPERANT_TAULER;
        tauler.ocuparTauler();
        try {
            treballar(150, EstatRobot.ESPERANT_TAULER);
            tauler.registrarCertificat();
        } finally {
            tauler.alliberarTauler();
        }
    }

    public int getId() {
        return id;
    }

    public EstatRobot getEstat() {
        return estat;
    }

    public int getCotxesFets() {
        return cotxesFets;
    }

    public int getCotxesAFer() {
        return cotxesAFer;
    }
}
