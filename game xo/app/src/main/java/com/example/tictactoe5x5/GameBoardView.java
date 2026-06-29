package com.example.tictactoe5x5;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.ScaleGestureDetector;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * View tùy chỉnh tự vẽ bàn cờ Caro 5x5 bằng Canvas thay vì dùng GridLayout/Button.
 * Quản lý dữ liệu các ô đã đánh và phát sự kiện khi người dùng chạm vào 1 ô trống.
 */
public class GameBoardView extends View {

    public interface OnCellClickListener {
        void onCellClicked(int row, int col);
    }

    // public để MainActivity dùng chung, tránh khai báo trùng dễ gây lệch số ô
    public static final int BOARD_SIZE = 15;
    private static final int EMPTY = 0;
    private static final int PLAYER_X = 1;
    private static final int PLAYER_O = 2;

    private final int[][] board = new int[BOARD_SIZE][BOARD_SIZE];
    private List<int[]> winningCells = new ArrayList<>();
    private int lastMoveRow = -1;
    private int lastMoveCol = -1;

    private Paint gridPaint;
    private Paint xPaint;
    private Paint oPaint;
    private Paint highlightPaint;
    private Paint lastMovePaint;

    private float cellSize;
    private OnCellClickListener listener;

    // Các biến phục vụ Zoom và Pan
    private ScaleGestureDetector scaleDetector;
    private GestureDetector gestureDetector;
    private float scaleFactor = 1.0f;
    private float offsetX = 0f;
    private float offsetY = 0f;
    private float lastTouchX;
    private float lastTouchY;

    public GameBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint = new Paint();
        gridPaint.setColor(Color.parseColor("#2A2A4A"));
        gridPaint.setStrokeWidth(4f);
        gridPaint.setAntiAlias(true);

        xPaint = new Paint();
        xPaint.setColor(Color.parseColor("#FF6B6B"));
        xPaint.setStrokeWidth(14f);
        xPaint.setAntiAlias(true);
        xPaint.setStrokeCap(Paint.Cap.ROUND);

        oPaint = new Paint();
        oPaint.setColor(Color.parseColor("#4ECDC4"));
        oPaint.setStrokeWidth(14f);
        oPaint.setAntiAlias(true);
        oPaint.setStyle(Paint.Style.STROKE);

        highlightPaint = new Paint();
        highlightPaint.setColor(Color.parseColor("#33FFD700"));
        highlightPaint.setAntiAlias(true);

        lastMovePaint = new Paint();
        lastMovePaint.setColor(Color.parseColor("#40FFEB3B")); // Màu vàng trong suốt 25%
        lastMovePaint.setStyle(Paint.Style.FILL);
        lastMovePaint.setAntiAlias(true);

