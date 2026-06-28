package core;

/**
 * Interface que todo algoritmo de substituição de páginas deve implementar.
 *
 * Cada algoritmo recebe os acessos um a um via {@link #access(MemoryAccess, long)}
 * e decide internamente quando e qual página substituir.
 *
 * Responsável: Arthur
 */
public interface PageReplacementAlgorithm {

    /**
     * Processa um acesso à memória.
     *
     * @param access  O acesso atual (ID da página + tipo R/W)
     * @param clock   O instante de tempo atual (em número de acessos ou unidade de clock)
     * @return true se ocorreu Page Fault, false se a página já estava na memória
     */
    boolean access(MemoryAccess access, long clock);

    /**
     * Retorna o nome do algoritmo para exibição nos relatórios.
     */
    String getName();

    /**
     * Retorna o total de Page Faults acumulados até o momento.
     */
    int getPageFaultCount();

    /**
     * Reseta o estado interno do algoritmo (frames, contadores, etc.)
     * para permitir reexecução com a mesma instância.
     */
    void reset();
}
