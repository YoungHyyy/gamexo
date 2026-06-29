package com.example.tictactoe5x5;

import java.util.ArrayList;
import java.util.List;

/**
 * AI dạng heuristic cho cờ caro (không dùng Minimax vì bàn 15x15 quá lớn để duyệt hết cây trạng thái).
 * Thứ tự ưu tiên khi chọn nước đi:
 *  1) Nếu có ô đánh vào là thắng ngay -> đánh luôn.
 *  2) Nếu đối thủ có ô sắp thắng (đánh vào đó đối thủ đủ 5 quân) -> chặn lại.
 *  3) Ngược lại, chấm điểm từng ô trống gần các quân đã đánh theo cả 2 tiêu chí
 *     tấn công (mình đánh vào đó lợi thế thế nào) và phòng thủ (chặn đối thủ ở đó lợi thế thế nào),
 *     rồi chọn ô có tổng điểm cao nhất.
 */
public class GomokuAI {

    private static final int EMPTY = 0;
    private static final int WIN_COUNT = 5;
    private static final int CANDIDATE_RADIUS = 2;

    private final int boardSize;
    private final int aiPlayer;
    private final int humanPlayer;

    public GomokuAI(int boardSize, int aiPlayer, int humanPlayer) {
        this.boardSize = boardSize;
        this.aiPlayer = aiPlayer;
        this.humanPlayer = humanPlayer;
    }

    /** Trả về nước đi {row, col} mà AI chọn dựa trên trạng thái bàn cờ hiện tại. */
    public int[] findBestMove(int[][] board) {
        int[] winningMove = findWinningMove(board, aiPlayer);
        if (winningMove != null) {
            return winningMove;
        }

        int[] blockingMove = findWinningMove(board, humanPlayer);
        if (blockingMove != null) {
            return blockingMove;
        }

        return findBestHeuristicMove(board);
    }

    /** Thử đặt thử từng ô trống, nếu đủ 5 quân liên tiếp thì trả về ô đó. */
    private int[] findWinningMove(int[][] board, int player) {
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (board[row][col] != EMPTY) {
                    continue;
                }
                board[row][col] = player;
                boolean wins = longestLineThrough(board, row, col, player) >= WIN_COUNT;
                board[row][col] = EMPTY;
                if (wins) {
                    return new int[]{row, col};
                }
            }
        }
        return null;
    }

    private int[] findBestHeuristicMove(int[][] board) {
        List<int[]> candidates = getCandidateMoves(board);
        int[] bestMove = candidates.get(0);
        int bestScore = Integer.MIN_VALUE;

        for (int[] cell : candidates) {
            int row = cell[0];
            int col = cell[1];

            int offenseScore = evaluatePosition(board, row, col, aiPlayer);
            int defenseScore = evaluatePosition(board, row, col, humanPlayer);
            // Nhân điểm phòng thủ lên một chút để AI ưu tiên chặn khi thế cờ ngang nhau
            int totalScore = offenseScore + Math.round(defenseScore * 1.1f);

            if (totalScore > bestScore) {
                bestScore = totalScore;
                bestMove = cell;
            }
        }
        return bestMove;
    }

    /** Chỉ xét các ô trống nằm gần quân đã đánh (bán kính 2 ô) để giảm khối lượng tính toán. */
    private List<int[]> getCandidateMoves(int[][] board) {
        boolean[][] isCandidate = new boolean[boardSize][boardSize];
        List<int[]> result = new ArrayList<>();

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (board[row][col] == EMPTY) {
                    continue;
                }
                for (int dr = -CANDIDATE_RADIUS; dr <= CANDIDATE_RADIUS; dr++) {
                    for (int dc = -CANDIDATE_RADIUS; dc <= CANDIDATE_RADIUS; dc++) {
                        int r = row + dr;
                        int c = col + dc;
                        if (isValid(r, c) && board[r][c] == EMPTY && !isCandidate[r][c]) {
                            isCandidate[r][c] = true;
                            result.add(new int[]{r, c});
                        }
                    }
                }
            }
        }

        if (result.isEmpty()) {
            int center = boardSize / 2;
            result.add(new int[]{center, center});
        }
        return result;
    }

    /** Đếm số quân liên tiếp dài nhất (qua mọi hướng) nếu đặt player vào (row,col). */
    private int longestLineThrough(int[][] board, int row, int col, int player) {
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        int max = 1;
        for (int[] dir : directions) {
            max = Math.max(max, countConsecutive(board, row, col, player, dir[0], dir[1]));
        }
        return max;
    }

    private int countConsecutive(int[][] board, int row, int col, int player, int dr, int dc) {
        int count = 1;
        int r = row + dr, c = col + dc;
        while (isValid(r, c) && board[r][c] == player) {
            count++;
            r += dr;
            c += dc;
        }
        r = row - dr;
        c = col - dc;
        while (isValid(r, c) && board[r][c] == player) {
            count++;
            r -= dr;
            c -= dc;
        }
        return count;
    }

    /** Tổng điểm của 1 nước đi giả định cho 1 người chơi, cộng dồn theo cả 4 hướng. */
    private int evaluatePosition(int[][] board, int row, int col, int player) {
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        int total = 0;
        for (int[] dir : directions) {
            total += evaluateDirection(board, row, col, player, dir[0], dir[1]);
        }
        return total;
    }

    private int evaluateDirection(int[][] board, int row, int col, int player, int dr, int dc) {
        int count = 1;

        int r = row + dr, c = col + dc;
        while (isValid(r, c) && board[r][c] == player) {
            count++;
            r += dr;
            c += dc;
        }
        boolean openEnd = isValid(r, c) && board[r][c] == EMPTY;

        r = row - dr;
        c = col - dc;
        while (isValid(r, c) && board[r][c] == player) {
            count++;
            r -= dr;
            c -= dc;
        }
        boolean openStart = isValid(r, c) && board[r][c] == EMPTY;

        int openEnds = (openStart ? 1 : 0) + (openEnd ? 1 : 0);
        return scoreForPattern(count, openEnds);
    }

    /** Bảng điểm kinh điển cho các thế cờ caro: hở 2 đầu nguy hiểm hơn hở 1 đầu, bí cả 2 đầu thì vô hại. */
    private int scoreForPattern(int count, int openEnds) {
        if (count >= WIN_COUNT) return 100000;
        if (count == 4) return openEnds >= 1 ? 10000 : 0;
        if (count == 3) return openEnds == 2 ? 1000 : (openEnds == 1 ? 100 : 0);
        if (count == 2) return openEnds == 2 ? 50 : (openEnds == 1 ? 10 : 0);
        return openEnds == 2 ? 5 : 1;
    }

    private boolean isValid(int row, int col) {
        return row >= 0 && row < boardSize && col >= 0 && col < boardSize;
    }
}