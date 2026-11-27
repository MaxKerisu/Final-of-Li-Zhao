package edu.sustech.xiangqi.model;

/**
 * 所有棋子的抽象父类。
 *
 * <p>棋子只保存两样东西：显示用的汉字（帅/仕/将/士……）和颜色。
 * 它不保存自己的行列号——位置由 {@link Board} 的二维数组下标表示。
 * 这样同一堆棋子可以在数组里被移动、被吃掉，而不需要同步心算坐标。</p>
 *
 * <p>子类只需要回答一个问题：从 (fromRow, fromCol) 走到
 * (toRow, toCol) 这一步，按我的走法规则是否合法？</p>
 */
public abstract class Piece {

    private final String name;
    private final boolean red;

    protected Piece(String name, boolean red) {
        this.name = name;
        this.red = red;
    }

    public String getName() {
        return name;
    }

    public boolean isRed() {
        return red;
    }

    /**
     * 判断这枚棋子能否从起点走到终点。
     *
     * <p>注意：这里只判断“棋子自己的走法”，不判断目标格有没有棋子、
     * 是否轮到自己走。那些是 {@link Board#tryMove} 的职责。</p>
     */
    public abstract boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol);
}
