package algorithms;

import core.MemoryAccess;
import core.Page;
import core.PageReplacementAlgorithm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Algoritmo NRU (Not Recently Used).
 *
 * Classifica as páginas em 4 classes baseadas nos bits R e M:
 *   Classe 0: R=0, M=0 → melhor candidata (não referenciada, não modificada)
 *   Classe 1: R=0, M=1 → não referenciada, mas modificada (suja)
 *   Classe 2: R=1, M=0 → referenciada, mas limpa
 *   Classe 3: R=1, M=1 → pior candidata (referenciada e modificada)
 *
 * Ao precisar substituir, escolhe uma página ALEATÓRIA da classe mais baixa não vazia.
 *
 * O bit R é zerado periodicamente a cada intervalo de clock.
 *
 * Responsável: Vinicius
 */
public class NRUAlgorithm implements PageReplacementAlgorithm {

    private final int capacity;

    /** Intervalo de clock (em número de acessos) para resetar os bits R. */
    private final int clockInterval;

    private final Map<Integer, Page> frames;
    private final Random random;
    private int pageFaultCount;

    public NRUAlgorithm(int capacity, int clockInterval) {
        this.capacity = capacity;
        this.clockInterval = clockInterval;
        this.frames = new HashMap<>();
        this.random = new Random();
        this.pageFaultCount = 0;
    }

    /**
     * Processa um acesso à memória.
     *
     * TODO (Vinicius): Implementar a lógica completa aqui.
     *
     * Passos:
     * 1. Verificar se é momento de resetar os bits R (clock % clockInterval == 0).
     *    - Se sim, iterar por todos os frames e setar R=false em cada página.
     * 2. Verificar se a página já está nos frames:
     *    - Se sim: setar R=true. Se acesso W, setar M=true também. Retornar false.
     * 3. Se não está (Page Fault):
     *    a. Incrementar pageFaultCount.
     *    b. Se ainda há frames livres, inserir diretamente.
     *    c. Se cheio, chamar selectVictim() para escolher qual página remover.
     *    d. Inserir a nova página com R=true (e M=true se W).
     * 4. Retornar true.
     */
    @Override
    public boolean access(MemoryAccess access, long clock) {
        // TODO (Vinicius): implementar
        throw new UnsupportedOperationException("NRUAlgorithm.access() não implementado ainda.");
    }

    /**
     * Seleciona a página vítima pelo critério NRU.
     *
     * TODO (Vinicius): Implementar este método.
     *
     * Passos:
     * 1. Criar 4 listas, uma por classe (use page.getNRUClass() para classificar).
     * 2. Iterar das classes 0 a 3, retornar um elemento aleatório da primeira lista não vazia.
     *
     * @return ID da página vítima a ser removida
     */
    private int selectVictim() {
        // TODO (Vinicius): implementar
        throw new UnsupportedOperationException("NRUAlgorithm.selectVictim() não implementado ainda.");
    }

    @Override
    public String getName() {
        return "NRU (Not Recently Used)";
    }

    @Override
    public int getPageFaultCount() {
        return pageFaultCount;
    }

    @Override
    public void reset() {
        frames.clear();
        pageFaultCount = 0;
    }
}
