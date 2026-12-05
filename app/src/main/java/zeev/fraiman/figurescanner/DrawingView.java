package zeev.fraiman.figurescanner;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class DrawingView extends View {

    public static class CellPos {
        public final int col;
        public final int row;

        public CellPos(int col, int row) {
            this.col = col;
            this.row = row;
        }
    }

    public static class AreaAnalysisResult {
        public final List<CellPos> fullCells;
        public final List<CellPos> partialCells;

        public AreaAnalysisResult(List<CellPos> fullCells, List<CellPos> partialCells) {
            this.fullCells = fullCells;
            this.partialCells = partialCells;
        }
    }

    private Path drawPath;
    private Paint drawPaint;
    private Paint canvasPaint;
    private Paint gridPaint;
    private Paint fullCellPaint;
    private Paint partialCellPaint;

    private Canvas drawCanvas;
    private Bitmap canvasBitmap;

    private boolean hasDrawn = false;

    private final List<CellPos> highlightedFullCells = new ArrayList<>();
    private final List<CellPos> highlightedPartialCells = new ArrayList<>();

    public DrawingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        drawPath = new Path();

        drawPaint = new Paint();
        drawPaint.setColor(Color.parseColor("#0F172A"));
        drawPaint.setAntiAlias(true);
        drawPaint.setStrokeWidth(12f);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);

        canvasPaint = new Paint(Paint.DITHER_FLAG);

        gridPaint = new Paint();
        gridPaint.setColor(Color.parseColor("#CBD5E1"));
        gridPaint.setStrokeWidth(2f);
        gridPaint.setAntiAlias(true);

        fullCellPaint = new Paint();
        fullCellPaint.setColor(Color.parseColor("#A022C55E")); // Semi-transparent Green
        fullCellPaint.setStyle(Paint.Style.FILL);

        partialCellPaint = new Paint();
        partialCellPaint.setColor(Color.parseColor("#A0EAB308")); // Semi-transparent Yellow
        partialCellPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            canvasBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            drawCanvas = new Canvas(canvasBitmap);
            drawGridBackground();
        }
    }

    private void drawGridBackground() {
        if (drawCanvas == null) return;

        drawCanvas.drawColor(Color.WHITE);
        drawGridLines(drawCanvas);
    }

    private void drawGridLines(Canvas canvas) {
        if (canvas == null) return;

        int height = getHeight();
        int width = getWidth();
        if (height <= 0 || width <= 0) return;

        float stepY = (float) height / 21f;

        for (int i = 1; i <= 20; i++) {
            float y = i * stepY;
            canvas.drawLine(0, y, width, y, gridPaint);
        }

        int numVerticalLines = (int) (width / stepY);
        for (int i = 1; i <= numVerticalLines; i++) {
            float x = i * stepY;
            canvas.drawLine(x, 0, x, height, gridPaint);
        }
    }

    public void loadProcessedPhoto(Bitmap processedBitmap) {
        resetAreaHighlights();
        if (drawCanvas != null && processedBitmap != null) {
            drawCanvas.drawColor(Color.WHITE);
            drawCanvas.drawBitmap(processedBitmap, 0, 0, null);
            drawGridLines(drawCanvas);
            hasDrawn = true;
            invalidate();
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        if (canvasBitmap != null) {
            canvas.drawBitmap(canvasBitmap, 0, 0, canvasPaint);
        }

        int height = getHeight();
        if (height > 0) {
            float step = (float) height / 21f;

            for (CellPos cell : highlightedFullCells) {
                float left = cell.col * step;
                float top = cell.row * step;
                canvas.drawRect(left, top, left + step, top + step, fullCellPaint);
            }

            for (CellPos cell : highlightedPartialCells) {
                float left = cell.col * step;
                float top = cell.row * step;
                canvas.drawRect(left, top, left + step, top + step, partialCellPaint);
            }
        }

        canvas.drawPath(drawPath, drawPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                drawPath.moveTo(touchX, touchY);
                break;
            case MotionEvent.ACTION_MOVE:
                drawPath.lineTo(touchX, touchY);
                hasDrawn = true;
                break;
            case MotionEvent.ACTION_UP:
                drawCanvas.drawPath(drawPath, drawPaint);
                drawPath.reset();
                hasDrawn = true;
                performClick();
                break;
            default:
                return false;
        }
        invalidate();
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    public void clearCanvas() {
        resetAreaHighlights();
        if (drawCanvas != null) {
            drawGridBackground();
            hasDrawn = false;
            invalidate();
        }
    }

    public void resetAreaHighlights() {
        highlightedFullCells.clear();
        highlightedPartialCells.clear();
        invalidate();
    }

    public void addFullCell(CellPos cell) {
        highlightedFullCells.add(cell);
        invalidate();
    }

    public void addPartialCell(CellPos cell) {
        highlightedPartialCells.add(cell);
        invalidate();
    }

    public boolean hasDrawn() {
        return hasDrawn;
    }

    public Bitmap getBitmap() {
        return canvasBitmap;
    }

    /**
     * Topological algorithm for classifying Full and Partial grid cells.
     * Shape strokes form a boundary ring of Partial cells.
     * Any cells enclosed inside this ring are classified as FULL CELLS.
     */
    public AreaAnalysisResult analyzeGridArea() {
        if (canvasBitmap == null || !hasDrawn) {
            return new AreaAnalysisResult(new ArrayList<>(), new ArrayList<>());
        }

        int width = canvasBitmap.getWidth();
        int height = canvasBitmap.getHeight();
        if (width <= 0 || height <= 0) {
            return new AreaAnalysisResult(new ArrayList<>(), new ArrayList<>());
        }

        float stepY = (float) height / 21f;
        int numRows = 21;
        int numCols = (int) (width / stepY);

        int[] pixels = new int[width * height];
        canvasBitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        // 1. Identify Partial Cells (cells crossed by line strokes)
        byte[][] gridCellState = new byte[numCols][numRows];

        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                int startX = (int) (c * stepY);
                int endX = Math.min((int) ((c + 1) * stepY), width);
                int startY = (int) (r * stepY);
                int endY = Math.min((int) ((r + 1) * stepY), height);

                int strokeCount = 0;
                for (int y = startY; y < endY; y++) {
                    int rowOffset = y * width;
                    for (int x = startX; x < endX; x++) {
                        int color = pixels[rowOffset + x];
                        int red = (color >> 16) & 0xFF;
                        int green = (color >> 8) & 0xFF;
                        int blue = color & 0xFF;

                        if (red < 120 && green < 120 && blue < 120) {
                            strokeCount++;
                        }
                    }
                }

                int cellPixels = (endX - startX) * (endY - startY);
                if (cellPixels > 0 && strokeCount >= 4) {
                    gridCellState[c][r] = 1; // Partial / Boundary Cell
                }
            }
        }

        // 2. Grid-level BFS flood fill from outer boundaries
        Queue<CellPos> queue = new ArrayDeque<>();

        for (int c = 0; c < numCols; c++) {
            if (gridCellState[c][0] == 0) {
                gridCellState[c][0] = 2; // Outside
                queue.add(new CellPos(c, 0));
            }
            if (gridCellState[c][numRows - 1] == 0) {
                gridCellState[c][numRows - 1] = 2; // Outside
                queue.add(new CellPos(c, numRows - 1));
            }
        }

        for (int r = 0; r < numRows; r++) {
            if (gridCellState[0][r] == 0) {
                gridCellState[0][r] = 2; // Outside
                queue.add(new CellPos(0, r));
            }
            if (gridCellState[numCols - 1][r] == 0) {
                gridCellState[numCols - 1][r] = 2; // Outside
                queue.add(new CellPos(numCols - 1, r));
            }
        }

        int[][] directions = {{ -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 }};

        while (!queue.isEmpty()) {
            CellPos curr = queue.poll();
            if (curr == null) break;

            for (int[] dir : directions) {
                int nc = curr.col + dir[0];
                int nr = curr.row + dir[1];

                if (nc >= 0 && nc < numCols && nr >= 0 && nr < numRows) {
                    if (gridCellState[nc][nr] == 0) {
                        gridCellState[nc][nr] = 2; // Outside Cell
                        queue.add(new CellPos(nc, nr));
                    }
                }
            }
        }

        // 3. Classify cells: 0 -> FULL (inside contour), 1 -> PARTIAL (boundary)
        List<CellPos> fullCells = new ArrayList<>();
        List<CellPos> partialCells = new ArrayList<>();

        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                if (gridCellState[c][r] == 0) {
                    fullCells.add(new CellPos(c, r));
                } else if (gridCellState[c][r] == 1) {
                    partialCells.add(new CellPos(c, r));
                }
            }
        }

        return new AreaAnalysisResult(fullCells, partialCells);
    }
}
