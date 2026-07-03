package algorithms;

import core.MemoryAccess;
import core.Page;
import core.PageReplacementAlgorithm;

import java.util.HashMap;
import java.util.Map;

/**
 * Algoritmo MY — "LFU-Clean" (algoritmo próprio do grupo).
 *
 * Intuição:
 *   Combina a FREQUÊNCIA de acesso de cada página com o custo de descartá-la.
 *   Uma página muito acessada tende a ser acessada de novo (localidade de
 *   frequência); uma página "suja" (M=1) custa uma escrita em disco ao ser
 *   removida. O LFU-Clean tenta remover a página menos útil E mais barata.
 *
 * Critério de escolha da vítima (em ordem de prioridade):
 *   1. Menor contagem de acessos (a menos usada é a melhor candidata).
 *   2. Empate → prefere página LIMPA (M=0) à suja (M=1): evita I/O de escrita.
 *   3. Empate → prefere página NÃO referenciada (R=0) à referenciada (R=1).
 *   4. Empate → prefere a página mais ANTIGA (menor loadTime), como o FIFO.
 *
 * Casos de melhor desempenho:
 *   Workloads com frequência desbalanceada — um núcleo pequeno de páginas
 *   "quentes" muito acessadas e uma cauda de páginas "frias" acessadas poucas
 *   vezes. O LFU protege as quentes e descarta as frias. Quando ainda há muitas
 *   páginas limpas, o desempate por M=0 reduz o custo total de I/O.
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
     * Processa um acesso à memória segundo a política LFU-Clean.
     */
    @Override
    public boolean access(MemoryAccess access, long clock) {
        int pageId = access.getPageId();
        Page page = frames.get(pageId);

        // HIT: página já está na memória — atualiza bits e incrementa a frequência.
        if (page != null) {
            page.setReferenceBit(true);
            if (access.isWrite()) {
                page.setModifiedBit(true);
            }
            accessCount.merge(pageId, 1, Integer::sum);
            return false;
        }

        // MISS (Page Fault).
        pageFaultCount++;

        // Se a memória está cheia, remove a vítima escolhida pelo critério LFU-Clean.
        if (frames.size() >= capacity) {
            int victimId = selectVictim();
            frames.remove(victimId);
            accessCount.remove(victimId);
        }

        Page newPage = new Page(pageId, clock);
        newPage.setReferenceBit(true);
        if (access.isWrite()) {
            newPage.setModifiedBit(true);
        }
        frames.put(pageId, newPage);
        accessCount.put(pageId, 1);

        return true;
    }

    /**
     * Seleciona a vítima pelo critério LFU-Clean (ver Javadoc da classe).
     *
     * @return ID da página a ser removida
     */
    private int selectVictim() {
        int victimId = -1;
        Page victimPage = null;
        int victimCount = Integer.MAX_VALUE;

        for (Page candidate : frames.values()) {
            int candidateCount = accessCount.getOrDefault(candidate.getId(), 0);
            if (victimPage == null
                    || isBetterVictim(candidate, candidateCount, victimPage, victimCount)) {
                victimId = candidate.getId();
                victimPage = candidate;
                victimCount = candidateCount;
            }
        }

        return victimId;
    }

    /**
     * Retorna true se {@code candidate} é uma vítima melhor (mais descartável)
     * que a vítima atual, aplicando os critérios de desempate em ordem.
     */
    private boolean isBetterVictim(Page candidate, int candidateCount,
                                   Page current, int currentCount) {
        // 1. Menor contagem de acessos.
        if (candidateCount != currentCount) {
            return candidateCount < currentCount;
        }
        // 2. Página limpa (M=0) tem prioridade sobre suja (M=1).
        if (candidate.isModified() != current.isModified()) {
            return !candidate.isModified();
        }
        // 3. Página não referenciada (R=0) tem prioridade sobre referenciada (R=1).
        if (candidate.isReferenced() != current.isReferenced()) {
            return !candidate.isReferenced();
        }
        // 4. Página mais antiga (menor loadTime).
        return candidate.getLoadTime() < current.getLoadTime();
    }

    @Override
    public String getName() {
        return "MY (LFU-Clean)";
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
