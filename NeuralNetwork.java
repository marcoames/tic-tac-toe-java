import java.util.Arrays;
import java.util.Random;

public class NeuralNetwork {
    public static final int CHROMOSOME_LENGTH = 180;
    private static final int BOARD_SIZE = 9;

    private final double[][] weights1 = new double[BOARD_SIZE][BOARD_SIZE];
    private final double[] bias1 = new double[BOARD_SIZE];
    private final double[][] weights2 = new double[BOARD_SIZE][BOARD_SIZE];
    private final double[] bias2 = new double[BOARD_SIZE];

    public NeuralNetwork(double[] weights) {
        this(weights, new Random());
    }

    public NeuralNetwork(double[] weights, Random random) {
        if (weights == null) {
            if (random == null) {
                throw new IllegalArgumentException("O gerador aleatório não pode ser nulo.");
            }
            initializeRandomWeights(random);
        } else {
            setWeightsFromChromosome(weights);
        }
    }

    private void initializeRandomWeights(Random random) {
        for (int i = 0; i < BOARD_SIZE; i++) {
            bias1[i] = random.nextDouble() * 2 - 1;
            bias2[i] = random.nextDouble() * 2 - 1;
            for (int j = 0; j < BOARD_SIZE; j++) {
                weights1[i][j] = random.nextDouble() * 2 - 1;
                weights2[i][j] = random.nextDouble() * 2 - 1;
            }
        }
    }

    public final void setWeightsFromChromosome(double[] weights) {
        if (weights == null || weights.length != CHROMOSOME_LENGTH) {
            throw new IllegalArgumentException(
                    "Esperados " + CHROMOSOME_LENGTH + " pesos, recebidos "
                            + (weights == null ? "null" : weights.length) + ".");
        }
        for (double weight : weights) {
            if (!Double.isFinite(weight)) {
                throw new IllegalArgumentException("Os pesos da rede devem ser números finitos.");
            }
        }

        int index = 0;
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                weights1[i][j] = weights[index++];
            }
        }
        System.arraycopy(weights, index, bias1, 0, BOARD_SIZE);
        index += BOARD_SIZE;
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                weights2[i][j] = weights[index++];
            }
        }
        System.arraycopy(weights, index, bias2, 0, BOARD_SIZE);
    }

    public double[] getChromosome() {
        double[] chromosome = new double[CHROMOSOME_LENGTH];
        int index = 0;
        for (double[] row : weights1) {
            System.arraycopy(row, 0, chromosome, index, BOARD_SIZE);
            index += BOARD_SIZE;
        }
        System.arraycopy(bias1, 0, chromosome, index, BOARD_SIZE);
        index += BOARD_SIZE;
        for (double[] row : weights2) {
            System.arraycopy(row, 0, chromosome, index, BOARD_SIZE);
            index += BOARD_SIZE;
        }
        System.arraycopy(bias2, 0, chromosome, index, BOARD_SIZE);
        return chromosome;
    }

    public double[] forward(int[] boardState) {
        if (boardState == null || boardState.length != BOARD_SIZE) {
            throw new IllegalArgumentException("O tabuleiro deve conter exatamente 9 casas.");
        }
        for (int cell : boardState) {
            if (cell < GameLogic.EMPTY || cell > GameLogic.X) {
                throw new IllegalArgumentException("Cada casa deve ser 0 (vazia), 1 (O) ou 2 (X).");
            }
        }

        double[] hiddenLayerOutput = new double[BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            hiddenLayerOutput[i] = bias1[i];
            for (int j = 0; j < BOARD_SIZE; j++) {
                hiddenLayerOutput[i] += boardState[j] * weights1[j][i];
            }
            hiddenLayerOutput[i] = Math.tanh(hiddenLayerOutput[i]);
        }

        double[] outputLayer = new double[BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            outputLayer[i] = bias2[i];
            for (int j = 0; j < BOARD_SIZE; j++) {
                outputLayer[i] += hiddenLayerOutput[j] * weights2[j][i];
            }
        }
        return outputLayer;
    }

    public int getMove(int[] board) {
        double[] scores = forward(board);
        int bestMove = -1;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < scores.length; i++) {
            if (board[i] == GameLogic.EMPTY && scores[i] > bestScore) {
                bestScore = scores[i];
                bestMove = i;
            }
        }
        return bestMove;
    }

    public void printWeights() {
        System.out.println("Rede neural (9 entradas, 9 neurônios ocultos, 9 saídas):");
        System.out.println("Pesos codificados: " + Arrays.toString(getChromosome()));
    }
}
