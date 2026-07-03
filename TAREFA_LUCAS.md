# Tarefa — Lucas
## Simulador de Memória Virtual | PUC Minas SO 2026/1

---

## Contexto do Projeto

Estamos implementando um simulador de gerenciamento de memória virtual em Java que compara o desempenho de três algoritmos de substituição de páginas (Segunda Chance, NRU e MY). O simulador lê uma cadeia de acessos à memória de um arquivo `.txt` e calcula métricas de Page Fault para cada algoritmo.

**Repositório:** https://github.com/Thumendes/com.puc-so-memory

### Como compilar e rodar
```bash
# Compilar
javac -d bin $(find src -name "*.java")

# Executar
java -cp bin App input/referencias.txt
```

### Estrutura do projeto
```
src/
├── App.java                          # Ponto de entrada (não mexer)
├── core/
│   ├── Page.java                     # Estrutura de uma página (não mexer)
│   ├── MemoryAccess.java             # Representa um acesso R ou W (não mexer)
│   ├── SimulationConfig.java         # Config da simulação (não mexer)
│   └── PageReplacementAlgorithm.java # Interface dos algoritmos (não mexer)
├── algorithms/
│   ├── SecondChanceAlgorithm.java    # ← SUA TAREFA
│   ├── NRUAlgorithm.java             # Vinicius
│   └── MyAlgorithm.java              # Pedro
├── io/
│   └── ReferenceFileParser.java      # Henrique
└── metrics/
    ├── SimulationResult.java         # (não mexer)
    └── ReportPrinter.java            # (não mexer)
```

---

## Sua Tarefa

**Arquivo:** `src/algorithms/SecondChanceAlgorithm.java`

Implementar o algoritmo de substituição de páginas **Segunda Chance**, que é obrigatório pelo enunciado do TP.

---

## O Algoritmo Segunda Chance

É uma variação do FIFO (First-In, First-Out) que evita substituir páginas que foram usadas recentemente, usando o **bit de referência (R)**.

### Estrutura de dados

Uma **fila circular** de páginas (ordem de chegada). Ao precisar substituir, percorre a fila do início:

- Se a página inspecionada tem **R = 1**: zera o bit R e a move para o **fim** da fila (segunda chance). Continua inspecionando a próxima.
- Se a página inspecionada tem **R = 0**: **substitui** essa página. Para.

### Exemplo visual

Estado inicial da fila (4 frames):
```
[P0(R=1)] → [P1(R=0)] → [P2(R=1)] → [P3(R=0)]
```

Chega Page Fault para P5. Percorre a fila:
- P0: R=1 → zera R, move para o fim → fila: `[P1(R=0)] → [P2(R=1)] → [P3(R=0)] → [P0(R=0)]`
- P1: R=0 → **substitui P1 por P5**

Resultado: `[P5(R=1)] → [P2(R=1)] → [P3(R=0)] → [P0(R=0)]`

---

## Classes que você vai usar

**`Page`** — estrutura de uma página:
```java
// Construtor:
new Page(int id, long loadTime)

// Getters e Setters:
page.getId()                       // int
page.isReferenced()                // boolean — bit R
page.setReferenceBit(boolean)      // seta o bit R
page.isModified()                  // boolean — bit M
page.setModifiedBit(boolean)       // seta o bit M
page.getLoadTime()                 // long
```

**`MemoryAccess`** — o acesso atual:
```java
access.getPageId()   // int — ID da página sendo acessada
access.isWrite()     // boolean — true se for escrita (W)
```

**`PageReplacementAlgorithm`** — interface que você deve implementar:
```java
boolean access(MemoryAccess access, long clock);  // retorna true se Page Fault
String getName();
int getPageFaultCount();
void reset();
```

---

## O que implementar

O arquivo já tem a estrutura montada. Você precisa implementar o método `access()` e garantir que `reset()` limpa tudo corretamente.

### Lógica do `access()`

```
1. A página já está nos frames?
   → SIM: é um HIT
       - Setar R = true na página
       - Se acesso W: setar M = true também
       - Retornar false (sem Page Fault)

   → NÃO: é um MISS (Page Fault)
       - Incrementar pageFaultCount
       - Ainda tem frame livre? (frames.size() < capacity)
           → SIM: inserir a nova página diretamente
           → NÃO: executar Segunda Chance para escolher vítima:
               - Enquanto true:
                   - Pegar a primeira página da fila (mais antiga)
                   - Se R = 1: zerar R, remover do início e reinserir no fim, continuar
                   - Se R = 0: remover esta página e parar
               - Inserir a nova página no fim da fila
       - Setar R = true na nova página
       - Se acesso W: setar M = true também
       - Retornar true (Page Fault)
```

### Dica de implementação com `LinkedHashMap`

O arquivo já declara `private final Map<Integer, Page> frames = new LinkedHashMap<>()`.

O `LinkedHashMap` mantém a ordem de inserção, que simula a fila FIFO:
- **Primeira entrada** = página mais antiga = frente da fila
- Para mover para o fim: remover e reinserir
- Para pegar o mais antigo: `frames.entrySet().iterator().next()`

```java
// Pegar a página mais antiga (frente da fila):
Map.Entry<Integer, Page> oldest = frames.entrySet().iterator().next();
int victimId = oldest.getKey();
Page victim = oldest.getValue();

// Remover do início:
frames.remove(victimId);

// Reinserir no fim (segunda chance):
frames.put(victimId, victim);
```

---

## Como usar o opencode

1. Clone o repositório: `git clone https://github.com/Thumendes/com.puc-so-memory`
2. Abra a pasta no terminal e rode: `opencode`
3. Cole o seguinte prompt inicial:

```
Preciso implementar o algoritmo Segunda Chance em src/algorithms/SecondChanceAlgorithm.java.

Leia primeiro os arquivos:
- src/core/Page.java
- src/core/MemoryAccess.java
- src/core/PageReplacementAlgorithm.java

O algoritmo usa um LinkedHashMap para simular uma fila FIFO circular.
Ao receber um acesso:
- Se a página já está nos frames: atualizar bits R/M e retornar false (hit)
- Se não está (Page Fault):
  - Incrementar pageFaultCount
  - Se ainda tem frame livre: inserir diretamente
  - Se cheio: percorrer a fila; se R=1, zerar e mover para o fim; se R=0, remover e parar
  - Inserir a nova página
  - Retornar true

Implemente também o reset() limpando o mapa e zerando o contador.
```

4. Após implementar, compile e teste:
```bash
javac -d bin $(find src -name "*.java")
java -cp bin App input/referencias.txt
```

---

## Critério de aceite

- [ ] O projeto compila sem erros após sua implementação
- [ ] Páginas com R=1 recebem segunda chance e não são substituídas imediatamente
- [ ] Páginas com R=0 são substituídas corretamente
- [ ] Acessos W setam o bit M além do R
- [ ] `reset()` limpa o estado completamente (frames vazios, contador zerado)
- [ ] O relatório final exibe o total de Page Faults do algoritmo Segunda Chance
