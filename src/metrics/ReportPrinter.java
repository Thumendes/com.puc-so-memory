package metrics;

import java.util.List;

/**
 * Responsável por imprimir o relatório comparativo dos algoritmos no console.
 *
 * Responsável: Arthur
 */
public class ReportPrinter {

    public static void print(List<SimulationResult> results) {
        IO.println("\n" + "=".repeat(65));
        IO.println("       RELATÓRIO COMPARATIVO — SIMULADOR DE MEMÓRIA VIRTUAL");
        IO.println("=".repeat(65));
        IO.println(String.format("%-30s | %-20s | %s%n", "Algoritmo", "Page Faults / Total", "Taxa"));
        IO.println("-".repeat(65));

        SimulationResult best = null;
        for (SimulationResult r : results) {
            IO.println(r);
            if (best == null || r.getPageFaults() < best.getPageFaults()) {
                best = r;
            }
        }

        IO.println("=".repeat(65));
        if (best != null) {
            IO.println(String.format("Melhor desempenho: %s (menor número de Page Faults)%n", best.getAlgorithmName()));
        }
        IO.println("=".repeat(65) + "\n");
    }
}
