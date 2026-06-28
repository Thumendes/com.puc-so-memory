package metrics;

/**
 * Armazena os resultados de uma execução de um algoritmo de substituição.
 *
 * Responsável: Arthur
 */
public class SimulationResult {

    private final String algorithmName;
    private final int totalAccesses;
    private final int pageFaults;

    public SimulationResult(String algorithmName, int totalAccesses, int pageFaults) {
        this.algorithmName = algorithmName;
        this.totalAccesses = totalAccesses;
        this.pageFaults = pageFaults;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public int getTotalAccesses() {
        return totalAccesses;
    }

    public int getPageFaults() {
        return pageFaults;
    }

    public double getPageFaultRate() {
        if (totalAccesses == 0) return 0.0;
        return (double) pageFaults / totalAccesses * 100.0;
    }

    @Override
    public String toString() {
        return String.format(
            "%-30s | Page Faults: %4d / %4d | Taxa: %.2f%%",
            algorithmName, pageFaults, totalAccesses, getPageFaultRate()
        );
    }
}
