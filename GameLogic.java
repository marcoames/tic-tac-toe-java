import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class GameLogic {
    public static final int EMPTY = 0;
    public static final int O = 1;
    public static final int X = 2;

    public enum Result {
        IN_PROGRESS,
        X_WINS,
        O_WINS,
        DRAW;

        @Override
        public String toString() {
            switch (this) {
                case X_WINS:
                    return "X venceu";
                case O_WINS:
                    return "O venceu";
                case DRAW:
                    return "Empate";
                case IN_PROGRESS:
                default:
                    return "Partida em andamento";
            }
        }
    }

    private static final int[][] WINNING_LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
        {0, 4, 8}, {2, 4, 6}
    };

    private final int[] board = new int[9];
    private final Random random;
    private static final Scanner INPUT = new Scanner(System.in);
    private NeuralNetwork neuralNetwork;
    private boolean mediumUsesRandom = true;

    public GameLogic() {
        this(new Random());
    }

    public GameLogic(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("O gerador aleatório não pode ser nulo.");
        }
        this.random = random;
    }

    public void setNeuralNetwork(double[] chromosome) {
        if (chromosome == null) {
            throw new IllegalArgumentException("O cromossomo da rede não pode ser nulo.");
        }
        this.neuralNetwork = new NeuralNetwork(chromosome);
    }

    public int[] getBoard() {
        return board.clone();
    }

    public boolean playMove(int player, int position) {
        if ((player != O && player != X) || position < 0 || position >= board.length
                || board[position] != EMPTY || checkWinner() != Result.IN_PROGRESS) {
            return false;
        }
        board[position] = player;
        return true;
    }

    public void printBoard() {
        String[] symbols = {" ", "O", "X"};
        String[] cells = Arrays.stream(board).mapToObj(cell -> symbols[cell]).toArray(String[]::new);
        System.out.println("\n" +
                cells[0] + " | " + cells[1] + " | " + cells[2] + "\n" +
                "--+---+--\n" +
                cells[3] + " | " + cells[4] + " | " + cells[5] + "\n" +
                "--+---+--\n" +
                cells[6] + " | " + cells[7] + " | " + cells[8] + "\n");
    }

    public int neuralNetworkMove() {
        return neuralNetworkMove(0);
    }

    public int neuralNetworkMove(int symmetry) {
        return neuralNetworkMove(symmetry, X);
    }

    public int neuralNetworkMove(int symmetry, int player) {
        if (neuralNetwork == null) {
            throw new IllegalStateException("Configure a rede neural antes de solicitar uma jogada.");
        }
        if (player != O && player != X) {
            throw new IllegalArgumentException("A rede deve jogar como O ou X.");
        }
        if (checkWinner() != Result.IN_PROGRESS) {
            return -1;
        }

        int transformedMove = neuralNetwork.getMove(BoardSymmetry.transform(board, symmetry));
        int move = BoardSymmetry.toOriginalMove(transformedMove, symmetry);
        return playMove(player, move) ? move : -1;
    }

    public int network_move_minimax() {
        return network_getBestMoveMinimax();
    }

    public int network_getBestMoveMinimax() {
        return findBestMove(X);
    }

    public void userMove() {
        userMove(O);
    }

    public void userMovexMinimax() {
        userMove(X);
    }

    private void userMove(int player) {
        while (checkWinner() == Result.IN_PROGRESS) {
            System.out.println(Arrays.toString(board));
            System.out.print("Escolha sua posição (1-9): ");
            if (!INPUT.hasNext()) {
                throw new IllegalStateException("A entrada foi encerrada durante a partida.");
            }
            if (!INPUT.hasNextInt()) {
                INPUT.next();
                System.out.println("Digite um número entre 1 e 9.");
                continue;
            }
            int position = INPUT.nextInt() - 1;
            if (!playMove(player, position)) {
                System.out.println("Posição já ocupada ou inválida. Escolha outra.");
            } else {
                return;
            }
        }
    }

    public void computerMove(Difficulty difficulty) {
        computerMove(difficulty, O);
    }

    public void computerMove(Difficulty difficulty, int player) {
        if (difficulty == null) {
            throw new IllegalArgumentException("A dificuldade não pode ser nula.");
        }
        if (player != O && player != X) {
            throw new IllegalArgumentException("O computador deve jogar como O ou X.");
        }
        if (checkWinner() != Result.IN_PROGRESS) {
            return;
        }

        switch (difficulty) {
            case EASY:
                if (random.nextDouble() < 0.75) {
                    computerMoveRandom(player);
                } else {
                    playMove(player, findBestMove(player));
                }
                break;
            case MEDIUM:
                if (mediumUsesRandom) {
                    computerMoveRandom(player);
                } else {
                    playMove(player, findBestMove(player));
                }
                mediumUsesRandom = !mediumUsesRandom;
                break;
            case HARD:
                playMove(player, findBestMove(player));
                break;
            default:
                throw new IllegalStateException("Dificuldade não suportada: " + difficulty);
        }
    }

    private void computerMoveRandom(int player) {
        List<Integer> availableMoves = getAvailableMoves();
        if (!availableMoves.isEmpty()) {
            playMove(player, availableMoves.get(random.nextInt(availableMoves.size())));
        }
    }

    private int findBestMove(int player) {
        int bestScore = Integer.MIN_VALUE;
        int bestMove = -1;
        for (int position : getAvailableMoves()) {
            board[position] = player;
            int score = minimax(player, false, 1, Integer.MIN_VALUE, Integer.MAX_VALUE);
            board[position] = EMPTY;
            if (score > bestScore) {
                bestScore = score;
                bestMove = position;
            }
        }
        return bestMove;
    }

    private int minimax(int player, boolean maximizing, int depth, int alpha, int beta) {
        Result result = checkWinner();
        if (result == Result.X_WINS) {
            return player == X ? 10 - depth : depth - 10;
        }
        if (result == Result.O_WINS) {
            return player == O ? 10 - depth : depth - 10;
        }
        if (result == Result.DRAW) {
            return 0;
        }

        int currentPlayer = maximizing ? player : opponent(player);
        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (int position : getAvailableMoves()) {
            board[position] = currentPlayer;
            int score = minimax(player, !maximizing, depth + 1, alpha, beta);
            board[position] = EMPTY;
            if (maximizing) {
                bestScore = Math.max(bestScore, score);
                alpha = Math.max(alpha, bestScore);
            } else {
                bestScore = Math.min(bestScore, score);
                beta = Math.min(beta, bestScore);
            }
            if (beta <= alpha) {
                break;
            }
        }
        return bestScore;
    }

    private int opponent(int player) {
        return player == X ? O : X;
    }

    public Result checkWinner() {
        for (int[] line : WINNING_LINES) {
            int cell = board[line[0]];
            if (cell != EMPTY && cell == board[line[1]] && cell == board[line[2]]) {
                return cell == X ? Result.X_WINS : Result.O_WINS;
            }
        }
        for (int cell : board) {
            if (cell == EMPTY) {
                return Result.IN_PROGRESS;
            }
        }
        return Result.DRAW;
    }

    private List<Integer> getAvailableMoves() {
        List<Integer> moves = new ArrayList<>();
        for (int position = 0; position < board.length; position++) {
            if (board[position] == EMPTY) {
                moves.add(position);
            }
        }
        return moves;
    }
}
