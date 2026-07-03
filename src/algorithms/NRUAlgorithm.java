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

    /** Semente fixa: torna a escolha "aleatória" da vítima reprodutível entre execuções. */
    private static final long RANDOM_SEED = 42L;

    public NRUAlgorithm(int capacity, int clockInterval) {
        this.capacity = capacity;
        this.clockInterval = clockInterval;
        this.frames = new HashMap<>();
        this.random = new Random(RANDOM_SEED);
        this.pageFaultCount = 0;
    }

    /**
     * Processa um acesso à memória.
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
        // 1. Reset periódico do bit de referência a cada intervalo de clock.
        //    (clock == 0 é ignorado: a memória ainda está vazia)
        if (clockInterval > 0 && clock > 0 && clock % clockInterval == 0) {
            for (Page page : frames.values()) {
                page.setReferenceBit(false);
            }
        }

        int pageId = access.getPageId();
        Page page = frames.get(pageId);

        // 2. HIT: página já está na memória.
        if (page != null) {
            page.setReferenceBit(true);
            if (access.isWrite()) {
                page.setModifiedBit(true);
            }
            return false;
        }

        // 3. MISS (Page Fault).
        pageFaultCount++;

        // Se a memória está cheia, escolhe uma vítima pelo critério NRU e a remove.
        if (frames.size() >= capacity) {
            int victimId = selectVictim();
            frames.remove(victimId);
        }

        Page newPage = new Page(pageId, clock);
        newPage.setReferenceBit(true);
        if (access.isWrite()) {
            newPage.setModifiedBit(true);
        }
        frames.put(pageId, newPage);

        return true;
    }

    /**
     * Seleciona a página vítima pelo critério NRU.
     *
     * Passos:
     * 1. Criar 4 listas, uma por classe (use page.getNRUClass() para classificar).
     * 2. Iterar das classes 0 a 3, retornar um elemento aleatório da primeira lista não vazia.
     *
     * @return ID da página vítima a ser removida
     */
    private int selectVictim() {
        // Uma lista de IDs por classe NRU (0 a 3).
        List<List<Integer>> classes = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            classes.add(new ArrayList<>());
        }

        for (Page page : frames.values()) {
            classes.get(page.getNRUClass()).add(page.getId());
        }

        // Da classe mais baixa para a mais alta, retorna uma página aleatória da
        // primeira classe não vazia.
        for (int i = 0; i < 4; i++) {
            List<Integer> bucket = classes.get(i);
            if (!bucket.isEmpty()) {
                return bucket.get(random.nextInt(bucket.size()));
            }
        }

        // Inalcançável quando há frames ocupados (selectVictim só é chamado com memória cheia).
        throw new IllegalStateException("Nenhuma vítima encontrada: memória vazia.");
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
        random.setSeed(RANDOM_SEED);
    }
}
