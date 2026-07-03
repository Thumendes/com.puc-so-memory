# Roteiro de Vídeo — Simulador de Memória Virtual (Remotion)

> **Como usar este documento:** entregue-o a uma IA geradora de vídeo com Remotion.
> Cada cena traz: (a) **Narração** (voz-off, texto exato a ser falado), (b) **Visual/Animação**
> (o que deve aparecer e como se move) e (c) **Duração sugerida**. O tom é didático,
> ritmo tranquilo, estética "tech" limpa (fundo escuro, tipografia mono para código,
> destaques em ciano/verde). Total estimado: **~4 min 30 s**.

---

## Diretrizes globais de estilo (para o gerador Remotion)

- **Paleta:** fundo `#0D1117` (grafite), texto `#E6EDF3`, destaque primário `#58A6FF` (azul),
  acerto/hit `#3FB950` (verde), falta/miss `#F85149` (vermelho), bit setado `#D29922` (âmbar).
- **Tipografia:** títulos em sans-serif bold (Inter/Manrope), código e tabelas em mono (JetBrains Mono).
- **Transições:** `spring()` suave entre cenas; elementos entram com fade + leve slide-up (20px).
- **Motif recorrente:** os "quadros de memória" são **4 retângulos arredondados** lado a lado.
  Cada quadro mostra: ID da página (grande), e dois pontinhos R e M (acesos = âmbar, apagados = cinza).
- **Page Fault:** quando ocorre, o contador no topo direito incrementa com um "pulse" vermelho.
  **Hit:** flash verde curto no quadro correspondente.
- **Legenda persistente:** um HUD no rodapé mostrando `Acesso atual: [página][R/W]` e `Faltas: N`.

---

## CENA 1 — Abertura (0:00 – 0:18)

**Visual/Animação:**
- Tela preta. Surge, letra a letra (efeito typewriter), o título:
  **"Simulador de Memória Virtual"**.
- Subtítulo aparece com fade: *"Substituição de Páginas · PUC Minas · Sistemas Operacionais 2026/1"*.
- Ao fundo, partículas sutis representando "páginas" flutuando e sumindo.
- Os nomes dos integrantes deslizam na base: Arthur, Henrique, Lucas, Vinicius, Pedro.

**Narração:**
> "Todo sistema operacional finge ter mais memória do que realmente tem. Esse truque se chama
> memória virtual — e o seu segredo está em decidir, quando a memória enche, qual página jogar fora.
> Neste vídeo, construímos um simulador que compara três estratégias para tomar essa decisão."

**Duração:** 18 s

---

## CENA 2 — O problema: o que é um Page Fault (0:18 – 0:52)

**Visual/Animação:**
- No centro, os **4 quadros de memória** vazios (contorno tracejado).
- À esquerda, uma "fila" vertical de acessos chegando: `0, 1, 2, 3, 4...` descendo como uma esteira.
- Anima os 4 primeiros acessos preenchendo os quadros um a um — cada um dispara um **flash vermelho**
  (são faltas — "cold miss") e o contador "Faltas" sobe: 1, 2, 3, 4.
- Chega o acesso à página `0` de novo → o quadro 0 pisca **verde** (HIT), contador não sobe.
- Chega a página `4`, mas os 4 quadros estão cheios: aparece um grande ponto de interrogação
  sobre os quadros e o texto **"Quem sai?"** pulsando.

**Narração:**
> "A memória física tem um número limitado de quadros. Cada vez que o programa acessa uma página
> que não está lá, acontece uma falta de página — um page fault — e ela precisa ser carregada do disco,
> o que é lento. Enquanto há espaço livre, é fácil. O problema começa quando a memória enche
> e uma nova página precisa entrar: alguém tem que sair. A pergunta é: quem?"

**Duração:** 34 s

---

## CENA 3 — Os bits R e M (0:52 – 1:22)

**Visual/Animação:**
- Zoom em um único quadro de memória, ampliado. Ao lado dele, dois "LEDs" rotulados **R** e **M**.
- Anima um acesso de **leitura (R)**: o LED **R** acende em âmbar. Legenda: *"Todo acesso liga o bit R"*.
- Anima um acesso de **escrita (W)**: os LEDs **R** e **M** acendem. Legenda: *"Escrita também liga o bit M (página 'suja')"*.
- Aparece um relógio ⏰ ("clock") que, ao "tique", **apaga todos os bits R** de uma vez
  (todos os LEDs R piscam e apagam). Legenda: *"Periodicamente, o clock zera os bits R"*.

