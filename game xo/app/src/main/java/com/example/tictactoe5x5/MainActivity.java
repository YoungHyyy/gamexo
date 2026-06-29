package com.example.tictactoe5x5;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_GAME_MODE = "extra_game_mode";
    public static final String EXTRA_NAME_X    = "extra_name_x";
    public static final String EXTRA_NAME_O    = "extra_name_o";
    public static final int MODE_PVP  = 0;
    public static final int MODE_PVAI = 1;

    private static final int BOARD_SIZE  = GameBoardView.BOARD_SIZE;
    private static final int WIN_COUNT   = 5;
    private static final int EMPTY       = 0;
    private static final int PLAYER_X    = 1;
    private static final int PLAYER_O    = 2;
    private static final int HUMAN_PLAYER = PLAYER_X;
    private static final int AI_PLAYER   = PLAYER_O;
    private static final long AI_MOVE_DELAY_MS = 450;

    private GameBoardView boardView;
    private TextView tvTurn;
    private TextView tvScoreX;
    private TextView tvScoreO;
    private CardView btnRestart, btnUndo;

    private final int[][] board = new int[BOARD_SIZE][BOARD_SIZE];
    private final List<int[]> moveHistory = new ArrayList<>();

    private int currentPlayer = PLAYER_X;
    private boolean gameOver  = false;
    private int scoreX = 0, scoreO = 0, totalMoves = 0;

    private int gameMode = MODE_PVP;
    private String nameX = "Người chơi X";
    private String nameO = "Người chơi O";

    private GomokuAI ai;
    private DatabaseHelper dbHelper;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        super.setContentView(R.layout.activity_main);

        gameMode = getIntent().getIntExtra(EXTRA_GAME_MODE, MODE_PVP);

        if (gameMode == MODE_PVAI) {
            nameX = "Bạn";
            nameO = "Máy";
            ai = new GomokuAI(BOARD_SIZE, AI_PLAYER, HUMAN_PLAYER);
        } else {
            // Nhận tên từ Intent (do ModeSelectActivity truyền sang)
            String nx = getIntent().getStringExtra(EXTRA_NAME_X);
            String no = getIntent().getStringExtra(EXTRA_NAME_O);
            if (nx != null && !nx.isEmpty()) nameX = nx;
            if (no != null && !no.isEmpty()) nameO = no;
        }

        dbHelper    = new DatabaseHelper(this);
        boardView   = findViewById(R.id.boardView);
        tvTurn      = findViewById(R.id.tvTurn);
        tvScoreX    = findViewById(R.id.tvScoreX);
        tvScoreO    = findViewById(R.id.tvScoreO);
        btnRestart  = findViewById(R.id.btnRestart);
        btnUndo     = findViewById(R.id.btnUndo);

        updateTurnText();
        updateScoreText();

        boardView.setOnCellClickListener(this::handleCellClick);
        btnRestart.setOnClickListener(v -> resetGame());
        btnUndo.setOnClickListener(v -> undoMove());
    }

    // ───────────────────────── Logic chơi ─────────────────────────

    private void handleCellClick(int row, int col) {
        if (gameOver || board[row][col] != EMPTY) return;
        if (gameMode == MODE_PVAI && currentPlayer == AI_PLAYER) return;
        playMove(row, col, currentPlayer);
    }

    private void playMove(int row, int col, int player) {
        board[row][col] = player;
        boardView.placeMark(row, col, player);
        moveHistory.add(new int[]{row, col});
        totalMoves++;

        List<int[]> winCells = checkWin(row, col, player);
        if (winCells != null) { onGameWon(player, winCells); return; }

        if (isBoardFull()) {
            gameOver = true;
            saveHistory(getString(R.string.draw_message));
            showResultDialog(getString(R.string.draw_message));
            return;
        }

        currentPlayer = (player == PLAYER_X) ? PLAYER_O : PLAYER_X;
        updateTurnText();

        if (gameMode == MODE_PVAI && !gameOver && currentPlayer == AI_PLAYER) {
            handler.postDelayed(this::makeAiMove, AI_MOVE_DELAY_MS);
        }
    }

    private void undoMove() {
        if (moveHistory.isEmpty() || (gameMode == MODE_PVAI && currentPlayer == AI_PLAYER && !gameOver)) return;

        // Dừng lệnh đánh của máy nếu đang trong thời gian delay
        handler.removeCallbacksAndMessages(null);

        // Nếu hoàn tác khi đã có người thắng, trừ lại điểm
        if (gameOver) {
            if (currentPlayer == PLAYER_X) { // Nếu O vừa thắng
                scoreO = Math.max(0, scoreO - 1);
            } else { // Nếu X vừa thắng
                scoreX = Math.max(0, scoreX - 1);
            }
            updateScoreText();
            gameOver = false;
            boardView.setWinningCells(new ArrayList<>());
        }

        if (gameMode == MODE_PVAI) {
            // Undo 2 nước: Máy + Người
            int movesToRemove = (moveHistory.size() >= 2) ? 2 : 1;
            for (int i = 0; i < movesToRemove; i++) {
                int[] last = moveHistory.remove(moveHistory.size() - 1);
                board[last[0]][last[1]] = EMPTY;
                totalMoves--;
            }
            currentPlayer = PLAYER_X;
        } else {
            // Undo 1 nước: Người chơi hiện tại
            int[] last = moveHistory.remove(moveHistory.size() - 1);
            board[last[0]][last[1]] = EMPTY;
            currentPlayer = (currentPlayer == PLAYER_X) ? PLAYER_O : PLAYER_X;
            totalMoves--;
        }

        // Vẽ lại bàn cờ để cập nhật Highlight nước đi gần nhất chính xác
        boardView.resetMarksOnly();
        for (int[] m : moveHistory) {
            boardView.placeMark(m[0], m[1], board[m[0]][m[1]]);
        }
        
        updateTurnText();
    }

    private void makeAiMove() {
        if (gameOver) return;
        int[] move = ai.findBestMove(board);
        playMove(move[0], move[1], AI_PLAYER);
    }

    private void onGameWon(int player, List<int[]> winCells) {
        gameOver = true;
        boardView.setWinningCells(winCells);

        if (player == PLAYER_X) scoreX++; else scoreO++;
        updateScoreText();

        // Tên người thắng theo tên đã đặt
        String winnerName = (player == PLAYER_X) ? nameX : nameO;
        String resultText = winnerName + " thắng!";

        saveHistory(resultText);
        showResultDialog(resultText);
    }

    // ───────────────────────── Helpers ─────────────────────────

    private void saveHistory(String result) {
        String modeLabel = (gameMode == MODE_PVAI) ? "PvAI" : "PvP";
        dbHelper.insertMatch(modeLabel, result, totalMoves);
    }

    private boolean isBoardFull() {
        for (int[] row : board)
            for (int cell : row)
                if (cell == EMPTY) return false;
        return true;
    }

    private List<int[]> checkWin(int row, int col, int player) {
        int[][] dirs = {{0,1},{1,0},{1,1},{1,-1}};
        for (int[] d : dirs) {
            List<int[]> cells = new ArrayList<>();
            cells.add(new int[]{row, col});
            int r = row+d[0], c = col+d[1];
            while (isValid(r,c) && board[r][c]==player) { cells.add(new int[]{r,c}); r+=d[0]; c+=d[1]; }
            r = row-d[0]; c = col-d[1];
            while (isValid(r,c) && board[r][c]==player) { cells.add(new int[]{r,c}); r-=d[0]; c-=d[1]; }
            if (cells.size() >= WIN_COUNT) return cells;
        }
        return null;
    }

    private boolean isValid(int r, int c) {
        return r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE;
    }

    private void updateTurnText() {
        String currentName = (currentPlayer == PLAYER_X) ? nameX : nameO;
        if (gameMode == MODE_PVAI && currentPlayer == AI_PLAYER) {
            tvTurn.setText(getString(R.string.ai_thinking));
        } else {
            tvTurn.setText(getString(R.string.turn_format, currentName));
        }
    }

    private void updateScoreText() {
        // Hiện tên + điểm, cắt ngắn nếu tên quá dài
        String shortX = nameX.length() > 8 ? nameX.substring(0, 8) + "…" : nameX;
        String shortO = nameO.length() > 8 ? nameO.substring(0, 8) + "…" : nameO;
        tvScoreX.setText(String.format("%s: %d", shortX, scoreX));
        tvScoreO.setText(String.format("%s: %d", shortO, scoreO));
    }

    private void showResultDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.game_over_title))
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton(getString(R.string.play_again), (d, w) -> resetGame())
                .show();
    }

    private void resetGame() {
        for (int[] row : board) Arrays.fill(row, EMPTY);
        moveHistory.clear();
        currentPlayer = PLAYER_X;
        gameOver      = false;
        totalMoves    = 0;
        boardView.reset();
        updateTurnText();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        dbHelper.close();
    }
}