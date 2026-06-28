package io;

import core.MemoryAccess;
import core.SimulationConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável por ler e parsear o arquivo referencias.txt.
 *
 * Formato esperado:
 * <pre>
 *   Quadros Disponiveis;[Valor]
 *   Tempo Clock;[Valor em ms]
 *   [ID Pagina];[R ou W]
 *   [ID Pagina];[R ou W]
 *   ...
 * </pre>
 *
 * Responsável: Henrique
 */
public class ReferenceFileParser {

    /**
     * Lê o arquivo no caminho indicado e retorna a configuração da simulação.
     *
     * @param filePath Caminho para o arquivo referencias.txt
     * @return SimulationConfig com frames, clock e cadeia de acessos
     * @throws IOException se o arquivo não for encontrado ou mal formatado
     *
     * TODO (Henrique): Implementar este método.
     */
    public static SimulationConfig parse(String filePath) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(filePath));

        int availableFrames = 0;
        int clockIntervalMs = 0;
        List<MemoryAccess> accesses = new ArrayList<>();

        // TODO (Henrique): fazer o parsing linha a linha aqui.
        // Dica: as 2 primeiras linhas são configuração, o restante são acessos.
        // Use String.split(";") para separar os campos.
        // Para cada acesso, instancie MemoryAccess com o ID e o tipo (R ou W).
        // Trate erros de formato lançando IllegalArgumentException com mensagem descritiva.

        throw new UnsupportedOperationException("ReferenceFileParser.parse() não implementado ainda.");
    }
}
