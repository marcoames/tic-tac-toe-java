public final class BoardSymmetry {
    private BoardSymmetry() {
    }

    public static int[] transform(int[] board, int symmetry) {
        if (board == null || board.length != 9) {
            throw new IllegalArgumentException("O tabuleiro deve conter exatamente 9 casas.");
        }
        validateSymmetry(symmetry);

        int[] transformed = new int[9];
        for (int position = 0; position < board.length; position++) {
            transformed[transformPosition(position, symmetry)] = board[position];
        }
        return transformed;
    }

    public static int toOriginalMove(int transformedMove, int symmetry) {
        if (transformedMove < 0 || transformedMove >= 9) {
            return -1;
        }
        validateSymmetry(symmetry);
        for (int position = 0; position < 9; position++) {
            if (transformPosition(position, symmetry) == transformedMove) {
                return position;
            }
        }
        throw new IllegalStateException("A transformação não mapeou a posição.");
    }

    private static int transformPosition(int position, int symmetry) {
        int row = position / 3;
        int column = position % 3;
        if (symmetry >= 4) {
            column = 2 - column;
        }
        for (int rotation = 0; rotation < symmetry % 4; rotation++) {
            int previousRow = row;
            row = column;
            column = 2 - previousRow;
        }
        return row * 3 + column;
    }

    private static void validateSymmetry(int symmetry) {
        if (symmetry < 0 || symmetry > 7) {
            throw new IllegalArgumentException("A simetria deve estar entre 0 e 7.");
        }
    }
}
