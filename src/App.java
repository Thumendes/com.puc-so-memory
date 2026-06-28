import algorithms.MyAlgorithm;
import algorithms.NRUAlgorithm;
import algorithms.SecondChanceAlgorithm;
import core.MemoryAccess;
import core.PageReplacementAlgorithm;
import core.SimulationConfig;
import io.ReferenceFileParser;
import metrics.ReportPrinter;
import metrics.SimulationResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Ponto de entrada do simulador de memória virtual.
 *
 * Uso: java -cp bin App [caminho para referencias.txt]
 * Padrão: ./input/referencias.txt
 *
 * Responsável: Arthur
 */
public class App {

    public static void main(String[] args) {
        String filePath = args.length > 0 ? args[0] : "input/referencias.txt";

        IO.println("Simulador de Memória Virtual — PUC Minas SO 2026/1");
        IO.println("Arquivo de entrada: " + filePath);

        // 1. Ler configuração
        SimulationConfig config;
        try {
            config = ReferenceFileParser.parse(filePath);
        } catch (Exception e) {
            System.err.println("Erro ao ler arquivo de entrada: " + e.getMessage());
            System.exit(1);
            return;
        }

        IO.println("Configuração: " + config);

        // 2. Instanciar algoritmos
        List<PageReplacementAlgorithm> algorithms = List.of(
            new SecondChanceAlgorithm(config.getAvailableFrames()),
            new NRUAlgorithm(config.getAvailableFrames(), config.getClockIntervalMs()),
            new MyAlgorithm(config.getAvailableFrames())
        );

        // 3. Executar cada algoritmo com a mesma cadeia de acessos
        List<SimulationResult> results = new ArrayList<>();
        List<MemoryAccess> accesses = config.getAccesses();

        for (PageReplacementAlgorithm algo : algorithms) {
            algo.reset();
            long clock = 0;

            for (MemoryAccess access : accesses) {
                algo.access(access, clock);
                clock++;
            }

            results.add(new SimulationResult(
                algo.getName(),
                accesses.size(),
                algo.getPageFaultCount()
            ));
        }

        // 4. Imprimir relatório comparativo
        ReportPrinter.print(results);
    }
}
