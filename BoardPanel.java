package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Piece;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 棋盘画布：把 {@link Board} 里的数据画成一张棋盘。
 *
 * <p>它是整个 GUI 里最“像画图”的类。核心只有三件事：</p>
 * <ol>
 *   <li>把“棋盘坐标 (row, col)”换算成“屏幕坐标 (x, y)”；</li>
 *   <li>在 {@link #paintComponent(Graphics)} 里画线、画字、画棋子；</li>
 *   <li>提供 {@link #getIntersectionAt(int, int)}，把鼠标点击反算回棋盘坐标。</li>
 * </ol>
 *
 * <p>坐标约定：row 从上往下 0..9，col 从左往右 0..8。
 * 屏幕坐标原点 (0, 0) 在面板左上角，x 向右、y 向下。</p>
 */
public class BoardPanel extends JPanel {

    /** 相邻两条棋盘线的像素距离。 */
    public static final int CELL_SIZE = 60;
    /** 棋盘最外圈线到面板边缘的距离。 */
    public static final int MARGIN = 45;
    /** 棋子的绘制半径。 */
    public static final int PIECE_RADIUS = 25;
    /** 鼠标点击离交叉点多近才算“点中”。 */
    public static final int HIT_RADIUS = 30;

    private static final Color WOOD = new Color(0xF2D8A7);
    private static final Color LINE = new Color(0x6B4423);
    private static final Color PIECE_FILL = new Color(0xFFF6DF);
    private static final Color RED_COLOR = new Color(0xB22222);
    private static final Color BLACK_COLOR = new Color(0x1F1F1F);
    private static final Color SELECT_COLOR = new Color(0xE67E22);

    private final Board board;

    /** 当前被选中的交叉点；-1 表示没有选中任何棋子。 */
    private int selectedRow = -1;
    private int selectedCol = -1;

    private final Font pieceFont;
    private final Font riverFont;

    public BoardPanel(Board board) {
        this.board = board;

        setBackground(WOOD);
        setPreferredSize(new Dimension(
                MARGIN * 2 + (Board.COLS - 1) * CELL_SIZE,
                MARGIN * 2 + (Board.ROWS - 1) * CELL_SIZE));

        pieceFont = pickFont(Font.BOLD, 30);
        riverFont = pickFont(Font.BOLD, 22);
    }

    // ------------------------------------------------------------------
    // 坐标换算
    // ------------------------------------------------------------------

    /** 棋盘列号 -> 屏幕 x 坐标（交叉点中心）。 */
    public int screenX(int col) {
        return MARGIN + col * CELL_SIZE;
    }

    /** 棋盘行号 -> 屏幕 y 坐标（交叉点中心）。 */
    public int screenY(int row) {
        return MARGIN + row * CELL_SIZE;
    }

    /**
     * 把鼠标点击的像素坐标反算成棋盘交叉点。
     *
     * <p>先四舍五入到最近的交叉点，再检查点击位置离这个交叉点是否足够近。
     * 如果直接取整，点在两个交叉点中间时会“粘”到左边/上边；
     * 四舍五入更符合直觉。</p>
     *
     * @return {@code Point(x = col, y = row)}；没点中任何交叉点时返回 null
     */
    public Point getIntersectionAt(int x, int y) {
        int col = Math.round((x - MARGIN) / (float) CELL_SIZE);
        int row = Math.round((y - MARGIN) / (float) CELL_SIZE);

        if (!board.isInside(row, col)) {
            return null;
        }

        int dx = x - screenX(col);
        int dy = y - screenY(row);
        if (dx * dx + dy * dy > HIT_RADIUS * HIT_RADIUS) {
            return null;
        }
        // 注意 Point 的字段名是 x/y，这里存的是列/行，不是像素！
        return new Point(col, row);
    }

    // ------------------------------------------------------------------
    // 选中状态
    // ------------------------------------------------------------------

    public void showSelection(int row, int col) {
        if (!board.isInside(row, col)) {
            clearSelection();
            return;
        }
        selectedRow = row;
        selectedCol = col;
        repaint(); // 请求 Swing 尽快重画，而不是直接调用 paintComponent
    }

    public void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        repaint();
    }

    // ------------------------------------------------------------------
    // 绘制
    // ------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // 先让 JPanel 用背景色把画布擦干净

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            drawBoard(g2);
            drawSelectionHalo(g2);
            drawPieces(g2);
            drawSelectionRing(g2);
        } finally {
            g2.dispose();
        }
    }

    private void drawBoard(Graphics2D g2) {
        g2.setColor(LINE);

        int left = screenX(0);
        int top = screenY(0);
        int right = screenX(Board.COLS - 1);
        int bottom = screenY(Board.ROWS - 1);

        // 外框：加粗一点，再套一圈细线，接近真实棋盘的边框
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRect(left, top, right - left, bottom - top);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRect(left - 6, top - 6, right - left + 12, bottom - top + 12);

        // 横线：10 条，贯通左右
        for (int row = 0; row < Board.ROWS; row++) {
            int y = screenY(row);
            g2.drawLine(left, y, right, y);
        }

        // 竖线：最左、最右贯通；中间 7 条在“楚河汉界”处断开
        for (int col = 0; col < Board.COLS; col++) {
            int x = screenX(col);
            if (col == 0 || col == Board.COLS - 1) {
                g2.drawLine(x, top, x, bottom);
            } else {
                g2.drawLine(x, top, x, screenY(4));
                g2.drawLine(x, screenY(5), x, bottom);
            }
        }

        // 九宫格斜线：上方黑方九宫、下方红方九宫
        g2.drawLine(screenX(3), screenY(0), screenX(5), screenY(2));
        g2.drawLine(screenX(5), screenY(0), screenX(3), screenY(2));
        g2.drawLine(screenX(3), screenY(7), screenX(5), screenY(9));
        g2.drawLine(screenX(5), screenY(7), screenX(3), screenY(9));

        drawMarkers(g2);
        drawRiverText(g2);
    }

    /** 炮位和兵位上的小角标，纯装饰，可删。 */
    private void drawMarkers(Graphics2D g2) {
        int[][] markers = {
                {2, 1}, {2, 7}, {7, 1}, {7, 7},                          // 炮位
                {3, 0}, {3, 2}, {3, 4}, {3, 6}, {3, 8},                  // 黑兵位
                {6, 0}, {6, 2}, {6, 4}, {6, 6}, {6, 8}                   // 红兵位
        };
        for (int[] marker : markers) {
            drawMarker(g2, marker[0], marker[1]);
        }
    }

    private void drawMarker(Graphics2D g2, int row, int col) {
        int x = screenX(col);
        int y = screenY(row);
        int gap = 9;  // 角标离交叉点的距离
        int arm = 5;  // 每条短线的长度（要比 gap 小，中间才留得下空隙）

        int[] dx = {-1, 1, 1, -1};
        int[] dy = {-1, -1, 1, 1};
        for (int i = 0; i < 4; i++) {
            // 棋盘左右边缘只画朝内的两个角
            if (col == 0 && dx[i] < 0) {
                continue;
            }
            if (col == Board.COLS - 1 && dx[i] > 0) {
                continue;
            }
            int cornerX = x + dx[i] * gap;
            int cornerY = y + dy[i] * gap;
            g2.drawLine(cornerX, cornerY, cornerX - dx[i] * arm, cornerY);
            g2.drawLine(cornerX, cornerY, cornerX, cornerY - dy[i] * arm);
        }
    }

    private void drawRiverText(Graphics2D g2) {
        int centerY = (screenY(4) + screenY(5)) / 2;
        g2.setFont(riverFont);
        g2.setColor(LINE);
        drawCenteredString(g2, "楚 河", screenX(2), centerY);
        drawCenteredString(g2, "漢 界", screenX(6), centerY);
    }

    private void drawSelectionHalo(Graphics2D g2) {
        if (selectedRow < 0) {
            return;
        }
        int cx = screenX(selectedCol);
        int cy = screenY(selectedRow);
        int r = PIECE_RADIUS + 7;

        g2.setColor(new Color(230, 126, 34, 60));
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);
    }

    private void drawSelectionRing(Graphics2D g2) {
        if (selectedRow < 0) {
            return;
        }
        int cx = screenX(selectedCol);
        int cy = screenY(selectedRow);
        int r = PIECE_RADIUS + 7;

        g2.setColor(SELECT_COLOR);
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(cx - r, cy - r, r * 2, r * 2);
    }

    /** 遍历整个二维数组，把非空格子画出来。 */
    private void drawPieces(Graphics2D g2) {
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null) {
                    drawPiece(g2, row, col, piece);
                }
            }
        }
    }

    private void drawPiece(Graphics2D g2, int row, int col, Piece piece) {
        int cx = screenX(col);
        int cy = screenY(row);
        int r = PIECE_RADIUS;

        // 阴影：让棋子有一点立体感
        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillOval(cx - r + 2, cy - r + 3, r * 2, r * 2);

        // 棋子底色和描边
        g2.setColor(PIECE_FILL);
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);

        Color pieceColor = piece.isRed() ? RED_COLOR : BLACK_COLOR;
        g2.setColor(pieceColor);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(cx - r, cy - r, r * 2, r * 2);

        // 内圈装饰
        g2.setStroke(new BasicStroke(1f));
        g2.drawOval(cx - r + 5, cy - r + 5, (r - 5) * 2, (r - 5) * 2);

        // 汉字居中
        g2.setFont(pieceFont);
        drawCenteredString(g2, piece.getName(), cx, cy);
    }

    /** 以 (centerX, centerY) 为中心画一行字。 */
    private void drawCenteredString(Graphics2D g2, String text, int centerX, int centerY) {
        FontMetrics fm = g2.getFontMetrics();
        int textX = centerX - fm.stringWidth(text) / 2;
        int textY = centerY - fm.getHeight() / 2 + fm.getAscent();
        g2.drawString(text, textX, textY);
    }

    /**
     * 选一个能显示中文的字体。不同电脑装的字体不一样，
     * 找不到首选字体时退回 Java 的逻辑字体 SansSerif。
     */
    private static Font pickFont(int style, int size) {
        String[] preferred = {"Microsoft YaHei", "SimHei", "Noto Sans CJK SC", "SansSerif"};
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String name : preferred) {
            if (available.contains(name)) {
                return new Font(name, style, size);
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }
}
