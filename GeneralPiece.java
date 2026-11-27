package edu.sustech.xiangqi.model;

/**
 * 帅/将：在九宫格内上下左右走一格。
 *
 * <p>本 Demo 已经实现了“一步 + 不出九宫格”。</p>
 *
 * <p>TODO（模型层练习）：</p>
 * <ul>
 *   <li>白脸将（双方将帅不能在同一直线上直接照面）</li>
 *   <li>被将军时不能送将</li>
 * </ul>
 * 这些规则应该在 Board 层配合判断，而不是塞进绘制代码。
 */
public class GeneralPiece extends Piece {

    public GeneralPiece(boolean red) {
        super(red ? "帅" : "将", red);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int deltaRow = Math.abs(toRow - fromRow);
        int deltaCol = Math.abs(toCol - fromCol);

        // 只能上下左右走一格（曼哈顿距离为 1）
        if (deltaRow + deltaCol != 1) {
            return false;
        }
        return board.isInPalace(toRow, toCol, isRed());
    }
}
