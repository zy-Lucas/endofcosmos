package net.endofcosmos.sword.util.music;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class LrcWindow {
    private final JFrame frame;
    private final JScrollPane scrollPane;
    private final DefaultListModel<String> listModel;
    private final JList<String> list;
    private int lastHighlightIndex = -1;
    private Thread scrollAnimator = null;
    private Timer scrollTimer = null;
    private int animationStartY;
    private int animationTargetY;
    private long animationStartTime;
    private int animationDuration;   // 本次动画时长（动态计算）

    // 动态时长配置
    private static final int MIN_DURATION = 450;   // 最小动画时长
    private static final int MAX_DURATION = 1200;   // 最大动画时长
    private static final float MS_PER_PX   = 6f;   // 每像素耗时（可调）
    private static final int BLANK_LINES = 20;

    public LrcWindow() {
        frame = new JFrame("歌词");
        listModel = new DefaultListModel<>();
        list = new JList<>(listModel);
        list.setCellRenderer(new LrcCellRenderer());
        list.setBackground(Color.BLACK);
        list.setForeground(Color.GRAY);
        list.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFocusable(false);

        this.scrollPane = new JScrollPane(list);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(0, 0, 0, 0);
                trackColor = new Color(0, 0, 0, 0);
            }

            @Override
            public Dimension getPreferredSize(JComponent c) {
                return new Dimension(0, 0);
            }
        });
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        frame.add(scrollPane);
        frame.setSize(400, 300);
        frame.setLocationRelativeTo(null);
        frame.setAlwaysOnTop(true);
        frame.setVisible(true);

        // 预创建 Timer，后续复用
        scrollTimer = new Timer(16, null);
    }

    public void updateLrc(TreeMap<Integer, List<String>> lrc, int currentTime) {
        // 防御性拷贝，防止外部并发修改
        final TreeMap<Integer, List<String>> safeLrc = new TreeMap<>(lrc);
        SwingUtilities.invokeLater(() -> {
            int index = BLANK_LINES;
            int highlightIndex = -1;

            // 找到当前高亮行
            for (Map.Entry<Integer, List<String>> entry : safeLrc.entrySet()) {
                for (String ignored : entry.getValue()) {
                    if (entry.getKey() <= currentTime) {
                        highlightIndex = index;
                    }
                    index++;
                }
            }

            // 只有高亮行变化时才更新 UI 和滚动
            if (highlightIndex != lastHighlightIndex) {
                lastHighlightIndex = highlightIndex;

                // 增量更新模型，避免全部清空
                listModel.clear();
                for (int i = 0; i < BLANK_LINES; i++) listModel.addElement(" ");
                for (Map.Entry<Integer, List<String>> entry : safeLrc.entrySet()) {
                    for (String line : entry.getValue()) {
                        listModel.addElement(line);
                    }
                }
                for (int i = 0; i < BLANK_LINES; i++) listModel.addElement(" ");

                list.setSelectedIndex(highlightIndex);

                Rectangle cellBounds = list.getCellBounds(highlightIndex, highlightIndex);
                if (cellBounds != null) {
                    JViewport viewport = scrollPane.getViewport();
                    Rectangle viewRect = viewport.getViewRect();
                    int targetY = cellBounds.y - (viewRect.height - cellBounds.height) / 2;
                    int currentY = viewRect.y;

                    // 打断旧动画，启动新动画
                    if (scrollAnimator != null && scrollAnimator.isAlive()) {
                        scrollAnimator.interrupt();
                    }
                    scrollAnimator = new Thread(() -> {
                        // 线程被中断后立刻退出
                        if (Thread.currentThread().isInterrupted()) return;
                        smoothScrollTo(currentY, targetY, viewport);
                    });
                    scrollAnimator.start();
                }
            }
        });
    }

    private void smoothScrollTo(int fromY, int toY, JViewport viewport) {
        // 1. 计算距离
        int deltaY = Math.abs(toY - fromY);

        // 2. 动态时长
        animationDuration = (int) (deltaY * MS_PER_PX);
        animationDuration = Math.max(MIN_DURATION, Math.min(MAX_DURATION, animationDuration));

        // 3. 停止旧动画
        if (scrollTimer.isRunning()) {
            scrollTimer.stop();
        }

        animationStartY = fromY;
        animationTargetY = toY;
        animationStartTime = System.currentTimeMillis();

        scrollTimer.removeActionListener(scrollTimer.getActionListeners().length > 0
                ? scrollTimer.getActionListeners()[0]
                : null);
        scrollTimer.addActionListener(e -> {
            long elapsed = System.currentTimeMillis() - animationStartTime;
            float t = (float) elapsed / animationDuration;   // 用动态时长
            if (t > 1) t = 1;

            // ease-out 缓动
            t = 1 - (1 - t) * (1 - t);

            int newY = (int) (animationStartY + (animationTargetY - animationStartY) * t);
            viewport.setViewPosition(new Point(0, Math.max(0, newY)));

            if (t >= 1) {
                ((Timer) e.getSource()).stop();
            }
        });

        scrollTimer.start();
    }

    public void close() {
        SwingUtilities.invokeLater(() -> frame.dispose());
    }

    private static class LrcCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, false, false);
            if (isSelected) {
                label.setForeground(Color.WHITE);
                label.setFont(label.getFont().deriveFont(Font.BOLD, 24f));
            } else {
                label.setForeground(Color.GRAY);
                label.setFont(label.getFont().deriveFont(Font.PLAIN, 20f));
            }
            label.setHorizontalAlignment(SwingConstants.CENTER);
            return label;
        }
    }
}