# Roteiro de Perguntas & Respostas — Defesa do Trabalho

> Documento de preparação para a arguição do professor. As respostas apontam
> **arquivo e linha** sempre que houver código envolvido. Referências de linha
> conferidas na versão atual do repositório.

**Mapa rápido dos arquivos:**
```
src/App.java                           # Orquestra a simulação (ponto de entrada)
src/core/Page.java                     # Página + bits R/M + classe NRU
src/core/MemoryAccess.java             # Um acesso (id + tipo R/W)
src/core/SimulationConfig.java         # Config lida do arquivo
src/core/PageReplacementAlgorithm.java # Interface comum dos 3 algoritmos
src/algorithms/SecondChanceAlgorithm.java  # Segunda Chance (Lucas)
src/algorithms/NRUAlgorithm.java           # NRU (Vinicius)
src/algorithms/MyAlgorithm.java            # MY / LFU-Clean (Pedro)
src/io/ReferenceFileParser.java        # Parser do referencias.txt (Henrique)
src/metrics/SimulationResult.java      # Resultado de uma execução
src/metrics/ReportPrinter.java         # Impressão do relatório
```

---

# PARTE 1 — Sobre o nosso algoritmo próprio (MY / LFU-Clean)

### P1.1 — Como o algoritmo de vocês se chama e qual a ideia central?
**R:** Chamamos de **LFU-Clean** (`getName()` retorna `"MY (LFU-Clean)"` em
`src/algorithms/MyAlgorithm.java:136`). A ideia central combina **frequência de
uso** com **custo de descarte**: remove primeiro a página menos acessada e, em
empates, prefere descartar páginas "limpas" (M=0) para evitar gravação em disco.
A intuição está documentada no Javadoc da classe (`MyAlgorithm.java:10-33`).

### P1.2 — Qual estrutura de dados guarda a frequência? Por que um HashMap separado?
**R:** Um `Map<Integer,Integer> accessCount` (declarado em `MyAlgorithm.java:39`,
inicializado em `:46`). Escolhemos um mapa separado dos frames porque a contagem
é uma métrica *auxiliar* do algoritmo, não um atributo intrínseco da página — a
classe `Page` (compartilhada pelos três algoritmos) não deve carregar estado
específico de um algoritmo. Chave = ID da página, valor = nº de acessos.

### P1.3 — Mostre exatamente onde a frequência é incrementada.
**R:** Em dois lugares de `MyAlgorithm.java`:
- No **hit**: `accessCount.merge(pageId, 1, Integer::sum)` — `:64`. O `merge`
  incrementa se já existe, ou cria com 1 se for a primeira vez.
- Na **inserção após falta**: `accessCount.put(pageId, 1)` — `:84` (a página nova
  entra com contagem 1).

### P1.4 — Quais são exatamente os critérios de escolha da vítima e em que ordem?
**R:** Quatro critérios, aplicados em ordem no método `isBetterVictim()`
(`MyAlgorithm.java:116-133`):
1. **Menor contagem de acessos** (`:118-120`) — a menos usada sai primeiro.
2. **Empate → página limpa M=0** (`:122-124`) — evita custo de I/O de escrita.
3. **Empate → página não referenciada R=0** (`:126-128`).
4. **Empate → mais antiga**, menor `loadTime` (`:131`) — desempate estilo FIFO.

### P1.5 — Por que preferir a página *limpa* no desempate? Que diferença isso faz na prática?
**R:** Uma página modificada (M=1) está "suja": descartá-la exige **gravar de
volta no disco** antes de reutilizar o quadro — uma operação de I/O cara. Uma
página limpa pode ser simplesmente sobrescrita. Então, entre duas páginas
igualmente pouco usadas, descartar a limpa reduz o custo total de I/O. Esse é o
"-Clean" do nome. Código: `MyAlgorithm.java:122-124`.

### P1.6 — Em que tipo de carga (workload) o LFU-Clean se destaca? Provem.
**R:** Cargas com **frequência desbalanceada** — poucas páginas "quentes" muito
acessadas e muitas "frias" passageiras. Provamos com `input/demo.txt`: nesse
cenário o LFU-Clean faz **12 faltas** contra **15** de Segunda Chance e NRU
(tabela no `README.md`, seção "Relatório Comparativo", Cenário 2). Ele mantém a
página quente (0) na memória enquanto as varreduras de páginas frias acontecem.

