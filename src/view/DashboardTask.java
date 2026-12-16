package view;

import concurrency.CentralSoldadura;
import concurrency.CintaTransportadora;
import concurrency.SupervisorCentral;
import tasks.RobotTask;

import java.util.List;

public class DashboardTask implements Runnable {
    private final ConsoleView view;
    private final List<RobotTask> robots;
    private final CentralSoldadura central;
    private final CintaTransportadora cinta;
    private final SupervisorCentral supervisor;

    public DashboardTask(ConsoleView view, List<RobotTask> robots, CentralSoldadura central,
                         CintaTransportadora cinta, SupervisorCentral supervisor) {
        this.view = view;
        this.robots = robots;
        this.central = central;
        this.cinta = cinta;
        this.supervisor = supervisor;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                view.mostrarEstat(robots, central, cinta, supervisor);
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
