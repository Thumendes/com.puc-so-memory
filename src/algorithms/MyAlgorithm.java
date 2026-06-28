package algorithms;

import core.MemoryAccess;
import core.Page;
import core.PageReplacementAlgorithm;

import java.util.HashMap;
import java.util.Map;

/**
 * Algoritmo MY — Algoritmo próprio do grupo.
 *
 * TODO (Pedro): Projetar e implementar um algoritmo original de substituição de páginas.
 *
 * Sugestão de abordagem (pode mudar à vontade):
 *   Combinar frequência de acesso com o estado dos bits R e M.
 *   Ex: "LFU-Clean" — ao precisar substituir, priorizar páginas com menor
 *   contagem de acessos. Em caso de empate, preferir páginas limpas (M=0)
 *   para evitar o custo de escrita em disco.
 *
 *   Casos de bom desempenho: workloads com poucos acessos repetidos e
 *   muitas páginas limpas, onde a penalidade de I/O domina o custo total.
 *
 * A lógica, o critério de escolha e os casos de melhor desempenho
 * DEVEM ser explicados no README (seção "Algoritmo MY").
 *
 * Responsável: Pedro
 */
public class MyAlgorithm implements PageReplacementAlgorithm {

    private final int capacity;
    private final Map<Integer, Page> frames;

    /** Exemplo de estrutura auxiliar: contador de acessos por página. */
    private final Map<Integer, Integer> accessCount;

    private int pageFaultCount;

    public MyAlgorithm(int capacity) {
        this.capacity = capacity;
        this.frames = new HashMap<>();
        this.accessCount = new HashMap<>();
        this.pageFaultCount = 0;
    }

    /**
     * TODO (Pedro): Implementar a lógica completa do seu algoritmo aqui.
     *
     * Lembre-se de:
     * - Tratar hit (página já na memória): atualizar bits e contadores.
     * - Tratar miss (Page Fault): incrementar pageFaultCount, selecionar vítima se necessário.
     * - Retornar true em caso de Page Fault, false caso contrário.
     */
    @Override
    public boolean access(MemoryAccess access, long clock) {
        // TODO (Pedro): implementar
        throw new UnsupportedOperationException("MyAlgorithm.access() não implementado ainda.");
    }

    /**
     * TODO (Pedro): Implementar a lógica de seleção da vítima do seu algoritmo.
     *
     * @return ID da página a ser removida
     */
    private int selectVictim() {
        // TODO (Pedro): implementar
        throw new UnsupportedOperationException("MyAlgorithm.selectVictim() não implementado ainda.");
    }

    @Override
    public String getName() {
        // TODO (Pedro): dar um nome criativo ao seu algoritmo
        return "MY Algorithm";
    }

    @Override
    public int getPageFaultCount() {
        return pageFaultCount;
    }

    @Override
    public void reset() {
        frames.clear();
        accessCount.clear();
        pageFaultCount = 0;
    }
}
