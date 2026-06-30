# Tarefa — Henrique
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
│   ├── SecondChanceAlgorithm.java    # Lucas
│   ├── NRUAlgorithm.java             # Vinicius
│   └── MyAlgorithm.java              # Pedro
├── io/
│   └── ReferenceFileParser.java      # ← SUA TAREFA
└── metrics/
    ├── SimulationResult.java         # (não mexer)
    └── ReportPrinter.java            # (não mexer)
```

---

## Sua Tarefa

**Arquivo:** `src/io/ReferenceFileParser.java`

Implementar o método `parse(String filePath)` que lê o arquivo `referencias.txt` e retorna um objeto `SimulationConfig` com todas as informações da simulação.

### Formato do arquivo de entrada

```
Quadros Disponiveis;4
Tempo Clock;10
0;R
1;W
2;R
3;W
0;R
```

- Linha 1: número de frames disponíveis na memória física
- Linha 2: intervalo de clock em ms (usado para reset do bit R)
- Linhas seguintes: cada linha é um acesso `[ID da página];[R ou W]`
  - `R` = leitura (seta bit de referência)
  - `W` = escrita (seta bit de referência + bit de modificação)

### Classes que você vai usar

**`SimulationConfig`** — o objeto que você deve retornar:
```java
// Construtor:
new SimulationConfig(int availableFrames, int clockIntervalMs, List<MemoryAccess> accesses)

// Getters disponíveis:
config.getAvailableFrames()   // int
config.getClockIntervalMs()   // int
config.getAccesses()          // List<MemoryAccess>
```

**`MemoryAccess`** — representa cada linha de acesso:
```java
// Construtor:
new MemoryAccess(int pageId, MemoryAccess.AccessType type)

// AccessType é um enum:
MemoryAccess.AccessType.R   // leitura
MemoryAccess.AccessType.W   // escrita

// Getters disponíveis:
access.getPageId()   // int
access.getType()     // AccessType
access.isWrite()     // boolean
```

### O que implementar

```java
public static SimulationConfig parse(String filePath) throws IOException {
    List<String> lines = Files.readAllLines(Path.of(filePath));

    // 1. Parse linha 0: "Quadros Disponiveis;4"
    //    → separar por ";" e pegar o segundo elemento como int

    // 2. Parse linha 1: "Tempo Clock;10"
    //    → separar por ";" e pegar o segundo elemento como int

    // 3. Iterar pelas linhas restantes (índice 2 em diante): "0;R", "1;W", etc.
    //    → separar por ";"
    //    → primeiro elemento é o ID da página (int)
    //    → segundo elemento é o tipo: "R" ou "W"
    //    → criar um MemoryAccess para cada linha e adicionar na lista

    // 4. Retornar new SimulationConfig(availableFrames, clockIntervalMs, accesses)
}
```

### Tratamento de erros esperado

- Se o arquivo não for encontrado: `IOException` já é lançada por `Files.readAllLines`
- Se o formato estiver errado (ex: tipo diferente de R/W): lançar `IllegalArgumentException` com mensagem descritiva
- Linhas vazias no final do arquivo devem ser ignoradas (checar com `line.isBlank()`)

### Exemplo de saída esperada para o arquivo de exemplo

```
SimulationConfig{frames=4, clockMs=10, accesses=15}
```

---

## Como usar o opencode

1. Clone o repositório: `git clone https://github.com/Thumendes/com.puc-so-memory`
2. Abra a pasta no terminal e rode: `opencode`
3. Cole o seguinte prompt inicial:

```
Preciso implementar o método parse() na classe src/io/ReferenceFileParser.java.

Ele deve ler um arquivo .txt no seguinte formato:
- Linha 1: "Quadros Disponiveis;[int]"
- Linha 2: "Tempo Clock;[int]"
- Linhas seguintes: "[int];[R|W]"

E retornar um objeto SimulationConfig(availableFrames, clockIntervalMs, List<MemoryAccess>).

Leia os arquivos src/core/SimulationConfig.java e src/core/MemoryAccess.java primeiro para
entender as classes, depois implemente o método. Ignore linhas em branco. Lance
IllegalArgumentException se o tipo de acesso não for R nem W.
```

4. Após implementar, teste compilando:
```bash
javac -d bin $(find src -name "*.java")
java -cp bin App input/referencias.txt
```

---

## Critério de aceite

- [ ] O projeto compila sem erros após sua implementação
- [ ] Rodando com `input/referencias.txt`, a config é impressa corretamente no console
- [ ] Linhas em branco no final do arquivo não causam erro
- [ ] Um tipo de acesso inválido (ex: "X") lança `IllegalArgumentException`