### P1.7 — E em que caso ele NÃO ajuda / pode empatar ou perder?
**R:** Em cargas **uniformes ou curtas**, onde nenhuma página se destaca em
frequência — foi o que ocorreu com o `input/referencias.txt`: os três empataram
em 9 faltas. Além disso, LFU puro sofre do problema clássico de **poluição por
cache**: uma página que foi muito acessada no passado distante mantém contagem
alta e pode "travar" um quadro mesmo sem ser mais usada, porque nunca zeramos a
contagem. É uma limitação consciente (ver P1.10).

### P1.8 — Qual a complexidade da escolha da vítima?
**R:** **O(n)** por falta, onde n = número de quadros. O `selectVictim()`
(`MyAlgorithm.java:94-113`) faz uma única varredura linear sobre `frames.values()`
mantendo a melhor vítima até então. Como n é o número de quadros físicos
(tipicamente pequeno, ex. 4), o custo é baixo. Não usamos estrutura ordenada
(heap) porque n é pequeno e a varredura linear é mais simples e sem overhead.

### P1.9 — O `isBetterVictim` recebe `candidateCount` e `currentCount` — por que passar a contagem por parâmetro em vez de recalcular?
**R:** Para evitar buscas repetidas no `accessCount`. No `selectVictim`
(`MyAlgorithm.java:100`) já lemos `candidateCount` uma vez com `getOrDefault`, e
guardamos o `victimCount` do melhor candidato atual (`:104`, `:107`). Passá-los
prontos ao `isBetterVictim` (`:116`) evita um novo `get` no mapa a cada
comparação — é uma micro-otimização e deixa o comparador puro (sem depender do
estado do mapa).

### P1.10 — O LFU clássico "envelhece" as contagens. Vocês fazem isso? Por quê?
**R:** Não — mantemos contagem cumulativa simples (decisão consciente). O
enunciado trabalha com cadeias de acessos curtas, e o objetivo era demonstrar o
ganho da política de frequência + custo de descarte de forma clara. Um
refinamento natural seria aplicar *aging* (dividir as contagens periodicamente,
possivelmente reaproveitando o "Tempo Clock" que já lemos no config). Sabemos
onde encaixaria: no mesmo ponto do reset periódico que o NRU usa
(`NRUAlgorithm.java:69`). Ficou como trabalho futuro.

### P1.11 — Por que a página nova entra com R=1?
**R:** Porque o próprio acesso que causou a falta é uma referência à página —
então ela acabou de ser usada. Setamos em `MyAlgorithm.java:79` (e M=1 também se
o acesso for escrita, `:80-82`). Isso é consistente com os outros dois algoritmos.

### P1.12 — Se duas páginas empatam em TODOS os quatro critérios, o que acontece?
**R:** Não há empate total possível entre páginas distintas no critério 4, porque
`loadTime` (`Page.java:22`) é o instante de carga — e como o `clock` é único e
crescente por acesso (`App.java:59`), duas páginas nunca têm o mesmo `loadTime`.
Logo o desempate por antiguidade sempre resolve de forma determinística.

---

# PARTE 2 — Como resolvemos os problemas via código (onde está cada coisa)

### P2.1 — Qual é o ponto de entrada e o fluxo geral da simulação?
**R:** `src/App.java`. O fluxo é:
1. Lê o caminho do arquivo dos argumentos (`App.java:25`).
2. Faz o parsing → `SimulationConfig` (`:33`).
3. Instancia os três algoritmos numa lista (`:43-47`).
4. Para cada algoritmo: `reset()` (`:54`), depois roda toda a cadeia de acessos
   chamando `access()` e incrementando o clock (`:57-60`).
5. Coleta o resultado em `SimulationResult` (`:62`) e imprime com `ReportPrinter`.

### P2.2 — Como garantem que os três algoritmos são comparados de forma justa?
**R:** Todos recebem **exatamente a mesma cadeia de acessos** e o **mesmo número
de quadros**, vindos do mesmo `SimulationConfig`. O laço em `App.java:52-66`
percorre a lista de algoritmos aplicando a mesma `List<MemoryAccess>` (`:56`) a
cada um, com o clock reiniciando do zero para cada um (`:55`, `reset()` em `:54`).

