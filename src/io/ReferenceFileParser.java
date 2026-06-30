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

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isBlank()) continue;

            String[] parts = line.split(";");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Linha " + (i + 1) + " com formato inválido: " + line);
            }

            if (i == 0) {
                availableFrames = Integer.parseInt(parts[1].trim());
            } else if (i == 1) {
                clockIntervalMs = Integer.parseInt(parts[1].trim());
            } else {
                int pageId = Integer.parseInt(parts[0].trim());
                String typeStr = parts[1].trim().toUpperCase();

                if (!typeStr.equals("R") && !typeStr.equals("W")) {
                    throw new IllegalArgumentException("Tipo de acesso inválido na linha " + (i + 1) + ": " + typeStr);
                }

                MemoryAccess.AccessType type = typeStr.equals("R")
                    ? MemoryAccess.AccessType.R
                    : MemoryAccess.AccessType.W;

                accesses.add(new MemoryAccess(pageId, type));
            }
        }

        return new SimulationConfig(availableFrames, clockIntervalMs, accesses);
    }
}
