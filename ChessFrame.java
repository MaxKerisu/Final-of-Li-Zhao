package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.model.Board;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

/**
 * 主窗口：负责“把组件摆到窗口里”，不负责画棋盘、也不负责走棋规则。
 *
 * <p>窗口的结构：</p>
 * <pre>
 * ┌──────────────────────────────┐
 * │ 工具栏：新局 / 玩法 / 退出      │  NORTH
 * ├──────────────────────────────┤
 * │                              │
 * │        BoardPanel            │  CENTER
 * │                              │
 * ├──────────────────────────────┤
 * │ 状态栏：提示当前发生了什么      │  SOUTH
 * └──────────────────────────────┘
 * </pre>
 *
 * <p>这里用的是 {@link BorderLayout}：五个区域各放一个组件，
 * CENTER 会吃掉剩余空间。工具栏和状态栏先按自己的“首选高度”占位，
 * 剩下的都留给棋盘。</p>
 */
public class ChessFrame extends JFrame {

    private final BoardPanel boardPanel;
    private final JLabel statusLabel;
    private final JButton newGameButton;

    public ChessFrame(Board board) {
        super("XiangQi Demo · CS109 Final Project");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        boardPanel = new BoardPanel(board);

        statusLabel = new JLabel("点击棋子选中，再点击目标交叉点移动");
        statusLabel.setBorder(new EmptyBorder(8, 12, 8, 12));
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(0xF7EEDC));

        newGameButton = new JButton("新局");

        JPanel root = new JPanel(new BorderLayout());
        root.add(createToolBar(), BorderLayout.NORTH); // 工具栏
        root.add(boardPanel, BorderLayout.CENTER);
        root.add(statusLabel, BorderLayout.SOUTH);
        setContentPane(root);

        // pack() 会按照所有组件的首选大小算出窗口大小，
        // 比手写 setSize(600, 700) 更不容易把棋盘裁掉。
        pack();
        setResizable(false);
        setLocationRelativeTo(null); // 屏幕居中；null 表示相对屏幕
    }

    /**
     * 工具栏：左边放“新局 / 玩法”，右边放“退出”。
     *
     * <p>用 BorderLayout 分成 WEST 和 EAST 两个区域，中间自然留白；
     * 左边那一组按钮再用 FlowLayout 从左往右排。</p>
     */
    private JPanel createToolBar() {
        JPanel toolBar = new JPanel(new BorderLayout());
        toolBar.setBorder(new EmptyBorder(4, 8, 4, 8));

        JButton rulesButton = new JButton("玩法");
        rulesButton.addActionListener(e -> showRules());

        JButton quitButton = new JButton("退出");
        quitButton.addActionListener(e -> System.exit(0));

        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftGroup.add(newGameButton);
        leftGroup.add(rulesButton);

        toolBar.add(leftGroup, BorderLayout.WEST);
        toolBar.add(quitButton, BorderLayout.EAST);
        return toolBar;
    }

    private void showRules() {
        String message = """
                <html>
                <b>操作方式</b><br>
                1. 点击红方棋子选中它（橙色圆环）<br>
                2. 再点击目标交叉点尝试移动<br>
                3. 再点一次已选中的棋子可取消选择<br><br>
                <b>本 Demo 已实现</b><br>
                · 仕/士：九宫格内斜走一格<br>
                · 帅/将：九宫格内直走一格<br><br>
                <b>还没有实现</b><br>
                · 黑方棋子、车马炮、吃子、轮换走棋、将军
                </html>
                """;
        JOptionPane.showMessageDialog(this, message, "玩法", JOptionPane.INFORMATION_MESSAGE);
    }

    /** 状态栏文字由 Controller 更新。 */
    public void setStatus(String text) {
        statusLabel.setText(text);
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    /**
     * “新局”按钮暴露给 Controller：点击后既要重置模型，
     * 也要清掉 Controller 里记录的选中状态，所以监听器由 Controller 注册。
     */
    public JButton getNewGameButton() {
        return newGameButton;
    }
}
