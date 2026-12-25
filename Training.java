import java.util.Random;

public class Training {
    private final Random random;

    public Training() {
        this(new Random());
    }

    public Training(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("O gerador aleatório não pode ser nulo.");
        }
        this.random = random;
    }

    public int playGame(double[] chromosome, Difficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("A dificuldade não pode ser nula.");
        }
        GameLogic game = new GameLogic(random);
        game.setNeuralNetwork(chromosome);
        int symmetry = random.nextInt(8);
        int neuralPlayer = random.nextBoolean() ? GameLogic.X : GameLogic.O;
        int opponent = neuralPlayer == GameLogic.X ? GameLogic.O : GameLogic.X;

        if (neuralPlayer == GameLogic.O) {
            game.computerMove(difficulty, GameLogic.X);
            GameLogic.Result result = game.checkWinner();
            if (result != GameLogic.Result.IN_PROGRESS) {
                return score(result, neuralPlayer);
            }
        }

        while (true) {
            if (game.neuralNetworkMove(symmetry, neuralPlayer) == -1) {
                return -150;
            }
            GameLogic.Result result = game.checkWinner();
            if (result != GameLogic.Result.IN_PROGRESS) {
                return score(result, neuralPlayer);
            }

            game.computerMove(difficulty, opponent);
            result = game.checkWinner();
            if (result != GameLogic.Result.IN_PROGRESS) {
                return score(result, neuralPlayer);
            }
        }
    }

    private int score(GameLogic.Result result, int neuralPlayer) {
        switch (result) {
            case X_WINS:
                return neuralPlayer == GameLogic.X ? 100 : -100;
            case O_WINS:
                return neuralPlayer == GameLogic.O ? 100 : -100;
            case DRAW:
                return 0;
            case IN_PROGRESS:
            default:
                throw new IllegalArgumentException("Não é possível pontuar uma partida em andamento.");
        }
    }
}
