import java.io.IOException;
import java.nio.file.Path;

public class PlayerXNeuralNetwork {
    private final GameLogic game;

    public PlayerXNeuralNetwork() {
        this.game = new GameLogic();
    }

    public void playGame() throws IOException {
        double[] chromosome = ChromosomeIO.load(Path.of("best_chromosome.csv"));
        game.setNeuralNetwork(chromosome);
        while (game.checkWinner() == GameLogic.Result.IN_PROGRESS) {
            System.out.println("Tabuleiro atual:");
            game.printBoard();
            game.userMove();
            if (checkGameOver()) {
                break;
            }

            game.neuralNetworkMove();
            if (checkGameOver()) {
                break;
            }
        }
    }

    private boolean checkGameOver() {
        GameLogic.Result result = game.checkWinner();
        if (result != GameLogic.Result.IN_PROGRESS) {
            game.printBoard();
            System.out.println("Resultado: " + result);
            return true;
        }
        return false;
    }

    public static void main(String[] args) throws IOException {
        PlayerXNeuralNetwork game = new PlayerXNeuralNetwork();
        game.playGame();
    }
}
