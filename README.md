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

### 3. Algoritmo MY
> TODO (Pedro): preencher esta seção com a intuição, mecânica de funcionamento e complexidade arquitetural do algoritmo proposto.

---

## Relatório Comparativo

> TODO (Pedro): após rodar a simulação com o arquivo de entrada, preencher esta seção com os resultados obtidos (total de Page Faults de cada algoritmo e análise comparativa).

| Algoritmo      | Page Faults | Total de Acessos | Taxa (%) |
|----------------|-------------|------------------|----------|
| Segunda Chance | -           | -                | -        |
| NRU            | -           | -                | -        |
| MY             | -           | -                | -        |

---

## Estrutura do Projeto

```
com.puc-so-memory/
├── input/
│   └── referencias.txt              # Arquivo de entrada de exemplo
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
