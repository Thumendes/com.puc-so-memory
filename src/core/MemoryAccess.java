package core;

/**
 * Representa um único acesso à memória na cadeia de referências.
 *
 * Responsável: Arthur
 */
public class MemoryAccess {

    public enum AccessType {
        R, // Leitura: seta bit de referência
        W // Escrita: seta bit de referência e bit de modificação
    }

    private final int pageId;
    private final AccessType type;

    public MemoryAccess(int pageId, AccessType type) {
        this.pageId = pageId;
        this.type = type;
    }

    public int getPageId() {
        return pageId;
    }

    public AccessType getType() {
        return type;
    }

    public boolean isWrite() {
        return type == AccessType.W;
    }

    @Override
    public String toString() {
        return String.format("MemoryAccess{page=%d, type=%s}", pageId, type);
    }
}
