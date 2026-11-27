package edu.sustech.xiangqi.model;

/**
 * 仕/士：只能在九宫格内斜走一格。
 *
 * <p>红方仕写“仕”，黑方士写“士”。九宫格的范围由
 * {@link Board#isInPalace(int, int, boolean)} 统一判断。</p>
 */
public class AdvisorPiece extends Piece {

    public AdvisorPiece(boolean red) {
        super(red ? "仕" : "士", red);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int deltaRow = Math.abs(toRow - fromRow);
        int deltaCol = Math.abs(toCol - fromCol);

        // 必须斜走一格
        if (deltaRow != 1 || deltaCol != 1) {
            return false;
        }
        // 而且不能走出自己的九宫格
        return board.isInPalace(toRow, toCol, isRed());
    }
}
