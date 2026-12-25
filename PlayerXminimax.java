public class PlayerXminimax {
    private final GameLogic game;

    public PlayerXminimax() {
        this.game = new GameLogic();
    }

    public void playGame() {
        
        while (game.checkWinner() == GameLogic.Result.IN_PROGRESS) {
            System.out.println("Tabuleiro atual:");
            game.printBoard();
            game.userMovexMinimax();
            if (checkGameOver()) {
                break;
            }

            game.computerMove(Difficulty.HARD);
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

    public static void main(String[] args) {
        PlayerXminimax game = new PlayerXminimax();
        game.playGame();
    }
}
