package core;

/**
 * Representa uma página na memória virtual.
 *
 * Mantém o ID da página e os bits de controle usados pelos algoritmos
 * de substituição: bit de referência (R) e bit de modificação (M).
 *
 * Responsável: Arthur
 */
public class Page {

    private final int id;

    /** Bit de referência: setado em todo acesso (R ou W). Zerado periodicamente pelo clock. */
    private boolean referenceBit;

    /** Bit de modificação: setado apenas em escritas (W). Indica página "suja". */
    private boolean modifiedBit;

    /** Instante de tempo (em unidades de clock) em que a página foi carregada na memória. */
    private long loadTime;

    public Page(int id, long loadTime) {
        this.id = id;
        this.referenceBit = false;
        this.modifiedBit = false;
        this.loadTime = loadTime;
    }

    // --- Getters e Setters ---

    public int getId() {
        return id;
    }

    public boolean isReferenced() {
        return referenceBit;
    }

    public void setReferenceBit(boolean value) {
        this.referenceBit = value;
    }

    public boolean isModified() {
        return modifiedBit;
    }

    public void setModifiedBit(boolean value) {
        this.modifiedBit = value;
    }

    public long getLoadTime() {
        return loadTime;
    }

    public void setLoadTime(long loadTime) {
        this.loadTime = loadTime;
    }

    /**
     * Retorna a classe NRU desta página:
     *   0 → R=0, M=0 (melhor candidata à remoção)
     *   1 → R=0, M=1
     *   2 → R=1, M=0
     *   3 → R=1, M=1 (pior candidata à remoção)
     */
    public int getNRUClass() {
        int r = referenceBit ? 1 : 0;
        int m = modifiedBit ? 1 : 0;
        return r * 2 + m;
    }

    @Override
    public String toString() {
        return String.format("Page{id=%d, R=%b, M=%b}", id, referenceBit, modifiedBit);
    }
}
