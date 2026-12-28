package quantlab.view;

import quantlab.controller.BacktestController;
import quantlab.model.BacktestResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

public class NewBacktestPanel extends JPanel {
    private final BacktestController controller;
    private final MainFrame mainFrame;

    private final JTextField priceFileField;
    private final JTextField titleField;
    private final JComboBox<String> categoryBox;
    private final JTextField shortAvgField;
    private final JTextField longAvgField;
    private final JTextField capitalField;
    private final JTextField dateField;
    private final JTextField descriptionField;

    private final JLabel returnValLabel;
    private final JLabel profitValLabel;
    private final JLabel winRateValLabel;
    private final JLabel drawdownValLabel;

    private BacktestResult lastPreview;

    public NewBacktestPanel(BacktestController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;

        setBackground(UiTheme.CONTENT_BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = UiTheme.heading("New Backtest");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Price file + Browse
        JPanel fileRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        fileRow.setOpaque(false);
        fileRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        priceFileField = createTextField("NABIL.csv", 210);
        priceFileField.setEditable(false);
        JButton browseBtn = UiTheme.secondaryButton("Browse");
        browseBtn.addActionListener(e -> handleBrowseCsv());
        JPanel browseWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        browseWrap.setOpaque(false);
        browseWrap.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        browseWrap.add(browseBtn);
        fileRow.add(labeledComponent("Price file", priceFileField));
        fileRow.add(browseWrap);

        // Title + Category
        JPanel row2 = new JPanel(new GridLayout(1, 2, 16, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        titleField = createTextField("NABIL 5/20", 180);
        categoryBox = new JComboBox<>(controller.getCategoryNameArray());
        categoryBox.setFont(UiTheme.FONT_BODY);
        categoryBox.setBackground(Color.WHITE);
        row2.add(labeledComponent("Title", titleField));
        row2.add(labeledComponent("Category", categoryBox));

        // Short avg, Long avg, Capital, Run Date
        JPanel row3 = new JPanel(new GridLayout(1, 4, 14, 0));
        row3.setOpaque(false);
        row3.setAlignmentX(Component.LEFT_ALIGNMENT);
        row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        shortAvgField = createTextField("5", 80);
        longAvgField = createTextField("20", 80);
        capitalField = createTextField("100000", 120);
        dateField = createTextField(LocalDate.now().toString(), 110);

        row3.add(labeledComponent("Short average (days)", shortAvgField));
        row3.add(labeledComponent("Long average (days)", longAvgField));
        row3.add(labeledComponent("Capital (Rs)", capitalField));
        row3.add(labeledComponent("Run date (YYYY-MM-DD)", dateField));

        // Description
        descriptionField = createTextField("Moving average crossover", 400);
        JPanel descWrap = labeledComponent("Description", descriptionField);
        descWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        descWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton runBtn = UiTheme.primaryButton("Run backtest");
        runBtn.addActionListener(e -> handleRunBacktest());
        JButton saveBtn = UiTheme.secondaryButton("Save result");
        saveBtn.addActionListener(e -> handleSaveResult());
        btnRow.add(runBtn);
        btnRow.add(saveBtn);

        // Result preview cards
        JPanel previewCards = new JPanel(new GridLayout(1, 4, 14, 0));
        previewCards.setOpaque(false);
        previewCards.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

        returnValLabel = new JLabel("+10.0%");
        profitValLabel = new JLabel("Rs 10,000");
        winRateValLabel = new JLabel("60%");
        drawdownValLabel = new JLabel("8%");

        previewCards.add(createMetricCard("Return", returnValLabel));
        previewCards.add(createMetricCard("Profit", profitValLabel));
        previewCards.add(createMetricCard("Win rate", winRateValLabel));
        previewCards.add(createMetricCard("Max drawdown", drawdownValLabel));

        add(title);
        add(Box.createVerticalStrut(14));
        add(fileRow);
        add(Box.createVerticalStrut(12));
        add(row2);
        add(Box.createVerticalStrut(12));
        add(row3);
        add(Box.createVerticalStrut(12));
        add(descWrap);
        add(Box.createVerticalStrut(16));
        add(btnRow);
        add(Box.createVerticalStrut(20));
        add(previewCards);
        add(Box.createVerticalGlue());
    }

    private JTextField createTextField(String initial, int prefWidth) {
        JTextField field = new JTextField(initial);
        field.setFont(UiTheme.FONT_BODY);
        field.setBorder(UiTheme.inputBorder());
        field.setPreferredSize(new Dimension(prefWidth, 38));
        return field;
    }

    private JPanel labeledComponent(String labelText, Component comp) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.FONT_LABEL);
        label.setForeground(UiTheme.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (comp instanceof JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
            jc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        }
        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
        panel.add(comp);
        return panel;
    }

    private JPanel createMetricCard(String caption, JLabel valueLabel) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(UiTheme.cardBorder());
        JLabel label = new JLabel(caption);
        label.setFont(UiTheme.FONT_LABEL);
        label.setForeground(UiTheme.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLabel.setFont(UiTheme.FONT_KPI);
        valueLabel.setForeground(UiTheme.TEXT_DARK);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(label);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        card.add(Box.createVerticalGlue());
        return card;
    }

    public void refreshCategories() {
        Object selected = categoryBox.getSelectedItem();
        categoryBox.setModel(new DefaultComboBoxModel<>(controller.getCategoryNameArray()));
        if (selected != null) categoryBox.setSelectedItem(selected);
    }

    private void handleBrowseCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Historical Price CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try {
            int count = controller.loadPrices(file);
            priceFileField.setText(file.getName());
            JOptionPane.showMessageDialog(this, "Loaded " + count + " price bars from " + file.getName() + ".");
        } catch (IOException ex) {
            showError("Could not read CSV file: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        String err = controller.validateTitle(titleField.getText());
        if (err != null) { showError(err); return false; }
        err = controller.validateAverages(shortAvgField.getText(), longAvgField.getText());
        if (err != null) { showError(err); return false; }
        err = controller.validateCapital(capitalField.getText());
        if (err != null) { showError(err); return false; }
        err = controller.validateDate(dateField.getText());
        if (err != null) { showError(err); return false; }
        return true;
    }

    private void handleRunBacktest() {
        if (!validateForm()) return;
        double capital = Double.parseDouble(capitalField.getText().trim().replace(",", ""));
        int shortP = Integer.parseInt(shortAvgField.getText().trim());
        int longP = Integer.parseInt(longAvgField.getText().trim());
        String category = categoryBox.getSelectedItem() == null ? "Uncategorized" : categoryBox.getSelectedItem().toString();

        lastPreview = controller.runPreviewBacktest(
                titleField.getText().trim(), category, descriptionField.getText().trim(),
                capital, shortP, longP);
        lastPreview.setDate(LocalDate.parse(dateField.getText().trim()));

        returnValLabel.setText(String.format("%+.1f%%", lastPreview.getReturnPercent()));
        profitValLabel.setText("Rs " + BacktestController.formatNepaliRupees(lastPreview.getProfit()));
        winRateValLabel.setText(String.format("%.0f%%", lastPreview.getWinRate()));
        drawdownValLabel.setText(String.format("%.0f%%", lastPreview.getMaxDrawdown()));
    }

    private void handleSaveResult() {
        if (!validateForm()) return;
        if (lastPreview == null) handleRunBacktest();
        double capital = Double.parseDouble(capitalField.getText().trim().replace(",", ""));
        int shortP = Integer.parseInt(shortAvgField.getText().trim());
        int longP = Integer.parseInt(longAvgField.getText().trim());
        LocalDate date = LocalDate.parse(dateField.getText().trim());
        String category = categoryBox.getSelectedItem() == null ? "Uncategorized" : categoryBox.getSelectedItem().toString();

        controller.addBacktest(
                titleField.getText().trim(), lastPreview.getStockSymbol(), category,
                descriptionField.getText().trim(), date, capital, shortP, longP,
                lastPreview.getReturnPercent(), lastPreview.getProfit(),
                lastPreview.getWinRate(), lastPreview.getMaxDrawdown(), lastPreview.getTradePnls());
        mainFrame.refreshAllViews();
        JOptionPane.showMessageDialog(this, "Backtest result saved.");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}