**Narração:**
> "Para decidir com inteligência, cada página guarda dois bits. O bit R, de referência, liga sempre
> que a página é acessada. O bit M, de modificação, liga só quando a página é escrita — indicando
> que ela está 'suja' e custaria uma gravação em disco para ser descartada. E, de tempos em tempos,
> um relógio do sistema zera os bits R, para o simulador saber quais páginas foram usadas recentemente
> e quais 'esfriaram'. Esses dois bits são a matéria-prima dos algoritmos."

**Duração:** 30 s

---

## CENA 4 — Algoritmo 1: Segunda Chance (1:22 – 2:05)

**Visual/Animação:**
- Título de canto: **"1 · Segunda Chance"** (badge azul).
- Os 4 quadros viram uma **fila horizontal** com uma seta circular (indicando fila FIFO/circular).
- Cenário: fila cheia `[0 R=1] [1 R=0] [2 R=1] [3 R=0]`, chega falta para `5`.
- Um "ponteiro" (triângulo) aponta para o quadro 0:
  - Quadro 0 tem R=1 → anima **zerando o R** (LED âmbar→cinza) e **deslizando o quadro para o fim da fila**.
  - Ponteiro avança para o quadro 1: R=0 → quadro 1 fica **vermelho e é substituído por 5**.
- Resultado reorganizado com destaque em `5`.

**Narração:**
> "O primeiro algoritmo é o Segunda Chance, uma versão esperta do FIFO — o clássico 'primeiro a entrar,
> primeiro a sair'. Ele percorre as páginas por ordem de chegada. Mas antes de descartar a mais antiga,
> ele checa o bit R. Se o bit está ligado, a página ganha uma segunda chance: o bit é zerado e ela vai
> para o fim da fila. Só quando encontra uma página com o bit R desligado é que a substituição acontece.
> Assim, páginas usadas recentemente são poupadas."

**Legenda técnica (canto inferior, aparece por 3 s):**
`src/algorithms/SecondChanceAlgorithm.java — LinkedHashMap mantém a ordem da fila`

**Duração:** 43 s

---

## CENA 5 — Algoritmo 2: NRU (2:05 – 2:50)

**Visual/Animação:**
- Título de canto: **"2 · NRU — Not Recently Used"** (badge azul).
- Aparece uma **grade 2x2 de "classes"**, rotuladas:
  - Classe 0 `(R=0, M=0)` — verde (melhor de remover)
  - Classe 1 `(R=0, M=1)`
  - Classe 2 `(R=1, M=0)`
  - Classe 3 `(R=1, M=1)` — vermelho (pior de remover)
- As 4 páginas atuais "voam" para dentro da caixa da sua classe conforme seus bits.
- Um holofote varre da Classe 0 para cima e **para na primeira classe não vazia**; dentro dela,
  um efeito de "dado rolando" 🎲 sorteia **aleatoriamente** uma página → ela pisca vermelho e é removida.

**Narração:**
> "O segundo algoritmo é o NRU, 'Not Recently Used'. Ele olha a combinação dos bits R e M e organiza
> as páginas em quatro classes de prioridade. A classe zero — não referenciada e não modificada — é a
> candidata ideal para sair, porque nem foi usada recentemente nem precisa ser gravada no disco.
> O NRU procura da classe mais baixa para a mais alta e, dentro da primeira classe que encontrar,
> escolhe uma página aleatoriamente. Para nossos resultados serem reproduzíveis, fixamos a semente
> desse sorteio."

**Legenda técnica:** `src/algorithms/NRUAlgorithm.java — page.getNRUClass() calcula a classe; Random com semente fixa`

**Duração:** 45 s

---

## CENA 6 — Algoritmo 3: MY / LFU-Clean (o nosso!) (2:50 – 3:45)

**Visual/Animação:**
- Título de canto com brilho especial: **"3 · MY — LFU-Clean"** + selo *"Nosso algoritmo"*.
- Cada quadro de memória ganha um **contador de frequência** (número em círculo, canto superior).
- Cenário-chave (o que separa nosso algoritmo): uma página **"quente" 0** com contador alto (ex: 6)
  ao lado de páginas "frias" 1, 2, 3 com contador 1.
