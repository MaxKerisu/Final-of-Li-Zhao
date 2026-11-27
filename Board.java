package edu.sustech.xiangqi.model;

import java.util.Arrays;

/**
 * 棋盘模型：只负责“棋盘上有什么、这步能不能走”，完全不涉及 Swing。
 *
 * <p>棋盘是 10 行 × 9 列的交叉点，用二维数组 pieces[row][col] 表示。
 * 数组元素为 null 表示该交叉点是空的。</p>
 *
 * <p>行号从上往下递增：row = 0 是黑方底线，row = 9 是红方底线。
 * 列号从左往右递增：col = 0 是最左，col = 8 是最右。</p>
 */
public class Board {

    public static final int ROWS = 10;
    public static final int COLS = 9;

    /** 九宫格的三列：col 3、4、5。 */
    public static final int PALACE_MIN_COL = 3;
    public static final int PALACE_MAX_COL = 5;

    private final Piece[][] pieces = new Piece[ROWS][COLS];

    public Board() {
        reset();
    }

    /** 清空棋盘，重新摆回本 Demo 的初始局面。 */
    public void reset() {
        for (int row = 0; row < ROWS; row++) {
            Arrays.fill(pieces[row], null);
        }
        initializePieces();
    }

    /**
     * 本 Demo 的初始局面：红方两个仕 + 一个帅，都摆在红方底线上。
     * 黑方棋子、车马炮等留给后续扩展。
     */
    private void initializePieces() {
        pieces[9][3] = new AdvisorPiece(true);
        pieces[9][4] = new GeneralPiece(true);
        pieces[9][5] = new AdvisorPiece(true);
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    /** 返回指定交叉点的棋子；越界或为空时返回 null。 */
    public Piece getPieceAt(int row, int col) {
        if (!isInside(row, col)) {
            return null;
        }
        return pieces[row][col];
    }

    /** 判断 (row, col) 是否在指定一方的九宫格内。 */
    public boolean isInPalace(int row, int col, boolean red) {
        if (col < PALACE_MIN_COL || col > PALACE_MAX_COL) {
            return false;
        }
        if (red) {
            return row >= 7 && row <= 9;
        }
        return row >= 0 && row <= 2;
    }

    /**
     * 尝试走一步棋。检查顺序很重要：先排除明显错误，再问棋子的走法规则。
     *
     * @return 成功返回 {@link MoveResult#OK}，否则返回具体失败原因
     */
    public MoveResult tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!isInside(fromRow, fromCol) || !isInside(toRow, toCol)) {
            return MoveResult.OUT_OF_BOARD;
        }
        if (fromRow == toRow && fromCol == toCol) {
            return MoveResult.SAME_POSITION;
        }

        Piece piece = pieces[fromRow][fromCol];
        if (piece == null) {
            return MoveResult.NO_PIECE;
        }
        if (pieces[toRow][toCol] != null) {
            return MoveResult.OCCUPIED;
        }
        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {
            return MoveResult.ILLEGAL_MOVE;
        }

        pieces[toRow][toCol] = piece;
        pieces[fromRow][fromCol] = null;
        return MoveResult.OK;
    }
}
