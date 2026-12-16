package app;

import concurrency.CentralSoldadura;
import concurrency.CintaTransportadora;
import concurrency.SupervisorCentral;
import concurrency.TaulerRegistre;
import tasks.AGVTask;
import tasks.RobotTask;
import tasks.SupervisorTask;
import view.ConsoleView;
import view.DashboardTask;

import java.util.ArrayList;
import java.util.List;

public class MainApp {
    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();

        int numEstacions = view.demanarNumero("Estacions de soldadura", 3);
        int numRobots = view.demanarNumero("Robots", 5);
        int numAGVs = view.demanarNumero("AGVs", 2);
        int capacitatCinta = view.demanarNumero("Capacitat de la cinta", 5);
        int cotxesPerRobot = view.demanarNumero("Cotxes per robot", 8);

        CentralSoldadura central = new CentralSoldadura(numEstacions);
        CintaTransportadora cinta = new CintaTransportadora(capacitatCinta);
        TaulerRegistre tauler = new TaulerRegistre();
        SupervisorCentral supervisor = new SupervisorCentral();

        List<RobotTask> robots = new ArrayList<>();
        List<Thread> filsTreball = new ArrayList<>();
        for (int i = 1; i <= numRobots; i++) {
            RobotTask robot = new RobotTask(i, cotxesPerRobot, cinta, central, tauler, supervisor);
            robots.add(robot);
            filsTreball.add(new Thread(robot, "Robot-" + i));
        }

        int totalBateries = numRobots * cotxesPerRobot;
        for (int i = 0; i < numAGVs; i++) {
            int bateries = totalBateries / numAGVs;
            if (i < totalBateries % numAGVs) {
                bateries++;
            }
            filsTreball.add(new Thread(new AGVTask(bateries, cinta), "AGV-" + (i + 1)));
        }

        Thread filSupervisor = new Thread(new SupervisorTask(supervisor), "Supervisor");
        Thread filDashboard = new Thread(new DashboardTask(view, robots, central, cinta, supervisor), "Dashboard");

        List<Thread> filsServei = List.of(filSupervisor, filDashboard);

        long inici = System.currentTimeMillis();
        for (Thread fil : filsTreball) {
            fil.start();
        }
        for (Thread fil : filsServei) {
            fil.start();
        }

        try {
            for (Thread fil : filsTreball) {
                fil.join();
            }
            for (Thread fil : filsServei) {
                fil.interrupt();
            }
            for (Thread fil : filsServei) {
                fil.join();
            }
        } catch (InterruptedException e) {
            view.mostrarError("S'ha interromput la simulacio: " + e.getMessage());
            for (Thread fil : filsTreball) {
                fil.interrupt();
            }
            for (Thread fil : filsServei) {
                fil.interrupt();
            }
            Thread.currentThread().interrupt();
            return;
        }

        long segons = (System.currentTimeMillis() - inici) / 1000;
        view.mostrarResum(robots, cinta, tauler, supervisor, segons);
    }
}
