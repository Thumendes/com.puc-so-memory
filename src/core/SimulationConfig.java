package core;

import java.util.List;

/**
 * Contém a configuração lida do arquivo referencias.txt.
 *
 * Responsável: Arthur
 */
public class SimulationConfig {

    /** Número de frames (quadros) disponíveis na memória física. */
    private final int availableFrames;

    /** Intervalo de clock em ms. Usado para reset periódico do bit R. */
    private final int clockIntervalMs;

    /** Cadeia de acessos à memória, em ordem. */
    private final List<MemoryAccess> accesses;

    public SimulationConfig(int availableFrames, int clockIntervalMs, List<MemoryAccess> accesses) {
        this.availableFrames = availableFrames;
        this.clockIntervalMs = clockIntervalMs;
        this.accesses = accesses;
    }

    public int getAvailableFrames() {
        return availableFrames;
    }

    public int getClockIntervalMs() {
        return clockIntervalMs;
    }

    public List<MemoryAccess> getAccesses() {
        return accesses;
    }

    @Override
    public String toString() {
        return String.format(
            "SimulationConfig{frames=%d, clockMs=%d, accesses=%d}",
            availableFrames, clockIntervalMs, accesses.size()
        );
    }
}