### P2.3 — Como o arquivo de entrada é lido e transformado em objetos?
**R:** `src/io/ReferenceFileParser.java`, método `parse()`. Lê todas as linhas
(`:38`), e para cada linha não vazia (`:46`) faz `split(";")` (`:48`):
- linha índice 0 → nº de quadros (`:53-54`)
- linha índice 1 → tempo de clock (`:55-56`)
- demais → um `MemoryAccess` com id e tipo (`:57-70`)
Retorna um `SimulationConfig` (`:73`).

### P2.4 — Onde os bits R e M são realmente ligados? Mostre.
**R:** Nos setters da classe `Page`: `setReferenceBit` (`Page.java:41-43`) e
`setModifiedBit` (`Page.java:49-51`). Cada algoritmo os chama no acesso. Ex. no
LFU-Clean: hit liga R em `MyAlgorithm.java:59` e M em `:61`; miss liga em `:79-81`.
A regra "escrita liga M" é decidida por `access.isWrite()` (`MemoryAccess.java`,
método `isWrite()`), consultado em cada algoritmo.

### P2.5 — Como a página "sabe" a qual classe NRU pertence?
**R:** Método `getNRUClass()` em `Page.java:68-72`: calcula `r*2 + m`, produzindo
0 (R=0,M=0) até 3 (R=1,M=1). O NRU usa isso para agrupar em
`NRUAlgorithm.java:123`.

### P2.6 — Como o Segunda Chance simula uma fila circular sem uma classe de fila?
**R:** Usa um `LinkedHashMap` (`SecondChanceAlgorithm.java:36`), que preserva a
ordem de inserção. A "frente da fila" é o primeiro do iterador
(`:83 frames.entrySet().iterator().next()`). Para dar a segunda chance, remove e
reinsere no fim: `frames.remove(victimId)` seguido de `frames.put(victimId, victim)`
(`:89-90`) — reinserir joga a entrada para o final da ordem. Substituir é só
remover (`:92`).

### P2.7 — Onde está o loop que dá a "segunda chance"?
**R:** `SecondChanceAlgorithm.java:82-95` (`while (true)`): pega a página mais
antiga; se R=1, zera R e move para o fim (`:87-90`); se R=0, remove e sai do loop
(`:91-94`).

### P2.8 — Como o NRU faz o reset periódico dos bits R?
**R:** `NRUAlgorithm.java:69-73`: no início de cada `access`, se
`clock > 0 && clock % clockInterval == 0`, percorre todos os frames zerando o bit
R (`:71`). O `clock` vem do `App.java:59` e o `clockInterval` do config.

### P2.9 — Como contam e reportam os page faults?
**R:** Cada algoritmo tem um `pageFaultCount` incrementado a cada miss (ex.
`MyAlgorithm.java:69`, `NRUAlgorithm.java:88`, `SecondChanceAlgorithm.java:70`) e
exposto por `getPageFaultCount()` (contrato em
`PageReplacementAlgorithm.java`). Os incrementos ficam em `MyAlgorithm.java:69`,
`NRUAlgorithm.java:88` e `SecondChanceAlgorithm.java:70`. O `App` empacota em `SimulationResult`
(`App.java:62-66`), que calcula a taxa (`SimulationResult.java`, método
`getPageFaultRate()`), e o `ReportPrinter` imprime a tabela e o vencedor
(`ReportPrinter.java:12-32`).

### P2.10 — O que acontece se o arquivo tiver um tipo de acesso inválido, tipo "X"?
**R:** O parser lança `IllegalArgumentException` com a linha e o valor
(`ReferenceFileParser.java:61-63`). No `App`, isso é capturado no `try/catch`
em torno do parse (`App.java:32-38`), que imprime o erro e encerra com
`System.exit(1)`.

### P2.11 — E linhas em branco no arquivo?
**R:** São ignoradas: `if (line.isBlank()) continue;` em
`ReferenceFileParser.java:46`. (Limitação honesta: como as duas primeiras linhas
de config são identificadas pelo índice absoluto `i`, uma linha em branco *antes*
do cabeçalho desalinha o parsing. Nas nossas entradas isso não ocorre; seria um
ponto de robustez a melhorar.)

