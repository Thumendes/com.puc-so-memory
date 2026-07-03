# Simulador de Memória Virtual — PUC Minas SO 2026/1

Trabalho Prático 2 — Disciplina: Sistemas Operacionais  
Prof. João Pedro O. Batisteli

## Integrantes

- Arthur Mendes Pereira
- Henrique Caldeira
- Lucas Pós
- Vinicius Sena
- Pedro Soares

---

## Compilação e Execução

### Pré-requisitos
- Java 17+

O projeto usa a estrutura padrão do plugin de Java do VS Code / Cursor
(fontes em `src/`, sem Maven). Há duas formas de rodar:

### Opção 1 — Pelo editor (recomendado)
Abra o arquivo `src/App.java` e clique em **Run** (ou pressione o botão ▶
acima do método `main`). O plugin de Java compila e executa automaticamente.

> Por padrão a aplicação lê `input/referencias.txt`. Para usar outro arquivo,
> passe o caminho como argumento na configuração de execução.

### Opção 2 — Pela linha de comando
```bash
# Compila todos os fontes para a pasta bin/
javac -d bin $(find src -name "*.java")

# Executa (App está no pacote default)
java -cp bin App input/referencias.txt
```

Sem argumentos, o caminho padrão é `input/referencias.txt`:
```bash
java -cp bin App
```

---

## Formato do Arquivo de Entrada

```
Quadros Disponiveis;[Valor]
Tempo Clock;[Valor em ms]
[ID Pagina];[R ou W]
[ID Pagina];[R ou W]
...
```

Exemplo (`input/referencias.txt`):
```
Quadros Disponiveis;4
Tempo Clock;10
0;R
1;W
0;R
2;W
```

- `R` → leitura (seta bit de referência)
- `W` → escrita (seta bit de referência e bit de modificação)

---

## Algoritmos Implementados

### 1. Segunda Chance (Obrigatório)
Variação do FIFO com bit de referência. Ao precisar substituir, inspeciona o bit R:
- R=1: zera o bit, move a página para o fim da fila (dá uma segunda chance).
- R=0: substitui a página.

### 2. NRU — Not Recently Used (Algoritmo de Escolha)
Classifica as páginas em 4 classes baseadas nos bits R e M:
- Classe 0: R=0, M=0
- Classe 1: R=0, M=1
- Classe 2: R=1, M=0
- Classe 3: R=1, M=1

Substitui uma página aleatória da classe mais baixa não vazia. O bit R é zerado periodicamente a cada intervalo de clock.

### 3. Algoritmo MY — "LFU-Clean"

Algoritmo próprio do grupo. Combina a **frequência de acesso** de cada página
com o **custo de descartá-la** (páginas sujas custam uma escrita em disco).

**Intuição:** uma página muito acessada tende a ser acessada de novo
(localidade de frequência), então mantê-la evita faltas futuras. Entre páginas
igualmente pouco usadas, descartar a que está *limpa* evita o custo de I/O de
escrever a página modificada de volta no disco.

**Critério de escolha da vítima** (em ordem de prioridade, do mais ao menos importante):

1. **Menor contagem de acessos** — a página menos usada é a melhor candidata.
2. **Empate → página limpa (M=0)** tem prioridade sobre a suja (M=1): evita I/O.
3. **Empate → página não referenciada (R=0)** tem prioridade sobre a referenciada.
4. **Empate → página mais antiga** (menor `loadTime`), como o FIFO.

**Estruturas de dados:** um `HashMap<Integer, Page>` para os frames e um
`HashMap<Integer, Integer>` que mantém a contagem de acessos por página.
A seleção da vítima é uma varredura linear O(n) sobre os frames (n = nº de
quadros, tipicamente pequeno).

**Quando tem melhor desempenho:** workloads com **frequência desbalanceada** —
um núcleo pequeno de páginas "quentes" muito acessadas e uma cauda de páginas
"frias" acessadas poucas vezes. O LFU-Clean protege as quentes e descarta as
frias, superando algoritmos baseados apenas em recência (FIFO/Segunda Chance),
que acabam expulsando páginas quentes durante varreduras longas.

---

## Relatório Comparativo

Resultados obtidos executando os três algoritmos sobre a mesma cadeia de acessos.

### Cenário 1 — Arquivo oficial (`input/referencias.txt`)

4 quadros, 15 acessos, 6 páginas distintas (0–5).

| Algoritmo      | Page Faults | Total de Acessos | Taxa (%) |
|----------------|-------------|------------------|----------|
| Segunda Chance | 9           | 15               | 60,00    |
| NRU            | 9           | 15               | 60,00    |
| MY (LFU-Clean) | 9           | 15               | 60,00    |

Neste cenário curto os três algoritmos **empatam**. A cadeia é pequena e as
páginas são acessadas de forma relativamente uniforme, então as diferentes
políticas de substituição escolhem vítimas equivalentes em termos de resultado.

### Cenário 2 — Frequência desbalanceada (`input/demo.txt`)

4 quadros, 22 acessos, 9 páginas distintas (0–8), com a página 0 "quente"
(acessada repetidamente) e várias páginas "frias" em varredura.

| Algoritmo      | Page Faults | Total de Acessos | Taxa (%) |
|----------------|-------------|------------------|----------|
| Segunda Chance | 15          | 22               | 68,18    |
| NRU            | 15          | 22               | 68,18    |
| **MY (LFU-Clean)** | **12**  | 22               | **54,55** |

Aqui o **MY vence**: por rastrear a frequência de acesso, ele mantém a página
quente (0) na memória durante as varreduras de páginas frias, enquanto Segunda
Chance e NRU — baseados apenas em recência/bit R — acabam expulsando a página
quente e pagam faltas extras quando ela é acessada novamente.

**Conclusão:** não existe um algoritmo universalmente melhor — o desempenho
depende do padrão de acessos. Em cargas uniformes os três se equivalem; em
cargas com localidade de *frequência* (poucas páginas muito usadas), o LFU-Clean
leva vantagem sobre as políticas puramente baseadas em recência.

> Observação: o NRU usa uma escolha aleatória dentro da classe mais baixa. Para
> tornar o relatório reprodutível, o gerador aleatório usa uma semente fixa.

---

## Estrutura do Projeto

```
com.puc-so-memory/
├── input/
│   ├── referencias.txt              # Cenário oficial (enunciado)
│   └── demo.txt                     # Cenário de frequência desbalanceada (comparativo)
├── src/
│   ├── App.java                     # Ponto de entrada (pacote default)
│   ├── core/
│   │   ├── Page.java                # Estrutura de uma página
│   │   ├── MemoryAccess.java        # Representa um acesso à memória
│   │   ├── SimulationConfig.java    # Configuração da simulação
│   │   └── PageReplacementAlgorithm.java # Interface comum dos algoritmos
│   ├── algorithms/
│   │   ├── SecondChanceAlgorithm.java # Algoritmo Segunda Chance (Lucas)
│   │   ├── NRUAlgorithm.java          # Algoritmo NRU (Vinicius)
│   │   └── MyAlgorithm.java           # Algoritmo MY (Pedro)
│   ├── io/
│   │   └── ReferenceFileParser.java   # Parser do arquivo de entrada (Henrique)
│   └── metrics/
│       ├── SimulationResult.java      # Resultado de uma execução
│       └── ReportPrinter.java         # Impressão do relatório comparativo
└── README.md
```
