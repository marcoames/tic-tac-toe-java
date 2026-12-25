# Jogo da velha com rede neural

Projeto em Java que compara uma rede neural simples, otimizada por algoritmo genético, com adversários de jogo da velha.

## Requisitos

- Java 11 ou superior

## Compilar e testar

```sh
mkdir -p out
javac -d out *.java
java -cp out ProjectTests
```

Os testes são executáveis sem bibliotecas externas.

## Jogar

```sh
java -cp out PlayerXminimax
```

Para jogar contra a rede, gere primeiro um modelo e então execute:

```sh
java -cp out GeneticAlgorithm [semente] [tamanho-da-população] [gerações]
java -cp out PlayerXNeuralNetwork
```

Os argumentos do treinamento são opcionais. Os valores padrão são semente `42`, população `10` e `15000` gerações. O treinamento salva `best_chromosome.csv` e `best_scores.txt` no diretório atual. O jogador neural exige que `best_chromosome.csv` exista e tenha exatamente 180 pesos separados por vírgulas; arquivos ausentes ou inválidos geram um erro explícito, sem iniciar uma rede aleatória silenciosamente.

## Como a avaliação funciona

A rede e o adversário alternam entre X e O durante o treinamento, para que o modelo não dependa de sempre começar. Cada partida também usa uma das oito rotações/reflexões equivalentes do tabuleiro. A pontuação depende do resultado da partida (vitória `+100`, empate `0`, derrota `-100`); uma jogada inválida recebe `-150`.

As dificuldades EASY e MEDIUM incluem jogadas aleatórias; HARD usa Minimax com poda alfa-beta. A semente controla tanto a evolução quanto as partidas, permitindo repetir uma execução com os mesmos argumentos.
