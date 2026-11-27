package edu.sustech.xiangqi.controller;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.MoveResult;
import edu.sustech.xiangqi.model.Piece;
import edu.sustech.xiangqi.view.BoardPanel;
import edu.sustech.xiangqi.view.ChessFrame;

import javax.swing.SwingUtilities;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 鼠标控制器：把“用户点了哪个像素”翻译成“想走哪一步棋”。
 *
 * <p>它继承 {@link MouseAdapter} 而不是实现 {@code MouseListener}，
 * 因为 MouseListener 有 5 个方法，而我们只关心 mouseClicked；
 * 适配器类已经把所有方法写成了空实现。</p>
 *
 * <p>选中状态放在这里，而不是放在 BoardPanel 或 Board：</p>
 * <ul>
 *   <li>它是“交互过程”的临时状态，不属于棋盘数据；</li>
 *   <li>BoardPanel 只负责把选中位置画出来，不决定谁被选中。</li>
 * </ul>
 */
public class ChessController extends MouseAdapter {

    private final Board board;
    private final ChessFrame frame;
    private final BoardPanel boardPanel;

    /** 当前选中的交叉点；-1 表示没有选中。 */
    private int selectedRow = -1;
    private int selectedCol = -1;

    public ChessController(Board board, ChessFrame frame) {
        this.board = board;
        this.frame = frame;
        this.boardPanel = frame.getBoardPanel();

        // “新局”会同时影响模型和控制器里的选中状态，所以由控制器来监听。
        frame.getNewGameButton().addActionListener(e -> newGame());
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        // 只处理左键；右键、中键直接忽略
        if (!SwingUtilities.isLeftMouseButton(e)) {
            return;
        }

        Point intersection = boardPanel.getIntersectionAt(e.getX(), e.getY());
        if (intersection == null) {
            frame.setStatus("没点中交叉点，再靠近一点试试");
            return;
        }

        // getIntersectionAt 返回的 Point 里：x 存列号，y 存行号
        handleClick(intersection.y, intersection.x);
    }

    private void handleClick(int row, int col) {
        Piece clicked = board.getPieceAt(row, col);

        // 情况 1：还没有选中任何棋子
        if (selectedRow == -1) {
            if (clicked == null) {
                frame.setStatus("这里是空的，先点一个棋子");
                return;
            }
            select(row, col, clicked);
            return;
        }

        // 情况 2：又点了同一个棋子 -> 取消选择
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
            frame.setStatus("已取消选择");
            return;
        }

        Piece selected = board.getPieceAt(selectedRow, selectedCol);

        // 情况 3：点了另一枚己方棋子 -> 改选它
        if (clicked != null && selected != null && clicked.isRed() == selected.isRed()) {
            select(row, col, clicked);
            return;
        }

        // 情况 4：尝试走子
        MoveResult result = board.tryMove(selectedRow, selectedCol, row, col);
        switch (result) {
            case OK -> {
                frame.setStatus(describeMove(selected, selectedRow, selectedCol, row, col));
                clearSelection(); // 内部会 repaint，棋盘立刻显示新位置
            }
            case OCCUPIED -> frame.setStatus("目标位置已经有棋子：吃子功能还没实现");
            case ILLEGAL_MOVE -> frame.setStatus("这枚棋子不能这样走");
            case NO_PIECE -> {
                frame.setStatus("起点没有棋子，选择已清空");
                clearSelection();
            }
            case SAME_POSITION -> frame.setStatus("起点和终点是同一个位置");
            case OUT_OF_BOARD -> frame.setStatus("目标位置超出棋盘");
        }
    }

    private void select(int row, int col, Piece piece) {
        selectedRow = row;
        selectedCol = col;
        boardPanel.showSelection(row, col);
        frame.setStatus("已选中 " + piece.getName()
                + " (" + row + ", " + col + ")，再点目标位置");
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        boardPanel.clearSelection();
    }

    private void newGame() {
        board.reset();
        clearSelection();
        frame.setStatus("新的一局：红方两仕一帅");
    }

    private String describeMove(Piece piece, int fromRow, int fromCol, int toRow, int toCol) {
        String name = piece == null ? "棋子" : piece.getName();
        return name + " (" + fromRow + ", " + fromCol + ") → (" + toRow + ", " + toCol + ")";
    }
}