### P2.12 — Por que existe uma interface `PageReplacementAlgorithm`?
**R:** Para **polimorfismo**: o `App` trata os três algoritmos de forma idêntica,
guardando-os numa `List<PageReplacementAlgorithm>` (`App.java:43`) e chamando os
mesmos métodos (`access`, `reset`, `getPageFaultCount`, `getName`) sem saber qual
implementação concreta é. Adicionar um quarto algoritmo não exige mudar o `App`.
Contrato em `src/core/PageReplacementAlgorithm.java`.

### P2.13 — Como compilo e rodo o projeto? Precisa de Maven?
**R:** Não precisa de Maven (removemos o scaffold Maven). Estrutura padrão do
plugin Java, fontes em `src/`:
```bash
javac -d bin $(find src -name "*.java")
java -cp bin App input/referencias.txt
```
Também roda direto pelo botão ▶ no editor. Documentado no `README.md`, seção
"Compilação e Execução".

---

# PARTE 3 — Tomadas de decisão e detalhes finos dos algoritmos

### P3.1 — Por que o NRU usa `HashMap` mas o Segunda Chance usa `LinkedHashMap`?
**R:** Porque a **ordem importa** para o Segunda Chance (é uma fila FIFO), então
precisamos de `LinkedHashMap` que preserva ordem de inserção
(`SecondChanceAlgorithm.java:36`). Já o NRU **não depende de ordem** — ele
classifica por bits e sorteia dentro da classe — então um `HashMap` comum basta
(`NRUAlgorithm.java`, campo `frames`). Usar a estrutura mais simples que atende
ao requisito foi uma decisão deliberada.

### P3.2 — O NRU "escolhe aleatoriamente" — como os resultados são reproduzíveis?
**R:** Fixamos a semente do gerador aleatório. Constante `RANDOM_SEED = 42`
(`NRUAlgorithm.java:40`), usada no construtor (`:46`) e reaplicada no `reset()`
(`:153`, `random.setSeed(RANDOM_SEED)`). Assim, toda execução produz o mesmo
resultado — essencial para um relatório comparativo confiável. Sem isso, o número
de faltas do NRU poderia variar de run para run.

### P3.3 — Por que zerar a semente também no `reset()` e não só no construtor?
**R:** Porque `reset()` é chamado antes de cada execução (`App.java:54`) e a ideia
é que uma reexecução parta de estado idêntico. Reaplicar a semente
(`NRUAlgorithm.java:153`) garante determinismo mesmo se o mesmo objeto for
reutilizado várias vezes.

### P3.4 — No NRU, por que a condição de reset tem `clock > 0`?
**R:** Para não disparar um reset "inútil" no primeiro acesso (clock 0), quando a
memória ainda está vazia — `0 % qualquer == 0` seria verdadeiro. É uma guarda de
correção em `NRUAlgorithm.java:69`. Também protegemos com `clockInterval > 0`
para evitar divisão por zero caso o config traga clock 0.

### P3.5 — O "Tempo Clock" do arquivo está em ms, mas vocês usam como contagem de acessos. Por quê?
**R:** Decisão de modelagem consciente. O simulador não tem um relógio de parede
real; o "tempo" avança 1 unidade por acesso (`App.java:59`). Então interpretamos
o valor do "Tempo Clock" como **o intervalo, em número de acessos, entre resets
do bit R** — em `NRUAlgorithm.java:69` fazemos `clock % clockInterval`. É uma
abstração comum em simuladores didáticos: o "tick" do clock equivale a processar
N referências. O valor original em ms fica guardado em
`SimulationConfig.clockIntervalMs` caso queiramos outra interpretação.

### P3.6 — Por que a classe `Page` tem `getNRUClass()` se só o NRU usa?
**R:** Coesão: o cálculo da classe é uma propriedade derivada dos bits da própria
página, então faz sentido morar em `Page` (`Page.java:68-72`), não espalhado no
algoritmo. Mantém o `NRUAlgorithm` focado só na política de seleção. Se outro
algoritmo quisesse usar a mesma classificação, já está disponível.

