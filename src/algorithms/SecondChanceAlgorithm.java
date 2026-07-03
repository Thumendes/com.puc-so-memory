package algorithms;

import core.MemoryAccess;
import core.Page;
import core.PageReplacementAlgorithm;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Algoritmo de Segunda Chance (Second Chance / Clock).
 *
 * Variação do FIFO que evita substituir páginas recentemente usadas.
 * Mantém uma fila circular. Ao precisar substituir:
 *   - Se R=1: zera o bit R, move a página para o fim da fila (segunda chance).
 *   - Se R=0: substitui a página.
 *
 * Responsável: Lucas
 */
public class SecondChanceAlgorithm implements PageReplacementAlgorithm {

    private final int capacity;

    /**
     * Usamos LinkedHashMap para manter a ordem de inserção (simula a fila FIFO).
     * Chave: ID da página. Valor: objeto Page.
     *
     * Dica: para "mover para o fim", remova e reinseira a entrada.
     */
    private final Map<Integer, Page> frames;

    private int pageFaultCount;

    public SecondChanceAlgorithm(int capacity) {
        this.capacity = capacity;
        this.frames = new LinkedHashMap<>();
        this.pageFaultCount = 0;
    }

    /**
     * Processa um acesso à memória.
     *
     * TODO (Lucas): Implementar a lógica completa aqui.
     *
     * Passos:
     * 1. Verificar se a página já está nos frames → se sim, atualizar bits R/M, retornar false.
     * 2. Se não está (Page Fault):
     *    a. Incrementar pageFaultCount.
     *    b. Se ainda há frames livres (frames.size() < capacity), apenas inserir.
     *    c. Se os frames estão cheios, executar o algoritmo de Segunda Chance:
     *       - Iterar pela fila (ordem de inserção).
     *       - Se R=1: zerar R, mover para o fim da fila, continuar.
     *       - Se R=0: remover esta página, parar a busca.
     *    d. Inserir a nova página.
     * 3. Retornar true (Page Fault ocorreu).
     */
    @Override
    public boolean access(MemoryAccess access, long clock) {
        int pageId = access.getPageId();
        Page existing = frames.get(pageId);

        if (existing != null) {
            existing.setReferenceBit(true);
            if (access.isWrite()) {
                existing.setModifiedBit(true);
            }
            return false;
        }

        pageFaultCount++;

        if (frames.size() < capacity) {
            Page newPage = new Page(pageId, clock);
            frames.put(pageId, newPage);
            newPage.setReferenceBit(true);
            if (access.isWrite()) {
                newPage.setModifiedBit(true);
            }
            return true;
        }

        while (true) {
            Map.Entry<Integer, Page> oldest = frames.entrySet().iterator().next();
            int victimId = oldest.getKey();
            Page victim = oldest.getValue();

            if (victim.isReferenced()) {
                victim.setReferenceBit(false);
                frames.remove(victimId);
                frames.put(victimId, victim);
            } else {
                frames.remove(victimId);
                break;
            }
        }

        Page newPage = new Page(pageId, clock);
        frames.put(pageId, newPage);
        newPage.setReferenceBit(true);
        if (access.isWrite()) {
            newPage.setModifiedBit(true);
        }
        return true;
    }

    @Override
    public String getName() {
        return "Segunda Chance";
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