        setupGestures();
    }

    private void setupGestures() {
        scaleDetector = new ScaleGestureDetector(getContext(), new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                float prevScaleFactor = scaleFactor;
                scaleFactor *= detector.getScaleFactor();
                scaleFactor = Math.max(1.0f, Math.min(scaleFactor, 5.0f));

                float focusX = detector.getFocusX();
                float focusY = detector.getFocusY();

                // Điều chỉnh offset để zoom ngay tại vị trí ngón tay chạm
                offsetX -= (focusX - offsetX) * (scaleFactor / prevScaleFactor - 1);
                offsetY -= (focusY - offsetY) * (scaleFactor / prevScaleFactor - 1);

                fixOffsets();
                invalidate();
                return true;
            }
        });

        gestureDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                if (listener != null) {
                    // Tính toán tọa độ thực dựa trên scale và offset
                    float realX = (e.getX() - offsetX) / scaleFactor;
                    float realY = (e.getY() - offsetY) / scaleFactor;
                    int col = (int) (realX / cellSize);
                    int row = (int) (realY / cellSize);

                    if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
                        listener.onCellClicked(row, col);
                    }
                }
                return true;
            }
        });
    }

    private void fixOffsets() {
        // Đảm bảo bàn cờ không bị kéo ra ngoài vùng hiển thị
        float maxOffsetX = 0;
        float maxOffsetY = 0;
        float minOffsetX = getWidth() - (getWidth() * scaleFactor);
        float minOffsetY = getHeight() - (getHeight() * scaleFactor);

        offsetX = Math.min(maxOffsetX, Math.max(offsetX, minOffsetX));
        offsetY = Math.min(maxOffsetY, Math.max(offsetY, minOffsetY));
    }

    public void setOnCellClickListener(OnCellClickListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Ép bàn cờ luôn là hình vuông, lấy theo chiều nhỏ hơn giữa width/height được cấp
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int size = Math.min(width, height);
        setMeasuredDimension(size, size);
        cellSize = size / (float) BOARD_SIZE;

        // Độ dày nét vẽ tỉ lệ theo kích thước ô, để bàn cờ nhiều ô (vd 15x15)
        // không bị nét quá to so với ô, còn bàn ít ô thì nét vẫn đủ rõ.
        float strokeWidth = Math.max(4f, cellSize * 0.12f);
        xPaint.setStrokeWidth(strokeWidth);
        oPaint.setStrokeWidth(strokeWidth);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.save();
        canvas.translate(offsetX, offsetY);
        canvas.scale(scaleFactor, scaleFactor);

        drawHighlights(canvas);
        drawGrid(canvas);
        drawMarks(canvas);

        canvas.restore();
    }

    private void drawGrid(Canvas canvas) {
        for (int i = 1; i < BOARD_SIZE; i++) {
            float pos = i * cellSize;
            canvas.drawLine(pos, 0, pos, getHeight(), gridPaint);
            canvas.drawLine(0, pos, getWidth(), pos, gridPaint);
        }
    }

    private void drawHighlights(Canvas canvas) {
        // Vẽ đánh dấu nước đi gần nhất
        if (lastMoveRow != -1 && lastMoveCol != -1) {
            float left = lastMoveCol * cellSize;
            float top = lastMoveRow * cellSize;
            canvas.drawRect(left + 2, top + 2, left + cellSize - 2, top + cellSize - 2, lastMovePaint);
        }

        // Vẽ các ô thắng cuộc (nếu có)
        for (int[] cell : winningCells) {
            float left = cell[1] * cellSize;
            float top = cell[0] * cellSize;
            canvas.drawRect(left, top, left + cellSize, top + cellSize, highlightPaint);
        }
    }

    private void drawMarks(Canvas canvas) {
        float padding = cellSize * 0.22f;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int value = board[row][col];
                if (value == EMPTY) {
                    continue;
                }

                float left = col * cellSize + padding;
                float top = row * cellSize + padding;
                float right = (col + 1) * cellSize - padding;
                float bottom = (row + 1) * cellSize - padding;

                if (value == PLAYER_X) {
                    canvas.drawLine(left, top, right, bottom, xPaint);
                    canvas.drawLine(right, top, left, bottom, xPaint);
                } else {
                    canvas.drawOval(left, top, right, bottom, oPaint);
                }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                break;
            case MotionEvent.ACTION_MOVE:
                if (!scaleDetector.isInProgress()) {
                    float dx = event.getX() - lastTouchX;
                    float dy = event.getY() - lastTouchY;
                    offsetX += dx;
                    offsetY += dy;
                    fixOffsets();
                    invalidate();
                }
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                break;
        }
        return true;
    }

    /** Xóa một nước đi tại vị trí cụ thể. */
    public void removeMark(int row, int col, int prevRow, int prevCol) {
        board[row][col] = EMPTY;
        lastMoveRow = prevRow;
        lastMoveCol = prevCol;
        invalidate();
    }

    /** Xóa quân cờ nhưng giữ nguyên trạng thái Zoom/Pan. */
    public void resetMarksOnly() {
        for (int[] row : board) {
            Arrays.fill(row, EMPTY);
        }
        winningCells.clear();
        lastMoveRow = -1;
        lastMoveCol = -1;
        invalidate();
    }

    /** Được gọi từ MainActivity sau khi đã xác nhận nước đi hợp lệ. */
    public void placeMark(int row, int col, int player) {
        board[row][col] = player;
        lastMoveRow = row;
        lastMoveCol = col;
        invalidate();
    }

    /** Tô sáng các ô tạo thành hàng thắng. */
    public void setWinningCells(List<int[]> cells) {
        winningCells = cells;
        invalidate();
    }

    /** Xóa toàn bộ bàn cờ để chơi ván mới. */
    public void reset() {
        for (int[] row : board) {
            Arrays.fill(row, EMPTY);
        }
        winningCells.clear();
        lastMoveRow = -1;
        lastMoveCol = -1;
        scaleFactor = 1.0f;
        offsetX = 0;
        offsetY = 0;
        invalidate();
    }
}