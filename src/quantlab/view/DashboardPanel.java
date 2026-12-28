package quantlab.view;

import quantlab.controller.BacktestController;
import quantlab.model.BacktestResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;

public class DashboardPanel extends JPanel {
    private final BacktestController controller;
    private final JLabel totalRunsValue;
    private final JLabel bestReturnValue;
    private final JLabel weekCapitalValue;
    private final JLabel monthCapitalValue;
    private final DefaultTableModel recentModel;

    public DashboardPanel(BacktestController controller) {
        this.controller = controller;

        setBackground(UiTheme.CONTENT_BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = UiTheme.heading("Dashboard");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        cardsRow.setOpaque(false);
        cardsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        totalRunsValue = new JLabel("0");
        bestReturnValue = new JLabel("0.0%");
        weekCapitalValue = new JLabel("Rs 0");
        monthCapitalValue = new JLabel("Rs 0");

        cardsRow.add(createKpiCard("Total runs", totalRunsValue));
        cardsRow.add(createKpiCard("Best return", bestReturnValue));
        cardsRow.add(createKpiCard("Capital tested this week", weekCapitalValue));
        cardsRow.add(createKpiCard("This month", monthCapitalValue));

        JLabel recentLabel = new JLabel("Recently added");
        recentLabel.setFont(UiTheme.FONT_SECTION);
        recentLabel.setForeground(UiTheme.TEXT_DARK);
        recentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        recentModel = new DefaultTableModel(new String[]{"Title", "Stock", "Return", "Run date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable recentTable = new JTable(recentModel);
        UiTheme.styleTable(recentTable);

        JScrollPane scrollPane = new JScrollPane(recentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(title);
        add(Box.createVerticalStrut(18));
        add(cardsRow);
        add(Box.createVerticalStrut(24));
        add(recentLabel);
        add(Box.createVerticalStrut(10));
        add(scrollPane);

        refresh();
    }

    private JPanel createKpiCard(String caption, JLabel valueLabel) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(UiTheme.cardBorder());

        JLabel label = new JLabel("<html>" + caption + "</html>");
        label.setFont(UiTheme.FONT_LABEL);
        label.setForeground(UiTheme.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(UiTheme.FONT_KPI);
        valueLabel.setForeground(UiTheme.TEXT_DARK);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(label);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalGlue());
        return card;
    }

    public void refresh() {
        int total = controller.getTotalRuns();
        totalRunsValue.setText(String.valueOf(total));
        bestReturnValue.setText(total == 0 ? "0.0%" : String.format("%+.1f%%", controller.getBestReturn()));
        weekCapitalValue.setText("<html>Rs<br>" + BacktestController.formatNepaliRupees(controller.getCapitalThisWeek()) + "</html>");
        monthCapitalValue.setText("<html>Rs<br>" + BacktestController.formatNepaliRupees(controller.getCapitalThisMonth()) + "</html>");

        recentModel.setRowCount(0);
        // Milestone 1: reads last 5 from ArrayList (Milestone 2 uses Queue)
        ArrayList<BacktestResult> recent = controller.getRecentResults(5);
        for (BacktestResult r : recent) {
            recentModel.addRow(new Object[]{
                    r.getTitle(),
                    r.getStockSymbol(),
                    String.format("%+.1f%%", r.getReturnPercent()),
                    r.getDate().toString()
            });
        }
    }
}