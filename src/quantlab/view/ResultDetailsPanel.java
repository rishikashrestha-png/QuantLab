package quantlab.view;

import quantlab.controller.BacktestController;
import quantlab.model.BacktestResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;

public class ResultDetailsPanel extends JPanel {
    private final MainFrame mainFrame;
    private final JLabel summaryLabel;
    private final DefaultTableModel tradesModel;

    public ResultDetailsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setBackground(UiTheme.CONTENT_BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = UiTheme.heading("Result Details");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        summaryLabel = new JLabel("");
        summaryLabel.setFont(UiTheme.FONT_SECTION);
        summaryLabel.setForeground(UiTheme.TEXT_DARK);
        summaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        tradesModel = new DefaultTableModel(new String[]{"Trade", "Profit / loss (Rs)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tradesTable = new JTable(tradesModel);
        UiTheme.styleTable(tradesTable);
        tradesTable.setRowSelectionAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tradesTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton backButton = UiTheme.grayFullButton("Back to results");
        backButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.addActionListener(e -> mainFrame.showScreen(MainFrame.SCREEN_RESULTS));

        add(title);
        add(Box.createVerticalStrut(10));
        add(summaryLabel);
        add(Box.createVerticalStrut(18));
        add(scrollPane);
        add(Box.createVerticalStrut(20));
        add(backButton);
    }

    public void displayResult(BacktestResult result) {
        summaryLabel.setText(String.format(
                "%s  \u00b7  Return %+.1f%%  \u00b7  Win rate %.0f%%  \u00b7  Drawdown %.0f%%",
                result.getTitle(), result.getReturnPercent(),
                result.getWinRate(), result.getMaxDrawdown()));

        tradesModel.setRowCount(0);
        List<Double> trades = result.getTradePnls();
        if (trades == null || trades.isEmpty()) {
            tradesModel.addRow(new Object[]{"1", formatSigned(result.getProfit())});
            return;
        }
        for (int i = 0; i < trades.size(); i++) {
            tradesModel.addRow(new Object[]{String.valueOf(i + 1), formatSigned(trades.get(i))});
        }
    }

    private String formatSigned(double amount) {
        return (amount >= 0 ? "+" : "-") + BacktestController.formatNepaliRupees(Math.abs(amount));
    }
}