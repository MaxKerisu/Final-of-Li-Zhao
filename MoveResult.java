package edu.sustech.xiangqi.model;

/**
 * 一次走子尝试的结果。
 *
 * <p>如果 {@code tryMove} 只返回 boolean，界面就只能提示“不能走”，
 * 玩家不知道是“没选中棋子”“目标被占”还是“走法不对”。
 * 用枚举把失败原因带回来，Controller 就能给出更具体的提示。</p>
 */
public enum MoveResult {
    /** 走子成功。 */
    OK,
    /** 起点或终点不在 10×9 棋盘内。 */
    OUT_OF_BOARD,
    /** 起点和终点是同一个交叉点。 */
    SAME_POSITION,
    /** 起点没有棋子。 */
    NO_PIECE,
    /** 终点已经有棋子（本 Demo 还没有实现吃子）。 */
    OCCUPIED,
    /** 棋子自己的走法规则不允许。 */
    ILLEGAL_MOVE
}
