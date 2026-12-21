# Jogo da Velha

Jogo da Velha em Java com interface gráfica (Swing). Jogue contra outra pessoa ou desafie o computador, que usa o algoritmo Minimax e nunca perde.

## Funcionalidades

- **Dois modos de jogo:** 2 jogadores ou contra a máquina
- **Nomes personalizados** para os jogadores
- **Computador imbatível:** usa o algoritmo Minimax, então o melhor resultado possível contra ele é o empate
- **Destaque da linha vencedora** no tabuleiro
- **Detecção de vitória e empate**
- **Reinício rápido** da partida e opção de jogar novamente
- **Estado do tabuleiro no console** a cada jogada, útil para depuração

## Requisitos

- [JDK 8](https://adoptium.net/) ou superior

Nenhuma biblioteca externa é necessária, apenas Swing, que já vem com o Java.

## Como executar

1. Clone o repositório:

   ```bash
   git clone https://github.com/HKonarski/jogoDaVelha.git
   cd jogoDaVelha
   ```

2. Compile e execute:

   ```bash
   javac Main.java
   java Main
   ```

## Como jogar

1. Escolha o modo: **2 jogadores** ou **Contra a Máquina**.
2. Informe os nomes dos jogadores (no modo contra a máquina, o segundo jogador é o Computador).
3. Clique em **Iniciar partida**.
4. O Jogador X começa. Clique em uma casa vazia para fazer sua jogada.
5. Vence quem completar uma linha, coluna ou diagonal. Se as 9 casas forem preenchidas sem vencedor, a partida termina em empate.
6. Use **Reiniciar partida** para limpar o tabuleiro durante o jogo ou **Jogar novamente** ao final.

## Como funciona a jogada do computador

O computador avalia todas as jogadas possíveis com o algoritmo **Minimax**:

- vitória do computador (O) vale pontos positivos;
- vitória do jogador (X) vale pontos negativos;
- empate vale zero;
- a profundidade da jogada entra no cálculo, então o computador prefere vencer mais rápido e perder mais devagar.

Como o jogo da velha tem poucas combinações, o cálculo é instantâneo.

## Estrutura

```
jogoDaVelha/
├── Main.java    # interface, regras do jogo e lógica do computador
└── README.md
```

## Autor

Feito por **Higor Konarski**.
