package quantlab.view;

import quantlab.controller.BacktestController;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

public class HomePanel extends JPanel {
    private final BacktestController controller;
    private final MainFrame mainFrame;
    private final DefaultTableModel summaryModel;

    public HomePanel(BacktestController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;

        setBackground(UiTheme.CONTENT_BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = UiTheme.heading("Home");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Welcome to QuantLab. Test trading ideas on past prices.");
        subtitle.setFont(UiTheme.FONT_BODY);
        subtitle.setForeground(UiTheme.TEXT_DARK);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        summaryModel = new DefaultTableModel(new String[]{"Summary", "Value"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable summaryTable = new JTable(summaryModel);
        UiTheme.styleTable(summaryTable);
        summaryTable.setRowSelectionAllowed(false);

        JScrollPane scrollPane = new JScrollPane(summaryTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 195));
        scrollPane.setPreferredSize(new Dimension(600, 195));

        JButton startButton = UiTheme.primaryButton("Start a new backtest");
        startButton.setHorizontalAlignment(SwingConstants.CENTER);
        startButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        startButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        startButton.addActionListener(e -> mainFrame.showScreen(MainFrame.SCREEN_NEW_BACKTEST));

        add(title);
        add(Box.createVerticalStrut(10));
        add(subtitle);
        add(Box.createVerticalStrut(20));
        add(scrollPane);
        add(Box.createVerticalStrut(22));
        add(startButton);
        add(Box.createVerticalGlue());

        refresh();
    }

    public void refresh() {
        summaryModel.setRowCount(0);
        int total = controller.getTotalRuns();
        summaryModel.addRow(new Object[]{"Saved backtests", total});
        summaryModel.addRow(new Object[]{"Profitable runs", controller.getProfitableRunsCount()});
        summaryModel.addRow(new Object[]{"Best return", total == 0 ? "0.0%" : String.format("%+.1f%%", controller.getBestReturn())});
        summaryModel.addRow(new Object[]{"Worst return", total == 0 ? "0.0%" : String.format("%+.1f%%", controller.getWorstReturn())});
    }
}