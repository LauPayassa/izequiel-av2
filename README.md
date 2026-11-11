# Simulador de Algoritmos de Substituição de Páginas

Simulador em Java que compara o desempenho de quatro algoritmos de substituição de páginas da memória virtual, contando as **faltas de página** de cada um.

Algoritmos implementados: **FIFO**, **LRU**, **Relógio (Clock)** e **Ótimo**.

Inclui **interface gráfica (Swing)** com tabela passo a passo, gráfico de barras comparativo e gráfico de faltas × quadros.

## Requisitos

- JDK 11 ou superior (testado com JDK 21)
- Nenhuma biblioteca externa

## Estrutura

```
src/
├── Algoritmos.java    # os 4 algoritmos (um método por algoritmo) + leitura da entrada
├── SimuladorGUI.java  # interface gráfica Swing e gráficos
└── Main.java          # ponto de entrada (GUI ou console)
```

## Como compilar e executar

Dentro da pasta do projeto:

```bash
# compilar
mkdir out
javac -encoding UTF-8 -d out src/*.java

# interface gráfica
java -cp out Main

# modo console (pergunta a cadeia e o número de quadros)
java -cp out Main --cli

# modo console direto, sem perguntas: java -cp out Main --cli "<páginas>" <quadros>
java -cp out Main --cli "7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1" 3
```

> No Windows, se os acentos aparecerem errados no console, rode antes `chcp 65001`.

## Como usar a interface gráfica

1. Digite a **cadeia de páginas** (números inteiros ≥ 0, separados por espaço, vírgula ou ponto e vírgula).
2. Escolha o **número de quadros** (frames) da memória.
3. Clique em **Simular** (ou aperte Enter no campo de páginas). O botão **Gerar aleatória** cria uma cadeia de 20 páginas.

Abas:

| Aba | O que mostra |
|---|---|
| Comparativo | Faltas de página de cada método + gráfico de barras |
| FIFO / LRU / Relógio / Ótimo | Tabela passo a passo: quadros a cada referência (colunas vermelhas = falta de página) |
| Faltas × Quadros | Gráfico de linhas com as faltas de cada algoritmo variando o número de quadros |

O botão **Salvar aba como PNG** exporta a aba atual como imagem (útil para colocar os gráficos no relatório).

## Saída (modo console)

```
Método 1 - FIFO - 15 faltas de página
Método 2 - LRU - 12 faltas de página
Método 3 - Relógio - 14 faltas de página
Método 4 - Ótimo - 9 faltas de página
```

## Como cada algoritmo foi implementado

- **FIFO** – fila com a ordem de chegada das páginas; em uma falta sem quadro livre, sai a página do início da fila.
- **LRU** – guarda o instante do último uso de cada página nos quadros; sai a de menor instante.
- **Relógio** – lista circular com bit de referência (R) e ponteiro. Acerto liga R. Em falta, o ponteiro avança zerando os R = 1 (segunda chance) até achar um quadro com R = 0 ou vazio, que é substituído. A página recém-carregada entra com R = 1.
- **Ótimo** – olha a cadeia futura e sai a página cujo próximo uso é o mais distante (ou que nunca mais será usada). Serve como referência, pois não é implementável em um sistema real.

## Resultados de exemplo

Cadeia: `7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1` (20 referências)

| Quadros | FIFO | LRU | Relógio | Ótimo |
|:---:|:---:|:---:|:---:|:---:|
| 3 | 15 | 12 | 14 | 9 |
| 4 | 10 | 8 | 9 | 8 |

Cadeia clássica da anomalia de Belady: `1 2 3 4 1 2 5 1 2 3 4 5`

| Quadros | FIFO | LRU | Relógio | Ótimo |
|:---:|:---:|:---:|:---:|:---:|
| 3 | 9 | 10 | 9 | 7 |
| 4 | 10 | 8 | 10 | 6 |

Note que o FIFO e o Relógio **pioram** ao passar de 3 para 4 quadros nesta cadeia (anomalia de Belady), enquanto LRU e Ótimo melhoram.

## Gráficos

_Cole aqui os PNGs exportados pelo botão "Salvar aba como PNG"._