### P3.7 — No Segunda Chance, o que garante que o `while(true)` sempre termina?
**R:** A cada iteração em que a página tem R=1, o bit é **zerado**
(`SecondChanceAlgorithm.java:88`). Como há um número finito de páginas, no pior
caso todas têm R=1 e são zeradas em uma passada; na próxima vez que a mais antiga
for inspecionada, ela terá R=0 e será removida (`:91-94`). Ou seja, após no máximo
`capacity` iterações extras, alguém com R=0 aparece. Não há laço infinito.

### P3.8 — Nos três algoritmos, a lógica de hit é praticamente igual. Isso não é duplicação?
**R:** Sim, há uma pequena repetição intencional (setar R, setar M se W, retornar
false) — ex. `MyAlgorithm.java:60-66`, `NRUAlgorithm.java:76-83`,
`SecondChanceAlgorithm.java:62-68`. Optamos por **manter cada algoritmo
autocontido e legível** em vez de extrair uma superclasse abstrata, porque cada
um tem particularidades no miss (contagem no MY, classes no NRU, fila no Segunda
Chance) e a herança traria acoplamento. Para um trabalho didático, clareza pesou
mais que DRY. Extrair um método `applyAccessBits(page, access)` numa classe base
seria o próximo passo de refactor.

### P3.9 — Por que o `selectVictim` do MY começa com `victimCount = Integer.MAX_VALUE`?
**R:** É o valor sentinela para "ainda não há vítima": qualquer contagem real será
menor, então o primeiro candidato sempre vira a vítima inicial. Combinado com o
`victimPage == null` (`MyAlgorithm.java:101`), garante que a primeira iteração
sempre elege alguém. Ver `:95-97`.

### P3.10 — E se `selectVictim` for chamado com a memória vazia?
**R:** No NRU há uma guarda explícita que lança `IllegalStateException`
(`NRUAlgorithm.java:135-136`) — é código defensivo, teoricamente inalcançável
porque só chamamos `selectVictim` quando `frames.size() >= capacity`
(`MyAlgorithm.java:72`, `NRUAlgorithm.java:91`). No MY, retornaria `-1` (sentinela
de `victimId`), mas nunca chega lá pela mesma guarda de capacidade.

### P3.11 — Por que remover a entrada do `accessCount` ao expulsar a página?
**R:** Para não "vazar" contagem: se a página voltar no futuro, ela deve recomeçar
do zero, não herdar a frequência da encarnação anterior (que seria uma poluição).
Fazemos `accessCount.remove(victimId)` junto com a remoção do frame
(`MyAlgorithm.java:74-75`).

### P3.12 — Como vocês validaram que os algoritmos estão corretos?
**R:** (a) Compilação limpa; (b) execução nos dois cenários com resultados
estáveis e determinísticos (rodamos o NRU múltiplas vezes → mesmo número de
faltas, graças à semente fixa); (c) o comportamento bate com a teoria — no
`demo.txt`, o LFU-Clean protege a página quente e vence, exatamente como previsto
para cargas de frequência desbalanceada. Os números estão no `README.md`.

### P3.13 — Por que criaram um segundo arquivo de entrada (`demo.txt`)?
**R:** Porque o `referencias.txt` oficial é curto e uniforme, e os três algoritmos
empatam nele — o que não demonstra as diferenças de política. O `input/demo.txt`
é um cenário de **frequência desbalanceada** projetado para separar os algoritmos
e evidenciar a vantagem do LFU-Clean. Ambos ficam documentados no relatório.

### P3.14 — Qual a divisão de trabalho no grupo?
**R:** Arthur — núcleo/arquitetura (`App`, `core/*`, `metrics/*`) e integração;
Henrique — parser (`io/ReferenceFileParser.java`); Lucas — Segunda Chance
(`algorithms/SecondChanceAlgorithm.java`); Vinicius — NRU
(`algorithms/NRUAlgorithm.java`); Pedro — algoritmo próprio LFU-Clean
(`algorithms/MyAlgorithm.java`). A autoria está anotada no Javadoc de cada arquivo.

### P3.15 — Se o professor pedir para adicionar um quarto algoritmo agora, o que muda?
**R:** Só três passos: (1) criar a classe implementando
`PageReplacementAlgorithm` em `src/algorithms/`; (2) adicioná-la à lista em
`App.java:43-47`; (3) recompilar. Nada mais — o laço de simulação, as métricas e
o relatório funcionam por polimorfismo, sem alteração.
