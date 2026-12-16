package view;

import concurrency.CentralSoldadura;
import concurrency.CintaTransportadora;
import concurrency.SupervisorCentral;
import concurrency.TaulerRegistre;
import model.EstatEstacio;
import tasks.RobotTask;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class ConsoleView {
    private final Scanner scanner = new Scanner(System.in);

    public int demanarNumero(String text, int perDefecte) {
        while (true) {
            System.out.print(text + " [" + perDefecte + "]: ");
            if (!scanner.hasNextLine()) {
                System.out.println();
                return perDefecte;
            }
            String linia = scanner.nextLine().trim();
            if (linia.isEmpty()) {
                return perDefecte;
            }
            try {
                int numero = Integer.parseInt(linia);
                if (numero > 0) {
                    return numero;
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("Has d'escriure un numero enter mes gran que 0");
        }
    }

    public void mostrarMissatge(String text) {
        System.out.println(text);
    }

    public void mostrarError(String text) {
        System.err.println(text);
    }

    private void netejarConsola() {
        if (System.console() == null) {
            return;
        }
        try {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        } catch (IOException e) {
            System.err.println("No s'ha pogut netejar la consola: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void mostrarEstat(List<RobotTask> robots, CentralSoldadura central,
                             CintaTransportadora cinta, SupervisorCentral supervisor) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n================ CYBERASSEMBLY ================\n");
        sb.append(supervisor.isAlerta() ? "!!! ALERTA: SUPERESCALFAMENT !!!\n" : "Fabrica en funcionament\n");

        EstatEstacio[] estacions = central.getEstacions();
        int ocupades = 0;
        StringBuilder detall = new StringBuilder();
        for (int i = 0; i < estacions.length; i++) {
            if (estacions[i] == EstatEstacio.OCUPADA) {
                ocupades++;
            }
            detall.append(" [").append(i).append(": ").append(estacions[i]).append("]");
        }
        sb.append("Estacions ocupades: ").append(ocupades).append("/").append(estacions.length)
                .append(detall).append("\n");

        int ocupacio = cinta.getOcupacio();
        sb.append("Cinta: ").append(ocupacio).append("/").append(cinta.getCapacitat()).append(" bateries\n");

        for (RobotTask robot : robots) {
            sb.append(String.format("  Robot %d  %-17s cotxes %d/%d%n",
                    robot.getId(), robot.getEstat(), robot.getCotxesFets(), robot.getCotxesAFer()));
        }
        
        netejarConsola();
        System.out.print(sb);
    }

    public void mostrarResum(List<RobotTask> robots, CintaTransportadora cinta,
                             TaulerRegistre tauler, SupervisorCentral supervisor, long segons) {
        int cotxes = 0;
        for (RobotTask robot : robots) {
            cotxes += robot.getCotxesFets();
        }
        System.out.println("\n================ RESUM FINAL ================");
        System.out.println("Temps total:          " + segons + " s");
        System.out.println("Cotxes acabats:       " + cotxes);
        System.out.println("Certificats signats:  " + tauler.getCertificats());
        System.out.println("Bateries produides:   " + cinta.getProduides());
        System.out.println("Bateries consumides:  " + cinta.getConsumides());
        System.out.println("Bateries a la cinta:  " + cinta.getOcupacio());
        System.out.println("Alertes:              " + supervisor.getTotalAlertes());
    }
}
