import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class ProjectTests {
    public static void main(String[] args) throws IOException {
        neuralNetworkOnlySelectsEmptyCells();
        neuralNetworkReportsNoMoveOnFullBoard();
        minimaxFindsWinsAndBlocksThreats();
        symmetriesRoundTripEveryMove();
        chromosomeIsDefensivelyCopiedAndRoundTrips();
        geneticOperatorsPreservePopulationState();
        seededTrainingIsReproducible();
        System.out.println("Todos os testes passaram.");
    }

    private static void neuralNetworkOnlySelectsEmptyCells() {
        double[] genes = new double[NeuralNetwork.CHROMOSOME_LENGTH];
        genes[171] = 100.0;
        NeuralNetwork network = new NeuralNetwork(genes);
        int[] board = {GameLogic.X, GameLogic.EMPTY, GameLogic.EMPTY,
                GameLogic.EMPTY, GameLogic.EMPTY, GameLogic.EMPTY,
                GameLogic.EMPTY, GameLogic.EMPTY, GameLogic.EMPTY};
        assertEquals(1, network.getMove(board), "A rede deve ignorar casas ocupadas.");
    }

    private static void neuralNetworkReportsNoMoveOnFullBoard() {
        NeuralNetwork network = new NeuralNetwork(new double[NeuralNetwork.CHROMOSOME_LENGTH]);
        int[] fullBoard = {1, 2, 1, 1, 2, 2, 2, 1, 1};
        assertEquals(-1, network.getMove(fullBoard), "Um tabuleiro cheio não deve ter jogadas.");
    }

    private static void minimaxFindsWinsAndBlocksThreats() {
        GameLogic winningGame = new GameLogic(new Random(1));
        winningGame.playMove(GameLogic.O, 0);
        winningGame.playMove(GameLogic.X, 3);
        winningGame.playMove(GameLogic.O, 1);
        winningGame.playMove(GameLogic.X, 4);
        winningGame.computerMove(Difficulty.HARD);
        assertEquals(GameLogic.Result.O_WINS, winningGame.checkWinner(),
                "Minimax deve concluir a vitória disponível.");

        GameLogic blockingGame = new GameLogic(new Random(1));
        blockingGame.playMove(GameLogic.X, 0);
        blockingGame.playMove(GameLogic.O, 3);
        blockingGame.playMove(GameLogic.X, 1);
        blockingGame.playMove(GameLogic.O, 8);
        blockingGame.computerMove(Difficulty.HARD);
        assertEquals(GameLogic.O, blockingGame.getBoard()[2], "Minimax deve bloquear a vitória imediata.");
    }

    private static void symmetriesRoundTripEveryMove() {
        int[] board = {0, 1, 2, 2, 0, 1, 1, 2, 0};
        for (int symmetry = 0; symmetry < 8; symmetry++) {
            int[] transformed = BoardSymmetry.transform(board, symmetry);
            int[] restored = new int[9];
            for (int position = 0; position < 9; position++) {
                assertEquals(position, BoardSymmetry.toOriginalMove(
                        findTransformedPosition(position, symmetry), symmetry),
                        "A conversão de jogada deve ser inversível.");
                restored[position] = transformed[findTransformedPosition(position, symmetry)];
                assertEquals(board[position], restored[position],
                        "A transformação e sua inversa devem restaurar o tabuleiro.");
            }
        }
    }

    private static int findTransformedPosition(int originalPosition, int symmetry) {
        int[] marker = new int[9];
        marker[originalPosition] = 1;
        int[] transformed = BoardSymmetry.transform(marker, symmetry);
        for (int position = 0; position < transformed.length; position++) {
            if (transformed[position] == 1) {
                return position;
            }
        }
        throw new AssertionError("A transformação perdeu a posição.");
    }

    private static void chromosomeIsDefensivelyCopiedAndRoundTrips() throws IOException {
        double[] genes = new double[NeuralNetwork.CHROMOSOME_LENGTH];
        genes[0] = 0.5;
        Chromosome chromosome = new Chromosome(genes, 12.0);
        genes[0] = -1.0;
        assertEquals(0.5, chromosome.getGenes()[0], "O cromossomo deve copiar os genes recebidos.");
        double[] returnedGenes = chromosome.getGenes();
        returnedGenes[0] = -1.0;
        assertEquals(0.5, chromosome.getGenes()[0], "O cromossomo não deve expor seu vetor interno.");

        Path file = Files.createTempFile("chromosome-test", ".csv");
        try {
            ChromosomeIO.save(file, chromosome.getGenes());
            assertTrue(Arrays.equals(chromosome.getGenes(), ChromosomeIO.load(file)),
                    "O arquivo salvo deve ser carregado sem perda de precisão.");
            Files.writeString(file, Arrays.stream(chromosome.getGenes())
                    .mapToObj(Double::toString)
                    .collect(java.util.stream.Collectors.joining(",", "", ",")));
            assertTrue(Arrays.equals(chromosome.getGenes(), ChromosomeIO.load(file)),
                    "O formato antigo com vírgula final deve continuar compatível.");
            Files.writeString(file, "1,2");
            expectIllegalArgument(() -> ChromosomeIO.load(file));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static void geneticOperatorsPreservePopulationState() {
        double[] firstGenes = new double[NeuralNetwork.CHROMOSOME_LENGTH];
        double[] secondGenes = new double[NeuralNetwork.CHROMOSOME_LENGTH];
        Arrays.fill(firstGenes, 1.0);
        Arrays.fill(secondGenes, -1.0);
        Chromosome first = new Chromosome(firstGenes, 1.0);
        Chromosome second = new Chromosome(secondGenes, 2.0);

        Chromosome child = GeneticAlgorithm.crossover(first, second, new Random(5));
        for (double gene : child.getGenes()) {
            assertTrue(gene == 1.0 || gene == -1.0, "O cruzamento deve herdar genes dos pais.");
        }
        Chromosome unchanged = GeneticAlgorithm.mutate(first, 0.0, new Random(5));
        assertTrue(Arrays.equals(firstGenes, unchanged.getGenes()), "Taxa zero não deve alterar os genes.");

        List<Chromosome> population = new ArrayList<>(List.of(first, second));
        Chromosome selected = GeneticAlgorithm.tournamentSelection(population, 2, new Random(5));
        assertTrue(selected == second, "O torneio deve selecionar o melhor indivíduo amostrado.");
        assertTrue(population.get(0) == first && population.get(1) == second,
                "A seleção não deve reordenar a população.");
    }

    private static void seededTrainingIsReproducible() {
        double[] genes = new double[NeuralNetwork.CHROMOSOME_LENGTH];
        int firstScore = new Training(new Random(123)).playGame(genes, Difficulty.MEDIUM);
        int secondScore = new Training(new Random(123)).playGame(genes, Difficulty.MEDIUM);
        assertEquals(firstScore, secondScore, "A mesma semente deve repetir a avaliação.");
    }

    private static void expectIllegalArgument(IoAction action) throws IOException {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Era esperada uma IllegalArgumentException.");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " Esperado: " + expected + "; recebido: " + actual);
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " Esperado: " + expected + "; recebido: " + actual);
        }
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Double.compare(expected, actual) != 0) {
            throw new AssertionError(message + " Esperado: " + expected + "; recebido: " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface IoAction {
        void run() throws IOException;
    }
}