- Chega uma falta. Anima os **4 critérios de desempate** como um fluxograma vertical que "acende" passo a passo:
  1. **Menor contagem** → destaca as frias (contador 1), descarta a quente 0 da disputa.
  2. **Empate → prefere limpa (M=0)** → entre as frias, uma está suja (M=1), afasta ela.
  3. **Empate → prefere R=0**.
  4. **Empate → mais antiga**.
- A página escolhida pisca vermelho e sai; a **quente 0 permanece** com um "escudo" 🛡️ ao redor.
- Corte para uma comparação lado a lado rápida: em uma varredura de páginas frias, "Segunda Chance/NRU"
  expulsam a página 0 (mostra ela saindo), enquanto "LFU-Clean" a mantém (escudo). Quando 0 é acessada
  de novo: os outros dois piscam **vermelho (falta)**, o nosso pisca **verde (hit)**.

**Narração:**
> "O terceiro algoritmo é o nosso — nós o chamamos de LFU-Clean. A ideia central é combinar duas coisas:
> a frequência de acesso e o custo de descarte. Ele conta quantas vezes cada página foi usada. Na hora de
> remover, escolhe primeiro a página menos acessada. Em caso de empate, prefere descartar uma página limpa,
> para evitar o custo de gravar no disco; depois, uma não referenciada; e por fim, a mais antiga.
> O efeito é poderoso: quando existe uma página muito usada e várias páginas passageiras, o LFU-Clean
> protege a página quente com um escudo, enquanto algoritmos baseados só em tempo acabam expulsando-a
> e pagando faltas caras quando ela volta a ser acessada."

**Legenda técnica:** `src/algorithms/MyAlgorithm.java — accessCount rastreia frequência; isBetterVictim() aplica os 4 critérios`

**Duração:** 55 s

---

## CENA 7 — O relatório / comparação final (3:45 – 4:18)

**Visual/Animação:**
- Split screen com dois "cartões" de resultado.
- **Cartão 1 — "Cenário uniforme (referencias.txt)"**: três barras animadas subindo até **9 faltas**,
  todas empatadas. Legenda: *"Carga curta e uniforme → empate técnico"*.
- **Cartão 2 — "Cenário desbalanceado (demo.txt)"**: três barras — Segunda Chance **15**, NRU **15**,
  e **MY 12** (barra verde, mais baixa, com uma coroa 👑). Um selo *"Melhor desempenho"* pousa sobre o MY.
- Números contam de 0 até o valor final (efeito count-up).

**Narração:**
> "Rodamos os três com a mesma cadeia de acessos. Em uma carga curta e uniforme, os três empatam:
> nenhuma estratégia leva vantagem. Mas em uma carga com poucas páginas muito acessadas e muitas
> passageiras, o nosso LFU-Clean vence, reduzindo as faltas de quinze para doze. A lição é clara:
> não existe um algoritmo universalmente melhor — o desempenho depende do padrão de acessos."

**Duração:** 33 s

---

## CENA 8 — Encerramento (4:18 – 4:32)

**Visual/Animação:**
- Os 4 quadros de memória se juntam e formam o logo/título novamente.
- Texto final: **"Não existe bala de prata. Existe o algoritmo certo para cada carga."**
- Créditos dos integrantes sobem suavemente. Fade to black.

**Narração:**
> "Do parser que lê os acessos até o relatório que compara as estratégias, cada peça do simulador
> nos ajudou a enxergar uma verdade dos sistemas operacionais: gerenciar memória é, no fundo,
> a arte de escolher bem o que esquecer. Obrigado."

**Duração:** 14 s

---

## Anexo — Dados exatos para animar (não improvisar números)

**Cenário 1 — `input/referencias.txt`** (4 quadros, 15 acessos):
| Algoritmo | Faltas | Taxa |
|-----------|--------|------|
| Segunda Chance | 9 | 60,00% |
| NRU | 9 | 60,00% |
| MY (LFU-Clean) | 9 | 60,00% |

**Cenário 2 — `input/demo.txt`** (4 quadros, 22 acessos):
| Algoritmo | Faltas | Taxa |
|-----------|--------|------|
| Segunda Chance | 15 | 68,18% |
| NRU | 15 | 68,18% |
| **MY (LFU-Clean)** | **12** | **54,55%** |

**Cadeia de demo.txt (para animar o "escudo" na página 0):**
`0 0 0 0 0 0 1 2 3(W) 4 5 0 1 2 6 0 7(W) 3 0 8 1 0` — note a página 0 sendo reacessada
repetidamente após varreduras de páginas frias.
